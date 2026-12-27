"""Peças das situações das dez leis morais e a caixinha de música das lembranças antigas.
Gera texturas (block/leis), modelos e definições em assets/espiritismo_leis, e as traduções.

Uso (na pasta do workspace):  python -X utf8 arte_fonte/leis_3d.py [previa.png]
"""
import json
import os
import random
import sys

from PIL import Image

import modelos_3d as base
from modelos_3d import A, NS, M, mult, salvar

NL = "espiritismo_leis"
L = os.path.join(A, "..", NL)
TX = os.path.join(A, "textures", "block", "leis")
os.makedirs(TX, exist_ok=True)
PC = {}


def mostra(gui=.625, sobe=0, giro=225):
    k = gui / .625
    return {"gui": {"rotation": [30, giro, 0], "translation": [0, sobe, 0], "scale": [round(gui, 3)] * 3}, "ground": {"translation": [0, 3, 0], "scale": [round(.25 * k, 3)] * 3},
            "fixed": {"rotation": [0, 180, 0], "scale": [round(.5 * k, 3)] * 3}, "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [round(.375 * k, 3)] * 3},
            "firstperson_righthand": {"rotation": [0, 135, 0], "scale": [round(.4 * k, 3)] * 3}, "firstperson_lefthand": {"rotation": [0, 225, 0], "scale": [round(.4 * k, 3)] * 3}}


def tinta(nome, cor, var=5, desenho=None):
    r = random.Random("leis" + nome)
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            d = r.randint(-var, var)
            c = tuple(max(0, min(255, v + d)) for v in cor)
            c = desenho(x, y, c) if desenho else c
            im.putpixel((x, y), (*c[:3], 255))
    im.save(os.path.join(TX, nome + ".png"))


tabua = lambda x, y, c: mult(c, .74 if y % 5 == 4 else .92 if (x * 3 + y) % 7 == 0 else 1)
casca = lambda x, y, c: mult(c, .68 if x % 5 == 0 else .88 if (x + y * 2) % 7 < 2 else 1)
aneis = lambda x, y, c: mult(c, .78 if int(((x - 7.5) ** 2 + (y - 7.5) ** 2) ** .5) % 2 else 1)
vime = lambda x, y, c: mult(c, 1.12 if (x // 2 + y // 2) % 2 else .78)
favo = lambda x, y, c: mult(c, .62 if (x + (y // 3 % 2) * 2) % 4 == 0 or y % 3 == 0 else 1.08)
letras = lambda x, y, c: (92, 84, 92) if y % 3 == 1 and 1 < x < 14 and (x * 7 + y * 5) % 6 else c
for n, c, v, d in [
    ("madeira", (172, 122, 74), 5, tabua), ("madeira_escura", (98, 64, 40), 5, tabua), ("casca", (112, 80, 54), 7, casca), ("aneis", (206, 166, 112), 4, aneis), ("oco", (44, 30, 22), 3, None),
    ("favo", (232, 172, 62), 6, favo), ("abelha", (244, 190, 50), 3, lambda x, y, c: (46, 36, 30) if x % 4 < 2 else c), ("asa", (226, 238, 246), 3, None), ("musgo", (92, 136, 68), 10, None),
    ("folha", (86, 146, 72), 12, None), ("folha_seca", (196, 122, 52), 16, None), ("folha_dourada", (226, 172, 66), 14, None), ("vime", (196, 148, 84), 5, vime), ("pao", (208, 142, 70), 8, None), ("pao_claro", (238, 202, 140), 5, None),
    ("pano", (244, 238, 226), 3, None), ("xadrez", (240, 234, 224), 3, lambda x, y, c: (92, 132, 176) if x % 4 < 2 and y % 4 < 2 else (164, 190, 214) if x % 4 < 2 or y % 4 < 2 else c),
    ("louca", (246, 244, 238), 2, None), ("cafe", (74, 44, 28), 4, None), ("vela", (250, 242, 218), 3, None), ("chama", (255, 196, 84), 10, None), ("vidro", (196, 224, 236), 4, None), ("rosa", (232, 128, 156), 8, None), ("lilas", (164, 134, 206), 8, None),
    ("metal", (178, 184, 190), 4, None), ("metal_escuro", (72, 78, 88), 4, None), ("latao", (218, 178, 88), 7, None), ("verde", (66, 134, 92), 5, None), ("laranja", (232, 128, 52), 4, None), ("borracha", (44, 44, 48), 3, None),
    ("palha", (214, 176, 96), 9, lambda x, y, c: mult(c, .8 if x % 3 == 0 else 1)), ("papel", (248, 242, 226), 2, None), ("papel_escrito", (248, 242, 226), 2, letras), ("capa_azul", (62, 104, 164), 4, None), ("vermelho", (196, 62, 58), 5, None), ("pena", (108, 176, 220), 6, None),
    ("veludo", (126, 44, 66), 5, None), ("mogno", (122, 62, 42), 5, tabua), ("chapa", (196, 206, 216), 3, lambda x, y, c: mult(c, .8 if (x * 5 + y * 3) % 7 == 0 else 1)),
]:
    tinta(n, c, v, d)
# Cartão com número de atendimento, sem marca nenhuma
im = Image.new("RGBA", (16, 16), (250, 248, 240, 255))
for x in range(16):
    for y in range(4):
        im.putpixel((x, y), (66, 134, 92, 255))
for y, linha in enumerate(("..##..###.", ".#.#....#.", "...#...#..", "...#..#...", "...#..###.")):
    for x, q in enumerate(linha):
        if q == "#":
            im.putpixel((x + 3, y + 7), (52, 60, 72, 255))
im.save(os.path.join(TX, "senha.png"))


def P(nome, d=None, **k):
    m = M("lei_" + nome, display=d or mostra(giro=35), **k)
    del base.MODELOS["lei_" + nome]
    cx0 = m.cx

    def cx(a, b, tex, rot=None, luz=0, faces=None, so=None):
        f = lambda t: "block/leis/" + t if isinstance(t, str) else ("block/leis/" + t[0], t[1])
        cx0(a, b, f(tex), rot, luz, {q: f(t) for q, t in (faces or {}).items()}, so)
    m.cx = cx
    PC[nome] = m
    return m


def rot(eixo, ang, o=(8, 8, 8)):
    return {"axis": eixo, "angle": ang, "origin": list(o)}


def flor(m, x, y, z, cor, alto=3):
    m.cx((x - .2, y, z - .2), (x + .2, y + alto, z + .2), "folha")
    m.cx((x - .9, y + alto, z - .5), (x + .9, y + alto + .9, z + .5), cor)
    m.cx((x - .5, y + alto + .05, z - .9), (x + .5, y + alto + .85, z + .9), cor)
    m.cx((x - .35, y + alto + .8, z - .35), (x + .35, y + alto + 1.1, z + .35), "chama")


def abelha(m, x, y, z):
    m.cx((x - .7, y, z - .45), (x + .7, y + .8, z + .45), "abelha")
    m.cx((x - .3, y + .8, z - 1), (x + .3, y + .95, z + 1), "asa")


# ------------------------------------------------------------------ Adoração: mesinha com vela, flores e um porta-retrato
m = P("cantinho")
for x, z in ((2.5, 4), (12.5, 4), (2.5, 11), (12.5, 11)):
    m.cx((x, 0, z), (x + 1, 8, z + 1), "madeira_escura")
m.cx((2, 8, 3.5), (14, 9, 12.5), "madeira")
m.cx((4, 9, 3.3), (12, 9.15, 12.7), "pano"); m.cx((4, 6.6, 12.6), (12, 9.15, 12.75), "pano")
m.cx((7, 9.15, 7), (9, 9.5, 9), "latao"); m.cx((7.4, 9.5, 7.4), (8.6, 12.4, 8.6), "vela"); m.cx((7.75, 12.4, 7.75), (8.25, 13.5, 8.25), "chama", luz=15)
m.cx((3.6, 9.1, 7), (5.4, 11.4, 8.8), "vidro")
for k, (x, z, c, h) in enumerate(((4, 7.5, "rosa", 3), (5, 8.2, "lilas", 2.4), (4.5, 7.2, "rosa", 4))):
    flor(m, x, 11, z, c, h - 1)
m.cx((10, 9.1, 7.2), (13, 12.8, 7.7), "latao", rot("x", -22.5, (11, 9.1, 7.5))); m.cx((10.4, 9.6, 7.65), (12.6, 12.4, 7.8), "papel", rot("x", -22.5, (11, 9.1, 7.5)))

# ------------------------------------------------------------------ Trabalho: carrinho de varrição com vassoura e montes de folhas
m = P("carrinho")
m.cx((3, 3, 4), (13, 13, 13), "verde"); m.cx((2.6, 12.6, 3.6), (13.4, 13.6, 13.4), "metal_escuro"); m.cx((3.6, 13, 4.6), (12.4, 13.7, 12.4), "oco")
m.cx((3, 7.4, 13), (13, 8.6, 13.1), "laranja"); m.cx((2.9, 7.4, 3.9), (13.1, 8.6, 4), "laranja")
for x in (1.6, 13):
    m.cx((x, 0, 9), (x + 1.4, 5, 14), "borracha"); m.cx((x - .1, 1.6, 10.6), (x + 1.5, 3.4, 12.4), "metal")
m.cx((4, 0, 4.6), (5, 3, 5.6), "metal"); m.cx((11, 0, 4.6), (12, 3, 5.6), "metal")
m.cx((3.4, 12, 1), (4.2, 12.8, 4), "metal"); m.cx((11.8, 12, 1), (12.6, 12.8, 4), "metal"); m.cx((3.4, 12, .4), (12.6, 12.8, 1.2), "borracha")
m.cx((14, 1, 6.4), (14.7, 21, 7.1), "madeira"); m.cx((13, 19, 5.8), (15.7, 20.4, 7.7), "madeira_escura"); m.cx((12.7, 20.4, 5.6), (16, 24.4, 7.9), "palha")
for x, y, z, c in ((5, 13.6, 6, "folha_seca"), (8, 13.6, 9, "folha_dourada"), (9.6, 13.6, 6, "folha_seca"), (6, 13.6, 10, "folha")):
    m.cx((x, y, z), (x + 2, y + .8, z + 1.6), c, rot("y", 22.5, (x + 1, y, z + 1)))
m = P("folhas")
r = random.Random(5)
for k in range(26):
    a = r.uniform(1, 6)
    x, z = 8 + r.uniform(-1, 1) * (7 - a), 8 + r.uniform(-1, 1) * (7 - a)
    y = max(0, a - 1.4) * .75
    m.cx((x - 1.5, y, z - 1), (x + 1.5, y + .5, z + 1), ("folha_seca", "folha_dourada", "folha_seca", "folha")[k % 4], rot(("y", "x", "z")[k % 3], r.choice((-45, -22.5, 22.5, 45)), (x, y + .5, z)))
m.cx((3.5, 0, 3.5), (12.5, 1.2, 12.5), "folha_seca"); m.cx((5, 1.1, 5), (11, 2.4, 11), "folha_dourada")

# ------------------------------------------------------------------ Reprodução: berço da família, com manta e móbile
m = P("berco")
for x in (1, 14):
    for z in (3, 12):
        m.cx((x, 0, z), (x + 1, 11, z + 1), "madeira")
m.cx((1, 3.4, 3), (15, 4.4, 13), "madeira"); m.cx((1.8, 4.4, 3.8), (14.2, 6, 12.2), "pano"); m.cx((6, 6, 3.9), (14.1, 6.7, 12.1), "xadrez"); m.cx((2.4, 6, 5.4), (5, 7.2, 10.6), "louca")
m.cx((1, 9.6, 3), (15, 10.6, 4), "madeira"); m.cx((1, 9.6, 12), (15, 10.6, 13), "madeira"); m.cx((1, 9.6, 4), (2, 12.6, 12), "madeira"); m.cx((14, 9.6, 4), (15, 10.6, 12), "madeira")
for k in range(5):
    m.cx((3 + k * 2.3, 4.4, 3.2), (3.6 + k * 2.3, 9.6, 3.8), "madeira"); m.cx((3 + k * 2.3, 4.4, 12.2), (3.6 + k * 2.3, 9.6, 12.8), "madeira")
m.cx((1.2, 12.6, 7.6), (1.9, 19, 8.4), "latao"); m.cx((1.2, 18.6, 7.7), (7, 19.2, 8.3), "latao")
for x, z, c in ((5, 6.4, "chama"), (7, 8, "pena"), (5, 9.6, "rosa")):
    m.cx((x - .1, 15.6, z - .1), (x + .1, 18.8, z + .1), "metal"); m.cx((x - .7, 14.4, z - .7), (x + .7, 15.8, z + .7), c)

# ------------------------------------------------------------------ Destruição, depois do reparo: toco cercado de flores e uma muda
m = P("muda")
m.cx((1, 0, 3), (7, 4, 9), "casca", faces={"up": "aneis"}); m.cx((9, 0, 8), (15, .8, 14), "casca")
m.cx((11.6, .8, 10.6), (12.4, 11, 11.4), "casca"); m.cx((9.6, 9, 8.6), (14.4, 13, 13.4), "folha"); m.cx((10.6, 13, 9.6), (13.4, 15, 12.4), "folha")
for x, z, c, h in ((2, 12, "rosa", 3), (5, 13.6, "lilas", 4), (8, 5, "rosa", 4), (12, 4, "lilas", 3), (14.6, 6, "rosa", 3.6), (3.4, 5.4, "lilas", 5.6)):
    flor(m, x, 0, z, c, h)
abelha(m, 7, 8, 12); abelha(m, 10, 7, 4)

# ------------------------------------------------------------------ Conservação: cesto de pães e o cesto vazio
for nome in ("cesta_paes", "cesta_vazia"):
    m = P(nome)
    m.cx((2, 0, 3), (14, 1, 13), "vime")
    for a, b in (((1.4, 0, 2.4), (14.6, 6, 3.4)), ((1.4, 0, 12.6), (14.6, 6, 13.6)), ((1.4, 0, 3.4), (2.4, 6, 12.6)), ((13.6, 0, 3.4), (14.6, 6, 12.6))):
        m.cx(a, b, "vime")
    m.cx((1, 5.6, 2), (15, 6.6, 3.6), "madeira"); m.cx((1, 5.6, 12.4), (15, 6.6, 14), "madeira"); m.cx((1, 5.6, 3.6), (2.6, 6.6, 12.4), "madeira"); m.cx((13.4, 5.6, 3.6), (15, 6.6, 12.4), "madeira")
    if nome == "cesta_vazia":
        m.cx((3, 1, 4), (13, 1.2, 12), "xadrez"); m.cx((6, 1.2, 7), (6.6, 1.6, 7.6), "pao"); m.cx((9, 1.2, 9.4), (9.4, 1.5, 9.8), "pao")
        continue
    m.cx((2.4, 5, 3.4), (13.6, 5.8, 12.6), "xadrez")
    for k, (x, z, y, g) in enumerate(((4.4, 6, 5.8, 22.5), (8.2, 5.2, 5.8, -22.5), (11.6, 6.6, 5.8, 45), (5, 10, 5.8, -45), (9, 10.4, 5.8, 22.5), (6.6, 8, 7.8, 0), (10, 8.2, 7.8, -22.5))):
        q = rot("y", g, (x, y, z))
        m.cx((x - 2, y, z - 1.1), (x + 2, y + 2, z + 1.1), "pao", q); m.cx((x - 2.4, y + .3, z - .8), (x + 2.4, y + 1.6, z + .8), "pao", q)
        for i in (-1.2, 0, 1.2):
            m.cx((x + i - .2, y + 1.95, z - .8), (x + i + .2, y + 2.15, z + .8), "pao_claro", q)

# ------------------------------------------------------------------ Destruição: tronco com colmeia, caixa nova, toco com muda e galho caído
m = P("colmeia")
m.cx((4, 0, 4), (12, 28, 12), "casca"); m.cx((2.8, 0, 5), (13.2, 2, 11), "casca"); m.cx((5, 0, 2.8), (11, 2, 13.2), "casca"); m.cx((4.4, 28, 4.4), (11.6, 28.2, 11.6), "aneis")
m.cx((5.6, 12, 11.9), (10.4, 21, 12.1), "oco"); m.cx((6, 13, 11.6), (10, 20.4, 13.4), "favo"); m.cx((6.6, 12.2, 11.8), (9.4, 21.2, 13), "favo"); m.cx((7.3, 14, 13.3), (8.7, 15.2, 13.5), "oco")
m.cx((12, 18, 6.6), (22, 20.6, 9.2), "casca", rot("z", 22.5, (12, 19, 8))); m.cx((-6, 22, 7), (4, 24, 9), "casca", rot("z", -22.5, (4, 23, 8)))
for x, y, z, t in ((18, 23, 8, 5), (23, 25, 7, 3.6), (-5, 26, 8, 4.6), (8, 30, 8, 2)):
    m.cx((x - t, y - t * .6, z - t), (x + t, min(32, y + t * .6), z + t), "folha")
m.cx((3.9, 6, 5), (4.0, 13, 9), "musgo")
for p in ((4.6, 17, 15), (11, 20, 15.4), (9, 11, 16)):
    abelha(m, *p)
m = P("caixa_colmeia")
for x in (2.6, 12):
    for z in (3.6, 11):
        m.cx((x, 0, z), (x + 1.4, 5, z + 1.4), "madeira_escura")
m.cx((2, 5, 3), (14, 10, 13), "madeira"); m.cx((2.2, 10, 3.2), (13.8, 14, 12.8), "pano"); m.cx((1.2, 14, 2.2), (14.8, 15.2, 13.8), "metal")
m.cx((5, 5.6, 13), (11, 6.4, 13.1), "oco"); m.cx((4.6, 5, 13), (11.4, 5.5, 14.6), "madeira_escura"); m.cx((6.4, 7.6, 13), (9.6, 8.4, 13.4), "madeira_escura")
for p in ((5, 7.6, 15), (11.4, 10.4, 15), (8, 17, 9)):
    abelha(m, *p)
flor(m, 1, 0, 14, "rosa", 4); flor(m, 14.8, 0, 13.6, "lilas", 5); flor(m, 15.2, 0, 4, "rosa", 3.4)
m = P("toco")
m.cx((4, 0, 4), (12, 6, 12), "casca", faces={"up": "aneis"}); m.cx((2.6, 0, 5.4), (13.4, 1.8, 10.6), "casca"); m.cx((5.4, 0, 2.6), (10.6, 1.8, 13.4), "casca"); m.cx((10, 6, 6), (11.6, 7.4, 9), "casca")
m.cx((13.4, 0, 12), (15.8, .5, 14), "aneis", rot("y", 22.5, (14, 0, 13))); m.cx((1, 0, 1.4), (2.6, .5, 4), "aneis", rot("y", -22.5, (2, 0, 2)))
m = P("galho_caido")
m.cx((-8, 1, 6), (22, 4, 9), "casca", rot("y", 22.5)); m.cx((6, 1.4, -4), (8.4, 3.6, 8), "casca", rot("y", -22.5)); m.cx((-8.2, .8, 5.8), (-7.6, 4.2, 9.2), "aneis", rot("y", 22.5))
for x, z, t in ((20, 3, 4), (7, -5, 3.6), (14, 9, 3)):
    m.cx((x - t, .4, z - t), (x + t, t * 1.3, z + t), "folha")
for x, z, g in ((0, 13, 22.5), (4, 14.6, -45), (11, 14, 45)):
    m.cx((x, 0, z), (x + 4, .7, z + 2.6), "vermelho", rot("y", g, (x + 2, 0, z + 1)))

# ------------------------------------------------------------------ Sociedade: mesinha com café para dois
m = P("mesa_cafe")
m.cx((7, 0, 7), (9, 10, 9), "madeira_escura"); m.cx((4, 0, 7.2), (12, 1, 8.8), "madeira_escura"); m.cx((7.2, 0, 4), (8.8, 1, 12), "madeira_escura")
m.cx((1, 10, 1), (15, 11, 15), "madeira"); m.cx((.8, 11, .8), (15.2, 11.2, 15.2), "xadrez"); m.cx((.8, 8.6, 15.05), (15.2, 11.2, 15.25), "xadrez"); m.cx((.8, 8.6, .75), (15.2, 11.2, .95), "xadrez")
for x, z in ((4, 11), (12, 5)):
    m.cx((x - 1.9, 11.2, z - 1.9), (x + 1.9, 11.5, z + 1.9), "louca"); m.cx((x - 1, 11.5, z - 1), (x + 1, 13.2, z + 1), "louca", faces={"up": "cafe"}); m.cx((x + 1, 11.9, z - .2), (x + 1.7, 12.8, z + .2), "louca")
m.cx((6.8, 11.2, 6.8), (9.2, 15, 9.2), "latao"); m.cx((7.2, 15, 7.2), (8.8, 15.5, 8.8), "madeira_escura"); m.cx((9.2, 13.6, 7.7), (10.6, 14.2, 8.3), "latao"); m.cx((5.8, 12.4, 7.7), (6.8, 14.4, 8.3), "madeira_escura")
m.cx((3, 11.2, 3), (6.4, 11.5, 6.4), "louca"); m.cx((3.6, 11.5, 3.6), (5.8, 13, 5.8), "pao")

# ------------------------------------------------------------------ Progresso: carteira com cartilha aberta e lápis
m = P("cartilha")
for x in (2.4, 12.6):
    m.cx((x, 0, 4), (x + 1, 9, 5), "metal_escuro"); m.cx((x, 0, 11), (x + 1, 9, 12), "metal_escuro")
m.cx((1.6, 9, 3), (14.4, 10, 13), "madeira")
for lado, a in ((0, -22.5), (1, 22.5)):
    x0, x1 = (3, 8) if lado == 0 else (8, 13)
    m.cx((x0, 10, 4.6), (x1, 10.25, 11.4), "capa_azul"); m.cx((x0 + .3, 10.25, 4.9), (x1 - .1 if lado == 0 else x1 - .3, 10.8, 11.1), "papel", faces={"up": "papel_escrito"})
m.cx((7.8, 10.2, 4.6), (8.2, 11, 11.4), "capa_azul"); m.cx((13.2, 10, 6), (13.7, 10.5, 11), "vermelho"); m.cx((13.2, 10, 11), (13.7, 10.5, 11.6), "pao_claro")
m.cx((3.4, 10.8, 6.6), (4.6, 10.95, 8.4), "vermelho"); m.cx((9.2, 10.8, 5.6), (11.8, 10.95, 7.4), "folha_dourada")

# ------------------------------------------------------------------ Igualdade: pedestal que dá a vez, com o cartão do número
m = P("senha")
m.cx((4.6, 0, 4.6), (11.4, 1, 11.4), "metal_escuro"); m.cx((7.2, 1, 7.2), (8.8, 12, 8.8), "metal")
m.cx((4, 12, 6), (12, 20, 10), "verde"); m.cx((4.6, 12.6, 9.95), (11.4, 19.4, 10.15), "papel", faces={"south": ("senha", [0, 0, 16, 16])}); m.cx((6, 10.6, 9.4), (10, 13, 10.6), "metal_escuro"); m.cx((6.6, 9, 10), (9.4, 11.6, 10.2), "papel", faces={"south": ("senha", [0, 0, 16, 16])})

# ------------------------------------------------------------------ Liberdade: gaiola de porta aberta e o pássaro do lado de fora
m = P("gaiola")
m.cx((3, 0, 3), (13, 1, 13), "madeira"); m.cx((3, 12, 3), (13, 12.7, 13), "madeira"); m.cx((5, 12.7, 5), (11, 13.4, 11), "madeira"); m.cx((7.4, 13.4, 7.4), (8.6, 15.6, 8.6), "latao")
for k in range(5):
    q = 3.3 + k * 2.3
    m.cx((q, 1, 3.2), (q + .4, 12, 3.6), "latao"); m.cx((3.2, 1, q), (3.6, 12, q + .4), "latao"); m.cx((12.4, 1, q), (12.8, 12, q + .4), "latao")
for q in (3.3, 12.5):
    m.cx((q, 1, 12.4), (q + .4, 12, 12.8), "latao")
q = rot("y", -45, (4.4, 6, 12.8))
for k in range(4):
    m.cx((4.4 + k * 2, 2, 12.6), (4.8 + k * 2, 10, 13), "latao", q)
m.cx((4.4, 1.7, 12.6), (10.8, 2.1, 13), "latao", q); m.cx((4.4, 9.9, 12.6), (10.8, 10.3, 13), "latao", q)
m.cx((4, 6, 7.7), (12, 6.5, 8.2), "madeira_escura")
m.cx((8.6, 15.6, 7), (11.4, 18, 9), "pena"); m.cx((10.6, 17.4, 7.2), (12.4, 19.4, 8.8), "pena"); m.cx((12.4, 18, 7.7), (13.2, 18.6, 8.3), "laranja"); m.cx((6, 15.8, 7.4), (8.6, 16.8, 8.6), "pena"); m.cx((8.8, 16.2, 6.6), (10.8, 17.4, 9.4), "capa_azul")
m.cx((11.3, 18.4, 7.1), (11.8, 18.9, 8.9), "oco"); m.cx((9.6, 15.4, 7.6), (10, 15.8, 8.4), "laranja")

# ------------------------------------------------------------------ Justiça, amor e caridade: balança com pão num prato e flor no outro
m = P("balanca")
m.cx((4.6, 0, 5.6), (11.4, 1.2, 10.4), "mogno"); m.cx((5.6, 1.2, 6.4), (10.4, 2, 9.6), "latao"); m.cx((7.5, 2, 7.5), (8.5, 14, 8.5), "latao"); m.cx((1, 13, 7.6), (15, 13.8, 8.4), "latao"); m.cx((7.2, 14, 7.2), (8.8, 15.6, 8.8), "latao")
for x in (2, 14):
    for dx, dz in ((-1.6, 0), (1.6, 0)):
        m.cx((x + dx - .12, 7, 7.9), (x + dx + .12, 13, 8.1), "metal")
    m.cx((x - 2.2, 6.4, 5.8), (x + 2.2, 7, 10.2), "latao")
m.cx((.6, 7, 7), (3.4, 8.6, 9), "pao"); flor(m, 13.4, 7, 8, "rosa", 1.6); flor(m, 14.7, 7, 8.4, "lilas", 1.1)

# ------------------------------------------------------------------ Reencontros: bancada da oficina, violão no suporte e desenho no cavalete
m = P("bancada")
for x in (.6, 13.6):
    for z in (3.4, 11):
        m.cx((x, 0, z), (x + 1.8, 10, z + 1.8), "madeira_escura")
m.cx((1, 3, 4), (15, 4, 12.4), "madeira"); m.cx((0, 10, 3), (16, 11.6, 13.2), "madeira")
m.cx((0, 11.6, 3), (16, 22, 3.8), "madeira_escura"); m.cx((.6, 12.2, 3.7), (15.4, 21.4, 4), "vime")
m.cx((2, 14, 4), (2.8, 20, 4.5), "madeira"); m.cx((1, 19, 4), (4, 20.6, 4.9), "metal_escuro")                      # martelo
m.cx((5.4, 13.6, 4), (6.4, 16.6, 4.5), "vermelho"); m.cx((5.7, 16.6, 4), (6.1, 20.6, 4.4), "metal")               # chave de fenda
m.cx((8, 14, 4), (8.8, 19, 4.4), "metal"); m.cx((7.4, 18.6, 4), (9.4, 20.4, 4.4), "metal"); m.cx((8.1, 19.4, 3.9), (8.7, 20.6, 4.5), "vime")  # chave de boca
m.cx((11, 17.4, 4), (14.6, 20.4, 4.3), "chapa"); m.cx((13.6, 15.4, 4), (14.6, 18, 4.6), "madeira")                # serrote
m.cx((1.4, 11.6, 9), (4.6, 14, 12.2), "metal_escuro"); m.cx((2, 14, 9.6), (4, 14.8, 11.6), "metal")               # torno
m.cx((7, 11.6, 6.6), (13, 12.2, 7.6), "madeira"); m.cx((7, 11.6, 10), (13, 12.2, 11), "madeira"); m.cx((7.4, 12.2, 6.4), (8.4, 12.8, 11.2), "madeira"); m.cx((11.6, 12.2, 6.4), (12.6, 12.8, 11.2), "madeira")
m.cx((5, 4, 5), (10, 8, 11), "vermelho"); m.cx((5, 8, 7.6), (10, 9, 8.4), "metal"); m.cx((11, 4, 6), (14, 5.6, 9), "latao")
m = P("violao")
m.cx((4, 0, 5), (12, .8, 6), "metal_escuro"); m.cx((4, 0, 10), (12, .8, 11), "metal_escuro"); m.cx((7.4, .4, 5), (8.6, 1.2, 11), "metal_escuro"); m.cx((7.5, 1, 6), (8.5, 15, 7), "metal_escuro")
i = rot("x", -22.5, (8, 2, 9))
m.cx((3.6, 2, 8), (12.4, 9, 10.4), "pao", i, faces={"south": "pao_claro"}); m.cx((4.6, 1.4, 8.05), (11.4, 9.6, 10.35), "pao", i, faces={"south": "pao_claro"})
m.cx((5, 9, 8.1), (11, 14, 10.3), "pao", i, faces={"south": "pao_claro"}); m.cx((5.8, 13.6, 8.15), (10.2, 14.6, 10.25), "pao", i, faces={"south": "pao_claro"})
m.cx((6.5, 8, 10.3), (9.5, 11, 10.5), "oco", i); m.cx((6, 4, 10.3), (10, 4.8, 10.8), "madeira_escura", i)
m.cx((7.3, 11, 9.8), (8.7, 25, 10.6), "madeira_escura", i); m.cx((6.8, 25, 9.6), (9.2, 28.6, 10.4), "mogno", i)
for x in (7.45, 7.8, 8.15, 8.5):
    m.cx((x - .04, 4.6, 10.7), (x + .04, 26, 10.78), "louca", i)
for y in (25.6, 27.2):
    m.cx((6.2, y, 9.8), (6.8, y + .7, 10.2), "latao", i); m.cx((9.2, y, 9.8), (9.8, y + .7, 10.2), "latao", i)
m.cx((13, 0, 11), (15, 3, 13), "latao"); m.cx((13.4, 3, 11.4), (14.6, 5.4, 12.6), "chama", luz=15); m.cx((12.9, 5.4, 10.9), (15.1, 6, 13.1), "latao")
desenho = Image.new("RGBA", (16, 16), (250, 246, 234, 255))
for linha, y in (("................", 0), ("..aa.......s.s..", 1), (".a........sssss.", 2), ("...........sss..", 3), ("....tt..........", 4), ("...tttt.........", 5), ("..tttttt...ddd..", 6), ("...pppp...ddodd.", 7), ("...pjpp.d.dddd..", 8), ("...pppp.dddddd..", 9), ("................", 10), ("..r.b.....r.....", 11), ("..r.b.v.........", 12), ("..r.b.v....y....", 13), ("gggggggggggggggg", 14)):
    for x, q in enumerate(linha):
        if q != ".":
            desenho.putpixel((x, y), {"a": (150, 200, 236), "s": (250, 204, 70), "t": (206, 84, 68), "p": (240, 206, 150), "j": (110, 170, 220), "d": (90, 178, 98), "o": (30, 40, 36), "r": (222, 96, 128), "b": (86, 120, 200), "v": (150, 104, 190), "y": (240, 160, 60), "g": (120, 190, 96)}[q] + (255,))
desenho.save(os.path.join(TX, "desenho.png"))
m = P("desenho")
i = rot("x", -22.5, (8, 0, 6))
m.cx((2.4, 0, 8), (3.4, 20, 9), "madeira", i); m.cx((12.6, 0, 8), (13.6, 20, 9), "madeira", i); m.cx((7.5, 0, 2), (8.5, 17, 3), "madeira", rot("x", 22.5, (8, 17, 3)))
m.cx((2, 6, 8.6), (14, 7, 10.4), "madeira_escura", i); m.cx((2.4, 7, 9), (13.6, 18.2, 9.5), "papel", i, faces={"south": ("desenho", [0, 0, 16, 16])})
for x, c in ((3, "vermelho"), (5, "verde"), (7, "capa_azul"), (9, "folha_dourada")):
    m.cx((x, 7, 9.6), (x + 1.6, 7.6, 10.2), c, i)

# ------------------------------------------------------------------ Lembrança: caixinha de música aberta
mao = mostra(.95, giro=35)
m = P("caixinha", dict(mao, firstperson_righthand={"rotation": [0, 20, 0], "translation": [0, 2, 0], "scale": [.55] * 3}, firstperson_lefthand={"rotation": [0, -20, 0], "translation": [0, 2, 0], "scale": [.55] * 3}))
m.cx((3, 0, 4), (13, .8, 12), "mogno"); m.cx((3.4, .8, 4.4), (12.6, 4.6, 11.6), "mogno"); m.cx((3.2, 4.2, 4.2), (12.8, 4.7, 11.8), "latao"); m.cx((4, 4.65, 5), (12, 4.8, 11), "veludo")
m.cx((3.2, 4.7, 3.6), (12.8, 11.4, 4.4), "mogno"); m.cx((3.9, 5.3, 4.35), (12.1, 10.8, 4.55), "chapa"); m.cx((3, 11.2, 3.5), (13, 11.8, 4.6), "latao")
m.cx((5, 4.8, 7), (9, 5.8, 8), "latao"); m.cx((4.6, 4.8, 8.6), (9.4, 5, 10.2), "metal")
m.cx((10.4, 4.8, 7), (11.4, 5.4, 8), "latao"); m.cx((10.7, 5.4, 7.3), (11.1, 7.6, 7.7), "rosa"); m.cx((10.3, 7.4, 6.9), (11.5, 8, 8.1), "rosa"); m.cx((10.6, 8, 7.2), (11.2, 8.8, 7.8), "pao_claro")
m.cx((7, 2, 11.6), (9, 3.6, 11.9), "latao"); m.cx((12.6, 2, 7.4), (14, 2.6, 8), "latao"); m.cx((13.8, 1.4, 7), (14.3, 3.2, 8.4), "latao")

LANG = {  # pt, en
    "item.%s.caixinha_musica" % NS: ("Caixinha de Música Antiga", "Old Music Box"),
    "tooltip.%s.caixinha_musica" % NS: ("Ninguém sabe de quem foi. Use para ouvir.", "Nobody knows whose it was. Use to listen."),
    "key.espiritismo_leis.abrir": ("Leis morais e vidas", "Moral laws and lives"),
}


def gravar():
    for n, m in PC.items():
        alto = max(e["to"][1] for e in m.el)
        if alto > 17:  # peça alta: encolhe e desce, para o ícone caber inteiro
            k = round(.625 * 15.5 / alto, 3)
            m.display = {**m.display, "gui": {"rotation": [30, 35, 0], "translation": [0, round(-(alto / 2 - 8) * k * .87, 2), 0], "scale": [k] * 3}}
        salvar(f"{L}/models/item/{n}.json", m.json())
        salvar(f"{L}/items/{n}.json", {"model": {"type": "minecraft:model", "model": f"{NL}:item/{n}"}})
    salvar(f"{A}/items/caixinha_musica.json", {"model": {"type": "minecraft:model", "model": f"{NL}:item/caixinha"}})
    for k, lingua in enumerate(("pt_br", "en_us")):
        salvar(f"{L}/lang/{lingua}.json", {c: v[k] for c, v in LANG.items()})


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    for n, m in PC.items():
        for e in m.el:
            assert all(-16 <= q <= 32 for q in e["from"] + e["to"]) and all(p <= q for p, q in zip(e["from"], e["to"])), (n, e["from"], e["to"])
            assert all(0 <= q <= 16 for fc in e["faces"].values() for q in fc["uv"]), (n, e)
    gravar()
    print(len(PC), "peças")
    if len(sys.argv) > 1:
        base.previa(sys.argv[1], PC, W=5, S=260)
