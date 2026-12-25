"""Terra quadrada do céu de Nosso Lar (arte própria do mod; ideia do cubo: pedido do usuário; a Terra vista da colônia: filme).
Gera o atlas 256x256 (faces de 64) lido por CeuNossoLar.java e uma prévia de como o céu fica.
Uso: python arte_fonte/cidade/terra.py            (a partir da raiz da cópia; precisa de Pillow e numpy)
Atlas (colunas de 64):  linha 0: +X -X +Y -Y   linha 1: +Z -Z branco halo   linhas 2 e 3: nuvens na mesma ordem das faces"""
import math, sys
import numpy as np
from PIL import Image, ImageDraw
N = 64
rng = np.random.default_rng(1857)
# Contornos simplificados (longitude, latitude), traçados à mão para este mod.
TERRAS = {
 'america_sul': [(-80,8),(-72,12),(-60,9),(-50,1),(-35,-6),(-39,-17),(-48,-27),(-58,-38),(-66,-46),(-69,-55),(-75,-50),(-71,-30),(-70,-18),(-81,-5)],
 'america_norte': [(-168,66),(-155,71),(-125,71),(-95,72),(-80,68),(-94,58),(-82,53),(-78,62),(-64,59),(-55,51),(-66,44),(-75,37),(-81,30),(-80,25),(-84,30),(-97,27),(-95,18),(-88,21),(-83,10),(-79,8),(-92,14),(-105,20),(-113,30),(-124,40),(-125,49),(-140,59),(-160,57)],
 'groenlandia': [(-55,60),(-42,60),(-22,70),(-18,80),(-40,83),(-65,80),(-55,70)],
 'africa': [(-17,15),(-16,24),(-6,35),(10,37),(20,32),(33,31),(43,12),(51,12),(40,-4),(40,-15),(33,-27),(20,-35),(12,-17),(9,4),(-8,5)],
 'madagascar': [(44,-24),(47,-25),(50,-15),(45,-16)],
 'eurasia': [(-9,37),(-9,43),(-1,44),(-4,48),(8,54),(9,58),(6,60),(14,68),(28,71),(45,67),(70,73),(105,77),(140,73),(178,69),(178,65),(163,60),(156,52),(155,59),(137,54),(140,46),(129,40),(122,40),(121,30),(110,20),(108,11),(103,2),(99,8),(97,17),(90,22),(80,14),(77,8),(72,20),(66,25),(57,26),(59,22),(44,12),(35,29),(36,36),(27,37),(23,37),(19,41),(13,45),(17,39),(9,44),(0,40)],
 'gra_bretanha': [(-5,50),(1,52),(-3,58),(-6,56)],
 'japao': [(130,32),(140,35),(143,44),(139,40)],
 'indonesia': [(95,5),(105,-6),(118,-9),(117,6),(108,1)],
 'nova_guine': [(131,-1),(150,-9),(142,-9)],
 'australia': [(114,-22),(130,-12),(137,-12),(142,-11),(153,-26),(150,-37),(140,-38),(130,-32),(115,-34)],
 'nova_zelandia': [(167,-46),(174,-40),(178,-38),(173,-43)],
 'antartida': [(-180,-90),(-180,-74),(-120,-73),(-60,-64),(0,-70),(60,-67),(120,-66),(180,-74),(180,-90)],
}
W, H = 1440, 720
im = Image.new('L', (W, H), 0); d = ImageDraw.Draw(im)
for pts in TERRAS.values():
    d.polygon([((lo+180)*4, (90-la)*4) for lo, la in pts], fill=255)
d.ellipse([(28+180)*4, (90-47)*4, (41+180)*4, (90-41)*4], fill=0)   # mar Negro
d.rectangle([(48+180)*4, (90-46)*4, (53+180)*4, (90-37)*4], fill=0) # mar Cáspio
MAPA = np.array(im) > 0
def ruido(p, f, sem):
    """ruído de valor em 3D (blocado), contínuo entre as faces do cubo"""
    q = p*f; i = np.floor(q).astype(int); t = q-i; t = t*t*(3-2*t); r = 0
    for a in (0,1):
        for b in (0,1):
            for c in (0,1):
                h = ((i[...,0]+a)*374761393 ^ (i[...,1]+b)*668265263 ^ (i[...,2]+c)*2147483647 ^ sem*1274126177) & 0xffffffff
                h = ((h ^ (h >> 13))*1274126177) & 0xffffffff
                w = np.where(a, t[...,0], 1-t[...,0])*np.where(b, t[...,1], 1-t[...,1])*np.where(c, t[...,2], 1-t[...,2])
                r = r + w*((h ^ (h >> 16)) & 0xffff)/65535
    return r
# Base de cada face: (normal, direção de u, direção de v), v para baixo na textura. A MESMA tabela está em CeuNossoLar.
FACES = [((1,0,0),(0,0,-1),(0,-1,0)), ((-1,0,0),(0,0,1),(0,-1,0)), ((0,1,0),(1,0,0),(0,0,1)), ((0,-1,0),(1,0,0),(0,0,-1)), ((0,0,1),(1,0,0),(0,-1,0)), ((0,0,-1),(-1,0,0),(0,-1,0))]
def face(k):
    n, u, v = (np.array(a, float) for a in FACES[k])
    s = (np.arange(N)+0.5)/N*2-1
    p = n + s[None,:,None]*u + s[:,None,None]*v
    return p/np.linalg.norm(p, axis=-1, keepdims=True)
def cor(k):
    p = face(k); la = np.degrees(np.arcsin(p[...,1])); lo = np.degrees(np.arctan2(p[...,0], p[...,2]))  # +Z = meridiano 0
    lo = (lo - 52 + 180) % 360 - 180     # +Z mostra o Brasil (52° O)
    terra = MAPA[np.clip(((90-la)*4).astype(int), 0, H-1), np.clip(((lo+180)*4).astype(int), 0, W-1)]
    a, b = ruido(p, 5, 1), ruido(p, 14, 2)
    m = (a*0.6+b*0.4)
    out = np.zeros((N, N, 3))
    # mar: profundo -> raso perto da costa
    viz = np.zeros_like(m)
    for dy in range(-2, 3):
        for dx in range(-2, 3):
            viz += np.pad(terra, 2, mode='edge')[2+dy:2+dy+N, 2+dx:2+dx+N]
    raso = np.clip(viz/9, 0, 1)
    mar = np.array([24,72,158])*(0.86+0.3*np.round(m*5)/5)[...,None]
    out[:] = mar*(1-raso[...,None]*0.75)+np.array([64,176,206])*raso[...,None]*0.75
    al = np.abs(la)
    verde, mata, campo, areia, taiga, neve = map(np.array, ([88,160,66],[42,118,48],[138,172,78],[222,198,130],[70,112,78],[240,246,250]))
    c = np.where((m > 0.5)[...,None], verde, mata)
    c = np.where(((al > 8) & (m > 0.6))[...,None], campo, c)
    des = ((la > 14) & (la < 33) & (lo > -18) & (lo < 75) | (la < -18) & (la > -32) & (lo > 114) & (lo < 146) | (la > 36) & (la < 47) & (lo > 60) & (lo < 112) | (la < -17) & (la > -28) & (lo > 12) & (lo < 24)
           | (la > 24) & (la < 38) & (lo > -118) & (lo < -103)) & (m > 0.3)
    c = np.where(des[...,None], areia, c)
    c = np.where((al > 52)[...,None], np.where((m > 0.55)[...,None], campo*0.8, taiga), c)
    serra = (np.abs(lo+71-(la+20)*0.02) < 2.2) & (la < 8) & (la > -50) | (la > 27) & (la < 36) & (lo > 74) & (lo < 100)
    c = np.where(serra[...,None], np.array([150,136,120]), c)
    c = np.where(((al+ (m-0.5)*14 > 66) | (la < -61) | (la > 60) & (lo > -60) & (lo < -18))[...,None], neve, c)
    out = np.where(terra[...,None], c*(0.93+0.14*np.round(b*4)/4)[...,None], out)
    gelo = (la > 79+(m-.5)*10)
    out = np.where(gelo[...,None], [226,238,248], out)
    out = out*(0.97+0.06*rng.random((N,N,1)))
    return np.dstack([np.clip(out,0,255), np.full((N,N),255.0)])
def nuvem(k):
    p = face(k); q = p.copy(); q[...,1] *= 2.6                     # faixas alongadas
    m = ruido(q, 3.2, 7)*0.62+ruido(q, 9, 9)*0.38
    a = np.where(m > 0.64, 225, np.where(m > 0.585, 130, 0))
    return np.dstack([np.full((N,N,3), 255.0), a])
A = np.zeros((256,256,4))
pos = [(0,0),(1,0),(2,0),(3,0),(0,1),(1,1)]
for k, (cx, cy) in enumerate(pos):
    A[cy*64:cy*64+64, cx*64:cx*64+64] = cor(k); A[cy*64+128:cy*64+192, cx*64:cx*64+64] = nuvem(k)
A[64:128,128:192] = 255
s = np.abs((np.arange(64)+0.5)/32-1); g = np.maximum(s[None,:], s[:,None])  # halo quadrado
A[64:128,192:256,:3] = 255; A[64:128,192:256,3] = np.round(np.clip((1-g)/(1-0.62), 0, 1)**2*8)/8*255
destino = 'src/main/resources/assets/mod_espiritismo_minecraft/textures/environment/terra_quadrada.png'
import os; os.makedirs(os.path.dirname(destino), exist_ok=True); os.makedirs('build/previa', exist_ok=True)
img = Image.fromarray(A.astype('uint8'), 'RGBA'); img.save(destino)

# ------------------------------------------------------------------ Prévia: a mesma conta do CeuNossoLar
T = img.load(); TEX = A/255
def rot(eixo, g):
    c, s = math.cos(g), math.sin(g)
    return np.array({'x':[[1,0,0],[0,c,-s],[0,s,c]],'y':[[c,0,s],[0,1,0],[-s,0,c]],'z':[[c,-s,0],[s,c,0],[0,0,1]]}[eixo])
MEIO, DIST, ELEV = 29.0, 100.0, 15.0
def ceu(w, h, fov, yaw, pitch, giro, olho=42, vazio=0.0):
    """yaw 0 = sul (+z), como no jogo; devolve imagem w x h"""
    f = 1/math.tan(math.radians(fov/2)); x = (np.arange(w)+.5-w/2)/(h/2)/f; y = -(np.arange(h)+.5-h/2)/(h/2)/f
    D = np.dstack([-np.broadcast_to(x, (h,w)), np.broadcast_to(y[:,None], (h,w)), np.ones((h,w))])
    D /= np.linalg.norm(D, axis=-1, keepdims=True); D = D@(rot('y', -math.radians(yaw))@rot('x', math.radians(pitch))).T
    el = np.degrees(np.arcsin(D[...,1]))
    fog, sky = np.array([220,236,255])/255, np.array([92,150,228])/255
    C = fog+(sky-fog)*np.clip(el/28, 0, 1)[...,None]**.8
    e = np.random.default_rng(3)
    est = np.zeros((h,w)); n = int(w*h/900)
    est[e.integers(0,h,n), e.integers(0,w,n)] = e.random(n)*.55; C = C+est[...,None]*np.clip(el/10,0,1)[...,None]
    centro = np.array([0, math.sin(math.radians(ELEV)), math.cos(math.radians(ELEV))])*DIST
    # halo
    lado, cima = np.array([-1,0,0]), np.cross(centro/DIST, [-1,0,0]); cima = cima if cima[1] > 0 else -cima
    t = D@(centro/DIST); ok = t > .05
    P = D/np.maximum(t, .05)[...,None]*DIST; R = MEIO*2.45
    a, b = (P@lado)/R, (P@cima)/R
    dentro = ok & (np.abs(a) < 1) & (np.abs(b) < 1)
    ha = np.zeros((h,w)); ha[dentro] = TEX[64+((b[dentro]+1)*31.99).astype(int), 192+((a[dentro]+1)*31.99).astype(int), 3]
    C = C*(1-ha[...,None]*.45)+np.array([.62,.84,1])*ha[...,None]*.45
    for camada, tam, g in ((0, MEIO, giro), (128, MEIO*1.025, giro)):
        M = rot('x', math.radians(-42))@rot('z', math.radians(14))@rot('y', g)
        o = -(M.T@centro); dd = D@M
        with np.errstate(divide='ignore', invalid='ignore'):
            t1, t2 = (-tam-o)/dd, (tam-o)/dd
        tn = np.minimum(t1, t2); tf = np.maximum(t1, t2); k = tn.argmax(-1); tmin = tn.max(-1); hit = (tmin < tf.min(-1)) & (tmin > 0)
        Q = (o+dd*tmin[...,None])/tam
        for i, (nn, u, v) in enumerate(FACES):
            ax = int(np.argmax(np.abs(nn))); m = hit & (k == ax) & (np.sign(Q[...,ax]) == nn[ax])
            if not m.any(): continue
            q = Q[m]; uu = np.clip(((q@np.array(u))+1)*32, 0, 63.9).astype(int); vv = np.clip(((q@np.array(v))+1)*32, 0, 63.9).astype(int)
            cx, cy = pos[i]; tx = TEX[camada+cy*64+vv, cx*64+uu]
            luz = 0.76+.42*max(0, float((M@np.array(nn, float))@(np.array([-.5,.62,-.6])/np.linalg.norm([-.5,.62,-.6]))))
            C[m] = C[m]*(1-tx[:,3:])+np.minimum(tx[:,:3]*luz, 1)*tx[:,3:]
    # névoa na base
    nv = np.where(el > 9, 0, np.where(el > 0, (9-el)/9*.75, .75+np.clip(-el/6, 0, 1)*.25))
    return np.clip(C*(1-nv[...,None])+fog*nv[...,None], 0, 1), el, D
if __name__ == '__main__':
    qs = []
    for giro in (0.35, 2.4):
        C, el, D = ceu(960, 540, 70, 0, -2, giro)
        # primeiro plano esquemático: terreno da cidade até a distância de visão e guarda-corpo do mirante
        solo = el < -7.5; C[solo] = C[solo]*.0+np.array([.50,.72,.42])*(.75+.25*np.clip(-el[solo]/40,0,1))[:,None]
        lago = (el < -9) & (el > -15) & (D[...,0] > -.35) & (D[...,0] < .5); C[lago] = [.30,.78,.82]
        C[500:508] = [.86,.93,.93]; C[508:] = C[508:]*.55+np.array([.8,.92,.95])*.45
        qs.append(C)
    esq = np.vstack(qs)
    Image.fromarray((esq*255).astype('uint8')).save('build/previa/ceu.png')
    img.resize((1024,1024), 0).save('build/previa/terra_atlas.png')
