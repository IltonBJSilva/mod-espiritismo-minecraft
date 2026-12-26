"""Sons do Mod Espiritismo: músicas, ambientes e efeitos, 100% sintetizados aqui (numpy/scipy + ffmpeg).

Uso:
    python arte_fonte/sons.py                 gera tudo (.ogg, sounds.json, legendas, amostras .mp3)
    python arte_fonte/sons.py nosso_lar_dia   gera só os sons pedidos
    python arte_fonte/sons_verificar.py       mede e desenha os espectrogramas

Nenhuma gravação nem amostra de terceiros entra aqui. Cada faixa é composição original deste projeto ou arranjo
próprio de obra em domínio público (ver FAIXAS, com compositor e ano de morte). Tudo usa sementes fixas.
"""
import json
import os
import re
import subprocess
import sys
import zlib
from concurrent.futures import ProcessPoolExecutor

import numpy as np
from scipy.signal import butter, oaconvolve, sosfilt, sosfiltfilt

SR = 44100
RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(RAIZ, "src", "main", "resources", "assets", "espiritismo_som")
AMOSTRAS = os.path.join(RAIZ, "amostras")
TAU = 2 * np.pi

# ==================================================================== Notas e acordes

BASE = {"C": 0, "D": 2, "E": 4, "F": 5, "G": 7, "A": 9, "B": 11}
TIPOS = {"": (0, 4, 7), "m": (0, 3, 7), "7": (0, 4, 7, 10), "m7": (0, 3, 7, 10), "maj7": (0, 4, 7, 11),
         "sus4": (0, 5, 7), "sus2": (0, 2, 7), "add9": (0, 4, 7, 14), "dim": (0, 3, 6), "5": (0, 7)}


def classe(s):
    return (BASE[s[0]] + s.count("#") - s[1:].count("b")) % 12


def midi(s):
    m = re.fullmatch(r"([A-G][#b]?)(-?\d)", s)
    return classe(m[1]) + 12 * (int(m[2]) + 1)


def hz(m):
    return 440.0 * 2 ** ((m - 69) / 12)


def acorde(nome):
    """'Em7/G' -> (classe do baixo, [classes do acorde])."""
    corpo, _, baixo = nome.partition("/")
    m = re.fullmatch(r"([A-G][#b]?)(.*)", corpo)
    r = classe(m[1])
    return classe(baixo) if baixo else r, [(r + i) % 12 for i in TIPOS[m[2]]]


def vozes(nomes, centro=60, n=3):
    """Conduz as vozes: cada acorde usa a posição mais próxima do anterior (evita saltos)."""
    saida, ant = [], None
    for nome in nomes:
        _, cl = acorde(nome)
        cl = cl[-n:] if len(cl) > n else cl
        melhor, custo = None, 1e9
        for ini in range(centro - 9, centro + 4):
            if ini % 12 not in cl:
                continue
            v, k = [ini], cl.index(ini % 12)
            ordem = sorted(cl, key=lambda c: (c - ini) % 12)
            v = [ini + (c - ini) % 12 for c in ordem]
            c = abs(np.mean(v) - centro) * 0.5
            if ant:
                c += sum(min(abs(x - y) for y in ant) for x in v)
            if c < custo:
                melhor, custo = v, c
        saida.append(melhor)
        ant = melhor
    return saida


def baixo(nome, oitava_de=36):
    b, _ = acorde(nome)
    return oitava_de + (b - oitava_de) % 12


def melodia(texto):
    """'F#5:1.5 r:1 | ...' -> [(inicio, duracao, midi)]."""
    t, r = 0.0, []
    for tok in texto.replace("|", " ").split():
        n, _, d = tok.partition(":")
        d = float(d or 1)
        if n != "r":
            r.append((t, d, midi(n)))
        t += d
    return r


# ==================================================================== Instrumentos (cada um devolve mono ou estéreo)

def filtro(x, tipo, f, ordem=2):
    return sosfilt(butter(ordem, f, tipo, fs=SR, output="sos"), x, axis=0)


def rng_de(*chaves):
    return np.random.default_rng(zlib.crc32(repr(chaves).encode()))


def cordas_batidas(m, dur, vel, rng, tipo="piano"):
    """Piano de feltro / harpa: parciais levemente inarmônicos, cada um com o próprio decaimento em dois estágios."""
    f0 = hz(m)
    if tipo == "piano":
        t60, brilho, B, pos = 13 * 2 ** (-(m - 36) / 22), 0.055 + 0.16 * (1 - vel), 0.00025 * 2 ** ((m - 60) / 14), 0.125
    else:
        t60, brilho, B, pos = 6.5 * 2 ** (-(m - 48) / 26), 0.16 + 0.2 * (1 - vel), 0.00005, 0.35
    soa = min(dur, t60 * 0.9)
    n = int((soa + 0.45) * SR)
    t = np.arange(n) / SR
    out = np.zeros((n, 2))
    k = 1
    while k <= 26:
        f = k * f0 * np.sqrt(1 + B * k * k)
        if f > 7500:
            break
        a = np.exp(-brilho * (k - 1)) / k ** 0.9 * abs(np.sin(np.pi * k * pos)) / abs(np.sin(np.pi * pos))
        a *= 1 / (1 + (f / 3200) ** 2)
        d = 6.9 / (t60 / (1 + 0.32 * (k - 1)))
        env = 0.75 * np.exp(-d * 2.2 * t) + 0.25 * np.exp(-d * 0.75 * t)
        des = rng.uniform(0.00012, 0.0003)
        p = rng.uniform(0, TAU, 2)
        out[:, 0] += a * env * np.sin(TAU * f * (1 - des) * t + p[0])
        out[:, 1] += a * env * np.sin(TAU * f * (1 + des) * t + p[1])
        k += 1
    if tipo == "piano":  # leve toque do martelo de feltro
        r = filtro(rng.standard_normal(n), "low", 900) * np.exp(-t * 60) * 0.05 * vel
        out += r[:, None]
    atq = 0.004 if tipo == "piano" else 0.002
    out *= np.minimum(1, t / atq)[:, None]
    solta = np.ones(n)
    i = int(soa * SR)
    solta[i:] = 0.5 * (1 + np.cos(np.pi * np.minimum(1, (np.arange(n - i)) / (0.42 * SR))))
    ganho = vel ** 1.4 * (0.30 if tipo == "piano" else 0.34)
    # Graves à esquerda, agudos à direita, sem exagero.
    pan = np.clip((m - 62) / 60, -0.4, 0.4)
    return out * solta[:, None] * ganho * np.array([1 - pan, 1 + pan]) * (1.0 if m < 76 else 0.9)


def sino(m, dur, vel, rng):
    """Celesta/sino suave: poucos parciais, ataque macio."""
    f0, n = hz(m), int((dur + 0.3) * SR)
    t = np.arange(n) / SR
    out = np.zeros((n, 2))
    for r, a, d in ((1, 1, 1.0), (2.0, 0.28, 1.7), (3.01, 0.16, 2.6), (4.17, 0.07, 4.2), (5.43, 0.035, 6)):
        if f0 * r > 9000:
            continue
        for c in (0, 1):
            out[:, c] += a * np.exp(-t * d * 1.5) * np.sin(TAU * f0 * r * (1 + (c - 0.5) * 0.0005) * t + rng.uniform(0, TAU))
    out *= np.minimum(1, t / 0.004)[:, None] * np.minimum(1, (n - np.arange(n)) / (0.3 * SR))[:, None]
    return out * vel ** 1.3 * 0.26


def tabela(harm):
    x = np.arange(4096) / 4096
    y = np.zeros(4096)
    for k, a in enumerate(harm, 1):
        y += a * np.sin(TAU * k * x + 0.7 * k * k)  # fases espalhadas: sem pico pontudo
    return y / (np.sqrt(np.mean(y ** 2)) * 1.4142 + 1e-9)


def conjunto(m, dur, vel, rng, harm, n_vozes, vib_hz, vib_cents, desaf, ataque, solta, sopro=0.0, sopro_f=(800, 3000), largura=0.8):
    """Naipe sustentado: várias vozes com vibrato e afinação próprios, espalhadas no estéreo."""
    n = int((dur + solta) * SR)
    t = np.arange(n) / SR
    tab = tabela(harm)
    tab = np.append(tab, tab[0])
    f0 = hz(m)
    out = np.zeros((n, 2))
    for v in range(n_vozes):
        vh = vib_hz * rng.uniform(0.9, 1.1)
        prof = vib_cents * rng.uniform(0.6, 1.2) * np.clip((t - 0.25) / 0.9, 0, 1)
        deriva = 2.5 * np.sin(TAU * rng.uniform(0.1, 0.35) * t + rng.uniform(0, TAU))
        cents = rng.uniform(-desaf, desaf) + prof * np.sin(TAU * vh * t + rng.uniform(0, TAU)) + deriva
        fase = np.cumsum(f0 * 2 ** (cents / 1200)) / SR + rng.uniform()
        y = np.interp((fase % 1) * 4096, np.arange(4097), tab)
        y *= 1 + 0.06 * np.sin(TAU * rng.uniform(0.2, 0.6) * t + rng.uniform(0, TAU))
        p = 0.5 + largura * ((v + 0.5) / n_vozes - 0.5)
        out[:, 0] += y * np.cos(p * np.pi / 2)
        out[:, 1] += y * np.sin(p * np.pi / 2)
    if sopro:
        r = filtro(rng.standard_normal((n, 2)), "band", sopro_f)
        out += r / (np.std(r) + 1e-9) * sopro * np.sqrt(n_vozes)
    a = min(ataque, dur * 0.6)
    env = np.sin(np.clip(t / a, 0, 1) * np.pi / 2) ** 2
    i = int(dur * SR)
    env[i:] *= 0.5 * (1 + np.cos(np.pi * (np.arange(n - i)) / (n - i)))
    return out * env[:, None] / np.sqrt(n_vozes) * vel ** 1.2 * 0.2


def harm_cordas(m, corte):
    f0 = hz(m)
    return [1 / k / (1 + (k * f0 / corte) ** 2) * (1 + 0.35 * np.sin(k * 1.7)) for k in range(1, 30) if k * f0 < 7000]


FORMANTES = {"u": ((320, 70, 1.0), (800, 90, 0.22), (2300, 160, 0.03)), "a": ((620, 110, 1.0), (1050, 120, 0.5), (2600, 220, 0.07)),
             "o": ((420, 90, 1.0), (850, 100, 0.4), (2500, 200, 0.04))}


def harm_coro(m, vogal):
    f0, r = hz(m), []
    for k in range(1, 40):
        f = k * f0
        if f > 5000:
            break
        r.append(sum(a / (1 + ((f - c) / (l * 1.6)) ** 2) for c, l, a in FORMANTES[vogal]) / k ** 0.45 + (0.35 if k == 1 else 0))
    return r


def tocar(inst, m, dur, vel, rng):
    if inst in ("piano", "harpa"):
        return cordas_batidas(m, dur, vel, rng, inst)
    if inst == "sino":
        return sino(m, dur, vel, rng)
    if inst == "cordas":
        return conjunto(m, dur, vel, rng, harm_cordas(m, 1100), 7, 5.0, 7, 7, 0.9, 1.1)
    if inst == "violoncelo":
        return conjunto(m, dur, vel, rng, harm_cordas(m, 950), 2, 4.8, 13, 2, 0.28, 0.6, largura=0.25) * 1.2
    if inst == "flauta":
        return conjunto(m, dur, vel, rng, [1, 0.22, 0.1, 0.025], 1, 4.9, 11, 1, 0.09, 0.22, sopro=0.028, sopro_f=(900, 3500), largura=0.1) * 0.95
    if inst.startswith("coro"):
        return conjunto(m, dur, vel, rng, harm_coro(m, inst[-1]), 8, 5.2, 14, 10, 0.8, 1.2, sopro=0.018)
    raise ValueError(inst)


# ==================================================================== Partitura, sala e master

_IR = {}


def sala(t60=2.8, seg=3.6, escuro=1.0):
    """Resposta de sala sintética: ruído decorrelacionado com decaimento por faixa (agudos somem antes)."""
    ch = (t60, seg, escuro)
    if ch in _IR:
        return _IR[ch]
    rng = np.random.default_rng(1857)
    n = int(seg * SR)
    t = np.arange(n) / SR
    ir = np.zeros((n, 2))
    faixas = [(60, 250, 1.0, 0.7), (250, 700, 1.0, 1.0), (700, 1800, 0.85, 0.9), (1800, 4200, 0.55, 0.55), (4200, 9000, 0.3, 0.22 / escuro)]
    for lo, hi, mult, g in faixas:
        r = filtro(rng.standard_normal((n, 2)), "band", (lo, hi))
        ir += g * r / np.std(r) * np.exp(-6.9 * t / (t60 * mult))[:, None]
    ir *= np.minimum(1, t / 0.035)[:, None]
    ir *= np.minimum(1, (n - np.arange(n)) / (0.3 * SR))[:, None]
    ir = np.concatenate([np.zeros((int(0.018 * SR), 2)), ir])
    ir /= np.sqrt(np.sum(ir ** 2, axis=0))
    _IR[ch] = ir
    return ir


ENVIO = {"piano": 0.36, "harpa": 0.5, "sino": 0.7, "cordas": 0.5, "violoncelo": 0.5, "flauta": 0.55, "corou": 0.8, "coroa": 0.8, "coroo": 0.8}


class Musica:
    def __init__(self, nome, bpm, compasso=4, rubato=0.02, cauda=5.0, t60=2.8, escuro=1.0):
        self.nome, self.bpm, self.comp, self.rub, self.cauda, self.t60, self.escuro = nome, bpm, compasso, rubato, cauda, t60, escuro
        self.notas, self.fim, self.rits = [], 0.0, []
        self.rng = rng_de(nome)

    def nota(self, inst, b, dur, m, vel, solto=False):
        """Nota em tempos. {@code solto}: sem humanizar (acordes de naipes)."""
        self.notas.append((inst, b, dur, m, vel, solto))
        self.fim = max(self.fim, b + dur)

    def linha(self, inst, b0, texto, vel, transp=0, ligado=1.02, pedal=0.0, arco=0.12):
        ns = melodia(texto)
        fim = max(t + d for t, d, _ in ns)
        for t, d, m in ns:
            v = vel * (1 - arco + 2 * arco * np.sin(np.pi * (t + 0.5) / (fim + 1)))  # respiração da frase
            if t % self.comp == 0:
                v *= 1.05
            self.nota(inst, b0 + t, d * ligado + pedal, m + transp, v)

    def naipe(self, inst, b0, nomes, dur, vel, centro=60, n=3, grave=None):
        for i, v in enumerate(vozes(nomes, centro, n)):
            for m in v:
                self.nota(inst, b0 + i * dur, dur * 1.04, m, vel, True)
            if grave is not None:
                self.nota(inst, b0 + i * dur, dur * 1.04, baixo(nomes[i], grave), vel * 1.05, True)

    def arpejo(self, inst, b0, nomes, dur, padrao, passo, vel, centro=57, grave=36, pedal=1.0):
        """padrao: 'B' baixo, 'Q' quinta/oitava do baixo, 0.. = vozes do acorde, None = pausa."""
        for i, v in enumerate(vozes(nomes, centro)):
            b = baixo(nomes[i], grave)
            for k, p in enumerate(padrao):
                if p is None:
                    continue
                m = b if p == "B" else b + 12 if p == "Q" else v[p % len(v)] + 12 * (p // len(v))
                t = k * passo
                self.nota(inst, b0 + i * dur + t, max(passo, dur - t) + pedal * 0.35, m, vel * (1.12 if p == "B" else 0.92 if k % 2 else 1.0))

    def ritardar(self, de, ate, fator):
        self.rits.append((de, ate, fator))

    def tempos(self):
        """Tabela tempo (em batidas) -> segundos, com rubato lento e ritardandos."""
        n = int((self.fim + 8) * 16)
        b = np.arange(n) / 16
        dur = 60 / self.bpm * (1 + self.rub * np.sin(TAU * b / (self.comp * 4) - 1.2) + self.rub * 0.5 * np.sin(TAU * b / (self.comp * 7.3)))
        for de, ate, f in self.rits:
            dur *= 1 + (f - 1) * np.clip((b - de) / max(1e-6, ate - de), 0, 1) ** 1.5
        return b, np.concatenate([[0], np.cumsum(dur[:-1])]) / 16

    def render(self):
        b, s = self.tempos()
        seg = lambda x: float(np.interp(x, b, s))
        n = int((seg(self.fim) + self.cauda) * SR) + SR
        seco = {}
        cache = {}
        for inst, t, d, m, vel, solto in sorted(self.notas, key=lambda q: (q[1], q[3], q[0])):
            ini = seg(t) + 0.05
            du = seg(t + d) - seg(t)
            if not solto:
                ini += self.rng.normal(0, 0.006)
                vel = vel * self.rng.uniform(0.94, 1.05)
            vel = float(np.clip(vel, 0.05, 1))
            ch = (inst, m, round(du, 2), round(vel, 2))
            y = cache.get(ch)
            if y is None:
                y = tocar(inst, m, du, vel, rng_de(self.nome, *ch))
                if len(cache) < 400:
                    cache[ch] = y
            i = max(0, int(ini * SR))
            bus = seco.setdefault(inst, np.zeros((n, 2)))
            y = y[:max(0, n - i)]
            bus[i:i + len(y)] += y
        som = sum(seco.values())
        env = sum(v * ENVIO[k] for k, v in seco.items())
        molhado = oaconvolve(env, sala(self.t60, self.t60 + 0.8, self.escuro), axes=0)[:n]
        x = som * 0.8 + molhado * 0.8
        x = filtro(x, "high", 32)
        x = filtro(x, "low", 9500, 1)
        if self.escuro < 2:  # um pouco de presença, para o piano e a harpa não soarem abafados
            x = x + 0.6 * filtro(x, "high", 1500, 1)
        # Fim: acaba quando a sala silencia (-66 dB do pico), com fade.
        nivel = np.sqrt(np.convolve(np.mean(x ** 2, axis=1)[::441], np.ones(20) / 20, "same"))
        vivo = np.nonzero(nivel > nivel.max() * 10 ** (-66 / 20))[0][-1] * 441
        x = x[:min(n, int((seg(self.fim) + self.cauda) * SR), vivo + SR // 4)]
        f = int(1.5 * SR)
        x[-f:] *= (0.5 * (1 + np.cos(np.pi * np.arange(f) / f)))[:, None]
        x[:200] *= np.linspace(0, 1, 200)[:, None]
        return x


# ==================================================================== As músicas

def nosso_lar_dia():
    m = Musica("nosso_lar_dia", 76, 4, t60=2.6)
    A = "D A/C# Bm7 F#m/A G D/F# Em7 A".split()
    A2 = "D A/C# Bm7 F#m/A G D/F# Em7 D".split()
    B = "Bm G D A Bm Em7 G A".split()
    m1 = ("F#5:1.5 E5:.5 D5:1 A4:1 | E5:1.5 D5:.5 C#5:2 | D5:1.5 C#5:.5 B4:1 F#4:1 | A4:3 r:1 | B4:1 D5:1 G5:1.5 F#5:.5 |"
          "F#5:1 E5:.5 D5:.5 A4:2 | G4:1 B4:1 E5:1 D5:1 | D5:1 C#5:3")
    m2 = ("F#5:1.5 E5:.5 D5:1 A4:1 | E5:1 F#5:.5 E5:.5 C#5:2 | D5:1.5 E5:.5 F#5:1 D5:1 | C#5:1 A4:3 | B4:1 D5:1 G5:1.5 A5:.5 |"
          "F#5:1 E5:.5 D5:.5 A4:2 | G4:1 B4:1 E5:1 C#5:1 | D5:4")
    mb = ("B4:1 D5:1 F#5:2 | G5:1.5 F#5:.5 D5:2 | F#5:2 E5:1 D5:1 | E5:4 | D5:1 F#5:1 B5:2 | A5:1 G5:1 E5:2 | D5:1 E5:.5 F#5:.5 G5:1 B5:1 | A5:3 r:1")
    pad = ["B", "Q", 0, 1, 2, 1, 0, 1]
    m.arpejo("harpa", 0, "D Gmaj7 D Asus4".split(), 4, ["B", 0, 1, 2, 3, 2, 1, 0], .5, .42, 62, 43)
    m.naipe("cordas", 0, "D Gmaj7 D Asus4".split(), 4, .26, 62)
    m.linha("piano", 16, m1, .56, pedal=.6)
    m.arpejo("piano", 16, A, 4, pad, .5, .32, 57, 36)
    m.linha("piano", 48, m2, .6, pedal=.6)
    m.arpejo("piano", 48, A2, 4, pad, .5, .34, 57, 36)
    m.naipe("cordas", 48, A2, 4, .36, 62, grave=43)
    m.linha("piano", 80, mb, .62, pedal=.6)
    m.linha("flauta", 80, mb, .3)
    m.arpejo("piano", 80, B, 4, pad, .5, .36, 57, 35)
    m.naipe("cordas", 80, B, 4, .42, 62, grave=43)
    m.naipe("coroa", 80, B, 4, .24, 65)
    m.linha("violoncelo", 112, "A3:2 F#3:2 | E3:2 A3:2 | B3:3 A3:1 | G3:2 A3:2", .34)
    m.linha("piano", 112, "F#5:1.5 E5:.5 D5:1 A4:1 | E5:1.5 D5:.5 C#5:2 | B4:1 D5:1 G5:1 F#5:1 | E5:2 C#5:2", .54, pedal=.6)
    F = "D A/C# G A".split()
    m.arpejo("harpa", 112, F, 4, ["B", 0, 1, 2, 3, 2, 1, 0], .5, .38, 62, 43)
    m.naipe("cordas", 112, F, 4, .34, 62)
    m.nota("piano", 128, 6, midi("D5"), .5)
    m.arpejo("harpa", 128, ["D"], 8, ["B", "Q", 0, 1, 2, 3, 4, 5], .5, .36, 62, 38, 3)
    m.naipe("cordas", 128, ["D"], 7, .3, 62, grave=38)
    m.ritardar(120, 130, 1.35)
    return m.render()


def nosso_lar_jardins():
    m = Musica("nosso_lar_jardins", 86, 3, t60=2.5)
    A = "G Em7 Cmaj7 D G/B Cmaj7 Am7 Dsus4".split()
    A2 = "G Em7 Cmaj7 D G/B Cmaj7 D7 G".split()
    B = "Em Bm C G Am Em Cmaj7 D".split()
    a = "D5:2 B4:1 | G5:2 F#5:1 | E5:1 D5:1 B4:1 | A4:3 | B4:1 D5:1 G5:1 | E5:2 D5:1 | C5:1 B4:1 A4:1 | A4:2 r:1"
    a2 = "D5:2 B4:1 | G5:2 A5:1 | B5:1 G5:1 E5:1 | D5:3 | B4:1 D5:1 G5:1 | E5:2 D5:1 | C5:1 A4:1 F#4:1 | G4:3"
    b = "E5:1.5 F#5:.5 G5:1 | F#5:2 D5:1 | E5:1 C5:1 G5:1 | D5:3 | C5:1 E5:1 A5:1 | G5:2 E5:1 | D5:1 E5:1 G5:1 | A5:2 r:1"
    p = ["B", 0, 1, 2, 1, 0]
    m.arpejo("harpa", 0, "G Cmaj7 G D".split(), 3, p, .5, .44, 62, 43)
    for b0, cs, mel, inst, tr, v in ((12, A, a, "flauta", 0, .46), (36, A2, a2, "flauta", 0, .5), (60, B, b, "violoncelo", -12, .5),
                                     (84, A, a, "piano", 0, .52), (108, A2, a2, "flauta", 0, .5)):
        m.arpejo("harpa", b0, cs, 3, p, .5, .4, 62, 43)
        m.linha(inst, b0, mel, v, tr, pedal=.5 if inst == "piano" else 0)
        if b0 >= 36:
            m.naipe("cordas", b0, cs, 3, .28 if b0 < 108 else .36, 62, grave=43 if b0 >= 60 else None)
        if b0 == 60:
            m.linha("sino", b0, b, .2, 12)
    m.arpejo("harpa", 132, "Cmaj7 G/B Am7 G".split(), 3, p, .5, .36, 62, 43)
    m.naipe("cordas", 132, "Cmaj7 G/B Am7 G".split(), 3, .28, 62)
    m.nota("sino", 144, 4, midi("D6"), .2)
    m.naipe("cordas", 144, ["G"], 5, .26, 62)
    m.ritardar(136, 146, 1.3)
    return m.render()


def nosso_lar_noite():
    """Erik Satie (1866-1925), Gymnopédie nº 1 (1888): primeira parte, em arranjo próprio e com final próprio."""
    m = Musica("nosso_lar_noite", 74, 3, rubato=.025, t60=3.2, escuro=1.6, cauda=6)
    par = [("G2", "B3 D4 F#4"), ("D2", "A3 C#4 F#4")]
    fim1 = [("F#2", "A3 C#4 F#4"), ("B1", "B3 D4 F#4"), ("E2", "G3 B3 E4"), ("E2", "B3 D4 G4"), ("D2", "A3 D4 F#4")]
    canto = "r:1 F#5:1 A5:1 | G5:1 F#5:1 C#5:1 | B4:1 C#5:1 D5:1 | A4:3"

    def acomp(b0, seq, inst="piano", v=.32):
        for i, (g, ac) in enumerate(seq):
            m.nota("piano", b0 + 3 * i, 3.2, midi(g), v * 1.1)
            for x in ac.split():
                m.nota(inst, b0 + 3 * i + 1, 2.3, midi(x), v)

    def parte(b0, solo, coro):
        acomp(b0, par * 8 + fim1)
        m.linha(solo, b0 + 12, canto, .52 if solo == "piano" else .44, pedal=.6 if solo == "piano" else 0)
        m.nota(solo, b0 + 24, 11.5, midi("F#4"), .44)
        m.linha(solo, b0 + 36, canto, .54 if solo == "piano" else .46, pedal=.6 if solo == "piano" else 0)
        m.linha(solo, b0 + 48, "C#5:3 F#5:3 E4:8", .48)
        if coro:
            m.naipe("corou", b0, (["Gmaj7", "D"] * 8) + ["F#m", "Bm", "Em", "Em7", "D"], 3, .2, 62)
            m.naipe("cordas", b0, (["Gmaj7", "D"] * 8) + ["F#m", "Bm", "Em", "Em7", "D"], 3, .24, 57)
            m.linha("sino", b0 + 12, canto, .15, 12)

    parte(0, "piano", False)
    parte(63, "flauta", True)
    acomp(126, [("G2", "B3 D4 F#4"), ("A2", "G3 C#4 E4"), ("D2", "A3 D4 F#4")], v=.28)
    m.naipe("cordas", 126, ["G", "A7", "D"], 3, .24, 60)
    m.linha("piano", 126, "B4:1 C#5:1 D5:1 | E5:2 C#5:1 | D5:5", .42, pedal=.6)
    m.ritardar(125, 134, 1.4)
    return m.render()


def campo_da_musica():
    """J. S. Bach (1685-1750), Prelúdio em dó maior BWV 846 (1722), arranjo próprio para harpa, cordas e coro."""
    m = Musica("campo_da_musica", 72, 4, rubato=.018, t60=3.4, cauda=6)
    comp = """C4 E4 G4 C5 E5;C4 D4 A4 D5 F5;B3 D4 G4 D5 F5;C4 E4 G4 C5 E5;C4 E4 A4 E5 A5;C4 D4 F#4 A4 D5;B3 D4 G4 D5 G5;B3 C4 E4 G4 C5;
A3 C4 E4 G4 C5;D3 A3 D4 F#4 C5;G3 B3 D4 G4 B4;G3 Bb3 E4 G4 C#5;F3 A3 D4 A4 D5;F3 Ab3 D4 F4 B4;E3 G3 C4 G4 C5;E3 F3 A3 C4 F4;
D3 F3 A3 C4 F4;G2 D3 G3 B3 F4;C3 E3 G3 C4 E4;C3 G3 Bb3 C4 E4;F2 F3 A3 C4 E4;F#2 C3 A3 C4 Eb4;Ab2 F3 B3 C4 D4;G2 F3 G3 B3 D4;
G2 E3 G3 C4 E4;G2 D3 G3 C4 F4;G2 D3 G3 B3 F4;G2 Eb3 A3 C4 F#4;G2 E3 G3 C4 G4;G2 D3 G3 C4 F4;G2 D3 G3 B3 F4;C2 C3 G3 Bb3 E4"""
    cs = [c.split() for c in comp.replace("\n", "").split(";")]
    for i, c in enumerate(cs):
        ns = [midi(x) for x in c]
        v = .40 + .10 * np.sin(np.pi * i / 32) + (.05 if 22 <= i <= 29 else 0)
        for metade in (0, 2):
            t = 4 * i + metade
            m.nota("harpa", t, 2.3, ns[0], v * 1.05)
            m.nota("harpa", t + .25, 2.0, ns[1], v * .92)
            for k, q in enumerate((2, 3, 4, 2, 3, 4)):
                m.nota("harpa", t + .5 + .25 * k, 1.1, ns[q], v * (.96 if q == 4 else .86))
        if i >= 4:  # cordas sustentam a harmonia de Bach; o coro entra na parte central
            for x in ns[2:] if i < 18 else ns[1:]:
                if i == 22 and x == 60:
                    continue  # no arpejo o dó passa; sustentado junto de si e ré, arranharia
                m.nota("cordas", 4 * i, 4.1, x + (12 if x < 52 else 0), .23 + .08 * min(1, i / 16), True)
        if i >= 6:
            m.nota("violoncelo", 4 * i, 4.05, ns[0] if ns[0] <= 55 else ns[0] - 12, .27 + .05 * min(1, i / 20))
        if 11 <= i:
            m.nota("coroa" if i >= 22 else "corou", 4 * i, 4.05, ns[4] if ns[4] >= 62 else ns[4] + 12, .2 + .06 * (i >= 22), True)
    # Compassos 33 a 35: a cadência final.
    fim = 4 * len(cs)
    for b0, seq in ((fim, "C2 C3 F3 A3 C4 F4 C4 A3 C4 A3 F3 A3 F3 D3 F3 D3"), (fim + 4, "C2 B2 G3 B3 D4 F4 D4 B3 D4 B3 G3 B3 D3 F3 E3 D3")):
        for k, x in enumerate(seq.split()):
            m.nota("harpa", b0 + .25 * k, 4 if k < 2 else 1.2, midi(x), .42)
    for x in "F3 A3 C4".split():
        m.nota("cordas", fim, 4.1, midi(x), .28, True)
    for x in "G3 B3 F4".split():
        m.nota("cordas", fim + 4, 4.1, midi(x), .26, True)
    for k, x in enumerate("C2 C3 E3 G3 C4 E4 G4 C5".split()):
        m.nota("harpa", fim + 8 + .09 * k, 6, midi(x), .4)
    for x in "C3 G3 C4 E4".split():
        m.nota("cordas", fim + 8, 6, midi(x), .28, True)
    m.nota("coroa", fim + 8, 6, midi("G4"), .2, True)
    m.ritardar(fim + 2, fim + 9, 1.45)
    return m.render()


def umbral():
    m = Musica("umbral", 50, 4, rubato=.03, t60=3.8, escuro=2.2, cauda=7)
    cs = "Dm Dm Bb/D Gm/D Dm F/C Gm/Bb Asus4 Dm Bb F/A Gm Dm/A Bb C Dm Bb F Gm/Bb Asus4 Dsus2 D".split()
    for b0 in (0, 32, 64):  # nota pedal que respira (nunca um golpe)
        for i in range(4 if b0 < 64 else 3):
            for x, v in (("D2", .5), ("D3", .3)):
                m.nota("cordas", b0 + 8 * i, 8.6 if b0 + 8 * i < 80 else 12, midi(x), v * (.8 + .2 * (i % 2)), True)
    m.naipe("corou", 8, cs[2:], 4, .27, 57)
    m.naipe("cordas", 32, cs[8:], 4, .27, 55)
    m.linha("violoncelo", 16, "A3:3 F3:1 | G3:2 A3:1 C4:1 | Bb3:3 G3:1 | A3:4 | F3:2 D3:2 | F3:3 D3:1 | C4:2 A3:2 | Bb3:4", .46)
    m.linha("violoncelo", 48, "A3:2 F3:2 | D4:3 C4:1 | E3:2 G3:2 | F3:4 | D4:2 F4:2 | C4:3 A3:1 | Bb3:2 G3:2 | A3:4 | D3:4 | F#3:4", .5)
    m.linha("piano", 64, "D5:2 F5:2 | C5:4 | D5:2 Bb4:2 | A4:4 | E5:2 A4:2 | F#4:4", .34, pedal=1.5)
    for t, x in ((12, "D3"), (28, "A2"), (44, "D3"), (60, "A2")):
        m.nota("piano", t, 6, midi(x), .28)
    m.nota("sino", 84, 5, midi("A5"), .12)
    m.ritardar(76, 88, 1.25)
    return m.render()


def posto_de_socorro():
    # Compasso 6/8 escrito em colcheias.
    m = Musica("posto_de_socorro", 146, 6, rubato=.03, t60=2.4, escuro=1.4, cauda=6)
    A = "F C/E Dm7 Bb F/A Bb Gm7 C".split()
    A2 = "F C/E Dm7 Bb F/A Bb C7 F".split()
    B = "Bb F/A Gm7 Dm Bb F/A Gm7 Csus4".split()
    a = "C5:3 A4:2 Bb4:1 | C5:3 G4:3 | A4:3 F4:2 G4:1 | F4:3 D4:3 | C5:3 F5:2 E5:1 | D5:3 Bb4:3 | A4:2 G4:1 Bb4:2 A4:1 | G4:6"
    a2 = "C5:3 A4:2 Bb4:1 | C5:3 E5:3 | F5:3 D5:2 C5:1 | D5:3 Bb4:3 | C5:3 F5:2 E5:1 | D5:3 Bb4:3 | G4:2 A4:1 Bb4:2 G4:1 | F4:6"
    b = "D5:3 F5:3 | C5:5 A4:1 | Bb4:3 D5:3 | A4:6 | D5:3 F5:2 G5:1 | F5:3 C5:3 | Bb4:2 A4:1 G4:2 A4:1 | G4:6"
    p = ["B", 0, 1, 2, 1, 0]
    m.arpejo("harpa", 0, "F Bb F C".split(), 6, p, 1, .4, 60, 41)
    m.naipe("cordas", 12, "F C".split(), 6, .22, 60)
    m.linha("piano", 24, a, .54, pedal=.8)
    m.arpejo("harpa", 24, A, 6, p, 1, .36, 57, 41)
    m.naipe("cordas", 24, A, 6, .2, 60)
    m.linha("piano", 72, a2, .58, pedal=.8)
    m.arpejo("harpa", 72, A2, 6, p, 1, .38, 57, 41)
    m.naipe("cordas", 72, A2, 6, .32, 60, grave=41)
    m.linha("violoncelo", 120, b, .54, -12)
    m.arpejo("piano", 120, B, 6, p, 1, .3, 60, 41)
    m.naipe("cordas", 120, B, 6, .32, 62, grave=41)
    m.naipe("corou", 120, B, 6, .24, 62)
    m.linha("piano", 168, a2, .54, pedal=.8)
    m.linha("flauta", 168, a2, .26)
    m.arpejo("harpa", 168, A2, 6, p, 1, .36, 57, 41)
    m.naipe("cordas", 168, A2, 6, .32, 60, grave=41)
    m.arpejo("harpa", 216, "Bb F/A Gm7".split(), 6, p, 1, .32, 60, 41)
    m.naipe("cordas", 216, "Bb F/A Gm7 F".split(), 6, .26, 60)
    m.linha("piano", 216, "D5:6 C5:6 Bb4:3 G4:3 A4:9", .42, pedal=.8)
    m.ritardar(222, 238, 1.4)
    return m.render()


def centro_espirita():
    m = Musica("centro_espirita", 66, 4, rubato=.02, t60=2.2, escuro=1.3)
    A = "Eb Bb/D Cm Gm Ab Eb/G Fm7 Bb".split()
    A2 = "Eb Bb/D Cm Gm Ab Eb/G Bb7 Eb".split()
    B = "Cm Gm Ab Eb Fm Cm Ab Bb".split()
    a = "G4:2 Bb4:1 Eb5:1 | D5:3 Bb4:1 | C5:2 Eb5:1 C5:1 | Bb4:4 | C5:2 Ab4:1 C5:1 | Bb4:2 G4:2 | Ab4:1 C5:1 Bb4:1 Ab4:1 | F4:4"
    a2 = "G4:2 Bb4:1 Eb5:1 | F5:2 D5:1 Bb4:1 | Eb5:2 D5:1 C5:1 | D5:2 Bb4:2 | C5:1 Eb5:1 Ab5:2 | G5:1 Eb5:1 Bb4:2 | Ab4:1 C5:1 F4:1 D5:1 | Eb5:4"
    b = "Eb5:3 D5:1 | D5:2 Bb4:2 | C5:1 Eb5:1 Ab5:2 | G5:4 | Ab5:2 F5:1 C5:1 | Eb5:3 G4:1 | C5:1 Bb4:1 Ab4:1 C5:1 | Bb4:4"
    pad = ["B", None, 0, 1, 2, None, 1, 0]
    m.arpejo("piano", 0, ["Eb", "Ab"], 4, pad, .5, .34, 58, 39)
    for b0, cs, mel, v in ((8, A, a, .52), (40, A2, a2, .56), (72, B, b, .54), (104, A2, a2, .52)):
        m.linha("piano", b0, mel, v, pedal=.4)
        m.arpejo("piano", b0, cs, 4, pad, .5, .31, 55, 36)
        if b0 >= 40:
            m.naipe("cordas", b0, cs, 4, .3, 60, grave=39)
        if b0 == 72:
            m.linha("violoncelo", b0, "C4:2 G3:2 | Bb3:4 | Ab3:2 C4:2 | Bb3:2 G3:2 | F3:2 Ab3:2 | G3:4 | Ab3:2 F3:2 | F3:4", .36)
        if b0 == 104:
            m.naipe("corou", b0, cs, 4, .26, 63)
    m.naipe("cordas", 136, ["Ab", "Eb"], 4, .26, 60, grave=39)
    m.linha("piano", 136, "C5:2 Ab4:2 | Bb4:6", .42, pedal=1)
    m.nota("piano", 140, 6, midi("Eb2"), .34)
    m.ritardar(132, 142, 1.35)
    return m.render()


def casa_de_kardec():
    """Christian Petzold (1677-1733), Minueto em sol maior (BWV Anh. 114, Caderno de Anna Magdalena Bach, 1725)."""
    m = Musica("casa_de_kardec", 88, 3, rubato=.02, t60=1.7, escuro=1.3)
    a = ("D5:1 G4:.5 A4:.5 B4:.5 C5:.5 | D5 G4 G4 | E5:1 C5:.5 D5:.5 E5:.5 F#5:.5 | G5 G4 G4 | C5:1 D5:.5 C5:.5 B4:.5 A4:.5 | B4:1 C5:.5 B4:.5 A4:.5 G4:.5 |")
    a1 = a + "F#4:1 G4:.5 A4:.5 B4:.5 G4:.5 | A4:3"
    a2 = a + "A4:1 B4:.5 A4:.5 G4:.5 F#4:.5 | G4:3"
    b1 = ("B5:1 G5:.5 A5:.5 B5:.5 G5:.5 | A5:1 D5:.5 E5:.5 F#5:.5 D5:.5 | G5:1 E5:.5 F#5:.5 G5:.5 D5:.5 | C#5:1 B4:.5 C#5:.5 A4:1 |"
          "A4:.5 B4:.5 C#5:.5 D5:.5 E5:.5 F#5:.5 | G5 F#5 E5 | F#5 A4 C#5 | D5:3")
    b2 = ("D5:1 G4:.5 F#4:.5 G4:1 | E5:1 G4:.5 F#4:.5 G4:1 | D5 C5 B4 | A4:.5 G4:.5 F#4:.5 G4:.5 A4:1 | D4:.5 E4:.5 F#4:.5 G4:.5 A4:.5 B4:.5 |"
          "C5 B4 A4 | B4:.5 D5:.5 G4:1 F#4:1 | G4:3")
    ea1 = "G3:2 A3:1 | B3:3 | C4:3 | B3:3 | A3:3 | G3:3 | D4 B3 G3 | D4:1 D3:.5 C4:.5 B3:.5 A3:.5"
    ea2 = "B3:2 A3:1 | G3 B3 G3 | C4:3 | B3:1 C4:.5 B3:.5 A3:.5 G3:.5 | A3:2 F#3:1 | G3:2 B3:1 | C4 D4 D3 | G3:2 G2:1"
    eb1 = "G3:3 | F#3:3 | E3 G3 E3 | A3:2 A2:1 | A3:3 | B3 D4 C#4 | D4 F#3 A3 | D4 D3 C4"
    eb2 = "B3:3 | C4:3 | B3 A3 G3 | D4:2 r:1 | D3:3 | E3 G3 F#3 | G3 B2 D3 | G3 D3 G2"
    b0 = 0
    for vez in (0, 1):
        for d, e, h in ((a1, ea1, "G G C G Am G D D"), (a2, ea2, "G G C G D G D7 G")) if vez == 0 else ((a1, ea1, "G G C G Am G D D"), (a2, ea2, "G G C G D G D7 G")):
            m.linha("piano", b0, d, .5 if vez == 0 else .54, pedal=.12, ligado=1.0)
            m.linha("piano", b0, e, .38, pedal=.1)
            if b0 == 0:
                m.nota("piano", 0, 2, midi("B3"), .3), m.nota("piano", 0, 2, midi("D4"), .3)
            if vez:
                m.naipe("cordas", b0, h.split(), 3, .24, 59)
            b0 += 24
        for d, e, h in ((b1, eb1, "G D Em A A G D D"), (b2, eb2, "G C G D D C G G")):
            m.linha("piano", b0, d, .5 if vez == 0 else .54, pedal=.12, ligado=1.0)
            m.linha("piano" if vez == 0 else "violoncelo", b0, e, .38 if vez == 0 else .44, pedal=.1 if vez == 0 else 0)
            if vez:
                m.linha("piano", b0, e, .26, pedal=.1)
                m.naipe("cordas", b0, h.split(), 3, .24, 59)
            b0 += 24
    m.ritardar(b0 - 5, b0, 1.5)
    return m.render()


def abertura():
    m = Musica("abertura", 72, 4, t60=3.2, cauda=6)
    cs = "D Gmaj7 D A/C# Bm7 G A".split()
    m.naipe("cordas", 0, cs, 4, .36, 62, grave=38)
    m.naipe("coroa", 8, cs[2:], 4, .24, 65)
    m.arpejo("harpa", 0, cs, 4, ["B", 0, 1, 2, 3, 4, 3, 1], .5, .38, 62, 43)
    m.linha("piano", 8, "F#5:1.5 E5:.5 D5:1 A4:1 | E5:1.5 D5:.5 C#5:2 | D5:1.5 E5:.5 F#5:1 D5:1 | G5:1.5 F#5:.5 D5:1 B4:1 | D5:2 C#5:2 | D5:5", .6, pedal=.6)
    m.linha("sino", 0, "D6:2 A5:2 | B5:2 F#5:2", .24)
    m.naipe("cordas", 28, ["D"], 6, .36, 62, grave=38)
    m.naipe("coroa", 28, ["D"], 6, .24, 65)
    m.arpejo("harpa", 28, ["D"], 6, ["B", "Q", 0, 1, 2, 3, 4, 5], .25, .36, 62, 38, 3)
    m.ritardar(24, 30, 1.3)
    return m.render()


# ==================================================================== Ambientes em laço (tudo circular: o fim emenda no começo)

def ruido_ciclico(n, rng, resposta, canais=1):
    """Ruído periódico de período n: espectro com módulo resposta(f) e fase sorteada. Não tem emenda."""
    f = np.fft.rfftfreq(n, 1 / SR)
    r = []
    for _ in range(canais):
        e = resposta(f) * (rng.standard_normal(len(f)) + 1j * rng.standard_normal(len(f)))
        e[0] = 0
        x = np.fft.irfft(e, n)
        r.append(x / np.std(x))
    return np.stack(r, 1)


def banda(f, c, larg):
    """Sino em escala logarítmica de frequência."""
    return np.exp(-0.5 * (np.log2(np.maximum(f, 1) / c) / larg) ** 2)


def lento(n, rng, periodos, prof):
    """Modulação periódica lenta entre 1-prof e 1."""
    t = np.arange(n) / n
    y = sum(np.sin(TAU * (k * t + rng.uniform())) / (i + 1) for i, k in enumerate(periodos))
    y = (y - y.min()) / (y.max() - y.min())
    return (1 - prof + prof * y)[:, None]


def por_ciclico(x, y, i, pan=0.0):
    idx = (int(i) + np.arange(len(y))) % len(x)
    if x.shape[1] == 1:
        x[idx, 0] += y
    else:
        x[idx, 0] += y * (1 - pan)
        x[idx, 1] += y * (1 + pan)


def gota(rng, f, d):
    n = int(d * SR)
    t = np.arange(n) / SR
    return np.sin(TAU * np.cumsum(f * (1 + 0.5 * t / d)) / SR) * np.exp(-t * 7 / d) * np.minimum(1, t / 0.002)


def fonte():
    rng, n = rng_de("fonte"), 16 * SR
    x = ruido_ciclico(n, rng, lambda f: banda(f, 650, 1.0) + .35 * banda(f, 2400, .8)) * lento(n, rng, (5, 11, 23), .22)
    x += .5 * ruido_ciclico(n, rng, lambda f: banda(f, 1500, .6)) * lento(n, rng, (37, 61, 113), .8)
    for _ in range(420):  # borbulho
        por_ciclico(x, gota(rng, rng.uniform(420, 1500), rng.uniform(.02, .07)) * rng.uniform(.2, 1.1), rng.integers(n))
    return x


def passaro(rng, tipo):
    """Canto curto e suave: assobios puros com deslize (nenhum acima de ~4,6 kHz)."""
    partes = []
    base = rng.uniform(2100, 3300)
    if tipo == 0:
        notas = [(base * r, .11, g) for r, g in ((1, .06), (1.18, -.05), (.94, .1))]
    elif tipo == 1:
        notas = [(base * 1.1, .06, .12)] * int(rng.integers(4, 7))
    else:
        notas = [(base * .85, .32, -.12), (base * .72, .4, .03)]
    for f, d, g in notas:
        k = int(d * SR)
        t = np.linspace(0, 1, k)
        env = np.sin(np.pi * t) ** 1.3
        partes.append(np.sin(TAU * np.cumsum(f * (1 + g * t + .008 * np.sin(TAU * 26 * t * d))) / SR) * env)
        partes.append(np.zeros(int(rng.uniform(.04, .09) * SR)))
    return np.concatenate(partes)


def jardim():
    rng, n = rng_de("jardim"), 28 * SR
    x = .8 * ruido_ciclico(n, rng, lambda f: banda(f, 500, 1.1)) * lento(n, rng, (2, 5, 9), .7)  # folhas e brisa
    x += .28 * ruido_ciclico(n, rng, lambda f: banda(f, 2600, .7)) * lento(n, rng, (3, 7, 13), .9)
    ir = sala(1.3, 1.6, 1.5)[:, 0]
    t = 0.6
    while t < 27:
        c = passaro(rng, int(rng.integers(3)))
        longe = rng.uniform(.25, 1)
        c = np.concatenate([c, np.zeros(int(1.4 * SR))])
        y = c * longe + oaconvolve(c, ir)[:len(c)] * .5
        por_ciclico(x, y * 1.7 * longe, t * SR)
        t += rng.uniform(1.1, 3.4)
    return x


def vento_umbral():
    rng, n = rng_de("vento"), 32 * SR
    x = 1.0 * ruido_ciclico(n, rng, lambda f: banda(f, 130, .9), 2) * lento(n, rng, (2, 3, 7), .55)
    for c, ks, g in ((300, (1, 4, 9), .7), (470, (2, 5, 11), .42), (720, (3, 7, 10), .22)):  # rajadas largas, sem assobio agudo
        x += g * ruido_ciclico(n, rng, lambda f: banda(f, c, .35), 2) * lento(n, rng, ks, .92) ** 1.5
    return x


def enfermaria():
    rng, n = rng_de("enfermaria"), 30 * SR
    x = .8 * ruido_ciclico(n, rng, lambda f: banda(f, 180, .8), 2)  # ar da sala
    x += .16 * ruido_ciclico(n, rng, lambda f: banda(f, 900, .8), 2) * lento(n, rng, (8, 8, 8), .8)  # respirações calmas
    t = np.arange(n) / n
    for m, k in ((50, 1), (57, 2), (62, 1), (66, 3)):  # acorde quase imperceptível; frequências ajustadas ao laço
        f = round(hz(m) * n / SR)
        for c in (0, 1):
            x[:, c] += .22 * np.sin(TAU * f * t + c + k) * (.55 + .45 * np.sin(TAU * (k * t + k / 5)))
    ir = sala(2.4, 2.8, 2)[:, 0]
    for s, ps in ((5.2, "A5"), (17.5, "F#5"), (24.0, "D5")):
        y = sino(midi(ps), 2, .5, rng)[:, 0]
        y = np.concatenate([y, np.zeros(SR)])
        por_ciclico(x, .5 * y + oaconvolve(y, ir)[:len(y)], s * SR, rng.uniform(-.4, .4))
    return x


def cidade():
    rng, n = rng_de("cidade"), 36 * SR
    x = .7 * ruido_ciclico(n, rng, lambda f: banda(f, 220, 1.0), 2) * lento(n, rng, (2, 5, 7), .3)
    # Burburinho distante: "vozes" sem palavras (vogais em ritmo de sílabas), passadas por uma sala grande.
    vz = np.zeros((n, 2))
    for v in range(16):
        f0 = rng.uniform(105, 230)
        pos, pan = rng.uniform(0, 34), rng.uniform(-.8, .8)
        for _ in range(int(rng.integers(3, 6))):
            for _ in range(int(rng.integers(4, 11))):
                d = rng.uniform(.11, .24)
                k = int(d * SR)
                vog = "uao"[int(rng.integers(3))]
                tab = tabela(harm_coro(int(round(69 + 12 * np.log2(f0 / 440))), vog))
                fase = np.cumsum(f0 * (1 + rng.uniform(-.08, .08) + np.linspace(.04, -.06, k))) / SR
                y = np.interp((fase % 1) * 4096, np.arange(4096), tab) * np.sin(np.linspace(0, np.pi, k)) ** .8
                por_ciclico(vz, y * rng.uniform(.4, 1), pos * SR, pan)
                pos += d * rng.uniform(.85, 1.25)
            pos += rng.uniform(1.2, 5)
    vz = np.fft.irfft(np.fft.rfft(vz, axis=0) * np.fft.rfft(sala(2.6, 3.0, 2.5), n, axis=0), n, axis=0)  # convolução circular
    f = np.fft.rfftfreq(n, 1 / SR)
    vz = np.fft.irfft(np.fft.rfft(vz, axis=0) * (1 / (1 + (f / 1100) ** 4))[:, None], n, axis=0)
    x += vz / np.std(vz) * .75
    for s, ps in ((8, "D5"), (9.1, "A4"), (27, "F#5")):  # carrilhão muito ao longe
        y = np.concatenate([sino(midi(ps), 2.5, .6, rng)[:, 0], np.zeros(2 * SR)])
        por_ciclico(x, oaconvolve(y, sala(3, 3.4, 2)[:, 0])[:len(y)] * .8, s * SR, .3)
    c = np.concatenate([passaro(rng, 0), np.zeros(SR)])
    for s in (3.1, 14.4, 21.7, 32.2):
        por_ciclico(x, oaconvolve(c, sala(1.8, 2.2, 1.5)[:, 0])[:len(c)] * .55, s * SR, rng.uniform(-.7, .7))
    return x


def aerobus_cruzeiro():
    rng, n = rng_de("cruzeiro"), 10 * SR
    t = np.arange(n) / n
    x = 1.0 * ruido_ciclico(n, rng, lambda f: banda(f, 260, .8)) * lento(n, rng, (3, 7), .25)
    x += .25 * ruido_ciclico(n, rng, lambda f: banda(f, 1300, .7)) * lento(n, rng, (2, 5), .4)
    for m, g in ((38, .55), (45, .5), (50, .4), (57, .22), (62, .1)):  # zumbido afinado em ré-lá, com batimento lento
        k = round(hz(m) * n / SR)
        x[:, 0] += g * (np.sin(TAU * k * t) + .6 * np.sin(TAU * (k + 4) * t + 1)) * (1 + .15 * np.sin(TAU * 5 * t + m))
    return x


def motor_carro():
    """Motor em marcha constante; o jogo sobe o tom com a velocidade."""
    rng, n = rng_de("motor_carro"), 4 * SR
    t = np.arange(n) / n
    x = np.zeros((n, 1))
    for k, g in ((1, .55), (2, .7), (3, .28), (4, .34), (6, .16), (8, .08)):  # explosões a 48 Hz e seus harmônicos
        for j, v in ((0, 1), (-3, .25), (5, .18)):                            # vizinhas próximas: leve irregularidade
            x[:, 0] += g * v * np.sin(TAU * (round(48 * 4 * k) + j) * t + rng.uniform(0, TAU))
    x += .35 * ruido_ciclico(n, rng, lambda f: banda(f, 190, .7)) * (1 + .3 * np.sin(TAU * 96 * t))[:, None]
    x += .10 * ruido_ciclico(n, rng, lambda f: banda(f, 900, .8))  # pneus e ar
    return x


# ==================================================================== Efeitos curtos

def vazio(seg, canais=2):
    return np.zeros((int(seg * SR), canais))


def soma(x, y, t):
    i = int(t * SR)
    y = y[:max(0, len(x) - i)]
    x[i:i + len(y)] += y
    return x


def acabar(x, t60=1.8, mistura=.6, fade=.4, escuro=1.3):
    x = x + mistura * oaconvolve(x, sala(t60, t60 + .5, escuro), axes=0)[:len(x)]
    f = int(fade * SR)
    x[-f:] *= (0.5 * (1 + np.cos(np.pi * np.arange(f) / f)))[:, None]
    x[:64] *= np.linspace(0, 1, 64)[:, None]
    return x


def sopro_de_ar(dur, rng, f_ini, f_fim, larg=.6, forma=1.0):
    """Ruído com a banda deslizando de f_ini a f_fim (mistura de bandas fixas)."""
    n = int(dur * SR)
    t = np.linspace(0, 1, n)
    cs = np.geomspace(min(f_ini, f_fim) * .7, max(f_ini, f_fim) * 1.4, 7)
    alvo = np.log2(f_ini) + (np.log2(f_fim) - np.log2(f_ini)) * t
    y = np.zeros((n, 2))
    for c in cs:
        r = ruido_ciclico(n, rng, lambda f: banda(f, c, larg * .6), 2)
        y += r * np.exp(-.5 * ((np.log2(c) - alvo) / (larg * .7)) ** 2)[:, None]
    return y * (np.sin(np.pi * t ** forma) ** 1.4)[:, None] * .2


def prece():
    r, x = rng_de("prece"), vazio(4.2)
    for i, p in enumerate(("D4", "A4", "D5", "F#5")):
        soma(x, tocar("coroa" if i > 1 else "corou", midi(p), 1.9, .5, r), .12 * i)
    for i, p in enumerate(("D5", "A5")):
        soma(x, tocar("sino", midi(p), 2.4, .42, r), .1 + .55 * i)
    return acabar(x, 2.4, .8, 1.0)


def passe():
    r, x = rng_de("passe"), vazio(4.4)
    soma(x, sopro_de_ar(3.2, r, 500, 1500), 0)
    for i, p in enumerate(("G4", "D5", "A5", "B5")):
        soma(x, tocar("corou", midi(p) - 12, 2.2, .34, r), .15 * i)
        soma(x, tocar("sino", midi(p), 1.8, .28, r), .3 + .32 * i)
    return acabar(x, 2.6, .9, 1.0)


def agua_fluidificada():
    r, x = rng_de("agua"), vazio(2.8)
    for i in range(9):  # água sendo servida
        d = r.uniform(.05, .1)
        soma(x, np.repeat(gota(r, 380 + 70 * i + r.uniform(-40, 40), d)[:, None], 2, 1) * r.uniform(.3, .5), .05 + i * .075 + r.uniform(0, .03))
    soma(x, sopro_de_ar(.9, r, 700, 1700) * .5, 0)
    soma(x, tocar("sino", midi("A5"), 1.6, .4, r), .75)
    soma(x, tocar("sino", midi("E6"), 1.4, .28, r), .9)
    return acabar(x, 1.8, .6, .7)


def missao_concluida():
    r, x = rng_de("missao"), vazio(3.8)
    for i, p in enumerate("D4 F#4 A4 D5 F#5 A5".split()):
        soma(x, tocar("harpa", midi(p), 2.4, .62, r), .085 * i)
    for p in "D4 A4 F#5".split():
        soma(x, tocar("cordas", midi(p), 1.3, .42, r), .35)
    soma(x, tocar("sino", midi("D6"), 2, .42, r), .52)
    return acabar(x, 2, .6, .9)


def lugar_descoberto():
    r, x = rng_de("lugar"), vazio(5)
    for t, d, ps in ((0, .9, "G3 D4 B4"), (.8, 2.2, "A3 E4 C#5 A5")):
        for p in ps.split():
            soma(x, tocar("cordas", midi(p), d, .55, r), t)
            soma(x, tocar("corou", midi(p), d, .3, r), t)
    for i, p in enumerate("A4 C#5 E5 A5".split()):
        soma(x, tocar("harpa", midi(p), 2.5, .5, r), .95 + .11 * i)
    return acabar(x, 2.6, .7, 1.2)


def papel(rng, dur, f, forma=.6):
    n = int(dur * SR)
    t = np.linspace(0, 1, n)
    y = ruido_ciclico(n, rng, lambda q: banda(q, f, .75) + .4 * banda(q, f * .4, .6), 2)
    grao = np.repeat(rng.uniform(.25, 1, int(dur * 240) + 1), SR // 240 + 1)[:n]
    grao = np.convolve(grao, np.hanning(180) / 90, "same")
    return y * (grao * np.sin(np.pi * t ** forma) ** 1.6)[:, None] * .22


def livro_abrir():
    r, x = rng_de("abrir"), vazio(1.1)
    t = np.arange(int(.25 * SR)) / SR
    soma(x, np.repeat((np.sin(TAU * 105 * t) * np.exp(-t * 26) * np.minimum(1, t / .004))[:, None], 2, 1) * .45, .02)
    soma(x, papel(r, .34, 1500), .04)
    soma(x, papel(r, .42, 2100, .8), .3)
    return acabar(x, .5, .2, .25)


def livro_pagina(i):
    r, x = rng_de("pagina", i), vazio(.75)
    soma(x, papel(r, .34 + .04 * i, 1900 + 250 * i, .55 + .1 * i), 0)
    soma(x, papel(r, .12, 1100) * .6, .28 + .03 * i)
    return acabar(x, .4, .15, .15)


def conversa(i):
    """Dois ou três 'hm' curtos e macios, como marimba de madeira com um pouco de voz."""
    r, x = rng_de("conversa", i), vazio(.95)
    for k, p in enumerate((("D4", "F#4"), ("E4", "D4", "A4"), ("A4", "F#4"))[i]):
        m = midi(p)
        n = int(.3 * SR)
        t = np.arange(n) / SR
        y = np.sin(TAU * hz(m) * t) * np.exp(-t * 15) + .18 * np.sin(TAU * hz(m) * 3.9 * t) * np.exp(-t * 45)
        soma(x, np.repeat((y * np.minimum(1, t / .003))[:, None], 2, 1) * .3, .02 + .12 * k)
        soma(x, tocar("coroo", m, .13, .3, r) * .5, .02 + .12 * k)
    return acabar(x, .7, .25, .3)


def chegada_nosso_lar():
    r, x = rng_de("chegada"), vazio(10)
    for t, d, ps, v in ((0, 2.6, "G3 D4 B4", .42), (2.3, 2.6, "A3 E4 C#5", .5), (4.6, 3.2, "D3 A3 F#4 D5", .58)):
        for p in ps.split():
            soma(x, tocar("cordas", midi(p), d, v, r), t)
            soma(x, tocar("coroa", midi(p) + (12 if midi(p) < 57 else 0), d, v * .8, r), t)
    for i, p in enumerate("G4 B4 D5 G5 A4 C#5 E5 A5 D4 F#4 A4 D5 F#5 A5 D6".split()):
        soma(x, tocar("harpa", midi(p), 3, .46, r), (.3 + .42 * i) if i < 8 else 4.65 + .13 * (i - 8))
    soma(x, tocar("sino", midi("F#6"), 3, .26, r), 5.7)
    return acabar(x, 3.2, .8, 2.2)


def escudo_pulso():
    r, n = rng_de("escudo"), int(3.2 * SR)
    t = np.arange(n) / SR
    env = np.sin(np.clip(t / .5, 0, 1) * np.pi / 2) ** 2 * np.exp(-np.maximum(0, t - .5) * 1.5)
    x = np.zeros((n, 2))
    for c in (0, 1):
        for m, g in ((38, .5), (45, .42), (50, .34), (57, .2), (66, .07)):
            x[:, c] += g * np.sin(TAU * hz(m) * (1 + (c - .5) * .003) * t + m) * env
    x += sopro_de_ar(3.2, r, 220, 700, forma=.6) * .7
    soma(x, tocar("sino", midi("D5"), 2, .2, r), .3)
    return acabar(x, 2, .5, .9)


def motor(dur, f_de, f_para, rng, env):
    n = int(dur * SR)
    t = np.linspace(0, 1, n)
    s = t * t * (3 - 2 * t)
    f = f_de * (f_para / f_de) ** s
    x = np.zeros((n, 2))
    for c in (0, 1):
        for r, g in ((1, .5), (1.5, .4), (2, .3), (3, .16), (4, .06)):
            x[:, c] += g * np.sin(TAU * np.cumsum(f * r * (1 + (c - .5) * .004)) / SR + r)
    return x * env(t)[:, None] * .5


def aerobus_partida():
    r = rng_de("partida")
    x = motor(4.5, 49, 73.42, r, lambda t: np.clip(t * 4, 0, 1) * np.clip((1 - t) * 3, 0, 1) ** 1.2)
    x += sopro_de_ar(4.5, r, 220, 900, forma=1.3) * 1.3
    for i, p in enumerate("A4 D5".split()):
        soma(x, tocar("sino", midi(p), 1.6, .3, r), .1 + .28 * i)
    return acabar(x, 1.4, .3, .8)


def aerobus_parada():
    r = rng_de("parada")
    x = motor(4.2, 73.42, 46, r, lambda t: np.clip(t * 5, 0, 1) * np.clip((1 - t) * 1.6, 0, 1) ** 1.3)
    x += sopro_de_ar(4.2, r, 900, 220, forma=.7) * 1.2
    soma(x, sopro_de_ar(.8, r, 1400, 600) * .8, 3.1)
    return acabar(x, 1.4, .3, .7)


def aerobus_aviso():
    r, x = rng_de("aviso"), vazio(3.2)
    for i, p in enumerate("A5 F#5 D5".split()):
        soma(x, tocar("sino", midi(p), 1.8, .62, r), .34 * i)
        soma(x, tocar("harpa", midi(p) - 12, 1.8, .4, r), .34 * i)
    return acabar(x, 1.6, .5, .8)


def buzina():
    """Buzina de dois tons, curta e sem estridência."""
    n = int(.5 * SR)
    t = np.arange(n) / SR
    x = np.zeros((n, 2))
    for f in (392., 494.):
        for k, g in ((1, 1), (2, .5), (3, .34), (4, .15), (5, .08)):
            x += (g * np.sin(TAU * f * k * t + k))[:, None]
    x *= (np.minimum(1, t / .015) * np.minimum(1, np.maximum(0, .42 - t) / .06))[:, None]
    return acabar(filtro(x, "low", 2600) * .4, .5, .12, .05)


def carro_partida():
    r = rng_de("carro_partida")
    x = motor(1.5, 30, 62, r, lambda t: np.clip(t * 9, 0, 1) * np.clip((1 - t) * 2.2, 0, 1))
    t = np.arange(int(.55 * SR)) / SR                             # motor de arranque
    giro = np.sin(TAU * 118 * t) * (.55 + .45 * np.sin(TAU * 11 * t)) * np.minimum(1, (.55 - t) / .08)
    soma(x, np.stack([giro, giro], 1) * .35, 0)
    return acabar(x, .6, .15, .2)


def sirene():
    """Sirene de ambulância: sobe e desce devagar, sem estridência; dura três segundos e emenda na próxima."""
    n = int(3 * SR)
    t = np.arange(n) / SR
    f = 620 + 230 * np.sin(TAU * t / 1.5 - np.pi / 2)
    fase = TAU * np.cumsum(f) / SR
    x = sum(g * np.sin(k * fase + k) for k, g in ((1, 1), (2, .38), (3, .22), (4, .08)))
    x = x * np.minimum(1, t / .02) * np.minimum(1, (3 - t) / .03)
    return filtro(np.stack([x, x], 1), "low", 2400) * .4


def batida():
    """Batida leve: pneu que freia, lata amassando e um tilintar de plástico."""
    r = rng_de("batida")
    n = int(1.5 * SR)
    t = np.arange(n) / SR
    x = np.zeros((n, 2))
    freio = np.sin(TAU * (820 * t + 60 * np.sin(TAU * 7 * t))) * .22 + r.normal(0, .16, n)
    x += (filtro(np.stack([freio, freio], 1), "band", (500, 2200)).T * np.clip(t / .05, 0, 1) * np.clip((.42 - t) / .06, 0, 1)).T
    a = np.maximum(0, t - .42)
    vivo = t >= .42
    baque = np.sin(TAU * 62 * a) * np.exp(-a * 16) * 1.1 + r.normal(0, 1, n) * np.exp(-a * 26) * .8
    lata = sum(np.sin(TAU * f * a + f) * np.exp(-a * d) * g for f, d, g in ((311, 14, .3), (457, 18, .24), (733, 22, .16), (1190, 30, .1)))
    x += filtro(np.stack([(baque + lata) * vivo] * 2, 1), "low", 3400)
    for _ in range(9):
        q = .5 + r.random() * .5
        b = np.maximum(0, t - q)
        s = np.sin(TAU * r.uniform(1500, 3200) * b) * np.exp(-b * 55) * (t >= q) * r.uniform(.04, .12)
        x += s[:, None]
    return acabar(x * .5, .6, .16, .2)


# ==================================================================== Catálogo

ORIGINAL = "composição original do projeto"
# nome -> (função, título pt, título en, crédito)
FAIXAS = {
    "nosso_lar_dia": (nosso_lar_dia, "Amanhecer em Nosso Lar", "Dawn in Nosso Lar", ORIGINAL),
    "nosso_lar_jardins": (nosso_lar_jardins, "Jardins de Nosso Lar", "Gardens of Nosso Lar", ORIGINAL),
    "nosso_lar_noite": (nosso_lar_noite, "Erik Satie - Gymnopédie nº 1 (arranjo)", "Erik Satie - Gymnopédie No. 1 (arrangement)",
                        "Erik Satie (m. 1925), Gymnopédie nº 1, 1888: primeira parte, arranjo e final próprios"),
    "campo_da_musica": (campo_da_musica, "J. S. Bach - Prelúdio em dó maior (arranjo)", "J. S. Bach - Prelude in C major (arrangement)",
                        "J. S. Bach (m. 1750), Prelúdio BWV 846, 1722: arranjo próprio"),
    "umbral": (umbral, "Névoa e Esperança", "Mist and Hope", ORIGINAL),
    "posto_de_socorro": (posto_de_socorro, "Mãos que Acolhem", "Welcoming Hands", ORIGINAL),
    "centro_espirita": (centro_espirita, "Noite de Estudo", "Study Evening", ORIGINAL),
    "casa_de_kardec": (casa_de_kardec, "C. Petzold - Minueto em sol maior (arranjo)", "C. Petzold - Minuet in G major (arrangement)",
                       "Christian Petzold (m. 1733), Minueto BWV Anh. 114, 1725: arranjo próprio"),
    "abertura": (abertura, "Abertura", "Opening", ORIGINAL),
}
# nome -> (função, canais, legenda pt, legenda en, alcance em blocos, em fluxo)
LACOS = {
    "fonte": (fonte, 1, "Água de fonte", "Fountain water", 20, False),
    "jardim": (jardim, 1, "Pássaros no jardim", "Birds in the garden", 28, False),
    "vento_umbral": (vento_umbral, 2, "Vento distante", "Distant wind", 16, True),
    "enfermaria": (enfermaria, 2, "Silêncio da enfermaria", "Quiet infirmary", 16, True),
    "cidade": (cidade, 2, "Cidade ao longe", "Distant city", 16, True),
}
EFEITOS = {
    "prece": ([prece], "Prece", "Prayer", 16),
    "passe": ([passe], "Passe", "Passe (laying on of hands)", 16),
    "agua_fluidificada": ([agua_fluidificada], "Água fluidificada", "Fluidified water", 16),
    "missao_concluida": ([missao_concluida], "Missão concluída", "Mission complete", 16),
    "lugar_descoberto": ([lugar_descoberto], "Lugar descoberto", "Place discovered", 16),
    "livro_abrir": ([livro_abrir], "Livro se abre", "Book opens", 16),
    "livro_pagina": ([lambda: livro_pagina(0), lambda: livro_pagina(1), lambda: livro_pagina(2)], "Página virada", "Page turns", 16),
    "conversa": ([lambda: conversa(0), lambda: conversa(1), lambda: conversa(2)], "Alguém conversa", "Someone talks", 16),
    "chegada_nosso_lar": ([chegada_nosso_lar], "Chegada a Nosso Lar", "Arrival at Nosso Lar", 16),
    "escudo_pulso": ([escudo_pulso], "Escudo do posto pulsa", "Shelter shield pulses", 32),
    "aerobus_partida": ([aerobus_partida], "Aeróbus parte", "Aerobus departs", 32),
    "aerobus_cruzeiro": ([aerobus_cruzeiro], "Aeróbus passa", "Aerobus passes", 24),
    "aerobus_parada": ([aerobus_parada], "Aeróbus para", "Aerobus stops", 32),
    "aerobus_aviso": ([aerobus_aviso], "Aviso de estação", "Station chime", 24),
    "motor_carro": ([motor_carro], "Carro passa", "Car passes", 20),
    "buzina": ([buzina], "Buzina", "Car horn", 32),
    "carro_partida": ([carro_partida], "Carro dá partida", "Car starts", 16),
    "sirene": ([sirene], "Sirene de ambulância", "Ambulance siren", 64),
    "batida": ([batida], "Carros batem de leve", "Cars bump", 40),
}
CIRCULARES = set(LACOS) | {"aerobus_cruzeiro", "motor_carro"}
LUFS = {"musica": -20.0, "ambiente": -27.0, "efeito": -21.0}
PICO = -2.0  # dBFS antes do Vorbis (o codec pode passar um pouco)


def lista():
    """[(arquivo relativo sem extensão, grupo, função, canais)]"""
    r = [("musica/" + k, "musica", v[0], 2) for k, v in FAIXAS.items()]
    r += [("ambiente/" + k, "ambiente", v[0], v[1]) for k, v in LACOS.items()]
    for k, (fs, *_) in EFEITOS.items():
        r += [("efeito/" + k + (str(i + 1) if len(fs) > 1 else ""), "efeito", f, 1) for i, f in enumerate(fs)]
    return r


def sonoridade(x):
    """Sonoridade integrada (ITU-R BS.1770, com portas), em LUFS."""
    x = x if x.ndim == 2 else x[:, None]
    # Filtro K a 48 kHz recalculado para 44,1 kHz.
    def bi(b, a, y):
        return sosfilt(np.array([[*b, *a]]), y, axis=0)
    f0, G, Q = 1681.974450955533, 3.999843853973347, 0.7071752369554196
    K = np.tan(np.pi * f0 / SR)
    Vh, Vb = 10 ** (G / 20), (10 ** (G / 20)) ** 0.4996667741545416
    a0 = 1 + K / Q + K * K
    y = bi([(Vh + Vb * K / Q + K * K) / a0, 2 * (K * K - Vh) / a0, (Vh - Vb * K / Q + K * K) / a0], [1, 2 * (K * K - 1) / a0, (1 - K / Q + K * K) / a0], x)
    f0, Q = 38.13547087602444, 0.5003270373238773
    K = np.tan(np.pi * f0 / SR)
    a0 = 1 + K / Q + K * K
    y = bi([1, -2, 1], [1, 2 * (K * K - 1) / a0, (1 - K / Q + K * K) / a0], y)
    w, h = int(.4 * SR), int(.1 * SR)
    if len(y) < w:
        y = np.concatenate([y, np.zeros((w - len(y), y.shape[1]))])
    c = np.concatenate([np.zeros((1, y.shape[1])), np.cumsum(y ** 2, axis=0)])
    p = np.array([((c[i + w] - c[i]) / w).sum() for i in range(0, len(y) - w + 1, h)])
    p *= 2 if y.shape[1] == 1 else 1  # mono sai igual nos dois alto-falantes
    L = lambda q: -0.691 + 10 * np.log10(np.maximum(q, 1e-12))
    p = p[L(p) > -70]
    if not len(p):
        return -99.0
    p = p[L(p) > L(p.mean()) - 10]
    return float(L(p.mean()))


def limitar(x, teto):
    """Limitador com ataque antecipado: reduz só os picos, sem distorcer."""
    from scipy.ndimage import maximum_filter1d, uniform_filter1d
    pico = np.max(np.abs(x), axis=1)
    if pico.max() <= teto:
        return x
    g = np.minimum(1, teto / np.maximum(maximum_filter1d(pico, 1501), 1e-9))
    return x * uniform_filter1d(g, 1201)[:, None]


def finalizar(x, grupo, canais, circular):
    if canais == 1 and x.shape[1] == 2:
        x = x.mean(axis=1, keepdims=True)
    if circular:
        f = np.fft.rfftfreq(len(x), 1 / SR)
        x = np.fft.irfft(np.fft.rfft(x, axis=0) * ((f > 28) / np.sqrt(1 + (f / 9000) ** 4))[:, None], len(x), axis=0)
    alvo, teto = LUFS[grupo], 10 ** (PICO / 20)
    for _ in range(3):
        x = x * 10 ** ((alvo - sonoridade(x)) / 20)
        x = limitar(x, teto) if not circular else x
    if circular:
        x = x * min(1, teto / np.max(np.abs(x)))
    if circular:  # o laço pode começar em qualquer ponto: escolhe o mais quieto, onde o Vorbis erra menos na borda
        e = np.abs(x).sum(axis=1)
        j = np.fft.irfft(np.fft.rfft(e) * np.fft.rfft(np.hanning(1200), len(e)), len(e))
        x = np.roll(x, -((int(np.argmin(j)) - 600) % len(x)), axis=0)
    return x


def ffmpeg(args, dados=None):
    subprocess.run(["ffmpeg", "-y", "-hide_banner", "-loglevel", "error", *args], input=dados, check=True)


def gerar(i):
    arq, grupo, f, canais = lista()[i]
    circular = arq.split("/")[1] in CIRCULARES
    x = finalizar(f(), grupo, canais, circular)
    pcm = (np.clip(x, -1, 1) * 32767).round().astype("<i2").tobytes()
    ent = ["-f", "s16le", "-ar", str(SR), "-ac", str(canais), "-i", "-"]
    ogg, mp3 = os.path.join(ASSETS, "sounds", arq + ".ogg"), os.path.join(AMOSTRAS, arq.replace("/", "_") + ".mp3")
    os.makedirs(os.path.dirname(ogg), exist_ok=True)
    os.makedirs(AMOSTRAS, exist_ok=True)
    # O vento quase não tem agudos: em qualidade menor, o erro do Vorbis na borda do laço viraria um "tic" audível.
    q = "4" if grupo == "musica" else "10" if arq.endswith(("vento_umbral", "motor_carro")) else "6" if circular else "3"
    ffmpeg([*ent, "-c:a", "libvorbis", "-q:a", q, "-map_metadata", "-1", "-flags", "+bitexact", "-fflags", "+bitexact", ogg], pcm)
    ffmpeg([*ent, "-c:a", "libmp3lame", "-b:a", "160k", mp3], pcm)
    return f"{arq}: {len(x) / SR:.1f}s, {os.path.getsize(ogg) // 1024} KB"


def recursos():
    """sounds.json e legendas (os nomes das faixas aparecem no aviso 'tocando agora' do jogo)."""
    js, pt, en = {}, {}, {}
    leg = "subtitles.espiritismo_som."
    s = lambda arq, **k: {"name": "espiritismo_som:" + arq, **k}
    for k, (_, p, e, _) in FAIXAS.items():
        js["musica." + k] = {"sounds": [s("musica/" + k, stream=True, volume=.6)]}
        pt["espiritismo_som.musica." + k], en["espiritismo_som.musica." + k] = p, e
    # Em Nosso Lar, de dia, duas faixas se alternam.
    js["musica.nosso_lar_dia"]["sounds"].append(s("musica/nosso_lar_jardins", stream=True, volume=.6))
    del js["musica.nosso_lar_jardins"]
    for k, (_, _, p, e, alc, fluxo) in LACOS.items():
        x = {"attenuation_distance": alc}
        if fluxo:
            x = {"stream": True}
        js["ambiente." + k] = {"subtitle": leg + "ambiente." + k, "sounds": [s("ambiente/" + k, **x)]}
        pt[leg + "ambiente." + k], en[leg + "ambiente." + k] = p, e
    for k, (fs, p, e, alc) in EFEITOS.items():
        nomes = [k + str(i + 1) for i in range(len(fs))] if len(fs) > 1 else [k]
        js["efeito." + k] = {"subtitle": leg + "efeito." + k, "sounds": [s("efeito/" + n, **({"attenuation_distance": alc} if alc != 16 else {})) for n in nomes]}
        pt[leg + "efeito." + k], en[leg + "efeito." + k] = p, e
    pt.update({"key.mod_espiritismo_minecraft.musica_do_mod": "Músicas do mod (ligar/desligar)"})
    en.update({"key.mod_espiritismo_minecraft.musica_do_mod": "Mod music (on/off)"})
    os.makedirs(os.path.join(ASSETS, "lang"), exist_ok=True)
    for arq, d in (("sounds.json", js), ("lang/pt_br.json", pt), ("lang/en_us.json", en)):
        with open(os.path.join(ASSETS, arq), "w", encoding="utf-8", newline="\n") as f:
            json.dump(d, f, ensure_ascii=False, indent=2)
            f.write("\n")


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    pedidos = sys.argv[1:]
    recursos()
    idx = [i for i, l in enumerate(lista()) if not pedidos or any(l[0].split("/")[1].startswith(p) for p in pedidos)]
    with ProcessPoolExecutor(4) as ex:
        for r in ex.map(gerar, idx):
            print(r, flush=True)
