#!/usr/bin/env bash
#
# Tira o backup do sistema: o banco E a pasta de arquivos, juntos (JC0051, ADR-003).
# Mesma logica do backup.ps1; ver o comentario completo la.
#
#   backups/2026-10-14_153000/
#     banco.sql          pg_dump do banco (container jornada-postgres)
#     arquivos.tar.gz    a pasta de arquivos inteira
#     manifesto.txt      instante, versao do schema, contagens, hashes e verificacao
#
# Uso:
#   ./backup.sh [--mesmo-com-backend-ligado] [--sufixo TEXTO] [--banco NOME]
#               [--pasta-arquivos CAMINHO] [--pasta-backups CAMINHO]
#
# Recusa rodar com algo na porta 8080: com o backend no ar, um envio de arquivo no
# meio do backup deixa banco e pasta de instantes diferentes. Nada e apagado.
#
set -uo pipefail

RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
CONTAINER=jornada-postgres
USUARIO=jornada
BANCO=jornada_cientifica
PASTA_ARQUIVOS="$RAIZ/backend/dados/arquivos"
PASTA_BACKUPS="$RAIZ/backups"
SUFIXO=""
MESMO_LIGADO=0

while [ $# -gt 0 ]; do
  case "$1" in
    --mesmo-com-backend-ligado) MESMO_LIGADO=1; shift ;;
    --sufixo) SUFIXO="$2"; shift 2 ;;
    --banco) BANCO="$2"; shift 2 ;;
    --pasta-arquivos) PASTA_ARQUIVOS="$2"; shift 2 ;;
    --pasta-backups) PASTA_BACKUPS="$2"; shift 2 ;;
    *) echo "Parametro desconhecido: $1" >&2; exit 2 ;;
  esac
done

passo() { echo ""; echo "==> $1"; }
falhar() { echo "ERRO: $1" >&2; exit 1; }
consultar() { docker exec "$CONTAINER" psql -U "$USUARIO" -d "$BANCO" -At -c "$1" | head -1; }

# ---------------------------------------------------------------------------
passo "1/6  Conferindo se o backend esta parado"
if (exec 3<>/dev/tcp/127.0.0.1/8080) 2>/dev/null; then
  if [ "$MESMO_LIGADO" = "0" ]; then
    echo "" >&2
    echo "ERRO: ha algo escutando na porta 8080 (provavelmente o backend)." >&2
    echo "  Derrube o backend e rode de novo, ou, se ninguem estiver usando o sistema:" >&2
    echo "    ./backup.sh --mesmo-com-backend-ligado" >&2
    echo "  Nenhum backup foi gerado." >&2
    exit 1
  fi
  echo "    backend no ar, seguindo por --mesmo-com-backend-ligado"
else
  echo "    porta 8080 livre"
fi
ESTADO="$(docker inspect -f '{{.State.Health.Status}}' "$CONTAINER" 2>/dev/null || true)"
[ "$ESTADO" = "healthy" ] || falhar "o container $CONTAINER nao esta saudavel (estado: $ESTADO). Suba com: docker compose up -d"

# ---------------------------------------------------------------------------
passo "2/6  Criando a pasta do backup"
INSTANTE="$(date +%Y-%m-%d_%H%M%S)"
NOME_DA_PASTA="$INSTANTE"
[ -n "$SUFIXO" ] && NOME_DA_PASTA="${INSTANTE}_$SUFIXO"
DESTINO="$PASTA_BACKUPS/$NOME_DA_PASTA"
mkdir -p "$DESTINO" || falhar "nao consegui criar $DESTINO"
echo "    $DESTINO"

# ---------------------------------------------------------------------------
passo "3/6  Banco: pg_dump"
# Gravado dentro do container e copiado com docker cp, como no backup.ps1.
DUMP_NO_CONTAINER="/tmp/backup_$INSTANTE.sql"
MSYS_NO_PATHCONV=1 docker exec "$CONTAINER" pg_dump -U "$USUARIO" -d "$BANCO" \
    --clean --if-exists --no-owner -f "$DUMP_NO_CONTAINER" || falhar "o pg_dump falhou."
MSYS_NO_PATHCONV=1 docker cp "$CONTAINER:$DUMP_NO_CONTAINER" "$DESTINO/banco.sql" > /dev/null || falhar "docker cp falhou."
MSYS_NO_PATHCONV=1 docker exec "$CONTAINER" rm -f "$DUMP_NO_CONTAINER"
echo "    banco.sql: $(wc -c < "$DESTINO/banco.sql" | tr -d ' ') bytes"

# ---------------------------------------------------------------------------
passo "4/6  Arquivos: tar.gz da pasta"
mkdir -p "$PASTA_ARQUIVOS"
# Entra na pasta e passa o pacote pelo pipe: o tar guarda so os nomes, e nunca recebe
# um caminho com "C:", que o GNU tar entenderia como maquina remota.
(cd "$PASTA_ARQUIVOS" && tar -czf - .) > "$DESTINO/arquivos.tar.gz" || falhar "o tar falhou."
QUANTOS_ARQUIVOS="$(find "$PASTA_ARQUIVOS" -maxdepth 1 -type f | wc -l | tr -d ' ')"
echo "    arquivos.tar.gz: $QUANTOS_ARQUIVOS arquivo(s), $(wc -c < "$DESTINO/arquivos.tar.gz" | tr -d ' ') bytes"

# ---------------------------------------------------------------------------
passo "5/6  Verificando banco x pasta"
VERIFICACAO="ok"
"$RAIZ/verificar-arquivos.sh" --banco "$BANCO" --pasta-arquivos "$PASTA_ARQUIVOS" \
  || VERIFICACAO="COM PROBLEMAS (ver a saida do backup)"

# ---------------------------------------------------------------------------
passo "6/6  Manifesto"
VERSAO="$(consultar 'select max(version::int) from flyway_schema_history where success')"
FICHAS="$(consultar 'select count(*) from arq_arquivo')"
HASH_BANCO="$(sha256sum "$DESTINO/banco.sql" | cut -d' ' -f1)"
HASH_TAR="$(sha256sum "$DESTINO/arquivos.tar.gz" | cut -d' ' -f1)"
{
  echo "instante=$INSTANTE"
  echo "banco=$BANCO"
  echo "versao_schema=V$VERSAO"
  echo "fichas_de_arquivo=$FICHAS"
  echo "arquivos_na_pasta=$QUANTOS_ARQUIVOS"
  echo "verificacao=$VERIFICACAO"
  echo "sha256_banco.sql=$HASH_BANCO"
  echo "sha256_arquivos.tar.gz=$HASH_TAR"
} > "$DESTINO/manifesto.txt"
sed 's/^/    /' "$DESTINO/manifesto.txt"

echo ""
if [ "$VERIFICACAO" != "ok" ]; then
  echo "Backup gerado em $DESTINO, mas a verificacao achou problemas."
  exit 1
fi
echo "Backup completo em $DESTINO"
exit 0
