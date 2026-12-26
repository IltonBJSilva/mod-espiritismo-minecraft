# Mundo normal e cidades procedurais (Fase 6, §14)

## Cidades grandes e estradas (pacote `metropole`)

- **Mapa** (`Malha`): o mundo é dividido em regiões de 2048 blocos. Cada uma recebe no máximo uma cidade, no trecho mais
  plano e seco: metrópole (640 blocos de lado) ou, se não couber, cidade (384). Tudo sai da semente e do ruído do terreno,
  sem carregar chunk.
- **Estradas**: ligam cada cidade às vizinhas do leste e do sul. O caminho é o de menor custo entre relevo, água e
  cidades. `Perfil` define a altura (no máximo um bloco a cada seis), as pontes e os túneis.
- **Planta** (`Urbanismo`): quarteirões de 48 blocos e ruas de 16 (10 de asfalto e duas calçadas de 3). O centro tem
  torres e prédios públicos; os bairros ficam mais baixos para fora.
- **Geração** (`Desenho`): duas *features* em todos os biomas da Terra. `cidade_terreno` nivela o chão e abre as
  estradas antes das plantas; `cidade_predios` põe ruas, prédios e gente no fim.
- **Outras estruturas**: vilas, templos e lugares do mod usam a colocação `fora_das_cidades`, que desiste das posições
  ocupadas por cidade ou estrada.
- **Trânsito** (`Trafego` e pacote `transito`): carros, ônibus e pedestres nascem perto do jogador, seguem as faixas e
  nunca são salvos no mundo.
- **Configuração**: `config/espiritismo_cidades.properties` (ligar cidades, ruas sem monstros) e
  `config/espiritismo_transito.properties` (quantidade de carros, de pedestres e de conversas na rua;
  `conversas_por_jogador=0` desliga os balões). `semaforos`, `batidas` e `iniciativa` aceitam 1 (liga) ou 0 (desliga).
- **Semáforos** (`Semaforos`): a cor sai do relógio do mundo e da posição do cruzamento, sem nada salvo; blocos, carros e
  pedestres fazem a mesma conta. Os postes são colocados uma vez por cruzamento, perto do jogador, e só onde há espaço.
- **Socorro** (`Batidas` e `cidade/Hospital`): uma batida de cada vez, com etapas. A lista de internados fica no mundo; as
  pessoas das cenas (`FiguraEntity`) nunca são salvas e somem quando a cena acaba.
- **Convivência** (pacote `convivio`): a ficha (`Pessoa`) sai inteira de um número, sem nada salvo. Os pedestres vêm de
  um grupo de 140 pessoas por região de 1.024 blocos, então dá para reencontrar alguém. O que cada pessoa guarda do
  jogador (`Vinculo`) fica no jogador, até 300 pessoas. `Dialogo` é a conversa com escolhas, `Papo` gera a conversa entre
  dois moradores, `Rodas` junta quem está perto e `Cidades` guarda as notícias dos últimos 8 dias. O servidor confere
  cada resposta.
- **Mundos antigos**: as cidades só aparecem em terreno ainda não explorado e podem ficar cortadas na divisa com o que já
  existia. Para ver tudo, crie um mundo novo.
- **Jogo**: `/cidades` lista as mais próximas; o Livro de Missões tem o capítulo "Cidades grandes".

## Estruturas do mundo normal (área "mundo")

| ID | Tipo | Conjunto (structure_set) | Observação |
|---|---|---|---|
| `centro_pequeno`, `centro_medio`, `centro_grande` | `construcao_espirita` | um conjunto cada | tag `#centros_espiritas` |
| `casa_kardec`, `casa_chico`, `mansao_do_caminho`, `auditorio_haroldo` | `construcao_espirita` | um conjunto cada | tag `#locais_especiais` |
| `vila_grande` (+ `_deserto`, `_savana`, `_taiga`, `_neve`) | `minecraft:jigsaw` (peças das vilas vanilla, tamanho 12) | `vila_grande` | tag `#vilas_grandes` |
| `povoado`, `cidade_pequena`, `cidade_media` | **`cidade`** (novo) | **`vila_grande`** (o mesmo) | tag **`#cidades`** |

Localizar: `/locate structure #mod_espiritismo_minecraft:cidades` (ou `mod_espiritismo_minecraft:povoado` etc.).
API: `MundoApi.localizar(level, pos, RegistroMundo.CIDADES)`, `MundoApi.cidadeEm(level, pos)`.

## Decisão: colisão com vilas vanilla, vilas grandes e outras estruturas

1. **Cidades e vilas grandes no MESMO structure_set** (`vila_grande`, random_spread spacing 48 / separation 20,
   pesos: 1 para cada vila grande, povoado 3, cidade pequena 2, cidade média 1). Um conjunto escolhe uma só estrutura
   por posição candidata (e tenta as outras se a sorteada não couber), então cidades e vilas grandes **nunca se
   sobrepõem**.
2. O conjunto tem `exclusion_zone` de 8 chunks contra `minecraft:villages` (vilas vanilla).
3. O `exclusion_zone` aceita um só conjunto; por isso `Vizinhanca.candidatoPerto` (código, determinístico, só seed +
   parâmetros do conjunto) faz os **centros espíritas e locais especiais** desistirem quando há um candidato de
   cidade/vila grande a até 9 chunks (11 para a Mansão) e os centros também evitam a Mansão (7 chunks). Os centros
   continuam com `exclusion_zone` contra as vilas vanilla.
4. Estruturas de outros mods: não há API geral; a mitigação é o espaçamento grande. Documentado como limitação.

## Tipos de cidade (§14.1)

| Porte | Grade | Prédios públicos | Moradores (máx., configurável) |
|---|---|---|---|
| Povoado (rural/comércio) | 4 x 4 lotes (64 x 64) | pracinha, centro espírita de bairro, mercado, escolinha, posto de saúde, horta | 6 |
| Cidade pequena | 6 x 6 (96 x 96) | praça, centro espírita, escola, posto de saúde, mercado, biblioteca, hospedaria, oficina, centro comunitário, horta, pracinha | 12 |
| Cidade média | 8 x 8 (128 x 128) | praça, centro espírita grande (o `centro_medio` num lote 2x2), escola, hospital, 2 mercados, biblioteca, hospedaria, oficina, centro comunitário, centro de bairro, escolinha, hortas, pracinha | 18 |

"Povoado em bioma específico": o estilo (materiais) vem do bioma (`Estilo.doBioma`: arenito no deserto, terracota nas
badlands, acácia na savana, abeto na taiga, neve, cerejeira...). Nos biomas temperados cada casa sorteia uma variante
(carvalho, tijolo, branco), mas as ruas usam o mesmo material (`PlantasCidade.rua`). Cidade grande rara, cidade
histórica e "cidade com instituição social" ficam para fases futuras (a Mansão do Caminho cumpre o papel de
instituição social).

## Estruturas dos lotes (§14.2) — `PlantasCidade`

Casas (térrea, sobrado com escada de mão, casa com varanda), horta cercada com canal de água e composteira, praça
(fonte, árvores, bancos, coreto, sino = ponto de encontro dos aldeões, placa com o nome e agenda), pracinha, centro
espírita de bairro (salão, mesa com livro, jarra de água, dirigente), escola/escolinha (lousa, carteiras, atril),
posto de saúde/hospital (camas, recepção), mercado (barracas com toldo de lã), biblioteca (estantes + atril com o
"Guia do leitor"), hospedaria (sobrado com quartos), oficina (bancadas), centro comunitário. Ruas (3 blocos) nas
bordas de todos os lotes, meio-fio nas cidades pavimentadas, poste com lanterna em cada esquina. Placas enceradas nos
prédios públicos. Sem cruz vermelha (emblema protegido) nem símbolos religiosos.

Estradas (`PecaEstrada`): 4 saídas (uma por lado), 3 blocos de largura, **acompanham o terreno** (sem adaptação de
terreno: `PieceBeardifierModifier` = NONE), viram **ponte** de tábuas com guarda-corpo, lanternas e pilares sobre
água, e terminam numa placa "Bem-vindo(a) a <nome>". Nomes de cidade: lista fictícia em `EstruturaCidade.NOMES`.

## Geração e performance (§14.3, §23.8)

- Tudo decidido no chunk de início (`findGenerationPoint`): amostra a altura no meio de cada lote (16/36/64
  amostras). Piso único = mediana das amostras secas. Célula com água ou a mais de 7/9/10 blocos do piso fica VAZIA
  (a cidade contorna rios e morros, sem aterrá-los); mais de 1/4 de células vazias, vazio nas 4 células centrais ou
  piso abaixo do nível do mar rejeitam o local. `beard_box` nivela cada lote construído.
- Determinística (seed + posição); peças a no máximo 8 chunks do início (limite das referências de estrutura).
- Cada lote só desenha a parte que cai no chunk em geração; nenhum chunk é carregado à força; nada roda em tick.
- NPCs: aldeões vanilla criados na geração (uma vez, no chunk que contém a posição). Casas com camas limitam a
  reprodução (regra vanilla). Teto de moradores por porte em `config/espiritismo_mundo.properties`.

## Vida nas cidades (§14.4)

- Moradores, agricultores, comerciantes (negociam normalmente), professora/professor, bibliotecária, agente de
  saúde/enfermeira/médico, hospedeira, artesão, voluntária, visitante do centro (pessoa em busca de orientação) e o
  dirigente do centro espírita. A maioria NÃO é espírita: sociedade diversa, liberdade de crença.
- Clique direito num aldeão com papel: uma fala curta do papel (o comércio continua funcionando).
- Ao entrar numa cidade: "Você chegou a <nome>" e, no máximo 1 vez por dia de jogo, uma **prova de caridade** com
  `Jornada.garantirAldeaoFaminto(player, false)` (marca um aldeão próximo como faminto; o núcleo cuida da doação).
- Verificação por jogador a cada 2 s, só lendo referências de estrutura do chunk.

## Configuração (`config/espiritismo_mundo.properties`, criado na primeira execução)

`npcs_nas_estruturas`, `moradores_max_povoado`, `moradores_max_cidade_pequena`, `moradores_max_cidade_media`,
`caridade_nas_cidades`, `boas_vindas_nas_cidades`, `missoes_mansao`, `meta_mutirao_semanal`.
Frequência das estruturas: datapack sobrescrevendo `data/mod_espiritismo_minecraft/worldgen/structure_set/*.json`
(spacing/separation/pesos) e `tags/worldgen/biome/has_structure/*.json` (biomas).

## Testes (GameTests, `mundo/teste/TestesMundo`)

- `mundo_estruturas_registradas`, `mundo_estilo_por_bioma`.
- `mundo_cidade_planejamento`: 3 portes x 5 seeds x 4 orientações — determinismo, lotes sem sobreposição cobrindo a
  grade, prédios obrigatórios, 4 estradas, tudo a ≤ 8 chunks.
- `mundo_cidades_terreno_real`: gerador de ruído + biomas reais do Overworld (sem carregar chunks), 3 seeds x 49
  candidatos — cidades aparecem em ≥ 2 seeds e ≥ 2 biomas, geração repetível (última execução: 9 cidades em deserto,
  savana, planície e floresta de bétulas).
- `mundo_vizinhanca_sem_sobreposicao`, `mundo_mansao_missoes`, `mundo_caridade_na_cidade`.
- Construção (cada um em lote próprio, no chunk do teste a y+150, sobre plataforma, com limpeza):
  `mundo_centro_pequeno_construido`, `mundo_todos_modelos_constroem`, `mundo_mansao_setores`,
  `mundo_lotes_cidade_constroem` (todos os 17 lotes em 5 estilos), `mundo_estrada_ponte`.

## Limitações

- Cidades num único platô por cidade (terreno muito acidentado não recebe cidade).
- Sem rotas de transporte/estações; sem cidade grande rara/histórica (próximas fases).
- Validação visual pendente: fachadas, telhados das casas giradas, pontes, placas e coreto.
