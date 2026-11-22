"""Objetos de cena recorrentes (personagens.md, seções 5 e 6)."""
import os
import random

import pixel
import personagens
from pixel import Tela


def nave():
    t = Tela(200, 72)
    # cúpula iluminada por dentro em roxo
    t.elipse(68, 4, 132, 50, '#DBEAFE')
    t.elipse(72, 12, 128, 50, '#A78BFA')
    t.elipse(80, 22, 120, 50, '#7C3AED')
    t.ret(78, 10, 82, 12, '#FFFFFF')
    t.ret(84, 7, 90, 8, '#FFFFFF')
    # casco prata com placas lilás
    t.elipse(4, 40, 196, 70, '#8391B5')
    t.elipse(0, 30, 199, 60, '#C7D3F2')
    for x in range(20, 190, 22):
        t.ret(x, 38, x + 10, 41, '#9B7FD4')
    # anel de luzes amarelas na borda
    for x in range(8, 194, 12):
        t.ret(x, 48, x + 2, 50, '#FACC15')
    t.contorno()
    return t.img


def feixe():
    t = Tela(120, 180)
    def cone(d):
        d.polygon([(48, 0), (72, 0), (119, 179), (0, 179)], fill=(147, 197, 253, 110))
        d.polygon([(54, 0), (66, 0), (90, 179), (30, 179)], fill=(219, 234, 254, 120))
    t.translucido(cone)
    sorteio = random.Random(9)
    for _ in range(60):
        y = sorteio.randint(0, 179)
        meia_largura = 12 + y * 0.32
        x = int(60 + sorteio.uniform(-meia_largura, meia_largura))
        t.px(x, y, '#5EEAD4')
    return t.img


def artigo(aprovado=False):
    t = Tela(30, 36)
    if aprovado:
        t.ret(1, 1, 28, 34, '#16A34A')
    t.ret(6, 3, 25, 31, '#C7D3F2')
    t.ret(4, 5, 23, 33, '#E9EEF8')
    t.ret(7, 8, 18, 9, '#475569')
    for i, fim in enumerate([20, 18, 20, 15, 20, 19, 12, 20]):
        t.ret(7, 12 + i * 2 + i // 4, fim, 12 + i * 2 + i // 4, '#94A3B8')
    t.contorno()
    return t.img


def pagina_de_critica():
    t = Tela(26, 32)
    t.poligono([(3, 2), (21, 2), (23, 6), (21, 10), (23, 15), (21, 20), (23, 25), (21, 29), (3, 29)], '#E9EEF8')
    for i in range(8):
        t.ret(6, 6 + i * 3, 17 - (i % 3) * 2, 6 + i * 3, '#94A3B8')
    # marcas vermelhas: o único lugar do vídeo onde aparece o vermelho de erro
    t.linha([(6, 8), (17, 20)], '#DC2626', largura=2)
    t.linha([(17, 8), (6, 20)], '#DC2626', largura=2)
    t.linha([(5, 24), (9, 22), (12, 25), (16, 22), (19, 25)], '#DC2626')
    t.contorno()
    return t.img


def fichas():
    t = Tela(40, 22)
    def cartoes(d):
        for x, y in [(2, 10), (15, 3), (28, 10)]:
            d.rectangle([x, y, x + 9, y + 7], fill=(94, 234, 212, 200))
            d.line([(x + 2, y + 2), (x + 7, y + 2)], fill=(15, 118, 110, 255))
            d.line([(x + 2, y + 4), (x + 5, y + 4)], fill=(15, 118, 110, 255))
    t.translucido(cartoes)
    return t.img


# Aro de cada selo: mesma cor da medalha da plataforma (frontend/public/medalha-faseN.png)
AROS = {1: ('#C7D3F2', '#8391B5'), 2: ('#3B82F6', '#1D4ED8'), 3: ('#5EEAD4', '#14B8A6'),
        4: ('#FB923C', '#C2410C'), 5: ('#FACC15', '#B45309')}


def selo(fase):
    """Selo de patch espacial redesenhado em pixel art, sem texto (o nome entra no CapCut)."""
    t = Tela(42, 42)
    claro, escuro = AROS[fase]
    if fase == 5:
        hexagono = [(21, 1), (39, 11), (39, 31), (21, 41), (3, 31), (3, 11)]
        t.poligono(hexagono, escuro)
        t.poligono([(21, 3), (37, 12), (37, 30), (21, 39), (5, 30), (5, 12)], claro)
        t.poligono([(21, 6), (34, 13), (34, 29), (21, 36), (8, 29), (8, 13)], '#0B1533')
    else:
        t.elipse(1, 1, 40, 40, escuro)
        t.elipse(2, 2, 39, 39, claro)
        t.elipse(5, 5, 36, 36, '#0B1533')
    # fundo de espaço dentro do selo
    t.nebulosa(18, 18, 11, 7, ['#1E1B4B', '#2E1065'], fase)
    t.estrelas(9, 9, 32, 32, 10, fase, ['#FFFFFF', '#DBEAFE'])
    ICONES[fase](t)
    t.contorno()
    return t.img


def _pena(t):
    t.poligono([(27, 9), (30, 11), (20, 27), (17, 28), (18, 25)], '#F1F5F9')
    t.linha([(28, 10), (18, 26)], '#C7D3F2')
    t.linha([(18, 27), (15, 31)], '#FACC15')
    t.ret(12, 30, 22, 31, '#E9EEF8')


def _livro(t):
    t.poligono([(9, 15), (20, 17), (20, 29), (9, 27)], '#E9EEF8')
    t.poligono([(22, 17), (33, 15), (33, 27), (22, 29)], '#E9EEF8')
    t.ret(20, 17, 21, 29, '#8391B5')
    t.elipse(13, 19, 18, 23, '#7C3AED')
    t.elipse(24, 19, 30, 23, '#5EEAD4')
    t.px(15, 21, '#FFFFFF')
    t.px(27, 21, '#FFFFFF')


def _frasco(t):
    t.ret(18, 9, 23, 15, '#DBEAFE')
    t.ret(17, 9, 24, 10, '#C7D3F2')
    t.poligono([(18, 15), (23, 15), (31, 31), (10, 31)], '#DBEAFE')
    t.poligono([(15, 23), (26, 23), (31, 31), (10, 31)], '#5EEAD4')
    t.px(19, 27, '#FFFFFF')
    t.px(23, 25, '#FFFFFF')


def _grafico(t):
    t.ret(10, 30, 32, 31, '#F1F5F9')
    t.ret(10, 10, 11, 31, '#F1F5F9')
    for i, altura in enumerate([6, 10, 8, 14]):
        x = 14 + i * 5
        t.ret(x, 29 - altura, x + 3, 29, ['#5EEAD4', '#FACC15'][i % 2])
    t.linha([(13, 20), (19, 15), (24, 17), (31, 10)], '#FB923C')


def _coroa_sobre_rolo(t):
    t.poligono([(13, 20), (13, 12), (17, 16), (21, 10), (25, 16), (29, 12), (29, 20)], '#FACC15')
    t.px(21, 13, '#C8323C')
    t.px(15, 15, '#5EEAD4')
    t.px(27, 15, '#5EEAD4')
    t.ret(11, 23, 31, 29, '#E9EEF8')
    t.ret(9, 22, 11, 30, '#C7D3F2')
    t.ret(31, 22, 33, 30, '#C7D3F2')
    t.ret(14, 25, 28, 25, '#94A3B8')
    t.ret(14, 27, 24, 27, '#94A3B8')


ICONES = {1: _pena, 2: _livro, 3: _frasco, 4: _grafico, 5: _coroa_sobre_rolo}


def caixa_de_dialogo(com_artigon):
    """Sobreposição 320x180 no estilo da caixa de fala do jogo (o texto entra no CapCut)."""
    t = Tela(320, 180)
    def painel(d):
        d.rectangle([6, 126, 313, 175], fill=(11, 21, 51, 225))
        d.rectangle([14, 114, 124, 126], fill=(11, 21, 51, 235))
    t.translucido(painel)
    for x0, y0, x1, y1 in [(6, 126, 313, 175), (14, 114, 124, 126)]:
        t.d.rectangle([x0, y0, x1, y1], outline=pixel.rgba('#E8C07A'))
        t.d.rectangle([x0 + 2, y0 + 2, x1 - 2, y1 - 2], outline=pixel.rgba('#22346A'))
    # setinha de "continuar", como no jogo
    t.poligono([(156, 168), (164, 168), (160, 172)], '#C7D3F2')
    if com_artigon:
        rosto = personagens.artigon('frente', 'sereno').crop((12, 0, 46, 32))
        t.img.alpha_composite(rosto, (14, 134))
    return t.img


def gerar(destino, exportar_sprite):
    for com_artigon, nome in [(False, 'caixa-de-dialogo'), (True, 'caixa-de-dialogo-artigon')]:
        caixa = caixa_de_dialogo(com_artigon)
        caixa.save(os.path.join(destino, 'nativo', nome + '.png'))
        pixel.ampliar(caixa, 6).save(os.path.join(destino, nome + '.png'))
    exportar_sprite(nave(), destino, 'nave')
    exportar_sprite(feixe(), destino, 'feixe-de-abducao')
    exportar_sprite(artigo(), destino, 'artigo')
    exportar_sprite(artigo(aprovado=True), destino, 'artigo-aprovado')
    exportar_sprite(pagina_de_critica(), destino, 'pagina-de-critica')
    exportar_sprite(fichas(), destino, 'fichas-do-artigon')
    for fase in range(1, 6):
        exportar_sprite(selo(fase), destino, 'selo-fase%d' % fase)
