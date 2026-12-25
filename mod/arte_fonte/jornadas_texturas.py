"""Ícone do Livro de Missões (16x16): capa azul-noite, estrela dourada e fita vermelha."""
import json
import os
from PIL import Image

A = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "mod_espiritismo_minecraft")
D = [
    "................",
    "...ccccccccc....",
    "..cCCCCCCCCCp...",
    "..cCoCCCCCoCp...",
    "..cCCCCsCCCCp...",
    "..cCCCCsCCCCp...",
    "..cCCsSSSsCCp...",
    "..cCCCSLSCCCp...",
    "..cCCsSSSsCCp...",
    "..cCCCCsCCCCp...",
    "..cCCCCsCCCCp...",
    "..cCoCCCCrrCp...",
    "..cCCCCCCrRCp...",
    "...ccccccrRc....",
    ".........rR.....",
    ".........r......",
]
COR = {"c": (24, 34, 74), "C": (44, 62, 122), "o": (190, 146, 58), "s": (226, 180, 76), "S": (250, 214, 110), "L": (255, 248, 214), "p": (238, 226, 196), "r": (186, 48, 48), "R": (140, 32, 36)}
im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
for y, l in enumerate(D):
    for x, c in enumerate(l):
        if c in COR:
            k = 1 + ((x * 7 + y * 13) % 5 - 2) * .02 - (.06 if y > 9 else 0)
            im.putpixel((x, y), tuple(min(255, int(v * k)) for v in COR[c]) + (255,))
os.makedirs(A + "/textures/item/jornadas", exist_ok=True)
im.save(A + "/textures/item/jornadas/livro_missoes.png")
alvo = A + "/items/livro_missoes.json"
if not os.path.exists(alvo):
    json.dump({"model": {"type": "minecraft:model", "model": "mod_espiritismo_minecraft:item/livro_missoes"}}, open(alvo, "w"), indent=2)
