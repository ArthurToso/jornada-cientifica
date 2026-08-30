<#
.SYNOPSIS
    Recomeca a apresentacao do zero.

.DESCRIPTION
    Apaga o banco (volume incluso), sobe um Postgres novo e deixa o backend
    rodando com o perfil local,demo, o que reaplica a carga de demonstracao no
    start. Use quando quiser repetir a apresentacao sem os rastros da anterior.

    APAGA DADOS: tudo o que voce digitou numa sessao anterior desaparece. E esse
    o objetivo do script.

    O frontend NAO e reiniciado: ele nao guarda estado, entao um ng serve que ja
    esteja rodando continua servindo normalmente.

.PARAMETER SoBanco
    Apaga e sobe so o banco, sem iniciar o backend. Use quando for subir a API
    pela IDE (perfis local,demo nas configuracoes de execucao).

.EXAMPLE
    .\reset-demo.ps1

.EXAMPLE
    .\reset-demo.ps1 -SoBanco
#>
[CmdletBinding()]
param(
    [switch]$SoBanco
)

$ErrorActionPreference = 'Stop'

$raiz    = $PSScriptRoot
$backend = Join-Path $raiz 'backend'

$PERFIS = 'local,demo'

function Escrever-Passo {
    param([string]$Titulo)
    Write-Host ''
    Write-Host "==> $Titulo" -ForegroundColor Cyan
}

# ---------------------------------------------------------------------------
Escrever-Passo '1/4  Derrubando o banco e apagando o volume'

Push-Location $raiz
# 'down -v' remove tambem o volume nomeado. Sem o -v o Postgres subiria de novo
# com os dados velhos e o seed nao recriaria nada (ele e idempotente de proposito).
docker compose down -v
Pop-Location

# ---------------------------------------------------------------------------
Escrever-Passo '2/4  Subindo um Postgres limpo'

Push-Location $raiz
docker compose up -d
Pop-Location

# ---------------------------------------------------------------------------
Escrever-Passo '3/4  Esperando o banco ficar saudavel'

# O healthcheck do compose e quem sabe se o Postgres ja aceita conexao. Sem esta
# espera o Flyway tenta migrar antes de o banco abrir e o backend morre no start.
$estado = ''
for ($tentativa = 1; $tentativa -le 60; $tentativa++) {
    $estado = docker inspect -f '{{.State.Health.Status}}' jornada-postgres
    if ($estado -eq 'healthy') { break }
    Start-Sleep -Seconds 2
}

if ($estado -ne 'healthy') {
    Write-Host "ERRO: o Postgres nao ficou saudavel a tempo (estado: $estado)." -ForegroundColor Red
    Write-Host '      Veja o que aconteceu com:  docker compose logs postgres'
    exit 1
}
Write-Host '    banco pronto'

# ---------------------------------------------------------------------------
if ($SoBanco) {
    Escrever-Passo '4/4  Banco limpo e no ar'
    Write-Host ''
    Write-Host '    Suba a API pela IDE com os perfis:  local,demo'
    Write-Host '    (Active profiles / VM options: spring.profiles.active=local,demo)'
    Write-Host ''
    exit 0
}

Escrever-Passo '4/4  Subindo a API (o seed roda no start)'
Write-Host ''
Write-Host '    Usuarios da demonstracao, senha123 para todos:'
Write-Host ''
Write-Host '      profa@ufpr.br     publica orientacao e avalia'
Write-Host '      aluno1@ufpr.br    jornada em branco, para percorrer do zero'
Write-Host '      aluno2@ufpr.br    3 versoes no historico, 20 XP'
Write-Host '      aluno3@ufpr.br    1 submissao em analise'
Write-Host ''
Write-Host '    Frontend:  http://localhost:4200   (se nao estiver no ar: cd frontend; ng serve)'
Write-Host '    Ctrl+C aqui derruba a API. O banco continua no ar.'
Write-Host ''

Set-Location $backend

# 'mvn' antes do '.\mvnw' de proposito: o wrapper deste projeto usa
# distributionType=only-script, ou seja, baixa o Maven a cada execucao e falha
# sem internet ou atras de proxy.
#
# As aspas em volta do -D sao obrigatorias no PowerShell. Sem elas o shell
# quebra o argumento em dois e o Maven acusa "Unknown lifecycle phase".
$argumentoPerfis = "-Dspring-boot.run.profiles=$PERFIS"

if ($null -ne (Get-Command mvn -ErrorAction SilentlyContinue)) {
    mvn spring-boot:run $argumentoPerfis
} elseif (Test-Path (Join-Path $backend 'mvnw.cmd')) {
    .\mvnw.cmd spring-boot:run $argumentoPerfis
} else {
    Write-Host "ERRO: nao achei 'mvn' no PATH nem mvnw.cmd em backend\." -ForegroundColor Red
    exit 1
}
