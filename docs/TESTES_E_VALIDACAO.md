
---

## Estado na v1.5.0
- **358 GameTests**, em três servidores paralelos. Prefixos novos: `perc_`, `reu_`, `leis_`, `bonus_`, `viagem_`, `obras_`, `luz_` e os da loja própria.
- Partes novas também jogadas por um robô, com fotos conferidas.
- Não testado com duas janelas do jogo. As citações ainda não passaram por revisão humana.

## Estado na v1.0.0-beta
- **66 GameTests obrigatórios passando** (`./gradlew -I testes/gametest.init.gradle runGameTestServer`, ~45 s).
- **Teste pesado opcional** `col_cidade_flores_sobrevivem`: constrói a cidade inteira de Nosso Lar (~300 mil ticks) e confere que nenhuma das ~9.300 plantas vira item. Só roda com `-Despiritismo.testesPesados=true` (adicione ao `jvmArgument` do run `gameTestServer` em `testes/gametest.init.gradle`). A verificação leve do mesmo bug roda sempre em `col_essenciais_rapidas_sem_itens`.
- Limitação do ambiente de teste: o servidor de GameTest não carrega as dimensões de datapack (Nosso Lar/Umbral); a lógica delas é testada por funções puras e construção no Overworld de teste. Viagens reais entre os planos precisam de teste no jogo (ver `COMO_TESTAR_NO_MINECRAFT.md`).

---

## Fase 1 do V3: estabilidade (teleporte, livro, spawn, comandos)

### Bug do void: causa exata (reproduzida em GameTest)
`Level.getHeight(heightmap, x, z)` devolve `getMinY()` quando o chunk **não está carregado**. O código antigo
calculava o destino assim (`Planos.superficie` / `Planos.pontoNaTerra`, a reserva do `BuscaLocalSeguro`,
`perderSeNoUmbral` e `mensageiroDeVolta`). Desde o 1.21.9 os spawn chunks não ficam mais sempre carregados. Por
isso, quem estava em Nosso Lar ou no Umbral e usava `/espiritismo_plano ir terra`, `reencarnar` (sem cache) ou
despertava do sonho sem ponto de retorno ia para Y = −64 (Terra) ou Y = 0 (planos), num chunk ainda sem colisão.
Resultado: caía no void ou ficava preso no bedrock. O teste `seg_bug_void_chunk_descarregado` confirma a condição
(heightmap = fundo do mundo) e mostra que o `TeleporteSeguro` carrega o chunk e acha o chão.
Correção: o serviço central `seguranca.TeleporteSeguro`. Todos os teleportes do pacote `dimensao` passam por ele, e
`chao`/`altura` das construções agora carregam o chunk antes de ler o heightmap.

### GameTests novos (9, classe `seguranca.teste.TestesSeguranca`)
| Teste | O que garante |
|---|---|
| `seg_bug_void_chunk_descarregado` | Reproduz a causa (heightmap de chunk descarregado). O teleporte para um chunk a 9 mil blocos chega em chão firme. |
| `seg_jogador_no_ar` | Jogador caindo e ponto pedido no ar: pousa no piso, a queda é zerada e o último ponto seguro é guardado. |
| `seg_ponto_invalido` | Destino dentro de pedra, sobre/ao lado de lava ou sobre cacto: recusado, e a busca acha um lugar seguro perto. |
| `seg_coluna_vazia_fallback` | Coluna sem nenhum bloco (void). Com raio 0 usa o próximo fallback da ordem (chegada/spawn); com raio 3 acha o chão ao lado. Dimensão nula: não teleporta e informa o motivo. |
| `seg_resgate_do_void` | Queda abaixo do mundo logo após um teleporte: a vigilância devolve o jogador ao ponto de chegada. |
| `seg_planos_ir_terra_e_sonho` | `Planos.ir(terra)` e `terminarSonho` com retorno no ar terminam em local seguro. `pontoNaTerra` nunca devolve o fundo do mundo. |
| `seg_comandos_permissao` | `/espiritismo_plano` e `/espiritismo_admin` exigem operador. `/espiritismo_prece` e `/espiritismo_socorro` ficam abertos. |
| `seg_config_e_orfas` | Padrões da configuração; dimensão permitida por tipo; o gancho `podeSurgir` recusa morador de Nosso Lar na Terra; assento órfão é contado e removido, e uma entidade comum não. |
| `seg_livros_decorativos` | O bloco `livro` tem 2 px de altura, menos de um bloco de largura e gira com FACING. O `livro_1857` desce sobre a mesa mediúnica. O `livro_1857_atril` está registrado. |

Resultado: **75 GameTests obrigatórios passando** (66 anteriores + 9).

### Teste manual no jogo (não coberto pelo GameTest, que não carrega as dimensões de datapack)
1. Num mundo novo, `/espiritismo_plano ir nosso_lar` e depois `/espiritismo_plano ir terra`: chega perto do spawn ou da cama, em chão firme.
2. Em Nosso Lar, afaste-se mais de 2.000 blocos do spawn da Terra (para os chunks dela descarregarem) e repita `ir terra`.
3. `/espiritismo_plano reencarnar` a partir de Nosso Lar, logo depois de reiniciar o servidor (cache vazio).
4. `/espiritismo_plano sonho desdobramento`, quebre a cama e espere o despertar: volta perto da cama ou ao spawn, nunca ao void.
5. Montado num cavalo, `ir umbral`: desmonta e chega em segurança.
6. Em Nosso Lar, `/tp ~ -20 ~` (cair no void): a vigilância leva de volta ao último ponto seguro.
7. Multiplayer: dois jogadores usam `ir terra` ao mesmo tempo. Cada um chega ao seu destino, e um não altera o estado do outro.

### Livro decorativo: checklist visual (§12, §23.7)
Previews renderizados por `arte_fonte/estabilidade_livro.py` em `E:/claude-mod-trabalho/tmp/preview_livro/`
(vistas de topo nas 4 orientações, vista de quem colocou o bloco, isométrica, inventário e chão).
No jogo, confira para `livro`, `livro_1857` e `livro_1857_atril`:
- [ ] inventário: capa legível ("O LIVRO DOS ESPÍRITOS" / "LE LIVRE DES ESPRITS"), sem cortes;
- [ ] mão (1ª e 3ª pessoa): livro pequeno, sem atravessar a câmera;
- [ ] chão: deitado, 2 px de altura, sem z-fighting com o chão; título legível para quem colocou, nas 4 direções;
- [ ] mesa: sobre a mesa mediúnica encosta no tampo (sem flutuar); sobre uma laje superior fica apoiado;
- [ ] atril: livro aberto inclinado para quem lê, com o aparador do lado do leitor;
- [ ] item dropado: livro pequeno girando, sem faces faltando;
- [ ] moldura (item frame): capa visível. É o ponto menos validado: ajuste `display.fixed` se precisar.

## Ferramenta do Desenvolvedor (`dev_*`, 6 testes)

| Teste | O que garante |
|---|---|
| `dev_catalogo_e_comandos` | Todo comando do menu existe e está completo; o pacote do menu vai e volta igual; cada botão da aba Novidades chama ações que existem. |
| `dev_so_operador` | Sem permissão nada roda, nem com o pacote enviado direto; zerar exige confirmação. |
| `dev_conferencia_sem_problemas` | A conferência automática não acha problema no lado do servidor. |
| `dev_cria_todas_as_entidades` | Cada NPC do menu nasce, e a limpeza remove todos. |
| `dev_executa_as_abas` | As ações de Jogador, Itens, Telas, Sons e Conferir rodam sem erro. |
| `dev_construir_e_desfazer` | Desfazer devolve o terreno bloco a bloco, inclusive um baú cheio. |
