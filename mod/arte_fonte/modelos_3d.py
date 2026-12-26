"""Modelos 3D (JSON no padrão Minecraft/Blockbench) dos itens que apareciam chapados na mão e da Estante Espírita. No inventário continua o ícone 2D; na mão, no chão e na moldura aparece o 3D (como a luneta vanilla).

Uso (na pasta do workspace):  python arte_fonte/modelos_3d.py [previa.png]
Os modelos são feitos na MESMA pose do ícone, para valerem as posições de mão padrão do Minecraft. Dá para abrir
qualquer um no Blockbench (File > Open Model).
"""
import json
import os
import random
import sys
from collections import Counter

from PIL import Image

AQUI = os.path.dirname(os.path.abspath(__file__))
NS = "mod_espiritismo_minecraft"
A = os.path.join(AQUI, "..", "src", "main", "resources", "assets", NS)
LADOS = ("north", "south", "east", "west", "up", "down")
MODELOS = {}

GERADO = {
    "ground": {"translation": [0, 2, 0], "scale": [0.5] * 3},
    "head": {"rotation": [0, 180, 0], "translation": [0, 13, 7]},
    "thirdperson_righthand": {"translation": [0, 3, 1], "scale": [0.55] * 3},
    "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68] * 3},
    "fixed": {"rotation": [0, 180, 0]},
}
FERRAMENTA = dict(GERADO, thirdperson_righthand={"rotation": [0, -90, 55], "translation": [0, 4, 0.5], "scale": [0.85] * 3},
                  thirdperson_lefthand={"rotation": [0, 90, -55], "translation": [0, 4, 0.5], "scale": [0.85] * 3},
                  firstperson_lefthand={"rotation": [0, 90, -25], "translation": [1.13, 3.2, 1.13], "scale": [0.68] * 3})


def salvar(caminho, obj):
    os.makedirs(os.path.dirname(caminho), exist_ok=True)
    with open(caminho, "w", encoding="utf-8", newline="\n") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)


# ------------------------------------------------------------------ Texturas de material (16x16)
def material(nome, cor, variacao=7, desenho=None):
    r = random.Random(nome)
    im = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            d = r.randint(-variacao, variacao)
            c = tuple(max(0, min(255, v + d)) for v in cor)
            if desenho:
                c = desenho(x, y, c)
            im.putpixel((x, y), c if len(c) == 4 else c + (255,))
    p = os.path.join(A, "textures", "block", "modelos", nome + ".png")
    os.makedirs(os.path.dirname(p), exist_ok=True)
    im.save(p)


def mult(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c)


def veio(x, y, c):
    return mult(c, 0.86 if (x + y // 5) % 4 == 0 else 1)


def tabua(x, y, c):
    return mult(c, 0.7 if y % 8 == 7 else 0.92 if (x * 3 + y) % 7 == 0 else 1)


def trama(x, y, c):
    return mult(c, 1.12 if (x // 2 + y // 2) % 2 else 0.8)


def paginas(x, y, c):
    return mult(c, 0.86 if x % 2 else 1)


def trico(x, y, c):
    return mult(c, 0.92 if (x + y // 2) % 2 else 1.03)


def canelado(x, y, c):
    return mult(c, 0.82 if x % 2 else 1.08)


def xadrez(x, y, c):
    a, b = x % 4 < 2, y % 4 < 2
    return (190, 62, 58) if a and b else (222, 142, 136) if a or b else c


def lombadas(x, y, c):
    return mult(c, 0.75 if y in (2, 3, 12, 13) else 1)


for n, cor, v, d in [
    ("tampo", (214, 160, 88), 5, veio), ("faixa", (120, 72, 36), 5, veio), ("braco", (74, 44, 24), 4, veio),
    ("escuro", (34, 24, 18), 2, None), ("osso", (240, 232, 208), 4, None), ("corda", (225, 225, 215), 3, None),
    ("palha", (190, 140, 72), 6, trama), ("aro", (150, 100, 48), 6, veio), ("pao", (206, 140, 66), 8, None),
    ("maca", (200, 40, 36), 8, None), ("cenoura", (236, 126, 40), 6, None), ("folha", (84, 146, 60), 10, None),
    ("tigela", (118, 72, 38), 6, veio), ("caldo", (226, 134, 44), 9, None), ("ferro", (58, 62, 72), 5, None),
    ("ferro_claro", (112, 120, 134), 5, None), ("luz", (255, 222, 118), 10, None), ("chama", (255, 250, 226), 3, None),
    ("ouro", (214, 164, 54), 9, None), ("noite", (28, 48, 82), 5, None), ("agulha", (176, 220, 255), 3, None),
    ("agua", (92, 156, 240), 8, None), ("vidro", (206, 232, 250), 4, None), ("rolha", (198, 60, 52), 5, None),
    ("manta", (146, 164, 220), 6, trama), ("manta_faixa", (242, 236, 214), 4, None), ("papel", (246, 240, 222), 4, paginas),
    ("madeira", (150, 102, 58), 6, tabua), ("madeira_escura", (92, 58, 30), 5, tabua), ("pergaminho", (232, 214, 160), 7, None),
    ("livro_a", (150, 40, 40), 5, lombadas), ("livro_b", (44, 74, 150), 5, lombadas), ("livro_c", (52, 116, 66), 5, lombadas),
    ("livro_d", (182, 142, 52), 5, lombadas), ("livro_e", (108, 58, 134), 5, lombadas), ("coracao", (250, 244, 230), 3, None),
    ("la", (184, 70, 58), 7, trico), ("la_barra", (142, 48, 42), 5, canelado), ("la_clara", (240, 232, 214), 5, trico), ("la_azul", (74, 118, 168), 6, trico),
    ("papel_carta", (246, 243, 232), 3, None), ("verde_agua", (79, 176, 154), 6, None), ("flor_azul", (86, 126, 196), 8, None), ("fita", (184, 56, 58), 6, None),
    ("pano_xadrez", (244, 238, 226), 3, xadrez), ("miolo", (244, 212, 150), 6, None), ("sabonete", (250, 240, 214), 3, None),
    ("petala", (250, 196, 84), 8, None), ("petala_clara", (255, 226, 146), 6, None),
]:
    material(n, cor, v, d)


# ------------------------------------------------------------------ Peças
def T(n):
    """Nome curto = textures/block/modelos/<n>; com barra = textures/<n> (ex.: "block/itens/papel")."""
    return f"{NS}:{n}" if "/" in n else f"{NS}:block/modelos/{n}"


class M:
    def __init__(self, nome, display=GERADO, bloco=False, vidros=(), escala=None):
        """vidros: texturas translúcidas; escala: ampliação só na prévia."""
        self.nome, self.display, self.bloco, self.tex, self.el = nome, display, bloco, {}, []
        self.vidros, self.escala = set(vidros), escala
        MODELOS[nome] = self

    def cx(self, a, b, tex, rot=None, luz=0, faces=None, so=None):
        """Caixa de a até b. O UV segue a posição, para o desenho do material não esticar."""
        f = {}
        for lado in so or LADOS:
            t = (faces or {}).get(lado, tex)
            uv = None
            if isinstance(t, tuple):
                t, uv = t
            if uv is None:
                (x0, y0, z0), (x1, y1, z1) = a, b
                lu, lv = {"north": (x1 - x0, y1 - y0), "south": (x1 - x0, y1 - y0), "east": (z1 - z0, y1 - y0), "west": (z1 - z0, y1 - y0),
                          "up": (x1 - x0, z1 - z0), "down": (x1 - x0, z1 - z0)}[lado]
                u0 = (x0 if lado in ("north", "south", "up", "down") else z0) % 16
                v0 = ((16 - y1) if lado in ("north", "south", "east", "west") else z0) % 16
                u0, v0 = min(u0, 16 - min(16, lu)), min(v0, 16 - min(16, lv))
                uv = [round(u0, 2), round(v0, 2), round(min(16, u0 + lu), 2), round(min(16, v0 + lv), 2)]
            chave = t.split("/")[-1]
            self.tex[chave] = T(t)
            f[lado] = {"uv": uv, "texture": "#" + chave}
            if self.bloco and not rot:
                borda = {"north": a[2] == 0, "south": b[2] == 16, "west": a[0] == 0, "east": b[0] == 16, "down": a[1] == 0, "up": b[1] == 16}[lado]
                if borda:
                    f[lado]["cullface"] = lado
        e = {"from": list(a), "to": list(b), "faces": f}
        if rot:
            e["rotation"] = rot
        if luz:
            e["light_emission"] = luz
        self.el.append(e)

    def json(self):
        t = {k: {"sprite": v, "force_translucent": True} if k in self.vidros else v for k, v in self.tex.items()}
        t["particle"] = next(iter(self.tex.values()))
        o = {"textures": t, "elements": self.el}
        if self.bloco:
            return {"parent": "minecraft:block/block", **({"display": self.display} if self.display is not GERADO else {}), **o}
        return {"gui_light": "front", **o, "display": self.display}


# ------------------------------------------------------------------ Livros: capa do próprio ícone, folhas e lombada
def livro(item, icone):
    im = Image.open(os.path.join(A, "textures", "item", icone + ".png")).convert("RGBA")
    nome = "capa_" + item
    im.save(os.path.join(A, "textures", "block", "modelos", nome + ".png"))
    cheios = [(x, y) for x in range(16) for y in range(16) if im.getpixel((x, y))[3] > 200]
    claros = lambda p: sum(im.getpixel(p)[:3]) > 600
    x0, y0, y1 = min(x for x, _ in cheios), min(y for _, y in cheios), max(y for _, y in cheios) + 1
    x1 = max(x for x, y in cheios) + 1
    # tira a coluna das folhas pintada no ícone: no 3D ela existe de verdade
    while x1 - x0 > 9 and sum(1 for y in range(y0, y1) if (x1 - 1, y) in cheios and not claros((x1 - 1, y))) < (y1 - y0) * 0.6:
        x1 -= 1
    comum = Counter(im.getpixel(p) for p in cheios if not claros(p)).most_common(1)[0][0]
    px = next(p for p in cheios if im.getpixel(p) == comum)
    liso = (nome, [px[0] + 0.1, px[1] + 0.1, px[0] + 0.9, px[1] + 0.9])
    capa = (nome, [x0, y0, x1, y1])
    m = M(item)
    a, b, lo, hi = 3, 13, 16 - y1, 16 - y0
    m.cx((a, lo, 9.25), (b, hi, 10), nome, faces={"south": capa, **{k: liso for k in LADOS if k != "south"}})
    m.cx((a, lo, 6), (b, hi, 6.75), nome, faces={k: liso for k in LADOS})
    m.cx((a, lo, 6.75), (a + 0.75, hi, 9.25), nome, faces={k: liso for k in LADOS}, so=("west", "up", "down", "east"))
    m.cx((a - 0.25, hi - 4, 6.4), (a, hi - 3, 9.6), "ouro")
    m.cx((a - 0.25, lo + 3, 6.4), (a, lo + 4, 9.6), "ouro")
    m.cx((a + 0.75, lo + 0.5, 6.75), (b - 0.5, hi - 0.5, 9.25), "papel", so=("east", "up", "down"))
    return m


LIVROS = {n: "itens/" + n for n in ("a_genese", "nosso_lar", "o_ceu_e_o_inferno", "o_evangelho_segundo_o_espiritismo", "o_livro_dos_espiritos",
                                  "o_livro_dos_mediuns", "o_que_e_o_espiritismo", "revista_espirita", "caderno_psicografia")}
LIVROS.update(diario_jornada="narrativa/diario_jornada", livro_consolo="narrativa/livro_consolo", catalogo_biblioteca="biblioteca/catalogo", livro_missoes="jornadas/livro_missoes")
for item, icone in LIVROS.items():
    livro(item, icone)

# ------------------------------------------------------------------ Violão (na diagonal, como o ícone)
v = M("violao", FERRAMENTA)
R = {"origin": [8, 8, 8], "axis": "z", "angle": -45}


def vc(a, b, t, **k):
    v.cx(a, b, t, rot=R, **k)


frente = {"south": "tampo", "north": "tampo"}
for a, b in [((4.5, -2, 6.5), (11.5, 3.5, 9.5)), ((3.75, -1, 6.52), (12.25, 2.5, 9.48)), ((5.25, 3.5, 6.5), (10.75, 5, 9.5)),
             ((4.75, 5, 6.5), (11.25, 8, 9.5)), ((5.5, 8, 6.52), (10.5, 8.75, 9.48)), ((5.5, -2.75, 6.52), (10.5, -2, 9.48))]:
    vc(a, b, "faixa", faces=frente)
vc((6.75, 3.25, 9.5), (9.25, 5.75, 9.6), "escuro")
vc((6.25, 3.75, 9.49), (9.75, 5.25, 9.56), "faixa")
vc((6, -0.25, 9.5), (10, 0.5, 9.9), "braco")
vc((7.25, 6.5, 9.2), (8.75, 16.5, 10), "braco")
for i in range(6):
    vc((7.25, 9 + i * 1.3, 10), (8.75, 9.15 + i * 1.3, 10.06), "osso")
vc((6.75, 16.5, 8.8), (9.25, 20, 9.8), "faixa")
for i in range(3):
    vc((6.25, 17 + i, 9.1), (6.75, 17.5 + i, 9.6), "osso")
    vc((9.25, 17 + i, 9.1), (9.75, 17.5 + i, 9.6), "osso")
for x in (7.45, 7.8, 8.15, 8.5):
    vc((x, 0.25, 10.05), (x + 0.08, 17, 10.12), "corda", so=("south", "east", "west"))

# ------------------------------------------------------------------ Cesta básica
c = M("cesta_basica")
c.cx((3, 1, 4), (13, 2, 12), "palha")
c.cx((2.5, 2, 3.5), (13.5, 7, 4.5), "palha")
c.cx((2.5, 2, 11.5), (13.5, 7, 12.5), "palha")
c.cx((2.5, 2, 4.5), (3.5, 7, 11.5), "palha")
c.cx((12.5, 2, 4.5), (13.5, 7, 11.5), "palha")
for a, b in [((2, 7, 3), (14, 8, 4.5)), ((2, 7, 11.5), (14, 8, 13)), ((2, 7, 4.5), (3.5, 8, 11.5)), ((12.5, 7, 4.5), (14, 8, 11.5)),
             ((2.25, 8, 7.25), (3.25, 13, 8.75)), ((12.75, 8, 7.25), (13.75, 13, 8.75)), ((3.25, 13, 7.25), (12.75, 14, 8.75))]:
    c.cx(a, b, "aro")
c.cx((3.5, 2, 4.5), (12.5, 6.5, 11.5), "aro", so=("up",))
c.cx((4, 6.5, 8.5), (8.5, 9.5, 11), "pao")
c.cx((4.5, 9.5, 8.9), (8, 10, 10.6), "pao")
c.cx((9, 6.5, 5.5), (11.75, 9.25, 8.25), "maca")
c.cx((10.2, 9.25, 6.7), (10.6, 10, 7.1), "braco")
c.cx((5.25, 6.5, 5), (6.5, 10.5, 6.25), "cenoura", rot={"origin": [6, 7, 6], "axis": "z", "angle": 22.5})
c.cx((5.4, 10.5, 5.2), (6.4, 12, 6), "folha", rot={"origin": [6, 7, 6], "axis": "z", "angle": 22.5})
c.cx((9.25, 6.5, 9), (11.75, 8.75, 11), "folha")

# ------------------------------------------------------------------ Sopa fraterna
s = M("sopa_fraterna")
s.cx((5.5, 2, 5.5), (10.5, 3, 10.5), "tigela")
s.cx((4.5, 3, 4.5), (11.5, 4.5, 11.5), "tigela")
s.cx((3.5, 4.5, 4.5), (12.5, 6, 11.5), "tigela")
s.cx((4.5, 4.5, 3.5), (11.5, 6, 12.5), "tigela", so=("north", "south", "east", "west", "down"))
for a, b in [((3, 6, 4), (4, 8, 12)), ((12, 6, 4), (13, 8, 12)), ((4, 6, 3), (12, 8, 4)), ((4, 6, 12), (12, 8, 13))]:
    s.cx(a, b, "tigela")
s.cx((4, 6, 4), (12, 7.25, 12), "caldo", so=("up",))
s.cx((5, 7, 5), (6.5, 7.7, 6.5), "cenoura")
s.cx((9, 7, 8), (10.5, 7.8, 9.5), "cenoura")
s.cx((7, 7, 9.5), (8, 7.6, 10.5), "folha")
s.cx((8.5, 7, 5), (9.5, 7.6, 6), "folha")
s.cx((6, 7, 7.5), (7.25, 7.7, 8.75), "maca")
s.cx((10.5, 7, 7), (11.3, 13, 7.6), "aro", rot={"origin": [11, 7, 7], "axis": "z", "angle": -22.5})

# ------------------------------------------------------------------ Sinalizador de socorro
l = M("sinalizador_socorro", dict(GERADO))
l.cx((4, 1, 4), (12, 2.5, 12), "ferro")
l.cx((5, 2.5, 5), (11, 3, 11), "ferro_claro")
for x in (4.75, 10.25):
    for z in (4.75, 10.25):
        l.cx((x, 2.5, z), (x + 1, 10.5, z + 1), "ferro")
l.cx((5.4, 3, 5.4), (10.6, 10, 10.6), "luz", luz=15)
l.cx((6.6, 4.5, 5.3), (9.4, 8.5, 10.7), "chama", luz=15, so=("north", "south"))
l.cx((5.3, 4.5, 6.6), (10.7, 8.5, 9.4), "chama", luz=15, so=("east", "west"))
l.cx((4, 10.5, 4), (12, 11.5, 12), "ferro")
l.cx((5.5, 11.5, 5.5), (10.5, 12.5, 10.5), "ferro_claro")
l.cx((6.5, 12.5, 7.5), (7.25, 15, 8.5), "ferro")
l.cx((8.75, 12.5, 7.5), (9.5, 15, 8.5), "ferro")
l.cx((6.5, 15, 7.5), (9.5, 15.75, 8.5), "ferro")

# ------------------------------------------------------------------ Bússola espiritual
b = M("bussola_espiritual")
for a, d, dz in [((5, 1), (11, 15), 0), ((3, 2.5), (13, 13.5), .02), ((2, 4), (14, 12), .04), ((1, 5), (15, 11), .06)]:
    b.cx((a[0], a[1], 6.75 + dz), (d[0], d[1], 9 - dz), "ouro")
for a, d, dz in [((5.5, 2.5), (10.5, 13.5), 0), ((4, 3.5), (12, 12.5), .02), ((2.75, 5.25), (13.25, 10.75), .04)]:
    b.cx((a[0], a[1], 9), (d[0], d[1], 9.2 + dz), "noite", luz=4)
for a, d in [((7.75, 11.75), (8.25, 13)), ((7.75, 3), (8.25, 4.25)), ((3.25, 7.75), (4.5, 8.25)), ((11.5, 7.75), (12.75, 8.25))]:
    b.cx((a[0], a[1], 9.2), (d[0], d[1], 9.4), "ouro")
G = {"origin": [8, 8, 9], "axis": "z", "angle": -45}
b.cx((7.4, 8, 9.3), (8.6, 12.4, 9.7), "agulha", rot=G, luz=12)
b.cx((7.4, 3.6, 9.3), (8.6, 8, 9.7), "ferro_claro", rot=G)
b.cx((7.25, 7.25, 9.3), (8.75, 8.75, 10), "ouro")
b.cx((7, 15, 7.25), (9, 16, 8.5), "ouro")

# ------------------------------------------------------------------ Ferramenta do Desenvolvedor (prancheta luminosa)
material("dev_corpo", (232, 238, 242), 3)
material("dev_tela", (28, 74, 92), 2, lambda x, y, c: (120, 240, 236) if (y in (3, 6, 9) and 3 <= x <= (12 if y != 6 else 9)) or (y == 12 and x in (3, 6, 9, 12)) else c)
q = M("ferramenta_dev", FERRAMENTA)
q.cx((3, 0.5, 7), (13, 15.5, 8.5), "dev_corpo")
q.cx((2.5, 1.5, 6.9), (13.5, 14.5, 8.3), "dev_corpo")
q.cx((3.8, 3.4, 8.5), (12.2, 13.6, 8.65), "dev_tela", luz=12, faces={"south": ("dev_tela", [0, 0, 16, 16])})
for a, d in [((3.4, 13.6, 8.5), (12.6, 14.1, 8.9)), ((3.4, 2.9, 8.5), (12.6, 3.4, 8.9)), ((3.4, 3.4, 8.5), (3.8, 13.6, 8.9)), ((12.2, 3.4, 8.5), (12.6, 13.6, 8.9))]:
    q.cx(a, d, "ouro")
q.cx((7, 1.2, 8.5), (9, 2.4, 9), "agulha", luz=10)
q.cx((6, 15.5, 7.2), (10, 16.3, 8.3), "ouro")

# ------------------------------------------------------------------ Água fluidificada
g = M("agua_fluidificada")
g.cx((5, 2, 5), (11, 9, 11), "agua", luz=3)
g.cx((4.75, 1.5, 4.75), (11.25, 2.25, 11.25), "vidro")
g.cx((4.75, 9, 4.75), (11.25, 9.75, 11.25), "vidro")
for x in (4.75, 10.75):
    for z in (4.75, 10.75):
        g.cx((x, 2.25, z), (x + .5, 9, z + .5), "vidro")
g.cx((6, 9.75, 6), (10, 11, 10), "vidro")
g.cx((6.75, 11, 6.75), (9.25, 13, 9.25), "vidro")
g.cx((6.5, 13, 6.5), (9.5, 14.5, 9.5), "rolha")
g.cx((6.5, 4, 11), (9.5, 7, 11.15), "papel")

# ------------------------------------------------------------------ Manta, fichário e mapa
t = M("manta_repouso")
for i, (y, d) in enumerate([(3, 0), (5.25, .3), (7.5, .1), (9.75, .4)]):
    t.cx((2 + d, y, 4 + d), (14 - d, y + 2.1, 12 - d), "manta")
t.cx((7, 2.9, 3.8), (9, 12, 12.2), "manta_faixa")
f = M("fichario_perguntas")
f.cx((2.5, 1, 4), (13.5, 2, 12), "madeira")
f.cx((2.5, 2, 4), (3.5, 9, 12), "madeira")
f.cx((12.5, 2, 4), (13.5, 9, 12), "madeira")
f.cx((3.5, 2, 4), (12.5, 9, 5), "madeira")
f.cx((3.5, 2, 11), (12.5, 8, 12), "madeira")
f.cx((6, 4, 12), (10, 6.5, 12.25), "ouro")
f.cx((6.5, 4.5, 12.25), (9.5, 6, 12.35), "papel")
for i in range(5):
    f.cx((4, 2, 5.4 + i * 1.1), (12, 10 + (i % 2) * .5, 5.9 + i * 1.1), "papel")
    f.cx((4.5 + i * 1.4, 10, 5.4 + i * 1.1), (6 + i * 1.4, 11.5, 5.9 + i * 1.1), ("folha", "livro_b", "maca", "ouro", "livro_e")[i])
p = M("mapa_caminhos")
im = Image.open(os.path.join(A, "textures", "item", "narrativa", "mapa_caminhos.png")).convert("RGBA")
im.save(os.path.join(A, "textures", "block", "modelos", "mapa_desenho.png"))
p.cx((3, 2, 7.8), (13, 14, 8.2), "pergaminho", faces={"south": ("mapa_desenho", [3, 2, 13, 14])})
for x in (1.5, 12.5):
    p.cx((x, 1.5, 7), (x + 2, 14.5, 9), "pergaminho")
    p.cx((x + .5, .5, 7.5), (x + 1.5, 1.5, 8.5), "faixa")
    p.cx((x + .5, 14.5, 7.5), (x + 1.5, 15.5, 8.5), "faixa")

# ------------------------------------------------------------------ Agasalho dobrado, cartão e marcador
la, claro = "la", "la_clara"
t = M("agasalho")
t.cx((2.5, 2, 3), (13.5, 3.4, 13), la)                        # costas e frente, dobradas uma sobre a outra
t.cx((2.5, 3.4, 12.4), (13.5, 4.2, 13.2), "la_barra")         # dobra de baixo
t.cx((2.2, 4.2, 3), (13.8, 5.6, 13.2), la)
t.cx((2.1, 4.15, 8.2), (13.9, 5.7, 9.6), claro)               # faixa clara
t.cx((2.1, 4.15, 10.2), (13.9, 5.7, 10.6), claro)
for x in (2.4, 10.6):                    # mangas dobradas sobre o peito
    t.cx((x, 5.6, 3.4), (x + 3, 6.7, 11), la)
    t.cx((x - .05, 5.62, 8.2), (x + 3.05, 6.78, 9.6), claro)
    t.cx((x + .1, 5.6, 11), (x + 2.9, 6.9, 12.6), "la_barra")
t.cx((5.6, 5.6, 2.4), (10.4, 7.6, 3.4), "la_barra")           # gola em pé, com a abertura escura
t.cx((5, 5.6, 3), (6, 7.2, 5.4), "la_barra")
t.cx((10, 5.6, 3), (11, 7.2, 5.4), "la_barra")
t.cx((5.6, 5.6, 5.2), (10.4, 6.5, 6.2), "la_barra")
t.cx((6, 5.6, 3.4), (10, 5.75, 5.2), "escuro")
t.cx((7.3, 5.75, 3.5), (8.7, 6.3, 3.8), "coracao")            # etiqueta
c = M("cartao_acolhimento")
Image.open(os.path.join(A, "textures", "item", "narrativa", "cartao_acolhimento.png")).convert("RGBA").save(
    os.path.join(A, "textures", "block", "modelos", "cartao_desenho.png"))
AB = {"origin": [2, 8, 8], "axis": "y", "angle": -22.5}      # aberto como um cartão dobrado
c.cx((2, 3.5, 6.4), (14, 12.5, 6.8), "papel_carta", rot={"origin": [2, 8, 6.6], "axis": "y", "angle": 22.5})
c.cx((2, 3.5, 8), (14, 12.5, 8.4), "papel_carta", faces={"south": ("cartao_desenho", [1.5, 3.5, 14.5, 12.5])}, rot=AB)
c.cx((3.4, 7.2, 8.4), (4.4, 10.2, 8.8), "verde_agua", rot=AB)     # coração em relevo
c.cx((4.4, 6.2, 8.4), (5.4, 9.6, 8.8), "verde_agua", rot=AB)
c.cx((5.4, 7.2, 8.4), (6.4, 10.2, 8.8), "verde_agua", rot=AB)
c.cx((1.7, 3.2, 6.3), (2.2, 12.8, 8.5), "verde_agua")             # lombada de fita
m = M("marcador_pagina")
IN = {"origin": [8, 8, 8], "axis": "z", "angle": -22.5}
m.cx((5.5, 2.5, 7.75), (10.5, 14, 8.25), "pergaminho", rot=IN)
for a, d in [((5, 2, 7.65), (5.5, 14.5, 8.35)), ((10.5, 2, 7.65), (11, 14.5, 8.35)), ((5.5, 14, 7.65), (10.5, 14.5, 8.35)), ((5.5, 2, 7.65), (10.5, 2.5, 8.35))]:
    m.cx(a, d, "ouro", rot=IN)
for z0, z1 in ((8.25, 8.45), (7.55, 7.75)):
    m.cx((7.6, 4, z0), (8.4, 8.5, z1), "folha", rot=IN)          # ramo com uma flor azul
    m.cx((6.4, 5.5, z0), (7.6, 6.5, z1), "folha", rot=IN)
    m.cx((8.4, 6.8, z0), (9.6, 7.8, z1), "folha", rot=IN)
    m.cx((7.25, 8.75, z0), (8.75, 12.25, z1), "flor_azul", rot=IN)
    m.cx((6.25, 9.75, z0), (9.75, 11.25, z1), "flor_azul", rot=IN)
    m.cx((7.25, 9.75, z0 - .1), (8.75, 11.25, z1 + .1), "ouro", rot=IN)
m.cx((7.75, 14.5, 7.75), (8.25, 16.5, 8.25), "fita", rot=IN)      # cordão e borla
m.cx((7.25, 16.5, 7.25), (8.75, 17.5, 8.75), "ouro", rot=IN)
for x in (7.1, 7.8, 8.5):
    m.cx((x, 17.5, 7.6), (x + .5, 20, 8.4), "fita", rot=IN)

# ------------------------------------------------------------------ Pão caseiro, kit de higiene e flor da gratidão
p = M("pao_caseiro")
p.cx((1.5, 2, 3.5), (14.5, 2.75, 12.5), "pano_xadrez")
p.cx((2, 2.75, 5), (14, 6, 11), "pao")
p.cx((3, 2.75, 4.25), (13, 6, 11.75), "pao")
p.cx((2.75, 6, 5), (13.25, 7.75, 11), "pao")
p.cx((4, 7.75, 5.75), (12, 8.75, 10.25), "pao")
for x in (4.25, 7.25, 10.25):
    p.cx((x, 7.4, 4.9), (x + 1.5, 8.95, 11.1), "miolo")
k = M("kit_higiene")
k.cx((2, 1.5, 5), (14, 8.5, 11), "la_azul")                      # nécessaire
k.cx((2.75, 8.5, 5.5), (13.25, 9, 10.5), "escuro")
k.cx((1.9, 7.5, 4.9), (14.1, 8.3, 11.1), "la_clara")
k.cx((6.75, 3, 11), (9.25, 6.75, 11.35), "coracao")              # cruz do cuidado, em verde
k.cx((7.6, 3.4, 11.35), (8.4, 6.35, 11.5), "verde_agua")
k.cx((7, 4.5, 11.35), (9, 5.3, 11.5), "verde_agua")
k.cx((3, 8.75, 6), (6.5, 12.5, 10), "sabonete")                  # sabonete, toalha enrolada, creme e escova
k.cx((2.9, 9, 5.9), (6.6, 11, 10.1), "verde_agua")
k.cx((7, 8.75, 6.25), (9.75, 13.75, 9.75), "la_clara")
k.cx((6.9, 11.75, 6.15), (9.85, 12.5, 9.85), "la")
k.cx((10.4, 8.75, 6.25), (11.4, 14.5, 7.25), "flor_azul")
k.cx((10.4, 14.5, 6.25), (11.4, 16.5, 7.25), "flor_azul")
k.cx((10.5, 14.7, 7.25), (11.3, 16.4, 8), "coracao")
k.cx((11.25, 8.75, 8.25), (13, 12.5, 9.75), "coracao")
k.cx((11.6, 12.5, 8.6), (12.6, 13.5, 9.5), "fita")
f = M("flor_gratidao")
CA = {"origin": [8, 8, 8], "axis": "z", "angle": -22.5}
f.cx((7.6, 0, 7.6), (8.4, 9, 8.4), "folha", rot=CA)
f.cx((5.2, 3, 7.5), (7.6, 4.4, 8.5), "folha", rot=CA)
f.cx((8.4, 4.8, 7.5), (10.8, 6.2, 8.5), "folha", rot=CA)
f.cx((7, 1.8, 7), (9, 2.8, 9), "fita", rot=CA)                    # laço
f.cx((5.4, 1.4, 7.6), (7, 3.2, 8.4), "fita", rot=CA)
f.cx((9, 1.4, 7.6), (10.6, 3.2, 8.4), "fita", rot=CA)
for a, d in [((6.6, 13.2), (9.4, 16.2)), ((6.6, 7.6), (9.4, 10.6)), ((3.8, 10.5), (6.8, 13.3)), ((9.2, 10.5), (12.2, 13.3))]:
    f.cx((a[0], a[1], 7.5), (d[0], d[1], 8.5), "petala", rot=CA)
for x in (4.9, 9.1):
    for y in (8.6, 12.4):
        f.cx((x, y, 7.3), (x + 2, y + 2.4, 8.3), "petala_clara", rot=CA)
f.cx((6.4, 10.3, 7), (9.6, 13.5, 9), "ouro", rot=CA)
f.cx((7.1, 11, 6.8), (8.9, 12.8, 9.2), "luz", rot=CA)

# ------------------------------------------------------------------ Blocos: estante com livros de verdade
e = M("bloco_estante", bloco=True)
e.cx((0, 0, 0), (16, 1, 16), "madeira_escura")
e.cx((0, 15, 0), (16, 16, 16), "madeira_escura")
e.cx((3, 1, 3), (13, 15, 13), "madeira", so=("north", "south", "east", "west"))
for x in (0, 14.5):
    for z in (0, 14.5):
        e.cx((x, 1, z), (x + 1.5, 15, z + 1.5), "madeira_escura", so=("north", "south", "east", "west"))
for a, d in [((1.5, 7.5, .5), (14.5, 8.5, 3)), ((1.5, 7.5, 13), (14.5, 8.5, 15.5)), ((.5, 7.5, 1.5), (3, 8.5, 14.5)), ((13, 7.5, 1.5), (15.5, 8.5, 14.5))]:
    e.cx(a, d, "madeira_escura")
sorteio = random.Random(1857)
for lado in range(4):
    for base in (1, 8.5):
        x = 3
        while x < 12.6:
            w = min(sorteio.choice((1, 1.25, 1.5, 2)), 13 - x)
            h = sorteio.choice((4.25, 4.75, 5.25, 5.75))
            r = sorteio.choice((.75, 1, 1.25))
            cor = "livro_" + sorteio.choice("abcde")
            if sorteio.random() > .1:
                caixa = {0: ((x, r), (x + w, 3)), 1: ((x, 13), (x + w, 16 - r)), 2: ((r, x), (3, x + w)), 3: ((13, x), (16 - r, x + w))}[lado]
                (xa, za), (xb, zb) = caixa
                dentro = ("south", "north", "east", "west")[lado]
                e.cx((round(xa, 2), base, round(za, 2)), (round(xb, 2), base + h, round(zb, 2)), cor, so=[k for k in LADOS if k not in (dentro, "down")],
                     faces={"up": "papel"})
            x += w

ESTANTE = "biblioteca_estante_espirita"


# Elementos do MCreator: ele reescreve items/<id>.json ao regenerar. O modelo 3D deve ser escolhido dentro do programa.
DO_MCREATOR = {"agua_fluidificada"}


def gravar():
    for nome, m in MODELOS.items():
        if m.bloco or nome in DO_MCREATOR:
            continue
        salvar(f"{A}/models/item/modelo3d_{nome}.json", m.json())
        arq = f"{A}/items/{nome}.json"
        novo = {"model": {"type": "minecraft:model", "model": f"{NS}:item/itens_{nome}"}}  # item novo: ícone de moveis_3d.py
        atual = (json.load(open(arq, encoding="utf-8")) if os.path.exists(arq) else novo)["model"]
        icone = atual["cases"][0]["model"] if atual["type"] == "minecraft:select" else atual
        salvar(arq, {"model": {"type": "minecraft:select", "property": "minecraft:display_context",
                               "cases": [{"when": ["gui", "on_shelf"], "model": icone}],
                               "fallback": {"type": "minecraft:model", "model": f"{NS}:item/modelo3d_{nome}"}}})
    salvar(f"{A}/models/block/{ESTANTE}.json", MODELOS["bloco_estante"].json())


# ------------------------------------------------------------------ Prévia (desenho simples, sem abrir o jogo)
def previa(saida, modelos=None, W=6, S=210):
    modelos = modelos or MODELOS
    import numpy as np
    from math import cos, sin, radians
    from PIL import ImageDraw
    folha = Image.new("RGB", (W * S, (len(modelos) + W - 1) // W * (S + 14)), (96, 104, 112))
    d = ImageDraw.Draw(folha)
    ay, ax = radians(-32), radians(24)
    sombra = {"up": 1, "down": .5, "north": .8, "south": .85, "east": .65, "west": .65}
    for i, (nome, m) in enumerate(modelos.items()):
        gira = radians(180) if m.bloco else 0  # a frente dos blocos é o norte
        cor = np.zeros((S, S, 3)); cor[:] = (96, 104, 112)
        zb = np.full((S, S), -1e9)
        esc = S / (30 if nome == "violao" else 23) * (m.escala or 1)
        solidos = [(el, k) for el in m.el for k in el["faces"]]
        eh_vidro = lambda q: q[0]["faces"][q[1]]["texture"][1:] in m.vidros
        for el, lado in sorted(solidos, key=eh_vidro):
            (x0, y0, z0), (x1, y1, z1) = el["from"], el["to"]
            fc = el["faces"][lado]
            if True:
                o, du, dv = {"south": ((x0, y1, z1), (x1 - x0, 0, 0), (0, y0 - y1, 0)), "north": ((x1, y1, z0), (x0 - x1, 0, 0), (0, y0 - y1, 0)),
                             "east": ((x1, y1, z1), (0, 0, z0 - z1), (0, y0 - y1, 0)), "west": ((x0, y1, z0), (0, 0, z1 - z0), (0, y0 - y1, 0)),
                             "up": ((x0, y1, z0), (x1 - x0, 0, 0), (0, 0, z1 - z0)), "down": ((x0, y0, z1), (x1 - x0, 0, 0), (0, 0, z0 - z1))}[lado]
                img = np.asarray(Image.open(f"{A}/textures/" + m.tex[fc["texture"][1:]].split(":")[1] + ".png").convert("RGBA")).astype(float)
                nu, nv = (max(2, int(sum(map(abs, q)) * esc * 1.6)) for q in (du, dv))
                u, vv = np.meshgrid((np.arange(nu) + .5) / nu, (np.arange(nv) + .5) / nv)
                p3 = np.stack([o[k] + du[k] * u + dv[k] * vv for k in range(3)], -1)
                r = el.get("rotation")
                if r:
                    g, q = radians(r["angle"]), np.array(r["origin"], float)
                    p3 = p3 - q
                    e0, e1 = {"x": (1, 2), "y": (2, 0), "z": (0, 1)}[r["axis"]]
                    X, Y = p3[..., e0].copy(), p3[..., e1].copy()
                    p3[..., e0], p3[..., e1] = X * cos(g) - Y * sin(g), X * sin(g) + Y * cos(g)
                    p3 = p3 + q
                p3 = p3 - 8
                X, Y, Z = p3[..., 0], p3[..., 1], p3[..., 2]
                X, Z = X * cos(ay + gira) + Z * sin(ay + gira), -X * sin(ay + gira) + Z * cos(ay + gira)
                Y, Z = Y * cos(ax) - Z * sin(ax), Y * sin(ax) + Z * cos(ax)
                sx, sy = (X * esc + S / 2).astype(int), (S / 2 - Y * esc).astype(int)
                uv = fc["uv"]
                tx = np.clip(((uv[0] + (uv[2] - uv[0]) * u) / 16 * img.shape[1]).astype(int), 0, img.shape[1] - 1)
                ty = np.clip(((uv[1] + (uv[3] - uv[1]) * vv) / 16 * img.shape[0]).astype(int), 0, img.shape[0] - 1)
                c = img[ty, tx]
                if fc.get("rotation") == 180:
                    c = img[np.clip(((uv[3] - (uv[3] - uv[1]) * vv) / 16 * img.shape[0]).astype(int), 0, img.shape[0] - 1),
                            np.clip(((uv[2] - (uv[2] - uv[0]) * u) / 16 * img.shape[1]).astype(int), 0, img.shape[1] - 1)]
                ok = (sx >= 0) & (sx < S) & (sy >= 0) & (sy < S) & (c[..., 3] > 25)
                alfa = c[ok][:, 3:] / 255
                sx, sy, z, c = sx[ok], sy[ok], Z[ok], c[ok][:, :3] * (1 if el.get("light_emission", 0) > 10 else sombra[lado])
                ordem = np.argsort(z)
                sx, sy, z, c, alfa = sx[ordem], sy[ordem], z[ordem], c[ordem], alfa[ordem]
                vis = z > zb[sy, sx]
                if eh_vidro((el, lado)):  # vidro/água: mistura com o que está atrás
                    cor[sy[vis], sx[vis]] = c[vis] * alfa[vis] + cor[sy[vis], sx[vis]] * (1 - alfa[vis])
                else:
                    zb[sy[vis], sx[vis]], cor[sy[vis], sx[vis]] = z[vis], c[vis]
        X, Y = i % W * S, i // W * (S + 14)
        folha.paste(Image.fromarray(cor.clip(0, 255).astype("uint8")), (X, Y))
        d.text((X + 6, Y + S), nome, fill="white")
    folha.save(saida)


if __name__ == "__main__":
    for m in MODELOS.values():
        for el in m.el:
            assert all(-16 <= q <= 32 for q in el["from"] + el["to"]) and all(p <= q for p, q in zip(el["from"], el["to"])), (m.nome, el)
    gravar()
    if len(sys.argv) > 1:
        previa(sys.argv[1])
    print(len(MODELOS), "modelos;", {n: len(m.el) for n, m in MODELOS.items()})
