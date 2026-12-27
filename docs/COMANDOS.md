# Comandos do Mod Espiritismo — auditoria (Fase 1 do V3, §10.3)

Permissões: **jogador** = qualquer um; **operador** = nível 2 (`Commands.LEVEL_GAMEMASTERS`, o nível de `/gamemode`).
Todo comando de teste ou administração exige operador (conferido pelo GameTest `seg_comandos_permissao`).
Os comandos agem sobre **quem executa** (`getPlayerOrException`). No console ou em bloco de comando sem jogador,
eles falham com "é preciso um jogador". Em multiplayer, cada jogador só afeta a si mesmo, exceto onde a tabela indica.

Todos os teleportes listados passam pelo **TeleporteSeguro** (`seguranca.TeleporteSeguro`), na seguinte ordem:
o ponto pedido, a chegada registrada da dimensão, o spawn da dimensão, a área de chegada criada pelo mod (só em
Nosso Lar e no Umbral), o último ponto seguro do jogador nessa dimensão e, por fim, o spawn da Terra (com aviso).
Se nenhum local seguro for encontrado, **ninguém é movido** e o jogador recebe "Não foi possível encontrar um local
seguro em …" com o motivo.

## Comandos de jogador

| Comando | Argumentos | Efeito | Multiplayer | Erros/fallback |
|---|---|---|---|---|
| `/moralidade` | — | Mostra a própria moralidade (0–100) e a descrição. | Só a própria; não há ranking. | — |
| `/cidades` | — | Lista as cinco cidades grandes mais próximas, com a direção da entrada. | Igual para todos. | "Não há cidade grande por perto" em mundo plano. |
| `/imoveis [procurar]` | — | Abre a tela da sua casa ou a imobiliária. | Posse por jogador, guardada no mundo. | Sem cidade grande por perto: mensagem. |
| `/cenas` | — | Álbum das cutscenes, para rever ou desligar. | Cada um vê só as suas. | — |
| `/lazer` | — | Mural do parque: jogos, bichos e festas. | Igual para todos. | — |
| `/carteira [dar <jogador> <valor>]` | jogador e valor opcionais | Mostra o saldo em vinténs ou passa dinheiro a outro jogador. | Saldo por jogador, visível só para ele. | Saldo insuficiente: mensagem. |
| `/centro` | — | Mostra as coordenadas do Centro Espírita do mundo (não teleporta). | Igual para todos. | "Ainda não há Centro" se não foi construído. |
| `/espiritismo_prece` | — | Prece: alivia a perturbação. No Umbral, soma arrependimento (recarga de 30 s). | Por jogador. | Mensagem de recarga. |
| `/espiritismo_socorro [pedir\|aceitar\|conversar\|tempo\|recusar]` | escolha opcional | Pede ajuda aos socorristas ou responde à oferta (sempre com consentimento). | Socorristas temporários só do jogador. | Sem oferta ativa: mensagem orientando. |
| `/biblioteca [obra <id>\|trilha [modulo]\|glossario\|progresso]` | id da obra, módulo | Abre a Biblioteca Espírita, as trilhas, o glossário ou o progresso. | Progresso por jogador. | Id desconhecido: mensagem. |
| `/evangelho_no_lar [iniciar\|participar]` | — | Culto do Evangelho no Lar (leitura e prece em grupo). | Grupo de jogadores próximos. | — |
| `/aerobus <destino>` | destino com sugestão | Viagem rápida do aeróbus de Nosso Lar: alguns segundos, com a vista velada. | Por jogador, perto de uma estação. | "O aeróbus só circula em Nosso Lar"; destino desconhecido. |
| `/aerobus voar <destino>` | destino com sugestão | Chama o carro, embarca e viaja voando. Shift pede para descer na próxima estação do caminho. | Por jogador, perto de uma estação. | Os mesmos; "Todos os aeróbus estão ocupados agora". |
| `/ceu_nosso_lar <terra\|feixe>` | qual parte do céu | Liga ou desliga a Terra no céu ou o feixe distante da Governadoria. | Só na sua tela. | |
| `/espiritismo_efeitos <completo\|reduzido\|desligado>` | modo | **Comando de cliente**: intensidade dos efeitos visuais de perturbação (acessibilidade). | Só no cliente local. | Modo inválido: mensagem. |
| `/reuniao` | — | Abre o convite da reunião mediúnica. | Só quem executa. | Só funciona perto de um Dirigente. |
| `/leis` / `/vidas` | — | Mostra as dez leis morais ou os laços das suas vidas. | Só na sua tela. | — |
| `/minhaloja [pontos]` | `pontos` | Abre a sua loja ou lista os pontos livres. | Só quem executa. | — |

## Comandos de operador (teste e administração)

| Comando | Argumentos | Efeito | Multiplayer | Fallback / erros |
|---|---|---|---|---|
| `/moralidade definir <0–100>` | valor | Define a própria moralidade. | Só quem executa. | Fora da faixa: o Brigadier recusa. |
| `/espiritismo_dev` | — | Entrega a **Ferramenta do Desenvolvedor** e abre o menu de testes. | Só quem executa. | Sem trapaças, o item explica como ligá-las. |
| `/espiritismo_dev conferir` | — | Confere o mod inteiro e grava `logs/espiritismo_diagnostico.txt`. | Informativo. | — |
| `/espiritismo construir_centro` | — | Constrói o Centro Espírita perto do spawn. Quem estiver na área da obra é tirado de lá. | Afeta o mundo. | — |
| `/espiritismo jornada <etapa>` | inteiro | Pula o tutorial para uma etapa. | Só quem executa. | — |
| `/espiritismo resetar_classe` / `energia_cheia` | — | Remove a classe ou enche a energia e zera recargas. | Só quem executa. | — |
| `/espiritismo_plano ir <nosso_lar\|umbral\|terra>` | plano | Vai ao plano. O estado espiritual acompanha o destino **real** (deduzido). `terra` = perto da cama, se ela estiver na Terra, senão o spawn do mundo. | Só quem executa. | Plano desconhecido; dimensão não carregada; "Teleporte não realizado: <motivo>". Nesse caso o estado **não** muda. |
| `/espiritismo_plano reencarnar` | — | Reencarnação imediata: local seguro entre chunks já carregados, a 600–1200 blocos do último lugar na Terra; senão, cache ou ponto de renascimento seguro. | Só quem executa. | Sem local seguro: continua REENCARNANDO e pode tentar de novo. |
| `/espiritismo_plano resgatar` | — | Saída assistida até as Câmaras de Retificação de Nosso Lar. | Só quem executa. | Sem local seguro: nada muda (nem estado, nem arrependimento). |
| `/espiritismo_plano sonho <desdobramento\|pesadelo\|acordar>` | tipo | Inicia o desdobramento (Nosso Lar) ou o pesadelo (Umbral), ou desperta. | Só quem executa. | O sonho não começa sem local seguro. Ao despertar sem local seguro, mantém o sonho e tenta de novo a cada segundo (aviso a cada 15 s). |
| `/espiritismo_plano estado [novo]` | estado (sugestões) | Mostra ou força o estado espiritual. | Só quem executa. | "Estado desconhecido". |
| `/espiritismo_plano perturbacao <0–100>` | valor | Define a perturbação. | Só quem executa. | — |
| `/espiritismo_plano postos` | — | Lista os Postos de Socorro do Umbral e o andamento das obras. | Informativo. | "Umbral não carregado". |
| `/espiritismo_plano limpar_temporarios` | — | Remove os socorristas temporários (de todos). | **Afeta todos os jogadores**: interrompe resgates em curso. | — |
| `/espiritismo_admin entidades contar` | — | Por dimensão: total de entidades do mod (e o limite configurado), por tipo, temporárias (socorristas de resgate, assentos, moradores genéricos, Espíritos temporários) e órfãs. | Informativo. | — |
| `/espiritismo_admin entidades limpar` | — | Remove **só** as temporárias órfãs: dono offline ou sem resgate, assento vazio, morador genérico sem jogador num raio de 80 blocos, Espírito temporário expirado. | Afeta o mundo; não mexe em NPCs persistentes. | Devolve a quantidade removida. |
| `/espiritismo_admin teleporte ultimo_seguro` | — | Leva quem executa ao último ponto seguro conhecido nesta dimensão (ou à chegada/spawn). Útil para "desentalar". | Só quem executa. | Mensagem de falha do TeleporteSeguro. |
| `/espiritismo_admin teleporte verificar` | — | Diz se a posição atual é segura e qual é o último ponto seguro guardado. | Informativo. | — |
| `/espiritismo_admin config` | — | Mostra os valores da configuração de servidor em vigor. | Informativo. | — |
| `/colonia status` / `/colonia local <nome>` | nome com sugestão | Andamento da construção de Nosso Lar; `local` teleporta (com segurança) a um ponto da colônia. | Só quem executa. | "Local desconhecido (ou Nosso Lar ainda não construída)". |
| `/espiritismo_populacao info\|personagem <perfil>\|amelie\|jornada_resetar` | perfil | Depuração da população de Nosso Lar. | Afeta o mundo (personagens) ou quem executa (jornada). | Perfil desconhecido; personagem oficial já existe em outro lugar. |
| `/biblioteca resetar` | — | Zera o progresso da biblioteca de quem executa. | Só quem executa. | — |

## Teleportes fora dos comandos (fluxos)

| Fluxo | Onde | Passa pelo TeleporteSeguro? |
|---|---|---|
| Morte → Nosso Lar ou Umbral (posição de renascimento) | `EventosDimensao.posicaoRenascimento` | Sim: a chegada é validada. Sem local seguro, o renascimento é o padrão do jogo. |
| Reencarnação (atril do Ministério do Auxílio, busca incremental) | `BuscaLocalSeguro` → `Planos.concluirReencarnacao` | Sim |
| Saída assistida, saída acompanhada, perder-se no Umbral, mensageiro de volta | `Planos` | Sim (o destino é planejado **antes** de mudar o estado) |
| Sonho (ida e volta) | `Planos.iniciarSonho/terminarSonho` | Sim |
| Resgate aceito (até o posto mais próximo) | `Resgates.concluir` → `Planos.teleportar` | Sim |
| Entrada recusada em Nosso Lar | `EventosDimensao.reconduzir` | Sim |
| `/colonia local` | `EventosColonia` → `Planos.teleportar` | Sim (pelo `Planos`) |
| Aeróbus | `colonia.Aerobus.chegar` | Sim (`TeleporteSeguro`) |
| Retirar jogadores da área de obra do Centro | `CentroEspirita` (núcleo) | **Ainda não**: gancho no INTEGRACAO.md |
| Queda no void em Nosso Lar/Umbral ou logo após um teleporte | `EventosSeguranca` (vigilância) | Sim: o jogador volta ao ponto da chegada ou ao último ponto seguro |
