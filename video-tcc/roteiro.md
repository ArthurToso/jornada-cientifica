# Roteiro e storyboard — vídeo narrativo da Jornada Científica

**Duração total:** 1min50s (110 s) em 14 cenas.
**Formato:** 1920x1080, 16:9, pixel art 16 bits.
**Personagens e regras visuais:** `personagens.md`. Prompts de cada cena: `prompts-kling.md` (Fase 5).

## Como ler este roteiro

- **Imagem de base** é o primeiro quadro do clipe no Kling (image-to-video). Todas estão em
  `assets/quadros/`, já compostas com cenário, personagens e objetos. Gere de novo com
  `python video-tcc/fonte/quadros.py` se mexer em algum asset.
- **Plano aberto** mostra a cena inteira (pixel de 6x6). **Plano médio** é um zoom na
  mesma cena (pixel de 8x8), usado nas cenas com diálogo, para o rosto ter detalhe.
- **Duração** é a do clipe do Kling (5 ou 10 s). A narração cabe nela com folga, numa
  leitura calma: cerca de 2,3 palavras por segundo.
- **Na tela (CapCut)** é tudo o que entra na edição, por cima do clipe: legendas, caixa de
  diálogo, selos. Texto nunca vai para o Kling, que deforma letras.

## Arco da história (Jornada do Herói)

| Estágio | Cenas |
|---|---|
| Mundo comum | 1 |
| Chamado à aventura | 2, 3 |
| Travessia e mentor | 4 |
| Provações | 5 a 9 (as quatro primeiras fases e a revisão) |
| Provação suprema | 10, 11 (Boss Fight) |
| Recompensa e revelação | 12 |
| Retorno com o elixir | 13, 14 |

## Visão geral

| # | Duração | Início | Imagem de base | Plano | Resumo |
|---|---|---|---|---|---|
| 1 | 5 s | 0:00 | `cena01-a-caminho-de-casa.png` | aberto | Estudante voltando para casa à noite |
| 2 | 5 s | 0:05 | `cena02-o-ceu-se-abre.png` | aberto | A nave aparece e o feixe cai sobre o estudante |
| 3 | 5 s | 0:10 | `cena03-artigon-chega.png` | médio | Artigon desce pelo feixe e chama o estudante |
| 4 | 10 s | 0:15 | `cena04-a-bordo.png` | aberto | Na ponte de comando: Artigon, o Piloto e a regra do jogo |
| 5 | 10 s | 0:25 | `cena05-fase1-titulo.png` | médio | Fase 1, Aprendiz de Título |
| 6 | 10 s | 0:35 | `cena06-fase2-biblioteca.png` | aberto | Fase 2, Especialista em Introdução e Fundamentação Teórica |
| 7 | 10 s | 0:45 | `cena07-fase3-metodologia.png` | médio | Fase 3, Arquiteto de Metodologia |
| 8 | 5 s | 0:55 | `cena08-revisao.png` | médio | A revisão: versão volta comentada |
| 9 | 10 s | 1:00 | `cena09-fase4-resultados.png` | aberto | Fase 4, Mestre de Resultados |
| 10 | 5 s | 1:10 | `cena10-boss-aparece.png` | aberto | Fase 5: Artigon se revela o chefe final |
| 11 | 10 s | 1:15 | `cena11-boss-batalha.png` | aberto | A batalha: críticas contra seções do artigo |
| 12 | 10 s | 1:25 | `cena12-o-mentor.png` | médio | Artigon sorri: era o teste de um mentor |
| 13 | 10 s | 1:35 | `cena13-retorno.png` | aberto | De volta à Terra, ao amanhecer, com o artigo e os selos |
| 14 | 5 s | 1:45 | `cena14-encerramento.png` | aberto | O Piloto se despede; título "Jornada Científica" |

---

## Cenas

### Cena 1 — A caminho de casa
- **Duração:** 5 s (0:00–0:05) · **Plano:** aberto
- **Imagem de base:** `assets/quadros/cena01-a-caminho-de-casa.png`
- **Na tela:** noite estrelada no jardim. O Estudante, em 3/4, caminha devagar pelo caminho
  de terra em direção à casa com a janela acesa. As copas balançam de leve; estrelas piscam.
  Câmera parada, ou um avanço lento (*push-in*).
- **Narração:** "Mais uma noite voltando para casa, com um artigo inteiro por escrever."
- **Na tela (CapCut):** nenhum texto. Entrada em *fade* do preto.
- **Som:** grilos, vento leve; música chiptune calma começa baixa.

### Cena 2 — O céu se abre
- **Duração:** 5 s (0:05–0:10) · **Plano:** aberto
- **Imagem de base:** `assets/quadros/cena02-o-ceu-se-abre.png`
- **Na tela:** a nave do Artigon paira sobre o jardim, com as luzes da borda girando. O
  feixe azul-claro pulsa sobre o Estudante (expressão de surpresa), que começa a flutuar
  alguns centímetros. Faíscas turquesa sobem pelo feixe. Leve tremor de câmera.
- **Narração:** "Até que o céu se abriu."
- **Na tela (CapCut):** nenhum texto.
- **Som:** zumbido grave da nave subindo; a música para de repente.

### Cena 3 — Artigon chega
- **Duração:** 5 s (0:10–0:15) · **Plano:** médio
- **Imagem de base:** `assets/quadros/cena03-artigon-chega.png`
- **Na tela:** Artigon, sereno, desce pelo feixe até tocar o chão; o manto ondula. Ele
  inclina a cabeça na direção do Estudante, que continua surpreso.
- **Narração:** nenhuma (fala do Artigon na caixa de diálogo).
- **Na tela (CapCut):** `objetos/caixa-de-dialogo-artigon.png` por cima do clipe, com o
  nome **Artigon, o Arquivista** na aba e o texto, digitado letra a letra (efeito
  máquina de escrever): *"Olá, ser humano... Viemos te buscar para uma Jornada
  Científica!"* (fala original do jogo).
- **Som:** "bip" de texto do jogo a cada letra.

### Cena 4 — A bordo
- **Duração:** 10 s (0:15–0:25) · **Plano:** aberto
- **Imagem de base:** `assets/quadros/cena04-a-bordo.png`
- **Na tela:** ponte de comando. O Piloto aparece flutuando ao lado do Estudante,
  balançando as antenas. Artigon, à direita, faz um gesto de boas-vindas; as três fichas
  turquesa giram em volta da mão dele. Pelas janelas, o espaço passa devagar.
- **Narração (a partir de 0:17):** "Artigon, o Arquivista, guarda todos os artigos já
  escritos. A regra: só volta para casa quem escrever o seu."
- **Na tela (CapCut):** nos 2 primeiros segundos, caixa de diálogo com *"Seja bem-vindo à
  espaçonave!"* (fala original do jogo). Depois a caixa sai e entra a narração.
- **Som:** ambiente de nave (zumbido suave, bipes dos consoles); música de aventura entra.

### Cena 5 — Fase 1: Aprendiz de Título
- **Duração:** 10 s (0:25–0:35) · **Plano:** médio
- **Imagem de base:** `assets/quadros/cena05-fase1-titulo.png`
- **Na tela:** o Estudante, determinado, segura a folha do artigo diante dos monitores.
  Linhas de texto acendem uma a uma nos monitores atrás dele. O Piloto acompanha,
  curioso. Nos 2 segundos finais, a primeira linha da folha brilha.
- **Narração:** "Fase um, Aprendiz de Título. Antes de tudo, dizer em poucas palavras do
  que trata a pesquisa."
- **Na tela (CapCut):** legenda no topo: **FASE 1 · Aprendiz de Título**. No fim, o selo
  `objetos/selo-fase1.png` surge girando no canto superior direito com um brilho amarelo,
  com o rótulo "+ selo".
- **Som:** "plim" de conquista quando o selo aparece.

### Cena 6 — Fase 2: Especialista em Introdução e Fundamentação Teórica
- **Duração:** 10 s (0:35–0:45) · **Plano:** aberto
- **Imagem de base:** `assets/quadros/cena06-fase2-biblioteca.png`
- **Na tela:** biblioteca da nave. O Piloto aponta as estantes com o feixe turquesa; três a
  cinco livros saem flutuando das prateleiras até o Estudante. O livro holográfico da mesa
  gira. Artigon observa ao fundo, avaliador.
- **Narração:** "Fase dois, na biblioteca: ler quem veio antes. De três a cinco artigos
  sustentam a Introdução e a Fundamentação Teórica."
- **Na tela (CapCut):** **FASE 2 · Especialista em Introdução e Fundamentação Teórica**; no fim,
  `selo-fase2.png`.
- **Som:** páginas virando; "plim".

### Cena 7 — Fase 3: Arquiteto de Metodologia
- **Duração:** 10 s (0:45–0:55) · **Plano:** médio
- **Imagem de base:** `assets/quadros/cena07-fase3-metodologia.png`
- **Na tela:** laboratório. Os tubos verdes borbulham. O Estudante, determinado, estende a
  folha para Artigon, que se inclina para ler por cima dos óculos de meia-lua.
- **Narração:** "Fase três, Arquiteto de Metodologia: planejar, passo a passo, como a
  pesquisa vai ser feita."
- **Na tela (CapCut):** **FASE 3 · Arquiteto de Metodologia**. Sem selo ainda: ele só vem
  depois da revisão (cena 8).
- **Som:** borbulhas, máquinas do laboratório.

### Cena 8 — A revisão
- **Duração:** 5 s (0:55–1:00) · **Plano:** médio
- **Imagem de base:** `assets/quadros/cena08-revisao.png`
- **Na tela:** a folha volta flutuando, com marcas vermelhas. O Estudante se surpreende e,
  em seguida, assente. Artigon ergue a sobrancelha, à espera da nova versão.
- **Narração:** "Cada versão volta comentada. Cada revisão deixa o texto mais forte."
- **Na tela (CapCut):** no fim, corte rápido para a folha com borda verde
  (`objetos/artigo-aprovado.png`) e o `selo-fase3.png`. É o retrato do fluxo da
  plataforma: enviar, receber a avaliação, revisar, ser aprovado.
- **Som:** papel amassando; depois o "plim".

### Cena 9 — Fase 4: Mestre de Resultados
- **Duração:** 10 s (1:00–1:10) · **Plano:** aberto
- **Imagem de base:** `assets/quadros/cena09-fase4-resultados.png`
- **Na tela:** observatório de dados. As barras do gráfico holográfico crescem e a linha
  sobe. O Estudante comemora; o Piloto gira em volta de si, com as luzes piscando.
- **Narração:** "Fase quatro, Mestre de Resultados: transformar dados em evidências,
  gráfico por gráfico."
- **Na tela (CapCut):** **FASE 4 · Mestre de Resultados**; no fim, `selo-fase4.png`.
- **Som:** bipes de dados; "plim". A música sobe para a tensão do chefe.

### Cena 10 — A Boss Fight
- **Duração:** 5 s (1:10–1:15) · **Plano:** aberto
- **Imagem de base:** `assets/quadros/cena10-boss-aparece.png`
- **Na tela:** núcleo da nave. O reator pulsa em roxo. Artigon, ameaçador, abre os braços;
  os espinhos acendem e os olhos amarelos brilham. O Piloto recua para trás do Estudante,
  que se firma.
- **Narração:** "Então veio a Fase cinco: a Boss Fight."
- **Na tela (CapCut):** **FASE 5 · Boss Fight: O Criador de Artigos**, em roxo
  (`#7C3AED`), com tremor rápido no texto.
- **Som:** batida grave; música de chefe chiptune.

### Cena 11 — A batalha
- **Duração:** 10 s (1:15–1:25) · **Plano:** aberto
- **Imagem de base:** `assets/quadros/cena11-boss-batalha.png`
- **Na tela:** páginas de crítica giram em redemoinho em volta do Estudante. Ele levanta o
  artigo, e cada página que toca o artigo se transforma: a marca vermelha some e a folha
  se junta ao maço com borda verde. O artigo cresce e brilha cada vez mais.
- **Narração:** "Críticas de todos os lados. Resumo, Conclusão, edição final: cada crítica
  respondida virou uma seção mais forte."
- **Na tela (CapCut):** rótulos rápidos aparecendo no artigo, um a cada 2 s: **Resumo**,
  **Conclusão**, **Edição final**, **LaTeX**.
- **Som:** "golpes" de papel; cada seção encaixada com um acorde.

### Cena 12 — O mentor
- **Duração:** 10 s (1:25–1:35) · **Plano:** médio
- **Imagem de base:** `assets/quadros/cena12-o-mentor.png`
- **Na tela:** o reator se acalma e passa de roxo a lilás. Artigon apaga o brilho dos
  espinhos, fecha os olhos num sorriso e faz uma reverência lenta ao Estudante, que sorri
  segurando o artigo aprovado.
- **Narração:** "E o Arquivista sorriu. Nunca foi uma batalha contra ele: era o teste de
  um mentor."
- **Na tela (CapCut):** no fim, `selo-fase5.png` (o hexágono dourado) desce até o centro.
- **Som:** a música de chefe se resolve num acorde maior; "plim" mais longo.

### Cena 13 — O retorno
- **Duração:** 10 s (1:35–1:45) · **Plano:** aberto
- **Imagem de base:** `assets/quadros/cena13-retorno.png`
- **Na tela:** o mesmo jardim da cena 1, agora ao amanhecer. O Estudante, feliz, segura o
  artigo aprovado; os cinco selos giram em arco acima dele e brilham. O sol sobe atrás da
  casa e as nuvens se movem devagar.
- **Narração:** "De volta à Terra, ao amanhecer: o artigo pronto nas mãos e cinco
  conquistas que ninguém tira."
- **Na tela (CapCut):** nenhum texto além da narração.
- **Som:** passarinhos; o tema calmo da cena 1 volta, agora completo.

### Cena 14 — Encerramento
- **Duração:** 5 s (1:45–1:50) · **Plano:** aberto
- **Imagem de base:** `assets/quadros/cena14-encerramento.png`
- **Na tela:** o Piloto acena (antenas balançando, luzes piscando), dá um giro e sobe para o
  céu, deixando um rastro turquesa.
- **Narração:** "Jornada Científica: escrever ciência é uma aventura, e ninguém escreve
  sozinho."
- **Na tela (CapCut):** título **Jornada Científica** centralizado (Nunito Black, branco
  com contorno `#0B1533`); embaixo, "TCC · TADS/UFPR". *Fade* para o preto.
- **Som:** acorde final da música.

---

## Notas de produção

1. **Grave a narração primeiro.** Ela define o corte; os clipes do Kling se ajustam a ela
   (corte o excesso, nunca acelere o clipe: acelerar borra os pixels).
2. **Ordem de geração no Kling:** comece pela cena 4, que tem os três personagens, para
   calibrar o prompt negativo. Se ela sair consistente, o resto segue o mesmo molde.
3. **Selos e caixa de diálogo** são PNGs transparentes (`assets/objetos/`): entram no
   CapCut como sobreposição, nunca no Kling.
4. **Legendas das fases:** fonte Nunito (a da plataforma), em caixa alta com o número em
   turquesa `#5EEAD4`. Na Fase 5, roxo `#7C3AED`.
5. **Música e efeitos:** use a biblioteca livre de direitos do CapCut (busque "chiptune",
   "8-bit", "retro game"). Evite trilhas de jogos conhecidos.
6. **Fala do Artigon:** só em caixa de diálogo, como no jogo. Quem fala em voz é só o
   narrador, o que poupa uma segunda voz.
