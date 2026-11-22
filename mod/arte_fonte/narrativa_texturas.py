"""Texturas pixel-art (16x16, estilo vanilla) da área "narrativa": 9 itens e as faces de 2 blocos.

Uso (na pasta da cópia):  python arte_fonte/narrativa_texturas.py [pasta_do_preview]
Saída: textures/item/narrativa/*.png e textures/block/narrativa/*.png
Preview ampliado (fora do src): <pasta>/preview_narrativa.png (padrão: E:/claude-mod-trabalho/tmp).
Cada desenho é uma grade de 16 linhas x 16 caracteres; '.' é transparente e as letras vêm da paleta do item.
"""
import os
import sys
from PIL import Image

AQUI = os.path.dirname(os.path.abspath(__file__))
TEX = os.path.join(AQUI, "..", "src", "main", "resources", "assets", "mod_espiritismo_minecraft", "textures")
ITEM = os.path.join(TEX, "item", "narrativa")
BLOCO = os.path.join(TEX, "block", "narrativa")


def hexc(h):
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255)


def desenhar(linhas, paleta):
    assert len(linhas) == 16, len(linhas)
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, linha in enumerate(linhas):
        assert len(linha) == 16, (y, linha, len(linha))
        for x, c in enumerate(linha):
            if c != ".":
                img.putpixel((x, y), hexc(paleta[c]))
    return img


ITENS = {
    # Diário de jornada: caderno azul com fecho e fita marcadora
    "diario_jornada": ([
        "................",
        "..oooooooooo....",
        ".oAAAAAAAAAAo...",
        ".oAaaaaaaaaAop..",
        ".oAaDDDDDDaAop..",
        ".oAaDddddDaAop..",
        ".oAaDDDDDDaAop..",
        ".oAaaaaaaaaAfo..",
        ".oAaaaaaaaaAffo.",
        ".oAaaLLLLaaAfo..",
        ".oAaaaaaaaaAop..",
        ".oAaaLLLaaaAop..",
        ".oAaaaaaaaaAop..",
        ".oAAAAAAArAAo...",
        "..ooooooorro....",
        ".........rr.....",
    ], {"o": "1E2A44", "A": "2F4A7A", "a": "3F63A0", "D": "E8D9A0", "d": "C9B56E", "L": "9FB6DE", "p": "E9E2CC", "f": "C9A23E", "r": "B03A3A"}),
    # Mapa dos caminhos: pergaminho enrolado nas pontas, cidade circular com avenidas e um ponto vermelho
    "mapa_caminhos": ([
        "................",
        ".oooooooooooooo.",
        "oRrPPPPPPPPPPrRo",
        "oRrPPPPggPPPPrRo",
        ".orPPPgPPgPPPro.",
        ".orPPgPllPgPPro.",
        ".orPgPlPPlPgPro.",
        ".orPgllCCllgPro.",
        ".orPgPlPPlPgPro.",
        ".orPPgPllPgPPro.",
        ".orPPPgPPgPxPro.",
        ".orPPPPggPPPPro.",
        "oRrPPPPPPPPPPrRo",
        "oRrPPPPPPPPPPrRo",
        ".oooooooooooooo.",
        "................",
    ], {"o": "4A3320", "R": "B48A4E", "r": "8E6A38", "P": "E8D9A8", "g": "6E9A5A", "l": "9A8A68", "C": "F2D060", "x": "C03030"}),
    # Fichário de perguntas: caixa de madeira com fichas e divisórias coloridas
    "fichario_perguntas": ([
        "................",
        "................",
        "....vv...bb.....",
        "...ovvoooobbo...",
        "..oFFFFFFFFFFo..",
        "..oFqFFFFFqFFo..",
        "..oFFFFFFFFFFo..",
        ".oooooooooooooo.",
        ".oMMMMMMMMMMMMo.",
        ".oMmmmmmmmmmmMo.",
        ".oMmmeeeeeemmMo.",
        ".oMmmeEEEEemmMo.",
        ".oMmmeeeeeemmMo.",
        ".oMmmmmmmmmmmMo.",
        ".oMMMMMMMMMMMMo.",
        ".oooooooooooooo.",
    ], {"o": "3A2616", "F": "F2EAD0", "q": "8A7A5A", "v": "5E9A6A", "b": "5A7EB8", "M": "8A5E34", "m": "A8763E", "e": "D8C48E", "E": "6A5A3A"}),
    # Marcador de página: fita de papel com franja, uma pomba simples desenhada
    "marcador_pagina": ([
        "................",
        ".....oooooo.....",
        ".....oPPPPo.....",
        ".....oPggPo.....",
        ".....oPPPPo.....",
        ".....oPwwPo.....",
        ".....oPwwwo.....",
        ".....oPPwPo.....",
        ".....oPPPPo.....",
        ".....oPggPo.....",
        ".....oPPPPo.....",
        ".....oPPPPo.....",
        ".....oooooo.....",
        ".....f.ff.f.....",
        ".....f.ff.f.....",
        "......f..f......",
    ], {"o": "6A5230", "P": "EFE2B8", "g": "C9A23E", "w": "5A7EB8", "f": "B03A3A"}),
    # Cartão de acolhimento: cartão claro com um coração verde-água e linhas de texto
    "cartao_acolhimento": ([
        "................",
        "................",
        "................",
        ".oooooooooooooo.",
        ".oWWWWWWWWWWWWo.",
        ".oWhhWhhWWWWWWo.",
        ".oWhhhhhWtttWWo.",
        ".oWhhhhhWWWWWWo.",
        ".oWWhhhWWttttWo.",
        ".oWWWhWWWWWWWWo.",
        ".oWWWWWWWtttWWo.",
        ".oWbbbbbbbbbbWo.",
        ".oWWWWWWWWWWWWo.",
        ".oooooooooooooo.",
        "................",
        "................",
    ], {"o": "7A8A86", "W": "F6F4EA", "h": "4FB09A", "t": "8A9A96", "b": "9FD0B0"}),
    # Manta de repouso: manta dobrada, listras claras
    "manta_repouso": ([
        "................",
        "................",
        "................",
        "..oooooooooooo..",
        ".oBBBBBBBBBBBBo.",
        ".oBllllllllllBo.",
        ".oBBBBBBBBBBBBo.",
        ".oCCCCCCCCCCCCo.",
        ".oBBBBBBBBBBBBo.",
        ".oBllllllllllBo.",
        ".odddddddddddddo",
        ".oBBBBBBBBBBBBBo",
        ".oBllllllllllBBo",
        ".oBBBBBBBBBBBBo.",
        "..oooooooooooo..",
        "................",
    ], {"o": "4E5A78", "B": "8FA6D6", "l": "DCE6F8", "C": "F2EBD0", "d": "5E6E96"}),
    # Livro de mensagens de consolo: capa verde-água com um sol nascente
    "livro_consolo": ([
        "................",
        "..oooooooooo....",
        ".oGGGGGGGGGGo...",
        ".oGggggggggGop..",
        ".oGggggggggGop..",
        ".oGggyggyggGop..",
        ".oGgggyyyggGop..",
        ".oGgyyYYYyyGop..",
        ".oGggYYYYYgGop..",
        ".oGhhhhhhhhGop..",
        ".oGggggggggGop..",
        ".oGggLLLLggGop..",
        ".oGggggggggGop..",
        ".oGGGGGGGGGGo...",
        "..oooooooooo....",
        "................",
    ], {"o": "1E4A44", "G": "2E7A6E", "g": "3F9A8A", "y": "F2D060", "Y": "FFE890", "h": "1E4A44", "L": "BFE8DC", "p": "E9E2CC"}),
    # Violão: na diagonal, corpo de madeira clara, boca escura, braço e cravelhas
    "violao": ([
        "............oo..",
        "...........oHHo.",
        "..........oNHHo.",
        ".........oNso...",
        "........oNso....",
        ".......oNso.....",
        "....oooNso......",
        "...oWWWsWo......",
        "..oWWWsWWWo.....",
        "..oWWbbWWWo.....",
        ".oWWWbbWWWo.....",
        ".oWWWWWWWo......",
        ".oWWWeWWWo......",
        ".oWWWWWWo.......",
        "..oWWWWo........",
        "...oooo.........",
    ], {"o": "3A2412", "H": "5A3A1E", "N": "6E4826", "s": "E8E0C8", "W": "D9A25A", "b": "3A2412", "e": "8A5E2E"}),
    # Sinalizador de socorro: lanterna de mão com alça e luz clara
    "sinalizador_socorro": ([
        "................",
        "......oooo......",
        ".....o....o.....",
        ".....o....o.....",
        "....oooooooo....",
        "....oMMMMMMo....",
        "...oooooooooo...",
        "...oGyyYYyyGo...",
        "...oGyYWWYyGo...",
        "...oGyYWWYyGo...",
        "...oGyYWWYyGo...",
        "...oGyyYYyyGo...",
        "...oooooooooo...",
        "....oMMMMMMo....",
        "....oooooooo....",
        "................",
    ], {"o": "2E3238", "M": "6A7078", "G": "8FA0A8", "y": "F2D060", "Y": "FFEE9A", "W": "FFFFFF"}),
}

MADEIRA = {"o": "5A3E22", "M": "8A6238", "m": "A27644", "n": "74522E"}

BLOCOS = {
    # Quadro de avisos: cortiça com papéis presos (frente) e madeira (moldura/pés)
    "quadro_frente": ([
        "MMMMMMMMMMMMMMMM",
        "MccccccccccccccM",
        "McWWWWccYYYYcccM",
        "McWttWccYttYcccM",
        "McWWWWccYYYYcrcM",
        "McWttWccYttYcccM",
        "McWWWWccccccccCM",
        "MccccccBBBBBcccM",
        "MccrcccBtttBcccM",
        "McGGGGcBBBBBcccM",
        "McGttGcBtttBcrcM",
        "McGGGGcBBBBBcccM",
        "McGttGccccccccCM",
        "McGGGGccCccccccM",
        "MccccccccccccccM",
        "MMMMMMMMMMMMMMMM",
    ], {"M": "8A6238", "c": "C29A62", "C": "A8824E", "W": "F6F2E2", "Y": "F2E08A", "B": "BFD8F0", "G": "CFE8C8", "t": "6A6A6A", "r": "C03030"}),
    "quadro_madeira": ([
        "MmMMnMMMmMMnMMMM",
        "MmMMnMMMmMMnMMMM",
        "MmMMnMMMmMMnMMmM",
        "MmMMnMMMmMMnMMmM",
        "MMMMnMMMmMMnMMmM",
        "MMmMnMMMmMMMMMmM",
        "MMmMnMMMmMMMMMmM",
        "MMmMMMMMmMMnMMmM",
        "MMmMMMMMMMMnMMMM",
        "MMmMnMMMMMMnMMMM",
        "MMMMnMMMmMMnMMMM",
        "MmMMnMMMmMMnMMMM",
        "MmMMnMMMmMMMMMmM",
        "MmMMMMMMmMMMMMmM",
        "MmMMMMMMmMMnMMmM",
        "MmMMnMMMmMMnMMmM",
    ], MADEIRA),
    # Caixa de doações: caixote de tábuas; frente com um coração; tampa com fenda
    "caixa_frente": ([
        "oooooooooooooooo",
        "oMMMMMMMMMMMMMMo",
        "ommmmmmmmmmmmmmo",
        "oMMMMMMMMMMMMMMo",
        "oMMMhhMMMhhMMMMo",
        "ommhhhhmhhhhmmmo",
        "oMMhhhhhhhhhMMMo",
        "oMMhhhhhhhhhMMMo",
        "ommmhhhhhhhmmmmo",
        "oMMMMhhhhhMMMMMo",
        "oMMMMMhhhMMMMMMo",
        "ommmmmmhmmmmmmmo",
        "oMMMMMMMMMMMMMMo",
        "oMMMMMMMMMMMMMMo",
        "ommmmmmmmmmmmmmo",
        "oooooooooooooooo",
    ], dict(MADEIRA, h="F6F2E2")),
    "caixa_lado": ([
        "oooooooooooooooo",
        "oMMMMMMMMMMMMMMo",
        "ommmmmmmmmmmmmmo",
        "oMMMMMMMMMMMMMMo",
        "oMMnMMMMMMMMnMMo",
        "ommmmmmmmmmmmmmo",
        "oMMMMMMMMMMMMMMo",
        "oooooooooooooooo",
        "oMMMMMMMMMMMMMMo",
        "ommmmmmmmmmmmmmo",
        "oMMMMMMMMMMMMMMo",
        "oMMnMMMMMMMMnMMo",
        "ommmmmmmmmmmmmmo",
        "oMMMMMMMMMMMMMMo",
        "oMMMMMMMMMMMMMMo",
        "oooooooooooooooo",
    ], MADEIRA),
    "caixa_topo": ([
        "oooooooooooooooo",
        "oMMMMMMMMMMMMMMo",
        "oMmmmmmmmmmmmmMo",
        "oMmMMMMMMMMMMmMo",
        "oMmMMMMMMMMMMmMo",
        "oMmMMMMMMMMMMmMo",
        "oMmMoooooooMMmMo",
        "oMmMokkkkkoMMmMo",
        "oMmMoooooooMMmMo",
        "oMmMMMMMMMMMMmMo",
        "oMmMMMMMMMMMMmMo",
        "oMmMMMMMMMMMMmMo",
        "oMmMMMMMMMMMMmMo",
        "oMmmmmmmmmmmmmMo",
        "oMMMMMMMMMMMMMMo",
        "oooooooooooooooo",
    ], dict(MADEIRA, k="1A120A")),
}


def gerar():
    os.makedirs(ITEM, exist_ok=True)
    os.makedirs(BLOCO, exist_ok=True)
    feitos = []
    for nome, (linhas, paleta) in ITENS.items():
        img = desenhar(linhas, paleta)
        img.save(os.path.join(ITEM, nome + ".png"))
        feitos.append((nome, img))
    for nome, (linhas, paleta) in BLOCOS.items():
        img = desenhar(linhas, paleta)
        img.save(os.path.join(BLOCO, nome + ".png"))
        feitos.append((nome, img))
    return feitos


def previa(feitos, pasta):
    esc, por_linha = 10, 7
    linhas = (len(feitos) + por_linha - 1) // por_linha
    folha = Image.new("RGBA", (por_linha * 18 * esc, linhas * 18 * esc), (140, 140, 150, 255))
    for i, (_, img) in enumerate(feitos):
        x, y = (i % por_linha) * 18 * esc + esc, (i // por_linha) * 18 * esc + esc
        # fundo de slot de inventário para ver a silhueta
        slot = Image.new("RGBA", (16 * esc, 16 * esc), (198, 198, 198, 255) if (i // por_linha) % 2 == 0 else (60, 60, 70, 255))
        folha.paste(slot, (x, y))
        folha.alpha_composite(img.resize((16 * esc, 16 * esc), Image.NEAREST), (x, y))
    os.makedirs(pasta, exist_ok=True)
    caminho = os.path.join(pasta, "preview_narrativa.png")
    folha.save(caminho)
    return caminho


if __name__ == "__main__":
    pasta = sys.argv[1] if len(sys.argv) > 1 else "E:/claude-mod-trabalho/tmp"
    f = gerar()
    print(len(f), "texturas; preview em", previa(f, pasta))
