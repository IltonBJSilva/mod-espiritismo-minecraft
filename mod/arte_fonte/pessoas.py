"""Skins em camadas (64x64 com 2ª camada em relevo) de TODAS as pessoas do mod.

Uso (na pasta do workspace):  python arte_fonte/pessoas.py [previa.png]
1. Camadas em cinza para o compositor em tempo de jogo (textures/pessoas/*.png), tingidas por cor.
2. Skins prontas dos personagens fixos (npc/, populacao/, entities/) e dos moradores da Terra (cidadaos/).
Substitui npc_texturas.py e populacao_texturas.py no desenho das skins (os ovos continuam lá).
"""
import importlib.util
import os
import random
import sys

from PIL import Image

AQUI = os.path.dirname(os.path.abspath(__file__))
TEX = os.path.join(AQUI, "..", "src", "main", "resources", "assets", "mod_espiritismo_minecraft", "textures")

# caixa: (u, v, largura, altura, profundidade)
CX = {"cabeca": (0, 0, 8, 8, 8), "chapeu": (32, 0, 8, 8, 8), "corpo": (16, 16, 8, 12, 4), "casaco": (16, 32, 8, 12, 4),
      "bd": (40, 16, 4, 12, 4), "bd2": (40, 32, 4, 12, 4), "be": (32, 48, 4, 12, 4), "be2": (48, 48, 4, 12, 4),
      "pd": (0, 16, 4, 12, 4), "pd2": (0, 32, 4, 12, 4), "pe": (16, 48, 4, 12, 4), "pe2": (0, 48, 4, 12, 4)}
FACES = ("topo", "base", "dir", "frente", "esq", "costas")


def nova():
    return Image.new("RGBA", (64, 64), (0, 0, 0, 0))


def onde(caixa, face):
    u, v, w, h, d = CX[caixa]
    return {"topo": (u + d, v, w, d), "base": (u + d + w, v, w, d), "dir": (u, v + d, d, h), "frente": (u + d, v + d, w, h),
            "esq": (u + d + w, v + d, d, h), "costas": (u + 2 * d + w, v + d, w, h)}[face]


def pinta(im, caixa, fn, faces=FACES):
    """fn(face, x, y, w, h) -> cinza, (r,g,b), (r,g,b,a) ou None. x vai da esquerda para a direita de quem olha a face."""
    for f in faces:
        x0, y0, w, h = onde(caixa, f)
        for y in range(h):
            for x in range(w):
                c = fn(f, x, y, w, h)
                if c is None:
                    continue
                if isinstance(c, (int, float)):
                    c = (int(c),) * 3
                if len(c) == 3:
                    c = tuple(c) + (255,)
                im.putpixel((x0 + x, y0 + y), tuple(max(0, min(255, int(k))) for k in c))


def ruido(*k, n=3):
    return random.Random(str(k)).randint(-n, n)


def luz(f, x, y, w, h, base=214, queda=22):
    """Volume: luz de cima, lados mais escuros, bordas suaves e leve granulado."""
    v = base - queda * (y / max(1, h - 1)) ** 1.4
    v += {"topo": 14, "base": -46, "dir": -20, "esq": -20, "costas": -12, "frente": 0}[f]
    if f in ("frente", "costas"):
        v -= 12 if x in (0, w - 1) else 0
        v += 7 if w > 4 and x in (2, 3) and y < h * .6 else 0
    return v + ruido(f, x, y)


def pano(f, x, y, w, h, base=208, semente=0):
    """Tecido com dobras discretas."""
    v = luz(f, x, y, w, h, base)
    if f in ("frente", "costas", "dir", "esq"):
        dobra = random.Random(str((semente, f, x // 2))).randint(0, 3)
        if dobra == 0 and y > h * .35:
            v -= 12
        if dobra == 1 and y > h * .5 and x % 2:
            v += 8
    return v


CAM = {}  # nome -> imagem


def camada(nome):
    CAM[nome] = nova()
    return CAM[nome]


# ================================================================== Pele, rosto, rugas
for sexo in "mf":
    im = camada("pele_" + sexo)

    def cab(f, x, y, w, h):
        v = luz(f, x, y, w, h, 236, 20)
        if f == "frente":
            if y == 5 and x in (3, 4):
                v -= 22                                  # sombra do nariz
            if y == 4 and x in (3, 4):
                v += 8                                   # ponte do nariz
            if y == 3 and 1 <= x <= 6:
                v -= 6                                   # órbita
            if y == 5 and x in (1, 6):
                v += 7                                   # maçã do rosto
            if y == 7 and (x in (0, 7) or sexo == "f" and x in (1, 6)):
                v -= 16                                  # queixo
        if f in ("dir", "esq"):
            c = x if f == "esq" else 7 - x
            if c in (3, 4) and y in (4, 5):
                v += 12 if y == 4 else -22               # orelha
        return v
    pinta(im, "cabeca", cab)
    for c in ("corpo", "bd", "be", "pd", "pe"):
        pinta(im, c, lambda f, x, y, w, h, c=c: luz(f, x, y, w, h, 230, 26) - (14 if c[0] == "b" and y == 11 else 0) - (10 if c[0] == "b" and y == 6 else 0))

E_, B_ = (40, 26, 20), (120, 52, 44)
ROSTOS = [  # sobrancelha, olho, boca, extra
    dict(sob=[1, 2, 5, 6], boca=[(3, 6, 150), (4, 6, 150), (2, 6, 60), (5, 6, 60)]),
    dict(sob=[1, 2, 5, 6], boca=[(2, 6, 110), (3, 6, 170), (4, 6, 170), (5, 6, 110), (3, 7, 45), (4, 7, 45)]),
    dict(sob=[1, 2, 5, 6], boca=[(3, 6, 130), (4, 6, 130)], fina=True),
    dict(sob=[2, 5], alta=[1, 6], boca=[(3, 6, 120), (4, 6, 120), (2, 7, 60), (5, 7, 60)]),
    dict(sob=[1, 2, 5, 6], boca=[(3, 6, 190), (4, 6, 190), (2, 6, 90), (5, 6, 90)], cilio=True),
    dict(sob=[1, 2, 5, 6], boca=[(2, 6, 150), (3, 6, 190), (4, 6, 190), (5, 6, 150)], cilio=True, dentes=True),
    dict(sob=[1, 5, 6, 2], boca=[(3, 6, 100), (4, 6, 100)], cansado=True),
    dict(sob=[1, 2, 5, 6], boca=[(3, 6, 130), (4, 6, 130), (5, 6, 70)], sardas=True)]
for n, r in enumerate(ROSTOS):
    im = camada(f"rosto_{n}")
    p = {}
    for x in (1, 6):
        p[x, 4] = (240, 238, 232, 255)
    for x in (2, 5):
        p[x, 4] = (250, 250, 250, 0)
    for x in r["sob"]:
        p[x, 3] = E_ + ((110 if r.get("fina") else 165),)
    for x in r.get("alta", []):
        p[x, 3] = E_ + (60,)
        p[x, 2] = E_ + (130,)
    for x, y, a in r["boca"]:
        p[x, y] = B_ + (a,)
    if r.get("dentes"):
        p[3, 6] = p[4, 6] = (236, 226, 218, 235)
        p[3, 7] = p[4, 7] = B_ + (110,)
    if r.get("cilio"):
        p[0, 4] = p[7, 4] = E_ + (70,)
    if r.get("cansado"):
        for x in (1, 2, 5, 6):
            p[x, 5] = (70, 50, 70, 48)
    if r.get("sardas"):
        for q in ((1, 5), (2, 5), (5, 5), (6, 5)):
            p[q] = (130, 70, 40, 60)
    for (x, y), c in p.items():
        if c[3]:
            im.putpixel((8 + x, 8 + y), c)
im = camada("iris")
for x in (10, 13):
    im.putpixel((x, 12), (225, 225, 225, 255))
im = camada("rugas")
for (x, y), a in {(1, 1): 34, (2, 1): 40, (3, 1): 40, (4, 1): 40, (5, 1): 40, (1, 5): 60, (6, 5): 60, (2, 6): 46, (5, 6): 46, (0, 4): 40, (7, 4): 40}.items():
    im.putpixel((8 + x, 8 + y), (60, 34, 28, a))


# ================================================================== Cabelos
def fio(f, x, y, sem=0, base=206):
    v = base + {"topo": 16, "base": -30, "dir": -10, "esq": -10, "costas": -8, "frente": 2}[f]
    v += random.Random(str((sem, f, x))).choice((-20, -9, 0, 6, 12))
    if f != "topo" and y in (1, 2):
        v += 13                                          # brilho
    return v - max(0, y - 3) * 4 + ruido(sem, f, x, y, n=4)


def fundo(f, x):
    """Distância ao rosto nas laterais: 0 = junto ao rosto, 7 = nuca."""
    return x if f == "esq" else 7 - x


def cabelo(nome, topo, frente, lado, costas, relevo=None, sem=0, extra=None):
    im = camada(nome)
    regra = {"topo": topo, "frente": frente, "dir": lado, "esq": lado, "costas": costas}

    def desenha(r):
        def fn(f, x, y, w, h):
            g = r.get(f)
            if g is None:
                return None
            ok = g(fundo(f, x), y) if f in ("dir", "esq") else g(x, y)
            return fio(f, x, y, sem) if ok else None
        return fn
    pinta(im, "cabeca", desenha(regra))
    if relevo:
        pinta(im, "chapeu", desenha(relevo))
    if extra:
        extra(im)


T = lambda *_: True
F = lambda *_: False


def desce(im, linhas, sem, xs=range(8), lados=False):
    """Cabelo comprido caindo sobre as costas (e ombros)."""
    pinta(im, "casaco", lambda f, x, y, w, h: fio("costas", x, y % 6, sem) if y < linhas - (1 if (x * 7 + sem) % 3 == 0 else 0) and x in xs else None, ("costas",))
    if lados:
        pinta(im, "casaco", lambda f, x, y, w, h: fio("frente", x, y % 6, sem) if x in (0, 7) and y < linhas - 2 else None, ("frente",))


curto_l = lambda c, y: y <= 1 or y <= 3 and c >= 1 or y <= 5 and c >= 4 or c == 1 and y == 4
cabelo("cabelo_m_0", T, lambda x, y: y == 0 or y == 1 and x < 3, curto_l, lambda x, y: y <= 6, sem=1,
       relevo={"topo": T, "frente": lambda x, y: y == 0 and x < 6, "dir": lambda c, y: y == 0 and c < 6, "esq": lambda c, y: y == 0, "costas": lambda x, y: y <= 1})
cabelo("cabelo_m_1", T, lambda x, y: y == 0 and 0 < x < 7, lambda c, y: y <= 1 and c > 0 or y <= 4 and c >= 3, lambda x, y: y <= 5, sem=2)
cabelo("cabelo_m_2", T, lambda x, y: y <= 1, lambda c, y: y <= 2 or y <= 5 and c >= 2, lambda x, y: y <= 6, sem=3,
       relevo={"topo": lambda x, y: (x * 3 + y * 5) % 7 > 0, "frente": lambda x, y: y == 0 or y == 1 and x % 2 == 0, "dir": lambda c, y: y <= 3 and (c + y) % 4 > 0,
               "esq": lambda c, y: y <= 3 and (c * 3 + y) % 4 > 0, "costas": lambda x, y: y <= 5 and (x + y * 3) % 5 > 0})
cabelo("cabelo_m_3", T, lambda x, y: y == 0 or y == 1 and x in (0, 1, 3, 4, 7), curto_l, lambda x, y: y <= 6, sem=4,
       relevo={"topo": T, "frente": lambda x, y: y == 0 or y == 1 and x in (1, 4, 5), "dir": lambda c, y: y <= 1, "esq": lambda c, y: y <= 1 or y == 2 and c == 3, "costas": lambda x, y: y <= 2 or y == 3 and x % 3 == 0})
cabelo("cabelo_m_4", lambda x, y: x in (0, 7) and y < 5 or y == 0, F, lambda c, y: 2 <= y <= 5 and c >= 3 or y == 1 and c >= 5, lambda x, y: 1 <= y <= 6, sem=5,
       relevo={"dir": lambda c, y: 3 <= y <= 5 and c >= 4, "esq": lambda c, y: 3 <= y <= 5 and c >= 4, "costas": lambda x, y: 3 <= y <= 6})
cabelo("cabelo_m_5", lambda x, y: y < 5 or 2 <= x <= 5, lambda x, y: y == 0 and 2 <= x <= 5, lambda c, y: y <= 1 and c >= 2 or y <= 4 and c >= 3, lambda x, y: y <= 6, sem=6,
       relevo={"topo": lambda x, y: y < 5, "costas": lambda x, y: y <= 3})
cabelo("cabelo_m_6", T, lambda x, y: y == 0, lambda c, y: y <= 2 or y <= 5 and c >= 3, lambda x, y: y <= 7, sem=7,
       relevo={"topo": T, "dir": lambda c, y: y <= 1 and c > 0, "esq": lambda c, y: y <= 1 and c > 0, "costas": lambda x, y: y <= 6})
cabelo("cabelo_m_7", T, lambda x, y: y <= 1 or y == 2 and x in (0, 1, 6, 7), curto_l, lambda x, y: y <= 7, sem=8,
       relevo={"topo": T, "frente": lambda x, y: y <= 1 or y == 2 and x < 2, "dir": lambda c, y: y <= 3, "esq": lambda c, y: y <= 3, "costas": lambda x, y: y <= 4})
cabelo("cabelo_m_8", T, lambda x, y: y == 0 or x in (0, 7) and y <= 3, lambda c, y: y <= 5 or c >= 3, T, sem=9,
       relevo={"topo": T, "frente": lambda x, y: y == 0 or x in (0, 7) and y <= 2, "dir": lambda c, y: y <= 5 and c > 0, "esq": lambda c, y: y <= 5 and c > 0, "costas": T},
       extra=lambda im: desce(im, 2, 9))
cabelo("cabelo_m_9", T, lambda x, y: y == 0 or y == 1 and x > 4, curto_l, lambda x, y: y <= 5, sem=10,
       relevo={"topo": lambda x, y: x > 1, "frente": lambda x, y: y == 0 and x > 2, "esq": lambda c, y: y <= 1, "costas": lambda x, y: y <= 2})

moldura = lambda x, y: y <= 1 or x in (0, 7) and y <= 6
longo_l = lambda c, y: y <= 1 or c >= 1
rel_longo = {"topo": T, "frente": lambda x, y: y == 0 or x in (0, 7) or y == 1 and x in (1, 2), "dir": longo_l, "esq": longo_l, "costas": T}
cabelo("cabelo_f_0", T, moldura, longo_l, T, rel_longo, 21, lambda im: desce(im, 6, 21, lados=True))
cabelo("cabelo_f_1", T, lambda x, y: moldura(x, y) or y == 2 and x in (1, 6), longo_l, T,
       {"topo": T, "frente": lambda x, y: y == 0 or x in (0, 7) and y % 3 or y == 1 and x in (1, 5, 6), "dir": lambda c, y: longo_l(c, y) and (c + y) % 4, "esq": lambda c, y: longo_l(c, y) and (c * 3 + y) % 4, "costas": T},
       22, lambda im: desce(im, 5, 22, lados=True))
cabelo("cabelo_f_2", T, lambda x, y: y == 0 or y == 1 and x in (0, 1, 6, 7), lambda c, y: y <= 2 or y <= 5 and c >= 2, lambda x, y: y <= 6,
       {"topo": lambda x, y: 2 <= x <= 5 and y <= 2, "costas": lambda x, y: 1 <= x <= 6 and 1 <= y <= 5, "dir": lambda c, y: c >= 6 and 1 <= y <= 4, "esq": lambda c, y: c >= 6 and 1 <= y <= 4}, 23)
cabelo("cabelo_f_3", T, lambda x, y: y <= 1 or x in (0, 7), longo_l, T,
       {"topo": T, "frente": lambda x, y: y <= 1 and x != 4 or x in (0, 7) and y <= 6, "dir": lambda c, y: y <= 6 and c >= 0, "esq": lambda c, y: y <= 6, "costas": lambda x, y: y <= 7}, 24)
cabelo("cabelo_f_4", T, lambda x, y: y == 0 or y == 1 and x < 3, lambda c, y: y <= 1 or y <= 4 and c >= 2, lambda x, y: y <= 6,
       {"topo": T, "costas": lambda x, y: 2 <= x <= 5 and y >= 1, "frente": lambda x, y: y == 0}, 25, lambda im: desce(im, 6, 25, xs=(3, 4)))
cabelo("cabelo_f_5", T, lambda x, y: y <= 1 or x in (0, 7) and y <= 3, lambda c, y: y <= 5 or c >= 2, T,
       {"topo": T, "frente": lambda x, y: y <= 1 or x in (0, 7) and y <= 4, "dir": lambda c, y: (c + y * 2) % 6 > 0, "esq": lambda c, y: (c * 2 + y) % 6 > 0, "costas": lambda x, y: (x + y) % 6 > 0}, 26)
cabelo("cabelo_f_6", T, lambda x, y: y <= 1 or x in (0, 7) and y <= 5, longo_l, T,
       {"topo": lambda x, y: (x + y) % 4 > 0, "frente": lambda x, y: y == 0 or y == 1 and x % 2 or x in (0, 7) and y in (2, 4, 5), "dir": lambda c, y: (c + y) % 3 > 0, "esq": lambda c, y: (c + y) % 3 > 0, "costas": lambda x, y: (x * 2 + y) % 5 > 0},
       27, lambda im: desce(im, 3, 27))
cabelo("cabelo_f_7", T, lambda x, y: y == 0 or y == 1 and x not in (3, 4), lambda c, y: y <= 2 or y <= 6 and c >= 2, lambda x, y: y <= 7,
       {"topo": lambda x, y: x not in (3, 4), "frente": lambda x, y: y == 0 and x not in (3, 4)}, 28,
       lambda im: pinta(im, "casaco", lambda f, x, y, w, h: fio("costas", x, y % 3, 28) if x in (2, 5) and y < 7 or x in (1, 6) and y % 3 == 1 and y < 7 else None, ("costas",)))
cabelo("cabelo_f_8", T, lambda x, y: y == 0 or x in (0, 7) and y <= 2, lambda c, y: y <= 3 or c >= 2, T,
       {"topo": T, "frente": lambda x, y: y == 0, "dir": lambda c, y: y <= 2 or c >= 4 and y <= 6, "esq": lambda c, y: y <= 2 or c >= 4 and y <= 6, "costas": lambda x, y: y <= 6}, 29)
cabelo("cabelo_f_9", T, lambda x, y: y <= 1 and x != 2, lambda c, y: y <= 3 or y <= 5 and c >= 3, lambda x, y: y <= 6,
       {"topo": T, "frente": lambda x, y: y == 0 or y == 1 and x > 4, "dir": lambda c, y: y <= 2, "esq": lambda c, y: y <= 2, "costas": lambda x, y: y <= 4}, 30)

# ================================================================== Barbas
for n in range(4):
    im = camada(f"barba_{n}")

    def bf(f, x, y, w, h):
        c = fundo(f, x) if f in ("dir", "esq") else None
        a = 90 if n == 0 else 255
        if f == "frente":
            ok = {0: y >= 6 or y == 5 and x in (0, 7), 1: y == 7 or y == 6 and x not in (3, 4) or y == 5 and x in (0, 7), 2: y == 5 and 2 <= x <= 5,
                  3: y == 7 and 2 <= x <= 5 or y == 5 and 2 <= x <= 5 or y == 6 and x in (2, 5)}[n]
        elif c is not None:
            ok = n in (0, 1) and (y >= 5 and c <= 2 or y == 4 and c == 2 or y == 7 and c == 3)
        else:
            ok = f == "base" and n in (1, 3) and y >= 4
        return (int(fio(f, x, 3, 40 + n)),) * 3 + (a,) if ok else None
    pinta(im, "cabeca", bf)
    if n in (1, 3):
        pinta(im, "chapeu", lambda f, x, y, w, h: fio(f, x, 4, 44) if f == "frente" and y == 7 and (2 <= x <= 5 or n == 1) or f == "frente" and n == 1 and y == 6 and x in (0, 1, 6, 7) else None)


# ================================================================== Roupas: _a (principal) e _b (secundária)
def roupa(estilo, n):
    a, b = camada(f"roupa_{estilo}_{n}_a"), camada(f"roupa_{estilo}_{n}_b")
    s = hash((estilo, n)) if False else sum(map(ord, estilo)) * 7 + n
    P = lambda base=208: (lambda f, x, y, w, h: pano(f, x, y, w, h, base, s))

    def mangas(im, ate, relevo=False, base=206):
        for c in ("bd", "be"):
            pinta(im, c, lambda f, x, y, w, h: (pano(f, x, y, w, h, base, s) - (16 if y == ate - 1 else 0)) if f == "topo" or f != "base" and y < ate else None)
            if relevo:
                pinta(im, c + "2", lambda f, x, y, w, h: pano(f, x, y, w, h, base + 5, s + 1) if f == "topo" or f != "base" and y < ate else None)

    def pernas(im, de, ate, relevo=False, base=206, frente_aberta=False):
        for c in ("pd", "pe"):
            pinta(im, c + ("2" if relevo else ""), lambda f, x, y, w, h: None if frente_aberta and f == "frente" and x == (3 if c == "pd" else 0) else
                  (pano(f, x, y, w, h, base, s + 2) - (18 if y == ate - 1 else 0)) if f == "topo" and de == 0 or f not in ("topo", "base") and de <= y < ate else None)

    def sapatos(im, cano=2, base=196):
        for c in ("pd", "pe"):
            pinta(im, c, lambda f, x, y, w, h: luz(f, x, y, w, h, base) + (16 if y == 10 and f == "frente" else 0) if f == "base" or f != "topo" and y >= 12 - cano else None)

    def corpo(im, fn, relevo=False):
        pinta(im, "casaco" if relevo else "corpo", fn)

    if estilo == "tunica":
        corpo(a, P())
        mangas(a, 11, True)
        pernas(a, 0, 11)
        pernas(a, 0, (11, 9, 10, 11)[n], True, 212)
        sapatos(b, 1)
        gola = {0: lambda x, y: y == 0 and 2 <= x <= 5 or y == 1 and x in (3, 4), 1: lambda x, y: x in (3, 4) and y < 7, 2: lambda x, y: y == x - 1 or y == x, 3: lambda x, y: y == 0 or y == 1 and x in (0, 7)}[n]
        corpo(b, lambda f, x, y, w, h: 226 - y * 2 + ruido(x, y) if f == "frente" and gola(x, y) or f == "costas" and y == 0 else None, True)
        corpo(b, lambda f, x, y, w, h: luz(f, x, y, w, h, 206) + (12 if y == 7 else -8) if f not in ("topo", "base") and y in (7, 8) and n != 1 else None, n == 0)
        if n != 0:
            for c in ("bd2", "be2"):
                pinta(b, c, lambda f, x, y, w, h: 220 + ruido(x, y) if f not in ("topo", "base") and y == 10 else None)
        if n == 3:
            for c in ("pd2", "pe2"):
                pinta(b, c, lambda f, x, y, w, h: 220 + ruido(x, y) if f not in ("topo", "base") and y == 9 else None)
    elif estilo in ("camisa", "estudo"):
        colete = estilo == "estudo" and n in (0, 2)
        blazer = estilo == "estudo" and n in (1, 3)
        corpo(a, lambda f, x, y, w, h: pano(f, x, y, w, h, 212, s) if f == "topo" or f != "base" and y < 11 else None)
        corpo(b, lambda f, x, y, w, h: luz(f, x, 9, w, h, 170) + (40 if f == "frente" and x in (3, 4) and y == 10 else 0) if f == "base" or f != "topo" and y >= 10 else None)
        mangas(a, (11, 5, 11, 8)[n] if estilo == "camisa" else 11, estilo == "camisa" and n == 3)
        pernas(b, 0, 12, base=200)
        for c in ("pd", "pe"):
            pinta(b, c, lambda f, x, y, w, h: (86 + (18 if y == 10 and f == "frente" else 0) + ruido(x, y)) if f == "base" or f != "topo" and y >= 10 else None)
            pinta(b, c, lambda f, x, y, w, h: pano(f, x, y, w, h, 214, s) if f == "frente" and x == 1 and 0 < y < 9 else None)
        # colarinho em relevo, carcela e botões
        corpo(a, lambda f, x, y, w, h: 236 if f == "frente" and y == 0 and x in (1, 2, 5, 6) or f == "frente" and y == 1 and x in (2, 5) or f in ("costas", "dir", "esq") and y == 0 else None, True)
        corpo(a, lambda f, x, y, w, h: 172 if f == "frente" and x == 4 and y in (2, 4, 6, 8) else 226 if f == "frente" and x == 3 and 1 < y < 10 else None)
        if estilo == "camisa" and n in (0, 2):
            corpo(a, lambda f, x, y, w, h: 188 if f == "frente" and x in (5, 6) and y == 4 else 198 if f == "frente" and x in (5, 6) and y in (5, 6) else None)
        if estilo == "camisa" and n == 2:     # xadrez
            corpo(a, lambda f, x, y, w, h: pano(f, x, y, w, h, 178 if (x % 3 == 0) ^ (y % 3 == 0) else 218, s) if f not in ("topo", "base") and y < 10 and not (f == "frente" and x in (3, 4)) else None)
        if colete:
            corpo(b, lambda f, x, y, w, h: None if f == "base" or f == "frente" and (x in (3, 4) and y < 4 or x in (2, 5) and y < 2) or y > 9 and f != "topo" else
                  pano(f, x, y, w, h, 196, s) - (22 if f == "frente" and x == 4 and y % 2 == 0 else 0), True)
        if blazer:
            corpo(b, lambda f, x, y, w, h: None if f == "frente" and (x in (3, 4) and y < 9 or x in (2, 5) and y < 1) or f == "base" else
                  pano(f, x, y, w, h, 200, s) + (18 if f == "frente" and x in (2, 5) and y < 6 else 0), True)
            for c in ("bd2", "be2"):
                pinta(b, c, lambda f, x, y, w, h: pano(f, x, y, w, h, 198, s) if f == "topo" or f != "base" and y < 10 else None)
            pernas(b, 0, 2, True)
    elif estilo == "vestido":
        corpo(a, lambda f, x, y, w, h: None if f == "topo" and 2 <= x <= 5 and y < 3 or f == "frente" and (y == 0 and 2 <= x <= 5 or n in (1, 3) and y == 1 and x in (3, 4)) else pano(f, x, y, w, h, 212, s) - (12 if y == 6 else 0))
        mangas(a, (4, 11, 6, 9)[n], n != 0)
        ate = (9, 11, 8, 10)[n]
        pernas(a, 0, ate)
        pernas(a, 0, ate, True, 216)
        corpo(a, lambda f, x, y, w, h: pano(f, x, y, w, h, 214, s) if f not in ("topo", "base") and y >= 8 else None, True)
        sapatos(b, 1 if n % 2 else 2)
        corpo(b, lambda f, x, y, w, h: 214 + ruido(x, y) if f not in ("topo", "base") and y == 6 else None, True)
        if n in (0, 3):
            corpo(b, lambda f, x, y, w, h: 232 if f == "frente" and (y == 0 and x in (1, 6) or y == 1 and x in (1, 2, 5, 6) or y == 2 and x in (3, 4)) or f == "costas" and y == 0 else None, True)
        if n in (1, 2):
            corpo(b, lambda f, x, y, w, h: 224 if f in ("frente", "costas") and (x * 5 + y * 3) % 11 == 0 and y not in (0, 6) else None)
            for c in ("pd2", "pe2"):
                pinta(b, c, lambda f, x, y, w, h: 224 if f not in ("topo", "base") and (x * 5 + y * 3) % 11 == 0 and y < ate - 1 else None)
        if n == 3:
            for c in ("pd2", "pe2"):
                pinta(b, c, lambda f, x, y, w, h: 222 if f not in ("topo", "base") and y == ate - 2 else None)
    elif estilo == "trabalho":
        corpo(a, lambda f, x, y, w, h: pano(f, x, y, w, h, 206, s) if f == "topo" or f != "base" and y < 11 else None)
        mangas(a, (5, 8, 4, 10)[n], n in (1, 3))
        pernas(b, 0, 12, base=196)
        corpo(b, lambda f, x, y, w, h: 150 + ruido(x, y) if f == "base" or f != "topo" and y >= 10 else None)
        for c in ("pd", "pe"):
            pinta(b, c, lambda f, x, y, w, h: 92 + (14 if f == "frente" and y == 10 else 0) + ruido(x, y) if f == "base" or f != "topo" and y >= 9 else None)
            pinta(b, c + "2", lambda f, x, y, w, h: 104 + ruido(x, y) if f not in ("topo", "base") and y == 9 else None)
        if n in (0, 2):      # jardineira: peitilho e alças em relevo
            corpo(b, lambda f, x, y, w, h: pano(f, x, y, w, h, 204, s) - (22 if f == "frente" and y == 5 and 3 <= x <= 4 else 0) if f != "topo" and (y >= 8 or f == "frente" and y >= 4 and 1 <= x <= 6 or
                  f in ("frente", "costas") and x in (1, 6)) or f == "topo" and x in (1, 6) else None, True)
        else:                # camisa aberta sobre camiseta
            corpo(b, lambda f, x, y, w, h: 224 - y * 2 if f == "frente" and x in (3, 4) and y < 10 else None)
            corpo(a, lambda f, x, y, w, h: 232 if f == "frente" and y <= 1 and x in (1, 2, 5, 6) else 186 if f == "frente" and x in (1, 6) and y == 4 else None, True)
    elif estilo == "saude":
        corpo(a, P(222))
        mangas(a, (11, 5, 11, 6)[n], n in (0, 2), 220)
        if n in (0, 2):      # jaleco comprido aberto
            corpo(a, lambda f, x, y, w, h: None if f == "base" or f == "frente" and x in (3, 4) and (n == 0 or y < 4) else pano(f, x, y, w, h, 226, s) + (12 if f == "frente" and x in (2, 5) and y < 4 else 0) - (26 if f == "frente" and x in (1, 6) and y == 8 else 0), True)
            pernas(a, 0, 6, True, 224, n == 0)
            corpo(b, lambda f, x, y, w, h: pano(f, x, y, w, h, 200, s) if f == "frente" and x in (3, 4) and y < 12 else None)
        else:                # túnica de enfermagem com gola em V e bolsos
            corpo(b, lambda f, x, y, w, h: 214 if f == "frente" and (y == 0 and x in (1, 2, 5, 6) or y == 1 and x in (2, 3, 4, 5)) or f != "topo" and f != "base" and y == 11 else None, True)
            corpo(a, lambda f, x, y, w, h: 192 if f == "frente" and y == 8 and x in (1, 2, 5, 6) else None)
        pernas(b, 0, 12, base=212)
        for c in ("pd", "pe"):
            pinta(a, c, lambda f, x, y, w, h: 214 + ruido(x, y) if f == "base" or f != "topo" and y >= 10 else None)


for est in ("tunica", "camisa", "vestido", "trabalho", "saude", "estudo"):
    for k in range(4):
        roupa(est, k)

# ================================================================== Acessórios (coloridos)
im = camada("acessorio_0")   # óculos
for x in range(8):
    if x not in (3, 4):
        im.putpixel((40 + x, 12), (40, 36, 34, 255) if x in (0, 7) else (170, 210, 225, 90))
    if x in (1, 2, 5, 6):
        im.putpixel((40 + x, 11), (52, 44, 40, 255))
        im.putpixel((40 + x, 13), (52, 44, 40, 150))
for x in (3, 4):
    im.putpixel((40 + x, 12), (52, 44, 40, 255))
pinta(im, "chapeu", lambda f, x, y, w, h: (52, 44, 40, 255) if f in ("dir", "esq") and y == 4 and fundo(f, x) <= 4 else None)
im = camada("acessorio_1")   # lenço na cabeça
pinta(im, "chapeu", lambda f, x, y, w, h: None if f == "base" or f == "frente" and y > 1 or f in ("dir", "esq") and y > 2 + fundo(f, x) // 2 or f == "costas" and y > 6 else
      ((246, 236, 214) if (x + y) % 4 == 0 else (188 - y * 5, 74, 66)))
im = camada("acessorio_2")   # xale
pinta(im, "casaco", lambda f, x, y, w, h: None if f == "base" or f == "frente" and (y > 5 or x in (3, 4) and y < 4) or f != "topo" and y > 6 else
      (126 + (18 if (x + y) % 3 == 0 else 0) - y * 4, 98 + (14 if (x + y) % 3 == 0 else 0) - y * 3, 150 - y * 4))
for c in ("bd2", "be2"):
    pinta(im, c, lambda f, x, y, w, h: (124 - y * 4, 96 - y * 3, 148 - y * 4) if f == "topo" or f != "base" and y < 5 else None)
im = camada("acessorio_3")   # avental
pinta(im, "casaco", lambda f, x, y, w, h: tuple(int(k * luz(f, x, y, w, h, 236) / 236) for k in (240, 232, 214)) if f == "frente" and 1 <= x <= 6 and y >= 2 or f in ("dir", "esq", "costas") and y == 7
      or f == "frente" and y < 2 and x in (1, 6) else None)
for c in ("pd2", "pe2"):
    pinta(im, c, lambda f, x, y, w, h: tuple(int(k * luz(f, x, y, w, h, 230) / 236) for k in (240, 232, 214)) if f == "frente" and y < 6 else None)
im = camada("acessorio_4")   # chapéu de palha
pinta(im, "chapeu", lambda f, x, y, w, h: ((120, 60, 44) if y == 1 and f != "topo" else (218 + ruido(x, y, n=8) - (24 if (x + y) % 2 else 0), 184 - (20 if (x + y) % 2 else 0), 112)) if f == "topo" or f != "base" and y <= 2 else None)
im = camada("acessorio_5")   # bolsa a tiracolo
pinta(im, "casaco", lambda f, x, y, w, h: (112 + ruido(x, y), 74, 44) if f == "frente" and x == 7 - (y * 7) // 9 and y < 9 or f == "costas" and x == (y * 7) // 9 and y < 9 or f == "topo" and x == 7 else None)
pinta(im, "pd2", lambda f, x, y, w, h: (138 - (y == 1) * 34, 92 - (y == 1) * 24, 54) if f == "dir" and y < 4 or f in ("frente", "costas") and y < 4 and x == (0 if f == "frente" else 3) else None)


# ================================================================== Composição
def cor(h):
    return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def tinge(im, c):
    o = im.copy()
    px = o.load()
    for y in range(64):
        for x in range(64):
            r, g, b, a = px[x, y]
            if a:
                # sombra levemente fria e luz levemente quente: dá profundidade sem mudar o contrato (multiplicação)
                k = r / 214
                d = (1 - k) * 14
                px[x, y] = tuple(max(0, min(255, int(q * k + s * d))) for q, s in zip(c, (-.4, -.2, .8))) + (a,)
    return o


def compor(pele="C68B62", sexo="m", rosto=0, iris="4A3020", cabelo=None, cor_cabelo="3A2A1E", barba=None, roupa="camisa_0", a="E8E4DA", b="5A5C62", acessorios=(), rugas=False,
           fim=None, cor_barba=None):
    im = nova()

    def poe(nome, c=None):
        im.alpha_composite(tinge(CAM[nome], cor(c)) if c else CAM[nome])
    poe("pele_" + sexo, pele)
    poe(f"rosto_{rosto}")
    poe("iris", iris)
    if rugas:
        poe("rugas")
    r = f"roupa_{roupa}"
    if roupa.startswith("tunica"):
        poe(r + "_a", a)
        poe(r + "_b", b)
    else:
        poe(r + "_a", a)
        poe(r + "_b", b)
    if barba is not None:
        poe(f"barba_{barba}", cor_barba or cor_cabelo)
    if cabelo is not None:
        poe(f"cabelo_{sexo}_{cabelo}", cor_cabelo)
    for k in acessorios:
        poe(f"acessorio_{k}")
    if fim:
        fim(im)
    return im


PELE = dict(clara="EFC6A4", rosada="E8B596", morena="CD9468", parda="B0764F", escura="85553A", negra="65412D", palida="CFC0B4")
CAB = dict(preto="221C1A", castanho="4A3020", claro="7E5430", ruivo="A2522A", loiro="CDA35A", grisalho="8E8A84", branco="E2DFD8")


# ---- Personagens reais: aparência sóbria a partir de retratos descritos em docs/vidas (cores são escolha artística)
def paleta(c, v):
    return tuple(int(k * v / 214) for k in cor(c))


def terno(im, casaco="2B2B33", colete="3A3A44", xadrez=None, lapela="1E1E25", gravata=None, borboleta=False, camisa="F4F2EC", calca=None, aberto=True):
    calca = calca or casaco
    pinta(im, "corpo", lambda f, x, y, w, h: paleta(camisa, 220 - y * 2) if f == "frente" and (y < 3 and 2 <= x <= 5 or y < 1) else
          (paleta(xadrez, 214) if xadrez and f == "frente" and (x + 1) % 3 == 0 or xadrez and f == "frente" and y % 3 == 2 else paleta(colete, luz(f, x, y, w, h, 214))) if f == "frente" and 1 < x < 6 and y < 11 else
          paleta(casaco, pano(f, x, y, w, h, 208, 5)))
    pinta(im, "casaco", lambda f, x, y, w, h: None if f == "base" or f == "frente" and 2 < x < 5 and aberto or f == "frente" and x in (2, 5) and (y < 1 or y > 8) else
          paleta(lapela if f == "frente" and x in (2, 5) or f == "frente" and x in (1, 6) and y in (1, 2) else casaco, pano(f, x, y, w, h, 214, 6) + (16 if f == "frente" and x in (2, 5) else 0)))
    pinta(im, "casaco", lambda f, x, y, w, h: paleta(camisa, 226) if f in ("dir", "esq", "costas") and y == 0 or f == "frente" and y == 0 and x in (2, 5) else None)
    for c in ("bd", "be"):
        pinta(im, c, lambda f, x, y, w, h: paleta(casaco, pano(f, x, y, w, h, 206, 7)) if f == "topo" or f != "base" and y < 10 else paleta(camisa, 220) if f != "base" and y == 10 else None)
        pinta(im, c + "2", lambda f, x, y, w, h: paleta(casaco, pano(f, x, y, w, h, 212, 7) - (24 if y == 9 else 0)) if f == "topo" or f != "base" and y < 10 else None)
    for c in ("pd", "pe"):
        pinta(im, c, lambda f, x, y, w, h: paleta("241C18", 190 + (40 if f == "frente" and y == 10 else 0)) if f == "base" or f != "topo" and y >= 10 else paleta(calca, pano(f, x, y, w, h, 204, 8) + (10 if f == "frente" and x == 1 else 0)))
        pinta(im, c + "2", lambda f, x, y, w, h: paleta(casaco, pano(f, x, y, w, h, 210, 9)) if f not in ("topo", "base") and y < 3 and not (f == "frente" and x == (3 if c == "pd" else 0)) else None)
    if gravata:
        pinta(im, "casaco", lambda f, x, y, w, h: paleta(gravata, 226 - y * 5) if f == "frente" and (x in (2, 3, 4, 5) and y == 1 or x in (2, 5) and y == 0 and False if borboleta else x in (3, 4) and 0 < y < 8) else None, ("frente",))
        if borboleta:
            pinta(im, "casaco", lambda f, x, y, w, h: paleta(gravata, 180 if x in (3, 4) else 230) if y == 1 and 1 < x < 6 or y == 2 and x in (2, 5) else None, ("frente",))


def px(im, pontos, c):
    for x, y in pontos:
        im.putpixel((x, y), c if len(c) == 4 else c + (255,))


def kardec(im):
    terno(im, "2C2C36", "35353F", "5A5A68", "17171D", "15151A", True)
    px(im, [(23 + k, 39) for k in (0, 1)], (206, 168, 84))                                   # corrente do relógio
    px(im, [(40 + x, 13) for x in (2, 3, 4, 5)] , paleta("9A958C", 214))                     # bigode cheio em relevo
    px(im, [(8 + x, 13) for x in (2, 3, 4, 5)], paleta("8A857C", 200))
    px(im, [(11, 15), (12, 15)], paleta("9A958C", 200))                                       # mosca sob o lábio
    pinta(im, "cabeca", lambda f, x, y, w, h: paleta("A5A098", 204 + ruido(x, y, n=8)) if f in ("dir", "esq") and fundo(f, x) in (1, 2) and 3 <= y <= 5 else None)


def chico(im):
    terno(im, "6F7480", "D8C3C4", None, "5C616C", None, camisa="EBD5D6")
    px(im, [(40 + x, 12) for x in range(8) if x not in (3, 4)], (24, 22, 24))                 # óculos escuros
    px(im, [(40 + x, 13) for x in (1, 2, 5, 6)], (34, 30, 34))
    px(im, [(40 + x, 11) for x in (0, 1, 2, 3, 4, 5, 6, 7)], (18, 16, 18))
    pinta(im, "chapeu", lambda f, x, y, w, h: (20, 18, 20) if f in ("dir", "esq") and y == 4 and fundo(f, x) <= 4 else None)


def haroldo(im):
    terno(im, "26365C", "F0F0F0", None, "1C2846", "8A2A34", camisa="FAFAF8", calca="3A3F4C")
    im.alpha_composite(CAM["acessorio_0"])


def divaldo(im):
    terno(im, "C4B596", "EFEAE0", None, "AFA07F", "6A4A34", camisa="FFFFFF", calca="B3A383")


def amelie(im):
    verde, golas = "3E5A48", "F4F0E6"
    pinta(im, "casaco", lambda f, x, y, w, h: None if f == "base" or f == "frente" and 1 < x < 6 else paleta("2A2630", pano(f, x, y, w, h, 216, 3) + (18 if (x + y) % 5 == 0 else 0)))
    pinta(im, "corpo", lambda f, x, y, w, h: paleta("C8B478", 220) if f == "frente" and x == 4 and y in (3, 5, 7, 9) else None)
    pinta(im, "casaco", lambda f, x, y, w, h: paleta(golas, 226) if f == "frente" and (y == 0 and 1 < x < 6 or y == 1 and x in (2, 5)) or f in ("dir", "esq", "costas") and y == 0 else None)
    px(im, [(23, 37), (24, 37)], (196, 152, 70))                                              # broche
    pinta(im, "chapeu", lambda f, x, y, w, h: paleta("2A2630", 214 + ruido(x, y)) if f == "topo" and y < 7 or f == "costas" and y < 5 or f in ("dir", "esq") and y < 2 and fundo(f, x) > 1 else None)
    px(im, [(x, 18 - 10 + 7) for x in (43, 44)], paleta(verde, 230))


def capa_branca(im):
    """Socorrista: capa clara com capuz caído, broche de luz e faixa verde (inspirada nas caravanas de socorro)."""
    pinta(im, "casaco", lambda f, x, y, w, h: None if f == "base" or f == "frente" and 1 < x < 6 and y > 0 else paleta("F6FAFC", pano(f, x, y, w, h, 218, 2)))
    pinta(im, "casaco", lambda f, x, y, w, h: paleta("E4EEF4", 220) if f == "costas" and y < 3 and 1 <= x <= 6 else None)
    for c in ("bd2", "be2"):
        pinta(im, c, lambda f, x, y, w, h: paleta("F6FAFC", pano(f, x, y, w, h, 216, 4)) if f == "topo" or f != "base" and y < 7 else None)
    for c in ("pd2", "pe2"):
        pinta(im, c, lambda f, x, y, w, h: paleta("F0F6FA", pano(f, x, y, w, h, 214, 5)) if f != "frente" and f not in ("topo", "base") and y < 9 else None)
    px(im, [(23, 36), (24, 36)], (150, 226, 244))


def rasgos(im):
    pinta(im, "casaco", lambda f, x, y, w, h: paleta("4A4744", 200 + ruido(x, y, n=14)) if f in ("frente", "costas") and (x * 7 + y * 5) % 13 == 0 else None)
    for c in ("pd2", "pe2"):
        pinta(im, c, lambda f, x, y, w, h: paleta("4A4744", 190) if f != "topo" and f != "base" and (x * 5 + y * 3) % 12 == 0 else None)


def capuz(im):
    pinta(im, "chapeu", lambda f, x, y, w, h: None if f == "base" or f == "frente" and 0 < x < 7 and y > 0 else paleta("37323E", pano(f, x, y, w, h, 210, 8)))
    rasgos(im)


R = lambda pele, sexo, rosto, cabelo, cc, roupa_, a, b, **k: dict(pele=PELE[pele], sexo=sexo, rosto=rosto, cabelo=cabelo, cor_cabelo=CAB.get(cc, cc), roupa=roupa_, a=a, b=b, **k)
FIXOS = {
    "entities/allankardec": R("rosada", "m", 0, 4, "grisalho", "camisa_0", "F4F2EC", "2B2B33", iris="5A6470", rugas=True, fim=kardec),
    "entities/chicoxavier": R("morena", "m", 1, 6, "preto", "camisa_0", "EBD5D6", "6F7480", fim=chico, rugas=True),
    "entities/haroldodutradias": R("clara", "m", 1, 0, "castanho", "camisa_0", "FAFAF8", "3A3F4C", fim=haroldo),
    "npc/divaldo_franco": R("rosada", "m", 1, 6, "grisalho", "camisa_0", "FFFFFF", "B3A383", rugas=True, fim=divaldo),
    "populacao/amelie": R("rosada", "f", 2, 2, "branco", "vestido_1", "3E5A48", "3E5A48", rugas=True, iris="4A5A6A", fim=amelie),
    # Trabalhadores do Centro
    "npc/dirigente": R("morena", "m", 1, 0, "grisalho", "estudo_0", "A9C6DE", "3E424E", acessorios=(0,), rugas=True),
    "npc/medium_trabalhador": R("clara", "f", 4, 3, "castanho", "estudo_3", "F2EDE2", "4F7F62", iris="4B6B3A"),
    "npc/orador": R("parda", "m", 1, 1, "preto", "estudo_1", "F6F4EE", "25345A"),
    "npc/passista": R("negra", "f", 5, 2, "preto", "saude_1", "F6F6F2", "8FB3CF"),
    "npc/evangelizadora": R("clara", "f", 5, 1, "ruivo", "vestido_0", "F0C64A", "4A6FA5"),
    # Espíritos
    "npc/mentor": R("clara", "m", 1, 8, "branco", "tunica_1", "F6F8FC", "BFD6EA", barba=1, iris="5A7A9A"),
    "npc/socorrista": R("morena", "m", 0, 7, "castanho", "tunica_0", "F3F7F5", "8CCBA6", fim=capa_branca),
    "npc/obsessor": R("palida", "m", 6, 3, "preto", "trabalho_1", "46424E", "2C2A30", iris="6A3A3A", barba=0, fim=capuz),
    "npc/espirito_sofredor": R("palida", "m", 3, 3, "grisalho", "camisa_1", "8A857C", "5A5650", iris="5A5A5A", barba=0, fim=rasgos),
    "npc/zombeteiro": R("rosada", "m", 5, 3, "ruivo", "trabalho_2", "E08A2E", "6B4A96", iris="2E6A2E"),
    # Personagens do livro Nosso Lar
    "populacao/clarencio": R("rosada", "m", 1, 8, "branco", "tunica_0", "F3F1EA", "C9B98A", barba=1, rugas=True, iris="5A6A7A"),
    "populacao/lisias": R("morena", "m", 5, 7, "castanho", "saude_1", "F4F8F4", "9FD0B0"),
    "populacao/laura": R("clara", "f", 1, 2, "grisalho", "vestido_3", "BCCDE2", "F2F5FA", rugas=True),
    "populacao/narcisa": R("parda", "f", 1, 8, "branco", "saude_3", "F2F4F0", "9FD0B0", rugas=True, acessorios=(3,)),
    "populacao/tobias": R("clara", "m", 0, 9, "claro", "camisa_3", "D9CFB8", "8C7A5E"),
    "populacao/veneranda": R("clara", "f", 1, 0, "branco", "tunica_3", "F7F4FB", "C8B8E6", iris="4A6A8A"),
    "populacao/genesio": R("rosada", "m", 0, 5, "branco", "tunica_1", "E3EBF0", "8FB0C8", barba=1, rugas=True),
    "populacao/henrique_de_luna": R("clara", "m", 0, 6, "preto", "saude_0", "FFFFFF", "A8C4D8", acessorios=(0,)),
    "populacao/governador": R("rosada", "m", 1, 8, "branco", "tunica_3", "FFFFFF", "EAD79A", barba=1, rugas=True, iris="6A8AAA"),
    # Moradores fixos (fictícios)
    "populacao/anselmo": R("morena", "m", 3, 3, "grisalho", "camisa_1", "D8D2C4", "9A9282", barba=0, rugas=True),
    "populacao/doroteia": R("clara", "f", 0, 2, "branco", "vestido_3", "CFC6DA", "F0ECF4", rugas=True, acessorios=(2,)),
    "populacao/severino": R("parda", "m", 3, 1, "preto", "camisa_1", "E4E8EC", "A9B4BE", barba=0),
    "populacao/lucia": R("negra", "f", 0, 6, "preto", "vestido_2", "DCE6EE", "A9C0D4"),
    "populacao/rosalia": R("morena", "f", 5, 2, "castanho", "saude_1", "FFFFFF", "9FD0B0"),
    "populacao/teodoro": R("negra", "m", 1, 2, "preto", "saude_2", "FFFFFF", "9FD0B0"),
    "populacao/benedita": R("negra", "f", 5, 8, "branco", "vestido_0", "F2D998", "B8763E", rugas=True, acessorios=(1, 3)),
    "populacao/matias": R("clara", "m", 1, 9, "claro", "estudo_2", "DDEAF4", "5E7690"),
    "populacao/ester": R("parda", "f", 1, 7, "preto", "vestido_2", "9CCBAE", "F2F0DC"),
    "populacao/ambrosio": R("rosada", "m", 0, 4, "grisalho", "tunica_2", "E6DCC6", "8A6E4A", barba=3, rugas=True),
    "populacao/clara": R("clara", "f", 7, 1, "ruivo", "vestido_1", "A9D3EC", "F6FAFC"),
    "populacao/davi": R("negra", "m", 5, 1, "preto", "trabalho_0", "F2D9A6", "4E6482"),
    "populacao/helena": R("clara", "f", 2, 2, "castanho", "estudo_1", "F0ECE4", "5E6E90", acessorios=(0,)),
    "populacao/otavio": R("morena", "m", 2, 6, "preto", "estudo_3", "E6E0D0", "4A4D57", barba=2),
    "populacao/bento": R("parda", "m", 1, 3, "castanho", "trabalho_2", "8FB06A", "6A5236", acessorios=(4,)),
    "populacao/ines": R("morena", "f", 5, 4, "castanho", "vestido_2", "E3B4CC", "F6EED8", acessorios=(1,)),
    "populacao/lauro": R("clara", "m", 2, 9, "claro", "trabalho_1", "7F93A6", "DAD4C6", barba=0),
    "populacao/marta": R("negra", "f", 2, 5, "preto", "vestido_3", "C99470", "F2E4D0"),
    "populacao/sebastiao": R("rosada", "m", 1, 4, "branco", "camisa_2", "B4C8A0", "6E7060", rugas=True, barba=2),
    "populacao/noemia": R("clara", "f", 5, 0, "loiro", "vestido_0", "EDBBD6", "FBEFF6"),
    "populacao/adelia": R("parda", "f", 1, 2, "grisalho", "vestido_1", "EFD9AC", "B98A4E", rugas=True),
    "populacao/jonas": R("morena", "m", 2, 0, "preto", "camisa_0", "C6D6EA", "56687E"),
    "populacao/rui": R("clara", "m", 0, 7, "castanho", "estudo_0", "EFEAE0", "3E4250"),
    "populacao/celina": R("negra", "f", 1, 6, "castanho", "estudo_1", "F2EEE6", "3E4A66"),
    "populacao/horacio": R("rosada", "m", 2, 4, "branco", "estudo_0", "E9E3D2", "7A5E44", rugas=True, acessorios=(0,)),
    "populacao/marina": R("morena", "f", 0, 1, "castanho", "vestido_1", "BFCCE0", "F4F7FA"),
    "populacao/tome": R("parda", "m", 3, 3, "preto", "trabalho_3", "8F8878", "57503F", barba=1),
    "populacao/cassio": R("clara", "m", 5, 9, "claro", "saude_1", "FFFFFF", "9FD0B0"),
    "populacao/olavo": R("clara", "m", 1, 6, "grisalho", "estudo_1", "ECE6F2", "6A5C82", rugas=True, barba=2),
    "populacao/dalva": R("negra", "f", 5, 5, "grisalho", "vestido_0", "DE9C78", "F6E8C6", rugas=True),
    "populacao/morador_padrao": R("morena", "m", 1, 0, "castanho", "camisa_0", "E8E4DA", "7A7A6C"),
}

# ---- Moradores da Terra: papel_sexo_n (o jogo escolhe pelo papel; ver CidadaoEntity)
PAPEIS = {
    "agricultor": dict(r=("trabalho_0", "trabalho_2"), a=("C2A06A", "8FA86A", "B8624A"), b=("5A6E8A", "6A5236"), ac=((4,), ())),
    "comerciante": dict(r=("camisa_2", "camisa_3"), a=("C85A48", "4E8A7A", "D8A848"), b=("4A4238", "3E4656"), ac=((3,),)),
    "professor": dict(r=("estudo_0", "estudo_1", "estudo_2"), a=("F2EDE2", "D6E2EE"), b=("5A7A6A", "7A4E5A", "3E5276"), ac=((0,), (5,))),
    "saude": dict(r=("saude_0", "saude_1", "saude_2", "saude_3"), a=("FAFCFC",), b=("7FB6C8", "8CC0A0"), ac=((), (0,))),
    "bibliotecario": dict(r=("estudo_2", "estudo_3"), a=("EFE8DA",), b=("7A5A3E", "566A4E"), ac=((0,),)),
    "hospedeiro": dict(r=("camisa_1", "camisa_3"), a=("E6D6B4", "D89A7A"), b=("6A4A38",), ac=((3,),)),
    "artesao": dict(r=("trabalho_1", "trabalho_3"), a=("A8764A", "6E7E8A"), b=("DAD0BE",), ac=((3,), ())),
    "voluntario": dict(r=("camisa_1", "camisa_0", "trabalho_1"), a=("F4F6F4", "BFE0D0", "F2D88A"), b=("4A6A8A", "566A4E"), ac=((), (5,))),
    "morador": dict(r=("camisa_0", "camisa_1", "camisa_2", "camisa_3", "trabalho_3", "estudo_0"), a=("D8C8A8", "9CB6CE", "C88A72", "A8BC94", "E8E0D0", "C4A4BC"),
                    b=("4E5666", "6A5644", "5E6A52"), ac=((), (), (5,), (0,), (4,))),
    "faminto": dict(r=("trabalho_1", "camisa_1"), a=("9A8E7C", "8A8474"), b=("6A6254",), ac=((),)),
}
VESTIDOS = {"morador", "voluntario", "hospedeiro", "comerciante", "agricultor", "faminto"}
VARIANTES = {"morador": 10, "faminto": 2}


def cidadaos():
    r = random.Random(1857)
    for papel, d in PAPEIS.items():
        for sexo in "mf":
            for n in range(VARIANTES.get(papel, 3)):
                idoso = n % 4 == 3
                pele = PELE[("morena", "negra", "clara", "parda", "escura", "rosada")[(n * 2 + (sexo == "f") + len(papel)) % 6]]
                roupa_ = d["r"][n % len(d["r"])]
                if sexo == "f" and papel in VESTIDOS and n % 2 == 0:
                    roupa_ = f"vestido_{(n + len(papel)) % 4}"
                cc = ("branco", "grisalho")[n % 2] if idoso else r.choice(("preto", "preto", "castanho", "castanho", "claro", "ruivo", "loiro"))
                if pele in (PELE["negra"], PELE["escura"]) and not idoso:
                    cc = r.choice(("preto", "preto", "castanho"))
                k = dict(pele=pele, sexo=sexo, rosto=3 if papel == "faminto" else r.choice((0, 1, 2, 7) if sexo == "m" else (1, 4, 5)), cabelo=r.randrange(10), cor_cabelo=CAB[cc], roupa=roupa_,
                         a=d["a"][n % len(d["a"])], b=d["b"][(n + 1) % len(d["b"])], acessorios=d["ac"][n % len(d["ac"])], rugas=idoso, iris=r.choice(("3B2A20", "4A3020", "2A1C14", "4B6B3A", "4A6478")))
                if sexo == "m" and r.random() < .45:
                    k["barba"] = r.randrange(4)
                if papel == "faminto":
                    k["fim"] = rasgos
                yield f"cidadaos/{papel}_{sexo}_{n}", k


def uniforme(bombeiro):
    """Farda de fantasia, sem brasão: quepe e distintivo dourado, ou capacete e faixas refletivas."""
    def fn(im):
        cap, aba = ("C8382C", "F0C64A") if bombeiro else ("26344E", "141A26")
        pinta(im, "chapeu", lambda f, x, y, w, h: paleta(aba, 214) if f != "topo" and y == 2 else paleta(cap, luz(f, x, y, w, h, 220) - y * 6) if f == "topo" or f != "base" and y < 2 else None)
        px(im, [(43, 9), (44, 9)], (240, 200, 90))
        if bombeiro:
            for c in ("corpo", "bd", "be", "pd", "pe"):
                pinta(im, c, lambda f, x, y, w, h: ((236, 226, 120) if x % 2 else (250, 246, 206)) if f not in ("topo", "base") and y in ((4, 9) if c == "corpo" else (8,)) else None)
        else:
            px(im, [(25, 22), (26, 22), (25, 23)], (244, 206, 96))
            pinta(im, "corpo", lambda f, x, y, w, h: (30, 32, 38) if f not in ("topo", "base") and y == 10 else None)
    return fn


def fardados():
    for papel, a, b in (("policial", "8FB0D2", "2C3850"), ("bombeiro", "C9A45C", "B8924C")):
        for sexo in "mf":
            for n in range(2):
                yield f"cidadaos/{papel}_{sexo}_{n}", dict(pele=PELE[("parda", "clara", "negra", "morena")[(n * 2 + (sexo == "f") + (papel == "bombeiro")) % 4]], sexo=sexo, rosto=(0, 2)[n] if sexo == "m" else (1, 4)[n],
                                                           cabelo=(2, 5)[n], cor_cabelo=CAB[("preto", "castanho")[n]], roupa="camisa_0", a=a, b=b, fim=uniforme(papel == "bombeiro"))


# ================================================================== Prévia: boneco montado com as duas camadas, frente e costas
def boneco(sk, costas=False):
    o = Image.new("RGBA", (18, 34), (0, 0, 0, 0))
    f = "costas" if costas else "frente"
    for base, rel, x, y in (("pe", "pe2", 9, 21), ("pd", "pd2", 5, 21), ("be", "be2", 13, 9), ("bd", "bd2", 1, 9), ("corpo", "casaco", 5, 9), ("cabeca", "chapeu", 5, 1)):
        if costas:
            x = {"pe": 5, "pd": 9, "be": 1, "bd": 13}.get(base, x)
        for c in (base, rel):
            u, v, w, h = onde(c, f)
            q = sk.crop((u, v, u + w, v + h))
            o.alpha_composite(q, (x, y))
    return o


def previa(saida, itens):
    from PIL import ImageDraw
    W, S = 12, 5
    folha = Image.new("RGBA", (W * 40 * S // 2, (len(itens) + W - 1) // W * 38 * S), (104, 116, 124, 255))
    d = ImageDraw.Draw(folha)
    for i, (n, im) in enumerate(itens):
        X, Y = i % W * 20 * S, i // W * 38 * S
        b = boneco(im).resize((18 * S, 34 * S), 0)
        folha.alpha_composite(b, (X + 3, Y))
        d.text((X + 4, Y + 34 * S + 3), n.split("/")[-1][:15], fill="white")
    folha.convert("RGB").save(saida)


if __name__ == "__main__":
    def salva(nome, im):
        p = os.path.join(TEX, nome + ".png")
        os.makedirs(os.path.dirname(p), exist_ok=True)
        im.save(p)
    for n, im in CAM.items():
        salva("pessoas/" + n, im)
    prontos = [(n, compor(**k)) for n, k in FIXOS.items()] + [(n, compor(**k)) for n, k in (*cidadaos(), *fardados())]
    for n, im in prontos:
        salva(n, im)
    if len(sys.argv) > 1:
        previa(sys.argv[1], prontos[:60])
        previa(sys.argv[1].replace(".png", "_2.png"), prontos[60:])
    print(len(CAM), "camadas;", len(FIXOS), "personagens;", len(prontos) - len(FIXOS), "moradores da Terra")
