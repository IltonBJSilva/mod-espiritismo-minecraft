"""Comércio e socorro em 3D: moeda e cédulas de vintém, encomenda, caixa registradora, caixa eletrônico, extintor, hidrante e a
chama dos incêndios. Gera texturas, modelos, blockstates, itens, loot, receitas, etiquetas e traduções.

Uso (na pasta do workspace):  python arte_fonte/comercio_3d.py [previa.png]
A frente dos blocos é o NORTE. Dinheiro de fantasia: nenhum desenho copia cédula ou moeda de verdade.
"""
import json
import os
import sys

from PIL import Image

import modelos_3d as base
from modelos_3d import A, NS, M, material, mult, salvar, canelado
from cidade_3d import mostra, TX, R, D, TUDO

BL = {}
for n, cor, v, d in [("vintem_ouro", (222, 172, 66), 6, None), ("vintem_borda", (176, 124, 38), 5, canelado), ("cedula_verde", (126, 176, 134), 4, None), ("cedula_azul", (116, 150, 196), 4, None),
                     ("papelao", (190, 146, 96), 5, None), ("fita_parda", (222, 192, 140), 3, None), ("etiqueta", (244, 240, 228), 2, lambda x, y, c: (90, 90, 96) if y in (4, 7, 10) and 2 < x < 13 else c),
                     ("registradora", (122, 62, 48), 4, None), ("registradora_clara", (222, 206, 176), 4, None), ("caixa_azul", (44, 78, 122), 4, None), ("vermelho_fogo", (204, 44, 34), 4, None),
                     ("preto_fosco", (32, 34, 38), 2, None), ("aco_polido", (170, 178, 186), 4, None)]:
    material(n, cor, v, d)


def desenho(nome, fundo, linhas, cores):
    im = Image.new("RGBA", (16, 16), (*fundo, 255))
    for y, l in enumerate(linhas):
        for x, ch in enumerate(l):
            if ch in cores:
                im.putpixel((x, y), (*cores[ch], 255))
    im.save(os.path.join(TX, nome + ".png"))


# Moeda: um ramo com três folhas. Cédulas: flor no meio e o valor nos cantos.
desenho("face_vintem", (222, 172, 66), ["................", ".......oo.......", "......oOOo......", "......oOOo......", ".......oo.......", "...oo..ss..oo...", "..oOOo.ss.oOOo..", "..oOOOossoOOOo..",
                                       "...oOOossoOOo...", "....ooosooo.....", ".......ss.......", ".......ss.......", ".....dddddd.....", "....dddddddd....", "................", "................"],
        {"o": (156, 104, 28), "O": (250, 216, 122), "s": (156, 104, 28), "d": (196, 144, 48)})
D1, D5, D0 = ["##.", ".#.", ".#.", ".#.", "###"], ["###", "#..", "##.", "..#", "##."], ["###", "#.#", "#.#", "#.#", "###"]


def cedula(nome, c, a, b):
    im = Image.new("RGBA", (16, 16), (*c, 255))
    esc, cl = mult(c, .55), mult(c, 1.28)
    for x in range(16):
        for y in range(16):
            if x in (0, 15) or y in (0, 15):
                im.putpixel((x, y), (*esc, 255))
            elif (x + y) % 5 == 0:
                im.putpixel((x, y), (*mult(c, 1.1), 255))
            if (x - 11) ** 2 + (y - 8) ** 2 < 11:
                im.putpixel((x, y), (*(cl if (x - 11) ** 2 + (y - 8) ** 2 > 2 else (232, 200, 104)), 255))
    for k, dig in enumerate((a, b)):
        for y, l in enumerate(dig):
            for x, ch in enumerate(l):
                if ch == "#":
                    im.putpixel((1 + k * 4 + x, 5 + y), (*mult(c, .35), 255))
    im.save(os.path.join(TX, nome + ".png"))


cedula("face_10", (126, 176, 134), D1, D0)
cedula("face_50", (116, 150, 196), D5, D0)
desenho("tela_caixa", (18, 44, 62), ["................", ".wwwwwwwwwwwwww.", "................", "..gggg..gggggg..", "................", "..bbbbb..bbbbb..", "..bbbbb..bbbbb..", "................", "..bbbbb..bbbbb..",
                                   "..bbbbb..bbbbb..", "................", "..bbbbb..yyyyy..", "..bbbbb..yyyyy..", "................", "................", "................"],
        {"w": (220, 236, 244), "g": (120, 200, 170), "b": (70, 130, 176), "y": (232, 190, 84)})
desenho("visor_registradora", (24, 34, 28), ["", "", "", "", "", ".g.ggg.ggg.ggg..", ".g...g.g.g.g.g..", ".g..g..g.g.g.g..", ".g.g...g.g.g.g..", ".g.ggg.ggg.ggg.."], {"g": (126, 240, 140)})
desenho("teclas", (52, 44, 42), ["", ".aa.aa.aa.aa.r..", ".aa.aa.aa.aa.r..", "", ".aa.aa.aa.aa.r..", ".aa.aa.aa.aa.r..", "", ".aa.aa.aa.aa.v..", ".aa.aa.aa.aa.v..", "", ".aa.aa.aa.aa.v..", ".aa.aa.aa.aa.v.."],
        {"a": (236, 228, 208), "r": (206, 70, 58), "v": (92, 172, 104)})


def peca(nome, **k):
    m = M("com_" + nome, display=k.pop("d", None) or mostra(), bloco=True, **k)
    del base.MODELOS["com_" + nome]
    BL[nome] = m
    return m


def de_frente(gui=1.0, giro=(12, 160, 0)):
    d = mostra(gui)
    d["gui"] = {"rotation": list(giro), "translation": [0, 0, 0], "scale": [gui] * 3}
    d["firstperson_righthand"] = {"rotation": [0, 170, 0], "translation": [0, 3, 0], "scale": [.5] * 3}
    d["firstperson_lefthand"] = d["firstperson_righthand"]
    d["thirdperson_righthand"] = {"rotation": [60, 0, 0], "translation": [0, 2, 1], "scale": [.4] * 3}
    return d


# ------------------------------------------------------------------ Dinheiro
m = peca("vintem", d=de_frente(1.25))
for a, b in (((5, 2.5), (11, 13.5)), ((3.4, 4), (12.6, 12)), ((2.5, 5.4), (13.5, 10.6))):
    m.cx((a[0], a[1], 7.3), (b[0], b[1], 8.7), "vintem_borda")
for z0, z1, so in ((7.1, 7.3, "north"), (8.7, 8.9, "south")):
    for a, b in (((5, 3.2), (11, 12.8)), ((4, 4.4), (12, 11.6)), ((3.2, 5.8), (12.8, 10.2))):
        m.cx((a[0], a[1], z0), (b[0], b[1], z1), "vintem_ouro", faces={so: ("face_vintem", [a[0], 16 - b[1], b[0], 16 - a[1]])})
for nome, face, lado, macos in (("cedula_10", "face_10", "cedula_verde", 1), ("cedula_50", "face_50", "cedula_azul", 2)):
    m = peca(nome, d=de_frente(1.0, (18, 155, 6)))
    for k in range(macos):
        y = 4.2 + k * 1.2
        m.cx((.6 + k, y, 7.4 + k * .9), (14.4 + k, y + 7.4, 7.9 + k * .9), lado, faces={"north": (face, TUDO), "south": (face, TUDO)})
    if macos > 1:
        m.cx((7, 4, 7.2), (8.8, 13, 9), "etiqueta")

# ------------------------------------------------------------------ Encomenda
m = peca("encomenda", d=mostra(.8))
m.cx((2, 0, 3), (14, 9, 13), "papelao")
m.cx((7, -.05, 2.9), (9, 9.1, 13.1), "fita_parda")
m.cx((1.9, 3.8, 2.95), (14.1, 4.9, 13.05), "fita_parda")
m.cx((9.8, 9, 4.4), (13.2, 9.15, 7.6), "etiqueta")
m.cx((6.6, 9, 7.2), (9.4, 10.2, 8.8), "la_clara")

# ------------------------------------------------------------------ Caixa registradora
m = peca("caixa_registradora", d=mostra(.72, 1, 205))
m.cx((2, 0, 2.6), (14, 3.4, 14), "registradora", faces={"up": "registradora_clara"})
m.cx((3, .7, 2.2), (13, 2.7, 2.6), "registradora_clara")
m.cx((7, 1.3, 1.7), (9, 2.1, 2.2), "aco_polido")
m.cx((2.6, 3.4, 3.4), (13.4, 5, 13.4), "registradora_clara")
m.cx((3, 5, 4), (13, 6.4, 9), "preto_fosco", faces={"up": ("teclas", TUDO)}, rot={"origin": [8, 5, 9], "axis": "x", "angle": -22.5})
m.cx((2.6, 5, 9), (13.4, 9.4, 13.4), "registradora")
m.cx((3.4, 9.4, 10), (12.6, 13, 12.4), "registradora")
m.cx((4, 9.9, 9.8), (12, 12.5, 10), "visor_registradora", faces={"north": ("visor_registradora", [0, 4, 16, 11])}, luz=10, so=("north",))
m.cx((13.4, 5.6, 10.6), (14.4, 6.6, 11.6), "aco_polido")
m.cx((14, 6, 10.8), (14.6, 9.6, 11.4), "aco_polido")
m.cx((9.6, 9.4, 12.4), (12, 11, 13.2), "etiqueta")

# ------------------------------------------------------------------ Caixa eletrônico (um bloco e meio de altura)
m = peca("caixa_eletronico", d=mostra(.5, -2, 205))
m.cx((1, 0, 4), (15, 10, 15), "caixa_azul")
m.cx((1, 10, 8), (15, 24, 15), "caixa_azul")
m.cx((.6, 23, 5), (15.4, 26, 15), "aco_polido")
m.cx((2.6, 23.6, 4.8), (13.4, 25.4, 5), "luz", luz=12, so=("north",))
m.cx((3, 12.6, 7.6), (13, 21.6, 8), "tela_caixa", faces={"north": ("tela_caixa", TUDO)}, luz=12)
m.cx((1.6, 10, 4), (14.4, 10.6, 8), "aco_polido")
m.cx((3, 10.6, 4.6), (8.4, 11, 7.6), "preto_fosco", faces={"up": ("teclas", [0, 0, 12, 12])})
m.cx((9.6, 10.6, 5.4), (13, 11.4, 7.6), "preto_fosco")
m.cx((10, 11.4, 6), (12.6, 11.6, 6.6), "cedula_verde", luz=6)
m.cx((4, 5, 3.6), (12, 7, 4), "preto_fosco")
m.cx((4.6, 5.6, 3), (11.4, 5.8, 4), "face_10")

# ------------------------------------------------------------------ Extintor e hidrante
m = peca("extintor", d=mostra(.85, 0, 205))
m.cx((5.2, 0, 5.2), (10.8, .8, 10.8), "preto_fosco")
m.cx((5, .8, 5.6), (11, 10, 10.4), "vermelho_fogo")
m.cx((5.6, .8, 5), (10.4, 10, 11), "vermelho_fogo")
m.cx((5.8, 10, 5.8), (10.2, 11, 10.2), "vermelho_fogo")
m.cx((7.2, 11, 7.2), (8.8, 12.4, 8.8), "aco_polido")
m.cx((6.8, 12.4, 4.6), (9.2, 13.1, 9.6), "preto_fosco")
m.cx((7.2, 13.5, 4.2), (8.8, 14, 9.6), "preto_fosco", rot={"origin": [8, 13.5, 9], "axis": "x", "angle": 22.5})
m.cx((10.2, 11.4, 7.6), (11.8, 12.2, 8.4), "preto_fosco")
m.cx((11, 4, 7.6), (11.8, 12.2, 8.4), "preto_fosco")
m.cx((10.8, 2.6, 7.4), (12, 4, 8.6), "preto_fosco")
m.cx((6, 3.4, 4.9), (10, 7.6, 5), "etiqueta", faces={"north": ("etiqueta", TUDO)}, so=("north",))
m = peca("hidrante", d=mostra(.78, 0, 205))
m.cx((4, 0, 4), (12, 1.6, 12), "vermelho_fogo")
m.cx((5, 1.6, 5), (11, 10.4, 11), "vermelho_fogo")
m.cx((4.4, 10.4, 4.4), (11.6, 11.6, 11.6), "aco_polido")
m.cx((5.4, 11.6, 5.4), (10.6, 13.6, 10.6), "vermelho_fogo")
m.cx((7, 13.6, 7), (9, 14.8, 9), "aco_polido")
m.cx((6, 5.4, 3), (10, 9.2, 5), "vermelho_fogo")
m.cx((6.6, 6, 2.2), (9.4, 8.6, 3), "aco_polido")
for x in (3, 11):
    m.cx((x, 6, 6.6), (x + 2, 8.8, 9.4), "vermelho_fogo")
    m.cx((2.4 if x == 3 else 13, 6.6, 7.2), (3 if x == 3 else 13.6, 8.2, 8.8), "aco_polido")

NOVOS = {
    "vintem": ("Vintém", "Vintém Coin", "Dinheiro da cidade. Clique para guardar na carteira.", "City money. Click to put it in your wallet."),
    "cedula_10": ("Cédula de 10 Vinténs", "10 Vintém Note", "Clique para guardar na carteira.", "Click to put it in your wallet."),
    "cedula_50": ("Cédula de 50 Vinténs", "50 Vintém Note", "Clique para guardar na carteira.", "Click to put it in your wallet."),
    "encomenda": ("Encomenda", "Parcel", "Leve até quem espera por ela e receba pelo serviço.", "Take it to whoever is waiting and get paid."),
    "caixa_registradora": ("Caixa Registradora", "Cash Register", "Numa loja, clique para comprar, vender ou pegar serviço.", "In a shop, click to buy, sell or take a job."),
    "caixa_eletronico": ("Caixa Eletrônico", "Cash Machine", "Saldo, saque e câmbio de esmeraldas.", "Balance, withdrawals and emerald exchange."),
    "extintor": ("Extintor", "Fire Extinguisher", "Segure o clique mirando a base da chama. Incêndio grande é com os bombeiros: 193.", "Hold click aiming at the base of the flame. For big fires call the fire department."),
    "hidrante": ("Hidrante", "Fire Hydrant", "Enfeite para as calçadas. Não pare o carro na frente dele.", "Sidewalk decoration. Do not park in front of it."),
}
BLOCOS = ("caixa_registradora", "caixa_eletronico", "hidrante")
I, N_ = "minecraft:iron_ingot", "minecraft:iron_nugget"
FORMA = {"caixa_registradora": (["NGN", "IRI", "III"], {"N": N_, "I": I, "G": "minecraft:glass_pane", "R": "minecraft:redstone"}, 1),
         "caixa_eletronico": (["IGI", "IRI", "IEI"], {"I": I, "G": "minecraft:glass_pane", "R": "minecraft:redstone", "E": "minecraft:emerald"}, 1),
         "extintor": (["N ", "IR", "IW"], {"N": N_, "I": I, "R": "minecraft:red_dye", "W": "minecraft:water_bucket"}, 1), "hidrante": ([" N ", "IRI", " I "], {"N": N_, "I": I, "R": "minecraft:red_dye"}, 2)}


def gravar():
    ref = lambda n: f"{NS}:block/comercio_{n}"
    for n, m in BL.items():
        salvar(f"{A}/models/block/comercio_{n}.json", m.json())
        salvar(f"{A}/items/{n}.json", {"model": {"type": "minecraft:model", "model": ref(n)}})
    for n in BLOCOS:
        salvar(f"{A}/blockstates/{n}.json", {"variants": {f"facing={l}": {"model": ref(n), **({"y": y} if y else {})} for l, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
        salvar(f"{D}/loot_table/blocks/{n}.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{n}", "pools": [
            {"rolls": 1.0, "conditions": [{"condition": "minecraft:survives_explosion"}], "entries": [{"type": "minecraft:item", "name": f"{NS}:{n}"}]}]})
    # A chama usa os modelos do fogo do próprio jogo.
    salvar(f"{A}/blockstates/chama_predio.json", {"multipart": [
        {"apply": [{"model": f"minecraft:block/fire_floor{k}", **({"y": y} if y else {})} for k in (0, 1)]} for y in (0, 90, 180, 270)]})
    for n, (pad, chave, q) in FORMA.items():
        salvar(f"{D}/recipe/comercio_{n}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": chave, "pattern": pad, "result": {"id": f"{NS}:{n}", **({"count": q} if q > 1 else {})}})
    arq = f"{R}/data/minecraft/tags/block/mineable/pickaxe.json"
    t = json.load(open(arq, encoding="utf-8"))
    t["values"] = sorted(set(t["values"]) | {f"{NS}:{n}" for n in BLOCOS})
    salvar(arq, t)
    for lingua, k in (("pt_br", 0), ("en_us", 1)):
        arq = f"{R}/assets/espiritismo_nomes/lang/{lingua}.json"
        lang = json.load(open(arq, encoding="utf-8"))
        for i, d in NOVOS.items():
            lang[f"{'block' if i in BLOCOS else 'item'}.{NS}.{i}"], lang[f"tooltip.{NS}.{i}"] = d[k], d[2 + k]
        lang[f"block.{NS}.chama_predio"] = ("Chama", "Flame")[k]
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
        base.previa(sys.argv[1], BL, W=4, S=300)
