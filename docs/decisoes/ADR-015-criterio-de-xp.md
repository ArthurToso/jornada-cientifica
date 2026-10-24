# ADR-015 — Critério de cálculo do XP de etapas, fases e níveis

- **Status:** aceito
- **Data:** 2026-10-24
- **Issue:** JC0090 (#127) · **Requisitos:** RF08, RF14, RF33
- **Completa:** ADR-005 (a `gamificacao` concede o XP; este ADR diz quanto)

## Contexto

O XP de cada etapa (`jrn_etapa.xp_conclusao`) e de cada fase (`jrn_fase.xp_conclusao`)
mora em banco (RNF14), mas os valores foram escolhidos caso a caso. Quase toda etapa de
texto valia 60, do Resumo (mínimo de 500 caracteres) à Fundamentação Teórica (mínimo de
2.000). As etapas das fases 3 a 5 copiaram esse 60 "por enquanto".

Os limiares dos níveis (`gam_nivel`) foram calculados na V11, quando só as fases 1 e 2
tinham etapas. Com o catálogo completo (1.140 XP), o aluno virava **Cientista**, o
último nível, com 600 XP, no meio da Fase 4. A Fase 5 (Boss Fight) valia 37% do XP total
e não fazia o aluno subir de nível.

## Decisão

Três regras, aplicadas na V49 e no `SeedCatalogoLocal`:

1. **XP da etapa = 20 + esforço mínimo exigido.**
   - Texto: +1 XP a cada 50 caracteres do `tamanho_minimo` (divisão inteira).
   - PDFs de referência: +10 XP por PDF mínimo.
   - Edição final do artigo: +10 XP por seção revisada. São 8 seções (ADR-014).

   A base de 20 garante que toda produção aprovada vale alguma coisa. A parte variável
   usa só o que já está cadastrado na etapa, então o critério continua valendo se o
   professor mudar um mínimo.

2. **Bônus da fase = 50 × número da fase** (50, 100, 150, 200 e 250). A recompensa
   cresce perto do Boss, como na progressão de um jogo.

3. **Limiar do nível = XP acumulado ao concluir a fase que o nível representa.**

| Fase | Etapas (XP) | Bônus | Acumulado | Nível |
|---|---|---|---|---|
| 1 | Título 20 | 50 | 70 | Aprendiz (70) |
| 2 | Artigos de Referência 50, Introdução 50, Fundamentação 60 | 100 | 330 | Pesquisador (330) |
| 3 | Metodologia 50 | 150 | 530 | — |
| 4 | Resultados 50 | 200 | 780 | Redator (780) |
| 5 | Resumo 30, Conclusão 40, Palavras-chave 20, Edição final 100 | 250 | 1.220 | Cientista (1.220) |

A subida de nível coincide com a conclusão da fase. Por isso o pop-up de nível aparece
junto com o emblema da fase, e Cientista é a recompensa do Boss Fight. A Fase 3 não sobe
de nível: há 5 níveis para 5 fases, e o primeiro (Iniciante) é o ponto de partida.

O XP continua dependendo só da aprovação do professor. Nenhuma regra mede a qualidade
do texto.

## XP de quem já concluiu etapas

- **Sem ajuste retroativo.** O XP já concedido (`gam_credito_xp`) fica como está (regra
  3 do `CLAUDE.md`); os valores novos valem para os créditos seguintes.
- **O nível pode baixar.** O nível é derivado do XP na leitura (`ConquistasService`),
  e os limiares subiram. Um aluno com 350 XP passa de Redator para Pesquisador.
- Quando a decisão foi tomada, o sistema não estava implantado e o banco local tinha no
  máximo 70 XP por aluno. Por isso a troca foi feita agora.

## Alternativas descartadas

- **XP igual para todas as etapas:** um Resumo de 500 caracteres valeria o mesmo que uma
  Fundamentação de 2.000, que é o problema da issue.
- **XP só pelo tipo de produção** (texto curto, texto rico, arquivos): não diferencia a
  Introdução do Resumo, que são do mesmo tipo.
- **Sexto nível, para a Fase 3 também subir:** muda os nomes dos níveis e os emblemas;
  seria requisito inventado.
- **Calcular o XP em código a partir do tamanho mínimo:** tiraria do professor o poder
  de mudar o valor em banco (RNF14). O critério orienta quem cadastra; um teste
  (`SeedCatalogoLocalTest`) confere que o catálogo semeado o segue.

## Consequências

- Etapa nova ou mínimo alterado: o XP deve ser recalculado pela regra 1, e os limiares
  de `gam_nivel`, pela regra 3. O teste do seed quebra se o catálogo semeado sair do
  critério.
- A V49 só troca valores antigos conhecidos. XP que o professor já tenha mudado à mão
  fica como ele deixou.
