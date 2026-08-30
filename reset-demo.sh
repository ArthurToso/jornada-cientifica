#!/usr/bin/env bash
#
# Recomeca a apresentacao do zero: apaga o banco, sobe um novo e reaplica a carga
# de demonstracao (perfil local,demo).
#
#   ./reset-demo.sh              apaga, sobe o banco e deixa o backend rodando
#   ./reset-demo.sh --so-banco   apaga e sobe so o banco (para subir a API pela IDE)
#
# ATENCAO: apaga o volume do Postgres E os anexos gravados em disco. Tudo o que
# voce tiver digitado ou enviado numa apresentacao anterior desaparece — e esse
# e o objetivo.
#
set -euo pipefail

RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$RAIZ"

SO_BANCO=0
if [ "${1:-}" = "--so-banco" ]; then
  SO_BANCO=1
fi

# ---------------------------------------------------------------------------
# Precondicao, ANTES de apagar qualquer coisa.
#
# Um backend ja rodando na 8080 produz o pior estado possivel: este script apaga
# o banco, sobe um limpo, e o backend novo morre com "port already in use". So
# que ele morre TARDE — o Flyway roda na inicializacao dos beans, antes de o
# Tomcat pegar a porta, entao as tabelas sao criadas e os seeds, que rodam so
# depois da aplicacao subir por inteiro, nao. Sobra um banco com todo o schema e
# zero linhas, e nenhum login funciona.
#
# Por isso a checagem vem antes do `down -v`: falhar aqui nao custa nada.
echo "==> Conferindo se a porta 8080 esta livre"
PORTA_OCUPADA=0
if (exec 3<>/dev/tcp/127.0.0.1/8080) 2>/dev/null; then
  PORTA_OCUPADA=1
  exec 3>&-
fi

if [ "$PORTA_OCUPADA" = "1" ]; then
  PID_NA_PORTA="$(netstat -ano 2>/dev/null | grep -E ':8080[[:space:]]' | grep -i LISTENING | awk '{print $NF}' | head -1)"
  echo "" >&2
  echo "ERRO: ja existe algo escutando na porta 8080." >&2
  echo "" >&2
  echo "  Provavelmente e um backend de uma execucao anterior. Derrube antes de" >&2
  echo "  rodar o reset, senao o banco e apagado e o backend novo nao consegue" >&2
  echo "  subir para recriar os dados." >&2
  echo "" >&2
  if [ -n "$PID_NA_PORTA" ]; then
    echo "  PID $PID_NA_PORTA. Para derrubar:" >&2
    echo "    powershell -Command \"Stop-Process -Id $PID_NA_PORTA -Force\"" >&2
  else
    echo "  Descubra o PID com:  netstat -ano | grep :8080" >&2
  fi
  echo "" >&2
  echo "  Nada foi apagado." >&2
  exit 1
fi
echo "    porta livre"

echo "==> 1/5  Derrubando o banco e apagando o volume"
docker compose down -v

echo "==> 2/5  Apagando os anexos gravados em disco"
# O conteudo dos anexos NAO fica no banco: arq_arquivo guarda so o metadado e o
# arquivo vive nesta pasta (ver jornada.arquivos.diretorio). Sem apagar aqui, o
# volume some mas os arquivos ficam orfaos, sem nenhuma linha apontando pra eles.
PASTA_ARQUIVOS="$RAIZ/backend/dados/arquivos"
# Guarda contra apagar a pasta errada se alguem mexer no caminho acima.
case "$PASTA_ARQUIVOS" in
  */backend/dados/arquivos) ;;
  *) echo "ERRO: caminho inesperado para os anexos: $PASTA_ARQUIVOS" >&2; exit 1 ;;
esac
if [ -d "$PASTA_ARQUIVOS" ]; then
  QUANTOS="$(find "$PASTA_ARQUIVOS" -type f | wc -l | tr -d ' ')"
  rm -rf "$PASTA_ARQUIVOS"
  echo "    $QUANTOS arquivo(s) removido(s)"
else
  echo "    nada para apagar"
fi

echo "==> 3/5  Subindo o Postgres"
docker compose up -d

echo "==> 4/5  Esperando o banco ficar saudavel"
# O healthcheck do compose e quem sabe se o Postgres ja aceita conexao. Sem esta
# espera o Flyway tenta migrar antes de o banco abrir e o backend morre no start.
for _ in $(seq 1 60); do
  ESTADO="$(docker inspect -f '{{.State.Health.Status}}' jornada-postgres 2>/dev/null || echo indisponivel)"
  if [ "$ESTADO" = "healthy" ]; then
    echo "    banco pronto"
    break
  fi
  sleep 2
done

if [ "$ESTADO" != "healthy" ]; then
  echo "ERRO: o Postgres nao ficou saudavel a tempo. Veja: docker compose logs postgres" >&2
  exit 1
fi

if [ "$SO_BANCO" = "1" ]; then
  cat <<'FIM'

==> 5/5  Banco limpo e no ar.

Suba a API pela IDE com os perfis:  local,demo
(VM options / Active profiles: spring.profiles.active=local,demo)
FIM
  exit 0
fi

echo "==> 5/5  Subindo a API com os perfis local,demo (o seed roda no start)"
cat <<'FIM'

    Usuarios da demonstracao (senha123 para todos):
      profa@ufpr.br    professora - publica orientacao e avalia
      aluno1@ufpr.br   jornada em branco  - percorrer o fluxo do zero
      aluno2@ufpr.br   3 versoes no historico (revisao, aprovada, em analise)
      aluno3@ufpr.br   1 submissao em analise

    Frontend:  cd frontend && ng serve      ->  http://localhost:4200
    Ctrl+C aqui derruba a API (o banco continua no ar).

FIM

cd backend

# O `mvn` instalado vem primeiro, e o ./mvnw e o plano B — nao o contrario.
# O wrapper deste projeto usa distributionType=only-script: ele BAIXA o Maven a
# cada execucao, entao falha sem internet ou atras de proxy. O Maven ja instalado
# na maquina nao tem esse problema.
if command -v mvn >/dev/null 2>&1; then
  mvn spring-boot:run -Dspring-boot.run.profiles=local,demo
elif [ -x ./mvnw ]; then
  ./mvnw spring-boot:run -Dspring-boot.run.profiles=local,demo
else
  echo "ERRO: nao achei nem 'mvn' no PATH nem ./mvnw executavel." >&2
  exit 1
fi
