"""Sons do lazer e das festas, 100% sintetizados com os instrumentos de sons.py: canções da roda de violão (com o mapa de
notas do jogo de ritmo), trilha do filme, músicas das festas, sons da cidade, dos bichos e dos jogos.

Uso:  python arte_fonte/lazer_sons.py [nomes...]     (sem nomes, gera tudo)
Canções: "Ciranda, Cirandinha" é cantiga tradicional; "Ode à Alegria" é de Beethoven (1824); "Noite Feliz" é de F. X. Gruber
(1818), em letra de Pedro Sinzig (m. 1952); a melodia de aniversário é das irmãs Hill (1893) e vai sem letra. O resto é original.
"""
import json
import os
import sys
from concurrent.futures import ProcessPoolExecutor

import numpy as np
from scipy.signal import lfilter, oaconvolve

import sons as s
from sons import SR, TAU, acorde, baixo, banda, filtro, hz, lento, midi, melodia, passaro, por_ciclico, rng_de, ruido_ciclico, sala, soma, tabela, tocar, vazio, vozes

NS = "espiritismo_lazer"
ASSETS = os.path.join(s.RAIZ, "src", "main", "resources", "assets", NS)


# ================================================================ Instrumentos

def corda(m, dur, vel, rng, brilho=.5, zumbe=0.):
    """Corda dedilhada (Karplus-Strong): violão, alaúde e, com zumbido, cítara."""
    f = hz(m)
    p = SR / f
    n = int((dur + .25) * SR)
    k = int(p - .5)
    fr = p - .5 - k                                     # atraso fracionário: afinação exata
    x = np.zeros(n)
    ex = filtro(rng.uniform(-1, 1, k), "low", min(9000, 1200 + 7000 * brilho * vel), 1)
    ex -= ex.mean()
    x[:k] = ex
    g = .996 ** (110 / f) if f < 400 else .993
    a = np.zeros(k + 3)
    a[0] = 1
    a[k], a[k + 1], a[k + 2] = -g * .5 * (1 - fr), -g * .5, -g * .5 * fr
    y = lfilter([1], a, x)
    y = y / (np.max(np.abs(y)) + 1e-9)
    if zumbe:
        y = y + zumbe * filtro(np.tanh(6 * y) - y, "band", (900, 5000), 1)
    y *= np.minimum(1, (n - np.arange(n)) / (.2 * SR)) * vel * .5
    return np.stack([y, y], 1)


def sanfona(m, dur, vel, rng):
    return s.conjunto(m, dur, vel, rng, [1, .7, .55, .5, .3, .28, .2, .12, .1, .06], 2, 5.5, 4, 9, .04, .09, largura=.2) * 1.1


def trompa(m, dur, vel, rng):
    """Chifre soprado: poucos harmônicos e um leve deslize no ataque."""
    return s.conjunto(m, dur, vel, rng, [1, .62, .42, .3, .14, .08], 1, 4.5, 9, 3, .12, .2, sopro=.05, sopro_f=(500, 2500), largura=.05)


def tambor(f, d, rng, ruido=.25, cai=.35):
    n = int(d * SR)
    t = np.arange(n) / SR
    y = np.sin(TAU * np.cumsum(f * (1 + cai * np.exp(-t * 38))) / SR) * np.exp(-t * 5.5 / d)
    y += ruido * filtro(rng.standard_normal(n), "band", (400, 3800), 1) * np.exp(-t * 60)
    y *= np.minimum(1, (n - np.arange(n)) / (.02 * SR))
    return np.stack([y, y], 1) * .7


def chocalho(d, rng, f=(4000, 8500)):
    n = int(d * SR)
    t = np.arange(n) / n
    y = filtro(rng.standard_normal(n), "band", f, 1) * np.sin(np.pi * t ** .5) ** 2
    return np.stack([y, y], 1) * .22


def palma(rng):
    n = int(.13 * SR)
    t = np.arange(n) / SR
    y = np.zeros(n)
    for k in range(6):                                   # várias mãos, quase juntas
        i = int(rng.uniform(0, .022) * SR)
        r = filtro(rng.standard_normal(n - i), "band", (rng.uniform(800, 1100), rng.uniform(2200, 3000)), 1)
        y[i:] += r * np.exp(-t[:n - i] * 75)
    return np.stack([y, y], 1) * .3


PERC = {"zabumba": lambda r: tambor(62, .42, r, .12), "bacalhau": lambda r: tambor(210, .09, r, .9), "triangulo": lambda r: triangulo(.12), "triangulo_solto": lambda r: triangulo(.5),
        "rum": lambda r: tambor(84, .5, r, .3), "rumpi": lambda r: tambor(150, .28, r, .4), "le": lambda r: tambor(235, .16, r, .55), "agogo1": lambda r: agogo(780), "agogo2": lambda r: agogo(1040),
        "tabla_ge": lambda r: tambor(92, .5, r, .15, -.25), "tabla_na": lambda r: tambor(330, .2, r, .5, .02), "dum": lambda r: tambor(98, .32, r, .3), "tek": lambda r: tambor(420, .08, r, 1.1, 0),
        "palma": palma, "chocalho": lambda r: chocalho(.09, r), "baque": lambda r: tambor(130, .12, r, .35)}


def triangulo(d):
    n = int((d + .1) * SR)
    t = np.arange(n) / SR
    y = sum(g * np.sin(TAU * f * t) for f, g in ((3140, .5), (4710, .4), (7030, .2))) * np.exp(-t * 4 / d) * np.minimum(1, (n - np.arange(n)) / 800)
    return np.stack([y, y], 1) * .1


def agogo(f):
    n = int(.3 * SR)
    t = np.arange(n) / SR
    y = (np.sin(TAU * f * t) + .5 * np.sin(TAU * f * 1.51 * t) + .3 * np.sin(TAU * f * 2.7 * t)) * np.exp(-t * 18)
    return np.stack([y, y], 1) * .2


INST = {"corda": lambda m, d, v, r: corda(m, d, v, r), "alaude": lambda m, d, v, r: corda(m, d, v, r, .75, .06), "citara": lambda m, d, v, r: corda(m, d, v, r, .95, .3), "sanfona": sanfona, "trompa": trompa}


class Faixa:
    """Partitura em tempo fixo: o jogo de ritmo e o filme dependem do relógio."""

    def __init__(self, nome, bpm, tempos, cauda=1.2, t60=1.4, sala_=.35):
        self.r, self.seg, self.tempos, self.t60, self.mix = rng_de(nome), 60 / bpm, tempos, t60, sala_
        self.x = vazio(tempos * self.seg + cauda)
        self.memoria = {}

    def nota(self, inst, b, d, m, v):
        ch = (inst, m, round(d, 3), round(v, 2))
        if ch not in self.memoria:
            r = rng_de(ch)
            self.memoria[ch] = INST[inst](m, d * self.seg, v, r) if inst in INST else tocar(inst, m, d * self.seg, v, r)
        soma(self.x, self.memoria[ch], b * self.seg)

    def linha(self, inst, b0, texto, v, transp=0, ligado=1.):
        for t, d, m in melodia(texto):
            self.nota(inst, b0 + t, d * ligado, m + transp, v)

    def acordes(self, inst, b0, nomes, dur, v, padrao, centro=57, grave=40):
        """padrao: lista de (tempo, 'B' | 'A' | índice): baixo, acorde rasgado ou uma nota."""
        for i, vz in enumerate(vozes(nomes, centro)):
            for t, q in padrao:
                b = b0 + i * dur + t
                if q == "B":
                    self.nota(inst, b, 1.4, baixo(nomes[i], grave), v)
                elif q == "A":
                    for k, m in enumerate(vz):
                        self.nota(inst, b + k * .03, .9, m, v * .75)
                else:
                    self.nota(inst, b, 1.2, vz[q % len(vz)] + 12 * (q // len(vz)), v * .8)

    def ritmo(self, b0, tempos, ciclo, toques, v=1.):
        for q, ts in toques.items():
            for c in np.arange(0, tempos, ciclo):
                for t in ts:
                    if c + t < tempos:
                        soma(self.x, PERC[q](self.r) * v * self.r.uniform(.85, 1.05), (b0 + c + t) * self.seg)

    def pronta(self):
        x = self.x + self.mix * oaconvolve(self.x, sala(self.t60, self.t60 + .5, 1.4), axes=0)[:len(self.x)]
        f = int(.6 * SR)
        x[-f:] *= (.5 * (1 + np.cos(np.pi * np.arange(f) / f)))[:, None]
        return x


# ================================================================ Roda de violão: canção + mapa do jogo

RASGA = [(0, "B"), (1, "A"), (1.5, "A"), (2, "B"), (3, "A")]
VALSA = [(0, "B"), (1, "A"), (2, "A")]
CANCOES = {
    # nome: título, bpm, tempos por acorde, padrão, acordes, melodia (com versos: "|" separa), crédito
    "ciranda": ("Ciranda, Cirandinha", "Cantiga tradicional", 116, 4, RASGA, ["G", "G", "Am", "D7", "Am", "D7", "Am D7", "G"],
                [("Ciranda, cirandinha,", "D4:.5 D4:.5 G4:1 G4:1 B4:1 B4:1 D5:1 D5:1 r:1"), ("vamos todos cirandar!", "C5:1 B4:1 A4:1 D5:1 B4:1 A4:1 G4:1 r:1"),
                 ("Vamos dar a meia-volta,", "B4:1 D5:1 C5:1 B4:1 A4:1 F#4:1 D4:2"), ("volta e meia vamos dar.", "C5:1 A4:1 B4:1 G4:1 A4:1 F#4:1 G4:2")], 2),
    "alegria": ("Ode à Alegria", "Beethoven, 1824", 108, 4, RASGA, ["D", "A7", "D", "A7", "D", "A7", "D", "D"],
                [("Lá, lá, lá, lá, vem chegando", "F#4:1 F#4:1 G4:1 A4:1 A4:1 G4:1 F#4:1 E4:1"), ("a manhã no quarteirão!", "D4:1 D4:1 E4:1 F#4:1 F#4:1.5 E4:.5 E4:2"),
                 ("Lá, lá, lá, lá, quem é vizinho", "F#4:1 F#4:1 G4:1 A4:1 A4:1 G4:1 F#4:1 E4:1"), ("já chegou de violão!", "D4:1 D4:1 E4:1 F#4:1 E4:1.5 D4:.5 D4:2")], 2),
    "quintal": ("Quintal da Minha Avó", "Canção original do mod", 96, 4, [(0, "B"), (.5, 1), (1, 2), (1.5, "A"), (2, "B"), (2.5, 1), (3, "A"), (3.5, 2)], ["C", "Am", "Dm", "G7", "C", "Am", "Dm G7", "C"],
                [("No quintal da minha avó", "E4:.5 G4:.5 G4:1 A4:.5 G4:.5 E4:1 G4:3 r:1"), ("tem um pé de sabiá.", "F4:.5 A4:.5 A4:1 G4:.5 F4:.5 D4:1 G4:3 r:1"),
                 ("Quem chegar cansado e só", "E4:.5 G4:.5 G4:1 C5:.5 B4:.5 A4:1 G4:3 r:1"), ("puxa um banco e vem cantar!", "F4:.5 A4:.5 G4:1 F4:.5 E4:.5 D4:1 C4:3 r:1")], 2),
    "noite_feliz": ("Noite Feliz", "F. X. Gruber, 1818", 84, 3, VALSA, ["C", "C", "C", "C", "G7", "G7", "C", "C", "F", "F", "C", "C", "F", "F", "C", "C", "G7", "G7", "C", "C", "C", "G7", "C", "C"],
                    [("Noite feliz!", "G4:1.5 A4:.5 G4:1 E4:3"), ("Noite feliz!", "G4:1.5 A4:.5 G4:1 E4:3"), ("Ó Senhor,", "D5:2 D5:1 B4:3"), ("Deus de amor,", "C5:2 C5:1 G4:3"),
                     ("pobrezinho nasceu em Belém.", "A4:2 A4:1 C5:1.5 B4:.5 A4:1 G4:1.5 A4:.5 G4:1 E4:3"), ("Eis, na lapa, Jesus, nosso bem.", "A4:2 A4:1 C5:1.5 B4:.5 A4:1 G4:1.5 A4:.5 G4:1 E4:3"),
                     ("Dorme em paz, ó Jesus!", "D5:2 D5:1 F5:1.5 D5:.5 B4:1 C5:3 E5:3"), ("Dorme em paz, ó Jesus!", "C5:1 G4:1 E4:1 G4:1.5 F4:.5 D4:1 C4:6")], 1),
}


def cancao(nome):
    """(áudio, mapa): introdução de dois compassos e as voltas. Pistas 0 a 3 seguem a altura da melodia."""
    titulo, credito, bpm, comp, pad, acs, versos, voltas = CANCOES[nome]
    total = sum(d for _, t in versos for d in [sum(float(k.partition(":")[2] or 1) for k in t.split())])
    f = Faixa("cancao_" + nome, bpm, comp * 2 + total * voltas + comp, 2)
    b0 = comp * 2
    ini = [acs[0].split()[0]] * 2
    f.acordes("corda", 0, ini, comp, .62, pad)
    alturas = sorted({m for _, t in versos for _, _, m in melodia(t)})
    lim = [np.quantile(alturas, q) for q in (.25, .5, .75)]
    notas, letra, ultima = [], [], -9
    for v in range(voltas):
        for i, a in enumerate(acs):
            ps = a.split()
            for k, q in enumerate(ps):
                f.acordes("corda", b0 + i * comp + k * comp / len(ps), [q], comp, .62, pad if len(ps) == 1 else [(0, "B"), (1, "A")])
        t0 = b0
        for frase, mel in versos:
            letra.append({"t": round(t0 * f.seg, 3), "texto": frase})
            for t, d, m in melodia(mel):
                f.nota("corda", t0 + t, d * 1.1, m + 12, .8)
                f.nota("flauta", t0 + t, d * .92, m + 12, .26 + .1 * v)
                f.nota("corou" if d < 1 else "coroa", t0 + t, d * .95, m, .3 + .12 * v)
                seg = (t0 + t) * f.seg
                if seg - ultima >= .27:                    # leve: nada mais rápido que quatro toques por segundo
                    p = int(sum(m > q for q in lim))
                    if notas and notas[-1][1] == p and seg - ultima < .4:
                        p = (p + 1) % 4
                    notas.append([round(seg, 3), p, round(d * f.seg, 3) if d >= 2 else 0])
                    ultima = seg
            t0 += sum(float(k.partition(":")[2] or 1) for k in mel.split())
        f.ritmo(b0, total, comp, {"palma": [1, 3] if comp == 4 else []}, .35 if v == 0 else .6)
        b0 += total
    f.acordes("corda", b0, [acs[-1]], comp, .6, [(0, "B"), (.1, "A")])
    return f.pronta(), {"titulo": titulo, "credito": credito, "bpm": bpm, "compasso": comp, "duracao": round((b0 + comp) * f.seg, 2), "notas": notas, "letra": letra}


# ================================================================ Trilha do filme "A Semente" (64 s exatos, 90 bpm = 96 tempos)

def filme():
    f = Faixa("filme", 90, 96, 0, 2., .5)
    P = [(0, "B"), (1, 0), (1.5, 1), (2, 2), (3, 1), (3.5, 0)]
    # Cartela (0-4 s), cidade cinza (4-14), semente (14-24), chuva (24-32), broto (32-42), roda de gente (42-56), fim (56-64)
    f.acordes("piano", 0, ["C", "G"], 3, .4, [(0, "B"), (.5, 0), (1, 1), (1.5, 2)])
    f.acordes("piano", 6, ["Am", "Em", "F", "E"], 3.75, .42, [(0, "B"), (1, 0), (2, 1), (3, 0)], 55)
    f.linha("violoncelo", 6, "A3:2 C4:1.75 | B3:2 G3:1.75 | A3:2 F3:1.75 | G#3:3.75", .5)
    f.acordes("piano", 21, ["C", "G", "Am", "F"], 3.75, .46, [(0, "B"), (.75, 0), (1.5, 1), (2.25, 2), (3, 1)])
    f.linha("flauta", 21, "E5:1.5 G5:1.5 E5:.75 | D5:2.25 B4:1.5 | C5:1.5 E5:1.5 A4:.75 | A4:1 G4:2.75", .5)
    f.acordes("piano", 36, ["Dm", "Am", "Dm", "G7"], 3, .36, [(k * .5, k % 3 + 3) for k in range(6)], 62)
    f.linha("violoncelo", 36, "D4:3 | C4:3 | F3:3 | G3:3", .5)
    f.acordes("piano", 48, ["C", "Em", "F", "G"], 3.75, .5, [(0, "B"), (.75, 0), (1.5, 1), (2.25, 2), (3, 1)])
    f.linha("flauta", 48, "C5:.75 D5:.75 E5:1.5 G5:.75 | B5:2.25 G5:1.5 | A5:1.5 C6:1.5 A5:.75 | G5:3.75", .52)
    f.acordes("piano", 63, ["C", "G", "Am", "F", "C", "G", "F"], 3, .56, [(0, "B"), (1, "A"), (1.5, 1), (2, "A")])
    f.linha("sanfona", 63, "E5:1 G5:1 C6:1 | B5:1 A5:.5 G5:1.5 | C6:1 B5:1 A5:1 | A5:1 F5:2 | G5:1 E5:1 C5:1 | D5:1 E5:.5 D5:1.5 | F5:1.5 A5:1.5", .34)
    f.ritmo(63, 21, 3, {"palma": [1, 2], "zabumba": [0]}, .4)
    f.acordes("piano", 84, ["C", "F", "C"], 3, .44, [(0, "B"), (.5, 0), (1, 1), (1.5, 2), (2, 4)])
    f.linha("flauta", 84, "G5:3 | A5:3 | E5:4", .42)
    f.nota("sino", 90, 5, midi("C6"), .4)
    x = f.pronta()
    return x[:64 * SR]


# ================================================================ Músicas das festas (cerca de meio minuto, em laço)

def f_junina():
    f = Faixa("junina", 132, 64, .1, .8, .2)
    a = ["D", "D", "A7", "D", "G", "D", "A7", "D"]
    for v in range(2):
        f.linha("sanfona", 32 * v, "F#5:.5 A5:.5 A5:.5 F#5:.5 D5:1 F#5:1 | G5:.5 F#5:.5 E5:.5 D5:.5 F#5:2 | E5:.5 G5:.5 G5:.5 E5:.5 C#5:1 E5:1 | F#5:.5 E5:.5 D5:.5 E5:.5 F#5:2 |"
                "B5:.5 B5:.5 A5:.5 G5:.5 B5:1 D6:1 | A5:.5 A5:.5 F#5:.5 D5:.5 F#5:2 | G5:.5 F#5:.5 E5:.5 G5:.5 F#5:.5 E5:.5 C#5:1 | D5:1 F#5:.5 E5:.5 D5:2", .5)
        f.acordes("corda", 32 * v, a, 4, .5, [(0, "B"), (1, "A"), (1.5, "A"), (2, "B"), (3, "A"), (3.5, "A")])
    f.ritmo(0, 64, 2, {"zabumba": [0, .75], "bacalhau": [1.5], "triangulo": [0, .25, .75, 1, 1.25, 1.75], "triangulo_solto": [.5, 1.5]}, .8)
    return f.pronta()


def f_natal():
    f = Faixa("natal", 88, 72, 2, 2.4, .6)
    mel = " ".join(t for _, t in CANCOES["noite_feliz"][6])
    f.linha("sino", 0, mel, .5, 12)
    f.linha("coroa", 0, mel, .34)
    f.acordes("harpa", 0, CANCOES["noite_feliz"][5], 3, .4, [(0, "B"), (.5, 0), (1, 1), (1.5, 2), (2, 1), (2.5, 0)])
    return f.pronta()


def f_pascoa():
    f = Faixa("pascoa", 104, 48, 1.5, 2.2, .5)
    f.acordes("harpa", 0, "F C Dm Bb F C Bb F".split() * 2, 3, .42, [(0, "B"), (.5, 0), (1, 1), (1.5, 2), (2, 3), (2.5, 2)])
    f.linha("flauta", 0, "C5:1 F5:1 A5:1 | G5:2 E5:1 | F5:1 D5:1 F5:1 | D5:2 r:1 | C5:1 F5:1 A5:1 | C6:2 G5:1 | Bb5:1 A5:1 G5:1 | F5:3", .5)
    f.linha("flauta", 24, "C5:1 F5:1 A5:1 | G5:2 E5:1 | F5:1 D5:1 F5:1 | D5:2 r:1 | C5:1 F5:1 A5:1 | C6:2 G5:1 | Bb5:1 G5:1 E5:1 | F5:3", .5)
    f.linha("coroa", 24, "A4:3 | G4:3 | F4:3 | F4:3 | A4:3 | G4:3 | F4:3 | F4:3", .34)
    f.linha("sino", 24, "F6:6 C6:6 F6:6 A5:6", .3)
    return f.pronta()


def f_rosh():
    """Ré frígio dominante (a mesma cor do klezmer), clarineta de sopro e, no começo, o toque do shofar."""
    f = Faixa("rosh", 100, 56, .6, 1.4, .35)
    f.linha("trompa", 0, "A3:.4 E4:3 r:.6", .7)
    f.linha("trompa", 4, "A3:.3 E4:.9 A3:.3 E4:.9 A3:.3 E4:1.1", .6)
    ac = "D D Gm D Cm Cm D D".split()
    f.acordes("alaude", 8, ac + ac[:4], 4, .5, [(0, "B"), (1, "A"), (2, "B"), (3, "A"), (3.5, 1)])
    f.linha("flauta", 8, "D5:1 Eb5:.5 F#5:.5 G5:1 F#5:1 | A5:1.5 G5:.5 F#5:2 | G5:.5 A5:.5 Bb5:1 A5:.5 G5:.5 F#5:1 | F#5:.5 Eb5:.5 D5:3 | C5:.5 Eb5:.5 G5:1 F#5:.5 Eb5:.5 C5:1 |"
            "Eb5:1 F#5:.5 Eb5:.5 C5:2 | D5:.5 Eb5:.5 F#5:.5 G5:.5 A5:1 F#5:1 | Eb5:1 D5:3", .52)
    f.linha("corou", 40, "D4:4 | F#4:4 | G4:4 | F#4:4", .4)
    f.linha("flauta", 40, "A5:1 F#5:1 Eb5:1 D5:1 | F#5:2 A5:2 | Bb5:1 A5:1 G5:1 F#5:1 | Eb5:1 D5:3", .45)
    f.ritmo(8, 48, 4, {"dum": [0, 2.5], "tek": [1, 3]}, .45)
    return f.pronta()


def f_eid():
    f = Faixa("eid", 104, 48, .4, 1.2, .3)
    ac = "D D Gm D Eb Cm D D".split()
    f.acordes("alaude", 0, ac + ac[:4], 4, .42, [(0, "B"), (2, "B"), (3, 0)])
    m = "A4:.5 Bb4:.5 A4:.5 G4:.5 F#4:1 G4:1 | A4:1 D5:1 C5:.5 Bb4:.5 A4:1 | Bb4:.5 A4:.5 G4:.5 A4:.5 Bb4:1 G4:1 | A4:.5 G4:.5 F#4:3 | Eb4:.5 F#4:.5 G4:1 A4:.5 G4:.5 F#4:1 | G4:.5 F#4:.5 Eb4:.5 D4:.5 Eb4:2 | F#4:.5 G4:.5 A4:1 G4:.5 F#4:.5 Eb4:1 | D4:4"
    f.linha("alaude", 0, m, .8, 0, 1.2)
    f.linha("flauta", 32, " ".join(m.replace("|", " ").split()[:20]), .4, 12)
    f.ritmo(0, 48, 4, {"dum": [0, 2], "tek": [.5, 1.5, 2.5, 3, 3.5], "chocalho": [0, 1, 2, 3]}, .6)
    return f.pronta()


def f_diwali():
    f = Faixa("diwali", 112, 56, .5, 1.6, .35)
    for b in range(0, 56, 2):
        for m, v in ((38, .3), (45, .25), (50, .22)):
            f.nota("citara", b + (m - 38) * .06, 2.2, m, v)
    f.linha("citara", 0, "D4:1 E4:.5 F#4:.5 A4:1 B4:1 | A4:1 F#4:.5 E4:.5 D4:2 | F#4:.5 A4:.5 B4:1 D5:1 B4:1 | A4:4 | D5:.5 C#5:.5 B4:.5 A4:.5 B4:1 F#4:1 | A4:.5 F#4:.5 E4:1 D4:2 | E4:.5 F#4:.5 A4:.5 B4:.5 D5:1 E5:1 | D5:4 |"
            "F#5:.5 E5:.5 D5:1 B4:.5 D5:.5 E5:1 | D5:.5 B4:.5 A4:1 F#4:2 | A4:.5 B4:.5 A4:.5 F#4:.5 E4:1 F#4:1 | D4:4 | D4:1 A4:1 D5:2 | D5:4", .85, 0, 1.3)
    f.ritmo(8, 48, 4, {"tabla_ge": [0, 1.5, 2.5], "tabla_na": [.5, 1, 2, 3, 3.5], "chocalho": [1, 3]}, .55)
    return f.pronta()


def f_vesak():
    f = Faixa("vesak", 58, 28, 2.5, 3.2, .8)
    for b, m in ((0, "D3"), (8, "D3"), (16, "A2"), (24, "D3")):       # tigelas cantantes
        for k, v in ((0, .55), (12, .3), (19, .16)):
            f.nota("sino", b, 7, midi(m) + 12 + k, v)
    f.linha("flauta", 2, "A4:2 B4:1 D5:3 | E5:1 D5:1 B4:4 | A4:2 F#4:1 E4:3 | F#4:1 A4:1 D5:4", .5)
    f.linha("corou", 0, "D3:7 A3:7 D3:7 D3:6", .34)
    return f.pronta()


def f_iemanja():
    """Toque de ijexá, com agogô, tambores e um coro sem palavras."""
    f = Faixa("iemanja", 92, 48, .5, 1.6, .4)
    f.ritmo(0, 48, 4, {"agogo2": [0, .5, 1.5, 2.5], "agogo1": [1, 2, 3, 3.5], "rum": [0, 1.75, 2.5], "rumpi": [.5, 1, 2, 3], "le": [.25, .75, 1.25, 1.75, 2.25, 2.75, 3.25, 3.75], "chocalho": [0, 1, 2, 3]}, .5)
    f.linha("coroo", 8, "G4:1.5 A4:.5 C5:2 | D5:1 C5:1 A4:2 | G4:1.5 A4:.5 C5:1 A4:1 | G4:4 | E4:1.5 G4:.5 A4:2 | C5:1 A4:1 G4:2 | E4:1 G4:1 A4:1 G4:1 | E4:1 D4:1 C4:2", .62)
    f.linha("coroo", 40, "G4:1.5 A4:.5 C5:2 | A4:1 G4:3", .5)
    f.acordes("corda", 8, "C F Am G C F G C C F".split(), 4, .34, [(0, "B"), (1, "A"), (2.5, "A")])
    return f.pronta()


def f_livro():
    f = Faixa("livro", 76, 40, 2, 2.2, .5)
    f.acordes("piano", 0, "F C/E Dm Bb F/A Gm7 C F Bb F".split(), 4, .42, [(0, "B"), (.5, 0), (1, 1), (1.5, 2), (2, 3), (2.5, 2), (3, 1), (3.5, 0)])
    f.linha("violoncelo", 0, "A4:2 C5:1 F5:1 | E5:3 C5:1 | D5:2 A4:2 | Bb4:4 | C5:2 F5:1 A5:1 | G5:2 D5:2 | E5:1 F5:1 G5:2 | F5:4 | D5:2 F5:2 | F5:4", .5, -12)
    f.linha("flauta", 16, "A4:2 C5:2 | Bb4:4 | C5:2 Bb4:2 | A4:4 | F5:4 | C5:4", .36)
    return f.pronta()


def f_aniversario():
    f = Faixa("aniversario", 120, 27, 1, 1., .25)
    m = "C4:.75 C4:.25 D4:1 C4:1 F4:1 E4:2 C4:.75 C4:.25 D4:1 C4:1 G4:1 F4:2 C4:.75 C4:.25 C5:1 A4:1 F4:1 E4:1 D4:1 Bb4:.75 Bb4:.25 A4:1 F4:1 G4:1 F4:3"
    f.linha("sanfona", 0, m, .5, 12)
    f.linha("corda", 0, m, .7, 12)
    f.acordes("corda", 1, "F C C F F Bb F F".split(), 3, .5, VALSA)
    f.ritmo(1, 24, 1, {"palma": [0]}, .7)
    return f.pronta()


def f_feira():
    """Chorinho leve para a feira de fim de semana."""
    f = Faixa("feira", 108, 48, .2, .9, .2)
    f.acordes("corda", 0, "G Em Am D7 G E7 Am D7 C Cm G E7 A7 D7 G G".split()[:12], 4, .5, [(0, "B"), (.75, "A"), (1.5, "A"), (2, "B"), (2.75, "A"), (3.5, "A")])
    f.linha("flauta", 0, "D5:.5 G5:.5 F#5:.25 G5:.25 A5:.5 G5:.5 D5:.5 B4:1 | E5:.5 G5:.5 B5:.5 A5:.25 G5:.25 E5:1 G5:1 | C5:.5 E5:.5 A5:.5 G5:.25 F#5:.25 E5:1 C5:1 | D5:.5 F#5:.5 A5:.5 C6:.5 B5:.5 A5:.5 F#5:1 |"
            "G5:.5 B5:.5 A5:.25 G5:.25 F#5:.5 G5:1 D5:1 | E5:.5 G#5:.5 B5:.5 D6:.5 C6:.5 B5:.5 G#5:1 | A5:.5 C6:.5 B5:.25 A5:.25 G5:.5 E5:1 C5:1 | D5:.5 E5:.5 F#5:.5 A5:.5 C6:1 A5:1 |"
            "G5:1 E5:.5 C5:.5 E5:1 G5:1 | G5:1 Eb5:.5 C5:.5 Eb5:2 | D5:.5 G5:.5 B5:.5 A5:.5 G5:1 D5:1 | G5:2 r:2", .55)
    f.ritmo(0, 48, 2, {"chocalho": [0, .25, .5, .75, 1, 1.25, 1.5, 1.75], "baque": [.75, 1.5]}, .4)
    return f.pronta()


# ================================================================ Cidade

def passaros_manha():
    rng, n = rng_de("passaros_manha"), 24 * SR
    x = .25 * ruido_ciclico(n, rng, lambda f: banda(f, 500, 1.)) * lento(n, rng, (2, 5), .6)
    ir = sala(1.4, 1.7, 1.5)[:, 0]
    t = .3
    while t < 23.5:
        c = np.concatenate([passaro(rng, int(rng.integers(3))), np.zeros(SR)])
        g = rng.uniform(.25, 1.)
        por_ciclico(x, (c + .5 * oaconvolve(c, ir)[:len(c)]) * g * 1.4, t * SR)
        t += rng.uniform(.35, 1.5)
    return x


def grilos():
    rng, n = rng_de("grilos"), 18 * SR
    x = .16 * ruido_ciclico(n, rng, lambda f: banda(f, 350, 1.))
    for k in range(7):
        f0, passo, fase, g = rng.uniform(3300, 4300), 18 / int(rng.integers(16, 28)), rng.uniform(0, 1), rng.uniform(.12, .6)
        d = int(.034 * SR)
        t = np.arange(d) / SR
        tri = np.sin(TAU * f0 * t) * np.sin(np.pi * np.arange(d) / d) ** 1.5
        for c in np.arange(0, 18 - 1e-6, passo):
            for j in range(3):
                por_ciclico(x, tri * g, (c + fase + j * .048) * SR)
    for c in (4.2, 11.5):                                               # um sapinho ao longe
        d = int(.12 * SR)
        t = np.arange(d) / SR
        for j in (0, .3):
            por_ciclico(x, np.sin(TAU * (620 + 1500 * t) * t) * np.sin(np.pi * np.arange(d) / d) * .3, (c + j) * SR)
    return x


def burburinho(nome="burburinho", vozes_=12, seg=20):
    rng, n = rng_de(nome), seg * SR
    x = .14 * ruido_ciclico(n, rng, lambda f: banda(f, 300, 1.))
    vz = np.zeros((n, 1))
    for _ in range(vozes_):
        f0 = rng.uniform(110, 260)
        pos = rng.uniform(0, seg)
        for _ in range(4):
            for _ in range(int(rng.integers(3, 9))):
                d = rng.uniform(.1, .22)
                k = int(d * SR)
                tab = tabela(s.harm_coro(int(round(69 + 12 * np.log2(f0 / 440))), "uao"[int(rng.integers(3))]))
                fase = np.cumsum(f0 * (1 + rng.uniform(-.1, .1) + np.linspace(.05, -.06, k))) / SR
                por_ciclico(vz, np.interp((fase % 1) * 4096, np.arange(4096), tab) * np.sin(np.linspace(0, np.pi, k)) * rng.uniform(.4, 1), pos * SR)
                pos += d
            pos += rng.uniform(.5, 2.5)
    f = np.fft.rfftfreq(n, 1 / SR)
    vz = np.fft.irfft(np.fft.rfft(vz, axis=0) * (1 / (1 + (f / 1500) ** 4))[:, None], n, axis=0)
    return x + vz / np.std(vz) * .8


def fabrica():
    rng, n = rng_de("fabrica"), 12 * SR
    t = np.arange(n) / n
    x = .5 * ruido_ciclico(n, rng, lambda f: banda(f, 160, .8))
    for f, g in ((60, .4), (120, .3), (180, .12)):
        x[:, 0] += g * np.sin(TAU * f * 12 * t)
    for k in range(12):
        por_ciclico(x, tambor(110, .22, rng, .5)[:, 0] * .5, k * SR)
        por_ciclico(x, filtro(rng.standard_normal(int(.3 * SR)), "band", (900, 2600), 1) * np.sin(np.linspace(0, np.pi, int(.3 * SR))) ** 2 * .2, (k + .5) * SR)
    return x


def sino_igreja():
    x = vazio(9)
    for k in range(3):
        n = int(6 * SR)
        t = np.arange(n) / SR
        y = sum(g * np.sin(TAU * 311 * r * t + r) * np.exp(-t * d) for r, g, d in ((.5, .5, .55), (1, 1, .8), (1.2, .55, 1.1), (1.5, .3, 1.5), (2, .5, 1.6), (2.67, .2, 2.6), (4.1, .1, 5)))
        y *= np.minimum(1, t / .004) * np.minimum(1, (n - np.arange(n)) / SR)
        soma(x, np.stack([y, y], 1) * .3, 1.5 * k)
    return s.acabar(x, 3, .5, 1.5)


def apito_fabrica():
    n = int(3.2 * SR)
    t = np.arange(n) / SR
    f = 392 * (1 - .12 * np.exp(-t * 7)) * (1 - .1 * np.clip((t - 2.6) / .5, 0, 1))
    fase = TAU * np.cumsum(f) / SR
    y = sum(g * np.sin(k * fase) for k, g in ((1, 1), (1.26, .7), (1.5, .6), (2, .2)))
    y = y * np.minimum(1, t / .15) * np.clip((3 - t) / .5, 0, 1)
    y += .15 * filtro(rng_de("apito").standard_normal(n), "band", (800, 3000), 1) * np.clip((3 - t) / .5, 0, 1)
    return s.acabar(np.stack([y, y], 1) * .3, 2.5, .5, .3)


def galo():
    x = vazio(2.6)
    t0 = .05
    for d, f1, f2, f3 in ((.16, 520, 700, 640), (.13, 640, 760, 700), (.3, 700, 980, 900), (.75, 860, 1040, 560)):
        k = int(d * SR)
        u = np.linspace(0, 1, k)
        f = np.where(u < .35, f1 + (f2 - f1) * u / .35, f2 + (f3 - f2) * (u - .35) / .65) * (1 + .012 * np.sin(TAU * 24 * u * d))
        fase = TAU * np.cumsum(f) / SR
        y = sum(g * np.sin(h * fase) for h, g in ((1, .6), (2, 1), (3, .7), (4, .3), (5, .15))) * np.sin(np.pi * u ** .6) ** .7
        soma(x, np.stack([y, y], 1) * .25, t0)
        t0 += d + .035
    return s.acabar(x, 1.6, .35, .4)


def campainha():
    x = vazio(1.2)
    for k in range(2):
        for j in range(7):
            y = np.sin(TAU * 2350 * np.arange(int(.2 * SR)) / SR) * np.exp(-np.arange(int(.2 * SR)) / SR * 26)
            soma(x, np.stack([y, y], 1) * .16, .02 + k * .42 + j * .036)
    return s.acabar(x, .8, .3, .2)


def gaivota(i):
    r = rng_de("gaivota", i)
    x = vazio(1.6)
    t0 = .03
    for k in range(3 + i):
        d = r.uniform(.2, .32)
        n = int(d * SR)
        u = np.linspace(0, 1, n)
        fase = TAU * np.cumsum((1500 - 450 * u) * r.uniform(.95, 1.08) * (1 + .05 * np.sin(TAU * 30 * u * d))) / SR
        soma(x, np.stack([(np.sin(fase) + .5 * np.sin(2 * fase)) * np.sin(np.pi * u ** .5) ** 1.2] * 2, 1) * .25, t0)
        t0 += d + r.uniform(.03, .09)
    return s.acabar(x, 2, .5, .3)


# ================================================================ Bichos

def voz(d, f, harm, env, sopro=0., r=None, corte=2600):
    """Voz animal: contorno de altura f(u) e harmônicos."""
    n = int(d * SR)
    u = np.linspace(0, 1, n)
    fase = TAU * np.cumsum(f(u)) / SR
    y = sum(g * np.sin(k * fase + k) for k, g in enumerate(harm, 1))
    if sopro:
        y = y + sopro * filtro(r.standard_normal(n), "band", (500, 3200), 1)
    y = filtro(y * env(u), "low", corte, 1)
    return np.stack([y, y], 1)


def latido(i):
    r = rng_de("latido", i)
    x = vazio(.75)
    for k in range(1 + i % 2):
        f0 = r.uniform(330, 400) * (1 + .12 * i)
        soma(x, voz(.17, lambda u: f0 * (.75 + .5 * np.sin(np.pi * u ** .7)), [1, .9, .7, .5, .35, .2, .1], lambda u: np.sin(np.pi * u ** .45) ** 1.3, .5, r) * .4, .01 + k * .24)
    return s.acabar(x, .5, .15, .1)


def ganido(i):
    r = rng_de("ganido", i)
    x = vazio(.9)
    soma(x, voz(.5, lambda u: (900 + 260 * np.sin(np.pi * u) - 180 * u) * (1 + .02 * np.sin(TAU * 11 * u)), [1, .3, .12], lambda u: np.sin(np.pi * u) ** 1.2, .04, r) * .3, .02)
    return s.acabar(x, .6, .2, .15)


def miado(i):
    r = rng_de("miado", i)
    x = vazio(1.1)
    f0 = (520, 600, 690)[i]
    soma(x, voz((.6, .5, .38)[i], lambda u: f0 * (.86 + .34 * np.sin(np.pi * u ** .8) - .12 * u), [.8, 1, .7, .35, .3, .12], lambda u: np.sin(np.pi * u ** .6) ** 1.1, .05, r, 3200) * .28, .02)
    return s.acabar(x, .5, .18, .15)


def ronronar():
    rng, n = rng_de("ronronar"), 4 * SR
    t = np.arange(n) / SR
    sopro = .55 + .45 * np.sin(TAU * t / 2)
    pulso = np.abs(np.sin(TAU * 12.5 * t)) ** 5
    x = ruido_ciclico(n, rng, lambda f: banda(f, 210, .8)) * (pulso * sopro)[:, None]
    x[:, 0] += .3 * np.sin(TAU * 50 * t) * pulso * sopro
    return x


# ================================================================ Jogos e câmera

def curto(d, f):
    n = int(d * SR)
    t = np.arange(n) / SR
    y = f(t, n)
    return np.stack([y, y], 1)


def chute(i):
    r = rng_de("chute", i)
    x = vazio(.35)
    soma(x, tambor((150, 175, 135)[i], .16, r, .7, .6), .003)
    return s.acabar(x, .5, .12, .08)


def apito():
    r = rng_de("apito_juiz")
    x = vazio(.9)
    y = curto(.6, lambda t, n: np.sin(TAU * np.cumsum(2500 + 130 * np.sign(np.sin(TAU * 34 * t))) / SR) * np.minimum(1, t / .02) * np.minimum(1, (.6 - t) / .05) + .12 * filtro(r.standard_normal(n), "band", (2000, 5000), 1))
    soma(x, y * .3, .01)
    return s.acabar(x, .8, .2, .15)


def torcida():
    x = burburinho("torcida", 46, 4)
    n = len(x)
    t = np.arange(n) / n
    y = x[:, 0] * np.sin(np.pi * t ** .45) ** 1.4
    r = rng_de("torcida2")
    z = np.stack([y, y], 1) * .3
    for _ in range(34):
        soma(z, palma(r) * r.uniform(.2, .6), r.uniform(.3, 3.4))
    return s.acabar(z, 1, .25, .6)


def aplauso():
    r = rng_de("aplauso")
    x = vazio(4.2)
    for _ in range(190):
        t = r.uniform(0, 3.9)
        soma(x, palma(r) * r.uniform(.2, .7) * min(1, t * 4 + .2) * min(1, (4 - t) / 1.6), t)
    return s.acabar(x, 1.2, .3, .6)


def clique():
    r = rng_de("clique")
    x = vazio(.4)
    for t, f in ((.005, 2600), (.07, 1900)):
        soma(x, curto(.03, lambda u, n: (np.sin(TAU * f * u) * .5 + filtro(r.standard_normal(n), "band", (1500, 7000), 1)) * np.exp(-u * 190)) * .6, t)
    return s.acabar(x, .3, .1, .1)


def pedra(i):
    r = rng_de("pedra", i)
    x = vazio(.3)
    soma(x, curto(.07, lambda u, n: (np.sin(TAU * (1250 + 170 * i) * u) + .6 * np.sin(TAU * (2700 + 210 * i) * u)) * np.exp(-u * 95) + .4 * r.standard_normal(n) * np.exp(-u * 400)) * .5, .003)
    soma(x, tambor(190, .1, r, .3) * .5, .004)
    return s.acabar(x, .4, .12, .08)


def acerto():
    x = vazio(.6)
    soma(x, tocar("sino", midi("A5"), .4, .6, rng_de("acerto")), 0)
    return s.acabar(x, .6, .2, .15)


# ================================================================ Catálogo: arquivo -> (função, grupo, canais, circular)
CANC = {"cancao/" + n: (lambda n=n: cancao(n)[0], "musica", 2, False) for n in CANCOES}
FESTAS = {"junina": f_junina, "natal": f_natal, "pascoa": f_pascoa, "rosh": f_rosh, "eid": f_eid, "diwali": f_diwali, "vesak": f_vesak, "iemanja": f_iemanja, "livro": f_livro, "aniversario": f_aniversario, "feira": f_feira}
NOMES_FESTA = {"junina": "Forró junino", "natal": "Noite Feliz", "pascoa": "Canto de Páscoa", "rosh": "Melodia de Ano-Novo judaico", "eid": "Alaúde do Eid", "diwali": "Cítara do Diwali", "vesak": "Tigelas do Vesak", "iemanja": "Toque de ijexá",
               "livro": "Hino ao estudo", "aniversario": "Música de aniversário", "feira": "Choro na feira"}
TUDO = {**CANC, "filme/a_semente": (filme, "musica", 1, False), **{"festa/" + n: (f, "musica", 1, False) for n, f in FESTAS.items()},
        **{"cidade/" + n: (f, "ambiente", 1, True) for n, f in (("passaros", passaros_manha), ("grilos", grilos), ("burburinho", burburinho), ("fabrica", fabrica))}, "bicho/ronronar": (ronronar, "ambiente", 1, True),
        **{n: (f, "efeito", 1, False) for n, f in {"cidade/sino": sino_igreja, "cidade/apito": apito_fabrica, "cidade/galo": galo, "cidade/campainha": campainha, "cidade/gaivota1": lambda: gaivota(0), "cidade/gaivota2": lambda: gaivota(1),
           "bicho/latido1": lambda: latido(0), "bicho/latido2": lambda: latido(1), "bicho/latido3": lambda: latido(2), "bicho/ganido1": lambda: ganido(0), "bicho/ganido2": lambda: ganido(1), "bicho/miado1": lambda: miado(0),
           "bicho/miado2": lambda: miado(1), "bicho/miado3": lambda: miado(2), "jogo/chute1": lambda: chute(0), "jogo/chute2": lambda: chute(1), "jogo/chute3": lambda: chute(2), "jogo/apito": apito, "jogo/torcida": torcida,
           "jogo/aplauso": aplauso, "jogo/clique": clique, "jogo/pedra1": lambda: pedra(0), "jogo/pedra2": lambda: pedra(1), "jogo/acerto": acerto}.items()}}
LEGENDAS = {"cidade.sino": ("Sino ao longe", "Distant bell", 48), "cidade.apito": ("Apito da fábrica", "Factory whistle", 48), "cidade.galo": ("Galo canta", "Rooster crows", 32), "cidade.campainha": ("Campainha de bicicleta", "Bicycle bell", 20),
            "cidade.gaivota": ("Gaivotas", "Seagulls", 40), "bicho.latido": ("Cachorro late", "Dog barks", 20), "bicho.ganido": ("Cachorro gane baixinho", "Dog whines", 14), "bicho.miado": ("Gato mia", "Cat meows", 16),
            "bicho.ronronar": ("Gato ronrona", "Cat purrs", 6), "jogo.chute": ("Chute na bola", "Ball kicked", 20), "jogo.apito": ("Apito do juiz", "Referee whistle", 32), "jogo.torcida": ("Torcida comemora", "Crowd cheers", 32),
            "jogo.aplauso": ("Aplausos", "Applause", 28), "jogo.clique": ("Clique da câmera", "Camera clicks", 10), "jogo.pedra": ("Pedra de dominó na mesa", "Domino tile on the table", 12), "jogo.acerto": ("Nota certa", "Right note", 8),
            "cidade.passaros": ("Pássaros da manhã", "Morning birds", 16), "cidade.grilos": ("Grilos", "Crickets", 16), "cidade.burburinho": ("Conversa na feira", "Market chatter", 24), "cidade.fabrica": ("Máquinas ao longe", "Distant machinery", 40)}


def gerar(nome):
    f, grupo, canais, circ = TUDO[nome]
    x = s.finalizar(f(), grupo, canais, circ)
    pcm = (np.clip(x, -1, 1) * 32767).round().astype("<i2").tobytes()
    ogg = os.path.join(ASSETS, "sounds", nome + ".ogg")
    os.makedirs(os.path.dirname(ogg), exist_ok=True)
    s.ffmpeg(["-f", "s16le", "-ar", str(SR), "-ac", str(canais), "-i", "-", "-c:a", "libvorbis", "-q:a", "5" if circ else "2", "-map_metadata", "-1", "-flags", "+bitexact", "-fflags", "+bitexact", ogg], pcm)
    return f"{nome}: {len(x) / SR:.1f} s, {os.path.getsize(ogg) // 1024} KB, pico {np.abs(x).max():.2f}"


def recursos():
    js, leg = {}, {"pt_br": {}, "en_us": {}}
    for n in TUDO:
        ev = n.replace("/", ".").rstrip("0123456789")
        grupo = TUDO[n][1]
        d = {"name": f"{NS}:{n}"}
        if grupo == "musica":
            d["stream"] = True
            if n.startswith("festa"):
                d["attenuation_distance"] = 28
        js.setdefault(ev, {"sounds": []})["sounds"].append(d)
    for ev, (pt, en, alc) in LEGENDAS.items():
        js[ev]["subtitle"] = f"subtitles.{NS}.{ev}"
        for d in js[ev]["sounds"]:
            d["attenuation_distance"] = alc
        leg["pt_br"][f"subtitles.{NS}.{ev}"], leg["en_us"][f"subtitles.{NS}.{ev}"] = pt, en
    json.dump(js, open(os.path.join(ASSETS, "sounds.json"), "w", encoding="utf-8", newline="\n"), ensure_ascii=False, indent=1)
    os.makedirs(os.path.join(ASSETS, "ritmo"), exist_ok=True)
    for n in CANCOES:
        json.dump(cancao(n)[1], open(os.path.join(ASSETS, "ritmo", n + ".json"), "w", encoding="utf-8", newline="\n"), ensure_ascii=False)
    return leg                                                # lazer_3d.py junta estas legendas às traduções


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    os.makedirs(ASSETS, exist_ok=True)
    recursos()
    pedidos = [n for n in TUDO if not sys.argv[1:] or any(p in n for p in sys.argv[1:])]
    with ProcessPoolExecutor(4) as ex:
        for r in ex.map(gerar, pedidos):
            print(r, flush=True)
