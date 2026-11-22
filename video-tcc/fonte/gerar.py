"""Gera todos os assets do vídeo em video-tcc/assets/.

Uso (a partir da raiz do repositório):  python video-tcc/fonte/gerar.py

Para cada personagem, vista e expressão:
  <nome>-<variante>.svg             grade nativa, um <rect> por trecho de pixels
  <nome>-<variante>.png             1920x1080, fundo transparente
  <nome>-<variante>-fundo.png       1920x1080, sobre o azul-noite #050A1C
  nativo/<nome>-<variante>.png      tamanho nativo, para compor cenas (escala 6)
"""
import os
import sys

from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(__file__))
import pixel  # noqa: E402
import personagens  # noqa: E402

RAIZ = os.path.join(os.path.dirname(__file__), '..', 'assets')
FUNDO = '#050A1C'

# Tamanho do pixel nas cenas: 320x180 nativos x 6 = 1920x1080.
# Personagens e cenários compostos sempre nessa escala, para a grade bater.
ESCALA_DE_CENA = 6

VARIANTES = {
    'estudante': [('frente', 'frente', 'neutro'),
                  ('tres-quartos', 'tres-quartos', 'neutro'),
                  ('surpresa', 'frente', 'surpresa'),
                  ('determinado', 'frente', 'determinado'),
                  ('alegria', 'frente', 'alegria')],
    'artigon': [('frente', 'frente', 'sereno'),
                ('tres-quartos', 'tres-quartos', 'sereno'),
                ('avaliador', 'frente', 'avaliador'),
                ('ameacador', 'frente', 'ameacador'),
                ('orgulho', 'frente', 'orgulho')],
    'piloto': [('frente', 'frente', 'curioso'),
               ('tres-quartos', 'tres-quartos', 'curioso'),
               ('comemora', 'frente', 'comemora'),
               ('assustado', 'frente', 'assustado'),
               ('aponta', 'frente', 'aponta')],
}

DESENHOS = {'estudante': personagens.estudante,
            'artigon': personagens.artigon,
            'piloto': personagens.piloto}

ROTULOS = {'frente': 'Frente', 'tres-quartos': '3/4', 'surpresa': 'Surpresa',
           'determinado': 'Determinado', 'alegria': 'Alegria', 'avaliador': 'Avaliador',
           'ameacador': 'Ameaçador (boss)', 'orgulho': 'Orgulho de mentor',
           'comemora': 'Comemora', 'assustado': 'Assustado', 'aponta': 'Aponta o caminho'}

NOMES = {'estudante': 'Estudante', 'artigon': 'Artigon, o Arquivista', 'piloto': 'O Piloto'}


def pasta(*partes):
    caminho = os.path.join(RAIZ, *partes)
    os.makedirs(caminho, exist_ok=True)
    return caminho


def exportar_sprite(img, pasta_destino, nome):
    escala = pixel.escala_que_cabe(img, 1500, 960)
    pixel.quadro_1920(img, escala).save(os.path.join(pasta_destino, nome + '.png'))
    pixel.quadro_1920(img, escala, FUNDO).save(os.path.join(pasta_destino, nome + '-fundo.png'))
    pixel.salvar_svg(img, os.path.join(pasta_destino, nome + '.svg'), escala)
    img.save(os.path.join(pasta(os.path.relpath(pasta_destino, RAIZ), 'nativo'), nome + '.png'))


def gerar_personagens():
    sprites = {}
    for personagem, variantes in VARIANTES.items():
        destino = pasta('personagens', personagem)
        sprites[personagem] = []
        for sufixo, vista, expressao in variantes:
            img = DESENHOS[personagem](vista, expressao)
            exportar_sprite(img, destino, personagem + '-' + sufixo)
            sprites[personagem].append((sufixo, img))
        ficha(personagem, sprites[personagem])
    elenco(sprites)


def ficha(personagem, lista):
    """Folha de referência: as cinco variantes lado a lado, mesma escala."""
    quadro = Image.new('RGBA', (1920, 1080), pixel.rgba(FUNDO))
    desenho = ImageDraw.Draw(quadro)
    desenho.text((80, 50), NOMES[personagem], font=pixel.fonte(56), fill=pixel.rgba('#5EEAD4'))
    maior_altura = max(img.height for _, img in lista)
    maior_largura = max(img.width for _, img in lista)
    escala = min(760 // maior_altura, 340 // maior_largura)
    for i, (sufixo, img) in enumerate(lista):
        grande = pixel.ampliar(img, escala)
        centro_x = 192 + i * 384
        base_y = 940
        quadro.alpha_composite(grande, (centro_x - grande.width // 2, base_y - grande.height))
        rotulo = ROTULOS[sufixo]
        largura_texto = desenho.textlength(rotulo, font=pixel.fonte(30))
        desenho.text((centro_x - largura_texto / 2, 975), rotulo, font=pixel.fonte(30),
                     fill=pixel.rgba('#C7D3F2'))
    quadro.save(os.path.join(pasta('personagens'), 'ficha-' + personagem + '.png'))


def elenco(sprites):
    """Os três personagens na mesma escala, para conferir as alturas relativas."""
    quadro = Image.new('RGBA', (1920, 1080), pixel.rgba(FUNDO))
    desenho = ImageDraw.Draw(quadro)
    desenho.text((80, 50), 'Elenco em escala', font=pixel.fonte(56), fill=pixel.rgba('#5EEAD4'))
    escala = 9
    base_y = 990
    estudante = pixel.ampliar(sprites['estudante'][0][1], escala)
    artigon = pixel.ampliar(sprites['artigon'][0][1], escala)
    piloto = pixel.ampliar(sprites['piloto'][0][1], escala)
    quadro.alpha_composite(estudante, (620, base_y - estudante.height))
    quadro.alpha_composite(artigon, (1080, base_y - artigon.height))
    # o Piloto flutua na altura do ombro do estudante (y nativo ~ 28)
    ombro_y = base_y - estudante.height + 24 * escala
    quadro.alpha_composite(piloto, (300, ombro_y - piloto.height // 2))
    desenho.line([(120, base_y), (1800, base_y)], fill=pixel.rgba('#22346A'), width=4)
    quadro.save(os.path.join(pasta('personagens'), 'elenco.png'))


if __name__ == '__main__':
    gerar_personagens()
    if len(sys.argv) == 1 or 'cenarios' in sys.argv:
        try:
            import cenarios
            cenarios.gerar(pasta('cenarios'), ESCALA_DE_CENA)
        except ImportError:
            pass
    if len(sys.argv) == 1 or 'objetos' in sys.argv:
        try:
            import objetos
            objetos.gerar(pasta('objetos'), exportar_sprite)
        except ImportError:
            pass
    print('assets gerados em', os.path.abspath(RAIZ))
