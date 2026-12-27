# Mod Espiritismo — Guia Completo

Atualizado em 25/12/2026.

## Sumário

1. [Visão geral](#visão-geral)
2. [Como jogar](#como-jogar)
3. [Sistemas](#sistemas)
4. [Mundos](#mundos)
5. [Personagens e NPCs](#personagens-e-npcs)
6. [Itens, biblioteca, missões e conquistas](#itens-biblioteca-missões-e-conquistas)
7. [Comandos](#comandos)
8. [O que falta no mod](#o-que-falta-no-mod)

---

## Visão geral

O Mod Espiritismo é um mod educativo para Minecraft Java 26.1.2 (NeoForge 26.1.2, Java 25) inspirado na Doutrina
Espírita. Ele ensina pela exploração, pelas escolhas e pelas consequências, sem pregar. A última versão publicada é a
**v1.0.0-beta**. A Fase 5 (mediunidade, conteúdo, Umbral 2.0, Nosso Lar monumental e integração) e a Fase 6 (cidades e
Mansão do Caminho, moradores, aeróbus, sons, Nosso Lar gigante, cidades grandes e carros) já estão no código, mas ainda não saíram em release. Hoje há **230 testes automáticos (GameTests)
passando**.

**Compromissos de conteúdo**

- Fidelidade às obras de Allan Kardec e às obras espíritas consagradas, sempre com a referência (questão ou capítulo).
- Nenhuma fala inventada atribuída a pessoas reais. Personagens históricos dão orientações do jogo ou o ensino das obras.
- Sem magia: a água fluidificada é apoio, não cura. Obsessores são Espíritos a esclarecer, não monstros a matar.
- Obras protegidas por direito autoral aparecem só como resumo ou explicação original.
- A moralidade é uma mecânica abstrata do jogo, não um julgamento de pessoas reais.

**Como instalar**

1. Instale o Minecraft Java 26.1.2 com o NeoForge 26.1.2.
2. Baixe o `.jar` mais recente em Releases no GitHub (IltonBJSilva/mod-espiritismo-minecraft).
3. Coloque o arquivo em `%appdata%\.minecraft\mods`.
4. Abra o jogo pelo perfil do NeoForge e **crie um mundo novo**, porque as estruturas só aparecem em terreno ainda não
   gerado. Faça backup dos seus mundos: as versões ainda são pré-lançamentos.

---

## Como jogar

Você começa como um Espírito que acabou de reencarnar e recebe uma **Bússola Espiritual**, que aponta o Centro Espírita
mais próximo. O jogo segue três grandes momentos: a vida na Terra, o plano espiritual (Nosso Lar ou Umbral, conforme a
moralidade) e a volta pela reencarnação.

### As telas de entrada

- **Continuar** abre o último mundo; **Meus mundos** mostra cada mundo num cartão: clique na foto para entrar, ou escolha o
  cartão e use os botões de baixo (Entrar, Editar, Refazer, Apagar).
- **Criar novo mundo** pede só nome, semente, modo e dificuldade. *Jornada* é a sobrevivência, *Explorar* é o criativo e
  *Grande prova* é o modo extremo. **Mais opções** abre a tela completa do Minecraft (tipo de mundo, regras, pacotes).
- Prefere o menu original? Clique em **Usar o menu comum**, no canto de cima à direita. O mesmo lugar traz o do mod de volta.

### Comece pelo Livro de Missões

Ao entrar pela primeira vez no survival, você recebe o **Livro de Missões**. Clique nele com o botão direito, aperte **K**
ou digite `/guia`. A primeira página, "Para você agora", muda conforme o lugar onde você está e as escolhas que fez.
Clique numa missão ou num lugar para segui-lo: uma seta no canto da tela mostra a direção. O livro também traz as
receitas, as teclas, quem procurar e um roteiro para experimentar o mod inteiro.

### 1. Na Terra: a Jornada Espiritual (tutorial)

1. Siga a seta da bússola até o Centro Espírita e fale com o **Dirigente**. Ele entrega *O Livro dos Espíritos*.
2. Leia o livro (botão direito).
3. Receba o **passe** e a **água fluidificada** com o Passista.
4. Ajude um **morador faminto** (procure a coluna de fumaça) com sopa fraterna, cesta básica ou agasalho.
5. Volte ao Dirigente e escolha um caminho: **Médium**, **Doutrinador** ou **Trabalhador Espiritual**.

Depois disso o mundo fica aberto. Você pode estudar na Biblioteca, explorar cidades, centros e locais especiais (casa de
Kardec, casa de Chico Xavier, Mansão do Caminho, auditório), fazer caridade e desenvolver a mediunidade.

### 2. Desencarne e plano espiritual

- Ao morrer, o destino depende da moralidade: alta leva a **Nosso Lar**; baixa leva ao **Umbral**; intermediária
  passa por uma perturbação breve e volta à Terra.
- No Umbral, os socorristas oferecem ajuda e você escolhe *Aceitar*, *Conversar*, *Pedir tempo* ou *Recusar*. Recusar é
  respeitado. A tecla **H** pede ajuda a qualquer momento.
- Em Nosso Lar você é acolhido, faz a jornada do recém-chegado, participa da agenda da colônia, vive as histórias dos
  moradores e pode trabalhar quando estiver estável.
- Durante o sono, a alma pode se emancipar e visitar o plano espiritual (sonho).

### 3. Reencarnação

No Ministério do Auxílio, clique duas vezes no atril de reencarnação para voltar à Terra. O que você aprendeu continua
com você: conhecimento, memória dos personagens e conquistas. Itens materiais não vão junto. Amizades, namoro, casamento
e dívidas daquela vida terminam e viram **laços**: veja "Vidas passadas".

### Teclas

| Tecla | Ação |
| --- | --- |
| V | Habilidade da classe (Psicografia, Evangelização ou Prece Sincera) |
| B | Prece |
| H | Pedir ajuda (socorristas ou mensageiro) |
| O | Intensidade dos efeitos de perturbação: completo, reduzido ou desligado |
| J | Diário do Umbral |
| K | Livro de Missões |
| M / N | GPS da Terra / minimapa |
| U | Celular |
| Z | Diário de pessoas |
| I | As dez leis morais e as suas vidas |
| Y | Modo foto |
| R | Painel do veículo |
| Botão direito na Bússola | Aponta o Centro mais próximo; agachado, os locais especiais |

### Dicas para começar

- Use o **Diário de Jornada** (`/diario`) para ver em que ponto está, e o **Mapa dos Caminhos** (`/mapa`) para marcar
  objetivos.
- A caridade é discreta: ajudar não mostra "+moralidade" na hora. O resultado aparece no plano espiritual.
- Quem está perturbado não ataca nem quebra blocos. Descanse, ore (B) ou converse com um mentor.

---

## Sistemas

O personagem tem três medidas separadas, que nunca se misturam: **moralidade** (o histórico das suas condutas),
**estado espiritual** (onde e como você está agora) e **perturbação** (confusão passageira). A mediunidade é uma quarta
dimensão, independente das outras três.

| Sistema | O que faz | Como interage com o jogo |
| --- | --- | --- |
| Moralidade (0–100) | Sobe com caridade, cuidar de animais, plantar e estudar; desce ao ferir inocentes. Tem teto diário para evitar "farm" | Decide o destino ao desencarnar e a velocidade da recuperação. Recusar ajuda ou explorar nunca reduz. `/moralidade` mostra o valor |
| Caridade discreta | A boa ação não mostra "+moralidade" na hora | O resultado é revelado no plano espiritual (ESE, cap. XIII) |
| Estado espiritual | Máquina de estados: encarnado estável ou perturbado, em visita assistida (sono), desencarnando, recém-desencarnado, no Umbral, em resgate, em acolhimento, em tratamento, em Nosso Lar, pronto para reencarnar | Cada estado libera ou bloqueia ações. Nenhum estado fica sem saída |
| Perturbação (0–100) | Névoa leve, sussurros, seta oscilando | Perturbado não ataca nem quebra blocos. Alivia com prece, descanso, conversa e acolhimento. A tecla O ajusta os efeitos |
| Faixa de condição | Autonomia, autonomia com cautela, perturbação passageira, demanda acolhimento, forte desorientação | Define se você entra e sai de Nosso Lar sozinho ou acompanhado |
| "Paciente não ajuda paciente" | Quem ainda precisa de cuidado não pode socorrer os outros | Bloqueia histórias e ações de assistência até você se estabilizar |
| Classes | Médium, Doutrinador ou Trabalhador Espiritual, escolhidas no fim do tutorial | A tecla V usa a habilidade: Psicografia, Evangelização ou Prece Sincera |
| Energia Espiritual | Recurso gasto nas habilidades de classe | Recupera com o tempo e as boas práticas |
| Prece (tecla B) | Ora pela área ao redor | Esclarece Espíritos perturbadores, fluidifica a água, reduz a perturbação e, no Umbral, alivia as necessidades |
| Mediunidade | Perfil de nascimento sorteado (ou escolhido uma única vez): sem mediunidade ostensiva, vidência, audiência, intuição/sensibilidade, psicografia ou psicofonia | Na Terra, só o vidente vê, só o audiente ouve e só o sensitivo sente. Quem não é médium não percebe Espírito nenhum, nem no criativo: a influência parece um pensamento seu, e a escolha é sua. A faculdade se desenvolve devagar com o exercício e não depende da moralidade |
| Necessidades no Umbral | Sede, fome, frio e exaustão (0–100) | Ninguém morre disso: as barras param num piso de desconforto. Aliviam com fontes, ervas, descanso e prece; o alívio de verdade vem do Posto de Socorro |
| Resgate com consentimento | Socorristas oferecem Aceitar, Conversar, Pedir tempo ou Recusar | O livre-arbítrio é respeitado; a tecla H pede ajuda a qualquer hora |
| Proteção de Nosso Lar | Ninguém quebra, coloca, queima ou explode blocos na colônia | Portas, atris, placas, conversar e sentar continuam livres |
| "Nada material se leva" | Não dá para largar itens no plano espiritual ou em sonho para levá-los a outra vida | Impede levar o inventário de uma vida para outra |

**Acessibilidade:** os efeitos de perturbação têm três níveis (completo, reduzido e desligado), pela tecla O ou por
`/espiritismo_efeitos`. No Umbral, no máximo dois efeitos sensoriais ficam ativos ao mesmo tempo, sem dano e sem tela
vermelha.

---

## Mundos

O mod tem três planos, cada um numa dimensão própria: a **Terra** (o mundo normal, com estruturas novas), a colônia
**Nosso Lar** e o **Umbral**. Para achar estruturas, use a Bússola, o Mapa dos Caminhos ou
`/locate structure mod_espiritismo_minecraft:<id>`.

### Terra

**Cidades grandes.** Procure prédios no horizonte ou use `/cidades`. As metrópoles têm 640 blocos de lado, com torres,
prefeitura, hospital, escolas, biblioteca, parque e rodoviária. No meio delas ficam centros espíritas, livraria, Casa da
Sopa, lar de idosos, creche e a sede da federação. O Livro de Missões tem um capítulo só para elas.

**Estradas e carros.** Estradas asfaltadas ligam as cidades. Para ter um carro, combine ferro, vidro, fornalha, couro e um
corante (a receita aparece no livro de receitas). Coloque-o no chão e clique para entrar; o pulo é a buzina. No asfalto ele
anda bem mais rápido. Agachado, clique no carro vazio para guardá-lo.

As cidades só nascem em terreno novo: em mundo antigo, viaje até uma área ainda não explorada.


| Lugar (id) | O que tem | Para que serve |
| --- | --- | --- |
| Centros Espíritas (`centro_pequeno`, `centro_medio`, `centro_grande`) | Salão, tribuna, mesa mediúnica e sala de passe; dirigente, passista, orador, médium e evangelizadora. Os materiais mudam com o bioma | Tutorial, palestras, passe, água fluidificada, escolha da classe |
| Casa de Allan Kardec (`casa_kardec`) | Sobrado parisiense do séc. XIX: sala de estudo no térreo e gabinete com livros no andar de cima | Kardec e Amélie Boudet (missões sobre a preservação da obra) |
| Casa de Chico Xavier (`casa_chico`) | Casa simples | Homenagem a Chico Xavier |
| Mansão do Caminho (`mansao_do_caminho`) | Lote de 89 × 79 blocos em estilo baiano: acolhimento, saúde, convivência, escola, creche, refeitório, casas-lar, oficinas, biblioteca, depósito da ação social e quadra | Voluntariado: entregar itens úteis aos setores, montar cestas básicas e o mutirão semanal coletivo. Divaldo Franco fica no salão |
| Auditório (`auditorio_haroldo`) | Auditório de palestras | Homenagem a Haroldo Dutra |
| Povoado, cidade pequena, cidade média (`#cidades`) | Cidades procedurais de 4×4 a 8×8 lotes: casas, praça com coreto, centro espírita de bairro, escola, posto de saúde ou hospital, mercado, biblioteca, hortas | Exploração, caridade, moradores com falas. O estilo muda com o bioma |
| Vilas grandes (`vila_grande` e variantes por bioma) | Vilas maiores com moradores famintos (coluna de fumaça) | Provas de caridade |

#### Conversar com as pessoas da cidade

Clique num pedestre para conversar (com quem vende algo, agache e clique de mãos vazias). Cada pessoa tem um jeito: quem
é de poucas palavras se abre com calma e silêncio; quem fala sem rodeio prefere a verdade. Os pontos ao lado de cada
resposta mostram a chance de ela ser bem recebida, e a barra no alto mostra a confiança em você.

Quando alguém contar um problema, ouvir antes de aconselhar costuma ajudar. O resultado aparece em outro dia, e quem
decide é a pessoa. Se a conversa azedou por sua causa, dá para pedir desculpa.

Quem já confia em você também **toma a iniciativa**: atravessa a rua para cumprimentar, pedir comida para uma família,
apresentar alguém ou convidar para a **festa no parque**, ao entardecer. Clique na pessoa para responder.

#### Semáforos

As avenidas têm semáforo para os carros e sinal com botão para quem anda a pé. Clique no bonequinho para pedir a
travessia. Carros e pedestres obedecem; só a ambulância com sirene passa. Você também pode fabricar os blocos.

#### Quando há uma batida

De vez em quando, um motorista distraído encosta no carro da frente. Ninguém morre e não há sangue, mas alguém pode
machucar a perna. Chegue perto de quem está sentado na calçada e ajude: ligue para o **192**, acalme, faça companhia e não
tente levantar a pessoa. A ambulância vem com a maca e leva o ferido ao **Hospital Geral**, onde ele fica de dois a três
dias e gosta de receber visita, flor ou algo de comer. Depois da alta, ele procura você para agradecer.

Quem percebe os Espíritos vê também o socorro do outro lado.

#### GPS da Terra (tecla M)

A tecla **M** abre o mapa das cidades, com ruas, prédios e estradas. Procure por nome (hospital, livraria, uma rua, outra
cidade) ou escolha um assunto e clique no lugar: a rota aparece desenhada pelas ruas. Clicar num ponto qualquer do mapa
também vale. O **minimapa** fica no canto de baixo, com a próxima curva, a distância e o nome da rua; a tecla **N** liga e
desliga. Objetivos de missões na Terra usam a mesma rota. Em Nosso Lar e no Umbral, a tecla M abre o Mapa dos Caminhos.

#### Veículos

Além do carro e do táxi, há **SUV, picape** (com dois lugares na caçamba), **bicicleta** e **patinete**, todos fabricáveis e
em várias cores. Bicicleta e patinete são mais lentos, mas fazem curvas fechadas; o pulo toca a campainha. Os moradores
também andam neles pela cidade.

#### Cutscenes

Tocam uma vez, no momento certo. **Segure Espaço** (ou aperte Esc) para pular. `/cenas` ou o botão "Cenas" do Livro de Missões abre o
álbum para rever; ali também se desligam as cenas novas.

#### Família, amizade e o Diário de pessoas (tecla Z)

Cada morador tem casa, parentes e um humor que muda com o dia. Na conversa, "Queria falar de outra coisa" abre família, planos, segredos,
promessas e, com pessoas adultas que também queiram, namoro. Promessa feita é lembrada; segredo contado tem consequência. O diário guarda
quem você conheceu, o que contou e o caminho até a casa.

#### Casa própria

Procure as placas "À venda / Aluga" ou use `/imoveis procurar`. A chave abre a porta e, no ar, a tela da casa. Lá dentro você constrói à
vontade. O aluguel vence a cada 7 dias de jogo e pode ser adiado ou dividido: ninguém é despejado. Móveis se compram na "Casa Nova Móveis"
ou se fabricam. Convide amigos com confiança 20 ou mais.

#### A sua própria loja

Nas cidades grandes, procure uma placa de imóvel ou use `/minhaloja pontos`, escolha "Para abrir loja", compre ou alugue e
dê um nome. Abasteça com itens da mochila ou por encomenda, que chega na manhã seguinte. A cor mostra se o preço é justo. Os
fregueses olham, pechincham, pedem fiado e comentam. Dá para contratar até duas pessoas. Quando você viaja, a loja segue
por até 7 dias. Sem dinheiro para o salário ela só fecha: ninguém é despejado. `/minhaloja` abre o livro-caixa.

#### Ônibus entre cidades e metrô

- **Ônibus:** clique no painel de partidas da rodoviária, escolha o destino e clique no ônibus parado. `Esc` pula a viagem.
- **Metrô:** as estações surgem aos poucos quando você está perto e aparecem no GPS, no filtro Transporte. Há um trem a cada
  30 segundos: clique nele parado para entrar e use Shift para descer. Se o subsolo já tiver construção, água ou caverna,
  a estação procura outro lugar ou não nasce.

Quem não tem dinheiro viaja de graça. Itens e bichos vão junto.

#### Obras e falta de luz

De vez em quando uma rua entra em obra ou um quarteirão fica no escuro. Você pode sinalizar o desvio, levar água, velas ou
gelo, acalmar quem ficou no elevador e ajudar a ligar os fios. Nada disso altera o seu mundo salvo. A frequência fica em
`config/espiritismo_imprevistos.properties`; 0 desliga.

#### Reunião mediúnica

No Centro Espírita, às **terças e quintas, das 19h às 21h30**, o grupo já espera sentado. Em outra hora, converse com o
Dirigente e escolha **Participar da reunião**. Há quatro funções de igual valor: sustentação (aberta a todos),
esclarecimento, psicofonia e direção; as três últimas pedem estudo. Todos ouvem a pessoa médium, mas só quem tem a
faculdade certa vê, ouve ou sente o Espírito. Examine cada mensagem pelo conteúdo, não pela assinatura: recusar uma ruim é
acertar. Fontes: *O Livro dos Médiuns*, 2ª parte, caps. XIV e XXIX.

#### As dez leis morais (tecla I)

De vez em quando alguém precisa de você: um cesto de pão para a rua inteira, uma fila furada, uma carta que a pessoa não sabe
ler. O efeito da escolha e a reflexão aparecem de 1 a 3 dias depois, e quem magoou pode reparar. Não há placar. O ritmo se
ajusta em `config/espiritismo_leis.properties`.

#### Vidas passadas

Depois de renascer, algumas pessoas da vida anterior voltam com outro nome, idade e papel. Na Terra você sente apenas
simpatia ou estranheza (*O Livro dos Espíritos*, q. 392 a 399). Há chance de reparar uma dívida, uma promessa ou uma briga,
e a outra pessoa é livre para precisar de tempo. No plano espiritual, a aba **Vidas** mostra os laços.

#### Ônibus e Oficina

Clique na placa do ponto para ver os horários e escolher onde descer; clique no ônibus parado para subir. A passagem custa 3 vinténs, e quem
não tem viaja de graça. Shift pede parada. No veículo próprio: **R** painel, setas do teclado para farol, seta e rádio, pulo para buzina.
A Oficina lava, conserta, pinta e empresta veículo para uma volta de teste.

#### Trabalho e celular (tecla U)

Na **agência de empregos**, perto da prefeitura, você recebe um celular sem custo e escolhe entre taxista, docente, socorrista, paisagista,
chef de cozinha, jornalista e assistente social. O turno tem 3 tarefas. O voluntariado não paga em dinheiro. O celular tem mapa, contatos,
táxi, carteira, notícias, emprego, bairro, identidade, câmera e emergência (190, 192 e 193).

#### Parque: futebol, bichos, fotos e festas

No parque das cidades grandes há futebol, animais perdidos para adotar ou devolver à família, cinema, roda de violão e o mural com o
calendário (`/lazer`). A tecla **Y** abre o modo foto, com filtros e álbum; as imagens ficam no seu computador, em `espiritismo_album`.

#### Dinheiro: o vintém

O saldo aparece no canto da tela. Você ganha vendendo nas lojas, fazendo entregas ou trocando esmeraldas (1 vale 10; comprar
uma custa 12). Clicar com moedas ou cédulas na mão guarda tudo na carteira. `/carteira` mostra o saldo e
`/carteira dar <jogador> <valor>` passa dinheiro a alguém.

Dinheiro não compra moralidade, passe, prece nem atendimento espiritual: "Dai gratuitamente o que gratuitamente haveis recebido"
(O Evangelho segundo o Espiritismo, cap. XXVI).

#### Lojas, entregas e veículos

Clique na **placa** da loja, na **caixa registradora** ou em **quem atende**. Para só conversar com essa pessoa, clique agachado.
Preços e estoque mudam todo dia, e o sinal de % marca a oferta. Vender muito da mesma coisa no mesmo dia rende cada vez menos.

- **Serviço**: nas cidades grandes, a loja pede uma entrega. O GPS mostra o caminho e alguém espera na porta. Chegar no prazo dá
  gorjeta. São até 8 por dia.
- **Veículos**: fale com quem trabalha na **Oficina** (o GPS acha por "oficina"). Há patinete, bicicleta, hatch, sedã, picape e SUV.

#### Casas protegidas e polícia

Nas cidades da Terra, quebrar casa ou rua é lento e não dá o bloco. No primeiro bloco vem um aviso; no quarto, os vizinhos ligam
para o 190 e a viatura chega. Dá para pagar o conserto, prometer refazer com as próprias mãos em meio dia de jogo ou negar. No fim,
tudo volta ao lugar. Se faltar dinheiro, metade dos próximos ganhos paga o resto. O que você mesmo construiu sai à vontade.

#### Incêndio

De vez em quando sai fumaça de um prédio. A família já está na calçada: fale com ela para pedir o extintor, segure o clique mirando
na base da chama e deixe o resto com os bombeiros. Na vida real: sair, avisar, ligar 193 e não voltar.

#### Mensagens à Terra

No alto da Governadoria, subindo a escadaria do palácio, ficam duas mesas de comunicação. Por elas você manda, uma vez por
dia, um recado curto a um amigo ou a outro jogador. Ele chega como um sonho bom, sem dar ordens nem prever o futuro.

#### A lata azul: uma história, três lados

Em frente ao centro espírita da avenida, Anselmo e a filha Rosa não se falam desde que Helena desencarnou. Dá para viver
o caso como **encarnado** (ouvindo os dois), como **médium** (ouvindo Helena e conferindo antes de transmitir) e como
**Espírito** (inspirando Anselmo). Qualquer lado resolve, e os outros continuam abertos. O Livro de Missões mostra os
passos em "Uma história, três lados".

### Nosso Lar

Cidade enorme em forma de estrela de seis pontas, com 1.805 edifícios e 1.400 blocos de um portão ao outro (uns cinco
minutos e meio andando). No centro ficam a praça e a **Governadoria** com o farol. Em volta ficam os **seis Ministérios**
(Regeneração, Auxílio, Comunicação, Esclarecimento, Elevação e União Divina), um em cada ponta. A cidade tem ainda as
Câmaras de Retificação (onde se chega), Hospital Central, Biblioteca, Escola, Auditório, Campo da Música, Bosque das
Águas, Jardins de Cura, Oficinas, bairros com 1.328 casas, um canal circular com pontes e a muralha com 4 portões e 24
torres. Os Ministérios, a Governadoria e a muralha estão no livro *Nosso Lar* (André Luiz, psicografia de Chico Xavier);
as medidas, os portões e as torres são adaptação.

![Nosso Lar vista de cima](previa_nosso_lar.jpg)

- **A Terra no céu:** aparece ao sul, em forma de cubo. A melhor vista é a do **Mirante da Terra**, perto do Portão Sul.
  `/ceu_nosso_lar terra` liga ou desliga.
- **Aeróbus:** 36 estações em 6 linhas, com moradores a bordo. Clique no carro ou no atril da estação para viajar voando;
  `[»]` faz a viagem rápida e Shift pede para descer na próxima estação. Cada estação tem um atril no círculo de pouso e
  outro na plataforma. A cor do vidro da cobertura mostra a linha: azul, Ministérios; verde, Parques; rosa, Bairros;
  amarelo, Portões. A estação central fica na praça da Governadoria.
- **Bônus-hora:** os quadros de serviço da Governadoria e dos Ministérios oferecem sete tarefas. O turno tem 8 horas e pede
  descanso; o serviço nas Câmaras conta em dobro (*Nosso Lar*, cap. 22). Com os bônus você assiste a concertos, tem um lar,
  escolhe enfeites e escreve à Terra. Pedir por alguém não gasta nada. Não é dinheiro e não compra evolução. No livro o lar
  custa trinta mil bônus-hora; aqui custa 30, como adaptação.
- **Moradores:** milhares, cada um com nome, aparência, casa, rotina e respostas conforme o seu grau. Só os que estão perto
  de você ganham corpo, para o jogo não pesar.
- **Agenda diária:** recepção (6h30), estudo em grupo (9h), mutirão nos jardins (11h30), refeições (14h), palestra
  (16h), prece do crepúsculo (18h) e música (19h48). Ficar perto por cerca de 50 s registra a participação.
- **Mundos antigos:** a cidade anterior é trocada pela nova conforme você anda. **Tudo o que estiver a até 772 blocos do
  centro de Nosso Lar é substituído.** Faça uma cópia do mundo antes.
- **Proteção total:** nada se quebra nem se coloca. Sair pela muralha sem acompanhamento leva a uma zona de transição
  onde é possível se perder; um mensageiro reconduz você.
- **Reencarnação:** atril do Ministério do Auxílio (clique duas vezes).

### Umbral

Região de sofrimento, de pântano e névoa, sem monstros. Tem **7 Postos de Socorro** com farol (o central em 0,0, os
pequenos a 170–320 blocos e os avançados a 390–430), marcos de rota a cada 48 blocos, socorristas e saída assistida para
Nosso Lar.

- **Faixas:** Campos de Chegada (até 150 blocos), Charcos (o Umbral comum), Desfiladeiro, Vale, Mirante e Colônia de
  Recuperação.
- **Vale dos Suicidas (região-piloto):** fica a 760–840 blocos da origem e é inspirado em *Memórias de um Suicida*.
  Você entra como **aprendiz da caravana de socorro** e nunca é chamado de suicida. A região tem aviso obrigatório com o
  CVV 188 e o SAMU 192, opção de não ir ou de ocultá-la, a Caravana (a cada 12 min), a Trilha dos Lírios até o Mirante
  da Legião e a Colônia de Recuperação com hospital.
- **Trilha das Lanternas Azuis:** postes a cada 48 blocos até o Desfiladeiro. `/espiritismo_vale rota` aponta o
  caminho.

---

## Personagens e NPCs

Há quatro tipos de personagem: homenagens a pessoas reais, personagens do livro *Nosso Lar*, trabalhadores e Espíritos
criados para o jogo, e moradores fictícios. Nenhuma fala é transcrição de livro nem citação de pessoa real. Passar o
mouse sobre o nome mostra "fala adaptada para o jogo" e a fonte. Agredir um NPC protegido custa moralidade.

### Homenagens (pessoas reais)

| Personagem | Onde | O que faz |
| --- | --- | --- |
| Allan Kardec | Gabinete da casa de Kardec | Orientações do jogo e ensino das obras básicas |
| Amélie Boudet | Gabinete da casa de Kardec (uma por mundo) | Missões em 4 etapas: conhecê-la; trazer 6 folhas de papel para guardar a correspondência; estudar *O Livro dos Espíritos*, *O Livro dos Médiuns* ou *O Evangelho*; levar um livro ao Dirigente de um Centro e voltar. Cada etapa dá uma conquista |
| Chico Xavier | Casa de Chico Xavier | Homenagem |
| Divaldo Franco | Salão da Mansão do Caminho | Homenagem |
| Haroldo Dutra | Auditório | Homenagem |

### Trabalhadores do Centro Espírita

- **Dirigente:** tutorial, entrega do livro, escolha de classe e etapa final da missão de Amélie.
- **Médium**, **Orador** (palestras), **Passista** (passe e água fluidificada) e **Evangelizadora**.

### Espíritos

Cada jogador os vê, ouve ou pressente conforme a própria mediunidade.

| Espírito | Comportamento |
| --- | --- |
| Espírito protetor (Mentor) | Orientações conforme a situação, com pergunta, caminho e referência; fala no máximo a cada 10 min. `/mentor` pede uma, `/mentor silencio` cala |
| Obsessor | Influência insistente; é esclarecido pela prece, não pela espada |
| Sofredor | Pede ajuda; a prece consola e atrai o socorro |
| Zombeteiro | Brincalhão e leviano; lembra que nem toda voz é séria |
| Socorrista | Oferece resgate com consentimento no Umbral |

### Personagens do livro *Nosso Lar*

Há um de cada por mundo: o Governador (sem nome, como no livro), Clarêncio (Ministério do Auxílio, mentor da jornada),
Lísias e Henrique de Luna (hospital), Laura (residências), Narcisa e Tobias (Câmaras de Retificação), Veneranda e Genésio
(Regeneração). A **jornada do recém-chegado** tem 7 etapas, cada uma com conquista (veja Missões).

### Moradores de Nosso Lar

São milhares de moradores fictícios, todos diferentes: recém-chegados, pacientes, enfermeiros, instrutores, mensageiros,
bibliotecários, jardineiros e outros. Eles têm rotina (trabalho de manhã, convivência à tarde, descanso à noite), memória
de cada jogador e falas que mudam com o grau deles, o seu estado, as suas leituras e as suas missões.

### Histórias pessoais

São seis moradores fixos, cada um com uma história de 3 etapas. O desfecho depende da confiança que você conquista, nunca
da moralidade.

| História | Morador | Onde | Tema |
| --- | --- | --- | --- |
| O relógio parado | Seu Horácio | Hospital | não aceitar o desencarne |
| A janela acesa | Marina | Auxílio | saudade da família |
| De braços cruzados | Tomé | Portão de chegada | recusar ajuda por medo |
| A pressa de curar | Cássio | Regeneração | respeitar o tempo do outro |
| O que eu vi e o que eu concluí | Olavo | Esclarecimento | percepção × interpretação |
| Linha e agulha | Dalva | Oficinas | a caridade como recomeço |

O pior desfecho nunca tranca nada: meio dia de jogo depois, o morador reabre a conversa para uma reparação.

### Outros

Os voluntários da Mansão do Caminho (moradores com função: cozinha, educadora, zelador...), os moradores das cidades e,
no Vale, o batedor da caravana.

---

## Itens, biblioteca, missões e conquistas

Nenhum item é amuleto: cada um abre uma tela, muda um estado ou participa de uma atividade. Nada "protege", "cura" ou dá
poder.

### Itens e blocos

| Item | Como usar | O que faz |
| --- | --- | --- |
| Bússola Espiritual | Botão direito (agachado: locais especiais) | Aponta o Centro Espírita ou o local especial mais próximo |
| Obras (*O Livro dos Espíritos*, *O Livro dos Médiuns*, *O Evangelho segundo o Espiritismo*, *O Céu e o Inferno*, *A Gênese*, *O que é o Espiritismo*, *Revista Espírita*, *Nosso Lar*) | Botão direito lê; agachado abre a ficha na Biblioteca | A leitura conta para o tutorial, as jornadas e as missões |
| Água fluidificada / jarra d'água | Fluidificada pela prece ou pelo passe | Apoio, não cura; acelera uma recuperação que já está em curso |
| Sopa fraterna, cesta básica, agasalho | Dar a moradores famintos ou pôr na Caixa de Doações | Caridade (moralidade oculta); abrem respostas nas histórias de Tomé e Dalva |
| Caderno de psicografia | Classe Médium / reunião | Mensagens escritas em contexto |
| Diário de Jornada | Botão direito ou `/diario` | 9 páginas: jornada, descobertas, personagens, estudos, estados vividos, histórias, comunidade, mentor e reflexões pessoais |
| Mapa dos Caminhos | Botão direito ou `/mapa` | Mostra os pontos conhecidos; clicar marca o objetivo na seta do HUD. Não teleporta |
| Fichário de Perguntas e Respostas | Botão direito | Pergunta de múltipla escolha; o acerto soma conhecimento e o erro não tira nada |
| Marcador de Página | Botão direito | Abre a Biblioteca onde você parou |
| Cartão de Acolhimento | Botão direito | Diz qual serviço é indicado para o seu estado e marca o caminho |
| Manta de Repouso | Segurar 4 s / clicar num morador | Descansar alivia a perturbação; cobrir um paciente conta como assistência |
| Livro de Mensagens de Consolo | Botão direito / clicar num morador | 8 mensagens originais com referência; ler para um paciente |
| Violão | Botão direito | Toca a *Ode à Alegria*; conta na atividade de música |
| Lanterna de Sinalização | No Umbral | Pede ajuda e avisa os outros jogadores, com a direção |
| Vintém e cédulas de 10 e 50 | Botão direito | Guarda na carteira |
| Extintor | Segurar mirando na chama | Apaga o fogo de um incêndio |
| Caixa Registradora e Caixa Eletrônico (blocos) | Clicar | Loja mais próxima; saque, depósito e troca de esmeraldas |
| Quadro de Avisos (bloco) | Clicar | Mostra a agenda do dia |
| Caixa de Doações (bloco) | Colocar doações | Campanha coletiva do servidor (meta de 12), sem nomes nem ranking |
| Estante Espírita (bloco) e Catálogo (item) | Clicar | Abrem a Biblioteca |
| Blocos 3D | Decoração funcional | Livro de 1857, mesa mediúnica, tribuna |

### Biblioteca Espírita

Abre pela Estante, pelo Catálogo ou com `/biblioteca`. Tem **21 obras** com ficha, sumário, marcador, notas e progresso.
Obras protegidas aparecem só como resumo e vêm marcadas com ©. A Biblioteca inclui ainda:

- **glossário** e **quizzes** sem penalidade;
- **22 módulos de trilha** (Fundamentos, Discernimento mediúnico e Caridade cotidiana);
- a aba **Temas**, com 16 temas que cruzam glossário, trilhas e obras;
- o **Evangelho no Lar** cooperativo (`/evangelho_no_lar`).

### Missões

| Cadeia | Etapas |
| --- | --- |
| Jornada Espiritual (tutorial) | Dirigente → ler o livro → passe e água → ajudar um morador faminto → escolher a classe |
| Jornada do recém-chegado (Nosso Lar) | Recepção com Clarêncio → acolhimento com Lísias → visitar 3 Ministérios → Biblioteca → conversar com um mentor → escolher estudo ou trabalho → recuperação (depois de 1 dia de jogo) |
| Missões de Amélie | Encontro → 6 folhas de papel → estudar uma obra básica → levar um livro ao Dirigente |
| Histórias pessoais | Seis histórias de 3 etapas (veja Personagens e NPCs) |
| Aprendiz da caravana (Vale) | Oferecida pelo batedor no topo do Desfiladeiro |
| Mansão do Caminho | Entregas por setor e mutirão semanal coletivo (meta de 128) |

### Conquistas

A árvore *Jornada Espiritual* tem 37 conquistas. Elas cobrem o tutorial, a jornada do recém-chegado, Amélie, as histórias
(primeira, todas, reparação), a agenda (primeira, completa, em grupo, música partilhada) e as descobertas. Nenhuma exige
o "melhor" desfecho.

---

## Comandos

Os comandos de jogador funcionam para todos e agem só sobre quem executa. Os comandos de operador (nível 2, o mesmo do
`/gamemode`) servem para testes e administração. Todo teleporte passa por um verificador de local seguro: se ele não acha
um lugar seguro, ninguém é movido.

### Jogador

| Comando | O que faz |
| --- | --- |
| `/moralidade` | Mostra a sua moralidade (sem ranking) |
| `/imoveis` · `/imoveis procurar` | A sua casa; casas, apartamentos e salas livres |
| `/cenas` · `/lazer` | Álbum das cutscenes; mural do parque e festas |
| `/carteira` · `/carteira dar <jogador> <valor>` | Mostra o seu dinheiro; passa vinténs a alguém |
| `/centro` | Coordenadas do Centro Espírita do tutorial |
| `/espiritismo_prece` | Prece (igual à tecla B) |
| `/espiritismo_socorro [pedir\|aceitar\|conversar\|tempo\|recusar]` | Pede ajuda ou responde à oferta dos socorristas |
| `/biblioteca [obra <id>\|trilha\|glossario\|progresso\|tema]` | Abre a Biblioteca Espírita |
| `/evangelho_no_lar [iniciar\|participar\|sair]` | Evangelho no Lar em grupo |
| `/aerobus <destino>` · `/aerobus voar <destino>` | Viagem rápida de aeróbus; viagem voando dentro do carro |
| `/ceu_nosso_lar <terra\|feixe>` | Liga ou desliga a Terra no céu ou o feixe da Governadoria |
| `/diario` · `/mapa` | Diário de Jornada e Mapa dos Caminhos |
| `/agenda` · `/agenda avisos` | Programação do dia em Nosso Lar; liga ou desliga os anúncios |
| `/mentor` · `/mentor silencio` | Pede uma orientação; cala as falas espontâneas |
| `/espiritismo_mediunidade perfil` | Reabre a tela do perfil mediúnico (a escolha só pode ser feita uma vez) |
| `/espiritismo_efeitos <completo\|reduzido\|desligado>` | Intensidade dos efeitos de perturbação (igual à tecla O) |
| `/espiritismo_vale rota` · `/espiritismo_vale diario` | Aponta o caminho do Desfiladeiro; abre o diário do Umbral |
| `/espiritismo_necessidades vale ocultar` | Oculta a região do Vale para você |

### Operador

| Comando | O que faz |
| --- | --- |
| `/moralidade definir <0-100>` | Define a moralidade |
| `/espiritismo jornada <etapa>` · `resetar_classe` · `energia_cheia` · `construir_centro` | Tutorial, classe, energia e Centro |
| `/espiritismo_plano ir <nosso_lar\|umbral\|terra>` | Viaja entre os planos |
| `/espiritismo_plano reencarnar` · `resgatar` · `sonho <desdobramento\|pesadelo\|acordar>` | Reencarnação, saída assistida e sonho |
| `/espiritismo_plano estado [novo]` · `perturbacao <0-100>` · `postos` · `limpar_temporarios` | Estado, perturbação, Postos de Socorro e limpeza dos socorristas |
| `/espiritismo_mediunidade admin definir\|limpar\|desenvolvimento` | Ajusta a mediunidade de quem executa |
| `/espiritismo_vale habilitado` | Liga ou desliga o Vale no servidor |
| `/espiritismo_admin entidades contar\|limpar` | Conta ou remove entidades temporárias órfãs |
| `/espiritismo_admin teleporte ultimo_seguro\|verificar` · `config` | Desentala o jogador; mostra a configuração |
| `/colonia status` · `/colonia local <nome>` | Andamento da obra de Nosso Lar; ir a um ponto da colônia |
| `/espiritismo_populacao info\|personagem <perfil>\|amelie\|jornada_resetar` | Depuração dos personagens (ex.: colocar a Amélie onde você está) |
| `/biblioteca resetar` | Zera o progresso da biblioteca |

---

## O que falta no mod

O que mais falta agora é **jogar** o que já foi feito: os testes automáticos e o robô conferem regras e cenas, não o gosto nem
o ritmo. A versão publicada é a v1.5.0, ainda como pré-lançamento.

### Para fechar a próxima versão

- [ ] Revisão das citações por uma pessoa que conheça bem as obras (`REVISAO_DAS_CITACOES.md`)
- [ ] Testar no jogo: fachadas e telhados das cidades, pontes, placas e coreto; placas, livro do atril, camas, pérgola
      e quadra da Mansão; Nosso Lar (cidade, céu, aeróbus e moradores); os postos do Umbral; o Vale dos Suicidas e a Colônia de Recuperação
- [ ] Testar com 2 jogadores: percepção mediúnica individual, campanha de doações, agenda em grupo, mutirão da Mansão e
      sinal de socorro

### Problemas técnicos conhecidos

| Problema | Efeito para o jogador |
| --- | --- |
| A retirada da área de obra do Centro ainda não usa o teleporte seguro | Risco pequeno de chegar num lugar ruim |
| Cidades só são geradas em terreno pouco acidentado | Mundos montanhosos têm menos cidades |
| Estruturas de outros mods podem se sobrepor (a única proteção é o espaçamento grande) | Possível conflito em packs de mods |
| Os testes automáticos rodam sem jogador de verdade nem placa de vídeo | Aparência, sons e desempenho precisam ser vistos no jogo |

### Conteúdo planejado e ainda não feito

| Área | O que falta |
| --- | --- |
| Umbral 2.0 | Só o Vale (região-piloto) foi implementado. Faltam as regiões Ruínas do Costume, Bosque dos Ecos e Encruzilhada dos Rumores (já declaradas no código, mas desligadas), os interiores do Psiquiátrico e do Isolamento, a Cidade Universitária e a Mansão Paz. As Trevas ficam só como menção, de propósito |
| Mediunidade | A psicografia com textos conforme o contexto ainda está pela metade |
| Cidades | Cidade histórica (Paris de 1857), posto de combustível, banco comunitário e condomínio |
| Biblioteca | Texto integral em português (depende de uma fonte em domínio público comprovada); volumes da *Revista Espírita* |
| Ideias do roteiro | Família espiritual, mundos da escala espírita visitáveis |
