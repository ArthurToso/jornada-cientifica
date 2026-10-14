/**
 * A toolbar do editor, num lugar so.
 *
 * Esta lista e a metade visivel de um contrato: a outra metade e
 * ConteudoRico.ATRIBUTOS_PERMITIDOS, no backend. A toolbar restringe o que o aluno
 * consegue CLICAR; so o servidor restringe o que consegue ser GRAVADO. As duas
 * precisam dizer a mesma coisa — se esta lista ganhar um botao que o servidor nao
 * aceita, o aluno formata o texto e o envio e recusado sem explicacao obvia.
 *
 * O que ficou de fora e tao deliberado quanto o que entrou: cor, tamanho de fonte,
 * alinhamento, titulo, imagem e emoji. Num artigo cientifico a formatacao e do
 * template, nao do autor — e cada um desses precisaria de uma traducao para LaTeX
 * que ninguem vai querer manter na Fase 5.
 */
export const TOOLBAR_ACADEMICA = [
  ['bold', 'italic'],
  [{ script: 'sub' }, { script: 'super' }],
  [{ list: 'ordered' }, { list: 'bullet' }],
  ['blockquote', 'link'],
  ['clean'],
];

/**
 * `clean` acima nao e formatacao: e o botao que REMOVE formatacao. Ele nao aparece
 * no Delta gravado e por isso nao tem par no backend.
 */
export const MODULOS_DO_EDITOR = { toolbar: TOOLBAR_ACADEMICA };

/**
 * O que o Quill aceita GRAVAR no Delta, alem do que a toolbar deixa clicar. Sem esta
 * lista, colar texto de outro lugar ou um atalho de teclado (digitar "1. " vira lista)
 * traria formatacao que a toolbar nao oferece. E o espelho de
 * ConteudoRico.ATRIBUTOS_PERMITIDOS, mais `figura`, que e um embed e nao um atributo.
 */
export const FORMATOS_ACADEMICOS = ['bold', 'italic', 'script', 'list', 'blockquote', 'link', 'citacao', 'figura'];

/**
 * Barra reduzida do titulo do artigo (Fase 1). Italico para nome cientifico, negrito,
 * e sub/sobrescrito para formula (CO2, m2). Lista, citacao em bloco, link, citacao de
 * fonte e figura ficam de fora: nada disso cabe num titulo, e dentro do comando title do
 * LaTeX nao ha como representa-los (DeltaParaLatex.converterEmLinha os ignora).
 */
export const TOOLBAR_DO_TITULO = [
  ['bold', 'italic'],
  [{ script: 'sub' }, { script: 'super' }],
  ['clean'],
];

export const FORMATOS_DO_TITULO = ['bold', 'italic', 'script'];

/**
 * Barra da postagem da Comunidade (RF62): negrito, italico, lista e link. Sem sub/
 * sobrescrito, citacao em bloco, citacao de fonte e figura: a postagem e conversa, nao
 * secao de artigo, e nunca vira LaTeX. E o espelho de ATRIBUTOS_PERMITIDOS em
 * ConteudoDaPostagem (backend), que recusa qualquer outro formato e link que nao seja
 * http(s) (JC0061).
 */
export const TOOLBAR_DA_POSTAGEM = [
  ['bold', 'italic'],
  [{ list: 'ordered' }, { list: 'bullet' }],
  ['link'],
  ['clean'],
];

export const MODULOS_DA_POSTAGEM = { toolbar: TOOLBAR_DA_POSTAGEM };

export const FORMATOS_DA_POSTAGEM = ['bold', 'italic', 'list', 'link'];

/**
 * Titulo e uma linha so: o Enter e engolido. O modulo keyboard do Quill registra os
 * atalhos da configuracao ANTES do Enter generico (handleEnter, o que cria o paragrafo
 * novo), e devolver false interrompe a fila. Os Enter padrao que vem antes deste so
 * agem dentro de lista, cabecalho ou bloco de codigo — formatos que o titulo nao
 * aceita (FORMATOS_DO_TITULO). shiftKey: null casa com e sem Shift.
 */
export const MODULOS_DO_TITULO = {
  toolbar: TOOLBAR_DO_TITULO,
  keyboard: {
    bindings: {
      tituloSemQuebraDeLinha: { key: 'Enter', shiftKey: null, handler: () => false },
    },
  },
};
