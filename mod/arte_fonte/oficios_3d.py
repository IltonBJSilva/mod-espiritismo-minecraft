"""Ofícios, celular e bairro em 3D: ferramentas de trabalho, celular, jornal, barracas de atendimento, banca, placa de obra e o que se
cuida na rua (canteiro seco, lixo, material de construção). Gera texturas, modelos, blockstates, itens, loot, receitas e traduções.

Uso (na pasta do workspace):  python arte_fonte/oficios_3d.py [previa.png]
A frente dos blocos é o NORTE. As barracas têm três blocos de largura num bloco só (de -16 a 32).
"""
import json
import os
import sys

from PIL import Image, ImageDraw, ImageFont

import modelos_3d as base
from modelos_3d import A, NS, M, material, mult, salvar, canelado, trama
from cidade_3d import mostra, TX, R, D, TUDO

BL = {}
for n, cor, v, d in [("cel_corpo", (38, 42, 52), 2, None), ("cel_borda", (120, 132, 150), 3, None), ("couro_maleta", (214, 96, 62), 4, None), ("couro_escuro", (112, 62, 40), 4, None), ("regador_verde", (74, 150, 120), 4, None),
                     ("camera_preta", (44, 46, 52), 3, None), ("camera_prata", (178, 184, 190), 3, None), ("lente_foto", (54, 84, 128), 5, None), ("capa_chamada", (52, 98, 150), 4, None), ("prancheta_madeira", (170, 118, 70), 5, None),
                     ("aluminio", (206, 210, 214), 4, None), ("sacola_pano", (228, 206, 162), 5, trama), ("caixinha_remedio", (240, 244, 246), 2, lambda x, y, c: (86, 160, 190) if 5 <= y <= 9 else c),
                     ("terra_seca", (138, 104, 72), 9, None), ("folha_seca", (170, 146, 78), 9, None), ("lata_amassada", (196, 72, 60), 6, canelado), ("garrafa_verde", (88, 158, 104), 5, None), ("papel_amassado", (232, 230, 220), 10, None),
                     ("tijolinho", (178, 88, 62), 5, lambda x, y, c: (206, 196, 182) if y % 4 == 3 or (x + (y // 4 % 2) * 4) % 8 == 7 else c), ("saco_cimento_tex", (196, 192, 180), 4, None), ("balcao_madeira", (186, 138, 88), 5, lambda x, y, c: mult(c, .8 if x % 8 == 7 else 1)),
                     ("cobertor_laranja", (222, 132, 72), 5, trama), ("cobertor_azul", (92, 128, 176), 5, trama), ("vidro_soro", (214, 90, 82), 4, None), ("ficha_kraft", (212, 184, 140), 4, None)]:
    material(n, cor, v, d)


def tela(nome, tam, pinta):
    im = Image.new("RGBA", (tam, tam), (0, 0, 0, 255))
    pinta(im, ImageDraw.Draw(im))
    im.save(os.path.join(TX, nome + ".png"))


def fonte(t):
    return ImageFont.truetype("arialbd.ttf", t)


def escreve(d, caixa, texto, cor, t):
    """Letras nítidas (sem meio-tom) centradas na caixa."""
    d.fontmode = "1"
    x0, y0, x1, y1 = caixa
    f = fonte(t)
    a = d.textbbox((0, 0), texto, font=f)
    d.text(((x0 + x1 - a[2] - a[0]) / 2, (y0 + y1 - a[3] - a[1]) / 2), texto, fill=cor, font=f)


# Letreiros: seis faixas de 128 x 21 numa folha só.
BARRACAS = {"posto_emprego": ("EMPREGOS", (48, 104, 168)), "posto_policial": ("DELEGACIA", (62, 74, 104)), "posto_abrigo": ("ABRIGO", (214, 120, 52)), "posto_bazar": ("BAZAR", (138, 88, 160)),
            "posto_doacao": ("DOE SANGUE", (190, 62, 66)), "banca_jornal": ("JORNAIS", (44, 126, 92))}


def _letreiros(im, d):
    for k, (t, c) in enumerate(BARRACAS.values()):
        y = k * 21
        d.rectangle((0, y, 127, y + 20), fill=c)
        d.rectangle((1, y + 1, 126, y + 19), outline=mult(c, 1.45))
        escreve(d, (0, y, 128, y + 20), t, (250, 246, 232), 16)


tela("letreiros_oficios", 128, _letreiros)
for nome, (_, c) in BARRACAS.items():
    material("lona_" + nome, c, 3, lambda x, y, k: k if x // 4 % 2 else (244, 238, 224))
    material("pano_" + nome, c, 4, trama)


def _celular(im, d):
    d.rectangle((0, 0, 31, 31), fill=(24, 48, 92))
    for y in range(32):
        d.line((0, y, 31, y), fill=(24 + y * 3, 48 + y * 2, 110 + y * 2))
    for k, c in enumerate([(92, 200, 120), (240, 180, 70), (232, 98, 90), (96, 170, 240), (180, 120, 220), (250, 250, 250), (70, 190, 190), (240, 130, 170), (250, 210, 90)]):
        x, y = 3 + k % 3 * 9, 7 + k // 3 * 8
        d.rectangle((x, y, x + 6, y + 5), fill=c)
    d.rectangle((3, 2, 12, 4), fill=(236, 244, 255))
    d.rectangle((25, 2, 28, 4), fill=(140, 230, 150))


tela("cel_tela", 32, _celular)


def _jornal(im, d):
    d.rectangle((0, 0, 31, 31), fill=(238, 232, 214))
    escreve(d, (0, 0, 32, 8), "JORNAL", (40, 38, 36), 8)
    d.line((1, 8, 30, 8), fill=(60, 56, 52))
    d.rectangle((2, 11, 14, 20), fill=(148, 160, 168))
    d.polygon([(2, 20), (7, 14), (10, 17), (12, 15), (14, 20)], fill=(92, 112, 104))
    for y in (11, 13, 15, 17, 19):
        d.line((17, y, 29, y), fill=(120, 114, 106))
    for y in (23, 25, 27, 29):
        d.line((2, y, 14, y), fill=(120, 114, 106))
        d.line((17, y, 29, y), fill=(120, 114, 106))


tela("jornal_capa", 32, _jornal)


def _revistas(im, d):
    d.rectangle((0, 0, 63, 63), fill=(74, 58, 46))
    cs = [(214, 92, 76), (238, 232, 214), (86, 142, 190), (236, 190, 84), (110, 168, 112), (170, 116, 176)]
    for j in range(4):
        for i in range(6):
            x, y, c = 2 + i * 10, 2 + j * 16, cs[(i * 5 + j * 7) % 6]
            d.rectangle((x, y, x + 8, y + 12), fill=c)
            d.rectangle((x + 1, y + 1, x + 7, y + 2), fill=mult(c, .5))
            d.rectangle((x + 2, y + 5, x + 6, y + 9), fill=mult(cs[(i + j * 3 + 2) % 6], .9))
        d.line((0, 15 + j * 16, 63, 15 + j * 16), fill=(120, 92, 70))


tela("revistas", 64, _revistas)


def _planta(im, d):
    d.rectangle((0, 0, 63, 63), fill=(244, 240, 226))
    d.rectangle((0, 0, 63, 14), fill=(46, 120, 96))
    escreve(d, (0, 0, 64, 14), "PROJETO", (250, 248, 236), 11)
    d.rectangle((6, 34, 34, 52), fill=(226, 190, 140), outline=(80, 70, 60))
    d.polygon([(3, 34), (20, 21), (37, 34)], fill=(190, 88, 64), outline=(80, 70, 60))
    d.rectangle((17, 41, 23, 52), fill=(110, 80, 56))
    d.ellipse((42, 24, 58, 42), fill=(98, 164, 92))
    d.rectangle((49, 40, 51, 52), fill=(110, 80, 56))
    d.rectangle((0, 53, 63, 56), fill=(120, 176, 104))
    d.rectangle((4, 59, 59, 61), fill=(206, 200, 184))
    d.rectangle((4, 59, 34, 61), fill=(232, 166, 60))


tela("placa_planta", 64, _planta)


def _vagas(im, d):
    d.rectangle((0, 0, 63, 63), fill=(186, 142, 92))
    for k in range(9):
        x, y = 4 + k % 3 * 20, 4 + k // 3 * 20
        d.rectangle((x, y, x + 15, y + 15), fill=[(250, 246, 232), (214, 236, 214), (250, 226, 170)][k % 3])
        d.rectangle((x + 6, y, x + 9, y + 2), fill=(206, 70, 60))
        for l in range(3):
            d.line((x + 2, y + 6 + l * 3, x + 13 - l * 2, y + 6 + l * 3), fill=(110, 104, 98))


tela("mural_vagas", 64, _vagas)


def peca(nome, **k):
    m = M("ofi_" + nome, display=k.pop("d", None) or mostra(), bloco=True, **k)
    del base.MODELOS["ofi_" + nome]
    BL[nome] = m
    return m


def de_frente(gui=1.0, giro=(10, 160, 0), mao=.5):
    d = mostra(gui)
    d["gui"] = {"rotation": list(giro), "translation": [0, 0, 0], "scale": [gui] * 3}
    d["firstperson_righthand"] = {"rotation": [0, 170, 0], "translation": [0, 3, 0], "scale": [mao] * 3}
    d["firstperson_lefthand"] = d["firstperson_righthand"]
    d["thirdperson_righthand"] = {"rotation": [60, 0, 0], "translation": [0, 2, 1], "scale": [.42] * 3}
    d["fixed"] = {"rotation": [0, 0, 0], "scale": [.8] * 3}
    return d


# ------------------------------------------------------------------ Celular e jornal
m = peca("celular", d=de_frente(1.12))
m.cx((4.4, 1, 7.3), (11.6, 15, 8.7), "cel_corpo")
m.cx((4.1, 1.4, 7.45), (11.9, 14.6, 8.55), "cel_borda")
m.cx((4.8, 1.9, 7.22), (11.2, 14.1, 7.3), "cel_tela", faces={"north": ("cel_tela", TUDO)}, luz=12, so=("north",))
m.cx((7, 14.35, 7.2), (9, 14.6, 7.3), "cel_borda", so=("north",))
m.cx((9.4, 11.6, 8.7), (11.2, 14.2, 9), "cel_borda")
m.cx((9.8, 13, 9), (10.8, 13.9, 9.15), "lente_foto")
m.cx((9.8, 11.9, 9), (10.8, 12.7, 9.15), "lente_foto")
m.cx((11.9, 9.4, 7.8), (12.1, 11.4, 8.2), "cel_corpo")
m = peca("jornal", d=de_frente(1.0, (18, 158, 4)))
m.cx((2, 1.5, 7), (14, 14.5, 7.5), "papel_carta", faces={"north": ("jornal_capa", TUDO)})
m.cx((2.2, 1.3, 7.5), (14.2, 14.3, 8), "papel_carta")
m.cx((2, 1.1, 8), (14, 14.1, 8.6), "papel_carta", faces={"south": ("jornal_capa", TUDO)})
m.cx((13.6, 1.3, 6.9), (14.3, 14.4, 8.7), "papel_carta")

# ------------------------------------------------------------------ Ferramentas
m = peca("maleta_socorro", d=mostra(.8, 0, 205))
m.cx((1.6, 1, 4.6), (14.4, 10.6, 11.4), "couro_maleta")
m.cx((1.4, 7, 4.4), (14.6, 7.8, 11.6), "etiqueta")
for x in (3.6, 11):
    m.cx((x, 6.2, 4), (x + 1.4, 8.6, 4.4), "aco_polido")
m.cx((5, 10.6, 7.3), (6, 13, 8.7), "couro_escuro")
m.cx((10, 10.6, 7.3), (11, 13, 8.7), "couro_escuro")
m.cx((5, 13, 7.3), (11, 14, 8.7), "couro_escuro")
m.cx((6.2, 2.2, 4.3), (9.8, 5.8, 4.6), "etiqueta")
# coração (sem emblema de cruz)
for a, b in (((6.8, 4.2), (7.8, 5.3)), ((8.2, 4.2), (9.2, 5.3)), ((6.8, 3.7), (9.2, 4.6)), ((7.3, 3.1), (8.7, 3.8)), ((7.7, 2.7), (8.3, 3.2))):
    m.cx((a[0], a[1], 4.15), (b[0], b[1], 4.3), "vermelho_fogo", so=("north",))
m = peca("regador_jardim", d=mostra(.78, 0, 205))
m.cx((4, 1, 4.6), (11, 9, 11.4), "regador_verde")
m.cx((3.7, 8.2, 4.3), (11.3, 9.2, 11.7), "aco_polido")
m.cx((4.6, 8.6, 5.2), (10.4, 9.25, 10.8), "agua", so=("up",))
m.cx((3.8, 1, 4.4), (11.2, 1.8, 11.6), "aco_polido")
m.cx((-1.6, 5.6, 7.2), (5, 7, 8.8), "regador_verde", rot={"origin": [4, 5, 8], "axis": "z", "angle": -45})
m.cx((-2.4, 11, 6.2), (.2, 12.2, 9.8), "aco_polido", rot={"origin": [-1, 11, 8], "axis": "z", "angle": 45})
m.cx((11, 7, 7.3), (14, 8, 8.7), "regador_verde")
m.cx((13.2, 2.6, 7.3), (14.2, 8, 8.7), "regador_verde")
m.cx((11, 2.4, 7.3), (14, 3.4, 8.7), "regador_verde")
m = peca("camera_reportagem", d=mostra(.85, 0, 200))
m.cx((2, 3, 6), (14, 11, 11), "camera_preta")
m.cx((1.8, 9.4, 5.8), (14.2, 11.2, 11.2), "camera_prata")
m.cx((5.6, 11.2, 6.6), (10.4, 13.2, 10.4), "camera_prata")
m.cx((6.2, 11.6, 6.4), (9.8, 12.8, 6.6), "luz", luz=8, so=("north",))
m.cx((5, 3.6, 3), (11, 9.2, 6), "camera_preta")
m.cx((4.7, 3.3, 2.2), (11.3, 9.5, 3.2), "camera_prata")
m.cx((5.8, 4.2, 2.05), (10.2, 8.6, 2.2), "lente_foto", so=("north",))
m.cx((6.6, 6.6, 1.95), (7.8, 7.8, 2.05), "etiqueta", so=("north",))
m.cx((11.8, 11.2, 7.6), (13.2, 12, 9), "vermelho_botao")
m.cx((1.2, 9.6, 7.8), (1.8, 10.8, 9.2), "couro_escuro")
m.cx((14.2, 9.6, 7.8), (14.8, 10.8, 9.2), "couro_escuro")
m = peca("prancheta", d=de_frente(1.0, (12, 160, 0)))
m.cx((3, 1, 7.6), (13, 15, 8.4), "prancheta_madeira")
m.cx((3.8, 1.8, 7.3), (12.2, 13.4, 7.6), "papel_carta", faces={"north": ("etiqueta", TUDO)})
m.cx((6, 13, 7), (10, 14.8, 7.6), "aco_polido")
m.cx((7, 14.6, 7), (9, 15.8, 7.6), "aco_polido")
m.cx((10.6, 3, 6.7), (11.3, 10, 7.3), "caixa_azul", rot={"origin": [11, 6, 7], "axis": "z", "angle": 22.5})
m = peca("livro_chamada", d=de_frente(1.0, (14, 155, 0)))
m.cx((3, 1.4, 6.6), (13, 14.6, 7.2), "capa_chamada")
m.cx((3, 1.4, 9), (13, 14.6, 9.6), "capa_chamada")
m.cx((12.6, 1.4, 6.6), (13.4, 14.6, 9.6), "capa_chamada")
m.cx((3.4, 1.8, 7.2), (12.6, 14.2, 9), "papel")
m.cx((4.6, 8.6, 6.45), (11.4, 12.4, 6.6), "etiqueta", faces={"north": ("etiqueta", TUDO)}, so=("north",))
m.cx((4.4, .2, 7.8), (5.2, 2, 8.2), "fita")
m = peca("colher_pau", d=de_frente(1.0, (0, 180, 45)))
m.cx((7.3, -1, 7.4), (8.7, 10, 8.6), "prancheta_madeira")
m.cx((6.2, 10, 7.2), (9.8, 15.6, 8.8), "prancheta_madeira")
m.cx((5.8, 11, 7.25), (10.2, 14.8, 8.75), "prancheta_madeira")
m.cx((6.8, 11, 7), (9.2, 14.6, 7.25), "couro_escuro", so=("north",))
m = peca("chave_taxi", d=de_frente(1.1, (0, 180, 30)))
m.cx((5.4, 9, 7.2), (10.6, 14.6, 8.8), "camera_preta")
m.cx((6.2, 10.4, 7), (9.8, 13.6, 7.2), "amarelo_sinal", so=("north",))
m.cx((7, 1.6, 7.6), (9, 9, 8.4), "aco_polido")
for y in (2, 3.6, 5.2):
    m.cx((9, y, 7.6), (10, y + .9, 8.4), "aco_polido")

# ------------------------------------------------------------------ O que se leva e entrega
m = peca("marmita", d=mostra(.85, 0, 205))
m.cx((3, 1, 4), (13, 5, 12), "aluminio")
m.cx((2.4, 5, 3.4), (13.6, 5.9, 12.6), "aluminio")
m.cx((3.2, 5.9, 4.2), (12.8, 6.5, 11.8), "etiqueta", faces={"up": "etiqueta"})
m.cx((2.3, 3, 7.2), (13.7, 6.7, 8.8), "pano_xadrez")
m = peca("sacola_compras", d=mostra(.78, 0, 205))
m.cx((3, 1, 5), (13, 11, 11), "sacola_pano")
m.cx((3.6, 10.4, 5.6), (12.4, 11.05, 10.4), "couro_escuro", so=("up",))
for z in (5.2, 10.2):
    m.cx((5.4, 11, z), (6.2, 15, z + .6), "couro_escuro")
    m.cx((9.8, 11, z), (10.6, 15, z + .6), "couro_escuro")
    m.cx((5.4, 14.6, z), (10.6, 15.4, z + .6), "couro_escuro")
m.cx((4.4, 9.6, 6.4), (6, 14, 8), "pao", rot={"origin": [5, 10, 7], "axis": "z", "angle": 22.5})
m.cx((7.4, 10.8, 7), (9.6, 12.8, 9.2), "maca")
m.cx((10, 10.8, 7), (12, 13.4, 9), "folha")
m = peca("remedios", d=mostra(.85, 0, 205))
m.cx((3, 1, 6), (9.4, 8, 10), "caixinha_remedio")
m.cx((9.8, 1, 6.4), (13, 6.4, 9.6), "madeira")
m.cx((10.2, 6.4, 6.8), (12.6, 8, 9.2), "etiqueta")
m.cx((9.7, 2.4, 6.3), (13.1, 5, 9.7), "etiqueta", faces={"north": ("etiqueta", TUDO)})
m = peca("trouxa_roupas", d=mostra(.8, 0, 205))
for i, (t, y, f) in enumerate((("cobertor_azul", 1, 0), ("la_clara", 3.4, .5), ("cobertor_laranja", 5.6, .2), ("lilas", 7.8, .7))):
    m.cx((2.4 + f, y, 3.6 + f), (13.6 - f, y + 2.3, 12.4 - f), t)
m.cx((7.3, .9, 3.4), (8.7, 10.3, 12.6), "corda")

# ------------------------------------------------------------------ Barracas de atendimento
FAIXA = {n: [0, round(k * 21 / 8, 3), 16, round((k * 21 + 21) / 8, 3)] for k, n in enumerate(BARRACAS)}


def barraca(nome, fundo=True):
    m = peca(nome, d=mostra(.3, -3, 205))
    lona, pano = "lona_" + nome, "pano_" + nome
    for x in (-15, 29.6):
        for z in (1, 27):
            m.cx((x, 0, z), (x + 1.4, 29, z + 1.4), "aco_polido")
    # toldo em dois degraus, com barra pendente
    m.cx((-16, 29, -2), (32, 30.2, 30), lona)
    m.cx((-14, 30.2, 2), (30, 31.2, 26), lona)
    for x in range(-16, 32, 8):
        m.cx((x, 27 if (x // 8) % 2 else 27.6, -2.4), (x + 8, 29.6, -2), pano if (x // 8) % 2 else "etiqueta", so=("north", "south", "down"))
    # balcão
    m.cx((-14, 0, 2), (30, 13, 11), "balcao_madeira")
    m.cx((-15, 13, 1), (31, 14.4, 12), "tampo")
    m.cx((-13, 1, 1.6), (29, 12, 2), lona, so=("north",))
    m.cx((-10, 3, 1), (26, 9.8, 1.6), "aco_polido", faces={"north": ("letreiros_oficios", FAIXA[nome])}, luz=4)  # no balcão, para não tapar quem atende
    return m


def computador(m, x):
    m.cx((x, 14.4, 6), (x + 5, 15, 10), "camera_preta")
    m.cx((x + 2, 15, 8), (x + 3, 17, 9), "camera_preta")
    m.cx((x - 1, 16.6, 7.6), (x + 6, 21, 8.4), "camera_preta", faces={"south": ("tela_caixa", TUDO)}, luz=6)


m = barraca("posto_emprego")
computador(m, 17)
m.cx((-13, 15.4, 9.4), (0, 24.4, 10), "prancheta_madeira", faces={"north": ("mural_vagas", TUDO)})
m.cx((-12, 14.4, 9.4), (-11, 16, 10), "prancheta_madeira")
m.cx((-2, 14.4, 9.4), (-1, 16, 10), "prancheta_madeira")
for k in range(3):
    m.cx((5 + k * .3, 14.4 + k * .4, 4 + k * .2), (9 + k * .3, 14.8 + k * .4, 9 + k * .2), "papel_carta")
m.cx((11, 14.4, 5), (12.6, 16.6, 6.6), "caixa_azul")
m.cx((11.4, 16.6, 5.4), (11.7, 18.6, 5.7), "ouro")
m.cx((12, 16.6, 5.8), (12.3, 18.2, 6.1), "vermelho_botao")
m = barraca("posto_policial")
computador(m, 17)
m.cx((-11, 14.4, 5), (-5, 15.6, 9), "camera_preta")
m.cx((-11.4, 15.6, 5.6), (-4.6, 17, 7), "camera_preta")
m.cx((1, 14.4, 4), (8, 15.2, 9.4), "capa_chamada", faces={"up": ("etiqueta", TUDO)})
m.cx((-12, 0, 13), (-4, 8, 19), "ficha_kraft")
m.cx((-11, 8, 14), (-5, 9, 18), "couro_escuro")
m.cx((24, 14.4, 5), (26, 17.4, 7), "louca")
m = barraca("posto_abrigo")
for i, (t, y) in enumerate((("cobertor_laranja", 14.4), ("cobertor_azul", 16.4), ("la_clara", 18.4))):
    m.cx((-13 + i * .3, y, 3), (-4 - i * .3, y + 2, 10), t)
m.cx((19, 14.4, 4), (26, 20, 10), "aluminio")
m.cx((18.6, 20, 3.6), (26.4, 21, 10.4), "aluminio")
m.cx((21.6, 21, 6.4), (23.4, 22, 7.6), "preto_fosco")
for x in (8, 11, 14):
    m.cx((x, 14.4, 5), (x + 1.8, 16.4, 6.8), "louca")
# cama de campanha armada ao fundo
m.cx((6, 5, 17), (30, 6.4, 27), "cobertor_azul")
m.cx((6.4, 6.4, 18), (11, 8, 26), "etiqueta")
for x in (7, 28):
    m.cx((x, 0, 17.4), (x + 1, 5, 18.4), "aco_polido")
    m.cx((x, 0, 25.6), (x + 1, 5, 26.6), "aco_polido")
m = barraca("posto_bazar")
m.cx((-14, 22.6, 13.4), (30, 23.2, 14), "aco_polido")
for k, t in enumerate(("cobertor_azul", "la", "lilas", "la_clara", "verde_agua", "cobertor_laranja")):
    if k in (2, 3):
        continue
    x = -12 + k * 7.2
    m.cx((x, 12.6, 13), (x + 5, 21.4, 14.4), t)
    m.cx((x + 2.2, 21.4, 13.5), (x + 2.8, 22.8, 13.9), "aco_polido")
for k, (t, x) in enumerate((("la", -13), ("la_azul", -13), ("lilas", -6), ("la_clara", -6))):
    m.cx((x, 14.4 + (k % 2) * 1.8, 3.4), (x + 6, 16.2 + (k % 2) * 1.8, 9.4), t)
m.cx((3, 14.4, 4), (5, 19, 6), "louca_azul")
m.cx((8, 14.4, 4), (14, 17, 9), "madeira_escura")
m.cx((17, 14.4, 4), (18.4, 20, 9), "livro_a")
m.cx((18.4, 14.4, 4), (19.8, 19, 9), "livro_b")
m.cx((19.8, 14.4, 4), (21, 20.4, 9), "livro_d")
m.cx((24, 14.4, 5), (27, 17, 8), "papelao")
m = barraca("posto_doacao")
m.cx((-13, 14.4, 5), (-7, 18.4, 9), "etiqueta")
m.cx((-11.4, 15.4, 4.8), (-8.6, 17.4, 5), "vermelho_fogo", so=("north",))
for k in range(3):
    m.cx((-2 + k * 4, 14.4, 6), (-.2 + k * 4, 18, 7.8), "suco")
    m.cx((-1.7 + k * 4, 18, 6.3), (-.5 + k * 4, 18.8, 7.5), "etiqueta")
m.cx((14, 14.4, 4), (21, 15.4, 9), "louca")
for k in range(3):
    m.cx((14.8 + k * 2, 15.4, 5.4), (16.2 + k * 2, 16.6, 7.6), "pao")
# poltrona de coleta ao fundo
m.cx((12, 0, 17), (14, 5, 26), "camera_prata")
m.cx((24, 0, 17), (26, 5, 26), "camera_prata")
m.cx((12, 5, 16.6), (26, 7.6, 27), "pano_posto_doacao")
m.cx((12, 7.6, 24.4), (26, 18, 27), "pano_posto_doacao")
m.cx((10.4, 9, 17), (12, 10.4, 25), "couro_escuro")
m.cx((26, 9, 17), (27.6, 10.4, 25), "couro_escuro")

# Banca de jornal: fechada dos lados e no fundo, cheia de revistas.
m = barraca("banca_jornal")
for x in (-15.6, 29.8):
    m.cx((x, 2, 3), (x + 1.8, 27, 27), "lona_banca_jornal", faces={"west": ("revistas", TUDO), "east": ("revistas", TUDO)})
m.cx((-14, 14.4, 26.4), (30, 27, 27.4), "madeira_escura", faces={"north": ("revistas", [0, 0, 16, 12])})
m.cx((-14, 0, 26.4), (30, 14.4, 27.4), "madeira_escura")
for k in range(4):
    x = -12 + k * 6.4
    m.cx((x, 14.4, 3), (x + 5, 15.4 + k % 2 * .8, 9.6), "papel_carta", faces={"up": ("jornal_capa", TUDO)})
m.cx((18, 14.4, 4), (24, 18, 9), "louca", faces={"up": "rosa"})
m.cx((25.6, 14.4, 4), (28, 20, 6.4), "vermelho_fogo")

# ------------------------------------------------------------------ Placa do projeto, e o que se cuida na rua
m = peca("placa_projeto", d=mostra(.42, -2, 200))
for x in (-6, 20):
    m.cx((x, 0, 7), (x + 2, 28, 9), "madeira_escura")
m.cx((-8, 8, 6), (24, 30, 7), "madeira", faces={"north": ("placa_planta", TUDO)})
m.cx((-9, 30, 5), (25, 31.4, 9.6), "madeira_escura")
m = peca("canteiro_seco", d=mostra(.7, 0, 205))
m.cx((1, 0, 1), (15, 1.6, 15), "terra_seca")
for x, z, h, a in ((4, 5, 6, 22.5), (10, 4, 5, -22.5), (7, 10, 7, 22.5), (11.5, 11, 5, -22.5), (3.4, 11, 4, -22.5)):
    m.cx((x, 1.4, z), (x + .7, 1.4 + h, z + .7), "folha_seca", rot={"origin": [x, 1.4, z], "axis": "z", "angle": a})
    m.cx((x - 1.2, 1.4 + h - 1.6, z - .8), (x + 1.8, 1.4 + h - .6, z + 1.4), "folha_seca", rot={"origin": [x, 1.4, z], "axis": "z", "angle": a})
m = peca("lixo_rua", d=mostra(.85, 0, 205))
m.cx((2, 0, 3), (5, 3, 6), "papel_amassado")
m.cx((2.6, .6, 2.6), (4.6, 2.6, 6.4), "papel_amassado")
m.cx((8, 0, 4), (12.6, 2.4, 6.4), "lata_amassada")
m.cx((12.6, .2, 4.2), (12.9, 2.2, 6.2), "aco_polido")
m.cx((5, 0, 9.4), (11, 2.2, 11.6), "garrafa_verde")
m.cx((11, .6, 10), (13.4, 1.6, 11), "garrafa_verde")
m.cx((11.4, 0, 12.4), (14.6, .4, 15), "papelao")
m.cx((1.6, 0, 11), (4.4, .3, 14), "jornal_capa", faces={"up": ("jornal_capa", TUDO)})
m = peca("material_obra", d=mostra(.62, 0, 205))
for x in (0, 6.5, 13):
    m.cx((x, 0, 0), (x + 3, 2, 16), "madeira")
m.cx((0, 2, 0), (16, 3, 16), "madeira")
m.cx((.6, 3, .6), (9.4, 13, 9), "tijolinho")
m.cx((.6, 3, 9), (6, 9, 15.4), "tijolinho")
for k in range(3):
    m.cx((9.8 - (k % 2) * .3, 3 + k * 2.6, 1), (15.8 - (k % 2) * .3, 5.6 + k * 2.6, 9), "saco_cimento_tex")
m.cx((7, 3, 10), (15, 4.4, 15), "madeira")
m.cx((7, 4.4, 10.6), (15, 5.8, 15), "madeira")

NOVOS = {
    "celular": ("Celular", "Mobile Phone", "Clique (ou aperte U) para usar os aplicativos.", "Use (or press U) to open the apps."),
    "jornal": ("Jornal do Dia", "Daily Newspaper", "O que aconteceu de verdade na cidade. Clique para ler.", "What really happened in town. Use to read."),
    "maleta_socorro": ("Maleta de Primeiros Socorros", "First Aid Bag", "Ferramenta de socorrista: leve com você nos chamados.", "First responder tool: carry it on calls."),
    "regador_jardim": ("Regador de Jardinagem", "Gardening Can", "Clique nos canteiros secos para reanimar as plantas.", "Use on dry flower beds to revive them."),
    "camera_reportagem": ("Câmera de Reportagem", "Press Camera", "Mire no assunto da pauta e clique.", "Aim at the subject of your story and use."),
    "prancheta": ("Prancheta", "Clipboard", "Ferramenta de quem visita e escuta: anote o que a pessoa precisa.", "Tool for those who visit and listen."),
    "livro_chamada": ("Diário de Classe", "Class Register", "Ferramenta de docente: a turma espera.", "Teacher's tool: the class is waiting."),
    "colher_pau": ("Colher de Pau", "Wooden Spoon", "Ferramenta de cozinha. Também serve de respeito.", "Kitchen tool. Commands respect, too."),
    "chave_taxi": ("Chave do Táxi", "Taxi Key", "Clique para trazer o táxi do serviço para perto.", "Use to bring your work taxi close."),
    "marmita": ("Marmita", "Packed Lunch", "Comida quente. Leve antes que esfrie.", "Hot food. Deliver it before it cools."),
    "sacola_compras": ("Sacola de Compras", "Shopping Bag", "De quem veio no táxi. Leve até a porta.", "Belongs to the passenger. Take it to the door."),
    "remedios": ("Remédios", "Medicine", "Da farmácia do posto para a casa de quem precisa.", "From the health post to whoever needs it."),
    "trouxa_roupas": ("Trouxa de Roupas", "Bundle of Clothes", "Doação para o abrigo ou o bazar.", "Donation for the shelter or the thrift shop."),
    "posto_emprego": ("Barraca da Agência de Empregos", "Job Center Stall", "Clique para ver as profissões e pegar o turno.", "Use to see the jobs and start a shift."),
    "posto_policial": ("Barraca da Delegacia", "Police Desk Stall", "Atendimento e achados e perdidos.", "Front desk, lost and found."),
    "posto_abrigo": ("Barraca do Abrigo", "Shelter Stall", "Cama, sopa e conversa para quem está na rua.", "Bed, soup and a chat for those on the streets."),
    "posto_bazar": ("Barraca do Bazar Solidário", "Charity Bazaar Stall", "Compre barato ou ajude a separar as doações.", "Buy cheap or help sort donations."),
    "posto_doacao": ("Barraca de Doação de Sangue", "Blood Donation Stall", "Doar é rápido e ajuda muita gente.", "Giving is quick and helps many people."),
    "banca_jornal": ("Banca de Jornal", "Newsstand", "Clique para comprar o jornal do dia.", "Use to buy today's paper."),
    "placa_projeto": ("Placa de Projeto do Bairro", "Neighborhood Project Sign", "Vote, doe ou trabalhe na obra do bairro.", "Vote, donate or work on the neighborhood project."),
    "canteiro_seco": ("Canteiro Seco", "Dry Flower Bed", "Precisa de água.", "Needs water."),
    "lixo_rua": ("Lixo na Rua", "Street Litter", "Clique para recolher.", "Use to pick up."),
    "material_obra": ("Material de Construção", "Building Material", "No canteiro de obras, clique para carregar e assentar.", "At the site, use to carry and lay."),
}
BLOCOS = tuple(BARRACAS) + ("placa_projeto", "canteiro_seco", "lixo_rua", "material_obra")
I, P = "minecraft:iron_ingot", "#minecraft:planks"
FORMA = {"celular": (["IGI", "IRI", "INI"], {"I": "minecraft:iron_nugget", "G": "minecraft:glass_pane", "R": "minecraft:redstone", "N": "minecraft:gold_nugget"}, 1),
         "placa_projeto": (["PPP", "PXP", "S S"], {"P": P, "X": "minecraft:paper", "S": "minecraft:stick"}, 1)}
for n, x in (("posto_emprego", "blue"), ("posto_policial", "gray"), ("posto_abrigo", "orange"), ("posto_bazar", "purple"), ("posto_doacao", "red"), ("banca_jornal", "green")):
    FORMA[n] = (["WWW", "IXI", "PPP"], {"W": f"minecraft:{x}_wool", "I": I, "X": "minecraft:paper", "P": P}, 1)


# Desenhadas, mas ainda sem uso no jogo (próximas melhorias): não são gravadas.
DEPOIS = ("posto_policial", "posto_abrigo", "posto_bazar", "posto_doacao", "trouxa_roupas")
BLOCOS = tuple(b for b in BLOCOS if b not in DEPOIS)
for n in DEPOIS:
    NOVOS.pop(n)
    FORMA.pop(n, None)


def gravar():
    ref = lambda n: f"{NS}:block/oficios_{n}"
    for n, m in BL.items():
        if n in DEPOIS:
            continue
        salvar(f"{A}/models/block/oficios_{n}.json", m.json())
        salvar(f"{A}/items/{n}.json", {"model": {"type": "minecraft:model", "model": ref(n)}})
    for n in BLOCOS:
        salvar(f"{A}/blockstates/{n}.json", {"variants": {f"facing={l}": {"model": ref(n), **({"y": y} if y else {})} for l, y in (("north", 0), ("east", 90), ("south", 180), ("west", 270))}})
        salvar(f"{D}/loot_table/blocks/{n}.json", {"type": "minecraft:block", "random_sequence": f"{NS}:blocks/{n}", "pools": [
            {"rolls": 1.0, "conditions": [{"condition": "minecraft:survives_explosion"}], "entries": [{"type": "minecraft:item", "name": f"{NS}:{n}"}]}]})
    for n, (pad, chave, q) in FORMA.items():
        salvar(f"{D}/recipe/oficios_{n}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": chave, "pattern": pad, "result": {"id": f"{NS}:{n}", **({"count": q} if q > 1 else {})}})
    arq = f"{R}/data/minecraft/tags/block/mineable/axe.json"
    t = json.load(open(arq, encoding="utf-8"))
    t["values"] = sorted(set(t["values"]) - {f"{NS}:{n}" for n in DEPOIS} | {f"{NS}:{n}" for n in BLOCOS}, key=str)
    salvar(arq, t)
    for lingua, k in (("pt_br", 0), ("en_us", 1)):
        lang = {f"key.{NS}.celular": ("Abrir o celular", "Open the phone")[k]}
        for i, d in NOVOS.items():
            lang[f"{'block' if i in BLOCOS else 'item'}.{NS}.{i}"], lang[f"tooltip.{NS}.{i}"] = d[k], d[2 + k]
        salvar(f"{R}/assets/espiritismo_oficios/lang/{lingua}.json", lang)
    import os
    for n in DEPOIS:
        for t in ("lona", "pano"):
            q = f"{A}/textures/block/modelos/{t}_{n}.png"
            if os.path.exists(q):
                os.remove(q)



if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    gravar()
    for m in BL.values():
        for e in m.el:
            assert all(-16 <= q <= 32 for q in e["from"] + e["to"]) and all(p <= q for p, q in zip(e["from"], e["to"])), (m.nome, e["from"], e["to"])
            assert all(0 <= q <= 16 for fc in e["faces"].values() for q in fc["uv"]), (m.nome, e)
    print(len(BL), "modelos")
    if len(sys.argv) > 1:
        for n in list(BARRACAS) + ["placa_projeto"]:
            BL[n].escala = .42
        base.previa(sys.argv[1], BL, W=6, S=300)
