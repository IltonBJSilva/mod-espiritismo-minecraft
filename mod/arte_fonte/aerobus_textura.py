"""Aeróbus de Nosso Lar: geometria, texturas e prévia do modelo 3D.

Uso (na pasta do workspace):  python arte_fonte/aerobus_textura.py [previa.png]

Fonte única do modelo: este script calcula as peças do casco (chapas curvas), pinta as texturas pela POSIÇÃO 3D de cada
ponto (assim faixas e janelas continuam de uma chapa para a outra) e escreve:
  textures/entity/aerobus.png        casco, estofado e bancos (janelas recortadas)
  textures/entity/aerobus_vidro.png  vidros translúcidos
  textures/entity/aerobus_luz.png    partes que brilham (passada emissiva)
  colonia/client/AerobusModel.java   LayerDefinitions com as mesmas peças
Unidades: 1 = 1/16 de bloco; y para cima, proa para -z, origem embaixo, no meio.
Referência: Nosso Lar, cap. 10 (grande comprimento, suspenso, muitas antenas na tolda). Desenho próprio.
"""
import os
import sys
from math import asin, atan2, ceil, cos, radians, sin

import numpy as np
from PIL import Image, ImageDraw, ImageFont

AQUI = os.path.dirname(os.path.abspath(__file__))
RAIZ = os.path.join(AQUI, "..", "src", "main")
TEX = os.path.join(RAIZ, "resources", "assets", "mod_espiritismo_minecraft", "textures", "entity")
JAVA = os.path.join(RAIZ, "java", "net", "mcreator", "modespiritismominecraft", "espiritismo", "colonia", "client", "AerobusModel.java")
LARG, ALT, RES = 512, 256, 2  # tamanho lógico da textura e pixels por unidade

# ------------------------------------------------------------------ Forma
CY = 27.0
MEIO = 70.0          # metade do trecho reto
MODULO = 28.0        # um módulo = uma janela
LADO = [(8, -22), (18, -19.5), (24.5, -14), (27, -7), (25.6, 11), (20.5, 17.8), (11, 21.6)]
SECAO = LADO + [(-x, y) for x, y in reversed(LADO)]
N = len(SECAO)
# proa e popa: (distância do trecho reto, escala x, escala y, descida do centro)
PONTAS = [(0, 1, 1, 0), (11, .965, .965, -.2), (21, .87, .86, -.9), (29, .70, .68, -2.0), (35, .46, .43, -3.0), (38, .20, .19, -3.6)]

# prata-azulada clara
PEROLA, SOMBRA = np.array((218, 229, 238.)), np.array((160, 180, 198.))
COSTELA = np.array((142, 160, 176.))
AGUA, OURO = np.array((112, 190, 200.)), np.array((214, 190, 128.))
BEGE, BEGE2 = np.array((238, 230, 214.)), np.array((210, 196, 172.))


class Peca:
    def __init__(self, nome, a, tam, pos=(0, 0, 0), rot=(0, 0, 0), espelho=False, pintura=None, slot=None):
        self.nome, self.a, self.tam, self.pos, self.rot, self.espelho = nome, a, tam, pos, rot, espelho
        self.pintura, self.slot = pintura, slot or nome
        self.uv = self.corte = None

    def matriz(self):
        x, y, z = self.rot
        rx = np.array([[1, 0, 0], [0, cos(x), -sin(x)], [0, sin(x), cos(x)]])
        ry = np.array([[cos(y), 0, sin(y)], [0, 1, 0], [-sin(y), 0, cos(y)]])
        rz = np.array([[cos(z), -sin(z), 0], [sin(z), cos(z), 0], [0, 0, 1]])
        return rz @ ry @ rx

    def faces(self):
        """Igual a ModelPart.Cube: (nome, 4 vértices, u0, v0, u1, v1); o vértice 0 fica em (u1, v0)."""
        (x0, y0, z0), (w, h, d) = self.a, self.tam
        x1, y1, z1 = x0 + w, y0 + h, z0 + d
        if self.espelho:
            x0, x1 = x1, x0
        t0, t1, t2, t3 = (x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0)
        l0, l1, l2, l3 = (x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1)
        u, v = self.uv
        a, b, c, e, f = u + d, u + d + w, u + d + w + w, u + d + w + d, u + d + w + d + w
        p, q = v + d, v + d + h
        return [("baixo", (l1, l0, t0, t1), a, v, b, p), ("cima", (t2, t3, l3, l2), b, p, c, v), ("oeste", (t0, l0, l3, t3), u, p, a, q),
                ("norte", (t1, t0, t3, t2), a, p, b, q), ("leste", (l1, t1, t2, l2), b, p, e, q), ("sul", (l0, l1, l2, l3), e, p, f, q)]


PECAS = []


def meio(v):
    return ceil(v * 2 - 1e-6) / 2


def chapa(nome, cantos, slot, espelho, pintura):
    """Chapa de 1 de espessura cuja face de fora passa pelos cantos (p0,p1 num anel; q0,q1 no seguinte, em +z)."""
    p0, p1, q0, q1 = (np.array(c, float) for c in cantos)
    longo = (q0 + q1) / 2 - (p0 + p1) / 2
    d = np.linalg.norm(longo)
    z = longo / d
    borda = (p1 - p0) + (q1 - q0)
    borda = borda - z * (borda @ z)
    x = -borda / np.linalg.norm(borda)
    y = np.cross(z, x)                       # normal para fora
    w = meio(max(np.linalg.norm(p1 - p0), np.linalg.norm(q1 - q0)))
    d = meio(d)
    r = np.stack([x, y, z], 1)
    rot = (atan2(r[2, 1], r[2, 2]), -asin(max(-1, min(1, r[2, 0]))), atan2(r[1, 0], r[0, 0]))
    c = (p0 + p1 + q0 + q1) / 4
    assert y @ (c - np.array((0, CY, c[2]))) > 0, nome
    PECAS.append(Peca(nome, (-w / 2, -1, -d / 2), (w, 1, d), tuple(c), rot, espelho, pintura, slot))
    # a caixa é retangular; na proa e na popa a textura recorta o trapézio exato, sem quinas sobrando
    k = PECAS[-1].corte = [((q - c) @ x, (q - c) @ z) for q in (p0, p1, q1, q0)]
    area = sum(k[i][0] * k[(i + 1) % 4][1] - k[(i + 1) % 4][0] * k[i][1] for i in range(4))
    PECAS[-1].giro = -area


def anel(z, ex=1, ey=1, desce=0):
    return [(x * ex, CY + desce + y * ey, z) for x, y in SECAO]


def par(i):
    """Chapa do lado direito com a mesma textura (a i do lado esquerdo é o espelho dela)."""
    return min(i, (2 * len(LADO) - 2 - i) % N)


# ------------------------------------------------------------------ Pintura (por posição)
def ruido(p):
    return (np.sin(p[0] * 12.9 + p[1] * 78.2 + p[2] * 37.7) * 43758.5) % 1


def oval(z, y, z0, y0, a, b, n=2.4):
    return (abs((z - z0) / a) ** n + abs((y - y0) / b) ** n) ** (1 / n)


def modulo_z(z):
    return (z + MODULO / 2) % MODULO - MODULO / 2


def porta(p):
    return abs(p[2]) < MODULO / 2 and abs(p[0]) > 12


def janela(p):
    """<1 dentro do vidro; 1..1.2 aro."""
    x, y, z = p
    if abs(z) <= MEIO:
        if y < 18.6 or abs(x) < 10.4:
            return 9
        if porta(p):
            return oval(z, y, 0, 31.5, 7.2, 8.2, 4) if y < 42 else 9
        # vidro quase contínuo até o teto; entre um módulo e outro, uma costela curva
        return oval(modulo_z(z), y, 0, 33.2, 12.7, 13.4, 5)
    if z < 0:  # para-brisa panorâmico da proa
        k = -z - MEIO
        if y > 24.5 and k > 5:
            lim = oval(k, y, 19, 35, 13.5, 11, 2.6)
            return lim if abs(x) > .9 else max(lim, 1.05)
        return 9
    k = z - MEIO  # óculo da popa
    if abs(x) > 8:
        return oval(k, y, 11, 31, 6.5, 6.3)
    return 9


def casco(p, n, fora):
    """Devolve (base, vidro, luz); cada um RGBA ou None."""
    x, y, z = p
    j = janela(p)
    if j < 1:
        if not fora:
            return None, None, None
        r = (z * .8 + y) % 13
        brilho = 34 if 2 < r < 4.2 else 16 if 5 < r < 6 else 0
        claro = np.array((176, 220, 236.)) + brilho * .8
        return None, (*claro, 74 + brilho * 1.6 + (26 if j > .88 else 0)), None
    if not fora:
        c = BEGE * (1 - .10 * max(0, -n[1]))
        zm = modulo_z(z)
        if j < 1.13:
            c = COSTELA * 1.2
        elif min(abs(zm - 14), abs(zm + 14)) < .5:
            c = BEGE2 * .96
        elif abs(y % 7 - 3.5) < .26 and y > 12:
            c = BEGE * .92
        if y > 47.4 and abs(x) < 2.6 and abs(z) < MEIO + 4:
            return (255, 246, 222, 255), None, (255, 240, 205, 235)
        return (*c, 255), None, None
    luz = .5 + .5 * (y - 5) / 44
    c = SOMBRA + (PEROLA - SOMBRA) * min(1, .25 + luz * .95)
    if j < 1.075:
        return (*COSTELA, 255), None, None
    if j < 1.13:
        return (*COSTELA * 1.16, 255), None, None
    ponta = max(0, abs(z) - MEIO)
    alto = 18.2 - ponta * .05
    if alto - 1.6 < y < alto and abs(z) < MEIO + 30:
        c = AGUA
    elif alto - 2.6 < y <= alto - 1.6 and abs(z) < MEIO + 30:
        c = OURO
    elif y < alto - 2.6:
        c = SOMBRA * (.80 + .012 * y) + 18
        if abs(y - 10.5) < .8 and abs(z) < MEIO + 24:
            return (176, 226, 246, 255), None, (120, 205, 255, 230)
    if y > 45.8:
        c = c * .985
        if abs(abs(x) - 9.6) < .5 and abs(z) < MEIO + 14:
            c = AGUA * 1.05
    if porta(p) and y > alto:
        q = oval(z, y, 0, 26, 9.4, 15.6, 5)
        if .955 < q < 1.03:
            c = np.array((158, 178, 190.))
        elif q < .955:
            c = c * 1.01
            if abs(abs(z) - 7.2) < .6 and abs(y - 23.5) < 1.6:
                return (*OURO, 255), None, None
    elif abs(z) <= MEIO + .5 and min(abs(modulo_z(z) - 14), abs(modulo_z(z) + 14)) < .3:
        c = c * .90
    if z < -MEIO - 26 and abs(y - 20.5) < 2.1 and 5 < abs(x) < 17:
        return (255, 252, 238, 255), None, (255, 250, 226, 255)      # faróis
    if z > MEIO + 26 and abs(y - 20.5) < 1.6 and 5 < abs(x) < 17:
        return (255, 206, 160, 255), None, (255, 186, 130, 220)      # lanternas mornas
    c = c + (ruido((round(x * 2), round(y * 2), round(z * 2))) - .5) * 3
    return (*np.clip(c, 0, 255), 255), None, None


def grao(p):
    return ruido((round(p[0] * 2), round(p[1] * 2), round(p[2] * 2))) - .5


def liso(cor, var=3, luz=None):
    def f(p, n, fora):
        return (*np.clip(np.array(cor, float) + grao(p) * var * 2, 0, 255), 255), None, luz
    return f


def almofada(p, n, fora):
    c = BEGE2 if abs(p[0] % 7 - 3.5) < .26 and abs(n[1]) + abs(n[2]) > .6 else BEGE
    return (*np.clip(c * (.90 + .08 * max(0, n[1])) + grao(p) * 5, 0, 255), 255), None, None


def tapete(p, n, fora):
    c = OURO if 4.5 < abs(p[0]) < 5.2 else np.array((146, 180, 192.)) if abs(p[0]) < 5 else np.array((170, 194, 200.))
    return (*np.clip(c + grao(p) * 8, 0, 255), 255), None, None


def painel(p, n, fora):
    if n[1] > .4 and .8 < p[0] % 4 < 3 and .8 < p[2] % 3 < 2.2:
        return (150, 224, 236, 255), None, (130, 222, 245, 230)
    return (*PEROLA * .96, 255), None, None


# ------------------------------------------------------------------ Montagem
def nome_ok(s):
    return s.replace("-", "e").replace(".", "_")


def montar():
    for m in range(5):  # trecho reto: cinco módulos iguais (o do meio tem as portas)
        z0 = -MEIO + m * MODULO
        a, b = anel(z0), anel(z0 + MODULO)
        grupo = "porta" if m == 2 else "corpo"
        for i in range(N):
            k = (i + 1) % N
            chapa(f"{grupo}{m}_{i}", (a[i], a[k], b[i], b[k]), f"{grupo}_{par(i)}", par(i) != i, casco)
    for s in (-1, 1):
        nome = "proa" if s < 0 else "popa"
        for r in range(len(PONTAS) - 1):
            (k0, x0, y0, d0), (k1, x1, y1, d1) = PONTAS[r], PONTAS[r + 1]
            a, b = anel(s * (MEIO + k0), x0, y0, d0), anel(s * (MEIO + k1), x1, y1, d1)
            if s < 0:
                a, b = b, a
            for i in range(N):
                k = (i + 1) % N
                chapa(f"{nome}{r}_{i}", (a[i], a[k], b[i], b[k]), f"{nome}{r}_{par(i)}", par(i) != i, casco)
        k, _, _, de = PONTAS[-1]
        z = s * (MEIO + k)
        PECAS.append(Peca(f"{nome}_bico", (-4.5, CY + de - 3.5, z - .8 if s < 0 else z - .2), (9, 7, 1), pintura=liso(PEROLA * .97)))
        PECAS.append(Peca(f"{nome}_bico2", (-2.5, CY + de - 2, z - 1.5 if s < 0 else z + .5), (5, 4, 1), pintura=liso((206, 236, 246), luz=(150, 220, 255, 220) if s < 0 else (255, 190, 140, 200))))

    # quilha luminosa: três flutuadores que brilham em azul suave
    azul, casca = liso((190, 232, 250), luz=(110, 200, 255, 215)), liso(SOMBRA * .92)
    for i in range(4):  # peças longas em trechos iguais, para a textura caber
        PECAS.append(Peca(f"quilha{i}", (-6, 3.2, -62 + i * 31), (12, 2.5, 31), pintura=casca, slot="quilha"))
        PECAS.append(Peca(f"carena{i}", (-5, 48.2, -56 + i * 28), (10, 1.5, 28), pintura=liso(PEROLA * .97), slot="carena"))
        PECAS.append(Peca(f"carenab{i}", (-3, 49.4, -50 + i * 25), (6, 1, 25), pintura=liso(AGUA), slot="carenab"))
    for i, z in enumerate((-46, 0, 46)):
        PECAS.append(Peca(f"flut{i}", (-9, 2, z - 15), (18, 3, 30), pintura=casca, slot="flut"))
        PECAS.append(Peca(f"flutb{i}", (-7, 2.02, z - 18), (14, 3, 36), pintura=casca, slot="flutb"))
        PECAS.append(Peca(f"brilho{i}", (-6.5, 1.2, z - 12.5), (13, 1, 25), pintura=azul, slot="brilho"))
        PECAS.append(Peca(f"brilhob{i}", (-4.5, 1.22, z - 15), (9, 1, 30), pintura=azul, slot="brilhob"))

    # tolda: carenagem e muitas antenas
    haste, ponta = liso((196, 206, 212)), liso((214, 242, 255), luz=(170, 226, 255, 255))
    for i, h in enumerate([7, 11, 9, 14, 9, 11, 7]):
        z = -45 + i * 15
        PECAS.append(Peca(f"ant{i}", (-.5, 50, z - .5), (1, h, 1), pintura=haste, slot=f"ant{h}"))
        PECAS.append(Peca(f"antp{i}", (-1, 50 + h, z - 1), (2, 2, 2), pintura=ponta, slot="antp"))
        PECAS.append(Peca(f"antc{i}", (-3, 50 + h * .62, z - .25), (6, .5, .5), pintura=liso(OURO), slot="antc"))
    for lado in (-1, 1):
        for i in range(6):
            z, h = -37.5 + i * 15, 6 if i % 2 else 8
            PECAS.append(Peca(nome_ok(f"antl{lado}_{i}"), (-.5, 0, -.5), (1, h, 1), (lado * 9, 48, z), (0, 0, -lado * .32), pintura=haste, slot=f"antl{h}"))
            PECAS.append(Peca(nome_ok(f"antlp{lado}_{i}"), (-.75, h, -.75), (1.5, 1.5, 1.5), (lado * 9, 48, z), (0, 0, -lado * .32), pintura=ponta, slot="antlp"))

    # interior: piso, quatro fileiras de dois bancos, painel e corrimãos
    for i in range(6):
        PECAS.append(Peca(f"piso{i}", (-20, 9, -84 + i * 28), (40, 1, 28), pintura=tapete, slot="piso"))
    for r, z in enumerate((-56, -28, 28, 56)):
        for lado in (-1, 1):
            t = f"{r}{'e' if lado < 0 else 'd'}"
            PECAS.append(Peca(f"pe{t}", (13 * lado - 5, 10, z - 3), (10, 3, 7), pintura=liso(BEGE2 * .8), slot="pe"))
            PECAS.append(Peca(f"assento{t}", (13 * lado - 7, 13, z - 6), (14, 4, 12), pintura=almofada, slot="assento"))
            # bancos frente a frente: a 1ª e a 3ª fileiras olham para trás (o mesmo em AerobusEntity.olhaParaTras)
            v = -1 if r % 2 == 0 else 1
            PECAS.append(Peca(f"encosto{t}", (-7, 0, 0 if v > 0 else -3), (14, 10, 3), (13 * lado, 15, z + 5 * v), (.16 * v, 0, 0), pintura=almofada, slot="encosto"))
            PECAS.append(Peca(f"cabeca{t}", (-5, 10, .2 if v > 0 else -2.7), (10, 3, 2.5), (13 * lado, 15, z + 5 * v), (.16 * v, 0, 0), pintura=liso(PEROLA * .97), slot="cabeca"))
            PECAS.append(Peca(f"braco{t}", (6.2 * lado - .75, 18, z - 5), (1.5, 1.5, 10), pintura=liso(OURO), slot="braco"))
    PECAS.append(Peca("console", (-12, 10, -88), (24, 9, 5), pintura=liso(PEROLA * .95)))
    PECAS.append(Peca("consolet", (-11, 0, 0), (22, 1, 7), (0, 18.6, -88), (.5, 0, 0), pintura=painel))
    for lado in (-1, 1):
        for z in (-12.5, 12.5):
            PECAS.append(Peca(nome_ok(f"mastro{lado}{z}"), (lado * 17 - .5, 10, z - .5), (1, 36, 1), pintura=liso(OURO), slot="mastro"))


def tamanho_uv(p):
    w, h, d = p.tam
    return ceil(2 * (w + d)), ceil(h + d)


def embalar():
    slots = {}
    for p in PECAS:
        slots.setdefault(p.slot, p)
        assert slots[p.slot].tam == p.tam, (p.slot, p.tam, slots[p.slot].tam)
    x = y = linha = 0
    lugar = {}
    for s, p in sorted(slots.items(), key=lambda e: (-tamanho_uv(e[1])[1], -tamanho_uv(e[1])[0])):
        w, h = tamanho_uv(p)
        if x + w > LARG:
            x, y, linha = 0, y + linha, 0
        lugar[s] = (x, y)
        linha = max(linha, h)
        x += w
    assert y + linha <= ALT, ("não coube", y + linha)
    for p in PECAS:
        p.uv = lugar[p.slot]
    return slots, y + linha


def recortado(p, pt):
    """O ponto fica fora do trapézio da chapa?"""
    if p.corte is None:
        return False
    a = p.matriz().T @ (pt - np.array(p.pos))
    s = 0
    for i in range(4):
        (x0, z0), (x1, z1) = p.corte[i], p.corte[(i + 1) % 4]
        d = ((x1 - x0) * (a[2] - z0) - (z1 - z0) * (a[0] - x0)) / np.hypot(x1 - x0, z1 - z0)
        s = max(s, d) if p.giro > 0 else max(s, -d)
    return s > .4


def quad(p):
    """Faces com vértices no espaço do modelo."""
    m, o = p.matriz(), np.array(p.pos, float)
    for nome, vs, u0, v0, u1, v1 in p.faces():
        yield nome, [m @ np.array(v, float) + o for v in vs], u0, v0, u1, v1


def pintar(slots):
    camadas = [np.zeros((ALT * RES, LARG * RES, 4)) for _ in range(3)]
    tem = {}
    normais = {"baixo": (0, -1, 0), "cima": (0, 1, 0), "oeste": (-1, 0, 0), "leste": (1, 0, 0), "norte": (0, 0, -1), "sul": (0, 0, 1)}
    for s, p in slots.items():
        m = p.matriz()
        usa = [True, False, False]
        for nome, vs, u0, v0, u1, v1 in quad(p):
            nw = m @ np.array(normais[nome], float)
            a0, a1, b0, b1 = min(u0, u1), max(u0, u1), min(v0, v1), max(v0, v1)
            for ty in range(int(b0 * RES), ceil(b1 * RES - 1e-6)):
                for tx in range(int(a0 * RES), ceil(a1 * RES - 1e-6)):
                    fu = min(max(((tx + .5) / RES - u0) / (u1 - u0), 0), 1)
                    fv = min(max(((ty + .5) / RES - v0) / (v1 - v0), 0), 1)
                    # vértice 0 = (u1, v0), 1 = (u0, v0), 2 = (u0, v1), 3 = (u1, v1)
                    pt = (vs[1] * (1 - fu) + vs[0] * fu) * (1 - fv) + (vs[2] * (1 - fu) + vs[3] * fu) * fv
                    if recortado(p, pt):
                        continue
                    for c, val in enumerate(p.pintura(pt, nw, nome != "baixo")):
                        camadas[c][ty, tx] = val if val is not None else 0
                        usa[c] |= val is not None
        tem[s] = usa
    return camadas, tem


# ------------------------------------------------------------------ Java
def java(tem):
    def f(v):
        s = f"{v:.4f}".rstrip("0").rstrip(".")
        return ("0" if s in ("-0", "") else s) + "F"

    def corpo(c):
        r = []
        for p in PECAS:
            if tem[p.slot][c]:
                n = ", ".join(f(v) for v in (*p.a, *p.tam, *p.pos, *p.rot))
                r.append(f'\t\tp(r, "{p.nome}", {p.uv[0]}, {p.uv[1]}, {"true" if p.espelho else "false"}, {n});')
        return "\n".join(r)
    camada = "\n".join(f"""
	public static LayerDefinition {nome}() {{
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
{corpo(c)}
		return LayerDefinition.create(m, {LARG}, {ALT});
	}}""" for c, nome in enumerate(("casco", "vidro", "luz")))
    txt = f'''package net.mcreator.modespiritismominecraft.espiritismo.colonia.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Modelo do aeróbus. ARQUIVO GERADO por {{@code arte_fonte/aerobus_textura.py}} (mude lá e rode o script de novo).
 * y para cima, proa para -z, origem embaixo do casco. Três camadas com a mesma geometria: casco, vidros e luzes.
 */
public final class AerobusModel extends EntityModel<AerobusRenderer.Estado> {{
	public AerobusModel(ModelPart raiz) {{
		super(raiz);
	}}

	private static void p(PartDefinition r, String nome, int u, int v, boolean espelho, float x, float y, float z, float w, float h, float d, float px, float py, float pz, float rx,
			float ry, float rz) {{
		r.addOrReplaceChild(nome, CubeListBuilder.create().texOffs(u, v).mirror(espelho).addBox(x, y, z, w, h, d), PartPose.offsetAndRotation(px, py, pz, rx, ry, rz));
	}}
{camada}
}}
'''
    os.makedirs(os.path.dirname(JAVA), exist_ok=True)
    with open(JAVA, "w", encoding="utf-8", newline="\n") as a:
        a.write(txt)


# ------------------------------------------------------------------ Prévia (desenho simples, sem abrir o jogo)
def ver(camadas, tem, W, H, olho, alvo, campo):
    olho, alvo = np.array(olho, float), np.array(alvo, float)
    fz = (alvo - olho) / np.linalg.norm(alvo - olho)
    fx = np.cross(fz, (0, 1, 0))
    fx /= np.linalg.norm(fx)
    fy = np.cross(fx, fz)
    foco = W / 2 / np.tan(radians(campo) / 2)
    g = np.linspace(0, 1, H)[:, None, None]
    cor = np.ones((H, W, 1)) * (np.array((150, 186, 214.)) * (1 - g) + np.array((206, 220, 214.)) * g)
    zb = np.full((H, W), 1e9)
    sol = np.array((-.35, .85, -.4)) / np.linalg.norm((.35, .85, .4))
    for camada in range(3):
        img, frag = camadas[camada], []
        for p in PECAS:
            if not tem[p.slot][camada]:
                continue
            for nome, vs, u0, v0, u1, v1 in quad(p):
                prof = (np.array(vs) - olho) @ fz
                if prof.max() < 2:
                    continue
                passo = foco / max(5, prof.min())
                nu = int(min(1600, max(2, np.linalg.norm(vs[0] - vs[1]) * passo * 1.5)))
                nv = int(min(1600, max(2, np.linalg.norm(vs[1] - vs[2]) * passo * 1.5)))
                a, b = np.meshgrid((np.arange(nu) + .5) / nu, (np.arange(nv) + .5) / nv)
                tx = np.clip(((u0 + (u1 - u0) * a) * RES).astype(int), 0, LARG * RES - 1)
                ty = np.clip(((v0 + (v1 - v0) * b) * RES).astype(int), 0, ALT * RES - 1)
                c = img[ty, tx]
                a, b = a[..., None], b[..., None]
                q = (vs[1] * (1 - a) + vs[0] * a) * (1 - b) + (vs[2] * (1 - a) + vs[3] * a) * b - olho
                z = q @ fz
                zz = np.where(z > 1.5, z, 1)
                sx, sy = (W / 2 + (q @ fx) / zz * foco).astype(int), (H / 2 - (q @ fy) / zz * foco).astype(int)
                ok = (c[..., 3] > 25) & (z > 1.5) & (sx >= 0) & (sx < W) & (sy >= 0) & (sy < H)
                if not ok.any():
                    continue
                nn = np.cross(vs[0] - vs[1], vs[2] - vs[1])
                nn = nn / (np.linalg.norm(nn) + 1e-9)
                if nn @ (olho - np.array(vs).mean(0)) < 0:
                    nn = -nn
                luz = .62 + .38 * max(0, nn @ sol) if camada < 2 else 1
                frag.append((sx[ok], sy[ok], z[ok], c[ok] * (luz, luz, luz, 1)))
        if not frag:
            continue
        sx, sy, z, c = (np.concatenate([f[i] for f in frag]) for i in range(4))
        if camada == 0:
            o = np.argsort(-z)
            cor[sy[o], sx[o]] = c[o, :3]
            np.minimum.at(zb, (sy, sx), z)
            continue
        v = z <= zb[sy, sx] + .4
        sx, sy, z, c = sx[v], sy[v], z[v], c[v]
        frente = np.full((H, W), 1e9)
        for _ in range(3):  # de trás para a frente, até três camadas
            m = z < frente[sy, sx] - 1.5
            if not m.any():
                break
            longe = np.full((H, W), -1e9)
            np.maximum.at(longe, (sy[m], sx[m]), z[m])
            k = m & (z >= longe[sy, sx] - .01)
            acum = np.zeros((H, W, 4))
            acum[sy[k], sx[k]] = c[k]
            al = acum[..., 3:] / 255
            cor = cor * (1 - al) + acum[..., :3] * al
            frente = np.where(longe > -1e8, longe, -1e9)
    return Image.fromarray(np.clip(cor, 0, 255).astype(np.uint8))


def previa(camadas, tem, saida):
    vistas = [("três quartos, proa", (-190, 105, -230), (0, 28, -6), 38), ("lado", (-330, 34, 0), (0, 30, 0), 38),
              ("popa, por cima", (170, 150, 230), (0, 26, 4), 38), ("por baixo (quem espera na estação)", (-120, -62, -170), (0, 24, 0), 50),
              ("frente", (0, 40, -300), (0, 30, 0), 26), ("dentro, sentado no último banco", (-13, 33, 52), (-6, 30, -40), 80)]
    folha = Image.new("RGB", (1800, 442 * 3), (40, 48, 56))
    d = ImageDraw.Draw(folha)
    fonte = ImageFont.truetype("arial.ttf", 14)  # a fonte padrão não tem acentos
    for i, (nome, o, a, c) in enumerate(vistas):
        x, y = i % 2 * 900, i // 2 * 442
        folha.paste(ver(camadas, tem, 896, 418, o, a, c), (x, y + 22))
        d.text((x + 8, y + 3), nome, fill=(235, 235, 235), font=fonte)
    folha.save(saida)


if __name__ == "__main__":
    montar()
    slots, uso = embalar()
    camadas, tem = pintar(slots)
    os.makedirs(TEX, exist_ok=True)
    for nome, c in zip(("aerobus", "aerobus_vidro", "aerobus_luz"), camadas):
        Image.fromarray(np.clip(c, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(TEX, nome + ".png"), optimize=True)
    java(tem)
    print(len(PECAS), "peças;", len(slots), "áreas de textura; altura usada", uso, "de", ALT)
    if len(sys.argv) > 1:
        previa(camadas, tem, sys.argv[1])
