# Mediunidade, percepção e aparência espiritual (área "mediunidade" — Fases 2 e 3 do Prompt V3)

Interpretação educativa e não oficial. As categorias abaixo são **escolhas de design inspiradas** em
*O Livro dos Médiuns* (LM), 2ª parte, caps. XIV–XVII — não uma reprodução completa da classificação de Kardec, que
descreve muitas variedades e lembra que elas se combinam. Nada é citado entre aspas: tudo é paráfrase com referência.

## 1. Princípios (V3 §8, §9)

- **Todos sentem, em algum grau, a influência dos Espíritos; chamam-se médiuns os que têm a faculdade ostensiva**
  (LM, cap. XIV, item 159 — paráfrase). Por isso, no jogo, quem não tem mediunidade ostensiva recebe as falas dos
  Espíritos como **pensamentos** ("Um bom pensamento lhe ocorre: ...") — a influência sobre os pensamentos é de todos
  (LE, q. 459) — e só o médium identifica quem fala.
- **Mediunidade não é prêmio moral nem prova de evolução**: não depende da moralidade (testado: moral 5 não apaga
  a faculdade) e não muda com ela.
- **Classe ≠ faculdade.** A classe "Médium" (núcleo, `ClasseEspiritual.MEDIUM`) é uma *função de trabalho*
  (estudo e serviço na reunião mediúnica). Ela **educa** a faculdade existente (+20 de desenvolvimento efetivo,
  `Mediunidade.BONUS_CLASSE_MEDIUM`), mas **não cria** vidência em quem não a tem — o exercício desenvolve, não
  inventa uma faculdade (LM, cap. XVII, formação dos médiuns). Um jogador pode ser da classe Médium sem vidência
  (trabalha pelo estudo, pela sustentação e pela psicografia contextual) e um vidente pode ser Doutrinador.
- **Gratuidade e discernimento**: toda voz ouvida pode ser leviana; a razão examina tudo (LM, caps. XX e XXIV).
- **Ausência de mediunidade não impede nada**: prece (tecla B, por área), estudo, caridade, Centro Espírita,
  resgates e o plano espiritual funcionam para todos.
- **No plano espiritual todos percebem**: desencarnado (Nosso Lar, Umbral) ou desdobrado no sono
  (`EM_VISITA_ASSISTIDA`) vê os Espíritos, pois está entre eles.

## 2. Faculdades (`mediunidade.Faculdade`)

| Faculdade | Referência (paráfrase) | Percebe | Não percebe | Alcance |
|---|---|---|---|---|
| Vidência | LM, cap. XIV, itens 167–171 (videntes) | vê Espíritos; nitidez cai na borda do alcance | não ouve; ver não diz se o Espírito é sério | 12 + desenv./5 (12–32) |
| Audiência | LM, cap. XIV, item 165 (audientes) | ouve vozes e sabe quem fala (lamento de sofredor, conselho de mentor, sussurro de obsessor) | não vê | 16–36 |
| Intuição | LM, cap. XV, itens 180 e 184 (intuitivos; pressentimentos) | ideias e pressentimentos; alerta "essa ideia não parece sua" diante de influência insistente | não vê nem ouve | 20–40 |
| Sensibilidade | LM, cap. XIV, item 164 (sensitivos ou impressionáveis) | sente a presença e sua natureza (serena/pesada); partículas difusas só para si | não identifica quem é | 14–34 |
| Psicografia | LM, cap. XV (escreventes) | mensagens escritas em contexto (caderno, reunião) — gancho para a área de itens | nada no dia a dia | contextual |
| Psicofonia | LM, cap. XIV, item 166 (falantes) | narrativa, só em reunião séria | — | não obtida no início |

Aquisição: perfil de nascimento + desenvolvimento lento (`Mediunidade.desenvolver`, teto de 3/dia; +1 a cada
5 min de percepção exercida). `Mediunidade.conceder` permite desbloqueio narrativo (ex.: psicofonia).
Riscos de interpretação: o jogo repete que impressão não é prova e que vozes podem ser levianas.

## 3. Perfil de nascimento (`PerfilMediunico`, V3 §8.3 e §9)

| Perfil | Faculdades | Peso no sorteio |
|---|---|---|
| Sem mediunidade ostensiva | — | 50 |
| Predisposição à vidência | Vidência | 14 |
| Predisposição à audiência | Audiência | 13 |
| Sensibilidade intuitiva | Intuição + Sensibilidade | 15 |
| Predisposição à psicografia | Psicografia + Intuição | 8 |

- ~10 s após entrar no mundo (enquanto não definido), o servidor oferece a **tela de perfil** (e um link no chat).
  Opções: **"Deixar a vida decidir" (recomendado)** — sorteio determinístico por `UUID do jogador ⊕ semente do mundo`
  (sair e entrar não muda nada) — ou escolha manual, apresentada como opção de estilo de jogo/acessibilidade.
- **Sem reroll**: o servidor aceita a escolha uma única vez (`Mediunidade.escolherPerfil`). Fechar a tela não decide;
  `/espiritismo_mediunidade perfil` reabre. Admin: `/espiritismo_mediunidade admin definir|limpar|desenvolvimento`.
- A tela explica que mediunidade é faculdade, não certificado de superioridade.

## 4. Percepção individual em multiplayer (V3 §8.4)

API (contrato do CONTRATO3): `Mediunidade.percebe(Player, Entity)` (vê?), `Mediunidade.percepcao(Player, Entity)`
(`NENHUMA | PRESSENTE | OUVE | VE`), `Mediunidade.faculdades(Player)`, `tem(...)`, `nitidez(...)`.

Regra (`Mediunidade.percepcao`, pura e testada): entidade que não é Espírito → vê; espectador/criativo → vê
(conveniência de construção); no plano espiritual → vê; Espírito em **manifestação ostensiva**
(`EspiritoEntity.definirManifesto(true)`, sincronizado) → todos veem; vidência no alcance → vê; audiência → ouve;
intuição/sensibilidade → pressente; senão nada.

Onde é aplicada:
- **Renderização** (`npc.client.EspiritoRenderer.shouldRender`): o Espírito só é desenhado — com sombra e nome — se o
  jogador local o percebe; alfa × nitidez.
- **Mira** (`EspiritoEntity.isPickable` no cliente): não há "caixa invisível" clicável para quem não vê.
- **Servidor autoritativo**: `EventosNpc.aoConversar` e `EspiritoEntity.mobInteract` ignoram quem não percebe;
  `EventosNpc.aoAtacar` cancela golpes em Espíritos não percebidos; as partículas do Espírito são enviadas só a quem o
  vê (`ServerLevel.sendParticles(ServerPlayer, ...)`). A entidade é única no servidor: colisão, dano e IA não mudam.
- **Falas** (`Falas.falarEspirito`): nome + fala para quem vê/ouve; pensamento para os demais; alerta de intuição.
- **Ambiente** (`EventosMediunidade`, a cada 2 s, só encarnados): audiência ouve o Espírito mais próximo que não o
  acompanha (recarga 15 s, som baixo só para ele); intuição/sensibilidade recebem impressão/pressentimento (recarga
  20 s) e partículas difusas deslocadas (não revelam a posição exata).
- Dados sincronizados **só com o dono** (`soDono`): faculdades, perfil, desenvolvimento. Outros jogadores não sabem
  quem é médium.

## 5. Aparência por estado (V3 §5)

`Aparencia.de(estado, moral, perturbação)` (pura), calculada no servidor a cada segundo
(`EventosMediunidade.atualizarAparencia`) e sincronizada com **todos** que veem o jogador (attachment
`aparencia_espiritual`, só o nível visual — nunca a moralidade).

| Nível | Quando | Efeito |
|---|---|---|
| NORMAL | encarnado (inclusive perturbado), desencarnando, reencarnando | nada (sem resíduos) |
| PERTURBADO | recém-desencarnado, Umbral perturbado, em resgate, pesadelo (moral ≤ 25), perturbação ≥ 50 | véu cinza 42% |
| EM_TRATAMENTO | acolhimento, tratamento | véu 28% |
| EM_RECUPERACAO | Umbral orientado; NL com moral < 60 ou perturbação > 25 | véu 14% |
| SERENO | NL/desdobramento, moral ≥ 60 e mente clara | brilho emissivo 10% |
| ELEVADO | moral ≥ 80 e perturbação ≤ 10 | brilho 20% + partículas raras |

Implementação (`mediunidade.client.CamadaAparencia`, adicionada via `EntityRenderersEvent.AddLayers` aos
renderizadores de jogador, largo e fino): **não altera a skin**; desenha por cima só os cubos internos (sem
chapéu/jaqueta/mangas, para não criar caixas onde a skin é transparente), inflados 0,035, com a textura branca
`textures/mediunidade/veu.png` tingida (cinza translúcido, ou branco quente emissivo pulsando suavemente).
Primeira pessoa: `RenderArmEvent` desenha o mesmo véu/brilho no braço (o braço original continua).
Acessibilidade (cliente, `config/espiritismo_visual.properties` ou `/espiritismo_visual`):
`aparencia completo|reduzido|desligado` (fator 1 / 0,5 / 0) e `particulas true|false`.

## 6. Proximidade respeitosa (V3 §6)

- Mentor e socorrista **caminham pelo chão** (gravidade e colisão ligadas; `flutua()` = false); obsessores,
  sofredores e zombeteiros continuam flutuando/atravessando.
- Aproximação calma (navegação, velocidade 0,55; 0,8 só se longe), **param a 3 blocos**
  (`DISTANCIA_RESPEITOSA`), olham com giro suave (10°/tick), **recuam** se a pessoa chega a menos de 1,8 bloco; não
  empurram (`isPushable` falso, `doPush` vazio).
- Socorrista de posto (permanente): oferece auxílio a quem `precisaDeCuidado` num raio de 10 blocos, sem abandonar o
  posto (casa num raio de 12; ignora quem está a mais de 16 da casa).
- Modos de IA (`EspiritoEntity.Modo`, §6.2): ACOLHENDO, OFERECENDO_AUXILIO, ACOMPANHANDO, CONVERSANDO, DESCANSANDO,
  EM_DESLOCAMENTO, EM_ATENDIMENTO, PATRULHANDO.
- Trabalhadores encarnados (`TrabalhadorEntity`): `AtencaoRespeitosaGoal` (param e olham quem chega a 3,5 blocos,
  recuam se muito perto) e não empurram jogadores.

## 7. Nomes sobre NPCs (V3 §18) — `npc.client.NomesNpc`

Nome na 1ª linha (cor discreta por categoria: histórico amarelo, benfeitor/literário azul-claro, trabalhador branco,
comum cinza) e função em itálico cinza na 2ª. Até 24 blocos (configurável 4–64), só com linha de visão (cache de 10
ticks) e sem atravessar paredes (`isDiscrete`). Só aparece se o jogador **percebe** a entidade. Sofredores e
obsessores **não** recebem placa (não se expõe a condição de ninguém). Moradores genéricos só com
`/espiritismo_visual nomes todos`; `nenhum` oculta tudo. Aplicado a trabalhadores ("Centro Espírita | Trabalhador";
Divaldo Franco: "Mansão do Caminho"), mentor/socorrista e moradores/personagens de Nosso Lar (`Perfil.nome` +
`TipoNpc.rotulo`). Texto vem de dados sincronizados (nome/perfil/tipo), igual para todos.

## 8. Testes (GameTest, `mediunidade.teste.TestesMediunidade`)

`med_estados_por_faixa`, `med_nosso_lar_exige_amparo`, `med_natureza_sem_vazamento`, `med_percepcao_por_faculdade`,
`med_percepcao_individual_entidade`, `med_perfil_sem_reroll`, `med_faculdade_sobrevive_estado`,
`med_sincroniza_so_com_dono`, `med_aparencia_por_estado`, `med_nomes_npc_regra`,
`med_socorrista_distancia_respeitosa`.

## 9. Fontes

- O Livro dos Médiuns, 2ª parte, cap. XIV (itens 159, 164–171), cap. XV, cap. XVII, cap. XX, cap. XXIV — numeração
  conferida no índice do cap. XIV em kardecpedia.com (edição de estudo), equivalente à FEB.
- O Livro dos Espíritos, q. 459 (influência dos Espíritos sobre os pensamentos) — paráfrase.
