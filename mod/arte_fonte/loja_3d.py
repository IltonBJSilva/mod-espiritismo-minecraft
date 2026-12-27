"""Móveis da loja própria em 3D: prateleira, vitrine de vidro, balcão e banca de ofertas.
Gera texturas, modelos, blockstates, itens, loot, receitas, etiquetas e traduções (assets/espiritismo_loja).

Uso (na pasta do workspace):  python arte_fonte/loja_3d.py [previa.png]
A frente dos blocos é o NORTE. Os produtos à mostra são desenhados pelo jogo (ExpositorRenderer), nas alturas das tábuas daqui.
"""
import json
import os
import sys

from PIL import Image

import modelos_3d as base
from modelos_3d import A, NS, M, material, mult, salvar, canelado, trama, veio
from cidade_3d import mostra, TX, R, D, TUDO

BL = {}


def etiquetas(x, y, c):
    """Régua de preços: etiquetas claras numa faixa colorida."""
    return mult(c, .8) if y % 4 == 3 else (250, 246, 232) if x % 8 in (2, 3, 4, 5) and y % 4 in (0, 1) else (90, 84, 80) if x % 8 in (3, 4) and y % 4 == 2 else c


def ripa(x, y, c):
    return mult(c, .7 if y % 4 == 3 else 1.06 if y % 4 == 0 else 1)


def almofadado(x, y, c):
    """Painel de madeira com moldura em baixo-relevo."""
    b = min(x, y, 15 - x, 15 - y)
    return mult(c, .74 if b == 2 else 1.12 if b == 3 and (x == 3 or y == 3) else 1.02 if b > 3 else .95)


for n, cor, v, d in [("madeira", (190, 140, 88), 5, veio), ("madeira_clara", (222, 182, 126), 4, veio), ("madeira_escura", (112, 72, 44), 4, veio), ("fundo", (238, 226, 200), 3, None), ("regua", (196, 72, 58), 2, etiquetas),
                     ("painel", (72, 128, 118), 3, almofadado), ("painel_faixa", (58, 104, 96), 3, None), ("tampo", (240, 236, 228), 3, lambda x, y, c: mult(c, .92 if (x * 5 + y * 3) % 19 == 0 else 1)), ("latao", (206, 166, 86), 5, None),
                     ("caixote", (208, 160, 102), 6, ripa), ("palha", (232, 204, 130), 10, trama), ("toldo_a", (208, 76, 62), 3, None), ("toldo_b", (248, 240, 226), 3, None), ("luz", (255, 244, 212), 1, None),
                     ("veludo", (150, 52, 62), 3, lambda x, y, c: mult(c, 1.05 if (x + y) % 2 else .95))]:
    material("loja_" + n, cor, v, d)

# Vidro limpo com um reflexo em diagonal.
im = Image.new("RGBA", (16, 16), (206, 236, 244, 34))
for y in range(16):
    for x in range(16):
        if (x + y) % 16 in (5, 6, 9):
            im.putpixel((x, y), (250, 254, 255, 92))
        if x in (0, 15) or y in (0, 15):
            im.putpixel((x, y), (214, 238, 244, 120))
im.save(os.path.join(TX, "loja_vidro.png"))
# Quadrinho de giz: uma porcentagem e riscos, sem palavra.
im = Image.new("RGBA", (16, 16), (46, 56, 52, 255))
for x, y in ((4, 3), (5, 3), (4, 4), (5, 4), (10, 9), (11, 9), (10, 10), (11, 10), (10, 3), (9, 4), (8, 5), (8, 6), (7, 7), (6, 8), (5, 9), (4, 10)):
    im.putpixel((x, y), (250, 236, 150, 255))
for x in range(3, 13):
    if x % 5:
        im.putpixel((x, 13), (236, 240, 236, 255))
im.save(os.path.join(TX, "loja_oferta.png"))


def L(t):
    if isinstance(t, tuple):
        return (L(t[0]), t[1])
    return "loja_" + t if os.path.exists(os.path.join(TX, "loja_" + t + ".png")) else t


def peca(nome, **k):
    m = M("loja_" + nome, display=k.pop("d", None) or mostra(), bloco=True, **k)
    del base.MODELOS["loja_" + nome]
    BL[nome] = m
    c0 = m.cx
    m.cx = lambda a, b, t, faces=None, **z: c0(a, b, L(t), faces={l: L(v) for l, v in faces.items()} if faces else None, **z)
    return m


# ------------------------------------------------------------------ Prateleira: três tábuas com régua de preços e cornija iluminada (28 de altura)
m = peca("prateleira_loja", d=mostra(.4, -3, 205), escala=.72)
m.cx((.4, 0, 4.6), (15.6, 2, 16), "madeira_escura")
m.cx((1, 2, 15), (15, 26, 15.8), "fundo")
for x in (0, 15):
    m.cx((x, 2, 5), (x + 1, 26, 16), "madeira")
    m.cx((x - .1 if x else 0, 24, 4.4), (x + 1, 26, 5), "madeira_escura")
for y in (2, 10, 18):
    m.cx((1, y, 5), (15, y + 1, 15), "madeira_clara")
    m.cx((1, y - .4, 4.3), (15, y + 1.4, 5), "regua", faces={"north": ("regua", [1, 0, 15, 4])})
m.cx((0, 26, 3.8), (16, 28, 16), "madeira_escura")
m.cx((1, 25.6, 5), (15, 26, 6), "luz", luz=13)
m.cx((.6, 27, 3.4), (15.4, 27.5, 3.8), "latao")

# ------------------------------------------------------------------ Vitrine: base de madeira, veludo, tábua de vidro no meio e tampo de vidro
m = peca("vitrine_loja", d=mostra(.6, 0, 205), vidros=("loja_vidro",))
m.cx((.4, 0, 1), (15.6, 1, 15.4), "madeira_escura")
m.cx((0, 1, .4), (16, 4.4, 16), "madeira", faces={"north": ("painel", [0, 3, 16, 7])})
m.cx((.8, 4.4, 1.2), (15.2, 5, 15.2), "veludo")
for x in (0, 15.2):
    for z in (.4, 15.2):
        m.cx((x, 4.4, z), (x + .8, 15, z + .8), "latao")
m.cx((0, 15, .4), (16, 16, 1.2), "latao")
m.cx((0, 15, 15.2), (16, 16, 16), "latao")
for x in (0, 15.2):
    m.cx((x, 15, 1.2), (x + .8, 16, 15.2), "latao")
m.cx((.8, 9.8, 7), (15.2, 10.2, 15.2), "vidro")
m.cx((1, 14.6, 1.3), (15, 15, 2), "luz", luz=13)
m.cx((.8, 4.4, .6), (15.2, 15, .8), "vidro", so=("north", "south"))
m.cx((.2, 4.4, 1.2), (.4, 15, 15.2), "vidro", so=("east", "west"))
m.cx((15.6, 4.4, 1.2), (15.8, 15, 15.2), "vidro", so=("east", "west"))
m.cx((.8, 15.4, 1.2), (15.2, 15.7, 15.2), "vidro", so=("up", "down"))
m.cx((.8, 5, 15.4), (15.2, 15, 15.8), "madeira")

# ------------------------------------------------------------------ Balcão: painel almofadado, rodapé e tampo de pedra
m = peca("balcao_loja", d=mostra(.62, 0, 205))
m.cx((0, 0, 2.6), (16, 1.6, 15), "madeira_escura")
m.cx((0, 1.6, 2), (16, 13.4, 15), "painel_faixa", faces={"north": ("painel", TUDO), "south": "madeira"})
m.cx((0, 12.2, 1.6), (16, 13.4, 2), "latao")
m.cx((0, 13.4, .6), (16, 16, 16), "tampo")
m.cx((0, 13.8, .4), (16, 14.4, .6), "latao")
m.cx((1, 4, 15), (15, 5, 15.8), "madeira_clara")
m.cx((1, 9, 15), (15, 10, 15.8), "madeira_clara")

# ------------------------------------------------------------------ Banca de ofertas: dois caixotes com palha em degrau, toldo listrado e quadrinho de giz
m = peca("banca_loja", d=mostra(.42, -3, 205), escala=.74)
for x in (.6, 14):
    m.cx((x, 0, 2), (x + 1.4, 5, 3.4), "madeira_escura")
    m.cx((x, 0, 13.6), (x + 1.4, 24, 15), "madeira_escura")
    m.cx((x, 22.6, 2.6), (x + 1.4, 23.6, 13.6), "madeira_escura")
m.cx((.6, 3, 3.4), (15.4, 4, 13.6), "madeira")
for y, z in ((4, 1), (9, 8)):
    m.cx((.4, y, z), (15.6, y + 5, z + .8), "caixote")
    m.cx((.4, y, z + 6), (15.6, y + 5, z + 6.8), "caixote")
    m.cx((.4, y, z + .8), (1.2, y + 5, z + 6), "caixote")
    m.cx((14.8, y, z + .8), (15.6, y + 5, z + 6), "caixote")
    m.cx((1.2, y + .4, z + .8), (14.8, y + 3, z + 6), "palha")
m.cx((1.2, 4, 8.8), (14.8, 9, 13.8), "caixote")
for i in range(8):
    t = "toldo_a" if i % 2 == 0 else "toldo_b"
    m.cx((i * 2, 24, 1), (i * 2 + 2, 24.8, 15.6), t)
    m.cx((i * 2, 21.6 if i % 2 == 0 else 22, .4), (i * 2 + 2, 24.8, 1), t)
m.cx((4.6, 4.6, .3), (11.4, 9.6, .9), "madeira_escura")
m.cx((5, 5, .1), (11, 9.2, .3), "oferta", faces={"north": ("oferta", TUDO)}, so=("north",))

NOVOS = {
    "prateleira_loja": ("Prateleira de Loja", "Shop Shelf", "Na sua loja, mostra o que há no estoque.", "In your shop, it shows what is in stock."),
    "vitrine_loja": ("Vitrine de Vidro", "Glass Display Case", "Na sua loja, mostra o que há no estoque.", "In your shop, it shows what is in stock."),
    "balcao_loja": ("Balcão de Loja", "Shop Counter", "Lado a lado, forma o balcão. A caixa registradora vai em cima.", "Side by side it forms the counter. The cash register goes on top."),
    "banca_loja": ("Banca de Ofertas", "Bargain Stand", "Na sua loja, mostra o que há no estoque.", "In your shop, it shows what is in stock."),
}
P_, S_, G_ = "#minecraft:planks", "minecraft:stick", "minecraft:glass_pane"
FORMA = {"prateleira_loja": (["PPP", "S S", "PPP"], {"P": "#minecraft:wooden_slabs", "S": P_}, 2), "vitrine_loja": (["GGG", "GSG", "PPP"], {"G": G_, "S": "#minecraft:wool", "P": P_}, 1),
         "balcao_loja": (["QQQ", "PPP", "PPP"], {"Q": "minecraft:quartz", "P": P_}, 3), "banca_loja": (["WWW", "S S", "PHP"], {"W": "#minecraft:wool", "S": S_, "P": P_, "H": "minecraft:wheat"}, 1)}
GIROS = (("north", 0), ("east", 90), ("south", 180), ("west", 270))


def gravar():
    ref = lambda n: f"{NS}:block/loja_{n}"
    for n, m in BL.items():
        salvar(f"{A}/models/block/loja_{n}.json", m.json())
        salvar(f"{A}/items/{n}.json", {"model": {"type": "minecraft:model", "model": ref(n)}})
        salvar(f"{A}/blockstates/{n}.json", {"variants": {f"facing={l}": {"model": ref(n), **({"y": y} if y else {})} for l, y in GIROS}})
        salvar(f"{D}/loot_table/blocks/{n}.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{n}", "pools": [
            {"rolls": 1.0, "conditions": [{"condition": "minecraft:survives_explosion"}], "entries": [{"type": "minecraft:item", "name": f"{NS}:{n}"}]}]})
        pad, chave, q = FORMA[n]
        salvar(f"{D}/recipe/loja_{n}.json", {"type": "minecraft:crafting_shaped", "category": "building", "key": chave, "pattern": pad, "result": {"id": f"{NS}:{n}", **({"count": q} if q > 1 else {})}})
    arq = f"{R}/data/minecraft/tags/block/mineable/axe.json"
    t = json.load(open(arq, encoding="utf-8"))
    t["values"] = sorted(set(t["values"]) | {f"{NS}:{n}" for n in NOVOS})
    salvar(arq, t)
    for lingua, k in (("pt_br", 0), ("en_us", 1)):
        lang = {}
        for i, d in NOVOS.items():
            lang[f"block.{NS}.{i}"], lang[f"tooltip.{NS}.{i}"] = d[k], d[2 + k]
        salvar(f"{R}/assets/espiritismo_loja/lang/{lingua}.json", lang)


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    gravar()
    for m in BL.values():
        for e in m.el:
            assert all(-16 <= q <= 32 for q in e["from"] + e["to"]) and all(p <= q for p, q in zip(e["from"], e["to"])), (m.nome, e["from"], e["to"])
            assert all(0 <= q <= 16 for fc in e["faces"].values() for q in fc["uv"]), (m.nome, e)
    print(len(BL), "modelos")
    if len(sys.argv) > 1:
        base.previa(sys.argv[1], BL, W=4, S=330)
