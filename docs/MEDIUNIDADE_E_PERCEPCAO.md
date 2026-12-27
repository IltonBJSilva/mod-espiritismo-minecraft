# Mediunidade, percepção e aparência espiritual (área "mediunidade" — Fases 2 e 3 do Prompt V3)

Interpretação educativa e não oficial. As categorias abaixo são **escolhas de design inspiradas** em
*O Livro dos Médiuns* (LM), 2ª parte, caps. XIV–XVII — não uma reprodução completa da classificação de Kardec, que
descreve muitas variedades e lembra que elas se combinam. Nada é citado entre aspas: tudo é paráfrase com referência.

## 1. Princípios (V3 §8, §9)

- **Quem não é médium ostensivo não percebe Espírito nenhum**: não vê, não ouve, não sente e não fica sabendo que há
  alguém por perto (LM, cap. XIV, item 159: chamam-se médiuns os que têm a faculdade patente — paráfrase). Vale também
  no criativo e no espectador.
- **A influência existe, mas parece ideia própria** (LE, q. 459, 461 e 466 — paráfrase). O personagem tem pensamentos
  comuns, em primeira pessoa, haja ou não Espírito por perto (`Pensamentos`); a influência só inclina o próximo.
  A pessoa segue ou não, e a escolha pesa.
- **Um tipo não dá os outros**: vidente vê e não ouve; audiente ouve e não vê; sensitivo só sente; escrevente e falante
  não percebem nada no dia a dia.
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
| Vidência | LM, cap. XIV, itens 167–171 (videntes) | figura e gestos; nitidez cai na borda do alcance | não ouve, nem sabe o nome | 12 + desenv./5 |
| Audiência | LM, cap. XIV, item 165 (audientes) | "Uma voz: ..."; agachar em silêncio conversa com ela (raio 7) | não vê; julga quem fala pelo que diz | base 16 |
| Sensibilidade | LM, cap. XIV, item 164 (sensitivos) | "há alguém aqui", com impressão suave ou angustiosa | não sabe quem é nem onde está | base 14 |
| Intuição | LM, cap. XV, itens 180 e 184 | pensamentos mais frequentes, sentidos como seus | não denuncia Espírito nenhum | sem alcance |
| Psicografia | LM, cap. XV (escreventes) | mensagens escritas em estudo ou reunião | nada no dia a dia | contextual |
| Psicofonia | LM, cap. XIV, item 166 (falantes) | empresta a voz, só em reunião séria | nada no dia a dia | contextual |

Aquisição: perfil de nascimento + desenvolvimento lento (`Mediunidade.desenvolver`, teto de 3/dia; +1 a cada
5 min de percepção exercida). `Mediunidade.conceder` permite desbloqueio narrativo (ex.: psicofonia).
Riscos de interpretação: o jogo repete que impressão não é prova e que vozes podem ser levianas.

## 3. Perfil de nascimento (`PerfilMediunico`, V3 §8.3 e §9)

| Perfil | Faculdades | Peso no sorteio |
|---|---|---|
| Sem mediunidade ostensiva | — | 50 |
| Predisposição à vidência | Vidência | 12 |
| Predisposição à audiência | Audiência | 11 |
| Sensibilidade | Intuição + Sensibilidade | 13 |
| Predisposição à psicografia | Psicografia | 7 |
| Predisposição à psicofonia | Psicofonia | 7 |

- ~10 s após entrar no mundo (enquanto não definido), o servidor oferece a **tela de perfil** (e um link no chat).
  Opções: **"Deixar a vida decidir" (recomendado)** — sorteio determinístico por `UUID do jogador ⊕ semente do mundo`
  (sair e entrar não muda nada) — ou escolha manual, apresentada como opção de estilo de jogo/acessibilidade.
- **Sem reroll**: o servidor aceita a escolha uma única vez (`Mediunidade.escolherPerfil`). Fechar a tela não decide;
  `/espiritismo_mediunidade perfil` reabre. Admin: `/espiritismo_mediunidade admin definir|limpar|desenvolvimento`.
- A tela diz, em linguagem simples, o que cada perfil percebe e o que não percebe, e onde Kardec trata do assunto.
  Depois da escolha, o mesmo comando a abre como ajuda.

## 4. Percepção individual em multiplayer (V3 §8.4)

API: `Mediunidade.ve`, `ouve` e `sente` (`Player`, `Entity`) respondem a cada sentido em separado. `percebe` é o mesmo que
ver; `percepcao` devolve só o nível mais alto (`NENHUMA | PRESSENTE | OUVE | VE`). `emEspirito(p)` diz se a pessoa está do
outro lado (desencarnada, desdobrada, em Nosso Lar ou no Umbral). `notado(morador, p)` diz se um morador percebe o jogador.

Regra: o que não é Espírito todos percebem; em Espírito, percebe-se tudo; encarnado, só o que a faculdade dá, dentro do
alcance. **Não há mais "manifestação ostensiva" para todos**: Kardec trata as aparições à parte (LM, 2ª parte, cap. VI),
e o jogo não as usa no dia a dia. A chave "Ver todos os Espíritos (teste)", na Ferramenta do Desenvolvedor, começa
desligada e não é salva.

Onde é aplicada:
- **Rede** (`broadcastToPlayer` em `EspiritoEntity` e `FiguraEntity`): a entidade nem é enviada ao cliente de quem não
  a vê. Sem ela não há desenho, sombra, nome, mira nem clique.
- **Luz e som** (`Sinais`): partículas só para quem vê, sons só para quem ouve.
- **Matéria**: flechas atravessam, golpes são cancelados, placas de pressão e sensores não reagem, blocos podem ser
  colocados no lugar.
- **Falas** (`Falas.falarEspirito`): quem ouve recebe as palavras ("Uma voz", se não vê); quem só vê recebe gestos;
  ninguém mais recebe nada.
- **Prece**: diz o mesmo, haja ou não Espírito por perto. O bem feito sem saber conta como caridade oculta; orar algumas
  vezes, com calma, esclarece até o obsessor, sem que a pessoa fique sabendo.
- **Jogador em Espírito na Terra**: encarnado sem vidência não o vê, e os moradores não o notam.
- **Mentor**: para quem está na carne, a orientação vem como pergunta que a própria pessoa se faz (`/refletir`).
- **Missões**: as que só existem do outro lado ou para vidente e audiente não aparecem para os demais, e têm alternativa.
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

## 8. Testes (GameTest)

- `mediunidade.TestesPercepcao` (`perc_*`): cada faculdade × ver, ouvir e sentir × estado × criativo e sobrevivência;
  nenhuma entidade, texto, som, partícula ou ícone enviado a quem não é médium; um tipo não dá o outro; influência com
  o mesmo formato de um pensamento comum; prece igual com e sem Espírito; moradores e missões; escuta em silêncio.
- `mediunidade.teste.TestesMediunidade` (`med_*`): estados, perfil sem novo sorteio, sincronização, aparência, nomes.

## 9. Fontes

- O Livro dos Médiuns, 2ª parte, cap. XIV (itens 159, 164–171), cap. XV, cap. XVII, cap. XX, cap. XXIV — numeração
  conferida no índice do cap. XIV em kardecpedia.com (edição de estudo), equivalente à FEB.
- O Livro dos Espíritos, q. 459, 461 e 466 (influência dos Espíritos sobre os pensamentos) — paráfrase; conferido em
  `docs/leituras_kardec/K1_livro_dos_espiritos.md`.
- O Livro dos Médiuns, 2ª parte, cap. VI (aparições) e itens 162 a 184: `docs/leituras_kardec/K2_livro_dos_mediuns.md`.
