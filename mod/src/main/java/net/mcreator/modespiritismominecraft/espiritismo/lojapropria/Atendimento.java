package net.mcreator.modespiritismominecraft.espiritismo.lojapropria;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Opcao;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Quadro;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.lojapropria.Fregueses.Fase;
import net.mcreator.modespiritismominecraft.espiritismo.lojapropria.Fregueses.Freguesa;
import net.mcreator.modespiritismominecraft.espiritismo.lojapropria.Fregueses.Quer;

import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

/**
 * As conversas do balcão: venda, pechincha, fiado, pedido especial e os dilemas. Cada desfecho passa por {@code g.resolver()}, que só vale
 * uma vez. O que pesa é a honestidade e a atenção; dar dinheiro não compra evolução.
 */
final class Atendimento {
	private Atendimento() {
	}

	static void clicar(ServerPlayer p, Freguesa g) {
		LojaDona o = g.c.o;
		if (g.fase == Fase.SAI)
			return;
		if (!o.dono.equals(p.getUUID()))
			Rodas.balao(g.f, "Estou fazendo compras. Esta loja é de " + o.nomeDono + ".", 60, 0);
		else if (g.fase == Fase.NO_CAIXA && !g.resolvida && !possivel(o, g.quer)) {
			g.resolver();
			Rodas.balao(g.f, "Ah, acabou tudo? Volto outro dia.", 70, 0);
		} else if (g.fase == Fase.NO_CAIXA && !g.resolvida)
			Conversas.roteiro(p, g.f, g.quem, "no balcão", () -> quadro(p, g));
		else if (g.fase == Fase.OLHA && !g.resolvida) {
			boolean novo = Moralidade.pronto(p, "loja_ola:" + g.quem.id(), 18000);
			if (novo)
				perto(p, g, 1);
			Rodas.balao(g.f, novo ? "Que atendimento! Já vou ao balcão." : "Estou só escolhendo, já vou ao balcão.", 70, 0);
		}
	}

	/** Como a conversa começa, conforme o que a pessoa quer. */
	static Quadro quadro(ServerPlayer p, Freguesa g) {
		return switch (g.quer) {
			case COMPRAR -> venda(p, g);
			case PECHINCHA -> pechincha(p, g);
			case FIADO -> fiado(p, g);
			case ESPECIAL -> especial(p, g);
			case TROCO -> troco(p, g);
			case SEM_DINHEIRO -> semDinheiro(p, g);
			case DEFEITO -> defeito(p, g);
			case BAZAR -> bazar(p, g);
			case PROCEDENCIA -> procedencia(p, g);
		};
	}

	// ================================================================ Peças

	private static Opcao op(Atitude a, String texto, Supplier<Quadro> f) {
		return new Opcao(a, texto, -1, f);
	}

	private static int confianca(ServerPlayer p, Freguesa g) {
		return p.getData(RegistroConvivio.VINCULOS).de(g.quem.id()).confianca();
	}

	private static void perto(ServerPlayer p, Freguesa g, int n) {
		p.getData(RegistroConvivio.VINCULOS).de(g.quem.id()).aproximar(n);
	}

	private static Quadro abre(ServerPlayer p, Freguesa g, String fala, Opcao... o) {
		return new Quadro(fala, "", confianca(p, g), List.of(o));
	}

	private static Quadro fim(ServerPlayer p, Freguesa g, String fala, String motivo) {
		return new Quadro(fala, motivo, confianca(p, g), List.of());
	}

	private static String brigado(Freguesa g) {
		return g.quem.mulher() ? "Obrigada" : "Obrigado";
	}

	/** Fecha a venda pelo valor combinado; se a mercadoria acabou no meio da conversa, diz isso. */
	private static Quadro fecha(ServerPlayer p, Freguesa g, int valor, String fala, String motivo) {
		return Fregueses.vender(g, valor, "") ? fim(p, g, fala, motivo) : fim(p, g, "Ah, acabou agora mesmo? Fica para a próxima.", "Faltou estoque.");
	}

	private static String leva(Freguesa g) {
		LojaDona.Produto x = g.c.o.produto(g.produto);
		return x == null ? "isto" : g.porcoes * g.c.o.artigo(x).porcao() + " × " + Conta.nome(x.item);
	}

	private static void bem(ServerPlayer p, String motivo) {
		if (Moralidade.pronto(p, "loja_bem", 12000))
			Moralidade.ganhoRotina(p, 1, motivo);
	}

	// ================================================================ Movimento comum

	private static Quadro venda(ServerPlayer p, Freguesa g) {
		LojaDona o = g.c.o;
		int menos = Math.max(1, g.valor * 9 / 10);
		return abre(p, g, "Vou levar " + leva(g) + ". Quanto fica?",
				op(Atitude.GENTIL, "São " + Carteira.nome(g.valor) + ". Volte sempre!", () -> {
					if (Moralidade.pronto(p, "loja_v:" + g.quem.id(), 12000))
						perto(p, g, 2);
					return fecha(p, g, g.valor, brigado(g) + "! Gosto de ser bem " + (g.quem.mulher() ? "atendida." : "atendido."), "");
				}),
				op(Atitude.CURIOSA, "Já viu o que mais chegou esta semana?", () -> {
					LojaDona.Produto x = g.c.o.produto(g.produto);
					boolean mais = x != null && o.artigo(x) != null && x.quantos >= (g.porcoes + 1) * o.artigo(x).porcao() && g.c.l.getRandom().nextInt(100) < 45 + o.confianca / 4;
					if (mais) {
						g.valor += x.preco;
						g.porcoes++;
					}
					return fecha(p, g, g.valor, mais ? "Olha, me convenceu: levo mais um!" : "Hoje é só isso mesmo, mas valeu a dica.", mais ? "Uma porção a mais." : "");
				}),
				op(Atitude.GENTIL, "Hoje faço por " + Carteira.nome(menos) + ".", () -> {
					if (Moralidade.pronto(p, "loja_v:" + g.quem.id(), 12000))
						perto(p, g, 4);
					if (Moralidade.pronto(p, "loja_agrado", 6000))
						o.confiar(1);
					return fecha(p, g, menos, "Que gentileza! Vou contar lá na rua.", "Um agrado que o bairro comenta.");
				}));
	}

	private static Quadro pechincha(ServerPlayer p, Freguesa g) {
		LojaDona o = g.c.o;
		int quer = Math.max(1, g.valor * 8 / 10), meio = Math.max(1, (quer + g.valor + 1) / 2);
		int firme = Math.clamp(35 + o.confianca / 2, 20, 85);
		return abre(p, g, "Gostei de " + leva(g) + ", mas " + g.valor + " pesa no meu bolso. Faz por " + quer + "?",
				op(Atitude.GENTIL, "Fechado, " + Carteira.nome(quer) + ".", () -> {
					if (Moralidade.pronto(p, "loja_v:" + g.quem.id(), 12000))
						perto(p, g, 3);
					return fecha(p, g, quer, "Negócio fechado! " + brigado(g) + ".", "");
				}),
				new Opcao(Atitude.PRATICA, "Que tal no meio do caminho: " + meio + "?", 80, () -> g.c.l.getRandom().nextInt(100) < 80 ? fecha(p, g, meio, "Assim fica bom para nós dois.", "Bom acordo.") : naoLeva(p, g, "Ainda não dá para mim. Fica para outro dia.")),
				new Opcao(Atitude.SINCERA, "Este é o preço justo. Olhe como é bem feito.", firme, () -> g.c.l.getRandom().nextInt(100) < firme ? fecha(p, g, g.valor, "É, qualidade se paga. Vou levar.", "A confiança na loja ajudou.") : naoLeva(p, g, "Entendo. Vou juntar mais um pouco e volto.")));
	}

	private static Quadro naoLeva(ServerPlayer p, Freguesa g, String fala) {
		g.resolver();
		return fim(p, g, fala, "");
	}

	private static Quadro fiado(ServerPlayer p, Freguesa g) {
		LojaDona o = g.c.o;
		int metade = g.valor / 2;
		if (o.fiados.size() >= 8)
			return fechaSemFiado(p, g);
		return abre(p, g, "Que vergonha… Saí sem dinheiro. Posso levar " + leva(g) + " e pagar daqui a uns dias?",
				op(Atitude.GENTIL, "Claro! Anoto aqui: " + Carteira.nome(g.valor) + ".", () -> anotar(p, g, 0)),
				op(Atitude.PRATICA, "Paga " + metade + " agora e o resto depois?", () -> anotar(p, g, metade)),
				op(Atitude.SINCERA, "Fiado eu não consigo, mas separo para você.", () -> naoLeva(p, g, "Tudo bem, obrigad" + (g.quem.mulher() ? "a" : "o") + " por separar. Volto com o dinheiro.")));
	}

	private static Quadro fechaSemFiado(ServerPlayer p, Freguesa g) {
		return abre(p, g, "Saí sem dinheiro… mas vi que o seu caderno de fiado já está cheio. Volto depois!", op(Atitude.GENTIL, "Quando puder. Até logo!", () -> naoLeva(p, g, "Até logo!")));
	}

	private static Quadro anotar(ServerPlayer p, Freguesa g, int agora) {
		int resto = g.valor - agora;
		if (!Fregueses.vender(g, agora, ""))
			return fim(p, g, "Ah, acabou? Fica para a próxima.", "Faltou estoque.");
		LojaDona o = g.c.o;
		o.fiados.add(new LojaDona.Fiado(g.quem.id(), resto, o.dia + 2 + g.c.l.getRandom().nextInt(3), false));
		o.confiar(1);
		perto(p, g, 4);
		return fim(p, g, "Palavra dada! Venho acertar assim que puder.", "No caderno: " + Carteira.nome(resto) + ".");
	}

	private static Quadro especial(ServerPlayer p, Freguesa g) {
		LojaDona o = g.c.o;
		RandomSource r = RandomSource.create(g.quem.id() + o.dia);
		Ramo.Artigo a = o.ramo.artigos.get(r.nextInt(o.ramo.artigos.size()));
		int n = a.justo() >= 40 ? 1 : 3 + r.nextInt(4), paga = (int) Math.ceil(n * a.justo() * 1.15);
		String que = n * a.porcao() + " × " + Conta.nome(a.id());
		return abre(p, g, "Vai ter festa lá em casa. Você consegue " + que + " em quatro dias? Pago " + Carteira.nome(paga) + ".",
				op(Atitude.PRATICA, "Pode contar comigo.", () -> {
					if (o.especiais.size() >= 4)
						return naoLeva(p, g, "Você já tem muitas encomendas anotadas… Deixo para a próxima.");
					if (g.resolver()) {
						o.especiais.add(new LojaDona.Especial(g.quem.id(), a.id(), n * a.porcao(), paga, o.dia + 4));
						o.recado(g.quem.nomeCompleto() + " encomendou " + que + ". Deixe no estoque: vem buscar de manhã.");
					}
					return fim(p, g, "Que alívio! Passo de manhã para buscar.", "Pedido especial anotado: tenha " + que + " no estoque.");
				}),
				op(Atitude.SINCERA, "Não consigo a tempo. Melhor avisar já.", () -> naoLeva(p, g, "Prefiro assim, com sinceridade. Vou procurar outra loja.")));
	}

	// ================================================================ Dilemas

	private static Quadro troco(ServerPlayer p, Freguesa g) {
		LojaDona o = g.c.o;
		List<LojaDona.Produto> l = o.naPrateleira();
		LojaDona.Produto x = l.get((int) Math.floorMod(g.quem.id(), l.size()));
		g.produto = x.id;
		g.porcoes = 1;
		g.valor = x.preco;
		int deu = (g.valor / 10 + 2) * 10, sobra = deu - g.valor;
		return abre(p, g, "Levo " + leva(g) + ". Aqui está, certinho!  (São " + deu + " vinténs; o preço é " + g.valor + ".)",
				op(Atitude.SINCERA, "Espere: o seu troco são " + Carteira.nome(sobra) + ".", () -> {
					Quadro q = fecha(p, g, g.valor, "Nem percebi! Ainda bem que vim aqui.", "Honestidade que o bairro lembra.");
					o.confiar(3);
					perto(p, g, 6);
					bem(p, "Devolveu o troco");
					return q;
				}),
				op(Atitude.SILENCIO, "(Guardar a diferença e não dizer nada)", () -> abre(p, g, "Ué… acho que me atrapalhei nas contas. Eu dei quanto mesmo?",
						op(Atitude.SINCERA, "Deu a mais. Desculpe, aqui está o troco.", () -> {
							o.confiar(1);
							return fecha(p, g, g.valor, "Acontece. Que bom que você falou.", "Sempre há tempo de acertar.");
						}),
						op(Atitude.DURA, "Deu certinho.", () -> {
							Quadro q = fecha(p, g, deu, "Hum… está bem, então.", "Ficou uma dúvida no ar, e dúvida corre pela rua.");
							o.confiar(-4);
							Moralidade.alterar(p, -1, "Ficou com o troco");
							o.recado("Alguém saiu fazendo contas nos dedos. A confiança se refaz com o tempo.");
							return q;
						}))));
	}

	/** O que há de mais simples na prateleira. */
	private static LojaDona.Produto simples(LojaDona o) {
		return o.naPrateleira().stream().min(Comparator.comparingInt(x -> x.preco)).orElse(null);
	}

	private static Quadro semDinheiro(ServerPlayer p, Freguesa g) {
		LojaDona o = g.c.o;
		LojaDona.Produto x = simples(o);
		g.produto = x.id;
		g.porcoes = 1;
		g.valor = x.preco;
		int metade = Math.max(1, g.valor / 2);
		return abre(p, g, "Perdi o serviço este mês e as contas não fecham. Eu precisava de " + leva(g) + ", mas não tenho como pagar.",
				op(Atitude.GENTIL, "Leve. Hoje é por conta da casa.", () -> {
					Quadro q = fecha(p, g, 0, "Não vou esquecer isso. Quando eu puder, ajudo alguém também.", "Atenção na hora certa.");
					o.confiar(3);
					perto(p, g, 10);
					bem(p, "Acolheu quem precisava");
					return q;
				}),
				op(Atitude.PRATICA, "Anoto, e você paga quando puder.", () -> o.fiados.size() >= 8 ? naoLeva(p, g, "Seu caderno já está cheio. Fico agradecid" + (g.quem.mulher() ? "a" : "o") + " mesmo assim.") : anotar(p, g, 0)),
				op(Atitude.PRATICA, "Faço por " + Carteira.nome(metade) + ". Ajuda?", () -> {
					o.confiar(1);
					perto(p, g, 4);
					return fecha(p, g, metade, "Isso eu consigo. " + brigado(g) + "!", "");
				}),
				op(Atitude.SINCERA, "Hoje não consigo ajudar. Torço por você.", () -> naoLeva(p, g, "Eu entendo, loja também tem conta para pagar. " + brigado(g) + " por me ouvir.")));
	}

	private static Quadro defeito(ServerPlayer p, Freguesa g) {
		LojaDona o = g.c.o;
		LojaDona.Produto x = simples(o);
		g.produto = x.id;
		g.porcoes = 1;
		g.valor = x.preco;
		String nome = Conta.nome(x.item);
		String que = switch (o.ramo) {
			case PADARIA, MERCEARIA -> "veio passado";
			case FLORICULTURA -> "murchou no mesmo dia";
			case ROUPAS -> "descosturou logo";
			default -> "veio com defeito";
		};
		return abre(p, g, "Comprei aqui e " + que + ": " + nome + ". O que a gente faz?",
				op(Atitude.GENTIL, "Desculpe! Leve outro agora mesmo.", () -> {
					Quadro q = fecha(p, g, 0, "Resolvido na hora! É por isso que eu volto.", "Uma troca bem feita vale propaganda.");
					o.confiar(2);
					perto(p, g, 4);
					bem(p, "Reconheceu o defeito");
					return q;
				}),
				op(Atitude.PRATICA, "Devolvo o seu dinheiro: " + Carteira.nome(g.valor) + ".", () -> {
					if (!o.gasta(g.valor))
						return abre(p, g, "A gaveta está vazia? Então uma troca me serve.", op(Atitude.GENTIL, "Combinado, leve outro.", () -> {
							o.confiar(2);
							return fecha(p, g, 0, "Ficou ótimo assim.", "");
						}));
					g.resolver();
					o.hoje().outros += g.valor;
					o.confiar(2);
					return fim(p, g, "Certo e justo. " + brigado(g) + ".", "A gaveta devolveu " + Carteira.nome(g.valor) + ".");
				}),
				op(Atitude.DURA, "Depois que sai da loja, não é comigo.", () -> {
					g.resolver();
					o.confiar(-4);
					perto(p, g, -4);
					o.recado("Uma reclamação ficou sem resposta. Ainda dá para melhorar o atendimento.");
					return fim(p, g, "Eu esperava outra resposta. Boa tarde.", "Quem compra conta aos vizinhos.");
				}));
	}

	private static Quadro bazar(ServerPlayer p, Freguesa g) {
		LojaDona o = g.c.o;
		LojaDona.Produto x = o.naPrateleira().stream().max(Comparator.comparingInt(y -> y.quantos)).orElse(null);
		g.produto = x.id;
		g.porcoes = Math.min(3, x.quantos / o.artigo(x).porcao());
		g.valor = 0;
		return abre(p, g, "Estamos montando o bazar do abrigo do bairro. A sua loja quer participar? Qualquer jeito ajuda.",
				op(Atitude.GENTIL, "Leve " + leva(g) + " para o bazar.", () -> {
					Quadro q = fecha(p, g, 0, "Isso vai fazer diferença! Coloco o nome da loja no cartaz.", "O bairro inteiro vê o gesto.");
					o.confiar(3);
					perto(p, g, 4);
					return q;
				}),
				op(Atitude.PRATICA, "Dou 10 vinténs da gaveta.", () -> {
					if (!o.gasta(10))
						return naoLeva(p, g, "A gaveta está vazia hoje? Não se preocupe, a intenção já alegra.");
					g.resolver();
					o.hoje().outros += 10;
					o.confiar(2);
					return fim(p, g, "Todo vintém conta. " + brigado(g) + "!", "");
				}),
				op(Atitude.CURIOSA, "Deixe uma caixa de coleta aqui no balcão.", () -> {
					g.resolver();
					o.confiar(2);
					bem(p, "Abriu espaço para o bazar");
					return fim(p, g, "Boa ideia! Assim todo mundo pode ajudar um pouco.", "Ajudar também é abrir espaço.");
				}),
				op(Atitude.SINCERA, "Neste mês não consigo.", () -> naoLeva(p, g, "Sem problema nenhum! Passo de novo no próximo.")));
	}

	private static Quadro procedencia(ServerPlayer p, Freguesa g) {
		LojaDona o = g.c.o;
		Ramo.Artigo a = o.ramo.artigos.get((int) Math.floorMod(g.quem.id(), o.ramo.artigos.size()));
		int n = a.justo() >= 40 ? 2 : 6, preco = Math.max(1, n * a.justo() * 3 / 10);
		String que = n * a.porcao() + " × " + Conta.nome(a.id());
		Supplier<Quadro> recusa = () -> {
			if (g.resolver()) {
				o.confiar(2);
				bem(p, "Recusou mercadoria sem origem");
			}
			return fim(p, g, "Você tem razão. Vou devolver para quem me passou e procurar outro serviço.", "Negócio limpo dá sono tranquilo.");
		};
		Opcao comprar = op(Atitude.PRATICA, "Compro por " + Carteira.nome(preco) + ".", () -> {
			if (o.cabe(a.id()) < n * a.porcao() || !o.gasta(preco))
				return naoLeva(p, g, "Sem dinheiro na gaveta ou sem espaço? Então deixa.");
			g.resolver(); // comprado: vale uma vez só, e o bairro já desconfia
			o.confiar(-4);
			int veio = o.guardar(a.id(), n * a.porcao());
			o.hoje().compras += preco;
			return abre(p, g, "Fechado. Só não comente por aí… Era da loja de outra rua.",
					op(Atitude.SINCERA, "Então vou devolver a quem é de direito.", () -> {
						LojaDona.Produto x = o.produto(a.id());
						if (x != null)
							o.tirar(x, veio);
						o.confiar(8);
						bem(p, "Devolveu a mercadoria");
						o.recado("A outra loja recebeu a mercadoria de volta e mandou agradecer.");
						return fim(p, g, "Nunca vi ninguém fazer isso. Me fez pensar.", "Voltar atrás também é coragem.");
					}),
					op(Atitude.SILENCIO, "(Ficar com a mercadoria)", () -> {
						Moralidade.alterar(p, -1, "Ficou com mercadoria alheia");
						o.recado("Na rua se comenta que sumiu mercadoria de outra loja. Ainda dá para reparar com boas ações.");
						return fim(p, g, "Então até.", "O barato pesou.");
					}));
		});
		return abre(p, g, "Tenho " + que + " por " + preco + " vinténs. Baratinho, mas sem nota. Quer?",
				op(Atitude.SINCERA, "Sem saber de onde vem, não compro.", recusa),
				op(Atitude.CURIOSA, "De onde veio isso?", () -> abre(p, g, "Olha… me passaram e pediram para não perguntar. Eu estou precisando do dinheiro.", op(Atitude.GENTIL, "Assim não. Mas a feira contrata: quer que eu indique você?", () -> {
					perto(p, g, 6);
					return recusa.get();
				}), comprar)),
				comprar);
	}

	// ================================================================ Equipe

	static void equipe(ServerPlayer p, Fregueses.Cena c, LojaDona.Empregado e, FiguraEntity f) {
		var q = f.pessoa();
		LojaDona o = c.o;
		if (!o.dono.equals(p.getUUID())) {
			Rodas.balao(f, "Que bom receber você! Fique à vontade.", 60, 0);
			return;
		}
		Conversas.roteiro(p, f, q, "na sua loja", () -> {
			String fala = e.devido > 0 ? "Sei que o mês apertou. Quando der, a gente acerta o que ficou." : e.animo < 25 ? "Ando sem fôlego, para ser sincer" + (q.mulher() ? "a" : "o") + "." : e.animo < 60 ? "Tudo andando por aqui. E você?" : "Bom dia de trabalho! O pessoal está gostando da loja.";
			int v = p.getData(RegistroConvivio.VINCULOS).de(e.id).confianca();
			return new Quadro(fala, "Ânimo: " + e.animo + " de 100", v, List.of(
					op(Atitude.GENTIL, "Como você está de verdade?", () -> {
						boolean novo = e.conversa != o.dia;
						if (novo) {
							e.conversa = o.dia;
							e.animo = Math.min(100, e.animo + 8);
							p.getData(RegistroConvivio.VINCULOS).de(e.id).aproximar(3);
						}
						String diz = !e.folga ? "Uma folga por semana me faria bem." : e.salario < e.pede ? "O salário está um pouco curto para as contas de casa." : e.devido > 0 ? "Preocupad" + (q.mulher() ? "a" : "o") + " com as contas, mas confio em você." : "Bem! Gosto de trabalhar onde me perguntam isso.";
						return new Quadro(diz, novo ? "Ouvir faz bem: ânimo " + e.animo + "." : "Vocês já conversaram hoje.", p.getData(RegistroConvivio.VINCULOS).de(e.id).confianca(), List.of());
					}),
					op(Atitude.CURIOSA, "O que os fregueses têm dito?", () -> new Quadro(dizem(o), "Confiança do bairro: " + o.confianca + " de 100", v, List.of()))));
		});
	}

	/** O que a equipe ouviu: aponta o que mais falta melhorar. */
	static String dizem(LojaDona o) {
		LojaDona.Produto caro = o.naPrateleira().stream().filter(x -> x.preco > o.artigo(x).justo() * 1.25).max(Comparator.comparingDouble(x -> x.preco / (double) o.artigo(x).justo())).orElse(null);
		LojaDona.Produto falta = o.produtos.stream().filter(x -> o.artigo(x) != null && x.quantos < o.artigo(x).porcao()).findFirst().orElse(null);
		return caro != null ? "Acham caro: " + Conta.nome(caro.item) + "." : falta != null ? "Perguntaram por " + Conta.nome(falta.item) + ", e acabou." : o.naPrateleira().size() < 4 ? "Gostam daqui, mas queriam mais variedade." : o.confianca < 40 ? "Ainda estão conhecendo a gente. Paciência e preço justo." : "Só elogio! Dizem que aqui se compra com calma.";
	}

	/** Dilema só começa se há o que ele precisa na prateleira. */
	static boolean possivel(LojaDona o, Quer q) {
		return q == Quer.PROCEDENCIA || q == Quer.ESPECIAL || !o.naPrateleira().isEmpty();
	}
}
