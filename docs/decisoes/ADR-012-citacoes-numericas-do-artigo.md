# ADR-012 — Citações numéricas do artigo

- **Status:** aceito
- **Data:** 2026-09-29
- **Contexto:** JC0097; complementa ADR-004.

## Decisão

O aluno cadastra referências dos tipos artigo, livro e site. No editor rico, uma citação é um trecho atômico `[ref]` com o atributo Delta `citacao` igual ao UUID da referência. A submissão conserva esse Delta em cada versão; não há tabela de associação mutável entre submissão e referência.

O artigo numera as fontes pela primeira aparição na ordem das seções. Citações repetidas do mesmo UUID exibem o mesmo número e produzem uma única entrada em Referências. Fontes cadastradas que não aparecem no texto não entram no preview nem no pacote BibTeX. O pacote usa `\cite{ref<uuid>}` e o estilo numérico `unsrt`, com a mesma chave em todas as aparições. O backend confere se cada UUID citado pertence à lista de referências do aluno antes de gravar a submissão e também ao gerar preview ou exportação.

O preview apresenta `[n]` e a lista final diretamente no site. O editor apresenta `[ref]` durante a escrita porque a numeração depende das demais seções do artigo e pode mudar após novas versões; o preview é a fonte da numeração final.

## Consequências

- Nenhuma dependência nova nem alteração de submissões históricas.
- A migration V40 adiciona tipo e URL ao cadastro; referências anteriores recebem `ARTIGO`.
- Uma referência citada indisponível impede a montagem do artigo até que o vínculo seja corrigido; o sistema não expõe fontes de outro aluno.
