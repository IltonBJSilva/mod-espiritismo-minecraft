# Mansão do Caminho — pesquisa, representação e jogabilidade

Estrutura `mod_espiritismo_minecraft:mansao_do_caminho` (tipo `construcao_espirita`, modelo `mansao_do_caminho`,
lote 89 x 79 blocos, estilo fixo BAIANO: prédios brancos, laje plana, janelas azuis). Código: `mundo/Plantas.java`
(`mansaoDoCaminho`, `nucleoMansao`, `livroMansao`) e `mundo/Mansao.java` (setores, conversas, entregas, mutirão).

## 1. O que a pesquisa confirmou (com fonte)

| Fato | Fonte |
|---|---|
| Fundada em 15/08/1952 por Divaldo Franco e Nilson de Souza Pereira, em Salvador (BA) | CNN Brasil; A Tarde; focbs |
| O nome homenageia a "Casa do Caminho" dos primeiros cristãos | CNN Brasil |
| Primeiro prédio no bairro da Calçada; depois transferida para Pau da Lima | CNN Brasil; A Tarde |
| ~78 mil m², 44 edificações; mais de 5 mil pessoas por dia | CNN Brasil (citando o site da instituição) |
| Três frentes: educação, ação social e saúde | A Tarde |
| Educação da creche ao ensino médio (creche, jardim, pré-escola, escolas de ensino fundamental, colégio de ensino médio); ~2 mil alunos | A Tarde; site oficial |
| Oficinas de arte-educação no contraturno; cursos artísticos e profissionalizantes | site oficial; A Tarde; focbs (cursos como padaria, artesanato, gráfica, informática) |
| Saúde: atendimento gratuito em dezenas de especialidades, laboratório de análises, dispensário (farmácia) | site oficial; A Tarde |
| Ação social: cestas básicas, convivência de idosos, apoio familiar, atividades socorristas diárias | site oficial; A Tarde |
| Centro espírita da instituição, com programação semanal, estudo, atendimento fraterno e passes | site oficial |
| Crianças sem família acolhidas em casas dentro da obra, cada casa aos cuidados de uma mulher responsável por poucas crianças | focbs; Correio (via busca; ver nota) |
| Médicos e muitos trabalhadores voluntários; mantida por doações | focbs; A Tarde |
| Biblioteca | focbs |
| Ginásio (local do velório de Divaldo Franco, 2025) | CNN Brasil |

Fontes:
- CNN Brasil — "Conheça a Mansão do Caminho, casa fundada por Divaldo Franco": https://www.cnnbrasil.com.br/pop/conheca-a-mansao-do-caminho-casa-fundada-por-divaldo-franco/
- A Tarde — "Da saúde à educação: conheça os trabalhos sociais da Mansão do Caminho": https://atarde.com.br/salvador/da-saude-a-educacao-conheca-os-trabalhos-sociais-da-mansao-do-caminho-1317769
- Site oficial: https://mansaodocaminho.com.br/
- Friends of Charities (focbs): https://focbs.github.io/focbs/mansao.html
- Nota: o detalhe "até cinco crianças por casa" apareceu em reportagens do Correio (correio24horas.com.br) vistas só no
  resumo de busca; por isso o jogo diz apenas "poucas crianças".

## 2. O que é representação do jogo (não fato)

- A planta, a posição e o tamanho dos prédios, os nomes genéricos dos setores ("Portaria e acolhimento", "Ação social",
  "Jardim"...), a quadra, o parquinho e o jardim são criação do jogo. Não usamos logotipos, marcas nem nomes próprios
  de escolas/unidades (ex.: "Creche A Manjedoura" fica só neste documento).
- Os voluntários (aldeões com nome de função: "Voluntária da cozinha", "Educadora", "Zelador"...) são personagens
  fictícios. Nenhuma fala é atribuída a pessoa real. O NPC `divaldo_franco` (área "npc") apenas é colocado no salão.
- O livro do atril da portaria resume os fatos acima e termina com a "Nota do jogo" deixando isso explícito.
- Citações doutrinárias: só paráfrases com referência — LE q. 886 (caridade), LE q. 674 (lei do trabalho).

## 3. Setores (lote local: x = largura, z = profundidade; frente em z = 0)

| Setor (`Mansao.Setor`) | Onde | O que tem | Voluntário (profissão vanilla) | Aceita |
|---|---|---|---|---|
| ACOLHIMENTO | oeste, z 3–13 | recepção, espera, atril com o livro da história, sala de atendimento fraterno | Atendente da portaria (cartógrafo) | — (conversa) |
| SAUDE | oeste, z 17–33 | recepção, consultórios, laboratório/dispensário | Voluntário da saúde (nitwit) | — (conversa) |
| CONVIVENCIA | oeste, z 37–49 | pérgola, mesas de jogos, toca-discos | Senhora da convivência (nitwit) | — (escutar; +1 por dia) |
| centro espírita | núcleo | salão de palestras com tribuna; Divaldo Franco (NPC da área npc), dirigente | — | — |
| ESCOLA | núcleo | 3 salas com lousa; evangelizadora | Educadora (bibliotecário) | papel, livro, livro e pena, pena, tinta |
| CRECHE | núcleo | caminhas e tapetes | Cuidadora da creche (pastor) | lã, tapetes |
| REFEITORIO | núcleo | cozinha e mesas | Voluntária da cozinha (açougueiro) | qualquer alimento |
| casas-lar | núcleo (4) + fundo (3) | camas, mesa, estante | Cuidadora do lar (pastor) | — (conversa) |
| OFICINAS | leste, z 3–15 | teares, bancadas, padaria-escola | Instrutor das oficinas (pedreiro) | linha, couro, lã, tábuas, argila |
| BIBLIOTECA | leste, z 19–31 | estantes, mesas de leitura | Bibliotecária | livros |
| COORDENACAO | leste, z 35–45 | mesas, arquivo | Coordenadora (cartógrafo) | — (mostra o mutirão) |
| DEPOSITO (ação social) | fundo | barris, fardos, mesa de montagem de cestas | Voluntário da ação social (fazendeiro) | alimentos — monta cesta com 4 tipos diferentes |
| MANUTENCAO | fundo (jardim) | jardim, composteira | Zelador (ferramenteiro) | tábuas, vidro, tijolos, concreto branco, farinha de osso, mudas, lanternas |
| quadra / parquinho | fundo | quadra com traves e arquibancada; parquinho | — | — |

Placas: cada setor tem placa encerada (4 linhas curtas). Teste: ≥ 15 placas.

## 4. Jogabilidade (sem "loja de recompensas")

- Voluntários não negociam: clique direito cancela o comércio e abre conversa (falas educativas rotativas) ou,
  com item útil na mão, recebe a ajuda (até 16 itens por vez).
- Montar cesta básica no depósito: 4 alimentos de tipos diferentes (organização). Repetir um tipo é recusado com
  explicação.
- Recompensa: nenhum item. A moralidade sobe +1 no máximo a cada 5 min por setor, dentro do teto diário de rotina
  (`Moralidade.ganhoRotina`).
- Multiplayer cooperativo: **mutirão semanal** coletivo (attachment do Level, `mutirao_mansao`), meta configurável
  (`meta_mutirao_semanal`, padrão 128). Ao concluir, todos os voluntários on-line são avisados e, se foram 2 ou mais,
  ganham +2 (rotina). Entregas de jogadores diferentes em até 2 min mostram a mensagem de "trabalho em equipe".
  A Coordenadora informa o progresso e o setor que mais precisa.
- Voluntários se afastaram? Quando há jogador na Mansão, eles voltam andando ao posto (sem teleporte).
- Fome: aldeão marcado como faminto continua sendo tratado pela caridade do núcleo (o evento deixa passar).

## 5. Limitações / validação visual pendente

- Os voluntários são aldeões vanilla (aparência por profissão); não há skins próprias.
- Validar no cliente: placas legíveis, livro do atril, orientação das camas, pérgola e quadra.
