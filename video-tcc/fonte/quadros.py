"""Imagens de base das cenas do roteiro (primeiro quadro de cada clipe de IA).

Compõe cenário + personagens + objetos na grade nativa 320x180 e amplia x6.
Uso (a partir da raiz do repositório): python video-tcc/fonte/quadros.py

Regras (personagens.md, seção 1):
- dentro de um quadro, tudo tem o mesmo tamanho de pixel; nenhum sprite é redimensionado
  sozinho. O "plano médio" recorta a cena nativa (240x135) e amplia tudo junto x8, como
  um zoom de câmera: muda o tamanho do pixel entre cenas, nunca dentro da mesma;
- o Estudante nunca é espelhado (o topete mudaria de lado). Artigon e Piloto podem.
"""
import os

from PIL import Image, ImageOps

ASSETS = os.path.join(os.path.dirname(__file__), '..', 'assets')
ESCALA = 6
CHAO = 166  # linha dos pés no piso dos cenários

# Linha nativa do ombro do Estudante, contada do topo do sprite (o Piloto voa nessa altura).
OMBRO_ESTUDANTE = 28


def carregar(caminho_relativo, espelhar=False):
    img = Image.open(os.path.join(ASSETS, caminho_relativo)).convert('RGBA')
    if espelhar:
        img = ImageOps.mirror(img)
    return img


def cenario(nome):
    return carregar('cenarios/nativo/' + nome + '.png')


def personagem(nome, variante, espelhar=False):
    return carregar('personagens/' + nome + '/nativo/' + nome + '-' + variante + '.png', espelhar)


def objeto(nome, espelhar=False):
    return carregar('objetos/nativo/' + nome + '.png', espelhar)


def de_pe(quadro, sprite, centro_x, chao=CHAO):
    """Cola o sprite com os pés na linha do chão."""
    quadro.alpha_composite(sprite, (centro_x - sprite.width // 2, chao - sprite.height))


def em(quadro, sprite, centro_x, centro_y):
    quadro.alpha_composite(sprite, (centro_x - sprite.width // 2, centro_y - sprite.height // 2))


def piloto_no_ombro(quadro, piloto, centro_x, chao=CHAO):
    altura_estudante = 62
    centro_y = chao - altura_estudante + OMBRO_ESTUDANTE
    em(quadro, piloto, centro_x, centro_y)


# ------------------------------------------------------------------ as cenas

def cena01():
    q = cenario('01-terra-noite')
    de_pe(q, personagem('estudante', 'tres-quartos'), 158, 150)
    return q


def cena02():
    q = cenario('01-terra-noite')
    em(q, objeto('nave'), 160, 20)
    de_pe(q, personagem('estudante', 'surpresa'), 160, 158)
    de_pe(q, objeto('feixe-de-abducao'), 160, 172)
    return q


def cena03():
    q = cenario('01-terra-noite')
    em(q, objeto('nave'), 190, 14)
    de_pe(q, objeto('feixe-de-abducao'), 190, 176)
    # 18 px nativos acima do chão (166): o clipe anima a descida até ele pousar
    de_pe(q, personagem('artigon', 'frente'), 190, 148)
    de_pe(q, personagem('estudante', 'surpresa'), 112, 160)
    return q


def cena04():
    q = cenario('02-fase1-ponte-de-comando')
    de_pe(q, personagem('estudante', 'tres-quartos'), 115)
    piloto_no_ombro(q, personagem('piloto', 'frente'), 72)
    de_pe(q, personagem('artigon', 'tres-quartos', espelhar=True), 210)
    em(q, objeto('fichas-do-artigon'), 236, 98)
    return q


def cena05():
    q = cenario('02-fase1-ponte-de-comando')
    de_pe(q, personagem('estudante', 'determinado'), 160)
    em(q, objeto('artigo'), 186, 134)
    piloto_no_ombro(q, personagem('piloto', 'frente'), 222)
    return q


def cena06():
    q = cenario('03-fase2-biblioteca')
    de_pe(q, personagem('estudante', 'tres-quartos'), 150)
    piloto_no_ombro(q, personagem('piloto', 'aponta'), 196)
    de_pe(q, personagem('artigon', 'avaliador'), 268)
    return q


def cena07():
    q = cenario('04-fase3-laboratorio')
    de_pe(q, personagem('estudante', 'determinado'), 126)
    em(q, objeto('artigo'), 152, 134)
    de_pe(q, personagem('artigon', 'tres-quartos', espelhar=True), 222)
    return q


def cena08():
    q = cenario('04-fase3-laboratorio')
    de_pe(q, personagem('estudante', 'surpresa'), 126)
    de_pe(q, personagem('artigon', 'avaliador'), 222)
    em(q, objeto('pagina-de-critica'), 172, 120)
    return q


def cena09():
    q = cenario('05-fase4-observatorio-de-dados')
    de_pe(q, personagem('estudante', 'alegria'), 96)
    piloto_no_ombro(q, personagem('piloto', 'comemora'), 238)
    return q


def cena10():
    q = cenario('06-fase5-nucleo-da-nave')
    de_pe(q, personagem('artigon', 'ameacador'), 160, 150)
    de_pe(q, personagem('estudante', 'determinado'), 92, 172)
    piloto_no_ombro(q, personagem('piloto', 'assustado'), 50, 172)
    return q


def cena11():
    q = cenario('06-fase5-nucleo-da-nave')
    de_pe(q, personagem('artigon', 'ameacador'), 214, 150)
    de_pe(q, personagem('estudante', 'determinado'), 112, 172)
    for x, y, espelhar in [(160, 92, False), (176, 128, True), (150, 60, True), (244, 84, False), (70, 82, True)]:
        em(q, objeto('pagina-de-critica', espelhar), x, y)
    em(q, objeto('artigo-aprovado'), 140, 138)
    return q


def cena12():
    q = cenario('06-fase5-nucleo-da-nave')
    de_pe(q, personagem('artigon', 'orgulho'), 206, 156)
    de_pe(q, personagem('estudante', 'alegria'), 118, 168)
    em(q, objeto('artigo-aprovado'), 144, 136)
    return q


def cena13():
    q = cenario('07-terra-amanhecer')
    de_pe(q, personagem('estudante', 'alegria'), 160, 160)
    em(q, objeto('artigo-aprovado'), 186, 128)
    # os cinco selos em arco acima da cabeça
    for fase, (x, y) in enumerate([(104, 66), (130, 48), (160, 40), (190, 48), (216, 66)], start=1):
        em(q, objeto('selo-fase%d' % fase), x, y)
    return q


def cena14():
    q = cenario('07-terra-amanhecer')
    em(q, personagem('piloto', 'comemora'), 236, 50)
    return q


# Recorte do plano médio: (x, y) do canto superior esquerdo de uma janela 240x135.
# None = plano aberto (a cena inteira, 320x180 x6).
PLANO_ABERTO = None

CENAS = [
    ('cena01-a-caminho-de-casa', cena01, PLANO_ABERTO),
    ('cena02-o-ceu-se-abre', cena02, PLANO_ABERTO),
    ('cena03-artigon-chega', cena03, (40, 40)),
    ('cena04-a-bordo', cena04, PLANO_ABERTO),
    ('cena05-fase1-titulo', cena05, (40, 45)),
    ('cena06-fase2-biblioteca', cena06, PLANO_ABERTO),
    ('cena07-fase3-metodologia', cena07, (56, 45)),
    ('cena08-revisao', cena08, (56, 45)),
    ('cena09-fase4-resultados', cena09, PLANO_ABERTO),
    ('cena10-boss-aparece', cena10, PLANO_ABERTO),
    ('cena11-boss-batalha', cena11, PLANO_ABERTO),
    ('cena12-o-mentor', cena12, (40, 40)),
    ('cena13-retorno', cena13, PLANO_ABERTO),
    ('cena14-encerramento', cena14, PLANO_ABERTO),
]


def gerar():
    destino = os.path.join(ASSETS, 'quadros')
    os.makedirs(destino, exist_ok=True)
    for nome, montar, recorte in CENAS:
        quadro = montar()
        escala = ESCALA
        if recorte is not None:
            x, y = recorte
            quadro = quadro.crop((x, y, x + 240, y + 135))
            escala = 8
        grande = quadro.resize((quadro.width * escala, quadro.height * escala), Image.NEAREST)
        grande.convert('RGB').save(os.path.join(destino, nome + '.png'))


if __name__ == '__main__':
    gerar()
    print('quadros gerados em', os.path.abspath(os.path.join(ASSETS, 'quadros')))
