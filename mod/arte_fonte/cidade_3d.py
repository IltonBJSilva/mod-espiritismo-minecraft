"""Blocos 3D da cidade: semáforo, sinal de pedestre, poste, maca, suporte de soro e cadeiras de espera.
Gera texturas, modelos, blockstates, definição de item, loot, receitas, etiquetas e traduções.

Uso (na pasta do workspace):  python arte_fonte/cidade_3d.py [previa.png]
A frente dos blocos é o NORTE. As luzes e os bonequinhos são desenho próprio.
"""
import json
import math
import os
import sys

from PIL import Image

import modelos_3d as base
from modelos_3d import A, NS, M, material, mult, salvar, canelado, trama

R = os.path.join(A, "..", "..")
D = os.path.join(R, "data", NS)
TX = os.path.join(A, "textures", "block", "modelos")
BL = {}

for n, cor, v, d in [("poste_metal", (92, 100, 104), 3, None), ("caixa_sinal", (34, 38, 40), 2, None), ("painel_sinal", (24, 27, 28), 1, lambda x, y, c: (236, 236, 226) if x in (0, 15) or y in (0, 15) else c),
                     ("amarelo_sinal", (236, 186, 52), 4, None), ("vermelho_botao", (206, 48, 40), 3, None), ("inox", (188, 196, 202), 3, None), ("lencol", (236, 242, 244), 3, None),
                     ("lencol_azul", (112, 178, 196), 4, trama), ("colchao", (62, 118, 142), 4, None), ("borracha", (38, 40, 44), 2, None), ("soro", (206, 232, 244), 3, None), ("assento_espera", (64, 128, 150), 4, canelado)]:
    material(n, cor, v, d)


def disco(nome, cor, aceso):
    """Lente redonda com grade fina; acesa, tem o miolo mais claro."""
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            r = math.hypot(x - 7.5, y - 7.5)
            c = (20, 22, 23) if r > 7.9 else mult(cor, (1.18 - r * .05 if aceso else .27) * (.93 if (x + y) % 3 == 0 else 1))
            if aceso and r < 3:
                c = tuple(min(255, int(k * .5 + 140)) for k in c)
            im.putpixel((x, y), (*c, 255))
    im.save(os.path.join(TX, nome + ".png"))


CORES = {"vermelho": (240, 52, 40), "amarelo": (252, 186, 40), "verde": (44, 220, 120)}
for n, c in CORES.items():
    disco(f"lente_{n}", c, True)
    disco(f"lente_{n}_off", c, False)

PARADO = ["................", "......####......", "......####......", "......####......", ".......##.......", ".....######.....", "....########....", "....#.####.#....", "....#.####.#....", "....#.####.#....",
          "......####......", "......#..#......", "......#..#......", "......#..#......", ".....##..##.....", "................"]
ANDANDO = ["................", ".......###......", ".......###......", ".......###......", "......###.......", ".....#####......", "....#.###.#.....", "...#..###..#....", "...#..###...#...", "......###.......",
           "......####......", ".....##..#......", "....##...##.....", "...##.....#.....", "...#......##....", "................"]


def boneco(nome, desenho, cor, aceso):
    im = Image.new("RGBA", (16, 16), (16, 18, 19, 255))
    for y, l in enumerate(desenho):
        for x, ch in enumerate(l):
            if ch == "#":
                im.putpixel((x, y), (*mult(cor, 1.05 if aceso else .25), 255))
    im.save(os.path.join(TX, nome + ".png"))
    return im


boneco("ped_pare", PARADO, CORES["vermelho"], True)
boneco("ped_pare_off", PARADO, CORES["vermelho"], False)
b0 = boneco("ped_siga", ANDANDO, CORES["verde"], True)
b1 = boneco("ped_siga_off", ANDANDO, CORES["verde"], False)
# "Termine de atravessar": o verde pisca (textura animada).
im = Image.new("RGBA", (16, 32))
im.paste(b0, (0, 0))
im.paste(b1, (0, 16))
im.save(os.path.join(TX, "ped_pisca.png"))
salvar(os.path.join(TX, "ped_pisca.png.mcmeta"), {"animation": {"frametime": 8}})
TUDO = [0, 0, 16, 16]


def mostra(gui=.625, sobe=0, giro=225):
    k = gui / .625
    return {"gui": {"rotation": [30, giro, 0], "translation": [0, sobe, 0], "scale": [round(gui, 3)] * 3}, "ground": {"translation": [0, 3, 0], "scale": [round(.25 * k, 3)] * 3},
            "fixed": {"rotation": [0, 180, 0], "scale": [round(.5 * k, 3)] * 3}, "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [round(.375 * k, 3)] * 3},
            "firstperson_righthand": {"rotation": [0, 135, 0], "scale": [round(.4 * k, 3)] * 3}, "firstperson_lefthand": {"rotation": [0, 225, 0], "scale": [round(.4 * k, 3)] * 3}}


def bloco(nome, **k):
    m = M("cid_" + nome, display=k.pop("d", None) or mostra(), bloco=True, **k)
    del base.MODELOS["cid_" + nome]
    BL[nome] = m
    return m


# ------------------------------------------------------------------ Poste: em pé ou deitado (braço sobre a rua)
p = bloco("poste_semaforo")
p.cx((6.2, 0, 6.2), (9.8, 16, 9.8), "poste_metal")
p.cx((5.9, 0, 5.9), (10.1, .8, 10.1), "caixa_sinal")
b = bloco("poste_semaforo_deitado")            # passa da borda para encostar no poste e na caixa do sinal
b.cx((6.5, 6.5, -6), (9.5, 9.5, 22), "poste_metal")


# ------------------------------------------------------------------ Semáforo dos carros (o braço chega pelo oeste, à direita de quem dirige)
def semaforo(nome, acesa):
    s = bloco(nome, d=mostra(.62, 1, 205))
    s.cx((-.2, 6.5, 6.5), (9, 9.5, 9.5), "poste_metal")
    s.cx((2.6, -4.4, 5.8), (13.4, 17.4, 6.4), "painel_sinal", faces={k: ("painel_sinal", TUDO) for k in ("north", "south")})
    s.cx((4.2, -3, 2.6), (11.8, 16, 5.8), "caixa_sinal")
    for i, c in enumerate(CORES):
        y = 12.6 - i * 6.1
        on = c == acesa
        s.cx((5.4, y - 2.6, 2.3), (10.6, y + 2.6, 2.6), (f"lente_{c}" + ("" if on else "_off"), TUDO), luz=15 if on else 0, so=("north",))
        s.cx((5, y + 2.6, -.4), (11, y + 3.1, 2.6), "caixa_sinal")
        for x in (4.7, 10.8):
            s.cx((x, y + .2, .6), (x + .5, y + 3.1, 2.6), "caixa_sinal")


for c in CORES:
    semaforo("semaforo_" + c, c)
semaforo("semaforo_desligado", None)


# ------------------------------------------------------------------ Sinal de pedestre com botão, preso no poste
def pedestre(nome, cima, baixo, luz):
    s = bloco(nome, d=mostra(.8, 0, 205))
    s.cx((6.2, 0, 6.2), (9.8, 16, 9.8), "poste_metal")
    s.cx((4.3, 6.6, 2.8), (11.7, 15.6, 6.2), "caixa_sinal")
    s.cx((5.9, 11.3, 2.5), (10.1, 15.2, 2.8), (cima, TUDO), luz=15 if luz == 1 else 0, so=("north",))
    s.cx((5.9, 7, 2.5), (10.1, 10.9, 2.8), (baixo, TUDO), luz=15 if luz == 2 else 0, so=("north",))
    s.cx((4.3, 15.6, .9), (11.7, 16, 6.2), "caixa_sinal")
    s.cx((6, .8, 3.8), (10, 5.8, 6.2), "amarelo_sinal")
    s.cx((7, 1.8, 3.2), (9, 3.8, 3.8), "vermelho_botao")
    s.cx((7.4, 4.4, 3.7), (8.6, 5, 3.8), "caixa_sinal")


pedestre("semaforo_pedestre_pare", "ped_pare", "ped_siga_off", 1)
pedestre("semaforo_pedestre_siga", "ped_pare_off", "ped_siga", 2)
pedestre("semaforo_pedestre_pisca", "ped_pare_off", "ped_pisca", 2)

# ------------------------------------------------------------------ Maca com rodas: a cabeceira fica ao norte e passa um pouco do bloco
m = bloco("maca_hospitalar", d=mostra(.42, 0), escala=.7)
Z0, Z1 = -7, 23
for x in (2.2, 12.8):
    m.cx((x, 9, Z0), (x + 1, 10, Z1), "inox")
    m.cx((x - .4, 13.6, 4), (x + .2, 14.2, 18), "inox")      # grade baixa
    for z in (4, 10.7, 17.4):
        m.cx((x - .4, 10, z), (x + .2, 13.6, z + .6), "inox")
for z in (Z0, Z1 - 1):
    m.cx((3.2, 9, z), (12.8, 10, z + 1), "inox")
m.cx((3.2, 3, Z0 + 5), (4.1, 3.9, Z1 - 5), "inox")
m.cx((11.9, 3, Z0 + 5), (12.8, 3.9, Z1 - 5), "inox")
for i, z in enumerate((Z0 + 5, Z1 - 6)):
    m.cx((3.2, 2.4, z), (12.8, 3.3, z + 1), "inox")
    for x in (3.2, 11.9):
        m.cx((x, 3.3, z), (x + .9, 9, z + 1), "inox")
        m.cx((x + .1, 0, z - .8), (x + .8, 2.4, z + 1.6), "borracha")
        m.cx((x - .1, .8, z), (x + 1, 1.6, z + .8), "inox")
m.cx((3, 10, Z0 + .6), (13, 11.6, Z1 - .6), "colchao")
m.cx((2.9, 11.6, Z0 + .6), (13.1, 11.9, Z1 - .6), "lencol")
m.cx((4, 11.9, Z0 + 1.4), (12, 13.2, Z0 + 6), "lencol")       # travesseiro
m.cx((2.8, 11.9, 9), (13.2, 12.2, Z1 - .5), "lencol_azul")
m.cx((2.7, 10.4, 9), (2.95, 12.2, Z1 - .5), "lencol_azul")
m.cx((13.05, 10.4, 9), (13.3, 12.2, Z1 - .5), "lencol_azul")

# ------------------------------------------------------------------ Suporte de soro
s = bloco("suporte_soro", d=mostra(.6, -1))
for r in ({"origin": [8, 1, 8], "axis": "y", "angle": 45}, {"origin": [8, 1, 8], "axis": "y", "angle": -45}):
    s.cx((3.4, .9, 7.6), (12.6, 1.6, 8.4), "inox", rot=r)
for x, z in ((4.6, 4.6), (11.4, 4.6), (4.6, 11.4), (11.4, 11.4)):
    s.cx((x - .6, 0, z - .6), (x + .6, 1, z + .6), "borracha")
s.cx((7.6, 1.6, 7.6), (8.4, 27, 8.4), "inox")
s.cx((4.4, 26.6, 7.7), (11.6, 27.2, 8.3), "inox")
s.cx((3.6, 19.4, 7), (6.4, 25.4, 9), "soro")
s.cx((4.4, 25.4, 7.6), (5.6, 26.8, 8.4), "inox")
s.cx((3.55, 20.4, 6.95), (6.45, 22.6, 7), "lencol_azul", so=("north",))
s.cx((4.8, 16.6, 7.8), (5.2, 19.4, 8.2), "soro")
s.cx((6.9, 13, 6.4), (9.1, 16.6, 7.6), "lencol")
s.cx((7.3, 14.6, 6.3), (8.7, 16, 6.4), "verde_agua", luz=8)

# ------------------------------------------------------------------ Cadeiras de espera (longarina)
c = bloco("cadeira_espera", d=mostra(.6))
c.cx((0, 5, 9), (16, 6.4, 10.4), "poste_metal")
for x in (1.2, 13.6):
    c.cx((x, 0, 9.1), (x + 1.2, 5, 10.3), "poste_metal")
    c.cx((x, 0, 4), (x + 1.2, 1, 15), "poste_metal")
for x in (.5, 8.3):
    c.cx((x, 6.4, 3), (x + 7.2, 7.6, 11.6), "assento_espera")
    c.cx((x, 5.8, 2.6), (x + 7.2, 7.2, 3.2), "assento_espera")
    c.cx((x, 8.4, 12), (x + 7.2, 16.4, 13.1), "assento_espera", rot={"origin": [8, 8, 12], "axis": "x", "angle": -10})
    c.cx((x + 2.8, 6, 11), (x + 4.4, 11, 12.2), "poste_metal")

NOVOS = {
    "poste_semaforo": ("Poste de Semáforo", "Traffic Light Pole", "Em pé é poste; colocado na lateral de outro bloco, vira o braço sobre a rua.", "Upright it is a pole; placed on the side of a block it becomes the arm over the road."),
    "semaforo": ("Semáforo", "Traffic Light", "Abre e fecha sozinho. Os que olham para norte e sul se alternam com os de leste e oeste.", "Works by itself. North/south lights alternate with east/west ones."),
    "semaforo_pedestre": ("Sinal de Pedestre", "Pedestrian Signal", "Clique para apertar o botão e pedir a travessia.", "Click to press the button and ask to cross."),
    "maca_hospitalar": ("Maca Hospitalar", "Hospital Stretcher", "Maca com rodas. Clique para deitar um instante.", "Wheeled stretcher. Click to rest on it."),
    "suporte_soro": ("Suporte de Soro", "IV Stand", "Para montar um quarto de hospital.", "For building a hospital room."),
    "cadeira_espera": ("Cadeiras de Espera", "Waiting Chairs", "Para salas de espera. Clique para sentar.", "For waiting rooms. Click to sit."),
}
I, N_, V = "minecraft:iron_ingot", "minecraft:iron_nugget", "minecraft:glass_pane"
FORMA = {"poste_semaforo": (["I", "N", "I"], {"I": I, "N": N_}, 4), "semaforo": (["IRI", "IYI", "IGI"], {"I": I, "R": "minecraft:red_dye", "Y": "minecraft:yellow_dye", "G": "minecraft:lime_dye"}, 2),
         "semaforo_pedestre": (["RI", "GI", "BI"], {"I": I, "R": "minecraft:red_dye", "G": "minecraft:lime_dye", "B": "minecraft:stone_button"}, 2),
         "maca_hospitalar": (["WWW", "III", "N N"], {"W": "#minecraft:wool", "I": I, "N": N_}, 1), "suporte_soro": (["NN", "BN", " I"], {"N": N_, "B": "minecraft:glass_bottle", "I": I}, 1),
         "cadeira_espera": (["C C", "III"], {"C": "minecraft:cyan_dye", "I": I}, 2)}


def gravar():
    ref = lambda n: f"{NS}:block/cidade_{n}"
    giros = (("north", 0), ("east", 90), ("south", 180), ("west", 270))
    v = lambda n, y=0, x=0: {"model": ref(n), **({"x": x} if x else {}), **({"y": y} if y else {})}
    for n, m in BL.items():
        salvar(f"{A}/models/block/cidade_{n}.json", m.json())
    salvar(f"{A}/blockstates/poste_semaforo.json", {"variants": {"axis=y": v("poste_semaforo"), "axis=z": v("poste_semaforo_deitado"), "axis=x": v("poste_semaforo_deitado", 90)}})
    salvar(f"{A}/blockstates/semaforo.json", {"variants": {f"facing={l},luz={c}": v("semaforo_" + c, y) for l, y in giros for c in (*CORES, "desligado")}})
    salvar(f"{A}/blockstates/semaforo_pedestre.json", {"variants": {f"facing={l},sinal={c}": v("semaforo_pedestre_" + c, y) for l, y in giros for c in ("pare", "siga", "pisca")}})
    for n in ("maca_hospitalar", "suporte_soro", "cadeira_espera"):
        salvar(f"{A}/blockstates/{n}.json", {"variants": {f"facing={l}": v(n, y) for l, y in giros}})
    for n in NOVOS:
        salvar(f"{A}/items/{n}.json", {"model": {"type": "minecraft:model", "model": ref({"semaforo": "semaforo_verde", "semaforo_pedestre": "semaforo_pedestre_siga"}.get(n, n))}})
        salvar(f"{D}/loot_table/blocks/{n}.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{n}", "pools": [
            {"rolls": 1.0, "conditions": [{"condition": "minecraft:survives_explosion"}], "entries": [{"type": "minecraft:item", "name": f"{NS}:{n}"}]}]})
        pad, chave, q = FORMA[n]
        salvar(f"{D}/recipe/cidade_{n}.json", {"type": "minecraft:crafting_shaped", "category": "building", "key": chave, "pattern": pad, "result": {"id": f"{NS}:{n}", **({"count": q} if q > 1 else {})}})
    arq = f"{R}/data/minecraft/tags/block/mineable/pickaxe.json"
    t = json.load(open(arq, encoding="utf-8"))
    t["values"] = sorted(set(t["values"]) | {f"{NS}:{n}" for n in NOVOS})
    salvar(arq, t)
    for lingua, k in (("pt_br", 0), ("en_us", 1)):
        arq = f"{R}/assets/espiritismo_nomes/lang/{lingua}.json"
        lang = json.load(open(arq, encoding="utf-8"))
        for i, d in NOVOS.items():
            lang[f"block.{NS}.{i}"], lang[f"tooltip.{NS}.{i}"] = d[k], d[2 + k]
        salvar(arq, lang)


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    gravar()
    for m in BL.values():
        for e in m.el:
            assert all(-16 <= q <= 32 for q in e["from"] + e["to"]) and all(p <= q for p, q in zip(e["from"], e["to"])), (m.nome, e["from"], e["to"])
            assert all(0 <= q <= 16 for fc in e["faces"].values() for q in fc["uv"]), m.nome
    print(len(BL), "modelos")
    if len(sys.argv) > 1:
        base.previa(sys.argv[1], BL, W=5, S=300)
