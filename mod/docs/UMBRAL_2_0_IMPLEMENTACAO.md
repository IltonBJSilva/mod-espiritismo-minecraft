# Umbral 2.0 — Implementação da região-piloto (Vale dos Suicidas)

Agente **umbral2** (Prompt V3 §26–27). Especificação de conteúdo: `UMBRAL_2_0_FONTES_E_FIDELIDADE.md`,
`UMBRAL_2_0_MAPA_E_REGIOES.md`, `UMBRAL_2_0_GAMEPLAY_E_NECESSIDADES.md`, `UMBRAL_2_0_NPCS_E_RESGATE.md` e
`UMBRAL_2_0_TESTES.md`. Seguindo §27, **só a primeira região foi implementada** (o Vale), junto com o sistema base
que as próximas vão usar. Código: pacote `net.mcreator.modespiritismominecraft.espiritismo.umbral2`.

Classificação usada abaixo: **[A]** Kardec · **[B]** obra mediúnica · **[D←B]** adaptação fundamentada ·
**[D]** criação do jogo.

## 1. Sistema de regiões (`Regiao`, `Regioes`, `LayoutVale`)

- `Regiao` é um enum com os parâmetros de risco de cada região, como pede §26.5: visibilidade, navegação,
  perturbação por minuto, máximo de entidades, distância até o auxílio, risco narrativo, frio, multiplicadores e a
  classificação da fonte. Os valores vêm do MAPA §5. As regiões R2, R3 e R4 estão declaradas, mas com
  `implementada=false`; ainda não são colocadas no mundo.
- `LayoutVale.planejar(seed)` gera uma geometria determinística. O Vale é uma elipse de 88×60 blocos e 16 de
  profundidade, a 760–840 blocos da origem, no setor de cerca de 70°. A entrada pelo Desfiladeiro fica do lado do
  Posto Central. A Trilha dos Lírios sobe até o Mirante da Legião, do lado de fora. A Colônia de Recuperação fica
  em área própria, cerca de 300 blocos além do Vale.
- `Regioes.regiaoEm(...)` resolve a região pela posição: CAMPOS (r ≤ 150), CHARCOS (o Umbral comum), DESFILADEIRO,
  VALE, MIRANTE e COLONIA. A região atual vai num attachment sincronizado (`umb2_regiao`), que o HUD e o menu de
  pausa leem. A identidade visual vem de dois biomas novos, `umbral_vale` (névoa a 24 blocos, cinzas, sem música)
  e `umbral_colonia` (claro, névoa branca). Eles são pintados chunk a chunk no fim de cada obra, como faz o
  `/fillbiome`.
- `Regioes.risco(...)` calcula o risco efetivo de 0 a 5 conforme o GAMEPLAY §3. **A moralidade não entra na
  conta.**
- Rotas: a **Trilha das Lanternas Azuis** tem postes com lanterna azul a cada 48 blocos, da faixa 0 até o topo do
  Desfiladeiro, com placa no primeiro poste. Eles só são colocados em chunks já carregados. `/espiritismo_vale rota`
  aponta a seta para o topo do Desfiladeiro.

## 2. Necessidades espirituais subjetivas (`Necessidades`, `client/HudNecessidades`)

- Quatro valores no jogador: sede, fome, frio e cansaço. São guardados em milésimos, persistem, são sincronizados
  só com o dono e sobrevivem à morte. Ficam separados da fome vanilla, que é congelada no Umbral.
- **Nunca matam.** Não existe nenhum código de dano. Cada valor trava num piso de desconforto: 85/85/80/90.
- As taxas por minuto são as do GAMEPLAY §2.1. A moralidade só muda a velocidade (×0,8 a ×1,2). A prece reduz sede
  e fome à metade por 60 s; o gancho é `npc.Prece.AO_ORAR`. Parar alivia o cansaço, e agachar parado ("sentar")
  alivia mais.
- Efeitos: lentidão leve, de −10% a −15%, aplicada por modificador de atributo e sem ícone de poção. Há falas
  internas discretas e **no máximo 2 efeitos ao mesmo tempo**, por prioridade (exaustão > perturbação > frio >
  sede > fome). Tudo respeita a acessibilidade `efeitos_perturbacao`: no modo reduzido a lentidão cai pela metade
  e no desligado não há lentidão.
- Recuperação por acolhimento, **gradual**:

  | Onde | Efeito |
  |---|---|
  | Postos, Mirante e Colônia | As taxas param e há recuperação natural de 1/min (3/min na Colônia) |
  | Água do Mirante | −40 ao longo de 20 s |
  | Leito do Mirante | Cansaço −100 em 60 s |
  | Banho, caldo, lareira e leito do hospital | Ver a seção 5 |
  | Fonte Turva | −15, sem descer abaixo de 40, recarga de 3 min |

  Água fluidificada só acelera ×1,5 uma recuperação já em curso. Comida comum não faz nada.
- HUD contextual no canto superior direito. Abaixo de 40 não aparece nada. A partir de 40 aparece um ícone 9×9 em
  cor neutra, e a partir de 70 o número. A opção `hud_sempre_visivel` mostra tudo. Sem tela vermelha e sem tremor.

## 3. Região-piloto: Vale dos Suicidas (`ValeSombras`, `PlanoVale`, `Caravana`)

**Nome visível:** "Vale dos Suicidas" (decisão do autor do mod em 22/11/2026; antes, "Vale das Sombras"). É o nome
usado na própria obra (*Memórias de um Suicida*). Cuidados mantidos: o jogador nunca é chamado de suicida (entra como
aprendiz da caravana de socorro); o painel de estudo diz que o nome vem da obra e que a obra não é regra universal
(LE q. 957: não há pena fixa); aviso CVV 188 / SAMU 192 antes de entrar; a região pode ser ocultada. Identificadores
internos (`ValeSombras`, `umbral_vale`) não mudaram, para não afetar mundos salvos.

| Elemento | Classe |
|---|---|
| Vale fundo, paredões de tufo e basalto, chão de lama escura | [B] Memórias I |
| Cavernas nas encostas: "refúgios numerados" (Ref. 36 · Via 48 etc.) | [D←B] Memórias II |
| Praça do Embarque | [B] Memórias II |
| Fonte Turva (alívio pequeno) | [D←B] Nosso Lar 2 |
| Pedra da Prece | [D] |
| Trilha dos Lírios e Mirante da Legião (farol azul constante, leito, água, painel; saída garantida) | [D←B] |
| Caravana: sino e voz 60 s antes; carros/cavalos brancos; cruz azul-celeste; ciclo de 12 min, 3 min na praça | [D←B] Memórias I–II |
| Presenças que dizem "não há saída", sem combate; somem com a caravana | [D←B] Memórias I, **sem os abusos** |
| Enxurrada rara (empurra para a encosta, não afoga, com aviso 6 s antes) | [D←B] Memórias I |

**O que fica de fora** (tabela FONTES §4.5), verificado no código e no teste `umb2_aviso_presente`:

- Rótulos condenatórios: "condenados", "réprobos", "Colônia Correcional".
- Qualquer meio, ferimento, corpo ou decomposição.
- Os abusos de obsessores e os lanceiros.
- A ideia de duração fixa.
- A separação por gênero.

Os textos sensíveis estão todos em `TextosVale`. Os diálogos são originais do jogo. Os personagens das obras não
falam.

**O jogador nunca é declarado suicida.** Ele entra de dois jeitos:

- como **aprendiz da caravana**: o batedor no topo do Desfiladeiro oferece a missão "Aprendiz da caravana";
- **pela borda, por desorientação**, seguindo a trilha.

**Aviso obrigatório:**

- Na primeira descida aparece uma tela com o texto do FONTES §7.2 e três botões: Continuar, Prefiro não ir e
  Ocultar esta região. Os mesmos botões também vão para o chat.
- Enquanto o aviso não for aceito, o Desfiladeiro empurra o jogador de volta de forma gentil, sem dano.
- A linha do CVV (188, 24 h, gratuito, chat em cvv.org.br) e do SAMU 192 também aparece:
  - no painel;
  - no diário (tecla J ou `/espiritismo_vale diario`, seção "Cuidado com você");
  - no menu de pausa enquanto o jogador estiver no Vale.
- Opção de servidor: `vale_habilitado`, no arquivo `config/espiritismo_umbral2_servidor.properties` ou pelo comando
  `/espiritismo_vale habilitado`. Com `false`, o Vale não é construído, nada o oferece, a região conta como Umbral
  comum e nada quebra.
- Opção de cliente: `ocultar_vale`, no arquivo `config/espiritismo_umbral2_cliente.properties` ou pelo comando
  `/espiritismo_necessidades vale ocultar`. O servidor respeita a escolha.

**Ciclo completo:**

1. **Entrada:** aviso.
2. **Exploração:** refúgios, trilhas e ecos.
3. **Necessidade:** frio ×1,5 e sede ×1,3.
4. **Perigo sem combate:** labirinto, presenças, enxurrada, perturbação ambiental de +1 a cada 30 s com teto
   de 85.
5. **Auxílio:** "Sentar ao lado" de um assistido por 20 s (sair não tem penalidade), a caravana com consentimento
   e o Mirante. Se o jogador fica mais de 8 min sem passar pelo Mirante, a seta aponta para ele.
6. **Atendimento:** na Colônia.
7. **Saída:** Mirante, `/espiritismo_vale sair`, alta do hospital.

**Recusa e anti-softlock:**

- A recusa da caravana é registrada, sem teleporte e sem perda de moralidade. A caravana volta no ciclo seguinte e
  a seta aponta o Mirante.
- Quem fica cercado por 30 s é levado ao Mirante por uma equipe.
- Quem morre no Vale desperta no Mirante.
- Quem sai do jogo no meio da transição chega à Colônia ao voltar (chão firme imediato).
- As entidades da caravana são temporárias. Se forem carregadas do disco sem caravana presente, somem.

**População controlada:**

- Até 8 assistidos, um por refúgio, nomeados "Assistido", "Irmão em repouso" etc. e sem ferimentos.
- Até 3 presenças.
- Um batedor no topo e um vigia no Mirante.
- Na Colônia: recepção, médico, enfermeiro e dois convalescentes.
- Quem foi acompanhado embarca. Os outros "ainda dormem; virão por eles" (texto FONTES §4.5).

## 4. Construção incremental (`ObrasUmbral2`, `PlanoVale`, `PlanoHospital`)

- O motor executa listas determinísticas de operações: SET, COLUNA, PLACA e BIOMA.
- São no máximo **768 blocos por tick**, e só em chunks já carregados. Se o chunk não está carregado, a obra pausa
  sem gerar nada.
- O progresso fica salvo no Level (`umb2_mundo`) e é retomado após reinício.
- As flags de colocação não disparam quebra em cascata. O suporte é colocado antes das plantas (lírios no musgo e
  na grama, roseiras).
- Tamanhos: o Vale custa cerca de 210 mil blocos (≈ 14 s); a Colônia, cerca de 130 mil (≈ 9 s).

## 5. Colônia de Recuperação / hospital inspirado no Hospital Maria de Nazaré (`PlanoHospital`, `Hospital`)

O hospital usa só o que a obra descreve [B, Memórias 1ª parte cap. III]:

- planície branca;
- muralha com seis torres, sendo a maior a Torre de Vigia;
- recepção com uma única pergunta, "como você se sente agora?", **sem pergunta sobre causa ou meio**;
- placas da bifurcação: Psiquiátrico à direita, Isolamento à esquerda (os dois **só como fachada**), Hospital ao
  centro, com placa "inspirado na obra";
- hospital sem muralha, com cercas vivas de azaleia, lírios, rosas, tanque e cascata;
- arcadas e colunas;
- galeria de vidro com molduras azuis;
- **10 leitos**, lareira, quadro luminoso, banho e caldo.

**Simplificações [D]:** sem fosso nem ponte levadiça, e sem separação por gênero. O nome visível na entrada é
"Colônia de Recuperação".

**Fluxo do paciente:**

1. Recepção.
2. Banho: frio e cansaço caem aos poucos.
3. Caldo: fome −40 em 30 s e sede −40 em 20 s; a fala lembra "a mesa de casa".
4. Lareira: frio a 0 em 20 s.
5. Leito: sono reparador, perturbação −30, frio a 0.
6. Conversa: com o médico (fala parafraseada, marcada como original) ou com um convalescente; perturbação −10.

Um "dia" é um sono mais uma conversa. Depois de **3 dias**, a alta oferece três caminhos:

- **Ficar e ajudar** e **voltar acompanhado a um posto** estão sempre abertos, **sem exigência de moralidade**.
- **Nosso Lar** segue o critério já existente de `Planos.saidaAssistidaLiberada`.

Quem sai andando da Colônia recebe alta sem ser preso. O aprendiz (quem pode socorrer) não vira paciente: entrega
o assistido e recebe a reflexão final, o painel e o CVV.

## 6. Conteúdo educativo (§26.10)

Os painéis têm 4 blocos: Inspiração, Nesta obra, No jogo e Para refletir, mais o CVV. Ficam no atril do topo do
Desfiladeiro, no Mirante e na Colônia. Cada região tem a sua `fonte` classificada ([B], [D←B], [D]), que aparece no
`/espiritismo_vale info`.

## 7. Comandos

- **Jogador:** `/espiritismo_vale` com `aviso`, `painel`, `diario`, `sair [posto]`, `embarcar`, `recusar`,
  `missao [aceitar|recusar]`, `alta aprendiz|posto|nosso_lar`, `ocultar`, `rota`, `info`.
- **Administrador:** `/espiritismo_vale` com `habilitado`, `necessidade <tipo> <0-100>`,
  `ir entrada|vale|mirante|colonia`, `caravana`.
- **Cliente:** `/espiritismo_necessidades` com `hud sempre|contextual`, `vale ocultar|mostrar` e `diario`.

## 8. Testes (GameTest)

São 10 testes `umb2_*`, cobrindo os cenários do doc de testes:

| Teste | Cenários |
|---|---|
| Necessidades não matam | N1 (30 min no pior caso, sem dano, no piso; máximo de 2 efeitos) |
| Moral só muda a velocidade | N4, N3 |
| Recuperação gradual | N5, N6, N9 |
| Hospital | C4, C5 |
| Recusa e reaceitação da caravana | R6, R9, P7 (ciclo, recusa sem teleporte e sem perda, partida e volta, embarque e chegada em tratamento) |
| Sem softlock | P3, P4, R7 |
| Aviso presente | C1, E1, E4 (CVV 188 / SAMU 192; varredura de termos proibidos; "suicida" só na referência bibliográfica) |
| Opção desabilita a região | C7, C8 |
| Regiões e risco | G1 |
| Construção incremental retomável | Miniatura do Vale no alto do próprio teste, mais checagem do plano real e do hospital (10 leitos etc.) |

Os cenários MAN e REV do doc de testes continuam manuais: N7, N8, P8, P9, C2, E2, E3, E5, E6, E7 e E8.

## 9. Pendências conhecidas

- Validação visual no cliente (`runClient` não é usado aqui):
  - aparência do Vale, do Mirante e da Colônia;
  - ícones do HUD;
  - tela de aviso;
  - persianas do comboio;
  - legibilidade das placas.
- Os títulos de capítulo em português ainda precisam ser conferidos na edição da FEB (FONTES §0.2).
- As regiões R2, R3 e R4 e o Abrigo Transitório ficam para as próximas rodadas, depois da validação deste piloto.
- A caravana fica parada na praça. Não há trajeto animado.
- O "socorrista desce até o refúgio" foi simplificado para uma mensagem e o embarque direto.
- O relógio não foi escondido. Por enquanto só não há ciclo de dia.
