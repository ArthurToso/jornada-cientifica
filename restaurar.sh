#!/usr/bin/env bash
#
# Restaura um backup do backup.sh/backup.ps1: o banco E a pasta de arquivos (JC0051).
# Mesma logica do restaurar.ps1; ver o comentario completo la.
#
# APAGA o banco e a pasta de arquivos atuais. Antes disso: confere as pecas e os
# hashes do backup, exige o backend parado, pede para digitar RESTAURAR e tira um
# backup de seguranca do estado atual (se o banco existir).
#
# Uso:
#   ./restaurar.sh backups/2026-10-14_153000 [--confirmar] [--banco NOME]
#                  [--pasta-arquivos CAMINHO] [--pasta-backups CAMINHO]
#
set -uo pipefail

RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
CONTAINER=jornada-postgres
USUARIO=jornada
BANCO=jornada_cientifica
PASTA_ARQUIVOS="$RAIZ/backend/dados/arquivos"
PASTA_BACKUPS="$RAIZ/backups"
CONFIRMAR=0
BACKUP=""

while [ $# -gt 0 ]; do
  case "$1" in
    --confirmar) CONFIRMAR=1; shift ;;
    --banco) BANCO="$2"; shift 2 ;;
    --pasta-arquivos) PASTA_ARQUIVOS="$2"; shift 2 ;;
    --pasta-backups) PASTA_BACKUPS="$2"; shift 2 ;;
    -*) echo "Parametro desconhecido: $1" >&2; exit 2 ;;
    *) BACKUP="$1"; shift ;;
  esac
done
[ -n "$BACKUP" ] || { echo "Uso: ./restaurar.sh <pasta-do-backup> [--confirmar]" >&2; exit 2; }

passo() { echo ""; echo "==> $1"; }
parar() { echo "" >&2; echo "ERRO: $1" >&2; echo "  Nada foi apagado." >&2; exit 1; }
SEGURANCA=""
como_voltar() {
  if [ -z "$SEGURANCA" ]; then
    echo "  Nao havia estado anterior guardado (o banco nao existia)." >&2
  else
    echo "  Para voltar ao estado anterior:  ./restaurar.sh \"$SEGURANCA\"" >&2
  fi
}
minusculo() { echo "$1" | tr 'A-F' 'a-f'; }

# ---------------------------------------------------------------------------
passo "1/7  Conferindo o backup"
for PECA in banco.sql arquivos.tar.gz manifesto.txt; do
  [ -f "$BACKUP/$PECA" ] || parar "o backup esta incompleto: falta $BACKUP/$PECA"
done
valor_do_manifesto() { grep "^$1=" "$BACKUP/manifesto.txt" | head -1 | cut -d= -f2- | tr -d '\r'; }
# O manifesto do backup.ps1 grava o hash em maiusculas; o sha256sum, em minusculas.
HASH_BANCO="$(sha256sum "$BACKUP/banco.sql" | cut -d' ' -f1)"
HASH_TAR="$(sha256sum "$BACKUP/arquivos.tar.gz" | cut -d' ' -f1)"
[ "$HASH_BANCO" = "$(minusculo "$(valor_do_manifesto sha256_banco.sql)")" ] \
  || parar "banco.sql nao confere com o manifesto (arquivo alterado ou corrompido)."
[ "$HASH_TAR" = "$(minusculo "$(valor_do_manifesto sha256_arquivos.tar.gz)")" ] \
  || parar "arquivos.tar.gz nao confere com o manifesto (arquivo alterado ou corrompido)."
echo "    backup de $(valor_do_manifesto instante), schema $(valor_do_manifesto versao_schema)"
echo "    hashes conferem"

# Guarda contra apagar a pasta errada, como no reset-demo.
[ "$(basename "$PASTA_ARQUIVOS")" = "arquivos" ] && [ "$(basename "$(dirname "$PASTA_ARQUIVOS")")" = "dados" ] \
  || parar "caminho inesperado para a pasta de arquivos: $PASTA_ARQUIVOS"

# ---------------------------------------------------------------------------
passo "2/7  Conferindo se o backend esta parado"
if (exec 3<>/dev/tcp/127.0.0.1/8080) 2>/dev/null; then
  parar "ha algo escutando na porta 8080. Derrube o backend antes de restaurar."
fi
ESTADO="$(docker inspect -f '{{.State.Health.Status}}' "$CONTAINER" 2>/dev/null || true)"
[ "$ESTADO" = "healthy" ] || parar "o container $CONTAINER nao esta saudavel (estado: $ESTADO)."
echo "    porta 8080 livre, banco no ar"

# ---------------------------------------------------------------------------
passo "3/7  Confirmacao"
echo "    O banco '$BANCO' e a pasta $PASTA_ARQUIVOS serao SUBSTITUIDOS pelo backup."
if [ "$CONFIRMAR" = "0" ]; then
  read -r -p "    Digite RESTAURAR para continuar: " RESPOSTA
  [ "$RESPOSTA" = "RESTAURAR" ] || parar "confirmacao nao digitada."
else
  echo "    confirmado por --confirmar"
fi

# ---------------------------------------------------------------------------
passo "4/7  Backup de seguranca do estado atual"
EXISTE="$(docker exec "$CONTAINER" psql -U "$USUARIO" -d postgres -At \
  -c "select 1 from pg_database where datname = '$BANCO'")"
if [ "$EXISTE" != "1" ]; then
  echo "    o banco '$BANCO' nao existe: nada para guardar, seguindo"
else
  "$RAIZ/backup.sh" --sufixo antes-de-restaurar --banco "$BANCO" \
    --pasta-arquivos "$PASTA_ARQUIVOS" --pasta-backups "$PASTA_BACKUPS"
  SEGURANCA="$(ls -1d "$PASTA_BACKUPS"/*_antes-de-restaurar 2>/dev/null | sort | tail -1)"
  [ -n "$SEGURANCA" ] && [ -f "$SEGURANCA/manifesto.txt" ] \
    || parar "nao consegui tirar o backup de seguranca do estado atual."
  echo "    estado atual guardado em $SEGURANCA"
fi

# ---------------------------------------------------------------------------
passo "5/7  Banco: recriando e carregando banco.sql"
if ! docker exec -e PGOPTIONS='-c client_min_messages=warning' "$CONTAINER" psql -U "$USUARIO" -d postgres \
    -v ON_ERROR_STOP=1 -c "DROP DATABASE IF EXISTS $BANCO WITH (FORCE);" -c "CREATE DATABASE $BANCO OWNER $USUARIO;"; then
  echo "ERRO: nao consegui recriar o banco." >&2; como_voltar; exit 1
fi
MSYS_NO_PATHCONV=1 docker cp "$BACKUP/banco.sql" "$CONTAINER:/tmp/restaurar.sql" > /dev/null
if ! MSYS_NO_PATHCONV=1 docker exec "$CONTAINER" psql -U "$USUARIO" -d "$BANCO" -v ON_ERROR_STOP=1 -q \
    -f /tmp/restaurar.sql > /dev/null; then
  MSYS_NO_PATHCONV=1 docker exec "$CONTAINER" rm -f /tmp/restaurar.sql
  echo "ERRO: o banco.sql nao carregou." >&2; como_voltar; exit 1
fi
MSYS_NO_PATHCONV=1 docker exec "$CONTAINER" rm -f /tmp/restaurar.sql
echo "    banco restaurado"

# ---------------------------------------------------------------------------
passo "6/7  Arquivos: trocando a pasta"
rm -rf "$PASTA_ARQUIVOS"
mkdir -p "$PASTA_ARQUIVOS"
# Pelo pipe, como no backup.sh: o tar nunca recebe um caminho com "C:".
if ! (cd "$PASTA_ARQUIVOS" && tar -xzf -) < "$BACKUP/arquivos.tar.gz"; then
  echo "ERRO: nao consegui extrair arquivos.tar.gz." >&2; como_voltar; exit 1
fi
echo "    $(find "$PASTA_ARQUIVOS" -maxdepth 1 -type f | wc -l | tr -d ' ') arquivo(s) na pasta"

# ---------------------------------------------------------------------------
passo "7/7  Verificando banco x pasta"
if ! "$RAIZ/verificar-arquivos.sh" --banco "$BANCO" --pasta-arquivos "$PASTA_ARQUIVOS"; then
  echo ""
  echo "Restaurado, mas a verificacao achou problemas (ver acima)."
  exit 1
fi

echo ""
echo "Restauracao completa. Suba o backend normalmente; se o backup for de uma versao"
echo "anterior do schema, o Flyway aplica as migrations que faltam no start."
exit 0
