# ADR-004 — Delta como formato do texto rico

- **Status:** aceito
- **Data:** 2026-09-04
- **Contexto:** Fase 2 (RF21, RF22). Introdução e Fundamentação Teórica passam a ser
  escritas em editor formatado. O que for gravado aqui é o que a Fase 5 vai converter
  em LaTeX — e submissão é imutável (regra 1), então não dá para "corrigir o formato
  depois" sem mexer em produção já entregue.

---

## 1. Decisão

**O conteúdo é guardado como Delta**, o formato nativo do Quill, em `sub_submissao.conteudo`,
com `formato = 'TEXTO_RICO'`. **Fonte única: não guardamos HTML em paralelo.**

## 2. O que é um Delta

Um objeto com uma lista `ops`. Cada op tem um `insert` (texto) e um `attributes`
opcional:

```json
{"ops":[
  {"insert":"Um trecho "},
  {"insert":"em negrito","attributes":{"bold":true}},
  {"insert":"\n"},
  {"insert":"Item da lista"},
  {"insert":"\n","attributes":{"list":"bullet"}}
]}
```

**A armadilha do formato:** formatação de **bloco** (lista, citação) não fica no texto
do parágrafo — fica nos atributos do `\n` que **fecha** o parágrafo. Formatação de
trecho (negrito, itálico) fica no próprio insert de texto. É a convenção mais estranha
do Delta e a que mais confunde quem for escrever o conversor da Fase 5.

## 3. Por que Delta e não HTML

O critério foi qual formato torna a conversão para LaTeX menos dolorosa.

| | Delta | HTML |
|---|---|---|
| estrutura | lista plana | árvore com aninhamento arbitrário |
| conversão para LaTeX | varredura linear | walk recursivo |
| dependência nova | nenhuma (Jackson já está no classpath) | jsoup |
| vocabulário | fechado — só o que a toolbar permite | aberto, na prática |
| risco ao exibir | nenhum: o Quill desenha só o que conhece | XSS armazenado se não sanitizar |

O item que fecha o argumento é o **vocabulário fechado**. Como a toolbar é restrita
(seção 5), o conjunto de atributos que pode aparecer num Delta é finito e conhecido —
o conversor da Fase 5 vira um `switch` de oito casos, não um parser.

O risco de XSS não é hipotético: o professor renderiza, no navegador dele, conteúdo que
o aluno escreveu. Guardar HTML significaria sanitizar em todo lugar que exibisse o
texto, para sempre. Guardar Delta significa nunca ter HTML de aluno para sanitizar.

## 4. Alternativa descartada: guardar os dois

Guardar Delta **e** HTML deixaria a leitura trivial (`innerHTML` direto) mantendo o
Delta para a Fase 5.

Foi descartada porque cria duas representações do mesmo conteúdo dentro de uma entidade
que é imutável por definição: **se elas divergirem, não há regra que diga qual manda.**
E o HTML continuaria precisando de sanitização.

O custo de não ter HTML é real e está pago em um lugar só:
`compartilhado/visualizador-rico/`, um `quill-view` em modo leitura. É por ele que
passam a conversa da etapa, o resultado, o histórico e a tela de parecer.

## 5. A toolbar, e por que ela é curta

| botão | atributo no Delta | LaTeX (Fase 5) |
|---|---|---|
| negrito | `bold` | `\textbf{}` |
| itálico | `italic` | `\textit{}` |
| subscrito | `script: "sub"` | `\textsubscript{}` |
| sobrescrito | `script: "super"` | `\textsuperscript{}` |
| lista numerada | `list: "ordered"` | `enumerate` |
| lista com marcadores | `list: "bullet"` | `itemize` |
| citação em bloco | `blockquote` | `quote` |
| link | `link` | `\href{}{}` |

Fora: **cor de fonte, tamanho de fonte, alinhamento, título, imagem, emoji.** Num artigo
científico a formatação é do template, não do autor. E cada um desses exigiria uma
tradução para LaTeX que ninguém vai querer manter.

`clean` (remover formatação) aparece na toolbar mas não é formatação: não deixa rastro
no Delta e por isso não tem par no backend.

## 6. Duas coisas que essa escolha obrigou

### 6.a. O tamanho conta o texto, não o JSON

`sub_submissao.tamanho_caracteres` era `conteudo.length()`. Sobre um Delta, isso
contaria chaves, aspas e nomes de atributo — e os limites `tamanho_minimo` /
`tamanho_maximo` da etapa virariam ficção.

Passou a ser o comprimento do **texto extraído**
(`ConteudoRico.extrairTextoSimples`). Na verificação em execução, uma Introdução real
gravou `tamanhoCaracteres = 2206` para um JSON de 2379 caracteres.

O frontend aplica o mesmo critério (`quill.getText()`, em `EditorRico`). Se os dois
divergissem, a tela liberaria o botão e o servidor recusaria o envio.

### 6.b. A toolbar restringe a tela; só o servidor restringe o dado

`ConteudoRico.validar` recusa qualquer atributo fora da tabela da seção 5. Sem isso,
uma requisição forjada gravaria um atributo que o conversor da Fase 5 não conhece — e o
problema apareceria lá, em cima de submissão já entregue, que é imutável e não pode ser
corrigida no lugar.

A mesma validação recusa link com esquema `javascript:`, que viraria XSS assim que o
`quill-view` desenhasse o conteúdo na tela do professor.

`compartilhado/editor-rico/toolbar-academica.ts` e `ConteudoRico.ATRIBUTOS_PERMITIDOS`
são as duas metades desse contrato e precisam dizer a mesma coisa.

---

## 7. Consequências

- Dependência nova, aprovada: `ngx-quill@28.0.2` + `quill@2.0.3`. A linha 28 é a que
  casa com Angular 20 — a 31 exige Angular 22, a 29 e a 30 exigem a 21.
- `sub_submissao.formato` (migration V9) guarda o formato na própria submissão, e não
  só na etapa: a etapa é configurável em banco (RNF14), e trocar o `tipo_producao` não
  pode reinterpretar submissão antiga.
- A Fase 5 herda um conversor de escopo conhecido: oito casos, sobre uma lista plana.
- Nenhuma dependência nova no backend — `ObjectMapper` já vem com o Spring Web, e é o
  mesmo bean que serializa as respostas.
