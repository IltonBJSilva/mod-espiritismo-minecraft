"""Blocos das linhas de ônibus: abrigo (três blocos de largura num só) e placa do ponto. A frente é o NORTE.

Uso (na pasta do workspace):  python arte_fonte/ruas_3d.py [previa.png]
"""
import json
import os
import sys

import modelos_3d as base
from modelos_3d import A, NS, M, material, salvar

R = os.path.join(A, "..", "..")
D = os.path.join(R, "data", NS)
BL = {}
material("vidro_abrigo", (176, 214, 226), 3, lambda x, y, c: (*c, 200 if x in (0, 15) or y in (0, 15) else 96))
material("verde_onibus", (46, 158, 143), 4)
material("branco_placa", (240, 242, 238), 2)
MOSTRA = lambda k, sobe=0: {"gui": {"rotation": [30, 205, 0], "translation": [0, sobe, 0], "scale": [k] * 3}, "ground": {"translation": [0, 3, 0], "scale": [.2] * 3},
                            "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [.25] * 3}, "firstperson_righthand": {"rotation": [0, 135, 0], "scale": [.25] * 3}}


def bloco(nome, **k):
    m = BL[nome] = M(nome, bloco=True, **k)
    del base.MODELOS[nome]
    return m


b = bloco("abrigo_onibus", display=MOSTRA(.34, -2), escala=.5, vidros=("vidro_abrigo",))
for x in (-14, 28):                                       # colunas e vidros laterais
    b.cx((x, 0, 13), (x + 2, 30, 15), "poste_metal")
    b.cx((x, 0, 3), (x + 2, 30, 4.6), "poste_metal")
    b.cx((x + .7, 5, 4.6), (x + 1.3, 27, 13), "vidro_abrigo")
b.cx((7, 0, 13), (9, 30, 15), "poste_metal")
for x0, x1 in ((-12, 7), (9, 28)):                       # fundo de vidro, com faixa
    b.cx((x0, 5, 13.7), (x1, 27, 14.3), "vidro_abrigo")
    b.cx((x0, 4, 13.4), (x1, 5, 14.6), "poste_metal")
    b.cx((x0, 18, 13.5), (x1, 20, 13.7), "verde_onibus")
for x0, x1 in ((-16, 0), (0, 16), (16, 32)):             # cobertura
    b.cx((x0, 30, -2), (x1, 31.4, 16), "verde_onibus")
    b.cx((x0, 31.4, -1), (x1, 32, 15), "branco_placa")
    b.cx((x0 + 3, 29.6, 5), (x1 - 3, 30, 7), "luz", luz=12)
for x0, x1 in ((-11, 0), (0, 16), (16, 27)):             # banco corrido
    b.cx((x0, 7, 6.5), (x1, 8.2, 12.4), "madeira")
for x in (-8, 7.2, 22):
    b.cx((x, 0, 8.5), (x + 1.6, 7, 10.5), "poste_metal")

p = bloco("placa_onibus", display=MOSTRA(.5, -2), escala=.75)
p.cx((7.2, 0, 7.2), (8.8, 31, 8.8), "poste_metal")
p.cx((6, 0, 6), (10, .8, 10), "caixa_sinal")
p.cx((2, 19, 6.4), (14, 31, 7.2), "verde_onibus")
p.cx((3, 20, 6.2), (13, 30, 6.4), "branco_placa")
# Ônibus de frente, em desenho simples
p.cx((4.5, 22, 5.9), (11.5, 28.6, 6.2), "verde_onibus")
p.cx((5.2, 24.6, 5.7), (10.8, 27.6, 5.9), "painel_sinal")
for x in (5, 9.6):
    p.cx((x, 22.6, 5.7), (x + 1.4, 23.6, 5.9), "luz", luz=10)
    p.cx((x, 21, 5.9), (x + 1.4, 22, 6.2), "borracha")
p.cx((3.6, 9.6, 6.3), (12.4, 17.6, 7.2), "caixa_sinal")   # quadro de horários
p.cx((4.2, 10.2, 6.1), (11.8, 17, 6.3), "branco_placa")
for i in range(4):
    p.cx((5, 15.4 - i * 1.5, 6), (6.4, 16.2 - i * 1.5, 6.1), "verde_onibus")
    p.cx((7, 15.4 - i * 1.5, 6), (11, 16 - i * 1.5, 6.1), "painel_sinal")

TEXTOS = {"abrigo_onibus": ("Abrigo de Ônibus", "Bus Shelter", "Clique para sentar e esperar.", "Click to sit and wait."),
          "placa_onibus": ("Placa de Ponto de Ônibus", "Bus Stop Sign", "Nas cidades, clique para ver os horários.", "In cities, click to see the timetable.")}

if __name__ == "__main__":
    for n, m in BL.items():
        salvar(f"{A}/models/block/{n}.json", m.json())
        salvar(f"{A}/blockstates/{n}.json", {"variants": {f"facing={l}": {"model": f"{NS}:block/{n}", **({"y": y} if y else {})} for l, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
        salvar(f"{A}/items/{n}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:block/{n}"}})
        salvar(f"{D}/loot_table/blocks/{n}.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{n}", "pools": [
            {"rolls": 1.0, "conditions": [{"condition": "minecraft:survives_explosion"}], "entries": [{"type": "minecraft:item", "name": f"{NS}:{n}"}]}]})
        for e in m.el:
            assert all(-16 <= q <= 32 for q in e["from"] + e["to"]), (n, e["from"], e["to"])
    I = "minecraft:iron_ingot"
    salvar(f"{D}/recipe/ruas_abrigo_onibus.json", {"type": "minecraft:crafting_shaped", "category": "building", "key": {"I": I, "G": "minecraft:glass_pane", "P": "#minecraft:planks"}, "pattern": ["III", "GGG", "IPI"], "result": {"id": f"{NS}:abrigo_onibus"}})
    salvar(f"{D}/recipe/ruas_placa_onibus.json", {"type": "minecraft:crafting_shaped", "category": "building", "key": {"I": I, "C": "minecraft:cyan_dye", "P": "minecraft:paper"}, "pattern": ["ICI", "IPI", " I "], "result": {"id": f"{NS}:placa_onibus"}})
    for k, l in enumerate(("pt_br", "en_us")):
        arq = f"{R}/assets/espiritismo_ruas/lang/{l}.json"
        t = json.load(open(arq, encoding="utf-8")) if os.path.exists(arq) else {}
        for n, v in TEXTOS.items():
            t[f"block.{NS}.{n}"], t[f"tooltip.{NS}.{n}"] = v[k], v[2 + k]
        salvar(arq, dict(sorted(t.items())))
    if len(sys.argv) > 1:
        base.previa(sys.argv[1], BL, W=2, S=420)
