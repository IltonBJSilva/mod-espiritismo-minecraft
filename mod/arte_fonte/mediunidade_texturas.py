# Gera a textura do "véu" da aparência espiritual (área mediunidade).
# Branco quase uniforme 64x64 (formato de skin): a cor/opacidade vêm do tint na renderização
# (cinza para palidez, branco quente emissivo para a luz serena). Leve granulação para não parecer plástico.
import os
import random
from PIL import Image

AQUI = os.path.dirname(os.path.abspath(__file__))
DESTINO = os.path.join(AQUI, '..', 'src', 'main', 'resources', 'assets', 'mod_espiritismo_minecraft', 'textures', 'mediunidade')
os.makedirs(DESTINO, exist_ok=True)

random.seed(1857)
img = Image.new('RGBA', (64, 64))
for y in range(64):
    for x in range(64):
        v = 236 + random.randint(0, 19)
        img.putpixel((x, y), (v, v, v, 255))
img.save(os.path.join(DESTINO, 'veu.png'))
img.resize((256, 256), Image.NEAREST).save(os.path.join(AQUI, 'preview_mediunidade_veu.png'))
print('ok')
