# ADR-017 — Vídeo narrativo no lugar do jogo

- **Status:** aceito, com emenda de 30/11/2026 (JC0132, seção "Emenda" no fim)
- **Data:** 2026-11-23
- **Issue:** JC0131 (#243) · **Requisito:** RF91 (substitui RF16 e RF18)
- **Substitui:** ADR-002 (integração do RPG Paper Maker via iframe)

## Contexto

O jogo em RPG Paper Maker não vai existir: o colega que o desenvolvia saiu do projeto, e a
missão ficou desligada pela chave `MISSAO_HABILITADA` desde a JC0128. Os professores
sugeriram trocar o jogo por um **vídeo narrativo feito com IA**, que conta a mesma
história (a abdução, as cinco fases, a batalha contra Artigon e a volta à Terra), e
aprovaram a troca.

O vídeo foi produzido fora do sistema, na pasta `video-tcc/`: bíblia de personagens,
arte em pixel art, roteiro de 14 cenas e 1min50s, e clipes gerados no Google Flow e
montados no CapCut (PRs #240 a #242).

Decisões do usuário em 23/11/2026:
- **um trecho por fase**, cortado do vídeo único;
- os trechos ficam em **arquivos estáticos**, para ficar mais simples;
- o **epílogo** (a volta à Terra) entra no fim do trecho da Fase 5;
- o vídeo é **opcional**: o aluno assiste e depois faz a fase, e pode pular quando quiser;
- **todo o código do jogo sai**.

## Decisão

1. **A missão de cada fase passa a ser um trecho do vídeo narrativo.** A rota
   `/aluno/fases/:faseId/missao` continua; o miolo da tela troca o palco do jogo por um
   `<video>` com controles. O nome "missão" fica, porque é o termo da narrativa.

   | Fase | Cenas do roteiro | Trecho do vídeo |
   |---|---|---|
   | 1 | 1 a 5 (abdução, chegada à nave, título) | 0:00–0:35 |
   | 2 | 6 (biblioteca) | 0:35–0:45 |
   | 3 | 7 e 8 (metodologia e revisão) | 0:45–1:00 |
   | 4 | 9 (resultados) | 1:00–1:10 |
   | 5 | 10 a 14 (boss, mentor e epílogo) | 1:10–1:50 |

2. **Os trechos são arquivos estáticos do frontend**, escolhidos pela **ordem** da fase:
   `frontend/public/videos/missao-fase-{ordem}.mp4` e a capa `missao-fase-{ordem}.jpg`
   (sem arquivo de legenda, ver a Emenda). É o mesmo critério das medalhas de fase
   (`medalha-da-fase.ts`, `medalha-fase{ordem}.png`).

3. **O vídeo é opcional.** Sem autoplay, porque o navegador bloqueia som automático e o
   aluno escolhe quando assistir. O botão para a produção fica sempre livre, e nada é
   gravado sobre ter assistido: não há "missão concluída", nem no frontend nem no backend.

4. **Legenda em português sempre visível.** O vídeo tem narração falada, e a legenda
   atende o critério 1.2.2 da WCAG 2.1 (legendas em mídia pré-gravada). A legenda veio
   gravada na imagem do vídeo, na montagem do CapCut; por isso não há arquivo `.vtt`
   (Emenda).

5. **O backend não muda.** Ele nunca soube da missão: não há tabela, campo nem rota.

6. **A chave `MISSAO_HABILITADA` continua.** Ficou desligada até os arquivos de vídeo
   entrarem no repositório e foi ligada na JC0132.

## Consequências

- **Exceção ao RNF14** ("conteúdo das fases configurável sem código"): trocar o vídeo de
  uma fase exige trocar o arquivo e publicar o frontend de novo. Aceitamos pelo mesmo
  motivo das medalhas: é mídia produzida uma vez, fora do sistema, e o professor não a
  edita durante o semestre. Textos, etapas, limites, dicas, XP e nomes continuam em banco.
- **Requisitos:** o RF91 entra no lugar do RF16 (jogo embutido) e do RF18 (registrar as
  escolhas da missão), que ficam como substituídos: um vídeo não tem escolhas. O RF17
  (carregamento) e o RF19 (painel de instruções) continuam, aplicados ao vídeo. O RNF04
  passa a valer para o vídeo: começar a tocar em até 5 s.
- **Some o que existia só por causa do jogo:** o palco com botões de janela, o texto
  "integração em validação", a barra "Aguardando conclusão da missão…", os tokens
  `--jc-janela-*`, e o desenho de iframe e `postMessage` do ADR-002. Os tokens
  `--jc-jogo-*` viram `--jc-palco-*`, porque o fundo escuro atrás do vídeo continua.
- **Peso no repositório:** medido na JC0132: cerca de 16 MB (os cinco trechos em 720p
  e as cinco capas). Os originais em 1080p (51 MB) ficam fora do Git, em `video-tcc/`.
  Git LFS fica de fora, para não trazer dependência nova.
- **O epílogo vem antes da escrita da Fase 5:** quem assiste ao trecho vê a volta para
  casa antes de escrever o Resumo e a Conclusão. Aceito para manter um trecho por fase.

## Alternativas descartadas

- **Vídeo inteiro numa tela só**, fora das fases. Perde a ligação da história com cada
  fase.
- **Vídeo por fase guardado no banco**, enviado pelo professor pelo módulo `arquivo`.
  Seguiria o RNF14 à risca, mas pede migration, origem nova de arquivo, rota, tela do
  professor e testes, para uma mídia que não muda durante o semestre.
- **Epílogo numa tela própria**, aberta quando a Fase 5 é aprovada. Fica mais fiel à
  história, mas cria uma tela e uma regra de navegação a mais.
- **Exigir que o aluno assista para liberar a escrita.** O vídeo é ambientação; quem avalia
  a produção continua sendo o professor (regra central do `CLAUDE.md`).

## Emenda — 30/11/2026 (JC0132)

Decisões do usuário ao receber os vídeos prontos:

- **Sem arquivo `.vtt`.** A legenda já vem gravada na imagem (legenda aberta). Uma
  `<track>` ligada mostraria o mesmo texto duas vezes. A legenda aberta continua
  atendendo o critério 1.2.2 da WCAG; o que se perde é poder desligá-la.
- **Os trechos já vieram separados**, um arquivo por fase, com 0:35, 0:10, 0:15, 0:10 e
  0:34. Não houve corte de um vídeo único; só renomear para `missao-fase-{ordem}.mp4`.
- **720p no sistema.** As cópias em `frontend/public/videos/` foram reduzidas de 1080p
  para 1280×720 (H.264, CRF 23, `faststart` para começar a tocar antes de baixar tudo):
  16 MB em vez de 51 MB, a favor do RNF04. O player tem no máximo uns 1040 px de largura.
- **Capa em `.jpg`**, e não `.png`: o primeiro quadro em PNG pesava até 900 KB; em JPG,
  menos de 110 KB. A capa aparece antes do vídeo, então pesa no tempo de abertura.
- **Player próprio, no lugar dos controles do navegador** (proposta A do canvas "Missão
  com vídeo", aprovada em 30/11/2026): o vídeo fica num "monitor da nave" com botão
  grande de assistir, barra de controles nos tokens do sistema e, no fim, só "Assistir
  de novo". Os controles nativos (`controls`) têm a cara de cada navegador e não se
  deixam estilizar de forma portável. Descartadas: biblioteca de player (video.js,
  Plyr), por ser dependência nova; e estilizar `::-webkit-media-controls`, que só vale
  no Chrome.
- **RF19 reescrito:** as instruções da missão deixam de ser um painel lateral e viram a
  linha "O vídeo é opcional" na barra de baixo, para o vídeo ocupar a largura da tela.
- **O último trecho tem o monitor roxo** (`--jc-especial`), como a última fase no mapa.
  Quem diz qual é o último é a quantidade de trechos (`QUANTIDADE_DE_TRECHOS` em
  `video-da-missao.ts`), fixa no código pela mesma exceção ao RNF14 dos arquivos; a API
  da fase não muda.
