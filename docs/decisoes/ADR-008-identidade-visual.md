# ADR-008 — Identidade visual: tema espacial e cor por função

- **Status:** aceito
- **Data:** 2026-09-24
- **Contexto:** JC0078 (RNF01). Reunião de orientação de 21/09/2026; direção escolhida
  em 23/09/2026. O contrato visual detalhado (tokens, componentes, medidas) está em
  `docs/design.md`; este ADR registra **por que** a identidade é esta e de onde vem
  cada escolha de cor.

## 1. Contexto

Até a JC0078, a interface seguia os protótipos do Figma (`docs/prototipos/`). Havia
um tema claro só, a fonte era a Poppins e as cores tinham **nome de cor**
(`--jc-azul-900`), sem papel definido. A mesma cor servia para coisas diferentes: o
vermelho, por exemplo, marcava tanto erro quanto pedido de revisão.

Na reunião de 21/09/2026 o professor deu a direção:

- azul e turquesa como base;
- laranja nos botões principais;
- verde para sucesso;
- amarelo para recompensa;
- roxo para conteúdo especial;
- vermelho **só** para erro;
- um "ambiente ilimitado", que convidasse a continuar.

A literatura sobre cor não permite prometer que uma cor "aumenta o engajamento".
Elliot e Maier (2014) revisam o campo e concluem que a cor pode, sim, afetar afeto,
cognição e comportamento. Mas eles ressalvam que a pesquisa ainda é incipiente, e
que falta estudar condições de contorno, moderadores e generalização para o mundo
real antes de fazer recomendações fortes de aplicação. Por isso a decisão abaixo
fixa a **função** de cada cor na interface, e não um efeito garantido.

## 2. Decisão

### 2.a. Tema espacial, em dois modos

O "ambiente ilimitado" virou o espaço:

- **Modo escuro (padrão):** espaço profundo, com estrelas, três nebulosas e um
  planeta azul com anel.
- **Modo claro:** céu diurno, com poeira de estrelas, órbitas e um sol.

Cada modo é **uma imagem SVG** no fundo da página, e não elementos no DOM. O jogo em
iframe já pesa (RNF04, ADR-002). As imagens são geradas por
`frontend/scripts/gerar-fundo-espacial.mjs` a partir do canvas de referência.

O tema está no fundo e nos detalhes, nunca no texto. Nas telas de trabalho
(escrita, avaliação, orientações), uma mancha da cor do fundo cobre as estrelas
atrás do conteúdo (fundo calmo).

A troca de tema é um par de botões sol/lua no topo. A preferência fica só no
`localStorage` (`jc-tema`), e o sistema começa sempre no escuro, ignorando o
`prefers-color-scheme` (decisão de 24/09/2026, `design.md` §2).

### 2.b. Cor por função

Cada cor tem um papel fixo, e um componente nunca usa uma cor fora do papel dela.
Os tokens de `_tokens.scss` têm nome de função (`--jc-acao`, `--jc-recompensa`), e
os nomes de cor sobram só como escala de valores.

| Cor | Função na interface | Efeito esperado | Referência |
|---|---|---|---|
| Azul (`--jc-primaria`) | Base: item de menu ativo, aba ativa, fase atual, botão ativo do editor | Transmitir confiança e competência na estrutura da plataforma | Labrecque e Milne (2012): o azul se associa à competência na personalidade de marca |
| Turquesa (`--jc-atual`, `--jc-destaque`) | Posição atual e foco: fase atual, "você está aqui", anel de foco do teclado | Marcar onde o aluno está sem competir com a ação | Direção do professor; função de navegação, não de efeito |
| Laranja (`--jc-acao`) | Um botão principal por área: Continuar, Enviar versão, Aprovar | Destacar o próximo passo, com contraste alto (7,9:1) em relação ao texto | Direção do professor. Apoio geral, não específico do laranja: Singh (2006), a cor influencia humor e atitude; Bonnardel, Piolat e Le Bigot (2011), a cor determina como o usuário interage com o site |
| Verde (`--jc-sucesso`) | Aprovado, fase concluída, arquivo enviado | Associar a conclusão a uma emoção positiva | Kaya e Epps (2004): o verde evocou sobretudo emoções positivas, como relaxamento e conforto |
| Âmbar (`--jc-alerta-*`) | Revisão necessária, espera longa na fila, sempre com ícone e borda tracejada | Pedir atenção sem ser lido como erro; a borda e o ícone separam o âmbar do laranja da ação | Função definida pela equipe; distinção reforçada por WCAG 2.1 (W3C, 2018), critério 1.4.1 |
| Amarelo (`--jc-recompensa`) | XP, barra de nível | Ligar a recompensa a uma cor própria, que não aparece em mais nada | Direção do professor |
| Roxo (`--jc-especial`) | Emblemas, Fase 5 (Boss Fight), aviso de subida de nível | Marcar o que é raro ou especial, fora do fluxo comum | Direção do professor |
| Vermelho (`--jc-erro`) | Mensagem de erro, confirmação de ação destrutiva | Reservar o sinal de perigo para o que é erro de fato | Direção do professor. Elliot e Maier (2014) revisam a cor em contextos de desempenho (*achievement*); conferir no texto integral o que dizem do vermelho antes de citar |
| Folha clara (`--jc-folha`) + Literata | Texto longo: editor, produção enviada, parecer, texto da orientação | Leitura confortável do texto que é avaliado, mesmo no modo escuro | Bonnardel, Piolat e Le Bigot (2011): a cor influenciou a navegação e o que os usuários memorizaram do site |

> **Antes de usar esta tabela no artigo:** a coluna "efeito esperado" foi escrita a
> partir dos **resumos publicados** das referências. O texto integral não foi lido
> nesta revisão. Cada linha precisa ser confrontada com o artigo original antes de
> citar. As linhas marcadas "direção do professor" não têm apoio bibliográfico
> próprio: são decisões de projeto, e devem ser apresentadas assim.

### 2.c. Contraste

Todo texto sobre cor atinge WCAG 2.1 AA nos dois temas: 4,5:1 para texto normal,
3:1 para texto grande e ícones (W3C, 2018). A razão foi calculada pela fórmula de
luminância relativa da WCAG. Os painéis translúcidos do modo escuro foram compostos
sobre `#050A1C` antes do cálculo.

| Par | Escuro | Claro |
|---|---|---|
| Texto / painel | 16,9 | 18,0 |
| Texto secundário / painel | 11,3 | 10,4 |
| Texto suave / painel | 8,5 | 7,6 |
| Destaque / painel | 11,4 | 5,5 |
| Link / painel | 9,4 | 6,7 |
| Sucesso / fundo de sucesso | 9,2 | 8,3 |
| Alerta / fundo de alerta | 9,4 | 8,2 |
| Erro / fundo de erro | 8,0 | 6,8 |
| Info / fundo de info | 10,1 | 9,1 |
| Texto da folha / folha | 12,6 | 14,6 |
| Placeholder / campo | 5,7 | 4,8 |
| Bloqueio / fundo de bloqueio | 7,0 | 6,2 |

| Par fixo | Razão |
|---|---|
| Ação: `#0B1533` / `#FB923C` | 7,9 |
| Recompensa: `#422006` / `#FACC15` | 9,5 |
| Especial: branco / `#7C3AED` | 5,7 |
| Primária: branco / `#1D4ED8` | 6,7 |
| Atual forte: branco / `#0F766E` | 5,5 |
| Destrutivo: branco / `#DC2626` | 4,8 |
| Sucesso: branco / `#16A34A` | 3,3 (só ícone) |

**Correção feita no cálculo:** o texto de bloqueio do modo claro (`#64748B` sobre
`#E2E8F0`) dava 3,9:1. Ele aparece no número do passo futuro do stepper, que é texto
normal. Passou para `#475569`, que dá 6,2:1.

## 3. Alternativas descartadas

As quatro direções ficam na página *Direções* do canvas "Jornada Científica —
Identidade Visual" (Claude Design). Todas mantêm a mesma paleta por função; o que
muda é o ambiente.

- **A · Céu aberto:** evolução do visual atual. Fundo claro, Poppins, e o céu só
  num banner em gradiente no topo do dashboard. Descartada porque não entregava o
  "ambiente ilimitado": continuava sendo uma página de sistema com um enfeite.
- **B · Espaço profundo:** página clara, menu escuro, e o espaço numa faixa de
  420 px no topo do dashboard, já com a Nunito. Descartada porque o tema só existia
  no dashboard: ao entrar numa fase, o aluno voltava para uma tela comum.
- **C · Mapa da expedição:** a trilha desenhada como um mapa com caminho e marcos,
  em Lexend. O visual geral foi descartado, mas **o mapa foi aproveitado** na
  direção escolhida (trilha do dashboard com as medalhas, `design.md` §8, JC0071).
- **Só modo escuro:** a direção D sem modo claro. Descartada porque há quem leia
  mal em fundo escuro, e a folha clara resolve só o texto longo. O modo claro é a
  saída para quem prefere tudo claro.

**Escolhida: D · Espaço total.** Parte da B e leva o fundo espacial para todas as
telas, com o mapa da C e as medalhas no mapa.

## 4. Divergência em relação ao Figma

Os protótipos em `docs/prototipos/` **não serão atualizados**. A referência visual
passa a ser o canvas do Claude Design, e o documento que manda é o `design.md`: em
caso de conflito, `design.md` > canvas > Figma. Os protótipos continuam valendo
como registro de fluxo das telas e dos requisitos (mapa tela → RF), não de visual.

Uma divergência já registrada: a JC0078 pedia "editor e fila de avaliação com fundo
claro". Passou a valer a regra da folha (`design.md` §7): só o texto longo é claro.
Tabelas, listas e formulários ficam no painel do tema.

## 5. Consequências

- **Nenhuma cor hexadecimal fora de `_tokens.scss`.** A exceção são os SVG de fundo
  em `frontend/public/`, porque uma imagem de fundo não lê custom property.
- Trocar o tema é trocar um atributo (`data-tema` no `<html>`). Nenhum componente
  sabe qual tema está ativo, e uma tela nova herda os dois de graça, se usar só
  tokens de função.
- Mudar o valor de uma cor é uma linha em `_tokens.scss` e uma no `design.md`. Mudar
  a **função** de uma cor (seções 1 e 4 do `design.md`) é mudar este ADR.
- Os pares da seção 2.c precisam ser medidos de novo se o fundo ou um painel mudar.
- A fundamentação bibliográfica é modesta de propósito. O artigo do TCC deve
  apresentar a paleta como decisão de projeto informada pela literatura, e não
  como efeito comprovado.

## 6. Referências

BONNARDEL, N.; PIOLAT, A.; LE BIGOT, L. The impact of colour on Website appeal and
users' cognitive processes. **Displays**, v. 32, n. 2, p. 69-80, 2011.
DOI: 10.1016/j.displa.2010.12.002.

ELLIOT, A. J.; MAIER, M. A. Color psychology: effects of perceiving color on
psychological functioning in humans. **Annual Review of Psychology**, v. 65,
p. 95-120, 2014. DOI: 10.1146/annurev-psych-010213-115035.

KAYA, N.; EPPS, H. H. Relationship between color and emotion: a study of college
students. **College Student Journal**, v. 38, n. 3, p. 396-[a conferir], set. 2004.

LABRECQUE, L. I.; MILNE, G. R. Exciting red and competent blue: the importance of
color in marketing. **Journal of the Academy of Marketing Science**, v. 40, n. 5,
p. 711-727, 2012. DOI: 10.1007/s11747-010-0245-y.

SINGH, S. Impact of color on marketing. **Management Decision**, v. 44, n. 6,
p. 783-789, 2006. DOI: 10.1108/00251740610673332.

W3C. **Web Content Accessibility Guidelines (WCAG) 2.1**. W3C Recommendation, 5 jun.
2018. Disponível em: https://www.w3.org/TR/WCAG21/. Acesso em: 24 set. 2026.

**Como as referências foram conferidas (24/09/2026):**

- Volume, número, páginas e DOI de Bonnardel et al., Elliot e Maier, Labrecque e
  Milne e Singh vêm do registro de cada DOI no Crossref, a base em que a própria
  editora deposita os metadados. Os de Bonnardel também batem com o registro no HAL.
- Labrecque e Milne saiu on-line em 28/01/2011, mas o fascículo impresso (v. 40,
  n. 5) é de setembro de 2012. A referência usa o ano do fascículo.
- Kaya e Epps (2004) não tem DOI. Volume, número, mês e página inicial vêm do
  registro ERIC EJ706686. A **página final** diverge entre as fontes secundárias
  (404 ou 405) e precisa ser conferida no fascículo, ou na base Gale (A123321897),
  antes de ir para o artigo.
