"""Cenários de fundo, 320x180 nativos (x6 = 1920x1080).

Composição frontal com piso em perspectiva, como uma cena de RPG 16 bits.
O centro do piso (x 110..210, y 120..170) fica livre para os personagens.
"""
import math
import os
import random

from PIL import ImageDraw

import pixel
from pixel import Tela

W = 320
H = 180
LINHA_DO_PISO = 113

ESPACO = '#050A1C'
ESTRELAS = ['#FFFFFF', '#DBEAFE', '#FDE68A', '#5EEAD4']

# nave por dentro (herdado das salas do jogo)
LILAS = '#A88BD8'
LILAS_S = '#6F56A8'
LILAS_L = '#C2ABEA'
METAL = '#8EA2D8'
METAL_S = '#4B5A8A'
PRATA = '#C7D3F2'
PRATA_S = '#8391B5'
PISO = '#6B7280'
PISO_S = '#4B5563'
GRADE = '#374151'


# ------------------------------------------------------------------ peças comuns

def piso_em_perspectiva(t, cor, cor_linha, ponto_de_fuga_y=20):
    t.ret(0, LINHA_DO_PISO, W - 1, H - 1, cor)
    for y in [113, 117, 122, 128, 135, 143, 152, 162, 173]:
        t.linha([(0, y), (W - 1, y)], cor_linha)
    for x_base in range(-280, 600, 40):
        fator = (LINHA_DO_PISO - ponto_de_fuga_y) / (H - 1 - ponto_de_fuga_y)
        x_topo = 160 + (x_base - 160) * fator
        t.linha([(x_topo, LINHA_DO_PISO), (x_base, H - 1)], cor_linha)


def parede_de_paineis(t, cor, cor_junta, cor_detalhe, y1=LINHA_DO_PISO - 1):
    t.ret(0, 0, W - 1, y1, cor)
    t.ret(0, 0, W - 1, 5, cor_junta)
    t.ret(0, y1 - 6, W - 1, y1, cor_junta)
    for x in range(0, W, 32):
        t.linha([(x, 6), (x, y1 - 7)], cor_junta)
        t.ret(x + 6, 12, x + 25, 14, cor_detalhe)
        t.ret(x + 6, y1 - 16, x + 25, y1 - 14, cor_detalhe)
    # luzinhas laranja e amarelas no rodapé, como nas salas do jogo
    for x in range(10, W, 32):
        t.ret(x, y1 - 4, x + 1, y1 - 3, '#FB923C')
        t.ret(x + 14, y1 - 4, x + 15, y1 - 3, '#FACC15')


def janela_para_o_espaco(t, x0, y0, x1, y1, semente, planeta=True):
    t.ret(x0 - 3, y0 - 3, x1 + 3, y1 + 3, LILAS_S)
    t.degrade_vertical(x0, y0, x1, y1, [ESPACO, '#0B1533', '#111D40'])
    t.nebulosa((x0 + x1) // 2 - 30, (y0 + y1) // 2, 50, 18, ['#2E1065', '#7C3AED'], semente)
    t.nebulosa(x0 + 30, y0 + 12, 26, 10, ['#0F766E', '#14B8A6'], semente + 1)
    t.estrelas(x0, y0, x1, y1, 90, semente, ESTRELAS)
    if planeta:
        # anel atrás, planeta, e só a metade da frente do anel por cima
        cx = x1 - 40
        cy = y0 + 25
        t.aro(cx - 24, cy - 6, cx + 24, cy + 6, '#B45309')
        t.elipse(cx - 13, cy - 13, cx + 13, cy + 13, '#1D4ED8')
        t.elipse(cx - 12, cy - 13, cx + 6, cy + 6, '#3B82F6')
        t.elipse(cx - 8, cy - 10, cx - 2, cy - 5, '#93C5FD')
        t.d.arc([cx - 24, cy - 6, cx + 24, cy + 6], 0, 180, fill=pixel.rgba('#FDE68A'))


def vaso_com_planta(t, x, y):
    t.ret(x - 6, y - 10, x + 6, y, '#F1F5F9')
    t.ret(x - 6, y - 10, x + 6, y - 9, PRATA_S)
    for dx, dy, cor in [(-8, -20, '#2E6B3A'), (0, -26, '#4C9A55'), (8, -20, '#2E6B3A'),
                        (-4, -24, '#4C9A55'), (4, -23, '#2E6B3A')]:
        t.poligono([(x, y - 10), (x + dx, y + dy), (x + dx // 2 + 2, y + dy + 4)], cor)


# ------------------------------------------------------------------- Terra

PALETAS_TERRA = {
    'noite': {
        'ceu': [ESPACO, '#0B1533', '#1A2A55', '#24386B'],
        'nuvem': '#2A3A66', 'nuvem_s': '#1E2A4F',
        'morro': '#14233F', 'copa_longe': '#173B2A',
        'grama': '#24492F', 'grama_l': '#2F5D3A',
        'caminho': '#8C7A56', 'caminho_s': '#6E5F43',
        'agua': '#1F5F6B', 'agua_l': '#3E8A96',
        'madeira': '#4A3526', 'madeira_l': '#5E4532',
        'copa': '#1E4A33', 'copa_l': '#2B6244', 'tronco': '#3B2A1E',
        'janela': '#FACC15', 'casa': '#1C2742', 'telhado': '#3A2230',
        'flor': '#C8323C',
    },
    'amanhecer': {
        'ceu': ['#7FA7E8', '#C4B5FD', '#FDBA74', '#FDE68A'],
        'nuvem': '#FED7AA', 'nuvem_s': '#FDBA74',
        'morro': '#6B8F71', 'copa_longe': '#3F7D4E',
        'grama': '#4F9A55', 'grama_l': '#6FB765',
        'caminho': '#D9B878', 'caminho_s': '#B8955A',
        'agua': '#7DD3E8', 'agua_l': '#DBEAFE',
        'madeira': '#8B5E3C', 'madeira_l': '#A97A50',
        'copa': '#2F7A44', 'copa_l': '#4C9A55', 'tronco': '#6B4430',
        'janela': '#FDE68A', 'casa': '#C7B8A3', 'telhado': '#9C4A3C',
        'flor': '#C8323C',
    },
}


def terra(momento):
    c = PALETAS_TERRA[momento]
    t = Tela(W, H)
    t.degrade_vertical(0, 0, W - 1, 96, c['ceu'])
    if momento == 'noite':
        t.estrelas(0, 0, W - 1, 70, 120, 7, ['#FFFFFF', '#DBEAFE', '#FDE68A'])
        t.elipse(240, 14, 262, 36, '#F1F5F9')
        t.elipse(246, 18, 252, 24, '#C7D3F2')
        t.elipse(253, 27, 257, 31, '#C7D3F2')
    else:
        t.elipse(180, 52, 216, 88, '#FDE68A')
        t.elipse(187, 59, 209, 81, '#FFF7D6')
    # nuvens
    for cx, cy, largura in [(60, 30, 40), (150, 18, 30), (290, 50, 34)]:
        # nuvem com três gomos e base reta (nada de silhueta de disco voador)
        metade = largura // 2
        t.elipse(cx - metade, cy - 6, cx - metade + 18, cy + 4, c['nuvem_s'])
        t.elipse(cx - 10, cy - 12, cx + 10, cy + 4, c['nuvem_s'])
        t.elipse(cx + metade - 18, cy - 7, cx + metade, cy + 4, c['nuvem_s'])
        t.elipse(cx - 8, cy - 11, cx + 6, cy, c['nuvem'])
        t.elipse(cx - metade + 3, cy - 5, cx - metade + 15, cy + 1, c['nuvem'])
        t.ret(cx - metade + 4, cy + 1, cx + metade - 4, cy + 4, c['nuvem_s'])
    # morros e mata ao longe
    t.poligono([(0, 92), (40, 80), (90, 88), (150, 78), (210, 86), (270, 76), (319, 84), (319, 100), (0, 100)],
               c['morro'])
    for x in range(-6, W + 6, 11):
        altura = 6 + (x * 7) % 5
        t.elipse(x - 7, 92 - altura, x + 7, 100, c['copa_longe'])
    # casa ao longe, com a janela acesa ("quase chegando em casa")
    t.ret(212, 78, 236, 96, c['casa'])
    t.poligono([(208, 79), (224, 68), (240, 79)], c['telhado'])
    t.ret(218, 84, 223, 89, c['janela'])
    t.ret(228, 88, 232, 96, c['madeira'])
    # grama
    t.ret(0, 97, W - 1, H - 1, c['grama'])
    sorteio = random.Random(3)
    for _ in range(500):
        x = sorteio.randint(0, W - 1)
        y = sorteio.randint(98, H - 1)
        t.px(x, y, c['grama_l'])
        t.px(x, y - 1, c['grama_l'])
    # caminho de terra até o centro
    t.poligono([(146, 97), (176, 97), (232, 179), (92, 179)], c['caminho'])
    t.linha([(146, 97), (92, 179)], c['caminho_s'], largura=2)
    t.linha([(176, 97), (232, 179)], c['caminho_s'], largura=2)
    for _ in range(40):
        x = sorteio.randint(120, 200)
        y = sorteio.randint(110, 178)
        t.px(x, y, c['caminho_s'])
    # lago à esquerda
    t.elipse(6, 128, 86, 166, c['agua'])
    for y in (138, 146, 154):
        t.linha([(24, y), (44, y)], c['agua_l'])
        t.linha([(54, y + 3), (68, y + 3)], c['agua_l'])
    # cerca à direita
    for i in range(7):
        x = 244 + i * 11
        y = 104 + i * 9
        t.ret(x, y - 14, x + 3, y, c['madeira'])
        t.px(x + 1, y - 14, c['madeira_l'])
    t.linha([(244, 96), (313, 150)], c['madeira'], largura=2)
    t.linha([(244, 101), (313, 155)], c['madeira'], largura=2)
    # arbustos com flores vermelhas (como no jardim do jogo)
    for cx in (98, 206):
        t.elipse(cx - 12, 92, cx + 12, 108, c['copa'])
        t.elipse(cx - 9, 92, cx + 6, 102, c['copa_l'])
        for dx, dy in [(-6, 4), (0, 0), (5, 6), (-2, 8)]:
            t.px(cx + dx, 96 + dy, c['flor'])
    # árvores grandes nas laterais
    for cx, cy in [(26, 70), (300, 64)]:
        t.ret(cx - 4, cy + 10, cx + 4, cy + 56, c['tronco'])
        t.elipse(cx - 28, cy - 22, cx + 28, cy + 26, c['copa'])
        t.elipse(cx - 22, cy - 22, cx + 14, cy + 10, c['copa_l'])
    return t.img


# -------------------------------------------------------------- Fase 1: ponte

def ponte():
    t = Tela(W, H)
    parede_de_paineis(t, LILAS, LILAS_S, LILAS_L)
    janela_para_o_espaco(t, 56, 14, 264, 66, 11)
    for x in (125, 195):
        t.ret(x - 1, 11, x + 1, 69, LILAS_S)
    # três monitores sobre o console
    for i in range(3):
        x0 = 74 + i * 62
        t.ret(x0, 64, x0 + 48, 94, METAL)
        t.ret(x0 + 3, 67, x0 + 45, 90, '#93C5FD')
        t.linha([(x0 + 8, 69), (x0 + 16, 69)], '#DBEAFE')
        t.linha([(x0 + 5, 72), (x0 + 12, 67)], '#DBEAFE')
        for linha_y in (76, 80, 84):
            t.linha([(x0 + 10, linha_y), (x0 + 30 + (linha_y % 7) * 2, linha_y)], '#1D4ED8')
        t.ret(x0 + 21, 94, x0 + 27, 98, METAL_S)
    t.ret(64, 98, 256, 112, PRATA)
    t.ret(64, 104, 256, 112, PRATA_S)
    for x in range(72, 250, 9):
        cor = ['#FACC15', '#FB923C', '#5EEAD4', '#93C5FD'][(x // 9) % 4]
        t.ret(x, 100, x + 3, 101, cor)
    vaso_com_planta(t, 30, 112)
    vaso_com_planta(t, 290, 112)
    piso_em_perspectiva(t, PISO, PISO_S)
    for x0 in (40, 250):
        t.ret(x0, 140, x0 + 30, 152, GRADE)
        for x in range(x0 + 3, x0 + 28, 4):
            t.ret(x, 143, x + 1, 149, '#1F2937')
    return t.img


# --------------------------------------------------------- Fase 2: biblioteca

CORES_DOS_LIVROS = ['#C8323C', '#1D4ED8', '#5EEAD4', '#FACC15', '#7C3AED', '#F1F5F9', '#16A34A', '#FB923C']


def biblioteca():
    t = Tela(W, H)
    parede_de_paineis(t, '#5B6385', '#454C6B', '#6E77A0')
    sorteio = random.Random(21)
    for i in range(5):
        x0 = 14 + i * 60
        t.ret(x0, 24, x0 + 52, 110, '#9C6644')
        t.ret(x0, 22, x0 + 52, 25, '#B98157')
        t.ret(x0 + 3, 28, x0 + 49, 107, '#3B2418')
        for prateleira in range(4):
            base = 47 + prateleira * 20
            t.ret(x0 + 3, base, x0 + 49, base + 2, '#9C6644')
            x = x0 + 4
            while x < x0 + 47:
                largura = sorteio.choice([2, 2, 3])
                altura = sorteio.randint(10, 16)
                cor = sorteio.choice(CORES_DOS_LIVROS)
                t.ret(x, base - altura, x + largura - 1, base - 1, cor)
                if sorteio.random() < 0.3:
                    t.px(x, base - altura + 2, '#FDE68A')
                x += largura
    piso_em_perspectiva(t, '#9CA3AF', '#7C8594')
    # tapete central em perspectiva (o corredor da biblioteca do jogo)
    t.poligono([(140, LINHA_DO_PISO), (180, LINHA_DO_PISO), (236, H - 1), (84, H - 1)], '#3F5560')
    t.linha([(140, LINHA_DO_PISO), (84, H - 1)], '#F1F5F9')
    t.linha([(180, LINHA_DO_PISO), (236, H - 1)], '#F1F5F9')
    # mesa de leitura à esquerda, com livro holográfico turquesa
    t.ret(10, 136, 72, 142, '#B98157')
    t.ret(12, 143, 16, 162, '#6B4430')
    t.ret(66, 143, 70, 162, '#6B4430')
    def holograma(d):
        d.polygon([(30, 135), (52, 135), (58, 118), (24, 118)], fill=(94, 234, 212, 70))
        d.rectangle([28, 112, 41, 120], fill=(94, 234, 212, 170))
        d.rectangle([42, 112, 55, 120], fill=(94, 234, 212, 170))
    t.translucido(holograma)
    return t.img


# --------------------------------------------------------- Fase 3: laboratório

def laboratorio():
    t = Tela(W, H)
    parede_de_paineis(t, LILAS, LILAS_S, LILAS_L)
    t.ret(10, 92, 310, 96, PRATA)
    t.ret(10, 95, 310, 96, PRATA_S)
    for x in range(20, 310, 30):
        t.ret(x, 90, x + 4, 98, PRATA_S)
    for centro in (80, 160, 240):
        t.ret(centro - 18, 6, centro + 18, 20, METAL)
        t.ret(centro - 18, 17, centro + 18, 20, METAL_S)
        t.ret(centro - 12, 12, centro - 10, 14, '#FB923C')
        t.ret(centro + 10, 12, centro + 12, 14, '#FB923C')
        t.ret(centro - 14, 21, centro + 14, 86, '#65D93A')
        t.ret(centro - 14, 21, centro - 12, 86, '#2E8B2E')
        t.ret(centro + 12, 21, centro + 14, 86, '#2E8B2E')
        t.ret(centro - 8, 21, centro - 5, 86, '#A3F05E')
        t.ret(centro - 4, 21, centro - 3, 86, '#D9F99D')
        sorteio = random.Random(centro)
        for _ in range(8):
            t.px(sorteio.randint(centro - 10, centro + 10), sorteio.randint(26, 82), '#F7FEE7')
        t.ret(centro - 20, 86, centro + 20, 104, METAL)
        t.ret(centro - 20, 98, centro + 20, 104, METAL_S)
        t.ret(centro - 16, 89, centro + 16, 90, '#C7D3F2')
    piso_em_perspectiva(t, '#9CA3AF', '#6B7280')
    t.ret(0, LINHA_DO_PISO, W - 1, 126, GRADE)
    for x in range(0, W, 4):
        t.linha([(x, LINHA_DO_PISO), (x, 126)], '#1F2937')
    # caminho xadrez no centro, como no laboratório do jogo
    for i in range(6):
        y = 130 + i * 8
        for x in range(110 - i * 6, 210 + i * 6, 16):
            t.ret(x, y, x + 7, y + 3, PISO)
    return t.img


# ------------------------------------------------- Fase 4: observatório de dados

def observatorio():
    t = Tela(W, H)
    parede_de_paineis(t, '#3A2F66', '#2A2250', '#4B3F7A')
    # janela em arco, maior que a da ponte
    t.elipse(37, 5, 283, 140, LILAS_S)
    t.ret(37, 72, 283, 106, LILAS_S)
    def ceu_em_arco():
        janela = Tela(W, H)
        janela.degrade_vertical(0, 0, W - 1, 106, [ESPACO, '#0B1533', '#111D40'])
        janela.nebulosa(120, 50, 70, 22, ['#2E1065', '#7C3AED'], 41)
        janela.nebulosa(220, 30, 40, 14, ['#0F766E', '#14B8A6'], 42)
        janela.estrelas(0, 0, W - 1, 106, 160, 43, ESTRELAS)
        # galáxia espiral
        for raio in range(2, 16):
            for passo in range(0, 360, 30):
                angulo = math.radians(passo + raio * 18)
                janela.px(int(80 + math.cos(angulo) * raio), int(38 + math.sin(angulo) * raio * 0.5), '#DDD6FE')
        janela.elipse(77, 36, 83, 40, '#FFFFFF')
        return janela.img
    mascara = Tela(W, H)
    mascara.elipse(40, 8, 280, 137, '#FFFFFF')
    mascara.ret(40, 72, 280, 103, '#FFFFFF')
    # a janela termina na linha 103; abaixo disso a máscara não pode deixar buraco
    mascara.ret(0, 104, W - 1, H - 1, '#000000', 0)
    t.img.paste(ceu_em_arco(), (0, 0), mascara.img)
    t.d = ImageDraw.Draw(t.img)
    t.ret(158, 8, 161, 103, LILAS_S)
    t.ret(40, 56, 280, 58, LILAS_S)
    # telas laterais com gráficos
    for x0 in (6, 284):
        t.ret(x0, 30, x0 + 30, 90, METAL_S)
        t.ret(x0 + 2, 32, x0 + 28, 88, '#0B1533')
        for i, altura in enumerate([10, 18, 14, 24, 30]):
            t.ret(x0 + 4 + i * 5, 84 - altura, x0 + 7 + i * 5, 84, ['#5EEAD4', '#FACC15'][i % 2])
        t.linha([(x0 + 4, 50), (x0 + 12, 44), (x0 + 18, 47), (x0 + 26, 36)], '#FB923C')
    piso_em_perspectiva(t, '#2B3046', '#3D4463')
    # mesa holográfica no centro, com o gráfico flutuando
    t.elipse(116, 116, 204, 132, PRATA_S)
    t.elipse(118, 114, 202, 128, PRATA)
    t.elipse(140, 117, 180, 125, '#5EEAD4')
    def holograma(d):
        d.polygon([(140, 121), (180, 121), (206, 62), (114, 62)], fill=(94, 234, 212, 45))
        cores = [(94, 234, 212, 200), (250, 204, 21, 200), (251, 146, 60, 200)]
        alturas = [14, 22, 18, 30, 26, 36]
        for i, altura in enumerate(alturas):
            x = 126 + i * 11
            d.rectangle([x, 104 - altura, x + 7, 104], fill=cores[i % 3])
        d.line([(126, 96), (148, 84), (170, 88), (194, 64)], fill=(255, 255, 255, 230), width=1)
        d.line([(122, 105), (198, 105)], fill=(94, 234, 212, 230))
        d.line([(122, 60), (122, 105)], fill=(94, 234, 212, 230))
    t.translucido(holograma)
    return t.img


# ---------------------------------------------- Fase 5: núcleo da nave (arena)

def nucleo():
    t = Tela(W, H)
    t.degrade_vertical(0, 0, W - 1, H - 1, [ESPACO, '#1A0B3D', '#2E1065', '#1A0B3D'])
    t.estrelas(0, 0, W - 1, 110, 70, 51, ['#DDD6FE', '#A78BFA', '#FFFFFF'])
    # reator: coluna de energia atrás da arena
    t.ret(136, 0, 184, 112, '#2A2250')
    t.ret(144, 0, 176, 112, '#7C3AED')
    t.ret(150, 0, 170, 112, '#A78BFA')
    t.ret(156, 0, 164, 112, '#DDD6FE')
    for y in (18, 46, 74, 100):
        t.aro(124, y - 5, 196, y + 5, '#A78BFA')
    # pilares laterais com faixas de luz amarela
    for x in (22, 70, 238, 286):
        t.ret(x - 7, 10, x + 7, 118, '#2A2250')
        t.ret(x - 7, 10, x - 5, 118, '#3B2F6E')
        for y in range(20, 112, 18):
            t.ret(x - 2, y, x + 2, y + 2, '#FACC15')
    # plataforma circular da arena
    t.elipse(20, 112, 300, 178, '#7C3AED')
    t.elipse(24, 114, 296, 175, '#3B2F5E')
    t.aro(70, 124, 250, 166, '#6D28D9')
    t.aro(120, 134, 200, 156, '#6D28D9')
    for x in range(40, 290, 24):
        t.px(x, 145, '#A78BFA')
    # partículas no ar
    sorteio = random.Random(55)
    for _ in range(40):
        t.px(sorteio.randint(0, W - 1), sorteio.randint(0, 110), sorteio.choice(['#A78BFA', '#FACC15']))
    return t.img


CENARIOS = [
    ('01-terra-noite', lambda: terra('noite')),
    ('02-fase1-ponte-de-comando', ponte),
    ('03-fase2-biblioteca', biblioteca),
    ('04-fase3-laboratorio', laboratorio),
    ('05-fase4-observatorio-de-dados', observatorio),
    ('06-fase5-nucleo-da-nave', nucleo),
    ('07-terra-amanhecer', lambda: terra('amanhecer')),
]


def gerar(destino, escala):
    nativo = os.path.join(destino, 'nativo')
    os.makedirs(nativo, exist_ok=True)
    for nome, desenhar in CENARIOS:
        img = desenhar()
        img.save(os.path.join(nativo, nome + '.png'))
        pixel.ampliar(img, escala).save(os.path.join(destino, nome + '.png'))
