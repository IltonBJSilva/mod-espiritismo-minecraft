"""O curta "A Semente", 64 segundos, original: a cidade cinza, uma criança, uma semente e a vizinhança. Desenhado quadro a quadro
aqui e guardado numa folha só (16 x 24 quadros de 160 x 90, seis por segundo). A trilha está em lazer_sons.py.

Uso (na pasta do workspace):  python arte_fonte/lazer_filme.py [previa.png]
"""
import math
import os
import random
import sys

from PIL import Image, ImageDraw, ImageFont

AQUI = os.path.dirname(os.path.abspath(__file__))
SAIDA = os.path.join(AQUI, "..", "src", "main", "resources", "assets", "espiritismo_lazer", "textures", "cinema", "a_semente.png")
W, H, E, FPS, N = 160, 90, 4, 6, 384


def mix(a, b, t):
    t = max(0, min(1, t))
    return tuple(int(x + (y - x) * t) for x, y in zip(a, b))


def suave(t, a, b):
    u = max(0, min(1, (t - a) / (b - a)))
    return u * u * (3 - 2 * u)


def fonte(tam, negrito=True):
    return ImageFont.truetype("georgiab.ttf" if negrito else "georgia.ttf", tam * E)  # só para desenhar; a fonte não vai no mod


class Q:
    """Quadro com desenho em unidades de 160 x 90."""

    def __init__(self, fundo):
        self.im = Image.new("RGB", (W * E, H * E), fundo)
        self.d = ImageDraw.Draw(self.im)

    def ret(self, x, y, w, h, c, r=0):
        b = [x * E, y * E, (x + w) * E - 1, (y + h) * E - 1]
        if b[2] >= b[0] and b[3] >= b[1]:
            self.d.rounded_rectangle(b, r * E, fill=c)

    def oval(self, x, y, rx, ry, c):
        if rx > .1 and ry > .1:
            self.d.ellipse([(x - rx) * E, (y - ry) * E, (x + rx) * E, (y + ry) * E], fill=c)

    def pol(self, ps, c):
        self.d.polygon([(x * E, y * E) for x, y in ps], fill=c)

    def lin(self, ps, c, w=1.):
        self.d.line([(x * E, y * E) for x, y in ps], fill=c, width=max(1, int(w * E)), joint="curve")
        for x, y in (ps[0], ps[-1]):
            self.oval(x, y, w / 2, w / 2, c)

    def texto(self, x, y, t, tam, c, negrito=True):
        self.d.text((x * E, y * E), t, font=fonte(tam, negrito), fill=c, anchor="mm")

    def ceu(self, a, b, ate=70):
        for y in range(0, ate * E, 2):
            self.d.rectangle([0, y, W * E, y + 2], fill=mix(a, b, y / (ate * E)))


def cidade(q, cor, vivo, t, desloca=0.):
    """Duas fileiras de prédios; vivo (0 a 1) acende janelas, jardineiras e telhados."""
    r = random.Random(11)
    for camada, (base, alt, clar) in enumerate(((66, 34, .72), (70, 24, 1.))):
        x = -20 - desloca * (.4 + .6 * camada)
        while x < 185:
            w, h = r.randint(13, 22), r.randint(alt - 10, alt + 8)
            tom = r.choice(((206, 120, 92), (222, 176, 104), (120, 164, 170), (190, 132, 150), (150, 170, 120)))
            c = mix(mix(cor, (0, 0, 0), .1 * (1 - camada)), tom, vivo * clar * .85)
            q.ret(x, base - h, w, h + 4, c)
            q.ret(x - .6, base - h - 1.4, w + 1.2, 1.6, mix(c, (30, 30, 40), .35))
            for i in range(int(w // 5)):
                for j in range(int(h // 7)):
                    acesa = r.random() < .15 + .5 * vivo
                    q.ret(x + 2 + i * 5, base - h + 3 + j * 7, 2.4, 3.4, mix(mix(c, (40, 44, 56), .5), (255, 226, 140), .9 if acesa else .08))
                    if vivo > .5 and camada and r.random() < .3:
                        q.oval(x + 3.2 + i * 5, base - h + 7 + j * 7, 1.6, .8, (96, 160, 80))
            x += w + r.randint(0, 3)


def chao(q, cor, y=70):
    q.ret(0, y, W, H - y, cor)
    for k in range(9):
        q.ret(k * 20 - 4, y + 5 + (k % 3) * 4, 9, .6, mix(cor, (0, 0, 0), .16))


def gente(q, x, y, alt, roupa, pele, cabelo, passo=0., olha=1, bracos=0., cansada=False, chapeu=None, saia=False):
    """Pessoa simples: cabeça redonda, corpo e membros de traço grosso. bracos: 0 baixados, 1 erguidos."""
    k = alt / 20
    sw = math.sin(passo) * 3 * k
    q.lin([(x, y - 8 * k), (x - sw, y)], mix(roupa, (20, 20, 40), .55), 2.1 * k); q.lin([(x, y - 8 * k), (x + sw, y)], mix(roupa, (20, 20, 40), .45), 2.1 * k)
    inc = 1.6 * k * olha if cansada else 0
    q.d.rounded_rectangle([(x - 2.7 * k + inc * .5) * E, (y - 15 * k) * E, (x + 2.7 * k + inc * .5) * E, (y - 6.6 * k) * E], 2 * k * E, fill=roupa)
    if saia:
        q.pol([(x - 2.4 * k, y - 9 * k), (x + 2.4 * k, y - 9 * k), (x + 4 * k, y - 4 * k), (x - 4 * k, y - 4 * k)], roupa)
    for s in (-1, 1):
        ox, oy = x + s * 2.2 * k + inc * .6, y - 13.6 * k
        a = bracos * 2.5 + .25 + .3 * math.sin(passo) * s * (1 - bracos)
        q.lin([(ox, oy), (ox + s * math.sin(a) * 6 * k, oy + math.cos(a) * 6 * k)], mix(roupa, (255, 255, 255), .12), 1.8 * k)
        q.oval(ox + s * math.sin(a) * 6.4 * k, oy + math.cos(a) * 6.4 * k, 1.1 * k, 1.1 * k, pele)
    cx, cy = x + inc * 1.4, y - 18 * k + abs(inc) * .4
    q.oval(cx, cy, 3.4 * k, 3.6 * k, pele); q.d.pieslice([(cx - 3.6 * k) * E, (cy - 4 * k) * E, (cx + 3.6 * k) * E, (cy + 3 * k) * E], 180, 360, fill=cabelo)
    q.oval(cx + olha * 1.5 * k, cy + .5 * k, .45 * k, .6 * k, (40, 34, 40))
    if chapeu:
        q.ret(cx - 4.4 * k, cy - 2.6 * k, 8.8 * k, 1.1 * k, chapeu); q.ret(cx - 2.6 * k, cy - 5 * k, 5.2 * k, 2.8 * k, chapeu, .8 * k)
    return cx, cy


CRI = dict(roupa=(236, 176, 62), pele=(176, 116, 82), cabelo=(52, 36, 34))
VIZ = [dict(roupa=(92, 142, 204), pele=(236, 190, 160), cabelo=(120, 116, 120)), dict(roupa=(206, 92, 108), pele=(120, 78, 58), cabelo=(34, 28, 30), saia=True), dict(roupa=(112, 170, 112), pele=(214, 162, 124), cabelo=(94, 58, 36), chapeu=(226, 196, 130)),
       dict(roupa=(150, 112, 186), pele=(240, 202, 172), cabelo=(196, 192, 196), saia=True), dict(roupa=(226, 132, 72), pele=(140, 92, 66), cabelo=(30, 26, 28))]


def planta(q, x, y, g, t):
    """g: 0 semente, 1 broto, 2 muda, 3 árvore."""
    b = math.sin(t * 1.6) * .6
    if g <= 0:
        return
    if g <= 1:
        h = 7 * g
        q.lin([(x, y), (x + b * .4, y - h)], (96, 160, 78), 1.1)
        for s in (-1, 1):
            q.oval(x + s * 2.2 * g + b * .4, y - h - .2, 2.4 * g, 1.1 * g, (126, 196, 96))
        return
    h = 7 + 36 * (g - 1) / 2
    gr = .8 + 4.6 * (g - 1) / 2
    q.pol([(x - gr, y), (x + gr, y), (x + gr * .5 + b, y - h * .75), (x - gr * .5 + b, y - h * .75)], (124, 84, 58))
    r = 5 + 16 * (g - 1) / 2
    for dx, dy, k, c in ((-.8, 0, .72, (74, 138, 78)), (.8, .05, .72, (80, 146, 82)), (0, -.5, .9, (96, 166, 88)), (-.35, -.8, .55, (128, 192, 104)), (.4, -.65, .5, (118, 184, 98))):
        q.oval(x + dx * r + b * 1.4, y - h + dy * r, r * k, r * k * .82, c)
    if g > 2.6:
        rr = random.Random(5)
        for _ in range(16):
            a, d = rr.uniform(0, 6.28), rr.uniform(0, .95)
            q.oval(x + math.cos(a) * r * 1.2 * d + b * 1.4, y - h - r * .35 + math.sin(a) * r * .75 * d, 1.2, 1.2, (250, 214, 104) if rr.random() < .6 else (250, 240, 230))


def quadro(i):
    t = i / FPS
    CZ1, CZ2, CZ = (120, 126, 138), (168, 170, 174), (112, 114, 122)
    if t < 4:                                                       # cartela
        q = Q((22, 28, 48))
        for k in range(26):
            r = random.Random(k)
            q.oval(r.uniform(0, 160), r.uniform(0, 90), .4, .4, mix((22, 28, 48), (240, 226, 180), .3 + .5 * abs(math.sin(t * 1.5 + k))))
        a = suave(t, .2, 1.2) * (1 - suave(t, 3.4, 4))
        q.texto(80, 40, "A SEMENTE", 13, mix((22, 28, 48), (248, 222, 150), a)); q.texto(80, 56, "um curta do bairro", 5, mix((22, 28, 48), (196, 204, 222), a), False)
        q.oval(80, 68, 2.6 * a, 1.9 * a, (176, 116, 62))
        return q
    if t < 14:                                                      # cidade cinza: todos passam sem se ver
        u = t - 4
        q = Q(CZ1); q.ceu(CZ1, CZ2); cidade(q, CZ, 0, t, u * 1.6); chao(q, (92, 94, 102))
        for k, v in enumerate(VIZ):
            s = 1 if k % 2 else -1
            x = (30 + 34 * k + s * u * 9) % 190 - 15
            cz = {**v, "roupa": mix(v["roupa"], (104, 108, 118), .82), "pele": mix(v["pele"], (150, 146, 146), .4), "cabelo": mix(v["cabelo"], (80, 82, 90), .4)}
            gente(q, x, 81 + k % 3 * 2, 19, passo=t * 6 + k, olha=s, cansada=True, **cz)
        if u > 3:
            gente(q, 160 - (u - 3) * 12, 86, 14, passo=t * 7, olha=-1, **CRI)
        return q
    if t < 24:                                                      # de perto: encontra a semente e planta
        u = t - 14
        q = Q(CZ1); q.ceu(mix(CZ1, (150, 170, 190), u / 10), CZ2, 62)
        q.ret(0, 12, 54, 52, (128, 126, 132)); q.ret(118, 4, 50, 60, (120, 120, 128))
        for x, y in ((8, 20), (26, 20), (8, 38), (26, 38), (126, 14), (142, 14), (126, 34), (142, 34)):
            q.ret(x, y, 9, 11, (92, 96, 108))
        q.ret(0, 62, W, 28, (112, 106, 104)); q.pol([(58, 74), (104, 72), (116, 84), (50, 86)], (116, 84, 62))
        fim = suave(u, 6.2, 7.4)
        if u < 5:
            br = 4 + 1.4 * math.sin(t * 5)
            q.oval(80, 77, br, br * .6, (190, 170, 120)); q.oval(80, 77, 2.2, 1.6, (166, 104, 52)); q.oval(79.4, 76.5, .7, .5, (232, 186, 130))
        else:
            q.oval(80, 78, 6 * fim + 2, 2.2 * fim + .6, (92, 62, 44))
        x = 128 - suave(u, 0, 2.6) * 34
        baixa = suave(u, 2.8, 3.8) * (1 - suave(u, 8, 9))
        gente(q, x, 84, 34 - 8 * baixa, passo=t * 7 if u < 2.6 else 0, olha=-1, bracos=.28 + .1 * math.sin(t * 5) * baixa if baixa > .1 else 0, **CRI)
        if u > 8:
            for k in range(3):
                q.oval(76 + k * 4, 64 - (u - 8) * 3 - k, .8, .8, (250, 226, 150))
        return q
    if t < 32:                                                      # chuva: a criança protege, alguém vê
        u = t - 24
        q = Q((74, 84, 104)); q.ceu((66, 76, 98), (120, 130, 146)); cidade(q, (88, 92, 104), .08, t); chao(q, (78, 82, 94))
        q.oval(80, 80, 9, 2.6, (88, 62, 48)); planta(q, 80, 79, suave(u, 3, 8) * .35, t)
        gente(q, 90, 84, 16, olha=-1, bracos=.5, **CRI)
        gx = 160 - suave(u, 2.5, 6) * 58
        cx, cy = gente(q, gx, 85, 22, passo=t * 6 if u < 6 else 0, olha=-1, bracos=.75, **VIZ[0])
        q.d.pieslice([(gx - 25) * E, 44 * E, (gx + 11) * E, 72 * E], 180, 360, fill=(204, 74, 74)); q.lin([(gx - 7, 57), (gx - 7, 72)], (60, 50, 50), .8)
        r = random.Random(3)
        for _ in range(110):
            x, v, y0 = r.uniform(0, 175), r.uniform(60, 90), r.uniform(0, 90)
            y = (y0 + t * v) % 95
            if not (y > 58 and gx - 25 < x < gx + 9):
                q.lin([(x, y), (x - 1, y + 3.4)], (168, 186, 212), .35)
        return q
    if t < 42:                                                      # sol, broto, a cor começa a voltar
        u = t - 32
        v = suave(u, 0, 10) * .55
        q = Q((150, 190, 220)); q.ceu(mix((130, 150, 176), (124, 186, 226), u / 5), (244, 222, 180)); q.oval(128, 30 - 10 * suave(u, 0, 8), 9, 9, (255, 232, 150)); cidade(q, CZ, v, t); chao(q, mix((98, 100, 108), (150, 140, 120), v))
        q.oval(80, 80, 11, 3, (104, 72, 50)); planta(q, 80, 79, .35 + .65 * suave(u, .5, 5) + .5 * suave(u, 6, 10), t)
        gente(q, 94, 85, 16, olha=-1, bracos=.45 + .3 * suave(u, 3, 4) * abs(math.sin(t * 5)), **CRI)
        x = 30 + 34 * suave(u, 1.5, 5)
        gente(q, x, 85, 21, passo=t * 6 if u < 5 else 0, bracos=.3, **VIZ[2])
        if 5 < u < 8.4:                                             # regador
            q.ret(x + 5, 71, 6, 5, (96, 150, 190), 1); q.lin([(x + 11, 73), (x + 14.5, 71)], (96, 150, 190), 1)
            for k in range(6):
                f = (t * 2 + k / 6) % 1
                q.oval(x + 14.5 + f * 3, 71 + f * 8, .5, .8, (150, 206, 240))
        return q
    if t < 56:                                                      # a vizinhança em roda, a árvore cresce
        u = t - 42
        v = .55 + .45 * suave(u, 0, 5)
        q = Q((120, 190, 232)); q.ceu((112, 182, 232), (250, 230, 190)); q.oval(132, 18, 9, 9, (255, 234, 150))
        for k in range(3):
            x = (k * 62 + t * 2.4) % 190 - 15
            for dx, r_ in ((-6, 4), (0, 6), (6, 4)):
                q.oval(x + dx, 14 + k * 5, r_, r_ * .7, (252, 252, 250))
        cidade(q, CZ, v, t); chao(q, (150, 178, 112))
        roda = [(k / 6 * math.tau + t * .8) for k in range(6)]
        povo = VIZ + [CRI]
        ordem = sorted(range(6), key=lambda k: math.sin(roda[k]))
        chega = 1 - suave(u, 0, 3)
        def pessoa(k):
            a = roda[k]
            gente(q, 80 + math.cos(a) * (36 + 70 * chega), 80 + math.sin(a) * 6 - abs(math.sin(t * 5 + k)) * 1.6, 14 if povo[k] is CRI else 19, passo=t * 7 + k, olha=-1 if math.cos(a) > 0 else 1, bracos=.55, **povo[k])
        for k in ordem:
            if math.sin(roda[k]) < 0:
                pessoa(k)
        q.oval(80, 80, 12, 3, (116, 82, 56)); planta(q, 80, 80, 1.5 + 1.5 * suave(u, 1, 9), t)
        for k in ordem:
            if math.sin(roda[k]) >= 0:
                pessoa(k)
        return q
    u = t - 56                                                      # entardecer: a sombra da árvore, outra semente
    q = Q((250, 190, 130)); q.ceu((236, 140, 110), (255, 222, 160)); q.oval(36, 50, 12, 12, (255, 238, 176)); cidade(q, (150, 120, 120), .9, t); chao(q, (140, 158, 100))
    q.oval(84, 82, 30, 3.4, (112, 130, 84)); planta(q, 84, 80, 3, t)
    q.ret(98, 76, 20, 1.6, (140, 96, 62)); q.ret(100, 77, 1.4, 7, (110, 74, 50)); q.ret(114, 77, 1.4, 7, (110, 74, 50))
    gente(q, 104, 84, 19, bracos=.1, olha=1, **VIZ[3]); gente(q, 112, 84, 13, bracos=.4, olha=-1, **CRI)
    f = suave(u, .5, 4)
    q.oval(84 + 14 * f + 2 * math.sin(t * 3), 44 + 36 * f, 1.3, .95, (176, 116, 62))
    esc = suave(u, 4, 5.4)
    q.im = Image.blend(q.im, Image.new("RGB", q.im.size, (22, 28, 48)), .86 * esc); q.d = ImageDraw.Draw(q.im)
    if esc > 0:
        q.texto(80, 38, "Quem planta sombra", 8, mix((22, 28, 48), (248, 222, 150), esc)); q.texto(80, 50, "nem sempre senta nela.", 8, mix((22, 28, 48), (248, 222, 150), esc)); q.texto(80, 68, "FIM", 7, mix((22, 28, 48), (220, 226, 240), suave(u, 5.4, 6.4)))
    return q


if __name__ == "__main__":
    folha = Image.new("RGB", (W * 16, H * 24))
    for i in range(N):
        folha.paste(quadro(i).im.resize((W, H), Image.LANCZOS), (i % 16 * W, i // 16 * H))
    os.makedirs(os.path.dirname(SAIDA), exist_ok=True)
    if len(sys.argv) > 1:
        p = Image.new("RGB", (W * 2 * 4, H * 2 * 4))
        for k, i in enumerate((10, 30, 66, 100, 130, 160, 186, 215, 235, 262, 290, 330, 345, 355, 366, 380)):
            p.paste(folha.crop((i % 16 * W, i // 16 * H, i % 16 * W + W, i // 16 * H + H)).resize((W * 2, H * 2), Image.NEAREST), (k % 4 * W * 2, k // 4 * H * 2))
        p.save(sys.argv[1])
    folha.quantize(256, dither=Image.Dither.NONE).convert("RGB").save(SAIDA, optimize=True)
    print(os.path.getsize(SAIDA) // 1024, "KB")
