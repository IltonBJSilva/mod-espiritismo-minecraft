"""Ícones 2D (16x16) dos itens novos: pão caseiro, kit de higiene e flor da gratidão. Uso: importado por moveis_3d.py."""
import os

from PIL import Image

ICONES = {
    "pao_caseiro": ([
        "................", "................", "................", ".....oooooo.....", "...ooBbbbbBoo...", "..oBbMbbMbbMBo..", ".oBbMMbMMbMMbBo.", ".oBbMbbMbbMbbbo.",
        "oBbbbbbbbbbbbbBo", "oBbbbbbbbbbbbdBo", "oddbbbbbbbbbdddo", ".oddddddddddddo.", "rwrwoooooooowrwr", "wrwrwrwrwrwrwrwr", ".wrwrwrwrwrwrwr.", "................",
    ], {"o": "5E3414", "B": "C98840", "b": "DE9E50", "M": "F6DC9E", "d": "A8682C", "r": "BE3E3A", "w": "F4EEE2"}),
    "kit_higiene": ([
        "................", "...........aa...", ".....RRR...awo..", "....WWWWW..awo..", "....WWWWW..a....", ".SSSRRRRR..a.f..", ".SGGWWWWW..a.CC.", ".SGGWWWWW..a.CC.",
        "oooooooooooooooo", "oLLLLLLLLLLLLLLo", "oAAAAAAccAAAAAAo", "oAAAAAAccAAAAAAo", "oAAAAccccccAAAAo", "oAAAAAAccAAAAAAo", "oaAAAAAccAAAAAao", ".oooooooooooooo.",
    ], {"o": "1E3A5C", "A": "4A76A8", "a": "3A62A0", "L": "F0E8D6", "c": "F6F4EA", "R": "B8463A", "W": "F0E8D6", "S": "FAF0D6", "G": "4FB09A", "w": "FFFFFF", "f": "B8383A", "C": "E8E2D2"}),
    "flor_gratidao": ([
        "......oooo......", ".....oPPPPo.....", "..ooooPPPPoooo..", ".oPPpoPYYPopPPo.", ".oPPPPYyyYPPPPo.", ".oPPPPYyyYPPPPo.", ".oPPpoPYYPopPPo.", "..ooooPPPPoooo..",
        ".....oPPPPo.....", "......oggo......", "..GG...gg..GG...", "..GgG..gg.GgG...", "...GgGrrrrgG....", "....rrrRRrrr....", ".....r.gg.r.....", "....rr.gg.rr....",
    ], {"o": "A8701E", "P": "FAC454", "p": "FFE292", "Y": "D6A436", "y": "FFF2B8", "g": "54923C", "G": "3E7030", "r": "B8383A", "R": "E06A62"}),
}


def gerar(pasta):
    for nome, (linhas, paleta) in ICONES.items():
        assert len(linhas) == 16 and all(len(q) == 16 for q in linhas), (nome, [len(q) for q in linhas])
        im = Image.new("RGBA", (16, 16))
        for y, linha in enumerate(linhas):
            for x, ch in enumerate(linha):
                if ch != ".":
                    im.putpixel((x, y), tuple(int(paleta[ch][i:i + 2], 16) for i in (0, 2, 4)) + (255,))
        im.save(os.path.join(pasta, nome + ".png"))
