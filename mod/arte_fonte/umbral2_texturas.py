# Gera os ícones do HUD de necessidades do Umbral 2.0 (gota, pão, floco, passo), 9x9 cada, numa faixa 36x9.
# Cores neutras (o HUD tinge com a cor do estado). Uso: python arte_fonte/umbral2_texturas.py
from PIL import Image
import os
D = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources', 'assets', 'mod_espiritismo_minecraft', 'textures', 'umbral2')
os.makedirs(D, exist_ok=True)
ICONES = [
 # gota (sede)
 ["....#....",
  "...###...",
  "...###...",
  "..#####..",
  "..##o##..",
  ".###o###.",
  ".#######.",
  "..#####..",
  "...###..."],
 # pão (fome)
 [".........",
  "..#####..",
  ".#o#o#o#.",
  "#########",
  "#########",
  "#########",
  ".#######.",
  ".........",
  "........."],
 # floco (frio)
 ["....#....",
  ".#..#..#.",
  "..#.#.#..",
  "...###...",
  "#########",
  "...###...",
  "..#.#.#..",
  ".#..#..#.",
  "....#...."],
 # passo (cansaço)
 ["......##.",
  ".....###.",
  ".....###.",
  "......#..",
  ".##......",
  "###......",
  "###......",
  ".#.......",
  "........."],
]
img = Image.new('RGBA', (36, 9), (0, 0, 0, 0))
for i, ic in enumerate(ICONES):
    for y, linha in enumerate(ic):
        for x, c in enumerate(linha):
            if c == '#':
                img.putpixel((i * 9 + x, y), (235, 235, 235, 255))
            elif c == 'o':
                img.putpixel((i * 9 + x, y), (160, 160, 160, 255))
img.save(os.path.join(D, 'hud_necessidades.png'))
img.resize((36 * 12, 9 * 12), Image.NEAREST).save(os.path.join(os.path.dirname(__file__), '..', '..', 'tmp', 'umb2_hud_preview.png'))
print('ok')
