"""Segunda leva de veículos: moto, van, perua, conversível, compacto antigo, caminhão, coleta de lixo, ônibus escolar e
rodoviário, os carros do metrô e os objetos de rua (cones, cavaletes, poças...).

Uso (na pasta do workspace):  python arte_fonte/veiculos_3d.py                      grava tudo
                              python arte_fonte/veiculos_3d.py previa.png van      só a prévia pequena de um modelo, sem gravar

Usa as ferramentas de carros_3d.py e escreve:
  textures/entity/carros/<modelo>_{pintura,casco,vidro,luz}.png  dos modelos novos
  textures/entity/carros/<modelo>_{sujeira,amassado}.png         de todos os veículos que o jogador pode ter
  transito/client/VeiculosPecas.java                             LayerDefinitions dos modelos novos
e os ícones, modelos e receitas dos itens (CORES). Desenho próprio, sem marca real.
"""
import json
import os
import sys
from math import atan2, ceil, cos, pi, sin

import numpy as np
from PIL import Image, ImageDraw, ImageFont

import aerobus_textura as a3
import carros_3d as c3
from carros_3d import BANCO, BANCO2, BORRACHA, CAMADAS, CROMO, PRETO, RES, TINTA, Modelo, alertas, escrita, lataria_lateral, liso, por_cantos, reflexo, tinta, tom, tubo, vidro

c3.PIXEL.update({"V": "101101101101010", "G": "111100101101111", "Z": "111001010100111", "0": "111101101101111", "4": "101101111001001", "6": "111100111101111", "D": "110101101101110", "Ê": "111100110100111", "F": "111100110100100",
                 "Ç": "111100100111010"})
JAVA = os.path.join(os.path.dirname(c3.JAVA), "VeiculosPecas.java")

# item -> (modelo, cor, corante, nome pt, nome en); as mesmas cores de transito/VarianteCarro.java
CORES = {
    "carro_moto_vermelha": ("moto", 0xC8342C, "red", "Moto Vermelha", "Red Motorcycle"),
    "carro_moto_azul": ("moto", 0x2F62A8, "blue", "Moto Azul", "Blue Motorcycle"),
    "carro_antigo_creme": ("antigo", 0xE9DDBE, "white", "Compacto Antigo Creme", "Cream Vintage Compact"),
    "carro_antigo_celeste": ("antigo", 0x8CC4D6, "light_blue", "Compacto Antigo Celeste", "Sky Vintage Compact"),
    "carro_perua_verde": ("perua", 0x4C7562, "green", "Perua Verde", "Green Station Wagon"),
    "carro_perua_prata": ("perua", 0xB9BEC4, "light_gray", "Perua Prata", "Silver Station Wagon"),
    "carro_conversivel_vermelho": ("conversivel", 0xCE2F2B, "red", "Conversível Vermelho", "Red Convertible"),
    "carro_conversivel_amarelo": ("conversivel", 0xF2C330, "yellow", "Conversível Amarelo", "Yellow Convertible"),
    "carro_van_branca": ("van", 0xEEF0EE, "white", "Van Branca", "White Van"),
    "carro_van_azul": ("van", 0x3C78A8, "blue", "Van Azul", "Blue Van"),
    "carro_caminhao_azul": ("caminhao", 0x35618F, "blue", "Caminhão Azul", "Blue Truck"),
    "carro_caminhao_laranja": ("caminhao", 0xD9782E, "orange", "Caminhão Laranja", "Orange Truck"),
}
claro = lambda f: (lambda p, n, fora: tinta(p, n) if fora else tinta(p, n, f))
FAROL, LANTERNA = ((255, 253, 240, 255), None, (255, 250, 226, 255)), ((214, 52, 44, 255), None, (190, 34, 28, 210))
NADA = (None, None, None)


def placa(p, y0, frente=True):
    u = ((4.5 - p[0]) if frente else (p[0] + 4.5)) * 2 - 1.5
    return tom((40, 44, 60) if escrita("1857", u, (y0 + 2.6 - p[1]) * 2) else (232, 232, 226), p, 1)


def eixo_rodas(m, x, ez, raio, larg):
    for i, (s, z) in enumerate(((-1, ez[0]), (1, ez[0]), (-1, ez[1]), (1, ez[1]))):
        m.roda(i, s * x, z, raio, larg)


def bancos(m, z=3, x=7.5, alt=4.4):
    for lado in (-1, 1):
        t = "e" if lado < 0 else "d"
        m.peca("assento" + t, (lado * x - 6, alt, z - 10), (12, 1.8, 11), pintura=liso(BANCO), slot="assento")
        m.peca("encosto" + t, (-6, 0, 0), (12, 13, 2), (lado * x, alt + 1.1, z), (.12, 0, 0), pintura=liso(BANCO), slot="encosto")
        m.peca("apoio" + t, (-3, 13, .2), (6, 4, 1.6), (lado * x, alt + 1.1, z), (.12, 0, 0), pintura=liso(BANCO2), slot="apoio")


def direcao(m, x, y, z, r=3.0, incl=-.45):
    m.peca("volante", (-r, -r, -.5), (2 * r, 2 * r, 1), (x, y, z), (incl, 0, 0),
           pintura=lambda p, n, f: tom(PRETO, p) if r * .66 < np.hypot(p[0] - x, (p[1] - y) / cos(incl)) < r * 1.08 or abs(p[1] - y) < .5 else NADA)


# ------------------------------------------------------------------ Perua e conversível: o perfil dos carros comuns
def perua():
    m = Modelo("perua", 256, 256)
    L, T, c, cint, tetoy = 15.5, 13.0, 13.6, 17.4, 28.5
    frente, tras, vb, vt, teto, luneta, lunetay = -36, 37, -17, -6.5, 28, 34, 18.6
    ez, eixos = (-22.5, 23), [(-22.5, 5.5), (23, 5.5)]
    base = lataria_lateral(eixos, 6.9, puxadores=((-14.5, 1), (3.6, 1)))
    madeira = np.array((150, 104, 62.))

    def lat(p, n, fora):                    # friso de madeira nas laterais, como nas peruas de família
        r = base(p, n, fora)
        if fora and r[0] is not None and r[0][3] == TINTA and 7.4 < p[1] < 12.6 and -26 < p[2] < 32:
            if p[1] < 8 or p[1] > 12:
                return tom(CROMO, p)
            return tom(madeira * (.86 if int(p[1] * 2 + sin(p[2] * .7) * .6) % 3 == 0 else 1), p, 4)
        return r

    def cara(p, n, fora):
        if not fora:
            return tinta(p, n, .55)
        x, y = abs(p[0]), p[1]
        if 10.4 < y < 13.8 and 8 < x < 13.4:
            return FAROL
        if 10 < y < 14.1 and 7.6 < x:
            return tom(CROMO, p)
        if 10.6 < y < 13.6 and x < 7.2:
            return tom(CROMO if abs(x % 2 - 1) < .3 else PRETO, p)
        if 6.6 < y < 9.2 and x < 4.5:
            return placa(p, 6.6)
        if 5.2 < y < 7.2:
            return tom(CROMO, p)
        return tom(PRETO, p) if y < 5.2 else tinta(p, n)

    def costas(p, n, fora):
        if not fora:
            return tinta(p, n, .55)
        x, y = abs(p[0]), p[1]
        if 9 < y < 16 and x > 11.6:
            return LANTERNA
        if 9 < y < 11.6 and x < 4.5:
            return placa(p, 9, False)
        if 5.2 < y < 7.2:
            return tom(CROMO, p)
        return tom(PRETO, p) if y < 5.2 else tinta(p, n, .74 if abs(y - 8.2) < .25 else 1)

    m.topo("frente0", c, 4, frente, c, 14.2, frente, cara)
    m.topo("capo0", c, 14.2, frente, 15.2, 15, frente + 4, claro(.55))
    m.topo("capo1", 15.2, 15, frente + 4, L, cint, vb, claro(.55))
    m.topo("parabrisa", L - .4, cint, vb, T, tetoy, vt, por_cantos(lambda k: vidro(k, 1.2, tingida=False)))
    m.topo("teto", T, tetoy, vt, T, tetoy, teto, lambda p, n, f: tinta(p, n) if f else tom((206, 202, 194), p))
    m.topo("luneta", T, tetoy, teto, L - .4, lunetay, luneta, por_cantos(lambda k: vidro(k, 1.4)))
    m.topo("costas0", L - .4, lunetay, luneta, 14.2, 17, tras, claro(.55))
    m.topo("costas", 14.2, 17, tras, 14.2, 4, tras, costas)
    m.lados("quinaf", (c, 4, frente), (c, 14.2, frente), (L, 4, frente + 4), (L, 15, frente + 4), lambda p, n, f: cara(p, n, f) if p[1] < 14.05 else tinta(p, n))
    m.lados("paralama", (L, 4, frente + 4), (L, 15, frente + 4), (L, 4, vb), (L, cint, vb), lat)
    m.lados("portas", (L, 4, vb), (L, cint, vb), (L, 4, 11), (L, cint + .6, 11), lat)
    m.lados("traseira", (L, 4, 11), (L, cint + .6, 11), (L, 4, tras - 3), (L, 18.6, tras - 3), lat)
    m.lados("quinat", (L, 4, tras - 3), (L, 18.6, tras - 3), (14.2, 4, tras), (14.2, 17, tras), costas)
    m.lados("cabine", (L, cint, vb), (T, tetoy, vt), (L, lunetay, luneta), (T, tetoy, teto), por_cantos(lambda k: vidro(k, 1.3, colunas=(3.6, 18))))
    for s in (-1, 1):
        m.peca("trilho" + str(s), (s * 11 - .5, tetoy + .8, -3), (1, .8, 29), pintura=liso(CROMO), slot="trilho")
        m.peca("retro" + str(s), (-1.5, 0, -1), (3, 2.6, 2), (s * 16.8, 17.6, vb + 3), pintura=lambda p, n, f: tom((190, 210, 220), p) if n[2] > .5 else tinta(p, n), slot="retro")
    for i in range(4):
        m.peca(f"travessa{i}", (-10.5, tetoy + 1.6, -1 + i * 8), (21, .5, 1), pintura=liso(CROMO), slot="travessa")
    interior(m, frente, tras, vb, ez, traseiro=True)
    eixo_rodas(m, 13.7, ez, 5.5, 3.5)
    alertas(m, 13.6, frente - .2, tras + .2, 14.6)
    return m


def interior(m, frente, tras, vb, ez, traseiro):
    passo = a3.meio((tras - frente - 4) / 3)
    for i in range(3):
        m.peca(f"piso{i}", (-12, 3.5, frente + 2 + i * passo), (24, 1, passo), pintura=liso(PRETO), slot="piso")
    for i, z in enumerate(ez):
        m.peca(f"poco{i}", (-11.4, 4.5, z - 7), (22.8, 7.5 if i == 0 else 3, 14), pintura=liso(PRETO), slot=f"poco{i}")
    m.peca("painel", (-14, 12, vb), (28, 5.2, 4.5), pintura=liso(BANCO2 * .8))
    m.peca("mostrador", (-11, 17.2, vb + 2), (7, 1.4, 2), pintura=lambda p, n, f: ((150, 220, 230, 255), None, (120, 200, 215, 200)) if n[2] > .5 else tom(PRETO, p))
    direcao(m, -7.5, 16, vb + 7)
    bancos(m)
    if traseiro:
        m.peca("bancot", (-13.5, 4.4, 9), (27, 1.8, 10), pintura=liso(BANCO))
        m.peca("encostot", (-13.5, 0, 0), (27, 12.5, 2), (0, 5.5, 19), (.10, 0, 0), pintura=liso(BANCO))


def conversivel():
    m = Modelo("conversivel", 256, 256)
    L, c, cint = 15.8, 13.2, 14.6
    frente, tras, vb, vt = -37, 35, -14, -5.5
    ez, eixos = (-23.5, 21.5), [(-23.5, 5.5), (21.5, 5.5)]
    base = lataria_lateral(eixos, 6.8, puxadores=((-11.5, 1),), base=5)

    def lat(p, n, fora):                    # tomada de ar atrás da porta e vinco baixo
        if fora and 9 < p[2] < 13.4 and 8.4 < p[1] < 12.4 - (p[2] - 9) * .5:
            return tom(PRETO, p)
        return base(p, n, fora)

    def cara(p, n, fora):
        if not fora:
            return tinta(p, n, .55)
        x, y = abs(p[0]), p[1]
        if 8.6 < y < 10.6 + (x - 8) * .18 and 7.4 < x < 13.4:
            return FAROL
        if 5 < y < 7.8 and x < 11.4:
            return tom(PRETO, p) if x > 4.5 or y < 5.2 else placa(p, 5.2)
        return tom(PRETO, p) if y < 4.6 else tinta(p, n)

    def costas(p, n, fora):
        if not fora:
            return tinta(p, n, .55)
        x, y = abs(p[0]), p[1]
        if 10.2 < y < 12.6 and x > 5:
            return LANTERNA if x % 4 > .6 else tom(PRETO, p)
        if 7 < y < 9.6 and x < 4.5:
            return placa(p, 7, False)
        if y < 6:
            return tom(CROMO, p) if 3.9 < y < 5.8 and (6 < x < 8 or 9 < x < 11) else tom(PRETO, p)
        return tinta(p, n)

    faixa = lambda p, n, f: (tom((244, 244, 238), p) if 2 < abs(p[0]) < 4.6 else tinta(p, n)) if f else tinta(p, n, .55)
    m.topo("frente0", c, 3.6, frente, c, 10.8, frente, cara)
    m.topo("capo0", c, 10.8, frente, 15, 12.6, frente + 6, faixa)
    m.topo("capo1", 15, 12.6, frente + 6, L, cint, vb, faixa)
    m.topo("parabrisa", L - 1.4, cint, vb, 12.6, 24, vt, por_cantos(lambda k: vidro(k, 1.1, tingida=False)))
    m.topo("mala", L, cint + 1.4, 12, 14.8, 14.6, tras, faixa)
    m.topo("costas", 14.8, 14.6, tras, 14.4, 3.6, tras, costas)
    m.lados("quinaf", (c, 3.6, frente), (c, 10.8, frente), (L, 3.6, frente + 5), (L, 12.4, frente + 5), lambda p, n, f: cara(p, n, f) if p[1] < 10.7 else tinta(p, n))
    m.lados("paralama", (L, 3.6, frente + 5), (L, 12.4, frente + 5), (L, 3.6, vb), (L, cint, vb), lat)
    m.lados("portas", (L, 3.6, vb), (L, cint, vb), (L, 3.6, 12), (L, cint + 1.4, 12), lat)
    m.lados("traseira", (L, 3.6, 12), (L, cint + 1.4, 12), (L, 3.6, tras - 2), (L, 14.8, tras - 2), lat)
    m.lados("quinat", (L, 3.6, tras - 2), (L, 14.8, tras - 2), (14.6, 3.6, tras), (14.6, 14.6, tras), costas)
    m.peca("capota", (-13.4, cint + .4, 8.6), (26.8, 2.6, 5), pintura=lambda p, n, f: tom(np.array((84, 60, 44.)) * (.86 if int(p[2] * 2) % 3 == 0 else 1), p, 4))
    m.peca("fundo", (-14.4, 4, 8), (28.8, 11, 1), pintura=liso(BANCO2))
    for s in (-1, 1):
        m.peca("arco" + str(s), (s * 7.5 - 3.5, 17.4, 9), (7, 4, 1.4), pintura=lambda p, n, f: tom(CROMO, p), slot="arco")
        m.peca("retro" + str(s), (-1.5, 0, -1), (3, 2.2, 1.6), (s * 16.8, 14.8, vb + 3), pintura=lambda p, n, f: tom((190, 210, 220), p) if n[2] > .5 else tinta(p, n), slot="retro")
    m.peca("aerofolio", (-13, 17.4, tras - 5), (26, .8, 4.5), pintura=lambda p, n, f: tinta(p, n))
    for s in (-1, 1):
        m.peca("pe_aero" + str(s), (s * 9 - .5, 14.4, tras - 4), (1, 3, 2.5), pintura=liso(PRETO), slot="pe_aero")
    passo = a3.meio((tras - frente - 4) / 3)
    for i in range(3):
        m.peca(f"piso{i}", (-12, 3.2, frente + 2 + i * passo), (24, 1, passo), pintura=liso(PRETO), slot="piso")
    for i, z in enumerate(ez):
        m.peca(f"poco{i}", (-11.4, 4.2, z - 7), (22.8, 6.5, 14), pintura=liso(PRETO), slot="poco")
    m.peca("painel", (-14, 10, vb), (28, 4.4, 4.5), pintura=liso(BANCO2 * .8))
    direcao(m, -7.5, 13.6, vb + 7)
    couro = np.array((176, 122, 78.))
    for lado in (-1, 1):
        t = "e" if lado < 0 else "d"
        m.peca("assento" + t, (lado * 7.5 - 6, 4, -6), (12, 1.8, 11), pintura=liso(couro), slot="assento")
        m.peca("encosto" + t, (-6, 0, 0), (12, 12, 2), (lado * 7.5, 5, 4), (.16, 0, 0), pintura=liso(couro), slot="encosto")
    eixo_rodas(m, 13.9, ez, 5.5, 4)
    alertas(m, 13, frente - .2, tras + .2, 8)
    return m


# ------------------------------------------------------------------ Compacto antigo: tudo arredondado
def arco(m, nome, z0, y0, raio, x0, x1, pintura, passos=6, de=0.0, ate=pi):
    """Para-lama: faixa curva em volta da roda, dos dois lados do carro."""
    for i in range(passos):
        a, b = (de + (ate - de) * k / passos for k in (i, i + 1))
        p, q = ((z0 - raio * cos(t), y0 + raio * sin(t)) for t in (a, b))
        for s in (1, -1):
            e = [(x1, p[1], p[0]), (x0, p[1], p[0]), (x1, q[1], q[0]), (x0, q[1], q[0])]
            if s < 0:
                e = [(-e[1][0], *e[1][1:]), (-e[0][0], *e[0][1:]), (-e[3][0], *e[3][1:]), (-e[2][0], *e[2][1:])]
            m.chapa(f"{nome}{'d' if s > 0 else 'e'}{i}", *e, pintura, f"{nome}{'d' if s > 0 else 'e'}{i}")


def antigo():
    m = Modelo("antigo", 256, 256)
    # perfil: (z, y, meia largura)
    perfil = [(-30.5, 5, 9), (-31, 9, 10), (-28.5, 13, 11.2), (-22, 16.4, 12.4), (-13, 18.4, 13)]
    cauda = [(16, 27, 11.6), (22, 21.5, 12.4), (27, 15, 11.4), (30, 9, 10.4), (29.6, 5, 9.6)]
    ez, raio = (-19.5, 18.5), 5.5
    pint = claro(.55)

    def capo(p, n, fora):
        if not fora:
            return tinta(p, n, .55)
        if abs(p[0]) < .35 and p[2] > -30:
            return tom(CROMO, p)
        return tinta(p, n)

    for i, (a, b) in enumerate(zip(perfil, perfil[1:])):
        m.topo(f"frente{i}", a[2], a[1], a[0], b[2], b[1], b[0], capo)
    m.topo("parabrisa", 13, 18.4, -13, 11.6, 27.6, -6.5, por_cantos(lambda k: vidro(k, 1.4)))
    m.topo("teto0", 11.6, 27.6, -6.5, 11.8, 29.2, 0, claro(.8))
    m.topo("teto1", 11.8, 29.2, 0, 11.8, 29.2, 8, claro(.8))
    m.topo("teto2", 11.8, 29.2, 8, 11.6, 27, 16, claro(.8))

    def oculo(p, n, fora):                  # janela traseira oval e entradas de ar do motor
        d = np.hypot(p[0] / 7.6, (p[1] - 24.3) / 2.2)
        if d < 1:
            return reflexo(p, fora)
        if fora and d < 1.18:
            return tom(CROMO, p)
        return tinta(p, n, 1 if fora else .55)

    def tampa(p, n, fora):
        if not fora:
            return tinta(p, n, .55)
        x, y = abs(p[0]), p[1]
        if 17 < y < 20.6 and 1.4 < x < 7 and int(x * 1.4) % 2:
            return tom(PRETO, p)
        if 9.4 < y < 12 and x < 4.5:
            return placa(p, 9.4, False)
        return tinta(p, n, .78 if abs(x - 8.4) < .25 else 1)
    for i, (a, b) in enumerate(zip(cauda, cauda[1:])):
        m.topo(f"cauda{i}", a[2], a[1], a[0], b[2], b[1], b[0], oculo if i == 0 else tampa)
    # lados do corpo, seguindo o perfil
    def lat(p, n, fora):
        for ze in ez:
            if np.hypot(p[2] - ze, p[1] - raio) < 7.4:
                return NADA
        if not fora:
            return tinta(p, n, .55)
        if p[1] < 6:
            return tom(PRETO, p)
        if abs(p[1] - 14.6) < .28 and -26 < p[2] < 24:
            return tom(CROMO, p)
        if any(abs(p[2] - z) < .25 and p[1] < 18 for z in (-11.6, 8)):
            return tinta(p, n, .72)
        if 4 < p[2] < 7 and 15.6 < p[1] < 16.5:
            return tom(CROMO, p)
        return tinta(p, n)
    est = [(-30.5, 9, 10), (-27, 13.8, 11.6), (-20, 16.8, 12.6), (-13, 18.4, 13), (0, 18.6, 13.2), (12, 18.6, 13.2), (22, 18.4, 12.6), (27, 14.6, 11.6), (30, 8.8, 10.4)]
    for i, (a, b) in enumerate(zip(est, est[1:])):
        m.lados(f"lado{i}", (a[2], 4.4, a[0]), (a[2], a[1], a[0]), (b[2], 4.4, b[0]), (b[2], b[1], b[0]), lat)
    m.lados("cabinef", (13, 18.4, -13), (11.6, 27.6, -6.5), (13.2, 18.6, 1), (11.8, 29.2, 1), por_cantos(lambda k: vidro(k, 1.3)))
    m.lados("cabinet", (13.2, 18.6, 1), (11.8, 29.2, 1), (12.6, 18.4, 22.6), (11.6, 27, 16), por_cantos(lambda k: vidro(k, 1.8)))
    for nome, z in (("lamaf", ez[0]), ("lamat", ez[1])):
        arco(m, nome, z, raio, 8, 11, 17.2, pint, de=-.1, ate=pi + .1)
        def tampo(p, n, fora, z=z):
            d = np.hypot(p[2] - z, p[1] - raio)
            return NADA if d > 8.3 or d < 6.4 or p[1] < raio - 1 else tinta(p, n, 1 if fora else .55)
        for s in (-1, 1):
            m.peca(f"{nome}_borda{s}", (s * 17 - .5, raio - 1, z - 8.5), (1, 9.5, 17), pintura=tampo, slot=nome + "_borda")
    for s in (-1, 1):                       # farol redondo, lanterna redonda, estribo e espelho
        def redondo(p, n, fora, s=s):
            d = np.hypot(p[0] - s * 13.8, p[1] - 12.6)
            if abs(n[2]) > .5:
                return NADA if d > 2.7 else FAROL if d < 2 else tom(CROMO, p)
            return tom(CROMO, p)
        m.peca(f"farol{s}", (s * 13.8 - 2.5, 10.1, -28.6), (5, 5, 2.5), pintura=redondo, slot=f"farol{s}")
        m.peca(f"lanterna{s}", (s * 14 - 1.5, 10.4, 26), (3, 4, 1.6), pintura=lambda p, n, f: LANTERNA if n[2] > .5 else tom(CROMO, p), slot="lanterna")
        m.peca(f"estribo{s}", (s * 14.8 - 2, 4.4, -12), (4, 1, 23), pintura=lambda p, n, f: tom(PRETO * (1.4 if int(p[2] * 2) % 2 else 1), p) if n[1] > .5 else tom(CROMO, p), slot="estribo")
        m.peca(f"retro{s}", (s * 14.8 - 1.25, 19, -10.4), (2.5, 2.5, 1.2), pintura=lambda p, n, f: tom((190, 210, 220) if n[2] > .5 else CROMO, p), slot="retro")
    for nome, z in (("pcf", -34), ("pct", 31.6)):
        m.peca(nome, (-14, 5, z), (28, 2, 2), pintura=liso(CROMO), slot="para_choque")
        for s in (-1, 1):
            m.peca(f"{nome}{s}", (s * 6 - .75, 4.4, z - .2), (1.5, 4, 2.4), pintura=liso(CROMO), slot="garra")
    passo = 18.5
    for i in range(3):
        m.peca(f"piso{i}", (-11, 3.8, -28 + i * passo), (22, 1, passo), pintura=liso(PRETO), slot="piso")
    for i, z in enumerate(ez):
        m.peca(f"poco{i}", (-10, 4.8, z - 7), (20, 7 if i == 0 else 4, 14), pintura=liso(PRETO), slot=f"poco{i}")
    m.peca("painel", (-12, 13, -12.6), (24, 5, 3), pintura=claro(.8))
    m.peca("mostrador", (-10, 14, -9.8), (4, 3.5, .5), pintura=lambda p, n, f: ((250, 240, 200, 255), None, (220, 200, 150, 180)) if n[2] > .5 else tom(CROMO, p))
    direcao(m, -6.8, 16.6, -7, 3.2)
    bancos(m, 4, 6.4, 4.8)
    m.peca("bancot", (-11, 5, 11), (22, 1.8, 9), pintura=liso(BANCO))
    m.peca("encostot", (-11, 0, 0), (22, 11, 2), (0, 6, 20), (.2, 0, 0), pintura=liso(BANCO))
    eixo_rodas(m, 13.6, ez, raio, 3.5)
    alertas(m, 14, -27.6, 27, 15.4)
    return m


# ------------------------------------------------------------------ Van, caminhão e coleta: cabine alta
def van():
    m = Modelo("van", 512, 256)
    X, Y0, Y1, Z = 17, 4, 39, 43
    ez, raio, arc = (-29, 27), 6, 7.6
    creme = np.array((240, 240, 234.))

    def lado(p, n, fora):
        y, z = p[1], p[2]
        for e in ez:
            d = np.hypot(z - e, y - raio)
            if d < arc:
                return NADA
            if d < arc + .8 and fora:
                return tom(PRETO, p)
        topo = 18.5 + (z + 35) * 1.42
        if 20 < y < 33 and z < -14.6 and y < topo - 1.6 and z > -34:
            return tom(PRETO, p) if y < 20.8 or y > 32.2 or z > -15.4 or y > topo - 2.7 else reflexo(p, fora)
        zm = (z + 13) % 18
        if 20 < y < 33 and -13 < z < 41 and .8 < zm < 17.2:
            return tom(PRETO, p) if y < 20.8 or y > 32.2 or zm < 1.6 or zm > 16.4 else reflexo(p, fora)
        if not fora:
            return tom(creme * .84, p)
        if y < 6.2:
            return tom(PRETO, p)
        if 15.6 < y < 17:
            return tom(creme, p)
        if abs(z + 14) < .25 or p[0] > 0 and (abs(z - 5) < .25 or abs(z + 12.4) < .25) and y < 35:
            return tinta(p, n, .7)
        if (-20 < z < -16.4 or p[0] > 0 and 1 < z < 4.4) and 17.8 < y < 18.8:
            return tom(PRETO * 1.4, p)
        return tinta(p, n)

    def cara(p, n, fora):
        x, y = abs(p[0]), p[1]
        if not fora:
            return tinta(p, n, .55)
        if 11 < y < 15 and 9.4 < x < 15.2:
            return FAROL
        if 7 < y < 9.6 and x < 4.5:
            return placa(p, 7)
        if y < 6.6 or 10.4 < y < 15.6 and x > 8.8:
            return tom(PRETO, p)
        if 11 < y < 14.8 and x < 8:
            return tom(CROMO if abs(y % 1.3 - .3) < .3 else PRETO, p)
        return tinta(p, n)

    def costas(p, n, fora):
        x, y = abs(p[0]), p[1]
        if not fora:
            return tom(creme * .8, p)
        if 10 < y < 19 and x > 13.6:
            return LANTERNA
        if 21 < y < 33 and 1.6 < x < 13.4:
            return tom(PRETO, p) if x < 2.4 or x > 12.6 or y < 21.8 or y > 32.2 else reflexo(p, fora)
        if 8 < y < 10.6 and x < 4.5:
            return placa(p, 8, False)
        return tom(PRETO, p) if y < 6.4 or x < .3 else tinta(p, n)

    corpo(m, X, Y0, Y1, Z, [(-Z + 2, 16.8), (-35, 18.5), (-25, 33), (-20, Y1), (10, Y1), (Z, Y1)], lado, cara, costas, claro(.8))
    for i, z in enumerate(ez):
        m.peca(f"poco{i}", (-12.6, 6.5, z - 8), (25.2, 6 if i == 0 else 3, 16), pintura=liso(PRETO), slot=f"poco{i}")
    m.peca("painel", (-15.6, 11, -35), (31.2, 7, 7), pintura=liso(BANCO2 * .8))
    direcao(m, -8, 19.6, -26.4, 3.2, -.6)
    for k, z in enumerate((-15, 4, 22, 38)):
        for lado_ in (-1, 1):
            t = f"{k}{'e' if lado_ < 0 else 'd'}"
            m.peca("assento" + t, (lado_ * 8 - 5.5, 9, z - 10), (11, 1.8, 10), pintura=liso(BANCO), slot="assento")
            m.peca("encosto" + t, (-5.5, 0, 0), (11, 13, 2), (lado_ * 8, 10.2, z), (.10, 0, 0), pintura=liso(BANCO), slot="encosto")
    espelhos(m, 18.6, 20, -32)
    alertas(m, 15.2, -Z - .2, Z + .2, 16)
    eixo_rodas(m, 15, ez, raio, 4)
    return m


def espelhos(m, x, y, z):
    for s in (-1, 1):
        m.peca("retro" + ("e" if s < 0 else "d"), (s * x - 1.5, y, z), (3, 6.4, 1.6), pintura=liso(PRETO), slot="retro")


def corpo(m, X, Y0, Y1, Z, cortes, lado, cara, costas, teto):
    """Carroceria alta: nariz curto, para-brisa inclinado e teto reto. {cortes}: (z, altura) da frente para trás."""
    (zn, yn), (zc, yc), (zp, yp), (zt, _) = cortes[:4]
    m.topo("frente0", X - 1.6, Y0, -Z, X - 1.6, yn - .4, -Z, cara)
    m.topo("capo", X - 1.6, yn - .4, -Z, X - .4, yc, zc, teto)
    m.topo("parabrisa", X - .4, yc, zc, X - 1.2, yp, zp, por_cantos(lambda k: vidro(k, 1.2, tingida=False)))
    m.topo("testa", X - 1.2, yp, zp, X - .8, Y1, zt, teto)
    m.topo("costas", X - .4, Y1, Z, X - .4, Y0, Z, costas)
    m.lados("quinaf", (X - 1.6, Y0, -Z), (X - 1.6, yn - .4, -Z), (X, Y0, zn), (X, yn, zn), cara)
    for i, ((z0, y0), (z1, y1)) in enumerate(zip(cortes, cortes[1:])):
        m.lados(f"lado{i}", (X, Y0, z0), (X, y0, z0), (X, Y0, z1), (X, y1, z1), lado)
    for i, ((z0, _), (z1, _)) in enumerate(zip(cortes[3:], cortes[4:])):
        m.topo(f"teto{i}", X - .4, Y1, z0, X - .4, Y1, z1, teto)
    passo = a3.meio((2 * Z - 4) / 3)
    for i in range(3):
        m.peca(f"piso{i}", (-16, 6, -Z + 2 + i * passo), (32, 1, passo), pintura=liso((104, 106, 110)), slot="piso")


def cabine(m, X, z0, z1, y1):
    """Cabine reta de caminhão, da frente z0 até z1, com degrau, grade e quebra-sol."""
    ez = z0 + 13

    def cara(p, n, fora):
        x, y = abs(p[0]), p[1]
        if not fora:
            return tinta(p, n, .55)
        if 9.6 < y < 13.6 and 10 < x < 15.6:
            return FAROL
        if 5 < y < 7.6 and x < 4.5:
            return placa(p, 5)
        if y < 9 or 9 < y < 14.2 and x > 9.4:
            return tom(PRETO, p)
        if 10 < y < 20 and x < 12:
            return tom(CROMO if abs(y % 2 - .4) < .4 else PRETO, p)
        return tinta(p, n)

    def lado(p, n, fora):
        d = np.hypot(p[2] - ez, p[1] - 7)
        if d < 8.6:
            return NADA
        if d < 9.4 and fora:
            return tom(PRETO, p)
        y, z = p[1], p[2]
        if 23.6 < y < 36 and z0 + 4.4 < z < z1 - 4.4:
            return tom(PRETO, p) if y < 24.4 or y > 35.2 or z < z0 + 5.2 or z > z1 - 5.2 else reflexo(p, fora)
        if not fora:
            return tinta(p, n, .6)
        if y < 5.4:
            return tom(PRETO, p)
        if abs(z - z0 - 3.4) < .25 or abs(z - z1 + 3) < .25:
            return tinta(p, n, .7)
        if z1 - 8 < z < z1 - 4.4 and 20.6 < y < 21.6:
            return tom(PRETO, p)
        return tinta(p, n)

    m.topo("frente0", X - 1.6, 3, z0, X - 1.6, 22, z0, cara)
    m.topo("parabrisa", X - 1.6, 22, z0, X - 1.8, 37, z0 + 1.6, por_cantos(lambda k: vidro(k, 1.3, tingida=False)))
    m.topo("testa", X - 1.8, 37, z0 + 1.6, X - 2.4, y1, z0 + 5, claro(.6))
    m.topo("teto", X - 2.4, y1, z0 + 5, X - 1, y1, z1, claro(.6))
    m.topo("fundo", X - 1, y1, z1, X - 1, 3, z1, lambda p, n, f: reflexo(p, f) if 26 < p[1] < 35 and abs(p[0]) < 9 else tinta(p, n, 1 if f else .6))
    m.lados("quinaf", (X - 1.6, 3, z0), (X - 1.6, 22, z0), (X, 3, z0 + 2), (X, 22, z0 + 2), cara)
    m.lados("coluna", (X - 1.6, 22, z0), (X - 1.8, 37, z0 + 1.6), (X, 22, z0 + 2), (X, 37, z0 + 3), lambda p, n, f: tinta(p, n))
    m.lados("lado", (X, 3, z0 + 2), (X, 37, z0 + 3), (X, 3, z1), (X, 37, z1), lado)
    m.lados("lado_cima", (X, 37, z0 + 3), (X - 2.4, y1, z0 + 5), (X, 37, z1), (X - 1.4, y1, z1), claro(.6))
    m.peca("quebra_sol", (-14.6, 37, z0 - 2), (29.2, 1, 4), pintura=lambda p, n, f: tinta(p, n, .8))
    m.peca("pisoc", (-15, 8, z0 + 2), (30, 1, z1 - z0 - 3), pintura=liso((92, 94, 98)))
    m.peca("painel", (-15, 14, z0 + 2.4), (30, 7.6, 5), pintura=liso(BANCO2 * .8))
    direcao(m, -8, 23, z0 + 10, 3.4, -.8)
    for lado_ in (-1, 1):
        t = "e" if lado_ < 0 else "d"
        m.peca("assento" + t, (lado_ * 8 - 5.5, 12, z1 - 13), (11, 1.8, 9), pintura=liso(BANCO), slot="assento")
        m.peca("encosto" + t, (-5.5, 0, 0), (11, 14, 1.6), (lado_ * 8, 13.4, z1 - 4), (.06, 0, 0), pintura=liso(BANCO), slot="encosto")
    espelhos(m, X + 2, 24, z0 + 1)


def chassi(m, X, z0, z1, ez):
    for s in (-1, 1):
        m.peca(f"longarina{s}", (s * 8 - 1.5, 8, z0), (3, 3, 44), pintura=liso(PRETO), slot="longarina")
        m.peca(f"longarinat{s}", (s * 8 - 1.5, 8, z1 - 44), (3, 3, 44), pintura=liso(PRETO), slot="longarina")
        m.peca(f"tanque{s}", (s * 13 - 3.5, 5, z0 + 20), (7, 6, 14), pintura=liso(CROMO * .8), slot="tanque")
        m.peca(f"barro{s}", (s * 14.6 - 2.5, 3, ez[1] + 10), (5, 8, 1), pintura=liso(BORRACHA), slot="barro")
    eixo_rodas(m, 14.6, ez, 7, 4.5)


def caminhao():
    m = Modelo("caminhao", 512, 256)
    cabine(m, 17, -60, -32, 42)
    ez = (-47, 36)
    chassi(m, 17, -34, 58, ez)
    X, Y0, Y1, z0, z1 = 18.5, 12, 55, -29, 60
    branco = np.array((238, 238, 232.))

    def bau(p, n, fora):
        if not fora:
            return tom(branco * .7, p)
        x, y, z = p
        if y < Y0 + 1.6 or y > Y1 - 1.6 or abs(z - z0) < 1.2 or abs(z - z1) < 1.2:
            return tom(CROMO * .9, p)
        if 25 < y < 29:
            return tinta(p, n)
        if abs(x) > 18:
            u = ((52 - z) if x > 0 else (z + 22)) * .5
            if escrita("MUDANÇAS", u, (44 - y) * .5):
                return tinta(p, n)
        return tom(branco * (.95 if abs(z % 8 - .3) < .3 else 1), p)

    def porta(p, n, fora):
        x, y = abs(p[0]), p[1]
        if y < Y0 + 1.6 and x > 12:
            return LANTERNA
        if x < .3 or y < Y0 + 1.6 or y > Y1 - 1.6 or x > 17.4:
            return tom(CROMO * .8, p)
        if 6 < x < 6.8 or x > 14 and abs(y % 12 - 6) < .8:
            return tom(CROMO * .6, p)
        return bau(p, n, fora) if fora else tom(branco * .7, p)
    for i, (a, b) in enumerate(((z0, 1), (1, 31), (31, z1))):
        m.lados(f"bau{i}", (X, Y0, a), (X, Y1, a), (X, Y0, b), (X, Y1, b), bau) if False else None
        m.chapa(f"baud{i}", (X, Y0, a), (X, Y1, a), (X, Y0, b), (X, Y1, b), bau, f"baud{i}")
        m.chapa(f"baue{i}", (-X, Y1, a), (-X, Y0, a), (-X, Y1, b), (-X, Y0, b), bau, f"baue{i}")
        m.topo(f"bauteto{i}", X, Y1, a, X, Y1, b, lambda p, n, f: tom(branco * .97, p))
        m.peca(f"baupiso{i}", (-X, Y0 - 1, a), (2 * X, 1, 30), pintura=liso(PRETO), slot="baupiso")
    m.topo("bau_frente", X, Y0, z0, X, Y1, z0, lambda p, n, f: tom(branco, p))
    m.topo("bau_porta", X, Y1, z1, X, Y0, z1, porta)
    alertas(m, 15.4, -60.2, 60.4, 14)
    return m


def lixo():
    m = Modelo("lixo", 512, 256)
    cabine(m, 17, -58, -31, 42)
    ez = (-45, 26)
    chassi(m, 17, -33, 44, ez)
    X, Y0, Y1, z0, z1 = 18, 11, 50, -28, 30
    verde = np.array((232, 236, 226.))

    def caixa(p, n, fora):
        x, y, z = p
        if not fora:
            return tom(verde * .6, p)
        if abs(x) > 17:
            if abs(z % 14 - 2) < .7:
                return tinta(p, n, .78)
            u = ((25 - z) if x > 0 else (z + 23)) * .62
            if escrita("LIMPEZA", u, (39 - y) * .62):
                return tom(verde, p)
            if 15 < y < 19:
                return tom(verde if int((z + y) / 4) % 2 else (226, 120, 44), p)
        return tinta(p, n)
    for i, (a, b) in enumerate(((z0, 1), (1, z1))):
        m.chapa(f"caixad{i}", (X, Y0, a), (X, Y1 - 4, a), (X, Y0, b), (X, Y1 - 4, b), caixa, f"caixad{i}")
        m.chapa(f"caixae{i}", (-X, Y1 - 4, a), (-X, Y0, a), (-X, Y1 - 4, b), (-X, Y0, b), caixa, f"caixae{i}")
        m.lados(f"ombro{i}", (X, Y1 - 4, a), (X - 5, Y1, a), (X, Y1 - 4, b), (X - 5, Y1, b), claro(.6))
        m.topo(f"cteto{i}", X - 5, Y1, a, X - 5, Y1, b, claro(.6))
        m.peca(f"cpiso{i}", (-X, Y0 - 1, a), (2 * X, 1, 29), pintura=liso(PRETO), slot="cpiso")
    m.topo("caixa_frente", X, Y0, z0, X, Y1 - 4, z0, claro(.6))
    m.topo("caixa_frente2", X, Y1 - 4, z0, X - 5, Y1, z0, claro(.6))
    # compactador: ombros altos, boca aberta atrás e o estribo dos coletores
    m.lados("comp0", (X, Y0 - 2, z1), (X, Y1 - 4, z1), (X, Y0 - 2, z1 + 12), (X, 40, z1 + 16), claro(.5))
    m.lados("comp1", (X, Y0 - 2, z1 + 12), (X, 40, z1 + 16), (X, Y0 - 2, z1 + 20), (X, 24, z1 + 24), claro(.5))
    m.topo("comp_teto", X, Y1 - 4, z1, X, 40, z1 + 16, claro(.5))
    m.topo("caixa_tras", X - 5, Y1, z1, X, Y1 - 4, z1, claro(.6))
    m.topo("comp_costas", X, 40, z1 + 16, X, 31, z1 + 20, lambda p, n, f: tom((226, 120, 44) if int((p[0] + 40) / 4) % 2 else verde, p) if f else tom(PRETO, p))
    m.peca("boca", (-16.5, Y0, z1 + 8), (33, 20, 1), pintura=liso(PRETO * .8))
    m.peca("pa", (-16, 0, 0), (32, 14, 1.5), (0, 16, z1 + 11), (.5, 0, 0), pintura=liso(CROMO * .7))
    m.peca("cuba", (-17, Y0 - 2, z1 + 8), (34, 3, 14), pintura=liso(PRETO))
    m.peca("beira", (-18, Y0 + 1, z1 + 21), (36, 4, 1.5), pintura=lambda p, n, f: LANTERNA if abs(p[0]) > 14.5 and n[2] > .5 else tom((226, 120, 44) if int((p[0] + 40) / 4) % 2 else verde, p))
    m.peca("sacos", (-12, Y0 + 1, z1 + 10), (24, 5, 9), pintura=lambda p, n, f: tom(np.array((44, 46, 52.)) * (1.3 if int(p[0] + p[2]) % 5 == 0 else 1), p, 5))
    m.peca("estribo", (-18, 5, z1 + 23), (36, 1.2, 9), pintura=lambda p, n, f: tom(PRETO * (1.6 if int(p[0] * 2) % 3 == 0 else 1.1), p))
    for s in (-1, 1):
        m.peca(f"braco{s}", (s * 13 - 1, 5.4, z1 + 12), (2, 2, 18), pintura=liso(PRETO), slot="braco")
        m.peca(f"pega{s}", (s * 15.5 - .5, 20, z1 + 24.5), (1, 14, 1), pintura=liso((240, 200, 60)), slot="pega")
        for y in (20, 33):
            m.peca(f"pega{s}{y}", (s * 15.5 - .5, y, z1 + 20.5), (1, 1, 4), pintura=liso((240, 200, 60)), slot="pega_h")
    m.peca("giro_base", (-3, 42, -47), (6, 1, 5), pintura=liso(PRETO))
    m.peca("sinaleiro", (-2, 43, -46.5), (4, 2.6, 4), pintura=lambda p, n, f: ((255, 176, 60, 255), None, (255, 150, 40, 200)))
    alertas(m, 15.4, -58.2, z1 + 23, 14)
    return m


# ------------------------------------------------------------------ Moto
def moto():
    m = Modelo("moto", 256, 128)
    pinta, preto, cromo = (lambda p, n, f: tinta(p, n)), liso(PRETO), liso(CROMO)
    F, T, R = -12.5, 12, 5.5
    m.roda(0, 0, F, R, 2.5)
    m.roda(2, 0, T, R, 2.5)
    for s in (-1, 1):
        tubo(m, f"garfo{s}", (s * 1.9, R, F), (s * 1.9, 16.5, F + 5), .8, cromo, "garfo")
        tubo(m, f"balanca{s}", (s * 2.1, R, T), (s * 2.1, 6.5, 2), 1, preto, "balanca")
        tubo(m, f"mola{s}", (s * 2.6, R + .5, T), (s * 2.6, 13, 8), .9, liso((214, 60, 48)), "mola")
        m.peca(f"escape{s}", (s * 3.4 - .9, 4.4, 2), (1.8, 1.8, 13), pintura=cromo, slot="escape")
        m.peca(f"pedal{s}", (s * 4.2 - 1.6, 4.4, 1.4), (3.2, .7, 1.4), pintura=preto, slot="pedal")
        m.peca(f"punho{s}", (s * 6.4 - 1.6, 17.6, -5.4), (3.2, 1.2, 1.2), pintura=preto, slot="punho")
        m.peca(f"retro{s}", (s * 6 - 1.2, 20.4, -6.4), (2.4, 1.8, .6), pintura=lambda p, n, f: tom((190, 210, 220) if n[2] > .5 else PRETO, p), slot="retro")
        tubo(m, f"haste{s}", (s * 5, 18.2, -5), (s * 5.4, 20.8, -6), .4, preto, "haste_retro")
    m.peca("guidao", (-5.4, 17.8, -5.2), (10.8, .8, .8), pintura=cromo)
    m.peca("farol", (-2.4, 13.6, F + 1), (4.8, 4.8, 3.4), pintura=lambda p, n, f: (NADA if np.hypot(p[0], p[1] - 16) > 2.6 else FAROL if np.hypot(p[0], p[1] - 16) < 2 else tom(CROMO, p)) if abs(n[2]) > .5 else tinta(p, n))
    m.peca("painel", (-2, 18.4, -8), (4, 1.4, 2), pintura=lambda p, n, f: ((150, 220, 230, 255), None, (120, 200, 215, 200)) if n[1] > .5 else tom(PRETO, p))
    m.peca("quadro", (-1.2, 6, -7), (2.4, 2.4, 13), pintura=preto)
    m.peca("motor", (-3.4, 5, -5), (6.8, 6.4, 8), pintura=lambda p, n, f: tom(CROMO * (.62 if int(p[1] * 1.6) % 2 else .95), p))
    m.peca("tanque", (-3.2, 0, 0), (6.4, 5, 10), (0, 11.4, -7.4), (-.08, 0, 0), pintura=lambda p, n, f: tom((244, 244, 238), p) if abs(n[0]) > .5 and 13 < p[1] < 14 else tinta(p, n))
    m.peca("tampa", (-1, 16.6, -4), (2, .6, 2), pintura=cromo)
    m.peca("selim", (-3, 11.6, 2), (6, 2, 7.5), pintura=liso((60, 44, 38)))
    m.peca("selimt", (-2.6, 12.6, 9), (5.2, 2.2, 7), pintura=liso((60, 44, 38)))
    m.peca("rabeta", (-2.4, 10.6, 9), (4.8, 2, 9), pintura=pinta)
    m.peca("lanterna", (-1.6, 11, 18), (3.2, 1.6, .8), pintura=lambda p, n, f: LANTERNA)
    m.peca("placa", (-2.4, 7, 18.4), (4.8, 3, .4), pintura=liso((232, 232, 226)))
    for nome, z, tras in (("lamaf", F, False), ("lamat", T, True)):
        for i in range(3):
            t0, t1 = (.9 + i * .55 for i in (i, i + 1)) if not tras else (.6 + i * .55 for i in (i, i + 1))
            a, b = (z - 6.4 * cos(t0), R + 6.4 * sin(t0)), (z - 6.4 * cos(t1), R + 6.4 * sin(t1))
            m.topo(f"{nome}{i}", 1.9, a[1], a[0], 1.9, b[1], b[0], pinta)

    def casco(p, n, f):                     # capacete: só aparece com um morador na moto
        y, z = p[1], p[2]
        if n[2] < -.5 and 27.6 < y < 31 or abs(n[0]) > .5 and z < 0 and 27.6 < y < 31:
            return tom((34, 40, 54), p)
        return tinta(p, n) if y < 32.5 or abs(p[0]) > .8 else tom((244, 244, 238), p)
    m.peca("capacete", (-4.4, 0, -4.4), (8.8, 8.8, 8.8), (0, 25.4, 4), pintura=lambda p, n, f: casco(p, n, f))
    for i, (s, z) in enumerate(((-1, F + 2), (1, F + 2), (-1, 17), (1, 17))):
        m.peca(f"pisca{i}", (s * 4 - .8, 13.5 if i < 2 else 11, z), (1.6, 1.4, 1.4), pintura=lambda p, n, f: (None, None, (255, 158, 40, 255)), slot="pisca")
    return m


# ------------------------------------------------------------------ Ônibus escolar e rodoviário
def onibus(nome):
    """O mesmo tamanho do ônibus urbano, com outra carroceria."""
    escolar = nome == "escolar"
    m = Modelo(nome, 512, 256)
    X, Y0, Y1, Z = 19, 5, 46 if escolar else 49, 64
    ez, raio, arc = (-41, 38), 7.5, 9
    claro_ = np.array((240, 238, 230.))
    v0, v1 = (24, 39) if escolar else (26, 44)

    def lado(porta):
        def f(p, n, fora):
            y, z = p[1], p[2]
            for e in ez:
                d = np.hypot(z - e, y - raio)
                if d < arc:
                    return NADA
                if d < arc + .9 and fora:
                    return tom(PRETO, p)
            if porta and -59.5 < z < -52 and y < v1 + 1:
                return tom(PRETO * 1.2, p) if min(z + 59.5, -52 - z) < .9 or y < 9 or y > v1 else reflexo(p, fora)
            zm = (z + 64) % 16
            if v0 < y < v1 and 1 < zm < 15 and abs(z) < 63:
                if y > v1 - .8 or y < v0 + .8 or zm < 1.7 or zm > 14.3 or escolar and abs(y - 32) < .3:
                    return tom(PRETO, p)
                return reflexo(p, fora, 1 if escolar else 1.5)
            if not fora:
                return tom(claro_ * .86, p)
            if y < 7.5:
                return tom(PRETO, p)
            if escolar:
                if 14 < y < 21:
                    u = ((20 - z) if p[0] > 0 else (z + 20)) * .72
                    return tom((250, 206, 60) if escrita("ESCOLAR", u, (20.4 - y) * .85) else (34, 34, 36), p)
                return tinta(p, n, .86 if abs(zm - .3) < .3 else 1)
            if not fora:
                return tom(claro_, p)
            onda = 17 + 4 * sin((z + 30) / 26)          # faixa em onda e tampas do bagageiro
            if 8.4 < y < 14.6 and abs(z) < 26 and (abs(z % 13) < .35 or y > 14.2 or y < 8.8):
                return tinta(p, n, .7)
            if onda < y < onda + 3:
                return tom(claro_, p)
            return tinta(p, n) if y < onda or y > v1 else tom(claro_ if y > onda + 3.8 else (226, 168, 60), p)
        return f

    def cara(p, n, fora):
        x, y = abs(p[0]), p[1]
        if y > 40.4:
            if not fora:
                return tom(PRETO, p)
            if x < 17 and 40.8 < y < 45.6:
                t, u = ("ESCOLAR", 6.8) if escolar else ("VIAGEM", 5.9)
                return ((255, 190, 90, 255), None, (255, 176, 70, 255)) if escrita(t, (u - p[0]) * 2, (45 - y) * 2 - .9) else tom((26, 26, 30), p, 1)
            return tinta(p, n)
        if y > 19:
            return (reflexo(p, fora) if x > .35 or not escolar else tom(PRETO, p)) if x < 17.6 and 20 < y < 40 else tom(PRETO, p)
        if not fora:
            return tom(claro_ * .8, p)
        if 10.5 < y < 14.4 and 10.4 < x < 16.6:
            return FAROL
        if 5.4 < y < 8 and x < 4.5:
            return placa(p, 5.4)
        if y < 8 or 10 < y < 15 and x > 9.8:
            return tom(PRETO, p)
        if escolar and 14.6 < y < 18.4 and x < 9:
            return tom((250, 206, 60) if escrita("ESCOLAR", (6.8 - p[0]) * 2, (17.9 - y) * 1.5) else (34, 34, 36), p)
        return tinta(p, n)

    def costas(p, n, fora):
        x, y = abs(p[0]), p[1]
        if not fora:
            return tom(claro_ * .8, p)
        if 11 < y < 19 and x > 14.5:
            return LANTERNA
        if 27 < y < 40 and x < 15:
            return tom(PRETO, p) if x > 14.3 or y < 27.7 or y > 39.3 else reflexo(p, fora)
        if y < 8 or 11 < y < 19 and x < 11 and int(y) % 2:
            return tom(PRETO, p)
        return tinta(p, n)

    m.topo("frente0", X - 1, Y0, -Z, X - 1, 19, -Z, cara)
    m.topo("frente1", X - 1, 19, -Z, X - 1, 40.4, -Z + 2.5, cara)
    m.topo("frente2", X - 1, 40.4, -Z + 2.5, X - 1, Y1, -Z + 5, cara)
    m.topo("costas", X - 1, Y1, Z, X - 1, Y0, Z, costas)
    m.lados("quinaf", (X - 1, Y0, -Z), (X - 1, Y1, -Z + 4.9), (X, Y0, -Z + 1.5), (X, Y1 - .6, -Z + 5.9), lambda p, n, f: tinta(p, n) if p[1] < 19 or p[1] > 41 else tom(PRETO, p))
    teto = lambda p, n, f: (tinta(p, n) if escolar else tom(claro_, p)) if f else tom(claro_ * .9, p)
    for i in range(4):
        z0, z1 = -Z + 32 * i + (1.5 if i == 0 else 0), -Z + 32 * (i + 1)
        zt = -Z + 5 if i == 0 else z0
        for s in (1, -1):
            e = [(X * s, Y0, z0), (X * s, Y1 - .6, zt + (.9 if i == 0 else 0)), (X * s, Y0, z1), (X * s, Y1 - .6, z1)]
            if s < 0:
                e = [e[1], e[0], e[3], e[2]]
            m.chapa(f"lado{'d' if s > 0 else 'e'}{i}", *e, lado(s > 0 and i == 0), f"lado{'d' if s > 0 else 'e'}{i}")
        m.topo(f"teto{i}", X - .4, Y1, zt, X - .4, Y1, z1, teto)
        m.peca(f"piso{i}", (-18, 7, -Z + 1 + 31.5 * i), (36, 1, 31.5), pintura=liso((104, 106, 110)), slot="piso")
    if escolar:
        for i, (x, z) in enumerate(((-13, -61), (9, -61), (-13, 60), (9, 60))):  # luzes de embarque
            m.peca(f"aviso{i}", (x, Y1, z), (4, 3, 2), pintura=lambda p, n, f: ((255, 176, 60, 255), None, (255, 150, 40, 180)) if abs(n[2]) > .5 else tom(PRETO, p), slot="aviso")
    else:
        m.peca("ar", (-11, Y1, 0), (22, 3, 34), pintura=liso(claro_ * .9))
    for i, z in enumerate(ez):
        m.peca(f"poco{i}", (-14.5, 8, z - 9.5), (29, 8, 19), pintura=liso((92, 94, 98)), slot="poco")
    m.peca("painel", (-16, 8, -61), (32, 12, 5), pintura=liso(BANCO2 * .8))
    direcao(m, -11, 22, -53.5, 4, -.9)
    estofo = (70, 74, 82) if escolar else (128, 58, 52)
    for i, (x, z) in enumerate(c3.BANCOS_ONIBUS):
        m.peca(f"assento{i}", (x - 4.5, 12, z - 5), (9, 1.6, 8), pintura=liso(estofo), slot="assento")
        m.peca(f"pe{i}", (x - 1.5, 8, z - 3), (3, 4, 4), pintura=liso(CROMO * .8), slot="pe")
        m.peca(f"encosto{i}", (-4.5, 0, 0), (9, 13 if escolar else 15, 1.5), (x, 13, z + 3), (.10, 0, 0), pintura=liso(estofo), slot="encosto")
    espelhos(m, 20.5, 28, -63)
    eixo_rodas(m, 16.8, ez, raio, 4)
    alertas(m, 16.6, -64.2, 64.2, 15.4)
    return m


# ------------------------------------------------------------------ Metrô: carro da ponta e carro do meio (10 blocos cada)
def metro(ponta):
    m = Modelo("metro_ponta" if ponta else "metro_meio", 512, 512)
    X, Y0, Y1, Z = 21, 3, 46, 79
    aco, azul = np.array((214, 220, 226.)), np.array((38, 92, 168.))
    portas = [(-48, -28), (28, 48)]

    def lado(p, n, fora):
        y, z = p[1], p[2]
        for a, b in portas:
            if a < z < b and 8 < y < 40:
                return NADA
            if a - 1 < z < b + 1 and 7 < y < 41:
                return tom(PRETO, p)
        zm = (z + 28) % 14
        dentro = abs(z) < 28 or 50 < abs(z) < 74
        if 21 < y < 37 and dentro and (1 < zm < 13 or abs(z) > 50):
            borda_ = zm < 1.8 or zm > 12.2 if abs(z) < 28 else min(abs(z) - 50, 74 - abs(z)) < .8
            return tom(PRETO, p) if borda_ or y < 21.8 or y > 36.2 else reflexo(p, fora)
        if not fora:
            return tom((236, 238, 236), p) if y < 42 else ((255, 252, 240, 255), None, (255, 250, 235, 255))
        if y < 6:
            return tom(PRETO, p)
        if 13 < y < 18:
            return tinta(p, n)
        if 18 < y < 18.8:
            return tom((244, 200, 70), p)
        return tom(aco * (.95 if int(y * 2) % 4 == 0 and y < 13 else 1), p)

    def cara(p, n, fora):
        x, y = abs(p[0]), p[1]
        if 39.4 < y < 44:
            return ((255, 190, 90, 255), None, (255, 176, 70, 255)) if fora and escrita("METRO", (4.9 - p[0]) * 2, (43.4 - y) * 1.6) else tom((26, 26, 30), p, 1)
        if 19 < y < 39 and x < 18.6:
            return reflexo(p, fora) if y > 20 and x < 17.6 else tom(PRETO, p)
        if not fora:
            return tom((190, 194, 198), p)
        if 9.5 < y < 13 and 10 < x < 17:
            return FAROL if x > 13.4 else LANTERNA
        if y < 7:
            return tom(PRETO, p)
        return tinta(p, n) if y < 19 else tom(aco, p)

    if ponta:
        m.topo("frente0", X - 3, Y0, -Z, X - 2.4, 19, -Z - .8, cara)
        m.topo("frente1", X - 2.4, 19, -Z - .8, X - 3, 39.4, -Z + 3, cara)
        m.topo("frente2", X - 3, 39.4, -Z + 3, X - 4, Y1 - .6, -Z + 6, cara)
        m.lados("quina", (X - 2.6, Y0, -Z), (X - 3.4, Y1 - 3, -Z + 4.4), (X, Y0, -Z + 5), (X, Y1 - 4, -Z + 8), lambda p, n, f: tinta(p, n) if p[1] < 19 else tom(aco if f else aco * .9, p))
        m.peca("painel", (-17, 8, -Z + 4), (34, 12, 5), pintura=liso(BANCO2 * .8))
        m.peca("cabine_parede", (-20, 8, -57), (40, 34, 1), pintura=lambda p, n, f: reflexo(p, f) if abs(p[0]) < 7 and 22 < p[1] < 38 else tom((226, 228, 226), p))
    else:
        m.topo("frente0", X - .6, Y0, -Z, X - .6, Y1 - 1, -Z, lambda p, n, f: NADA if abs(p[0]) < 7 and 8 < p[1] < 38 else tom(aco * .8, p))
    m.topo("costas", X - .6, Y1 - 1, Z, X - .6, Y0, Z, lambda p, n, f: NADA if abs(p[0]) < 7 and 8 < p[1] < 38 else tom(aco * .8, p))
    m.peca("sanfona", (-9, 7, Z), (18, 33, 2), pintura=lambda p, n, f: NADA if abs(n[2]) > .5 and abs(p[0]) < 7 and p[1] < 38 else tom(PRETO * (1.5 if int(p[1] * 2) % 2 else 1), p))
    z0 = -Z + 5 if ponta else -Z
    passo = (Z - z0) / 5
    for i in range(5):
        a, b = z0 + passo * i, z0 + passo * (i + 1)
        m.chapa(f"ladod{i}", (X, Y0, a), (X, Y1 - 4, a), (X, Y0, b), (X, Y1 - 4, b), lado, f"ladod{i}")
        m.chapa(f"ladoe{i}", (-X, Y1 - 4, a), (-X, Y0, a), (-X, Y1 - 4, b), (-X, Y0, b), lado, f"ladoe{i}")
        m.lados(f"ombro{i}", (X, Y1 - 4, a), (X - 5, Y1, a), (X, Y1 - 4, b), (X - 5, Y1, b), lambda p, n, f: tom(aco if f else (236, 238, 236), p))
        def teto(p, n, f):
            if not f and 9 < abs(p[0]) < 12:
                return (255, 252, 240, 255), None, (255, 250, 235, 255)
            return tom(aco * .92 if f else (236, 238, 236), p)
        m.topo(f"teto{i}", X - 5, Y1, a, X - 5, Y1, b, teto)
        m.peca(f"piso{i}", (-20.5, 6.5, a), (41, 1.5, a3.meio(passo)), pintura=lambda p, n, f: tom((96, 104, 116) if int(p[0] * 3 + p[2] * 7) % 11 else (128, 136, 146), p, 3) if n[1] > .5 else tom(PRETO, p), slot="piso")
    # folhas das portas: deslizam para os lados
    def folha(p, n, fora):
        z, y = abs(abs(p[2]) - 38), p[1]
        if 18 < y < 36 and 2 < z < 8:
            return tom(PRETO, p) if y < 18.8 or y > 35.2 or z < 2.8 or z > 7.2 else reflexo(p, True)
        return tom(PRETO if z < .5 else np.array((236, 196, 70.)) if y < 11 else aco * .96, p)
    for s, t in ((1, "d"), (-1, "e")):
        for i, (a, b) in enumerate(portas):
            for k in (0, 1):
                m.peca(f"porta{t}{i}{k}", (s * (X - .7) - .5, 8, a + 10 * k), (1, 32, 10), pintura=folha, slot=f"porta{i}{k}")
    # bancos ao longo das paredes, balaústres e alças
    for s in (-1, 1):
        t = "d" if s > 0 else "e"
        for i, z in enumerate((-26, -9, 9)):
            m.peca(f"banco{t}{i}", (s * 15.5 - 4.5, 13, z), (9, 1.6, 16.5), pintura=lambda p, n, f: tom(azul * (1 if int(p[2] + 40) % 6 else .7), p), slot="banco")
            m.peca(f"encosto{t}{i}", (s * 19.4 - .5, 14.6, z), (1, 9, 16.5), pintura=liso(azul), slot="encosto")
        m.peca(f"base{t}", (s * 17 - 2.5, 8, -26), (5, 5, 52), pintura=liso((150, 156, 162)), slot="base")
        m.peca(f"barra{t}", (s * 11 - .4, 37, -74 + (20 if ponta else 0)), (.8, .8, 128), pintura=liso((240, 200, 70)), slot="barra")
        for i in range(6):
            m.peca(f"alca{t}{i}", (s * 11 - .4, 32.4, -24 + i * 9.4), (.8, 4.6, 2.4), pintura=lambda p, n, f: tom((236, 236, 232), p) if p[1] < 34.6 else tom(PRETO, p), slot="alca")
    for i, z in enumerate((-38, 0, 38)):
        m.peca(f"mastro{i}", (-.5, 8, z - .5), (1, 37.4, 1), pintura=liso((240, 200, 70)), slot="mastro")
    for i, z in enumerate((-52, 52)):
        m.peca(f"truque{i}", (-14, 0, z - 13), (28, 6.5, 26), pintura=lambda p, n, f: tom(PRETO if int(p[2] / 3) % 2 else PRETO * 1.4, p), slot="truque")
    return m


# ------------------------------------------------------------------ Objetos de rua
def objetos():
    r = []
    laranja, branco = np.array((236, 108, 40.)), np.array((242, 242, 238.))

    def novo(nome, a=64, b=64):
        r.append(Modelo("rua_" + nome, a, b))
        return r[-1]
    m = novo("cone")
    m.peca("base", (-4, 0, -4), (8, 1, 8), pintura=liso(laranja * .8))
    for i, (w, h) in enumerate(((5.5, 3), (4.5, 3), (3.4, 3), (2.4, 2.6))):
        m.peca(f"c{i}", (-w / 2, 1 + i * 3, -w / 2), (w, h, w), pintura=liso(branco if i % 2 else laranja))
    m = novo("barreira", 256, 64)

    def listra(p, n, f):
        return tom(laranja if int((p[0] + p[1] + 64) / 5) % 2 else branco, p) if abs(n[2]) > .5 else tom(branco, p)
    for i, y in enumerate((7, 14)):
        m.peca(f"tabua{i}", (-24, y, -1), (48, 4.5, 2), pintura=listra, slot="tabua")
    for s in (-1, 1):
        for t in (-1, 1):
            m.peca(f"pe{s}{t}", (-1, 0, -1), (2, 20, 2), (s * 20, 0, t * 6), (-t * .3, 0, 0), pintura=liso(CROMO * .8), slot="pe")
        m.peca(f"luz{s}", (s * 20 - 1.5, 19.4, -1.5), (3, 3.5, 3), pintura=lambda p, n, f: ((255, 176, 60, 255), None, (255, 150, 40, 255)), slot="luz")
    m = novo("placa", 128, 64)
    amarelo = np.array((250, 196, 50.))

    def aviso(p, n, f):
        u, v = p[0] * (-1 if n[2] < 0 else 1), p[1] - 19
        if abs(n[2]) < .5:
            return tom(PRETO, p)
        if abs(u) > 11 or abs(v) > 8:
            return tom(PRETO, p)
        return tom(PRETO if escrita("OBRAS", u + 9.5, 6.4 - v) or escrita("DESVIO", (u + 9.8) * 1.17, (-1 - v) * 1.1) else amarelo, p, 1)
    m.peca("chapa", (-12, 10, -.5), (24, 18, 1), pintura=aviso)
    for s in (-1, 1):
        m.peca(f"pe{s}", (s * 8 - .75, 0, -.6), (1.5, 10, 1.5), pintura=liso(CROMO * .8), slot="pe")
        m.peca(f"apoio{s}", (s * 8 - 1, 0, -5), (2, 1, 10), pintura=liso(PRETO), slot="apoio")
    m = novo("buraco", 256, 64)

    def terra(p, n, f):
        d = np.hypot(p[0] / 20, p[2] / 14) + .12 * sin(p[0] * .9) * cos(p[2] * .8)
        if n[1] < .5 or d > 1:
            return NADA
        return tom((62, 52, 44) if d < .72 else (120, 96, 70), p, 9)
    m.peca("chao", (-20, .1, -14), (40, .2, 28), pintura=terra)
    for i, (x, z, w, h) in enumerate(((23, -6, 10, 5), (25, 3, 9, 7), (22, 9, 8, 3))):
        m.peca(f"monte{i}", (x - w / 2, 0, z - w / 2), (w, h, w), pintura=liso((134, 104, 74), 9))
    m.peca("cavalete", (-30, 0, -5), (8, 9, 9), pintura=lambda p, n, f: tom((222, 190, 60) if p[1] > 2 else PRETO, p))
    m = novo("sacos", 128, 64)
    for i, (x, z, w, h, c) in enumerate(((-4, 0, 7, 7, 1), (3.4, 1, 6, 6, 1.25), (0, -4.6, 6, 5, 1.5))):
        m.peca(f"saco{i}", (x - w / 2, 0, z - w / 2), (w, h, w), (0, 0, 0), (0, .3 * i, 0), pintura=(lambda c: lambda p, n, f: tom(np.array((42, 46, 56.)) * c * (1.25 if int(p[0] * 1.3 + p[1]) % 4 == 0 else 1), p, 5))(c))
        m.peca(f"no{i}", (x - 1, h, z - 1), (2, 1.6, 2), (0, 0, 0), (0, .3 * i, 0), pintura=liso((60, 64, 76)))
    m = novo("poca", 256, 64)

    def agua(p, n, f):
        if n[1] < .5:
            return NADA
        g = atan2(p[2], p[0])
        d = np.hypot(p[0] / 24, p[2] / 15) / (1 + .13 * sin(3 * g + 1) + .08 * sin(5 * g))
        if d > 1:
            return NADA
        b = 60 if (p[0] * .8 + p[2]) % 17 < 2.2 else 0
        return None, (96 + b, 122 + b, 146 + b, 150 if d < .9 else 84), None
    m.peca("agua", (-28, .3, -18), (56, .2, 36), pintura=agua)
    return r


# ------------------------------------------------------------------ Sujeira e amassado
def desgaste(m):
    """Duas texturas sobre a pintura já embalada: poeira e barro (mais embaixo) e riscos e mossas."""
    originais = [p.pintura for p in m.pecas]
    saida = []
    for tipo in ("sujeira", "amassado"):
        for p, f in zip(m.pecas, originais):
            def g(q, n, fora, f=f):
                r = f(q, n, fora)
                if not fora or r[0] is None and r[1] is None:
                    return NADA
                x, y, z = q
                if tipo == "sujeira":
                    mancha = .5 + .5 * sin(x * .55 + sin(z * .31) * 2.2) * cos(z * .42 + y * .37)
                    a = max(0, 1.12 - y / 26) * (.55 + .6 * mancha) + (a3.grao(q) + .5) * .25 - (.35 if r[0] is None else 0)
                    return ((116, 92, 64, int(min(235, max(0, a) * 215))), None, None)
                if r[0] is None:
                    trinca = min(abs((x * .9 + y * .6 + z * .35) % 11 - 5), abs((x * -.5 + y * .9 + z * .5) % 13 - 6))
                    return ((236, 242, 246, 170), None, None) if trinca < .22 else NADA
                u, v = (z if abs(n[0]) > .5 else x), (y if abs(n[1]) < .7 else z)
                c = np.hypot((u + 5) % 17 - 8.5, (v * 1.3 + 3) % 15 - 7.5)
                if c < 3.4:
                    return ((20, 20, 24, 120) if c < 2.2 or v % 15 < 7 else (250, 250, 250, 110), None, None)
                if abs((u * .35 + v * 1.1) % 9 - 4) < .2 and (u * .37 + v) % 5 < 3:
                    return ((206, 208, 210, 220), None, None)
                return NADA
            p.pintura = g
        a3.PECAS[:] = m.pecas
        a3.LARG, a3.ALT = m.larg, m.alt
        slots = {}
        for p in m.pecas:
            slots.setdefault(p.slot, p)
        saida.append((tipo, a3.pintar(slots)[0][0]))
    for p, f in zip(m.pecas, originais):
        p.pintura = f
    return saida


def gravar_png(nome, c):
    Image.fromarray(np.clip(c, 0, 255).astype(np.uint8), "RGBA").save(os.path.join(c3.TEX, nome + ".png"), optimize=True)


def java(modelos):
    corpo = []
    for m in modelos:
        for c, camada in enumerate(CAMADAS):
            l = [f"\t\tPartDefinition roda{i} = CarroModel.roda(r, {i}, {c3.num(x)}, {c3.num(y)}, {c3.num(z)});" for i, x, y, z in m.rodas]
            for p in m.pecas:
                if m.tem[p.slot][c]:
                    pai = m.pais[p.nome]
                    n = ", ".join(c3.num(v) for v in (*p.a, *p.tam, *((0, 0, 0) if pai else p.pos), *p.rot))
                    l.append(f'\t\tp({pai or "r"}, "{p.nome}", {p.uv[0]}, {p.uv[1]}, {"true" if p.espelho else "false"}, {n});')
            corpo.append(f"\n\tprivate static LayerDefinition {m.nome}_{camada}() {{\n\t\tMeshDefinition m = new MeshDefinition();\n\t\tPartDefinition r = m.getRoot();\n" + "\n".join(l)
                         + f"\n\t\treturn LayerDefinition.create(m, {m.larg}, {m.alt});\n\t}}")
    casos = "\n".join(f'\t\t\tcase "{m.nome}" -> List.of(' + ", ".join(f"VeiculosPecas::{m.nome}_{c}" for c in CAMADAS) + ");" for m in modelos)
    txt = f'''package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.util.List;
import java.util.function.Supplier;

/** Peças da segunda leva de veículos, do metrô e dos objetos de rua. ARQUIVO GERADO por {{@code arte_fonte/veiculos_3d.py}}. */
final class VeiculosPecas {{
	private VeiculosPecas() {{
	}}

	/** As quatro camadas (pintura, casco, vidro, luz) do modelo. */
	static List<Supplier<LayerDefinition>> camadas(String modelo) {{
		return switch (modelo) {{
{casos}
			default -> throw new IllegalArgumentException(modelo);
		}};
	}}

	private static void p(PartDefinition r, String nome, int u, int v, boolean espelho, float... n) {{
		CarroModel.p(r, nome, u, v, espelho, n[0], n[1], n[2], n[3], n[4], n[5], n[6], n[7], n[8], n[9], n[10], n[11]);
	}}
''' + "\n".join(corpo) + "\n}\n"
    with open(JAVA, "w", encoding="utf-8", newline="\n") as f:
        f.write(txt)


NOVOS = [moto, antigo, perua, conversivel, van, caminhao, lixo, lambda: onibus("escolar"), lambda: onibus("rodoviario"), lambda: metro(True), lambda: metro(False)]


def previa(por, saida):
    W, H = 320, 210
    v = []
    for nome, cor in (("moto", 0xC8342C), ("antigo", 0x8CC4D6), ("perua", 0x4C7562), ("conversivel", 0xCE2F2B), ("van", 0x3C78A8), ("caminhao", 0x35618F), ("lixo", 0x3F8F5B), ("escolar", 0xF2BE2E), ("rodoviario", 0x2F5D73),
                      ("metro_ponta", 0x265CA8), ("metro_meio", 0x265CA8)):
        k = {"moto": .62, "van": 1.25, "caminhao": 1.65, "lixo": 1.6, "escolar": 1.8, "rodoviario": 1.8, "metro_ponta": 2.1, "metro_meio": 2.1}.get(nome, 1)
        for olho in ((-64, 46, -88), (66, 44, 88), (-104, 18, 0)) if nome in por else ():
            v.append((nome, cor, tuple(q * k for q in olho), (0, 12 * min(k, 1.7), 0), 42))
    for m in por.values():
        if m.nome.startswith("rua_"):
            v.append((m.nome, 0xFFFFFF, (-30, 34, -48), (0, 8, 0), 60))
    folha = Image.new("RGB", (W * 3, (H + 22) * ceil(len(v) / 3)), (40, 48, 56))
    d, fonte = ImageDraw.Draw(folha), ImageFont.truetype("arial.ttf", 14)
    for i, (nome, cor, olho, alvo, campo) in enumerate(v):
        x, y = i % 3 * W, i // 3 * (H + 22)
        folha.paste(c3.desenhar(por[nome], cor, W - 4, H, olho, alvo, campo), (x, y + 22))
        d.text((x + 8, y + 3), nome, fill=(235, 235, 235), font=fonte)
    folha.save(saida)


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    novos = [f() for f in NOVOS] + objetos()
    if len(sys.argv) > 2:                           # um modelo por vez: pouca memória
        m = next(m for m in novos if m.nome == sys.argv[2])
        c3.preparar(m)
        previa({m.nome: m}, sys.argv[1])
        sys.exit()
    # Clarão dos faróis no chão: dois feixes que se abrem e somem com a distância.
    x, y = np.meshgrid((np.arange(64) + .5) / 64, (np.arange(128) + .5) / 128)
    longe = 1 - y                                   # 0 junto do carro
    f = sum(np.exp(-((x - .5 - s * .17) / (.12 + .08 * longe)) ** 2) for s in (-1, 1)) * np.clip(longe * 9, 0, 1) * np.clip(1 - longe, 0, 1) ** 1.4
    f = np.clip(f, 0, 1)
    gravar_png("feixe", np.dstack([np.full_like(f, 255), np.full_like(f, 244), np.full_like(f, 205), 255 * f * .62]))
    for m in novos:
        c3.preparar(m)
        for nome, c in zip(CAMADAS, m.camadas):
            gravar_png(f"{m.nome}_{nome}", c)
        m.camadas = [np.clip(c, 0, 255).astype(np.uint8) for c in m.camadas]  # oito vezes menos memória
    java(novos)
    por = {m.nome: m for m in novos}
    velhos = [c3.carro("hatch"), c3.carro("seda"), c3.carro("suv"), c3.carro("picape"), c3.patinete(), c3.bicicleta()]
    for m in velhos:
        c3.preparar(m)
        m.camadas = None
    for m in velhos + [por[n] for n in ("moto", "antigo", "perua", "conversivel", "van", "caminhao")]:
        for tipo, c in desgaste(m):
            gravar_png(f"{m.nome}_{tipo}", c)
    # Os textos novos ficam no espaço de nomes desta área; os de carros_3d.py continuam como estavam.
    lang = os.path.join(c3.RAIZ, "resources", "assets", "espiritismo_%s", "lang", "%s.json")
    antes = {l: open(lang % ("transito", l), encoding="utf-8").read() for l in ("pt_br", "en_us")}
    c3.CORES.clear()
    c3.CORES.update(CORES)
    c3.itens(novos)
    for l, velho in antes.items():
        nomes = {k: v for k, v in json.load(open(lang % ("transito", l), encoding="utf-8")).items() if k.startswith("item.")}
        with open(lang % ("transito", l), "w", encoding="utf-8", newline="\n") as f:
            f.write(velho)
        arq = lang % ("ruas", l)
        tudo = json.load(open(arq, encoding="utf-8")) if os.path.exists(arq) else {}
        c3.escrever(arq, {**tudo, **nomes})
