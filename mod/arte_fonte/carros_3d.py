"""Carros da Terra (hatch, sedã/táxi e ônibus urbano): geometria, texturas, ícones, modelos Java e prévia.

Uso (na pasta do workspace):  python arte_fonte/carros_3d.py [previa.png]

Aproveita as peças e a prévia de aerobus_textura.py. Escreve, para cada modelo (hatch, seda, onibus, ambulancia):
  textures/entity/carros/<modelo>_pintura.png  lataria em tons claros, tingida pela cor do carro no jogo
  textures/entity/carros/<modelo>_casco.png    pneus, bancos, para-choques, molduras
  textures/entity/carros/<modelo>_vidro.png    vidros translúcidos
  textures/entity/carros/<modelo>_luz.png      faróis, lanternas e letreiros acesos
  transito/client/CarroModel.java              LayerDefinitions
e os ícones, modelos e receitas dos itens (CORES).
Unidades: 1 = 1/16 de bloco; y para cima, frente para -z, origem no chão, no meio. Desenho próprio, sem marca real.
"""
import json
import os
import sys
from math import asin, atan2, ceil, pi

import numpy as np
from PIL import Image, ImageDraw, ImageFont

import aerobus_textura as a3

RAIZ = os.path.join(a3.RAIZ)
ATIVOS = os.path.join(RAIZ, "resources", "assets", "mod_espiritismo_minecraft")
DADOS = os.path.join(RAIZ, "resources", "data", "mod_espiritismo_minecraft")
TEX = os.path.join(ATIVOS, "textures", "entity", "carros")
JAVA = os.path.join(RAIZ, "java", "net", "mcreator", "modespiritismominecraft", "espiritismo", "transito", "client", "CarroModel.java")
RES = a3.RES
CAMADAS = ("pintura", "casco", "vidro", "luz")
TINTA = 254  # alfa que marca "tingido pela cor do carro"

# As mesmas cores de transito/ModeloCarro.java: item -> (modelo, cor, corante, nome pt, nome en)
CORES = {
    "carro_hatch_vermelho": ("hatch", 0xC23B32, "red", "Carro Compacto Vermelho", "Red Compact Car"),
    "carro_hatch_azul": ("hatch", 0x3E74B8, "blue", "Carro Compacto Azul", "Blue Compact Car"),
    "carro_hatch_branco": ("hatch", 0xECEDEA, "white", "Carro Compacto Branco", "White Compact Car"),
    "carro_hatch_verde": ("hatch", 0x4F8A5B, "green", "Carro Compacto Verde", "Green Compact Car"),
    "carro_seda_prata": ("seda", 0xB4BBC1, "light_gray", "Carro Sedã Prata", "Silver Sedan"),
    "carro_seda_preto": ("seda", 0x33363B, "black", "Carro Sedã Preto", "Black Sedan"),
    "carro_seda_vinho": ("seda", 0x7A2C3B, "purple", "Carro Sedã Vinho", "Burgundy Sedan"),
    "carro_taxi": ("seda", 0xF0C23A, "yellow", "Táxi", "Taxi"),
    "carro_suv_grafite": ("suv", 0x4A4F56, "gray", "Utilitário Grafite", "Graphite SUV"),
    "carro_suv_areia": ("suv", 0xD8CDB4, "yellow", "Utilitário Areia", "Sand SUV"),
    "carro_picape_vermelha": ("picape", 0xA83A30, "red", "Picape Vermelha", "Red Pickup"),
    "carro_picape_azul": ("picape", 0x35618F, "blue", "Picape Azul", "Blue Pickup"),
    "carro_bicicleta_vermelha": ("bicicleta", 0xD0402F, "red", "Bicicleta Vermelha", "Red Bicycle"),
    "carro_bicicleta_verde": ("bicicleta", 0x3E9A63, "green", "Bicicleta Verde", "Green Bicycle"),
    "carro_bicicleta_azul": ("bicicleta", 0x4B8FD0, "light_blue", "Bicicleta Azul", "Blue Bicycle"),
    "carro_patinete_amarelo": ("patinete", 0xF0B93A, "yellow", "Patinete Amarelo", "Yellow Scooter"),
    "carro_patinete_turquesa": ("patinete", 0x35A7A0, "cyan", "Patinete Turquesa", "Turquoise Scooter"),
}

PRETO, CROMO, BORRACHA = np.array((38, 40, 44.)), np.array((186, 192, 198.)), np.array((30, 30, 33.))
BANCO, BANCO2 = np.array((96, 92, 92.)), np.array((74, 71, 72.))
PIXEL = {"T": "111010010010010", "A": "010101111101101", "X": "101101010101101", "I": "111010010010111", "1": "010110010010111", "8": "111101111101111",
         "5": "111100110001110", "7": "111001010010010", "C": "111100100100111", "R": "110101110101101", "U": "101101101101111", "L": "100100100100111",
         "E": "111100110100111", "M": "101111111101101", "B": "110101110101110", "S": "111100111001111", "9": "111101111001111", "2": "111001111100111", "N": "101111111111101", "O": "111101101101111",
         "P": "111101111100100", "3": "111001011001111"}


def escrita(texto, u, v):
    """Letras 3x5: há tinta no ponto (u, v), em pixels da textura, a partir do canto de cima à esquerda?"""
    i, c = divmod(int(np.floor(u)), 4)
    r = int(np.floor(v))
    return 0 <= i < len(texto) and c < 3 and 0 <= r < 5 and texto[i] != " " and PIXEL[texto[i]][r * 3 + c] == "1"


# ------------------------------------------------------------------ Pintura
def tom(cor, p, var=3.0, alfa=255):
    return (*np.clip(np.asarray(cor, float) + a3.grao(p) * var * 2, 0, 255), alfa), None, None


def tinta(p, n, f=1.0):
    """Lataria: claro em cima, um pouco mais escuro embaixo; a cor vem do jogo."""
    v = 236 * f * (.88 + .12 * max(0, n[1])) * (.90 + .10 * min(1, max(0, p[1]) / 18))
    return tom((v, v, v), p, 1.5, TINTA)


def liso(cor, var=3.0, luz=None):
    def f(p, n, fora):
        return tom(cor, p, var)[0], None, luz
    return f


def borda(p, cantos):
    """Distância do ponto à borda mais próxima da chapa."""
    d = 1e9
    for i in range(4):
        q, r = cantos[i], cantos[(i + 1) % 4]
        t = r - q
        L = np.linalg.norm(t)
        if L > .1:
            d = min(d, np.linalg.norm(np.cross(t / L, p - q)))
    return d


def reflexo(p, fora, forte=1.0):
    if not fora:
        return None, None, None
    r = (p[2] * .7 + p[0] * .5 + p[1] * .9) % 15
    b = 40 if 2 < r < 4.5 else 18 if 5.5 < r < 6.5 else 0
    return None, (120 + b, 150 + b, 168 + b, (88 + b) * forte), None


def vidro(cantos, moldura=1.3, colunas=(), tingida=True):
    def f(p, n, fora):
        d = borda(p, cantos)
        if d > moldura and all(abs(p[2] - c) > .9 for c in colunas):
            return reflexo(p, fora)
        if not fora:
            return tom(BANCO2, p)
        if d > moldura - .5 or not tingida:
            return tom(PRETO, p)
        return tinta(p, n)
    return f


class Modelo:
    def __init__(self, nome, larg, alt):
        self.nome, self.larg, self.alt = nome, larg, alt
        self.pecas, self.rodas = [], []
        self.pais = {}
        self.escrito = nome == "policia"

    def peca(self, *a, pai=None, **k):
        p = a3.Peca(*a, **k)
        self.pecas.append(p)
        self.pais[p.nome] = pai
        return p

    def chapa(self, nome, p0, p1, q0, q1, pintura, slot=None, espelho=False):
        """Chapa de 1 de espessura; a face de fora passa pelos cantos (p na frente, q atrás) e aponta para longe do carro."""
        k = [np.array(c, float) for c in (p0, p1, q1, q0)]
        z = (k[2] + k[3]) - (k[0] + k[1])
        z /= np.linalg.norm(z)
        b = (k[1] - k[0]) + (k[2] - k[3])
        b -= z * (b @ z)
        x = -b / np.linalg.norm(b)
        y = np.cross(z, x)
        c = sum(k) / 4
        u, v = [(q - c) @ x for q in k], [(q - c) @ z for q in k]
        w, d = a3.meio(max(u) - min(u)), a3.meio(max(v) - min(v))
        c = c + x * (max(u) + min(u)) / 2 + z * (max(v) + min(v)) / 2
        r = np.stack([x, y, z], 1)
        rot = (atan2(r[2, 1], r[2, 2]), -asin(max(-1, min(1, r[2, 0]))), atan2(r[1, 0], r[0, 0]))
        p = self.peca(nome, (-w / 2, -1, -d / 2), (w, 1, d), tuple(c), rot, espelho, pintura(k) if getattr(pintura, "por_cantos", False) else pintura, slot)
        p.corte = [((q - c) @ x, (q - c) @ z) for q in k]
        p.giro = -sum(p.corte[i][0] * p.corte[(i + 1) % 4][1] - p.corte[(i + 1) % 4][0] * p.corte[i][1] for i in range(4))

    def lados(self, nome, p0, p1, q0, q1, pintura):
        """A mesma chapa nos dois lados: (x, y, z) embaixo/em cima na frente e embaixo/em cima atrás, do lado direito."""
        self.chapa(nome + "d", p0, p1, q0, q1, pintura, nome)
        e = lambda c: (-c[0], c[1], c[2])
        if self.escrito:                     # com letras, cada lado tem a sua pintura
            self.chapa(nome + "e", e(p1), e(p0), e(q1), e(q0), pintura, nome + "e")
        else:
            self.chapa(nome + "e", e(p1), e(p0), e(q1), e(q0), pintura, nome, True)

    def topo(self, nome, x0, y0, z0, x1, y1, z1, pintura):
        """Chapa que atravessa o carro, seguindo o perfil da frente para trás."""
        self.chapa(nome, (x0, y0, z0), (-x0, y0, z0), (x1, y1, z1), (-x1, y1, z1), pintura)

    def roda(self, i, x, z, raio, larg, raiada=False):
        """Pneu octogonal que gira: uma face redonda recortada e quatro barras para a banda de rodagem."""
        self.rodas.append((i, x, raio, z))
        pai, o = f"roda{i}", (x, raio, z)

        def face(p, n, fora):
            d = np.hypot(p[1] - raio, p[2] - z)
            if d > raio or abs(n[0]) < .5:
                return None, None, None
            if raiada:                               # roda de bicicleta: aro fino, raios e o resto vazado
                g = atan2(p[2] - z, p[1] - raio)
                if d > raio * .86:
                    return tom(BORRACHA, p, 2)
                if d > raio * .76 or d < raio * .14 or abs((g % (pi / 4)) - pi / 8) * d < .28:
                    return tom(CROMO, p)
                return None, None, None
            if d > raio * .66:
                return tom(BORRACHA * (1.25 if d < raio * .72 else 1), p, 2)
            g = atan2(p[2] - z, p[1] - raio)
            if d < raio * .16:
                return tom(CROMO * .7, p)
            return tom(CROMO if abs((g % (2 * pi / 5)) - pi / 5) < .36 or d > raio * .56 else PRETO, p)

        self.peca(f"r{i}_face", (-larg / 2, -raio, -raio), (larg, 2 * raio, 2 * raio), o, pintura=face, slot="r_face", pai=pai)
        passo = 2 * raio * np.tan(pi / 8)
        t = a3.meio(passo)
        for j in range(4):
            self.peca(f"r{i}_b{j}", (-larg / 2 + .05, -raio + .03, -t / 2), (larg - .1, 2 * raio - .06, t), o, (j * pi / 4, 0, 0),
                      pintura=lambda p, n, f: (None, None, None) if abs(n[0]) > .9 else tom(BORRACHA * (1.35 if int(p[0] * 2) % 2 else .95), p, 2), slot="r_barra", pai=pai)


def por_cantos(f):
    f.por_cantos = True
    return f


def lataria_lateral(eixos, arco, puxadores=(), base=None):
    def f(p, n, fora):
        for ze, ye in eixos:
            d = np.hypot(p[2] - ze, p[1] - ye)
            if d < arco:
                return None, None, None
            if d < arco + .8 and fora:
                return tom(PRETO, p)
        if not fora:
            return tinta(p, n, .55)
        if p[1] < (base or 5.6):
            return tom(PRETO, p)
        if any(abs(p[2] - z) < .26 and p[1] > 6 for z, _ in puxadores):
            return tinta(p, n, .72)
        if any(z + sinal * .8 < p[2] < z + sinal * .8 + 3.4 and 14.2 < p[1] < 15.2 for z, sinal in puxadores):
            return tom(PRETO * 1.4, p)
        if 11.6 < p[1] < 12.2:
            return tinta(p, n, .88)
        return tinta(p, n)
    return f


def carro(nome):
    """Hatch e sedã: o mesmo desenho com perfis diferentes."""
    m = Modelo(nome, 256, 256)
    policia, picape, suv = nome == "policia", nome == "picape", nome == "suv"
    seda = nome == "seda" or policia
    L, T = 15.5, 13.0                       # meia largura na cintura e no teto
    frente, tras = (-36, 36) if seda else (-33, 32)
    capo, vb, vt = frente + 1.5, -17, -6.5  # início do capô, base e topo do para-brisa
    teto, tetoy = (17 if seda else 21.5), 28.5
    luneta, lunetay = (27.5, 18.6) if seda else (30.5, 18.4)
    porta = 11
    if suv:
        frente, tras, capo, teto, luneta, lunetay = -35, 34, -33.5, 28, 32.6, 18.8
    if picape:
        frente, tras, capo, teto, luneta, lunetay, porta = -36, 40, -34.5, 5.5, 8.4, 18, 9
    cint = 17.4
    ez = (-22.5, 22) if seda else (-23, 27) if picape else (-22, 21.5) if suv else (-20.5, 19.5)
    raio, arco = (5.5, 8) if picape or suv else (5.5, 6.9)
    eixos = [(z, raio) for z in ez]
    c = 13.6                                # meia largura do nariz (cantos chanfrados)
    lat = lataria_lateral(eixos, arco, puxadores=((-14.5, 1),) if picape else ((-14.5, 1), (3.6, 1)))
    preto = liso(PRETO)
    if policia:
        azul, comum = np.array((36, 62, 118.)), lat

        def lat(p, n, fora):
            r = comum(p, n, fora)
            if not fora or r[0] is None or r[0][3] != TINTA or not 7 < p[1] < 13.6:
                return r
            u = ((9 - p[2]) if p[0] > 0 else (p[2] + 9)) * 1.4
            return tom((240, 242, 244) if escrita("POLICIA", u + 6, (13 - p[1]) * 1.15) else azul, p)

    def cara(p, n, fora):
        if not fora:
            return tinta(p, n, .55)
        x, y = abs(p[0]), p[1]
        if 10.6 < y < 13.6 and 8.2 < x < 13.4:
            return (255, 253, 240, 255), None, (255, 250, 226, 255)
        if 10.2 < y < 14 and 7.8 < x:
            return tom(PRETO, p)
        if 11 < y < 13.2 and x < 7.2:
            return tom(CROMO if abs(y % 1 - .25) < .25 else PRETO, p)
        if 6.4 < y < 9 and x < 4.5:
            px, py = (4.5 - p[0]) * 2 - 1.5, (9 - y) * 2     # visto de frente, +x fica à esquerda
            return tom((40, 44, 60) if escrita("1857", px, py) else (232, 232, 226), p, 1)
        if y < 6 or (6.6 < y < 8.8 and x < 12):
            return tom(PRETO, p)
        return tinta(p, n)

    def costas(p, n, fora):
        if not fora:
            return tinta(p, n, .55)
        x, y = abs(p[0]), p[1]
        if 11.6 < y < 15.6 and x > 9.2:
            return (214, 52, 44, 255), None, (190, 34, 28, 210)
        if 9 < y < 11.6 and x < 4.5:
            return tom((40, 44, 60) if escrita("1857", (p[0] + 4.5) * 2 - 1.5, (11.6 - y) * 2) else (232, 232, 226), p, 1)
        if y < 6.4:
            return tom(PRETO, p)
        if abs(y - 8.2) < .25 or (not seda and abs(y - 16.6) < .25):
            return tinta(p, n, .72)
        return tinta(p, n)

    def capuz(p, n, fora):
        if not fora:
            return tinta(p, n, .55)
        return tinta(p, n, .80 if abs(abs(p[0]) - 9.5 - (p[2] - vb) * .06) < .3 else 1)

    def painel_teto(p, n, fora):
        return tinta(p, n) if fora else tom((206, 202, 194), p)

    def janelas(k):
        return vidro(k, 1.3, colunas=() if picape else (3.6,))

    # perfil, da frente para trás
    m.topo("frente0", c, 4, frente, c, 14.2, frente, cara)
    m.topo("capo0", c, 14.2, frente, 15.2, 15, capo + 2.5, lambda p, n, f: tinta(p, n) if f else tinta(p, n, .55))
    m.topo("capo1", 15.2, 15, capo + 2.5, L, cint, vb, capuz)
    m.topo("parabrisa", L - .4, cint, vb, T, tetoy, vt, por_cantos(lambda k: vidro(k, 1.2, tingida=False)))
    m.topo("teto", T, tetoy, vt, T, tetoy, teto, painel_teto)
    if policia:
        m.peca("barra", (-9, tetoy, -.5), (18, 1, 4), pintura=liso(PRETO))
        for s in (-1, 1):
            q, cor = "e" if s < 0 else "d", (206, 48, 40) if s < 0 else (52, 104, 206)
            m.peca("cupula" + q, (s * 5 - 3.6, tetoy + 1, 0), (7.2, 2.4, 3), pintura=liso(cor, 6), slot="cupula" + q)
            m.peca("giro" + q, (s * 5 - 3.8, tetoy + .8, -.2), (7.6, 2.8, 3.4), pintura=(lambda c: lambda p, n, f: (None, None, (*c, 255)))((255, 84, 66) if s < 0 else (92, 150, 255)), slot="giro" + q)
    if suv:                                 # bagageiro no teto e estepe na tampa
        for s in (-1, 1):
            m.peca("trilho" + str(s), (s * 11 - .5, tetoy + .6, -4), (1, 1, 30), pintura=preto, slot="trilho")
        for i in range(3):
            m.peca(f"travessa{i}", (-11, tetoy + 1, 0 + i * 11), (22, .5, 1), pintura=preto, slot="travessa")
        m.peca("estepe", (-5, 6.5, tras), (10, 10, 2.5), pintura=lambda p, n, f: (None, None, None) if np.hypot(p[0], p[1] - 11.5) > 5.1 and abs(n[2]) > .5 else tom(BORRACHA if np.hypot(p[0], p[1] - 11.5) > 3 else CROMO * .8, p))
    m.topo("luneta", T, tetoy, teto, L - .4, lunetay, luneta, por_cantos(lambda k: vidro(k, 1.4)))
    if seda:
        m.topo("mala", L, lunetay, luneta, 14.6, 17.6, tras, lambda p, n, f: tinta(p, n) if f else tinta(p, n, .55))
        m.topo("costas", 14.2, 17.6, tras, 14.2, 4, tras, costas)
    elif picape:                            # caçamba aberta
        m.topo("costas", 14.2, 17, tras, 14.2, 4, tras, costas)
        m.peca("cacamba", (-14, 9, 9.4), (28, 1, 30), pintura=lambda p, n, f: tom(PRETO * (1.5 if int(p[0] + 40) % 4 else 1.1), p))
        m.peca("fundo_cabine", (-14.6, 5, 8), (29.2, 12.6, 1.4), pintura=lambda p, n, f: tinta(p, n, .8))
    else:
        m.topo("costas0", L - .4, lunetay, luneta, 14.2, 15.8, tras, lambda p, n, f: tinta(p, n) if f else tinta(p, n, .55))
        m.topo("costas", 14.2, 15.8, tras, 14.2, 4, tras, costas)
    # laterais
    fim = 17.6 if seda else 17 if picape else 15.8
    m.lados("quinaf", (c, 4, frente), (c, 14.2, frente), (L, 4, frente + 4), (L, 15, frente + 4), lambda p, n, f: cara(p, n, f) if p[1] < 14.05 else tinta(p, n))
    m.lados("paralama", (L, 4, frente + 4), (L, 15, frente + 4), (L, 4, vb), (L, cint, vb), lat)
    m.lados("portas", (L, 4, vb), (L, cint, vb), (L, 4, porta), (L, cint + .6, porta), lat)
    m.lados("traseira", (L, 4, porta), (L, cint + .6, porta), (L, 4, tras - 3), (L, fim + (.9 if seda else 1.6), tras - 3), lat)
    m.lados("quinat", (L, 4, tras - 3), (L, fim + (.9 if seda else 1.6), tras - 3), (14.2, 4, tras), (14.2, fim, tras), costas)
    m.lados("cabine", (L, cint, vb), (T, tetoy, vt), (L, lunetay, luneta), (T, tetoy, teto), por_cantos(janelas))
    # assoalho e caixas de roda
    n = 3
    passo = (tras - frente - 4) / n
    for i in range(n):
        m.peca(f"piso{i}", (-12, 3.5, frente + 2 + i * passo), (24, 1, a3.meio(passo)), pintura=preto, slot="piso")
    for i, z in enumerate(ez):
        m.peca(f"poco{i}", (-11.4, 4.5, z - 7), (22.8, 7.5 if i == 0 else 3, 14), pintura=preto, slot=f"poco{i}")
    m.peca("motor", (-14.4, 9, vb - 3), (28.8, 4, 3), pintura=preto)
    # painel, volante, bancos
    m.peca("painel", (-14, 12, vb), (28, 5.2, 4.5), pintura=liso(BANCO2 * .8))
    m.peca("mostrador", (-11, 17.2, vb + 2), (7, 1.4, 2), pintura=lambda p, n, f: ((150, 220, 230, 255), None, (120, 200, 215, 200)) if n[2] > .5 else tom(PRETO, p))
    m.peca("volante", (-3, -3, -.5), (6, 6, 1), (-7.5, 16, vb + 7), (-.45, 0, 0),
           pintura=lambda p, n, f: tom(PRETO, p) if 2.0 < np.hypot(p[0] + 7.5, p[1] - 16) < 3.2 or abs(p[1] - 16) < .5 else (None, None, None))
    for lado in (-1, 1):
        t = "e" if lado < 0 else "d"
        m.peca("assento" + t, (lado * 7.5 - 6, 4.4, -7), (12, 1.8, 11), pintura=liso(BANCO), slot="assento")
        m.peca("encosto" + t, (-6, 0, 0), (12, 13, 2), (lado * 7.5, 5.5, 3), (.12, 0, 0), pintura=liso(BANCO), slot="encosto")
        m.peca("apoio" + t, (-3, 13, .2), (6, 4, 1.6), (lado * 7.5, 5.5, 3), (.12, 0, 0), pintura=liso(BANCO2), slot="apoio")
        m.peca("retro" + t, (-1.5, 0, -1), (3, 2.6, 2), (lado * 16.8, 17.6, vb + 3), (0, 0, 0),
               pintura=lambda p, n, f: tom((190, 210, 220), p) if n[2] > .5 else tinta(p, n), slot="retro")
    if not picape:
        m.peca("bancot", (-13.5, 4.4, 9), (27, 1.8, 10), pintura=liso(BANCO))
        m.peca("encostot", (-13.5, 0, 0), (27, 12.5, 2), (0, 5.5, 19), (.10, 0, 0), pintura=liso(BANCO))
    if seda and not policia:   # só aparece no táxi
        def letreiro(p, n, fora):
            if abs(n[2]) > .5:
                u = (p[0] if n[2] > .5 else -p[0]) * 2 + 8
                v = (tetoy + 4.2 - p[1]) * 2 - 2.4
                tinta_ = escrita("TAXI", u, v) or (int(np.floor(u)), int(np.floor(v))) in ((6, -2), (5, -1))
                c = (44, 40, 30, 255) if tinta_ else (255, 238, 176, 255)
                return c, None, None if tinta_ else (250, 222, 130, 235)
            return (255, 232, 160, 255), None, (240, 206, 110, 220)
        m.peca("luminoso", (-5, tetoy, 0), (10, 4.2, 3), pintura=letreiro)
    for i, (s, z) in enumerate(((-1, ez[0]), (1, ez[0]), (-1, ez[1]), (1, ez[1]))):
        m.roda(i, s * 13.7, z, raio, 3.5)
    alertas(m, 13.6, frente - .2, tras + .2, 13.8)
    if suv or picape:
        levantar(m, ALTO)
    return m


ALTO = 1.8  # quanto o utilitário e a picape são mais altos do chão


def levantar(m, dy):
    """Sobe a carroceria e aumenta as rodas; cada peça continua sendo pintada como se estivesse na altura original."""
    pais = m.pais
    rodas, m.rodas = m.rodas, []
    m.pecas = [p for p in m.pecas if not pais[p.nome]]
    for p in m.pecas:
        p.pos = (p.pos[0], p.pos[1] + dy, p.pos[2])
        p.pintura = (lambda f: lambda q, n, fora: f(np.asarray(q, float) - (0, dy, 0), n, fora))(p.pintura)
    for i, x, raio, z in rodas:
        m.roda(i, x, z, raio + dy, 4)


def tubo(m, nome, a, b, e, pintura, slot=None, pai=None):
    """Cano reto de {a} até {b} (mesmo x nas pontas)."""
    dy, dz = b[1] - a[1], b[2] - a[2]
    m.peca(nome, (-e / 2, 0, -e / 2), (e, a3.meio(np.hypot(dy, dz)), e), a, (atan2(dz, dy), 0, 0), pintura=pintura, slot=slot or nome, pai=pai)


def bicicleta():
    m = Modelo("bicicleta", 128, 128)
    pinta, preto, cromo = (lambda p, n, f: tinta(p, n)), liso(PRETO), liso(CROMO)
    m.roda(0, 0, -9.5, 5.5, 1, True)
    m.roda(2, 0, 9, 5.5, 1, True)
    for s in (-.9, .9):
        tubo(m, f"garfo{s}", (s, 5.5, -9.5), (s, 13.5, -6.5), .5, pinta, "garfo")
        tubo(m, f"baixo{s}", (s, 5.5, 9), (s, 5, 1), .5, pinta, "baixo")
        tubo(m, f"tirante{s}", (s, 5.5, 9), (s, 13, 3.4), .5, pinta, "tirante")
    tubo(m, "direcao", (0, 11.5, -7.2), (0, 17.5, -5), 1, pinta)
    tubo(m, "cano_cima", (0, 13.4, -6.4), (0, 13, 3.4), 1, pinta)
    tubo(m, "cano_baixo", (0, 12, -7), (0, 5, 1), 1, pinta)
    tubo(m, "cano_selim", (0, 5, 1), (0, 14.6, 3.9), 1, pinta)
    m.peca("guidao", (-5.5, 17.2, -5.6), (11, 1, 1), pintura=lambda p, n, f: tom(PRETO if abs(p[0]) > 3.4 else CROMO, p))
    m.peca("selim", (-1.75, 14.6, 1.4), (3.5, 1.2, 5.5), pintura=preto)
    m.peca("farol", (-1, 14.6, -8.4), (2, 2, 1.5), pintura=lambda p, n, f: ((255, 250, 226, 255), None, (255, 246, 210, 255)) if n[2] < -.5 else tom(PRETO, p))
    m.peca("coroa", (1, 3.4, -.6), (.5, 3.2, 3.2), pintura=cromo)
    for i, s in enumerate((-1, 1)):
        m.peca(f"pe_de_vela{i}", (s * 1.8 - .25, 5 - (4 if s > 0 else 0), .75), (.5, 4, .5), pintura=cromo, slot="pe_de_vela")
        m.peca(f"pedal{i}", (s * 2.9 - 1, .9 if s > 0 else 8.8, .1), (2, .5, 1.8), pintura=preto, slot="pedal")
    # Cesta na frente e bagageiro atrás
    vime = lambda p, n, f: tom((178, 134, 84), p, 6) if int(p[1] * 2) % 2 or int((p[0] + p[2] + 40) * 1.0) % 2 else tom((138, 98, 58), p, 5)
    for nome, a, tam in (("cesta_f", (-3.5, 12, -14), (7, 4.5, .5)), ("cesta_t", (-3.5, 12, -9.4), (7, 4.5, .5)), ("cesta_e", (-3.5, 12, -13.5), (.5, 4.5, 4)), ("cesta_d", (3, 12, -13.5), (.5, 4.5, 4)),
                         ("cesta_b", (-3.5, 12, -13.5), (7, .5, 4))):
        m.peca(nome, a, tam, pintura=vime)
    m.peca("bagageiro", (-2, 11.6, 5.4), (4, .5, 7), pintura=preto)
    m.peca("refletor", (-.75, 9.6, 14.2), (1.5, 1.5, .5), pintura=lambda p, n, f: ((214, 52, 44, 255), None, (190, 34, 28, 210)))
    return m


def patinete():
    m = Modelo("patinete", 128, 128)
    pinta, preto = (lambda p, n, f: tinta(p, n)), liso(PRETO)
    m.roda(0, 0, -9.5, 2.5, 1.5)
    m.roda(2, 0, 9, 2.5, 1.5)
    m.peca("prancha", (-2.75, 2.4, -6), (5.5, 1.2, 13), pintura=lambda p, n, f: tom(PRETO * (1.5 if int(p[2] * 2 + 60) % 3 else 1.1), p) if n[1] > .5 else tinta(p, n))
    tubo(m, "pescoco", (0, 3, -6), (0, 6.5, -8.6), 1.5, pinta)
    tubo(m, "haste", (0, 2.5, -9.5), (0, 19, -6.8), 1, pinta)
    m.peca("paralama", (-1.25, 5, 6.6), (2.5, .5, 5), pintura=pinta)
    m.peca("guidao", (-5, 18.6, -7.4), (10, 1, 1), pintura=lambda p, n, f: tom(PRETO if abs(p[0]) > 2.6 else CROMO, p))
    m.peca("visor", (-1, 19.6, -7.6), (2, .5, 1.5), pintura=lambda p, n, f: ((150, 220, 230, 255), None, (120, 200, 215, 220)) if n[1] > .5 else tom(PRETO, p))
    m.peca("farol", (-.75, 15, -8.8), (1.5, 1.5, 1), pintura=lambda p, n, f: ((255, 250, 226, 255), None, (255, 246, 210, 255)) if n[2] < -.5 else tom(PRETO, p))
    return m


def onibus():
    m = Modelo("onibus", 512, 256)
    X, Y0, Y1, Z = 19, 5, 46, 64
    ez, raio, arco = (-43, 40), 7.5, 9
    creme = np.array((240, 238, 230.))

    def lado(portas):
        def f(p, n, fora):
            y, z = p[1], p[2]
            for e in ez:
                d = np.hypot(z - e, y - raio)
                if d < arco:
                    return None, None, None
                if d < arco + .9 and fora:
                    return tom(PRETO, p)
            for z0, z1 in portas:
                if z0 < z < z1 and y < 42:
                    meio = abs(z - (z0 + z1) / 2) < .5
                    if min(z - z0, z1 - z) < .9 or meio or y < 9 or y > 41:
                        return tom(PRETO * 1.2, p)
                    return reflexo(p, fora)
            zm = (z + 64) % 16
            if 23 < y < 40 and 1 < zm < 15 and abs(z) < 63:
                if y > 39.2 or y < 23.8 or zm < 1.7 or zm > 14.3 or abs(y - 34.5) < .3:
                    return tom(PRETO, p) if fora else tom(creme * .8, p)
                return reflexo(p, fora)
            if not fora:
                return tom(creme * .86, p)
            if y < 7.5:
                return tom(PRETO, p)
            if y > 41.5 or y < 20.5:
                return tinta(p, n, .8 if abs(zm - .3) < .3 and y < 20 else 1)
            return tom(creme, p)
        return f

    def cara(p, n, fora):
        x, y = abs(p[0]), p[1]
        if y > 40.4:
            if not fora:
                return tom(PRETO, p)
            if x < 17 and 40.8 < y < 45.6:
                aceso = escrita("CIRCULAR", (7.9 - p[0]) * 2, (45 - y) * 2 - .9)
                return ((255, 190, 90, 255), None, (255, 176, 70, 255)) if aceso else tom((26, 26, 30), p, 1)
            return tinta(p, n)
        if y > 20:
            if x < 17.6 and 21 < y < 40:
                return reflexo(p, fora) if x > .35 else tom(PRETO, p)
            return tom(PRETO, p)
        if not fora:
            return tom(creme * .8, p)
        if 10.5 < y < 14 and 11 < x < 16.5:
            return (255, 253, 240, 255), None, (255, 250, 226, 255)
        if y < 8 or (10 < y < 14.5 and x > 10.4):
            return tom(PRETO, p)
        if 11 < y < 13.5 and x < 6:
            return tom(CROMO if abs(y % 1 - .25) < .25 else PRETO, p)
        return tinta(p, n)

    def costas(p, n, fora):
        x, y = abs(p[0]), p[1]
        if not fora:
            return tom(creme * .8, p)
        if 11 < y < 17 and x > 14.5:
            return (214, 52, 44, 255), None, (190, 34, 28, 210)
        if 26 < y < 39 and x < 15:
            return tom(PRETO, p) if x > 14.3 or y < 26.7 or y > 38.3 else reflexo(p, fora)
        if y < 8 or (12 < y < 20 and x < 11 and int(y) % 2):
            return tom(PRETO, p)
        return tinta(p, n) if y < 20.5 or y > 41.5 else tom(creme, p)

    m.topo("frente0", X - 1, Y0, -Z, X - 1, 20, -Z, cara)
    m.topo("frente1", X - 1, 20, -Z, X - 1, 40.4, -Z + 2, cara)
    m.topo("frente2", X - 1, 40.4, -Z + 2, X - 1, Y1, -Z + 3.5, cara)
    m.topo("costas", X - 1, Y1, Z, X - 1, Y0, Z, costas)
    m.lados("quinaf", (X - 1, Y0, -Z), (X - 1, Y1, -Z + 3.4), (X, Y0, -Z + 1.5), (X, Y1 - .6, -Z + 4.4), lambda p, n, f: tinta(p, n) if p[1] < 20.5 or p[1] > 41 else tom(PRETO, p))
    teto = lambda p, n, f: tom(creme if abs(p[0]) > 3 or f is False else creme * .95, p)
    for i in range(4):
        z0, z1 = -Z + 32 * i + (1.5 if i == 0 else 0), -Z + 32 * (i + 1)
        zt = -Z + 3.5 if i == 0 else z0
        portas = [(-58.5, -53)] if i == 0 else [(4, 14)] if i == 2 else []
        for s in (1, -1):
            pt = lado(portas if s > 0 else [])
            e = (X, Y0, z0), (X, Y1 - .6, zt + (.9 if i == 0 else 0)), (X, Y0, z1), (X, Y1 - .6, z1)
            if s > 0:
                m.chapa(f"ladod{i}", *e, pt, f"ladod{i}")
            else:
                e = [(-q[0], q[1], q[2]) for q in e]
                m.chapa(f"ladoe{i}", e[1], e[0], e[3], e[2], pt, f"ladoe{i}")
        m.topo(f"teto{i}", X - .4, Y1, zt, X - .4, Y1, z1, teto)
        m.peca(f"piso{i}", (-18, 7, -Z + 1 + 31.5 * i), (36, 1, 31.5), pintura=liso((104, 106, 110)), slot="piso")
    for i, (z, w) in enumerate(((-30, 22), (30, 20))):
        m.peca(f"ar{i}", (-9, Y1, z - w / 2), (18, 3, 20), pintura=liso(creme * .9), slot="ar")
    for i, z in enumerate(ez):
        m.peca(f"poco{i}", (-14.5, 8, z - 9.5), (29, 8, 19), pintura=liso((92, 94, 98)), slot="poco")
    m.peca("painel", (-16, 8, -61), (32, 12, 5), pintura=liso(BANCO2 * .8))
    m.peca("volante", (-4, -4, -.5), (8, 8, 1), (-11, 22, -53.5), (-.9, 0, 0),
           pintura=lambda p, n, f: tom(PRETO, p) if np.hypot(p[0] + 11, (p[1] - 22) / np.cos(.9)) > 2.9 or abs(p[0] + 11) < .5 else (None, None, None))
    for i, (x, z) in enumerate(BANCOS_ONIBUS):
        m.peca(f"assento{i}", (x - 4.5, 12, z - 5), (9, 1.6, 8), pintura=liso((64, 104, 132)), slot="assento")
        m.peca(f"pe{i}", (x - 1.5, 8, z - 3), (3, 4, 4), pintura=liso(CROMO * .8), slot="pe")
        m.peca(f"encosto{i}", (-4.5, 0, 0), (9, 13, 1.5), (x, 13, z + 3), (.10, 0, 0), pintura=liso((64, 104, 132)), slot="encosto")
    for i, (x, z) in enumerate(((5, -22), (-5, 0), (5, 24))):
        m.peca(f"mastro{i}", (x - .5, 8, z - .5), (1, 37, 1), pintura=liso((232, 196, 84)), slot="mastro")
    for s in (-1, 1):
        m.peca("retro" + ("e" if s < 0 else "d"), (s * 20.5 - 1.5, 28, -63), (3, 7, 1.5), pintura=liso(PRETO), slot="retro")
    for i, (s, z) in enumerate(((-1, ez[0]), (1, ez[0]), (-1, ez[1]), (1, ez[1]))):
        m.roda(i, s * 16.8, z, raio, 4)
    alertas(m, 16.6, -64.2, 64.2, 15)
    return m


# As mesmas posições de transito/ModeloCarro.java (o primeiro é o motorista).
BANCOS_ONIBUS = [(-11, -46), (-12, -22), (12, -22), (-12, -6), (12, -6), (-12, 10), (-12, 26), (12, 26), (-12, 50), (12, 50)]


def alertas(m, larg, frente, tras, y):
    """Pisca-alerta dos quatro cantos: só existe na camada de luz e só aparece quando o carro para numa batida."""
    for i, (s, z) in enumerate(((-1, frente), (1, frente), (-1, tras), (1, tras))):
        m.peca(f"pisca{i}", (s * larg - 1.6, y, z - .8), (3.2, 2, 1.6), pintura=lambda p, n, f: (None, None, (255, 158, 40, 255)), slot="pisca")


def ambulancia(bombeiros=False):
    """Furgão de socorro: branco, com faixa laranja e verde-água e a palavra AMBULÂNCIA (sem emblema protegido); ou o carro vermelho dos bombeiros."""
    m = Modelo("bombeiros" if bombeiros else "ambulancia", 512, 256)
    palavra, numero = ("BOMBEIROS", "193") if bombeiros else ("AMBULANCIA", "192")
    X, Y0, Y1, Z = 17, 4, 40, 46
    ez, raio, arco = (-31, 28), 6, 7.6
    branco, laranja, agua = np.array((244, 245, 242.)), np.array((226, 104, 44.)), np.array((44, 142, 146.))
    letra, letra2 = laranja * .92, agua * .9
    if bombeiros:
        branco, laranja, agua = np.array((196, 40, 34.)), np.array((240, 240, 236.)), np.array((240, 190, 60.))
        letra = letra2 = np.array((250, 246, 236.))

    def faixas(p):
        y = p[1]
        return laranja if 11 < y < 15.4 else agua if 16.2 < y < 17.4 else branco

    def lado(p, n, fora):
        y, z = p[1], p[2]
        for e in ez:
            d = np.hypot(z - e, y - raio)
            if d < arco:
                return None, None, None
            if d < arco + .8 and fora:
                return tom(PRETO, p)
        topo = 19.5 + (z + 38) * 1.35                         # a janela acompanha o para-brisa
        if 20.6 < y < 32 and z < -18 and y < topo - 1.6 and z > -36:
            if y < 21.4 or y > 31.2 or z > -18.8 or y > topo - 2.6 or abs(z + 29) < .4:
                return tom(PRETO, p)
            return reflexo(p, fora)
        if not fora:
            return tom(branco * .82, p)
        if y < 6.4:
            return tom(PRETO, p)
        if abs(z + 16.6) < .25 or abs(z + 35.4) < .25 and y < 20 or (p[0] > 0 and abs(z - 14) < .25 and y < 37):
            return tom(faixas(p) * .72, p)                    # portas
        if (-22 < z < -18.6 or p[0] > 0 and 9.6 < z < 13) and 18.2 < y < 19.2:
            return tom(PRETO * 1.4, p)
        if z > -15:
            if escrita(palavra, (35 - z) if p[0] > 0 else (z + 5), 32.6 - y):
                return tom(letra, p)
            if escrita(numero, ((44 - z) if p[0] > 0 else (z - 33)) * 1.2, (24.6 - y) * 1.2):
                return tom(letra2, p)
        return tom(faixas(p), p)

    def cara(p, n, fora):
        x, y = abs(p[0]), p[1]
        if not fora:
            return tom(branco * .8, p)
        if 11 < y < 14.6 and 9.6 < x < 15.4:
            return (255, 253, 240, 255), None, (255, 250, 226, 255)
        if y < 6.6 or (10.4 < y < 15.2 and x > 9):
            return tom(PRETO, p)
        if 11 < y < 14.4 and x < 8:
            return tom(CROMO if abs(y % 1 - .25) < .25 else PRETO, p)
        if 7 < y < 9.6 and x < 4.5:
            return tom((40, 44, 60) if escrita("1857", (4.5 - p[0]) * 2 - 1.5, (9.6 - y) * 2) else (232, 232, 226), p, 1)
        return tom(branco, p)

    def costas(p, n, fora):
        x, y = abs(p[0]), p[1]
        if not fora:
            return tom(branco * .8, p)
        if 10 < y < 20 and x > 13.6:
            return (214, 52, 44, 255), None, (190, 34, 28, 210)
        if 24 < y < 35 and 2 < x < 12.6:
            return tom(PRETO, p) if x < 2.8 or x > 11.8 or y < 24.8 or y > 34.2 else reflexo(p, fora)
        if x < .3:
            return tom(PRETO, p)
        if y < 6.4 or (15 < y < 16.4 and 1.2 < x < 4.4):
            return tom(PRETO, p)
        return tom(faixas(p), p)

    def testa(p, n, fora):
        if fora and escrita(palavra, (9.9 - p[0]) * 2, (38.2 - p[1]) * 1.5):
            return tom(letra, p)
        return tom(branco if fora else branco * .85, p)

    claro = lambda p, n, f: tom(branco if f else branco * .85, p)
    m.topo("frente0", X - 1.6, Y0, -Z, X - 1.6, 17, -Z, cara)
    m.topo("capo", X - 1.6, 17, -Z, X - .4, 19.5, -38, claro)
    m.topo("parabrisa", X - .4, 19.5, -38, X - 1.2, 33, -28, por_cantos(lambda k: vidro(k, 1.2, tingida=False)))
    m.topo("testa", X - 1.2, 33, -28, X - .8, Y1, -22, testa)
    m.topo("costas", X - .4, Y1, Z, X - .4, Y0, Z, costas)
    cortes = [(-Z + 2, 17.5), (-38, 19.5), (-28, 33), (-22, Y1), (12, Y1), (Z, Y1)]
    m.lados("quinaf", (X - 1.6, Y0, -Z), (X - 1.6, 17, -Z), (X, Y0, -Z + 2), (X, 17.5, -Z + 2), cara)
    for i, ((z0, y0), (z1, y1)) in enumerate(zip(cortes, cortes[1:])):
        m.chapa(f"ladod{i}", (X, Y0, z0), (X, y0, z0), (X, Y0, z1), (X, y1, z1), lado, f"ladod{i}")
        m.chapa(f"ladoe{i}", (-X, y0, z0), (-X, Y0, z0), (-X, y1, z1), (-X, Y0, z1), lado, f"ladoe{i}")
    for i, (z0, z1) in enumerate(((-22, 12), (12, Z))):
        m.topo(f"teto{i}", X - .4, Y1, z0, X - .4, Y1, z1, claro)
        m.peca(f"piso{i}", (-16, 6, -44 + i * 45), (32, 1, 45), pintura=liso((104, 106, 110)), slot="piso")
    for i, z in enumerate(ez):
        m.peca(f"poco{i}", (-12.6, 6.5, z - 8), (25.2, 6.5, 16), pintura=liso(PRETO), slot="poco")
    m.peca("divisoria", (-16, 7, -13), (32, 32, 1), pintura=lambda p, n, f: reflexo(p, True) if abs(p[0]) < 6 and 24 < p[1] < 33 else tom(branco * .9, p))
    m.peca("painel", (-15.6, 11, -38), (31.2, 7.6, 7), pintura=liso(BANCO2 * .8))
    m.peca("volante", (-3.4, -3.4, -.5), (6.8, 6.8, 1), (-8, 20.4, -29.5), (-.6, 0, 0),
           pintura=lambda p, n, f: tom(PRETO, p) if np.hypot(p[0] + 8, (p[1] - 20.4) / np.cos(.6)) > 2.4 or abs(p[0] + 8) < .5 else (None, None, None))
    for lado_ in (-1, 1):
        t = "e" if lado_ < 0 else "d"
        m.peca("assento" + t, (lado_ * 8 - 5.5, 9.6, -27), (11, 1.8, 10), pintura=liso(BANCO), slot="assento")
        m.peca("encosto" + t, (-5.5, 0, 0), (11, 14, 2), (lado_ * 8, 10.8, -17.4), (.10, 0, 0), pintura=liso(BANCO), slot="encosto")
        m.peca("retro" + t, (lado_ * 18.6 - 1.5, 21, -35), (3, 6.4, 1.6), pintura=liso(PRETO), slot="retro")
    # Leito e armário vistos pelas janelas de trás
    m.peca("leito", (-5, 14, -6), (10, 3, 40), pintura=liso((236, 240, 242)))
    m.peca("leito_pe", (-3.5, 7, -2), (7, 7, 32), pintura=liso(CROMO * .8))
    m.peca("armario", (-16, 22, -8), (6, 14, 40), pintura=lambda p, n, f: tom(agua if abs(p[2] % 10 - 5) < .3 or abs(p[1] - 29) < .3 else branco, p))
    # Giroflex: base branca, duas cúpulas e a luz, que pisca de um lado e de outro com a sirene ligada
    m.peca("barra", (-12, Y1, -19), (24, 1.2, 5), pintura=liso(PRETO))
    for s in (-1, 1):
        t = "e" if s < 0 else "d"
        cor = (206, 48, 40) if s < 0 else (52, 104, 206)
        m.peca("cupula" + t, (s * 7 - 4.6, Y1 + 1.2, -18.6), (9.2, 3.2, 4.2), pintura=liso(cor, 6), slot="cupula" + t)
        m.peca("giro" + t, (s * 7 - 4.8, Y1 + 1, -18.8), (9.6, 3.6, 4.6), pintura=(lambda c: lambda p, n, f: (None, None, (*c, 255)))((255, 84, 66) if s < 0 else (92, 150, 255)), slot="giro" + t)
    if bombeiros:                           # escada no teto e mangueira enrolada de cada lado
        for s in (-1, 1):
            m.peca(f"escada{s}", (s * 5 - .75, Y1 + 2.4, -11), (1.5, 2, 56), pintura=liso(CROMO), slot="escada")
        for i in range(9):
            m.peca(f"degrau{i}", (-4.25, Y1 + 3, -8 + i * 6), (8.5, 1, 1), pintura=liso(CROMO * .85), slot="degrau")
        for i, z in enumerate((-10, 40)):
            m.peca(f"suporte{i}", (-7, Y1, z), (14, 2.4, 2), pintura=liso(PRETO), slot="suporte")
    alertas(m, 15.2, -46.2, 46.2, 15.2)
    for i, (s, z) in enumerate(((-1, ez[0]), (1, ez[0]), (-1, ez[1]), (1, ez[1]))):
        m.roda(i, s * 15, z, raio, 4)
    return m


# ------------------------------------------------------------------ Texturas
def preparar(m):
    a3.PECAS[:] = m.pecas
    a3.LARG, a3.ALT = m.larg, m.alt
    slots, uso = a3.embalar()
    c, _ = a3.pintar(slots)
    pintura = c[0].copy()
    tinge = c[0][..., 3] == TINTA
    pintura[~tinge] = 0
    pintura[..., 3][tinge] = 255
    c[0][tinge] = 0
    m.camadas = [pintura, c[0], c[1], c[2]]
    m.tem = {}
    for s, p in slots.items():
        w, h = a3.tamanho_uv(p)
        u, v = p.uv
        m.tem[s] = [bool((x[v * RES:(v + h) * RES, u * RES:(u + w) * RES, 3] > 0).any()) for x in m.camadas]
    print(m.nome, len(m.pecas), "peças; altura de textura", uso, "de", m.alt)


def num(v):
    s = f"{v:.4f}".rstrip("0").rstrip(".")
    return ("0" if s in ("-0", "") else s) + "F"


def java(modelos):
    corpo = []
    for m in modelos:
        for c, camada in enumerate(CAMADAS):
            r = [f"\t\tPartDefinition roda{i} = roda(r, {i}, {num(x)}, {num(y)}, {num(z)});" for i, x, y, z in m.rodas]
            for p in m.pecas:
                if not m.tem[p.slot][c]:
                    continue
                pai = m.pais[p.nome]
                pos = (0, 0, 0) if pai else p.pos
                n = ", ".join(num(v) for v in (*p.a, *p.tam, *pos, *p.rot))
                r.append(f'\t\tp({pai or "r"}, "{p.nome}", {p.uv[0]}, {p.uv[1]}, {"true" if p.espelho else "false"}, {n});')
            corpo.append(f"""
	public static LayerDefinition {m.nome}_{camada}() {{
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
""" + "\n".join(r) + f"""
		return LayerDefinition.create(m, {m.larg}, {m.alt});
	}}""")
    txt = '''package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Modelos dos carros. ARQUIVO GERADO por {@code arte_fonte/carros_3d.py} (mude lá e rode o script de novo).
 * y para cima, frente para -z, origem no chão. Quatro camadas com a mesma geometria: pintura (tingida), casco, vidro e luz.
 */
public final class CarroModel extends EntityModel<CarroRenderer.Estado> {
	private final ModelPart[] rodas = new ModelPart[4];
	private final ModelPart luminoso;
	private final ModelPart[] piscas = new ModelPart[4], giros = new ModelPart[2];
	private final ModelPart capacete;
	/** Folhas das portas do metrô: lado (d, e), porta e folha. */
	private final ModelPart[] portas = new ModelPart[8];

	public CarroModel(ModelPart raiz) {
		super(raiz);
		for (int i = 0; i < 4; i++)
			rodas[i] = raiz.hasChild("roda" + i) ? raiz.getChild("roda" + i) : null;
		luminoso = raiz.hasChild("luminoso") ? raiz.getChild("luminoso") : null;
		for (int i = 0; i < 4; i++)
			piscas[i] = raiz.hasChild("pisca" + i) ? raiz.getChild("pisca" + i) : null;
		for (int i = 0; i < 2; i++)
			giros[i] = raiz.hasChild(i == 0 ? "giroe" : "girod") ? raiz.getChild(i == 0 ? "giroe" : "girod") : null;
		capacete = raiz.hasChild("capacete") ? raiz.getChild("capacete") : null;
		for (int i = 0; i < 8; i++) {
			String n = "porta" + (i < 4 ? "d" : "e") + i / 2 % 2 + i % 2;
			portas[i] = raiz.hasChild(n) ? raiz.getChild(n) : null;
		}
	}

	@Override
	public void setupAnim(CarroRenderer.Estado e) {
		super.setupAnim(e);
		for (int i = 0; i < 4; i++) {
			if (rodas[i] == null)
				continue; // bicicleta e patinete têm só a 0 e a 2
			rodas[i].xRot = e.giroRodas;
			if (i < 2)
				rodas[i].yRot = e.volante;
		}
		if (luminoso != null)
			luminoso.visible = e.taxi;
		int t = (int) e.ageInTicks;
		for (int i = 0; i < 4; i++)
			if (piscas[i] != null)
				piscas[i].visible = (e.pisca || (e.setas & (i % 2 == 0 ? 1 : 2)) != 0) && t % 14 < 8;
		if (capacete != null) // quem mora na cidade só anda de moto com capacete
			capacete.visible = e.ocupantes.length > 0 && !e.ocupantes[0].isEmpty();
		for (int i = 0; i < 8; i++)
			if (portas[i] != null)
				portas[i].z = (i % 2 == 0 ? -9F : 9F) * (i < 4 ? e.portaDireita : e.portaEsquerda);
		// Dois lampejos de um lado, dois do outro.
		for (int i = 0; i < 2; i++)
			if (giros[i] != null)
				giros[i].visible = e.sirene && t / 8 % 2 == i && t % 4 < 3;
	}

	static PartDefinition roda(PartDefinition r, int i, float x, float y, float z) {
		return r.addOrReplaceChild("roda" + i, CubeListBuilder.create(), PartPose.offset(x, y, z));
	}

	public static void p(PartDefinition r, String nome, int u, int v, boolean espelho, float x, float y, float z, float w, float h, float d, float px, float py, float pz, float rx,
			float ry, float rz) {
		r.addOrReplaceChild(nome, CubeListBuilder.create().texOffs(u, v).mirror(espelho).addBox(x, y, z, w, h, d), PartPose.offsetAndRotation(px, py, pz, rx, ry, rz));
	}
''' + "\n".join(corpo) + "\n}\n"
    os.makedirs(os.path.dirname(JAVA), exist_ok=True)
    with open(JAVA, "w", encoding="utf-8", newline="\n") as f:
        f.write(txt)


# ------------------------------------------------------------------ Prévia e ícones
def bonecos(lugares, alt):
    """Pessoas sentadas (blocos simples) só para conferir as proporções na prévia."""
    r = []
    for x, z in lugares:
        for nome, a, t, cor in (("cab", (-3.75, 17.5, -3.75), (7.5, 7.5, 7.5), (226, 180, 146)), ("cabelo", (-3.9, 22.5, -3.9), (7.8, 2.7, 7.8), (70, 48, 34)),
                                ("tronco", (-3.75, 6.3, -1.9), (7.5, 11.2, 3.8), (84, 128, 104)), ("pernas", (-3.6, 4.6, -11), (7.2, 3.5, 11), (62, 70, 96)),
                                ("bracos", (-7.2, 9, -7), (14.4, 3, 7), (84, 128, 104))):
            r.append(a3.Peca(f"{nome}{x}{z}", tuple(np.array(a) + (x, alt, z)), t, pintura=liso(cor)))
    return r


def desenhar(m, cor, W, H, olho, alvo, campo, taxi=False, gente=None, alt=0.0):
    """A prévia do aeróbus com a pintura já tingida e, se pedido, gente nos bancos."""
    pecas = [p for p in m.pecas if p.nome != "luminoso" or taxi]
    base = m.camadas[1].astype(float)
    t = m.camadas[0][..., 3] > 0
    base[t] = m.camadas[0][t] * (*[((cor >> s) & 255) / 255 for s in (16, 8, 0)], 1)
    camadas = [base, m.camadas[2].astype(float), m.camadas[3].astype(float)]
    tem = {s: [v[0] or v[1], v[2], v[3]] for s, v in m.tem.items()}
    larg, alt_tex = m.larg, m.alt
    if gente:
        extra = bonecos(gente, alt)
        h = 40
        camadas = [np.concatenate([c, np.zeros((h * RES, larg * RES, 4))]) for c in camadas]
        u = 0
        for p in extra:
            chave = p.nome.rstrip("0123456789.-")
            p.uv = (u, alt_tex)
            p.slot = p.nome
            w, _ = a3.tamanho_uv(p)
            if u + w > larg:
                break
            q = p.pintura(np.array(p.a), None, True)[0]
            camadas[0][alt_tex * RES:, u * RES:(u + w) * RES] = q
            u += w
            tem[p.nome] = [True, False, False]
            pecas.append(p)
            if u + 80 > larg:
                u = 0
        alt_tex += h
    a3.LARG, a3.ALT = larg, alt_tex
    a3.PECAS[:] = pecas
    return a3.ver(camadas, tem, W, H, olho, alvo, campo)


def previa(ms, saida):
    h, s, o, b, u, pk, bi, pa, po, bo = ms
    gc = [(-7.5, -2)]
    vistas = [("hatch, frente", h, 0xC23B32, (-58, 44, -84), (0, 12, 0), 40, False, gc, 0), ("hatch, traseira", h, 0x3E74B8, (62, 46, 84), (0, 12, 0), 40, False, None, 0),
              ("sedã, lado", s, 0xB4BBC1, (-104, 20, -6), (0, 13, 0), 42, False, gc, 0), ("táxi", s, 0xF0C23A, (66, 34, -84), (0, 14, 0), 42, True, gc, 0),
              ("táxi por trás", s, 0xF0C23A, (-46, 58, 92), (0, 12, 0), 42, True, None, 0), ("dentro, banco do motorista", h, 0xC23B32, (-7.5, 21.5, -1), (-5, 17, -40), 85, False, None, 0),
              ("ônibus, porta", o, 0x3F7F8C, (120, 60, -150), (0, 22, 0), 42, False, [BANCOS_ONIBUS[0]], 7.5), ("ônibus, traseira", o, 0xB9533C, (-130, 60, 150), (0, 22, 0), 42, False, None, 0),
              ("frente do ônibus", o, 0x3F7F8C, (0, 30, -170), (0, 24, 0), 32, False, [BANCOS_ONIBUS[0]], 7.5),
              ("ambulância", b, 0xFFFFFF, (84, 44, -112), (0, 18, 0), 42, False, [(-8, -22)], 5.3), ("ambulância, lado e trás", b, 0xFFFFFF, (-110, 46, 96), (0, 18, 0), 42, False, None, 0),
              ("ambulância de frente", b, 0xFFFFFF, (0, 28, -130), (0, 20, 0), 34, False, [(-8, -22)], 5.3),
              ("utilitário", u, 0xD8CDB4, (-64, 46, -88), (0, 14, 0), 42, False, gc, 1.8), ("utilitário, trás", u, 0x4A4F56, (66, 46, 88), (0, 14, 0), 42, False, None, 0),
              ("picape", pk, 0xA83A30, (-66, 40, -92), (0, 14, 0), 42, False, gc, 1.8), ("picape, trás", pk, 0x35618F, (70, 62, 92), (0, 12, 0), 42, False, None, 0),
              ("bicicleta", bi, 0xD0402F, (-40, 20, -20), (0, 9, 0), 40, False, None, 0), ("bicicleta, trás", bi, 0x3E9A63, (30, 26, 32), (0, 9, 0), 40, False, None, 0),
              ("patinete", pa, 0xF0B93A, (-36, 20, -24), (0, 9, 0), 40, False, None, 0), ("polícia", po, 0xF2F4F6, (-66, 40, -88), (0, 14, 0), 42, False, gc, 0),
              ("polícia, lado", po, 0xF2F4F6, (104, 20, 6), (0, 13, 0), 42, False, None, 0), ("bombeiros", bo, 0xFFFFFF, (84, 54, -112), (0, 18, 0), 42, False, None, 0), ("bombeiros, lado e trás", bo, 0xFFFFFF, (-110, 70, 96), (0, 18, 0), 42, False, None, 0)]
    W, H = 600, 380
    folha = Image.new("RGB", (W * 3, (H + 22) * ceil(len(vistas) / 3)), (40, 48, 56))
    d, fonte = ImageDraw.Draw(folha), ImageFont.truetype("arial.ttf", 14)
    for i, (nome, m, cor, olho, alvo, campo, taxi, gente, alt) in enumerate(vistas):
        x, y = i % 3 * W, i // 3 * (H + 22)
        folha.paste(desenhar(m, cor, W - 4, H, olho, alvo, campo, taxi, gente, alt), (x, y + 22))
        d.text((x + 8, y + 3), nome, fill=(235, 235, 235), font=fonte)
    folha.save(saida)


def escrever(caminho, dados):
    os.makedirs(os.path.dirname(caminho), exist_ok=True)
    with open(caminho, "w", encoding="utf-8", newline="\n") as f:
        json.dump(dados, f, ensure_ascii=False, indent=2)
        f.write("\n")


def itens(ms):
    por = {m.nome: m for m in ms}
    ns = "mod_espiritismo_minecraft:"
    pt = {"entity.mod_espiritismo_minecraft.carro": "Carro", "entity.mod_espiritismo_minecraft.carro_transito": "Carro da cidade", "entity.mod_espiritismo_minecraft.pedestre": "Pedestre",
          "tooltip.mod_espiritismo_minecraft.carro.1": "Clique no chão para colocar. Clique no veículo para subir.",
          "tooltip.mod_espiritismo_minecraft.carro.2": "Frente acelera, trás freia e dá ré, lados viram, pulo toca a buzina ou a campainha, agachar desce.",
          "tooltip.mod_espiritismo_minecraft.carro.3": "Anda melhor no asfalto. Agachado, clique no seu veículo vazio para guardar."}
    en = {"entity.mod_espiritismo_minecraft.carro": "Car", "entity.mod_espiritismo_minecraft.carro_transito": "City car", "entity.mod_espiritismo_minecraft.pedestre": "Pedestrian",
          "tooltip.mod_espiritismo_minecraft.carro.1": "Use on the ground to place it. Use the vehicle to get on.",
          "tooltip.mod_espiritismo_minecraft.carro.2": "Forward accelerates, back brakes and reverses, sides steer, jump honks or rings the bell, sneak gets out.",
          "tooltip.mod_espiritismo_minecraft.carro.3": "Faster on asphalt. Sneak and use your empty vehicle to pick it up."}
    a3.PECAS[:] = []
    G = 256
    for item, (modelo, cor, corante, npt, nen) in CORES.items():
        m = por[modelo]
        vista = ((-26, 20, -28), (0, 9, 0), 40) if modelo in ("bicicleta", "patinete") else ((-70, 46, -80), (0, 13, 0), 40)
        img = np.asarray(desenhar(m, cor, G, G, *vista, taxi=item == "carro_taxi"), float)
        a3.PECAS[:] = []
        fundo = np.asarray(a3.ver([np.zeros((1, 1, 4))] * 3, {}, G, G, *vista), float)
        masc = np.abs(img - fundo).sum(2) > 0
        ys, xs = np.where(masc)
        rgba = np.dstack([img, masc * 255.]).astype(np.uint8)[ys.min():ys.max() + 1, xs.min():xs.max() + 1]
        ic = Image.fromarray(rgba, "RGBA")
        f = 32 / max(ic.size)
        ic = ic.resize((max(1, round(ic.width * f)), max(1, round(ic.height * f))), Image.BOX)
        q = Image.new("RGBA", (32, 32))
        q.paste(ic, ((32 - ic.width) // 2, (32 - ic.height) // 2))
        b = np.asarray(q).copy()
        b[..., 3] = np.where(b[..., 3] > 120, 255, 0)
        os.makedirs(os.path.join(ATIVOS, "textures", "item", "transito"), exist_ok=True)
        Image.fromarray(b, "RGBA").save(os.path.join(ATIVOS, "textures", "item", "transito", item + ".png"), optimize=True)
        escrever(os.path.join(ATIVOS, "items", item + ".json"), {"model": {"type": "minecraft:model", "model": ns + "item/transito_" + item}})
        escrever(os.path.join(ATIVOS, "models", "item", "transito_" + item + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": ns + "item/transito/" + item}})
        topo = {"hatch": "IGI", "seda": "GGI", "suv": "GGG", "picape": "IGG"}.get(modelo)
        chave, forma = {"I": "minecraft:iron_ingot", "G": "minecraft:glass", "F": "minecraft:furnace", "C": "minecraft:leather", "D": f"minecraft:{corante}_dye"}, [topo, "IFI", "CDC"]
        forma = {"moto": [" G ", "IFI", "CDC"], "antigo": ["G G", "IFI", "CDC"], "conversivel": ["G  ", "IFI", "CDC"], "perua": ["GGG", "GFI", "CDC"], "van": ["IGG", "GFI", "CDC"], "caminhao": ["IGI", "FFI", "CDC"]}.get(modelo, forma)
        if modelo == "bicicleta":
            chave, forma = {"I": "minecraft:iron_ingot", "C": "minecraft:leather", "D": f"minecraft:{corante}_dye"}, ["I C", "IDI", "I I"]
        if modelo == "patinete":
            chave, forma = {"I": "minecraft:iron_ingot", "R": "minecraft:redstone", "D": f"minecraft:{corante}_dye"}, ["I  ", "ID ", "IRI"]
        escrever(os.path.join(DADOS, "recipe", "transito_" + item + ".json"), {
            "type": "minecraft:crafting_shaped", "category": "misc", "group": "carro_" + modelo, "key": chave, "pattern": forma, "result": {"id": ns + item}})
        escrever(os.path.join(DADOS, "recipe", "transito_repintar_" + item + ".json"), {
            "type": "minecraft:crafting_shapeless", "category": "misc", "group": "carro_" + modelo,
            "ingredients": [f"#{ns}carros_{modelo}", f"minecraft:{corante}_dye"], "result": {"id": ns + item}})
        pt["item.mod_espiritismo_minecraft." + item], en["item.mod_espiritismo_minecraft." + item] = npt, nen
    for modelo in dict.fromkeys(v[0] for v in CORES.values()):
        escrever(os.path.join(DADOS, "tags", "item", f"carros_{modelo}.json"), {"values": [ns + k for k, v in CORES.items() if v[0] == modelo]})
    lang = os.path.join(RAIZ, "resources", "assets", "espiritismo_transito", "lang")
    escrever(os.path.join(lang, "pt_br.json"), pt)
    escrever(os.path.join(lang, "en_us.json"), en)


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    ms = [carro("hatch"), carro("seda"), onibus(), ambulancia(), carro("suv"), carro("picape"), bicicleta(), patinete(), carro("policia"), ambulancia(True)]
    os.makedirs(TEX, exist_ok=True)
    for m in ms:
        preparar(m)
        for nome, c in zip(CAMADAS, m.camadas):
            Image.fromarray(np.clip(c, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(TEX, f"{m.nome}_{nome}.png"), optimize=True)
    java(ms)
    itens(ms)
    if len(sys.argv) > 1:
        previa(ms, sys.argv[1])
