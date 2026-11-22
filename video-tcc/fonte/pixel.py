"""Utilitários de pixel art: tela de baixa resolução, contorno, pontilhado e exportação.

Tudo é desenhado numa grade nativa pequena (um pixel = um "pixel do jogo") e só depois
ampliado em escala inteira com vizinho mais próximo. Assim a grade nunca borra.
"""
import os
import random

from PIL import Image, ImageDraw, ImageFont

CONTORNO = '#0B1533'

# Matriz de Bayer 4x4: decide, pixel a pixel, qual das duas cores de um degradê usar.
# É o pontilhado clássico de jogos 16 bits, sem criar cores intermediárias.
BAYER4 = [[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]]


def rgba(cor, alfa=255):
    h = cor.lstrip('#')
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), alfa)


class Tela:
    def __init__(self, largura, altura, fundo=None):
        if fundo is None:
            cor_inicial = (0, 0, 0, 0)
        else:
            cor_inicial = rgba(fundo)
        self.img = Image.new('RGBA', (largura, altura), cor_inicial)
        self.d = ImageDraw.Draw(self.img)
        self.w = largura
        self.h = altura

    # --- primitivas opacas (substituem o pixel, sem mistura) ---
    def px(self, x, y, cor, alfa=255):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.img.putpixel((x, y), rgba(cor, alfa))

    def ret(self, x0, y0, x1, y1, cor, alfa=255):
        self.d.rectangle([x0, y0, x1, y1], fill=rgba(cor, alfa))

    def elipse(self, x0, y0, x1, y1, cor, alfa=255):
        self.d.ellipse([x0, y0, x1, y1], fill=rgba(cor, alfa))

    def poligono(self, pontos, cor, alfa=255):
        self.d.polygon(pontos, fill=rgba(cor, alfa))

    def linha(self, pontos, cor, alfa=255, largura=1):
        self.d.line(pontos, fill=rgba(cor, alfa), width=largura)

    def aro(self, x0, y0, x1, y1, cor, largura=1):
        self.d.ellipse([x0, y0, x1, y1], outline=rgba(cor), width=largura)

    # --- camada translúcida: vidro, feixe de luz, holograma ---
    def translucido(self, desenhar):
        """Desenha numa camada à parte e mistura por cima (alpha composite)."""
        camada = Image.new('RGBA', (self.w, self.h), (0, 0, 0, 0))
        desenhar(ImageDraw.Draw(camada))
        self.img = Image.alpha_composite(self.img, camada)
        self.d = ImageDraw.Draw(self.img)

    # --- contorno de 1 px por fora da silhueta ---
    def contorno(self, cor=CONTORNO):
        original = self.img.copy().load()
        destino = self.img.load()
        for y in range(self.h):
            for x in range(self.w):
                if original[x, y][3] != 0:
                    continue
                vizinhos = [(x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)]
                for vx, vy in vizinhos:
                    if 0 <= vx < self.w and 0 <= vy < self.h and original[vx, vy][3] > 0:
                        destino[x, y] = rgba(cor)
                        break

    # --- degradê vertical pontilhado ---
    def degrade_vertical(self, x0, y0, x1, y1, cores):
        altura = max(1, y1 - y0)
        for y in range(y0, y1 + 1):
            t = (y - y0) / altura * (len(cores) - 1)
            i = min(int(t), len(cores) - 2)
            fracao = t - i
            for x in range(x0, x1 + 1):
                limiar = (BAYER4[y % 4][x % 4] + 0.5) / 16
                if fracao > limiar:
                    self.px(x, y, cores[i + 1])
                else:
                    self.px(x, y, cores[i])

    def estrelas(self, x0, y0, x1, y1, quantidade, semente, cores):
        sorteio = random.Random(semente)
        for _ in range(quantidade):
            x = sorteio.randint(x0, x1)
            y = sorteio.randint(y0, y1)
            cor = sorteio.choice(cores)
            self.px(x, y, cor)
            if sorteio.random() < 0.08:
                # estrela maior, em cruz
                self.px(x - 1, y, cor, 140)
                self.px(x + 1, y, cor, 140)
                self.px(x, y - 1, cor, 140)
                self.px(x, y + 1, cor, 140)

    def nebulosa(self, cx, cy, rx, ry, cores, semente):
        """Mancha pontilhada: quanto mais perto do centro, mais densa a cor interna."""
        sorteio = random.Random(semente)
        for y in range(cy - ry, cy + ry + 1):
            for x in range(cx - rx, cx + rx + 1):
                dx = (x - cx) / rx
                dy = (y - cy) / ry
                distancia = dx * dx + dy * dy
                if distancia > 1:
                    continue
                ruido = sorteio.random() * 0.35
                limiar = (BAYER4[y % 4][x % 4] + 0.5) / 16
                intensidade = 1 - distancia - ruido
                if intensidade > 0.55 and limiar < 0.5:
                    self.px(x, y, cores[1])
                elif intensidade > 0.15 and limiar < intensidade:
                    self.px(x, y, cores[0])


# ---------------------------------------------------------------- exportação

def ampliar(img, escala):
    return img.resize((img.width * escala, img.height * escala), Image.NEAREST)


def escala_que_cabe(img, largura_max, altura_max):
    escala_x = largura_max // img.width
    escala_y = altura_max // img.height
    return max(1, min(escala_x, escala_y))


def quadro_1920(img, escala, fundo=None):
    """Centraliza o sprite ampliado num quadro 1920x1080."""
    if fundo is None:
        quadro = Image.new('RGBA', (1920, 1080), (0, 0, 0, 0))
    else:
        quadro = Image.new('RGBA', (1920, 1080), rgba(fundo))
    grande = ampliar(img, escala)
    x = (1920 - grande.width) // 2
    y = (1080 - grande.height) // 2
    quadro.alpha_composite(grande, (x, y))
    return quadro


def salvar_svg(img, caminho, escala):
    """Um <rect> por trecho horizontal de pixels da mesma cor."""
    largura, altura = img.size
    pixels = img.load()
    partes = []
    for y in range(altura):
        x = 0
        while x < largura:
            cor = pixels[x, y]
            if cor[3] == 0:
                x += 1
                continue
            inicio = x
            while x < largura and pixels[x, y] == cor:
                x += 1
            hexa = '#%02X%02X%02X' % (cor[0], cor[1], cor[2])
            opacidade = ''
            if cor[3] < 255:
                opacidade = ' fill-opacity="%.2f"' % (cor[3] / 255)
            partes.append('<rect x="%d" y="%d" width="%d" height="1" fill="%s"%s/>'
                          % (inicio, y, x - inicio, hexa, opacidade))
    cabecalho = ('<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 %d %d" width="%d" height="%d" '
                 'shape-rendering="crispEdges">\n' % (largura, altura, largura * escala, altura * escala))
    with open(caminho, 'w', encoding='utf-8') as arquivo:
        arquivo.write(cabecalho)
        arquivo.write('\n'.join(partes))
        arquivo.write('\n</svg>\n')


def fonte(tamanho, negrito=True):
    candidatos = ['C:/Windows/Fonts/segoeuib.ttf', 'C:/Windows/Fonts/arialbd.ttf']
    if not negrito:
        candidatos = ['C:/Windows/Fonts/segoeui.ttf', 'C:/Windows/Fonts/arial.ttf']
    for caminho in candidatos:
        if os.path.exists(caminho):
            return ImageFont.truetype(caminho, tamanho)
    return ImageFont.load_default()
