"""Peças 3D do lazer e das festas: bola, gol, placar, pipa, câmera, comidas, decoração, coletes, instrumentos e os bichos (em
partes, para mexer pernas, cabeça e rabo). Gera texturas, modelos, itens, receitas e as traduções de espiritismo_lazer.

Uso (na pasta do workspace):  python arte_fonte/lazer_3d.py [previa.png]
A frente das peças é o SUL (+z). As decorações são entidades que somem sozinhas: nenhum modelo daqui vira bloco no mundo.
"""
import json
import math
import os
import random
import sys

from PIL import Image

import modelos_3d as base
from modelos_3d import A, M, mult, salvar
from cidade_3d import mostra, R

MOD = "mod_espiritismo_minecraft"
NL = "espiritismo_lazer"
L = os.path.join(A, "..", NL)
TX = os.path.join(A, "textures", "block", "lazer")
os.makedirs(TX, exist_ok=True)
PC, ITENS, PT, EN = {}, {}, {}, {}


def tinta(nome, cor, var=5, desenho=None):
    r = random.Random("lazer" + nome)
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            d = r.randint(-var, var)
            c = tuple(max(0, min(255, v + d)) for v in cor)
            c = desenho(x, y, c) if desenho else c
            im.putpixel((x, y), tuple(c) if len(c) == 4 else (*c, 255))
    im.save(os.path.join(TX, nome + ".png"))


def lista(cor2, p=4, eixo=0):
    return lambda x, y, c: cor2 if ((x, y)[eixo] // p) % 2 else c


def pintas(cor2, quantas, semente, raio=1.6):
    r = random.Random(semente)
    ps = [(r.uniform(0, 16), r.uniform(0, 16), r.uniform(.6, 1.2) * raio) for _ in range(quantas)]
    return lambda x, y, c: cor2 if any((x - a) ** 2 + (y - b) ** 2 < q * q for a, b, q in ps) else c


tabua = lambda x, y, c: mult(c, .74 if y % 4 == 3 else .93 if (x * 3 + y) % 7 == 0 else 1)
veio = lambda x, y, c: mult(c, .87 if (x + y // 5) % 4 == 0 else 1)
rede = lambda x, y, c: c if x % 4 == 0 or y % 4 == 0 else (0, 0, 0, 0)
pelo = lambda x, y, c: mult(c, .92 if (x + y * 2) % 5 == 0 else 1.04 if (x * 2 + y) % 7 == 0 else 1)
for n, c, v, d in [
    ("branco", (240, 240, 236), 3, None), ("preto", (38, 38, 44), 3, None), ("vermelho", (206, 58, 50), 4, None), ("amarelo", (244, 198, 66), 4, None), ("verde", (74, 156, 88), 5, None), ("azul", (62, 116, 196), 4, None),
    ("laranja", (236, 134, 52), 4, None), ("rosa", (236, 138, 170), 4, None), ("roxo", (132, 86, 176), 4, None), ("ceu", (150, 200, 236), 4, None), ("madeira", (168, 118, 70), 5, tabua), ("madeira_escura", (104, 68, 40), 5, veio),
    ("tora", (120, 80, 48), 6, veio), ("metal", (176, 184, 192), 4, None), ("metal_escuro", (70, 76, 86), 4, None), ("ouro", (222, 176, 78), 6, None), ("barro", (190, 104, 66), 6, None), ("papel", (246, 238, 216), 3, None),
    ("chama", (255, 176, 60), 14, lambda x, y, c: mult(c, .75 + .4 * y / 15)), ("chama_clara", (255, 236, 150), 8, None), ("luz", (255, 226, 146), 6, None), ("rede", (236, 238, 240), 2, rede), ("folha", (58, 122, 70), 12, None), ("folha_clara", (104, 166, 92), 10, None),
    ("toldo_vermelho", (212, 66, 58), 3, lista((244, 238, 226), 4)), ("toldo_verde", (76, 150, 96), 3, lista((244, 238, 226), 4)), ("toldo_azul", (66, 122, 190), 3, lista((244, 238, 226), 4)), ("toldo_amarelo", (240, 186, 66), 3, lista((244, 238, 226), 4)),
    ("chita", (222, 74, 92), 4, pintas((250, 214, 90), 7, 3)), ("xadrez", (240, 234, 224), 3, lambda x, y, c: (196, 64, 58) if x % 4 < 2 and y % 4 < 2 else (224, 150, 142) if x % 4 < 2 or y % 4 < 2 else c),
    ("toalha", (246, 244, 238), 2, lambda x, y, c: (190, 206, 226) if y in (13, 14) else c), ("tela_apagada", (232, 232, 228), 2, None), ("cortina", (142, 38, 48), 4, lambda x, y, c: mult(c, .78 if x % 4 == 0 else 1.1 if x % 4 == 2 else 1)),
    ("bola", (240, 240, 236), 2, lambda x, y, c: (40, 42, 50) if min(x % 8, 8 - x % 8) + min(y % 8, 8 - y % 8) < 3 else c), ("quadro_negro", (36, 46, 52), 3, None), ("cortica", (196, 152, 100), 9, None), ("bilhetes", (196, 152, 100), 7, None),
    ("colete_azul", (58, 122, 214), 3, lista((86, 148, 232), 1, 1)), ("colete_laranja", (242, 132, 40), 3, lista((252, 160, 76), 1, 1)), ("bolo", (222, 168, 92), 6, None), ("chocolate", (110, 66, 42), 5, None), ("creme", (250, 240, 214), 3, None),
    ("milho", (248, 214, 96), 6, None), ("canela", (182, 116, 62), 10, None), ("mel", (232, 160, 44), 5, None), ("maca", (204, 48, 44), 6, None), ("grao", (196, 142, 84), 12, None), ("arroz", (250, 246, 232), 5, pintas((190, 130, 70), 9, 5, .8)),
    ("ameixa", (92, 40, 58), 5, None), ("laddu", (236, 158, 52), 14, None), ("maamoul", (228, 188, 128), 6, lambda x, y, c: mult(c, .84 if (x + y) % 4 == 0 else 1)), ("couro", (96, 60, 42), 5, None), ("lente", (60, 92, 130), 8, None),
    ("ponto", (24, 24, 28), 1, None), ("rosado", (232, 150, 150), 4, None), ("coleira", (204, 56, 56), 3, None), ("fita_azul", (76, 148, 214), 4, None), ("mar", (66, 150, 200), 8, None), ("chifre", (196, 168, 126), 8, veio),
    ("caramelo", (208, 146, 82), 5, pelo), ("caramelo_claro", (240, 210, 164), 4, pelo), ("cao_preto", (52, 50, 56), 4, pelo), ("cao_branco", (240, 238, 232), 3, pelo), ("cinza", (132, 136, 146), 5, pelo), ("cinza_claro", (208, 210, 214), 4, pelo),
    ("tigrado", (230, 150, 74), 4, lambda x, y, c: mult(c, .72) if x % 5 == 0 and y % 7 < 5 else c), ("tigrado_claro", (248, 222, 184), 3, pelo), ("gato_preto", (44, 42, 50), 3, pelo), ("siames", (232, 216, 192), 4, pelo), ("siames_escuro", (104, 80, 68), 4, pelo),
    ("olho_verde", (120, 190, 96), 3, None), ("olho_mel", (214, 160, 60), 3, None), ("olho_azul", (110, 176, 226), 3, None), ("capa_livro", (112, 34, 40), 4, lambda x, y, c: (222, 186, 96) if x in (2, 13) and 2 < y < 13 or y in (3, 12) and 2 <= x <= 13 else c),
    ("pagina", (248, 242, 224), 3, lambda x, y, c: mult(c, .72) if y % 2 and 1 < x < 14 else c),
]:
    tinta(n, c, v, d)

# Pinturas inteiras: rangoli, bilhetes do mural, pedra de dominó
im = Image.new("RGBA", (64, 64))
for y in range(64):
    for x in range(64):
        dx, dy = x - 31.5, y - 31.5
        r, a = math.hypot(dx, dy), math.atan2(dy, dx)
        p = 1 + .18 * math.cos(8 * a)
        for lim, c in ((7, (250, 220, 90)), (11, (230, 80, 60)), (16, (250, 244, 230)), (20, (222, 70, 130)), (24, (244, 160, 50)), (26.5, (250, 244, 230)), (29, (92, 90, 190))):
            if r * p < lim * (1.0 if lim < 12 else .98):
                im.putpixel((x, y), (*mult(c, 1 if random.random() < .8 else .9), 255))
                break
im.save(os.path.join(TX, "rangoli.png"))
im = Image.new("RGBA", (32, 32), (186, 140, 90, 255))
r = random.Random(4)
for y in range(32):
    for x in range(32):
        im.putpixel((x, y), (*mult((196, 152, 100), r.uniform(.88, 1.08)), 255))
for x0, y0, w, h, c in ((2, 3, 8, 10, (250, 244, 224)), (12, 2, 9, 7, (250, 214, 110)), (23, 4, 7, 9, (176, 214, 240)), (3, 16, 10, 7, (246, 176, 190)), (15, 11, 8, 11, (250, 250, 246)), (25, 15, 6, 7, (190, 228, 170)), (5, 25, 9, 5, (250, 244, 224)), (17, 24, 12, 6, (244, 196, 130))):
    for y in range(y0, y0 + h):
        for x in range(x0, x0 + w):
            tx = (y - y0) % 2 == 1 and x0 < x < x0 + w - 1 and y < y0 + h - 1
            im.putpixel((x, y), (*(mult(c, .66) if tx else c), 255))
    im.putpixel((x0 + w // 2, y0), (200, 50, 50, 255))
im.save(os.path.join(TX, "bilhetes.png"))


def P(nome, d=None, **k):
    m = M("lz_" + nome, display=d or mostra(giro=35), **k)
    del base.MODELOS["lz_" + nome]
    m.gira = True
    cx0 = m.cx

    def cx(a, b, tex, rot=None, luz=0, faces=None, so=None):
        f = lambda t: "block/lazer/" + t if isinstance(t, str) else ("block/lazer/" + t[0], t[1])
        cx0(a, b, f(tex), rot, luz, {q: f(t) for q, t in (faces or {}).items()}, so)
    m.cx = cx
    PC[nome] = m
    return m


def item(nome, pt, en, dpt, den):
    ITENS[nome] = 1
    PT[f"item.{MOD}.{nome}"], EN[f"item.{MOD}.{nome}"] = pt, en
    PT[f"tooltip.{MOD}.{nome}"], EN[f"tooltip.{MOD}.{nome}"] = dpt, den


def rot(eixo, ang, o=(8, 8, 8)):
    return {"axis": eixo, "angle": ang, "origin": list(o)}


# ================================================================ Futebol
m = P("bola", mostra(1.1, giro=35))
for a, b in (((5, 4, 4), (11, 12, 12)), ((4, 5, 4), (12, 11, 12)), ((4, 4, 5), (12, 12, 11))):
    m.cx(a, b, "bola")
item("bola", "Bola de Futebol", "Football", "Use para soltar no chão e chute correndo nela. Agache e use nela para guardar.", "Use to drop it, then run into it to kick. Sneak and use it to pick it up.")
m = P("gol")                                     # escala 3 no jogo: 4,9 blocos de vão, 2,1 de altura
m.cx((-6, 0, 7.6), (-5.4, 11.6, 8.2), "branco"); m.cx((21.4, 0, 7.6), (22, 11.6, 8.2), "branco"); m.cx((-6, 11, 7.6), (22, 11.6, 8.2), "branco")
for x in (-6, 21.7):
    m.cx((x, 0, 3), (x + .3, .3, 7.8), "branco"); m.cx((x, 11.2, 5.4), (x + .3, 11.5, 7.8), "branco")
m.cx((-6, 0, 3), (22, .3, 3.3), "branco")
for k in range(2):
    x = -6 + 14 * k
    m.cx((x, 0, 4), (x + 14, 11.4, 4.02), "rede", rot("x", 10, (8, 0, 4)), so=("north", "south"))
    m.cx((x, 11.3, 5.6), (x + 14, 11.32, 7.8), "rede", so=("up", "down"))
m = P("placar")
m.cx((-6, 0, 7), (-5, 22, 8), "metal_escuro"); m.cx((21, 0, 7), (22, 22, 8), "metal_escuro")
m.cx((-7, 13, 7.2), (23, 25, 9), "madeira_escura"); m.cx((-6.2, 13.8, 9), (22.2, 24.2, 9.2), "quadro_negro")
m.cx((-6.2, 22.6, 9.2), (8, 24.2, 9.35), "colete_azul"); m.cx((8, 22.6, 9.2), (22.2, 24.2, 9.35), "colete_laranja")
for c in ("azul", "laranja"):
    m = P("colete_" + c)
    m.cx((3.7, 5.2, 5.7), (12.3, 16.2, 10.3), "colete_" + c)
    m.cx((6.6, 9, 10.3), (9.4, 13, 10.36), "branco", so=("south",)); m.cx((6.6, 9, 5.64), (9.4, 13, 5.7), "branco", so=("north",))

# ================================================================ Pipa, câmera, comida de bicho
m = P("pipa", mostra(.8, giro=0))
for k, c in enumerate(("vermelho", "amarelo", "azul", "verde")):
    x, y = (2 if k % 2 == 0 else 8), (8 if k < 2 else 2)
    m.cx((x, y, 7.9), (x + 6, y + 6, 8.1), c, rot("z", 45))
m.cx((7.75, -.6, 7.7), (8.25, 16.6, 7.9), "madeira"); m.cx((-.6, 7.75, 7.6), (16.6, 8.25, 7.8), "madeira")
for k in range(5):
    m.cx((7.85, -2.6 - 2.6 * k, 7.95), (8.15, -.4 - 2.6 * k, 8.05), "branco"); m.cx((6.6, -2.4 - 2.6 * k, 7.9), (9.4, -1.5 - 2.6 * k, 8.1), ("amarelo", "vermelho", "azul", "verde", "rosa")[k])
item("pipa", "Pipa", "Kite", "Use ao ar livre para empinar; use de novo para recolher. Linha comum, sem cerol, longe dos fios.", "Use outdoors to fly it; use again to reel it in. Plain string only, away from power lines.")
m = P("camera_fotografica", mostra(.95, giro=35))
m.cx((2.5, 4, 5.5), (13.5, 11, 10), "couro"); m.cx((2.4, 9.6, 5.4), (13.6, 11.6, 10.1), "metal"); m.cx((2.4, 3.6, 5.4), (13.6, 4.6, 10.1), "metal")
m.cx((5.2, 4.8, 10), (10.8, 10.2, 11.4), "metal_escuro"); m.cx((5.7, 5.3, 11.4), (10.3, 9.7, 13), "preto"); m.cx((6.3, 5.9, 13), (9.7, 9.1, 13.15), "lente")
m.cx((6.4, 11.6, 6.4), (9.6, 13.2, 9.6), "metal"); m.cx((6.9, 12, 9.6), (9.1, 12.8, 9.7), "luz"); m.cx((3.4, 11.6, 7), (5, 12.5, 8.6), "vermelho"); m.cx((11, 11.6, 6.8), (13, 12.3, 8.8), "metal_escuro")
item("camera_fotografica", "Câmera Fotográfica", "Camera", "Use para abrir o modo foto. As fotos vão para o seu álbum, no seu computador. Tecla P também abre.", "Use to open photo mode. Photos go to your album, on your computer. Key P also opens it.")
m = P("racao", mostra(.9, giro=35))
m.cx((3.5, 0, 5), (12.5, 12, 11), "laranja"); m.cx((3.5, 12, 6.4), (12.5, 14, 9.6), "laranja"); m.cx((3.3, 13.6, 6.2), (12.7, 14.4, 9.8), "branco")
m.cx((5, 3, 11), (11, 9, 11.2), "branco"); m.cx((6.8, 4, 11.2), (9.2, 6, 11.3), "couro")
for x in (5.6, 7.4, 9.2):
    m.cx((x, 6.6 + (x == 7.4) * .6, 11.2), (x + 1.2, 8 + (x == 7.4) * .6, 11.3), "couro")
item("racao", "Ração", "Pet Food", "Comida para cães e gatos. Ajuda a ganhar a confiança de um bicho perdido.", "Food for dogs and cats. Helps earn a lost pet's trust.")
m = P("tigela_racao")
m.cx((4, 0, 4), (12, 1, 12), "azul"); [m.cx(a, b, "azul") for a, b in (((4, 1, 4), (12, 3, 5)), ((4, 1, 11), (12, 3, 12)), ((4, 1, 5), (5, 3, 11)), ((11, 1, 5), (12, 3, 11)))]; m.cx((5, 1, 5), (11, 2.4, 11), "grao")

# ================================================================ Comidas das festas (prato + quitute)
def prato(nome, c="branco"):
    m = P(nome, mostra(.95, giro=35))
    m.cx((3, 0, 3), (13, .7, 13), c); m.cx((2.2, .5, 3.4), (13.8, 1.2, 12.6), c); m.cx((3.4, .5, 2.2), (12.6, 1.2, 13.8), c)
    return m


def tigela(nome, c, dentro):
    m = P(nome, mostra(.95, giro=35))
    m.cx((5, 0, 5), (11, 1, 11), c); m.cx((4, 1, 4), (12, 3, 12), c); m.cx((3, 3, 3), (13, 6, 13), c); m.cx((3.8, 6, 3.8), (12.2, 6.3, 12.2), dentro)
    return m


m = tigela("canjica", "barro", "arroz"); [m.cx((x, 6.3, z), (x + 1.2, 6.9, z + 1.2), "milho") for x, z in ((5, 5), (8, 6), (6, 9), (10, 9), (9, 4.6))]; m.cx((7, 6.3, 7.4), (7.6, 6.8, 10.4), "canela")
item("canjica", "Canjica", "Hominy Pudding", "Doce de milho das festas juninas, para dividir.", "Sweet corn treat from the June festivals, made to share.")
m = prato("rabanada"); [m.cx((3.6 + k * 2.6, 1.2, 4.4), (5.8 + k * 2.6, 5.4, 11.6), "bolo", rot("z", -22.5, (4.7 + k * 2.6, 1.2, 8)), faces={"up": "canela", "west": "canela"}) for k in range(3)]
item("rabanada", "Rabanada", "Brazilian French Toast", "Pão dormido, leite, ovos e canela: nada se perde na ceia de Natal.", "Day-old bread, milk, eggs and cinnamon for the Christmas table.")
m = prato("colomba", "amarelo"); m.cx((6, 1.2, 3.6), (10, 5, 12.4), "bolo"); m.cx((3.6, 1.2, 6), (12.4, 4.4, 9.6), "bolo"); m.cx((6.6, 5, 4.4), (9.4, 5.5, 11.6), "creme"); [m.cx((x, 5.4, z), (x + .8, 5.9, z + .8), "canela") for x, z in ((7, 5), (8.4, 7), (7.2, 9.4))]
item("colomba", "Colomba de Páscoa", "Easter Dove Bread", "Pão doce em forma de pomba, da tradição da Páscoa.", "Sweet dove-shaped bread from the Easter tradition.")
m = prato("maca_com_mel", "ceu"); m.cx((3.6, 1.2, 5.6), (7.6, 5, 9.6), "maca"); m.cx((5.4, 5, 7.4), (5.9, 6.2, 7.9), "madeira_escura"); m.cx((8.8, 1.2, 5), (12.6, 4, 8.8), "ouro"); m.cx((9.3, 4, 5.5), (12.1, 4.2, 8.3), "mel"); m.cx((8, 1.2, 9.6), (11, 3, 11.4), "creme", faces={"south": "maca"})
item("maca_com_mel", "Maçã com Mel", "Apple and Honey", "Em Rosh Hashaná, para desejar um ano bom e doce.", "At Rosh Hashanah, wishing for a good and sweet year.")
m = prato("maamoul", "verde"); [m.cx((x, y, z), (x + 3.4, y + 2.2, z + 3.4), "maamoul") for x, y, z in ((4, 1.2, 4), (8.6, 1.2, 4), (4, 1.2, 8.6), (8.6, 1.2, 8.6), (6.3, 3.4, 6.3))]
item("maamoul", "Maamoul", "Maamoul", "Biscoito recheado de tâmara, comum nas mesas do Eid.", "Date-filled biscuit, common on Eid tables.")
m = prato("laddu", "ouro"); [m.cx((x, y, z), (x + 3.2, y + 3, z + 3.2), "laddu") for x, y, z in ((4, 1.2, 4), (8.8, 1.2, 4), (4, 1.2, 8.8), (8.8, 1.2, 8.8), (6.4, 4, 6.4))]
item("laddu", "Laddu", "Laddu", "Docinho redondo de farinha e açúcar, partilhado no Diwali.", "Round sweet of flour and sugar, shared at Diwali.")
m = tigela("arroz_de_leite", "ouro", "arroz"); m.cx((6.6, 6.3, 6.6), (9.4, 6.8, 9.4), "folha_clara")
item("arroz_de_leite", "Arroz de Leite", "Milk Rice", "Lembra a refeição oferecida a Sidarta por Sujata, contada na tradição budista.", "Recalls the meal Sujata offered Siddhartha, as told in Buddhist tradition.")
m = prato("manjar", "ceu"); m.cx((4.4, 1.2, 4.4), (11.6, 3.6, 11.6), "creme"); m.cx((5.2, 3.6, 5.2), (10.8, 6, 10.8), "creme"); [m.cx((x, 6, z), (x + 1.6, 7, z + 1.6), "ameixa") for x, z in ((5.6, 5.6), (8.6, 6.2), (7, 8.8))]
item("manjar", "Manjar Branco", "Coconut Pudding", "Doce de coco com ameixa, presente nas festas de Iemanjá.", "Coconut pudding with plums, found at Iemanjá's festivities.")
m = prato("bolo_de_fuba"); m.cx((4, 1.2, 4), (12, 5.4, 12), "milho", faces={"up": "bolo"}); m.cx((7, 1.2, 12), (9.4, 1.6, 13), "bolo")
item("bolo_de_fuba", "Bolo de Fubá", "Cornmeal Cake", "Bolo simples para uma roda de estudo e café.", "A simple cake for a study circle and coffee.")
m = prato("bolo_de_aniversario", "rosa"); m.cx((3.6, 1.2, 3.6), (12.4, 5, 12.4), "chocolate", faces={"up": "creme"}); m.cx((5, 5, 5), (11, 8, 11), "rosa", faces={"up": "creme"})
for x, z in ((6, 6), (9.4, 6), (6, 9.4), (9.4, 9.4)):
    m.cx((x, 8, z), (x + .6, 10.4, z + .6), "ceu"); m.cx((x, 10.4, z), (x + .6, 11.4, z + .6), "chama_clara", luz=15)
item("bolo_de_aniversario", "Fatia de Bolo de Aniversário", "Birthday Cake", "Alguém do bairro faz anos hoje. Todo mundo foi convidado.", "Someone in the neighbourhood turns a year older. Everyone is invited.")

# ================================================================ Decoração
def varal(nome, cores, forma):
    m = P(nome)                                   # 3 blocos de vão; escala 1
    n = 48
    for k in range(8):
        x = -16 + 6 * k
        y = 12 + 5 * ((x + 3 - 8) / 24) ** 2
        m.cx((x, y, 7.9), (x + 6, y + .3, 8.1), "madeira_escura")
        forma(m, x + 3, y, cores[k % len(cores)])
    return m


def bandeira(m, x, y, c):
    m.cx((x - 1.8, y - 3, 7.95), (x + 1.8, y, 8.05), c); m.cx((x - 1.8, y - 4.4, 7.95), (x - .5, y - 3, 8.05), c); m.cx((x + .5, y - 4.4, 7.95), (x + 1.8, y - 3, 8.05), c)


def lampada(m, x, y, c):
    m.cx((x - .3, y - .8, 7.7), (x + .3, y, 8.3), "metal_escuro"); m.cx((x - .8, y - 2.6, 7.2), (x + .8, y - .8, 8.8), c, luz=15)


varal("bandeirinhas", ("vermelho", "amarelo", "azul", "verde", "laranja", "rosa"), bandeira)
varal("luzes", ("luz", "vermelho", "luz", "azul", "luz", "verde"), lampada)
varal("luzes_douradas", ("luz", "chama_clara"), lampada)
varal("bandeiras_vesak", ("azul", "amarelo", "vermelho", "branco", "laranja"), bandeira)
varal("fitas_brancas", ("branco", "ceu", "fita_azul"), bandeira)
m = P("mastro"); m.cx((7.4, 0, 7.4), (8.6, 32, 8.6), "madeira_escura"); m.cx((5.4, 0, 5.4), (10.6, 1, 10.6), "madeira")
m = P("fogueira")
for k in range(4):
    y = k * 2.6
    d = k * .9
    for q in (2 + d, 11.6 - d):
        a, b = ((q, y, 1 + d), (q + 2.4, y + 2.5, 15 - d)) if k % 2 == 0 else ((1 + d, y, q), (15 - d, y + 2.5, q + 2.4))
        m.cx(a, b, "tora")
m.cx((5, 1, 5), (11, 12, 11), "chama", luz=15); m.cx((6, 8, 6), (10, 17, 10), "chama", rot("y", 45), luz=15); m.cx((6.8, 6, 6.8), (9.2, 20, 9.2), "chama_clara", luz=15)
for c, forro in (("vermelho", "chita"), ("verde", "xadrez"), ("azul", "toalha"), ("amarelo", "chita")):
    m = P("barraca_" + c)                         # 3 blocos de largura; balcão para o sul
    for x, z in ((-7, 1), (22, 1), (-7, 14), (22, 14)):
        m.cx((x, 0, z), (x + 1, 29, z + 1), "madeira_escura")
    m.cx((-7, 0, 13), (23, 12, 14.6), "madeira"); m.cx((-7.6, 12, 11), (23.6, 13, 16), "madeira"); m.cx((-6.4, 5, 14.6), (22.4, 12, 14.9), forro)
    m.cx((-8, 26.4, -1), (24, 27.2, 19), "toldo_" + c, rot("x", 10, (8, 27, 8))); m.cx((-8, 21.8, 18.2), (24, 24.8, 18.6), "toldo_" + c)
    for k, q in enumerate(("maca", "folha_clara", "laranja", "milho", "ameixa")):
        x = -5.6 + 5.6 * k
        m.cx((x, 13, 11.6), (x + 4.8, 14.2, 15.4), "madeira")
        for i in range(2):
            for j in range(2):
                m.cx((x + .4 + 2.1 * i, 14, 12 + 1.6 * j), (x + 2.2 + 2.1 * i, 15.6 + .5 * ((i + j) % 2), 13.5 + 1.6 * j), q)
m = P("arvore_natal"); m.cx((6.8, 0, 6.8), (9.2, 5, 9.2), "tora")
for k, (r_, y) in enumerate(((7.6, 4), (6.4, 9), (5, 14), (3.4, 19), (1.8, 24))):
    m.cx((8 - r_, y, 8 - r_), (8 + r_, y + 3, 8 + r_), "folha"); m.cx((8 - r_ * .78, y + 3, 8 - r_ * .78), (8 + r_ * .78, y + 5, 8 + r_ * .78), "folha")
    for i, (sx, sz) in enumerate(((1, .4), (-.5, 1), (-1, -.4), (.5, -1))):
        m.cx((8 + sx * r_ - .6, y + .2, 8 + sz * r_ - .6), (8 + sx * r_ + .6, y + 1.4, 8 + sz * r_ + .6), ("vermelho", "luz", "azul", "luz")[(i + k) % 4], luz=12)
m.cx((7, 29, 7.6), (9, 31, 8.4), "luz", luz=15); m.cx((7, 29, 7.6), (9, 31, 8.4), "luz", rot("z", 45, (8, 30, 8)), luz=15)
m = P("caixa_doacoes"); m.cx((1, 0, 2), (15, 9, 14), "madeira"); m.cx((1.6, 9, 2.6), (14.4, 9.4, 13.4), "toalha"); m.cx((3, 9, 4), (7, 12.6, 8), "vermelho"); m.cx((4.7, 9, 3.9), (5.3, 12.7, 8.1), "ouro"); m.cx((8.4, 9, 4), (13, 11.4, 9), "ceu"); m.cx((4, 9, 9), (9, 11, 13), "amarelo"); m.cx((10, 9, 10), (12.4, 13, 12.4), "folha_clara"); m.cx((3, 3, 14), (13, 7, 14.2), "papel")
m = P("cesta_ovos"); m.cx((2, 0, 4), (14, 5, 12), "madeira"); m.cx((2, 5, 7.4), (2.8, 12, 8.6), "madeira"); m.cx((13.2, 5, 7.4), (14, 12, 8.6), "madeira"); m.cx((2, 12, 7.4), (14, 12.8, 8.6), "madeira")
for k, c in enumerate(("rosa", "ceu", "amarelo", "roxo", "folha_clara")):
    m.cx((3 + 2 * k, 4, 5 + (k % 2) * 2.6), (5.2 + 2 * k, 8 + k % 2, 7.4 + (k % 2) * 2.6), c)
m = P("mesa_festa")                               # 2 blocos de largura
m.cx((-7, 11, 2), (23, 12.4, 14), "madeira"); [m.cx((x, 0, z), (x + 1.4, 11, z + 1.4), "madeira_escura") for x in (-6, 20.6) for z in (3, 11.6)]
m.cx((-7.3, 12.4, 1.8), (23.3, 12.8, 14.2), "toalha"); m.cx((-7.3, 7.6, 14), (23.3, 12.4, 14.3), "toalha"); m.cx((-7.3, 7.6, 1.7), (23.3, 12.4, 2), "toalha")
m = P("shofar"); m.cx((2, 0, 5), (14, 1, 11), "madeira"); [m.cx(a, b, "chifre", rot("z", g, (8, 3, 8))) for a, b, g in (((1.6, 2, 7.2), (6, 3.6, 8.8), 0), ((5, 1.9, 7), (10, 4.2, 9), 12), ((9, 1.4, 6.7), (13.4, 4.4, 9.3), 26), ((12, .2, 6.2), (14.6, 4.6, 9.8), 34))]
m = P("lanterna_eid")
m.cx((5, 0, 5), (11, 1, 11), "ouro"); m.cx((5.6, 1, 5.6), (10.4, 9, 10.4), "luz", luz=15); [m.cx((x, 1, z), (x + .9, 9, z + .9), "ouro") for x in (5.2, 9.9) for z in (5.2, 9.9)]
m.cx((4.8, 4.6, 4.8), (11.2, 5.4, 11.2), "ouro"); m.cx((4.6, 9, 4.6), (11.4, 10, 11.4), "ouro"); m.cx((5.8, 10, 5.8), (10.2, 12, 10.2), "ouro"); m.cx((7, 12, 7), (9, 13.6, 9), "ouro"); m.cx((7.7, 13.6, 7.7), (8.3, 16, 8.3), "metal_escuro")
m = P("diya"); m.cx((4.4, 0, 5), (11.6, 1.6, 11), "barro"); m.cx((3.6, 1.6, 4.4), (12.4, 3, 11.6), "barro"); m.cx((4.4, 2.9, 5.2), (11.6, 3.1, 10.8), "mel"); m.cx((7.6, 3, 9.6), (8.4, 4.4, 10.4), "branco"); m.cx((7.3, 4.2, 9.3), (8.7, 7, 10.7), "chama_clara", luz=15); m.cx((7.6, 7, 9.6), (8.4, 8.4, 10.4), "chama", luz=15)
m = P("rangoli"); m.cx((0, 0, 0), (16, .15, 16), "madeira", faces={"up": ("rangoli", [0, 0, 16, 16])}, so=("up",))
m = P("lanterna_vesak")
m.cx((5, 3, 5), (11, 11, 11), "luz", luz=13); m.cx((4.4, 2.4, 4.4), (11.6, 3.2, 11.6), "rosa"); m.cx((4.4, 10.8, 4.4), (11.6, 11.6, 11.6), "rosa"); [m.cx((x, 3, z), (x + .7, 11, z + .7), "ouro") for x in (4.7, 10.6) for z in (4.7, 10.6)]
for k, c in enumerate(("azul", "amarelo", "vermelho", "branco", "laranja")):
    m.cx((4.8 + 1.4 * k, -2.4, 7.9), (5.8 + 1.4 * k, 2.4, 8.1), c)
m.cx((7.8, 11.6, 7.8), (8.2, 16, 8.2), "madeira_escura")
m = P("barquinho"); m.cx((-4, 0, 4), (20, 2, 12), "azul"); m.cx((-6, 2, 3), (22, 5, 13), "branco", faces={"up": "madeira"}); m.cx((-7.4, 4, 5), (-6, 7, 11), "azul"); m.cx((22, 4, 5), (23.4, 7, 11), "azul")
for k in range(8):
    x = -3.6 + 3 * k
    m.cx((x, 5, 5 + 3 * (k % 2)), (x + 2.2, 7.4, 7.2 + 3 * (k % 2)), ("branco", "rosa", "amarelo", "ceu")[k % 4]); m.cx((x + .8, 5, 7.4), (x + 1.4, 6.4, 8), "folha_clara")
m = P("vaso_flores"); m.cx((5, 0, 5), (11, 6, 11), "barro"); m.cx((4.6, 5, 4.6), (11.4, 6.6, 11.4), "barro")
for x, z, h, c in ((5.4, 6, 11, "branco"), (8.6, 5.4, 13, "rosa"), (7, 8.6, 14, "amarelo"), (9.6, 9, 11.6, "ceu"), (4.8, 9.4, 12, "branco")):
    m.cx((x + .7, 6, z + .7), (x + 1.1, h, z + 1.1), "folha_clara"); m.cx((x, h, z), (x + 1.9, h + 1.8, z + 1.9), c); m.cx((x + .6, h + 1.8, z + .6), (x + 1.3, h + 2.1, z + 1.3), "milho")
m = P("livro_estudo"); m.cx((6.8, 0, 6.8), (9.2, 13, 9.2), "madeira_escura"); m.cx((4, 0, 4), (12, 1, 12), "madeira_escura"); m.cx((0, 13, 3), (16, 14, 13), "madeira", rot("x", 22.5, (8, 13, 8))); m.cx((1.2, 14, 3.8), (14.8, 14.6, 12.4), "capa_livro", rot("x", 22.5, (8, 13, 8)))
m.cx((1.8, 14.6, 4.2), (7.9, 15.3, 12), "pagina", rot("x", 22.5, (8, 13, 8))); m.cx((8.1, 14.6, 4.2), (14.2, 15.3, 12), "pagina", rot("x", 22.5, (8, 13, 8)))
m = P("baloes")
for k, (x, z, h, c) in enumerate(((4, 6, 20, "vermelho"), (8, 4, 23, "amarelo"), (10, 9, 19, "azul"), (6, 10, 24, "rosa"), (12, 5, 22, "verde"))):
    m.cx((x + 1.4, 0, z + 1.4), (x + 1.6, h, z + 1.6), "branco"); m.cx((x, h, z), (x + 3, h + 4, z + 3), c); m.cx((x + .5, h - .6, z + .5), (x + 2.5, h + 4.6, z + 2.5), c)
m = P("mural"); m.cx((-6, 0, 7), (-4.6, 26, 8.4), "madeira_escura"); m.cx((20.6, 0, 7), (22, 26, 8.4), "madeira_escura"); m.cx((-6, 9, 7.2), (22, 25, 8.6), "madeira")
m.cx((-5, 10, 8.6), (21, 24, 8.8), "cortica", faces={"south": ("bilhetes", [0, 0, 16, 16])}, so=("south",)); m.cx((-8, 25.6, 5), (24, 26.8, 11), "madeira_escura"); m.cx((-7, 26.8, 6), (23, 27.8, 10), "madeira_escura")
m = P("tela_cinema")                              # escala 4 ao ar livre: 8 x 4,5 blocos de imagem
m.cx((-8.6, 5, 6.6), (24.6, 24, 7.4), "madeira_escura"); m.cx((-8, 5.6, 7.4), (24, 23.6, 7.5), "tela_apagada"); m.cx((-8.4, 0, 6.7), (-7.4, 5, 7.3), "metal_escuro"); m.cx((23.4, 0, 6.7), (24.4, 5, 7.3), "metal_escuro")
m = P("microfone"); m.cx((5, 0, 5), (11, .8, 11), "metal_escuro"); m.cx((7.7, .8, 7.7), (8.3, 21, 8.3), "metal"); m.cx((7.3, 20.6, 7.6), (8.7, 24, 9.4), "preto", rot("x", 22.5, (8, 21, 8)))
m = P("cadeira_dobravel"); m.cx((2.6, 8, 3), (13.4, 9, 13), "azul"); m.cx((2.6, 13, 2.4), (13.4, 18, 3.2), "azul"); [m.cx((x, 0, z), (x + .9, h, z + .9), "metal") for x in (2.4, 12.7) for z, h in ((2.2, 18), (12, 8))]
m = P("tapete_petisco"); m.cx((-6, 0, -2), (22, .4, 18), "xadrez"); m.cx((2, .4, 3), (8, 4.4, 8), "madeira"); m.cx((3, 4.4, 4), (7, 5.6, 7), "maca"); m.cx((11, .4, 5), (14, 5, 8), "ceu"); m.cx((10, .4, 11), (15, 1.2, 15), "bolo")
m = P("caixa_livros"); m.cx((-2, 0, 3), (18, 6, 13), "madeira"); [m.cx((-1 + 2.6 * k, 3, 4), (1 + 2.6 * k, 9.5 + k % 3, 12), ("vermelho", "azul", "verde", "amarelo", "roxo", "couro", "ceu")[k]) for k in range(7)]
m = P("engradado"); m.cx((1, 0, 1), (15, 12, 15), "madeira"); [m.cx((x, 0, z), (x + 2, 12.4, z + 2), "madeira_escura") for x in (.6, 13.4) for z in (.6, 13.4)]; m.cx((5, 12, 5), (11, 15, 10), "metal_escuro"); m.cx((7, 15, 7), (9, 17, 8), "ouro")
# Objetos de mão das figuras
m = P("mao_livro"); m.cx((3.6, 7, 6), (12.4, 7.6, 12), "capa_livro"); m.cx((4, 7.6, 6.3), (7.9, 8.2, 11.7), "pagina"); m.cx((8.1, 7.6, 6.3), (12, 8.2, 11.7), "pagina")
m = P("mao_xicara"); m.cx((6.6, 6, 6.6), (9.4, 9.4, 9.4), "branco"); m.cx((7, 9.3, 7), (9, 9.5, 9), "couro"); m.cx((9.4, 7, 7.6), (10.4, 8.8, 8.4), "branco")
m = P("mao_violao")
m.cx((1, 4.4, 7), (7.4, 11.6, 9.4), "laranja", faces={"south": "madeira"}); m.cx((6.6, 5.4, 7), (11, 10.6, 9.4), "laranja", faces={"south": "madeira"}); m.cx((5.6, 6.8, 9.4), (8, 9.2, 9.5), "preto"); m.cx((10.6, 7.3, 8.4), (20, 8.7, 9.8), "madeira_escura"); m.cx((20, 6.8, 8.2), (22.6, 9.2, 9.6), "couro"); m.cx((3, 7.7, 9.8), (20, 8.3, 9.9), "metal"); m.cx((2.4, 6.6, 9.4), (3.2, 9.4, 9.9), "couro")
m = P("mao_pandeiro"); [m.cx(a, b, "vermelho") for a, b in (((3, 5, 7), (13, 6, 9)), ((3, 12, 7), (13, 13, 9)), ((3, 6, 7), (4, 12, 9)), ((12, 6, 7), (13, 12, 9)))]; m.cx((4, 6, 8.6), (12, 12, 8.8), "creme"); [m.cx((x, y, 7.4), (x + 1.2, y + 1.2, 8.6), "ouro") for x, y in ((2.6, 8.4), (12.2, 8.4), (7.4, 4.6), (7.4, 12.2))]
m = P("mao_presente"); m.cx((4, 4, 5), (12, 11, 12), "ceu"); m.cx((7.4, 3.9, 4.9), (8.6, 11.1, 12.1), "vermelho"); m.cx((6, 11, 7.6), (10, 12.4, 9.4), "vermelho")

# ================================================================ Bichos: partes com a origem no encaixe (8, 8, 8)
def cao(v, p, claro, orelha):
    c = P(f"cao_{v}_corpo"); c.cx((5, 5.4, 2), (11, 11, 14), p); c.cx((4.7, 5, 8.6), (11.3, 11.6, 14.4), p, faces={"south": claro}); c.cx((5.8, 5, 2.6), (10.2, 5.5, 13.8), claro)
    h = P(f"cao_{v}_cabeca"); h.cx((5, 7, 7), (11, 12.6, 12), p); h.cx((6.2, 7, 12), (9.8, 9.6, 15.4), claro); h.cx((7.2, 9, 14.6), (8.8, 10, 15.7), "ponto"); h.cx((7.4, 6.6, 13), (8.6, 7.1, 15.2), "rosado")
    for x in (5.7, 9.2):
        h.cx((x, 10, 11.9), (x + 1.1, 11.3, 12.1), "ponto"); h.cx((x + .6, 10.7, 12.05), (x + .95, 11.1, 12.15), "cao_branco")
    h.cx((3.9, 8.4, 8.2), (5.1, 12.6, 10.8), orelha, rot("z", -10, (5, 12.6, 9))); h.cx((10.9, 8.4, 8.2), (12.1, 12.6, 10.8), orelha, rot("z", 10, (11, 12.6, 9))); h.cx((6.6, 12.6, 9), (9.4, 13, 12), claro)
    e = P(f"cao_{v}_perna"); e.cx((6.9, 2.6, 6.9), (9.1, 8.6, 9.1), p); e.cx((6.7, 2, 6.8), (9.3, 3.4, 9.7), claro)
    t = P(f"cao_{v}_rabo"); t.cx((7.1, 7.6, 7.1), (8.9, 13.6, 8.9), p, rot("x", -22.5)); t.cx((7.2, 12.6, 4.4), (8.8, 15, 6.4), claro)


def gato(v, p, claro, ponta, olho):
    c = P(f"gato_{v}_corpo"); c.cx((5.8, 5.6, 2.4), (10.2, 10, 13.6), p); c.cx((6.2, 5.3, 3), (9.8, 5.7, 13.2), claro); c.cx((6.4, 6, 13.6), (9.6, 9.6, 14), claro)
    h = P(f"gato_{v}_cabeca"); h.cx((5.3, 7, 7.4), (10.7, 11.8, 11.8), p); h.cx((6.5, 7.2, 11.8), (9.5, 9, 13), claro); h.cx((7.5, 8.6, 12.9), (8.5, 9.2, 13.2), "rosado")
    for x in (5.8, 8.9):
        h.cx((x, 9.3, 11.7), (x + 1.3, 10.6, 11.9), olho); h.cx((x + .45, 9.3, 11.85), (x + .85, 10.6, 11.95), "ponto")
    for x in (5.4, 8.9):
        h.cx((x, 11.8, 9), (x + 1.8, 13.2, 10.2), ponta); h.cx((x + .4, 13.2, 9.2), (x + 1.4, 14, 10), ponta); h.cx((x + .5, 11.8, 10.15), (x + 1.3, 13, 10.3), "rosado")
    for y in (7.8, 8.4):
        h.cx((3.8, y, 12.1), (6.5, y + .12, 12.2), "branco"); h.cx((9.5, y, 12.1), (12.2, y + .12, 12.2), "branco")
    e = P(f"gato_{v}_perna"); e.cx((7.1, 3, 7.1), (8.9, 8.6, 8.9), p); e.cx((7, 2.6, 7), (9, 3.8, 9.3), ponta)
    t = P(f"gato_{v}_rabo"); t.cx((7.4, 7.6, 7.4), (8.6, 13, 8.6), p); t.cx((7.4, 13, 6.4), (8.6, 17, 7.6), p); t.cx((7.35, 16.6, 6.9), (8.65, 18.4, 8.2), ponta)


cao("caramelo", "caramelo", "caramelo_claro", "canela"); cao("preto", "cao_preto", "cao_branco", "cao_preto"); cao("cinza", "cinza", "cinza_claro", "metal_escuro")
gato("tigrado", "tigrado", "tigrado_claro", "tigrado", "olho_verde"); gato("preto", "gato_preto", "gato_preto", "gato_preto", "olho_mel"); gato("siames", "siames", "siames", "siames_escuro", "olho_azul")
m = P("coleira"); m.cx((5.2, 7, 7), (10.8, 8, 11), "coleira"); m.cx((7.4, 6, 11), (8.6, 7.2, 11.4), "ouro")

# ================================================================ Arquivos
REC = {
    "bola": {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": ["CWC", "WSW", "CWC"], "key": {"C": "minecraft:leather", "W": "#minecraft:wool", "S": "minecraft:slime_ball"}},
    "pipa": {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": ["PSP", "SPS", " F "], "key": {"P": "minecraft:paper", "S": "minecraft:stick", "F": "minecraft:string"}},
    "camera_fotografica": {"type": "minecraft:crafting_shaped", "category": "equipment", "pattern": ["IRI", "LGL", "III"], "key": {"I": "minecraft:iron_ingot", "R": "minecraft:redstone", "L": "minecraft:leather", "G": "minecraft:glass"}},
    "racao": {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ["minecraft:wheat", "minecraft:carrot", "minecraft:bone_meal"]},
}


def gravar():
    for n, m in PC.items():
        for el in m.el:
            assert all(-16 <= q <= 32 for q in el["from"] + el["to"]) and all(p <= q for p, q in zip(el["from"], el["to"])), (n, el)
            if "rotation" in el:
                assert el["rotation"]["angle"] in (-45, -22.5, 0, 22.5, 45) or abs(el["rotation"]["angle"]) <= 45
        salvar(f"{L}/models/item/{n}.json", m.json())
        salvar(f"{L}/items/{n}.json", {"model": {"type": "minecraft:model", "model": f"{NL}:item/{n}"}})
    for n in ITENS:
        salvar(f"{A}/items/{n}.json", {"model": {"type": "minecraft:model", "model": f"{NL}:item/{n}"}})
    for n, r_ in REC.items():
        salvar(f"{R}/data/{MOD}/recipe/{n}.json", {**r_, "result": {"id": f"{MOD}:{n}", "count": 4 if n == "racao" else 1}})
    import lazer_sons
    leg = lazer_sons.recursos()
    extra = json.load(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "lazer_textos.json"), encoding="utf-8")) if os.path.exists(os.path.join(os.path.dirname(os.path.abspath(__file__)), "lazer_textos.json")) else {"pt_br": {}, "en_us": {}}
    salvar(f"{L}/lang/pt_br.json", {**PT, **leg["pt_br"], **extra["pt_br"]})
    salvar(f"{L}/lang/en_us.json", {**EN, **leg["en_us"], **extra["en_us"]})


def bicho(tipo, v, coleira=True):
    """Bicho montado, só para a prévia."""
    t = P("_x"); del PC["_x"]
    alt = 8 if tipo == "cao" else 7
    def junta(parte, dx, dy, dz):
        o = PC[parte]
        t.tex.update(o.tex)
        for el in o.el:
            n = json.loads(json.dumps(el))
            n["from"], n["to"] = [a + b for a, b in zip(n["from"], (dx, dy, dz))], [a + b for a, b in zip(n["to"], (dx, dy, dz))]
            if "rotation" in n:
                n["rotation"]["origin"] = [a + b for a, b in zip(n["rotation"]["origin"], (dx, dy, dz))]
            t.el.append(n)
    b = f"{tipo}_{v}_"
    junta(b + "corpo", 0, 0, 0); junta(b + "cabeca", 0, 3 if tipo == "cao" else 2, 5.4); junta(b + "rabo", 0, 1.6, -6)
    for x, z in ((-1.9, 4.4), (1.9, 4.4), (-1.9, -4.4), (1.9, -4.4)):
        junta(b + "perna", x * (1 if tipo == "cao" else .8), -2, z)
    if coleira:
        junta("coleira", 0, 2.6 if tipo == "cao" else 1.8, 4.6)
    t.escala = .62
    return t


if __name__ == "__main__":
    gravar()
    if len(sys.argv) > 1:
        ver = {n: m for n, m in PC.items() if not (n.startswith("cao_") or n.startswith("gato_"))}
        for m in ver.values():
            q = max(max(abs(v - 8) for v in el["from"] + el["to"]) for el in m.el)
            m.escala = min(1.1, 9.5 / q)
        for t, vs in (("cao", ("caramelo", "preto", "cinza")), ("gato", ("tigrado", "preto", "siames"))):
            for v in vs:
                ver[t + " " + v] = bicho(t, v)
        base.previa(sys.argv[1], ver, 9, 170)
    print(len(PC), "peças")
