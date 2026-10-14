<#
.SYNOPSIS
    Tira o backup do sistema: o banco E a pasta de arquivos, juntos (JC0051).

.DESCRIPTION
    Os PDFs, anexos e fotos ficam em backend\dados\arquivos, fora do banco (ADR-003).
    Um backup so do banco volta com todas as submissoes e nenhum PDF que abra. Por isso
    este script guarda as duas partes na mesma pasta, com o mesmo instante no nome:

      backups\2026-10-14_153000\
        banco.sql          pg_dump do banco (dentro do container jornada-postgres)
        arquivos.tar.gz    a pasta de arquivos inteira
        manifesto.txt      instante, versao do schema, contagens, hashes e verificacao

    Nada e apagado: nem o banco, nem a pasta, nem backups antigos (apagar backup e
    manual, decisao de 14/10/2026).

.PARAMETER MesmoComBackendLigado
    Por padrao o script recusa rodar com algo na porta 8080. Com o backend no ar,
    alguem pode enviar ou trocar um arquivo entre o dump do banco e a copia da pasta,
    e as duas partes saem de instantes diferentes. Use so se souber que ninguem esta
    usando o sistema; a verificacao no fim aponta qualquer descompasso.

.PARAMETER Sufixo
    Texto acrescentado ao nome da pasta. O restaurar.ps1 usa "antes-de-restaurar".

.PARAMETER Banco
    Nome do banco no container. Padrao: jornada_cientifica.

.PARAMETER PastaArquivos
    Pasta dos arquivos. Padrao: backend\dados\arquivos.

.PARAMETER PastaBackups
    Onde os backups ficam. Padrao: backups\ na raiz do repositorio (fora do git).

.EXAMPLE
    .\backup.ps1
#>
[CmdletBinding()]
param(
    [switch]$MesmoComBackendLigado,
    [string]$Sufixo = '',
    [string]$Banco = 'jornada_cientifica',
    [string]$PastaArquivos = (Join-Path (Join-Path (Join-Path $PSScriptRoot 'backend') 'dados') 'arquivos'),
    [string]$PastaBackups = (Join-Path $PSScriptRoot 'backups')
)

# 'Continue', e nao 'Stop', de proposito. Quando a saida do script e redirecionada
# (.\backup.ps1 > log.txt), o PowerShell 5.1 transforma cada linha que um programa externo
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

function Consultar {
    param([string]$Sql)
    $resultado = docker exec $CONTAINER psql -U $USUARIO -d $Banco -At -c $Sql
    if ($LASTEXITCODE -ne 0) {
        throw "Falha ao consultar o banco: $Sql"
    }
    return ($resultado | Select-Object -First 1)
}

# ---------------------------------------------------------------------------
Escrever-Passo '1/6  Conferindo se o backend esta parado'

$naPorta = Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue
if ($null -ne $naPorta -and -not $MesmoComBackendLigado) {
    $pidNaPorta = ($naPorta.OwningProcess | Select-Object -First 1)
    Write-Host ''
    Write-Host 'ERRO: ha algo escutando na porta 8080 (provavelmente o backend).' -ForegroundColor Red
    Write-Host ''
    Write-Host '  Com o backend no ar, um envio de arquivo no meio do backup deixa o banco e'
    Write-Host '  a pasta descasados. Derrube o backend e rode de novo:'
    Write-Host "    Stop-Process -Id $pidNaPorta -Force" -ForegroundColor Yellow
    Write-Host ''
    Write-Host '  Ou, se tiver certeza de que ninguem esta usando o sistema:'
    Write-Host '    .\backup.ps1 -MesmoComBackendLigado' -ForegroundColor Yellow
    Write-Host ''
    Write-Host '  Nenhum backup foi gerado.'
    exit 1
}
if ($null -ne $naPorta) {
    Write-Host '    backend no ar, seguindo por -MesmoComBackendLigado' -ForegroundColor Yellow
} else {
    Write-Host '    porta 8080 livre'
}

$estado = docker inspect -f '{{.State.Health.Status}}' $CONTAINER
if ($estado -ne 'healthy') {
    Write-Host "ERRO: o container $CONTAINER nao esta saudavel (estado: $estado)." -ForegroundColor Red
    Write-Host '      Suba o banco com:  docker compose up -d'
    exit 1
}

# ---------------------------------------------------------------------------
Escrever-Passo '2/6  Criando a pasta do backup'

# Um instante so para as duas partes: e a "identificacao comum" que a JC0051 pede.
$instante = Get-Date -Format 'yyyy-MM-dd_HHmmss'
$nomeDaPasta = $instante
if ($Sufixo -ne '') {
    $nomeDaPasta = "${instante}_$Sufixo"
}
$destino = Join-Path $PastaBackups $nomeDaPasta
New-Item -ItemType Directory -Force -Path $destino -ErrorAction Stop | Out-Null
Write-Host "    $destino"

# ---------------------------------------------------------------------------
Escrever-Passo '3/6  Banco: pg_dump'

# O dump e gravado DENTRO do container e copiado com docker cp. Redirecionar a saida
# com ">" no PowerShell 5.1 gravaria o arquivo em UTF-16, e o psql nao conseguiria
# ler na restauracao.
#
# --clean --if-exists: o arquivo comeca apagando cada objeto antes de recria-lo, entao
# tambem serve para restaurar por cima. --no-owner: nao amarra o dono a um usuario
# que pode nao existir em outra maquina.
$dumpNoContainer = "/tmp/backup_$instante.sql"
docker exec $CONTAINER pg_dump -U $USUARIO -d $Banco --clean --if-exists --no-owner -f $dumpNoContainer
if ($LASTEXITCODE -ne 0) {
    Write-Host 'ERRO: o pg_dump falhou.' -ForegroundColor Red
    exit 1
}
$arquivoBanco = Join-Path $destino 'banco.sql'
docker cp "${CONTAINER}:$dumpNoContainer" $arquivoBanco | Out-Null
docker exec $CONTAINER rm -f $dumpNoContainer | Out-Null
Write-Host "    banco.sql: $((Get-Item $arquivoBanco).Length) bytes"

# ---------------------------------------------------------------------------
Escrever-Passo '4/6  Arquivos: tar.gz da pasta'

if (-not (Test-Path -LiteralPath $PastaArquivos)) {
    # Sem pasta ainda (ninguem enviou nada): o backup leva uma pasta vazia, para a
    # restauracao ter sempre as tres pecas.
    New-Item -ItemType Directory -Force -Path $PastaArquivos -ErrorAction Stop | Out-Null
}
$arquivoTar = Join-Path $destino 'arquivos.tar.gz'
# -C entra na pasta antes de empacotar: o tar guarda so os nomes, sem o caminho do
# computador, e a restauracao pode extrair em qualquer lugar.
tar -czf $arquivoTar -C $PastaArquivos .
if ($LASTEXITCODE -ne 0) {
    Write-Host 'ERRO: o tar falhou.' -ForegroundColor Red
    exit 1
}
$quantosArquivos = (Get-ChildItem -LiteralPath $PastaArquivos -File).Count
Write-Host "    arquivos.tar.gz: $quantosArquivos arquivo(s), $((Get-Item $arquivoTar).Length) bytes"

# ---------------------------------------------------------------------------
Escrever-Passo '5/6  Verificando banco x pasta'

& (Join-Path $PSScriptRoot 'verificar-arquivos.ps1') -Banco $Banco -PastaArquivos $PastaArquivos
$verificacao = 'ok'
if ($LASTEXITCODE -ne 0) {
    $verificacao = 'COM PROBLEMAS (ver a saida do backup)'
}

# ---------------------------------------------------------------------------
Escrever-Passo '6/6  Manifesto'

$versaoSchema = Consultar 'select max(version::int) from flyway_schema_history where success'
$fichas = Consultar 'select count(*) from arq_arquivo'
$hashBanco = (Get-FileHash -Algorithm SHA256 -LiteralPath $arquivoBanco -ErrorAction Stop).Hash
$hashTar = (Get-FileHash -Algorithm SHA256 -LiteralPath $arquivoTar -ErrorAction Stop).Hash

# O hash de cada peca deixa o restaurar.ps1 recusar um backup alterado ou
# corrompido antes de apagar qualquer coisa.
$manifesto = @(
    "instante=$instante",
    "banco=$Banco",
    "versao_schema=V$versaoSchema",
    "fichas_de_arquivo=$fichas",
    "arquivos_na_pasta=$quantosArquivos",
    "verificacao=$verificacao",
    "sha256_banco.sql=$hashBanco",
    "sha256_arquivos.tar.gz=$hashTar"
)
# UTF-8 sem BOM, para o restaurar.sh (bash) tambem ler.
$arquivoManifesto = Join-Path $destino 'manifesto.txt'
[System.IO.File]::WriteAllLines($arquivoManifesto, $manifesto, (New-Object System.Text.UTF8Encoding($false)))
foreach ($linha in $manifesto) {
    Write-Host "    $linha"
}

Write-Host ''
if ($verificacao -ne 'ok') {
    Write-Host "Backup gerado em $destino, mas a verificacao achou problemas." -ForegroundColor Yellow
    exit 1
}
Write-Host "Backup completo em $destino" -ForegroundColor Green
exit 0
