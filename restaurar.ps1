<#
.SYNOPSIS
    Restaura um backup do backup.ps1: o banco E a pasta de arquivos, juntos (JC0051).

.DESCRIPTION
    APAGA o banco e a pasta de arquivos atuais e poe no lugar os do backup escolhido.
    Por isso, antes de apagar qualquer coisa, o script:

      1. confere que o backup tem as tres pecas e que os hashes batem com o manifesto
         (backup alterado ou corrompido e recusado);
      2. confere que o backend esta parado (porta 8080 livre);
      3. pede para digitar RESTAURAR;
      4. tira um backup do estado ATUAL (backups\<instante>_antes-de-restaurar), para
         dar para voltar se o backup escolhido for o errado.

    So entao, nesta ordem:

      5. recria o banco e carrega banco.sql;
      6. troca a pasta de arquivos pelo conteudo de arquivos.tar.gz;
      7. verifica banco x pasta (verificar-arquivos.ps1).

    Banco antes da pasta: se o banco falhar, a pasta atual ainda nao foi tocada.

    Um backup de uma versao antiga do schema pode ser restaurado: ao subir, o backend
    roda as migrations que faltam (o Flyway compara a versao do banco com as do codigo).

.PARAMETER Backup
    A pasta do backup, por exemplo backups\2026-10-14_153000.

.PARAMETER Confirmar
    Pula a pergunta "digite RESTAURAR". Para uso em roteiro automatizado; o backup de
    seguranca do passo 4 continua sendo tirado.

.PARAMETER Banco
    Nome do banco no container. Padrao: jornada_cientifica.

.PARAMETER PastaArquivos
    Pasta dos arquivos. Padrao: backend\dados\arquivos.

.PARAMETER PastaBackups
    Onde o backup de seguranca e gravado. Padrao: backups\ na raiz do repositorio.

.EXAMPLE
    .\restaurar.ps1 -Backup backups\2026-10-14_153000
#>
[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$Backup,
    [switch]$Confirmar,
    [string]$Banco = 'jornada_cientifica',
    [string]$PastaArquivos = (Join-Path (Join-Path (Join-Path $PSScriptRoot 'backend') 'dados') 'arquivos'),
    [string]$PastaBackups = (Join-Path $PSScriptRoot 'backups')
)

# 'Continue', e nao 'Stop', de proposito. Quando a saida do script e redirecionada
# (.\restaurar.ps1 > log.txt), o PowerShell 5.1 transforma cada linha que um programa externo
# escreve no stderr em erro, e com 'Stop' um simples aviso do psql ("NOTICE: ...
# skipping") derrubaria o script no meio. Os programas externos (docker, psql, tar)
# sao conferidos pelo $LASTEXITCODE logo depois de cada chamada; os comandos do proprio
# PowerShell que nao podem falhar em silencio levam -ErrorAction Stop.
$ErrorActionPreference = 'Continue'

$CONTAINER = 'jornada-postgres'
$USUARIO = 'jornada'

function Escrever-Passo {
    param([string]$Titulo)
    Write-Host ''
    Write-Host "==> $Titulo" -ForegroundColor Cyan
}

function Parar {
    param([string]$Mensagem)
    Write-Host ''
    Write-Host "ERRO: $Mensagem" -ForegroundColor Red
    Write-Host '  Nada foi apagado.'
    exit 1
}

# Depois que algo ja foi apagado, o erro precisa dizer como voltar. So existe volta se
# o passo 4 tirou o backup de seguranca (sem banco, nao tira).
function Escrever-ComoVoltar {
    param($BackupDeSeguranca)
    if ($null -eq $BackupDeSeguranca) {
        Write-Host '  Nao havia estado anterior guardado (o banco nao existia).' -ForegroundColor Yellow
        return
    }
    Write-Host '  Para voltar ao estado anterior:' -ForegroundColor Yellow
    Write-Host "    .\restaurar.ps1 -Backup `"$($BackupDeSeguranca.FullName)`"" -ForegroundColor Yellow
}

# ---------------------------------------------------------------------------
Escrever-Passo '1/7  Conferindo o backup'

$arquivoBanco = Join-Path $Backup 'banco.sql'
$arquivoTar = Join-Path $Backup 'arquivos.tar.gz'
$arquivoManifesto = Join-Path $Backup 'manifesto.txt'
foreach ($peca in @($arquivoBanco, $arquivoTar, $arquivoManifesto)) {
    if (-not (Test-Path -LiteralPath $peca -PathType Leaf)) {
        Parar "o backup esta incompleto: falta $peca"
    }
}

$manifesto = @{}
foreach ($linha in Get-Content -LiteralPath $arquivoManifesto -Encoding UTF8 -ErrorAction Stop) {
    $posicao = $linha.IndexOf('=')
    if ($posicao -gt 0) {
        $manifesto[$linha.Substring(0, $posicao)] = $linha.Substring($posicao + 1)
    }
}
$hashBanco = (Get-FileHash -Algorithm SHA256 -LiteralPath $arquivoBanco -ErrorAction Stop).Hash
$hashTar = (Get-FileHash -Algorithm SHA256 -LiteralPath $arquivoTar -ErrorAction Stop).Hash
if ($hashBanco -ne $manifesto['sha256_banco.sql']) {
    Parar 'banco.sql nao confere com o manifesto (arquivo alterado ou corrompido).'
}
if ($hashTar -ne $manifesto['sha256_arquivos.tar.gz']) {
    Parar 'arquivos.tar.gz nao confere com o manifesto (arquivo alterado ou corrompido).'
}
Write-Host "    backup de $($manifesto['instante']), schema $($manifesto['versao_schema']), $($manifesto['fichas_de_arquivo']) ficha(s) de arquivo"
Write-Host '    hashes conferem'

# Guarda contra apagar a pasta errada, como no reset-demo: exige que a pasta se chame
# 'arquivos' e esteja dentro de uma chamada 'dados'.
$nomeDaPasta = Split-Path $PastaArquivos -Leaf
$nomeDoPai = Split-Path (Split-Path $PastaArquivos -Parent) -Leaf
if ($nomeDaPasta -ne 'arquivos' -or $nomeDoPai -ne 'dados') {
    Parar "caminho inesperado para a pasta de arquivos: $PastaArquivos"
}

# ---------------------------------------------------------------------------
Escrever-Passo '2/7  Conferindo se o backend esta parado'

$naPorta = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue
if ($null -ne $naPorta) {
    $pidNaPorta = ($naPorta.OwningProcess | Select-Object -First 1)
    Write-Host "    Derrube o backend antes:  Stop-Process -Id $pidNaPorta -Force" -ForegroundColor Yellow
    Parar 'ha algo escutando na porta 8080. Com o backend no ar, ele continuaria gravando no banco que vai ser substituido.'
}
$estado = docker inspect -f '{{.State.Health.Status}}' $CONTAINER
if ($estado -ne 'healthy') {
    Parar "o container $CONTAINER nao esta saudavel (estado: $estado). Suba com: docker compose up -d"
}
Write-Host '    porta 8080 livre, banco no ar'

# ---------------------------------------------------------------------------
Escrever-Passo '3/7  Confirmacao'

Write-Host "    O banco '$Banco' e a pasta $PastaArquivos serao SUBSTITUIDOS pelo backup."
if (-not $Confirmar) {
    $resposta = Read-Host '    Digite RESTAURAR para continuar'
    if ($resposta -ne 'RESTAURAR') {
        Parar 'confirmacao nao digitada.'
    }
} else {
    Write-Host '    confirmado por -Confirmar'
}

# ---------------------------------------------------------------------------
Escrever-Passo '4/7  Backup de seguranca do estado atual'

# Restaurar depois de um desastre e o caso principal: o banco pode nem existir mais.
# Ai nao ha estado atual para guardar, e exigir o backup de seguranca impediria
# justamente a restauracao que mais importa.
$bancoExiste = docker exec $CONTAINER psql -U $USUARIO -d postgres -At `
    -c "select 1 from pg_database where datname = '$Banco'"
$ultimoDeSeguranca = $null
if ($bancoExiste -ne '1') {
    Write-Host "    o banco '$Banco' nao existe: nada para guardar, seguindo" -ForegroundColor Yellow
} else {
    & (Join-Path $PSScriptRoot 'backup.ps1') -Sufixo 'antes-de-restaurar' -Banco $Banco `
        -PastaArquivos $PastaArquivos -PastaBackups $PastaBackups
    # Codigo 1 com a verificacao apontando problema ainda gera o backup; o que nao pode
    # e ele nem ter sido gerado. Por isso se confere a pasta, e nao so o codigo de saida.
    $ultimoDeSeguranca = Get-ChildItem -LiteralPath $PastaBackups -Directory |
        Where-Object { $_.Name -like '*_antes-de-restaurar' } |
        Sort-Object Name -Descending | Select-Object -First 1
    if ($null -eq $ultimoDeSeguranca -or -not (Test-Path (Join-Path $ultimoDeSeguranca.FullName 'manifesto.txt'))) {
        Parar 'nao consegui tirar o backup de seguranca do estado atual.'
    }
    Write-Host "    estado atual guardado em $($ultimoDeSeguranca.FullName)"
}

# ---------------------------------------------------------------------------
Escrever-Passo '5/7  Banco: recriando e carregando banco.sql'

# DROP ... WITH (FORCE) derruba conexoes que tenham sobrado (Postgres 13+). Quem se
# conecta e o banco "postgres", porque nao da para apagar o banco em que se esta.
# client_min_messages=warning cala o "NOTICE: database ... does not exist, skipping",
# que nao e erro (o banco pode mesmo nao existir, se a restauracao e depois de um
# desastre) mas apareceria em vermelho.
docker exec -e PGOPTIONS='-c client_min_messages=warning' $CONTAINER psql -U $USUARIO -d postgres `
    -v ON_ERROR_STOP=1 -c "DROP DATABASE IF EXISTS $Banco WITH (FORCE);" -c "CREATE DATABASE $Banco OWNER $USUARIO;"
if ($LASTEXITCODE -ne 0) {
    Write-Host 'ERRO: nao consegui recriar o banco.' -ForegroundColor Red
    Escrever-ComoVoltar $ultimoDeSeguranca
    exit 1
}

$sqlNoContainer = '/tmp/restaurar.sql'
docker cp $arquivoBanco "${CONTAINER}:$sqlNoContainer" | Out-Null
# ON_ERROR_STOP: o psql para no primeiro erro, em vez de seguir e deixar meio banco.
docker exec $CONTAINER psql -U $USUARIO -d $Banco -v ON_ERROR_STOP=1 -q -f $sqlNoContainer | Out-Null
$codigoDoBanco = $LASTEXITCODE
docker exec $CONTAINER rm -f $sqlNoContainer | Out-Null
if ($codigoDoBanco -ne 0) {
    Write-Host 'ERRO: o banco.sql nao carregou.' -ForegroundColor Red
    Escrever-ComoVoltar $ultimoDeSeguranca
    exit 1
}
Write-Host '    banco restaurado'

# ---------------------------------------------------------------------------
Escrever-Passo '6/7  Arquivos: trocando a pasta'

if (Test-Path -LiteralPath $PastaArquivos) {
    Remove-Item -LiteralPath $PastaArquivos -Recurse -Force -ErrorAction Stop
}
New-Item -ItemType Directory -Force -Path $PastaArquivos -ErrorAction Stop | Out-Null
tar -xzf $arquivoTar -C $PastaArquivos
if ($LASTEXITCODE -ne 0) {
    Write-Host 'ERRO: nao consegui extrair arquivos.tar.gz.' -ForegroundColor Red
    Escrever-ComoVoltar $ultimoDeSeguranca
    exit 1
}
Write-Host "    $((Get-ChildItem -LiteralPath $PastaArquivos -File).Count) arquivo(s) na pasta"

# ---------------------------------------------------------------------------
Escrever-Passo '7/7  Verificando banco x pasta'

& (Join-Path $PSScriptRoot 'verificar-arquivos.ps1') -Banco $Banco -PastaArquivos $PastaArquivos
if ($LASTEXITCODE -ne 0) {
    Write-Host ''
    Write-Host 'Restaurado, mas a verificacao achou problemas (ver acima).' -ForegroundColor Yellow
    exit 1
}

Write-Host ''
Write-Host 'Restauracao completa. Suba o backend normalmente; se o backup for de uma versao' -ForegroundColor Green
Write-Host 'anterior do schema, o Flyway aplica as migrations que faltam no start.' -ForegroundColor Green
exit 0
