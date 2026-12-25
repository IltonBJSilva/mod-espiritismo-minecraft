"""Skins dos personagens literários ("Pelos livros") e retratos da Galeria dos Pioneiros.
Usa as mesmas camadas e a mesma função compor() de pessoas.py (não regrava as skins existentes).

Uso (na pasta do workspace):  python arte_fonte/personagens.py [previa_personagens.png]
Cores, rostos e roupas são escolha artística do mod; só os traços citados nas notas de leitura vêm dos livros
(Zenóbia de cabelos negros, Clara de cabeleira farta, Orzil muito alto, Anacleto de túnica alva, Eusébio etc.).
Os retratos da galeria são desenhos ilustrativos em sépia, não reproduções de fotografias.
"""
import os
import sys

from PIL import Image, ImageDraw

from pessoas import CAB, CAM, PELE, TEX, R, boneco, chico, compor, divaldo, fundo, kardec, paleta, pano, pinta, px, terno


def manto(c, borda=None, comprido=True):
    """Manto aberto na frente, por cima da túnica."""
    def f(im):
        pinta(im, "casaco", lambda f, x, y, w, h: None if f == "base" or f == "frente" and 1 < x < 6 else
              paleta(borda if borda and f == "frente" and x in (1, 6) else c, pano(f, x, y, w, h, 214, 3)))
        for k in ("bd2", "be2"):
            pinta(im, k, lambda f, x, y, w, h: paleta(borda if borda and y == 7 else c, pano(f, x, y, w, h, 212, 4)) if f == "topo" or f != "base" and y < 8 else None)
        if comprido:
            for k in ("pd2", "pe2"):
                pinta(im, k, lambda f, x, y, w, h: paleta(borda if borda and y == 9 else c, pano(f, x, y, w, h, 208, 5)) if f not in ("frente", "topo", "base") and y < 10 else None)
    return f


def estola(c, fio="E8D79A"):
    """Duas tiras que descem do pescoço."""
    def f(im):
        pinta(im, "casaco", lambda f, x, y, w, h: paleta(fio if y == 10 else c, 218 - y) if f == "frente" and x in (1, 2, 5, 6) and y < 11 or f == "costas" and y < 2 else None)
    return f


def cinto(c="6A4A2E", fivela="D8B45A"):
    def f(im):
        pinta(im, "casaco", lambda f, x, y, w, h: paleta(fivela if f == "frente" and x in (3, 4) else c, 214) if y == 9 and f in ("frente", "costas", "dir", "esq") else None)
    return f


def faixa(c):
    """Faixa de serviço na diagonal do peito."""
    def f(im):
        pinta(im, "casaco", lambda f, x, y, w, h: paleta(c, 222) if f == "frente" and x <= 7 and abs(x - y * 7 // 11) <= 1 or f == "costas" and abs((7 - x) - y * 7 // 11) <= 1 else None)
    return f


def batina(im, c="26242B"):
    """Batina preta com colarinho branco e fileira de botões."""
    for k in ("casaco", "bd2", "be2", "pd2", "pe2"):
        pinta(im, k, lambda f, x, y, w, h: (0, 0, 0, 0))                                     # tira o relevo da roupa de baixo
    for k in ("corpo", "pd", "pe"):
        pinta(im, k, lambda f, x, y, w, h: None if f == "base" or k != "corpo" and y > 9 else paleta(c, pano(f, x, y, w, h, 212, 2)))
    for k in ("bd", "be"):
        pinta(im, k, lambda f, x, y, w, h: paleta(c, pano(f, x, y, w, h, 210, 3)) if f == "topo" or f != "base" and y < 10 else None)
    pinta(im, "corpo", lambda f, x, y, w, h: paleta("7A7480", 214) if f == "frente" and x == 4 and y > 1 and y % 2 else None)
    pinta(im, "casaco", lambda f, x, y, w, h: paleta("F6F4EE", 224) if f == "frente" and y == 0 and x in (3, 4) else paleta(c, 226) if y == 0 and f not in ("topo", "base") else None)


def crucifixo(im):
    px(im, [(24, 40), (24, 41), (24, 42), (24, 43), (23, 41), (25, 41)], (200, 160, 80))


def cartola(c="23222A", fita="5A2A2E"):
    def f(im):
        pinta(im, "chapeu", lambda f, x, y, w, h: paleta(c, 214) if f == "topo" else paleta(fita if y == 2 else "15141A" if y == 3 else c, 212) if f not in ("base",) and y < 4 else None)
    return f


def touca(c="F4F1E8", laco="8A6A5A"):
    """Touca simples do século XIX, com laço sob o queixo."""
    def f(im):
        pinta(im, "chapeu", lambda f, x, y, w, h: paleta(c, 218 + (6 if (x + y) % 3 == 0 else -6)) if f == "topo" or f == "costas" and y < 7 or f in ("dir", "esq") and y < 7 and fundo(f, x) > 1 or f == "frente" and y == 0 else None)
        px(im, [(22, 36), (25, 36), (23, 37), (24, 37)], paleta(laco, 220))
    return f


def xale(c, barra):
    def f(im):
        pinta(im, "casaco", lambda f, x, y, w, h: paleta(barra if y == 6 - abs(int(x - 3.5)) else c, pano(f, x, y, w, h, 214, 9)) if f == "frente" and y <= 6 - abs(int(x - 3.5)) and not (y < 2 and x in (3, 4)) or f in ("costas", "dir", "esq") and y < 6 else None)
        for k in ("bd2", "be2"):
            pinta(im, k, lambda f, x, y, w, h: paleta(barra if y == 4 else c, pano(f, x, y, w, h, 212, 9)) if f == "topo" or f != "base" and y < 5 else None)
    return f


def crachá(c):
    def f(im):
        px(im, [(25, 38), (26, 38), (25, 39), (26, 39)], paleta(c, 222))
        px(im, [(25, 38)], (250, 250, 244))
    return f


def estetoscopio(im):
    px(im, [(22, 36), (22, 37), (22, 38), (25, 36), (25, 37), (25, 38), (23, 39), (24, 39), (24, 40)], (52, 58, 70))
    px(im, [(24, 41)], (206, 212, 220))


def suspensorio(c):
    def f(im):
        pinta(im, "casaco", lambda f, x, y, w, h: paleta(c, 206) if f in ("frente", "costas") and x in (1, 6) and y < 10 else None)
    return f


def flor(c):
    def f(im):
        pinta(im, "chapeu", lambda f, x, y, w, h: paleta(c, 226) if f == "esq" and (fundo(f, x), y) in ((2, 1), (3, 1), (2, 2), (3, 2)) else None)
    return f


def junta(*fs):
    def f(im):
        for g in fs:
            g(im)
    return f


def traje(**k):
    return lambda im: terno(im, **k)


P = {
    # Nosso Lar
    "irmao_paulo": R("parda", "m", 0, 1, "grisalho", "trabalho_0", "8FA3B8", "3F4C60", barba=1, rugas=True, fim=junta(manto("5B6E88", "D8C27A", False), cinto())),
    "silveira": R("clara", "m", 1, 5, "castanho", "camisa_2", "EFE6D2", "6B5A48", barba=2, fim=faixa("8CCBA6")),
    # Os Mensageiros
    "aniceto": R("morena", "m", 0, 5, "grisalho", "tunica_1", "F2EFE4", "A9B9C9", barba=3, rugas=True, iris="3E5266", fim=manto("3F5F86", "E2CF8E")),
    "vicente": R("clara", "m", 1, 6, "claro", "saude_0", "F8FAFA", "7FA7B8", iris="4B6B3A", fim=estetoscopio),
    "alfredo": R("rosada", "m", 1, 0, "branco", "tunica_0", "E9E2CF", "9C7A4C", rugas=True, barba=2, fim=junta(manto("8A5F3C", "E9D9B0"), cinto())),
    "isabel": R("parda", "f", 4, 2, "preto", "vestido_1", "8C5E7A", "F2E8E0", acessorios=(3,)),
    # Missionários da Luz
    "alexandre": R("morena", "m", 1, 7, "preto", "tunica_3", "FBFAF4", "7FA6CF", iris="2E4A66", fim=estola("6D93C4")),
    "anacleto": R("negra", "m", 0, 4, "grisalho", "tunica_0", "FFFFFF", "F0F4F8", barba=3, fim=estola("DCEBF5", "BFD6EA")),
    "manasses": R("parda", "m", 7, 9, "castanho", "estudo_1", "E8EDE4", "4C6B5C", acessorios=(0, 5)),
    # Obreiros da Vida Eterna
    "jeronimo": R("escura", "m", 0, 3, "preto", "tunica_2", "DDE7DF", "4E7A66", barba=1, fim=manto("2F5A4C", "BFE0CB", False)),
    "hipolito": R("clara", "m", 1, 4, "branco", "tunica_1", "EDE8DC", "5A4A42", rugas=True, acessorios=(0,), fim=lambda im: (batina(im, "4A3C3A"), crucifixo(im))),
    "zenobia": R("morena", "f", 4, 0, "preto", "tunica_3", "F0E9F2", "6E4A86", iris="2A1C14", fim=manto("5E3E78", "E4CF8C")),
    # No Mundo Maior
    "calderaro": R("clara", "m", 2, 9, "grisalho", "estudo_2", "E4E9EE", "3E4E66", iris="5A7A9A", fim=manto("7C8FA6", "DCE5EC", False)),
    "cipriana": R("negra", "f", 1, 8, "branco", "vestido_3", "F6E7C8", "C98A4C", rugas=True, fim=xale("E9C98A", "B8743C")),
    # Libertação
    "gubio": R("escura", "m", 1, 8, "branco", "tunica_3", "F6F1E4", "C8A45A", barba=1, rugas=True, fim=manto("C9A766", "FFF6D8")),
    "saldanha": R("palida", "m", 6, 3, "preto", "trabalho_1", "7A6E66", "4A443E", barba=0, iris="4A5A4A", fim=faixa("B9D8C4")),
    # Entre a Terra e o Céu
    "irma_clara": R("clara", "f", 5, 1, "loiro", "tunica_1", "F3F8FC", "A9CBE6", iris="3E7AA8", fim=manto("BBD8EE", "FFFFFF")),
    "blandina": R("rosada", "f", 5, 7, "castanho", "vestido_2", "F6C8D4", "FFF6F0", iris="4B6B3A", fim=flor("F2E08A")),
    "odila": R("morena", "f", 4, 6, "ruivo", "vestido_0", "6FA08C", "F0EBDC", fim=cinto("4E7A68", "F0EBDC")),
    # Nos Domínios da Mediunidade
    "aulus": R("rosada", "m", 1, 1, "grisalho", "tunica_2", "F2F2F6", "5A4E8A", barba=2, iris="3A5A8A", fim=estola("6A5CA8")),
    "raul_silva": R("morena", "m", 2, 0, "preto", "camisa_0", "F4F2EC", "4A4F5C", barba=2, acessorios=(0,), fim=traje(casaco="5A4A3C", colete="E9E2D2", lapela="46392E", gravata="3E6A5A", camisa="FAF8F2", calca="3A3632")),
    # Ação e Reação
    "druso": R("negra", "m", 0, 3, "branco", "tunica_1", "E6EAF0", "7A2E3A", barba=1, rugas=True, fim=junta(manto("6E2A36", "D9B868"), cinto("3A2A26"))),
    "silas": R("clara", "m", 5, 7, "ruivo", "trabalho_0", "D9E4C8", "5E7A4A", iris="2E6A4E", barba=0, fim=suspensorio("7A5A36")),
    "orzil": R("parda", "m", 6, 2, "preto", "trabalho_3", "6E6456", "3E3832", barba=1, fim=junta(manto("7E6A4E", None, False), cinto("33281E", "B0B4B8"))),
    # Sexo e Destino
    "irmao_felix": R("escura", "m", 1, 5, "branco", "tunica_0", "FFF9EC", "7FB0A0", barba=2, rugas=True, fim=estola("8CBCAA")),
    "moreira": R("morena", "m", 2, 1, "castanho", "saude_2", "F6F8F6", "6FAE8C", barba=3, fim=faixa("6FAE8C")),
    "damiana": R("clara", "f", 1, 9, "grisalho", "trabalho_0", "D9D2C4", "5F6E7E", rugas=True, acessorios=(1, 5)),
    "salomao": R("rosada", "m", 1, 4, "branco", "saude_0", "FDFDF8", "8A8478", barba=2, rugas=True, acessorios=(0,), fim=crachá("4E8A5A")),
    # E a Vida Continua...
    "evelina": R("clara", "f", 5, 3, "castanho", "vestido_1", "C7DCC0", "FFFFFF", iris="4A7A5A", fim=flor("FFFFFF")),
    "ernesto": R("morena", "m", 2, 5, "grisalho", "camisa_3", "B9C6D6", "4E4A44", barba=0, rugas=True, fim=traje(casaco="6E7A6A", colete="F0EBDD", lapela="59655A", camisa="FAF6EA", calca="4A463E")),
    "ribas": R("negra", "m", 1, 0, "grisalho", "saude_0", "FFFFFF", "5E7FA6", acessorios=(0,), barba=2, rugas=True, fim=crachá("5E7FA6")),
    "irmao_claudio": R("parda", "m", 7, 8, "preto", "estudo_3", "F0E6D6", "7A3E46", barba=3, acessorios=(5,)),
    # O que é o Espiritismo / O Evangelho segundo o Espiritismo (trajes de c. 1860)
    "critico": R("rosada", "m", 2, 6, "ruivo", "camisa_0", "F4F2EC", "3A2A2E", barba=2, fim=junta(traje(casaco="5A2E34", colete="C8A860", lapela="431F25", gravata="1E1A1E", borboleta=True), cartola())),
    "cetico": R("clara", "m", 0, 9, "castanho", "camisa_0", "F4F2EC", "4A4A3E", barba=0, acessorios=(0,), fim=traje(casaco="4C5A44", colete="D8D0BC", xadrez="A89C80", lapela="3A4634", gravata="7A3A2E", borboleta=True)),
    "padre": R("rosada", "m", 1, 4, "grisalho", "camisa_0", "F4F2EC", "26242B", rugas=True, fim=lambda im: (batina(im), cinto("4A3A5E", "4A3A5E")(im))),
    "senhora_discreta": R("clara", "f", 1, 2, "castanho", "vestido_3", "8A8C96", "E8E4DA", fim=junta(xale("A89E94", "6E645C"), touca())),
}

# ---------------------------------------------------------------- Galeria dos Pioneiros (retratos em sépia, 32x32)
T0 = dict(casaco="2B2B33", colete="3A3A44")
G = {
    "kardec": R("rosada", "m", 0, 4, "grisalho", "camisa_0", "F4F2EC", "2B2B33", rugas=True, fim=kardec),
    "amelie": R("rosada", "f", 2, 2, "branco", "vestido_1", "3E4A48", "F4F0E6", rugas=True, fim=touca("2A2630", "C49846")),
    "denis": R("rosada", "m", 0, 5, "castanho", "camisa_0", "F4F2EC", "2B2B33", barba=2, acessorios=(0,), fim=traje(**T0)),
    "delanne": R("clara", "m", 2, 6, "preto", "camisa_0", "F4F2EC", "2B2B33", barba=2, fim=traje(**T0, gravata="15151A", borboleta=True)),
    "bezerra": R("rosada", "m", 1, 4, "branco", "camisa_0", "F4F2EC", "2B2B33", barba=1, rugas=True, fim=traje(**T0, gravata="1A1A20")),
    "euripedes": R("morena", "m", 0, 0, "preto", "camisa_0", "F4F2EC", "2B2B33", barba=2, fim=traje(**T0, gravata="1A1A20")),
    "anália": R("morena", "f", 4, 2, "castanho", "vestido_3", "3A3640", "F4F0E6"),
    "cairbar": R("rosada", "m", 1, 1, "grisalho", "camisa_0", "F4F2EC", "2B2B33", barba=2, fim=traje(casaco="54545C", colete="6A6A72", gravata="1A1A20")),
    "batuira": R("rosada", "m", 0, 3, "branco", "camisa_0", "F4F2EC", "2B2B33", barba=1, rugas=True, fim=traje(casaco="4A4038", colete="5E5248")),
    "yvonne": R("clara", "f", 1, 9, "grisalho", "vestido_1", "8A8C96", "F4F0E6", acessorios=(0,), rugas=True),
    "chico": R("morena", "m", 1, 6, "preto", "camisa_0", "EBD5D6", "6F7480", fim=chico, rugas=True),
    "divaldo": R("rosada", "m", 1, 6, "grisalho", "camisa_0", "FFFFFF", "B3A383", rugas=True, fim=divaldo),
    "nilson": R("morena", "m", 1, 5, "grisalho", "camisa_1", "E8E4DA", "5A5650", rugas=True, acessorios=(0,)),
    "teles": R("parda", "m", 0, 1, "preto", "camisa_0", "F4F2EC", "2B2B33", barba=3, fim=traje(**T0, gravata="15151A", borboleta=True)),
    "zilda": R("morena", "f", 4, 2, "grisalho", "vestido_0", "6A5A62", "F4F0E6", acessorios=(0,)),
}
G = {k.replace("á", "a"): v for k, v in G.items()}


def retrato(k):
    """Busto em sépia sobre fundo oval, com moldura de madeira dourada (32x32)."""
    busto = boneco(k).crop((0, 0, 18, 34))
    caixa = busto.getbbox()
    busto = busto.crop((caixa[0], caixa[1], caixa[2], caixa[1] + 16))
    busto = busto.resize((busto.width * 3 // 2, 24), 0)
    im = Image.new("RGBA", (32, 32), (92, 62, 34, 255))
    d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 31, 31), outline=(58, 36, 20))
    d.rectangle((1, 1, 30, 30), outline=(196, 152, 78))
    d.rectangle((2, 2, 29, 29), outline=(128, 86, 44))
    d.rectangle((3, 3, 28, 28), fill=(98, 78, 54))
    d.ellipse((4, 3, 27, 30), fill=(134, 112, 80))
    fundo_ = im.copy()
    im.alpha_composite(busto, (16 - busto.width // 2, 5))
    for y in range(32):
        for x in range(32):
            if 3 <= x <= 28 and 3 <= y <= 28:
                r, g, b, _ = im.getpixel((x, y))
                if (r, g, b) == fundo_.getpixel((x, y))[:3]:
                    continue
                m = max(0, min(255, (r * .32 + g * .54 + b * .14 - 118) * 1.45 + 118))
                im.putpixel((x, y), (min(255, int(30 + m * .88)), min(255, int(20 + m * .78)), min(255, int(10 + m * .6)), 255))
            else:
                im.putpixel((x, y), fundo_.getpixel((x, y)))
    return im


def previa(saida, itens, retratos):
    S, W = 7, 9
    cw, ch = 40 * S, 41 * S
    alto = -(-len(itens) // W) * ch
    folha = Image.new("RGB", (W * cw, alto + 180), (104, 116, 124))
    d = ImageDraw.Draw(folha)
    for i, (n, im) in enumerate(itens):
        X, Y = i % W * cw, i // W * ch
        for j, costas in enumerate((False, True)):
            b = boneco(im, costas)
            b = b.resize((b.width * S, b.height * S), 0)
            folha.paste(b, (X + 6 + j * 19 * S, Y + 4), b)
        d.text((X + 10, Y + ch - 16), n, fill="white", font_size=15)
    for i, (n, im) in enumerate(retratos):
        b = im.resize((128, 128), 0)
        folha.paste(b, (10 + i * 166, alto + 14))
        d.text((12 + i * 166, alto + 148), n, fill="white", font_size=15)
    folha.save(saida)


if __name__ == "__main__":
    prontos = [(n, compor(**k)) for n, k in P.items()]
    retratos = [(n, retrato(compor(**k))) for n, k in G.items()]
    for pasta, l in (("personagens", prontos), ("block/galeria", retratos)):
        os.makedirs(os.path.join(TEX, pasta), exist_ok=True)
        for n, im in l:
            im.save(os.path.join(TEX, pasta, n + ".png"))
    if len(sys.argv) > 1:
        previa(sys.argv[1], prontos, retratos)
    print(len(prontos), "personagens;", len(retratos), "retratos")
