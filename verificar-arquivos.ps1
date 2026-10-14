<#
.SYNOPSIS
    Confere se o banco e a pasta de arquivos contam a mesma historia.

.DESCRIPTION
    Os arquivos (PDFs, anexos, fotos) moram em backend\dados\arquivos e o banco guarda
    so a ficha de cada um, em arq_arquivo (ADR-003). Este script compara os dois lados:

      - FALTANDO: a ficha existe, o arquivo nao. Quem tentar baixar recebe erro. E o
        defeito grave: e historico que se perdeu.
      - TAMANHO DIFERENTE: o arquivo existe, mas nao tem o tamanho que a ficha diz.
        Sinal de arquivo corrompido ou trocado.
      - ORFAO: o arquivo esta na pasta, mas nenhuma ficha aponta para ele. Nao quebra
        nada, so ocupa espaco.

    Roda sozinho e tambem ao fim do backup.ps1 e do restaurar.ps1 (JC0051).
    Sai com codigo 0 se esta tudo certo e 1 se ha FALTANDO ou TAMANHO DIFERENTE.
    Orfaos so geram aviso.

    So le: nao muda o banco nem a pasta.

.PARAMETER Banco
    Nome do banco no container jornada-postgres. Padrao: jornada_cientifica.

.PARAMETER PastaArquivos
    Pasta dos arquivos. Padrao: backend\dados\arquivos.

.EXAMPLE
    .\verificar-arquivos.ps1
#>
[CmdletBinding()]
param(
    [string]$Banco = 'jornada_cientifica',
    [string]$PastaArquivos = (Join-Path (Join-Path (Join-Path $PSScriptRoot 'backend') 'dados') 'arquivos')
)

# 'Continue', e nao 'Stop', de proposito. Quando a saida do script e redirecionada
# (.\verificar-arquivos.ps1 > log.txt), o PowerShell 5.1 transforma cada linha que um programa externo
# escreve no stderr em erro, e com 'Stop' um simples aviso do psql ("NOTICE: ...
# skipping") derrubaria o script no meio. Os programas externos (docker, psql, tar)
# sao conferidos pelo $LASTEXITCODE logo depois de cada chamada; os comandos do proprio
# PowerShell que nao podem falhar em silencio levam -ErrorAction Stop.
$ErrorActionPreference = 'Continue'

$CONTAINER = 'jornada-postgres'
$USUARIO = 'jornada'

# Le as fichas pelo psql de dentro do container: -A tira o alinhamento, -t tira o
# cabecalho e -F escolhe o separador. Cada linha sai como "caminho|tamanho".
$linhas = docker exec $CONTAINER psql -U $USUARIO -d $Banco -At -F '|' `
    -c 'select caminho_armazenamento, tamanho_bytes from arq_arquivo'
if ($LASTEXITCODE -ne 0) {
    Write-Host "ERRO: nao consegui ler arq_arquivo no banco '$Banco'." -ForegroundColor Red
    exit 2
}

$faltando = New-Object System.Collections.Generic.List[string]
$tamanhoDiferente = New-Object System.Collections.Generic.List[string]
$nomesComFicha = New-Object System.Collections.Generic.HashSet[string]
$quantasFichas = 0

foreach ($linha in $linhas) {
    if ([string]::IsNullOrWhiteSpace($linha)) {
        continue
    }
    $quantasFichas++
    $partes = $linha.Split('|')
    $caminho = $partes[0]
    $tamanhoEsperado = [long]$partes[1]

    # Desde a V46 a ficha guarda so o nome. Um backup de antes dela, recem-restaurado,
    # ainda tem o caminho absoluto (o Flyway so converte quando o backend sobe); entao
    # aqui vale a mesma regra da V46: o que vem depois da ultima barra.
    $nome = ($caminho -split '[\\/]')[-1]
    [void]$nomesComFicha.Add($nome)

    $noDisco = Join-Path $PastaArquivos $nome
    if (-not (Test-Path -LiteralPath $noDisco -PathType Leaf)) {
        $faltando.Add($nome)
        continue
    }
    $tamanhoReal = (Get-Item -LiteralPath $noDisco).Length
    if ($tamanhoReal -ne $tamanhoEsperado) {
        $tamanhoDiferente.Add("$nome (ficha: $tamanhoEsperado bytes, disco: $tamanhoReal bytes)")
    }
}

$orfaos = New-Object System.Collections.Generic.List[string]
$quantosNoDisco = 0
if (Test-Path -LiteralPath $PastaArquivos) {
    foreach ($arquivo in Get-ChildItem -LiteralPath $PastaArquivos -File) {
        $quantosNoDisco++
        if (-not $nomesComFicha.Contains($arquivo.Name)) {
            $orfaos.Add($arquivo.Name)
        }
    }
}

Write-Host "    fichas no banco:    $quantasFichas"
Write-Host "    arquivos na pasta:  $quantosNoDisco"

foreach ($nome in $faltando) {
    Write-Host "    FALTANDO: $nome" -ForegroundColor Red
}
foreach ($descricao in $tamanhoDiferente) {
    Write-Host "    TAMANHO DIFERENTE: $descricao" -ForegroundColor Red
}
foreach ($nome in $orfaos) {
    Write-Host "    ORFAO: $nome" -ForegroundColor Yellow
}

if ($faltando.Count -gt 0 -or $tamanhoDiferente.Count -gt 0) {
    Write-Host '    RESULTADO: com problemas' -ForegroundColor Red
    exit 1
}
if ($orfaos.Count -gt 0) {
    Write-Host "    RESULTADO: ok, com $($orfaos.Count) orfao(s)" -ForegroundColor Yellow
    exit 0
}
Write-Host '    RESULTADO: ok' -ForegroundColor Green
exit 0
