# Nosso Lar — level design (área "colonia") — traçado v3 "monumental"

Código: `espiritismo/colonia/` — traçado em `LayoutColonia`; ordem da obra em `PlanoColonia`; construção incremental em
`Obra`; entrada e migração em `ConstrucaoColonia`; peças em `Pecas` (paleta, formas, mobiliário urbano), `PecasCentro`
(Governadoria e praça), `PecasMinisterios`, `PecasServicos` (hospital, biblioteca, escola, auditório, Campo da Música,
torre, oficinas, reservatório, Jardins de Cura, postos), `PecasBairros` (casas e estações) e `PecasMuralha`; sistema de
coordenadas local dos prédios em `Quadro`; aeróbus em `Aerobus`; proteção em `espiritismo/protecao/`.

## 1. Fontes e o que é do livro × do jogo

| Elemento | Fonte | Uso no jogo |
|---|---|---|
| Governadoria no centro de uma praça, "ponto de convergência dos seis ministérios", que dela partem "em forma triangular"; quatro Ministérios ligados às esferas da Terra e dois aos planos superiores | *Nosso Lar*, cap. 8 "Organização de serviços" (André Luiz / F. C. Xavier, FEB, 1944) — https://search.nepebrasil.org/book-part/?book=53&id=4171 | Cidade circular: praça e palácio no centro, seis setores em cunha (60° cada), um por Ministério; painéis no salão da Governadoria |
| Os seis Ministérios: Regeneração, Auxílio, Comunicação, Esclarecimento, Elevação, União Divina | idem, cap. 8 | Um prédio por setor, a 98 blocos do centro |
| Câmaras de Retificação (onde o recém-chegado se refaz) no Ministério da Regeneração | livro (caps. iniciais e de Narcisa) | Ponto `chegada` / `camaras_retificacao` |
| Aeróbus: "carro aéreo", suspenso a uns cinco metros do solo, com paradas pelo caminho; leva ao Bosque das Águas | cap. 10 "No Bosque das Águas" — https://search.nepebrasil.org/book-part/?book=53&id=4173 | 17 estações em 3 linhas, com painel de destinos e um carro pairando a 6 blocos (cenário) |
| Bosque das Águas, Rio Azul, reservatório; a água como alimento e remédio; distribuição a cargo da União Divina | cap. 10 | Lago, bosque denso, Reservatório, rio e canal circular no setor/anel |
| Bônus-hora (ficha de serviço) | cap. 22 "O bônus-hora" — https://search.nepebrasil.org/book-part/?book=53&id=4185 | Placa nas Oficinas |
| Notícias da Terra só com preparo, pelo Ministério da Comunicação | cap. 23 "Saber ouvir" — https://search.nepebrasil.org/book-part/?book=53&id=4186 | Placas do Ministério da Comunicação |
| Campo da Música | cap. 45 "No campo da música" — https://search.nepebrasil.org/book-part/?book=53&id=4208 | Anfiteatro ao ar livre no setor da Elevação |
| Muralha com grande porta | Livro, caps. 3 e 9 (conferido em 25/12/2026; ver `FONTES_PLANO_ESPIRITUAL.md`) | Muralha com portões |
| Formato da muralha, quatro portões, doze torres, feixe de luz central, avenidas radiais e anéis | Filme *Nosso Lar* (2010) e imagens de `referencias_v3/` | Muralha (r = 240) com 4 portões e 12 torres; farol azul-claro no alto da Governadoria |
| Canal circular, pontes, Torre de Comunicação, Oficinas e Distribuição, Postos de Orientação, Jardins de Cura, Hospital Central, Biblioteca, Escola, Auditório, totens de sinalização | **Adaptação do jogo** (PROMPT V3 §15.2–15.4); o livro cita parques hospitalares, escolas e casas de família | Prédios funcionais; as placas dizem "adaptação do jogo" onde cabe (Torre) |

Textos de placas são orientações do jogo ou paráfrases com a referência (ex.: LE q. 167, 659 e 675; ESE cap. VI, item 5,
e cap. XIX; Nosso Lar caps. 2–3, 8, 10, 22, 23 e 45). Nenhuma frase é atribuída a pessoas reais.

## 2. Plano da cidade (relativo ao centro da praça; y = chão da cidade)

```
                              N  portão norte (avenida 270°)
          Torre de Comunic. e Oficinas | bairro da Regeneração
       Comunicação (300°)   \   ___ muralha r=240 ___   /   Regeneração (240°): Câmaras = CHEGADA
   bairro (300–330°)         \ /   anel 3 r=226     \ /
                              X   anel bairros r=184  X      Hospital Central (195°)
  Biblioteca (345°)           |    anel 2 r=142       |
  Esclarecimento (0°) --------+   canal r=132 (pontes)+------ Auxílio (180°)  -> portão oeste
  Escola e Auditório (15°)    |    anel 1 r=62        |      (atril da reencarnação)
  -> portão leste             |  PRAÇA r=44           |      Jardins de Cura (165°)
                              X  GOVERNADORIA + farol X
                             / \                     / \
     Campo da Música (45°)  /   Elevação (60°)   União Divina (120°): Rio Azul, lago,
     Mirante (75°), bairro                         Bosque das Águas, Reservatório (104°)
                              S  portão sul (avenida 90°)
```

* Ângulos no plano do Minecraft: 0° = leste (+X), 90° = sul (+Z), 180° = oeste, 270° = norte.
* **Escala**: muralha de raio 240 (era 156): 2,4 vezes a área. Do portão ao centro são ~240 blocos; de portão a portão, ~480.
* **Praça central** (r = 44): piso em anéis e doze raios de prismarine, 8 canteiros desenhados, 4 fontes, bancos, estelas,
  totens. Em volta, um **anel verde** (r 44–58) com 5 fontes e a estação central do aeróbus (a leste).
* **Eixos viários**: 6 avenidas radiais de 9 blocos (30°, 90°, 150°, 210°, 270°, 330°), com linha central luminosa, canteiro
  contínuo de flores, postes e árvores de alameda; eixos leste/oeste (0°/180°) do anel 2 aos portões; anéis em r = 62, 142
  e 226 (7 blocos); alamedas (5 blocos) nos eixos de 60°, 240° e 300° e no anel de bairro (r = 184) das fatias
  residenciais.
* **Águas**: canal circular do Rio Azul (r = 132, 5 de largura, margens de prismarine, água um bloco abaixo do chão), com
  **pontes** nas 6 avenidas (guarda-corpo de prismarine); o rio sai do canal pelo eixo de 120°, passa sob a ponte do anel 2
  (`ponte_rio_azul`) e deságua no **lago** do Bosque das Águas (elipse 54 × 30).
* **Centro administrativo**: Governadoria (45 × 45): pódio de dois degraus, corpo de 31 × 31 com quatro entradas, quatro
  torres de canto com agulhas de cobre (43 de altura), tambor e cúpula verde-água (raio 10), lanternim e **farol** a
  y+48 (feixe azul-claro). Dentro: salão único com átrio de 30 blocos até a cúpula, mosaico dos seis setores no piso,
  painéis com o nome e a função de cada Ministério, balcão, atris, bancos e lustres.
* **Seis zonas ministeriais** (r = 98; 37 × 27; porta virada para o centro, calçada florida até o anel 1, estação ao lado).
  Mesmo porte, identidade pela cor (vidros, faixa, estandartes) e pela forma da coroa:

  | Ministério | Cor | Coroa | Interior |
  |---|---|---|---|
  | Regeneração (Câmaras de Retificação) | azul-claro | lanternim comprido sobre os leitos | 20 leitos, sala de repouso, sala das águas |
  | Auxílio | verde | cúpula de cobre sobre tambor | atril do planejamento reencarnatório, bancos, sala das intercessões, sala dos socorristas |
  | Comunicação | amarelo | torre de sinais com antena | atris, sino, sala de mensagens, sala de sintonia |
  | Esclarecimento | ciano | colunata e frontão | estantes, atris, arquivos, sala de estudo |
  | Elevação | lilás (ametista) | agulhas gêmeas e nave alta | palco, blocos musicais, ateliê, sala de música |
  | União Divina | branco e ouro (mais alto) | grande cúpula com quatro cúpulas menores | espelho d'água sob a cúpula, bancos (sem altar, sem ritual) |

* **Complexos de atendimento** (setor do Auxílio): **Hospital Central** (57 × 41): saguão com balcão, bloco de alas em dois
  pavimentos (12 alas, 24 leitos, escada no corredor) e dois pátios de convalescença com fonte; **Jardins de Cura**
  (55 × 43): sebe florida, fonte, anéis e faixas de flores por cor (~1.000 flores), aleias, recantos com azaleias e bancos.
* **Estudo e cultura** (setor do Esclarecimento): **Biblioteca** (41 × 33) com átrio de três níveis sob cúpula de vidro,
  galerias, escadas, estantes em pente (seis delas são as estantes espíritas do mod, à altura dos olhos, junto à entrada);
  **Escola** (2 salas com quadro, atril e bancos); **Auditório** (palco, tribuna, 168 lugares). Setor da Elevação:
  **Campo da Música** (anfiteatro ao ar livre com concha acústica) e **Mirante** (mesma geometria e placas de antes).
* **Serviço e manutenção** (setor da Comunicação): **Torre de Comunicação** (52 de altura, mirador envidraçado, antena) e
  **Oficinas e Distribuição** (bancadas, depósito).
* **Bairros residenciais**: 68 casas em quatro fileiras (r = 155, 172, 196, 213) nas fatias 30–90° e 210–330°, cinco
  tipos (térrea com terraço, chalé de duas águas, sobrado com sacada, casa redonda com cúpula, casa com varanda), telhado
  e flores na cor do setor, jardim e caminho até a via.
* **Transporte**: 17 estações do aeróbus em 3 linhas — *Linha dos Ministérios* (central + 6), *Linha dos Bairros*
  (Biblioteca, Campo da Música, Bosque, Hospital, Residências, Torre) e *Linha dos Portões* (N, S, L, O). Todo setor tem
  pelo menos duas. Tudo também é alcançável a pé por vias calçadas.
* **Muralha e saída**: muralha de 5 de espessura e 11 de altura (adarve, ameias, frestas de luz, contrafortes), 12 torres
  com agulha de cobre e 4 **portões monumentais** (arco de 9 × 9, casa do portão de 17 de altura, duas torres de 35,
  estandartes, nome "NOSSO LAR"). Dentro de cada portão, um **Posto de Orientação** (`posto_<lado>`) e uma estação; as
  placas explicam que além dos muros começa a transição para o Umbral, que sair não é proibido, mas pede companhia de um
  mensageiro, e como pedir ajuda (tecla H). Fora, estelas de aviso e a estrada que desce o talude. Nada de parede
  invisível: a regra de saída continua sendo a de `dimensao.Planos` (zona de transição de 40 blocos a partir da muralha).
* **`LayoutColonia.R_MURO`** continua sendo o raio do EIXO da muralha, e "dentro" continua sendo `r < R_MURO - 1.5`
  (`ColoniaApi.dentroDaMuralha` e `Planos.alemDoLimite` não mudaram); só o valor passou de 156 para 240.
* **Terreno**: plano até r = 252; talude suave (smoothstep) de 252 a 290 até a altura natural; faixa até 298 só fixa folhas.

### Paleta (sem branco chapado)

Paredes de tijolo de quartzo com rodapé de diorito polido, pilastras de pilar de quartzo e capitel cinzelado; pisos em
xadrez de quartzo liso e calcita; faixas e margens de prismarine; cúpulas, agulhas e coberturas de cobre oxidado
(encerado); vidro azul-claro (e a cor do Ministério); remates de ouro; luz morna (froglight ocre) nos cantos, postes e
frestas, e lanternas-do-mar nos forros e no eixo das avenidas.

### Pontos nomeados (`ColoniaApi.local`, gravados em `Planos.pontos` = attachment `plano_pontos`)

Mantidos (com as novas posições): `governadoria`, `praca` (o sonho de desdobramento chega em `praca.south(5)`, mantido
livre), `regeneracao`, `camaras_retificacao` = `chegada`, `auxilio` (posição do ATRIL), `auxilio_entrada`, `comunicacao`,
`esclarecimento`, `elevacao`, `uniao_divina`, `hospital`, `biblioteca`, `escola`, `reservatorio`, `bosque`, `residencias`,
`estacao_aerobus`, `estacao_<setor>`, `estacao_bosque`, `portao_norte|sul|leste|oeste`, `mirante` (atril), `mirante_npc`,
`mirante_entrada`, `centro`, `colonia_versao`.

Novos no v3: `governadoria_salao` (dentro do salão), `hospital_alas` (corredor das alas), `biblioteca_atrio`,
`jardins_de_cura`, `auditorio`, `campo_da_musica`, `campo_da_musica_palco`, `torre_comunicacao`, `oficinas`, `lago`,
`ponte_rio_azul`, `posto_norte|sul|leste|oeste`, `estacao_biblioteca`, `estacao_musica`, `estacao_hospital`,
`estacao_residencias`, `estacao_torre`, `estacao_portao_norte|sul|leste|oeste`.

Todos os pontos de chão ficam livres (ar em y e y+1, chão embaixo) — verificado no teste da cidade inteira.

## 3. Fluxos e rotas

1. **Desencarne / resgate / comando** → `Planos.garantir` → `ConstrucoesPlanos.construirNossoLar` →
   `ConstrucaoColonia.construir`: em Nosso Lar só a zona da chegada (Câmaras de Retificação + 6 blocos de margem) é feita
   na hora; todos os pontos já são devolvidos; o resto entra na obra.
2. **Obra incremental** (`Obra`, tick do servidor): 1º Auxílio e Mirante; depois terreno, estruturas e paisagismo
   **intercalados por distância à chegada** — cada região é aplainada, construída e ajardinada em sequência, em ondas a
   partir de onde o jogador desperta (antes, a cidade inteira era aplainada primeiro). Orçamento de 6 ms por tick
   (`-Despiritismo.colonia.orcamentoMs=N` ou `/colonia orcamento N`, 1–40); chunks pedidos em segundo plano (ticket
   `colonia_obra`); o índice da peça é salvo no Level (`colonia_obra`) e a obra é retomada ao reabrir o mundo.
   `/colonia status` (op) mostra o andamento.
3. **Mundos existentes (migração por versão)**: ao iniciar o servidor, se o estado salvo for de um traçado anterior
   (v2), a cidade é ampliada **no mesmo centro e na mesma altura de chão**: a zona de chegada é refeita já e o resto é
   renovado em ondas (terreno → prédios → jardins de cada região). Nada fora de Nosso Lar é tocado; dados de jogadores,
   moralidade e progresso não mudam; os nomes de pontos são os mesmos (posições atualizadas em `plano_pontos`). Quem
   estiver dentro de uma parede nova é erguido para o primeiro espaço livre (`EventosColonia.desencalhar`, ao entrar e a
   cada segundo durante a obra). Saves ainda mais antigos (sem `colonia_versao`) seguem o mesmo caminho de antes.
4. **Recém-chegado**: acorda nas Câmaras (noroeste), sai pela porta sul, segue a calçada florida até o anel 1 e a praça;
   a estação da Regeneração fica ao lado.
5. **Reencarnar**: Ministério do Auxílio, a oeste da praça (atril no fundo do salão).
6. **Aeróbus**: clicar no atril de uma estação mostra as três linhas com os destinos clicáveis (`/aerobus <destino>`, só
   perto de uma estação e para estações já construídas). A viagem dura ~2,5 s com a vista velada.
   *Aeróbus visível*: avaliado como estrutura (carro de blocos pairando sobre cada estação) em vez de entidade — custo
   zero de tick/rede e nenhum registro novo; uma entidade móvel fica como evolução possível.
7. **Saída**: portões nos 4 pontos cardeais, com Posto de Orientação; a saída acompanhada é da área "populacao"
   (`SaidaAcompanhada`) e as regras da zona de transição, de `dimensao.Planos`.
8. **Sentar**: clique com a mão vazia num banco (escada) em Nosso Lar.

## 4. Flores, vegetação e proteção

* Toda planta entra por `Lote.planta`: só depois do suporte final e só se `canSurvive`; o chão nunca é trocado debaixo
  de uma planta já posta (o paisagismo desvia, pelo traçado, de prédios, calçadas de acesso, fontes e pontos nomeados);
  nenhuma escrita propaga atualização de forma nem solta itens (`Lote.FLAGS`).
* Variedade: 12 flores baixas, lilás/peônia/roseira, pétalas e flores silvestres, azaleias, samambaias no bosque,
  vitórias-régias no lago; canteiros desenhados na praça, nos Jardins de Cura, nos pátios do hospital, ao longo das
  avenidas e das calçadas dos prédios; árvores de alameda (carvalho, bétula, cerejeira) e bosque denso na União Divina.
* A água é parada: canal, rio e lago só são enchidos depois de as margens existirem; as fontes têm bacia fechada.
* Proteção (inalterada, `protecao/`): toda a dimensão Nosso Lar é protegida (`ColoniaApi.protegido`); jogador comum não
  quebra, não coloca, não usa ferramentas/baldes/isqueiro/farinha de osso, não pisoteia; explosões, fogo, lava, pistões e
  mobs não alteram blocos. Permitido: portas, atris de mão vazia, placas, sentar, conversar, blocos do próprio mod.
* Testes de regressão do bug das flores: `col_essenciais_rapidas_sem_itens` (chegada sobre terreno "bagunçado", nenhum
  item solto), `col_pecas_flores_validas` (Jardins de Cura, casas, estação e posto construídos duas vezes: nenhuma planta
  some, todas com suporte válido, nenhum item) e, com `-Despiritismo.testesPesados=true`, `col_cidade_flores_sobrevivem`
  (cidade inteira, retomada no meio, todas as plantas, muralha sem buracos, pontos livres, aeróbus).

## 5. O que ainda precisa de validação visual (sem GUI aqui)

Proporções e cores dos prédios em jogo (as prévias isométricas do teste pesado ajudam, mas não substituem), leitura das
placas (linhas de até ~15 caracteres), o feixe do farol, estandartes, o efeito das fontes (água caindo da coluna), a
suavidade do talude em terreno real, o carro do aeróbus, a iluminação noturna e o tempo total da obra numa máquina comum.
Roteiro: mundo novo → `/espiritismo_plano ir nosso_lar` → observar a chegada; `/colonia status`; `/colonia local <nome>`
(governadoria, governadoria_salao, hospital_alas, biblioteca_atrio, jardins_de_cura, auditorio, campo_da_musica,
torre_comunicacao, oficinas, lago, ponte_rio_azul, posto_norte, portao_sul...); clicar no atril de uma estação.
Para gerar as prévias: rodar os GameTests com `-Despiritismo.testesPesados=true -Despiritismo.colonia.previa=<pasta>`.
