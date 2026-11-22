# Prompts do Kling — vídeo narrativo da Jornada Científica

Um conjunto de prompts por cena do `roteiro.md`. Modo **image-to-video**, com a imagem de base de `assets/quadros/`.

## Como usar

1. **Imagem:** envie a imagem de base da cena (1920x1080, já composta).
2. **Prompt:** cole o bloco **Movimento** e, logo depois, o bloco **Descrição fixa** da mesma cena. Não edite a descrição: ela é igual em todas as cenas e vem de `personagens.md`.
3. **Negative prompt:** cole o bloco **Negativo** da cena.
4. **Duração:** a indicada (5 ou 10 s), a mesma do roteiro.
5. **Configuração recomendada:**
   - modo de maior qualidade (Professional, ou o equivalente na sua versão);
   - controle **Creativity × Relevance** puxado para relevância (cerca de 0,7 a 0,8): quanto mais relevância, menos o Kling inventa;
   - se a sua versão tiver controle de câmera, use **Static** nas cenas marcadas como "static";
   - gere 2 ou 3 variações por cena e fique com a que mantém melhor a seção "NUNCA muda" da bíblia.
6. **Comece pela cena 4**, que tem os três personagens, para calibrar. Se a grade de pixels borrar:
   - aumente a relevância;
   - corte verbos do bloco Movimento (menos ação, menos deformação);
   - deixe a câmera parada.

**Texto, legendas, caixa de diálogo e selos não entram no Kling.** Eles vão por cima, no CapCut (ver `roteiro.md`). Se um clipe vier com letras ou números, descarte-o.

## Blocos comuns

O estilo já está no fim de cada bloco Movimento, e o negativo comum já está em cada bloco Negativo. Ficam aqui só como referência.

**Estilo**

```text
Style: 16-bit retro pixel art game cutscene, crisp hard-edged square pixels, limited color palette, flat colors with dithering, dark navy pixel outlines. The pixel grid stays sharp in every frame; characters, colors and background keep exactly the design of the first frame. Small, simple movements.
```

**Negativo comum**

```text
blurry, motion blur, soft focus, smooth gradients, anti-aliasing, painterly, high-detail illustration, 3D render, CGI, realistic, photorealistic, anime, watercolor, style change, distorted pixel grid, melting, morphing, flickering, color shift, face change, changing hairstyle, changing outfit, new characters, duplicate characters, extra limbs, extra fingers, deformed hands, text, letters, subtitles, watermark, logo, zoom out, new objects appearing
```

**Negativo por personagem** (somado ao comum, conforme quem aparece):

| Personagem | Acréscimo |
|---|---|
| Estudante | student wearing glasses, backpack, jacket, hat, beard, makeup, earrings, printed t-shirt, logo on shirt, blonde hair, long hair, shirt color change, cowlick on the other side |
| Artigon | Artigon with five or four fingers, Artigon with gray, blue or turquoise skin, visible feet under the robe, Artigon without glasses, armor, weapon, horns, wings, fangs, monster, extra spikes, fewer spikes |
| Piloto | green pilot alien, pilot body outside the saucer, arms or legs on the pilot, more than three rim lights on the small saucer, extra antennae, small saucer growing |
| Nave | saucer changing shape, extra domes |

## Resumo

| # | Cena | Duração | Imagem de base | Personagens | Prompt (car.) | Negativo (car.) |
|---|---|---|---|---|---|---|
| 1 | A caminho de casa | 5 s | `cena01-a-caminho-de-casa.png` | Estudante | 1161 | 627 |
| 2 | O céu se abre | 5 s | `cena02-o-ceu-se-abre.png` | Estudante, Nave | 1473 | 663 |
| 3 | Artigon chega | 5 s | `cena03-artigon-chega.png` | Estudante, Artigon, Nave | 2093 | 868 |
| 4 | A bordo | 10 s | `cena04-a-bordo.png` | Estudante, Artigon, Piloto | 2318 | 995 |
| 5 | Fase 1: Aprendiz de Título | 10 s | `cena05-fase1-titulo.png` | Estudante, Piloto | 1567 | 790 |
| 6 | Fase 2: Especialista em Introdução e Fundamentação Teórica | 10 s | `cena06-fase2-biblioteca.png` | Estudante, Piloto, Artigon | 2277 | 995 |
| 7 | Fase 3: Arquiteto de Metodologia | 10 s | `cena07-fase3-metodologia.png` | Estudante, Artigon | 1785 | 832 |
| 8 | A revisão | 5 s | `cena08-revisao.png` | Estudante, Artigon | 1739 | 832 |
| 9 | Fase 4: Mestre de Resultados | 10 s | `cena09-fase4-resultados.png` | Estudante, Piloto | 1597 | 790 |
| 10 | Fase 5: a Boss Fight | 5 s | `cena10-boss-aparece.png` | Estudante, Artigon, Piloto | 2262 | 995 |
| 11 | A batalha | 10 s | `cena11-boss-batalha.png` | Estudante, Artigon | 1827 | 832 |
| 12 | O mentor | 10 s | `cena12-o-mentor.png` | Estudante, Artigon | 1815 | 832 |
| 13 | O retorno | 10 s | `cena13-retorno.png` | Estudante | 1203 | 627 |
| 14 | Encerramento | 5 s | `cena14-encerramento.png` | Piloto | 955 | 614 |

Todos os prompts cabem no limite de cerca de 2.500 caracteres por campo do Kling. A contagem já soma Movimento + Descrição fixa.

---

## Cenas

### Cena 1 — A caminho de casa

- **Duração:** 5 s
- **Imagem de base:** `assets/quadros/cena01-a-caminho-de-casa.png`
- **Personagens:** Estudante

**Movimento** (ação, câmera, luz)

```text
The student walks slowly along the dirt path toward the small house with the lit window, with a gentle walking bob and arms swinging slightly. Tree canopies sway softly in the night breeze, stars twinkle, the moon glows. Camera: static wide shot with a very slow push-in. Lighting: cool moonlight from the upper right, calm blue night ambience. Style: 16-bit retro pixel art game cutscene, crisp hard-edged square pixels, limited color palette, flat colors with dithering, dark navy pixel outlines. The pixel grid stays sharp in every frame; characters, colors and background keep exactly the design of the first frame. Small, simple movements.
```

**Descrição fixa** (da bíblia, não editar)

```text
A young gender-neutral student, 16-bit pixel art character sprite, chibi proportions (about 2.7 heads tall), large round head, voluminous dark plum-black messy hair (#2A2433) with a straight fringe covering the forehead to the eyebrows and a single spiky cowlick pointing up-left, warm light skin (#F1C6A4), big dark-brown eyes, plain crimson short-sleeve crew-neck t-shirt (#C8323C) with no logo, straight dark-navy jeans (#24325E), white sneakers with an orange side stripe (#FB923C), dark navy outline (#0B1533).
```

**Negativo**

```text
blurry, motion blur, soft focus, smooth gradients, anti-aliasing, painterly, high-detail illustration, 3D render, CGI, realistic, photorealistic, anime, watercolor, style change, distorted pixel grid, melting, morphing, flickering, color shift, face change, changing hairstyle, changing outfit, new characters, duplicate characters, extra limbs, extra fingers, deformed hands, text, letters, subtitles, watermark, logo, zoom out, new objects appearing, student wearing glasses, backpack, jacket, hat, beard, makeup, earrings, printed t-shirt, logo on shirt, blonde hair, long hair, shirt color change, cowlick on the other side
```

---

### Cena 2 — O céu se abre

- **Duração:** 5 s
- **Imagem de base:** `assets/quadros/cena02-o-ceu-se-abre.png`
- **Personagens:** Estudante, Nave

**Movimento** (ação, câmera, luz)

```text
The giant flying saucer hovers above the garden, its rim lights blinking in sequence. The pale-blue tractor beam pulses and brightens over the surprised student, who looks up and starts to float a few centimeters off the ground. Turquoise sparkles rise inside the beam. Camera: static wide shot with a light camera shake. Lighting: bright blue-white glow from the beam, dark night around it. Style: 16-bit retro pixel art game cutscene, crisp hard-edged square pixels, limited color palette, flat colors with dithering, dark navy pixel outlines. The pixel grid stays sharp in every frame; characters, colors and background keep exactly the design of the first frame. Small, simple movements.
```

**Descrição fixa** (da bíblia, não editar)

```text
A young gender-neutral student, 16-bit pixel art character sprite, chibi proportions (about 2.7 heads tall), large round head, voluminous dark plum-black messy hair (#2A2433) with a straight fringe covering the forehead to the eyebrows and a single spiky cowlick pointing up-left, warm light skin (#F1C6A4), big dark-brown eyes, plain crimson short-sleeve crew-neck t-shirt (#C8323C) with no logo, straight dark-navy jeans (#24325E), white sneakers with an orange side stripe (#FB923C), dark navy outline (#0B1533).

16-bit pixel art sprite of a giant classic flying saucer with a glowing purple-lit glass dome, silver-blue hull (#C7D3F2) with lilac panels (#9B7FD4), a ring of warm yellow lights along the rim, emitting a pale blue tractor beam (#93C5FD) with turquoise sparkles.
```

**Negativo**

```text
blurry, motion blur, soft focus, smooth gradients, anti-aliasing, painterly, high-detail illustration, 3D render, CGI, realistic, photorealistic, anime, watercolor, style change, distorted pixel grid, melting, morphing, flickering, color shift, face change, changing hairstyle, changing outfit, new characters, duplicate characters, extra limbs, extra fingers, deformed hands, text, letters, subtitles, watermark, logo, zoom out, new objects appearing, student wearing glasses, backpack, jacket, hat, beard, makeup, earrings, printed t-shirt, logo on shirt, blonde hair, long hair, shirt color change, cowlick on the other side, saucer changing shape, extra domes
```

> **Se der errado:** Se o Kling fizer o estudante subir demais ou sair do quadro, troque "starts to float a few centimeters off the ground" por "stands still, hair blown upward by the beam".

---

### Cena 3 — Artigon chega

- **Duração:** 5 s
- **Imagem de base:** `assets/quadros/cena03-artigon-chega.png`
- **Personagens:** Estudante, Artigon, Nave

**Movimento** (ação, câmera, luz)

```text
Artigon descends slowly through the tractor beam and lands softly on the path, his long purple robe rippling. He tilts his head toward the student and raises one three-fingered hand in greeting. The surprised student takes a small step back. Turquoise sparkles drift in the beam. Camera: static medium shot. Lighting: blue beam light on Artigon, moonlight on the student. Style: 16-bit retro pixel art game cutscene, crisp hard-edged square pixels, limited color palette, flat colors with dithering, dark navy pixel outlines. The pixel grid stays sharp in every frame; characters, colors and background keep exactly the design of the first frame. Small, simple movements.
```

**Descrição fixa** (da bíblia, não editar)

```text
A young gender-neutral student, 16-bit pixel art character sprite, chibi proportions (about 2.7 heads tall), large round head, voluminous dark plum-black messy hair (#2A2433) with a straight fringe covering the forehead to the eyebrows and a single spiky cowlick pointing up-left, warm light skin (#F1C6A4), big dark-brown eyes, plain crimson short-sleeve crew-neck t-shirt (#C8323C) with no logo, straight dark-navy jeans (#24325E), white sneakers with an orange side stripe (#FB923C), dark navy outline (#0B1533).

Artigon the Archivist, a tall slender green alien scholar, 16-bit pixel art character sprite, 1.6 times taller than the student, large pear-shaped head wider at the top, a crown of seven ochre-brown spikes with pale tips (#B07A3A, #E8C07A) with the center one tallest, smooth green skin (#5BAE5F), five small red spots (two on each cheek, one on the forehead), half-closed almond eyes with yellow irises, small gold half-moon reading glasses, three-fingered hands, a floor-length deep-purple robe (#2E1065) with a high V collar, violet trim (#7C3AED) and a hem embroidered with gold lines, feet never visible, dark navy outline (#0B1533).

16-bit pixel art sprite of a giant classic flying saucer with a glowing purple-lit glass dome, silver-blue hull (#C7D3F2) with lilac panels (#9B7FD4), a ring of warm yellow lights along the rim, emitting a pale blue tractor beam (#93C5FD) with turquoise sparkles.
```

**Negativo**

```text
blurry, motion blur, soft focus, smooth gradients, anti-aliasing, painterly, high-detail illustration, 3D render, CGI, realistic, photorealistic, anime, watercolor, style change, distorted pixel grid, melting, morphing, flickering, color shift, face change, changing hairstyle, changing outfit, new characters, duplicate characters, extra limbs, extra fingers, deformed hands, text, letters, subtitles, watermark, logo, zoom out, new objects appearing, student wearing glasses, backpack, jacket, hat, beard, makeup, earrings, printed t-shirt, logo on shirt, blonde hair, long hair, shirt color change, cowlick on the other side, Artigon with five or four fingers, Artigon with gray, blue or turquoise skin, visible feet under the robe, Artigon without glasses, armor, weapon, horns, wings, fangs, monster, extra spikes, fewer spikes, saucer changing shape, extra domes
```

> **Se der errado:** Dois personagens entrando em contato numa cena curta: gere 3 variações e escolha a que mantém os 7 espinhos e o manto até o chão.

---

### Cena 4 — A bordo

- **Duração:** 10 s
- **Imagem de base:** `assets/quadros/cena04-a-bordo.png`
- **Personagens:** Estudante, Artigon, Piloto

**Movimento** (ação, câmera, luz)

```text
Inside the lilac spaceship bridge. The Pilot's saucer bobs gently next to the student, its antennae wiggling and its three rim lights blinking. Artigon opens one arm in a welcoming gesture while three glowing turquoise cards orbit slowly around his hand. Stars and nebula drift slowly past the windows, the monitor screens flicker softly. Camera: static wide shot with a very slow push-in. Lighting: cool interior light from above, turquoise rim light. Style: 16-bit retro pixel art game cutscene, crisp hard-edged square pixels, limited color palette, flat colors with dithering, dark navy pixel outlines. The pixel grid stays sharp in every frame; characters, colors and background keep exactly the design of the first frame. Small, simple movements.
```

**Descrição fixa** (da bíblia, não editar)

```text
A young gender-neutral student, 16-bit pixel art character sprite, chibi proportions (about 2.7 heads tall), large round head, voluminous dark plum-black messy hair (#2A2433) with a straight fringe covering the forehead to the eyebrows and a single spiky cowlick pointing up-left, warm light skin (#F1C6A4), big dark-brown eyes, plain crimson short-sleeve crew-neck t-shirt (#C8323C) with no logo, straight dark-navy jeans (#24325E), white sneakers with an orange side stripe (#FB923C), dark navy outline (#0B1533).

Artigon the Archivist, a tall slender green alien scholar, 16-bit pixel art character sprite, 1.6 times taller than the student, large pear-shaped head wider at the top, a crown of seven ochre-brown spikes with pale tips (#B07A3A, #E8C07A) with the center one tallest, smooth green skin (#5BAE5F), five small red spots (two on each cheek, one on the forehead), half-closed almond eyes with yellow irises, small gold half-moon reading glasses, three-fingered hands, a floor-length deep-purple robe (#2E1065) with a high V collar, violet trim (#7C3AED) and a hem embroidered with gold lines, feet never visible, dark navy outline (#0B1533).

The Pilot, 16-bit pixel art sprite of a tiny cute turquoise alien (#5EEAD4) riding a small flying saucer, only its oval head visible inside a clear glass dome, two short antennae with round tips, two big dark oval eyes, pale silver-blue saucer hull (#C7D3F2) with exactly three yellow rim lights (#FACC15), saucer diameter half the student's height, hovering at shoulder height, dark navy outline (#0B1533).
```

**Negativo**

```text
blurry, motion blur, soft focus, smooth gradients, anti-aliasing, painterly, high-detail illustration, 3D render, CGI, realistic, photorealistic, anime, watercolor, style change, distorted pixel grid, melting, morphing, flickering, color shift, face change, changing hairstyle, changing outfit, new characters, duplicate characters, extra limbs, extra fingers, deformed hands, text, letters, subtitles, watermark, logo, zoom out, new objects appearing, student wearing glasses, backpack, jacket, hat, beard, makeup, earrings, printed t-shirt, logo on shirt, blonde hair, long hair, shirt color change, cowlick on the other side, Artigon with five or four fingers, Artigon with gray, blue or turquoise skin, visible feet under the robe, Artigon without glasses, armor, weapon, horns, wings, fangs, monster, extra spikes, fewer spikes, green pilot alien, pilot body outside the saucer, arms or legs on the pilot, more than three rim lights on the small saucer, extra antennae, small saucer growing
```

---

### Cena 5 — Fase 1: Aprendiz de Título

- **Duração:** 10 s
- **Imagem de base:** `assets/quadros/cena05-fase1-titulo.png`
- **Personagens:** Estudante, Piloto

**Movimento** (ação, câmera, luz)

```text
The determined student holds a sheet of paper in front of the bridge monitors; lines of text light up one by one on the monitor screens behind them. The Pilot hovers nearby, tilting curiously from side to side. At the end, the top line on the sheet glows softly yellow. Camera: static medium shot. Lighting: soft blue glow from the monitors. Style: 16-bit retro pixel art game cutscene, crisp hard-edged square pixels, limited color palette, flat colors with dithering, dark navy pixel outlines. The pixel grid stays sharp in every frame; characters, colors and background keep exactly the design of the first frame. Small, simple movements.
```

**Descrição fixa** (da bíblia, não editar)

```text
A young gender-neutral student, 16-bit pixel art character sprite, chibi proportions (about 2.7 heads tall), large round head, voluminous dark plum-black messy hair (#2A2433) with a straight fringe covering the forehead to the eyebrows and a single spiky cowlick pointing up-left, warm light skin (#F1C6A4), big dark-brown eyes, plain crimson short-sleeve crew-neck t-shirt (#C8323C) with no logo, straight dark-navy jeans (#24325E), white sneakers with an orange side stripe (#FB923C), dark navy outline (#0B1533).

The Pilot, 16-bit pixel art sprite of a tiny cute turquoise alien (#5EEAD4) riding a small flying saucer, only its oval head visible inside a clear glass dome, two short antennae with round tips, two big dark oval eyes, pale silver-blue saucer hull (#C7D3F2) with exactly three yellow rim lights (#FACC15), saucer diameter half the student's height, hovering at shoulder height, dark navy outline (#0B1533).
```

**Negativo**

```text
blurry, motion blur, soft focus, smooth gradients, anti-aliasing, painterly, high-detail illustration, 3D render, CGI, realistic, photorealistic, anime, watercolor, style change, distorted pixel grid, melting, morphing, flickering, color shift, face change, changing hairstyle, changing outfit, new characters, duplicate characters, extra limbs, extra fingers, deformed hands, text, letters, subtitles, watermark, logo, zoom out, new objects appearing, student wearing glasses, backpack, jacket, hat, beard, makeup, earrings, printed t-shirt, logo on shirt, blonde hair, long hair, shirt color change, cowlick on the other side, green pilot alien, pilot body outside the saucer, arms or legs on the pilot, more than three rim lights on the small saucer, extra antennae, small saucer growing
```

---

### Cena 6 — Fase 2: Especialista em Introdução e Fundamentação Teórica

- **Duração:** 10 s
- **Imagem de base:** `assets/quadros/cena06-fase2-biblioteca.png`
- **Personagens:** Estudante, Piloto, Artigon

**Movimento** (ação, câmera, luz)

```text
Inside the spaceship library. The Pilot shines a short turquoise beam toward the bookshelves; three to five colorful books slide out of the shelves and float gently toward the student, who looks up at them. The holographic book above the table rotates slowly. On the right, Artigon watches and adjusts his half-moon glasses. Camera: static wide shot. Lighting: warm library light with a turquoise hologram glow. Style: 16-bit retro pixel art game cutscene, crisp hard-edged square pixels, limited color palette, flat colors with dithering, dark navy pixel outlines. The pixel grid stays sharp in every frame; characters, colors and background keep exactly the design of the first frame. Small, simple movements.
```

**Descrição fixa** (da bíblia, não editar)

```text
A young gender-neutral student, 16-bit pixel art character sprite, chibi proportions (about 2.7 heads tall), large round head, voluminous dark plum-black messy hair (#2A2433) with a straight fringe covering the forehead to the eyebrows and a single spiky cowlick pointing up-left, warm light skin (#F1C6A4), big dark-brown eyes, plain crimson short-sleeve crew-neck t-shirt (#C8323C) with no logo, straight dark-navy jeans (#24325E), white sneakers with an orange side stripe (#FB923C), dark navy outline (#0B1533).

The Pilot, 16-bit pixel art sprite of a tiny cute turquoise alien (#5EEAD4) riding a small flying saucer, only its oval head visible inside a clear glass dome, two short antennae with round tips, two big dark oval eyes, pale silver-blue saucer hull (#C7D3F2) with exactly three yellow rim lights (#FACC15), saucer diameter half the student's height, hovering at shoulder height, dark navy outline (#0B1533).

Artigon the Archivist, a tall slender green alien scholar, 16-bit pixel art character sprite, 1.6 times taller than the student, large pear-shaped head wider at the top, a crown of seven ochre-brown spikes with pale tips (#B07A3A, #E8C07A) with the center one tallest, smooth green skin (#5BAE5F), five small red spots (two on each cheek, one on the forehead), half-closed almond eyes with yellow irises, small gold half-moon reading glasses, three-fingered hands, a floor-length deep-purple robe (#2E1065) with a high V collar, violet trim (#7C3AED) and a hem embroidered with gold lines, feet never visible, dark navy outline (#0B1533).
```

**Negativo**

```text
blurry, motion blur, soft focus, smooth gradients, anti-aliasing, painterly, high-detail illustration, 3D render, CGI, realistic, photorealistic, anime, watercolor, style change, distorted pixel grid, melting, morphing, flickering, color shift, face change, changing hairstyle, changing outfit, new characters, duplicate characters, extra limbs, extra fingers, deformed hands, text, letters, subtitles, watermark, logo, zoom out, new objects appearing, student wearing glasses, backpack, jacket, hat, beard, makeup, earrings, printed t-shirt, logo on shirt, blonde hair, long hair, shirt color change, cowlick on the other side, green pilot alien, pilot body outside the saucer, arms or legs on the pilot, more than three rim lights on the small saucer, extra antennae, small saucer growing, Artigon with five or four fingers, Artigon with gray, blue or turquoise skin, visible feet under the robe, Artigon without glasses, armor, weapon, horns, wings, fangs, monster, extra spikes, fewer spikes
```

> **Se der errado:** Se os livros virarem borrões, reduza para "two books slide out of the shelves".

---

### Cena 7 — Fase 3: Arquiteto de Metodologia

- **Duração:** 10 s
- **Imagem de base:** `assets/quadros/cena07-fase3-metodologia.png`
- **Personagens:** Estudante, Artigon

**Movimento** (ação, câmera, luz)

```text
Inside the spaceship laboratory, the three tall green tubes bubble. The determined student holds out the sheet of paper toward Artigon, who leans forward, reads over his half-moon glasses and nods slowly. Camera: static medium shot with a slight push-in toward the paper. Lighting: green glow from the tubes, cool ambient light. Style: 16-bit retro pixel art game cutscene, crisp hard-edged square pixels, limited color palette, flat colors with dithering, dark navy pixel outlines. The pixel grid stays sharp in every frame; characters, colors and background keep exactly the design of the first frame. Small, simple movements.
```

**Descrição fixa** (da bíblia, não editar)

```text
A young gender-neutral student, 16-bit pixel art character sprite, chibi proportions (about 2.7 heads tall), large round head, voluminous dark plum-black messy hair (#2A2433) with a straight fringe covering the forehead to the eyebrows and a single spiky cowlick pointing up-left, warm light skin (#F1C6A4), big dark-brown eyes, plain crimson short-sleeve crew-neck t-shirt (#C8323C) with no logo, straight dark-navy jeans (#24325E), white sneakers with an orange side stripe (#FB923C), dark navy outline (#0B1533).

Artigon the Archivist, a tall slender green alien scholar, 16-bit pixel art character sprite, 1.6 times taller than the student, large pear-shaped head wider at the top, a crown of seven ochre-brown spikes with pale tips (#B07A3A, #E8C07A) with the center one tallest, smooth green skin (#5BAE5F), five small red spots (two on each cheek, one on the forehead), half-closed almond eyes with yellow irises, small gold half-moon reading glasses, three-fingered hands, a floor-length deep-purple robe (#2E1065) with a high V collar, violet trim (#7C3AED) and a hem embroidered with gold lines, feet never visible, dark navy outline (#0B1533).
```

**Negativo**

```text
blurry, motion blur, soft focus, smooth gradients, anti-aliasing, painterly, high-detail illustration, 3D render, CGI, realistic, photorealistic, anime, watercolor, style change, distorted pixel grid, melting, morphing, flickering, color shift, face change, changing hairstyle, changing outfit, new characters, duplicate characters, extra limbs, extra fingers, deformed hands, text, letters, subtitles, watermark, logo, zoom out, new objects appearing, student wearing glasses, backpack, jacket, hat, beard, makeup, earrings, printed t-shirt, logo on shirt, blonde hair, long hair, shirt color change, cowlick on the other side, Artigon with five or four fingers, Artigon with gray, blue or turquoise skin, visible feet under the robe, Artigon without glasses, armor, weapon, horns, wings, fangs, monster, extra spikes, fewer spikes
```

---

### Cena 8 — A revisão

- **Duração:** 5 s
- **Imagem de base:** `assets/quadros/cena08-revisao.png`
- **Personagens:** Estudante, Artigon

**Movimento** (ação, câmera, luz)

```text
The page with red marks floats from Artigon back to the student, turning slowly in the air. The student looks surprised, then nods with determination. Artigon raises one brow ridge, calmly waiting. Camera: static medium shot. Lighting: green glow from the tubes, cool ambient light. Style: 16-bit retro pixel art game cutscene, crisp hard-edged square pixels, limited color palette, flat colors with dithering, dark navy pixel outlines. The pixel grid stays sharp in every frame; characters, colors and background keep exactly the design of the first frame. Small, simple movements.
```

**Descrição fixa** (da bíblia, não editar)

```text
A young gender-neutral student, 16-bit pixel art character sprite, chibi proportions (about 2.7 heads tall), large round head, voluminous dark plum-black messy hair (#2A2433) with a straight fringe covering the forehead to the eyebrows and a single spiky cowlick pointing up-left, warm light skin (#F1C6A4), big dark-brown eyes, plain crimson short-sleeve crew-neck t-shirt (#C8323C) with no logo, straight dark-navy jeans (#24325E), white sneakers with an orange side stripe (#FB923C), dark navy outline (#0B1533).

Artigon the Archivist, a tall slender green alien scholar, 16-bit pixel art character sprite, 1.6 times taller than the student, large pear-shaped head wider at the top, a crown of seven ochre-brown spikes with pale tips (#B07A3A, #E8C07A) with the center one tallest, smooth green skin (#5BAE5F), five small red spots (two on each cheek, one on the forehead), half-closed almond eyes with yellow irises, small gold half-moon reading glasses, three-fingered hands, a floor-length deep-purple robe (#2E1065) with a high V collar, violet trim (#7C3AED) and a hem embroidered with gold lines, feet never visible, dark navy outline (#0B1533).
```

**Negativo**

```text
blurry, motion blur, soft focus, smooth gradients, anti-aliasing, painterly, high-detail illustration, 3D render, CGI, realistic, photorealistic, anime, watercolor, style change, distorted pixel grid, melting, morphing, flickering, color shift, face change, changing hairstyle, changing outfit, new characters, duplicate characters, extra limbs, extra fingers, deformed hands, text, letters, subtitles, watermark, logo, zoom out, new objects appearing, student wearing glasses, backpack, jacket, hat, beard, makeup, earrings, printed t-shirt, logo on shirt, blonde hair, long hair, shirt color change, cowlick on the other side, Artigon with five or four fingers, Artigon with gray, blue or turquoise skin, visible feet under the robe, Artigon without glasses, armor, weapon, horns, wings, fangs, monster, extra spikes, fewer spikes
```

---

### Cena 9 — Fase 4: Mestre de Resultados

- **Duração:** 10 s
- **Imagem de base:** `assets/quadros/cena09-fase4-resultados.png`
- **Personagens:** Estudante, Piloto

**Movimento** (ação, câmera, luz)

```text
In the data observatory, the holographic bar chart grows bar by bar and the white line rises; the hologram flickers softly. The happy student celebrates, bouncing slightly. The Pilot spins in a full circle with its rim lights flashing yellow and orange. Stars drift past the arched window. Camera: static wide shot. Lighting: turquoise hologram glow, deep space ambience. Style: 16-bit retro pixel art game cutscene, crisp hard-edged square pixels, limited color palette, flat colors with dithering, dark navy pixel outlines. The pixel grid stays sharp in every frame; characters, colors and background keep exactly the design of the first frame. Small, simple movements.
```

**Descrição fixa** (da bíblia, não editar)

```text
A young gender-neutral student, 16-bit pixel art character sprite, chibi proportions (about 2.7 heads tall), large round head, voluminous dark plum-black messy hair (#2A2433) with a straight fringe covering the forehead to the eyebrows and a single spiky cowlick pointing up-left, warm light skin (#F1C6A4), big dark-brown eyes, plain crimson short-sleeve crew-neck t-shirt (#C8323C) with no logo, straight dark-navy jeans (#24325E), white sneakers with an orange side stripe (#FB923C), dark navy outline (#0B1533).

The Pilot, 16-bit pixel art sprite of a tiny cute turquoise alien (#5EEAD4) riding a small flying saucer, only its oval head visible inside a clear glass dome, two short antennae with round tips, two big dark oval eyes, pale silver-blue saucer hull (#C7D3F2) with exactly three yellow rim lights (#FACC15), saucer diameter half the student's height, hovering at shoulder height, dark navy outline (#0B1533).
```

**Negativo**

```text
blurry, motion blur, soft focus, smooth gradients, anti-aliasing, painterly, high-detail illustration, 3D render, CGI, realistic, photorealistic, anime, watercolor, style change, distorted pixel grid, melting, morphing, flickering, color shift, face change, changing hairstyle, changing outfit, new characters, duplicate characters, extra limbs, extra fingers, deformed hands, text, letters, subtitles, watermark, logo, zoom out, new objects appearing, student wearing glasses, backpack, jacket, hat, beard, makeup, earrings, printed t-shirt, logo on shirt, blonde hair, long hair, shirt color change, cowlick on the other side, green pilot alien, pilot body outside the saucer, arms or legs on the pilot, more than three rim lights on the small saucer, extra antennae, small saucer growing
```

---

### Cena 10 — Fase 5: a Boss Fight

- **Duração:** 5 s
- **Imagem de base:** `assets/quadros/cena10-boss-aparece.png`
- **Personagens:** Estudante, Artigon, Piloto

**Movimento** (ação, câmera, luz)

```text
In the ship's core arena, the purple reactor column pulses and energy rings move upward. Artigon spreads both arms; his spikes glow brighter purple and his yellow eyes shine. The Pilot retreats behind the student, who plants their feet firmly. Camera: static wide shot with a short, subtle shake on each pulse. Lighting: dramatic purple light from the reactor, violet rim light on the characters. Style: 16-bit retro pixel art game cutscene, crisp hard-edged square pixels, limited color palette, flat colors with dithering, dark navy pixel outlines. The pixel grid stays sharp in every frame; characters, colors and background keep exactly the design of the first frame. Small, simple movements.
```

**Descrição fixa** (da bíblia, não editar)

```text
A young gender-neutral student, 16-bit pixel art character sprite, chibi proportions (about 2.7 heads tall), large round head, voluminous dark plum-black messy hair (#2A2433) with a straight fringe covering the forehead to the eyebrows and a single spiky cowlick pointing up-left, warm light skin (#F1C6A4), big dark-brown eyes, plain crimson short-sleeve crew-neck t-shirt (#C8323C) with no logo, straight dark-navy jeans (#24325E), white sneakers with an orange side stripe (#FB923C), dark navy outline (#0B1533).

Artigon the Archivist, a tall slender green alien scholar, 16-bit pixel art character sprite, 1.6 times taller than the student, large pear-shaped head wider at the top, a crown of seven ochre-brown spikes with pale tips (#B07A3A, #E8C07A) with the center one tallest, smooth green skin (#5BAE5F), five small red spots (two on each cheek, one on the forehead), half-closed almond eyes with yellow irises, small gold half-moon reading glasses, three-fingered hands, a floor-length deep-purple robe (#2E1065) with a high V collar, violet trim (#7C3AED) and a hem embroidered with gold lines, feet never visible, dark navy outline (#0B1533).

The Pilot, 16-bit pixel art sprite of a tiny cute turquoise alien (#5EEAD4) riding a small flying saucer, only its oval head visible inside a clear glass dome, two short antennae with round tips, two big dark oval eyes, pale silver-blue saucer hull (#C7D3F2) with exactly three yellow rim lights (#FACC15), saucer diameter half the student's height, hovering at shoulder height, dark navy outline (#0B1533).
```

**Negativo**

```text
blurry, motion blur, soft focus, smooth gradients, anti-aliasing, painterly, high-detail illustration, 3D render, CGI, realistic, photorealistic, anime, watercolor, style change, distorted pixel grid, melting, morphing, flickering, color shift, face change, changing hairstyle, changing outfit, new characters, duplicate characters, extra limbs, extra fingers, deformed hands, text, letters, subtitles, watermark, logo, zoom out, new objects appearing, student wearing glasses, backpack, jacket, hat, beard, makeup, earrings, printed t-shirt, logo on shirt, blonde hair, long hair, shirt color change, cowlick on the other side, Artigon with five or four fingers, Artigon with gray, blue or turquoise skin, visible feet under the robe, Artigon without glasses, armor, weapon, horns, wings, fangs, monster, extra spikes, fewer spikes, green pilot alien, pilot body outside the saucer, arms or legs on the pilot, more than three rim lights on the small saucer, extra antennae, small saucer growing
```

---

### Cena 11 — A batalha

- **Duração:** 10 s
- **Imagem de base:** `assets/quadros/cena11-boss-batalha.png`
- **Personagens:** Estudante, Artigon

**Movimento** (ação, câmera, luz)

```text
Paper pages with red marks swirl slowly in a circle around the student. The student raises the green-bordered manuscript; each page that touches it loses its red marks and joins the manuscript, which glows brighter green. Artigon keeps both arms raised, his spikes glowing purple. Camera: static wide shot. Lighting: purple reactor light, green glow from the manuscript. Style: 16-bit retro pixel art game cutscene, crisp hard-edged square pixels, limited color palette, flat colors with dithering, dark navy pixel outlines. The pixel grid stays sharp in every frame; characters, colors and background keep exactly the design of the first frame. Small, simple movements.
```

**Descrição fixa** (da bíblia, não editar)

```text
A young gender-neutral student, 16-bit pixel art character sprite, chibi proportions (about 2.7 heads tall), large round head, voluminous dark plum-black messy hair (#2A2433) with a straight fringe covering the forehead to the eyebrows and a single spiky cowlick pointing up-left, warm light skin (#F1C6A4), big dark-brown eyes, plain crimson short-sleeve crew-neck t-shirt (#C8323C) with no logo, straight dark-navy jeans (#24325E), white sneakers with an orange side stripe (#FB923C), dark navy outline (#0B1533).

Artigon the Archivist, a tall slender green alien scholar, 16-bit pixel art character sprite, 1.6 times taller than the student, large pear-shaped head wider at the top, a crown of seven ochre-brown spikes with pale tips (#B07A3A, #E8C07A) with the center one tallest, smooth green skin (#5BAE5F), five small red spots (two on each cheek, one on the forehead), half-closed almond eyes with yellow irises, small gold half-moon reading glasses, three-fingered hands, a floor-length deep-purple robe (#2E1065) with a high V collar, violet trim (#7C3AED) and a hem embroidered with gold lines, feet never visible, dark navy outline (#0B1533).
```

**Negativo**

```text
blurry, motion blur, soft focus, smooth gradients, anti-aliasing, painterly, high-detail illustration, 3D render, CGI, realistic, photorealistic, anime, watercolor, style change, distorted pixel grid, melting, morphing, flickering, color shift, face change, changing hairstyle, changing outfit, new characters, duplicate characters, extra limbs, extra fingers, deformed hands, text, letters, subtitles, watermark, logo, zoom out, new objects appearing, student wearing glasses, backpack, jacket, hat, beard, makeup, earrings, printed t-shirt, logo on shirt, blonde hair, long hair, shirt color change, cowlick on the other side, Artigon with five or four fingers, Artigon with gray, blue or turquoise skin, visible feet under the robe, Artigon without glasses, armor, weapon, horns, wings, fangs, monster, extra spikes, fewer spikes
```

> **Se der errado:** É a cena mais difícil (transformação de objetos). Plano B: tire a transformação e peça só "pages swirl slowly around the student, who holds the glowing manuscript up high". A sensação de vitória vem da cena 12 e dos rótulos do CapCut.

---

### Cena 12 — O mentor

- **Duração:** 10 s
- **Imagem de base:** `assets/quadros/cena12-o-mentor.png`
- **Personagens:** Estudante, Artigon

**Movimento** (ação, câmera, luz)

```text
The reactor calms down and its light softens from purple to lilac. With his eyes closed in a calm smile, Artigon slowly bows toward the student, hands together in front of his chest. The happy student holds the green-bordered manuscript and smiles back. Camera: static medium shot with a slow push-in. Lighting: soft lilac light, warm highlight on the faces. Style: 16-bit retro pixel art game cutscene, crisp hard-edged square pixels, limited color palette, flat colors with dithering, dark navy pixel outlines. The pixel grid stays sharp in every frame; characters, colors and background keep exactly the design of the first frame. Small, simple movements.
```

**Descrição fixa** (da bíblia, não editar)

```text
A young gender-neutral student, 16-bit pixel art character sprite, chibi proportions (about 2.7 heads tall), large round head, voluminous dark plum-black messy hair (#2A2433) with a straight fringe covering the forehead to the eyebrows and a single spiky cowlick pointing up-left, warm light skin (#F1C6A4), big dark-brown eyes, plain crimson short-sleeve crew-neck t-shirt (#C8323C) with no logo, straight dark-navy jeans (#24325E), white sneakers with an orange side stripe (#FB923C), dark navy outline (#0B1533).

Artigon the Archivist, a tall slender green alien scholar, 16-bit pixel art character sprite, 1.6 times taller than the student, large pear-shaped head wider at the top, a crown of seven ochre-brown spikes with pale tips (#B07A3A, #E8C07A) with the center one tallest, smooth green skin (#5BAE5F), five small red spots (two on each cheek, one on the forehead), half-closed almond eyes with yellow irises, small gold half-moon reading glasses, three-fingered hands, a floor-length deep-purple robe (#2E1065) with a high V collar, violet trim (#7C3AED) and a hem embroidered with gold lines, feet never visible, dark navy outline (#0B1533).
```

**Negativo**

```text
blurry, motion blur, soft focus, smooth gradients, anti-aliasing, painterly, high-detail illustration, 3D render, CGI, realistic, photorealistic, anime, watercolor, style change, distorted pixel grid, melting, morphing, flickering, color shift, face change, changing hairstyle, changing outfit, new characters, duplicate characters, extra limbs, extra fingers, deformed hands, text, letters, subtitles, watermark, logo, zoom out, new objects appearing, student wearing glasses, backpack, jacket, hat, beard, makeup, earrings, printed t-shirt, logo on shirt, blonde hair, long hair, shirt color change, cowlick on the other side, Artigon with five or four fingers, Artigon with gray, blue or turquoise skin, visible feet under the robe, Artigon without glasses, armor, weapon, horns, wings, fangs, monster, extra spikes, fewer spikes
```

> **Se der errado:** A imagem de base já tem o Artigon sorrindo de olhos fechados; o prompt só pede a reverência. Se ele abrir os olhos, acrescente "Artigon keeps his eyes closed".

---

### Cena 13 — O retorno

- **Duração:** 10 s
- **Imagem de base:** `assets/quadros/cena13-retorno.png`
- **Personagens:** Estudante

**Movimento** (ação, câmera, luz)

```text
Dawn in the same garden. The happy student holds the green-bordered manuscript; the five round badges float in an arc above their head, gently bobbing and glinting with yellow light. The sun rises slowly behind the house, clouds drift, grass and trees sway in a light breeze. Camera: static wide shot with a slow push-in. Lighting: warm golden sunrise light from behind, soft rim light. Style: 16-bit retro pixel art game cutscene, crisp hard-edged square pixels, limited color palette, flat colors with dithering, dark navy pixel outlines. The pixel grid stays sharp in every frame; characters, colors and background keep exactly the design of the first frame. Small, simple movements.
```

**Descrição fixa** (da bíblia, não editar)

```text
A young gender-neutral student, 16-bit pixel art character sprite, chibi proportions (about 2.7 heads tall), large round head, voluminous dark plum-black messy hair (#2A2433) with a straight fringe covering the forehead to the eyebrows and a single spiky cowlick pointing up-left, warm light skin (#F1C6A4), big dark-brown eyes, plain crimson short-sleeve crew-neck t-shirt (#C8323C) with no logo, straight dark-navy jeans (#24325E), white sneakers with an orange side stripe (#FB923C), dark navy outline (#0B1533).
```

**Negativo**

```text
blurry, motion blur, soft focus, smooth gradients, anti-aliasing, painterly, high-detail illustration, 3D render, CGI, realistic, photorealistic, anime, watercolor, style change, distorted pixel grid, melting, morphing, flickering, color shift, face change, changing hairstyle, changing outfit, new characters, duplicate characters, extra limbs, extra fingers, deformed hands, text, letters, subtitles, watermark, logo, zoom out, new objects appearing, student wearing glasses, backpack, jacket, hat, beard, makeup, earrings, printed t-shirt, logo on shirt, blonde hair, long hair, shirt color change, cowlick on the other side
```

> **Se der errado:** Se os selos se deformarem, apague a frase dos selos ("the five round badges...") e cole os PNGs dos selos por cima no CapCut.

---

### Cena 14 — Encerramento

- **Duração:** 5 s
- **Imagem de base:** `assets/quadros/cena14-encerramento.png`
- **Personagens:** Piloto

**Movimento** (ação, câmera, luz)

```text
The Pilot wiggles its antennae as a wave, its rim lights blink yellow and orange, then it spins once and flies up and away into the sky, leaving a short turquoise trail. Clouds drift slowly. Camera: static wide shot. Lighting: warm sunrise light. Style: 16-bit retro pixel art game cutscene, crisp hard-edged square pixels, limited color palette, flat colors with dithering, dark navy pixel outlines. The pixel grid stays sharp in every frame; characters, colors and background keep exactly the design of the first frame. Small, simple movements.
```

**Descrição fixa** (da bíblia, não editar)

```text
The Pilot, 16-bit pixel art sprite of a tiny cute turquoise alien (#5EEAD4) riding a small flying saucer, only its oval head visible inside a clear glass dome, two short antennae with round tips, two big dark oval eyes, pale silver-blue saucer hull (#C7D3F2) with exactly three yellow rim lights (#FACC15), saucer diameter half the student's height, hovering at shoulder height, dark navy outline (#0B1533).
```

**Negativo**

```text
blurry, motion blur, soft focus, smooth gradients, anti-aliasing, painterly, high-detail illustration, 3D render, CGI, realistic, photorealistic, anime, watercolor, style change, distorted pixel grid, melting, morphing, flickering, color shift, face change, changing hairstyle, changing outfit, new characters, duplicate characters, extra limbs, extra fingers, deformed hands, text, letters, subtitles, watermark, logo, zoom out, new objects appearing, green pilot alien, pilot body outside the saucer, arms or legs on the pilot, more than three rim lights on the small saucer, extra antennae, small saucer growing
```

> **Se der errado:** Se o Piloto ganhar corpo ou braços, troque "flies up and away into the sky" por "rises slowly out of the frame".


---

## Depois de gerar

- **Conferência por clipe:** compare o primeiro e o último quadro com a bíblia: os 7 espinhos e as 5 pintas do Artigon, o lado do topete do Estudante, as 3 luzes e as 2 antenas do Piloto, as cores das roupas. Se algo mudou, gere de novo; não tente corrigir na edição.
- **No CapCut:** não acelere nem desacelere os clipes, porque reamostrar borra os pixels. Corte o excesso para casar com a narração.
- **Exportação:** 1080p, 30 fps. Se o Kling entregar 720p, prefira gerar de novo em qualidade maior a ampliar no editor.
