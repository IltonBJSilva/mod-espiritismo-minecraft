"""Chão das obras de rua (asfalto quebrado, vala, cano, brita, asfalto novo), as luzes apagadas da falta de luz e os itens que se levam à equipe.

Uso (na pasta do workspace):  python arte_fonte/imprevistos_blocos.py [previa.png]   (imprevistos_3d.py também chama gravar())
O chão da obra é um efeito visual: o jogo só o mostra na tela de quem está perto, o mundo continua com o asfalto.
"""
import json
import os
import random
import sys

from PIL import Image

import modelos_3d as base
from cidade_3d import mostra
from modelos_3d import A, NS, M, mult, salvar

TB = os.path.join(A, "textures", "block")


def tex(nome, f, semente=7):
    r = random.Random(nome + str(semente))
    im = Image.new("RGB", (16, 16))
    for y in range(16):
        for x in range(16):
            im.putpixel((x, y), tuple(max(0, min(255, int(v))) for v in f(x, y, r)))
    im.save(os.path.join(TB, nome + ".png"))


def ruido(cor, v):
    return lambda x, y, r: mult(cor, 1 + r.uniform(-v, v))


def texturas():
    rachas = {(x, int(5 + 2.4 * __import__("math").sin(x * .9) + x * .25)) for x in range(16)} | {(int(9 + 2 * __import__("math").sin(y * 1.1)), y) for y in range(16)} | {(i, 15 - i) for i in range(5)}

    def quebrado(x, y, r):
        if (x, y) in rachas:
            return mult((44, 40, 38), r.uniform(.9, 1.1))
        if (x, y - 1) in rachas:
            return mult((96, 95, 96), r.uniform(.94, 1.06))
        if 2 <= x <= 5 and 9 <= y <= 12 and (x + y) % 5:
            return mult((124, 98, 72), r.uniform(.85, 1.12))
        return mult((63, 63, 66), r.uniform(.9, 1.14))

    def terra(x, y, r):
        c = (118, 92, 66) if r.random() > .12 else (92, 90, 86)
        return mult(c, r.uniform(.84, 1.1))

    def parede(x, y, r):
        if y < 2:
            return mult((58, 58, 61), r.uniform(.92, 1.08))
        if y < 5:
            return mult((120, 118, 112), r.uniform(.84, 1.1))
        return mult((112 - y * 2, 86 - y * 1.6, 60 - y), r.uniform(.84, 1.12))

    def brita(x, y, r):
        k = r.random()
        return mult((146, 144, 140) if k > .55 else (112, 111, 110) if k > .2 else (84, 84, 86), r.uniform(.94, 1.06))
    tex("obra_quebrado", quebrado)
    tex("obra_terra", terra)
    tex("obra_parede", parede)
    tex("obra_brita", brita)
    tex("obra_asfalto_novo", ruido((40, 40, 43), .13))
    for n, c in (("agua", (70, 128, 186)), ("drenagem", (128, 128, 126)), ("fibra", (232, 122, 44))):
        tex("obra_cano_" + n, lambda x, y, r, c=c: mult(c, (.72 if x % 16 in (0, 15) else 1.12 if 5 < y < 9 else 1) * r.uniform(.97, 1.03)))


    # Luminárias sem energia: vidro fosco cinzento, com a moldura à mostra
    def lampada(x, y, r):
        b = min(x, y, 15 - x, 15 - y)
        return mult((92, 90, 84) if b == 0 else (150, 148, 140) if b == 1 else (128 + (x + y), 126 + (x + y), 118 + (x + y)), r.uniform(.97, 1.03))

    def refletor(x, y, r):
        b = min(x, y, 15 - x, 15 - y)
        return mult((84, 96, 98) if b == 0 or x in (7, 8) or y in (7, 8) else (122, 138, 140), r.uniform(.95, 1.05))
    tex("luz_lampada_apagada", lampada)
    tex("luz_refletor_apagado", refletor)


def t(n):
    return f"{NS}:block/{n}"


def cubo(n):
    return {"parent": "minecraft:block/cube_all", "textures": {"all": t(n)}}


def blocos():
    mod = lambda n, o: salvar(f"{A}/models/block/obra_{n}.json", o)
    mod("quebrado", cubo("obra_quebrado"))
    mod("novo", cubo("obra_asfalto_novo"))
    fundo = lambda n, y: {"parent": "minecraft:block/block", "textures": {"particle": t(n), "t": t(n)}, "elements": [
        {"from": [0, 0, 0], "to": [16, y, 16], "faces": {"up": {"uv": [0, 0, 16, 16], "texture": "#t"}, "down": {"uv": [0, 0, 16, 16], "texture": "#t", "cullface": "down"}}}]}
    mod("fundo", fundo("obra_terra", 1))
    mod("brita", fundo("obra_brita", 12))
    mod("parede", {"textures": {"particle": t("obra_parede"), "t": t("obra_parede")}, "elements": [
        {"from": [0, 0, .05], "to": [16, 15.98, .05], "shade": True, "faces": {"south": {"uv": [0, 0, 16, 16], "texture": "#t"}}}]})
    for n in ("agua", "drenagem", "fibra"):  # cano ao longo de z, em oito lados
        ele = []
        for g in (0, 45):
            r = {"rotation": {"origin": [8, 5, 8], "axis": "z", "angle": g}} if g else {}
            k = .01 if g else 0
            for a, b, l in (([4.5, 3.5, 0], [11.5, 6.5, 16], ("east", "west")), ([6.5, 1.5, 0], [9.5, 8.5, 16], ("up", "down"))):
                ele.append({"from": a, "to": b, **r, "faces": {f: {"uv": [0, 6, 16, 9], "texture": "#t", **({"rotation": 90} if f in ("up", "down") else {})} for f in l}})
        ele.append({"from": [3.9, .9, 7], "to": [12.1, 9.1, 9], "faces": {f: {"uv": [0, 0, 8, 8] if f in ("north", "south") else [0, 0, 2, 8], "texture": "#t"} for f in ("north", "south", "east", "west", "up", "down")}})
        mod("cano_" + n, {"textures": {"particle": t("obra_cano_" + n), "t": t("obra_cano_" + n)}, "elements": ele})
    ref = lambda n, **k: {"model": f"{NS}:block/obra_{n}", **k}
    partes = [{"when": {"etapa": "quebrado"}, "apply": ref("quebrado")}, {"when": {"etapa": "novo"}, "apply": ref("novo")}, {"when": {"etapa": "brita"}, "apply": ref("brita")},
              {"when": {"etapa": "vala|cano"}, "apply": ref("fundo")}]
    for lado, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        partes.append({"when": {"AND": [{"etapa": "vala|cano|brita"}, {lado: "true"}]}, "apply": ref("parede", **({"y": y} if y else {}))})
    for i, n in enumerate(("agua", "drenagem", "fibra")):
        for eixo in "xz":
            partes.append({"when": {"etapa": "cano", "axis": eixo, "motivo": str(i)}, "apply": ref("cano_" + n, **({"y": 90} if eixo == "x" else {}))})
    salvar(f"{A}/blockstates/obra_chao.json", {"multipart": partes})
    # Falta de luz
    for n, tx in (("lampada", "luz_lampada_apagada"), ("refletor", "luz_refletor_apagado")):
        salvar(f"{A}/models/block/luz_{n}.json", cubo(tx))
    vidro, metal = {"uv": [0, 0, 16, 16], "texture": "#v"}, {"uv": [0, 0, 16, 16], "texture": "#m"}
    for n, dy in (("lanterna", 0), ("lanterna_pendurada", 1)):
        ele = [{"from": a, "to": b, "faces": {f: q for f in ("north", "south", "east", "west", "up", "down")}} for a, b, q in
               (([5, dy, 5], [11, dy + 1, 11], metal), ([5.4, dy + 1, 5.4], [10.6, dy + 6, 10.6], vidro), ([5, dy + 6, 5], [11, dy + 7, 11], metal), ([6, dy + 7, 6], [10, dy + 9, 10], metal))]
        if dy:
            ele.append({"from": [7.4, 10, 7.4], "to": [8.6, 16, 8.6], "faces": {f: metal for f in ("north", "south", "east", "west")}})
        salvar(f"{A}/models/block/luz_{n}.json", {"parent": "minecraft:block/block", "textures": {"particle": t("luz_lampada_apagada"), "v": t("luz_lampada_apagada"), "m": t("obra_asfalto_novo")}, "elements": ele})
    salvar(f"{A}/blockstates/luz_apagada.json", {"variants": {f"tipo={i}": {"model": f"{NS}:block/luz_{n}"} for i, n in enumerate(("lampada", "refletor", "lanterna", "lanterna_pendurada"))}})
    # Bonequinho do pedestre sem energia: acrescenta ao que cidade_3d.py gera
    salvar(f"{A}/models/block/cidade_semaforo_pedestre_apagado.json", {"parent": f"{NS}:block/cidade_semaforo_pedestre_pare", "textures": {"ped_pare": f"{NS}:block/modelos/ped_pare_off"}})
    with open(f"{A}/blockstates/semaforo_pedestre.json", encoding="utf-8") as f:
        b = json.load(f)
    for lado, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
        b["variants"][f"facing={lado},sinal=apagado"] = {"model": f"{NS}:block/cidade_semaforo_pedestre_apagado", **({"y": y} if y else {})}
    salvar(f"{A}/blockstates/semaforo_pedestre.json", b)


# ------------------------------------------------------------------ Itens
for n, c, v in (("obra_laranja", (236, 108, 40), 6), ("obra_branco", (242, 242, 238), 4), ("obra_preto", (44, 46, 50), 4), ("obra_azul", (96, 170, 226), 8), ("obra_tampa", (36, 92, 164), 5),
                ("obra_vermelho", (190, 52, 44), 6), ("obra_cromo", (186, 192, 198), 5), ("obra_papelao", (182, 142, 92), 7)):
    base.material(n, c, v)
I = {}


def peca(n):
    I[n] = M("item_" + n, mostra(.95, 0, 205))
    return I[n]


m = peca("cones_obra")
for k, (x, z, y) in enumerate(((5, 5, 0), (10.6, 9.4, 0))):
    m.cx((x - 3.2, y, z - 3.2), (x + 3.2, y + .9, z + 3.2), "obra_laranja")
    for i, (w, h) in enumerate(((2.3, 2.9), (1.8, 2.7), (1.3, 2.7), (.8, 2.2))):
        a = y + .9 + sum((2.9, 2.7, 2.7, 2.2)[:i])
        m.cx((x - w, a, z - w), (x + w, a + h, z + w), "obra_branco" if i % 2 else "obra_laranja")
m = peca("agua_obra")
m.cx((2, 0, 4), (14, 3, 12), "obra_papelao")
for x in (4.2, 8, 11.8):
    for z in (6, 10):
        m.cx((x - 1.5, .4, z - 1.5), (x + 1.5, 8, z + 1.5), "obra_azul")
        m.cx((x - .8, 8, z - .8), (x + .8, 9.6, z + .8), "obra_tampa")
        m.cx((x - 1.55, 3.6, z - 1.55), (x + 1.55, 5.8, z + 1.55), "obra_branco")
m = peca("caixa_ferramentas")
m.cx((1.5, 0, 4.5), (14.5, 6, 11.5), "obra_vermelho")
m.cx((1.3, 6, 4.3), (14.7, 6.6, 11.7), "obra_cromo")
m.cx((1.5, 6.6, 4.5), (14.5, 8.6, 11.5), "obra_vermelho")
m.cx((5, 8.6, 7.4), (5.8, 11, 8.6), "obra_preto")
m.cx((10.2, 8.6, 7.4), (11, 11, 8.6), "obra_preto")
m.cx((5, 10.4, 7.3), (11, 11.4, 8.7), "obra_preto")
for x in (4, 10.6):
    m.cx((x, 5, 4.1), (x + 1.4, 7.4, 4.5), "obra_cromo")
base.material("obra_cera", (250, 238, 208), 4)
base.material("obra_chama", (255, 190, 70), 8)
m = peca("velas_vizinho")
for x, z, h in ((4.6, 6, 9), (8, 9, 12), (11.4, 6, 7)):
    m.cx((x - 1.3, 0, z - 1.3), (x + 1.3, h, z + 1.3), "obra_cera")
    m.cx((x - .2, h, z - .2), (x + .2, h + .8, z + .2), "obra_preto")
    m.cx((x - .6, h + .8, z - .6), (x + .6, h + 3, z + .6), "obra_chama")
m = peca("caixa_termica")
m.cx((2, 0, 4), (14, 7, 12), "obra_azul")
m.cx((1.6, 7, 3.6), (14.4, 9.4, 12.4), "obra_branco")
m.cx((5, 2.2, 3.8), (11, 5.4, 4), "obra_branco")
m.cx((4.4, 9.4, 7.4), (5.4, 11, 8.6), "obra_tampa")
m.cx((10.6, 9.4, 7.4), (11.6, 11, 8.6), "obra_tampa")
m.cx((4.4, 11, 7.4), (11.6, 12, 8.6), "obra_tampa")


def gravar():
    texturas()
    blocos()
    for n, m in I.items():
        salvar(f"{A}/models/item/obra_{n}.json", m.json())
        salvar(f"{A}/items/{n}.json", {"model": {"type": "minecraft:model", "model": f"{NS}:item/obra_{n}"}})


if __name__ == "__main__":
    gravar()
    if len(sys.argv) > 1:
        base.previa(sys.argv[1], {m.nome: m for m in I.values()}, W=3)
