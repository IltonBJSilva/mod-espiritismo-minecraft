"""Prévia isométrica dos prédios da metrópole, a partir dos blocos gravados pelos testes predio_* (PREVIA=<pasta>).

Uso: python previa.py <pasta dos .txt> <saida.png> [--corte y] [--colunas n] [--escala px] modelo[.estilo[.semente]] ...
--corte y mostra só até essa altura (para ver os interiores). A frente do lote (z = 0) fica à esquerda, embaixo.
"""
import argparse, glob, os, re, zipfile
from io import BytesIO
from PIL import Image, ImageDraw

RAIZ = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..")
JAR = zipfile.ZipFile(glob.glob(os.path.join(RAIZ, "build", "moddev", "artifacts", "*-merged.jar"))[0])
NOMES = set(JAR.namelist())
MOD = os.path.join(RAIZ, "src", "main", "resources", "assets", "mod_espiritismo_minecraft", "textures", "block")
TINTA = {"oak_leaves": (95, 150, 55), "jungle_leaves": (80, 160, 45), "grass_block": (120, 175, 80), "lily_pad": (60, 130, 50), "short_grass": (120, 175, 80), "fern": (110, 165, 75)}
FIXAS = {"water": (62, 105, 200, 170), "water_cauldron": (75, 80, 90, 255), "lantern": (255, 200, 110, 255), "ochre_froglight": (252, 238, 190, 255)}
_cor = {}


def media(nome):
    dados = None
    q = "assets/minecraft/textures/block/%s.png" % nome
    if q in NOMES:
        dados = JAR.read(q)
    elif os.path.exists(os.path.join(MOD, nome + ".png")):
        dados = open(os.path.join(MOD, nome + ".png"), "rb").read()
    if dados is None:
        return None
    px = list(Image.open(BytesIO(dados)).convert("RGBA").getdata())
    op = [p for p in px if p[3] > 20]
    return tuple(sum(p[i] for p in op) // len(op) for i in range(3)) if op else None


def cor(nome, face, mapa):
    k = (nome, face)
    if k in _cor:
        return _cor[k]
    if nome in FIXAS:
        c = FIXAS[nome]
    else:
        base = re.sub(r"^(waxed_)", "", nome)
        base = re.sub(r"_(stairs|slab|wall|fence_gate|fence|carpet|pane|bed|wall_sign|sign|trapdoor|pressure_plate|button)$", "", base)
        c = None
        for t in (base + ("_top" if face == "cima" else "_side"), base, base + "_side", base + "_planks", base + "s", base + "_block_side", base + "_wool", base + "_log",
                  base + "_front", base + "_bottom", base + "_block_bottom", nome + "_top", nome.replace("_wood", "_log"), base.replace("smooth_", "") + "_top"):
            m = media(t)
            if m:
                c = m
                break
        if nome in ("smooth_quartz", "smooth_quartz_stairs", "smooth_quartz_slab"):
            c = (236, 230, 223)
        if c is None:
            c = (mapa >> 16 & 255, mapa >> 8 & 255, mapa & 255)
        if base in TINTA and (face == "cima" or base != "grass_block"):
            c = TINTA[base]
        c = tuple(c) + ((110,) if "glass" in nome else (255,))
    _cor[k] = c
    return c


def forma(nome, estado):
    """Caixas (x0,y0,z0,x1,y1,z1) no bloco."""
    if nome.endswith("_slab"):
        return [(0, .5, 0, 1, 1, 1)] if "type=top" in estado else [(0, 0, 0, 1, 1, 1)] if "type=double" in estado else [(0, 0, 0, 1, .5, 1)]
    if nome.endswith("_stairs"):
        # O mundo tem o eixo z invertido em relação ao lote: north aponta para o fundo (z maior).
        f = re.search(r"facing=(\w+)", estado).group(1)
        a, b = ((.5, 1), (0, .5)) if "half=top" in estado else ((0, .5), (.5, 1))
        r = {"north": (0, .5, 1, 1), "south": (0, 0, 1, .5), "east": (.5, 0, 1, 1), "west": (0, 0, .5, 1)}[f]
        return [(0, a[0], 0, 1, a[1], 1), (r[0], b[0], r[1], r[2], b[1], r[3])]
    if nome.endswith("carpet") or nome in ("lily_pad",) or "pressure_plate" in nome:
        return [(0, 0, 0, 1, .07, 1)]
    if nome.endswith("_bed"):
        return [(0, .1, 0, 1, .55, 1)]
    if nome.endswith("_pane") or nome == "iron_bars" or nome.endswith("_fence") or nome.endswith("_wall"):
        g = .06 if nome.endswith("_pane") or nome == "iron_bars" else .12
        r = [(.5 - g, 0, .5 - g, .5 + g, 1, .5 + g)]
        for lado, cx in (("north", (.5 - g, 0, .5, .5 + g, 1, 1)), ("south", (.5 - g, 0, 0, .5 + g, 1, .5)), ("west", (0, 0, .5 - g, .5, 1, .5 + g)), ("east", (.5, 0, .5 - g, 1, 1, .5 + g))):
            if re.search(lado + r"=(true|low|tall)", estado):
                r.append(cx)
        return sorted(r, key=lambda c: (-c[2], -c[0]))
    if nome.endswith("_door"):
        f = re.search(r"facing=(\w+)", estado).group(1)
        return [{"north": (0, 0, 0, 1, 1, .2), "south": (0, 0, .8, 1, 1, 1), "east": (0, 0, 0, .2, 1, 1), "west": (.8, 0, 0, 1, 1, 1)}[f]]
    if "wall_sign" in nome:
        f = re.search(r"facing=(\w+)", estado).group(1)
        return [{"south": (0, .25, .85, 1, .8, 1), "north": (0, .25, 0, 1, .8, .15), "west": (.85, .25, 0, 1, .8, 1), "east": (0, .25, 0, .15, .8, 1)}[f]]
    if nome.endswith("lantern") and nome != "sea_lantern":
        return [(.3, .0, .3, .7, .6, .7)]
    if nome in ("short_grass", "fern", "poppy", "dandelion") or "tulip" in nome or nome.startswith("potted") or nome in ("flower_pot", "lightning_rod", "azure_bluet", "oxeye_daisy", "cornflower", "allium"):
        return [(.3, 0, .3, .7, .7, .7)]
    if nome.startswith("cadeira") or nome.startswith("banco"):
        return [(.1, 0, .1, .9, .5, .9)]
    return [(0, 0, 0, 1, 1, 1)]


def desenhar(caminho, corte, s):
    linhas = open(caminho, encoding="utf-8").read().split("\n")
    w, d, h = map(int, linhas[0].split())
    blocos = {}
    for l in linhas[1:]:
        if l:
            x, y, z, est, mapa = l.split(" ")
            nome = est.split("[")[0].split(":")[1]
            if int(y) <= corte:
                blocos[int(x), int(y), int(z)] = (nome, est, int(mapa))
    alto = max(y for _, y, _ in blocos) + 1
    # Observador à frente e à direita: vê a face z = 0 (à esquerda na imagem), a face x = w (à direita) e o topo.
    dx, dy = s, s * .5
    W, H = int((w + d) * dx) + 8, int((w + d) * dy + alto * s * 1.1) + 8
    img = Image.new("RGBA", (W, H), (205, 222, 236, 255))
    pt = lambda x, y, z: (4 + (x + z) * dx, H - 4 - (w - x + z) * dy - y * s * 1.1)
    dr = ImageDraw.Draw(img, "RGBA")
    cheio = lambda q: q in blocos and forma(blocos[q][0], blocos[q][1]) == [(0, 0, 0, 1, 1, 1)] and "glass" not in blocos[q][0] and blocos[q][0] != "water"
    tom = lambda c, k: tuple(min(255, int(v * k)) for v in c[:3]) + (c[3],)
    for (x, y, z) in sorted(blocos, key=lambda q: (-q[2], q[0], q[1])):
        if cheio((x + 1, y, z)) and cheio((x, y, z - 1)) and cheio((x, y + 1, z)):
            continue
        nome, est, mapa = blocos[x, y, z]
        borda = lambda q: q in blocos and blocos[q][0] == nome and "glass" in nome
        for (a, b, c, e, f, g) in forma(nome, est):
            lado = cor(nome, "lado", mapa)
            if not (c == 0 and (cheio((x, y, z - 1)) or borda((x, y, z - 1)))):
                dr.polygon([pt(x + a, y + b, z + c), pt(x + e, y + b, z + c), pt(x + e, y + f, z + c), pt(x + a, y + f, z + c)], fill=tom(lado, .92))
            if not (e == 1 and (cheio((x + 1, y, z)) or borda((x + 1, y, z)))):
                dr.polygon([pt(x + e, y + b, z + c), pt(x + e, y + b, z + g), pt(x + e, y + f, z + g), pt(x + e, y + f, z + c)], fill=tom(lado, .68))
            if not (f == 1 and (cheio((x, y + 1, z)) or borda((x, y + 1, z)))):
                dr.polygon([pt(x + a, y + f, z + c), pt(x + e, y + f, z + c), pt(x + e, y + f, z + g), pt(x + a, y + f, z + g)], fill=tom(cor(nome, "cima", mapa), 1.06))
    dr.text((6, 4), os.path.basename(caminho)[:-4], fill=(20, 20, 20, 255))
    return img.convert("RGB")


if __name__ == "__main__":
    a = argparse.ArgumentParser()
    a.add_argument("pasta"); a.add_argument("saida"); a.add_argument("quais", nargs="+")
    a.add_argument("--corte", type=int, default=999); a.add_argument("--colunas", type=int, default=5); a.add_argument("--escala", type=int, default=8)
    a = a.parse_args()
    arqs = []
    for q in a.quais:
        achados = sorted(glob.glob(os.path.join(a.pasta, q + ".txt")) or glob.glob(os.path.join(a.pasta, q + ".*.txt")))
        arqs += achados
    ims = [desenhar(f, a.corte, a.escala) for f in arqs]
    linhas = [ims[i:i + a.colunas] for i in range(0, len(ims), a.colunas)]
    folha = Image.new("RGB", (max(sum(i.width + 6 for i in l) for l in linhas), sum(max(i.height for i in l) + 6 for l in linhas)), (255, 255, 255))
    y = 0
    for l in linhas:
        m, x = max(i.height for i in l), 0
        for i in l:
            folha.paste(i, (x, y + m - i.height)); x += i.width + 6
        y += m + 6
    folha.save(a.saida)
    print(a.saida, folha.size, len(arqs))
