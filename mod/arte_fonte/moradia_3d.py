"""Móveis da casa em 3D: fogão, geladeira, guarda-roupa, pia, chuveiro, televisão (com programas), sofá que emenda, poltrona, cama de casal,
mesa que emenda, estante, luminária de pé, rádio, berço, tapete, quadro, criado-mudo, placa de imóvel e chave.
Gera texturas, modelos, blockstates, itens, loot, receitas, etiquetas e traduções (assets/espiritismo_lares).

Uso (na pasta do workspace):  python arte_fonte/moradia_3d.py [previa.png]
A frente dos blocos é o NORTE. Os programas da televisão são desenho próprio, sem emissora nem marca.
"""
import json
import math
import os
import sys

from PIL import Image, ImageDraw

import modelos_3d as base
from modelos_3d import A, NS, M, material, mult, salvar, canelado, trama, veio, trico, lombadas
from cidade_3d import mostra, TX, R, D, TUDO

BL = {}


def capitone(x, y, c):
    return mult(c, .72 if (x % 8, y % 8) in ((3, 3), (7, 7)) else .9 if (x + y) % 8 == 7 or (x - y) % 8 == 0 else 1.04)


def tecido(x, y, c):
    return mult(c, 1.04 if (x + y) % 2 else .95)


def azulejo(x, y, c):
    return mult(c, .86 if x % 8 == 7 or y % 8 == 7 else 1.03 if (x // 8 + y // 8) % 2 else 1)


def retalho(x, y, c):
    cores = [(196, 92, 78), (238, 214, 160), (92, 138, 150), (232, 158, 92), (150, 176, 120), (240, 232, 214)]
    i, j = x // 4, y // 4
    b = cores[(i * 2 + j * 3) % 6]
    return mult(b, .82 if x % 4 == 3 or y % 4 == 3 else 1.07 if (x % 4 + y % 4) % 3 == 0 else 1)


def palhinha(x, y, c):
    return mult(c, .74 if (x + y) % 4 == 0 or (x - y) % 4 == 0 else 1.05)


def tapete(x, y, c):
    d = max(abs(x - 7.5), abs(y - 7.5))
    l = abs(x - 7.5) + abs(y - 7.5)
    if d > 7:
        return (120, 52, 48)
    if 5.5 < d < 6.6:
        return (232, 206, 150)
    if l < 3:
        return (232, 206, 150)
    if l < 5:
        return (70, 104, 120)
    return mult((168, 72, 62), .93 if (x + y) % 2 else 1.02)


for n, cor, v, d in [
    ("branco", (238, 240, 240), 2, None), ("cinza", (196, 202, 206), 3, None), ("grafite", (52, 55, 62), 3, None), ("puxador", (150, 156, 162), 3, None),
    ("forno", (28, 28, 32), 2, None), ("boca", (30, 30, 33), 3, None), ("azul_retro", (118, 176, 184), 3, None), ("azul_claro", (146, 200, 206), 3, None),
    ("dentro_frio", (226, 240, 246), 2, None), ("luz_fria", (240, 250, 255), 2, None), ("imbuia", (126, 80, 48), 5, veio), ("imbuia_clara", (166, 114, 70), 5, veio), ("imbuia_escura", (88, 54, 33), 4, veio),
    ("espelho", (196, 220, 230), 2, lambda x, y, c: mult(c, 1.12 if (x + y) % 11 in (0, 1) else 1)), ("marmore", (232, 230, 226), 3, lambda x, y, c: mult(c, .9 if (x * 3 + y * 5) % 17 == 0 else 1)),
    ("azulejo", (214, 234, 238), 2, azulejo), ("sofa", (74, 112, 118), 3, tecido), ("sofa_claro", (98, 140, 144), 4, capitone), ("almofada", (232, 178, 84), 4, trico), ("almofada_2", (206, 104, 82), 4, trico),
    ("poltrona", (188, 108, 70), 4, capitone), ("poltrona_escura", (152, 82, 52), 3, tecido), ("retalhos", (255, 255, 255), 3, retalho), ("fronha", (250, 248, 242), 2, None), ("fronha_flor", (246, 222, 214), 3, lambda x, y, c: (222, 130, 120) if (x % 5, y % 5) in ((1, 1), (3, 3)) else c),
    ("palhinha", (214, 182, 126), 3, palhinha), ("cupula", (250, 228, 178), 3, canelado), ("cupula_apagada", (206, 190, 160), 3, canelado), ("latao", (196, 156, 80), 5, None),
    ("radio_tecido", (206, 186, 146), 4, trama), ("berco", (244, 238, 224), 3, None), ("manta_bebe", (174, 212, 226), 4, trico), ("urso", (176, 124, 78), 6, trico),
    ("tapete", (168, 72, 62), 3, tapete), ("franja", (236, 218, 180), 4, canelado), ("agua_chuveiro", (150, 206, 236), 4, None), ("placa_verde", (38, 122, 92), 3, None), ("chave", (214, 170, 72), 5, None),
    ("chama_gas", (96, 160, 255), 6, None), ("panela", (190, 58, 48), 4, None), ("porta_retrato", (120, 170, 200), 4, None), ("planta", (86, 148, 78), 9, None)]:
    material("lar_" + n, cor, v, d)


# ------------------------------------------------------------------ Quadro, mostrador do rádio e placa
def gravar_png(im, nome):
    im.save(os.path.join(TX, nome + ".png"))


def quadro():
    im = Image.new("RGBA", (32, 32))
    d = ImageDraw.Draw(im)
    for y in range(32):
        k = y / 20
        d.line((0, y, 31, y), fill=(int(250 - 40 * k), int(196 - 10 * k), int(130 + 60 * k), 255))
    d.ellipse((19, 6, 26, 13), fill=(255, 238, 180, 255))
    d.polygon([(0, 20), (8, 10), (15, 18), (22, 12), (31, 21), (31, 24), (0, 24)], fill=(104, 124, 150, 255))
    d.rectangle((0, 21, 31, 31), fill=(92, 140, 96, 255))
    d.polygon([(12, 31), (15, 21), (17, 21), (23, 31)], fill=(214, 184, 134, 255))
    d.rectangle((5, 18, 11, 23), fill=(244, 236, 220, 255))
    d.polygon([(4, 18), (8, 14), (12, 18)], fill=(178, 82, 60, 255))
    d.rectangle((7, 20, 8, 23), fill=(96, 62, 40, 255))
    for x, y in ((3, 27), (6, 29), (26, 26), (28, 29), (24, 29)):
        im.putpixel((x, y), (240, 130, 140, 255))
    gravar_png(im, "lar_quadro")


quadro()
im = Image.new("RGBA", (16, 16), (250, 236, 190, 255))
for x in range(1, 15, 2):
    for y in range(4, 8 if x % 4 == 1 else 6):
        im.putpixel((x, y), (110, 80, 50, 255))
for y in range(3, 13):
    im.putpixel((10, y), (206, 60, 44, 255))
gravar_png(im, "lar_mostrador")

FONTE = {"A": "25755", "B": "65656", "D": "65556", "E": "74647", "G": "34553", "I": "72227", "L": "44447", "N": "65555", "S": "34216", "U": "55557", "V": "55552", "À": "25755", "-": "00700", " ": "00000", "Ó": "75557", "O": "75557", "V": "55552"}


def escrever(d, s, x, y, cor, k=1):
    for ch in s:
        for j, l in enumerate(FONTE[ch]):
            for i in range(3):
                if int(l) >> (2 - i) & 1:
                    d.rectangle((x + i * k, y + j * k, x + i * k + k - 1, y + j * k + k - 1), fill=cor)
        if ch == "À":
            d.point((x, y - 2), fill=cor)
            d.point((x + 1, y - 1), fill=cor)
        x += 4 * k


im = Image.new("RGBA", (32, 32), (250, 247, 238, 255))
d = ImageDraw.Draw(im)
d.rectangle((0, 0, 31, 31), outline=(38, 122, 92, 255))
d.rectangle((0, 0, 31, 12), fill=(38, 122, 92, 255))
d.polygon([(10, 7), (16, 2), (22, 7)], fill=(250, 210, 110, 255))
d.rectangle((12, 7, 20, 11), fill=(250, 210, 110, 255))
d.rectangle((15, 8, 17, 11), fill=(38, 122, 92, 255))
escrever(d, "À VENDA", 2, 16, (190, 62, 44, 255))
escrever(d, "ALUGA", 6, 24, (38, 90, 130, 255))
gravar_png(im, "lar_placa")


# ------------------------------------------------------------------ Programas da televisão: 64 x 40, desenhados em quadros
def programa(nome, quadros, tempo, desenhar):
    folha = Image.new("RGBA", (64, 64 * quadros), (0, 0, 0, 255))
    for q in range(quadros):
        im = Image.new("RGBA", (64, 40))
        desenhar(ImageDraw.Draw(im), q, im)
        folha.paste(im, (0, 64 * q))
    gravar_png(folha, "lar_tv_" + nome)
    salvar(os.path.join(TX, f"lar_tv_{nome}.png.mcmeta"), {"animation": {"frametime": tempo}})


def pessoa(d, x, y, pele, cabelo, roupa, boca=False, vira=1):
    d.rectangle((x - 5, y + 8, x + 5, y + 24), fill=roupa)
    d.rectangle((x - 1, y + 6, x + 1, y + 9), fill=pele)
    d.ellipse((x - 4, y - 3, x + 4, y + 7), fill=pele)
    d.pieslice((x - 5, y - 5, x + 5, y + 5), 180, 360, fill=cabelo)
    d.rectangle((x - 5, y - 1, x - 4, y + 4), fill=cabelo)
    d.point((x + vira - 1, y + 1), fill=(30, 24, 24, 255))
    d.point((x + vira + 2, y + 1), fill=(30, 24, 24, 255))
    d.line((x + vira - 1, y + 5, x + vira + 1, y + 5), fill=(150, 50, 50, 255) if boca else (120, 70, 60, 255))
    if boca:
        d.line((x + vira - 1, y + 6, x + vira + 1, y + 6), fill=(90, 20, 30, 255))


PE1, PE2, PE3 = (150, 98, 66, 255), (222, 176, 140, 255), (98, 64, 46, 255)


def novela(d, q, im):
    d.rectangle((0, 0, 63, 39), fill=(214, 168, 128, 255))
    d.rectangle((24, 4, 39, 20), fill=(140, 196, 226, 255))
    d.line((31, 4, 31, 20), fill=(246, 240, 226, 255))
    d.rectangle((22, 2, 25, 24), fill=(172, 70, 74, 255))
    d.rectangle((38, 2, 41, 24), fill=(172, 70, 74, 255))
    d.rectangle((0, 32, 63, 39), fill=(122, 78, 50, 255))
    pessoa(d, 13 + (q in (2, 3)), 11, PE2, (70, 40, 26, 255), (196, 62, 92, 255), q in (0, 2), 2)
    pessoa(d, 50 - (q in (4, 5)), 11, PE1, (24, 20, 22, 255), (52, 92, 140, 255), q in (3, 5), -1)
    if q in (4, 5):
        for x, y in ((31, 24), (33, 24), (30, 25), (31, 25), (32, 25), (33, 25), (34, 25), (31, 26), (32, 26), (33, 26), (32, 27)):
            im.putpixel((x, y), (236, 70, 90, 255))


def futebol(d, q, im):
    for i in range(8):
        d.rectangle((i * 8, 8, i * 8 + 7, 39), fill=(64, 148, 70, 255) if i % 2 else (76, 164, 80, 255))
    d.rectangle((0, 0, 63, 8), fill=(120, 126, 140, 255))
    for i in range(60):
        im.putpixel((i * 7 % 64, i * 5 % 8), [(236, 210, 80, 255), (220, 80, 70, 255), (240, 240, 240, 255)][(i + q) % 3])
    d.rectangle((52, 14, 62, 30), outline=(250, 250, 250, 255))
    bx = [14, 22, 31, 41, 50, 57][q]
    by = [30, 27, 22, 19, 20, 22][q]
    for i, (x, y, c) in enumerate(((10 + q * 2, 20, (240, 206, 60, 255)), (30 + q, 24, (60, 90, 190, 255)), (24 + q * 3, 14, (240, 206, 60, 255)), (55, 18 + q % 2, (230, 110, 40, 255)))):
        d.rectangle((x, y, x + 3, y + 5), fill=c)
        d.rectangle((x + 1, y - 3, x + 2, y - 1), fill=PE1 if i % 2 else PE2)
        d.line((x + (q + i) % 2, y + 6, x + (q + i) % 2, y + 8), fill=(250, 250, 250, 255))
        d.line((x + 3 - (q + i) % 2, y + 6, x + 3 - (q + i) % 2, y + 8), fill=(250, 250, 250, 255))
    d.rectangle((bx, by, bx + 1, by + 1), fill=(255, 255, 255, 255))
    d.rectangle((2, 2, 18, 7), fill=(20, 30, 50, 255))
    for x in (4, 5, 9, 14, 15):
        d.line((x, 3, x, 5), fill=(250, 240, 200, 255))


def jornal(d, q, im):
    for y in range(40):
        d.line((0, y, 63, y), fill=(24, 46 + y, 92 + y, 255))
    d.rectangle((36, 4, 60, 20), fill=(90, 160, 196, 255), outline=(230, 240, 246, 255))
    for i, h in enumerate((5, 9, 7, 12, 10)):
        d.rectangle((39 + i * 4, 18 - h + (q + i) % 2, 41 + i * 4, 18), fill=(246, 212, 110, 255) if i % 2 else (240, 246, 250, 255))
    pessoa(d, 18, 9, PE3, (20, 16, 18, 255), (60, 62, 76, 255), q % 2 == 0)
    d.line((18, 18, 18, 26), fill=(214, 70, 60, 255))
    d.rectangle((0, 28, 63, 39), fill=(236, 240, 244, 255))
    d.rectangle((0, 32, 63, 37), fill=(180, 44, 40, 255))
    for x in range(-(q * 3), 64, 9):
        d.line((x, 34, x + 5, 34), fill=(255, 255, 255, 255))
        d.line((x, 35, x + 3, 35), fill=(255, 255, 255, 255))


def desenho(d, q, im):
    d.rectangle((0, 0, 63, 39), fill=(126, 208, 240, 255))
    d.ellipse((46, 3, 57, 14), fill=(255, 226, 90, 255))
    d.ellipse((-10, 26, 40, 60), fill=(126, 200, 96, 255))
    d.ellipse((26, 28, 80, 62), fill=(98, 178, 84, 255))
    for x in (8 - q, 38 - q):
        d.ellipse((x, 6, x + 12, 11), fill=(255, 255, 255, 255))
    x, y = 10 + q * 7, 24 - [0, 5, 7, 5, 0, 4][q]
    d.ellipse((x - 5, y - 4, x + 6, y + 6), fill=(236, 150, 70, 255))
    d.ellipse((x + 2, y - 10, x + 10, y - 2), fill=(236, 150, 70, 255))
    d.polygon([(x + 3, y - 9), (x + 3, y - 14), (x + 6, y - 10)], fill=(204, 112, 44, 255))
    d.polygon([(x + 7, y - 10), (x + 10, y - 14), (x + 10, y - 8)], fill=(204, 112, 44, 255))
    d.point((x + 7, y - 7), fill=(20, 20, 20, 255))
    d.line((x - 5, y, x - 9, y - 4 - q % 2 * 3), fill=(204, 112, 44, 255), width=2)
    for k in (-3, 4):
        d.line((x + k, y + 6, x + k + (1 if q % 2 else -1), y + 9), fill=(204, 112, 44, 255))
    d.rectangle((52, 24 - q % 2, 54, 30), fill=(250, 250, 250, 255))
    d.ellipse((49, 20 - q % 2, 57, 26 - q % 2), fill=(232, 70, 76, 255))


def cozinha(d, q, im):
    d.rectangle((0, 0, 63, 39), fill=(246, 226, 180, 255))
    for x in range(0, 64, 8):
        d.line((x, 0, x, 25), fill=(230, 204, 152, 255))
    for y in range(0, 26, 8):
        d.line((0, y, 63, y), fill=(230, 204, 152, 255))
    pessoa(d, 20, 9, PE1, (250, 250, 250, 255), (250, 250, 250, 255), q % 3 == 0)
    d.rectangle((14, 1, 26, 6), fill=(255, 255, 255, 255))
    d.rectangle((0, 28, 63, 39), fill=(150, 98, 62, 255))
    d.rectangle((36, 20, 52, 28), fill=(196, 58, 48, 255))
    d.rectangle((34, 19, 54, 20), fill=(150, 40, 34, 255))
    d.line((26, 20, 40 + [0, 3, 6, 3, 0, 2][q], 15), fill=PE1, width=2)
    d.line((40 + [0, 3, 6, 3, 0, 2][q], 12, 42 + [0, 3, 6, 3, 0, 2][q], 20), fill=(120, 78, 44, 255), width=2)
    for i in range(3):
        d.arc((38 + i * 5, 4 + (q + i) % 3 * 2, 43 + i * 5, 12 + (q + i) % 3 * 2), 90, 270, fill=(255, 255, 255, 255))


programa("novela", 6, 14, novela)
programa("futebol", 6, 7, futebol)
programa("jornal", 4, 10, jornal)
programa("desenho", 6, 6, desenho)
programa("culinaria", 6, 9, cozinha)
CANAIS = ("desligada", "novela", "futebol", "jornal", "desenho", "culinaria")


def peca(nome, **k):
    m = M("lar_" + nome, display=k.pop("d", None) or mostra(), bloco=True, **k)
    del base.MODELOS["lar_" + nome]
    BL[nome] = m
    c0 = m.cx
    m.cx = lambda a, b, t, faces=None, **z: c0(a, b, L(t), faces={l: L(v) for l, v in faces.items()} if faces else None, **z)
    return m


def L(t):
    """Material desta área: nome curto sem o prefixo."""
    if isinstance(t, tuple):
        return (L(t[0]), t[1])
    return "lar_" + t if os.path.exists(os.path.join(TX, "lar_" + t + ".png")) else t


# ------------------------------------------------------------------ Fogão
for aceso in (False, True):
    m = peca("fogao" + ("_aceso" if aceso else ""), d=mostra(.62, 0, 205))
    m.cx((.5, 1, 1.5), (15.5, 14, 15.5), "branco")
    m.cx((1.2, 0, 2.4), (14.8, 1, 15), "grafite")
    m.cx((.3, 14, 1.2), (15.7, 14.8, 15.6), "cinza")
    m.cx((.8, 14.8, 14.6), (15.2, 20, 15.4), "cinza")
    m.cx((2, 3.4, 1.1), (14, 10.4, 1.5), "grafite")
    m.cx((3.2, 4.6, .95), (12.8, 9, 1.1), "luz" if aceso else "forno", luz=9 if aceso else 0)
    m.cx((3, 9.7, .2), (13, 10.2, .7), "puxador")
    for x in (3.2, 12.2):
        m.cx((x, 9.7, .7), (x + .6, 10.2, 1.1), "puxador")
    for i in range(5):
        x = 2.3 + i * 2.5
        m.cx((x, 11.6, .7), (x + 1.4, 13, 1.5), "grafite")
        m.cx((x + .5, 12.3, .6), (x + .9, 13, .7), "vermelho_fogo" if aceso and i < 2 else "branco")
    for i, (x, z) in enumerate(((1.6, 2.6), (9.2, 2.6), (1.6, 8.8), (9.2, 8.8))):
        m.cx((x + 1.3, 14.8, z + 1.3), (x + 3.9, 15.2, z + 3.9), "boca")
        if aceso and i in (1, 2):
            m.cx((x + 1.1, 15.15, z + 1.1), (x + 4.1, 15.45, z + 4.1), "chama_gas", luz=12)
        for a in (.4, 4.3):
            m.cx((x + a, 14.8, z + .3), (x + a + .5, 15.7, z + 4.9), "boca")
        m.cx((x + .3, 15.2, z + 2.35), (x + 4.9, 15.7, z + 2.85), "boca")
    m.cx((2.4, 15.7, 9.6), (6, 18.4, 13.2), "panela")
    m.cx((2.2, 18.4, 9.4), (6.2, 18.9, 13.4), "panela")
    m.cx((3.8, 18.9, 11), (4.6, 19.6, 11.8), "grafite")
    m.cx((1.5, 17.2, 11), (2.4, 17.8, 11.8), "grafite")
    m.cx((6, 17.2, 11), (6.9, 17.8, 11.8), "grafite")

# ------------------------------------------------------------------ Geladeira de cantos claros
for aberta in (False, True):
    m = peca("geladeira" + ("_aberta" if aberta else ""), d=mostra(.4, -2, 205), escala=.72)
    m.cx((1, 0, 3.6), (15, 1.2, 15), "grafite")
    m.cx((1, 1.2, 14), (15, 30, 15), "azul_retro")
    m.cx((1, 1.2, 3.4), (2, 30, 14), "azul_retro")
    m.cx((14, 1.2, 3.4), (15, 30, 14), "azul_retro")
    m.cx((1.2, 30, 3.6), (14.8, 30.8, 14.8), "azul_claro")
    m.cx((2, 1.2, 3.4), (14, 2.2, 14), "azul_retro")
    m.cx((2, 20.6, 3.4), (14, 21.6, 14), "azul_retro")
    m.cx((2, 29, 3.4), (14, 30, 14), "azul_retro")
    m.cx((1, 21, 1.6), (15, 30.2, 3.4), "azul_claro")
    m.cx((13, 22, .9), (13.7, 26, 1.6), "puxador")
    m.cx((4.6, 27, 1.4), (8.4, 28.2, 1.6), "puxador")
    if aberta:
        m.cx((2, 2.2, 13.4), (14, 20.6, 14), "dentro_frio", luz=8)
        for y in (7, 12, 17):
            m.cx((2, y, 4.4), (14, y + .4, 13.4), "luz_fria", luz=6)
        m.cx((3, 7.4, 7), (5.4, 11, 9.4), "branco")
        m.cx((3.4, 11, 7.4), (5, 12, 9), "azul_retro")
        m.cx((7, 7.4, 6), (9.6, 9.8, 8.6), "maca")
        m.cx((10.4, 7.4, 8), (13, 10, 10.6), "folha")
        m.cx((3, 12.4, 6), (7.4, 14.4, 10), "miolo")
        m.cx((9, 12.4, 7), (12.4, 15.4, 10.4), "panela")
        m.cx((3, 2.2, 5), (13, 5.4, 12), "folha")
        m.cx((4, 17.4, 7), (11, 18.6, 11), "cenoura")
        m.cx((-.8, 1.4, -10.2), (1, 20.4, 3.4), "azul_claro", faces={"east": "dentro_frio"})
        m.cx((1, 5, -8.6), (2.2, 6.2, 1.8), "luz_fria")
        m.cx((1, 6.2, -7.6), (2, 10, -5), "branco")
        m.cx((1, 6.2, -3), (2, 9, -1), "miolo")
    else:
        m.cx((1, 1.4, 1.6), (15, 20.4, 3.4), "azul_claro")
        m.cx((13, 13, .9), (13.7, 19, 1.6), "puxador")
        m.cx((4, 15, 1.4), (6.4, 17.4, 1.6), "nota_amarela", so=("north", "up", "down", "east", "west"))
        m.cx((7.4, 13.4, 1.4), (9.4, 15.6, 1.6), "nota_azul", so=("north", "up", "down", "east", "west"))
        m.cx((4.9, 17, 1.2), (5.5, 17.6, 1.4), "vermelho_fogo")

# ------------------------------------------------------------------ Guarda-roupa com espelho
for aberta in (False, True):
    m = peca("armario_roupa" + ("_aberto" if aberta else ""), d=mostra(.4, -2, 205), escala=.72)
    for x in (1, 13):
        for z in (3.4, 13):
            m.cx((x, 0, z), (x + 2, 1.6, z + 2), "imbuia_escura")
    m.cx((0, 1.6, 14), (16, 29, 15.4), "imbuia_escura")
    m.cx((0, 1.6, 3), (1, 29, 14), "imbuia")
    m.cx((15, 1.6, 3), (16, 29, 14), "imbuia")
    m.cx((1, 1.6, 3), (15, 2.6, 14), "imbuia")
    m.cx((-.4, 29, 2), (16.4, 30.4, 15.6), "imbuia_escura")
    m.cx((3, 30.4, 3), (13, 31.4, 15), "imbuia")
    m.cx((1, 2.6, 2.6), (15, 7, 3.4), "imbuia_clara")
    for x in (4.4, 10.8):
        m.cx((x, 4.4, 2), (x + .8, 5.2, 2.6), "latao")
    if aberta:
        m.cx((1, 7, 3.4), (15, 7.6, 14), "imbuia_clara")
        m.cx((1, 26, 8), (15, 26.6, 8.6), "latao")
        for i, t in enumerate(("sofa", "almofada", "almofada_2", "fronha", "la_azul", "poltrona")):
            m.cx((1.8 + i * 2.1, 13 - i % 3 * 1.6, 5), (3.2 + i * 2.1, 25.6, 12), t)
            m.cx((2.3 + i * 2.1, 25.6, 8), (2.7 + i * 2.1, 26.8, 8.6), "puxador")
        m.cx((2, 7.6, 5), (6, 9.4, 11), "fronha")
        for x0, x1 in ((-1, 0), (16, 17)):
            m.cx((x0, 7.2, -4), (x1, 28.8, 3), "imbuia_clara", faces={"east" if x0 < 0 else "west": ("espelho", TUDO)} if x0 > 0 else None)
    else:
        m.cx((.3, 7.2, 2.2), (7.8, 28.8, 3), "imbuia_clara")
        m.cx((8.2, 7.2, 2.2), (15.7, 28.8, 3), "imbuia_clara")
        m.cx((1.4, 9, 1.95), (6.8, 27.4, 2.2), "espelho", so=("north", "up", "down", "east", "west"))
        m.cx((9.4, 9, 1.95), (14.6, 17, 2.2), "imbuia", so=("north", "up", "down", "east", "west"))
        m.cx((9.4, 18.4, 1.95), (14.6, 27.4, 2.2), "imbuia", so=("north", "up", "down", "east", "west"))
        for x in (7.1, 8.4):
            m.cx((x, 16.4, 1.5), (x + .5, 19.4, 2.2), "latao")

# ------------------------------------------------------------------ Pia da cozinha
m = peca("pia_cozinha", d=mostra(.62, 0, 205))
m.cx((0, 1, 2.4), (16, 13.6, 16), "branco")
m.cx((.6, 0, 3.4), (15.4, 1, 16), "grafite")
for x in (.7, 8.3):
    m.cx((x, 1.8, 1.9), (x + 7, 12.8, 2.4), "azul_claro")
    m.cx((x + (5.6 if x < 5 else .8), 8.4, 1.4), (x + (6.2 if x < 5 else 1.4), 11.8, 1.9), "puxador")
m.cx((0, 13.6, 1.6), (16, 14.2, 16), "marmore")
for a, b in (((0, 14.2, 1.6), (16, 15, 4)), ((0, 14.2, 12), (16, 15, 16)), ((0, 14.2, 4), (2.6, 15, 12)), ((13.4, 14.2, 4), (16, 15, 12))):
    m.cx(a, b, "marmore")
m.cx((2.6, 14.2, 4), (13.4, 14.35, 12), "inox")
m.cx((7.3, 14.35, 7.3), (8.7, 14.45, 8.7), "grafite")
m.cx((7.5, 15, 12.8), (8.5, 19.6, 13.8), "aco_polido")
m.cx((7.5, 19, 8.6), (8.5, 19.8, 12.8), "aco_polido")
m.cx((7.6, 18, 8.6), (8.4, 19, 9.4), "aco_polido")
for x in (5.4, 9.6):
    m.cx((x, 15, 13), (x + 1, 16.4, 14), "aco_polido")
m.cx((1, 15, 13), (2.6, 18, 14.6), "verde_agua")
m.cx((13, 15, 5.4), (15, 15.8, 8.4), "almofada")

# ------------------------------------------------------------------ Chuveiro com box
for ligado in (False, True):
    m = peca("chuveiro" + ("_ligado" if ligado else ""), d=mostra(.4, -3, 205), escala=.72, vidros=("lar_agua_chuveiro",) if False else ())
    m.cx((0, 0, 0), (16, 1, 16), "marmore")
    m.cx((0, 1, 0), (16, 2, 1), "marmore")
    m.cx((7, 1, 7), (9, 1.1, 9), "grafite")
    m.cx((0, 1, 15.2), (16, 31, 16), "azulejo")
    m.cx((7.4, 8, 14.4), (8.6, 29, 15.2), "aco_polido")
    m.cx((7.4, 28, 8), (8.6, 29, 14.4), "aco_polido")
    m.cx((5.4, 26.8, 5.6), (10.6, 28, 10.8), "aco_polido")
    m.cx((5.9, 26.5, 6.1), (10.1, 26.8, 10.3), "grafite")
    for x in (4.8, 9.8):
        m.cx((x, 12, 14), (x + 1.4, 13.4, 15.2), "aco_polido")
        m.cx((x + .5, 11.4, 13.7), (x + .9, 14, 14), "vermelho_fogo" if x < 6 else "estofado")
    m.cx((11.6, 14.4, 12.6), (15, 15, 15.2), "aco_polido")
    m.cx((12, 15, 13.2), (13.2, 18, 14.4), "verde_agua")
    m.cx((13.6, 15, 13.4), (14.6, 17.2, 14.4), "rosa")
    m.cx((1, 13, 14.4), (3.6, 20.6, 15.2), "almofada")
    m.cx((.6, 20.6, 14.2), (4, 21.2, 15.2), "aco_polido")
    if ligado:
        for i in range(9):
            x, z = 6.2 + i % 3 * 1.7, 6.4 + i // 3 * 1.7
            m.cx((x, 2 + i % 2, z), (x + .3, 26.5, z + .3), "agua_chuveiro")

# ------------------------------------------------------------------ Televisão no rack
for c in CANAIS:
    m = peca("televisao" + ("" if c == "desligada" else "_" + c), d=mostra(.56, -1, 205), escala=.85)
    m.cx((0, 2, 4), (16, 7, 15), "imbuia")
    m.cx((-.0, 7, 3.6), (16, 7.8, 15.2), "imbuia_clara")
    for x in (1, 13.4):
        for z in (4.6, 13):
            m.cx((x, 0, z), (x + 1.6, 2, z + 1.6), "imbuia_escura")
    m.cx((.8, 2.7, 3.7), (7.6, 6.3, 4), "imbuia_clara")
    m.cx((8.4, 2.7, 3.7), (15.2, 6.3, 4), "imbuia_clara")
    for x in (3.8, 11.4):
        m.cx((x, 4.2, 3.3), (x + .8, 4.9, 3.7), "latao")
    m.cx((4.6, 7.8, 8), (11.4, 8.3, 12), "grafite")
    m.cx((7, 8.3, 9.4), (9, 10, 10.6), "grafite")
    m.cx((-1, 9.4, 9), (17, 20.6, 10.4), "grafite")
    m.cx((-.4, 10.2, 8.9), (16.4, 20.1, 9), "forno" if c == "desligada" else "tv_" + c, faces={"north": ("forno" if c == "desligada" else "tv_" + c, [0, 0, 16, 10])}, luz=0 if c == "desligada" else 14, so=("north",))
    m.cx((15.6, 9.6, 8.9), (16.1, 9.9, 9), "vermelho_fogo" if c == "desligada" else "folha", luz=10, so=("north",))
    m.cx((1, 7.8, 5), (3.2, 8.4, 7), "grafite")


# ------------------------------------------------------------------ Sofá que emenda, com almofadas
def sofa(nome, oeste, leste, **k):
    m = peca(nome, d=mostra(.62, 0, 205), **k)
    x0, x1 = 2.6 if oeste else 0, 13.4 if leste else 16
    m.cx((x0, 2, 2.4), (x1, 5.6, 15), "sofa")
    m.cx((x0 + (.15 if oeste else 0), 5.6, 1.8), (x1 - (.15 if leste else 0), 8.6, 12), "sofa_claro")
    m.cx((x0, 5.6, 12), (x1, 16, 15.4), "sofa")
    m.cx((x0 + (.3 if oeste else 0), 8.6, 10.4), (x1 - (.3 if leste else 0), 15.2, 12.2), "sofa_claro", rot={"origin": [8, 8.6, 12], "axis": "x", "angle": -8})
    for lado, a, b in ((oeste, 0, 2.6), (leste, 13.4, 16)):
        if lado:
            m.cx((a, 2, 1.8), (b, 10.6, 15.2), "sofa")
            m.cx((a - .0, 10.6, 1.6), (b, 11.8, 15.2), "sofa_claro")
            for z in (2.4, 12.8):
                m.cx((a + .5, 0, z), (a + 2, 2, z + 1.6), "imbuia_escura")
    if oeste:
        m.cx((3, 8.6, 7.4), (8, 13.4, 9.2), "almofada", rot={"origin": [5.5, 8.6, 9], "axis": "x", "angle": -22.5})
    if leste and not oeste:
        m.cx((8, 8.6, 7.4), (13, 13.4, 9.2), "almofada_2", rot={"origin": [10.5, 8.6, 9], "axis": "x", "angle": -22.5})
    return m


sofa("sofa", True, True)
sofa("sofa_esquerda", True, False)
sofa("sofa_direita", False, True)
sofa("sofa_meio", False, False)

# ------------------------------------------------------------------ Poltrona
m = peca("poltrona", d=mostra(.62, -1, 205))
for x in (2, 12.6):
    for z in (2.6, 12.4):
        m.cx((x, 0, z), (x + 1.4, 3, z + 1.4), "imbuia_escura")
m.cx((1.6, 3, 2.2), (14.4, 6, 14.6), "poltrona_escura")
m.cx((3, 6, 1.8), (13, 8.6, 11.8), "poltrona")
m.cx((2, 6, 11.4), (14, 19, 14.8), "poltrona_escura")
m.cx((3, 8.6, 10.2), (13, 18, 11.8), "poltrona", rot={"origin": [8, 8.6, 11.8], "axis": "x", "angle": -8})
for x in (.8, 12.8):
    m.cx((x, 4, 2.2), (x + 2.4, 11, 12.6), "poltrona_escura")
    m.cx((x - .2, 11, 1.8), (x + 2.6, 12, 13), "poltrona")
for x in (.9, 12.7):
    m.cx((x, 12, 9.8), (x + 2.4, 17.4, 14.4), "poltrona_escura")
m.cx((4.4, 8.6, 6.6), (11.6, 13, 8.6), "fronha_flor", rot={"origin": [8, 8.6, 8.6], "axis": "x", "angle": -22.5})

# ------------------------------------------------------------------ Cama de casal (pé e cabeceira). A cabeça aponta para o norte, como FACING.
p = peca("cama_casal_pe", d=mostra(.5))
c = peca("cama_casal_cabeceira", d=mostra(.5))
p.cx((0, 3, 0), (16, 6, 15), "imbuia")
p.cx((0, 0, 14), (16, 9.4, 16), "imbuia_escura")
p.cx((-.4, 9.4, 13.6), (16.4, 10.4, 16), "imbuia")
p.cx((.4, 6, 0), (15.6, 8.6, 14), "fronha")
p.cx((-.1, 5, 0), (16.1, 9.2, 13.8), "retalhos")
c.cx((0, 3, 2), (16, 6, 16), "imbuia")
c.cx((0, 0, 0), (16, 17, 2), "imbuia_escura")
c.cx((1.4, 7, 2), (14.6, 15.4, 2.4), "palhinha")
c.cx((-.4, 17, 0), (16.4, 18.2, 2.4), "imbuia")
c.cx((.4, 6, 2), (15.6, 8.6, 16), "fronha")
c.cx((-.1, 5, 9), (16.1, 9.2, 16), "retalhos")
c.cx((-.15, 8.4, 7.4), (16.15, 9.6, 9.6), "fronha")
c.cx((1, 8.6, 2.8), (7.6, 10.8, 7), "fronha_flor")
c.cx((8.4, 8.6, 2.8), (15, 10.8, 7), "fronha_flor")
inteira = peca("cama_casal", d=mostra(.36, -1, 200), escala=.62)
for parte, dz in ((c, -8), (p, 8)):
    for e in parte.el:
        n = json.loads(json.dumps(e))
        n["from"][2] += dz
        n["to"][2] += dz
        for fc in n["faces"].values():
            fc.pop("cullface", None)
        inteira.el.append(n)
    inteira.tex.update(parte.tex)

# ------------------------------------------------------------------ Mesa que emenda: tampo e quatro pés separados
t = peca("mesa_tampo")
t.cx((0, 13.6, 0), (16, 15.2, 16), "imbuia_clara")
t.cx((0, 12.6, 0), (16, 13.6, 16), "imbuia")
s = peca("mesa_pe")            # canto noroeste; os outros giram
s.cx((.8, 0, .8), (3, 12.6, 3), "imbuia_escura")
m = peca("mesa_jantar", d=mostra())
m.cx((0, 13.6, 0), (16, 15.2, 16), "imbuia_clara")
m.cx((0, 12.6, 0), (16, 13.6, 16), "imbuia")
for x in (.8, 13):
    for z in (.8, 13):
        m.cx((x, 0, z), (x + 2.2, 12.6, z + 2.2), "imbuia_escura")

# ------------------------------------------------------------------ Estante da sala
m = peca("estante_sala", d=mostra(.4, -2, 205), escala=.72)
for x in (0, 15):
    m.cx((x, 0, 8), (x + 1, 31, 16), "imbuia_escura")
m.cx((1, 1, 15), (15, 31, 16), "imbuia")
for y in (.6, 8, 15.6, 23.2, 30.2):
    m.cx((1, y, 8.2), (15, y + .8, 15), "imbuia_clara")
import random
r = random.Random(7)
for y, xs in ((8.8, (1.2, 9.6)), (16.4, (5.8, 14.6)), (24, (1.2, 8))):
    x = xs[0]
    while x < xs[1]:
        w, h = r.choice((1, 1.2, 1.5)), r.uniform(4.4, 6)
        m.cx((round(x, 2), y, 9.4), (round(x + w, 2), round(y + h, 2), 14.6), "livro_" + r.choice("abcde"))
        x += w + .05
m.cx((11, 8.8, 9.6), (14, 12.6, 10.2), "latao")
m.cx((11.4, 9.2, 9.5), (13.6, 12.2, 9.6), "porta_retrato", so=("north",))
m.cx((1.8, 16.4, 9.8), (4.6, 18.4, 12.6), "barro")
m.cx((1.4, 18.4, 9.4), (5, 21.4, 13), "planta")
m.cx((9.4, 24, 9.8), (14, 27.4, 13.6), "radio_tecido")
m.cx((9.8, 24.4, 9.7), (11.6, 26.2, 9.8), "latao")
m.cx((1.4, 1.4, 8.8), (7.6, 7, 14.4), "palha")
m.cx((8.4, 1.4, 8.8), (14.6, 7, 14.4), "palha")
m.cx((3.6, 4.6, 8.6), (5.4, 5.6, 8.8), "braco")
m.cx((10.6, 4.6, 8.6), (12.4, 5.6, 8.8), "braco")

# ------------------------------------------------------------------ Luminária de pé
for acesa in (False, True):
    m = peca("luminaria_pe" + ("_acesa" if acesa else ""), d=mostra(.42, -3), escala=.75)
    m.cx((4.4, 0, 4.4), (11.6, 1, 11.6), "latao")
    m.cx((5.4, 1, 5.4), (10.6, 1.5, 10.6), "latao")
    m.cx((7.5, 1.5, 7.5), (8.5, 21, 8.5), "latao")
    m.cx((6.9, 19, 6.9), (9.1, 23, 9.1), "chama" if acesa else "fronha", luz=15 if acesa else 0)
    q = "cupula" if acesa else "cupula_apagada"
    for a, b in (((3.4, 20, 3.4), (12.6, 24.6, 3.9)), ((3.4, 20, 12.1), (12.6, 24.6, 12.6)), ((3.4, 20, 3.9), (3.9, 24.6, 12.1)), ((12.1, 20, 3.9), (12.6, 24.6, 12.1)),
                 ((4.4, 24.6, 4.4), (11.6, 28.4, 4.9)), ((4.4, 24.6, 11.1), (11.6, 28.4, 11.6)), ((4.4, 24.6, 4.9), (4.9, 28.4, 11.1)), ((11.1, 24.6, 4.9), (11.6, 28.4, 11.1))):
        m.cx(a, b, q, luz=13 if acesa else 0)
    m.cx((3.3, 19.6, 3.3), (12.7, 20, 3.9), "latao")
    m.cx((3.3, 19.6, 12.1), (12.7, 20, 12.7), "latao")
    m.cx((3.3, 19.6, 3.9), (3.9, 20, 12.1), "latao")
    m.cx((12.1, 19.6, 3.9), (12.7, 20, 12.1), "latao")
    m.cx((10, 14.6, 7.8), (10.2, 20, 8), "latao")

# ------------------------------------------------------------------ Rádio de mesa
for ligado in (False, True):
    m = peca("radio_mesa" + ("_ligado" if ligado else ""), d=mostra(.85, 1, 205))
    m.cx((1.6, .6, 5), (14.4, 9, 12), "imbuia")
    m.cx((2.2, 9, 5.4), (13.8, 9.8, 11.6), "imbuia_clara")
    for x in (2.4, 12.2):
        for z in (5.6, 10.2):
            m.cx((x, 0, z), (x + 1.4, .6, z + 1.2), "imbuia_escura")
    m.cx((2.4, 1.6, 4.7), (8.4, 8.2, 5), "radio_tecido")
    for y in (3, 4.8, 6.6):
        m.cx((2.4, y, 4.5), (8.4, y + .4, 4.7), "latao")
    m.cx((9, 4.6, 4.7), (13.8, 8.2, 5), "mostrador", faces={"north": ("mostrador", TUDO)}, luz=14 if ligado else 0)
    for x in (9.4, 12):
        m.cx((x, 1.8, 4.1), (x + 1.6, 3.4, 5), "latao")
    m.cx((12.6, 9.8, 10), (13, 15.6, 10.4), "aco_polido", rot={"origin": [12.8, 9.8, 10.2], "axis": "z", "angle": 22.5})

# ------------------------------------------------------------------ Berço
m = peca("berco", d=mostra(.56, 0, 205), escala=.9)
for x in (-1, 15.6):
    for z in (2.2, 12.4):
        m.cx((x, 0, z), (x + 1.4, 13.6, z + 1.4), "berco")
        m.cx((x - .1, 13.6, z - .1), (x + 1.5, 14.6, z + 1.5), "latao")
m.cx((-.4, 3.6, 2.6), (16.4, 4.8, 13.4), "berco")
for z in (2.5, 12.7):
    m.cx((.4, 11.6, z), (15.6, 12.6, z + .8), "berco")
    for i in range(7):
        m.cx((1.5 + i * 2.1, 4.8, z + .1), (2.1 + i * 2.1, 11.6, z + .7), "berco")
for x in (-.7, 15.9):
    m.cx((x, 4.8, 3.6), (x + .8, 12.6, 12.4), "berco")
    m.cx((x, 12.6, 5.4), (x + .8, 14, 10.6), "berco")
m.cx((.4, 4.8, 3.3), (15.6, 6.6, 12.7), "fronha")
m.cx((5, 6.6, 3.2), (15.7, 7.4, 12.8), "manta_bebe")
m.cx((1, 6.6, 4.8), (4.6, 7.8, 11.2), "fronha_flor")
m.cx((5.2, 7.4, 9.4), (7.8, 10, 11.4), "urso")
m.cx((5.5, 10, 9.5), (7.5, 12, 11.3), "urso")
for x in (5.1, 7.1):
    m.cx((x, 11.6, 10), (x + .8, 12.5, 10.8), "urso")
m.cx((6.2, 10.4, 9.3), (6.8, 10.9, 9.5), "grafite")

# ------------------------------------------------------------------ Tapete, quadro, criado-mudo
m = peca("tapete_sala", d=mostra(.62, 3))
m.cx((0, 0, .6), (16, .6, 15.4), "tapete", faces={"up": ("tapete", TUDO)})
m.cx((.4, 0, 0), (15.6, .3, .6), "franja")
m.cx((.4, 0, 15.4), (15.6, .3, 16), "franja")
m = peca("quadro_parede", d=mostra(.9, 0, 200))
m.cx((1, 2, 15), (15, 14, 16), "latao")
m.cx((1.8, 2.8, 14.8), (14.2, 13.2, 15), "quadro", faces={"north": ("quadro", TUDO)}, so=("north",))
for a, b in (((1, 2, 14.4), (15, 2.8, 15)), ((1, 13.2, 14.4), (15, 14, 15)), ((1, 2.8, 14.4), (1.8, 13.2, 15)), ((14.2, 2.8, 14.4), (15, 13.2, 15))):
    m.cx(a, b, "latao")
for aberto in (False, True):
    m = peca("criado_mudo" + ("_aberto" if aberto else ""), d=mostra(.7, 0, 205))
    for x in (2, 12.4):
        for z in (3, 12.4):
            m.cx((x, 0, z), (x + 1.6, 3, z + 1.6), "imbuia_escura")
    m.cx((1.6, 3, 2.8), (14.4, 11.4, 14.4), "imbuia")
    m.cx((1, 11.4, 2), (15, 12.4, 15), "imbuia_clara")
    dz = 4 if aberto else 0
    m.cx((2.4, 7.4, 2.2 - dz), (13.6, 10.8, 2.8), "imbuia_clara")
    m.cx((7.2, 8.8, 1.6 - dz), (8.8, 9.6, 2.2 - dz), "latao")
    m.cx((2.4, 3.6, 2.2), (13.6, 7, 2.8), "imbuia_clara")
    m.cx((7.2, 5, 1.6), (8.8, 5.8, 2.2), "latao")
    m.cx((3, 12.4, 5), (6.4, 13, 10), "livro_b")
    m.cx((3.2, 13, 5.4), (6.2, 13.6, 9.6), "livro_a")
    m.cx((10, 12.4, 9), (12.4, 15, 11.4), "vidro")

# ------------------------------------------------------------------ Placa de imóvel e chave
m = peca("placa_imovel", d=mostra(.6, -2, 205), escala=.85)
for x in (2, 12.8):
    m.cx((x, 0, 7.4), (x + 1.2, 19, 8.6), "imbuia_escura")
m.cx((.6, 6.6, 6.8), (15.4, 20.6, 7.4), "placa", faces={k: (("placa", TUDO) if k == "north" else "placa_verde") for k in ("north", "south", "east", "west", "up", "down")})
m.cx((.6, 6.6, 8.6), (15.4, 20.6, 9.2), "placa", faces={k: (("placa", TUDO) if k == "south" else "placa_verde") for k in ("north", "south", "east", "west", "up", "down")})
m.cx((.2, 20.6, 6.4), (15.8, 21.6, 9.6), "placa_verde")
from comercio_3d import de_frente
m = peca("chave_casa", d=de_frente(1.15))
for a, b in (((3, 9, 7.4), (9, 10.4, 8.6)), ((3, 13.6, 7.4), (9, 15, 8.6)), ((2.4, 10, 7.4), (4, 14, 8.6)), ((8, 10, 7.4), (9.6, 14, 8.6)), ((5.2, 1, 7.5), (6.8, 9, 8.5)), ((6.8, 1.4, 7.6), (9.2, 2.8, 8.4)), ((6.8, 3.8, 7.6), (8.6, 5, 8.4))):
    m.cx(a, b, "chave")
m.cx((9.4, 11, 7.7), (13, 11.6, 8.3), "aco_polido")
m.cx((12, 4.6, 7.4), (15, 11.6, 8.6), "placa_verde")
m.cx((12.5, 5.6, 7.3), (14.5, 9.6, 7.4), "fronha", so=("north",))

NOVOS = {
    "fogao": ("Fogão", "Stove", "Cozinha de verdade: comida e combustível, em metade do tempo do forno.", "Really cooks: food and fuel, twice as fast as a furnace."),
    "geladeira": ("Geladeira", "Refrigerator", "Guarda 27 pilhas. A luz acende quando abre.", "Stores 27 stacks. The light turns on when it opens."),
    "armario_roupa": ("Guarda-Roupa", "Wardrobe", "Guarda 27 pilhas, com espelho na porta.", "Stores 27 stacks, with a mirror on the door."),
    "criado_mudo": ("Criado-Mudo", "Nightstand", "Mesinha de cabeceira com gavetas: guarda 27 pilhas.", "Bedside table with drawers: stores 27 stacks."),
    "estante_sala": ("Estante da Sala", "Living Room Shelf", "Livros, plantas e cestos que guardam 27 pilhas.", "Books, plants and baskets that store 27 stacks."),
    "pia_cozinha": ("Pia da Cozinha", "Kitchen Sink", "Enche balde e garrafa com água.", "Fills buckets and bottles with water."),
    "chuveiro": ("Chuveiro", "Shower", "Clique para abrir. Um banho por dia renova o corpo; desligue para não gastar água.", "Click to turn on. One shower a day refreshes the body."),
    "televisao": ("Televisão", "Television", "Clique para mudar de canal: novela, futebol, jornal da cidade, desenho e culinária.", "Click to change channel: soap opera, football, city news, cartoon and cooking."),
    "sofa": ("Sofá", "Sofa", "Lado a lado, vira um sofá comprido. Clique para sentar.", "Side by side it becomes one long sofa. Click to sit."),
    "poltrona": ("Poltrona", "Armchair", "A melhor poltrona da casa. Clique para sentar.", "The best seat in the house. Click to sit."),
    "cama_casal": ("Cama com Colcha de Retalhos", "Patchwork Bed", "Para dormir de verdade.", "A real bed to sleep in."),
    "mesa_jantar": ("Mesa de Jantar", "Dining Table", "Lado a lado, os tampos se juntam numa mesa grande.", "Placed side by side, they join into a big table."),
    "luminaria_pe": ("Luminária de Pé", "Floor Lamp", "Clique para acender e apagar.", "Click to turn on and off."),
    "radio_mesa": ("Rádio", "Radio", "Clique para ouvir. À noite, baixo: os vizinhos dormem.", "Click to listen. Keep it low at night: neighbors are sleeping."),
    "berco": ("Berço", "Crib", "Clique para cantar uma cantiga de ninar.", "Click to sing a lullaby."),
    "tapete_sala": ("Tapete da Sala", "Living Room Rug", "Deixa a sala mais acolhedora.", "Makes the living room cozier."),
    "quadro_parede": ("Quadro da Casinha", "Cottage Painting", "Para pendurar na parede.", "Hang it on a wall."),
    "placa_imovel": ("Placa de Imóvel", "Real Estate Sign", "Clique para ver o que está à venda ou para alugar aqui.", "Click to see what is for sale or rent here."),
    "chave_casa": ("Chave de Casa", "House Key", "Na sua porta, tranca e destranca. No ar, abre a tela do imóvel.", "On your door, locks and unlocks. In the air, opens the property screen."),
}
W_, P_, S_, I_, N_, G_ = "#minecraft:wool", "#minecraft:planks", "minecraft:stick", "minecraft:iron_ingot", "minecraft:iron_nugget", "minecraft:glass_pane"
FORMA = {
    "fogao": (["III", "IFI", "III"], {"I": I_, "F": "minecraft:furnace"}, 1), "geladeira": (["III", "ICI", "IBI"], {"I": I_, "C": "minecraft:chest", "B": "minecraft:snow_block"}, 1),
    "armario_roupa": (["PGP", "PCP", "P P"], {"P": P_, "G": G_, "C": "minecraft:chest"}, 1), "criado_mudo": (["PPP", "PCP", "S S"], {"P": P_, "C": "minecraft:chest", "S": S_}, 1),
    "estante_sala": (["PBP", "PCP", "PBP"], {"P": P_, "B": "minecraft:bookshelf", "C": "minecraft:chest"}, 1), "pia_cozinha": ([" N ", "QBQ", "PPP"], {"N": I_, "Q": "minecraft:quartz", "B": "minecraft:bucket", "P": P_}, 1),
    "chuveiro": (["NI ", " I ", "QBQ"], {"N": N_, "I": I_, "Q": "minecraft:quartz", "B": "minecraft:bucket"}, 1), "televisao": (["IGI", "IRI", "PPP"], {"I": I_, "G": G_, "R": "minecraft:redstone", "P": P_}, 1),
    "sofa": (["  W", "WWW", "P P"], {"W": W_, "P": P_}, 2), "poltrona": (["W ", "WW", "PP"], {"W": W_, "P": P_}, 1), "cama_casal": (["P  ", "WWW", "PPP"], {"P": P_, "W": W_}, 1),
    "mesa_jantar": (["PPP", "S S"], {"P": P_, "S": S_}, 2), "luminaria_pe": (["W", "T", "I"], {"W": W_, "T": "minecraft:torch", "I": I_}, 1), "radio_mesa": (["  N", "PRP", "PPP"], {"N": N_, "P": P_, "R": "minecraft:note_block"}, 1),
    "berco": (["S S", "SWS", "PPP"], {"S": S_, "W": W_, "P": P_}, 1), "tapete_sala": (["RWR"], {"R": "minecraft:red_carpet", "W": "minecraft:white_carpet"}, 2), "quadro_parede": (["SSS", "SWS", "SSS"], {"S": S_, "W": "minecraft:orange_wool"}, 1)}
MADEIRA = ("armario_roupa", "criado_mudo", "estante_sala", "sofa", "poltrona", "cama_casal", "mesa_jantar", "radio_mesa", "berco", "quadro_parede")
METAL = ("fogao", "geladeira", "pia_cozinha", "chuveiro", "televisao", "luminaria_pe")
GIROS = (("north", 0), ("east", 90), ("south", 180), ("west", 270))


def gravar():
    ref = lambda n: f"{NS}:block/moradia_{n}"
    v = lambda n, y=0: {"model": ref(n), **({"y": y} if y else {})}
    for n, m in BL.items():
        salvar(f"{A}/models/block/moradia_{n}.json", m.json())
    for n in NOVOS:
        salvar(f"{A}/items/{n}.json", {"model": {"type": "minecraft:model", "model": ref(n)}})
    est = lambda n, d: salvar(f"{A}/blockstates/{n}.json", d)
    for n in ("pia_cozinha", "poltrona", "estante_sala", "berco", "tapete_sala", "quadro_parede", "placa_imovel"):
        est(n, {"variants": {f"facing={l}": v(n, y) for l, y in GIROS}})
    for n, prop, sim in (("fogao", "lit", "fogao_aceso"), ("geladeira", "aberto", "geladeira_aberta"), ("armario_roupa", "aberto", "armario_roupa_aberto"), ("criado_mudo", "aberto", "criado_mudo_aberto"),
                         ("chuveiro", "ligado", "chuveiro_ligado"), ("luminaria_pe", "ligado", "luminaria_pe_acesa"), ("radio_mesa", "ligado", "radio_mesa_ligado")):
        est(n, {"variants": {f"facing={l},{prop}={b}": v(sim if b == "true" else n, y) for l, y in GIROS for b in ("false", "true")}})
    est("estante_sala", {"variants": {f"facing={l},aberto={b}": v("estante_sala", y) for l, y in GIROS for b in ("false", "true")}})
    est("televisao", {"variants": {f"facing={l},canal={i}": v("televisao" + (f"_{c}" if i else ""), y) for l, y in GIROS for i, c in enumerate(CANAIS)}})
    est("sofa", {"variants": {f"facing={l},parte={q}": v("sofa" + s, y) for l, y in GIROS for q, s in (("unico", ""), ("esquerda", "_esquerda"), ("direita", "_direita"), ("meio", "_meio"))}})
    est("cama_casal", {"variants": {f"facing={l},part={q}": v(s, y) for l, y in GIROS for q, s in (("foot", "cama_casal_pe"), ("head", "cama_casal_cabeceira"))}})
    pe = lambda a, b, y: {"when": {a: "false", b: "false"}, "apply": v("mesa_pe", y)}
    est("mesa_jantar", {"multipart": [{"apply": v("mesa_tampo")}, pe("north", "west", 0), pe("north", "east", 90), pe("south", "east", 180), pe("south", "west", 270)]})
    for n in NOVOS:
        if n in ("placa_imovel", "chave_casa"):
            continue
        ent = {"type": "minecraft:item", "name": f"{NS}:{n}"}
        cond = [{"condition": "minecraft:survives_explosion"}]
        if n == "cama_casal":
            cond.append({"condition": "minecraft:block_state_property", "block": f"{NS}:{n}", "properties": {"part": "head"}})
        salvar(f"{D}/loot_table/blocks/{n}.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{n}", "pools": [{"rolls": 1.0, "conditions": cond, "entries": [ent]}]})
        pad, chave, q = FORMA[n]
        salvar(f"{D}/recipe/moradia_{n}.json", {"type": "minecraft:crafting_shaped", "category": "building", "key": chave, "pattern": pad, "result": {"id": f"{NS}:{n}", **({"count": q} if q > 1 else {})}})
    for etiqueta, nomes in (("mineable/axe", MADEIRA), ("mineable/pickaxe", METAL), ("beds", ("cama_casal",))):
        arq = f"{R}/data/minecraft/tags/block/{etiqueta}.json"
        t = json.load(open(arq, encoding="utf-8")) if os.path.exists(arq) else {"values": []}
        t["values"] = sorted(set(t["values"]) | {f"{NS}:{n}" for n in nomes})
        salvar(arq, t)
    for lingua, k in (("pt_br", 0), ("en_us", 1)):
        arq = f"{R}/assets/espiritismo_lares/lang/{lingua}.json"
        lang = json.load(open(arq, encoding="utf-8")) if os.path.exists(arq) else {}
        for i, d in NOVOS.items():
            lang[f"{'item' if i == 'chave_casa' else 'block'}.{NS}.{i}"], lang[f"tooltip.{NS}.{i}"] = d[k], d[2 + k]
        salvar(arq, lang)


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    gravar()
    for m in BL.values():
        for e in m.el:
            assert all(-16 <= q <= 32 for q in e["from"] + e["to"]) and all(p <= q for p, q in zip(e["from"], e["to"])), (m.nome, e["from"], e["to"])
            assert all(0 <= q <= 16 for fc in e["faces"].values() for q in fc["uv"]), (m.nome, e)
    print(len(BL), "modelos")
    if len(sys.argv) > 1:
        base.previa(sys.argv[1], BL, W=7, S=270)
