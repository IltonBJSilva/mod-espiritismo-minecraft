"""Gera os JSON da área "narrativa": modelos e definições de item, modelos/blockstates/loot dos 2 blocos, receitas e traduções.
Também gera as receitas que faltavam do catálogo e da estante da biblioteca.

Uso (na pasta da cópia):  python arte_fonte/narrativa_json.py
"""
import json
import os

AQUI = os.path.dirname(os.path.abspath(__file__))
R = os.path.join(AQUI, "..", "src", "main", "resources")
NS = "mod_espiritismo_minecraft"
A = f"{R}/assets/{NS}"
D = f"{R}/data/{NS}"


NAO_SOBRESCREVER = ("models/block/narrativa_quadro_avisos", "models/block/narrativa_caixa_doacoes", "/items/")


def w(path, obj):
    # Desde 25/12/2026 estes modelos vêm de arte_fonte/moveis_3d.py e modelos_3d.py (não sobrescrever).
    if any(q in path for q in NAO_SOBRESCREVER):
        return
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)


# id -> (nome pt, nome en)
ITENS = {
    "diario_jornada": ("Diário de Jornada", "Journey Diary"),
    "mapa_caminhos": ("Mapa dos Caminhos", "Map of the Paths"),
    "fichario_perguntas": ("Fichário de Perguntas e Respostas", "Question and Answer Card File"),
    "marcador_pagina": ("Marcador de Página", "Bookmark"),
    "cartao_acolhimento": ("Cartão de Acolhimento", "Welcome Card"),
    "manta_repouso": ("Manta de Repouso", "Rest Blanket"),
    "livro_consolo": ("Livro de Mensagens de Consolo", "Book of Comforting Messages"),
    "violao": ("Violão", "Acoustic Guitar"),
    "sinalizador_socorro": ("Lanterna de Sinalização de Socorro", "Rescue Signal Lantern"),
}
BLOCOS = {
    "quadro_avisos": ("Quadro de Avisos", "Notice Board"),
    "caixa_doacoes": ("Caixa de Doações", "Donation Box"),
}

P, WOOL = "#minecraft:planks", "#minecraft:wool"


def sem_forma(resultado, *ingredientes, n=1):
    r = {"type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": list(ingredientes), "result": {"id": f"{NS}:{resultado}"}}
    if n > 1:
        r["result"]["count"] = n
    return r


def com_forma(resultado, padrao, chave, categoria="misc"):
    return {"type": "minecraft:crafting_shaped", "category": categoria, "key": chave, "pattern": padrao, "result": {"id": f"{NS}:{resultado}"}}


RECEITAS = {
    "diario_jornada": sem_forma("diario_jornada", "minecraft:book", "minecraft:feather", "minecraft:blue_dye"),
    "mapa_caminhos": sem_forma("mapa_caminhos", "minecraft:map", "minecraft:feather"),
    "fichario_perguntas": sem_forma("fichario_perguntas", "minecraft:paper", "minecraft:paper", "minecraft:paper", P),
    "marcador_pagina": sem_forma("marcador_pagina", "minecraft:paper", "minecraft:string", "minecraft:red_dye"),
    "cartao_acolhimento": sem_forma("cartao_acolhimento", "minecraft:paper", "minecraft:green_dye"),
    "manta_repouso": com_forma("manta_repouso", ["WWW", "WWW"], {"W": WOOL}),
    "livro_consolo": sem_forma("livro_consolo", "minecraft:book", "#minecraft:small_flowers"),
    "violao": com_forma("violao", [" SK", "PPS", "PP "], {"P": P, "S": "minecraft:string", "K": "minecraft:stick"}),
    "sinalizador_socorro": com_forma("sinalizador_socorro", [" I ", "GTG", " I "], {"I": "minecraft:iron_nugget", "G": "minecraft:glass_pane", "T": "minecraft:torch"}),
    "quadro_avisos": com_forma("quadro_avisos", ["PPP", "PAP", "S S"], {"P": P, "A": "minecraft:paper", "S": "minecraft:stick"}, "building"),
    "caixa_doacoes": com_forma("caixa_doacoes", ["PSP", "P P", "PPP"], {"P": P, "S": "#minecraft:wooden_slabs"}, "building"),
}
# Biblioteca (mesma dona): o catálogo e a estante não tinham receita.
RECEITAS_BIBLIOTECA = {
    "catalogo_biblioteca": sem_forma("catalogo_biblioteca", "minecraft:book", "minecraft:paper", "minecraft:yellow_dye"),
    "estante_espirita": sem_forma("estante_espirita", "minecraft:bookshelf", "minecraft:book"),
}


def T(n):
    return f"{NS}:block/narrativa/{n}"


def face(tex, uv, **extra):
    return {"uv": uv, "texture": tex, **extra}


DISPLAY = {
    "gui": {"rotation": [30, 225, 0], "translation": [0, 1, 0], "scale": [0.8, 0.8, 0.8]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.4, 0.4, 0.4]},
    "fixed": {"rotation": [0, 180, 0], "translation": [0, 0, 0], "scale": [0.8, 0.8, 0.8]},
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.45, 0.45, 0.45]},
    "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
    "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 3, 0], "scale": [0.5, 0.5, 0.5]},
}


def modelos_de_bloco():
    # Quadro de avisos (FACING = north: a frente com os papéis olha para o norte)
    def pe(x):
        f = face("#madeira", [0, 0, 2, 16])
        return {"from": [x, 0, 7], "to": [x + 2, 16, 9],
                "faces": {"north": f, "south": f, "east": f, "west": f, "up": face("#madeira", [0, 0, 2, 2]), "down": face("#madeira", [0, 0, 2, 2], cullface="down")}}

    borda = face("#madeira", [0, 0, 14, 1])
    quadro = {"parent": "block/block", "display": DISPLAY, "textures": {"particle": T("quadro_madeira"), "madeira": T("quadro_madeira"), "frente": T("quadro_frente")},
              "elements": [pe(1), pe(13),
                           {"from": [3, 5, 7.5], "to": [13, 15, 8.5],
                            "faces": {"north": face("#frente", [0, 0, 16, 16]), "south": face("#madeira", [0, 0, 16, 16]), "up": borda, "down": borda}}]}
    w(f"{A}/models/block/narrativa_quadro_avisos.json", quadro)

    # Caixa de doações (frente com o coração para o norte)
    lado = face("#lado", [0, 0, 16, 16])
    caixa = {"parent": "block/block", "display": DISPLAY,
             "textures": {"particle": T("caixa_lado"), "lado": T("caixa_lado"), "frente": T("caixa_frente"), "topo": T("caixa_topo")},
             "elements": [{"from": [2, 0, 3], "to": [14, 11, 13],
                           "faces": {"north": face("#frente", [0, 0, 16, 16]), "south": lado, "east": lado, "west": lado, "up": face("#topo", [0, 0, 16, 16]),
                                     "down": face("#lado", [0, 0, 16, 16], cullface="down")}}]}
    w(f"{A}/models/block/narrativa_caixa_doacoes.json", caixa)


def gerar():
    for i in ITENS:
        w(f"{A}/models/item/narrativa_{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/narrativa/{i}"}})
        w(f"{A}/items/{i}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:item/narrativa_{i}"}})
    # o violão e a lanterna ficam melhor "empunhados"
    for i in ("violao", "sinalizador_socorro"):
        w(f"{A}/models/item/narrativa_{i}.json", {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{NS}:item/narrativa/{i}"}})
    modelos_de_bloco()
    for b in BLOCOS:
        modelo = f"{NS}:block/narrativa_{b}"
        w(f"{A}/blockstates/{b}.json", {"variants": {"facing=north": {"model": modelo}, "facing=east": {"model": modelo, "y": 90},
                                                      "facing=south": {"model": modelo, "y": 180}, "facing=west": {"model": modelo, "y": 270}}})
        w(f"{A}/items/{b}.json", {"model": {"type": "minecraft:model", "model": modelo}})
        w(f"{D}/loot_table/blocks/{b}.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{b}",
                                              "pools": [{"rolls": 1.0, "conditions": [{"condition": "minecraft:survives_explosion"}],
                                                         "entries": [{"type": "minecraft:item", "name": f"{NS}:{b}"}]}]})
    for nome, r in RECEITAS.items():
        w(f"{D}/recipe/narrativa_{nome}.json", r)
    for nome, r in RECEITAS_BIBLIOTECA.items():
        w(f"{D}/recipe/biblioteca_{nome}.json", r)
    for lingua, k in (("pt_br", 0), ("en_us", 1)):
        lang = {f"item.{NS}.{i}": n[k] for i, n in ITENS.items()}
        lang.update({f"block.{NS}.{b}": n[k] for b, n in BLOCOS.items()})
        w(f"{R}/assets/espiritismo_narrativa/lang/{lingua}.json", lang)


if __name__ == "__main__":
    gerar()
    print("JSON da narrativa gerados.")
