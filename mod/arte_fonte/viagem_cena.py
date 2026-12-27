"""Paisagem da viagem de ônibus: camadas que se repetem para os lados e correm em velocidades diferentes atrás da janela.

Uso (na pasta do workspace):  python arte_fonte/viagem_cena.py [previa.png]
"""
import os
import random
import sys
from math import pi, sin

import numpy as np
from PIL import Image, ImageDraw

SAIDA = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "espiritismo_viagem", "textures", "gui")
W = 512


def onda(x, *partes):
    """Soma de senos com número inteiro de voltas em W: a emenda não aparece."""
    return sum(a * sin(2 * pi * (n * x / W + f)) for a, n, f in partes)


def nova(h):
    im = Image.new("RGBA", (W, h), (0, 0, 0, 0))
    return im, ImageDraw.Draw(im)


def cor(c, k, r=None, v=0):
    d = r.randint(-v, v) if r else 0
    return tuple(max(0, min(255, int(q * k) + d)) for q in c) + (255,)


def bloco(d, x, y0, y1, w, c):
    """Retângulo que dá a volta na emenda."""
    for o in (0, -W, W):
        d.rectangle((x + o, y0, x + o + w - 1, y1), fill=c)


def arvore(d, r, x, chao, t, c, ipe=None):
    tronco = max(1, t // 6)
    bloco(d, x - tronco // 2, chao - t // 2, chao, tronco, cor((94, 68, 46), 1))
    for _ in range(int(t * 2.2)):
        a, b = r.gauss(0, t * .24), r.gauss(0, t * .17)
        k = 1.12 - .5 * (b + t * .3) / (t * .8)
        s = max(2, t // 7)
        bloco(d, int(x + a - s / 2), int(chao - t * .72 + b), int(chao - t * .72 + b + s - 1), s, cor(ipe or c, k, r, 7))


def montanhas():
    im, d = nova(96)
    r = random.Random(3)
    for camada, base, c in ((0, 40, (142, 166, 196)), (1, 58, (112, 142, 168))):
        for x in range(W):
            h = base - onda(x, (13, 2 + camada, .1 + camada * .3), (7, 5, .4), (3.4, 11 + camada, .7), (1.4, 23, .2))
            for y in range(int(h), 96):
                k = 1.08 if y - h < 2 else 1 - .05 * ((x * 3 + y * 5) % 7 < 2) + (y - h) * .002
                im.putpixel((x, y), cor(c, k, r, 2))
    return im


def morros():
    im, d = nova(96)
    r = random.Random(5)
    topo = [38 - onda(x, (12, 2, .6), (6, 3, .15), (2, 9, .5)) for x in range(W)]
    for x in range(W):
        for y in range(int(topo[x]), 96):
            k = 1.1 - (y - topo[x]) * .006 + (.05 if (x + y * 2) % 23 < 9 else 0)
            im.putpixel((x, y), cor((104, 150, 88), k, r, 4))
    for _ in range(150):                                 # mata nos vales e cafezal em linhas
        x = r.randrange(W)
        arvore(d, r, x, int(topo[x]) + r.randint(4, 40), r.randint(7, 12), (62, 112, 66))
    for i in range(5):
        for x in range(300, 380, 5):
            y = int(topo[x]) + 22 + i * 6
            bloco(d, x + i * 2, y, y + 2, 3, cor((66, 104, 52), 1, r, 6))
    for x, y in ((60, 26), (190, 30), (440, 24), (452, 27), (466, 25)):   # casinhas distantes
        c = int(topo[x]) + y
        bloco(d, x, c - 5, c, 8, (238, 232, 218, 255))
        bloco(d, x - 1, c - 8, c - 6, 10, (176, 92, 66, 255))
        bloco(d, x + 3, c - 3, c, 2, (92, 70, 54, 255))
    return im


def campo():
    im, d = nova(112)
    r = random.Random(11)
    topo = [46 - onda(x, (4, 1, .2), (3, 3, .6)) for x in range(W)]
    for x in range(W):
        for y in range(int(topo[x]), 112):
            k = 1.06 - (y - topo[x]) * .004 + (.06 if (x // 3 + y) % 9 == 0 else 0)
            im.putpixel((x, y), cor((132, 170, 84), k, r, 6))
    # lago
    for x in range(176, 262):
        a = (x - 219) / 43
        m = int(9 * (1 - a * a) ** .5) if abs(a) < 1 else 0
        for y in range(70 - m // 2, 70 + m):
            im.putpixel((x, y), (196, 226, 238, 255) if (x + y * 7) % 19 < 4 else (112, 166, 200, 255))
    # sítio: casa com varanda, paiol, varal e horta
    bloco(d, 40, 40, 62, 44, (244, 236, 214, 255))
    for i in range(9):
        bloco(d, 35 + i, 40 - i, 40 - i, 54 - 2 * i, cor((184, 88, 60), 1 - i * .03))
    bloco(d, 36, 44, 45, 52, (150, 72, 50, 255))
    for x in (37, 54, 70, 86):
        bloco(d, x, 46, 62, 1, (110, 78, 54, 255))
    for x in (46, 72):
        bloco(d, x, 49, 56, 6, (70, 116, 158, 255))
        bloco(d, x + 2, 49, 56, 1, (226, 232, 236, 255))
    bloco(d, 59, 48, 62, 7, (112, 74, 48, 255))
    bloco(d, 104, 44, 63, 24, (160, 74, 58, 255))
    for i in range(6):
        bloco(d, 102 + i * 2, 43 - i, 43 - i, 28 - 4 * i, (104, 82, 70, 255))
    bloco(d, 112, 52, 63, 8, (96, 44, 36, 255))
    for i, c in enumerate(((230, 90, 84), (250, 250, 250), (92, 142, 206), (246, 206, 96))):
        bloco(d, 138 + i * 7, 52, 58, 5, c + (255,))
    bloco(d, 134, 51, 51, 32, (90, 80, 70, 255))
    # árvores, com dois ipês
    for x, t, i in ((14, 34, None), (150, 30, (244, 196, 58)), (274, 36, None), (300, 26, None), (352, 38, (206, 112, 176)), (420, 30, None), (486, 36, None)):
        arvore(d, r, x, 66 + r.randint(0, 8), t, (74, 128, 62), i)
    # vacas
    for x, y, c in ((322, 78, (250, 250, 246)), (344, 84, (164, 112, 76)), (384, 76, (250, 250, 246)), (400, 86, (92, 72, 62)), (236, 88, (250, 250, 246))):
        bloco(d, x, y - 7, y - 2, 13, c + (255,))
        bloco(d, x + 12, y - 9, y - 5, 5, c + (255,))
        for p in (1, 4, 8, 11):
            bloco(d, x + p, y - 2, y + 1, 1, cor(c, .7))
        if c[0] > 200:
            bloco(d, x + 3, y - 7, y - 4, 4, (60, 54, 52, 255))
            bloco(d, x + 9, y - 5, y - 3, 2, (60, 54, 52, 255))
    # cerca
    for x in range(0, W, 16):
        bloco(d, x, 90, 104, 2, (120, 92, 66, 255))
    for y in (93, 98):
        bloco(d, 0, y, y, W, (92, 84, 78, 255))
    return im


def beira():
    """Mato e postes junto do acostamento: passam depressa, já esticados pelo movimento."""
    im, d = nova(128)
    r = random.Random(17)
    for x in range(W):
        h = 88 - onda(x, (5, 3, .2), (3, 8, .5))
        for y in range(int(h), 128):
            im.putpixel((x, y), cor((92, 128, 62), 1.05 - (y - h) * .006, r, 9))
    for _ in range(46):
        x, w = r.randrange(W), r.randint(16, 44)
        y = r.randint(78, 100)
        for k in range(r.randint(5, 10)):
            bloco(d, x + r.randint(-6, 6), y + k * 2, y + k * 2 + 1, w, cor((70, 110, 52), r.uniform(.8, 1.25)))
    for _ in range(60):
        bloco(d, r.randrange(W), y := r.randint(86, 108), y + 1, r.randint(3, 7), r.choice(((250, 220, 90, 255), (240, 240, 236, 255), (222, 120, 150, 255))))
    a = np.asarray(im).astype(float)                      # borrão do movimento
    a = sum(np.roll(a, k, 1) for k in range(-4, 5)) / 9
    im = Image.fromarray(a.astype(np.uint8), "RGBA")
    d = ImageDraw.Draw(im)
    for x in (90, 346):                                  # postes e fios
        for k, t in ((0, 90), (1, 200), (2, 200), (3, 90)):
            bloco(d, x + k * 2, 0, 112, 2, (92, 88, 86, t))
        bloco(d, x - 14, 8, 10, 36, (92, 88, 86, 200))
    for x in range(W):
        for y0 in (12, 20):
            u = ((x - 94) % 256) / 256
            y = int(y0 + 30 * u * (1 - u))
            im.putpixel((x, y), (54, 54, 60, 220))
    for y, c in ((112, (214, 216, 220, 255)), (113, (176, 180, 186, 255)), (114, (236, 238, 240, 255)), (115, (150, 154, 160, 255)), (116, (196, 198, 202, 255))):
        d.line((0, y, W, y), fill=c)                     # guarda-corpo da pista
    d.rectangle((0, 121, W, 128), fill=(84, 86, 92, 255))
    return im


def cidade():
    im, d = nova(128)
    r = random.Random(23)
    for fila, base, k in ((0, 24, .78), (1, 52, 1)):
        x = 0
        while x < W - 14:
            w = r.randint(16, 34)
            h = base + r.randint(-14, 30)
            c = r.choice(((206, 208, 214), (188, 150, 122), (222, 206, 176), (150, 172, 190), (232, 230, 224), (196, 122, 104)))
            bloco(d, x, h, 128, w, cor(c, k))
            bloco(d, x + w - 4, h, 128, 4, cor(c, k * .82))
            bloco(d, x, h, h + 1, w, cor(c, k * 1.12))
            if r.random() < .4:
                bloco(d, x + 4, h - 5, h - 1, 7, cor(c, k * .7))
            for yy in range(h + 5, 126, 7):
                for xx in range(x + 3, x + w - 6, 6):
                    bloco(d, xx, yy, yy + 3, 3, (255, 224, 142, 255) if r.random() < .26 else cor((92, 122, 150), k))
            x += w + r.choice((0, 0, 3))
    for x in range(4, W, 26):
        arvore(d, r, x, 127, 26, (74, 128, 62))
    return im


def nuvens():
    im = Image.new("RGBA", (W, 72), (0, 0, 0, 0))
    r = random.Random(29)
    p = im.load()
    for cx, cy, t in ((40, 30, 26), (150, 18, 18), (236, 44, 34), (352, 20, 22), (446, 40, 30)):
        for _ in range(t * 3):
            x, y, s = r.gauss(cx, t), r.gauss(cy, t * .16), r.randint(4, 9)
            for i in range(s * 2):
                for j in range(s):
                    X, Y = int(x + i) % W, int(y + j)
                    if 0 <= Y < 72:
                        k = 255 - max(0, Y - cy) * 5
                        p[X, Y] = (max(190, k), max(200, k), max(214, k), 225)
    return im


if __name__ == "__main__":
    os.makedirs(SAIDA, exist_ok=True)
    c = {n: f() for n, f in (("montanhas", montanhas), ("morros", morros), ("campo", campo), ("beira", beira), ("cidade", cidade), ("nuvens", nuvens))}
    for n, im in c.items():
        im.save(os.path.join(SAIDA, n + ".png"), optimize=True)
    if len(sys.argv) > 1:
        f = Image.new("RGBA", (W, 460), (150, 196, 236, 255))
        for n, y in (("nuvens", 0), ("montanhas", 60), ("morros", 88), ("campo", 112), ("beira", 110)):
            f.alpha_composite(c[n], (0, y))
        f.alpha_composite(c["cidade"], (0, 300))
        f.resize((W * 2, 920), 0).save(sys.argv[1])
