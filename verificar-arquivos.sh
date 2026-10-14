#!/usr/bin/env bash
#
# Confere se o banco e a pasta de arquivos contam a mesma historia (JC0051).
# Mesma logica do verificar-arquivos.ps1; ver o comentario completo la.
#
#   FALTANDO           a ficha existe, o arquivo nao (defeito grave)
#   TAMANHO DIFERENTE  o arquivo existe com tamanho diferente do da ficha
#   ORFAO              arquivo na pasta sem ficha (so aviso)
#
# Uso:
#   ./verificar-arquivos.sh [--banco NOME] [--pasta-arquivos CAMINHO]
#
# Sai com 0 se esta tudo certo e 1 se ha FALTANDO ou TAMANHO DIFERENTE. So le.
#
set -uo pipefail

RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
CONTAINER=jornada-postgres
USUARIO=jornada
BANCO=jornada_cientifica
PASTA_ARQUIVOS="$RAIZ/backend/dados/arquivos"

while [ $# -gt 0 ]; do
  case "$1" in
    --banco) BANCO="$2"; shift 2 ;;
    --pasta-arquivos) PASTA_ARQUIVOS="$2"; shift 2 ;;
    *) echo "Parametro desconhecido: $1" >&2; exit 2 ;;
  esac
done

if ! LINHAS="$(docker exec "$CONTAINER" psql -U "$USUARIO" -d "$BANCO" -At -F '|' \
    -c 'select caminho_armazenamento, tamanho_bytes from arq_arquivo')"; then
  echo "ERRO: nao consegui ler arq_arquivo no banco '$BANCO'." >&2
  exit 2
fi

QUANTAS_FICHAS=0
PROBLEMAS=0
declare -A COM_FICHA=()

while IFS='|' read -r CAMINHO TAMANHO_ESPERADO; do
  [ -z "$CAMINHO" ] && continue
  QUANTAS_FICHAS=$((QUANTAS_FICHAS + 1))
  # Desde a V46 a ficha guarda so o nome; um backup antigo recem-restaurado ainda tem
  # o caminho absoluto. Vale a regra da V46: o que vem depois da ultima barra.
  NOME="${CAMINHO##*[\\/]}"
  COM_FICHA["$NOME"]=1
  NO_DISCO="$PASTA_ARQUIVOS/$NOME"
  if [ ! -f "$NO_DISCO" ]; then
    echo "    FALTANDO: $NOME"
    PROBLEMAS=$((PROBLEMAS + 1))
    continue
  fi
  TAMANHO_REAL="$(wc -c < "$NO_DISCO" | tr -d ' ')"
  if [ "$TAMANHO_REAL" != "$TAMANHO_ESPERADO" ]; then
    echo "    TAMANHO DIFERENTE: $NOME (ficha: $TAMANHO_ESPERADO bytes, disco: $TAMANHO_REAL bytes)"
    PROBLEMAS=$((PROBLEMAS + 1))
  fi
done <<< "$LINHAS"

QUANTOS_NO_DISCO=0
ORFAOS=0
if [ -d "$PASTA_ARQUIVOS" ]; then
  for ARQUIVO in "$PASTA_ARQUIVOS"/*; do
    [ -f "$ARQUIVO" ] || continue
    QUANTOS_NO_DISCO=$((QUANTOS_NO_DISCO + 1))
    NOME="$(basename "$ARQUIVO")"
    if [ -z "${COM_FICHA[$NOME]:-}" ]; then
      echo "    ORFAO: $NOME"
      ORFAOS=$((ORFAOS + 1))
    fi
  done
fi

echo "    fichas no banco:    $QUANTAS_FICHAS"
echo "    arquivos na pasta:  $QUANTOS_NO_DISCO"

if [ "$PROBLEMAS" -gt 0 ]; then
  echo "    RESULTADO: com problemas"
  exit 1
fi
if [ "$ORFAOS" -gt 0 ]; then
  echo "    RESULTADO: ok, com $ORFAOS orfao(s)"
  exit 0
fi
echo "    RESULTADO: ok"
exit 0
