# Bíblia de personagens — vídeo narrativo da Jornada Científica

Referência fixa para a arte (Fase 3), o roteiro (Fase 4) e os prompts do Kling (Fase 5).
Se uma cena contradiz esta ficha, a cena está errada.

## 0. Decisões que esta bíblia segue

Tomadas no levantamento (21/11/2026), aprovadas pelo autor:

| Assunto | Decisão |
|---|---|
| Estudante | Neutro (sem nome nem gênero marcado), para quem assiste se ver nele. Visual herdado do sprite do jogo: cabelo escuro volumoso, camiseta vermelha |
| Artigon | Um personagem só: "Artigon, o Arquivista". Redesenhado a partir do alien verde de espinhos do jogo (sem copiar o sprite padrão do motor), com óculos e manto de arquivista. Mentor e antagonista: no fim, se revela mentor e reconhece o aluno |
| Tripulação | Entra um tripulante pequeno, o **Piloto**: o alien turquesa do disco voador do sino da plataforma |
| Cenários | Terra (jardim) → Fase 1 ponte de comando → Fase 2 biblioteca → Fase 3 laboratório → Fase 4 observatório de dados → Fase 5 núcleo da nave (arena) → Terra ao amanhecer |
| Boss fight | Artigon lança críticas de revisor (páginas marcadas em vermelho); o aluno responde montando o artigo seção por seção |
| Retorno | Feixe devolve o aluno ao mesmo jardim, ao amanhecer, com o artigo nas mãos e os 5 selos em holograma |
| Nomes das fases | Os oficiais: Aprendiz de Título, Especialista em Introdução e Fundamentação Teórica, Arquiteto de Metodologia, Mestre de Resultados, Boss Fight: O Criador de Artigos |
| Público e tom | Banca e alunos. Tom de aventura, inspirador, com humor leve; nunca ridiculariza a escrita científica |

## 1. Regras globais

- **Estilo: pixel art 16 bits** (escolhido em 21/11/2026, "para ficar com cara de jogo").
  Os sprites ficam em `assets/` e são a referência visual; esta ficha descreve o que eles
  mostram. Regras da grade:
  - tudo é desenhado numa grade nativa (Estudante 36x62, Artigon 56x100, Piloto 36x36,
    cenários 320x180) e só ampliado em **escala inteira, sem suavização**;
  - nas cenas, 1 pixel nativo = 6x6 pixels do quadro 1920x1080, para personagens e cenário;
    nunca misturar tamanhos de pixel no mesmo quadro;
  - sem antisserrilhado, sem degradê liso: degradê só com pontilhado (padrão de Bayer);
  - só as cores das tabelas desta ficha. Fora delas, as cores dos cenários estão no
    código-fonte (`fonte/cenarios.py`).
- **Escala relativa** (vale em toda cena com mais de um personagem):

  | Elemento | Altura / tamanho |
  |---|---|
  | Estudante | 1,0 (referência) |
  | Artigon | 1,6 × o estudante (a cabeça do estudante fica na altura do peito do Artigon) |
  | Disco do Piloto | diâmetro 0,5 × a altura do estudante; flutua na altura do ombro dele |

- **Contorno:** todo personagem tem contorno escuro `#0B1533` (o mesmo azul-noite da
  plataforma), espessura constante. Nunca preto puro.
- **Cor por função**, herdada do ADR-008, também na narrativa:
  - vermelho `#DC2626` só aparece em **críticas/erros** (as páginas do revisor no boss);
  - verde `#16A34A` só em **aprovação** (seção aceita);
  - amarelo `#FACC15` em **recompensa** (XP, brilho dos selos);
  - roxo `#7C3AED` / `#2E1065` no que é **especial** (Artigon e a Fase 5);
  - turquesa `#5EEAD4` no que **guia** (Piloto, fichas do Artigon, trilha).
- **Luz:** fonte principal fria (azul `#93C5FD`) vinda do alto; luz de recorte turquesa
  `#5EEAD4` por trás. Na Terra, luz da lua à noite e luz dourada `#FDE68A` no amanhecer.
- **Texto na imagem:** nenhum personagem usa letra, logotipo ou número na roupa. Texto
  legível fica para o CapCut (o Kling deforma letras).

---

## 2. Estudante (o herói)

**Papel:** o aluno abduzido. Representa qualquer estudante que usa a plataforma. Não fala
em cena; os pensamentos dele vêm pela narração.

### Silhueta
Corpo pequeno e compacto, cabeça grande e redonda com uma massa de cabelo volumosa que
alarga o topo da silhueta, e **um topete** (mecha espetada) saindo do alto da cabeça para
a esquerda do personagem. Reconhecível só pela sombra: cabeça redonda + topete + tronco
em T da camiseta.

### Proporções
- Altura total: **cerca de 2,7 cabeças** (sprite de 60 px, cabeça com cabelo de 22 px;
  o topete leva a 3). É um "chibi crescido", mais alto que o sprite do jogo (2 cabeças),
  para caber expressão no rosto.
- Cabeça: pouco mais de 1/3 da altura; largura do cabelo = 1,15 × a largura dos ombros.
- Olhos: grandes, na metade inferior do rosto; distância entre eles = 1 olho.
- Mãos com 4 dedos (estilo cartoon), simples, sem unhas.
- Pernas: 1 cabeça de comprimento; pés grandes nos tênis.

### Paleta

| Parte | Hex |
|---|---|
| Pele (base) | `#F1C6A4` |
| Pele (sombra) | `#D9A07E` |
| Cabelo (base) | `#2A2433` |
| Cabelo (brilho) | `#4A4160` |
| Olhos (íris) | `#3B2418` com brilho branco `#FFFFFF` |
| Bochecha (rubor) | `#E89A8C` |
| Camiseta | `#C8323C` (vermelho-carmim; **não** é o `#DC2626` de erro) |
| Camiseta (sombra) | `#962430` |
| Calça jeans | `#24325E` |
| Tênis | `#F1F5F9` com faixa lateral `#FB923C` e sola `#C2410C` |
| Contorno | `#0B1533` |

### Traços marcantes
1. Topete espetado no alto da cabeça, inclinado para a esquerda do personagem.
2. Franja reta que cobre a testa até as sobrancelhas.
3. Camiseta carmim lisa, gola redonda, manga curta.
4. Faixa laranja nos tênis brancos.

### Roupa e acessórios
Camiseta carmim lisa (sem estampa), calça jeans azul-escura reta, tênis brancos com faixa
laranja. **Nenhum acessório** nas fases. Só na cena final segura **o Artigo** (seção 6).

### Expressões típicas
| Nome | Como é |
|---|---|
| **Surpresa** (abdução) | Olhos arregalados e redondos, boca em "O", topete arrepiado para cima |
| **Concentrado** (fases) | Sobrancelhas baixas, olhos semicerrados, boca em linha reta, um canto mordido |
| **Determinado** (boss) | Sobrancelhas inclinadas para dentro, olhar firme para a frente, meio sorriso fechado |
| **Alegria/orgulho** (aprovação, retorno) | Olhos fechados em arco "^ ^", sorriso aberto, rubor forte nas bochechas |

### NUNCA muda entre as cenas
- Cor e formato do cabelo, **o topete e o lado para onde ele aponta**.
- Camiseta carmim lisa, sem estampa e sem jaqueta por cima.
- Jeans azul-escuro e tênis brancos com faixa laranja.
- Tom de pele `#F1C6A4`.
- Proporção de 3 cabeças e a altura relativa ao Artigon.
- Não ganha óculos, mochila, chapéu, barba nem marcas de gênero (maquiagem, brincos).

### Descrição fixa para o Kling (EN)
> A young gender-neutral student, 16-bit pixel art character sprite, chibi proportions
> (about 2.7 heads tall), large round head, voluminous dark plum-black messy hair (#2A2433) with a straight fringe covering the
> forehead to the eyebrows and a single spiky cowlick pointing up-left, warm light skin
> (#F1C6A4), big dark-brown eyes, plain crimson short-sleeve crew-neck t-shirt (#C8323C)
> with no logo, straight dark-navy jeans (#24325E), white sneakers with an orange side
> stripe (#FB923C), dark navy outline (#0B1533).

---

## 3. Artigon, o Arquivista

**Papel:** alienígena que abduz o estudante e guia as cinco fases. Exigente, cerimonioso,
fala como um revisor antigo. É o chefe da Fase 5 e, ao final, revela que a batalha era o
teste de um mentor: reconhece o aluno e o devolve à Terra.

### Silhueta
Alto e esguio, em forma de **triângulo comprido**: cabeça grande em formato de pera
invertida (mais larga em cima), coroa de **7 espinhos** saindo do topo e dos lados da
cabeça (o do meio é o mais alto, os outros diminuem para os lados), pescoço fino e um
**manto longo** que se abre em trapézio até o chão e esconde os pés. Braços longos, mãos
de **3 dedos** compridos.

### Proporções
- Altura total: 1,6 × o estudante; **cerca de 3,3 cabeças** de altura (sprite de 95 px,
  cabeça com os espinhos de 29 px).
- Espinhos: o central tem 0,5 × a altura da cabeça; os laterais vão de 0,4 a 0,2.
- Olhos: amendoados, grandes, **semicerrados** (pálpebra cobre a metade de cima).
- Braços chegam à altura dos joelhos; dedos = 1/2 da altura da cabeça.

### Paleta

| Parte | Hex |
|---|---|
| Pele (base) | `#5BAE5F` |
| Pele (sombra) | `#2F7A44` |
| Espinhos (base) | `#B07A3A` |
| Espinhos (ponta) | `#E8C07A` |
| Pintas | `#D94C5A` |
| Olhos (esclera) | `#0B1533` |
| Olhos (íris) | `#FACC15` |
| Boca | `#B8323F` |
| Manto | `#2E1065` |
| Gola, punhos e barra do manto | `#7C3AED` |
| Bordado da barra (linhas de texto estilizadas, sem letras) | `#FACC15` |
| Óculos (aro) | `#E8B931`, lentes `#DBEAFE` a 40% |
| Fichas flutuantes | `#5EEAD4` com brilho |
| Contorno | `#0B1533` |

### Traços marcantes
1. Coroa de 7 espinhos castanho-ocre com pontas claras.
2. **Cinco pintas vermelhas** sempre no mesmo lugar: duas em cada bochecha e uma no centro
   da testa.
3. Óculos redondos de meia-lua, aro dourado, apoiados na ponta do "nariz" (duas narinas
   em fenda, sem nariz saliente).
4. Olhos semicerrados de íris amarela.
5. Manto roxo-profundo com gola alta em V e barra bordada de linhas douradas, como
   linhas de um texto.

### Roupa e acessórios
- Manto até o chão (`#2E1065`), gola alta aberta em V, mangas largas que se alargam no
  punho; acabamentos em `#7C3AED`.
- Óculos de meia-lua de aro dourado.
- **Fichário flutuante:** três fichas turquesa brilhantes que orbitam a mão esquerda dele
  quando explica algo. No boss, viram **páginas de crítica** com marcas vermelhas.

### Expressões típicas
| Nome | Como é |
|---|---|
| **Sereno/cerimonioso** (padrão) | Olhos semicerrados, boca fechada em sorriso discreto, cabeça levemente erguida |
| **Avaliador** | Uma sobrancelha (arco de pele) erguida, olhando por cima dos óculos, dedo nos óculos |
| **Ameaçador** (boss) | Olhos bem abertos, íris amarelas brilhando, espinhos acesos de roxo `#7C3AED`, boca aberta mostrando a fenda escura |
| **Orgulho de mentor** (final) | Olhos fechados, sorriso largo e calmo, mãos juntas diante do peito, leve inclinação de reverência |

### NUNCA muda entre as cenas
- Pele verde `#5BAE5F`: **nunca** cinza, azul ou turquesa (turquesa é do Piloto).
- Número (7) e disposição dos espinhos; número (5) e posição das pintas.
- Óculos de meia-lua dourados sempre no rosto.
- Manto roxo-profundo até o chão; os pés nunca aparecem.
- Mãos de 3 dedos.
- Altura de 1,6 × o estudante.
- Não vira monstro, não ganha armas, armadura, chifres nem asas no boss: a ameaça vem da
  luz, da expressão e das páginas de crítica.

### Descrição fixa para o Kling (EN)
> Artigon the Archivist, a tall slender green alien scholar, 16-bit pixel art character sprite,
> 1.6 times taller than the student, large pear-shaped head wider at the top, a crown of
> seven ochre-brown spikes with pale tips (#B07A3A, #E8C07A) with the center one tallest,
> smooth green skin (#5BAE5F), five small red spots (two on each cheek, one on the
> forehead), half-closed almond eyes with yellow irises, small gold half-moon reading
> glasses, three-fingered hands, a floor-length deep-purple robe (#2E1065) with a high
> V collar, violet trim (#7C3AED) and a hem embroidered with gold lines, feet never
> visible, dark navy outline (#0B1533).

---

## 4. O Piloto (tripulante)

**Papel:** pequeno alien que pilota um disco voador do tamanho de um capacete. Acompanha o
estudante em todas as fases, aponta o caminho e comemora as conquistas. Não fala: se
comunica com bipes e com as luzes do disco. É o mesmo alien do sino de notificações da
plataforma.

### Silhueta
Disco achatado (elipse larga) com uma **cúpula de vidro** em cima; dentro, uma cabeça oval
com **duas antenas** em V terminadas em bolinhas. Só a cabeça do alien aparece: o corpo
fica escondido no disco.

### Proporções
- Diâmetro do disco: 0,5 × a altura do estudante; altura do casco = 0,3 × o diâmetro.
- Cúpula: largura = 0,55 × o diâmetro do disco, meia-esfera.
- Cabeça do alien: oval horizontal, ocupa 70% da cúpula.
- Olhos: dois ovais verticais grandes, 1/3 da altura da cabeça cada.
- Antenas: curtas, saem do alto da cabeça em V, cada uma com uma bolinha na ponta.

### Paleta

| Parte | Hex |
|---|---|
| Alien (cabeça e antenas) | `#5EEAD4` |
| Alien (sombra) | `#14B8A6` |
| Olhos | `#0B1533` com brilho branco `#FFFFFF` |
| Cúpula de vidro | `#DBEAFE` a 55% de opacidade |
| Casco | `#C7D3F2` |
| Casco (sombra) | `#8391B5` |
| Luzes da borda (3) | `#FACC15`, piscam para `#FB923C` |
| Feixe/brilho de baixo | `#5EEAD4` a 40% |
| Contorno | `#0B1533` |

### Traços marcantes
1. **Três luzes** na borda do casco (esquerda, centro e direita).
2. Duas antenas com bolinha na ponta.
3. Olhos grandes e escuros, sem boca visível na maior parte do tempo.

### Expressões típicas
| Nome | Como é |
|---|---|
| **Curioso** (padrão) | Olhos ovais grandes, antenas retas |
| **Aponta o caminho** | Disco inclinado para a direção, feixe turquesa curto, luzes acesas em amarelo |
| **Comemora** | Olhos em arco "^ ^", antenas balançando, disco gira 360°, luzes piscando amarelo/laranja |
| **Assustado** (boss) | Olhos arregalados, antenas murchas, disco recua para trás do estudante |

### NUNCA muda entre as cenas
- Alien turquesa `#5EEAD4`: nunca verde (verde é do Artigon e do "aprovado").
- Exatamente 3 luzes na borda e 2 antenas.
- Nunca sai do disco; o corpo nunca aparece.
- Tamanho de 0,5 × a altura do estudante; não cresce nem vira a nave grande.

### Descrição fixa para o Kling (EN)
> The Pilot, 16-bit pixel art sprite of a tiny cute turquoise alien (#5EEAD4) riding a small flying saucer, only its
> oval head visible inside a clear glass dome, two short antennae with round tips, two big
> dark oval eyes, pale silver-blue saucer hull (#C7D3F2) with exactly three yellow rim
> lights (#FACC15), saucer diameter half the student's height, hovering at shoulder
> height, dark navy outline (#0B1533).

---

## 5. A Nave do Artigon (objeto recorrente)

Aparece na abdução (por fora) e no retorno. As salas internas são os cenários das fases.

- **Forma:** disco gigante, mesma linguagem do disco do Piloto (casco elíptico + cúpula),
  para o espectador ligar os dois. Diâmetro ~40 × a altura do estudante.
- **Paleta externa:** casco `#C7D3F2` com placas lilás `#9B7FD4`, cúpula `#DBEAFE`
  iluminada por dentro em roxo `#7C3AED`, anel de **luzes amarelas** `#FACC15` na borda
  (muitas, não só três), contorno `#0B1533`.
- **Feixe de abdução:** cone de luz azul-clara `#93C5FD` → branco no centro, com faíscas
  turquesa `#5EEAD4` (herdado do feixe azul da cena de abdução do jogo).
- **Interior (todas as salas):** paredes de painéis lilás `#A88BD8` com sombra `#6F56A8`,
  piso metálico cinza `#6B7280` com grades escuras `#374151`, janelas mostrando o espaço
  `#050A1C` com nebulosas. Herdado da ponte, da biblioteca e do laboratório do jogo.
- **Nunca muda:** formato de disco com cúpula; lilás + prata; anel de luzes amarelas.

### Descrição fixa para o Kling (EN)
> 16-bit pixel art sprite of a giant classic flying saucer with a glowing purple-lit glass dome, silver-blue hull
> (#C7D3F2) with lilac panels (#9B7FD4), a ring of warm yellow lights along the rim,
> emitting a pale blue tractor beam (#93C5FD) with turquoise sparkles.

---

## 6. Objetos de cena recorrentes

| Objeto | Como é | Nunca muda |
|---|---|---|
| **O Artigo** | Maço de folhas claras `#E9EEF8` (a "folha" da plataforma), com linhas de texto estilizadas cinza-azulado `#475569` sem letras legíveis. Cada seção aprovada ganha uma borda luminosa verde `#16A34A` | Folhas claras; nunca pergaminho nem papel amarelado |
| **Os 5 selos** | Patches espaciais redesenhados em pixel art (`assets/objetos/selo-faseN`), com o aro da cor da medalha da plataforma: pena com aro prata (F1), livro aberto com aro azul (F2), frasco com aro turquesa (F3), gráfico de barras com aro laranja (F4, combina com "Mestre de Resultados"), coroa sobre rolo em hexágono dourado (F5). Aparecem como **hologramas** girando com brilho amarelo `#FACC15` | Ordem, ícone e cor do aro de cada fase. Sem texto: o nome oficial entra como legenda no CapCut (as medalhas da plataforma ainda trazem os nomes antigos das Fases 3 e 4) |
| **Páginas de crítica** | Folhas claras com rabiscos e "X" em vermelho `#DC2626`, rasgadas nas bordas, voando em redemoinho | Só aparecem no boss; vermelho só nelas |
| **Fichas do Artigon** | Três cartões turquesa `#5EEAD4` translúcidos, brilhantes | Sempre três, sempre turquesa (fora do boss) |
