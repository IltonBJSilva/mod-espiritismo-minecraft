# Folhas lilases e alaranjadas (16x16, recortadas) e os arquivos de modelo/bloco. Uso: python arte_fonte/cidade/folhas.py
import json, os, random
from PIL import Image
A = 'src/main/resources/assets/mod_espiritismo_minecraft/'
def g(p, o):
    os.makedirs(os.path.dirname(A+p), exist_ok=True); open(A+p, 'w', encoding='utf-8', newline='\n').write(json.dumps(o, indent=2)+'\n')
PAL = {'folhas_lilases': [(126,84,170), (160,112,204), (190,142,228), (214,174,242), (238,214,252)],
       'folhas_alaranjadas': [(168,74,24), (208,104,30), (236,140,42), (248,176,72), (255,214,122)]}
for nome, pal in PAL.items():
    r = random.Random(nome); im = Image.new('RGBA', (16, 16), pal[1]+(255,)); px = im.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = pal[r.choice([0, 0, 1, 1, 1, 2])]+(255,)
    for _ in range(26):   # cachinhos: claro em cima, sombra embaixo (contínuos nas bordas)
        x, y, c = r.randrange(16), r.randrange(16), r.choice([2, 3, 3, 4])
        for dx, dy, k in [(0, 0, c), (1, 0, c-1), (0, 1, c-1), (1, 1, max(0, c-2))]:
            px[(x+dx) % 16, (y+dy) % 16] = pal[k]+(255,)
    for _ in range(9):    # furos
        x, y = r.randrange(16), r.randrange(16)
        for dx, dy in [(0, 0), (1, 0), (0, 1)][:r.choice([1, 2, 3])]:
            px[(x+dx) % 16, (y+dy) % 16] = (0, 0, 0, 0)
    os.makedirs(A+'textures/block', exist_ok=True); im.save(A+f'textures/block/{nome}.png')
    m = 'mod_espiritismo_minecraft:block/'+nome
    g(f'blockstates/{nome}.json', {'variants': {'': {'model': m}}})
    g(f'models/block/{nome}.json', {'parent': 'minecraft:block/leaves', 'textures': {'all': m}})
    g(f'items/{nome}.json', {'model': {'type': 'minecraft:model', 'model': m}})
p = 'src/main/resources/data/minecraft/tags/'
for t in ('block', 'item'):
    os.makedirs(p+t, exist_ok=True)
    open(p+t+'/leaves.json', 'w', newline='\n').write(json.dumps({'values': ['mod_espiritismo_minecraft:'+n for n in PAL]}, indent=2)+'\n')
