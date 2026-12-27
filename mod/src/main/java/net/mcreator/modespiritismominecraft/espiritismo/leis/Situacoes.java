package net.mcreator.modespiritismominecraft.espiritismo.leis;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.leis.Situacao.Caminho;
import net.mcreator.modespiritismominecraft.espiritismo.leis.Situacao.Peca;

import java.util.List;

/** O que se vive em cada lei. As questões entre parênteses são de O Livro dos Espíritos (LE), conferidas no texto da obra. */
public final class Situacoes {
	private static final String ADULTO = "morador_f_0 morador_m_0 morador_f_1 morador_m_1 morador_f_2 morador_m_2 morador_f_4 morador_m_4 morador_f_5 morador_m_5", IDOSO = "morador_f_3 morador_m_3 morador_f_7 morador_m_7",
			VENDE = "comerciante_f_0 comerciante_m_0 comerciante_f_1 comerciante_m_1", JOVEM = "morador_f_6 morador_m_6 morador_f_8 morador_m_8";

	private static Peca p(String modelo, double lado, double frente) {
		return new Peca(modelo, lado, frente, 1F);
	}

	private static Peca g(String modelo, double lado, double frente, float escala) {
		return new Peca(modelo, lado, frente, escala);
	}

	private static final Peca MESA = p("cantinho", 1.2, 0), CARRINHO = p("carrinho", -1.4, -0.3), FOLHAS_A = g("folhas", 1.2, 0.2, 1.2F), FOLHAS_B = g("folhas", 2.2, -0.7, 0.9F), BERCO = p("berco", 1.4, 0), CHEIO = p("cesta_paes", 1.2, 0.2),
			VAZIO = p("cesta_vazia", 1.2, 0.2), TRONCO = g("colmeia", 1.7, -0.6, 1.3F), CAIXA = p("caixa_colmeia", 1.6, -0.2), TOCO = g("toco", 1.7, -0.6, 1.3F), GALHO = p("galho_caido", 1.8, 0), MUDA = g("muda", 1.7, -0.4, 1.2F), CAFE = p("mesa_cafe", 1.2, 0),
			CARTILHA = p("cartilha", 1.2, 0), SENHA = p("senha", 1.1, 0), GAIOLA = p("gaiola", 1.3, 0), BALANCA = p("balanca", -1.2, 0);

	private Situacoes() {
	}

	private static Caminho c(String id, Atitude tom, String texto, int moral, String resposta) {
		return new Caminho(id, tom, texto, moral, resposta);
	}

	public static final List<Situacao> TODAS = List.of(
			new Situacao("prece", Lei.ADORACAO, "Uma prece para o pai", "Alguém com o pai internado pede companhia para rezar.", ADULTO, "", false)
					.cena("Com licença… você teria um minuto?",
							"Meu pai está no hospital desde ontem. Em casa eu não consigo parar quiet{o|a}, então arrumei este cantinho. Só que eu não sei rezar bonito. Você ficaria um pouco comigo?", MESA)
					.saber("Como ele está?", "Os médicos estão cuidando bem dele. É a espera que aperta. E a minha fé é uma, a dele é outra… nem sei com que palavras começar.")
					.reflexao("A prece vale pela sinceridade, e não pela forma nem pela religião. Ela dá força a quem espera; o tratamento segue com os médicos. (LE, 654, 658 e 662)")
					.com(c("silencio", Atitude.SILENCIO, "Fico aqui com você, em silêncio.", 2, "… Obrigad{o|a}. Sem ninguém falando, eu consegui escutar o que eu queria dizer a ele.")
							.depois(1, "Ei! Foi você que ficou comigo naquele dia!", "Fui ao hospital mais calm{o|a} e segurei a mão do meu pai. Ele ainda está em tratamento, mas conversamos como há anos não acontecia.", MESA)
							.fecho("Fico feliz por vocês dois.").resumo("Você ficou em silêncio ao lado de {nome}, que rezava pelo pai."),
							c("palavras", Atitude.GENTIL, "Fale com ele como se estivesse aqui. Eu acompanho.", 2, "Como se ele estivesse aqui… Pai, é {eu}. Eu estou com medo, e estou com você. … Era só isso? Parecia tão difícil.")
									.depois(1, "Ei! Tenho notícia do meu pai!", "Contei a ele o que eu disse aqui, neste cantinho. Ele riu e respondeu com a prece dele. Cada um do seu jeito, e foi a mesma conversa.", MESA)
									.fecho("Fico feliz por vocês dois.").resumo("Você ajudou {nome} a rezar com as próprias palavras."),
							c("pronta", Atitude.PRATICA, "Sei uma prece pronta. Digo por você, é rapidinho.", 0, "Bonita… Passou tão depressa que eu fiquei no meio do caminho. Mas obrigad{o|a} por parar.")
									.depois(1, "Lembra daquela prece que você me ensinou?", "Depois que você foi, repeti a prece bem devagar, parando nas partes que eram minhas. Aí ela serviu. Meu pai pediu para eu ensinar a ele.", MESA)
									.resumo("Você disse uma prece pronta por {nome}, que depois a repetiu devagar."),
							c("medico", Atitude.DURA, "Rezar não resolve. O que cura é médico.", -1, "Eu sei que quem cura é o médico. Eu só não queria esperar sozinh{o|a}.")
									.depois(1, "Ah… é você.", "Meu pai faz mais um exame hoje. Eu nem arrumei a mesa direito. Achei que era bobagem minha.", MESA)
									.resumo("Você disse a {nome} que rezar não resolvia nada.")
									.reparo("Falei sem reparar no seu medo. Posso esperar com você agora?", "Pode. Senta aqui. Não precisa dizer nada, não. … Assim já está bom.", "Dias depois, você esperou ao lado de {nome}.", MESA)),

			new Situacao("varredor", Lei.TRABALHO, "A vassoura e as costas", "Quem varre a rua há trinta anos já não aguenta sem ajuda.", IDOSO, "", false)
					.papel("gari").cena("Ufa… falta só este pedaço.",
							"Varro esta rua há trinta anos. Hoje as costas resolveram reclamar, e ainda faltam aqueles montes. Se eu parar, vão dizer que é preguiça.", CARRINHO, FOLHAS_A, FOLHAS_B)
					.saber("Não tem quem divida a rua com você?", "Tinha. Mudou de cidade, e ninguém veio no lugar. Eu gosto do serviço, viu? Gosto de ver a rua acordar limpa. Só está grande demais para uma pessoa.")
					.reflexao("O repouso também é lei, e o limite do trabalho é o das forças. Quando elas faltam, o forte ajuda o fraco. (LE, 682, 683 e 685a)")
					.com(c("varrer", Atitude.PRATICA, "Me empreste a vassoura. Eu termino este pedaço.", 2, "Olhe só, leva jeito! Eu seguro a pá, você junta. … Pronto. Hoje eu janto em casa, com as costas no lugar.").agora(CARRINHO)
							.depois(1, "Ei, da vassoura! Venha ver!", "A rua amanheceu limpa, e eu amanheci inteir{o|a}. Contei para os vizinhos, e dois já vieram perguntar em que dia podem ajudar.", CARRINHO).resumo("Você terminou de varrer a rua com {nome}."),
							c("pedir", Atitude.GENTIL, "Sente um pouco. Vou pedir à prefeitura mais uma pessoa para esta rua.", 2, "Pedir por mim? Trinta anos, e isso nunca passou pela minha cabeça. Vou sentar, então. Só um pouquinho.")
									.depois(2, "Olhe quem chegou!", "Mandaram ajuda! Agora somos dois nesta rua. Eu ensino os cantos difíceis, e a parte pesada já não é minha.", CARRINHO, p("carrinho", 1.5, -0.3)).resumo("Você pediu ajuda para {nome}, e agora a rua tem duas pessoas cuidando dela."),
							c("amanha", Atitude.SINCERA, "Pare por hoje. As folhas esperam até amanhã.", 1, "Esperam, é? … Esperam. Quem não espera são as costas. Vou para casa.").agora(CARRINHO, FOLHAS_B)
									.depois(1, "Bom dia! Já terminei, viu?", "Dormi, descansei e hoje varri tudo antes das nove. O mundo não acabou por causa de um monte de folhas.", CARRINHO).resumo("Você disse a {nome} que o descanso também contava."),
							c("obrigacao", Atitude.DURA, "Serviço é serviço. Todo mundo cansa.", -1, "É… todo mundo. Deixa eu terminar, então.")
									.depois(1, "Ai, ai… devagar.", "Forcei e travei. O médico mandou parar uns dias, e a rua ficou assim. Quem sofre são os dois: ela e eu.", CARRINHO, FOLHAS_A, FOLHAS_B, g("folhas", 0.4, -1.4, 1.4F))
									.resumo("Você disse a {nome} que serviço é serviço, e as costas travaram.")
									.reparo("Falei com dureza. Deixe a rua comigo até você melhorar.", "Vai varrer mesmo? … Comece pelo cantinho do poste, que junta mais. E obrigad{o|a}. Isso alivia mais que remédio.", "Dias depois, você varreu a rua no lugar de {nome}.", CARRINHO)),

			new Situacao("bebe", Lei.REPRODUCAO, "A pergunta da família toda", "Um casal ouve de todos os lados que já está na hora de ter um bebê.", ADULTO, ADULTO, false)
					.cena("Posso perguntar uma coisa a quem é de fora?",
							"{outro} e eu nos casamos faz um ano, e em todo almoço alguém pergunta do bebê. A gente quer, um dia. Só que hoje mal damos conta do aluguel. O que você diria?")
					.saber("E vocês dois, o que pensam?", "Que um filho não é resposta para a pergunta dos outros. Mas dá medo de esperar demais, e dá medo de correr e não dar conta.")
					.reflexao("Criar um filho é uma missão de grande responsabilidade, e o futuro dele conta. Isso pede amor e preparo, e cada família tem a sua história. (LE, 582)")
					.com(c("dois", Atitude.SINCERA, "Essa conversa é de vocês dois. A família pode esperar.", 2, "Dos dois. … Dito assim, até respirei. Vamos conversar em casa, sem plateia.")
							.depois(2, "Ei! A gente conversou!", "Combinamos: primeiro a casa em ordem, depois o berço. No almoço eu disse isso em voz alta. Teve silêncio, e depois teve até pedido de desculpa.").resumo("Você lembrou a {nome} que a decisão era do casal."),
							c("contas", Atitude.PRATICA, "Façam as contas e vejam com quem podem contar.", 2, "Uma lista? Gostei. O que falta, quanto custa, quem ajuda… Medo sem lista parece sempre maior.")
									.depois(2, "Olhe o que apareceu lá em casa!", "Fizemos a lista e o medo encolheu. Minha tia ofereceu o berço da família, para quando for a hora. Por enquanto ele guarda os meus livros.", BERCO).resumo("Você ajudou {nome} a planejar a chegada de um filho."),
							c("adocao", Atitude.CURIOSA, "Já pensaram em quem já nasceu e espera uma família?", 1, "Adotar… {outro} falou nisso uma vez, baixinho. E eu mudei de assunto. Vou perguntar de novo, agora escutando.")
									.depois(2, "Você plantou uma ideia, sabia?", "Fomos ao grupo de apoio à adoção. Ainda não decidimos nada, estamos aprendendo. Mas voltamos para casa conversando até tarde.", BERCO).resumo("Você falou de adoção com {nome}, que foi conhecer melhor o assunto."),
							c("pressa", Atitude.DURA, "Já está na hora. Quem pensa demais nunca tem.", -1, "É o que a minha família diz. … Está bem. Vou falar isso lá em casa.")
									.depois(2, "Oi… a gente está meio sem jeito.", "Falei aquilo em casa, e viramos a noite discutindo. {outro} achou que eu não queria ouvir, e eu não queria mesmo. Hoje ainda estamos medindo as palavras.")
									.resumo("Você apressou {nome}, e o casal discutiu.")
									.reparo("Eu não devia ter apressado vocês. O tempo é de vocês dois.", "Era isso que a gente precisava ouvir de alguém. … {outro}, vamos para casa? Agora sem relógio.", "Depois, você disse ao casal que o tempo era dele.")),

			new Situacao("pao", Lei.CONSERVACAO, "O último cesto", "Vem temporal, e só há um cesto de pão para a rua inteira.", VENDE, IDOSO, false)
					.cena("Quem ainda precisa de pão? É o último cesto!",
							"Vem temporal, e a farinha só chega daqui a dois dias. Este é o último cesto. Já quiseram levar tudo. Você chegou agora: vai querer quantos?", CHEIO)
					.saber("Quem mais depende deste cesto?", "A rua inteira. {outro}, que vive {L:sozinho|sozinha}, veio devagarinho e está ali esperando. Eu não gosto de dizer não a freguês, mas o cesto é um só.")
					.reflexao("Todos têm direito ao necessário para viver. Prevenir-se é natural; juntar o supérfluo enquanto falta ao outro, não. (LE, 711 e 717)")
					.com(c("necessario", Atitude.SINCERA, "Só um. O resto fica para quem vier.", 1, "Um pão, então. {outro}, venha, tem para você também! Ainda vai sobrar para a rua de trás.").custa(1).leva(1)
							.depois(2, "A rua passou bem pelo temporal!", "Deu para todo mundo, contadinho. {outro} dividiu o dele com a vizinha, e eu fechei a banca de cesto vazio e coração leve.", VAZIO).resumo("Você levou só o pão de que precisava."),
							c("lista", Atitude.CURIOSA, "E se cada casa levar dois, com uma lista?", 2, "Uma lista! Eu anoto, você chama. … Olhe, já tem gente trocando receita na fila. Nem parece véspera de temporal.").agora(VAZIO)
									.depois(2, "A sua lista ficou na parede!", "Funcionou tão bem que virou costume: temporal chegando, a lista vai para a parede. Ninguém ficou sem, e ninguém precisou correr.", CHEIO).resumo("Você propôs a {nome} uma lista, e o pão deu para todos."),
							c("deixar", Atitude.GENTIL, "Hoje não levo nenhum. E deixo pago o de quem não puder.", 1, "Deixa pago, sem dizer para quem? … Está bem. Se perguntarem, digo que sobrou.").custa(3)
									.depois(2, "Aquele pão achou dono, viu?", "Quem levou disse que pagava na semana que vem, e pagou. Aí eu deixei pago para outra pessoa. O mesmo pão já deu três voltas na rua.", CHEIO).resumo("Você deixou pago o pão de quem não pudesse comprar."),
							c("levar", Atitude.PRATICA, "Levo o cesto quase todo. Não sei quanto dura a chuva.", -1, "Bom… você chegou primeiro. {outro}, sobrou um só. Desculpe.").custa(4).leva(6).agora(VAZIO)
									.depois(2, "Oi. O pão de hoje já acabou.", "A chuva durou uma noite. Do outro lado da rua teve gente que jantou chá. Eu devia ter posto um limite, e não pus. Ainda penso nisso.", VAZIO)
									.fecho("Eu entendo. Boa sorte com a banca.").resumo("Você levou quase todo o cesto de {nome}, e faltou para outros.")
									.reparo("Levei mais do que precisava. Entrego a próxima fornada de porta em porta.", "Entrega mesmo? Então tome a lista. Comece por {outro}, que não reclamou com ninguém.", "Dias depois, você entregou pão de porta em porta.", CHEIO)),

			new Situacao("colmeia", Lei.DESTRUICAO, "A colmeia no tronco", "Um tronco oco ameaça uma casa, e há uma colmeia dentro dele.", ADULTO, "", true)
					.cena("Cuidado aí! Não chegue muito perto do tronco.",
							"Este tronco está oco, e um galho balança bem em cima da minha porta. Eu ia derrubar hoje. Só que achei uma colmeia lá dentro. Você faria o quê?", TRONCO)
					.saber("As abelhas são perigosas?", "Quietas, elas só trabalham, e as flores daqui dependem delas. Mas tem criança brincando perto. E o galho, com vento forte, vem abaixo mesmo.")
					.reflexao("A necessidade e a segurança marcam o limite. Destruir além disso é abuso, e quase sempre há um caminho no meio. (LE, 734 e 735)")
					.com(c("mudar", Atitude.PRATICA, "Chame quem cria abelhas. Primeiro muda a colmeia, depois corta o galho.", 2, "Dá para mudar a casa delas? Vou perguntar. Enquanto isso, ponho uma corda para ninguém passar debaixo do galho.")
							.depois(2, "Venha ver a casa nova delas!", "Vieram com fumaça mansa e uma caixa. A colmeia mudou inteirinha, o galho saiu sem susto, e olhe as flores em volta! Leve este mel, faço questão.", CAIXA).ganha(net.minecraft.world.item.Items.HONEY_BOTTLE).resumo("Você sugeriu mudar a colmeia antes de cortar o galho."),
							c("derrubar", Atitude.SINCERA, "Derrube. A segurança da casa vem primeiro.", 0, "Vem mesmo. Espero anoitecer, protejo o rosto e derrubo. Pena delas.").agora(TOCO)
									.depois(2, "Oi. A casa está segura, viu?", "O galho não ameaça mais ninguém. Mas a horta ficou quieta. Sem abelha, a flor da abóbora abre e cai. Disso eu não tinha me lembrado.", TOCO)
									.fecho("A casa segura já é muito.").resumo("Você aconselhou derrubar o tronco com a colmeia.")
									.reparo("Vamos plantar flores em volta do toco? Abelha volta para onde é bom.", "Flores! E uma muda, para fazer sombra um dia. … Olhe ali: já veio uma espiar.", "Depois, você plantou flores e uma muda com {nome}.", MUDA),
							c("deixar", Atitude.GENTIL, "Deixe como está. Na natureza a gente não mexe.", 0, "Também me dá pena. Vou torcer para o vento colaborar.")
									.depois(2, "Você soube do galho?", "Ventou, e ele veio abaixo. Quebrou telha, e por sorte não havia ninguém na porta. As abelhas estão bem, só assustadas. Agora preciso resolver o resto.", GALHO)
									.fecho("Que susto. Ainda bem que ninguém se feriu.").resumo("Você aconselhou deixar o tronco como estava, e o galho caiu.")
									.reparo("Ajudo a tirar o galho e a achar uma caixa para as abelhas.", "Segure dessa ponta. … Pronto! E olhe a caixa: parece que gostaram da mudança.", "Depois, você ajudou a retirar o galho e a abrigar as abelhas.", CAIXA),
							c("escorar", Atitude.CURIOSA, "E se escorar o galho agora e procurar ajuda com calma?", 1, "Duas vigas resolvem por uns dias. Segure aqui… Pronto. Já não range. Agora dá para pensar.")
									.depois(2, "As vigas seguraram o vento!", "Ventou a noite inteira, e o galho nem se mexeu. Já achei quem cuida de abelhas: vem no sábado buscar a colmeia. Ninguém precisou sair correndo.", TRONCO).resumo("Você ajudou a escorar o galho até a colmeia poder mudar."),
							c("fogo", Atitude.DURA, "Fogo na colmeia e machado no resto. Resolve logo.", -1, "Fogo… É o jeito mais rápido, isso é.").agora(TOCO)
									.depois(2, "Ah, é você.", "Resolveu em dez minutos, e eu passei o dia com aquilo na cabeça. Dava para ter mudado a colmeia, me contaram depois. Não precisava ter sido assim.", TOCO)
									.resumo("Você aconselhou pôr fogo na colmeia.")
									.reparo("O conselho foi meu, e foi ruim. Me ajuda a plantar flores aqui?", "Ajudo. … Uma muda, também. Não traz aquelas de volta, mas chama outras. Olhe, já veio uma.", "Depois, você plantou flores no lugar da colmeia.", MUDA)),

			new Situacao("cafe", Lei.SOCIEDADE, "Uma xícara só", "Quem acabou de se mudar toma café sem companhia todos os dias.", ADULTO, ADULTO, false)
					.cena("Pode passar, viu? Não estou esperando ninguém.",
							"Mudei para esta rua faz um mês. Ponho duas xícaras por costume, tomo de uma e lavo as duas. É mais simples assim, sem dever visita a ninguém.", CAFE)
					.saber("E os vizinhos?", "Me chamaram para a roda da praça duas vezes. Eu disse que ia, e não fui. Depois de um tempo param de chamar, não é?")
					.reflexao("Ninguém tem todas as qualidades: umas pessoas completam as outras. A convivência é da natureza, e cada um chega no seu tempo. (LE, 767 e 768)")
					.com(c("cafe", Atitude.SILENCIO, "Posso usar a outra xícara? Nem precisa conversar.", 2, "… Pode. Cuidado, está quente. … Faz tempo que eu não ouvia outra colher batendo na xícara.")
							.depois(2, "Hoje a mesa está cheia!", "{outro} passou, viu as duas xícaras e perguntou se a outra tinha dono. Eu disse que tinha: quem chegar. Sente um pouco também!", CAFE).resumo("Você tomou café com {nome}, sem precisar de conversa."),
							c("roda", Atitude.GENTIL, "Vou à roda hoje. Se quiser, passo aqui e a gente vai.", 2, "Você passa? … Com alguém ao lado fica mais fácil chegar. Está bem. Mas eu fico perto da saída.")
									.depois(1, "Eu fui! Você viu que eu fui?", "Fiquei perto da saída, como prometi. Aí {outro} me perguntou de onde eu vinha, e quando vi já era noite. Semana que vem eu levo o café.", CAFE).resumo("Você acompanhou {nome} até a roda da praça."),
							c("espaco", Atitude.SINCERA, "Tudo bem querer ficar só. Se mudar de ideia, estou por perto.", 1, "Obrigad{o|a} por não insistir. Quase todo mundo insiste ou desiste. Por perto é um bom lugar.")
									.depois(2, "Ei… hoje eu bati numa porta.", "Fui devolver um prato que estava comigo desde a mudança. {outro} me fez entrar. Foram só dez minutos, e foram bons.", CAFE).resumo("Você respeitou o tempo de {nome} e ficou por perto."),
							c("cobrar", Atitude.DURA, "Quem se isola não pode reclamar depois.", -1, "Eu não estava reclamando. … Mas fica anotado.")
									.depois(2, "Bom dia. Já estou de saída.", "Pensei no que você disse. Fiquei três dias de janela fechada, para não reclamar com ninguém. Não ajudou.", CAFE)
									.resumo("Você cobrou {nome} por viver só.")
									.reparo("Falei sem conhecer a sua história. Me conta, se quiser?", "É comprida. Eu cuidei da minha mãe muitos anos, e desaprendi a fazer visita. … Tem café. Pegue a outra xícara.", "Dias depois, você ouviu a história de {nome}.", CAFE)),

			new Situacao("carta", Lei.PROGRESSO, "A carta fechada", "Uma pessoa idosa recebeu uma carta e nunca aprendeu a ler.", IDOSO, "", false)
					.cena("Você enxerga bem de perto?",
							"Chegou carta da minha neta. Eu disse ao carteiro que ia ler depois. A verdade é que eu nunca aprendi. Na minha idade já passou da hora, não passou?")
					.saber("O que você acha que ela escreveu?", "Que passou na prova, eu acho. Tem uma estrela desenhada no canto. Eu queria ler com os meus olhos, uma vez que fosse.")
					.reflexao("Quem aprendeu primeiro ajuda o outro a avançar, pela convivência. E quem compreende mais pode escolher melhor. (LE, 779 e 780a)")
					.com(c("letras", Atitude.PRATICA, "Vamos começar pelo nome dela. Eu mostro as letras.", 2, "Esta é o E? Parece um pente. E este é o L… E-li-sa! É o nome dela! Olhe, eu li o nome dela!").agora(CARTILHA)
							.depois(3, "Escute só! E-li-sa pas-sou!", "Li a primeira linha inteira! Levei a tarde toda, e foi a melhor tarde do ano. Agora estou escrevendo a resposta. Só o meu nome já saiu bonito.", CARTILHA).resumo("Você ensinou as primeiras letras a {nome}."),
							c("ler", Atitude.GENTIL, "Leio agora, e as letras a gente vê com calma.", 1, "Leia devagar, para eu guardar. … Passou! Ela passou! Ai, que alegria. E as letras, você disse que vê comigo?")
									.depois(1, "Vim cobrar as letras!", "Guardei a carta embaixo do travesseiro e já sei onde está o nome dela. Uma vizinha viu e me trouxe esta cartilha. Falta você me dizer que letra é esta.", CARTILHA).fecho("Essa é o A. Vamos juntar com as outras.")
									.resumo("Você leu a carta para {nome} e depois mostrou as letras."),
							c("turma", Atitude.CURIOSA, "Há turma de adultos à noite. Quer companhia no primeiro dia?", 2, "Turma, com caderno e tudo? … Se você me leva até a porta, eu entro. Da porta para dentro é comigo.")
									.depois(3, "Tenho lição de casa, acredita?", "Somos onze na turma, e eu não sou a pessoa mais velha! Ontem escrevi um bilhete para a minha neta. Três palavras, e ela emoldurou.", CARTILHA).resumo("Você levou {nome} à turma de alfabetização de adultos."),
							c("tarde", Atitude.SINCERA, "Eu leio. Nessa idade, aprender dá muito trabalho.", -1, "Deve dar, é. … Leia, então. … Ela passou na prova. Que bom. Obrigad{o|a}.")
									.depois(2, "Oi. Não, não preciso de nada, não.", "Chegou outra carta, e eu guardei na gaveta. Fiquei com vergonha de pedir de novo. Você tem razão, passou da hora.", CARTILHA)
									.resumo("Você disse a {nome} que era tarde para aprender a ler.")
									.reparo("Eu me enganei: não passou da hora. Começamos hoje?", "Hoje? … Hoje! Espere, vou buscar a carta da gaveta. A primeira letra eu quero que seja a dela.", "Depois, você começou a ensinar {nome} a ler.", CARTILHA)),

			new Situacao("fila", Lei.IGUALDADE, "O número doze", "Alguém com cargo importante quer passar à frente na fila.", ADULTO, "professor_f_0 professor_m_0 professor_f_1 professor_m_1", false)
					.papel("trabalha no depósito").cena("Você viu quem chegou primeiro, não viu?",
							"O número doze sou eu, está aqui. Mas {outro} disse que tem cargo importante e não pode esperar. Eu pedi folga no serviço só para isto. Será que eu devo deixar passar?", SENHA)
					.saber("O que foi que {outro} disse?", "Que o tempo {L:dele|dela} vale mais do que o meu. Falou com educação, até. Foi isso que me deixou sem resposta.")
					.reflexao("Perante Deus todos são iguais. A desigualdade social é obra das pessoas, e por isso as pessoas podem mudá-la. (LE, 803 e 806)")
					.com(c("vez", Atitude.SINCERA, "A vez é sua. Eu converso com {outro}, com respeito.", 2, "{outro} ouviu, olhou para o meu número e pediu licença. Foi para o fim da fila. Ficou sem jeito, mas foi. Obrigad{o|a}.")
							.depois(1, "Ei! Deu tudo certo no balcão!", "Resolvi tudo e voltei ao serviço na hora. E sabe quem me cumprimentou hoje pelo nome? {outro}. A gente conversou na fila, como qualquer um.", SENHA).resumo("Você defendeu a vez de {nome} na fila, com respeito."),
							c("urgencia", Atitude.CURIOSA, "Vamos perguntar o que houve. Às vezes é urgente mesmo.", 2, "Perguntei, e era remédio para a mãe. Aí eu deixei passar, porque eu quis. É diferente de deixar porque mandaram.")
									.depois(1, "Lembra de quem estava com pressa?", "A mãe {L:dele|dela} está melhor. {outro} voltou para agradecer e disse que devia ter contado o motivo, em vez do cargo.", SENHA).resumo("Você perguntou o motivo da pressa antes de julgar."),
							c("trocar", Atitude.GENTIL, "Fique com o meu número, e eu espero mais.", 1, "Você espera no meu lugar? … Aceito, porque preciso. Mas a história do cargo continua do mesmo tamanho.")
									.depois(1, "Hoje tentaram de novo, acredita?", "Outra pessoa importante, a mesma conversa. Dessa vez eu disse: a fila é para todos. E a fila inteira concordou comigo.", SENHA).resumo("Você trocou de lugar com {nome} na fila."),
							c("ceder", Atitude.PRATICA, "Deixe passar. Gente importante resolve a vida de muita gente.", -1, "É… e eu só varro o depósito. Então volto amanhã. É mais um dia descontado, mas tudo bem.")
									.depois(1, "Fechou de novo. Volto amanhã.", "Descontaram o meu dia, e o balcão fechou na minha vez. Fiquei pensando se o meu tempo vale mesmo menos.", SENHA)
									.resumo("Você aconselhou {nome} a ceder a vez a quem tinha cargo.")
									.reparo("Eu errei. O seu tempo vale igual. Vou com você ao balcão.", "Vai? … Contaram o caso lá dentro, e abriram mais dez minutos para mim. Dez minutos! E pediram desculpa.", "Depois, você foi ao balcão com {nome}.", SENHA)),

			new Situacao("fe", Lei.LIBERDADE, "Outra casa de fé", "Pedem que você convença alguém a mudar de religião.", "morador_f_1 morador_m_1 morador_f_5 morador_m_5 morador_f_3 morador_m_3", JOVEM, false)
					.cena("Você sabe conversar. Me ajude aqui!",
							"{L:Meu filho|Minha filha}, {outro}, cresceu na minha fé e agora frequenta outra casa. Voltou feliz, ajudando os outros, mas não é a nossa. Convence {L:ele|ela} a voltar? A você {L:ele|ela} escuta.")
					.saber("E você, {outro}, o que diz?", "{outro} respondeu: “Eu não larguei ninguém. Só rezo em outro lugar. Queria poder contar isso em casa sem virar briga.” … Foi isso que {L:ele|ela} disse. Eu nunca tinha escutado até o fim.")
					.reflexao("A consciência não se força. Toda crença sincera que leva ao bem merece respeito, e a convicção não se impõe. (LE, 837, 838 e 841)")
					.com(c("visita", Atitude.GENTIL, "E se você fosse conhecer a casa que {outro} frequenta?", 2, "Eu, lá? … Só para ver. Só uma vez. {outro}, que horas começa?")
							.depois(2, "Fui, e voltei inteir{o|a}!", "Cantaram uma música que a minha avó cantava. Continuo na minha fé, {outro} na {L:dele|dela}, e domingo almoçamos na mesma mesa. Até soltei o passarinho: ele fica porque quer.", GAIOLA)
							.resumo("Você sugeriu a {nome} conhecer a outra casa de fé."),
							c("presente", Atitude.SINCERA, "Convencer eu não posso. Mas fico enquanto vocês conversam.", 2, "Com alguém perto, eu falo mais baixo. … {outro}, me conta como é lá. Do começo.")
									.depois(1, "A conversa rendeu, viu?", "Falamos até o jantar esfriar. Descobri que {L:ele|ela} ainda faz a prece que eu ensinei. Abri a gaiola do passarinho: ele fica no telhado porque gosta daqui.", GAIOLA)
									.resumo("Você ficou por perto enquanto {nome} e {outro} conversavam."),
							c("frutos", Atitude.CURIOSA, "O que mudou em casa, se {L:ele|ela} está fazendo o bem?", 1, "Mudou… que agora lava a louça sem eu pedir. E visita a avó. Hum. Não era essa resposta que eu queria dar.")
									.depois(2, "Fiz a sua pergunta para mim.", "Pensei a semana inteira e não achei defeito nenhum, fora não ser a minha. E isso não é defeito. Já contei para {outro}.", GAIOLA).resumo("Você perguntou a {nome} pelos frutos da nova fé de {outro}."),
							c("convencer", Atitude.PRATICA, "Deixe comigo. Eu faço {outro} mudar de ideia.", -1, "{outro} ouviu tudo de cabeça baixa e disse que sim. Só para a conversa acabar, acho. Mas disse.")
									.depois(2, "Está tudo como eu queria… acho.", "{L:Ele|Ela} vem comigo agora e passa a hora inteira olhando o chão. Eu ganhei a discussão e perdi a companhia.")
									.resumo("Você pressionou {outro} a voltar para a fé de {nome}.")
									.reparo("Eu não tinha o direito de forçar {outro}. Quero pedir desculpa aos dois.", "… {outro}, escute isto. E escute a mim também: vá aonde o seu coração reza. E volte para o almoço.", "Depois, você pediu desculpa aos dois.", GAIOLA)),

			new Situacao("banca", Lei.JUSTICA, "O pão que sumiu", "Você viu quem pegou um pão da banca, e perguntam a você.", VENDE, JOVEM, false)
					.cena("Um momento! Sumiu um pão daqui.",
							"Contei agora: falta um. Acho que foi {outro}, que está ali sem me olhar. Você estava bem em frente. Viu alguma coisa?", CHEIO, BALANCA)
					.saber("(baixinho, para {outro}) O que aconteceu?", "{outro} respondeu baixinho: “Fui eu. Meu irmão não comeu hoje. Na sexta eu recebo e ia pagar, eu juro.” … E então? Viu ou não viu?")
					.reflexao("Justiça é respeitar o direito de cada um. Caridade é benevolência, indulgência e perdão. Uma completa a outra. (LE, 875 e 886)")
					.com(c("escutar", Atitude.SINCERA, "Vi. Mas escute antes por que {L:ele|ela} pegou.", 2, "O irmão, com fome? … Podia ter me pedido. {outro}, sexta você me ajuda a abrir a banca, e estamos quites. E leve mais um para ele.")
							.depois(2, "Olhe quem trabalha comigo agora!", "{outro} chega antes de mim todo dia! Nunca mais sumiu nada, e o irmão {L:dele|dela} já sabe o nome de todos os pães.", CHEIO, BALANCA).resumo("Você contou a verdade e pediu que ouvissem {outro}."),
							c("coragem", Atitude.SILENCIO, "Acho que {outro} mesmo vai querer contar.", 2, "Hum? … {outro} veio, tremendo, e contou tudo. Precisa de mais coragem para isso do que para pegar um pão. Vamos acertar com calma.")
									.depois(2, "Lembra do pão que sumiu?", "{outro} pagou na sexta, como disse. Trouxe o dinheiro contadinho e um desenho do irmão. O desenho está na parede.", CHEIO, BALANCA).resumo("Você deu a {outro} a chance de contar a verdade."),
							c("pagar", Atitude.GENTIL, "Eu pago esse pão, e fica resolvido.", 1, "Pago está. Mas eu queria mesmo era entender. … Vou perguntar a {L:ele|ela}, sem gritar.").custa(1)
									.depois(2, "Fui perguntar, como eu disse.", "Era fome do irmão. Agora sobra pão no fim do dia, e {outro} sabe a que horas passar. Ninguém precisa mais esconder nada.", CHEIO, BALANCA).resumo("Você pagou o pão que {outro} tinha pegado."),
							c("calar", Atitude.NEUTRA, "Não vi nada.", 0, "Não viu. … Está bem. Fica por isso mesmo, então.")
									.depois(2, "Você de novo. Bom dia.", "Sumiram mais dois. Agora desconfio da rua inteira, até de quem nunca me fez nada. Isso pesa mais do que o prejuízo.", VAZIO, BALANCA)
									.fecho("Que situação difícil.").resumo("Você disse que não tinha visto nada.")
									.reparo("Eu vi, e não contei. Vamos resolver isso com {outro}, os três.", "Podia ter falado antes. … Mas veio. {outro}, chegue mais. Ninguém vai gritar. Conte do seu irmão.", "Depois, você contou o que viu e ajudou a resolver.", CHEIO, BALANCA),
							c("acusar", Atitude.DURA, "Foi {outro}. Chame o guarda e pronto.", -1, "Eu sabia! {outro}, fique aí! … Correu. Bom. Pelo menos agora eu sei.")
									.depois(2, "Eu tinha razão. E dormi mal.", "{outro} não passa mais nesta rua. Me contaram que o pão era para o irmão. Eu tinha razão, e mesmo assim não me sinto bem com ela.", CHEIO, BALANCA)
									.resumo("Você acusou {outro}, que fugiu da rua.")
									.reparo("Vamos procurar {outro} e escutar a história inteira?", "Vamos. … Achei {L:ele|ela} na esquina. Conversamos os três, e sexta começa a me ajudar na banca. Leva pão para o irmão hoje mesmo.", "Depois, você procurou {outro} para ouvir a história.", CHEIO, BALANCA)));

	public static Situacao de(String id) {
		for (Situacao s : TODAS)
			if (s.id.equals(id))
				return s;
		return null;
	}
}
