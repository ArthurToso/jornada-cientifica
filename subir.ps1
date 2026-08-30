<#
.SYNOPSIS
    Sobe o projeto inteiro: banco, backend e frontend.

.DESCRIPTION
    Confere o que precisa estar instalado, faz a preparacao de primeira vez se
    for o caso, sobe o Postgres e abre uma janela do PowerShell para o backend e
    outra para o frontend. Cada servico fica na propria janela para voce ver os
    logs e derrubar com Ctrl+C separadamente.

    NAO apaga nada. Para recomecar do zero, use .\reset-demo.ps1.

.PARAMETER SemFrontend
    Sobe so banco e backend. Util quando voce ja tem o ng serve rodando.

.PARAMETER SemNavegador
    Nao abre o navegador no fim.

.EXAMPLE
    .\subir.ps1

.EXAMPLE
    .\subir.ps1 -SemFrontend
#>
[CmdletBinding()]
param(
    [switch]$SemFrontend,
    [switch]$SemNavegador
)

$ErrorActionPreference = 'Stop'

$raiz     = $PSScriptRoot
$backend  = Join-Path $raiz 'backend'
$frontend = Join-Path $raiz 'frontend'

# O perfil precisa dos DOIS: 'local' cria usuarios e catalogo, 'demo' cria o
# estado da apresentacao. Sem eles nao existe usuario nenhum e o login da 401.
$PERFIS = 'local,demo'

function Escrever-Passo {
    param([string]$Titulo)
    Write-Host ''
    Write-Host "==> $Titulo" -ForegroundColor Cyan
}

function Escrever-Erro {
    param([string]$Texto)
    Write-Host "ERRO: $Texto" -ForegroundColor Red
}

function Exigir-Comando {
    param([string]$Nome, [string]$ComoInstalar)
    $encontrado = Get-Command $Nome -ErrorAction SilentlyContinue
    if ($null -eq $encontrado) {
        Escrever-Erro "'$Nome' nao esta no PATH. $ComoInstalar"
        exit 1
    }
}

function Porta-Ocupada {
    param([int]$Porta)
    $conexao = Get-NetTCPConnection -LocalPort $Porta -State Listen -ErrorAction SilentlyContinue
    return ($null -ne $conexao)
}

function Esperar-Porta {
    param([int]$Porta, [int]$SegundosLimite = 180)
    $limite = (Get-Date).AddSeconds($SegundosLimite)
    while ((Get-Date) -lt $limite) {
        if (Porta-Ocupada -Porta $Porta) { return $true }
        Start-Sleep -Seconds 2
    }
    return $false
}

# ---------------------------------------------------------------------------
Escrever-Passo '1/5  Conferindo o que precisa estar instalado'

Exigir-Comando 'docker' 'Instale o Docker Desktop e deixe ele aberto.'
Exigir-Comando 'mvn'    'Instale o Maven e coloque a pasta bin no PATH.'
Exigir-Comando 'node'   'Instale o Node.js 20 ou mais novo.'
if (-not $SemFrontend) {
    Exigir-Comando 'ng' 'Rode: npm install -g @angular/cli'
}
Write-Host '    tudo no lugar'

# ---------------------------------------------------------------------------
Escrever-Passo '2/5  Preparacao de primeira vez'

$arquivoEnv  = Join-Path $backend '.env'
$exemploEnv  = Join-Path $backend '.env.example'
if (-not (Test-Path $arquivoEnv)) {
    Copy-Item $exemploEnv $arquivoEnv
    Write-Host '    backend\.env criado a partir do .env.example'
} else {
    Write-Host '    backend\.env ja existe'
}

if (-not $SemFrontend) {
    if (-not (Test-Path (Join-Path $frontend 'node_modules'))) {
        Write-Host '    node_modules ausente, rodando npm install (demora alguns minutos)'
        Push-Location $frontend
        npm install
        Pop-Location
    } else {
        Write-Host '    dependencias do frontend ja instaladas'
    }
}

# ---------------------------------------------------------------------------
Escrever-Passo '3/5  Subindo o Postgres'

Push-Location $raiz
# 'up -d' e o comando certo aqui, e nao 'start': ele cria o container se nao
# existir e apenas inicia se ja existir. Rodar com o banco no ar nao faz nada.
docker compose up -d
Pop-Location

Write-Host '    esperando o banco ficar saudavel'
$estado = ''
for ($tentativa = 1; $tentativa -le 60; $tentativa++) {
    $estado = docker inspect -f '{{.State.Health.Status}}' jornada-postgres
    if ($estado -eq 'healthy') { break }
    Start-Sleep -Seconds 2
}

if ($estado -ne 'healthy') {
    Escrever-Erro "o Postgres nao ficou saudavel a tempo (estado: $estado)."
    Write-Host '     Veja o que aconteceu com:  docker compose logs postgres'
    exit 1
}
Write-Host '    banco pronto'

# ---------------------------------------------------------------------------
Escrever-Passo '4/5  Subindo o backend'

if (Porta-Ocupada -Porta 8080) {
    Write-Host '    porta 8080 ja ocupada: presumo que o backend ja esteja rodando' -ForegroundColor Yellow
} else {
    # As aspas simples em volta do -D sao obrigatorias. Sem elas o PowerShell
    # quebra o argumento em dois e o Maven acusa "Unknown lifecycle phase".
    $comandoBackend = "mvn spring-boot:run '-Dspring-boot.run.profiles=$PERFIS'"
    Start-Process powershell -WorkingDirectory $backend -ArgumentList '-NoExit', '-Command', $comandoBackend
    Write-Host '    janela do backend aberta, aguardando o start'

    if (-not (Esperar-Porta -Porta 8080 -SegundosLimite 180)) {
        Escrever-Erro 'o backend nao subiu em 3 minutos. Veja a janela dele.'
        exit 1
    }
    Write-Host '    backend no ar'
}

# ---------------------------------------------------------------------------
Escrever-Passo '5/5  Subindo o frontend'

if ($SemFrontend) {
    Write-Host '    pulado (-SemFrontend)'
} elseif (Porta-Ocupada -Porta 4200) {
    Write-Host '    porta 4200 ja ocupada: presumo que o ng serve ja esteja rodando' -ForegroundColor Yellow
} else {
    Start-Process powershell -WorkingDirectory $frontend -ArgumentList '-NoExit', '-Command', 'ng serve'
    Write-Host '    janela do frontend aberta, aguardando a primeira compilacao'

    if (-not (Esperar-Porta -Porta 4200 -SegundosLimite 180)) {
        Escrever-Erro 'o frontend nao subiu em 3 minutos. Veja a janela dele.'
        exit 1
    }
    Write-Host '    frontend no ar'
}

# ---------------------------------------------------------------------------
Write-Host ''
Write-Host '  Tudo no ar.' -ForegroundColor Green
Write-Host ''
Write-Host '    http://localhost:4200          senha123 para todos'
Write-Host ''
Write-Host '    profa@ufpr.br     fila de avaliacao e publicacao de orientacao'
Write-Host '    aluno1@ufpr.br    jornada em branco, para percorrer do zero'
Write-Host '    aluno2@ufpr.br    3 versoes no historico, 20 XP'
Write-Host '    aluno3@ufpr.br    1 submissao em analise'
Write-Host ''
Write-Host '    Para parar: Ctrl+C nas duas janelas e depois  docker compose stop'
Write-Host '    Para zerar a demonstracao:  .\reset-demo.ps1'
Write-Host ''

if (-not $SemNavegador) {
    if (-not $SemFrontend) {
        Start-Process 'http://localhost:4200'
    }
}
