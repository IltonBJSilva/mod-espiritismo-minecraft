package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Vinculo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** O que se diz em cada tarefa. Errar nunca encerra a conversa: a pessoa explica o que faltou e dá outra chance. */
final class Falas {
	/** Uma pergunta com uma resposta boa, duas ruins e o porquê. */
	record Questao(String pede, String certo, String errado, String outro, String porque) {
	}

	static final Questao[] ESCOLA = {new Questao("Quanto é três quartos de 20?", "15", "12", "17", "Vinte dividido em quatro dá cinco; três partes de cinco dão quinze."),
			new Questao("Por que o dia vira noite?", "Porque a Terra gira em torno de si mesma.", "Porque o Sol se apaga.", "Porque a Lua tapa o Sol.", "A Terra dá uma volta por dia: ora estamos virados para o Sol, ora não."),
			new Questao("É “queria ir, mas choveu” ou “queria ir, mais choveu”?", "“Mas”: é uma ideia contrária.", "“Mais”: é uma soma.", "Tanto faz.", "“Mas” opõe; “mais” acrescenta."),
			new Questao("Qual é a capital do Brasil?", "Brasília.", "Rio de Janeiro.", "Salvador.", "Brasília, desde 1960. Antes foi o Rio de Janeiro e, antes dele, Salvador."),
			new Questao("De que a planta se alimenta?", "Com luz, água e gás carbônico, ela faz o próprio alimento.", "Ela come a terra.", "Só de água.", "É a fotossíntese. Da terra ela tira água e sais minerais."),
			new Questao("Tenho 20 vinténs e o pão custa 3. Quantos eu levo?", "6, e sobram 2.", "7, e sobra 1.", "5, e sobram 5.", "Seis vezes três dá dezoito; sobram dois."),
			new Questao("Por que “lâmpada” tem acento?", "Porque é proparoxítona: todas levam.", "Porque termina em “a”.", "Porque é nome de coisa.", "A sílaba forte é a antepenúltima, e toda proparoxítona é acentuada."),
			new Questao("De onde vem a chuva?", "A água evapora, forma nuvens e cai de novo.", "De um rio que passa no céu.", "Do vento, quando esfria.", "É o ciclo da água: a mesma água, dando voltas há muito tempo."),
			new Questao("Uma hora e meia são quantos minutos?", "90", "75", "130", "Sessenta de uma hora mais trinta da meia hora."),
			new Questao("Qual é o maior osso do corpo?", "O fêmur, na coxa.", "O do braço.", "O da cabeça.", "O fêmur sustenta o peso do corpo."),
			new Questao("Quem escreveu “Dom Casmurro”?", "Machado de Assis.", "José de Alencar.", "Monteiro Lobato.", "Machado de Assis publicou o romance no fim do século XIX."),
			new Questao("Um quadrado tem lados de 5. Quanto mede a volta toda?", "20", "25", "10", "A volta (perímetro) soma os quatro lados. Vinte e cinco é a área."),
			new Questao("Em que ano a Lei Áurea acabou com a escravidão no Brasil?", "1888", "1822", "1889", "1822 foi a Independência e 1889, a República."),
			new Questao("Quanto é 7 vezes 8?", "56", "54", "63", "Cinco, seis, sete, oito: 56 é 7 vezes 8. Ajuda a decorar!")};

	private static final Questao[] SOCORRO = {
			new Questao("Encostei a mão na panela quente. Está ardendo muito!", "Água corrente fresca, por uns vinte minutos.", "Passar manteiga.", "Pôr gelo direto na pele.", "Só água fresca. Manteiga e gelo pioram a queimadura."),
			new Questao("Torci o tornozelo no degrau. Está inchando.", "Repouso, a perna para cima e gelo enrolado num pano.", "Massagem forte e andar logo.", "Água bem quente agora.", "Nas primeiras horas, frio e repouso. Se não firmar o pé, é caso de exame."),
			new Questao("Fiquei tempo demais no sol. Está tudo rodando…", "Sombra, água aos goles e pano molhado na nuca.", "Um café forte e continuar.", "Correr um pouco para passar.", "Primeiro sair do sol e esfriar o corpo. Se houver confusão ou desmaio, 192."),
			new Questao("Meu coração disparou, falta ar… acho que é medo, mas parece que vou morrer.", "Sentar junto, respirar devagar e não sair de perto.", "Dizer que é frescura.", "Deixar a pessoa sem companhia para se acalmar.", "Presença e respiração lenta ajudam. Se é a primeira vez ou não passa, é preciso avaliar: 192."),
			new Questao("Não comi nada hoje. Ficou tudo escuro de repente.", "Deitar, erguer as pernas e, já melhor, comer algo leve.", "Levantar depressa.", "Jogar água no rosto e seguir andando.", "Com as pernas erguidas o sangue volta. Comer só depois que a tontura passar."),
			new Questao("Comi camarão e a boca está inchando. Está difícil respirar…", "Ligar 192 agora e ficar junto.", "Esperar passar em casa.", "Dar um copo de leite.", "Alergia que dificulta a respiração é urgência. Não se espera."),
			new Questao("Bati a cabeça na prateleira. Não caí, mas estou com um galo.", "Gelo num pano, e observar: sono estranho ou vômito, vai ao hospital.", "Apertar o galo para baixar.", "Dormir já, sem avisar ninguém.", "Batida na cabeça pede observação por um dia inteiro.")};

	private static final Questao[] PRESSAO = {new Questao("O aparelho marcou 12 por 8. Isso é bom?", "Está ótima. Continue se cuidando.", "Está altíssima! Hospital já.", "Está baixa demais.", "Doze por oito é um valor comum em quem está bem."),
			new Questao("Deu 17 por 10. E eu nem sinto nada.", "Está alta. Descanse um pouco e procure o posto para acompanhar.", "Se não sente, não é nada.", "Tome o remédio de um vizinho.", "Pressão alta costuma ser silenciosa. Remédio, só com receita."),
			new Questao("Marcou 9 por 6, e estou com tontura.", "Está baixa. Sente, beba água e, se repetir, vá ao posto.", "Está perfeita, pode correr.", "Pule o almoço para melhorar.", "Pressão baixa com tontura pede descanso e água."),
			new Questao("Deu 13 por 8, mas subi a ladeira correndo.", "Espere cinco minutos sem se mexer e meça de novo.", "Anote assim mesmo: está doente.", "Suba a ladeira outra vez.", "Mede-se em repouso. Esforço e café mudam o número.")};

	private static final Questao[] REMEDIO = {new Questao("Aqui diz “de 8 em 8 horas”. São quantos por dia?", "Três.", "Oito.", "Um só, à noite.", "Vinte e quatro horas divididas por oito dão três."),
			new Questao("Já me sinto melhor. Posso parar o antibiótico?", "Não: tome até o último dia da receita.", "Pode, guarde o resto.", "Pode, e dê o resto a quem precisar.", "Parar antes deixa vivos os micróbios mais fortes."),
			new Questao("Esqueci o de ontem. Tomo dois agora?", "Não dobre. Siga o horário e pergunte ao posto.", "Dois de uma vez resolve.", "Três, para garantir.", "Dobrar a dose pode fazer mal."),
			new Questao("Onde eu guardo? No armário do banheiro?", "Num lugar seco, fresco e longe das crianças.", "No banheiro mesmo.", "Na janela, no sol.", "Calor e umidade estragam o remédio.")};

	/** Primeiro a história; depois, para onde encaminhar. */
	private static final Questao[] FAMILIA = {
			new Questao("Perdi o emprego faz dois meses. Tenho vergonha de contar em casa.", "Ir com você à agência de empregos, e uma cesta enquanto isso.", "Mandar procurar com mais vontade.", "Contar por você à família, sem avisar.", "Trabalho e comida primeiro, com a pessoa decidindo o que contar."),
			new Questao("Minha mãe esquece tudo. Eu cuido dela dia e noite, e não durmo.", "Consulta no posto e visitas do Lar de Idosos, para dividir o cuidado.", "Dizer que é obrigação de filho.", "Aconselhar a trancar a porta e sair.", "Quem cuida também precisa de cuidado."),
			new Questao("Meu menino parou de ir à escola. Diz que não serve para estudar.", "Ir juntos conversar com a escola, sem bronca, e pedir reforço.", "Castigo até ele voltar.", "Esperar ele crescer.", "Quase sempre há um motivo. Vale perguntar qual."),
			new Questao("Faz semanas que não converso com ninguém. Você é a primeira visita.", "Apresentar o grupo do centro comunitário e voltar na quinta.", "Dizer que é só sair mais.", "Deixar um folheto e ir embora.", "Companhia se constrói com presença e constância."),
			new Questao("Chegou esta carta. Eu… não sei ler direito.", "Ler junto agora e mostrar o curso de adultos da escola.", "Perguntar como chegou a essa idade assim.", "Mandar pedir a um vizinho.", "Aprender não tem idade, e ninguém deve sentir vergonha de começar.")};

	private static final Questao[] RUA = {new Questao("Não quero ir para lugar nenhum. Já me prometeram muita coisa.", "Sem pressa. Posso sentar um pouco?", "Você tem que ir, é para o seu bem.", "Então fique aí.", "Confiança vem antes do caminho."),
			new Questao("No abrigo separam a gente das coisas da gente…", "Suas coisas vão junto, e eu carrego uma parte.", "Coisa velha a gente joga fora.", "Lá não cabe bagagem.", "O que parece pouco pode ser tudo o que alguém tem."),
			new Questao("Eu tinha casa, sabia? E profissão.", "Quero ouvir. Me conta no caminho?", "Isso é passado.", "E por que perdeu?", "Uma história inteira merece mais que uma pergunta apressada.")};

	private static final Questao[] PRATO = {new Questao("Tenho pressão alta. O médico cortou o sal.", "Uma sopa sem sal, com bastante cheiro-verde.", "Sopa com linguiça.", "Só o pão salgado.", "Tempero verde dá gosto sem pesar na pressão."),
			new Questao("Os dentes não ajudam mais. Tem algo que eu consiga comer?", "Um caldo bem batido, morninho.", "Pão torrado.", "Milho na espiga.", "Caldo batido alimenta sem machucar."),
			new Questao("Não como carne. Dá para mim?", "Tem sopa de legumes com feijão.", "É só tirar a carne do prato.", "Hoje só tem com carne.", "Feijão sustenta, e o respeito também."),
			new Questao("É para mim e para o meu filho, que ficou com febre.", "Um prato aqui e outro bem tampado para levar.", "Só servimos quem está na fila.", "Volte com ele amanhã.", "Quem não pôde vir também tem fome."),
			new Questao("Posso repetir? Ontem não jantei.", "Claro. Pode repetir quantas vezes quiser.", "Uma vez por pessoa.", "Só se sobrar.", "Fome atrasada também conta.")};

	private static final Questao[] SANGUE = {new Questao("Eu? Morro de medo de agulha.", "É uma picada rápida, e fico com você o tempo todo.", "Deixe de bobagem.", "Então nem adianta conversar.", "Medo se atravessa melhor com companhia."),
			new Questao("Eu peso 45 quilos. Posso doar?", "Ainda não: é preciso pesar pelo menos 50. Mas pode chamar amigos.", "Pode, ninguém confere.", "Pode, se comer bastante antes.", "O peso mínimo protege quem doa."),
			new Questao("Doar não enfraquece a gente?", "O corpo repõe. É só comer, beber água e descansar no dia.", "Enfraquece, mas vale a pena.", "Só se você já for fraco.", "Em pouco tempo o organismo refaz o que foi doado."),
			new Questao("Estou com gripe, mas quero ajudar hoje.", "Espere sarar e venha depois. O posto diz quando.", "Venha assim mesmo.", "Tome um remédio e venha.", "Com febre ou gripe não se doa: protege quem recebe."),
			new Questao("Para que serve? Nem conheço ninguém doente.", "Uma doação pode ajudar até quatro pessoas que você nunca vai ver.", "Para ganhar lanche.", "Para nada, é só costume.", "O sangue é separado em partes, e cada uma ajuda alguém.")};

	static final String[] CAMINHO = {"Faz tempo que ninguém anda no meu passo.", "Eu tocava sanfona, sabia? Ainda sei de cabeça.", "Será que tem chuveiro quente?", "Aquela padaria sempre me deu pão no fim do dia."};
	static final String[] NO_TAXI = {"Você conhece bem essas ruas, hein?", "Pode abrir a janela? Gosto de vento.", "Aquela casa ali era da minha madrinha.", "Olha o sinal! Ah, você já tinha visto.", "Hoje a cidade está bonita."};

	private Falas() {
	}

	// ================================================================ Peças

	private static Vinculo laco(ServerPlayer p, Pessoa q) {
		return p.getData(RegistroConvivio.VINCULOS).de(q.id());
	}

	static Dialogo.Quadro fim(ServerPlayer p, Pessoa q, String fala, String motivo) {
		return new Dialogo.Quadro(fala, motivo, laco(p, q).confianca(), List.of());
	}

	static Dialogo.Opcao op(Atitude a, String texto, Supplier<Dialogo.Quadro> f) {
		return new Dialogo.Opcao(a, texto, -1, f);
	}

	private static String obrigado(Pessoa q) {
		return q.mulher() ? "Obrigada" : "Obrigado";
	}

	/** Pergunta com três respostas; a errada sai da lista e a pessoa dá outra chance. {@code certo} diz o que acontece no acerto. */
	static Dialogo.Quadro perguntar(ServerPlayer p, Pessoa q, Questao x, String antes, String motivo, long semente, List<String> fora, Runnable erro, Supplier<Dialogo.Quadro> certo) {
		List<String> v = new ArrayList<>(List.of(x.certo, x.errado, x.outro));
		java.util.Collections.shuffle(v, new java.util.Random(semente));
		v.removeAll(fora);
		List<Dialogo.Opcao> o = new ArrayList<>();
		for (String r : v)
			o.add(op(Atitude.NEUTRA, r, () -> {
				if (r.equals(x.certo))
					return certo.get();
				erro.run();
				List<String> f = new ArrayList<>(fora);
				f.add(r);
				return perguntar(p, q, x, "Hum… acho que não. Vamos pensar de novo: ", "Essa não ajudou. Tente outra.", semente, f, erro, certo);
			}));
		return new Dialogo.Quadro(antes + x.pede, motivo, laco(p, q).confianca(), o);
	}

	static Questao sorteio(Questao[] v, long semente, int i) {
		return v[(int) Math.floorMod((semente >>> 5) + i * 3L + (semente >>> 17) % v.length, (long) v.length)];
	}

	private static Dialogo.Quadro questao(ServerPlayer p, Servico s, int i, Pessoa q, Questao[] v, String antes, String depois) {
		Questao x = sorteio(v, s.semente(), i);
		return perguntar(p, q, x, antes, "", s.semente() + i, List.of(), () -> Servicos.errar(p), () -> {
			laco(p, q).aproximar(4);
			Servicos.feito(p, i);
			return fim(p, q, depois, x.porque);
		});
	}

	/** Entrega de um objeto que precisa estar com o jogador. */
	private static Dialogo.Quadro entrega(ServerPlayer p, int i, Pessoa q, Item item, String oi, String gentil, String pratico, String depois, String motivo) {
		Supplier<Dialogo.Quadro> f = () -> {
			if (!Servicos.tirar(p, item, 1))
				return fim(p, q, "Ué, mas cadê?", "O que você ia entregar precisa estar com você. Se perdeu, largue a tarefa pelo celular ou na agência.");
			laco(p, q).aproximar(3);
			Servicos.feito(p, i);
			return fim(p, q, depois, motivo);
		};
		return new Dialogo.Quadro(oi, "", laco(p, q).confianca(), List.of(op(Atitude.GENTIL, gentil, f), op(Atitude.PRATICA, pratico, f)));
	}

	// ================================================================ Tarefas

	static Dialogo.Quadro comecar(ServerPlayer p, Servico s, int i, Pessoa q) {
		String obg = obrigado(q);
		return switch (s.tipo()) {
			case CORRIDA, CORRIDA_COM_HORA, CORRIDA_COM_COMPRAS -> s.etapa() == 2 ? entrega(p, 0, q, RegistroOficios.SACOLA.get(), "Ufa! Sem você eu fazia três viagens.", "Deixo aqui na porta. Cuidado com os ovos!", "Aqui está a sacola.", obg + "! Fique com o troco.", "")
					: fim(p, q, "Você veio a pé? Eu preciso é de um carro!", "Chegue de carro e pare ao lado: a pessoa entra sozinha. Clique com a chave do táxi para trazê-lo.");
			case AULA -> questao(p, s, i, q, ESCOLA, "Posso perguntar? ", "Ah! Agora eu entendi de verdade.");
			case REFORCO -> new Dialogo.Quadro("Vieram da escola? Eu… larguei a matéria no meio. Acho que não sirvo para isso.", "", laco(p, q).confianca(), List.of(op(Atitude.GENTIL, "Todo mundo aprende em seu tempo. Vamos por partes?", () -> {
				laco(p, q).aproximar(5);
				return questao(p, s, i, q, ESCOLA, "Está bem. Me explica isto: ", "Era só isso? Eu achava que o problema era eu.");
			}), op(Atitude.DURA, "Se tivesse prestado atenção, não precisava.", () -> {
				Servicos.errar(p);
				laco(p, q).aproximar(-4);
				return questao(p, s, i, q, ESCOLA, "…Certo. A dúvida é esta: ", "Entendi. " + obg + ".");
			})));
			case CHAMADO -> questao(p, s, i, q, SOCORRO, "", "Está passando… " + obg + ". Que bom que você veio.");
			case PRESSAO -> questao(p, s, i, q, PRESSAO, "", obg + "! Vou contar lá em casa.");
			case REMEDIOS -> {
				if (Servicos.contar(p, RegistroOficios.REMEDIOS.get()) == 0)
					yield fim(p, q, "E o remédio, veio com você?", "O pacote precisa estar com você. Se perdeu, largue a tarefa e pegue outra.");
				Questao x = sorteio(REMEDIO, s.semente(), 0);
				yield perguntar(p, q, x, "Ah, meu remédio! Mas me tira uma dúvida. ", "", s.semente(), List.of(), () -> Servicos.errar(p), () -> {
					Servicos.tirar(p, RegistroOficios.REMEDIOS.get(), 1);
					laco(p, q).aproximar(5);
					Servicos.feito(p, i);
					return fim(p, q, obg + ". Assim eu tomo sem medo de errar.", x.porque);
				});
			}
			case MARMITAS -> entrega(p, i, q, RegistroOficios.MARMITA.get(), "Que cheiro bom! É a minha marmita?", "É sua, e está quentinha. Bom apetite!", "Marmita. Pode conferir.", "Hoje eu almoço sentado, que luxo!".replace("sentado", q.mulher() ? "sentada" : "sentado"), "");
			case FEIRA -> feira(p, s, q);
			case REPORTAGEM -> reportagem(p, s, i, q);
			case JORNAIS -> entrega(p, i, q, RegistroOficios.JORNAL.get(), "É o jornal de hoje? Eu começo pelas notícias boas.", "Tem uma na primeira página. Boa leitura!", "Edição do dia.", "Depois eu passo para a vizinha. Jornal bom roda a rua inteira.", "");
			case VISITA -> new Dialogo.Quadro("Entre, não repare a bagunça. Nem sei por onde começar…", "", laco(p, q).confianca(), List.of(op(Atitude.SILENCIO, "(Sentar e escutar, sem interromper)", () -> {
				laco(p, q).aproximar(6);
				return questao(p, s, i, q, FAMILIA, "", "Você escutou até o fim. Isso já me ajudou. " + obg + ".");
			}), op(Atitude.PRATICA, "Tenho pouco tempo. Qual é o problema?", () -> {
				Servicos.errar(p);
				return questao(p, s, i, q, FAMILIA, "Ah. Então eu resumo. ", "Está bem. " + obg + " pela visita.");
			})));
			case CESTA -> entrega(p, i, q, Pauta.leva(Tarefa.CESTA), "Uma cesta? Mas eu não pedi… Tem gente precisando mais.", "Hoje é a sua vez. Um dia você ajuda outra pessoa.", "Seu nome está na lista. Pode ficar com ela.",
					"Então faço questão: quando eu melhorar, quero ajudar a montar as próximas.", "Ajudar com delicadeza também é ajuda.");
			case ACOLHER -> {
				Questao x = sorteio(RUA, s.semente(), 0);
				yield perguntar(p, q, x, "", "", s.semente(), List.of(), () -> Servicos.errar(p), () -> {
					laco(p, q).aproximar(6);
					Carreira.de(p).servico = s.etapa(1);
					Carreira.salvar(p);
					Servicos.guiar(p, s.etapa(1));
					Servicos.hud(p);
					return fim(p, q, "Está bem. Eu vou com você. Mas anda devagar, que a perna reclama.", x.porque);
				});
			}
			case SOPA -> questao(p, s, i, q, PRATO, "Boa tarde! ", "Que prato bonito. Deus lhe pague, ou quem você preferir.");
			case CONVITE -> questao(p, s, i, q, SANGUE, "Doar sangue? ", "Sabe que me convenceu a pensar nisso?");
			default -> fim(p, q, "Bom trabalho por aí!", "");
		};
	}

	private static Dialogo.Quadro feira(ServerPlayer p, Servico s, Pessoa q) {
		Object[][] f = Pauta.feira(s.semente());
		Item a = (Item) f[0][0], b = (Item) f[1][0];
		int na = (int) f[0][1], nb = (int) f[1][1];
		String lista = na + " " + f[0][2] + " e " + nb + " " + f[1][2];
		if (Servicos.contar(p, a) < na || Servicos.contar(p, b) < nb)
			return fim(p, q, "Preciso de " + lista + " para o jantar.", "Vale comprar no mercado ou colher. Você tem " + Servicos.contar(p, a) + " e " + Servicos.contar(p, b) + ".");
		return new Dialogo.Quadro("Trouxe tudo? Deixa eu ver… " + lista + "!", "", laco(p, q).confianca(), List.of(op(Atitude.PRATICA, "Escolhi os mais bonitos.", () -> {
			if (!Servicos.tirar(p, a, na) || !Servicos.tirar(p, b, nb))
				return fim(p, q, "Ué, sumiu um pouco no caminho?", "");
			int custo = (na + nb) * 2;
			Carteira.guardar(p, custo);
			laco(p, q).aproximar(3);
			Servicos.feito(p, 0);
			return fim(p, q, "Com isso o jantar está garantido!", "Além do pagamento, a cozinha devolveu " + Carteira.nome(custo) + " da compra.");
		}), op(Atitude.SAIR, "Ainda vou escolher melhor.", () -> fim(p, q, "Tudo bem, o fogo espera.", ""))));
	}

	/** Duas testemunhas; na última, a manchete, que sai no jornal da cidade. */
	private static Dialogo.Quadro reportagem(ServerPlayer p, Servico s, int i, Pessoa q) {
		var c = Enderecos.cidade(p.level(), p.position());
		var n = c == null ? null : Jornal.fato(p.level(), c, net.minecraft.util.RandomSource.create(s.semente()));
		String fato = n == null ? "A calçada daqui alaga quando chove, e os vizinhos se juntaram para limpar o bueiro." : n.texto();
		String[] conta = {"Olha, eu estava na janela. Foi assim: " + fato, "Confirmo. " + fato + " E o povo daqui ajudou, viu?"};
		return new Dialogo.Quadro("É para o jornal? Pode perguntar.", "", laco(p, q).confianca(), List.of(op(Atitude.CURIOSA, "O que aconteceu, nas suas palavras?", () -> {
			laco(p, q).aproximar(3);
			return ouvir(p, s, i, q, conta[i % 2], fato);
		}), op(Atitude.DURA, "Foi um desastre, não foi? Diga que foi.", () -> {
			Servicos.errar(p);
			return ouvir(p, s, i, q, "Ei, não ponha palavra na minha boca. " + conta[i % 2], fato);
		})));
	}

	private static Dialogo.Quadro ouvir(ServerPlayer p, Servico s, int i, Pessoa q, String fala, String fato) {
		if (Servicos.atual(p).faltam() > 1) {
			return new Dialogo.Quadro(fala, "", laco(p, q).confianca(), List.of(op(Atitude.GENTIL, "Anotado. Posso citar o seu nome?", () -> {
				Servicos.feito(p, i);
				return fim(p, q, "Pode! " + q.nomeCompleto() + ". Pode escrever aí.", "Falta ouvir a outra pessoa.");
			}), op(Atitude.SINCERA, "Anotado. Sem o seu nome, se preferir.", () -> {
				Servicos.feito(p, i);
				return fim(p, q, "Prefiro. Agradeço o cuidado.", "Falta ouvir a outra pessoa.");
			})));
		}
		List<Dialogo.Opcao> o = new ArrayList<>();
		o.add(op(Atitude.SINCERA, "Manchete: “Vizinhos contam: " + curta(fato) + "”", () -> publicar(p, i, q, "Reportagem de " + p.getName().getString() + ": vizinhos confirmam o que se comentava. " + fato, true)));
		o.add(op(Atitude.CURIOSA, "Manchete: “Bairro se une e dá exemplo”", () -> publicar(p, i, q, "Reportagem de " + p.getName().getString() + ": “Aqui ninguém fica sem ajuda”, diz " + q.nomeCompleto() + ".", true)));
		o.add(op(Atitude.DURA, "Manchete: “Pânico! Cidade à beira do caos!”", () -> publicar(p, i, q, "", false)));
		return new Dialogo.Quadro(fala, "Você ouviu as duas pessoas. Que manchete vai para a primeira página?", laco(p, q).confianca(), o);
	}

	private static String curta(String t) {
		String s = t.endsWith(".") ? t.substring(0, t.length() - 1) : t;
		return s.length() > 70 ? s.substring(0, 67).stripTrailing() + "…" : s;
	}

	private static Dialogo.Quadro publicar(ServerPlayer p, int i, Pessoa q, String texto, boolean verdade) {
		if (!verdade) {
			Servicos.errar(p);
			Servicos.feito(p, i);
			return fim(p, q, "Caos? Mas eu não disse nada disso…", "A redação trocou a manchete. Susto vende um dia; confiança vende sempre.");
		}
		Cidades.noticiar(p.level(), p.position(), texto);
		Servicos.feito(p, i);
		return fim(p, q, "Vou comprar três exemplares!", "Sai no jornal de hoje. Leia na banca ou no celular.");
	}
}
