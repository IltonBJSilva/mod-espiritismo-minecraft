"""Obras na rua e falta de luz: máquinas, sinalização, passarela, luzes de emergência, uniformes, itens e blocos.

Uso (na pasta do workspace):  python arte_fonte/imprevistos_3d.py                    grava tudo
                              python arte_fonte/imprevistos_3d.py previa.png [nome]  só a prévia, sem gravar

Usa as ferramentas de carros_3d.py (modelos), pessoas.py (roupas) e modelos_3d.py (itens) e escreve:
  textures/entity/carros/rua_<modelo>_{pintura,casco,vidro,luz}.png
  imprevistos/client/ImprevistosPecas.java   LayerDefinitions dos modelos novos
  textures/cidadaos/{operario,eletricista}_*.png
  blocos obra_chao e luzes apagadas; itens da obra e do apagão
Unidades: 1 = 1/16 de bloco; y para cima, frente para -z, origem no chão. Desenho próprio, sem marca real.
"""
import os
import sys
from math import atan2, ceil, cos, pi, sin

import numpy as np
from PIL import Image, ImageDraw, ImageFont

import carros_3d as c3
from carros_3d import BANCO, BORRACHA, CAMADAS, CROMO, PRETO, RES, Modelo, escrita, liso, reflexo, tom, tubo
from veiculos_3d import NADA, gravar_png

JAVA = os.path.join(c3.RAIZ, "java", "net", "mcreator", "modespiritismominecraft", "espiritismo", "imprevistos", "client", "ImprevistosPecas.java")
LARANJA, BRANCO, AMARELO = np.array((236, 108, 40.)), np.array((242, 242, 238.)), np.array((246, 190, 44.))
TERRA, MADEIRA, AZUL = np.array((128, 98, 70.)), np.array((176, 134, 84.)), np.array((62, 120, 178.))
ACESO = lambda c: (lambda p, n, f: ((*c, 255), None, (*c, 255)))


def preparar(m):
    """Embala e pinta, aumentando a textura até caber."""
    while True:
        try:
            return c3.preparar(m)
        except AssertionError as e:
            if "não coube" not in str(e) or m.alt >= 1024:
                raise
            m.alt *= 2


def cilindro(m, nome, centro, raio, comp, pintura, eixo="x", pai=None):
    """Cilindro de oito lados: quatro caixas giradas em volta do eixo."""
    t = c3.a3.meio(2 * raio * np.tan(pi / 8))
    for j in range(4):
        g = j * pi / 4
        k = 0
        if eixo == "x":
            a, s, r = (-comp / 2 + k, -raio, -t / 2), (comp - 2 * k, 2 * raio, t), (g, 0, 0)
        elif eixo == "z":
            a, s, r = (-raio, -t / 2, -comp / 2 + k), (2 * raio, t, comp - 2 * k), (0, 0, g)
        else:
            a, s, r = (-raio, -comp / 2 + k, -t / 2), (2 * raio, comp - 2 * k, t), (0, g, 0)
        m.peca(f"{nome}{j}", a, tuple(c3.a3.meio(v) for v in s), centro, r, pintura=pintura, slot=nome, pai=pai)


def zebra(a, b, passo=5):
    return lambda p, n, f: tom(a if int((p[0] + p[1] + p[2] + 200) / passo) % 2 else b, p)


# ------------------------------------------------------------------ Escavadeira (cada parte gira em volta da sua origem)
def esteira():
    m = Modelo("rua_esteira", 256, 128)

    def lagarta(p, n, f):
        if abs(n[0]) > .5:
            d = min((np.hypot(p[1] - 5, p[2] - z) for z in (-18, -9, 0, 9, 18)))
            return tom(CROMO * .5 if d < 2.6 else PRETO * .8, p)
        return tom(BORRACHA * (1.5 if int(p[2] + p[1] + 60) % 4 < 2 else 1), p)
    for s in (-1, 1):
        m.peca(f"l{s}", (s * 13 - 4, 1, -23), (8, 9, 46), pintura=lagarta, slot="lag")
        m.peca(f"lb{s}", (s * 13 - 3.9, 0, -20), (7.8, 11, 40), pintura=lagarta, slot="lagb")
    m.peca("eixo", (-10, 3, -11), (20, 6, 22), pintura=liso(PRETO * 1.2))
    cilindro(m, "coroa", (0, 10, 0), 9, 3, liso(CROMO * .5), "y")
    return m


def torre():
    m = Modelo("rua_torre", 256, 128)
    ama = AMARELO

    def corpo(p, n, f):
        if abs(n[0]) > .5 and 3 < p[1] < 8 and 4 < p[2] < 14:
            return tom(PRETO if int(p[1] * 2) % 2 else ama * .8, p)
        if n[2] > .5 and p[1] < 5:
            return tom(PRETO if int((p[0] + p[1] + 60) / 4) % 2 else ama, p)
        return tom(ama if p[1] > 1.2 else PRETO, p)
    m.peca("base", (-15, 0, -14), (30, 11, 32), pintura=corpo)
    m.peca("peso", (-14, 1, 18), (28, 9, 5), pintura=corpo)
    m.peca("motor", (0, 11, 2), (14, 4, 15), pintura=corpo)
    m.peca("escape", (9, 15, 11), (2.5, 7, 2.5), pintura=liso(PRETO))

    def cabine(p, n, f):
        x, y, z = p[0] + 8, p[1] - 11, p[2] + 4
        meia = 6.5 if abs(n[2]) > .5 else 9
        q = x if abs(n[2]) > .5 else z
        if abs(n[1]) < .5 and 3 < y < 17 and abs(q) < meia - 1.2:
            return reflexo(p, True)
        return tom(ama if n[1] < .5 else ama * 1.02, p)
    m.peca("cabine", (-14.5, 11, -13), (13, 19, 18), pintura=cabine)
    m.peca("teto", (-15, 30, -14), (14, 1.5, 20), pintura=liso(PRETO * 1.3))
    m.peca("banco", (-12, 11.5, -2), (8, 9, 4), pintura=liso(BANCO))
    m.peca("giro", (-9.5, 31.5, -2), (3, 3, 3), pintura=lambda p, n, f: ((255, 170, 50, 255), None, (255, 150, 40, 255)))
    return m


def seta_mecanica(nome, comp, larg, alt, cor):
    """Peça de braço: articulação na origem, segue para -z."""
    m = Modelo(nome, 256, 64)
    m.peca("viga", (-larg / 2, -alt / 2, -comp), (larg, alt, comp + 2), pintura=lambda p, n, f: tom(PRETO if abs(n[0]) > .5 and abs(p[1]) < .6 and -comp + 5 < p[2] < -6 else cor, p))
    m.peca("pistao", (-1, alt / 2, -comp * .7), (2, 2, comp * .55), pintura=lambda p, n, f: tom(CROMO if p[2] < -comp * .4 else PRETO, p))
    cilindro(m, "pino", (0, 0, 0), alt * .62, larg + 2, liso(PRETO * 1.3))
    cilindro(m, "ponta", (0, 0, -comp), alt * .5, larg + 1.6, liso(PRETO * 1.3))
    return m


def cacamba():
    m = Modelo("rua_cacamba", 128, 64)
    aco = np.array((92, 96, 100.))
    m.peca("costas", (-7, -11, -1.5), (14, 12, 2), pintura=liso(aco))
    m.peca("fundo", (-7, -12, .5), (14, 2, 11), pintura=liso(aco * .85))
    for s in (-1, 1):
        m.peca(f"lado{s}", (s * 6.5 - .5, -11, .4), (1, 8, 10), pintura=liso(aco * .95), slot="lado")
    for i in range(4):
        m.peca(f"d{i}", (-6 + i * 3.6, -11.8, 11), (1.4, 1.2, 3), pintura=liso(CROMO), slot="dente")
    m.peca("terra", (-6, -10, .6), (12, 5, 9), pintura=liso(TERRA, 10))
    return m


# ------------------------------------------------------------------ Outras máquinas e peças da obra
def rolo():
    m = Modelo("rua_rolo", 256, 128)
    cilindro(m, "tambor", (0, 9, -17), 9, 26, lambda p, n, f: tom(CROMO * (.72 if abs(n[0]) > .5 else .9), p, 4))
    for s in (-1, 1):
        cilindro(m, f"pneu{s}", (s * 10, 8, 15), 8, 6, liso(BORRACHA * 1.2, 4))
        m.peca(f"garfo{s}", (s * 14 - .8, 8, -20), (1.6, 7, 18), pintura=liso(AMARELO), slot="garfo")
    m.peca("travessa", (-14, 14, -10), (28, 3, 4), pintura=liso(AMARELO))
    m.peca("chassi", (-6, 9, -9), (12, 5, 30), pintura=liso(PRETO * 1.2))
    m.peca("motor", (-10, 14, 8), (20, 10, 14), pintura=lambda p, n, f: tom(PRETO if n[2] > .5 and int(p[1]) % 2 else AMARELO, p))
    m.peca("piso", (-10, 13, -6), (20, 1.5, 14), pintura=liso(PRETO * 1.4))
    m.peca("assento", (-4, 14.5, 2), (8, 4, 6), pintura=liso(BANCO * .7))
    m.peca("volante", (-3, 20, -4.5), (6, 1, 1), pintura=liso(PRETO))
    m.peca("coluna", (-.7, 14, -5), (1.4, 7, 1.4), pintura=liso(PRETO))
    for x in (-9, 9):
        for z in (-5, 20):
            m.peca(f"col{x}{z}", (x - .6, 14, z - .6), (1.2, 23, 1.2), pintura=liso(PRETO), slot="colu")
    m.peca("toldo", (-11, 37, -8), (22, 1.5, 31), pintura=liso(AMARELO))
    m.peca("giro", (-1.5, 38.5, 6), (3, 3, 3), pintura=ACESO((255, 160, 45)))
    return m


def passarela():
    """Três blocos de corredor protegido: x = -16 é o lado da obra."""
    m = Modelo("rua_passarela", 256, 256)
    for i, z in enumerate((-23, 21)):
        m.peca(f"poste{i}", (-16, 0, z), (2, 43, 2), pintura=zebra(AMARELO, PRETO, 6), slot="poste")
        m.peca(f"viga{i}", (-16, 41, z), (32, 2, 2), pintura=liso(MADEIRA * .8), slot="viga")
    listras = lambda p, n, f: tom(LARANJA if int((p[2] + p[1] + 64) / 6) % 2 else BRANCO, p) if abs(n[0]) > .5 else tom(BRANCO, p)
    for i, y in enumerate((6, 17)):
        m.peca(f"tabua{i}", (-15.8, y, -24), (1.6, 5, 48), pintura=listras, slot="tabua")

    def tela(p, n, f):
        if abs(n[0]) < .5 or int(p[1] * 2) % 6 > 0 and int(p[2] * 2 + 200) % 6 > 0:
            return NADA
        return tom(LARANJA * 1.05, p)
    m.peca("tela", (-15.2, 22, -21), (.5, 19, 42), pintura=tela)
    m.peca("teto", (-16.5, 43, -24), (33, 1.5, 48), pintura=lambda p, n, f: tom(MADEIRA * (.82 if int(p[2] + 64) % 8 == 0 else 1), p, 5))
    m.peca("testeira", (-17, 40.5, -24), (1, 4, 48), pintura=lambda p, n, f: tom(AMARELO if int((p[2] + p[1] + 64) / 5) % 2 else PRETO, p))
    m.peca("fio", (-13, 41.6, -22), (.5, .5, 44), pintura=liso(PRETO))
    for i, z in enumerate((-14, 0, 14)):
        m.peca(f"lamp{i}", (-13.8, 39.4, z - 1), (2, 2.2, 2), pintura=ACESO((255, 214, 130)), slot="lamp")
    return m


def monte():
    m = Modelo("rua_monte", 256, 128)
    for i, (x, z, w, h, d, g) in enumerate(((0, 0, 34, 7, 28, 0), (1, -1, 26, 6, 20, .4), (-1, 1, 17, 6, 13, .9), (0, 0, 9, 4, 8, .3))):
        y = (0, 6, 11, 16)[i]
        m.peca(f"m{i}", (-w / 2, 0, -d / 2), (w, h, d), (x, y, z), (0, g, 0), pintura=liso(TERRA * (1 + .05 * i), 11))
    for i, (x, z, w) in enumerate(((17, 9, 6), (-18, -8, 5), (12, -15, 5), (-12, 15, 4))):
        m.peca(f"p{i}", (x - w / 2, 0, z - w / 2), (w, w * .6, w), pintura=liso((112, 112, 114), 10))
    m.peca("pa", (-1, 0, -.6), (1.6, 26, 1.2), (6, 12, 2), (.35, 0, -.3), pintura=lambda p, n, f: tom(MADEIRA, p))
    return m


def canos():
    m = Modelo("rua_canos", 256, 64)
    for i, (x, y) in enumerate(((-9, 3.2), (-2.6, 3.2), (3.8, 3.2), (-5.8, 8.6), (.6, 8.6))):
        cilindro(m, "cano" if i == 0 else f"cano{i}_", (x, y, 0), 3, 44, lambda p, n, f, x=x, y=y: tom(PRETO if abs(n[2]) > .5 and np.hypot(p[0] - x, p[1] - y) < 2.1 else AZUL * 1.2, p), "z")
    for z in (-14, 14):
        m.peca(f"calco{z}", (-14, 0, z - 1.5), (22, 1, 3), pintura=liso(MADEIRA), slot="calco")
    return m


def marca():
    """Alvo no chão: onde a peça precisa ir."""
    m = Modelo("rua_marca", 128, 64)

    def anel(p, n, f):
        d = np.hypot(p[0], p[2])
        if n[1] < .5 or not (6.2 < d < 8.6 or d < 1.8):
            return NADA
        return (255, 214, 90, 255), None, (255, 200, 70, 255)
    m.peca("anel", (-9, .3, -9), (18, .2, 18), pintura=anel)
    for i in range(4):
        m.peca(f"seta{i}", (-1.2 - i * .9, 14 + i * 1.5, -.5), (2.4 + i * 1.8, 1.5, 1), pintura=ACESO((255, 208, 80)), slot=f"seta{i}")
    return m


def disco(nome, texto, cor):
    """Placa redonda na haste, para quem controla o trânsito."""
    m = Modelo("rua_" + nome, 128, 64)

    def face(p, n, f):
        x, y = p[0] * (-1 if n[2] < 0 else 1), p[1] - 33
        d = np.hypot(x, y)
        if abs(n[2]) < .5 or d > 8.5:
            return NADA
        if d > 7.6:
            return tom(BRANCO, p, 1)
        k = 1.25
        larg = len(texto) * 4 - 1
        return tom(BRANCO if escrita(texto, x * k + larg / 2, 2.5 - y * k) else cor, p, 1)
    m.peca("disco", (-8.5, 24.5, -.5), (17, 17, 1), pintura=face)
    m.peca("haste", (-.6, 0, -.6), (1.2, 25, 1.2), pintura=liso(CROMO * .9))
    return m


def farol():
    """Balizador com luz que pisca à noite."""
    m = Modelo("rua_balizador", 64, 64)
    m.peca("base", (-4, 0, -4), (8, 2, 8), pintura=liso(PRETO * 1.2))
    m.peca("haste", (-1.5, 2, -1.5), (3, 14, 3), pintura=lambda p, n, f: tom(LARANJA if int(p[1] / 4) % 2 else BRANCO, p))
    m.peca("luz", (-2, 16, -2), (4, 5, 4), pintura=ACESO((255, 166, 48)))
    m.peca("tampa", (-1.5, 21, -1.5), (3, 1, 3), pintura=liso(PRETO))
    return m


def carga():
    """Mesa de apoio da equipe: garrafas de água e caixa de ferramentas."""
    m = Modelo("rua_apoio", 128, 64)
    m.peca("tampo", (-14, 11, -7), (28, 1.5, 14), pintura=liso(MADEIRA))
    for x in (-12, 12):
        for z in (-5, 5):
            m.peca(f"pe{x}{z}", (x - .8, 0, z - .8), (1.6, 11, 1.6), pintura=liso(MADEIRA * .8), slot="pe")
    m.peca("termica", (-12, 12.5, -4), (11, 8, 8), pintura=lambda p, n, f: tom(BRANCO if p[1] > 18 else AZUL, p))
    m.peca("caixa", (2, 12.5, -3), (10, 5, 6), pintura=lambda p, n, f: tom(CROMO if abs(p[1] - 15.6) < .4 else (190, 52, 44), p))
    m.peca("alca", (5, 17.5, -.5), (4, 1.5, 1), pintura=liso(PRETO))
    return m


# ------------------------------------------------------------------ Falta de luz
def vela():
    m = Modelo("rua_vela", 64, 32)
    m.peca("pires", (-2.5, 0, -2.5), (5, .6, 5), pintura=liso(BRANCO))
    m.peca("cera", (-1, .6, -1), (2, 5, 2), pintura=liso((250, 240, 214)))
    m.peca("pavio", (-.25, 5.6, -.25), (.5, .8, .5), pintura=liso(PRETO))
    m.peca("chama", (-.6, 6.2, -.6), (1.2, 2.4, 1.2), pintura=lambda p, n, f: ((255, 226, 140, 255), None, (255, 236 - (p[1] - 6) * 28, 140 - (p[1] - 6) * 40, 255)))
    return m


def lampiao():
    m = Modelo("rua_lampiao", 64, 64)
    m.peca("base", (-3, 0, -3), (6, 3, 6), pintura=liso((60, 104, 92)))
    m.peca("luz", (-1.6, 3, -1.6), (3.2, 5, 3.2), pintura=ACESO((255, 236, 176)))
    m.peca("vidro", (-2.6, 3, -2.6), (5.2, 6, 5.2), pintura=lambda p, n, f: (None, (255, 244, 205, 90), None) if abs(n[1]) < .5 else NADA)
    m.peca("tampa", (-3, 9, -3), (6, 1.5, 6), pintura=liso((60, 104, 92)))
    for s in (-1, 1):
        m.peca(f"alca{s}", (s * 3 - .3, 9, -.3), (.6, 5, .6), pintura=liso(CROMO), slot="alca")
    m.peca("punho", (-3, 13.6, -.4), (6, .8, .8), pintura=liso(PRETO))
    return m


def gerador():
    m = Modelo("rua_gerador", 256, 64)

    def corpo(p, n, f):
        if n[2] < -.5 and 5 < p[1] < 13 and -10 < p[0] < 2:
            return tom(PRETO if int(p[1]) % 2 else (70, 118, 98), p)
        if n[2] < -.5 and 6 < p[1] < 12 and 5 < p[0] < 11:
            return tom(PRETO * 1.3, p)
        return tom((78, 130, 108), p)
    m.peca("corpo", (-15, 3, -8), (30, 13, 16), pintura=corpo)
    m.peca("tanque", (-10, 16, -5), (16, 4, 10), pintura=liso(PRETO * 1.4))
    m.peca("escape", (9, 16, 2), (3, 8, 3), pintura=liso(CROMO * .7))
    m.peca("led", (6, 10, -8.4), (1.4, 1.4, .8), pintura=ACESO((120, 255, 130)))
    for x in (-13, 11):
        m.peca(f"pe{x}", (x, 0, -7), (2, 3, 14), pintura=liso(PRETO), slot="pe")
    return m


def transformador():
    """Armário de energia da calçada; a frente (-z) tem a porta."""
    m = Modelo("rua_transformador", 128, 128)
    raio = ("0011100", "0011000", "0110000", "1111110", "0001100", "0011000", "0010000", "0100000")

    def corpo(p, n, f):
        if n[2] < -.5:
            if abs(p[0]) < .3 or min(abs(abs(p[0]) - 10.5), abs(p[1] - 4), abs(p[1] - 27)) < .3:
                return tom((92, 104, 104), p)
            c, r = int(np.floor((9 - p[0]) * 1.2)), int(np.floor((24 - p[1]) * 1.2))
            if 0 <= c < 9 and -1 <= r < 10:
                dentro = 0 <= r < 8 and 1 <= c < 8 and raio[r][c - 1] == "1"
                return tom(PRETO if dentro else AMARELO, p, 1)
        if abs(n[0]) > .5 and 19 < p[1] < 26 and int(p[1] * 2) % 3 == 0:
            return tom(PRETO, p)
        return tom((158, 170, 168), p)
    m.peca("corpo", (-12, 2, -6), (24, 27, 12), pintura=corpo)
    m.peca("base", (-13, 0, -7), (26, 2, 14), pintura=liso((128, 126, 122), 6))
    m.peca("teto", (-13, 29, -7), (26, 2, 14), pintura=liso((120, 132, 132)))
    return m


def cesto():
    """Braço do caminhão com o cesto do eletricista na altura da luminária; origem no chão, embaixo do cesto."""
    m = Modelo("rua_cesto", 256, 128)
    tubo(m, "braco1", (0, 26, 40), (0, 58, 22), 4, liso(LARANJA))
    tubo(m, "braco2", (0, 58, 22), (0, 56, 5), 3.5, liso(BRANCO))
    cilindro(m, "junta", (0, 58, 22), 3, 6, liso(PRETO * 1.3))
    m.peca("coluna", (-4, 18, 37), (8, 9, 8), pintura=liso(PRETO * 1.3))
    for s in (-1, 1):
        m.peca(f"lx{s}", (s * 7 - .5, 44, -7), (1, 13, 14), pintura=liso(BRANCO), slot="lx")
        m.peca(f"lz{s}", (-7, 44, s * 6.5 - .5), (14, 13, 1), pintura=liso(BRANCO), slot="lz")
    m.peca("fundo", (-7, 43, -7), (14, 1, 14), pintura=liso(PRETO * 1.4))
    return m


def elevador(aberto):
    """Porta de elevador encostada na parede; a frente é -z. Aberta, mostra a cabine."""
    m = Modelo("rua_elevador_aberto" if aberto else "rua_elevador", 256, 128)
    aco = CROMO * .86

    def face(p, n, f):
        if n[2] > -.5:
            return tom(aco * .7, p)
        x, y = abs(p[0]), p[1]
        if not aberto:
            return tom(PRETO * 1.2 if x < .35 or x > 11.4 else aco * (1.04 if int(p[0] + 40) % 3 else .97), p, 3)
        if x > 10.4:
            return tom(aco * .8, p)
        if y < 1.5:
            return tom((96, 88, 80), p)
        if 13 < y < 14.6:
            return tom(CROMO, p)
        return tom((198, 178, 146) if y > 14 else (150, 122, 92), p, 5)
    m.peca("folhas", (-12, 0, -1), (24, 36, 1), pintura=face)
    for s in (-1, 1):
        m.peca(f"batente{s}", (s * 13.5 - 1.5, 0, -2), (3, 40, 2), pintura=liso(aco * .72), slot="batente")
    m.peca("verga", (-12, 36, -2), (24, 4, 2), pintura=liso(aco * .72))
    m.peca("visor", (-3, 36.8, -2.4), (6, 2.4, .5), pintura=ACESO((150, 235, 160)) if aberto else liso(PRETO))
    m.peca("botao", (12.6, 19, -2.6), (1.8, 4, .7), pintura=liso(PRETO * 1.5))
    m.peca("emergencia", (12.9, 20.4, -3), (1.2, 1.2, .5), pintura=ACESO((255, 120, 90)))
    return m


def caminhao_luz():
    """O caminhão do mod com o letreiro da equipe da luz no lugar do de mudanças."""
    import veiculos_3d as v3
    v3.escrita = lambda texto, u, v: escrita("ENERGIA" if texto == "MUDANÇAS" else texto, u - 2, v)
    m = v3.caminhao()
    m.nome = "caminhao_luz"
    return m


def caixa_termica():
    m = Modelo("rua_termica", 64, 64)
    m.peca("corpo", (-6, 0, -4), (12, 7, 8), pintura=lambda p, n, f: tom(BRANCO if n[2] < -.5 and abs(p[0]) < 2.6 and 2 < p[1] < 5 else AZUL * 1.05, p))
    m.peca("tampa", (-6.5, 7, -4.5), (13, 2.5, 9), pintura=liso(BRANCO))
    m.peca("alca", (-4, 9.5, -.5), (8, 1, 1), pintura=liso(AZUL * .7))
    return m


MODELOS = [esteira, torre, lambda: seta_mecanica("rua_lanca", 44, 6, 7, AMARELO), lambda: seta_mecanica("rua_braco", 34, 5, 5.5, AMARELO), cacamba, rolo, passarela, monte, canos, marca,
           lambda: disco("pare", "PARE", np.array((198, 44, 38.))), lambda: disco("siga", "SIGA", np.array((40, 140, 76.))), farol, carga, vela, lampiao, gerador, transformador, cesto, caixa_termica, caminhao_luz, lambda: elevador(False), lambda: elevador(True)]
c3.PIXEL.update({"G": "111100101101111"})


# ------------------------------------------------------------------ Uniformes
def uniforme(eletricista):
    import pessoas as g
    capa, colete = (("3F78B8", "2E4C74") if eletricista else ("F2C232", "EE7A28"))

    def fn(im):
        g.pinta(im, "chapeu", lambda f, x, y, w, h: g.paleta(capa, 236 - 12 * y) if f == "topo" or f != "base" and y < 2 else g.paleta(capa, 190) if f == "frente" and y == 2 else None)
        g.px(im, [(43, 9), (44, 9)], (250, 250, 246))

        def frente(f, x, y, w, h):
            if f in ("topo", "base") or y > 9:
                return None
            if f == "frente" and x in (3, 4) and y < 3:
                return None
            if y in (4, 7) or f in ("frente", "costas") and x in (1, 6) and y < 4:
                return (246, 240, 150) if (x + y) % 2 else (252, 250, 214)
            return g.paleta(colete, 236 - (x * 7 + y * 5) % 3 * 6)
        g.pinta(im, "casaco", frente)
        for c in ("bd2", "be2"):  # luvas
            g.pinta(im, c, lambda f, x, y, w, h: g.paleta("D8B878" if not eletricista else "D06A34", 220) if y >= 10 or f == "base" else None)
        for c in ("pd", "pe"):
            g.pinta(im, c, lambda f, x, y, w, h: g.paleta("4A3426", 214) if f == "base" or y >= 9 and f != "topo" else None)
    return fn


def fardas():
    import pessoas as g
    for papel, a, b in (("operario", "C9CCD0", "46566E"), ("eletricista", "D9DCE0", "33405A")):
        for sexo in "mf":
            for n in range(2):
                yield f"cidadaos/{papel}_{sexo}_{n}", g.compor(pele=g.PELE[("negra", "parda", "morena", "clara")[(n * 2 + (sexo == "f") + (papel == "eletricista")) % 4]], sexo=sexo, rosto=(1, 0)[n] if sexo == "m" else (4, 5)[n],
                                                               cabelo=(2, 5)[n], cor_cabelo=g.CAB[("preto", "castanho")[n]], barba=1 if sexo == "m" and n else None, roupa="camisa_0", a=a, b=b, fim=uniforme(papel == "eletricista"))


# ------------------------------------------------------------------ Java
def java(modelos):
    corpo, num = [], c3.num
    for m in modelos:
        for c, camada in enumerate(CAMADAS):
            l = []
            for p in m.pecas:
                if m.tem[p.slot][c]:
                    n = ", ".join(num(v) for v in (*p.a, *p.tam, *p.pos, *p.rot))
                    l.append(f'\t\tCarroModel.p(r, "{p.nome}", {p.uv[0]}, {p.uv[1]}, {"true" if p.espelho else "false"}, {n});')
            corpo.append(f"\n\tprivate static LayerDefinition {m.nome}_{camada}() {{\n\t\tMeshDefinition m = new MeshDefinition();\n\t\tPartDefinition r = m.getRoot();\n" + "".join(x + "\n" for x in l)
                         + f"\t\treturn LayerDefinition.create(m, {m.larg}, {m.alt});\n\t}}")
    casos = "\n".join(f'\t\tm.put("{m.nome}", List.of(' + ", ".join(f"ImprevistosPecas::{m.nome}_{c}" for c in CAMADAS) + "));" for m in modelos)
    txt = f'''package net.mcreator.modespiritismominecraft.espiritismo.imprevistos.client;

import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import net.mcreator.modespiritismominecraft.espiritismo.transito.client.CarroModel;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Peças das obras de rua e da falta de luz. ARQUIVO GERADO por {{@code arte_fonte/imprevistos_3d.py}}. */
final class ImprevistosPecas {{
	private ImprevistosPecas() {{
	}}

	/** Modelo → as quatro camadas (pintura, casco, vidro, luz). */
	static Map<String, List<Supplier<LayerDefinition>>> todas() {{
		Map<String, List<Supplier<LayerDefinition>>> m = new LinkedHashMap<>();
{casos}
		return m;
	}}
''' + "\n".join(corpo) + "\n}\n"
    os.makedirs(os.path.dirname(JAVA), exist_ok=True)
    with open(JAVA, "w", encoding="utf-8", newline="\n") as f:
        f.write(txt)


# ------------------------------------------------------------------ Prévia
def previa(ms, saida, extra=()):
    W, H = 330, 240
    v = []
    for m in ms:
        t = max(max(abs(np.array(p.a) + p.pos)) + max(p.tam) * .5 for p in m.pecas)
        alto = max(p.a[1] + p.pos[1] + p.tam[1] for p in m.pecas)
        k = max(14, min(t, 60)) / 14
        for olho in ((-22, 20, -30), (28, 18, 20)):
            v.append((m, tuple(q * k for q in olho), (0, alto * .45, 0)))
    folha = Image.new("RGB", (W * 4, (H + 20) * ceil(len(v) / 4)), (96, 108, 118))
    d, fonte = ImageDraw.Draw(folha), ImageFont.truetype("arial.ttf", 13)
    for i, (m, olho, alvo) in enumerate(v):
        x, y = i % 4 * W, i // 4 * (H + 20)
        folha.paste(c3.desenhar(m, 0xFFFFFF, W - 4, H, olho, alvo, 55), (x, y + 20))
        d.text((x + 6, y + 3), m.nome, fill=(20, 20, 24), font=fonte)
    folha.save(saida)


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    ms = [f() for f in MODELOS]
    if len(sys.argv) > 1 and sys.argv[1] != "gente":
        ms = [m for m in ms if len(sys.argv) < 3 or m.nome in sys.argv[2:]]
        for m in ms:
            preparar(m)
        previa(ms, sys.argv[1])
        sys.exit()
    if len(sys.argv) > 1:
        import pessoas as g
        g.previa(sys.argv[2], list(fardas()))
        sys.exit()
    for m in ms:
        preparar(m)
        for nome, c in zip(CAMADAS, m.camadas):
            gravar_png(f"{m.nome}_{nome}", c)
        m.camadas = None
    java(ms)
    import pessoas as g
    for n, im in fardas():
        im.save(os.path.join(g.TEX, n + ".png"))
    import imprevistos_blocos
    imprevistos_blocos.gravar()
