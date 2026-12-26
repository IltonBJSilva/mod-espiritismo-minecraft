# Nosso Lar: desenho da cidade (área "colonia"), traçado v4 "estrela"

Pedido do usuário para a v4: cidade gigante, em que faça sentido usar o aeróbus; a Terra visível de lá, como no filme, mas
quadrada; mais viva e bonita. Vista de cima: `previa_nosso_lar.jpg`.

Código em `espiritismo/colonia/`: traçado (só geometria) em `LayoutColonia`; desenho por chunk em `Cidade`; árvores, flores e
móveis em `Paisagem`; geração do mundo em `GeracaoColonia`; atualização de mundos antigos em `Obra`; entrada em
`ConstrucaoColonia`; peças em `Pecas`, `PecasCentro`, `PecasMinisterios`, `PecasServicos`, `PecasBairros`, `PecasParques` e
`PecasMuralha`; céu em `colonia/client/CeuNossoLar` e `ConfigCeu`.

## 1. De onde vem cada coisa

| Origem | O que veio dali |
|---|---|
| **Livro** (*Nosso Lar*, André Luiz / Chico Xavier, FEB) | Governadoria no centro da praça, "ponto de convergência dos seis ministérios", com torres altas (cap. 8); os seis Ministérios (cap. 8); muralha e portão (caps. 3 e 9); parque hospitalar (caps. 3 e 4); Bosque das Águas, Rio Azul e aeróbus (cap. 10); bônus-hora (cap. 22); notícias da Terra com preparo (cap. 23); Campo da Música (cap. 45); avenidas largas e arborizadas (cap. 8) |
| **Plantas de Heigorina Cunha** (*Cidade no Além*, IDE), só inspiração | Estrela de seis pontas dentro de um círculo, um Ministério por ponta, quarteirões nas pontas, parques entre elas, anéis de residências |
| **Filmes** *Nosso Lar*, só inspiração | A Terra enorme atrás do lago, com estrelas; luz que sobe do centro; cúpulas de vidro; alamedas claras entre canteiros; árvores lilases e alaranjadas; encosta de flores em faixas; bancos ovais que pairam; túnel de glicínias; pavilhões de cobertura curva com mesa de água; feixes finos de luz; silhuetas dos Ministérios (pirâmides de vidro, cúpula em meia-lua, galeria de arcos de vidro, painel rendilhado); trepadeira na muralha; casinhas coloridas; aula ao ar livre; piano no Campo da Música |
| **Pedido do usuário** | A Terra em forma de cubo; o tamanho da cidade |
| **Jogo** (adaptação) | Todas as medidas; linhas e estações do aeróbus; canal com pontes; pracinhas e quarteirões; Mirante da Terra; Postos de Orientação; Torre de Comunicação; Oficinas; Escola, Biblioteca e Auditório como prédios separados; nomes dos bairros |

Nenhum texto, marca ou desenho das referências foi copiado. As placas usam orientações do jogo ou paráfrases com referência.

## 2. Plano da cidade (relativo ao centro; y = 0 é o chão)

Ângulos no plano do Minecraft: 0° = leste, 90° = sul, 180° = oeste, 270° = norte.

| Raio | O que há |
|---|---|
| 0–110 | Praça e Governadoria (pódio redondo, claustro, seis torres, torre central com farol a 104 de altura) |
| 128 | Anel dos Ministérios |
| 156 | Canal circular do Rio Azul, com pontes nas seis avenidas |
| 206 | Os seis Ministérios: Esclarecimento 0°, União Divina 60°, Elevação 120°, Auxílio 180°, Regeneração 240° (chegada), Comunicação 300° |
| até 520 | Pontas da estrela: quarteirões de prédios (387) |
| 400 | Anel dos Parques. Entre as pontas: Bosque das Águas e lago (90°), saber (30°), música (150°), cura (210°), glicínias (270°), ofícios (330°) |
| 545 | Anel dos Bairros; casas entre 545 e 676 (1.328 casas, sete formas) |
| 676 | Anel da Muralha |
| **700** | **Eixo da muralha (`R_MURO`)**, 7 de espessura, 16 de altura, 24 torres, 4 portões |
| 716–772 | Talude até o terreno natural |

São 1.805 edifícios. De um portão ao outro são 1.400 blocos: cerca de 5,5 minutos andando ou 4 correndo.
As variações (forma, altura, cobertura, cor, jardim) saem da posição de cada lote: o mesmo mundo dá sempre a mesma cidade.

**Mirante da Terra** (`mirante_terra`, terraço 40 blocos acima do chão, perto do Portão Sul; estação própria): a vista para o
sul é o destaque. É um lugar da Central (`nl_mirante_terra`) com a missão "A Terra, lá longe".

## 3. Aeróbus: estações, linhas e corredores

36 estações. Quatro linhas circulares (Ministérios 7, Parques 12, Bairros 12, Portões 5) e duas radiais (Norte-Sul e
Leste-Oeste), com baldeação. `LayoutColonia.linhasAerobus()`, `circular(linha)`, `linhaDe(estacao)`, `destinosAerobus()`.

**Corredores aéreos**: sobre o eixo de toda avenida, anel e lado da estrela ficam livres **4 blocos para cada lado**
(9 de largura) **entre 4 e 30 blocos acima do chão** (`CORREDOR_MEIA_LARGURA`, `CORREDOR_Y0`, `CORREDOR_Y1`; eixos em
`corredoresAerobus(passo)`). O teste `col_cidade_inteira_em_memoria` confere bloco a bloco. O teto da muralha fica em 16 e
os portões em 22: quem cruzar a muralha deve voar acima de 24.

**Estação de pouso** (19 × 17 blocos, traçado v5): círculo de pouso iluminado com o atril no centro; ao norte, plataforma
coberta com o piso na altura da porta do carro, escadas dos dois lados, bancos e um segundo atril; ao sul, pórtico e dois
abrigos. O vão do carro (|x| ≤ 7, |z| ≤ 2, acima do atril) fica sempre livre (`col_pecas_flores_validas`). O carro mede as
peças altas em volta e só gira acima delas. A estação central fica na praça da Governadoria.

**Carros**: entidade própria (`AerobusEntity`), poucos por vez, só perto de jogadores e nunca salva. Circulam sempre pelas
linhas; em cada parada alguns moradores descem e outros sobem. O antigo carro de blocos sobre as estações é retirado.

**Gente na rua**: como os prédios ficam longe uns dos outros, cerca de um terço dos moradores perto do jogador está só de
passagem, atravessando as ruas em volta dele.

## 4. Como a cidade é feita sem travar

`Cidade.quadra(x, z)` desenha 16 × 16 blocos em memória, sem mundo. O resultado só depende da posição, então a ordem não
importa e repetir não muda nada.

1. **Mundo novo**: o último passo da geração do bioma põe a quadra no chunk que está nascendo, nas threads de geração. O
   chunk aparece com o pedaço de cidade completo. Não há obra, fila nem tick gasto.
2. **Árvores e flores naturais** só nascem fora da cidade (modificador `fora_da_cidade` nas cópias `nosso_lar_*`).
3. **Fora de Nosso Lar** (testes e comando de administrador) só se constroem as zonas essenciais.

### Mundos que já existiam

O centro e a altura do chão são mantidos. Cada chunk guarda a versão do traçado; um chunk antigo é trocado **inteiro, num
tick só**, quando carrega, o mais perto do jogador primeiro. O desenho sai da thread do servidor e a escrita tem orçamento de
6 ms por tick (`/colonia orcamento N`); passado o orçamento, o próximo chunk espera o tick seguinte.
Ao entrar, ao chegar e antes de todo teleporte seguro, o chunk do jogador e os oito vizinhos são trocados na hora. Quem
ficaria dentro de uma parede sobe para o primeiro espaço livre. Os pontos nomeados mudam de posição sem mudar de nome.
**O que for construído dentro do raio de 772 num mundo antigo é substituído** (a área já era protegida até 240).

## 5. O céu

`CeuNossoLar` desenha, só no cliente e só nessa dimensão: a Terra em cubo, ao sul, 15° acima do horizonte, com cerca de 40° de
largura, uma volta em 40 minutos; névoa na base; e, de longe, o feixe da Governadoria. As estrelas vêm do `dimension_type`
(`star_brightness`). Textura 256 × 256 gerada por `arte_fonte/cidade/terra.py`, com continentes simplificados e nuvens.
Desligar: `/ceu_nosso_lar terra`, `/ceu_nosso_lar feixe` ou `config/mod_espiritismo_minecraft-client.toml`.

## 6. Pontos nomeados

Todos os nomes da v3 continuam. Novos: `mirante_terra` (terraço), `mirante_terra_entrada`, `tunel_glicinias`, `cascata`,
`pavilhao_saber|aguas|musica|cura|glicinias|oficinas` e as estações `estacao_quarteirao_*`, `estacao_bairro_*`,
`estacao_glicinias` e `estacao_mirante_terra`.

## 7. Proteção

Sem mudança: toda a dimensão Nosso Lar é protegida (`ColoniaApi.protegido`); jogador comum não quebra, não coloca, não usa
ferramentas, baldes, isqueiro ou farinha de osso, não pisoteia; explosões, fogo, lava, pistões e mobs não alteram blocos.
Permitido: portas, atris de mão vazia, placas, sentar, conversar e blocos do próprio mod.

## 8. Testes e medidas

`col_cidade_inteira_em_memoria` desenha os 7.647 chunks e confere: corredores do aeróbus livres, muralha sem buracos, toda
planta com suporte, água contida, placas legíveis, pontos nomeados livres, desenho igual em qualquer recorte de chunk e caminho a
pé da praça até a porta e o interior de cada casa e prédio, cada estação e cada ponto. `col_geracao_do_mundo` compara o
mundo gerado com o desenho e `col_mundo_antigo_atualiza` faz a troca de uma cidade antiga (os dois precisam de `PLANOS=1`).

Medidas neste computador, no servidor de testes, com outros programas abertos (sem jogador nem placa de vídeo):

| O quê | Quanto |
|---|---|
| Cidade inteira desenhada em memória, 12 threads | 2,0 a 2,9 s |
| Parte da cidade por chunk na geração | média 0,5 a 0,6 ms, máximo 4 a 7 ms, fora do tick |
| Chegada em Nosso Lar (3 × 3 chunks) em mundo novo | 0,8 a 1,1 s |
| 11 × 11 chunks em volta da chegada, terreno e cidade | 1,2 a 3,6 s |
| Aeróbus até estação nunca visitada, sem preparo | cerca de 0,2 s |
| Mundo antigo: 9 chunks na chegada | 6 a 10 ms |
| Mundo antigo: troca por tick | máximo 6,0 a 6,6 ms, com orçamento de 6 (amostra de 7 chunks de quarteirão) |

## 9. O que falta ver no jogo

O céu (tamanho, cor e movimento da Terra, névoa da base, feixe distante), quadros por segundo com vista ampla, tempo de
carregamento voando de aeróbus, leitura das placas, iluminação, folhas novas e a suavidade do talude em terreno real.
Roteiro: mundo novo, `/espiritismo_plano ir nosso_lar`, `/colonia local mirante_terra`, `/colonia status`.

