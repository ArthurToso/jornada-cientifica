/*
 * Gera public/fundo-escuro.svg e public/fundo-claro.svg (JC0078, design.md secao 5).
 *
 * Os numeros abaixo sao copiados das telas do canvas "Jornada Cientifica — Identidade
 * Visual" (Claude Design, artboards Login e FilaAvaliacao, 1440x900): posicao e tamanho
 * de cada camada, os gradientes e o sorteio das estrelas. O canvas desenha o fundo com
 * <div>s; aqui cada <div> vira a forma SVG equivalente, para o fundo ser UMA imagem por
 * tema, e nao centenas de elementos no DOM (RNF04 — o jogo em iframe ja pesa).
 *
 * As cores ficam escritas aqui, e nao em _tokens.scss: um SVG usado como background-image
 * nao le custom property da pagina. Excecao aceita na JC0078 (design.md secao 5).
 *
 * Rodar de novo so se o canvas mudar:  node scripts/gerar-fundo-espacial.mjs
 */
import { writeFileSync } from 'node:fs';

const LARGURA = 1440;
const ALTURA = 900;
const QUANTIDADE_DE_ESTRELAS = 200;
const SEMENTE = 20260923;

/*
 * Sorteio igual ao do canvas (gerador de Park-Miller). Com a mesma semente, as estrelas
 * caem exatamente nos mesmos lugares. A ordem das chamadas importa: e a mesma do canvas.
 */
function sortearEstrelas(cores, opacidadeBase, opacidadeFaixa) {
  let semente = SEMENTE;
  function sorteio() {
    semente = (semente * 16807) % 2147483647;
    return (semente - 1) / 2147483646;
  }

  const estrelas = [];
  for (let i = 0; i < QUANTIDADE_DE_ESTRELAS; i++) {
    const grande = sorteio() > 0.85;
    let tamanho;
    if (grande) {
      tamanho = 2 + sorteio() * 1.5;
    } else {
      tamanho = 1 + sorteio() * 1.2;
    }
    const x = Math.round(sorteio() * LARGURA);
    const y = Math.round(sorteio() * ALTURA);
    const opacidade = opacidadeBase + sorteio() * opacidadeFaixa;
    const cor = cores[Math.floor(sorteio() * cores.length)];
    // O canvas arredonda o tamanho para uma casa (toFixed(1)) antes de desenhar.
    const tamanhoDesenhado = Number(tamanho.toFixed(1));
    estrelas.push({ x: x, y: y, tamanho: tamanhoDesenhado, opacidade: opacidade, cor: cor });
  }
  return estrelas;
}

function desenharEstrelas(estrelas) {
  const linhas = [];
  for (const estrela of estrelas) {
    // No canvas, (x, y) e o canto superior esquerdo de um quadrado redondo.
    const raio = estrela.tamanho / 2;
    const cx = estrela.x + raio;
    const cy = estrela.y + raio;
    linhas.push(
      `<circle cx="${cx.toFixed(2)}" cy="${cy.toFixed(2)}" r="${raio.toFixed(2)}" fill="${estrela.cor}" opacity="${estrela.opacidade.toFixed(2)}"/>`,
    );
  }
  return linhas.join('\n');
}

/*
 * Um <div> com border-radius: 999px e background radial-gradient(closest-side, ...)
 * vira uma elipse que preenche a propria caixa: o gradiente em objectBoundingBox com
 * r = 50% e exatamente o "closest-side" do CSS.
 */
function elipseDeBrilho(id, esquerda, topo, largura, altura, paradas) {
  const cx = esquerda + largura / 2;
  const cy = topo + altura / 2;
  const gradiente = `<radialGradient id="${id}">${paradas}</radialGradient>`;
  const forma = `<ellipse cx="${cx}" cy="${cy}" rx="${largura / 2}" ry="${altura / 2}" fill="url(#${id})"/>`;
  return { gradiente: gradiente, forma: forma };
}

function parada(posicao, cor, opacidade) {
  return `<stop offset="${posicao}" stop-color="${cor}" stop-opacity="${opacidade}"/>`;
}

/*
 * box-shadow: 0 0 <desfoque> <espalhamento> <cor> em um elemento redondo = um circulo
 * maior (raio + espalhamento) desfocado. O desvio do feGaussianBlur e metade do
 * desfoque, que e como o navegador converte o raio de desfoque do box-shadow.
 */
function filtroDeDesfoque(id, desvio) {
  return `<filter id="${id}" x="-100%" y="-100%" width="300%" height="300%"><feGaussianBlur stdDeviation="${desvio}"/></filter>`;
}

function escuro() {
  const definicoes = [];
  const camadas = [];

  camadas.push(`<rect width="${LARGURA}" height="${ALTURA}" fill="#050A1C"/>`);

  const nebulosas = [
    elipseDeBrilho('nebulosa-turquesa', 520, -260, 900, 620, parada(0, '#14B8A6', 0.28) + parada(1, '#14B8A6', 0)),
    elipseDeBrilho('nebulosa-azul', -200, 380, 820, 720, parada(0, '#1D4ED8', 0.34) + parada(1, '#1D4ED8', 0)),
    elipseDeBrilho('nebulosa-roxa', 860, 350, 820, 720, parada(0, '#7C3AED', 0.38) + parada(1, '#7C3AED', 0)),
  ];
  for (const nebulosa of nebulosas) {
    definicoes.push(nebulosa.gradiente);
    camadas.push(nebulosa.forma);
  }

  // Via lactea: faixa de 1500x180 girada -16 graus em torno do proprio centro.
  const faixa = elipseDeBrilho('via-lactea', 180, 260, 1500, 180, parada(0, '#BFDBFE', 0.1) + parada(1, '#BFDBFE', 0));
  definicoes.push(faixa.gradiente);
  camadas.push(`<g transform="rotate(-16 930 350)">${faixa.forma}</g>`);

  const coresDasEstrelas = ['#FFFFFF', '#FFFFFF', '#FFFFFF', '#BFDBFE', '#99F6E4', '#FDE68A'];
  camadas.push(desenharEstrelas(sortearEstrelas(coresDasEstrelas, 0.35, 0.65)));

  // Estrelas com brilho: nucleo + halo desfocado.
  definicoes.push(filtroDeDesfoque('desfoque-5', 5));
  definicoes.push(filtroDeDesfoque('desfoque-6', 6));
  camadas.push(`<circle cx="702" cy="72" r="5" fill="#FFFFFF" fill-opacity="0.8" filter="url(#desfoque-5)"/>`);
  camadas.push(`<circle cx="702" cy="72" r="2" fill="#FFFFFF"/>`);
  camadas.push(`<circle cx="1031.5" cy="151.5" r="4.5" fill="#5EEAD4" fill-opacity="0.8" filter="url(#desfoque-5)"/>`);
  camadas.push(`<circle cx="1031.5" cy="151.5" r="1.5" fill="#99F6E4"/>`);
  camadas.push(`<circle cx="152" cy="522" r="6" fill="#BFDBFE" fill-opacity="0.7" filter="url(#desfoque-6)"/>`);
  camadas.push(`<circle cx="152" cy="522" r="2" fill="#FFFFFF"/>`);

  // Estrela cadente: traco de 180x2 girado 18 graus, transparente -> branco.
  definicoes.push(
    `<linearGradient id="cadente">${parada(0, '#FFFFFF', 0)}${parada(1, '#FFFFFF', 0.9)}</linearGradient>`,
  );
  camadas.push(`<rect x="1060" y="60" width="180" height="2" fill="url(#cadente)" transform="rotate(18 1150 61)"/>`);

  /*
   * Planeta: caixa 460x460 em (1150, 600). "circle at 30% 30%" do CSS mede as paradas
   * ate o canto mais distante (farthest-corner): do ponto (138, 138) da caixa ate
   * (460, 460) sao 455,4px. Por isso o gradiente fica em userSpaceOnUse com esse raio.
   */
  definicoes.push(filtroDeDesfoque('desfoque-40', 40));
  definicoes.push(
    `<radialGradient id="planeta" gradientUnits="userSpaceOnUse" cx="1288" cy="738" r="455.4">${parada(0, '#60A5FA', 1)}${parada(0.35, '#1D4ED8', 1)}${parada(0.75, '#0B1533', 1)}</radialGradient>`,
  );
  camadas.push(`<circle cx="1380" cy="830" r="240" fill="#3B82F6" fill-opacity="0.35" filter="url(#desfoque-40)"/>`);
  camadas.push(`<circle cx="1380" cy="830" r="230" fill="url(#planeta)"/>`);

  /*
   * Anel: <div> de 640x130 com borda de 3px e border-radius 999px = uma pilula (e nao
   * uma elipse), 646x136 por fora, girada -12 graus em torno do centro. O traco do SVG
   * fica no meio da borda, por isso a caixa encolhe 1,5px de cada lado.
   */
  camadas.push(
    `<rect x="1061.5" y="761.5" width="643" height="133" rx="66.5" fill="none" stroke="#5EEAD4" stroke-opacity="0.55" stroke-width="3" transform="rotate(-12 1383 828)"/>`,
  );

  return montar(definicoes, camadas);
}

function claro() {
  const definicoes = [];
  const camadas = [];

  /*
   * linear-gradient(160deg, ...) em 1440x900: a linha do gradiente passa pelo centro
   * com comprimento |L*sen| + |A*cos| = 1338,5px. Pontos calculados a partir disso.
   */
  definicoes.push(
    `<linearGradient id="ceu" gradientUnits="userSpaceOnUse" x1="491.1" y1="-179.1" x2="948.9" y2="1079.1">${parada(0, '#F4F8FF', 1)}${parada(0.45, '#E8F1FF', 1)}${parada(1, '#FFF3DC', 1)}</linearGradient>`,
  );
  camadas.push(`<rect width="${LARGURA}" height="${ALTURA}" fill="url(#ceu)"/>`);

  const brilhos = [
    elipseDeBrilho('brilho-turquesa', 520, -260, 900, 620, parada(0, '#5EEAD4', 0.28) + parada(1, '#5EEAD4', 0)),
    elipseDeBrilho('brilho-azul', -200, 380, 820, 720, parada(0, '#60A5FA', 0.22) + parada(1, '#60A5FA', 0)),
    elipseDeBrilho('brilho-pessego', 860, 350, 820, 720, parada(0, '#FDBA74', 0.22) + parada(1, '#FDBA74', 0)),
  ];
  for (const brilho of brilhos) {
    definicoes.push(brilho.gradiente);
    camadas.push(brilho.forma);
  }

  const faixa = elipseDeBrilho('faixa-clara', 180, 260, 1500, 180, parada(0, '#FFFFFF', 0.7) + parada(1, '#FFFFFF', 0));
  definicoes.push(faixa.gradiente);
  camadas.push(`<g transform="rotate(-16 930 350)">${faixa.forma}</g>`);

  const coresDaPoeira = ['#93C5FD', '#BFDBFE', '#60A5FA', '#5EEAD4', '#FCD34D', '#FDBA74'];
  camadas.push(desenharEstrelas(sortearEstrelas(coresDaPoeira, 0.3, 0.45)));

  // Orbitas: pilulas de borda 1px (mesmo raciocinio do anel do planeta).
  camadas.push(
    `<rect x="450.5" y="80.5" width="1861" height="1501" rx="750.5" fill="none" stroke="#F59E0B" stroke-opacity="0.18"/>`,
  );
  camadas.push(
    `<rect x="730.5" y="280.5" width="1301" height="1101" rx="550.5" fill="none" stroke="#F59E0B" stroke-opacity="0.24"/>`,
  );

  const coroa = elipseDeBrilho(
    'coroa',
    890,
    340,
    980,
    980,
    parada(0, '#FDE047', 0.45) + parada(0.6, '#FDBA74', 0.18) + parada(1, '#FDBA74', 0),
  );
  definicoes.push(coroa.gradiente);
  camadas.push(coroa.forma);

  /*
   * Sol: caixa 460x460 em (1150, 600), "circle at 38% 38%": do ponto (174,8, 174,8) ate
   * o canto (460, 460) sao 403,3px. As duas sombras do CSS viram dois circulos
   * desfocados, o mais largo por baixo (no box-shadow, a primeira sombra fica por cima).
   */
  definicoes.push(filtroDeDesfoque('desfoque-45', 45));
  definicoes.push(filtroDeDesfoque('desfoque-100', 100));
  definicoes.push(
    `<radialGradient id="sol" gradientUnits="userSpaceOnUse" cx="1324.8" cy="774.8" r="403.3">${parada(0, '#FFFBEA', 1)}${parada(0.28, '#FDE68A', 1)}${parada(0.58, '#FBBF24', 1)}${parada(0.82, '#F59E0B', 1)}${parada(1, '#EA580C', 1)}</radialGradient>`,
  );
  camadas.push(`<circle cx="1380" cy="830" r="310" fill="#FDE047" fill-opacity="0.3" filter="url(#desfoque-100)"/>`);
  camadas.push(`<circle cx="1380" cy="830" r="260" fill="#FBBF24" fill-opacity="0.55" filter="url(#desfoque-45)"/>`);
  camadas.push(`<circle cx="1380" cy="830" r="230" fill="url(#sol)"/>`);

  return montar(definicoes, camadas);
}

function montar(definicoes, camadas) {
  return [
    `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${LARGURA} ${ALTURA}" width="${LARGURA}" height="${ALTURA}">`,
    `<!-- Gerado por frontend/scripts/gerar-fundo-espacial.mjs. Nao edite a mao. -->`,
    `<defs>${definicoes.join('')}</defs>`,
    camadas.join('\n'),
    `</svg>`,
    '',
  ].join('\n');
}

const pastaPublica = new URL('../public/', import.meta.url);
writeFileSync(new URL('fundo-escuro.svg', pastaPublica), escuro());
writeFileSync(new URL('fundo-claro.svg', pastaPublica), claro());
console.log('fundo-escuro.svg e fundo-claro.svg gerados em frontend/public/');
