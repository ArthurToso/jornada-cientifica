"""Sprites dos personagens, na grade nativa. Paletas idênticas a personagens.md."""
from pixel import Tela

# ------------------------------------------------------------------ Estudante
PELE = '#F1C6A4'
PELE_S = '#D9A07E'
CAB = '#2A2433'
CAB_B = '#4A4160'
OLHO = '#3B2418'
BRANCO = '#FFFFFF'
RUBOR = '#E89A8C'
CAM = '#C8323C'
CAM_S = '#962430'
BOCA_INT = '#7A1F2B'
JEANS = '#24325E'
JEANS_S = '#1B2547'
TENIS = '#F1F5F9'
FAIXA = '#FB923C'
SOLA = '#C2410C'

ESTUDANTE_W = 36
ESTUDANTE_H = 62


def estudante(vista='frente', expressao='neutro'):
    t = Tela(ESTUDANTE_W, ESTUDANTE_H)
    if vista == 'frente':
        _estudante_frente(t)
        _rosto_estudante(t, expressao)
    else:
        _estudante_tres_quartos(t)
    t.contorno()
    return t.img


def _estudante_frente(t):
    # cabelo (massa de trás) e topete, que aponta para a esquerda do personagem
    t.elipse(6, 4, 30, 22, CAB)
    t.poligono([(21, 6), (24, 1), (28, 0), (26, 3), (25, 6)], CAB)
    t.px(25, 2, CAB_B)
    # rosto
    t.elipse(8, 9, 28, 25, PELE)
    t.px(26, 21, PELE_S)
    t.px(25, 22, PELE_S)
    t.px(24, 23, PELE_S)
    # franja reta até as sobrancelhas, com pontas
    t.poligono([(8, 9), (28, 9), (28, 13), (26, 12), (24, 14), (21, 12), (18, 14),
                (15, 12), (12, 14), (10, 12), (8, 14)], CAB)
    t.ret(7, 12, 8, 19, CAB)
    t.ret(28, 12, 29, 19, CAB)
    t.linha([(11, 6), (17, 5)], CAB_B)
    t.px(12, 7, CAB_B)
    # pescoço e camiseta (com mangas)
    t.ret(16, 25, 19, 27, PELE_S)
    t.poligono([(10, 27), (26, 27), (29, 29), (30, 34), (27, 35), (26, 33), (26, 42),
                (10, 42), (10, 33), (9, 35), (6, 34), (7, 29)], CAM)
    t.ret(24, 30, 25, 42, CAM_S)
    # decote em V: a pele desce até a linha 28
    t.ret(16, 27, 19, 27, PELE_S)
    t.ret(17, 28, 18, 28, PELE_S)
    # braços e mãos
    t.ret(7, 35, 8, 41, PELE)
    t.ret(28, 35, 29, 41, PELE)
    t.ret(7, 42, 8, 43, PELE)
    t.ret(28, 42, 29, 43, PELE)
    # jeans
    t.ret(11, 43, 25, 45, JEANS)
    t.ret(11, 46, 17, 55, JEANS)
    t.ret(19, 46, 25, 55, JEANS)
    t.ret(17, 46, 17, 55, JEANS_S)
    t.ret(25, 46, 25, 55, JEANS_S)
    # tênis brancos com faixa laranja
    t.ret(9, 56, 17, 58, TENIS)
    t.ret(19, 56, 27, 58, TENIS)
    t.ret(10, 57, 16, 57, FAIXA)
    t.ret(20, 57, 26, 57, FAIXA)
    t.ret(9, 59, 17, 59, SOLA)
    t.ret(19, 59, 27, 59, SOLA)


def _rosto_estudante(t, expressao):
    if expressao == 'neutro':
        t.ret(12, 16, 13, 19, OLHO)
        t.ret(22, 16, 23, 19, OLHO)
        t.px(13, 16, BRANCO)
        t.px(23, 16, BRANCO)
        t.ret(10, 21, 11, 21, RUBOR)
        t.ret(24, 21, 25, 21, RUBOR)
        for x, y in [(16, 22), (17, 23), (18, 23), (19, 22)]:
            t.px(x, y, CAM_S)
    elif expressao == 'surpresa':
        t.ret(11, 15, 13, 19, OLHO)
        t.ret(22, 15, 24, 19, OLHO)
        t.px(12, 16, BRANCO)
        t.px(23, 16, BRANCO)
        t.ret(17, 21, 18, 24, BOCA_INT)
        t.px(16, 22, BOCA_INT)
        t.px(19, 22, BOCA_INT)
        t.px(16, 23, BOCA_INT)
        t.px(19, 23, BOCA_INT)
        # topete arrepiado: ganha uma ponta extra
        t.poligono([(19, 6), (19, 1), (21, 3), (21, 6)], CAB)
    elif expressao == 'determinado':
        t.ret(12, 17, 13, 19, OLHO)
        t.ret(22, 17, 23, 19, OLHO)
        t.px(13, 17, BRANCO)
        t.px(23, 17, BRANCO)
        # sobrancelhas inclinadas para dentro
        for x, y in [(11, 15), (12, 15), (13, 16), (14, 16), (24, 15), (23, 15), (22, 16), (21, 16)]:
            t.px(x, y, CAB)
        for x, y in [(16, 23), (17, 23), (18, 23), (19, 22)]:
            t.px(x, y, CAM_S)
        t.ret(10, 21, 11, 21, RUBOR)
        t.ret(24, 21, 25, 21, RUBOR)
    elif expressao == 'alegria':
        # olhos fechados em arco "^ ^"
        for x, y in [(11, 18), (12, 17), (13, 17), (14, 18), (21, 18), (22, 17), (23, 17), (24, 18)]:
            t.px(x, y, OLHO)
        t.ret(9, 20, 11, 21, RUBOR)
        t.ret(24, 20, 26, 21, RUBOR)
        t.ret(16, 22, 19, 23, BOCA_INT)
        t.ret(17, 24, 18, 24, '#D9575F')
        t.px(15, 22, CAM_S)
        t.px(20, 22, CAM_S)


def _estudante_tres_quartos(t):
    # virado para a direita de quem olha; o topete segue apontando para cima-direita
    t.elipse(5, 4, 29, 22, CAB)
    t.poligono([(21, 6), (24, 1), (28, 0), (26, 3), (25, 6)], CAB)
    t.px(25, 2, CAB_B)
    t.elipse(10, 9, 28, 25, PELE)
    t.px(28, 18, PELE)
    t.px(28, 19, PELE)
    t.px(26, 22, PELE_S)
    t.px(25, 23, PELE_S)
    t.poligono([(10, 9), (28, 9), (28, 13), (26, 12), (24, 14), (21, 12), (18, 14),
                (15, 12), (12, 14), (10, 12)], CAB)
    # lado da cabeça: mais cabelo e a orelha
    t.ret(6, 10, 11, 20, CAB)
    t.ret(11, 16, 11, 18, PELE_S)
    t.linha([(10, 6), (16, 5)], CAB_B)
    # olhos: o de perto com 2 px, o de longe com 1 px
    t.ret(16, 16, 17, 19, OLHO)
    t.px(17, 16, BRANCO)
    t.ret(24, 16, 24, 19, OLHO)
    t.ret(14, 21, 15, 21, RUBOR)
    t.px(26, 21, RUBOR)
    for x, y in [(19, 22), (20, 23), (21, 23), (22, 22)]:
        t.px(x, y, CAM_S)
    # corpo um pouco mais estreito
    t.ret(17, 25, 20, 27, PELE_S)
    t.poligono([(11, 27), (25, 27), (28, 29), (29, 34), (26, 35), (25, 33), (25, 42),
                (11, 42), (11, 33), (10, 35), (8, 34), (9, 29)], CAM)
    t.ret(22, 30, 24, 42, CAM_S)
    t.ret(17, 27, 20, 27, PELE_S)
    t.ret(18, 28, 19, 28, PELE_S)
    t.ret(9, 35, 10, 42, PELE)
    t.ret(9, 43, 10, 43, PELE)
    t.ret(26, 35, 26, 40, PELE_S)
    t.ret(12, 43, 25, 45, JEANS)
    t.ret(12, 46, 17, 55, JEANS)
    t.ret(19, 46, 24, 55, JEANS_S)
    t.ret(10, 56, 18, 58, TENIS)
    t.ret(20, 56, 28, 58, TENIS)
    t.ret(11, 57, 17, 57, FAIXA)
    t.ret(21, 57, 27, 57, FAIXA)
    t.ret(10, 59, 18, 59, SOLA)
    t.ret(20, 59, 28, 59, SOLA)


# -------------------------------------------------------------------- Artigon
PELE_A = '#5BAE5F'
PELE_AS = '#2F7A44'
ESP = '#B07A3A'
ESP_P = '#E8C07A'
PINTA = '#D94C5A'
OLHO_A = '#0B1533'
IRIS = '#FACC15'
BOCA_A = '#B8323F'
MANTO = '#2E1065'
MANTO_L = '#3B1784'
MANTO_S = '#1E0A45'
VIOLETA = '#7C3AED'
VIOLETA_L = '#A78BFA'
OURO = '#FACC15'
OCULOS = '#E8B931'

ARTIGON_W = 56
ARTIGON_H = 100

# (x da base, y da base, x da ponta, y da ponta): sete espinhos, o do meio é o mais alto
ESPINHOS = [(28, 10, 28, 1), (23, 11, 22, 4), (33, 11, 34, 4), (20, 14, 16, 8),
            (36, 14, 40, 8), (18, 18, 13, 15), (38, 18, 43, 15)]


def artigon(vista='frente', expressao='sereno'):
    t = Tela(ARTIGON_W, ARTIGON_H)
    if vista == 'frente':
        dx = 0
    else:
        dx = 3
    ameacador = expressao == 'ameacador'
    _espinhos(t, dx, ameacador)
    _cabeca_artigon(t, dx)
    _rosto_artigon(t, dx, expressao, vista)
    _corpo_artigon(t, vista)
    t.contorno()
    if ameacador:
        _aura(t)
    return t.img


def _espinhos(t, dx, acesos):
    cor_base = ESP
    cor_ponta = ESP_P
    if acesos:
        cor_base = VIOLETA
        cor_ponta = VIOLETA_L
    for bx, by, px_, py in ESPINHOS:
        t.poligono([(bx - 2 + dx, by), (bx + 2 + dx, by), (px_ + dx, py)], cor_base)
        t.px(px_ + dx, py, cor_ponta)
        t.px(px_ + dx, py + 1, cor_ponta)


def _cabeca_artigon(t, dx):
    # pera invertida: mais larga em cima, queixo afinando
    t.elipse(18 + dx, 9, 38 + dx, 25, PELE_A)
    t.poligono([(19 + dx, 19), (37 + dx, 19), (33 + dx, 27), (28 + dx, 29), (23 + dx, 27)], PELE_A)
    t.px(36 + dx, 21, PELE_AS)
    t.px(35 + dx, 23, PELE_AS)
    t.px(34 + dx, 25, PELE_AS)
    t.px(32 + dx, 27, PELE_AS)
    # cinco pintas: duas em cada bochecha e uma na testa
    t.px(28 + dx, 12, PINTA)
    t.px(20 + dx, 21, PINTA)
    t.px(21 + dx, 23, PINTA)
    t.px(36 + dx, 21, PINTA)
    t.px(35 + dx, 23, PINTA)


def _rosto_artigon(t, dx, expressao, vista):
    olho_e = 21 + dx
    olho_d = 31 + dx
    largura_d = 4
    if vista != 'frente':
        olho_e = 23 + dx
        largura_d = 2
    if expressao in ('sereno', 'avaliador'):
        # pálpebra cobre a metade de cima do olho
        t.ret(olho_e, 16, olho_e + 4, 16, PELE_AS)
        t.ret(olho_e, 17, olho_e + 4, 18, OLHO_A)
        t.px(olho_e + 2, 17, IRIS)
        if expressao == 'avaliador':
            # o olho direito abre e a "sobrancelha" sobe
            t.ret(olho_d, 15, olho_d + 4, 18, OLHO_A)
            t.ret(olho_d + 1, 16, olho_d + 2, 17, IRIS)
            for x, y in [(olho_d, 13), (olho_d + 1, 12), (olho_d + 2, 12), (olho_d + 3, 12), (olho_d + 4, 13)]:
                t.px(x, y, PELE_AS)
        else:
            t.ret(olho_d, 16, olho_d + largura_d, 16, PELE_AS)
            t.ret(olho_d, 17, olho_d + largura_d, 18, OLHO_A)
            t.px(olho_d + largura_d // 2, 17, IRIS)
    elif expressao == 'ameacador':
        t.ret(olho_e, 15, olho_e + 4, 18, OLHO_A)
        t.ret(olho_e + 1, 16, olho_e + 3, 17, IRIS)
        t.ret(olho_d, 15, olho_d + 4, 18, OLHO_A)
        t.ret(olho_d + 1, 16, olho_d + 3, 17, IRIS)
        # sobrancelhas franzidas
        t.linha([(olho_e, 13), (olho_e + 4, 14)], PELE_AS)
        t.linha([(olho_d, 14), (olho_d + 4, 13)], PELE_AS)
    elif expressao == 'orgulho':
        for olho in (olho_e, olho_d):
            for x, y in [(olho, 18), (olho + 1, 17), (olho + 2, 17), (olho + 3, 17), (olho + 4, 18)]:
                t.px(x, y, OLHO_A)
    # óculos de meia-lua, aro dourado
    t.ret(olho_e - 1, 19, olho_e + 5, 19, OCULOS)
    t.px(olho_e - 1, 18, OCULOS)
    t.px(olho_e + 5, 18, OCULOS)
    t.ret(olho_d - 1, 19, olho_d + largura_d + 1, 19, OCULOS)
    t.px(olho_d - 1, 18, OCULOS)
    t.px(olho_d + largura_d + 1, 18, OCULOS)
    t.ret(olho_e + 6, 18, olho_d - 2, 18, OCULOS)
    # narinas em fenda
    t.px(27 + dx, 21, PELE_AS)
    t.px(29 + dx, 21, PELE_AS)
    # boca
    if expressao == 'ameacador':
        t.ret(25 + dx, 23, 31 + dx, 25, OLHO_A)
        t.ret(26 + dx, 23, 30 + dx, 23, BOCA_A)
    elif expressao == 'orgulho':
        t.px(24 + dx, 23, BOCA_A)
        t.ret(25 + dx, 24, 31 + dx, 24, BOCA_A)
        t.px(32 + dx, 23, BOCA_A)
    elif expressao == 'avaliador':
        t.ret(25 + dx, 24, 30 + dx, 24, BOCA_A)
        t.px(31 + dx, 23, BOCA_A)
    else:
        t.ret(25 + dx, 24, 31 + dx, 24, BOCA_A)


def _corpo_artigon(t, vista):
    # pescoço fino
    t.ret(26, 29, 30, 34, PELE_A)
    t.ret(29, 29, 30, 34, PELE_AS)
    # manto até o chão
    t.poligono([(18, 34), (38, 34), (42, 44), (47, 94), (9, 94), (14, 44)], MANTO)
    t.poligono([(36, 40), (42, 44), (47, 94), (40, 94)], MANTO_S)
    t.linha([(28, 40), (28, 89)], MANTO_S)
    # gola alta em V
    t.poligono([(26, 33), (30, 33), (28, 38)], PELE_A)
    t.poligono([(19, 34), (23, 28), (26, 31), (28, 40), (22, 38)], VIOLETA)
    t.poligono([(37, 34), (33, 28), (30, 31), (28, 40), (34, 38)], VIOLETA)
    # mangas largas (no 3/4 a manga de trás fica estreita)
    t.poligono([(14, 36), (20, 36), (17, 62), (8, 62)], MANTO_L)
    t.ret(8, 60, 17, 62, VIOLETA)
    if vista == 'frente':
        t.poligono([(36, 36), (42, 36), (48, 62), (39, 62)], MANTO_L)
        t.ret(39, 60, 48, 62, VIOLETA)
    else:
        # manga de trás: mais estreita, mas na cor das mangas para não sumir na sombra
        t.poligono([(37, 37), (41, 37), (46, 60), (40, 60)], MANTO_L)
        t.ret(40, 58, 46, 60, VIOLETA)
        t.ret(41, 61, 44, 62, PELE_A)
        t.ret(41, 63, 41, 66, PELE_A)
        t.ret(43, 63, 43, 67, PELE_A)
    # mãos de três dedos compridos
    _mao(t, 10)
    if vista == 'frente':
        _mao(t, 42)
    # barra violeta com bordado dourado em "linhas de texto"
    t.poligono([(9, 89), (47, 89), (47, 94), (9, 94)], VIOLETA)
    for x in range(11, 45, 4):
        t.ret(x, 91, x + 2, 91, OURO)
    for x0, x1 in [(12, 17), (19, 22), (24, 31), (33, 36), (38, 43)]:
        t.ret(x0, 86, x1, 86, OURO)


def _mao(t, x):
    t.ret(x, 63, x + 4, 65, PELE_A)
    t.ret(x, 66, x, 70, PELE_A)
    t.ret(x + 2, 66, x + 2, 71, PELE_A)
    t.ret(x + 4, 66, x + 4, 70, PELE_A)


def _aura(t):
    """Brilho violeta de 1 px por fora do contorno, só na cabeça e nos espinhos (boss)."""
    camada = Tela(t.w, t.h)
    camada.img = t.img.copy()
    original = t.img.load()
    destino = camada.img.load()
    for y in range(30):
        for x in range(t.w):
            if original[x, y][3] != 0:
                continue
            for vx, vy in [(x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)]:
                if 0 <= vx < t.w and 0 <= vy < t.h and original[vx, vy][3] > 0:
                    destino[x, y] = (167, 139, 250, 150)
                    break
    t.img = camada.img


# --------------------------------------------------------------------- Piloto
ALIEN = '#5EEAD4'
ALIEN_S = '#14B8A6'
CUPULA = '#DBEAFE'
CASCO = '#C7D3F2'
CASCO_S = '#8391B5'
LUZ = '#FACC15'
LUZ_ACESA = '#FB923C'

PILOTO_W = 36
PILOTO_H = 36


def piloto(vista='frente', expressao='curioso'):
    t = Tela(PILOTO_W, PILOTO_H)
    if vista == 'frente':
        dx = 0
    else:
        dx = 2
    _antenas(t, dx, expressao)
    t.elipse(11 + dx, 8, 25 + dx, 18, ALIEN)
    t.ret(14 + dx, 18, 22 + dx, 18, ALIEN_S)
    _olhos_piloto(t, dx, expressao, vista)
    # cúpula de vidro (translúcida) por cima da cabeça
    def vidro(d):
        d.pieslice([7 + dx, 4, 29 + dx, 30], 180, 360, fill=(219, 234, 254, 110))
    t.translucido(vidro)
    t.px(11 + dx, 8, '#FFFFFF')
    t.px(12 + dx, 7, '#FFFFFF')
    t.px(13 + dx, 6, '#FFFFFF')
    # casco
    t.elipse(2, 19, 34, 27, CASCO_S)
    t.elipse(1, 16, 35, 23, CASCO)
    cor_luz = LUZ
    if expressao == 'comemora':
        cor_luz = LUZ_ACESA
    if vista == 'frente':
        posicoes = [5, 17, 29]
    else:
        posicoes = [9, 21, 31]
    t.ret(posicoes[0], 20, posicoes[0] + 1, 21, cor_luz)
    t.ret(posicoes[1], 21, posicoes[1] + 1, 22, cor_luz)
    t.ret(posicoes[2], 20, posicoes[2] + 1, 21, cor_luz)
    t.contorno()
    # brilho turquesa embaixo do disco (sem contorno)
    def brilho(d):
        d.ellipse([9, 26, 27, 31], fill=(94, 234, 212, 90))
    t.translucido(brilho)
    if expressao == 'aponta':
        # feixe curto apontando para baixo e para a direita (girar o sprite borraria a grade)
        def feixe(d):
            d.polygon([(20, 24), (25, 23), (35, 35), (27, 35)], fill=(94, 234, 212, 120))
        t.translucido(feixe)
    return t.img


def _antenas(t, dx, expressao):
    if expressao == 'assustado':
        # antenas murchas, caindo para os lados
        t.linha([(14 + dx, 9), (10 + dx, 11)], ALIEN)
        t.linha([(22 + dx, 9), (26 + dx, 11)], ALIEN)
        t.ret(8 + dx, 11, 9 + dx, 12, ALIEN)
        t.ret(27 + dx, 11, 28 + dx, 12, ALIEN)
    elif expressao == 'comemora':
        t.linha([(14 + dx, 9), (10 + dx, 4)], ALIEN)
        t.linha([(22 + dx, 9), (26 + dx, 4)], ALIEN)
        t.ret(9 + dx, 2, 10 + dx, 3, ALIEN)
        t.ret(26 + dx, 2, 27 + dx, 3, ALIEN)
    else:
        t.linha([(15 + dx, 9), (13 + dx, 4)], ALIEN)
        t.linha([(21 + dx, 9), (23 + dx, 4)], ALIEN)
        t.ret(12 + dx, 2, 13 + dx, 3, ALIEN)
        t.ret(23 + dx, 2, 24 + dx, 3, ALIEN)


def _olhos_piloto(t, dx, expressao, vista):
    if expressao == 'comemora':
        for x, y in [(13, 13), (14, 12), (15, 12), (16, 13), (20, 13), (21, 12), (22, 12), (23, 13)]:
            t.px(x + dx, y, OLHO_A)
        return
    if expressao == 'assustado':
        t.ret(13 + dx, 10, 15 + dx, 14, OLHO_A)
        t.ret(20 + dx, 10, 22 + dx, 14, OLHO_A)
        t.px(14 + dx, 12, '#FFFFFF')
        t.px(21 + dx, 12, '#FFFFFF')
        return
    if expressao == 'aponta':
        # olhar para o lado do feixe
        t.ret(15, 11, 16, 14, OLHO_A)
        t.ret(21, 11, 22, 14, OLHO_A)
        t.px(16, 12, '#FFFFFF')
        t.px(22, 12, '#FFFFFF')
        return
    if vista == 'frente':
        t.ret(14 + dx, 11, 15 + dx, 14, OLHO_A)
        t.ret(20 + dx, 11, 21 + dx, 14, OLHO_A)
        t.px(15 + dx, 11, '#FFFFFF')
        t.px(21 + dx, 11, '#FFFFFF')
    else:
        t.ret(16 + dx, 11, 17 + dx, 14, OLHO_A)
        t.ret(22 + dx, 11, 22 + dx, 14, OLHO_A)
        t.px(17 + dx, 11, '#FFFFFF')
