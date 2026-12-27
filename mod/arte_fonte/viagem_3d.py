"""Blocos da rodoviária e do metrô: painel de partidas, totem da entrada, mapa da linha, trilho e guarda-corpo. A frente é o NORTE.

Uso (na pasta do workspace):  python arte_fonte/viagem_3d.py [previa.png]
"""
import json
import os
import sys

from PIL import Image, ImageDraw, ImageFont

import modelos_3d as base
from modelos_3d import A, NS, M, material, salvar

R = os.path.join(A, "..", "..")
D = os.path.join(R, "data", NS)
BL = {}
AZUL, AMARELO, BRANCO, PRETO = (38, 92, 168), (244, 200, 70), (240, 242, 244), (22, 24, 30)
material("metro_azul", AZUL, 4)
material("metro_amarelo", AMARELO, 4)
material("metro_aco", (176, 184, 192), 4, lambda x, y, c: base.mult(c, .94 if y % 4 == 0 else 1))
material("metro_escuro", (40, 44, 52), 3)
material("metro_vidro", (176, 214, 230), 3, lambda x, y, c: (*c, 210 if y in (0, 15) else 84))
material("dormente", (92, 80, 70), 6, base.tabua)
material("brita", (84, 86, 92), 16)
material("rodoviaria_azul", (47, 93, 115), 4)
FONTE = ImageFont.truetype("C:/Windows/Fonts/arialbd.ttf", 13)


def tela(nome, w, h, f):
    im = Image.new("RGBA", (w, h), PRETO + (255,))
    d = ImageDraw.Draw(im)
    d.fontmode = "1"
    f(d, w, h)
    im.save(os.path.join(A, "textures", "block", "modelos", nome + ".png"))


def meio(d, w, y, t, cor, tam):
    fo = ImageFont.truetype("C:/Windows/Fonts/arialbd.ttf", tam)
    d.text(((w - d.textlength(t, font=fo)) / 2, y), t, fill=cor, font=fo)


def partidas(d, w, h):
    d.rectangle((0, 0, w, 14), fill=(47, 93, 115))
    meio(d, w, 1, "PARTIDAS", BRANCO, 11)
    for i in range(6):                                   # linhas do quadro: hora, destino e plataforma, em pontos
        y = 19 + i * 7
        for x0, n, c in ((4, 9, (255, 190, 90)), (18, 22 - i * 3 % 9, (255, 214, 140)), (w - 11, 5, (130, 220, 150))):
            for x in range(x0, x0 + n):
                if (x * 7 + i * 5) % 6:
                    d.line((x, y, x, y + 3), fill=c)


def metro(d, w, h):
    d.rectangle((0, 0, w, h), fill=AZUL)
    d.rectangle((0, h - 4, w, h), fill=AMARELO)
    meio(d, w, 3, "METRÔ", (255, 255, 255), 17)


def linha(d, w, h):
    d.rectangle((0, 0, w, h), fill=(236, 240, 244))
    d.rectangle((0, 0, w, 13), fill=AZUL)
    meio(d, w, 0, "LINHA AZUL", (255, 255, 255), 11)
    p = [(12, 42), (26, 25), (54, 25), (70, 34), (84, 34), (84, 50), (40, 56), (12, 56)]
    d.line(p + [p[0]], fill=AZUL, width=4)
    for x, y in (p[0], p[1], (54, 25), (84, 40), p[6]):
        d.ellipse((x - 4, y - 4, x + 4, y + 4), fill=(255, 255, 255), outline=PRETO)
        d.line((x + 6, y + 6, x + 14, y + 6), fill=(120, 130, 144))
    d.rectangle((0, h - 3, w, h), fill=AMARELO)


def seta(d, w, h):
    d.rectangle((0, 0, w, h), fill=BRANCO)
    d.rectangle((3, 3, w - 4, h - 4), fill=AZUL)
    for i in range(3):                                   # escada descendo
        d.rectangle((6 + i * 6, 8 + i * 6, 12 + i * 6, h - 7), fill=BRANCO)


def tunel():
    """Parede (metade de cima), teto e chão (faixa do meio) e luminária (canto de baixo) do túnel visto da janela."""
    import random
    q = random.Random(2)
    im = Image.new("RGBA", (64, 64))
    d = ImageDraw.Draw(im)
    for y in range(64):
        for x in range(64):
            k = q.randint(-5, 5) + (-16 if x % 32 == 0 or y == 31 else 6 if x % 32 == 1 else 0) - (10 if y > 26 and y < 32 else 0)
            c = (92 + k, 96 + k, 106 + k) if y < 32 else (62 + k, 64 + k, 72 + k)
            im.putpixel((x, y), c + (255,))
    for y, c in ((9, (38, 40, 48)), (11, (38, 92, 168)), (13, (38, 40, 48)), (22, (150, 132, 60))):   # cabos e faixa
        d.line((0, y, 63, y), fill=c)
        d.line((0, y + 1, 63, y + 1), fill=tuple(int(v * .6) for v in c))
    for x in (8, 40):
        d.rectangle((x, 8, x + 1, 15), fill=(130, 134, 140))
    d.rectangle((0, 56, 63, 63), fill=(255, 246, 214))
    im.save(os.path.join(A, "textures", "entity", "carros", "metro_tunel.png"))


tunel()
tela("painel_partidas_tela", 64, 64, partidas)
tela("metro_letreiro", 64, 24, metro)
tela("metro_linha", 96, 64, linha)
tela("metro_desce", 32, 32, seta)
MOSTRA = lambda k, sobe=0: {"gui": {"rotation": [30, 205, 0], "translation": [0, sobe, 0], "scale": [k] * 3}, "ground": {"translation": [0, 3, 0], "scale": [.2] * 3},
                            "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [.25] * 3}, "firstperson_righthand": {"rotation": [0, 135, 0], "scale": [.25] * 3}}
INTEIRA = [0, 0, 16, 16]


def bloco(nome, **k):
    m = BL[nome] = M(nome, bloco=True, **k)
    del base.MODELOS[nome]
    return m


p = bloco("painel_partidas", display=MOSTRA(.42, -3), escala=.6)
p.cx((-5, 0, 5), (21, 1.5, 11), "metro_escuro")
for x in (-3, 17):
    p.cx((x, 1.5, 7), (x + 2, 31, 9), "poste_metal")
p.cx((-5, 9, 6), (21, 31, 10), "rodoviaria_azul", faces={"north": ("painel_partidas_tela", INTEIRA), "south": ("painel_partidas_tela", INTEIRA)}, luz=9)
p.cx((-6, 31, 5.4), (22, 32, 10.6), "metro_aco")
p.cx((-6, 8, 5.4), (22, 9, 10.6), "metro_aco")
p.cx((3, 3, 5.6), (13, 8, 6.4), "branco_placa")              # caixa de passagens
p.cx((5, 4, 5.2), (11, 5, 5.6), "metro_amarelo")

t = bloco("totem_metro", display=MOSTRA(.42, -4), escala=.6)
t.cx((5, 0, 5), (11, 1.2, 11), "metro_escuro")
t.cx((7, 1.2, 7), (9, 21, 9), "metro_aco")
t.cx((-6, 21, 5.6), (22, 31.5, 10.4), "metro_azul", faces={"north": ("metro_letreiro", INTEIRA), "south": ("metro_letreiro", INTEIRA)}, luz=13)
t.cx((-6.6, 31.5, 5), (22.6, 32, 11), "metro_aco")
t.cx((4, 11, 6.2), (12, 19, 6.9), "branco_placa", faces={"north": ("metro_desce", INTEIRA)}, luz=8)
t.cx((4, 11, 9.1), (12, 19, 9.8), "branco_placa", faces={"south": ("metro_desce", INTEIRA)}, luz=8)

q = bloco("painel_metro", display=MOSTRA(.5), escala=.8)
q.cx((-8, 0, 14.6), (24, 16, 16), "metro_aco", faces={"north": "metro_escuro"})
q.cx((-7, 1, 14), (23, 15, 14.6), "metro_azul", faces={"north": ("metro_linha", INTEIRA)}, luz=10)

r = bloco("trilho_metro", display=MOSTRA(.3), escala=.5)       # um bloco só, no meio, cobre os três da via
r.cx((-16, 0, 0), (32, 3, 16), "brita")
for z in (1, 9):
    r.cx((-10, 3, z), (26, 5, z + 5), "dormente")
for x in (-5, 18):
    r.cx((x, 5, 0), (x + 3, 6, 16), "metro_escuro")
    r.cx((x + .7, 6, 0), (x + 2.3, 8, 16), "metro_aco")

g = bloco("guarda_corpo_metro", display=MOSTRA(.6), escala=1, vidros=("metro_vidro",))
for x in (0, 14.6):
    g.cx((x, 0, 14.2), (x + 1.4, 17, 15.8), "metro_aco")
g.cx((1.4, 2, 14.7), (14.6, 15, 15.3), "metro_vidro")
g.cx((0, 16, 13.8), (16, 17.6, 16), "metro_amarelo")
g.cx((0, 0, 14.4), (16, 1.6, 15.6), "metro_azul")

TEXTOS = {"painel_partidas": ("Painel de Partidas", "Departures Board", "Nas cidades, clique para viajar a outra cidade.", "In cities, click to travel to another city."),
          "totem_metro": ("Totem do Metrô", "Metro Sign", "Marca a escada de uma estação.", "Marks a station staircase."),
          "painel_metro": ("Mapa do Metrô", "Metro Map", "Na estação, clique para ver a linha.", "In a station, click to see the line."),
          "trilho_metro": ("Trilho do Metrô", "Metro Track", "Um bloco cobre a largura da via.", "One block covers the width of the track."),
          "guarda_corpo_metro": ("Guarda-corpo", "Guard Rail", "Encosta na borda do bloco.", "Hugs the edge of the block.")}
OUTROS = {"entity.%s.rodoviario" % NS: ("Ônibus de viagem", "Coach"), "entity.%s.trem_metro" % NS: ("Metrô", "Metro")}

if __name__ == "__main__":
    for n, m in BL.items():
        salvar(f"{A}/models/block/{n}.json", m.json())
        salvar(f"{A}/blockstates/{n}.json", {"variants": {f"facing={l}": {"model": f"{NS}:block/{n}", **({"y": y} if y else {})} for l, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
        salvar(f"{A}/items/{n}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:block/{n}"}})
        salvar(f"{D}/loot_table/blocks/{n}.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{n}", "pools": [
            {"rolls": 1.0, "conditions": [{"condition": "minecraft:survives_explosion"}], "entries": [{"type": "minecraft:item", "name": f"{NS}:{n}"}]}]})
        for e in m.el:
            assert all(-16 <= v <= 32 for v in e["from"] + e["to"]), (n, e["from"], e["to"])
    for k, l in enumerate(("pt_br", "en_us")):
        t = {x: v[k] for x, v in OUTROS.items()}
        for n, v in TEXTOS.items():
            t[f"block.{NS}.{n}"], t[f"tooltip.{NS}.{n}"] = v[k], v[2 + k]
        salvar(f"{R}/assets/espiritismo_viagem/lang/{l}.json", dict(sorted(t.items())))
    if len(sys.argv) > 1:
        base.previa(sys.argv[1], BL, W=3, S=420)
