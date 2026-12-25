"""Mede os .ogg gerados por sons.py (já decodificados do Vorbis) e desenha espectrogramas.

    python arte_fonte/sons_verificar.py      sai com código 1 se algum limite falhar
"""
import json
import os
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

import sons

SR = sons.SR
SAIDA = os.path.join(sons.AMOSTRAS, "espectrogramas")


def ler(arq, canais):
    p = subprocess.run(["ffmpeg", "-v", "error", "-i", arq, "-f", "f32le", "-"], capture_output=True, check=True)
    return np.frombuffer(p.stdout, "<f4").reshape(-1, canais).astype(float)


def info(arq):
    p = subprocess.run(["ffprobe", "-v", "error", "-show_entries", "stream=codec_name,channels,sample_rate", "-of", "json", arq], capture_output=True, check=True)
    return json.loads(p.stdout)["streams"][0]


def espectro(x, n=2048, passo=1024):
    m = x.mean(axis=1)
    if len(m) < n * 2:
        m = np.pad(m, (0, n * 2 - len(m)))
    q = np.lib.stride_tricks.sliding_window_view(m, n)[::passo] * np.hanning(n)
    return np.abs(np.fft.rfft(q, axis=1)) ** 2


CORES = np.array([(8, 8, 24), (40, 20, 90), (120, 30, 120), (210, 70, 80), (250, 170, 60), (255, 250, 200)], float)


def desenhar(x, titulo, w=560, h=230):
    """Espectrograma (30 Hz a 16 kHz, escala log, 80 dB) com a forma de onda embaixo."""
    e = espectro(x, 4096, max(256, len(x) // (w * 2)))
    f = np.fft.rfftfreq(4096, 1 / SR)
    alvo = np.geomspace(30, 16000, h)[::-1]
    ix = np.clip(np.searchsorted(f, alvo), 0, len(f) - 1)
    t = np.linspace(0, len(e) - 1, w).astype(int)
    d = 10 * np.log10(e[t][:, ix].T + 1e-12)
    v = np.clip((d - d.max() + 80) / 80, 0, 1) * (len(CORES) - 1)
    i = np.minimum(v.astype(int), len(CORES) - 2)
    img = CORES[i] + (CORES[i + 1] - CORES[i]) * (v - i)[..., None]
    im = Image.new("RGB", (w, h + 66), (20, 20, 26))
    im.paste(Image.fromarray(img.astype(np.uint8)), (0, 16))
    dr = ImageDraw.Draw(im)
    dr.text((4, 2), titulo, fill=(255, 255, 255))
    for hz in (100, 440, 1000, 4000, 8000):
        y = 16 + int(np.argmin(abs(alvo - hz)))
        dr.text((2, y - 6), str(hz), fill=(170, 220, 255))
        dr.line((26, y, 32, y), fill=(170, 220, 255))
    m = np.abs(x).max(axis=1)
    for c, bl in enumerate(np.array_split(m, w)):
        a = bl.max() * 24 if len(bl) else 0
        dr.line((c, h + 41 - a, c, h + 41 + a), fill=(120, 200, 160))
    return im


def main():
    os.makedirs(SAIDA, exist_ok=True)
    falhas, linhas, folhas, total = [], [], {}, 0
    for arq, grupo, _, canais in sons.lista():
        nome = arq.split("/")[1]
        ogg = os.path.join(sons.ASSETS, "sounds", arq + ".ogg")
        if not os.path.exists(ogg):
            falhas.append(arq + ": arquivo ausente")
            continue
        total += os.path.getsize(ogg)
        i = info(ogg)
        x = ler(ogg, canais)
        dur, pico = len(x) / SR, 20 * np.log10(np.abs(x).max() + 1e-12)
        lufs = sons.sonoridade(x)
        e = espectro(x).sum(axis=0)
        f = np.fft.rfftfreq(2048, 1 / SR)
        cent, agudo = (e * f).sum() / e.sum(), e[f > 5000].sum() / e.sum() * 100
        exige = lambda ok, msg: ok or falhas.append(f"{arq}: {msg}")
        exige(i["codec_name"] == "vorbis" and int(i["channels"]) == canais and int(i["sample_rate"]) == SR, "formato " + str(i))
        exige(pico < -1, f"pico {pico:.2f} dBFS")
        exige(abs(lufs - sons.LUFS[grupo]) < 1.5, f"sonoridade {lufs:.1f} LUFS")
        exige(agudo < 6, f"agudos demais ({agudo:.1f}% acima de 5 kHz)")
        exige(abs(x.mean()) < 1e-3, "nível contínuo (DC)")
        # Estalo: salto entre amostras muito acima do que é normal naquela faixa.
        salto = np.abs(np.diff(x, 2, axis=0)).max(axis=1)
        emenda = ""
        if nome in sons.CIRCULARES:
            v = np.concatenate([x[-SR:], x[:SR]])
            s2 = np.abs(np.diff(v, 2, axis=0)).max(axis=1)
            no_ponto, normal = s2[SR - 40:SR + 40].max(), np.percentile(salto, 99.9)
            r1, r2 = [np.sqrt(np.mean(q ** 2)) for q in (x[-SR // 5:], x[:SR // 5])]
            emenda = f"emenda {no_ponto / normal:.2f}x, nível {20 * np.log10(r2 / r1):+.1f} dB"
            exige(no_ponto < normal * 1.5, "estalo na emenda do laço: " + emenda)
            exige(abs(20 * np.log10(r2 / r1)) < 4, "degrau de volume na emenda: " + emenda)
        else:
            exige(np.abs(x[:20]).max() < .02 and np.abs(x[-20:]).max() < .02, "não começa ou não termina em silêncio")
        if grupo == "musica":
            exige(30 <= dur <= 60 if nome == "abertura" else 60 <= dur <= 150, f"duração {dur:.0f}s")
            q = np.array([np.sqrt(np.mean(b ** 2)) for b in np.array_split(x, int(dur * 2))])
            miolo = q[4:-10]
            emenda = f"dinâmica {20 * np.log10(np.percentile(miolo, 95) / np.percentile(miolo, 5)):.0f} dB"
            exige(miolo.min() > 1e-3, "buraco de silêncio no meio")
        linhas.append(f"{arq:32s} {dur:6.1f}s {canais}c pico {pico:6.2f} dBFS  {lufs:6.1f} LUFS  centro {cent:5.0f} Hz  >5k {agudo:4.1f}%  {emenda}")
        folhas.setdefault(grupo, []).append(desenhar(x, f"{arq}  {dur:.1f}s"))
    if total > 25 * 1024 * 1024:
        falhas.append("passou de 25 MB")
    linhas.append(f"total {total / 1048576:.2f} MB em {len(sons.lista())} arquivos")
    for g, ims in folhas.items():
        col = 3
        w, h = ims[0].size
        folha = Image.new("RGB", (w * col, h * -(-len(ims) // col)))
        for k, im in enumerate(ims):
            folha.paste(im, (k % col * w, k // col * h))
        folha.save(os.path.join(SAIDA, g + ".png"))
    texto = "\n".join(linhas + ["", "FALHAS: " + ("nenhuma" if not falhas else "")] + falhas)
    print(texto)
    with open(os.path.join(sons.AMOSTRAS, "medidas.txt"), "w", encoding="utf-8") as s:
        s.write(texto + "\n")
    return 1 if falhas else 0


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    sys.exit(main())
