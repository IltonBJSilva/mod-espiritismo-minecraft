"""Livros decorativos (área "estabilidade", PROMPT_V3 §12): modelos JSON de elementos, texturas 128x128 com capa
legível e PREVIEWS renderizados (software, projeção ortográfica) para conferir faces, UV e orientação.

Gera:
  * bloco MCreator `livro` (edição moderna, capa azul):  models/livro_decorativo.json (workspace MCreator),
    assets/.../models/custom/livro_decorativo.json (cópia sem "textures", como o MCreator faz no Build),
    models/block/livro.json, models/item/livro.json, blockstates/livro.json, textures/block/livro_decorativo.png
  * `livro_1857` (1ª edição, capa de papel creme): models/block/itens_livro_1857.json (+ variante "sobre_mesa"),
    textures/block/itens/livro_1857.png, blockstates/livro_1857.json
  * `livro_1857_atril` (livro aberto num atril de madeira): models/block/itens_livro_1857_atril.json,
    blockstates/livro_1857_atril.json, items/livro_1857_atril.json
  * previews em E:/claude-mod-trabalho/tmp/preview_livro/*.png (fora do src)

Uso (na pasta do workspace):  python arte_fonte/estabilidade_livro.py
Este script SUBSTITUI o que arte_fonte/itens_json.py e itens_texturas.py faziam para o livro_1857.
"""
import json
import math
import os
import random

import numpy as np
from PIL import Image, ImageDraw

AQUI = os.path.dirname(os.path.abspath(__file__))
WS = os.path.normpath(os.path.join(AQUI, ".."))
A = os.path.join(WS, "src", "main", "resources", "assets", "mod_espiritismo_minecraft")
PREVIEW = "E:/claude-mod-trabalho/tmp/preview_livro"
MOD = "mod_espiritismo_minecraft"
R = 128  # resolução das texturas (8 px por unidade de modelo)
PX = R // 16


def w(caminho, dados):
    os.makedirs(os.path.dirname(caminho), exist_ok=True)
    with open(caminho, "w", encoding="utf-8", newline="\n") as f:
        json.dump(dados, f, indent=2, ensure_ascii=False)
        f.write("\n")


# ====================================================================== fonte 3x5 (pixel)
FONTE = {
    "A": ["010", "101", "111", "101", "101"], "B": ["110", "101", "110", "101", "110"], "C": ["011", "100", "100", "100", "011"],
    "D": ["110", "101", "101", "101", "110"], "E": ["111", "100", "110", "100", "111"], "F": ["111", "100", "110", "100", "100"],
    "G": ["011", "100", "101", "101", "011"], "H": ["101", "101", "111", "101", "101"], "I": ["1", "1", "1", "1", "1"],
    "K": ["101", "101", "110", "101", "101"], "L": ["100", "100", "100", "100", "111"], "M": ["10001", "11011", "10101", "10001", "10001"],
    "N": ["1001", "1101", "1011", "1001", "1001"], "O": ["010", "101", "101", "101", "010"], "P": ["110", "101", "110", "100", "100"],
    "R": ["110", "101", "110", "101", "101"], "S": ["011", "100", "010", "001", "110"], "T": ["111", "010", "010", "010", "010"],
    "U": ["101", "101", "101", "101", "111"], "V": ["101", "101", "101", "101", "010"], "X": ["101", "101", "010", "101", "101"],
    "Y": ["101", "101", "010", "010", "010"], "Q": ["010", "101", "101", "110", "011"],
    "0": ["111", "101", "101", "101", "111"], "1": ["01", "11", "01", "01", "01"], "5": ["111", "100", "110", "001", "110"],
    "7": ["111", "001", "010", "010", "010"], "8": ["111", "101", "111", "101", "111"], " ": ["00", "00", "00", "00", "00"],
    ".": ["0", "0", "0", "0", "1"], "Í": ["1", "1", "1", "1", "1"],
}


def largura(txt, esc, esp=None):
    esp = esc if esp is None else esp
    return sum(len(FONTE[c][0]) * esc + esp for c in txt) - esp


def texto(img, txt, cx, y, cor, esc=1, esp=None):
    """Escreve centralizado em cx (pixels), topo em y. 'Í' ganha o acento por cima. esp = espaço entre letras."""
    esp = esc if esp is None else esp
    x = cx - largura(txt, esc, esp) // 2
    d = ImageDraw.Draw(img)
    for c in txt:
        g = FONTE[c]
        for j, linha in enumerate(g):
            for i, b in enumerate(linha):
                if b == "1":
                    d.rectangle([x + i * esc, y + j * esc, x + (i + 1) * esc - 1, y + (j + 1) * esc - 1], fill=cor)
        if c == "Í":
            d.rectangle([x, y - 2 * esc, x + esc - 1, y - esc - 1], fill=cor)
        x += len(g[0]) * esc + esp


def ruido(img, caixa, cor, n, semente):
    rnd = random.Random(semente)
    x0, y0, x1, y1 = caixa
    px = img.load()
    for y in range(y0, y1):
        for x in range(x0, x1):
            d = rnd.randint(-n, n)
            px[x, y] = tuple(max(0, min(255, v + d)) for v in cor[:3]) + (255,)


def u(a):
    """Unidades de modelo (0..16) -> pixels."""
    return int(round(a * PX))


# ====================================================================== geometria do livro (FACING=north)
# Quem coloca o bloco fica ao NORTE olhando para o sul (FACING = oposto da direção do olhar). Por isso a capa
# (face de cima) é girada 180° para ficar legível para essa pessoa, e a lombada fica à esquerda dela = leste.
X0, X1, Z0, Z1 = 4.0, 12.0, 2.5, 13.5  # 8 x 11 unidades (meio bloco por ~0,7): livro pequeno, proporção de livro real
CAPA = 0.5
# Layout UV (unidades): capa [0,0,8,11]  contracapa [8,0,16,11]  lombada [0,11,11,12]  páginas oeste [0,12,10,13]
# páginas norte/sul [0,13,7.5,14]  borda capa N/S [0,14,8,14.5]  borda capa L/O [0,14.5,11,15]  partícula = capa


def elementos_livro(dy=0.0):
    y = lambda v: v + dy
    borda_ns = {"uv": [0, 14, 8, 14.5], "texture": "#all"}
    borda_lo = {"uv": [0, 14.5, 11, 15], "texture": "#all"}
    contracapa = {
        "from": [X0, y(0), Z0], "to": [X1, y(CAPA), Z1],
        "faces": {"down": {"uv": [8, 0, 16, 11], "texture": "#all", **({"cullface": "down"} if dy == 0 else {})},
                  "up": {"uv": [8, 0, 16, 11], "texture": "#all"},
                  "north": dict(borda_ns), "south": dict(borda_ns), "east": dict(borda_lo), "west": dict(borda_lo)}}
    paginas = {
        "from": [X0 + 0.5, y(CAPA), Z0 + 0.5], "to": [X1 - 0.5, y(2 - CAPA), Z1 - 0.5],
        "faces": {"north": {"uv": [0, 13, 7.0, 14], "texture": "#all"}, "south": {"uv": [0, 13, 7.0, 14], "texture": "#all"},
                  "west": {"uv": [0, 12, 10, 13], "texture": "#all"}}}
    lombada = {
        "from": [X1 - 0.5, y(CAPA), Z0], "to": [X1, y(2 - CAPA), Z1],
        "faces": {"east": {"uv": [0, 11, 11, 12], "texture": "#all"}, "west": {"uv": [0, 11, 11, 12], "texture": "#all"},
                  "north": {"uv": [0, 14, 0.5, 15], "texture": "#all"}, "south": {"uv": [0, 14, 0.5, 15], "texture": "#all"}}}
    capa = {
        "from": [X0, y(2 - CAPA), Z0], "to": [X1, y(2), Z1],
        "faces": {"up": {"uv": [0, 0, 8, 11], "texture": "#all", "rotation": 180},
                  "down": {"uv": [8, 0, 16, 11], "texture": "#all"},
                  "north": dict(borda_ns), "south": dict(borda_ns), "east": dict(borda_lo), "west": dict(borda_lo)}}
    return [contracapa, paginas, lombada, capa]


DISPLAY_LIVRO = {
    "gui": {"rotation": [62, 180, 0], "translation": [0, 0, 0], "scale": [1.25, 1.25, 1.25]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.6, 0.6, 0.6]},
    "fixed": {"rotation": [-90, 0, 0], "translation": [0, 0, -7], "scale": [1.2, 1.2, 1.2]},
    "head": {"rotation": [0, 0, 0], "translation": [0, 14, 0], "scale": [1, 1, 1]},
    "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 1], "scale": [0.55, 0.55, 0.55]},
    "thirdperson_lefthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 1], "scale": [0.55, 0.55, 0.55]},
    "firstperson_righthand": {"rotation": [0, 180, -25], "translation": [1, 4, 0], "scale": [0.6, 0.6, 0.6]},
    "firstperson_lefthand": {"rotation": [0, 180, 25], "translation": [1, 4, 0], "scale": [0.6, 0.6, 0.6]},
}


# ====================================================================== texturas
def textura_livro(moderno):
    img = Image.new("RGBA", (R, R), (0, 0, 0, 0))
    if moderno:
        pano, escuro, ouro, papel = (28, 46, 92), (18, 30, 62), (214, 178, 86), (236, 226, 200)
    else:
        pano, escuro, ouro, papel = (226, 212, 176), (176, 150, 110), (70, 52, 36), (240, 232, 210)
    # capa e contracapa
    ruido(img, (0, 0, u(8), u(11)), pano, 4, 1)
    ruido(img, (u(8), 0, u(16), u(11)), pano, 4, 2)
    d = ImageDraw.Draw(img)
    for x0 in (0, u(8)):  # moldura
        d.rectangle([x0 + 2, 2, x0 + u(8) - 3, u(11) - 3], outline=ouro if moderno else escuro)
    cx = u(8) // 2
    if moderno:
        d.rectangle([5, 5, u(8) - 6, u(11) - 6], outline=escuro)
        texto(img, "O LIVRO", cx, 12, ouro, 2)
        texto(img, "DOS", cx, 26, ouro, 2)
        texto(img, "ESPÍRITOS", cx, 42, ouro, 2, 1)
        d.line([12, 58, u(8) - 13, 58], fill=ouro)
        # ornamento geométrico simples (losango) — o Espiritismo não usa símbolos nem emblemas religiosos
        for k in range(4):
            d.line([cx - k, 63 + k, cx + k - 1, 63 + k], fill=ouro)
            d.line([cx - k, 70 - k, cx + k - 1, 70 - k], fill=ouro)
        texto(img, "ALLAN KARDEC", cx, 76, ouro, 1)
        # contracapa: só a moldura e um selo discreto
        d.rectangle([u(8) + cx - 4, 40, u(8) + cx + 3, 47], outline=ouro)
    else:
        texto(img, "LE LIVRE", cx, 8, escuro, 2)
        texto(img, "DES", cx, 21, escuro, 2)
        texto(img, "ESPRITS", cx, 34, escuro, 2)
        d.line([10, 48, u(8) - 11, 48], fill=escuro)
        texto(img, "ALLAN KARDEC", cx, 54, escuro, 1)
        d.line([22, 63, u(8) - 23, 63], fill=escuro)
        texto(img, "PARIS", cx, 70, escuro, 1)
        texto(img, "1857", cx, 78, escuro, 1)
    # lombada (11 x 1 unidades = 88 x 8 px): título ao longo da lombada
    ruido(img, (0, u(11), u(11), u(12)), escuro if moderno else (150, 120, 84), 3, 3)
    texto(img, "KARDEC" if moderno else "LIVRE DES ESPRITS", u(11) // 2, u(11) + 2, ouro if moderno else (240, 228, 200), 1)
    # páginas: linhas finas (folhas) — oeste [0,12,10,13] e norte/sul [0,13,7.5,14]
    for caixa in ((0, u(12), u(10), u(13)), (0, u(13), u(7.5), u(14))):
        ruido(img, caixa, papel, 3, 4)
        for yy in range(caixa[1] + 1, caixa[3], 2):
            d.line([caixa[0], yy, caixa[2] - 1, yy], fill=tuple(max(0, v - 28) for v in papel))
    # bordas da capa
    ruido(img, (0, u(14), u(8), u(14.5)), escuro if moderno else (196, 176, 140), 2, 5)
    ruido(img, (0, u(14.5), u(11), u(15)), escuro if moderno else (196, 176, 140), 2, 6)
    return img


# ====================================================================== JSON
def modelo_mcreator():
    """Bloco MCreator `livro`: modelo JSON de elementos no workspace (models/) + saídas que o Build geraria."""
    base = {"credit": "Mod Espiritismo — livro decorativo (gerado por arte_fonte/estabilidade_livro.py)",
            "parent": "block/block", "display": DISPLAY_LIVRO,
            "textures": {"all": f"{MOD}:block/livro_decorativo", "particle": f"{MOD}:block/livro_decorativo"},
            "elements": elementos_livro()}
    w(os.path.join(WS, "models", "livro_decorativo.json"), base)  # o que o MCreator guarda no workspace
    sem_tex = {k: v for k, v in base.items() if k != "textures"}  # JSON_noinlinetextures (cópia do Build)
    w(os.path.join(A, "models", "custom", "livro_decorativo.json"), sem_tex)
    # block_cmodel.json.ftl (renderType 2)
    w(os.path.join(A, "models", "block", "livro.json"),
      {"parent": f"{MOD}:custom/livro_decorativo", "textures": {"all": f"{MOD}:block/livro_decorativo", "particle": f"{MOD}:block/livro_decorativo"}})
    # block_item.json.ftl (renderType 2, sem itemTexture)
    w(os.path.join(A, "models", "item", "livro.json"),
      {"parent": f"{MOD}:block/livro", "display": {"thirdperson": {"rotation": [10, -45, 170], "translation": [0, 1.5, -2.75], "scale": [0.375, 0.375, 0.375]}}})
    # block_states.json.ftl (rotationMode 1, sem pitch)
    m = f"{MOD}:block/livro"
    w(os.path.join(A, "blockstates", "livro.json"), {"variants": {
        "facing=north": {"model": m}, "facing=east": {"model": m, "y": 90}, "facing=south": {"model": m, "y": 180}, "facing=west": {"model": m, "y": 270}}})
    w(os.path.join(A, "items", "livro.json"), {"model": {"type": "minecraft:model", "model": f"{MOD}:item/livro"}})


def modelo_1857():
    t = f"{MOD}:block/itens/livro_1857"
    base = {"parent": "block/block", "display": DISPLAY_LIVRO, "textures": {"all": t, "particle": t}, "elements": elementos_livro()}
    w(os.path.join(A, "models", "block", "itens_livro_1857.json"), base)
    # Sobre a mesa mediúnica (tampo a 14/16): o livro desce 2 px para encostar no tampo.
    w(os.path.join(A, "models", "block", "itens_livro_1857_mesa.json"), {"parent": "block/block", "textures": {"all": t, "particle": t}, "elements": elementos_livro(-2.0)})
    var = {}
    for mesa in ("false", "true"):
        nome = f"{MOD}:block/itens_livro_1857" + ("_mesa" if mesa == "true" else "")
        for f, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270)):
            v = {"model": nome}
            if y:
                v["y"] = y
            var[f"facing={f},sobre_mesa={mesa}"] = v
    w(os.path.join(A, "blockstates", "livro_1857.json"), {"variants": var})
    w(os.path.join(A, "items", "livro_1857.json"), {"model": {"type": "minecraft:model", "model": f"{MOD}:block/itens_livro_1857"}})


def modelo_atril():
    """Atril pequeno de madeira (abeto) com o livro de 1857 ABERTO, inclinado 22,5° para quem lê (ao norte)."""
    mad = "minecraft:block/spruce_planks"
    ab = f"{MOD}:block/itens/livro_aberto"
    pg = f"{MOD}:block/itens/livro_1857"
    def caixa(fr, to, tex, uvs=None, rot=None, faces=("north", "south", "east", "west", "up", "down")):
        e = {"from": fr, "to": to, "faces": {}}
        for f in faces:
            e["faces"][f] = {"texture": tex}
            if uvs and f in uvs:
                e["faces"][f]["uv"] = uvs[f]
        if rot:
            e["rotation"] = rot
        return e
    incl = {"angle": -22.5, "axis": "x", "origin": [8, 11, 8]}
    els = [
        caixa([3, 0, 4], [13, 1, 12], "#madeira"),                       # base
        caixa([7, 1, 7], [9, 10, 9], "#madeira", faces=("north", "south", "east", "west")),  # coluna
        caixa([2.5, 10, 3], [13.5, 11, 13], "#madeira", rot=incl),      # tampo inclinado
        caixa([2.5, 11, 3], [13.5, 12, 3.5], "#madeira", rot=incl),    # aparador do livro (borda baixa, ao norte, do lado de quem lê)
        # livro aberto: miolo com as páginas (textura livro_aberto) e a capa de 1857 por baixo
        {"from": [3.5, 11, 3.5], "to": [12.5, 11.75, 12.5], "rotation": incl, "faces": {
            "up": {"uv": [0, 0, 16, 12], "texture": "#aberto", "rotation": 180},
            "north": {"uv": [0, 12, 7.5, 13], "texture": "#paginas"}, "south": {"uv": [0, 12, 7.5, 13], "texture": "#paginas"},
            "east": {"uv": [0, 12, 8.5, 13], "texture": "#paginas"}, "west": {"uv": [0, 12, 8.5, 13], "texture": "#paginas"}}},
    ]
    modelo = {"parent": "block/block",
              "display": {"gui": {"rotation": [30, 160, 0], "translation": [0, 0, 0], "scale": [0.625, 0.625, 0.625]},
                          "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.25, 0.25, 0.25]},
                          "fixed": {"rotation": [0, 180, 0], "translation": [0, 0, 0], "scale": [0.5, 0.5, 0.5]},
                          "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
                          "firstperson_righthand": {"rotation": [0, 135, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]},
                          "firstperson_lefthand": {"rotation": [0, 135, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]}},
              "textures": {"madeira": mad, "aberto": ab, "paginas": pg, "particle": mad}, "elements": els}
    w(os.path.join(A, "models", "block", "itens_livro_1857_atril.json"), modelo)
    m = f"{MOD}:block/itens_livro_1857_atril"
    w(os.path.join(A, "blockstates", "livro_1857_atril.json"), {"variants": {
        "facing=north": {"model": m}, "facing=east": {"model": m, "y": 90}, "facing=south": {"model": m, "y": 180}, "facing=west": {"model": m, "y": 270}}})
    w(os.path.join(A, "items", "livro_1857_atril.json"), {"model": {"type": "minecraft:model", "model": m}})


# ====================================================================== renderizador de preview (ortográfico, painter)
def face_quad(e, d):
    (x1, y1, z1), (x2, y2, z2) = e["from"], e["to"]
    dx, dy, dz = x2 - x1, y2 - y1, z2 - z1
    tab = {"up": ((x1, y2, z1), (dx, 0, 0), (0, 0, dz)), "down": ((x1, y1, z2), (dx, 0, 0), (0, 0, -dz)),
           "north": ((x2, y2, z1), (-dx, 0, 0), (0, -dy, 0)), "south": ((x1, y2, z2), (dx, 0, 0), (0, -dy, 0)),
           "west": ((x1, y2, z1), (0, 0, dz), (0, -dy, 0)), "east": ((x2, y2, z2), (0, 0, -dz), (0, -dy, 0))}
    o, a, b = tab[d]
    return np.array(o, float), np.array(a, float), np.array(b, float)


def uv_padrao(e, d):
    (x1, y1, z1), (x2, y2, z2) = e["from"], e["to"]
    return {"down": [x1, 16 - z2, x2, 16 - z1], "up": [x1, z1, x2, z2], "north": [16 - x2, 16 - y2, 16 - x1, 16 - y1],
            "south": [x1, 16 - y2, x2, 16 - y1], "west": [z1, 16 - y2, z2, 16 - y1], "east": [16 - z2, 16 - y2, 16 - z1, 16 - y1]}[d]


def rot_eixo(eixo, graus):
    a = math.radians(graus)
    c, s = math.cos(a), math.sin(a)
    if eixo == "x":
        return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
    if eixo == "y":
        return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


def transformar_elem(e, p):
    r = e.get("rotation")
    if not r:
        return p
    org = np.array(r["origin"], float)
    return rot_eixo(r["axis"], r["angle"]) @ (p - org) + org


def render(modelo, texturas, vista, tam=256, estado_y=0, display=None):
    """vista: 'topo' (de cima, norte em cima), 'iso' (de cima/sudeste), 'frente' (do norte, como quem colocou)."""
    tris = []
    for e in modelo["elements"]:
        for d, f in e["faces"].items():
            o, a, b = face_quad(e, d)
            cantos = [o, o + a, o + a + b, o + b]
            cantos = [transformar_elem(e, c) for c in cantos]
            # blockstate y: gira em volta do centro (y=90 leva o norte para o leste)
            if estado_y:
                ry = rot_eixo("y", -estado_y)
                cantos = [ry @ (c - 8) + 8 for c in cantos]
            if display:
                t = np.array(display.get("translation", [0, 0, 0]), float)
                rx, ryy, rz = display.get("rotation", [0, 0, 0])
                R_ = rot_eixo("x", rx) @ rot_eixo("y", ryy) @ rot_eixo("z", rz)
                s = np.array(display.get("scale", [1, 1, 1]), float)
                cantos = [t + R_ @ (s * (c - 8)) + 8 for c in cantos]
            tex = f["texture"].lstrip("#")
            uv = f.get("uv", uv_padrao(e, d))
            tris.append((cantos, texturas[tex], uv, f.get("rotation", 0), d))
    # câmera
    if vista == "topo":
        cam = np.array([[1, 0, 0], [0, 0, 1], [0, 1, 0]], float)  # tela x=x, tela y=z (norte em cima), profundidade=y
    elif vista == "frente":  # do norte olhando para o sul, de cima a 45°
        cam = rot_eixo("x", -45) @ np.array([[-1, 0, 0], [0, -1, 0], [0, 0, -1]], float) @ np.array([[1, 0, 0], [0, -1, 0], [0, 0, 1]], float)
        cam = None
    if vista == "gui" or vista == "frente" or vista == "iso":
        pass
    img = Image.new("RGBA", (tam, tam), (70, 74, 80, 255))
    zbuf = np.full((tam, tam), -1e9)
    out = np.array(img)
    esc = tam / 16 * (0.9 if vista != "topo" else 1.0)

    def proj(c):
        x, y, z = c - 8
        if vista == "topo":
            return np.array([x, z, y])
        if vista == "gui":  # câmera do item: olha para -z, y para cima
            return np.array([x, -y, z])
        if vista == "frente":  # do norte, 45° acima: tela x = -x (oeste à direita de quem olha p/ o sul)
            ang = math.radians(50)
            sy = -(z * math.sin(ang) + y * math.cos(ang))
            prof = -z * math.cos(ang) + y * math.sin(ang)
            return np.array([-x, sy, prof])
        # iso: de sudeste, 35° acima
        th = math.radians(45)
        xr, zr = x * math.cos(th) - z * math.sin(th), x * math.sin(th) + z * math.cos(th)
        ph = math.radians(35)
        return np.array([xr, -(y * math.cos(ph) - zr * math.sin(ph)), zr * math.cos(ph) + y * math.sin(ph)])

    for cantos, texi, uv, rot, d in tris:
        P = [proj(c) for c in cantos]
        O = P[0]; Ax = P[1] - P[0]; Bx = P[3] - P[0]
        M = np.array([[Ax[0], Bx[0]], [Ax[1], Bx[1]]]) * esc
        if abs(np.linalg.det(M)) < 1e-6:
            continue
        Mi = np.linalg.inv(M)
        xs = [p[0] * esc + tam / 2 for p in P]; ys = [p[1] * esc + tam / 2 for p in P]
        x0, x1 = max(0, int(min(xs))), min(tam - 1, int(max(xs)) + 1)
        y0, y1 = max(0, int(min(ys))), min(tam - 1, int(max(ys)) + 1)
        if x1 < x0 or y1 < y0:
            continue
        gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
        rx = gx - (O[0] * esc + tam / 2); ry = gy - (O[1] * esc + tam / 2)
        s = Mi[0, 0] * rx + Mi[0, 1] * ry
        t = Mi[1, 0] * rx + Mi[1, 1] * ry
        dentro = (s >= 0) & (s <= 1) & (t >= 0) & (t <= 1)
        prof = O[2] + s * Ax[2] + t * Bx[2]
        if rot == 90:
            ss, tt = t, 1 - s
        elif rot == 180:
            ss, tt = 1 - s, 1 - t
        elif rot == 270:
            ss, tt = 1 - t, s
        else:
            ss, tt = s, t
        uu = uv[0] + ss * (uv[2] - uv[0]); vv = uv[1] + tt * (uv[3] - uv[1])
        tw, th_ = texi.shape[1], texi.shape[0]
        ix = np.clip((uu / 16 * tw).astype(int), 0, tw - 1); iy = np.clip((vv / 16 * th_).astype(int), 0, th_ - 1)
        cor = texi[iy, ix]
        luz = {"up": 1.0, "down": 0.5, "north": 0.8, "south": 0.8, "east": 0.6, "west": 0.6}[d]
        alvo = zbuf[y0:y1 + 1, x0:x1 + 1]
        ok = dentro & (prof > alvo) & (cor[..., 3] > 0)
        alvo[ok] = prof[ok]
        bloco = out[y0:y1 + 1, x0:x1 + 1]
        bloco[ok, :3] = (cor[ok, :3] * luz).astype(np.uint8)
        bloco[ok, 3] = 255
    return Image.fromarray(out)


def previews(tex_moderno, tex_1857):
    os.makedirs(PREVIEW, exist_ok=True)
    def arr(img):
        return np.array(img.convert("RGBA"))
    mad = Image.new("RGBA", (16, 16), (114, 84, 48, 255))
    aberto = Image.open(os.path.join(A, "textures", "block", "itens", "livro_aberto.png")).convert("RGBA")
    livro = {"elements": elementos_livro()}
    atril = json.load(open(os.path.join(A, "models", "block", "itens_livro_1857_atril.json"), encoding="utf-8"))
    linhas = []
    for nome, tex in (("livro (moderno)", tex_moderno), ("livro_1857", tex_1857)):
        t = {"all": arr(tex)}
        quadros = [render(livro, t, "topo", estado_y=y) for y in (0, 90, 180, 270)]
        quadros.append(render(livro, t, "frente"))
        quadros.append(render(livro, t, "iso"))
        quadros.append(render(livro, t, "gui", display=DISPLAY_LIVRO["gui"]))
        quadros.append(render(livro, t, "gui", display=DISPLAY_LIVRO["ground"]))
        linhas.append((nome, quadros))
    ta = {"madeira": arr(mad), "aberto": arr(aberto), "paginas": arr(tex_1857)}
    linhas.append(("livro_1857_atril", [render(atril, ta, "topo"), render(atril, ta, "frente"), render(atril, ta, "iso"), render(atril, ta, "gui", display=atril["display"]["gui"])]))
    legendas = ["topo N", "topo L (y90)", "topo S (y180)", "topo O (y270)", "quem colocou", "iso", "inventário", "chão (drop)"]
    folha = Image.new("RGBA", (8 * 260, len(linhas) * 290), (40, 40, 44, 255))
    d = ImageDraw.Draw(folha)
    for i, (nome, qs) in enumerate(linhas):
        d.text((6, i * 290 + 2), nome, fill=(255, 255, 255, 255))
        for j, q in enumerate(qs):
            folha.paste(q, (j * 260, i * 290 + 18))
            d.text((j * 260 + 4, i * 290 + 276), legendas[j] if i < 2 else ["topo", "quem lê", "iso", "inventário"][j], fill=(220, 220, 220, 255))
    folha.save(os.path.join(PREVIEW, "livros_previews.png"))
    big = Image.new("RGBA", (2 * R * 3 + 20, R * 3), (40, 40, 44, 255))
    big.paste(tex_moderno.resize((R * 3, R * 3), Image.NEAREST), (0, 0))
    big.paste(tex_1857.resize((R * 3, R * 3), Image.NEAREST), (R * 3 + 20, 0))
    big.save(os.path.join(PREVIEW, "livros_texturas.png"))


def main():
    moderno = textura_livro(True)
    t1857 = textura_livro(False)
    moderno.save(os.path.join(A, "textures", "block", "livro_decorativo.png"))
    t1857.save(os.path.join(A, "textures", "block", "itens", "livro_1857.png"))
    modelo_mcreator()
    modelo_1857()
    modelo_atril()
    previews(moderno, t1857)
    print("ok ->", PREVIEW)


if __name__ == "__main__":
    main()
