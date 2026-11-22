# Prompts do Google Flow — vídeo narrativo da Jornada Científica

Um prompt por cena do `roteiro.md`, para o modo **Frames** (imagem como primeiro quadro) do
[Google Flow](https://labs.google/flow) com o modelo **Veo 3.1 Lite**.

## Como usar

1. Crie um projeto no Flow e escolha **Frames**.
2. Em **Add start frame**, envie a imagem da cena. Deixe o quadro final vazio.
3. Selecione **Veo 3.1 Lite**, **16:9**, a duração indicada na cena e **1 saída**. Antes de gerar,
   confira se o custo mostrado é de **10 créditos**: outro modelo ou mais saídas gastam mais.
4. Cole o bloco **Prompt** inteiro. Ele já junta ação, descrição fixa, luz, estilo e som.
   Não há bloco negativo: o que não pode mudar está escrito na forma afirmativa.
5. Confira o clipe pelo item **Confira** da cena. Se passou, baixe em 720p e rode o comando
   de 1080p da própria cena.

Legendas, falas e selos que surgem no fim das fases entram no CapCut, nunca no prompt.

## Limites do plano gratuito

Conferidos na ajuda do Google em 22/11/2026 ([créditos](https://support.google.com/flow/answer/16526234),
[modelos](https://support.google.com/flow/answer/16352836), [perguntas frequentes](https://support.google.com/flow/answer/16353333)):

- 50 créditos por dia, sem acumular: 5 clipes de Veo 3.1 Lite.
- Saída em 720p, com clipes de 4, 6 ou 8 s.
- Das 11h às 14h de Brasília a geração gratuita pode ficar indisponível.
- A marca d'água visível se desliga em **Visible watermarking**, no menu do perfil. A invisível
  (SynthID) permanece.

## Ordem de geração

| Dia | Cenas | Por quê |
|---|---|---|
| 1 | 4, 3, 11, 6, 8 | a 4 calibra; as outras são as de movimento mais arriscado |
| 2 | 1, 2, 5, 7, 9 | começo e fases |
| 3 | 10, 12, 13, 14 | final; sobra 1 clipe para refazer |

Gere a cena 4 sozinha primeiro. Se ela deformar, ajuste antes de gastar os outros créditos.

## Resumo

| # | Cena | Clipe no Flow | Na montagem | Prompt (caracteres) |
|---|---|---|---|---|
| 1 | A caminho de casa | 6 s | 5 s | 1061 |
| 2 | O céu se abre | 6 s | 5 s | 1293 |
| 3 | Artigon chega | 6 s | 5 s | 1640 |
| 4 | A bordo | 8 s | 10 s | 1762 |
| 5 | Fase 1: Aprendiz de Título | 8 s | 10 s | 1364 |
| 6 | Fase 2: Especialista em Introdução e Fundamentação Teórica | 8 s | 10 s | 1764 |
| 7 | Fase 3: Arquiteto de Metodologia | 8 s | 10 s | 1439 |
| 8 | A revisão | 6 s | 5 s | 1433 |
| 9 | Fase 4: Mestre de Resultados | 8 s | 10 s | 1391 |
| 10 | Fase 5: a Boss Fight | 6 s | 5 s | 1697 |
| 11 | A batalha | 8 s | 10 s | 1512 |
| 12 | O mentor | 8 s | 10 s | 1456 |
| 13 | O retorno | 8 s | 10 s | 1133 |
| 14 | Encerramento | 6 s | 5 s | 988 |

---

## Cenas

### Cena 1 — A caminho de casa

- **Imagem (start frame):** `assets/quadros/cena01-a-caminho-de-casa.png`
- **No Flow:** Veo 3.1 Lite, 16:9, 6 s, 1 saída
- **No CapCut:** corte em 5 s
- **Personagens:** Estudante

**Prompt**

```text
Animate this exact 16-bit pixel art game cutscene, starting from the provided frame. Locked-off static camera with fixed framing for the whole clip.

Action: The student takes a few slow steps along the dirt path toward the right, where the small house with the lit window is. Tree canopies sway gently and the stars twinkle. The action finishes by second 4, then the final pose holds still.

The Student: a young gender-neutral chibi pixel art character with a large round head, messy plum-black hair, a straight fringe, a single spiky cowlick pointing up toward the right side of the image, warm light skin, a plain crimson short-sleeve t-shirt, dark-navy jeans and white sneakers with an orange stripe.

Lighting: cool moonlight, calm blue night.

Keep every design, color, size and facial expression from the first frame unless the action says otherwise. Crisp square pixels, flat colors, dithering, dark navy outlines. Small, simple, slow movements. Screens and paper show only abstract lines. All characters are silent.

Sound: crickets and a soft breeze.
```

**Confira:** topete para a direita de quem olha, camiseta vermelha lisa.

**Se a ação deformar o desenho**, troque este trecho do prompt:

```text
takes a few slow steps along the dirt path toward the right, where the small house with the lit window is
```

por este:

```text
stands on the dirt path, breathing softly while the hair moves in the breeze
```

**Para 1080p**, salve o clipe como `cena01.mp4` e rode na pasta dele:

```powershell
ffmpeg -i cena01.mp4 -vf "format=rgb24,scale=320:180:flags=area,scale=1920:1080:flags=neighbor,format=yuv420p" -c:v libx264 -crf 12 -an cena01-1080.mp4
```

---

### Cena 2 — O céu se abre

- **Imagem (start frame):** `assets/quadros/cena02-o-ceu-se-abre.png`
- **No Flow:** Veo 3.1 Lite, 16:9, 6 s, 1 saída
- **No CapCut:** corte em 5 s
- **Personagens:** Estudante, Nave

**Prompt**

```text
Animate this exact 16-bit pixel art game cutscene, starting from the provided frame. Locked-off static camera with fixed framing for the whole clip.

Action: The giant saucer hovers in place while its rim lights blink in sequence. The tractor beam pulses over the surprised student, who rises a few centimeters off the ground. Turquoise sparkles drift upward inside the beam. The action finishes by second 4, then the final pose holds still.

The Student: a young gender-neutral chibi pixel art character with a large round head, messy plum-black hair, a straight fringe, a single spiky cowlick pointing up toward the right side of the image, warm light skin, a plain crimson short-sleeve t-shirt, dark-navy jeans and white sneakers with an orange stripe.
The Mothership: a giant silver-blue pixel art flying saucer with lilac panels, a ring of many small yellow lights and a pale-blue tractor beam with turquoise sparkles.

Lighting: blue-white glow from the beam, dark night around it.

Keep every design, color, size and facial expression from the first frame unless the action says otherwise. Crisp square pixels, flat colors, dithering, dark navy outlines. Small, simple, slow movements. Screens and paper show only abstract lines. All characters are silent.

Sound: a deep spaceship hum.
```

**Confira:** topete para a direita de quem olha, camiseta vermelha lisa; formato de disco, anel de luzes.

**Se a ação deformar o desenho**, troque este trecho do prompt:

```text
rises a few centimeters off the ground
```

por este:

```text
stands still while the cowlick trembles
```

**Para 1080p**, salve o clipe como `cena02.mp4` e rode na pasta dele:

```powershell
ffmpeg -i cena02.mp4 -vf "format=rgb24,scale=320:180:flags=area,scale=1920:1080:flags=neighbor,format=yuv420p" -c:v libx264 -crf 12 -an cena02-1080.mp4
```

---

### Cena 3 — Artigon chega

- **Imagem (start frame):** `assets/quadros/cena03-artigon-chega.png`
- **No Flow:** Veo 3.1 Lite, 16:9, 6 s, 1 saída
- **No CapCut:** corte em 5 s
- **Personagens:** Estudante, Artigon, Nave

**Prompt**

```text
Animate this exact 16-bit pixel art game cutscene, starting from the provided frame. Locked-off static camera with fixed framing for the whole clip.

Action: On the right, Artigon starts in the air inside the tractor beam, descends slowly straight down and lands softly on the path, the robe rippling. On the left, the surprised student stays in place and watches. Turquoise sparkles drift in the beam. The action finishes by second 4, then the final pose holds still.

The Student: a young gender-neutral chibi pixel art character with a large round head, messy plum-black hair, a straight fringe, a single spiky cowlick pointing up toward the right side of the image, warm light skin, a plain crimson short-sleeve t-shirt, dark-navy jeans and white sneakers with an orange stripe.
Artigon: a tall slender green alien scholar in pixel art, much taller than the student, with a pear-shaped head, a crown of seven pointed spikes, five small red spots, gold half-moon glasses, three-fingered hands and a deep-purple robe with a high violet collar and a gold-embroidered hem that always covers the feet.
The Mothership: a giant silver-blue pixel art flying saucer with lilac panels, a ring of many small yellow lights and a pale-blue tractor beam with turquoise sparkles.

Lighting: blue beam light on Artigon, moonlight on the student.

Keep every design, color, size and facial expression from the first frame unless the action says otherwise. Crisp square pixels, flat colors, dithering, dark navy outlines. Small, simple, slow movements. Screens and paper show only abstract lines. All characters are silent.

Sound: a soft shimmering hum.
```

**Confira:** topete para a direita de quem olha, camiseta vermelha lisa; 7 espinhos, óculos, 3 dedos, manto cobrindo os pés; formato de disco, anel de luzes.

**Se a ação deformar o desenho**, troque este trecho do prompt:

```text
descends slowly straight down and lands softly on the path
```

por este:

```text
floats gently in place
```

**Para 1080p**, salve o clipe como `cena03.mp4` e rode na pasta dele:

```powershell
ffmpeg -i cena03.mp4 -vf "format=rgb24,scale=240:135:flags=area,scale=1920:1080:flags=neighbor,format=yuv420p" -c:v libx264 -crf 12 -an cena03-1080.mp4
```

---

### Cena 4 — A bordo

- **Imagem (start frame):** `assets/quadros/cena04-a-bordo.png`
- **No Flow:** Veo 3.1 Lite, 16:9, 8 s, 1 saída
- **No CapCut:** congele o último quadro por 2 s, para fechar 10 s
- **Personagens:** Estudante, Artigon, Piloto

**Prompt**

```text
Animate this exact 16-bit pixel art game cutscene, starting from the provided frame. Locked-off static camera with fixed framing for the whole clip.

Action: On the left, the Pilot bobs gently, antennae wiggling and rim lights blinking. In the middle, the student blinks and breathes softly. On the right, Artigon slowly opens one hand in welcome while three turquoise cards float beside him. Stars drift slowly outside the windows. The action finishes by second 6, then the final pose holds still.

The Student: a young gender-neutral chibi pixel art character with a large round head, messy plum-black hair, a straight fringe, a single spiky cowlick pointing up toward the right side of the image, warm light skin, a plain crimson short-sleeve t-shirt, dark-navy jeans and white sneakers with an orange stripe.
Artigon: a tall slender green alien scholar in pixel art, much taller than the student, with a pear-shaped head, a crown of seven pointed spikes, five small red spots, gold half-moon glasses, three-fingered hands and a deep-purple robe with a high violet collar and a gold-embroidered hem that always covers the feet.
The Pilot: a tiny turquoise pixel art alien sealed inside a small silver-blue flying saucer, only its oval head visible under a clear glass dome, with two short round-tipped antennae and exactly three small lights on the saucer rim.

Lighting: cool interior light from above, turquoise glow from the cards.

Keep every design, color, size and facial expression from the first frame unless the action says otherwise. Crisp square pixels, flat colors, dithering, dark navy outlines. Small, simple, slow movements. Screens and paper show only abstract lines. All characters are silent.

Sound: soft spaceship ambience and quiet beeps.
```

**Confira:** topete para a direita de quem olha, camiseta vermelha lisa; 7 espinhos, óculos, 3 dedos, manto cobrindo os pés; 2 antenas, 3 luzes, corpo dentro do disco.

**Se a ação deformar o desenho**, troque este trecho do prompt:

```text
slowly opens one hand in welcome
```

por este:

```text
gives one small nod
```

**Para 1080p**, salve o clipe como `cena04.mp4` e rode na pasta dele:

```powershell
ffmpeg -i cena04.mp4 -vf "format=rgb24,scale=320:180:flags=area,scale=1920:1080:flags=neighbor,format=yuv420p" -c:v libx264 -crf 12 -an cena04-1080.mp4
```

---

### Cena 5 — Fase 1: Aprendiz de Título

- **Imagem (start frame):** `assets/quadros/cena05-fase1-titulo.png`
- **No Flow:** Veo 3.1 Lite, 16:9, 8 s, 1 saída
- **No CapCut:** congele o último quadro por 2 s, para fechar 10 s
- **Personagens:** Estudante, Piloto

**Prompt**

```text
Animate this exact 16-bit pixel art game cutscene, starting from the provided frame. Locked-off static camera with fixed framing for the whole clip.

Action: The determined student holds the paper still and breathes softly. Behind, the blue horizontal bars on the three monitors light up one by one. On the right, the Pilot bobs and tilts curiously. The top bar on the paper gains a soft yellow glow. The action finishes by second 6, then the final pose holds still.

The Student: a young gender-neutral chibi pixel art character with a large round head, messy plum-black hair, a straight fringe, a single spiky cowlick pointing up toward the right side of the image, warm light skin, a plain crimson short-sleeve t-shirt, dark-navy jeans and white sneakers with an orange stripe.
The Pilot: a tiny turquoise pixel art alien sealed inside a small silver-blue flying saucer, only its oval head visible under a clear glass dome, with two short round-tipped antennae and exactly three small lights on the saucer rim.

Lighting: soft blue glow from the monitors.

Keep every design, color, size and facial expression from the first frame unless the action says otherwise. Crisp square pixels, flat colors, dithering, dark navy outlines. Small, simple, slow movements. Screens and paper show only abstract lines. All characters are silent.

Sound: quiet computer beeps.
```

**Confira:** topete para a direita de quem olha, camiseta vermelha lisa; 2 antenas, 3 luzes, corpo dentro do disco.

**Se a ação deformar o desenho**, troque este trecho do prompt:

```text
The top bar on the paper gains a soft yellow glow.
```

por este:

```text
The paper stays unchanged.
```

**Para 1080p**, salve o clipe como `cena05.mp4` e rode na pasta dele:

```powershell
ffmpeg -i cena05.mp4 -vf "format=rgb24,scale=240:135:flags=area,scale=1920:1080:flags=neighbor,format=yuv420p" -c:v libx264 -crf 12 -an cena05-1080.mp4
```

---

### Cena 6 — Fase 2: Especialista em Introdução e Fundamentação Teórica

- **Imagem (start frame):** `assets/quadros/cena06-fase2-biblioteca.png`
- **No Flow:** Veo 3.1 Lite, 16:9, 8 s, 1 saída
- **No CapCut:** congele o último quadro por 2 s, para fechar 10 s
- **Personagens:** Estudante, Piloto, Artigon

**Prompt**

```text
Animate this exact 16-bit pixel art game cutscene, starting from the provided frame. Locked-off static camera with fixed framing for the whole clip.

Action: In the middle, the Pilot switches off its small beam and tilts toward the bookshelves. Three colorful books slide out of the shelves and float gently above the student, who watches them. The turquoise hologram above the table shimmers. On the right, Artigon observes and gives a tiny nod. The action finishes by second 6, then the final pose holds still.

The Student: a young gender-neutral chibi pixel art character with a large round head, messy plum-black hair, a straight fringe, a single spiky cowlick pointing up toward the right side of the image, warm light skin, a plain crimson short-sleeve t-shirt, dark-navy jeans and white sneakers with an orange stripe.
The Pilot: a tiny turquoise pixel art alien sealed inside a small silver-blue flying saucer, only its oval head visible under a clear glass dome, with two short round-tipped antennae and exactly three small lights on the saucer rim.
Artigon: a tall slender green alien scholar in pixel art, much taller than the student, with a pear-shaped head, a crown of seven pointed spikes, five small red spots, gold half-moon glasses, three-fingered hands and a deep-purple robe with a high violet collar and a gold-embroidered hem that always covers the feet.

Lighting: soft library light, turquoise glow from the hologram.

Keep every design, color, size and facial expression from the first frame unless the action says otherwise. Crisp square pixels, flat colors, dithering, dark navy outlines. Small, simple, slow movements. Screens and paper show only abstract lines. All characters are silent.

Sound: soft page flutters and room ambience.
```

**Confira:** topete para a direita de quem olha, camiseta vermelha lisa; 2 antenas, 3 luzes, corpo dentro do disco; 7 espinhos, óculos, 3 dedos, manto cobrindo os pés.

**Se a ação deformar o desenho**, troque este trecho do prompt:

```text
Three colorful books slide out of the shelves and float gently above the student, who watches them
```

por este:

```text
A few books on the shelves glow softly while the student watches
```

**Para 1080p**, salve o clipe como `cena06.mp4` e rode na pasta dele:

```powershell
ffmpeg -i cena06.mp4 -vf "format=rgb24,scale=320:180:flags=area,scale=1920:1080:flags=neighbor,format=yuv420p" -c:v libx264 -crf 12 -an cena06-1080.mp4
```

---

### Cena 7 — Fase 3: Arquiteto de Metodologia

- **Imagem (start frame):** `assets/quadros/cena07-fase3-metodologia.png`
- **No Flow:** Veo 3.1 Lite, 16:9, 8 s, 1 saída
- **No CapCut:** congele o último quadro por 2 s, para fechar 10 s
- **Personagens:** Estudante, Artigon

**Prompt**

```text
Animate this exact 16-bit pixel art game cutscene, starting from the provided frame. Locked-off static camera with fixed framing for the whole clip.

Action: On the left, the determined student moves the paper slightly toward Artigon. On the right, Artigon leans forward very slightly to read it, then nods slowly. Small bubbles rise inside the three green tubes. The action finishes by second 6, then the final pose holds still.

The Student: a young gender-neutral chibi pixel art character with a large round head, messy plum-black hair, a straight fringe, a single spiky cowlick pointing up toward the right side of the image, warm light skin, a plain crimson short-sleeve t-shirt, dark-navy jeans and white sneakers with an orange stripe.
Artigon: a tall slender green alien scholar in pixel art, much taller than the student, with a pear-shaped head, a crown of seven pointed spikes, five small red spots, gold half-moon glasses, three-fingered hands and a deep-purple robe with a high violet collar and a gold-embroidered hem that always covers the feet.

Lighting: green glow from the tubes, cool ambient light.

Keep every design, color, size and facial expression from the first frame unless the action says otherwise. Crisp square pixels, flat colors, dithering, dark navy outlines. Small, simple, slow movements. Screens and paper show only abstract lines. All characters are silent.

Sound: soft bubbling and a laboratory hum.
```

**Confira:** topete para a direita de quem olha, camiseta vermelha lisa; 7 espinhos, óculos, 3 dedos, manto cobrindo os pés.

**Se a ação deformar o desenho**, troque este trecho do prompt:

```text
leans forward very slightly to read it, then nods slowly
```

por este:

```text
nods once, slowly
```

**Para 1080p**, salve o clipe como `cena07.mp4` e rode na pasta dele:

```powershell
ffmpeg -i cena07.mp4 -vf "format=rgb24,scale=240:135:flags=area,scale=1920:1080:flags=neighbor,format=yuv420p" -c:v libx264 -crf 12 -an cena07-1080.mp4
```

---

### Cena 8 — A revisão

- **Imagem (start frame):** `assets/quadros/cena08-revisao.png`
- **No Flow:** Veo 3.1 Lite, 16:9, 6 s, 1 saída
- **No CapCut:** corte em 5 s
- **Personagens:** Estudante, Artigon

**Prompt**

```text
Animate this exact 16-bit pixel art game cutscene, starting from the provided frame. Locked-off static camera with fixed framing for the whole clip.

Action: The page with red marks floats slowly from the middle toward the student on the left, staying upright and facing the viewer. The student gives one small nod. On the right, Artigon waits calmly with one brow raised. The action finishes by second 4, then the final pose holds still.

The Student: a young gender-neutral chibi pixel art character with a large round head, messy plum-black hair, a straight fringe, a single spiky cowlick pointing up toward the right side of the image, warm light skin, a plain crimson short-sleeve t-shirt, dark-navy jeans and white sneakers with an orange stripe.
Artigon: a tall slender green alien scholar in pixel art, much taller than the student, with a pear-shaped head, a crown of seven pointed spikes, five small red spots, gold half-moon glasses, three-fingered hands and a deep-purple robe with a high violet collar and a gold-embroidered hem that always covers the feet.

Lighting: green glow from the tubes, cool ambient light.

Keep every design, color, size and facial expression from the first frame unless the action says otherwise. Crisp square pixels, flat colors, dithering, dark navy outlines. Small, simple, slow movements. Screens and paper show only abstract lines. All characters are silent.

Sound: a soft paper rustle.
```

**Confira:** topete para a direita de quem olha, camiseta vermelha lisa; 7 espinhos, óculos, 3 dedos, manto cobrindo os pés.

**Se a ação deformar o desenho**, troque este trecho do prompt:

```text
floats slowly from the middle toward the student on the left
```

por este:

```text
bobs gently in place
```

**Para 1080p**, salve o clipe como `cena08.mp4` e rode na pasta dele:

```powershell
ffmpeg -i cena08.mp4 -vf "format=rgb24,scale=240:135:flags=area,scale=1920:1080:flags=neighbor,format=yuv420p" -c:v libx264 -crf 12 -an cena08-1080.mp4
```

---

### Cena 9 — Fase 4: Mestre de Resultados

- **Imagem (start frame):** `assets/quadros/cena09-fase4-resultados.png`
- **No Flow:** Veo 3.1 Lite, 16:9, 8 s, 1 saída
- **No CapCut:** congele o último quadro por 2 s, para fechar 10 s
- **Personagens:** Estudante, Piloto

**Prompt**

```text
Animate this exact 16-bit pixel art game cutscene, starting from the provided frame. Locked-off static camera with fixed framing for the whole clip.

Action: The holographic bars grow a little taller, one by one, as the white line rises. On the left, the happy student makes two small celebration hops. On the right, the Pilot bounces in the air with blinking rim lights. Stars drift outside the arched window. The action finishes by second 6, then the final pose holds still.

The Student: a young gender-neutral chibi pixel art character with a large round head, messy plum-black hair, a straight fringe, a single spiky cowlick pointing up toward the right side of the image, warm light skin, a plain crimson short-sleeve t-shirt, dark-navy jeans and white sneakers with an orange stripe.
The Pilot: a tiny turquoise pixel art alien sealed inside a small silver-blue flying saucer, only its oval head visible under a clear glass dome, with two short round-tipped antennae and exactly three small lights on the saucer rim.

Lighting: turquoise hologram glow, deep space outside.

Keep every design, color, size and facial expression from the first frame unless the action says otherwise. Crisp square pixels, flat colors, dithering, dark navy outlines. Small, simple, slow movements. Screens and paper show only abstract lines. All characters are silent.

Sound: soft electronic data beeps.
```

**Confira:** topete para a direita de quem olha, camiseta vermelha lisa; 2 antenas, 3 luzes, corpo dentro do disco.

**Se a ação deformar o desenho**, troque este trecho do prompt:

```text
makes two small celebration hops
```

por este:

```text
sways gently
```

**Para 1080p**, salve o clipe como `cena09.mp4` e rode na pasta dele:

```powershell
ffmpeg -i cena09.mp4 -vf "format=rgb24,scale=320:180:flags=area,scale=1920:1080:flags=neighbor,format=yuv420p" -c:v libx264 -crf 12 -an cena09-1080.mp4
```

---

### Cena 10 — Fase 5: a Boss Fight

- **Imagem (start frame):** `assets/quadros/cena10-boss-aparece.png`
- **No Flow:** Veo 3.1 Lite, 16:9, 6 s, 1 saída
- **No CapCut:** corte em 5 s
- **Personagens:** Estudante, Artigon, Piloto

**Prompt**

```text
Animate this exact 16-bit pixel art game cutscene, starting from the provided frame. Locked-off static camera with fixed framing for the whole clip.

Action: The purple reactor pulses and its energy rings move upward. In the center, Artigon slowly spreads both arms while the purple glow of his spikes and his yellow eyes pulses. On the far left, the frightened Pilot backs away a little. The student stands firm. The action finishes by second 4, then the final pose holds still.

The Student: a young gender-neutral chibi pixel art character with a large round head, messy plum-black hair, a straight fringe, a single spiky cowlick pointing up toward the right side of the image, warm light skin, a plain crimson short-sleeve t-shirt, dark-navy jeans and white sneakers with an orange stripe.
Artigon: a tall slender green alien scholar in pixel art, much taller than the student, with a pear-shaped head, a crown of seven pointed spikes, five small red spots, gold half-moon glasses, three-fingered hands and a deep-purple robe with a high violet collar and a gold-embroidered hem that always covers the feet.
The Pilot: a tiny turquoise pixel art alien sealed inside a small silver-blue flying saucer, only its oval head visible under a clear glass dome, with two short round-tipped antennae and exactly three small lights on the saucer rim.

Lighting: dramatic purple reactor light.

Keep every design, color, size and facial expression from the first frame unless the action says otherwise. Crisp square pixels, flat colors, dithering, dark navy outlines. Small, simple, slow movements. Screens and paper show only abstract lines. All characters are silent.

Sound: a deep pulsing energy hum.
```

**Confira:** topete para a direita de quem olha, camiseta vermelha lisa; 7 espinhos, óculos, 3 dedos, manto cobrindo os pés; 2 antenas, 3 luzes, corpo dentro do disco.

**Se a ação deformar o desenho**, troque este trecho do prompt:

```text
slowly spreads both arms while the purple glow
```

por este:

```text
stands still while the purple glow
```

**Para 1080p**, salve o clipe como `cena10.mp4` e rode na pasta dele:

```powershell
ffmpeg -i cena10.mp4 -vf "format=rgb24,scale=320:180:flags=area,scale=1920:1080:flags=neighbor,format=yuv420p" -c:v libx264 -crf 12 -an cena10-1080.mp4
```

---

### Cena 11 — A batalha

- **Imagem (start frame):** `assets/quadros/cena11-boss-batalha.png`
- **No Flow:** Veo 3.1 Lite, 16:9, 8 s, 1 saída
- **No CapCut:** congele o último quadro por 2 s, para fechar 10 s
- **Personagens:** Estudante, Artigon

**Prompt**

```text
Animate this exact 16-bit pixel art game cutscene, starting from the provided frame. Locked-off static camera with fixed framing for the whole clip.

Action: The pages with red marks drift in a slow circle around the student. The student lifts the green-bordered manuscript slightly and its green border glows brighter. One by one, the red marks fade from the drifting pages. On the right, Artigon watches, spikes glowing purple. The action finishes by second 6, then the final pose holds still.

The Student: a young gender-neutral chibi pixel art character with a large round head, messy plum-black hair, a straight fringe, a single spiky cowlick pointing up toward the right side of the image, warm light skin, a plain crimson short-sleeve t-shirt, dark-navy jeans and white sneakers with an orange stripe.
Artigon: a tall slender green alien scholar in pixel art, much taller than the student, with a pear-shaped head, a crown of seven pointed spikes, five small red spots, gold half-moon glasses, three-fingered hands and a deep-purple robe with a high violet collar and a gold-embroidered hem that always covers the feet.

Lighting: purple reactor light, green glow from the manuscript.

Keep every design, color, size and facial expression from the first frame unless the action says otherwise. Crisp square pixels, flat colors, dithering, dark navy outlines. Small, simple, slow movements. Screens and paper show only abstract lines. All characters are silent.

Sound: fluttering paper and an energy hum.
```

**Confira:** topete para a direita de quem olha, camiseta vermelha lisa; 7 espinhos, óculos, 3 dedos, manto cobrindo os pés.

**Se a ação deformar o desenho**, troque este trecho do prompt:

```text
One by one, the red marks fade from the drifting pages.
```

por este:

```text
The pages keep drifting slowly.
```

**Para 1080p**, salve o clipe como `cena11.mp4` e rode na pasta dele:

```powershell
ffmpeg -i cena11.mp4 -vf "format=rgb24,scale=320:180:flags=area,scale=1920:1080:flags=neighbor,format=yuv420p" -c:v libx264 -crf 12 -an cena11-1080.mp4
```

---

### Cena 12 — O mentor

- **Imagem (start frame):** `assets/quadros/cena12-o-mentor.png`
- **No Flow:** Veo 3.1 Lite, 16:9, 8 s, 1 saída
- **No CapCut:** congele o último quadro por 2 s, para fechar 10 s
- **Personagens:** Estudante, Artigon

**Prompt**

```text
Animate this exact 16-bit pixel art game cutscene, starting from the provided frame. Locked-off static camera with fixed framing for the whole clip.

Action: The reactor calms and its light softens from purple to lilac. On the right, Artigon keeps his eyes closed in a calm smile and slowly makes a small respectful bow toward the student. On the left, the happy student holds the green-bordered manuscript still. The action finishes by second 6, then the final pose holds still.

The Student: a young gender-neutral chibi pixel art character with a large round head, messy plum-black hair, a straight fringe, a single spiky cowlick pointing up toward the right side of the image, warm light skin, a plain crimson short-sleeve t-shirt, dark-navy jeans and white sneakers with an orange stripe.
Artigon: a tall slender green alien scholar in pixel art, much taller than the student, with a pear-shaped head, a crown of seven pointed spikes, five small red spots, gold half-moon glasses, three-fingered hands and a deep-purple robe with a high violet collar and a gold-embroidered hem that always covers the feet.

Lighting: soft lilac light.

Keep every design, color, size and facial expression from the first frame unless the action says otherwise. Crisp square pixels, flat colors, dithering, dark navy outlines. Small, simple, slow movements. Screens and paper show only abstract lines. All characters are silent.

Sound: an energy hum fading into calm.
```

**Confira:** topete para a direita de quem olha, camiseta vermelha lisa; 7 espinhos, óculos, 3 dedos, manto cobrindo os pés.

**Se a ação deformar o desenho**, troque este trecho do prompt:

```text
slowly makes a small respectful bow toward the student
```

por este:

```text
gives one slow nod
```

**Para 1080p**, salve o clipe como `cena12.mp4` e rode na pasta dele:

```powershell
ffmpeg -i cena12.mp4 -vf "format=rgb24,scale=240:135:flags=area,scale=1920:1080:flags=neighbor,format=yuv420p" -c:v libx264 -crf 12 -an cena12-1080.mp4
```

---

### Cena 13 — O retorno

- **Imagem (start frame):** `assets/quadros/cena13-retorno.png`
- **No Flow:** Veo 3.1 Lite, 16:9, 8 s, 1 saída
- **No CapCut:** congele o último quadro por 2 s, para fechar 10 s
- **Personagens:** Estudante

**Prompt**

```text
Animate this exact 16-bit pixel art game cutscene, starting from the provided frame. Locked-off static camera with fixed framing for the whole clip.

Action: The happy student holds the green-bordered manuscript and breathes softly. The five badges above bob very gently in their arc, always facing the viewer, with small yellow glints. The sun brightens, the clouds drift and the trees sway. The action finishes by second 6, then the final pose holds still.

The Student: a young gender-neutral chibi pixel art character with a large round head, messy plum-black hair, a straight fringe, a single spiky cowlick pointing up toward the right side of the image, warm light skin, a plain crimson short-sleeve t-shirt, dark-navy jeans and white sneakers with an orange stripe.

Lighting: warm golden sunrise from behind.

Keep every design, color, size and facial expression from the first frame unless the action says otherwise. Crisp square pixels, flat colors, dithering, dark navy outlines. Small, simple, slow movements. Screens and paper show only abstract lines. All characters are silent.

Sound: morning birds and a soft breeze.
```

**Confira:** topete para a direita de quem olha, camiseta vermelha lisa.

**Se a ação deformar o desenho**, troque este trecho do prompt:

```text
The five badges above bob very gently in their arc, always facing the viewer, with small yellow glints.
```

por este:

```text
The five badges above stay completely still.
```

**Para 1080p**, salve o clipe como `cena13.mp4` e rode na pasta dele:

```powershell
ffmpeg -i cena13.mp4 -vf "format=rgb24,scale=320:180:flags=area,scale=1920:1080:flags=neighbor,format=yuv420p" -c:v libx264 -crf 12 -an cena13-1080.mp4
```

---

### Cena 14 — Encerramento

- **Imagem (start frame):** `assets/quadros/cena14-encerramento.png`
- **No Flow:** Veo 3.1 Lite, 16:9, 6 s, 1 saída
- **No CapCut:** corte em 5 s
- **Personagens:** Piloto

**Prompt**

```text
Animate this exact 16-bit pixel art game cutscene, starting from the provided frame. Locked-off static camera with fixed framing for the whole clip.

Action: The Pilot wiggles its antennae and blinks its rim lights, then glides smoothly up and out through the top of the frame, leaving a short turquoise trail. The clouds drift slowly. The action finishes by second 4, then the final pose holds still.

The Pilot: a tiny turquoise pixel art alien sealed inside a small silver-blue flying saucer, only its oval head visible under a clear glass dome, with two short round-tipped antennae and exactly three small lights on the saucer rim.

Lighting: warm sunrise light.

Keep every design, color, size and facial expression from the first frame unless the action says otherwise. Crisp square pixels, flat colors, dithering, dark navy outlines. Small, simple, slow movements. Screens and paper show only abstract lines. All characters are silent.

Sound: a cheerful beep and morning ambience.
```

**Confira:** 2 antenas, 3 luzes, corpo dentro do disco.

**Se a ação deformar o desenho**, troque este trecho do prompt:

```text
glides smoothly up and out through the top of the frame, leaving a short turquoise trail
```

por este:

```text
bobs happily in place
```

**Para 1080p**, salve o clipe como `cena14.mp4` e rode na pasta dele:

```powershell
ffmpeg -i cena14.mp4 -vf "format=rgb24,scale=320:180:flags=area,scale=1920:1080:flags=neighbor,format=yuv420p" -c:v libx264 -crf 12 -an cena14-1080.mp4
```

---

## Na montagem

- O comando de 1080p devolve os pixels quadrados e **remove o áudio** do Veo: o som vem do
  roteiro, no CapCut. Ele só funciona bem com a câmera parada e não conserta personagem deformado.
- As cenas 3, 5, 7, 8 e 12 usam uma grade diferente (plano médio). Use sempre o comando da
  própria cena.
- Não acelere, desacelere nem interpole os clipes. Corte ou congele o último quadro.
- Exporte em 1080p e 24 fps.
