# Narrativa e itens — Fase 7 do Prompt V3 (§17 e §19)

Interpretação educativa e **não oficial**. Tudo o que está aqui é conteúdo **original do jogo**: os personagens das
histórias são fictícios, as falas do mentor não são mensagens mediúnicas, e as referências doutrinárias aparecem como
paráfrase com indicação da obra (nunca como citação inventada). Código em
`espiritismo/narrativa/` (novo), com extensões em `biblioteca/` e `populacao/`.

Princípios seguidos em toda a fase:

- **Conteúdo integrado, não decorativo**: cada item abre uma tela, muda um estado ou participa de uma história/atividade.
- **Conhecimento ≠ moralidade** e **histórias ≠ moralidade**: escolhas narrativas mudam *confiança* e *desfecho*, nunca a barra.
- **Paciente não ajuda paciente** (`Estados.podeSocorrer`): quem ainda precisa de cuidado não assume o socorro de outro.
- **Sem castigo permanente** (§19.8): o pior desfecho abre uma conversa de reparação; nada fica trancado.
- **Sem amuletos** (§17.6): nenhum item "protege", "cura" ou dá poder.
- **Servidor decide** (§21.2): telas só mostram; toda ação é validada no servidor. Dados por jogador, sem ranking.

## 1. Itens (§17)

| Item (id) | Aparência | Receita | Função | Justificativa / fonte | Limitações | Tipo |
|---|---|---|---|---|---|---|
| **Diário de Jornada** (`diario_jornada`) | caderno azul com fita | livro + pena + corante azul | Abre o Diário (ver §2). Também `/diario` | §19.10 | só leitura, exceto as reflexões do jogador | funcional |
| **Mapa dos Caminhos** (`mapa_caminhos`) | pergaminho com a cidade circular | mapa vazio + pena | Tela com os pontos conhecidos e a posição do jogador; clicar num ponto marca o objetivo (seta do HUD). Nosso Lar: locais de `ColoniaApi.local` + moradores de história já conhecidos; mundo normal: Centro do tutorial + Centros/locais especiais que o mapa localizou e **guardou** (cresce com a exploração); Umbral: Posto de Socorro. Também `/mapa` | §17.4 (mapa de Nosso Lar, dos centros e dos postos) | não teleporta; a busca de estruturas tem recarga de 30 s e raio menor que o da bússola; guarda até 24 lugares | funcional |
| **Fichário de Perguntas e Respostas** (`fichario_perguntas`) | caixa de fichas | 3 papéis + tábua | Tira uma ficha: pergunta de múltipla escolha ainda não acertada (dos quizzes das obras e trilhas), com opções clicáveis. Acerto = conhecimento (uma vez); erro não tira nada; sempre mostra explicação e referência | §17.1; o método de perguntas e respostas de *O Livro dos Espíritos* | usa só perguntas já catalogadas | educativo |
| **Marcador de Página** (`marcador_pagina`) | fita de papel com franja | papel + linha + corante vermelho | Abre a Biblioteca direto na obra em que o jogador parou | §17.1 | precisa de um marcador já posto na Biblioteca | funcional |
| **Cartão de Acolhimento** (`cartao_acolhimento`) | cartão com coração verde-água | papel + corante verde; também é presente de Dalva | "Rede de acolhimento" (§19.1): diz qual serviço é indicado para o **estado** do jogador (recepção, repouso/atendimento, orientação, estudo, trabalho voluntário) e, em Nosso Lar, marca o caminho | §17.3, §19.1; Nosso Lar caps. 4–8 (obra mediúnica) | não é passe nem pagamento (dito no texto) | funcional |
| **Manta de Repouso** (`manta_repouso`) | manta azul dobrada | 6 lãs (2×3) | Segurar o uso por 4 s = descansar: alivia 6 de perturbação (recarga 1 min). Clicar num morador em recuperação: cobri-lo (exige `podeSocorrer`; ganho de rotina dentro do teto diário). Abre uma resposta na história de Cássio | §17.3 | o texto diz que o que acalma é o descanso, não a manta | funcional |
| **Livro de Mensagens de Consolo** (`livro_consolo`) | livro verde com sol nascente | livro + flor pequena | Lê uma de 8 mensagens originais (paráfrases com referência: LE q. 149–153, 489–495, 934–936; ESE caps. III, V, X, XXVII; CI 1ª parte cap. VII); pequeno alívio de perturbação (recarga). Ler para um morador em recuperação (exige `podeSocorrer`). Abre uma resposta na história de Horácio | §17.3 | mensagens são do jogo, não citações | educativo/funcional |
| **Violão** (`violao`) | violão em diagonal | tábuas + linha + graveto | Toca o tema da *Ode à Alegria* (Beethoven, 1824 — domínio público); moradores próximos param para ouvir; durante a atividade de música da agenda, registra a contribuição do jogador | §17.5 (instrumentos, partituras de domínio público); Nosso Lar cap. 45 | sem efeito "mágico": só um pequeno alívio de perturbação com recarga | arte/convivência |
| **Lanterna de Sinalização de Socorro** (`sinalizador_socorro`) | lanterna de mão | pepitas de ferro + vidraças + tocha | No Umbral: pede ajuda pelo fluxo normal de resgate (`Resgates.pedirAjuda`, com consentimento) e avisa, com a direção, os outros jogadores em condição de socorrer — base das **equipes de resgate cooperativas** (§19.9) | §17.3 (sinalizador para equipes de socorro) | fora do Umbral só explica para que serve; recarga 30 s | funcional/cooperativo |
| **Quadro de Avisos** (`quadro_avisos`, bloco) | cavalete com papéis | tábuas + papel + gravetos | Clicar mostra a agenda do dia (o que acontece agora, o que o jogador já fez) | §17.1 (quadro de palestras), §19.5 | em Nosso Lar o jogador não coloca blocos: ver gancho no INTEGRACAO.md | funcional |
| **Caixa de Doações** (`caixa_doacoes`, bloco) | caixote com coração e fenda | tábuas + laje de madeira | Recebe sopa fraterna, agasalho e cesta básica (itens que já existiam). As doações de **todos** somam numa campanha do servidor (meta 12); ao concluir, todos os participantes são avisados e outra começa. Sem nomes, sem ranking | §17.2, §19.9; ESE cap. XIII (caridade discreta) | a moralidade segue a regra de "caridade oculta" que já existia, com recarga | funcional/cooperativo |

Itens de caridade que já existiam (`sopa_fraterna`, `agasalho`, `cesta_basica`) ganharam uso novo: caixa de doações e
respostas nas histórias de Tomé e Dalva. Receitas novas também para `catalogo_biblioteca` e `estante_espirita`.

Não implementados de propósito: bilhete de aeróbus (o transporte é da área "colonia"), atlas de mundos e quadros
históricos (decorativos, sem gameplay), qualquer coisa que parecesse amuleto.

Texturas: `arte_fonte/narrativa_texturas.py` (grades de 16×16 com paleta; gera preview). JSON: `arte_fonte/narrativa_json.py`.
Skins dos 6 moradores: `arte_fonte/populacao_texturas.py`.

## 2. Diário de Jornada (§19.10)

`Diario.montar(player)` devolve 9 páginas montadas **no servidor** a partir de dados que já existiam:

| Página | De onde vêm os dados |
|---|---|
| Jornada | estado atual (`Estados`), etapa do tutorial (`Jornada`), jornada do recém-chegado e missões de Amélie (`PopulacaoApi`), histórias em andamento |
| Descobertas | conquistas `jornada/*` concedidas (título e descrição lidos do próprio advancement) + lugares anotados pelo mapa |
| Personagens | memória da população (`conheceu:<perfil>`), com papel, local, tipo (livro/histórico/jogo), fonte e o vínculo em palavras |
| Estudos | `ProgressoBiblioteca`: obras e seções lidas, notas pessoais, módulos de trilha, conhecimento |
| Estados vividos | registrados pelo gancho `Estados.AO_MUDAR`, com uma linha explicativa por estado |
| Histórias | as seis histórias: tema, referência, lembrança do desfecho, se há conversa a retomar |
| Comunidade | atividades da agenda já vividas, participações em campanha |
| Mentor | orientações recebidas (pergunta, caminho, referência) + botão "Pedir orientação" |
| Reflexões | até 24 anotações do próprio jogador (140 caracteres; texto limpo no servidor) |

Privado: os dados ficam no attachment `narrativa_dados` do jogador (copiado na morte, não sincronizado com ninguém) e a
tela diz explicitamente que não há pontuação de virtude nem comparação.

## 3. Histórias pessoais (§19.2 e §19.8)

Seis moradores **fixos** (um de cada por nível, como os personagens do livro, mas da categoria "criado para o jogo").
Cada história: 3 etapas em cadeia, 3–4 respostas por etapa, 3 desfechos e uma conversa de reparação.

| História (id) | Morador | Onde | Tema | Referência | Assistência? |
|---|---|---|---|---|---|
| O relógio parado (`relogio_parado`) | Seu Horácio, relojoeiro | Hospital | não aceitar o desencarne | LE q. 163–165 | sim |
| A janela acesa (`janela_acesa`) | Marina | Auxílio | saudade da família | LE q. 934–936; ESE cap. V, item 21 | sim |
| De braços cruzados (`bracos_cruzados`) | Tomé | Portão de chegada | recusar ajuda por medo; livre-arbítrio | LE q. 843–850; ESE cap. XXVI | sim |
| A pressa de curar (`pressa_de_curar`) | Cássio, aprendiz de enfermagem | Regeneração | respeitar o tempo do outro | ESE cap. IX, item 7 | não |
| O que eu vi e o que eu concluí (`duas_colunas`) | Olavo, ex-médium | Esclarecimento | percepção × interpretação | LM caps. XX (item 230) e XXIV; ESE Introdução, II | não |
| Linha e agulha (`linha_e_agulha`) | Dalva, costureira | Oficinas (Comunicação) | a caridade como recomeço | CI 1ª parte cap. VII; ESE caps. XIII e XV | não |

Como funciona:

- Conversar com o morador mostra a fala e as respostas como linhas clicáveis (`/historia escolher <id> <etapa> <opção>`;
  o servidor confere etapa, requisito, proximidade de 8 blocos e o estado do jogador).
- Cada resposta soma ou tira **confiança** (−2 a +3). Em geral: perguntar e esperar aproxima; apressar, mentir para
  consolar, prometer o que não se pode ou acusar afasta. Não há resposta "premiada" com moralidade.
- Entre etapas há requisitos que ligam os sistemas: tempo (2 min — "respeitar o tempo"), **participar da Prece do
  crepúsculo** (Marina), **ler O Livro dos Médiuns** (Olavo), trazer um **agasalho** (Dalva; nunca obrigatório — esperar também serve).
- Itens abrem respostas extras: sopa fraterna (Tomé), livro de consolo (Horácio), manta (Cássio), agasalho (Dalva).
- Uma resposta só aparece para quem **está em cuidado** (Cássio): o jogador-paciente ensina o enfermeiro apressado.
- Desfechos: confiança ≥ 4 (o morador dá o passo por conta própria), ≥ 0 (segue no seu tempo), < 0 (fecha-se). O
  desfecho muda as falas posteriores do morador, a lembrança no Diário e as orientações do mentor.
- **Reparação**: meio dia de jogo depois do desfecho difícil, o morador reabre a conversa; uma resposta humilde leva ao
  desfecho intermediário. Uma resposta dura só adia — pode-se tentar de novo.
- **Paciente não ajuda paciente**: nas três histórias de assistência, quem não `podeSocorrer` ouve a mensagem
  respeitosa padrão e a história espera por ele (o morador continua conversando normalmente).

Conquistas: `historia_primeira`, `historias_todas`, `historia_reparacao` (nenhuma exige o "melhor" desfecho).

## 4. Agenda comunitária (§19.5)

Relógio do Overworld (0 = 6h). Locais = pontos da colônia.

| Horário | Atividade (id) | Local | Participar dá |
|---|---|---|---|
| 6h30–8h30 | Recepção dos recém-chegados (`recepcao`) | Portão de chegada | registro; ganho de rotina (teto diário) |
| 9h00–11h00 | Estudo em grupo (`estudo`) — tema do dia roda pela trilha Fundamentos | Escola | o **módulo da trilha** fica estudado (conhecimento) |
| 11h30–13h30 | Mutirão nos jardins (`jardins`) | Bosque | registro; ganho de rotina |
| 14h00–15h30 | Distribuição de refeições (`refeicao`) | Auxílio | registro; ganho de rotina |
| 16h00–17h48 | Palestra (`palestra`) — tema do dia das palestras já existentes (obras básicas em paráfrase) | Esclarecimento | registro |
| 18h00–19h12 | Prece do crepúsculo (`prece_crepusculo`) — inspirada em Nosso Lar cap. 3 | Praça | registro; requisito da história de Marina |
| 19h48–21h48 | Música (`musica`) — inspirada em Nosso Lar cap. 45 | Elevação | registro; tocar o violão ali conta à parte |

- **Anúncio**: uma linha no chat quando a atividade começa (uma vez por dia por atividade, só em Nosso Lar), com o local
  e a direção. `/agenda avisos` liga/desliga. `/agenda` ou o Quadro de Avisos mostram a programação.
- **Participação**: ficar a até 16 blocos do local; a cada 10 s o jogador ouve a fala seguinte; depois da última (~50 s),
  a participação é registrada (uma vez por dia por atividade). Sair no meio não tem penalidade.
- **Moradores**: um em cada três genéricos caminha até a atividade (pacientes, recém-chegados e personagens nomeados
  ficam onde estão) — `RotinaGoal` consulta `Agenda.zonaParaMorador`.
- Conquistas: `agenda_primeira`, `agenda_completa` (as 7), `agenda_juntos` (com outro jogador presente), `musica_partilhada`.

## 5. Mentoria (§19.7)

O mentor é o "Espírito protetor" de LE q. 489–521, sem nome próprio. 16 orientações contextuais, cada uma com
**pergunta + caminho + referência**, dadas **uma única vez** quando a situação as torna oportunas (estado espiritual,
dimensão, moralidade, estudo, histórias, tempo de jogo). Para o encarnado aparecem como "(uma intuição serena)"; para o
desencarnado, como `<Mentor>`.

Regras contra o "quest giver repetitivo": por conta própria fala no máximo a cada 10 min, ou 2 min depois de um marco
(mudança de estado, início/fim de história); `/mentor silencio` cala as falas espontâneas; `/mentor` (ou o botão do
Diário) pede orientação — a pendente ou, se não houver, uma de 6 perguntas de reflexão (com recarga de 20 s). Nenhuma
orientação é ordem e ignorá-las não tem consequência. Tudo fica guardado na página "Mentor" do Diário.

## 6. Biblioteca interativa (§19.6)

Já existia busca de texto nas obras. Novo: aba **Temas** (`/biblioteca tema [consulta]`, `BibliotecaApi.abrirTema`,
classe `biblioteca.Temas`): 16 temas prontos (reencarnação, mediunidade, caridade, causa e efeito, pluralidade dos
mundos, sono e emancipação da alma, morte, prece, perispírito, obsessão, livre-arbítrio, progresso, perdão, Deus e as
leis morais, vida no mundo espiritual, trabalho) e busca livre, **cruzando glossário + trilhas + seções das obras** numa
lista só, cada resultado abrindo o seu lugar. Ignora acentos e maiúsculas. Não cria texto novo: aponta para o catálogo.

## 7. Cooperação multiplayer (§19.9)

- **Campanha fraterna** nas Caixas de Doações (todos somam; resultado coletivo; sem nomes).
- **Agenda em grupo**: participar com outro jogador presente (conquista `agenda_juntos`).
- **Sinal de socorro** no Umbral: avisa quem pode socorrer, com a direção — todos contribuem, qualquer que seja a
  percepção mediúnica de cada um.

## 8. Comandos (todos sem permissão especial)

`/diario` · `/mapa` · `/agenda` · `/agenda avisos` · `/mentor` · `/mentor silencio` · `/biblioteca tema [consulta]` ·
`/historia escolher …` e `/fichario responder …` (usados pelas linhas clicáveis).

## 9. Persistência

- `narrativa_dados` (jogador, copiado na morte): marcas, valores, reflexões, orientações. Codec versionado (`versao`).
- `narrativa_campanha` (nível Overworld): total, número da campanha, participantes da campanha em curso (apagados ao concluir).
- Presença em atividade da agenda não é salva (recomeça se o jogador sair) — de propósito.

## 10. Fontes conferidas nesta fase

- Capítulos de *Nosso Lar* (3 "A oração coletiva", 9, 23 "Saber ouvir", 45 "No campo da música"): índice da edição em
  espanhol *Nuestro Hogar* (mesma obra), <https://cdn.cursoespirita.com/wp-content/uploads/Nuestro-Hogar.pdf>.
- LE q. 489–521 (anjos guardiães, Espíritos protetores) e q. 934–936 (perda dos entes queridos): confirmadas por busca
  (Kardecpedia e comentários). Demais referências (LE q. 163–165, 674, 843, 886, 919; LM caps. XX/230, XXIII, XXIV; ESE
  caps. III, V, VII, IX, X, XIII, XV, XVII, XXVI, XXVII; CI 1ª parte cap. VII) são as mesmas já usadas no catálogo e no
  glossário do mod.
- Música: *Ode à Alegria*, Beethoven, 9ª Sinfonia (1824) — domínio público; só as notas do tema, tocadas com som vanilla.
- Nenhum texto de obra protegida foi reproduzido.
