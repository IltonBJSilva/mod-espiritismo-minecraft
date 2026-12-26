import json,os,random,glob
from PIL import Image
R='src/main/resources/'; M='mod_espiritismo_minecraft'; A=R+'assets/'+M+'/'; D=R+'data/'+M+'/'
def w(p,o):
    os.makedirs(os.path.dirname(p),exist_ok=True); open(p,'w',encoding='utf8').write(json.dumps(o,indent=2,ensure_ascii=False)+'\n')
rnd=random.Random(7)
def base():
    im=Image.new('RGB',(16,16))
    for x in range(16):
        for y in range(16):
            g=62+rnd.choice([-7,-4,-2,0,0,2,4,8]); im.putpixel((x,y),(g,g,g+3))
    return im
os.makedirs(A+'textures/block',exist_ok=True)
base().save(A+'textures/block/asfalto.png')
for n,c in (('asfalto_faixa_amarela',(222,178,52)),('asfalto_faixa_branca',(226,226,222))):
    im=base()
    for x in range(16):
        for y in range(16):
            if True:
                k=rnd.randint(-10,6); im.putpixel((x,y),tuple(max(0,min(255,v+k)) for v in c))
    im.save(A+'textures/block/%s.png'%n)
T=M+':block/'
for n in ('asfalto','asfalto_faixa_amarela','asfalto_faixa_branca'):
    side={'down':T+'asfalto','up':T+n,'north':T+'asfalto','south':T+'asfalto','east':T+'asfalto','west':T+'asfalto','particle':T+'asfalto'}
    w(A+'models/block/%s.json'%n,{'parent':'minecraft:block/cube','textures':side})
    w(A+'blockstates/%s.json'%n,{'variants':{'':{'model':T+n}}})
    w(A+'items/%s.json'%n,{'model':{'type':'minecraft:model','model':T+n}})
t={k:T+'asfalto' for k in('bottom','top','side')}
w(A+'models/block/laje_asfalto.json',{'parent':'minecraft:block/slab','textures':t})
w(A+'models/block/laje_asfalto_cima.json',{'parent':'minecraft:block/slab_top','textures':t})
w(A+'blockstates/laje_asfalto.json',{'variants':{'type=bottom':{'model':T+'laje_asfalto'},'type=top':{'model':T+'laje_asfalto_cima'},'type=double':{'model':T+'asfalto'}}})
w(A+'items/laje_asfalto.json',{'model':{'type':'minecraft:model','model':T+'laje_asfalto'}})
B=['asfalto','asfalto_faixa_amarela','asfalto_faixa_branca','laje_asfalto']
for n in B:
    e={'type':'minecraft:item','name':M+':'+n}
    if n=='laje_asfalto': e['functions']=[{'function':'minecraft:set_count','count':2,'add':False,'conditions':[{'condition':'minecraft:block_state_property','block':M+':'+n,'properties':{'type':'double'}}]}]
    w(D+'loot_table/blocks/%s.json'%n,{'type':'minecraft:block','pools':[{'rolls':1,'entries':[e],'conditions':[{'condition':'minecraft:survives_explosion'}]}]})
w(D+'recipe/asfalto.json',{'type':'minecraft:crafting_shapeless','category':'building','ingredients':['minecraft:gravel']*4+['minecraft:coal']+['minecraft:gravel']*0,'result':{'id':M+':asfalto','count':8}})
w(D+'recipe/asfalto_faixa_amarela.json',{'type':'minecraft:crafting_shapeless','category':'building','ingredients':[M+':asfalto','minecraft:yellow_dye'],'result':{'id':M+':asfalto_faixa_amarela'}})
w(D+'recipe/asfalto_faixa_branca.json',{'type':'minecraft:crafting_shapeless','category':'building','ingredients':[M+':asfalto','minecraft:white_dye'],'result':{'id':M+':asfalto_faixa_branca'}})
w(D+'recipe/laje_asfalto.json',{'type':'minecraft:crafting_shaped','category':'building','pattern':['###'],'key':{'#':M+':asfalto'},'result':{'id':M+':laje_asfalto','count':6}})
def tag(p,v):
    o=json.load(open(p,encoding='utf8')) if os.path.exists(p) else {'values':[]}
    o['values']+= [x for x in v if x not in o['values']]; w(p,o)
tag(R+'data/minecraft/tags/block/cannot_support_snow_layer.json',[M+':'+n for n in B])
tag(R+'data/minecraft/tags/block/mineable/pickaxe.json',[M+':'+n for n in B]); tag(R+'data/minecraft/tags/block/slabs.json',[M+':laje_asfalto'])
pt=['Asfalto','Asfalto com Faixa Amarela','Asfalto com Faixa Branca','Laje de Asfalto']; en=['Asphalt','Asphalt with Yellow Line','Asphalt with White Line','Asphalt Slab']
for l,v in(('pt_br',pt),('en_us',en)): w(R+'assets/espiritismo_metropole/lang/%s.json'%l,{'block.%s.%s'%(M,n):s for n,s in zip(B,v)})
for n,passo in(('cidade_terreno','surface_structures'),('cidade_predios','top_layer_modification')):
    w(D+'worldgen/configured_feature/%s.json'%n,{'type':M+':'+n,'config':{}})
    w(D+'worldgen/placed_feature/%s.json'%n,{'feature':M+':'+n,'placement':[]})
    w(D+'neoforge/biome_modifier/%s.json'%n,{'type':'neoforge:add_features','biomes':'#minecraft:is_overworld','features':M+':'+n,'step':passo})
V='../fontes/src/data/minecraft/worldgen/structure_set/'
for n in 'villages pillager_outposts desert_pyramids jungle_temples igloos swamp_huts ruined_portals trail_ruins woodland_mansions'.split():
    o=json.load(open(V+n+'.json')); assert o['placement']['type']=='minecraft:random_spread',n
    o['placement']['type']=M+':fora_das_cidades'; w(R+'data/minecraft/worldgen/structure_set/%s.json'%n,o)
for f in glob.glob(D+'worldgen/structure_set/*.json'):
    o=json.load(open(f)); assert o['placement']['type'] in('minecraft:random_spread',M+':fora_das_cidades'),f
    o['placement']['type']=M+':fora_das_cidades'; w(f,o)
