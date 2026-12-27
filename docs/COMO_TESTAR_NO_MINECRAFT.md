
---

## Ferramenta do Desenvolvedor: o jeito mais rápido de testar tudo

Crie o mundo com **Permitir trapaças** ligado. Digite `/espiritismo_dev` ou pegue a ferramenta na aba do mod, no criativo.
Não há receita: no survival sem trapaças ela só mostra um aviso.

- **Clique direito**: abre o menu. A busca no alto procura em todas as abas.
- **Clique direito num NPC, carro ou aeróbus**: mostra o tipo, a posição, a vida e o perfil, sem conversar.
- **Agachado, clique direito num bloco**: mostra o bloco, o bioma e o lugar do mod.

![Menu da ferramenta](imagens/ferramenta_dev_menu.png)

| Aba | O que faz |
|---|---|
| **Novidades** | Tudo o que entrou na versão mais nova. Cada botão leva ao lugar certo, na Terra ou em Nosso Lar, e já começa a novidade |
| Ir para | Leva a qualquer lugar do mod e às 36 estações, trocando de plano. O **Passeio automático** visita um lugar a cada 8 segundos |
| Jogador | Moralidade, energia, perturbação, caminho, mediunidade, estado espiritual, cura, tempos de espera e modo de jogo |
| Missões | Etapas do tutorial, visitar ou esquecer lugares, recomeçar do zero e ir ao lugar de cada missão (✔ feita, • aberta, ✖ bloqueada) |
| NPCs | Cria qualquer NPC, traz personagens, chama o aeróbus e remove o que foi criado por ela |
| Itens | Um de cada, ou todos em caixas |
| Construir | Ergue qualquer construção à sua frente, na Terra |
| Telas | Abre cada tela do mod |
| Eventos | Sonho, pesadelo, desencarne, reencarnação, prece, socorro, hora e tempo |
| Sons | Toca cada som e música |
| Conferir | **Conferir o mod inteiro** procura o que falta e grava um relatório; também há desempenho e **desfazer a última construção** |

Atenção: ir a um lugar conta como visita nas missões. *Recomeçar do zero* e *Desencarnar* pedem um segundo clique.
Desfazer vale só para a última construção e até fechar o mundo.

---

## Novidades da v1.5.0

O jeito mais rápido é a aba **Novidades** da Ferramenta do Desenvolvedor. Para ver a regra da mediunidade, use na aba
**Jogador**: "Percepção: nenhuma", "só vidência", "só audiência" e as outras, perto de um Espírito. "Ver todos os Espíritos
(teste)" começa desligado.

O que o robô não consegue julgar, e só jogando se vê:

1. O ritmo das situações das leis morais, das obras e das faltas de luz em horas de jogo.
2. Os dias passando de verdade entre a escolha e o efeito, e o renascimento pelo atril.
3. Duas pessoas na mesma reunião, na mesma loja ou no mesmo trem.
4. Obra com a rua toda fechada, bairro inteiro sem luz e ônibus passando pelo desvio.

## Conversas nas cidades

1. Vá a uma cidade grande (`/cidades` mostra onde) e pare numa calçada. Em pouco tempo, pessoas que se cruzam param e
   conversam com balões.
2. Clique com o botão direito num pedestre. Responda com o mouse ou com as teclas **1 a 9**. Os cinco pontos ao lado da
   resposta mostram a chance de ela ser bem recebida.
3. Com moradores de vilas e cidades que negociam, **agache e clique de mãos vazias** para conversar em vez de trocar.
4. Dê um conselho, espere o dia seguinte e procure a mesma pessoa: ela conta se deu certo.
5. Na Ferramenta do Desenvolvedor, aba dos NPCs: "Fazer dois moradores conversarem", "Conversar com o morador mais
   próximo" e "Fazer os moradores me esquecerem".
6. Desencarnado, tente falar com alguém: a pessoa não percebe você.

## Cidades vivas, parte 2

Tudo isto está também na Ferramenta do Desenvolvedor, na aba dos NPCs, para não precisar esperar.

1. **Semáforos**: ande por uma avenida. Os postes aparecem quando você chega perto, também em cidades antigas. Clique no
   sinal de pedestre e veja os carros pararem.
2. **Batida**: use "Batida com socorro completo". Fale com quem está sentado na calçada, espere a ambulância e depois
   visite a pessoa no Hospital Geral.
3. **Agradecimento**: use "Dar alta a todos do hospital" e depois "Morador vem até você: gratidao".
4. **Iniciativa**: "Morador vem até você" tem um botão para cada motivo.
5. **Festa**: "Festa no parque agora" muda a hora para o entardecer. Vá ao parque da cidade.
6. **A lata azul**: vá ao centro da cidade grande e fale com Anselmo e Rosa. "Recomeçar a história" zera tudo.

## Roteiro rápido das versões 0.6 a 0.9

> Jeito mais seguro de testar: baixe o `.jar` da release mais recente, coloque em `%appdata%\.minecraft\mods` e jogue pelo perfil do NeoForge 26.1.2 (sem abrir o MCreator). Crie um **mundo novo**.

### Biblioteca (v0.6.0)
1. `/biblioteca` — confira a lista de obras, a busca, abrir uma obra, o sumário, marcar e anotar.
2. Veja o selo de **direitos autorais** e a etiqueta *texto da obra / resumo do mod / adaptação* em cada seção.
3. Faça um quiz e abra o glossário. `/evangelho_no_lar` perto de outro jogador: o convite aparece no chat.

### Moradores e Amélie (v0.7.0)
1. `/espiritismo_plano ir nosso_lar` — moradores circulando; converse com vários (falas diferentes, sem repetir).
2. Procure Clarêncio (Ministério do Auxílio), Lísias, Narcisa... e siga a jornada do recém-chegado (conquistas).
3. Ache a casa de Kardec (`/locate structure mod_espiritismo_minecraft:casa_kardec`) e fale com **Amélie Boudet**.

### Umbral (v0.8.0)
1. `/moralidade definir 10`, depois `/espiritismo_plano ir umbral`.
2. Espere os socorristas: escolha **Recusar** e depois peça ajuda com **H** — deve funcionar.
3. Tente atacar ou quebrar blocos estando perturbado: deve ser bloqueado.
4. Tecla **O**: alterne completo / reduzido / desligado e veja os efeitos mudarem.
5. Procure os faróis dos **Postos de Socorro** ao longe.

### Nosso Lar (v0.9.0)
1. `/moralidade definir 90`, `/espiritismo_plano ir nosso_lar`: **nenhuma flor pode virar item** na chegada (olhe a barra de itens).
2. Tente quebrar blocos, colocar blocos, usar balde, isqueiro, TNT: tudo bloqueado com mensagem amigável.
3. Veja a muralha, os portões, a Governadoria com a torre de luz e os Ministérios (`/colonia status` mostra o andamento da obra).
4. Vá a uma **estação do aeróbus** e clique no atril: o nome do destino chama o carro e você viaja dentro dele; `[»]` é a
   viagem rápida. Em voo, Shift pede para descer na próxima estação do caminho.
5. Saia por um portão para fora da muralha: zona de transição; peça ajuda com **H**.
6. No Ministério do Auxílio, clique duas vezes no atril para **reencarnar**.
