# ADR-011 — Preview interno e exportação autocontida do artigo

- **Status:** aceito
- **Data:** 2026-09-29
- **Issue:** JC0094 (#157)
- **Contexto:** o preview do artigo foi implementado como compilação de PDF no backend. Isso mistura a visualização do aluno com uma ferramenta externa e exige que o ambiente tenha Tectonic instalado.

## Decisão

O preview de cada fase será uma representação HTML do artigo, renderizada dentro do frontend. A API devolve a montagem estruturada até a fase solicitada; o navegador exibe título, autoria, afiliação, seções, texto rico, figuras, legendas e palavras-chave na mesma folha visual do artigo.

A exportação final permanece uma operação separada. O pacote LaTeX para Overleaf é gerado diretamente pelo backend. Quando a plataforma gerar PDF, o compilador ficará dentro do ambiente empacotado do backend/deploy, nunca como instalação manual na máquina do usuário ou do desenvolvedor.

## Consequências

- Abrir o preview não executa processos locais nem depende de Tectonic.
- O preview pode mostrar o conteúdo disponível sem bloquear por etapas ainda não preenchidas.
- O HTML e a exportação usam a mesma montagem de seções e a mesma regra de valor do momento.
- A imagem do artigo precisa ser servida por endpoint autenticado para aparecer no preview.
- A versão PDF deve ser validada no ambiente empacotado antes de ser publicada.

## Alternativas consideradas

- Compilar PDF no computador do usuário: rejeitado porque cria uma instalação obrigatória e acopla a experiência à máquina.
- Usar apenas a impressão do navegador: rejeitado como mecanismo principal porque o resultado depende do navegador e não valida o template final.
- Manter o preview PDF como única visualização: rejeitado porque uma falha de compilação impediria o aluno de acompanhar o artigo.
