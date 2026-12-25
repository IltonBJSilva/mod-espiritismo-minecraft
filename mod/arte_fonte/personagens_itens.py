"""Itens da área "personagens": ícones 16x16, modelos 3D, receitas, saque, blockstate do retrato e traduções.

Uso (na pasta do workspace):  python arte_fonte/personagens_itens.py [previa_itens_livros.png]
Rode depois de arte_fonte/personagens.py (que desenha os retratos da galeria).
"""
import json
import os
import sys

from PIL import Image, ImageDraw

import modelos_3d as m3
from itens_texturas import hexc, icone_livro, mul, nova, px
from modelos_3d import A, NS, M, material, mult, salvar

RES = os.path.join(A, "..", "..")
D = os.path.join(RES, "data", NS)
ICO = os.path.join(A, "textures", "item", "personagens")
os.makedirs(ICO, exist_ok=True)
m3.MODELOS.clear()

# ------------------------------------------------------------------ Volumes: capa, lombada, cor do desenho, desenho 6x5 e ingrediente próprio
VOLUMES = {
    "os_mensageiros": ("3f6fa8", "284a74", "f4ecd0", ["######", "##..##", "#.##.#", "#....#", "######"], "minecraft:feather", "Os Mensageiros"),
    "missionarios_da_luz": ("e0b13c", "a67a1e", "fffbe6", ["..##..", "#.##.#", ".####.", "#.##.#", "..##.."], "minecraft:glowstone_dust", "Missionários da Luz"),
    "obreiros_da_vida_eterna": ("4e7a66", "2f5144", "f0e2a6", ["..##..", ".####.", ".####.", "..##..", ".####."], "minecraft:candle", "Obreiros da Vida Eterna"),
    "no_mundo_maior": ("7a5a9a", "523a6c", "f2e2f8", ["..##..", ".####.", "######", ".#..#.", ".#..#."], "minecraft:amethyst_shard", "No Mundo Maior"),
    "libertacao": ("a8443a", "742a24", "ffe9d2", ["##....", "#.#...", "..##..", "...#.#", "....##"], "minecraft:iron_nugget", "Libertação"),
    "entre_a_terra_e_o_ceu": ("7fb7d8", "4f86a8", "ffffff", [".##...", "#####.", "......", "......", "######"], "minecraft:white_wool", "Entre a Terra e o Céu"),
    "nos_dominios_da_mediunidade": ("2f3f78", "1c2750", "c8dcff", [".####.", "#....#", "#.##.#", "#....#", ".####."], "minecraft:glass_pane", "Nos Domínios da Mediunidade"),
    "acao_e_reacao": ("8a6a3e", "5e4626", "f6e6c0", [".#..#.", "###.#.", ".#..#.", ".#.###", ".#..#."], "minecraft:wheat_seeds", "Ação e Reação"),
    "evolucao_em_dois_mundos": ("5a9a4e", "3a6a32", "fff2b8", ["##..##", "######", ".####.", "##..##", "#....#"], "minecraft:slime_ball", "Evolução em Dois Mundos"),
    "mecanismos_da_mediunidade": ("56606e", "363e4a", "8fe0f0", [".#....", "#.#...", "#.#.#.", "..#.#.", "...#.."], "minecraft:redstone", "Mecanismos da Mediunidade"),
    "sexo_e_destino": ("b86a7e", "82465a", "fff0f0", [".#..#.", "######", "######", ".####.", "..##.."], "minecraft:poppy", "Sexo e Destino"),
    "e_a_vida_continua": ("e68a4e", "a85a2a", "fff4c8", ["......", "..##..", ".####.", "######", "......"], "minecraft:sunflower", "E a Vida Continua..."),
}


def desenho(cor, linhas):
    c = hexc(cor)

    def f(img):
        for x in range(5, 11):
            px(img, x, 3, mul(c, .92))
        for y, l in enumerate(linhas):
            for x, k in enumerate(l):
                if k == "#":
                    px(img, 5 + x, 5 + y, c)
        for x in range(6, 10):
            px(img, x, 11, mul(c, .85))
    return f


def grava(im, nome):
    im.save(os.path.join(ICO, nome + ".png"))


for n, (capa, lomb, tinta, des, _, _) in VOLUMES.items():
    grava(icone_livro(hexc(capa), hexc(lomb), desenho(tinta, des)), n)
    m3.livro(n, "personagens/" + n)


def arte(cores, linhas):
    im = nova()
    for y, l in enumerate(linhas):
        for x, k in enumerate(l):
            if k in cores:
                im.putpixel((x, y), hexc(cores[k]))
    return im


# ------------------------------------------------------------------ Outros ícones
grava(icone_livro(hexc("7a4a2e"), hexc("4e2c1a"), desenho("e8c87a", ["#.####", "......", "#.####", "......", "#.####"])), "caderneta_livros")
grava(icone_livro(hexc("2e2a34"), hexc("1a1820"), desenho("e0b860", ["..##..", ".####.", "..##..", "..##..", "..##.."])), "manual_evangelico")
grava(arte({"o": "8a7a5a", "p": "f8f0da", "q": "e6dabc", "v": "b8483e", "t": "6a6250", "g": "4e8a5a"}, [
    "................", "................", "...oooooooooo...", "...opppppppqo...", "...ovvvvvvvvo...", "...opppppppqo...", "...opttttttqo...", "...opppppppqo...",
    "...optttttpqo...", "...opppppppqo...", "...opttttttqo...", "...opppppppqo...", "...opgpttttqo...", "...ogqqqqqqqo...", "...oooooooooo...", "................"]), "ficha_estudo")
grava(arte({"k": "3a3e48", "m": "8f98a8", "c": "9fd8ea", "w": "e6fbff", "l": "5aa6c4", "g": "e0b84e"}, [
    "................", "................", "................", ".kk..........kk.", ".km..........mk.", ".km..........mk.", ".kkkkkk..kkkkkk.", ".kwcclkkkkwcclk.",
    ".kccclkggkccclk.", ".kcclmk..kcclmk.", ".kllmmk..kllmmk.", "..kkkk....kkkk..", "................", "................", "................", "................"]), "psicoscopio_estudo")
grava(arte({"r": "a84a3a", "R": "7e3228", "p": "ead9b0", "q": "cdb988", "j": "ffd87a", "a": "8fd0e8", "v": "8ab86a", "k": "6a4a2e", "d": "7a5232"}, [
    ".......rr.......", "......rrrR......", ".....rrrrrR.....", "....rrrrrrrR....", "...kkkkkkkkkk...", "...kppaappqqk...", "...kppaappqqk...", "...kkkkkkkkkk...",
    "...kpjjppjjqk...", "...kpjjppjjqk...", "...kkkkkkkkkk...", "...kpvpddpvqk...", "...kpvpddpvqk...", "...kpppddpqqk...", "..kkkkkkkkkkkk..", "................"]), "casa_mental")
grava(arte({"g": "a8c8d4", "w": "eefcff", "s": "f0c060", "S": "d89a3e", "k": "8a5a34", "f": "6aa84e", "r": "d8483e"}, [
    ".......kk.......", "......kkkk......", "......gwwg......", "......gwwg......", ".....gwwwwg.....", "....gwwwwwwg....", "...gwsssssssg...", "...gwsssssSSg...",
    "...gwssffsSSg...", "...gwsrrrrSSg...", "...gwsrrrrSSg...", "...gwssrrsSSg...", "...gwsssssSSg...", "...gsssssSSSg...", "....gggggggg....", "................"]), "refresco_maca")
grava(arte({"p": "c89a64", "q": "aa7c48", "k": "7a5630", "b": "f0e6d0", "B": "cfc2a4"}, [
    "................", "................", ".....bb..bb.....", "....b..bb..b....", ".....bbBBbb.....", "..kkkkkbbkkkkk..", "..kpppppbppppqk.".replace("pppppbppppq", "ppppbbppppq"), "..kppppbbppppqk.",
    "..kppppbbppppqk.", "..kbbbbbbbbbbBk.", "..kBBBBbbBBBBBk.", "..kppppbbppppqk.", "..kppppbbppppqk.", "..kqqqqBBqqqqqk.", "..kkkkkkkkkkkk..", "................"]), "embrulho_sem_nome")

# ------------------------------------------------------------------ Modelos 3D
for n, c in (("casa_parede", (234, 217, 176)), ("lente", (166, 220, 238)), ("aco", (92, 100, 114)), ("telha", (172, 78, 62)), ("suco", (238, 186, 92)), ("kraft", (200, 154, 100)), ("barbante", (240, 230, 208)),
             ("cartao", (248, 240, 218)), ("cartao_topo", (184, 72, 62))):
    material(n, c, 5, (lambda x, y, c: mult(c, .84 if y % 4 == 3 else 1)) if n in ("telha",) else None)
m3.livro("caderneta_livros", "personagens/caderneta_livros")
m3.livro("manual_evangelico", "personagens/manual_evangelico")

f = M("ficha_estudo")
Image.open(os.path.join(ICO, "ficha_estudo.png")).save(os.path.join(A, "textures", "block", "modelos", "ficha_desenho.png"))
for i, z in enumerate((7, 7.6, 8.2)):
    f.cx((3 + i * .25, 1 + i * .3, z), (13 + i * .25, 14 + i * .3, z + .4), "cartao", faces={"south": ("ficha_desenho", [3, 2, 13, 15])} if i == 2 else None)

g = M("psicoscopio_estudo")
for x in (1, 9):
    for a, b in (((x, 9, 9), (x + 6, 10, 10)), ((x, 4, 9), (x + 6, 5, 10)), ((x, 5, 9), (x + 1, 9, 10)), ((x + 5, 5, 9), (x + 6, 9, 10))):
        g.cx(a, b, "aco")
    g.cx((x + 1, 5, 9.3), (x + 5, 9, 9.7), "lente", luz=4)
g.cx((7, 7, 9.2), (9, 8, 9.8), "ouro")
for x in (.5, 14.5):
    g.cx((x, 8, 3), (x + 1, 9, 9.6), "aco")
    g.cx((x, 6, 3), (x + 1, 8, 4), "aco")

c = M("casa_mental")
c.cx((2, 0, 2), (14, 1, 14), "madeira_escura")
for i, y in enumerate((1, 5, 9)):
    e = i * .75
    c.cx((3 + e, y, 3 + e), (13 - e, y + 3.4, 13 - e), "casa_parede")
    c.cx((2.6 + e, y + 3.4, 2.6 + e), (13.4 - e, y + 4, 13.4 - e), "madeira")
    luz, t = ((3, "folha"), (8, "luz"), (12, "lente"))[i]
    for x in ((4.4 + e, 9.6 - e) if i < 2 else (7,)):
        c.cx((x, y + 1, 13 - e), (x + 2, y + 2.6, 13.1 - e), t, luz=luz)
c.cx((7, 1, 13), (9, 3.2, 13.15), "madeira_escura")
c.cx((3.6, 13, 3.6), (12.4, 14, 12.4), "telha")
c.cx((5, 14, 5), (11, 15, 11), "telha")
c.cx((6.6, 15, 6.6), (9.4, 16, 9.4), "telha")

r = M("refresco_maca")
r.cx((5, 1.5, 5), (11, 8, 11), "suco")
r.cx((4.6, 1, 4.6), (11.4, 1.5, 11.4), "vidro")
for x in (4.6, 11):
    for z in (4.6, 11):
        r.cx((x, 1.5, z), (x + .4, 9.5, z + .4), "vidro")
r.cx((4.6, 9.5, 4.6), (11.4, 10, 11.4), "vidro")
r.cx((6.4, 10, 6.4), (9.6, 12.5, 9.6), "vidro")
r.cx((6.8, 12.5, 6.8), (9.2, 14, 9.2), "madeira")
r.cx((6.5, 3.5, 11), (9.5, 6.5, 11.35), "maca")
r.cx((7.7, 6.5, 11), (8.7, 7.4, 11.3), "folha")

e = M("embrulho_sem_nome")
e.cx((2, 1, 3.5), (14, 9, 12.5), "kraft")
for a, b in (((7.4, .9, 3.4), (8.6, 9.1, 12.6)), ((1.9, 4.5, 3.4), (14.1, 5.5, 12.6))):
    e.cx(a, b, "barbante")
for x in (5.2, 8.6):
    e.cx((x, 9.1, 7.4), (x + 2.2, 11, 8.6), "barbante")
e.cx((7.4, 9.1, 7.4), (8.6, 10, 8.6), "barbante")


def w(p, o):
    salvar(p, o)


PIONEIROS = ["kardec", "amelie", "denis", "delanne", "bezerra", "euripedes", "analia", "cairbar", "batuira", "yvonne", "chico", "divaldo", "nilson", "teles", "zilda"]
NOMES = {n: v[5] for n, v in VOLUMES.items()}
NOMES.update(caderneta_livros="Caderneta dos Livros", ficha_estudo="Ficha de Estudo", psicoscopio_estudo="Psicoscópio de Estudo", casa_mental="Casa Mental em Miniatura",
             manual_evangelico="Pequeno Manual Evangélico", refresco_maca="Refresco de Maçã", embrulho_sem_nome="Embrulho sem Nome")
EN = dict(NOMES, caderneta_livros="Book Notebook", ficha_estudo="Study Card", psicoscopio_estudo="Study Psychoscope", casa_mental="Miniature House of the Mind",
          manual_evangelico="Little Gospel Handbook", refresco_maca="Apple Refreshment", embrulho_sem_nome="Unsigned Parcel")
RECEITAS = {n: ["minecraft:book", "minecraft:paper", v[4]] for n, v in VOLUMES.items()}
RECEITAS.update(caderneta_livros=["minecraft:book", "minecraft:feather", "minecraft:string"], ficha_estudo=["minecraft:paper", "minecraft:ink_sac"],
                psicoscopio_estudo=["minecraft:glass_pane", "minecraft:glass_pane", "minecraft:iron_ingot"], casa_mental=["#minecraft:planks", "#minecraft:planks", "#minecraft:planks", "minecraft:clay_ball"],
                manual_evangelico=["minecraft:book", "minecraft:leather", "minecraft:gold_nugget"], refresco_maca=["minecraft:apple", "minecraft:sugar", "minecraft:glass_bottle"],
                embrulho_sem_nome=["minecraft:paper", "minecraft:string", "minecraft:bread"])


def gerar():
    for n in NOMES:
        w(f"{A}/models/item/personagens_{n}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/personagens/{n}"}})
        w(f"{A}/models/item/modelo3d_{n}.json", m3.MODELOS[n].json())
        w(f"{A}/items/{n}.json", {"model": {"type": "minecraft:select", "property": "minecraft:display_context",
                                            "cases": [{"when": ["gui", "on_shelf"], "model": {"type": "minecraft:model", "model": f"{NS}:item/personagens_{n}"}}],
                                            "fallback": {"type": "minecraft:model", "model": f"{NS}:item/modelo3d_{n}"}}})
        w(f"{D}/recipe/personagens_{n}.json", {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": RECEITAS[n],
                                               "result": {"id": f"{NS}:{n}", **({"count": 4} if n == "ficha_estudo" else {})}})
    # Retrato: moldura fina encostada na parede (frente = norte)
    borda = {"uv": [0, 0, 16, 1], "texture": "#madeira"}
    base = {"parent": "minecraft:block/block", "textures": {"particle": f"{NS}:block/modelos/madeira", "madeira": f"{NS}:block/modelos/madeira"},
            "elements": [{"from": [1, 1, 15], "to": [15, 15, 16], "faces": {"north": {"uv": [0, 0, 16, 16], "texture": "#retrato"}, "south": {"uv": [0, 0, 14, 14], "texture": "#madeira", "cullface": "south"},
                                                                           "up": borda, "down": borda, "east": borda, "west": borda}}]}
    w(f"{A}/models/block/personagens_retrato.json", base)
    var = {}
    for i, p in enumerate(PIONEIROS):
        w(f"{A}/models/block/personagens_retrato_{p}.json", {"parent": f"{NS}:block/personagens_retrato", "textures": {"retrato": f"{NS}:block/galeria/{p}"}})
        for dir_, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            var[f"facing={dir_},pioneiro={i}"] = {"model": f"{NS}:block/personagens_retrato_{p}", **({"y": y} if y else {})}
    w(f"{A}/blockstates/retrato_pioneiro.json", {"variants": var})
    w(f"{A}/models/item/personagens_retrato.json", {"parent": f"{NS}:block/personagens_retrato_kardec",
                                                   "display": {"gui": {"rotation": [0, 180, 0], "scale": [1.05] * 3}, "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, -7]},
                                                               "ground": {"translation": [0, 2, 0], "scale": [.5] * 3}, "firstperson_righthand": {"rotation": [0, 160, 0], "translation": [0, 3, 0], "scale": [.6] * 3},
                                                               "thirdperson_righthand": {"rotation": [0, 180, 0], "translation": [0, 3, 1], "scale": [.5] * 3}}})
    w(f"{A}/items/retrato_pioneiro.json", {"model": {"type": "minecraft:model", "model": f"{NS}:item/personagens_retrato"}})
    w(f"{D}/recipe/personagens_retrato_pioneiro.json", {"type": "minecraft:crafting_shaped", "category": "building", "key": {"S": "minecraft:stick", "P": "minecraft:paper", "T": "minecraft:brown_dye"},
                                                       "pattern": ["SSS", "SPS", "STS"], "result": {"id": f"{NS}:retrato_pioneiro", "count": 2}})
    w(f"{D}/loot_table/blocks/retrato_pioneiro.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/retrato_pioneiro", "pools": [
        {"rolls": 1.0, "conditions": [{"condition": "minecraft:survives_explosion"}], "entries": [{"type": "minecraft:item", "name": f"{NS}:retrato_pioneiro"}]}]})
    for lingua, nomes, ent, ret in (("pt_br", NOMES, "Personagem dos Livros", "Retrato da Galeria dos Pioneiros"), ("en_us", EN, "Book Character", "Pioneers' Gallery Portrait")):
        w(f"{RES}/assets/espiritismo_personagens/lang/{lingua}.json", {f"entity.{NS}.personagem_literario": ent, f"block.{NS}.retrato_pioneiro": ret, **{f"item.{NS}.{n}": t for n, t in nomes.items()}})
    # Atril: acrescenta os volumes à etiqueta sem tirar o que já existe.
    tag = f"{RES}/data/minecraft/tags/item/lectern_books.json"
    t = json.load(open(tag, encoding="utf-8"))
    t["values"] += [x for x in (f"{NS}:{n}" for n in VOLUMES) if x not in t["values"]]
    w(tag, t)


if __name__ == "__main__":
    for m in m3.MODELOS.values():
        for el in m.el:
            assert all(-16 <= q <= 32 for q in el["from"] + el["to"]) and all(p <= q for p, q in zip(el["from"], el["to"])), (m.nome, el)
    gerar()
    if len(sys.argv) > 1:
        m3.previa(sys.argv[1])
        a = Image.open(sys.argv[1])
        S = 72
        fim = Image.new("RGB", (a.width, a.height + S + 20), (139, 139, 139))
        fim.paste(a, (0, 0))
        for i, n in enumerate(NOMES):
            q = Image.open(os.path.join(ICO, n + ".png")).resize((64, 64), 0)
            fim.paste(q, (4 + i * 66, a.height + 10), q)
        fim.save(sys.argv[1])
    print(len(NOMES) + 1, "itens")
