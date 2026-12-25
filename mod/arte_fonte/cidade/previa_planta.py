# Planta de Nosso Lar vista de cima, com nomes, a partir do que DumpTracado exporta (dump.sh).
import sys, csv
import numpy as np
from PIL import Image, ImageDraw, ImageFont
base = sys.argv[1] if len(sys.argv) > 1 else 'build/previa_tracado'
saida = sys.argv[2] if len(sys.argv) > 2 else 'previa_cidade.png'
fundo = sys.argv[3] if len(sys.argv) > 3 else None   # mapa renderizado bloco a bloco (opcional)
R = 780; n = 2*R+1; S = 2
chao = np.fromfile(base+'/chao.bin', np.uint8).reshape(n, n)
rel = np.fromfile(base+'/relevo.bin', np.uint8).reshape(n, n)
cores = np.array([(126,190,104),(233,226,208),(240,234,220),(205,197,182),(222,208,178),(250,250,250),(70,196,214),(150,205,196),(250,244,226)], np.uint8)
if fundo:
    im = Image.open(fundo).convert('RGB').resize((n*S, n*S), Image.LANCZOS)
else:
    img = cores[chao].astype(np.int32)
    img[rel > 0] = img[rel > 0] + (rel[rel > 0][:, None].astype(int)*np.array([9, 4, -3]))
    im = Image.fromarray(np.clip(img, 0, 255).astype(np.uint8)).resize((n*S, n*S), Image.NEAREST)
d = ImageDraw.Draw(im, 'RGBA')
def P(x, z): return ((x+R)*S, (z+R)*S)
C = {'CASA':(248,248,250),'PREDIO':(214,224,236),'ESTACAO':(255,140,40),'PRACINHA':(120,205,180),'GOVERNADORIA':(255,250,215),'MINISTERIO':(255,226,150),'CAMARAS':(170,215,255),'PAVILHAO':(225,190,240),'GLICINIAS':(170,110,215)}
ed = list(csv.reader(open(base+'/edificios.csv', encoding='utf-8')))
if not fundo:
    for e in ed:
        x0, z0, x1, z1 = map(int, e[2:6]); c = C.get(e[1], (255, 205, 190))
        d.rectangle([P(x0, z0), (P(x1+1, z1+1)[0]-1, P(x1+1, z1+1)[1]-1)], fill=c, outline=(110,110,125))
else:
    for e in ed:
        if e[1] == 'ESTACAO':
            x0, z0, x1, z1 = map(int, e[2:6]); d.ellipse([P(x0+1, z0+1), P(x1, z1)], fill=(255,140,40), outline=(90,40,0))
def fonte(t):
    try: return ImageFont.truetype('C:/Windows/Fonts/segoeuib.ttf', t)
    except OSError: return ImageFont.load_default()
NOMES = {'governadoria':'Governadoria','esclarecimento':'Ministério do\nEsclarecimento','uniao_divina':'Ministério da\nUnião Divina','elevacao':'Ministério da\nElevação','auxilio':'Ministério do\nAuxílio','regeneracao':'Ministério da\nRegeneração','comunicacao':'Ministério da\nComunicação','hospital':'Hospital','jardins_de_cura':'Jardins de Cura','biblioteca':'Biblioteca','escola':'Escola','auditorio':'Auditório','campo_da_musica':'Campo da Música','mirante':'Mirante','mirante_terra':'Mirante da Terra','reservatorio':'Reservatório','cascata':'Cascata','tunel_glicinias':'Glicínias','torre_comunicacao':'Torre','oficinas':'Oficinas','pavilhao_aguas':'Pavilhão das Águas','pavilhao_musica':'Pavilhão','pavilhao_cura':'Pavilhão','pavilhao_glicinias':'Pavilhão','pavilhao_saber':'Pavilhão'}
def texto(x, z, t, tam, cor=(30,30,60)):
    d.multiline_text(P(x, z), t, font=fonte(tam), fill=cor, anchor='mm', align='center', stroke_width=4, stroke_fill=(255,255,255,235))
for e in ed:
    if e[0] in NOMES:
        x0, z0, x1, z1 = map(int, e[2:6]); g = e[1] in ('GOVERNADORIA','MINISTERIO','CAMARAS')
        texto((x0+x1)/2, (z0+z1)/2 if g else z1+9, NOMES[e[0]], 40 if e[1]=='GOVERNADORIA' else 30 if g else 23)
for x, z, t in [(0,-722,'Portão Norte'),(0,722,'Portão Sul'),(722-35,-18,'Portão Leste'),(-722+35,-18,'Portão Oeste'),(75,492,'Lago do Bosque das Águas'),(-20,250,'Rio Azul'),(290,232,'Parque do Saber'),(-300,262,'Parque da Música'),(-330,-215,'Parque Hospitalar'),(0,-345,'Parque das Glicínias'),(300,-205,'Parque dos Ofícios')]:
    texto(x, z, t, 28, (20,80,60))
d.rectangle([P(-775,690), P(-400,775)], fill=(255,255,255,225))
d.multiline_text(P(-765,700), 'Nosso Lar, traçado v4 (norte em cima)\nraio da muralha: 700 blocos · laranja: estações do aeróbus', font=fonte(26), fill=(30,30,60))
im.save(saida)
if len(sys.argv) > 4:
    im.resize((1100, 1100), Image.LANCZOS).save(sys.argv[4])
