"""Coisas da vida dos moradores: o buquê (3D) e as skins das crianças.
Gera texturas, modelos, definição de item, receita e traduções (assets/espiritismo_gente).

Uso (na pasta do workspace):  python -X utf8 arte_fonte/gente_3d.py [previa.png]
"""
import json
import os
import random
import sys

from PIL import Image

import modelos_3d as base
from modelos_3d import A, NS, M, material, salvar
from cidade_3d import R, D

BL = {}
for n, cor, v in [("fita_buque", (178, 58, 50), 4), ("papel_buque", (246, 232, 214), 3), ("rosa_buque", (226, 84, 116), 8), ("branca_buque", (250, 246, 238), 4), ("lilas_buque", (176, 132, 206), 8), ("haste", (92, 150, 74), 8)]:
    material(n, cor, v, None)


def peca(nome, **k):
    m = M("gen_" + nome, display=k.pop("d"), bloco=True, **k)
    del base.MODELOS["gen_" + nome]
    BL[nome] = m
    return m


def na_mao(gui, giro=(0, 0, 0), sobe=0, mao=(0, 0, 0), gira_mao=(0, 0, 0), k=.6, desce=0):
    return {"gui": {"rotation": list(giro), "translation": [0, sobe, 0], "scale": [gui] * 3}, "ground": {"translation": [0, 3, 0], "scale": [.4] * 3}, "fixed": {"scale": [.6] * 3},
            "thirdperson_righthand": {"rotation": list(gira_mao), "translation": list(mao), "scale": [k] * 3},
            "firstperson_righthand": {"rotation": [0, 15, 8], "translation": [0, 1 + desce, 0], "scale": [.6] * 3}, "firstperson_lefthand": {"rotation": [0, 15, 8], "translation": [0, 1 + desce, 0], "scale": [.6] * 3}}


# ------------------------------------------------------------------ Buquê
m = peca("buque_flores", d=na_mao(.85, (15, 25, -20), 0, (0, 3, 1), (-25, 0, 0), .6))
for r, y0, y1 in ((1.2, 1, 4), (2, 3.6, 6.4), (3, 6, 8.6)):
    m.cx((8 - r, y0, 8 - r), (8 + r, y1, 8 + r), "papel_buque")
m.cx((6.4, 3.4, 6.2), (9.6, 4.3, 9.8), "fita_buque")
rnd = random.Random(7)
for k, (x, z, y) in enumerate([(8, 8, 11.4), (5.4, 6.6, 9.9), (10.4, 6.4, 10.2), (6, 10.2, 10.1), (10.2, 9.9, 9.7), (8, 5.2, 9.6), (8.1, 11.2, 9.4)]):
    t = ("rosa_buque", "branca_buque", "lilas_buque")[k % 3]
    m.cx((x - .3, 7.5, z - .3), (x + .3, y, z + .3), "haste")
    m.cx((x - 1.4, y, z - .75), (x + 1.4, y + 1.7, z + .75), t)
    m.cx((x - .75, y + .02, z - 1.4), (x + .75, y + 1.68, z + 1.4), t)
    m.cx((x - .6, y + 1.5, z - .6), (x + .6, y + 2.1, z + .6), "petala_clara")
    if k:
        m.cx((x - 1.2, y - 1.2, z - .3), (x + 1.2, y - .7, z + .3), "haste")

# ------------------------------------------------------------------ Crianças: roupa colorida, sem rugas nem barba
def criancas():
    import pessoas as p
    r = random.Random(1869)
    cores = ("E9B44C", "E07A5F", "6FB3B8", "8FC172", "B089C9", "F2A7B5", "5E8FD0", "F4D35E")
    for sexo in "mf":
        for n in range(5):
            pele = p.PELE[("morena", "negra", "clara", "parda", "escura")[(n * 2 + (sexo == "f")) % 5]]
            escuro = pele in (p.PELE["negra"], p.PELE["escura"])
            roupa = ("vestido_0", "camisa_2", "vestido_3", "trabalho_0", "vestido_1")[n] if sexo == "f" else ("camisa_2", "trabalho_0", "camisa_3", "camisa_0", "trabalho_2")[n]
            yield f"cidadaos/crianca_{sexo}_{n}", p.compor(pele=pele, sexo=sexo, rosto=(1, 5, 1, 5, 1)[n], iris="3B2A20", cabelo=((1, 4, 6, 7, 3) if sexo == "f" else (0, 3, 7, 1, 9))[n],
                                                           cor_cabelo=p.CAB["preto" if escuro or n % 2 else r.choice(("castanho", "claro", "loiro"))], roupa=roupa, a=cores[(n * 3 + (sexo == "f")) % 8],
                                                           b=("4E6482", "7A5236", "5E6A52")[n % 3])


NOMES = {  # pt, en, dica pt, dica en
    "buque_flores": ("Buquê de Flores", "Flower Bouquet", "Presente para quem se quer bem.", "A gift for someone dear."),
}
FORMA = {"buque_flores": (["RDA", " P "], {"R": "minecraft:poppy", "D": "minecraft:oxeye_daisy", "A": "minecraft:allium", "P": "minecraft:paper"})}


def gravar():
    for n, m in BL.items():
        salvar(f"{A}/models/block/gente_{n}.json", m.json())
        salvar(f"{A}/items/{n}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:block/gente_{n}"}})
    for n, (pad, chave) in FORMA.items():
        salvar(f"{D}/recipe/gente_{n}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": chave, "pattern": pad, "result": {"id": f"{NS}:{n}"}})
    for lingua, k in (("pt_br", 0), ("en_us", 1)):
        arq = f"{R}/assets/espiritismo_gente/lang/{lingua}.json"
        lang = json.load(open(arq, encoding="utf-8")) if os.path.exists(arq) else {}
        for i, d in NOMES.items():
            lang[f"item.{NS}.{i}"], lang[f"tooltip.{NS}.{i}"] = d[k], d[2 + k]
        lang[f"key.{NS}.pessoas"] = ("Diário de pessoas", "People diary")[k]
        salvar(arq, lang)
    r = list(criancas())
    for n, im in r:
        im.save(os.path.join(A, "textures", n + ".png"))
    return r


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    skins = gravar()
    for m in BL.values():
        for e in m.el:
            assert all(-16 <= q <= 32 for q in e["from"] + e["to"]) and all(p <= q for p, q in zip(e["from"], e["to"])), (m.nome, e["from"], e["to"])
            assert all(0 <= q <= 16 for fc in e["faces"].values() for q in fc["uv"]), (m.nome, e)
    print(len(BL), "modelos;", len(skins), "crianças")
    if len(sys.argv) > 1:
        import pessoas
        base.previa(sys.argv[1], BL, W=4, S=300)
        pessoas.previa(sys.argv[1].replace(".png", "_skins.png"), skins)
