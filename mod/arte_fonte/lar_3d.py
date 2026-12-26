"""Tecnologias de Nosso Lar em 3D: globo de cristal, receptor de imagens, painel das horas, leito de luz, magnetizador de
águas, aparelho de música, arquivo das memórias e marco da volitação. Gera texturas, modelos, blockstates, itens, loot e as
imagens usadas pelas partes luminosas e pelas telas (textures/lar).

Uso (na pasta do workspace):  python arte_fonte/lar_3d.py [previa.png]
A frente dos blocos é o NORTE. As partes que brilham e se mexem são desenhadas em tecnologia/client/AparelhoRenderer.
As cenas do receptor saem das fotos do próprio jogo (docs/imagens). Nenhum desenho copia cena de filme.
"""
import math
import os
import random
import sys

from PIL import Image, ImageChops, ImageDraw, ImageEnhance, ImageFilter

import modelos_3d as base
from modelos_3d import A, NS, M, material, mult, salvar, canelado
from cidade_3d import mostra, D, TUDO

BL = {}
LAR = os.path.join(A, "textures", "lar")
os.makedirs(LAR, exist_ok=True)


def degrade(x, y, c):
    return mult(c, 1.06 - y * .012)


def grade(x, y, c):
    return mult(c, 1.5 if x % 4 == 1 and y % 4 == 1 else 1)


for n, cor, v, d in [("lar_marfim", (240, 236, 226), 3, degrade), ("lar_marfim_sombra", (206, 204, 200), 3, None), ("lar_ouro", (222, 182, 96), 5, None), ("lar_ouro_escuro", (170, 128, 58), 4, canelado),
                     ("lar_verdeagua", (96, 178, 170), 4, None), ("lar_petroleo", (34, 78, 92), 3, None), ("lar_painel", (22, 44, 66), 2, grade), ("lar_luz_azul", (150, 232, 255), 4, None),
                     ("lar_luz_ouro", (255, 232, 160), 4, None), ("lar_luz_verde", (170, 255, 214), 4, None), ("lar_lilas", (188, 168, 226), 4, None), ("lar_lencol", (246, 248, 252), 2, None),
                     ("lar_manta", (166, 206, 226), 4, None), ("lar_corda", (255, 246, 214), 2, None)]:
    material(n, cor, v, d)
for n, cor, alfa in [("lar_cristal", (190, 232, 250), 96), ("lar_aguaviva", (110, 206, 246), 150)]:
    material(n, cor, 5, lambda x, y, c, a=alfa: (*mult(c, 1.12 if (x + y) % 9 == 0 else 1), min(255, a + (60 if x in (0, 15) or y in (0, 15) else 0))))


def peca(nome, d=None, vidros=()):
    m = BL[nome] = M("lar_" + nome, d or mostra(), True, vidros=vidros)
    base.MODELOS.pop("lar_" + nome, None)
    return m


def pedestal(m, r, h, corpo="lar_marfim", y=0):
    """Pé redondo: três caixas cruzadas fazem um octógono."""
    a, b = 8 - r, 8 + r
    k = r * .42
    m.cx((a, y, 8 - k), (b, y + h, 8 + k), corpo)
    m.cx((8 - k, y, a), (8 + k, y + h, b), corpo)
    m.cx((8 - r * .74, y, 8 - r * .74), (8 + r * .74, y + h + .02, 8 + r * .74), corpo)


# ------------------------------------------------------------------ Globo de cristal: o berço (a esfera é luz)
m = peca("globo_cristal", mostra(.5, -1))
pedestal(m, 8, 2)
pedestal(m, 6.4, 1.2, "lar_ouro", 2)
pedestal(m, 4.4, 4.8, "lar_marfim", 3.2)
pedestal(m, 5.4, 1, "lar_ouro", 8)
m.cx((5, 9, 5), (11, 9.6, 11), "lar_luz_azul", luz=15)
for q in (22.5, -22.5):  # quatro braços que seguram a esfera
    e = "z"
    m.cx((1.6 if q > 0 else 13, 8, 7.2), (3 if q > 0 else 14.4, 17, 8.8), "lar_ouro", rot={"origin": [8, 8, 8], "axis": e, "angle": q})
    m.cx((7.2, 8, 1.6 if q < 0 else 13), (8.8, 17, 3 if q < 0 else 14.4), "lar_ouro", rot={"origin": [8, 8, 8], "axis": "x", "angle": q})
m.cx((6, 4.4, 3.2), (10, 7, 3.6), "lar_painel", luz=6, so=("north",))
m.cx((6.6, 5, 3), (7.6, 6, 3.4), "lar_luz_ouro", luz=15)
m.cx((8.4, 5, 3), (9.4, 6, 3.4), "lar_luz_azul", luz=15)

# ------------------------------------------------------------------ Receptor de imagens: mesa com lente que projeta a tela
m = peca("receptor_imagens", mostra(.6, 0))
m.cx((2, 0, 4), (14, 1.6, 14), "lar_marfim_sombra")
m.cx((3.4, 1.6, 6), (12.6, 9, 13), "lar_marfim")
m.cx((3, 3, 5.8), (3.8, 8.4, 13.2), "lar_verdeagua")
m.cx((12.2, 3, 5.8), (13, 8.4, 13.2), "lar_verdeagua")
m.cx((1, 9, 3), (15, 10.4, 14.4), "lar_marfim")
m.cx((1, 10.4, 12.6), (15, 11.6, 14.4), "lar_ouro")
m.cx((2, 10.4, 3.8), (14, 10.8, 8), "lar_painel", luz=5)
for i, t in enumerate(("lar_luz_azul", "lar_luz_verde", "lar_luz_ouro", "lar_lilas", "lar_luz_azul")):
    m.cx((2.8 + i * 2.2, 10.8, 5), (4.2 + i * 2.2, 11.3, 6.6), t, luz=13)
m.cx((5, 10.4, 8.6), (11, 11.6, 12.4), "lar_ouro_escuro")
m.cx((6, 11.6, 9.2), (10, 12.4, 11.8), "lar_luz_azul", luz=15)
m.cx((5, 4, 5.7), (11, 7.4, 6), "lar_petroleo", so=("north",))
for i in range(3):
    m.cx((5.6, 4.6 + i, 5.5), (10.4, 5 + i, 5.8), "lar_ouro")

# ------------------------------------------------------------------ Painel das horas: estela com mostrador
m = peca("painel_horas", mostra(.44, -3, 205))
m.cx((1, 0, 5), (15, 1.6, 13), "lar_marfim_sombra")
m.cx((2, 1.6, 7), (14, 28, 11), "lar_marfim")
m.cx((1, 26, 6.4), (15, 28.6, 11.6), "lar_ouro")
m.cx((1.2, 1.6, 7.4), (2, 26, 10.6), "lar_ouro_escuro")
m.cx((14, 1.6, 7.4), (14.8, 26, 10.6), "lar_ouro_escuro")
m.cx((3, 10, 6.6), (13, 25, 7), "lar_painel", luz=8)
m.cx((2.4, 9.4, 6.4), (13.6, 10, 7), "lar_ouro")
m.cx((2.4, 25, 6.4), (13.6, 25.6, 7), "lar_ouro")
m.cx((4, 5, 6.2), (12, 7, 7.2), "lar_verdeagua")
m.cx((6.6, 7, 5.6), (9.4, 8.4, 7.2), "lar_luz_ouro", luz=14)
m.cx((6.8, 28.6, 7.8), (9.2, 30.6, 10.2), "lar_luz_ouro", luz=15)

# ------------------------------------------------------------------ Leito de luz: dois blocos de comprimento (a cabeceira fica atrás)
m = peca("leito_de_luz", mostra(.4, 1, 215))
for z in (2, 26):
    m.cx((2, 0, z), (14, 2, z + 4), "lar_marfim_sombra")
    m.cx((5, 2, z + .6), (11, 5, z + 3.4), "lar_ouro")
m.cx((.6, 5, 0), (15.4, 7, 32), "lar_marfim")
m.cx((.4, 5.6, 2), (.6, 6.4, 30), "lar_luz_azul", luz=15)
m.cx((15.4, 5.6, 2), (15.6, 6.4, 30), "lar_luz_azul", luz=15)
m.cx((1.6, 7, .8), (14.4, 9, 31), "lar_lencol")
m.cx((1.4, 8, .6), (14.6, 9.3, 17), "lar_manta")
m.cx((1.3, 8.1, 16), (14.7, 9.5, 18), "lar_ouro")
m.cx((3.4, 9, 24.4), (12.6, 10.8, 30.2), "lar_lencol")
m.cx((.6, 7, 31), (15.4, 13, 32), "lar_marfim")
m.cx((3, 9.4, 30.8), (13, 12, 31), "lar_verdeagua")

# ------------------------------------------------------------------ Magnetizador de águas: taça com esfera de água
m = peca("magnetizador_agua", mostra(.62, 0), vidros=("lar_aguaviva",))
pedestal(m, 7, 1.6, "lar_marfim_sombra")
pedestal(m, 3, 5.4, "lar_marfim", 1.6)
pedestal(m, 3.8, .8, "lar_ouro", 4)
pedestal(m, 7.4, 1.4, "lar_marfim", 7)
for a, b in (((1, 8.4, 1), (15, 10.4, 2)), ((1, 8.4, 14), (15, 10.4, 15)), ((1, 8.4, 2), (2, 10.4, 14)), ((14, 8.4, 2), (15, 10.4, 14))):
    m.cx(a, b, "lar_ouro")
m.cx((2, 8.4, 2), (14, 9.6, 14), "lar_aguaviva", so=("up",), luz=8)
for x, z in ((1.2, 1.2), (13.2, 1.2), (1.2, 13.2), (13.2, 13.2)):
    m.cx((x, 10.4, z), (x + 1.6, 14, z + 1.6), "lar_cristal")
    m.cx((x + .4, 10.4, z + .4), (x + 1.2, 13.4, z + 1.2), "lar_luz_azul", luz=15)
m.vidros.add("lar_cristal")

# ------------------------------------------------------------------ Aparelho de música: caixa com arco de cordas
m = peca("aparelho_musica", mostra(.46, -3, 205))
m.cx((1, 0, 4), (15, 1.4, 14), "lar_ouro_escuro")
m.cx((1.6, 1.4, 4.6), (14.4, 9, 13.4), "lar_marfim")
m.cx((1, 9, 4), (15, 10.2, 14), "lar_ouro")
m.cx((3, 2.6, 4.4), (13, 7.8, 4.7), "lar_petroleo", so=("north",))
for i in range(5):
    m.cx((3.8 + i * 1.9, 3.2, 4.1), (4.6 + i * 1.9, 7.2, 4.5), "lar_ouro")
m.cx((1.6, 10.2, 8), (3, 25, 10), "lar_marfim")
m.cx((13, 10.2, 8), (14.4, 25, 10), "lar_marfim")
m.cx((1, 25, 7.6), (15, 27, 10.4), "lar_ouro")
m.cx((5, 27, 8), (11, 28.4, 10), "lar_ouro")
m.cx((3, 10.2, 8.4), (13, 11, 9.6), "lar_ouro_escuro")
for i in range(6):
    m.cx((3.9 + i * 1.6, 11, 8.9), (4.1 + i * 1.6, 25, 9.1), "lar_corda", luz=9, so=("north", "south", "east", "west"))
m.cx((6.4, 10.2, 5), (9.6, 10.8, 7.4), "lar_luz_verde", luz=13)

# ------------------------------------------------------------------ Arquivo das memórias: coluna com gavetas de cristal
m = peca("arquivo_memorias", mostra(.56, 0, 210), vidros=("lar_cristal",))
m.cx((1, 0, 3), (15, 1.4, 15), "lar_marfim_sombra")
m.cx((2, 1.4, 5), (14, 10, 14), "lar_marfim")
for i in range(3):
    m.cx((3, 2.2 + i * 2.6, 4.4), (13, 4.2 + i * 2.6, 5.2), "lar_lilas")
    m.cx((7, 2.9 + i * 2.6, 4), (9, 3.5 + i * 2.6, 4.6), "lar_ouro")
m.cx((1.4, 10, 3.6), (14.6, 11.2, 14.6), "lar_ouro")
m.cx((2.4, 11.2, 4.6), (13.6, 11.8, 12.6), "lar_painel", luz=7)
for x in (3, 7, 11):
    m.cx((x, 11.2, 12.6), (x + 2, 15.4, 14), "lar_cristal")
    m.cx((x + .5, 11.2, 12.9), (x + 1.5, 14.6, 13.7), "lar_lilas", luz=11)

# ------------------------------------------------------------------ Marco da volitação: pedra baixa com pena de luz
m = peca("marco_volitacao", mostra(.6, 0))
pedestal(m, 8, 1.4, "lar_marfim_sombra")
pedestal(m, 6.6, 1, "lar_marfim", 1.4)
pedestal(m, 5, .6, "lar_verdeagua", 2.4)
m.cx((6.4, 3, 6.4), (9.6, 9, 9.6), "lar_marfim")
m.cx((5.8, 9, 5.8), (10.2, 10, 10.2), "lar_ouro")
m.cx((6.8, 10, 6.8), (9.2, 12, 9.2), "lar_luz_azul", luz=15)
for s in (-1, 1):  # duas asas estilizadas, de placas
    for k in range(3):
        x0 = 8 + s * (1.8 + k * 1.9)
        m.cx((min(x0, x0 + s * 1.7), 5 + k * 1.3, 7.6), (max(x0, x0 + s * 1.7), 10.4 + k * 1.5, 8.4), "lar_marfim")
        m.cx((min(x0, x0 + s * 1.7), 10.4 + k * 1.5, 7.5), (max(x0, x0 + s * 1.7), 11 + k * 1.5, 8.5), "lar_ouro")


# ================================================================== Imagens de luz (textures/lar)
def nova(w, h=None):
    return Image.new("RGBA", (w, h or w), (255, 255, 255, 0))


def por_ponto(im, f):
    w, h = im.size
    for y in range(h):
        for x in range(w):
            im.putpixel((x, y), f((x + .5) / w * 2 - 1, (y + .5) / h * 2 - 1))
    return im


def grava(nome, im):
    im.save(os.path.join(LAR, nome + ".png"))


def luz():
    s = lambda v: int(max(0, min(255, v)))
    grava("branco", Image.new("RGBA", (8, 8), (255, 255, 255, 255)))
    grava("halo", por_ponto(nova(64), lambda x, y: (255, 255, 255, s(255 * max(0, 1 - math.hypot(x, y)) ** 1.8))))
    grava("anel", por_ponto(nova(128), lambda x, y: (255, 255, 255, s(255 * math.exp(-((math.hypot(x, y) - .82) / .045) ** 2) + 90 * math.exp(-((math.hypot(x, y) - .82) / .13) ** 2)))))
    grava("feixe", por_ponto(nova(32, 64), lambda x, y: (255, 255, 255, s(200 * (1 - abs(x)) ** 1.4 * (1 + y) / 2))))
    # Névoa do globo, que se repete na volta.
    grava("nevoa", por_ponto(nova(128, 64), lambda x, y: (*[s(c + 26 * math.sin(3 * math.pi * x + 4 * y) * math.cos(2 * math.pi * x - 3 * y)) for c in (150, 206, 240)], 255)))
    im = nova(16)
    d = ImageDraw.Draw(im)
    d.ellipse((2, 10, 8, 15), fill="white")
    d.rectangle((7, 1, 8, 12), fill="white")
    d.polygon([(8, 1), (14, 4), (14, 8), (8, 4)], fill="white")
    grava("nota", im)
    # Coração azul com raios dourados (Nosso Lar, cap. 3), desenho do jogo.
    def coracao(x, y):
        X, Y = x * 1.35, -y * 1.35 + .12
        v = (X * X + Y * Y - 1 + .25) ** 3 - X * X * Y ** 3
        a = math.atan2(y, x)
        raio = max(0, math.cos(a * 9 + math.hypot(x, y) * 3)) ** 10
        if v < 0:
            f = .75 + .25 * (1 - math.hypot(x + .25, y + .25))
            o = raio * .85
            return (s((70 * f) * (1 - o) + 255 * o), s((150 * f) * (1 - o) + 220 * o), s((250 * f) * (1 - o) + 130 * o), 255)
        g = max(0, 1 - math.hypot(x, y)) ** 1.1
        return (s(150 + 105 * raio), s(205 + 20 * raio), s(255 - 90 * raio), s(g * 330))
    grava("coracao", por_ponto(nova(128), coracao))


def cenas():
    fotos = os.path.join(base.AQUI, "..", "..", "docs", "imagens")

    def cena(nome, foto, caixa, tinta, forca, cor=1.0, brilho=1.0):
        im = Image.open(os.path.join(fotos, foto)).convert("RGB")
        w, h = im.size
        x0, y0, l = caixa
        im = im.crop((int(x0 * w), int(y0 * h), int((x0 + l) * w), int(y0 * h) + int(l * w * 9 / 16))).resize((256, 144), Image.LANCZOS)
        im = ImageEnhance.Brightness(ImageEnhance.Color(im).enhance(cor)).enhance(brilho)
        im = Image.blend(im, ImageChops.multiply(im, Image.new("RGB", im.size, tinta)), forca)
        clar = im.filter(ImageFilter.GaussianBlur(5))
        im = ImageChops.screen(im, ImageEnhance.Brightness(clar).enhance(.28)).convert("RGBA")
        for y in range(144):  # linhas de varredura e bordas que se desfazem
            for x in range(256):
                r, g, b, _ = im.getpixel((x, y))
                k = .93 if y % 3 == 0 else 1
                borda = min(x, 255 - x, y, 143 - y) / 9
                im.putpixel((x, y), (int(r * k), int(g * k), int(b * k), int(255 * min(1, .15 + borda))))
        grava("cena_" + nome, im)

    cena("nosso_lar", "02_nosso_lar_governadoria.jpg", (.1, .1, .8), (255, 246, 226), .5)
    cena("moradia", "04_nosso_lar_ministerio.jpg", (.0, .1, .75), (176, 206, 255), .75, .8)
    cena("alvorada", "05_nosso_lar_glicinias.jpg", (.1, .22, .8), (255, 214, 160), .8, 1.1)
    cena("postos", "10_umbral_ao_nivel_do_chao.jpg", (.1, .25, .8), (190, 236, 240), .4, 1.1, 1.9)
    cena("bosque", "06_nosso_lar_lago.jpg", (.1, .12, .85), (230, 250, 255), .4, 1.1)
    # A Terra ao longe, desenhada: disco com continentes soltos, nuvens e atmosfera.
    r = random.Random(1944)
    im = Image.new("RGBA", (256, 144), (10, 16, 36, 255))
    d = ImageDraw.Draw(im)
    for _ in range(90):
        x, y, v = r.randrange(256), r.randrange(144), r.randrange(90, 230)
        d.point((x, y), fill=(v, v, 255, 255))
    halo = Image.new("RGBA", im.size, (0, 0, 0, 0))
    ImageDraw.Draw(halo).ellipse((70, 14, 186, 130), fill=(120, 190, 255, 170))
    im.alpha_composite(halo.filter(ImageFilter.GaussianBlur(9)))
    terra = Image.new("RGBA", (112, 112), (38, 98, 178, 255))
    dt = ImageDraw.Draw(terra)
    for _ in range(9):
        x, y = r.randrange(8, 100), r.randrange(8, 100)
        for _ in range(16):
            a, b, q = x + r.randrange(-13, 14), y + r.randrange(-10, 11), r.randrange(3, 9)
            dt.ellipse((a - q, b - q, a + q, b + q), fill=r.choice([(78, 142, 76, 255), (96, 156, 82, 255), (164, 146, 96, 255)]))
    for _ in range(14):
        x, y = r.randrange(112), r.randrange(112)
        dt.ellipse((x - 18, y - 2, x + 18, y + 3), fill=(240, 246, 255, 255))
    terra = terra.filter(ImageFilter.GaussianBlur(.8))
    px, mask = terra.load(), Image.new("L", (112, 112), 0)
    for y in range(112):
        for x in range(112):
            u, v = (x - 55.5) / 56, (y - 55.5) / 56
            q = u * u + v * v
            if q < 1:
                f = max(.22, .35 + .85 * (-.55 * u - .45 * v + .7 * math.sqrt(1 - q)))
                px[x, y] = (*[min(255, int(c * f)) for c in px[x, y][:3]], 255)
                mask.putpixel((x, y), 255)
    im.paste(terra, (72, 16), mask)
    grava("cena_terra", im)


def terra():
    """Mapa em volta (2:1) para a Terra do globo: continentes inventados, que emendam nas bordas."""
    r = random.Random(48)
    im = Image.new("RGBA", (128, 64), (52, 120, 206, 255))
    d = ImageDraw.Draw(im)

    def mancha(x, y, a, b, c):
        for k in (-128, 0, 128):
            d.ellipse((x - a + k, y - b, x + a + k, y + b), fill=c)

    for _ in range(7):
        x, y = r.randrange(128), r.randrange(14, 50)
        for _ in range(11):
            mancha(x + r.randrange(-10, 11), y + r.randrange(-8, 9), r.randrange(2, 6), r.randrange(2, 5), r.choice([(92, 172, 92, 255), (112, 188, 100, 255), (196, 176, 116, 255)]))
    d.rectangle((0, 0, 127, 4), fill=(240, 248, 255, 255))
    d.rectangle((0, 60, 127, 63), fill=(240, 248, 255, 255))
    for _ in range(12):
        mancha(r.randrange(128), r.randrange(8, 56), r.randrange(5, 13), 1, (250, 252, 255, 255))
    grava("terra_volta", im)


def gravar():
    luz()
    cenas()
    terra()
    ref = lambda n: f"{NS}:block/lar_{n}"
    for n, m in BL.items():
        salvar(f"{A}/models/block/lar_{n}.json", m.json())
        salvar(f"{A}/items/{n}.json", {"model": {"type": "minecraft:model", "model": ref(n)}})
        salvar(f"{A}/blockstates/{n}.json", {"variants": {f"facing={l}": {"model": ref(n), **({"y": y} if y else {})} for l, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
        salvar(f"{D}/loot_table/blocks/{n}.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{n}", "pools": [
            {"rolls": 1.0, "conditions": [{"condition": "minecraft:survives_explosion"}], "entries": [{"type": "minecraft:item", "name": f"{NS}:{n}"}]}]})


if __name__ == "__main__":
    gravar()
    for m in BL.values():
        for e in m.el:
            assert all(-16 <= q <= 32 for q in e["from"] + e["to"]) and all(p <= q for p, q in zip(e["from"], e["to"])), (m.nome, e["from"], e["to"])
            assert all(0 <= q <= 16 for fc in e["faces"].values() for q in fc["uv"]), (m.nome, e)
    print(len(BL), "modelos")
    if len(sys.argv) > 1:
        base.previa(sys.argv[1], BL, W=4, S=300)
