# ADR-014 — Artigo final como documento próprio, editado por seção

- **Status:** aceito
- **Data:** 2026-10-24
- **Issue:** JC0066 (#77) · **Requisito:** RF86
- **Revisa:** ADR-001 §7 (de onde a exportação lê cada seção) e completa o ADR-011

## Contexto

A Fase 5 termina com a etapa "Edição final do artigo" (V38). Até aqui ela era um
editor de texto rico em branco, de 3.000 a 50.000 caracteres, e o preview e a
exportação LaTeX nunca liam o que o aluno escrevia nela: continuavam juntando o valor
do momento de cada etapa de origem. O aluno fazia um trabalho que o professor avaliava
e que depois não aparecia em lugar nenhum.

O RF86 pede o contrário: o sistema monta o artigo a partir do que o aluno já produziu,
o aluno ajusta cada seção e encaminha o resultado para avaliação, e os ajustes ficam só
no artigo final.

## Decisão

1. **Formato próprio, `ARTIGO_FINAL`**, em `TipoProducao` (`jornada`) e em
   `FormatoConteudo` (`submissao`), com os `CHECK` do banco atualizados na V47. O
   conteúdo é um JSON com a lista de seções, em `sub_submissao.conteudo`:

   ```json
   {"secoes":[{"chave":"introducao","titulo":"Introdução","etapaOrigemId":"…","formato":"TEXTO_RICO","conteudo":"<Delta>"}]}
   ```

   O `titulo` é gravado pela tela só para mostrar o nome da seção ao ler uma versão
   antiga; o servidor o ignora. O `conteudo` de cada seção é a mesma String que uma submissão `TEXTO_CURTO` ou
   `TEXTO_RICO` guarda. Assim o `artigo` lê uma seção do artigo final exatamente como
   lia a submissão da etapa de origem.

2. **Quem entende esse JSON é só `ConteudoArtigoFinal`**, em `submissao/dominio`, como
   `ConteudoRico` para o Delta. O `artigo` recebe as seções como DTO pela
   `SubmissaoFacade.lerSecoesDoArtigoFinal`, sem ler o JSON sozinho — o mesmo raciocínio
   do ADR-001 §7.

3. **Oito seções**, as mesmas e na mesma ordem que a exportação já usava: Título,
   Introdução, Fundamentação Teórica, Metodologia, Resultados, Resumo, Conclusão e
   Palavras-chave. A JC0066 listava sete; as Palavras-chave entraram depois (V37) e a
   exportação já as usa. A lista mora num lugar só (`MontagemArtigoService`), e a ordem
   definitiva das seções é uma das dúvidas em aberto com a orientadora (JC0093, #155):
   quando ela responder, muda ali e vale para o rascunho, o preview e a exportação.

4. **Limite de tamanho por seção, o da etapa de origem.** A etapa de edição final fica
   sem limite próprio (V47). A Introdução do artigo final respeita o mínimo e o máximo
   da etapa Introdução.

5. **De onde vem o texto de cada seção no editor:**
   - na primeira vez, do **valor do momento** da etapa de origem (regra 4, pelo método
     único `SubmissaoFacade.obterValorDoMomento`);
   - depois, da **última versão enviada** do artigo final;
   - o botão "Reimportar" de uma seção troca o texto pelo valor do momento atual da
     origem, depois de confirmar, porque descarta o ajuste daquela seção.

6. **O preview e a exportação usam o valor do momento da etapa de edição final**
   (aprovada; se nenhuma, a mais recente enviada), quando ele está em `ARTIGO_FINAL`. Sem
   ele, continuam montando etapa por etapa, como antes.

7. **Mudança na origem não se propaga sozinha.** Se o aluno envia uma Metodologia nova
   depois de mandar o artigo final, o artigo final não muda: ele usa "Reimportar".

8. **Figuras continuam ligadas à etapa de origem.** A seção guarda `etapaOrigemId`, e é
   por ele que o preview e a exportação encontram as figuras, sem mudança nenhuma.

## Alternativas descartadas

- **Cada ajuste voltar para a etapa de origem.** Criaria uma versão nova da etapa
  original e, pela regra 3, reabriria a fase anterior: o aluno na Fase 5 ficaria com a
  Fase 2 pendente por causa de uma vírgula.
- **Uma tabela `sub_secao_artigo_final`, uma linha por seção.** Mais "relacional", mas
  criaria uma segunda forma de guardar produção, com outra garantia de imutabilidade
  para escrever e testar. O JSON numa linha de `sub_submissao` herda o versionamento, a
  imutabilidade, o feedback e o histórico que já existem.
- **Um único Delta com o artigo inteiro**, que é o que a V38 fazia. A barra do editor não
  tem títulos de propósito (ADR-004), então não haveria como saber onde uma seção
  termina — e cada seção precisa virar um `\section` no LaTeX.
- **Exportar só o artigo final aprovado.** Deixaria o aluno sem ver o próprio artigo
  enquanto espera o parecer. O valor do momento já resolve: a aprovada quando existe.

## Consequências

- Ajustar o artigo final não cria versão nas etapas de origem nem reabre fase (regras 1
  e 3), e isso tem teste.
- Reenviar o artigo final já aprovado o devolve para `EM_ANALISE`, como qualquer etapa.
- Submissões antigas da etapa de edição final, gravadas como `TEXTO_RICO`, continuam
  como estão (regra 1). A exportação as ignora, como já ignorava.
- Quais seções o artigo tem é conhecimento do `artigo`, que monta o rascunho. O
  `submissao` valida a forma e cada seção contra a origem, mas não exige uma lista
  fixa: o professor vê o artigo inteiro ao avaliar.
- Nenhuma dependência nova entre módulos: `artigo → submissao`, `artigo → jornada` e
  `submissao → artigo` já existiam.
