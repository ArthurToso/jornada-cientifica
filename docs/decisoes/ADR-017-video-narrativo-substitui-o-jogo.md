# ADR-017 — Vídeo narrativo no lugar do jogo

- **Status:** aceito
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
   `frontend/public/videos/missao-fase-{ordem}.mp4`, a legenda `missao-fase-{ordem}.vtt`
   e a capa `missao-fase-{ordem}.png`. É o mesmo critério das medalhas de fase
   (`medalha-da-fase.ts`, `medalha-fase{ordem}.png`).

3. **O vídeo é opcional.** Sem autoplay, porque o navegador bloqueia som automático e o
   aluno escolhe quando assistir. O botão para a produção fica sempre livre, e nada é
   gravado sobre ter assistido: não há "missão concluída", nem no frontend nem no backend.

4. **Legenda em português ligada por padrão.** O vídeo tem narração falada, e a legenda
   atende o critério 1.2.2 da WCAG 2.1 (legendas em mídia pré-gravada). O texto da
   legenda sai do `video-tcc/roteiro.md`.

5. **O backend não muda.** Ele nunca soube da missão: não há tabela, campo nem rota.

6. **A chave `MISSAO_HABILITADA` continua**, desligada até os arquivos de vídeo entrarem
   no repositório (JC0132). Ligada sem vídeo, a tela mostraria um player vazio.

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
- **Peso no repositório:** cerca de 20 a 30 MB de vídeo, a medir na JC0132. Se pesar
  demais, a qualidade do vídeo baixa; Git LFS fica de fora, para não trazer dependência
  nova.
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
