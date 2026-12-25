"""Móveis e blocos com modelo 3D: refaz mesa mediúnica, tribuna, jarra, caixa de doações, quadro de avisos e atril de 1857,
e cria banco, cadeiras, filtro de barro, luminária, vaso, máquina de escrever, globo e mural.
Gera TUDO de cada bloco/item novo: modelo, blockstate, definição de item, loot, receita, tags de ferramenta e traduções.

Uso (na pasta do workspace):  python arte_fonte/moveis_3d.py [previa.png]      (roda também modelos_3d.py)
A frente dos blocos é o NORTE (lado de quem coloca). Na tribuna e no atril, o norte é o lado de quem lê.
"""
import json
import os
import sys

from PIL import Image

import modelos_3d as base
import moveis_icones
from modelos_3d import A, NS, M, material, mult, salvar, veio

R = os.path.join(A, "..", "..")
D = os.path.join(R, "data", NS)
MOVEIS = {}


# ------------------------------------------------------------------ Materiais
def renda(x, y, c):
    if y < 8:
        return c
    furo = (y in (9, 10) and x % 4 in (1, 2)) or (y == 13 and x % 4 == 3) or (y >= 14 and x % 4 == 3) or (y == 15 and x % 4 != 1)
    return (0, 0, 0, 0) if furo else mult(c, 0.94 if y % 2 else 1)


def cortica(x, y, c):
    return mult(c, 0.84 if (x * 7 + y * 11) % 9 == 0 else 1.08 if (x * 5 + y * 3) % 8 == 0 else 1)


def aneis(x, y, c):
    return mult(c, 0.86 if y % 4 == 3 else 1.05 if y % 4 == 0 else 1)


def mundo(x, y, c):
    terra = (3 <= x <= 7 and 2 <= y <= 6) or (4 <= x <= 6 and 7 <= y <= 12) or (9 <= x <= 13 and 3 <= y <= 5) or (10 <= x <= 12 and 6 <= y <= 10) or (x >= 14 and 11 <= y <= 13)
    borda = (x + y) % 5 == 0
    return mult((104, 160, 76), 0.88 if borda else 1) if terra else mult(c, 0.92 if borda else 1)


def escrita(x, y, c):
    return (120, 122, 132) if y % 2 == 0 and 1 <= y <= 14 and 2 <= x <= (13 if y % 6 else 8) and (x * 5 + y * 3) % 7 != 0 else c


for n, cor, v, d in [
    ("linho", (246, 243, 234), 3, None), ("renda", (250, 248, 240), 2, renda), ("cortica", (200, 158, 102), 5, cortica), ("mogno", (104, 58, 34), 5, veio),
    ("mogno_claro", (142, 84, 48), 5, veio), ("banco", (166, 110, 62), 5, veio), ("barro", (188, 104, 64), 6, aneis), ("barro_escuro", (146, 74, 44), 5, None),
    ("estofado", (88, 128, 172), 5, None), ("vinho", (134, 44, 54), 5, None), ("vidro_verde", (58, 138, 96), 5, None), ("louca", (238, 240, 244), 3, None),
    ("louca_azul", (70, 110, 178), 6, None), ("mundo", (62, 122, 190), 4, mundo), ("rosa", (232, 128, 158), 8, None), ("lilas", (172, 134, 214), 8, None),
    ("branca", (250, 248, 240), 4, None), ("escrita", (250, 247, 238), 2, escrita), ("metal_preto", (44, 46, 52), 4, None),
    ("nota_amarela", (246, 224, 132), 3, escrita), ("nota_azul", (186, 214, 242), 3, escrita), ("nota_verde", (196, 228, 190), 3, escrita),
]:
    material(n, cor, v, d)

LETRAS = {"A": "757 55", "B": "656 56", "C": "744 47", "D": "655 56", "E": "746 47", "F": "746 44", "G": "745 57", "H": "557 55", "I": "722 27", "L": "444 47",
          "N": "655 55", "O": "755 57", "R": "656 55", "S": "742 17", "V": "555 52", "Ã": "757 55", "Á": "757 55", "Ç": "744 72", "Õ": "755 57", "T": "722 22", "U": "555 57", "!": "222 02"}


def placa(nome, larg, alt, fundo, tinta, linhas, moldura=None):
    """Letreiro em pixels (textura 64x64; usa só o canto larg x alt). Devolve (textura, uv)."""
    im = Image.new("RGBA", (64, 64), fundo + (255,))
    for x in range(larg):
        for y in range(alt):
            if moldura and (x in (0, larg - 1) or y in (0, alt - 1)):
                im.putpixel((x, y), moldura + (255,))
    y = (alt - (len(linhas) * 8 - 3) + 1) // 2
    for linha in linhas:
        x = (larg - (len(linha) * 4 - 1)) // 2
        for ch in linha:
            for j, bits in enumerate(LETRAS.get(ch, "").replace(" ", "")):
                for i in range(3):
                    if int(bits) >> (2 - i) & 1:
                        im.putpixel((x + i, y + j), tinta + (255,))
            if ch == "Á":
                im.putpixel((x + 2, y - 1), tinta + (255,))
            if ch in "ÃÕ":
                im.putpixel((x, y - 1), tinta + (255,))
                im.putpixel((x + 1, y - 1), tinta + (255,))
            x += 4
        y += 8
    im.save(os.path.join(A, "textures", "block", "modelos", nome + ".png"))
    return nome, [0, 0, larg / 4, alt / 4]


# ------------------------------------------------------------------ Ajudas
def display(gui=0.625, sobe=0, giro=225):
    """Posições de mão/inventário; gui > 0,625 amplia blocos pequenos."""
    k = gui / 0.625
    return {"gui": {"rotation": [30, giro, 0], "translation": [0, sobe, 0], "scale": [round(gui, 3)] * 3},
            "ground": {"translation": [0, 3, 0], "scale": [round(.25 * k, 3)] * 3},
            "fixed": {"rotation": [0, 180, 0], "scale": [round(.5 * k, 3)] * 3},
            "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [round(.375 * k, 3)] * 3},
            "firstperson_righthand": {"rotation": [0, 135, 0], "translation": [0, sobe, 0], "scale": [round(.4 * k, 3)] * 3},
            "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, sobe, 0], "scale": [round(.4 * k, 3)] * 3}}


def bloco(nome, **k):
    m = M("bloco_" + nome, display=k.pop("d", None) or display(), bloco=True, **k)
    del base.MODELOS["bloco_" + nome]
    MOVEIS[nome] = m
    return m


def cil(m, x, z, r, y0, y1, tex, rot=None, luz=0, **k):
    """Cilindro aproximado por 3 caixas (octógono)."""
    a, b = round(r * .42, 2), round(r * .74, 2)
    for i, (p, q) in enumerate(((r, a), (a, r), (b, b))):
        e = i * .01
        m.cx((round(x - p, 2), y0 + e, round(z - q, 2)), (round(x + p, 2), y1 - e, round(z + q, 2)), tex, rot=rot, luz=luz, **k)


def moldura(m, x0, y0, x1, y1, z0, z1, g, tex):
    m.cx((x0, y0, z0), (x1, y0 + g, z1), tex)
    m.cx((x0, y1 - g, z0), (x1, y1, z1), tex)
    m.cx((x0, y0 + g, z0), (x0 + g, y1 - g, z1), tex)
    m.cx((x1 - g, y0 + g, z0), (x1, y1 - g, z1), tex)


LIVRO_AB, V1857, VIDRO, AGUA = "block/itens/livro_aberto", "block/itens/livro_1857", "block/itens/vidro_jarra", "block/itens/agua_jarra"
TUDO = [0, 0, 16, 16]


def livro_aberto(m, y, rot, capa):
    """Livro aberto sobre um tampo inclinado, virado para o norte."""
    m.cx((2.9, y, 4), (13.1, y + .3, 12.6), capa, rot=rot)
    m.cx((3.3, y + .3, 4.4), (12.7, y + .9, 12.2), "papel", rot=rot, so=("north", "south", "east", "west"))
    m.cx((3.3, y + .3, 4.4), (12.7, y + .9, 12.2), LIVRO_AB, rot=rot, so=("up",))
    m.el[-1]["faces"]["up"].update(uv=[0, 0, 16, 12], rotation=180)
    m.cx((7.8, y + .9, 3.6), (8.3, y + 1, 12.2), "fita", rot=rot)


# ------------------------------------------------------------------ 1. Mesa mediúnica
m = bloco("mesa_mediunica", vidros=("vidro_jarra", "agua_jarra"))
for x in (1, 13):
    for z in (1, 13):
        m.cx((x, 0, z), (x + 2, 1.5, z + 2), "mogno")
        m.cx((x + .4, 1.5, z + .4), (x + 1.6, 6, z + 1.6), "mogno_claro", so=("north", "south", "east", "west"))
        m.cx((x + .1, 4, z + .1), (x + 1.9, 5, z + 1.9), "mogno")
        m.cx((x, 6, z), (x + 2, 13.4, z + 2), "mogno", so=("north", "south", "east", "west", "down"))
m.cx((3, 2.2, 1.6), (13, 3, 2.4), "mogno")
m.cx((3, 2.2, 13.6), (13, 3, 14.4), "mogno")
m.cx((0, 13.4, 0), (16, 14, 16), "linho")
for lado, a, d in (("north", (0, 9.4, .02), (16, 13.4, .22)), ("south", (0, 9.4, 15.78), (16, 13.4, 15.98)), ("west", (.02, 9.4, 0), (.22, 13.4, 16)), ("east", (15.78, 9.4, 0), (15.98, 13.4, 16))):
    pares = ("north", "south") if lado in ("north", "south") else ("east", "west")
    m.cx(a, d, "renda", so=pares, faces={k: ("renda", [0, 8, 16, 16]) for k in pares})
FO = {"origin": [5, 14, 6], "axis": "y", "angle": 22.5}
m.cx((2.5, 14, 3), (7, 14.1, 9), "escrita", rot=FO)
m.cx((2.9, 14.1, 2.6), (7.4, 14.2, 8.4), "escrita")
LA = {"origin": [8.6, 14, 5.5], "axis": "y", "angle": -22.5}
m.cx((8.3, 14, 3.6), (8.8, 14.5, 8), "ouro", rot=LA)
m.cx((8.3, 14, 8), (8.8, 14.5, 8.6), "fita", rot=LA)
m.cx((8.4, 14.1, 3), (8.7, 14.4, 3.6), "escuro", rot=LA)
m.cx((2.4, 14, 10.4), (6.6, 14.3, 13.6), "livro_b")                       # O Evangelho, para a prece de abertura
m.cx((2.5, 14.3, 10.5), (6.4, 15, 13.5), "papel")
m.cx((2.4, 15, 10.4), (6.6, 15.3, 13.6), "livro_b")
m.cx((4.2, 15.3, 11.3), (4.8, 15.4, 12.9), "ouro")
m.cx((3.7, 15.3, 12), (5.3, 15.4, 12.5), "ouro")
m.cx((11.25, 14.2, 10.25), (13.75, 16.6, 12.75), (AGUA, TUDO))
m.cx((11, 14, 10), (14, 17.4, 13), (VIDRO, TUDO))
m.cx((11.5, 17.4, 10.5), (13.5, 18.3, 12.5), (VIDRO, TUDO))
m.cx((14, 15, 11.2), (14.7, 17, 11.8), (VIDRO, [0, 0, 2, 4]))
m.cx((8.4, 14.05, 11.2), (9.8, 14.9, 12.6), (AGUA, TUDO))
m.cx((8.2, 14, 11), (10, 15.9, 12.8), (VIDRO, TUDO))

# ------------------------------------------------------------------ 2. Tribuna
IT = {"angle": -22.5, "axis": "x", "origin": [8, 13, 9]}
t = bloco("tribuna", d=display(giro=45), escala=.92)
t.cx((2, 0, 3), (14, 1, 14), "mogno")
t.cx((2.6, 1, 4), (13.4, 1.6, 13.5), "mogno_claro")
t.cx((3.5, 1.6, 5.5), (12.5, 11.6, 12.4), "mogno_claro")
for x in (3, 11.6):
    for z in (5.2, 11.6):
        t.cx((x, 1.6, z), (x + 1.4, 11.8, z + 1.4), "mogno")
moldura(t, 4.4, 2.2, 11.6, 11.2, 12.4, 12.8, .8, "mogno")
t.cx((5.2, 3, 12.4), (10.8, 10.4, 12.5), "banco", so=("south",))
t.cx((5.7, 5.4, 12.5), (8, 8, 12.85), "coracao")                          # livro aberto em relevo
t.cx((8, 5.4, 12.5), (10.3, 8, 12.85), "coracao")
t.cx((7.8, 5.2, 12.5), (8.2, 8.2, 12.95), "ouro")
t.cx((5.4, 5, 12.5), (10.6, 5.4, 12.9), "ouro")
t.cx((4.4, 6.4, 5.4), (11.6, 7, 6), "mogno")                              # prateleira de quem fala
t.cx((5, 7, 5.45), (6, 10, 5.9), "livro_b")
t.cx((6, 7, 5.45), (6.9, 9.6, 5.9), "livro_a")
t.cx((6.9, 7, 5.45), (8, 10.2, 5.9), "livro_c")
t.cx((1, 12, 3), (15, 13.2, 16), "mogno", rot=IT)
t.cx((1.5, 13.2, 3.6), (14.5, 13.5, 15.4), "mogno_claro", rot=IT)
t.cx((1, 13.2, 3), (15, 14.4, 3.6), "mogno", rot=IT)
livro_aberto(t, 13.5, IT, "livro_a")
t.cx((13.4, 13.2, 14), (13.8, 16.5, 14.4), "metal_preto", rot=IT)         # microfone
t.cx((13.4, 16.2, 11.4), (13.8, 16.6, 14.4), "metal_preto", rot=IT)
t.cx((13, 15.8, 10), (14.2, 17, 11.6), "ferro_claro", rot=IT)

# ------------------------------------------------------------------ 3. Jarra de água
j = bloco("jarra_agua", vidros=("vidro_jarra", "agua_jarra"), d=display(.9, 1), escala=1.2)
j.cx((3.6, 0, 3.6), (12.4, .2, 12.4), "linho")                            # toalhinha de crochê
j.cx((3, .02, 4.4), (13, .12, 11.6), "linho")
j.cx((4.4, .02, 3), (11.6, .12, 13), "linho")
j.cx((5.6, .5, 5.6), (10.4, 6.8, 10.4), (AGUA, TUDO))
j.cx((5.2, .2, 5.2), (10.8, 1, 10.8), (VIDRO, TUDO))
j.cx((5, 1, 5), (11, 7.4, 11), (VIDRO, TUDO), so=("north", "south", "east", "west", "up"))
j.cx((5.7, 7.4, 5.7), (10.3, 9, 10.3), (VIDRO, TUDO), so=("north", "south", "east", "west"))
j.cx((6.2, 9, 6.2), (9.8, 10.2, 9.8), (VIDRO, TUDO), so=("north", "south", "east", "west"))
moldura_y = 10.2
for a, d in (((5.7, 5.7), (10.3, 6.3)), ((5.7, 9.7), (10.3, 10.3)), ((5.7, 6.3), (6.3, 9.7)), ((9.7, 6.3), (10.3, 9.7))):
    j.cx((a[0], moldura_y, a[1]), (d[0], 10.8, d[1]), "vidro")            # boca
j.cx((4.6, 9.9, 7.2), (5.8, 10.7, 8.8), "vidro")                          # bico
j.cx((10.4, 8.6, 7.5), (13, 9.4, 8.5), "vidro")                           # alça
j.cx((12.2, 3, 7.5), (13, 8.6, 8.5), "vidro")
j.cx((11, 2.2, 7.5), (13, 3, 8.5), "vidro")

# ------------------------------------------------------------------ 4. Caixa de doações
c = bloco("caixa_doacoes", d=display(.75, 1), escala=1.15)
c.cx((2.6, .6, 3.6), (13.4, 9, 12.4), "banco")
c.cx((2.2, 0, 3.2), (13.8, 1.2, 12.8), "mogno")
for x in (2, 12.4):
    for z in (3, 11.4):
        c.cx((x, 0, z), (x + 1.6, 9, z + 1.6), "mogno")
c.cx((2, 9, 3), (14, 10.2, 13), "mogno")
c.cx((2.7, 10.2, 3.7), (13.3, 11, 12.3), "mogno_claro")
c.cx((4.6, 11, 7), (11.4, 11.15, 9), "ouro")
c.cx((5.1, 11.15, 7.5), (10.9, 11.2, 8.5), "escuro")
DO = placa("letreiro_doacoes", 32, 9, (246, 240, 222), (96, 52, 28), ["DOAÇÕES"], (150, 96, 50))
c.cx((4, 1.7, 3.3), (12, 3.95, 3.6), "papel_carta", faces={"north": DO})
for a, d in [((5.6, 6.2), (7.4, 8.4)), ((8.6, 6.2), (10.4, 8.4)), ((7.4, 5.4), (8.6, 7.8)), ((6.2, 5.6), (7.4, 6.2)), ((8.6, 5.6), (9.8, 6.2)), ((7.2, 4.7), (8.8, 5.4))]:
    c.cx((a[0], a[1], 3.15), (d[0], d[1], 3.6), "vinho")                  # coração em relevo
c.cx((7.3, 8.4, 2.7), (8.7, 9.6, 3), "ouro")                              # fecho

# ------------------------------------------------------------------ 5. Quadro de avisos
q = bloco("quadro_avisos")
for x in (1, 13.4):
    q.cx((x, 0, 7.2), (x + 1.6, 15, 8.8), "mogno")
    q.cx((x - .2, 0, 6.2), (x + 1.8, 1, 9.8), "mogno")
q.cx((2.6, 5.6, 7.7), (13.4, 14.4, 8.3), "cortica")
q.cx((2.6, 5, 7.3), (13.4, 5.8, 8.7), "mogno_claro")
q.cx((2.6, 13.2, 7.3), (13.4, 14.2, 8.7), "mogno_claro")
q.cx((.5, 14.8, 6.3), (15.5, 15.4, 9.7), "mogno")
q.cx((.5, 15.4, 7), (15.5, 16, 9), "mogno_claro")
AV = placa("letreiro_avisos", 28, 9, (92, 54, 32), (250, 232, 180), ["AVISOS"], (214, 164, 54))
q.cx((4, 11.9, 6.8), (12, 14.45, 7.3), "mogno", faces={"north": AV})
for x, y, w, h, tex, pino in [(10.4, 8.5, 2.7, 3.2, "escrita", "fita"), (6.5, 8.8, 3.3, 2.7, "nota_amarela", "folha"), (3, 8.4, 2.9, 3.3, "nota_azul", "ouro"),
                             (8.8, 5.9, 4, 2.3, "nota_verde", "louca_azul"), (4, 5.9, 3.8, 2.2, "escrita", "fita")]:
    q.cx((x, y, 7.55), (x + w, y + h, 7.7), tex)
    q.cx((x + w / 2 - .3, y + h - .7, 7.2), (x + w / 2 + .3, y + h - .1, 7.55), pino)

# ------------------------------------------------------------------ 6. O Livro dos Espíritos (1857) no atril
IA = {"angle": -22.5, "axis": "x", "origin": [8, 11, 8]}
a = bloco("livro_1857_atril", d=display(.75, 0, 150), escala=1.1)
a.cx((3, 0, 4), (13, .8, 12), "mogno")
a.cx((4, .8, 5), (12, 1.5, 11), "mogno_claro")
cil(a, 8, 8, 1.5, 1.5, 2.6, "mogno")
a.cx((7.2, 2.6, 7.2), (8.8, 10, 8.8), "mogno_claro", so=("north", "south", "east", "west"))
cil(a, 8, 8, 1.4, 5.4, 6.4, "ouro")
cil(a, 8, 8, 1.6, 8.8, 9.8, "mogno")
a.cx((2.5, 10, 3), (13.5, 10.7, 13), "mogno", rot=IA)
a.cx((2.5, 10.7, 3), (13.5, 11.9, 3.6), "mogno_claro", rot=IA)
a.cx((2.5, 10.7, 12.4), (13.5, 11.1, 13), "mogno_claro", rot=IA)
livro_aberto(a, 10.7, IA, "pergaminho")
a.cx((3, 11.9, 2.95), (13, 12, 3.65), "ouro", rot=IA)
PL = placa("letreiro_1857", 20, 9, (214, 164, 54), (70, 44, 14), [])
im1857 = Image.open(os.path.join(A, "textures", "block", "modelos", "letreiro_1857.png"))
for i, dig in enumerate(("26222", "75757", "74717", "71111")):            # 1 8 5 7
    for jy, bits in enumerate(dig):
        for ix in range(3):
            if int(bits) >> (2 - ix) & 1:
                im1857.putpixel((2 + i * 4 + ix, 2 + jy), (70, 44, 14, 255))
im1857.save(os.path.join(A, "textures", "block", "modelos", "letreiro_1857.png"))
a.cx((5.5, .9, 4.7), (10.5, 3.1, 5), "ouro", faces={"north": PL})

# ------------------------------------------------------------------ 7. Banco do salão (encaixa um no outro)
b = bloco("banco_centro")
for z in (2.4, 5.9, 9.4):
    b.cx((0, 7.2, z), (16, 8, z + 3.1), "banco")
for z in (3.4, 10.8):
    b.cx((0, 5.8, z), (16, 7.2, z + .9), "mogno")
for x in (1, 13.4):
    b.cx((x, 0, 3), (x + 1.6, 7.2, 4.6), "mogno")
    b.cx((x, 0, 11.4), (x + 1.6, 15, 13), "mogno")
    b.cx((x + .3, 2, 4.6), (x + 1.3, 3.2, 11.4), "mogno")
    b.cx((x - .1, 0, 2.8), (x + 1.7, .8, 4.8), "mogno_claro")
    b.cx((x - .1, 0, 11.2), (x + 1.7, .8, 13.2), "mogno_claro")
b.cx((0, 9.4, 11.6), (16, 11.6, 12.4), "banco")
b.cx((0, 12.4, 11.6), (16, 14.6, 12.4), "banco")
b.cx((0, 14.6, 11.2), (16, 15.6, 13.2), "mogno")

# ------------------------------------------------------------------ 8. Cadeira de estudo
s = bloco("cadeira_estudo", d=display(.7))
for x in (3, 11.6):
    s.cx((x, 0, 3), (x + 1.4, 7, 4.4), "mogno")
    s.cx((x, 0, 11.6), (x + 1.4, 16, 13), "mogno")
    s.cx((x + .3, 2.6, 4.4), (x + 1.1, 3.4, 11.6), "mogno_claro")
s.cx((4.4, 3.4, 11.9), (11.6, 4.2, 12.6), "mogno_claro")
s.cx((2.7, 7, 2.7), (13.3, 8, 13), "mogno_claro")
s.cx((3.3, 8, 3.2), (12.7, 8.7, 11.5), "vinho")
s.cx((3.9, 8.7, 3.8), (12.1, 9, 10.9), "vinho")
s.cx((4.4, 13.6, 11.8), (11.6, 15.6, 12.8), "mogno_claro")
for x in (5, 7.4, 9.8):
    s.cx((x, 8, 12), (x + 1.2, 13.6, 12.6), "banco")
s.cx((6.8, 14.1, 11.6), (9.2, 15.1, 11.8), "ouro")

# ------------------------------------------------------------------ 9. Cadeira de passe
p = bloco("maca_passe")
for x in (1.4, 13):
    p.cx((x, 0, 2.6), (x + 1.6, 11, 4.2), "banco")
    p.cx((x, 0, 12.4), (x + 1.6, 11, 14), "banco")
    p.cx((x + .3, 2, 4.2), (x + 1.3, 3, 12.4), "banco")
    p.cx((x - .3, 11, 2.2), (x + 1.9, 12, 13.4), "banco")
    p.cx((x - .1, 12, 3), (x + 1.7, 12.6, 9.4), "estofado")
p.cx((3, 4.6, 3), (13, 6.2, 13.6), "banco")
p.cx((3.2, 6.2, 2.8), (12.8, 8.6, 12.2), "estofado")
p.cx((3.6, 8.6, 3.2), (12.4, 9, 11.8), "estofado")
p.cx((3.1, 6.2, 11.8), (12.9, 15.4, 14), "estofado")
p.cx((3.6, 15.4, 12), (12.4, 16, 13.8), "estofado")
p.cx((4.2, 11.4, 11.55), (11.8, 16.15, 14.2), "linho")                    # pano branco e limpo no encosto
p.cx((4.2, 9.4, 11.5), (11.8, 11.4, 11.7), "renda", so=("north", "south"), faces={"north": ("renda", [0, 8, 15.2, 16]), "south": ("renda", [0, 8, 15.2, 16])})

# ------------------------------------------------------------------ 10. Filtro de barro
f = bloco("filtro_barro", d=display(.7))
f.cx((3, 0, 3), (13, 1, 13), "banco")
for x in (3, 11.6):
    f.cx((x, 0, 3.02), (x + 1.4, 1.02, 12.98), "mogno")
cil(f, 8, 8, 4.4, 1, 2, "barro_escuro")
cil(f, 8, 8, 4.9, 2, 7, "barro")
cil(f, 8, 8, 5.2, 7, 8, "barro_escuro")
cil(f, 8, 8, 4.7, 8, 12.4, "barro")
cil(f, 8, 8, 5.1, 12.4, 13.4, "barro_escuro")
cil(f, 8, 8, 3.8, 13.4, 14.3, "barro")
cil(f, 8, 8, 1.2, 14.3, 15.6, "barro_escuro")
f.cx((7.4, 3, 1.8), (8.6, 4.2, 3.4), "louca")                             # torneira
f.cx((7.5, 2.1, 1.8), (8.5, 3, 2.6), "louca")
f.cx((7, 4.2, 2), (9, 4.7, 2.7), "louca_azul")
f.cx((6.2, 9, 3.2), (9.8, 11.4, 3.4), "louca")                            # selo
f.cx((7.5, 9.4, 3.1), (8.5, 11, 3.25), "louca_azul")
f.cx((7.1, 9.6, 3.12), (8.9, 10.4, 3.22), "louca_azul")

# ------------------------------------------------------------------ 11. Luminária de mesa
l = bloco("luminaria_mesa", d=display(.8, 1), escala=1.15)
cil(l, 8, 8, 3.6, 0, 1, "ouro")
cil(l, 8, 8, 2.4, 1, 1.7, "mogno")
cil(l, 8, 8, .8, 1.7, 9, "ouro")
cil(l, 8, 8, 1.3, 4, 5, "ouro")
l.cx((2.6, 8.4, 5), (13.4, 10.2, 11), "vidro_verde", luz=6)
l.cx((3, 10.2, 5.6), (13, 11.4, 10.4), "vidro_verde", luz=6)
l.cx((3.8, 11.4, 6.4), (12.2, 12.2, 9.6), "vidro_verde", luz=6)
l.cx((2.5, 8.1, 4.9), (13.5, 8.5, 11.1), "ouro")
l.cx((3.2, 7.95, 5.6), (12.8, 8.12, 10.4), "luz", luz=15)
l.cx((5, 7.2, 7.2), (11, 7.95, 8.8), "chama", luz=15)
cil(l, 8, 8, .7, 12.2, 13.2, "ouro")
l.cx((11.4, 5.2, 7.8), (11.7, 8.1, 8.1), "corda")
l.cx((11.2, 4.5, 7.6), (11.9, 5.2, 8.3), "ouro")

# ------------------------------------------------------------------ 12. Vaso de flores
v = bloco("vaso_flores", d=display(.75, 0))
cil(v, 8, 8, 2.2, 0, .8, "louca")
cil(v, 8, 8, 3.1, .8, 4, "louca")
cil(v, 8, 8, 3.15, 1.8, 2.8, "louca_azul")
cil(v, 8, 8, 2.4, 4, 5.2, "louca")
cil(v, 8, 8, 1.8, 5.2, 6.2, "louca")
cil(v, 8, 8, 2.4, 6.2, 6.8, "louca_azul")


def flor(x, y, z, cor, eixo, ang):
    rot = {"origin": [8, 6, 8], "axis": eixo, "angle": ang} if ang else None
    v.cx((x - .25, 5.5, z - .25), (x + .25, y, z + .25), "folha", rot=rot)
    v.cx((x + .2, y - 3, z - .3), (x + 1.7, y - 2.4, z + .5), "folha", rot=rot)
    v.cx((x - 1.6, y - 3.8, z - .4), (x - .2, y - 3.2, z + .4), "folha", rot=rot)
    v.cx((x - 1.7, y, z - .8), (x + 1.7, y + 1.1, z + .8), cor, rot=rot)
    v.cx((x - .8, y + .02, z - 1.7), (x + .8, y + 1.08, z + 1.7), cor, rot=rot)
    v.cx((x - .7, y + .3, z - .7), (x + .7, y + 1.6, z + .7), "ouro" if cor != "petala" else "faixa", rot=rot)


flor(8, 13.4, 8, "petala", None, 0)
flor(7.4, 12.2, 8.3, "rosa", "z", 22.5)
flor(8.6, 12, 7.7, "lilas", "z", -22.5)
flor(8.3, 11.6, 7.4, "branca", "x", -22.5)
flor(7.7, 12.4, 8.8, "rosa", "x", 22.5)

# ------------------------------------------------------------------ 13. Máquina de escrever
w = bloco("maquina_escrever", d=display(.75, 1), escala=1.1)
w.cx((2, .4, 2.6), (14, 2, 14), "metal_preto")
for x in (2.2, 12.6):
    for z in (2.8, 12.6):
        w.cx((x, 0, z), (x + 1.2, .4, z + 1.2), "escuro")
for i in range(4):                                                       # teclado em degraus
    z, y = 3 + i * 1.35, 2 + i * .55
    w.cx((2.4, 1.9, z), (13.6, y + .1, z + 1.35), "metal_preto")
    if i == 0:
        w.cx((4.6, y + .1, z + .25), (11.4, y + .55, z + 1), "osso")
    else:
        for k in range(8):
            x = 2.9 + k * 1.3 + (i % 2) * .25
            w.cx((round(x, 2), y + .1, z + .2), (round(x + .85, 2), y + .6, z + 1.05), "osso")
w.cx((2.4, 2, 8.4), (13.6, 6, 13.6), "metal_preto")
w.cx((3.4, 6, 8.8), (12.6, 6.6, 10), "metal_preto")
w.cx((5.4, 4.2, 8.2), (10.6, 5.4, 8.4), "ouro")
w.cx((4.6, 6, 9), (11.4, 6.2, 10), "ferro_claro")
w.cx((1.4, 6.4, 10.4), (14.6, 8.2, 12.2), "escuro")                       # rolo e botões
w.cx((.6, 6.8, 10.8), (1.4, 7.8, 11.8), "ferro_claro")
w.cx((14.6, 6.8, 10.8), (15.4, 7.8, 11.8), "ferro_claro")
w.cx((1.2, 8, 9.2), (1.8, 8.6, 11), "ferro_claro")                        # alavanca
w.cx((3.9, 7.4, 12.25), (12.1, 14.4, 12.4), "escrita")
w.cx((3.9, 8.2, 10.6), (12.1, 8.35, 12.4), "branca")

# ------------------------------------------------------------------ 14. Globo de estudo
g = bloco("globo_estudo", d=display(.75, 0), escala=1.05)
cil(g, 8, 8, 3.8, 0, 1, "mogno")
cil(g, 8, 8, 2.6, 1, 1.7, "mogno_claro")
cil(g, 8, 8, .8, 1.7, 3.6, "ouro")
EX = {"origin": [8, 9, 8], "axis": "z", "angle": -22.5}
for y0, y1, r in ((-4.6, -3.8, 2.4), (-3.8, -2.4, 3.7), (-2.4, 2.4, 4.6), (2.4, 3.8, 3.7), (3.8, 4.6, 2.4)):
    cil(g, 8, 8, r, 9 + y0, 9 + y1, "mundo", rot=EX)
for q0, q1 in (((7.6, 3.2), (8.4, 4.4)), ((7.6, 13.6), (8.4, 14.8))):
    g.cx((q0[0], q0[1], 7.6), (q1[0], q1[1], 8.4), "ouro", rot=EX)
for q0, q1 in (((8, 3), (10.6, 3.7)), ((10.6, 3.6), (12.6, 4.4)), ((12.4, 4.4), (13.2, 6.4)), ((13.2, 6.4), (13.9, 11.6)), ((12.4, 11.6), (13.2, 13.6)), ((10.6, 13.6), (12.6, 14.4)), ((8, 14.3), (10.6, 15))):
    g.cx((q0[0], q0[1], 7.55), (q1[0], q1[1], 8.45), "ouro", rot=EX)     # meridiano de latão

# ------------------------------------------------------------------ 15. Mural do Evangelho (encosta na parede ao sul)
u = bloco("mural_evangelho")
u.cx((1, 1, 15), (15, 15, 16), "banco")
moldura(u, .5, .5, 15.5, 15.5, 14.2, 16, 1.2, "mogno")
FR = placa("letreiro_caridade", 48, 34, (247, 241, 222), (92, 54, 32), ["FORA DA", "CARIDADE", "NÃO HÁ", "SALVAÇÃO"], (214, 164, 54))
u.cx((2, 6.1, 14.7), (14, 14.3, 15), "papel_carta", faces={"north": FR})
u.cx((2.4, 1.7, 12.2), (13.6, 2.3, 15), "mogno_claro")                    # prateleira com o Evangelho aberto e flores
u.cx((5, 2.3, 13), (11, 2.7, 14.6), "mogno")
EV = {"origin": [8, 2.7, 13.6], "axis": "x", "angle": 22.5}
u.cx((4.8, 2.7, 13.4), (11.2, 5.9, 13.7), "livro_b", rot=EV)
u.cx((5.1, 2.9, 13), (7.95, 5.7, 13.4), "escrita", rot=EV)
u.cx((8.05, 2.9, 13), (10.9, 5.7, 13.4), "escrita", rot=EV)
u.cx((7.85, 2.8, 12.95), (8.15, 5.8, 13.4), "fita", rot=EV)
for x, cor in ((2.8, "rosa"), (11.8, "petala")):
    u.cx((x, 2.3, 12.9), (x + 1.4, 3.9, 14.3), "louca")
    u.cx((x + .5, 3.9, 13.4), (x + .9, 5.2, 13.8), "folha")
    u.cx((x - .1, 5.1, 12.9), (x + 1.5, 6.3, 14.3), cor)
    u.cx((x + .4, 5.4, 12.75), (x + 1, 6, 12.95), "ouro")

# ------------------------------------------------------------------ Dados: nomes, dicas, receitas
# id: (pt, en, dica pt, dica en, ferramenta)
NOVOS = {
    "banco_centro": ("Banco do Salão", "Meeting Hall Bench", "Banco do salão de palestras. Clique com a mão vazia para sentar; agache para levantar.",
                     "Bench for the lecture hall. Click with an empty hand to sit; sneak to stand up.", "axe"),
    "cadeira_estudo": ("Cadeira de Estudo", "Study Chair", "Para o grupo de estudo. Clique com a mão vazia para sentar; agache para levantar.",
                       "For the study group. Click with an empty hand to sit; sneak to stand up.", "axe"),
    "maca_passe": ("Cadeira de Passe", "Passe Chair", "Para a sala de passes. Clique com a mão vazia para sentar. O passe não substitui o médico.",
                   "For the passe room. Click with an empty hand to sit. Passe does not replace a doctor.", "axe"),
    "filtro_barro": ("Filtro de Barro", "Clay Water Filter", "Água fresca: use uma garrafa vazia nele para enchê-la com água comum.",
                     "Fresh water: use an empty bottle on it to fill it with plain water.", "pickaxe"),
    "luminaria_mesa": ("Luminária de Mesa", "Desk Lamp", "Ilumina a mesa de leitura e impede monstros de surgirem por perto.",
                       "Lights the reading table and keeps monsters from spawning nearby.", "pickaxe"),
    "vaso_flores": ("Vaso de Flores", "Flower Vase", "Enfeite para alegrar o ambiente. Clique nele para ler uma explicação.",
                    "A cheerful decoration. Click it to read a short note.", None),
    "maquina_escrever": ("Máquina de Escrever", "Typewriter", "Decoração de escritório: lembra o cuidado de revisar cada texto. Clique para ler.",
                         "Office decoration: a reminder to review every text with care. Click to read.", "pickaxe"),
    "globo_estudo": ("Globo de Estudo", "Study Globe", "Decoração para a sala de estudos. Clique para ler sobre os mundos habitados.",
                     "Decoration for the study room. Click to read about the inhabited worlds.", "axe"),
    "mural_evangelho": ("Mural do Evangelho", "Gospel Wall Board", "Coloque encostado na parede. Clique para ler sobre a caridade e o Evangelho no Lar.",
                        "Place it against a wall. Click to read about charity and Gospel at Home.", "axe"),
}
ITENS_NOVOS = {
    "pao_caseiro": ("Pão Caseiro", "Homemade Bread", "Comida e doação: coma ou deixe na Caixa de Doações.", "Food and donation: eat it or leave it in the Donation Box."),
    "kit_higiene": ("Kit de Higiene", "Hygiene Kit", "Doação: sabonete, toalha e escova. Deixe na Caixa de Doações.",
                    "Donation: soap, towel and brush. Leave it in the Donation Box."),
    "flor_gratidao": ("Flor da Gratidão", "Gratitude Flower", "Use para fazer uma prece de agradecimento. Perto de uma jarra, ajuda a fluidificar a água.",
                      "Use it to say a prayer of thanks. Near a water jug, it helps fluidify the water."),
}
# Itens que já existiam e não diziam para que servem
DICAS_ANTIGAS = {
    "agasalho": ("Doação para quem passa frio. Deixe na Caixa de Doações.", "Donation for people in the cold. Leave it in the Donation Box."),
    "sopa_fraterna": ("Comida e doação: tome ou deixe na Caixa de Doações.", "Food and donation: eat it or leave it in the Donation Box."),
    "cesta_basica": ("Comida e doação: a que mais ajuda na campanha fraterna.", "Food and donation: the most helpful one."),
    "mesa_mediunica": ("Mesa da reunião mediúnica. Clique com a mão vazia para ler.", "Table for the mediumship meeting. Click with an empty hand to read."),
    "tribuna": ("Para as palestras do Centro. Quem fala fica do lado do livro.", "For lectures at the Center. The speaker stands on the book side."),
    "jarra_agua": ("Clique com a mão vazia para orar e com uma garrafa vazia para enchê-la.", "Click with an empty hand to pray, or with an empty bottle to fill it."),
    "livro_1857_atril": ("A 1ª edição, de 1857, aberta para estudo. Clique para ler.", "The first edition, 1857, open for study. Click to read."),
    "quadro_avisos": ("Clique para ver a agenda do Centro Espírita.", "Click to see the Spiritist Center's schedule."),
    "caixa_doacoes": ("Clique com uma doação na mão (sopa, pão, cesta, agasalho ou kit) para ajudar a campanha.",
                      "Click with a donation in hand (soup, bread, basket, sweater or kit) to help the campaign."),
}
P, S, LAJE = "#minecraft:planks", "minecraft:stick", "#minecraft:wooden_slabs"
FORMA = {  # id: (padrão, chave, quantidade)
    "banco_centro": (["LLL", "PPP", "S S"], {"L": LAJE, "P": P, "S": S}, 2),
    "cadeira_estudo": (["P ", "PW", "SS"], {"P": P, "W": "#minecraft:wool", "S": S}, 1),
    "maca_passe": (["W ", "WW", "PP"], {"W": "#minecraft:wool", "P": P}, 1),
    "filtro_barro": ([" L ", "BCB", "BBB"], {"L": LAJE, "B": "minecraft:brick", "C": ["minecraft:charcoal", "minecraft:coal"]}, 1),
    "luminaria_mesa": (["GTG", " N ", "NNN"], {"G": "minecraft:glass_pane", "T": "minecraft:torch", "N": "minecraft:gold_nugget"}, 1),
    "vaso_flores": (["FFF", "B B", " B "], {"F": "#minecraft:small_flowers", "B": "minecraft:brick"}, 1),
    "maquina_escrever": ([" A ", "NBN", "III"], {"A": "minecraft:paper", "N": "minecraft:iron_nugget", "B": "#minecraft:wooden_buttons", "I": "minecraft:iron_ingot"}, 1),
    "globo_estudo": ([" G ", "NWN", " P "], {"G": "minecraft:green_dye", "N": "minecraft:gold_nugget", "W": "minecraft:blue_wool", "P": P}, 1),
    "mural_evangelho": (["PPP", "ABA", "PPP"], {"P": P, "A": "minecraft:paper", "B": "minecraft:book"}, 1),
}
SEM_FORMA = {
    "pao_caseiro": (["minecraft:wheat", "minecraft:wheat", "minecraft:wheat", "minecraft:sugar"], 2),
    "kit_higiene": (["minecraft:paper", "#minecraft:wool", "minecraft:bone_meal", S], 1),
    "flor_gratidao": (["#minecraft:small_flowers", "minecraft:paper", "minecraft:string"], 1),
}
# Blocos que já existiam: arquivo de modelo de cada um e ferramenta
ANTIGOS = {"mesa_mediunica": ("itens_mesa_mediunica", "axe"), "tribuna": ("itens_tribuna", "axe"), "jarra_agua": ("itens_jarra_agua", None),
           "caixa_doacoes": ("narrativa_caixa_doacoes", "axe"), "quadro_avisos": ("narrativa_quadro_avisos", "axe"), "livro_1857_atril": ("itens_livro_1857_atril", "axe")}


def gravar():
    moveis_icones.gerar(os.path.join(A, "textures", "item", "itens"))
    for i in ITENS_NOVOS:
        salvar(f"{A}/models/item/itens_{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/itens/{i}"}})
    base.gravar()
    for nome, m in MOVEIS.items():
        arq = ANTIGOS[nome][0] if nome in ANTIGOS else "itens_" + nome
        ref = f"{NS}:block/{arq}"
        salvar(f"{A}/models/block/{arq}.json", m.json())
        salvar(f"{A}/blockstates/{nome}.json", {"variants": {f"facing={l}": {"model": ref, **({"y": y} if y else {})} for l, y in
                                                             (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
        salvar(f"{A}/items/{nome}.json", {"model": {"type": "minecraft:model", "model": ref}})
    for b in NOVOS:
        salvar(f"{D}/loot_table/blocks/{b}.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{b}",
                                                   "pools": [{"rolls": 1.0, "conditions": [{"condition": "minecraft:survives_explosion"}],
                                                              "entries": [{"type": "minecraft:item", "name": f"{NS}:{b}"}]}]})
    for n, (pad, chave, q) in FORMA.items():
        salvar(f"{D}/recipe/itens_{n}.json", {"type": "minecraft:crafting_shaped", "category": "building", "key": chave, "pattern": pad,
                                              "result": {"id": f"{NS}:{n}", **({"count": q} if q > 1 else {})}})
    for n, (ing, q) in SEM_FORMA.items():
        salvar(f"{D}/recipe/itens_{n}.json", {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ing,
                                              "result": {"id": f"{NS}:{n}", **({"count": q} if q > 1 else {})}})
    for f in ("axe", "pickaxe"):
        ids = [n for n, d in NOVOS.items() if d[4] == f] + [n for n, d in ANTIGOS.items() if d[1] == f]
        salvar(f"{R}/data/minecraft/tags/block/mineable/{f}.json", {"replace": False, "values": [f"{NS}:{i}" for i in sorted(ids)]})
    for lingua, k in (("pt_br", 0), ("en_us", 1)):
        arq = f"{R}/assets/espiritismo_itens/lang/{lingua}.json"
        lang = json.load(open(arq, encoding="utf-8"))
        for i, d in NOVOS.items():
            lang[f"block.{NS}.{i}"], lang[f"tooltip.{NS}.{i}"] = d[k], d[2 + k]
        for i, d in ITENS_NOVOS.items():
            lang[f"item.{NS}.{i}"], lang[f"tooltip.{NS}.{i}"] = d[k], d[2 + k]
        for i, d in DICAS_ANTIGAS.items():
            lang[f"tooltip.{NS}.{i}"] = d[k]
        salvar(arq, lang)


def conferir():
    """Todas as referências de textura/modelo existem? Cotas e UV dentro do permitido?"""
    erros = []
    for m in list(base.MODELOS.values()) + list(MOVEIS.values()):
        for e in m.el:
            if not all(-16 <= q <= 32 for q in e["from"] + e["to"]) or not all(p <= q for p, q in zip(e["from"], e["to"])):
                erros.append((m.nome, "cota", e["from"], e["to"]))
            for fc in e["faces"].values():
                if not all(0 <= q <= 16 for q in fc["uv"]):
                    erros.append((m.nome, "uv", fc["uv"]))
    existe = lambda ref, pasta, ext: not ref.startswith(NS) or os.path.exists(f"{A}/{pasta}/{ref.split(':')[1]}{ext}")

    def refs(o, chave=None):
        if isinstance(o, dict):
            for k, v in o.items():
                yield from refs(v, k)
        elif isinstance(o, list):
            for v in o:
                yield from refs(v, chave)
        elif isinstance(o, str):
            yield chave, o
    for pasta in ("items", "blockstates", "models"):
        for raiz, _, arqs in os.walk(f"{A}/{pasta}"):
            for q in arqs:
                if q.endswith(".json"):
                    o = json.load(open(os.path.join(raiz, q), encoding="utf-8"))
                    for k, v in refs(o.get("textures", {}) if pasta == "models" else o):
                        if pasta == "models" and ":" in v and not existe(v, "textures", ".png"):
                            erros.append((q, "textura", v))
                        if pasta != "models" and k == "model" and not existe(v, "models", ".json"):
                            erros.append((q, "modelo", v))
                    if pasta == "models" and str(o.get("parent", "")).startswith(NS) and not existe(o["parent"], "models", ".json"):
                        erros.append((q, "parent", o["parent"]))
    return erros


if __name__ == "__main__":
    gravar()
    erros = conferir()
    print(len(MOVEIS), "blocos;", {n: len(m.el) for n, m in MOVEIS.items()})
    print("referências quebradas:", erros or "nenhuma")
    if len(sys.argv) > 1:
        novos = {n: base.MODELOS[n] for n in ("agasalho", "cartao_acolhimento", "marcador_pagina", "pao_caseiro", "kit_higiene", "flor_gratidao")}
        base.previa(sys.argv[1], {**novos, **MOVEIS}, W=6, S=300)
