# ADR-001 — Geração do artigo final em LaTeX

- **Status:** aceito em parte (2026-11-03). Valem o conversor manual Delta → LaTeX e o
  `.zip` para o Overleaf, sem compilar no servidor. O template SBC (seções 4 e 8, item 3)
  foi descartado: o artigo sai em LaTeX comum, na classe `article`. Ver a seção 11.
- **Data:** 2026-09-04
- **Contexto:** Fase 5 (O Criador de Artigos). O aluno termina a jornada e o sistema precisa
  entregar o artigo dele em LaTeX, no formato que a SBC exige. O conteúdo de entrada
  já está definido: título em `TEXTO_CURTO` (Fase 1), Introdução, Fundamentação e
  Metodologia em `TEXTO_RICO` — Delta do Quill, fixado no ADR-004 — e os PDFs de
  referência em `ARQUIVOS` (Fase 2).
- **Revisão (2026-10-08):** o título deixou de ser `TEXTO_CURTO`. Desde a V41 ele é
  escrito no editor rico (`TEXTO_RICO`), com barra reduzida (negrito, itálico e
  sub/sobrescrito), para que todas as fases usem o mesmo editor. Dentro de `\title{}`
  ele passa por `DeltaParaLatex.converterEmLinha`, que troca quebra de linha por espaço,
  porque o `\title` não aceita parágrafo. Títulos enviados antes da V41 continuam
  `TEXTO_CURTO` e são escapados como antes: quem decide é o formato gravado em cada
  submissão. O resto deste documento não muda.
- **Escopo:** este documento é investigação. Nenhuma linha de código de produção foi
  escrita. Tudo que aparece como resultado medido saiu de um harness descartável, fora
  do repositório (seção 9).

---

## 1. Resumo da recomendação

| pergunta | resposta curta |
|---|---|
| como converter o Delta | **transformação manual**, em Java, sem dependência nova |
| Pandoc | **não** — resolve a metade fácil e não resolve a difícil (seção 3.a) |
| biblioteca Java | **não existe** uma que sirva (seção 3.b) |
| template SBC oficial em `.cls` | **não existe.** É um `.sty`, e ele tem três defeitos que quebram nosso caso (seção 4) |
| compilar PDF no servidor | **não** na entrega da banca. Entregar `.zip` com `.tex` + template, pronto para o Overleaf (seção 5) |

O argumento inteiro cabe em uma frase: **o passo caro é "Delta → alguma coisa", e ele é
nosso em todas as três abordagens.** Pandoc e biblioteca só entrariam depois desse
passo, para fazer o trecho que é o mais barato de escrever à mão.

---

## 2. O que o sistema tem hoje, e o que ainda falta

Antes de comparar conversores, vale olhar o que existe para converter. O artigo SBC
pede coisas que a jornada não produz.

| o que o `.tex` precisa | de onde sai hoje |
|---|---|
| `\title` | Fase 1, `TEXTO_CURTO` — ✅ (`TEXTO_RICO` em linha desde a V41, ver Revisão) |
| corpo (Introdução, Fundamentação, Metodologia) | Fases 2 e 3, `TEXTO_RICO` — ✅ |
| `\author`, `\address`, `\email` | `idt_usuario.nome_completo` e `email_institucional` — ✅ nome e e-mail; **a afiliação não existe em lugar nenhum** |
| `abstract` (obrigatório) | **não existe etapa que produza** |
| `resumo` (obrigatório em artigo em português) | **não existe etapa que produza** |
| palavras-chave | **não existe etapa que produza** |
| `\bibliography` + `\cite` | **não existe metadado bibliográfico** — ver seção 6 |
| figuras e tabelas | **impossível pelo editor** — a toolbar do ADR-004 não tem imagem, e `ConteudoRico.validar` recusa qualquer `insert` que não seja texto |

Isso não invalida a Fase 5, mas define honestamente o que ela entrega: **um esqueleto
SBC completo e compilável, com o texto do aluno dentro e os buracos marcados como
comentário LaTeX** — não um artigo pronto para submeter. Figura, tabela e referência
formatada entram depois, no Overleaf.

Preencher `abstract`, `resumo` e palavras-chave é uma decisão de produto, não de
arquitetura: seriam três etapas novas na Fase 5, `TEXTO_RICO` ou `TEXTO_CURTO`,
configuradas em banco como todas as outras (RNF14). **Não decido isso aqui** — é
requisito novo e o CLAUDE.md diz para perguntar, não inventar.

---

## 3. As três abordagens

### O passo que é igual nas três

Qualquer caminho começa quebrando a lista plana de `ops` em **linhas**, porque a
armadilha do Delta é essa (ADR-004, seção 2): a formatação de bloco não está no texto
do parágrafo, está nos atributos do `\n` que o **fecha**. Só dá para saber que uma linha
é item de lista depois de ler o `\n` que vem no fim dela.

```
ops (lista plana)  ──[quebra por \n]──►  linhas  ──►  HTML   ──►  Pandoc ──► LaTeX
                        ^                             └────────────────────► LaTeX
                        │
              este passo é NOSSO nas três abordagens
```

Guarde isso: é a razão pela qual o Pandoc economiza menos do que parece.

### 3.a. Pandoc via processo externo

O Pandoc **não lê Delta**. Não existe reader de Delta, e não vai existir — Delta é
formato interno de um editor, não formato de intercâmbio. Então o caminho real é:

```
Delta ──(código nosso)──► HTML ──(Pandoc)──► LaTeX
```

Ou seja: escrevemos a quebra em linhas **e** um gerador de HTML, e o Pandoc faz só o
último trecho. E o último trecho é justamente o mais fácil: `bold → \textbf`,
`italic → \textit`, `list → itemize`. Oito casos, os oito da tabela do ADR-004.

**O que o Pandoc faz muito bem, e foi medido.** Rodei o Pandoc 3.10 sobre o HTML gerado
a partir de um Delta com os oito atributos, acentuação e os caracteres hostis ao TeX:

| entrada | saída do Pandoc |
|---|---|
| `30%`, `R$ 50`, `A & B`, `nome_do_campo`, `#1`, `{`, `}` | `30\%`, `R\$ 50`, `A \& B`, `nome\_do\_campo`, `\#1`, `\{`, `\}` |
| `~`, `^` | `\textasciitilde`, `\^{}` |
| `\input{/etc/passwd}` digitado pelo aluno | `\textbackslash input\{/etc/passwd\}` — **neutralizado** |
| `coordenação, execução, três não-conformidades` | idêntico, UTF-8 preservado |
| `<sub>2</sub>`, `<sup>2</sup>` | `\textsubscript{2}`, `\textsuperscript{2}` |
| `<ol>`, `<ul>`, `<blockquote>` | `enumerate`, `itemize`, `quote` |

O escape do Pandoc está correto e a acentuação sai intacta. Nesse quesito ele é melhor
do que um conversor que a gente escreva na primeira tentativa.

**O que quebra.** O fragmento que ele produz **não compila dentro do template SBC**.
Compilei (teste A, seção 9) e o pdfLaTeX parou em:

```
! Undefined control sequence.
l.19 \tightlist
```

O Pandoc emite `\tightlist` em toda lista, mas a **definição** de `\tightlist` mora no
template padrão do próprio Pandoc — que não estamos usando, porque o nosso template é o
da SBC. Fragmento sem o template do Pandoc é fragmento incompleto. Dá para consertar
(um `\providecommand` no preâmbulo, ou escrever um template Pandoc que herde o SBC), mas
o conserto é acoplamento: **toda versão nova do Pandoc pode introduzir uma macro nova**,
e a gente só descobre quando um aluno exportar um artigo que não compila.

**O custo operacional.** É um processo externo, então entra tudo o que isso arrasta:

- **Dependência de máquina, não de `pom.xml`.** O binário Linux amd64 do Pandoc 3.11 tem
  35 MB; a imagem `pandoc/core` que usei mede **304 MB**. Nenhum dos dois é resolvido
  pelo Maven. Quem clonar o repositório e rodar `./mvnw spring-boot:run` não tem Pandoc.
- **`ProcessBuilder`, encoding e timeout.** Chamada de processo externo em Java exige
  fixar `UTF-8` na entrada e na saída explicitamente (o default é o charset da
  plataforma — no Windows, ainda pode ser CP-1252), consumir `stdout` e `stderr` em
  paralelo para não travar em buffer cheio, e ter timeout. É código chato e é código
  que a banca vai perguntar por quê.
- **Licença.** Pandoc é GPLv2-ou-posterior. Chamar por processo externo é o uso que a
  própria FSF considera fora do escopo do copyleft, então não contamina o nosso código
  — mas é uma conversa a mais, num TCC, sem ganho proporcional.

**Veredito:** o Pandoc resolve bem o escape e mal o resto. Ele não elimina o passo
Delta → estrutura, adiciona uma dependência que o Maven não gerencia, e o que ele emite
não é compatível com o template alvo sem remendo.

### 3.b. Biblioteca Java de conversão

Procurei nas duas formas possíveis: uma biblioteca que leia Delta e escreva LaTeX, e
uma que leia HTML e escreva LaTeX (para colar depois de um gerador de HTML nosso).

| candidata | o que é | por que não serve |
|---|---|---|
| `quill-delta-for-Java` (EliasBinder) | porta Java do Delta | manipula Delta (compose/transform). **Não tem writer** — nem HTML nem LaTeX. README diz "under development". Não está no Maven Central |
| `htmltolatex` (SourceForge) | conversor HTML→LaTeX em Java | **último release em 15/05/2010**, exige Java 1.5, não está no Maven Central. Adotar isso num TCC de 2026 é assumir manutenção de código morto |
| `Writer2LaTeX` | ODF→LaTeX | entrada errada. Só serviria via Delta→ODF, o que é mais trabalho, não menos |
| GroupDocs / Conholdate | comerciais, no Maven | convertem **LaTeX→HTML**, a direção oposta. E são proprietárias |
| JLaTeXMath | renderiza fórmula LaTeX em Swing | não converte nada; é motor de desenho |

**Não existe biblioteca Java madura para este caminho.** O motivo é estrutural: Delta é
formato de um editor JavaScript, e quem converte Delta converte no ecossistema dele
(`quill-delta-to-html`, em npm). Não há demanda para uma versão Java.

Isso também elimina a ideia de rodar o `quill-delta-to-html` no backend: seria trazer um
runtime JavaScript (GraalJS, ~50 MB) para dentro de uma aplicação Spring Boot para
executar um pacote npm de 200 linhas. É desproporcional e o CLAUDE.md pede o caminho
padrão da documentação oficial.

### 3.c. Transformação manual do Delta

Um `DeltaParaLatex` em Java puro. `ObjectMapper` (já no classpath, ADR-004) lê o JSON;
uma varredura linear quebra em linhas; um `switch` de oito casos escreve LaTeX.

Escrevi o conversor no harness para medir o tamanho real. **Deu 60 linhas úteis**,
divididas em três funções: quebrar em linhas, escapar caracteres, escrever a linha. É
menos código do que o `ConteudoRico` que já existe e já foi aprovado.

Saída sobre o mesmo Delta do teste do Pandoc:

```latex
A introdução trata de \textbf{métodos ágeis} e de \textit{design science}. Segundo
Kitchenham \& Charters (2007), 30\% dos estudos citam H\textsubscript{2}O, e o
n-ésimo caso é x\textsuperscript{2}.

Hostis ao LaTeX: 100\% de acerto, custo de R\$ 50, A \& B, nome\_do\_campo, tag \#1,
chaves \{ e \}, til \textasciitilde{}, circunflexo \textasciicircum{} e barra
invertida \textbackslash{} .

Tentativa de injeção: \textbackslash{}input\{/etc/passwd\} e
\textbackslash{}write18\{ls -la\} e \$x\textasciicircum{}2\$.

\begin{enumerate}
  \item Primeiro critério de inclusão
  \item Segundo critério de inclusão
\end{enumerate}
```

Compilou dentro do template SBC sem nenhum erro (teste B, seção 9).

**O que quebra, e é onde mora o risco desta abordagem:** o escape é responsabilidade
nossa, e escape de LaTeX é fácil de fazer *quase* certo.

- São **dez** caracteres com significado, não sete: `& % $ # _ { }` levam barra
  invertida; `~ ^ \` **não podem** levar barra invertida (`\~` é acento til, `\^` é
  acento circunflexo, `\\` é quebra de linha) e precisam virar
  `\textasciitilde{}`, `\textasciicircum{}`, `\textbackslash{}`.
- A **ordem importa**: a barra invertida tem que ser tratada primeiro, senão o escape
  se escapa a si mesmo e `A & B` vira `A \textbackslash{}& B`.
- **Dentro de `\href` a regra é outra.** URL não é texto corrido: `&` e `_` passam crus,
  mas `#` e `%` continuam precisando de barra. Escapar a URL com a função do texto
  quebra o link.

Nada disso é difícil — é decorável, cabe em um teste unitário por caractere, e o
conjunto de entrada é fechado porque `ConteudoRico.ATRIBUTOS_PERMITIDOS` já garante que
nada fora dos oito atributos chega ao conversor. É exatamente o desenho que o ADR-004
comprou.

### Comparação

| | Pandoc | biblioteca Java | manual |
|---|---|---|---|
| lê Delta direto | não | não | **sim** |
| dependência nova | binário de 35 MB fora do Maven | nenhuma serve | **nenhuma** |
| escape de caractere especial | correto, de graça | — | **nosso, ~25 linhas + testes** |
| acentuação | preservada | — | **preservada** (`String` é UTF-16; o `.tex` sai em UTF-8) |
| compila no template SBC | **não** (`\tightlist`) | — | **sim, verificado** |
| controle sobre a saída | baixo | nenhum | **total** |
| linhas de código nossas | quebra em linhas + gerador de HTML | — | **~60** |
| o que a banca pergunta | "por que um processo externo?" | — | "cadê os testes de escape?" |

### O que quebra em cada uma, item a item

| | Pandoc | manual |
|---|---|---|
| **citações** | não resolve — não há metadado (seção 6) | não resolve — mesmo motivo |
| **figuras** | irrelevante: o Delta nunca tem imagem | idem |
| **tabelas** | irrelevante: a toolbar não tem tabela | idem |
| **caracteres especiais** | corretos | corretos se os dez casos tiverem teste |
| **acentuação** | correta na saída; **quebra no template SBC**, que carrega `latin1` (seção 4) | idem — o problema é do template, não do conversor |
| **específico** | `\tightlist` indefinido; `\href` indefinido | `\href` indefinido |

Repare na última linha: **`\href` quebra nas duas.** Não é defeito de conversor, é
defeito do preâmbulo da SBC, que carrega `url` e não `hyperref`. É a seção seguinte.

---

## 4. O template SBC: não é `.cls`, é `.sty` — e tem três defeitos

**Não existe template SBC oficial em `.cls`.** O que a SBC distribui é um **pacote**,
`sbc-template.sty`, usado sobre a classe `article` padrão:

```latex
\documentclass[12pt]{article}
\usepackage{sbc-template}
```

O cabeçalho do arquivo diz de onde ele vem:

```latex
% LaTeX definitions for SBC 2001 style
% Created by Jomi Hubner & Rafael Bordini, june 2001
% updated march 2005
\NeedsTeXFormat{LaTeX2e}
\ProvidesPackage{sbc-template}[2001/06/09]
```

**Onde vive.** A SBC publica em `sbc.org.br` (Documentos da SBC → *Templates para
artigos e capítulos de livros*), e o mesmo pacote é espelhado por conferências —
`sbgames.org/arquivos/Template_SBC/template-latex/` tem a pasta completa, e há cópias no
GitHub e no Overleaf. O bundle são **cinco arquivos** que importam:

| arquivo | o que é |
|---|---|
| `sbc-template.sty` | as definições de formato: margens, fontes, `\inst`, `\address`, `\email`, `\nextinstitute`, ambiente `resumo`, bibliografia sem colchetes |
| `sbc.bst` | estilo BibTeX da SBC (~23 KB) |
| `sbc-template.tex` | o meta-artigo de exemplo, que é também a especificação do formato |
| `caption2.sty` | redistribuído junto porque é obsoleto |
| `fig1.jpg`, `fig2.jpg`, `table.jpg` | figuras do exemplo, descartáveis |

**Como embutir.** Como recurso do backend, versionado com o resto:

```
backend/src/main/resources/latex/sbc/
├── sbc-template.sty
├── sbc.bst
└── caption2.sty        (só se o alvo for TeX Live mínimo — ver defeito 1)
```

O exportador escreve `artigo.tex` e copia esses arquivos para o mesmo diretório do
`.zip`. Colocando os `.sty` ao lado do `.tex`, o `kpathsea` acha os dois sem instalação
nenhuma — é assim que o Overleaf funciona quando você sobe o zip inteiro.

**Licença:** o `sbc-template.sty` não traz declaração de licença — só autoria de 2001.
A SBC distribui publicamente para os autores usarem, e todo template de conferência é
redistribuído assim, mas o repositório do TCC deve registrar a procedência em um
`README` dentro da pasta. `caption2.sty` é LPPL 1.3, redistribuição explicitamente
permitida.

### Os três defeitos, medidos

Compilei o template oficial, sem tocar em nada, com o corpo em UTF-8 (teste A). Deu
**erro em três lugares diferentes**, e os três são inevitáveis para nós:

**Defeito 1 — `\usepackage[latin1]{inputenc}`.** É o que está no `.tex` oficial. Nosso
conteúdo é UTF-8 do começo ao fim (Postgres, JVM, `.tex` gerado). Resultado:

```
! Package inputenc Error: Keyboard character used is undefined
(inputenc)                in inputencoding `latin1'.
```

Todo acento vira erro. **Correção:** emitir `\usepackage[utf8]{inputenc}`. Isso não é
opcional nem estético — sem isso nenhum artigo em português compila.

**Defeito 2 — não carrega `hyperref`.** O preâmbulo oficial é `\usepackage{graphicx,url}`.
O atributo `link` da nossa toolbar vira `\href{}{}`, que é do `hyperref`:

```
! Undefined control sequence.
l.15 \href
```

**Correção:** acrescentar `\usepackage[hidelinks]{hyperref}`. `hidelinks` porque caixa
colorida em volta do link fica ridícula em artigo impresso.

**Defeito 3 — `caption2` e `titlesec`.** O `.sty` carrega `caption2`, que a CTAN marca
como *superseded* desde que o `caption` chegou na versão 3, e que é **incompatível com
o `caption` moderno** — carregar os dois dá erro explícito. Isso limita para sempre o
que o aluno pode acrescentar no Overleaf depois.

Sobre disponibilidade, verifiquei em vez de supor: `caption2.sty` **ainda é distribuído**
pelo TeX Live (em `texmf-dist/tex/latex/caption/caption2.sty`, dentro do pacote
`caption`; no Debian, `texlive-latex-recommended`). Já `titlesec.sty`, que o
`sbc-template.sty` também exige, **não está** no `scheme-small`: a compilação parou com
`File 'titlesec.sty' not found` e só andou depois que eu baixei o arquivo da CTAN.

**Consequência prática:** se um dia a compilação for feita no servidor, a instalação
mínima do TeX Live **não basta** — é preciso pelo menos `latex-recommended` +
`latex-extra`. No Overleaf nada disso aparece, porque o Overleaf tem TeX Live completo.

Com as três correções, o mesmo documento compilou **sem nenhum erro**, 1 página
(teste B). O preâmbulo que a Fase 5 tem que emitir é:

```latex
\documentclass[12pt]{article}
\usepackage{sbc-template}
\usepackage{graphicx,url}
\usepackage[brazil]{babel}
\usepackage[utf8]{inputenc}          % o oficial diz latin1; nosso conteudo e UTF-8
\usepackage[hidelinks]{hyperref}     % o oficial nao carrega, e \href precisa
\sloppy
```

---

## 5. Compilar o PDF no servidor, ou entregar o `.tex`?

### O que custa compilar no servidor

Medi com TeX Live 2026 em contêiner, no documento do teste B:

| medida | valor |
|---|---|
| imagem `texlive-small` em disco | **1,81 GB** — e faltava `titlesec` |
| uma passada do `pdflatex` | **873, 885 e 945 ms** |
| `docker run` ponta a ponta (contêiner + compilação) | **1,72 s** |

Um artigo de verdade precisa de duas ou três passadas mais o `bibtex` (referência
cruzada só resolve na segunda). Estimativa realista: **4 a 6 segundos por exportação**,
contra ~10 ms do `.tex`. Some a isso:

- **Instalação completa.** Só `latex-recommended` + `latex-extra` já passa de 2 GB. Isso
  vai para a VM de deploy ou para um contêiner que o backend precisa orquestrar.
- **Dependência que o Maven não vê.** Mesmo problema do Pandoc, multiplicado por 60.
- **Superfície de ataque.** É o ponto sério, e ele é demonstrável.

Existe um meio-termo que considerei e descarto: o **Tectonic**, motor TeX self-contained
em um binário de ~20 MB que baixa sob demanda só os pacotes que o documento usa, em vez
de exigir os 2 GB do TeX Live. Ele resolve o problema de tamanho, mas não os outros dois:
continua sendo binário fora do Maven, continua executando linguagem Turing-completa sobre
texto do aluno, e ainda acrescenta um requisito novo — o servidor precisa de acesso à
internet na primeira compilação, para montar o cache de pacotes. **Não testei o
Tectonic**; se um dia a compilação no servidor for exigida, ele é o primeiro candidato a
medir.

### A demonstração que fecha o assunto

Compilei um documento com o texto do aluno colado **sem escape** (teste C). O aluno
tinha digitado, no editor de texto rico, exatamente isto:

```
\input{/etc/passwd}
```

Resultado: o pdfLaTeX terminou com **código de saída 0**, sem erro nenhum, e o
`/etc/passwd` do contêiner apareceu tipografado dentro do PDF:

```
root:x:0:0:root:/root:/bin/sh bin:x:1:1:bin:/bin:/sbin/nologin dae-
```

**LaTeX é uma linguagem de programação, e o texto do aluno é entrada não confiável.**
Sem escape, `\input` lê arquivo do servidor; `\write18`, se o shell-escape estiver
ligado, executa comando. E o `\def\x{\x}\x` trivial trava o processo em laço infinito.

Isso não é argumento contra compilar no servidor — é o **preço de entrada**: escape
correto (que precisamos ter de qualquer jeito, seção 3.c), `-no-shell-escape` explícito,
`-interaction=nonstopmode`, timeout com morte do processo, limite de memória e de
tamanho de saída, diretório temporário descartável por execução. Tudo isso é
infraestrutura que não ensina ninguém a escrever artigo científico.

### O que custa entregar o `.tex`

Um `.zip` com `artigo.tex`, `sbc-template.sty`, `sbc.bst` e um `referencias.bib`
esqueleto. O aluno arrasta no Overleaf (*New Project → Upload Project*) e compila lá.

O custo real, e ele existe:

1. **O aluno não vê o resultado sem sair da plataforma.** Contra a gamificação: a
   última fase termina com um download, não com um PDF na tela.
2. **Erro de compilação vira problema do aluno,** num ambiente que não controlamos.
3. **Exige conta no Overleaf**, ou LaTeX instalado.

O item 2 é menos grave do que parece: se o `.tex` que geramos é sempre o mesmo esqueleto
validado, o único erro possível vem do que o aluno acrescentar **depois** — e aí é
problema dele mesmo, como seria em qualquer submissão real.

### Comparação

| | compilar no servidor | entregar o `.tex` |
|---|---|---|
| o aluno vê o PDF | na hora | depois de subir no Overleaf |
| infraestrutura | +2 GB na VM, orquestração de processo | nenhuma |
| tempo por exportação | 4–6 s | ~10 ms |
| superfície de ataque | execução de linguagem Turing-completa sobre texto do aluno | nenhuma: `.tex` é só texto |
| falha possível | timeout, memória, pacote faltando, laço infinito | nenhuma no servidor |
| o que ensina | nada | **como um artigo científico é de fato submetido** |

A última linha é a que decide. O aluno de graduação que vai submeter para uma
conferência da SBC vai fazer isso no Overleaf. Terminar a jornada entregando um projeto
Overleaf pronto **é o objetivo pedagógico**, não uma limitação técnica.

---

## 6. O buraco que nenhuma abordagem tapa: citações e referências

Este é o achado mais desconfortável da investigação e ele independe da tecnologia.

A Fase 2 pede **três ou mais PDFs de artigos relacionados**. É o que a plataforma tem de
"referência bibliográfica". E é isto que a tabela `arq_arquivo` guarda:

```sql
nome_original         VARCHAR(255)   -- "artigo_kitchenham.pdf"
caminho_armazenamento VARCHAR(500)
tipo_conteudo         VARCHAR(150)   -- "application/pdf"
tamanho_bytes         BIGINT
```

**Não há autor, título, ano, veículo, DOI.** Sem isso não existe entrada `.bib`, não
existe chave de citação, e portanto `\cite{}` e `\bibliography{}` não têm o que
referenciar. Pior: o corpo do texto que o aluno escreveu cita no estilo dele
("Segundo Kitchenham & Charters (2007)…"), e essa string é **texto**, não citação — o
conversor a trata como qualquer outra palavra e ela nunca vira `\cite`.

Três saídas, em ordem de esforço:

1. **Aceitar.** Gerar `referencias.bib` vazio com um comentário explicando, e listar os
   nomes dos PDFs num comentário LaTeX. O aluno preenche no Overleaf.
2. **Pedir os metadados ao aluno.** A etapa de arquivos da Fase 2 ganha campos (autor,
   título, ano, veículo) por PDF. Vira `.bib` completo e `\cite` viável.
   É **requisito novo**, muda tabela e mexe em etapa já entregue.
3. **Extrair do PDF.** Metadado embutido em PDF de artigo é inconsistente e frequente
   errado. Precisaria de dependência nova (PDFBox ou GROBID) para um resultado que o
   aluno teria que revisar de qualquer jeito. **Não recomendo.**

Recomendo a **saída 1 agora** e registrar a 2 como melhoria. Não decido sozinho: é
requisito novo, e o CLAUDE.md manda perguntar (seção 8, item 4).

---

## 7. Onde o conversor mora — e por que isso não é detalhe

Existe uma fronteira de módulo aqui, e ela precisa ser resolvida antes de escrever
qualquer código.

O Javadoc do `ConteudoRico` diz que ele é "**o ÚNICO lugar do sistema que entende o
formato Delta**". Ele fica em `submissao/dominio/`. E o módulo `artigo` **não pode
importar `dominio` de outro módulo** (CLAUDE.md, seção 5). Ou seja: o conversor da Fase
5, se morar em `artigo`, não consegue reusar nada do que já sabe ler Delta — teria que
reimplementar a leitura do JSON, e a frase do Javadoc vira mentira.

Três desenhos possíveis:

| desenho | avaliação |
|---|---|
| `artigo` reparseia o Delta com Jackson | duplica o conhecimento do formato em dois módulos. Uma mudança na toolbar teria que ser lembrada em dois lugares |
| `SubmissaoFacade.obterConteudoEmLatex(...)` | resolve a fronteira, mas põe LaTeX dentro de `submissao`. `submissao` passaria a saber o que é `\textbf` — responsabilidade que é do `artigo` |
| **`SubmissaoFacade` devolve o Delta já achatado em linhas**, como DTO neutro; `artigo` traduz para LaTeX | **recomendado** |

O terceiro parte a responsabilidade na junta certa, e a divisão apareceu sozinha no
harness: a função que quebra em linhas é conhecimento de **Delta**; a função que escreve
`\textbf` é conhecimento de **LaTeX**. São coisas diferentes e caem em módulos
diferentes.

O contrato seria mais ou menos:

```java
// em submissao/api/ — DTO publico, sem entidade JPA atravessando
public record LinhaDeConteudoDTO(List<TrechoDTO> trechos, String tipoDeBloco) { }
public record TrechoDTO(String texto, boolean negrito, boolean italico,
                        String script, String link) { }
```

`submissao` continua sendo o único que sabe o que é um Delta. `artigo` recebe uma lista
de linhas com marcações e escreve `.tex`. Nenhum módulo importa `dominio` do outro, e a
comunicação é por DTO pela Facade — exatamente a regra da seção 5 do CLAUDE.md.

`SubmissaoFacade.obterValorDoMomento(jornadaId, etapaId)` **já existe** e já implementa a
regra 4. O `artigo` monta o `.tex` chamando esse método uma vez por etapa: é assim que a
Fase 5 pega "o texto que vale agora" sem replicar a regra em lugar nenhum.

---

## 8. Recomendação

**1. Converter Delta → LaTeX à mão, em Java, dentro do módulo `artigo`.** Sem Pandoc,
sem biblioteca. Nenhuma dependência nova. ~60 linhas, oito casos, sobre uma lista plana
— é exatamente o escopo que o ADR-004 comprou quando escolheu Delta em vez de HTML.

**2. O escape é o coração e precisa de teste por caractere.** Dez caracteres, a barra
invertida tratada primeiro, e a regra separada para URL dentro de `\href`. O teste C
mostra o que acontece se isso estiver errado.

**3. Embutir o bundle SBC em `backend/src/main/resources/latex/sbc/`**, com os três
ajustes obrigatórios no preâmbulo gerado: `inputenc utf8`, `hyperref`, `babel brazil`.
Um `README` na pasta registrando a procedência.

**4. Não compilar PDF no servidor.** Entregar `.zip` com `artigo.tex` + `sbc-template.sty`
+ `sbc.bst` + `referencias.bib` esqueleto, pronto para *Upload Project* no Overleaf.
Poupa 2 GB de infraestrutura, elimina a superfície de ataque, e termina a jornada no
lugar onde artigo científico de verdade é escrito.

**5. Marcar os buracos no próprio `.tex`,** como comentário LaTeX, em vez de escondê-los:

```latex
% TODO: a SBC exige um abstract em ingles de ate 10 linhas.
% A plataforma ainda nao tem etapa que produza este texto.
\begin{abstract}
\end{abstract}

% TODO: preencha referencias.bib com os artigos que voce enviou na Fase 2:
%   - artigo_kitchenham.pdf
%   - revisao_sistematica_2019.pdf
```

Um artigo que o aluno sabe que está incompleto é melhor do que um que parece pronto e
não é. E como o aluno vai abrir o `.tex` no Overleaf de qualquer jeito, o comentário é
lido.

**Se a compilação no servidor for exigida depois**, ela entra sem retrabalho: o `.tex` já
existe e já é validado. Seria acrescentar um passo que chama o `pdflatex` com
`-no-shell-escape`, timeout e diretório descartável. A ordem "primeiro o `.tex`, depois
talvez o PDF" é o que mantém essa porta aberta.

---

## 9. Como os números foram obtidos

Harness descartável em `$CLAUDE_JOB_DIR/tmp/spike`, **fora do repositório**. Node sem
dependência nenhuma para montar o Delta e gerar HTML e LaTeX; Docker para o Pandoc e
para o TeX.

| ferramenta | versão |
|---|---|
| Pandoc | 3.10 (imagem `pandoc/core`, 304 MB) |
| TeX Live | 2026, pdfTeX 3.141592653-2.6-1.40.29 (imagem `ghcr.io/xu-cheng/texlive-small`, 1,81 GB) |
| `titlesec.sty` | baixado da CTAN — não vem no `scheme-small` |

O Delta de teste tem 27 `ops`, 667 caracteres de texto, e exercita os **oito** atributos
da toolbar do ADR-004 mais acentuação, os dez caracteres especiais do TeX e duas
tentativas de injeção (`\input`, `\write18`).

| teste | o que era | resultado |
|---|---|---|
| **A** | preâmbulo SBC **oficial**, sem tocar em nada, + fragmento do Pandoc | falhou: `inputenc latin1`, `\href` indefinido, `\tightlist` indefinido |
| **B** | mesmo template + as três correções + saída do Pandoc **e** do conversor manual, lado a lado | **0 erros**, 1 página, 78.849 bytes |
| **C** | texto do aluno **sem escape**, com `\input{/etc/passwd}` | **exit 0** e o `/etc/passwd` tipografado no PDF |

### O que NÃO foi verificado

1. **Não rodei nada dentro da aplicação.** Não há código de produção neste ADR; o
   conversor manual existe só como protótipo em JavaScript, no harness. A estimativa de
   "~60 linhas" é por analogia com esse protótipo, não com uma implementação Java.
2. **Não testei `bibtex` com o `sbc.bst` de ponta a ponta.** Confirmei que o binário
   existe na imagem e que o `.bst` baixa, mas sem entradas `.bib` reais não havia o que
   compilar. *Como confirmar:* montar um `.bib` com três entradas, rodar
   `pdflatex → bibtex → pdflatex → pdflatex` e conferir se a lista sai no formato SBC.
3. **Não subi o `.zip` no Overleaf.** O caminho recomendado (item 4) tem essa premissa
   não testada: que o Overleaf aceita o projeto com os `.sty` na raiz e compila sem
   ajuste. *Como confirmar:* gerar o `.zip` à mão, subir e compilar.
4. **A medição de tempo é de um documento de uma página**, com uma passada só e sem
   `bibtex`. O número de 4–6 s para um artigo real é extrapolação, não medida.
5. **Não confirmei a licença de redistribuição do `sbc-template.sty`.** O arquivo não
   declara nenhuma. *Como confirmar:* perguntar à SBC, ou checar se alguma conferência
   publica os termos junto do template.
6. **Fonte do template:** usei o espelho `github.com/uefs/sbc-template-latex` e o de
   `sbgames.org`, não o download direto do `sbc.org.br`. Os arquivos batem entre si,
   mas antes de embutir vale baixar do domínio oficial e comparar os hashes.

---

## 10. Consequências, se aprovado

- **Nenhuma dependência nova no `pom.xml`.** `ObjectMapper` já está lá (ADR-004).
- **Nada de novo na VM de deploy.** Nem Pandoc, nem TeX Live. O ADR-003 assume VM com
  volume persistente; nada muda.
- **`SubmissaoFacade` ganha um método** que devolve o Delta achatado em linhas (seção 7).
  É mudança de fronteira de módulo e, pelo CLAUDE.md seção 11, precisa de aprovação
  antes de virar código.
- **O bundle SBC entra no repositório** como recurso versionado (~44 KB).
- **Três decisões de produto ficam abertas** e precisam de resposta antes da Fase 5:
  abstract/resumo/palavras-chave (seção 2), metadado bibliográfico (seção 6), e afiliação
  do aluno para o `\address`.
- **O artigo entregue é um esqueleto compilável, não um artigo pronto.** Isso deve
  aparecer na tela da Fase 5, não só neste documento.

---

## 11. Decisão (2026-11-03)

A exportação foi implementada com o conversor manual da seção 8, itens 1, 2 e 4, e com a
leitura de seções do ADR-014. O template SBC (item 3) não entrou: o `artigo.tex` usa
`\documentclass[12pt,a4paper]{article}` com `inputenc utf8`, `fontenc T1`, `babel brazil`,
`hyperref` e `graphicx`, e o `.zip` traz `artigo.tex`, `referencias.bib`, as figuras em
`imagens/` e um `README.txt`.

A conferência da JC0126 mostrou essa diferença em relação ao que este documento propunha.
Em 03/11/2026 o autor decidiu manter o LaTeX comum: a Fase 5 pede o artigo "exportado em
LaTeX", e nenhum requisito nem a orientação pediram o padrão SBC. O padrão foi proposta
deste estudo, nunca confirmada.

**Por que o template saiu:**

- O `.zip` atual já abre e compila no Overleaf. O aluno que for submeter a um evento
  aplica ali o template exigido, que pode ser o da SBC ou outro.
- O `sbc-template.sty` não declara licença (seção 9, item 5) e precisaria de três
  correções (seção 4) para funcionar com o nosso preâmbulo.
- O formato bibliográfico do `sbc.bst` nunca foi testado de ponta a ponta (seção 9,
  item 2).

**Consequências:**

- Nenhum arquivo da SBC entra no repositório. A seção 10 deixa de valer nesse ponto.
- A HU25 deixa de prometer o padrão SBC e o estilo no pacote.
- Se o padrão SBC for pedido depois, a troca fica no preâmbulo de
  `ExportacaoArtigoService.montarLatex` e nos recursos do `.zip`. O conversor Delta →
  LaTeX não muda.

---

## Fontes

- [uefs/sbc-template-latex — espelho do bundle SBC](https://github.com/uefs/sbc-template-latex)
- [sbgames.org — espelho do template SBC](https://www.sbgames.org/arquivos/Template_SBC/template-latex/)
- [CTAN — caption2 (superseded)](https://ctan.org/pkg/caption2)
- [Debian — caption2.sty em texlive-latex-recommended](https://packages.debian.org/search?searchon=contents&keywords=caption2.sty)
- [Pandoc — releases](https://github.com/jgm/pandoc/releases)
- [Pandoc — instalação e licença](https://pandoc.org/installing.html)
- [EliasBinder/quill-delta-for-Java](https://github.com/EliasBinder/quill-delta-for-Java)
- [htmltolatex — SourceForge, último release em 2010](https://sourceforge.net/projects/htmltolatex/files/)
- [Tectonic — alternativa self-contained ao TeX Live](https://tectonic-typesetting.github.io/en-US/)
