package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Caderno.Pendencia;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Caderno.Tipo;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Opcao;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Quadro;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Faculdade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** O que uma conversa ganha quando a pessoa tem casa, família, humor, planos e memória do que foi combinado. */
final class Assuntos implements Dialogo.Extras {
	final ServerPlayer sp;
	final ServerLevel l;
	final Vec3 onde;
	final Pessoa p;
	final Vinculo v;
	final Caderno c;
	final int hoje;
	Humor.Estado humor;
	private boolean falouHumor, consolou;

	Assuntos(ServerPlayer sp, Vec3 onde, Pessoa p, Vinculo v) {
		this.sp = sp;
		this.onde = onde;
		this.p = p;
		this.v = v;
		l = sp.level();
		c = Caderno.de(sp);
		hoje = Cidades.dia(l);
		humor = Humor.de(l, onde, p);
	}

	@Override
	public int tato() {
		return humor.humor().tato + (consolou ? 8 : 0);
	}

	@Override
	public void soube(int bits) {
		c.soube(p.id(), bits);
	}

	String sobre(String modelo, Pessoa o) {
		return p.falar(modelo, o, "alvo", o.nome(), "dono", p.nome());
	}

	String mudou(int d) {
		return (d >= 0 ? "Confiança +" + d : "Confiança −" + -d) + ".";
	}

	static Opcao op(Atitude a, String texto, Supplier<Quadro> f) {
		return new Opcao(a, texto, -1, f);
	}

	// ================================================================ Chegada

	@Override
	@Nullable
	public Quadro abrir(Dialogo d) {
		Pendencia x = c.pendente(Tipo.PROMESSA, p.id());
		if (x != null && hoje >= x.dia()) {
			c.resolver(x);
			if (hoje == x.dia())
				return d.centro(d.um("Você veio! Eu disse em casa: vem, sim. E veio.", "Olha só, palavra cumprida! Guardei um pedaço de bolo para você.", "Eu estava de olho na esquina desde cedo. Que bom que você veio!"), "Promessa cumprida. " + mudou(v.mudar(12)));
			int perdeu = v.mudar(-8);
			return d.quadro(d.um("Fiquei te esperando. Até pus mais água no café.", "Você disse que vinha. Eu contei até os ônibus que passaram."), "A promessa era para " + (hoje - x.dia() == 1 ? "ontem" : (hoje - x.dia()) + " dias atrás") + ". " + mudou(perdeu), List.of(
					op(Atitude.SINCERA, "Prometi e não vim. Desculpa.", () -> d.centro(d.um("Está bem. Dói menos quando a pessoa assume.", "Passou. Da próxima vez, só manda um recado."), mudou(v.mudar(7)))),
					op(Atitude.GENTIL, "Você ficou esperando por minha causa. Como foi o seu dia?", () -> d.centro(d.um("Foi comprido. Mas agora melhorou.", "Teve chuva, teve pão queimado e teve você não vindo. Agora está tudo em ordem."), mudou(v.mudar(6)))),
					op(Atitude.DURA, "Era só uma conversa, não era?", () -> d.centro(d.um("Para mim não era só.", "Era. Para mim era."), mudou(v.mudar(-6))))));
		}
		x = c.pendente(Tipo.SEGREDO, p.id());
		if (x != null && hoje > x.dia() && (x.extra() >= 100 || hoje - x.dia() >= 2)) {
			c.resolver(x);
			boolean contou = x.extra() >= 100;
			Segredo s = Segredo.porIndice(x.extra() % 100);
			Pessoa a = Pessoa.de(x.alvo());
			if (!contou && s == Segredo.AFETO && Vida.livre(l, p) && Vida.livre(l, a))
				Vida.registrar(l, new Vida.Fato(Vida.Tipo.NAMORO, p.id(), a.id(), hoje, Vida.rx(onde), Vida.rz(onde)));
			if (contou && s.cuidar)
				return d.centro(sobre(s.contado, a), "Às vezes, contar é cuidar. " + mudou(v.mudar(10)));
			return d.centro(sobre(contou ? s.contado : s.guardado, a), contou ? "O segredo não era seu para contar. " + mudou(v.mudar(-18)) : "Segredo guardado. " + mudou(v.mudar(14)));
		}
		x = c.pendente(Tipo.AJUDA, p.id());
		if (x != null && Math.floorDiv(hoje, 7) > x.extra()) {
			c.resolver(x);
			Meta m = Meta.de(p, x.extra() * 7);
			boolean sim = Meta.consegue(p, x.extra(), true);
			if (sim && m == Meta.PAZES)
				Vida.entender(l, onde, p, d.m.outro(), true);
			if (sim)
				d.efeitos.noticia(p.nomeCompleto() + " conseguiu " + sobre(m.quer, d.m.outro()).replace("juntar dinheiro", "juntar um dinheirinho") + ".");
			return d.centro(d.diz(sim ? m.bom : m.ruim), (sim ? "A sua ajuda contou. " : "Nem sempre dá certo na primeira vez. ") + mudou(v.mudar(sim ? 10 : 5)));
		}
		if (v.encontros <= 1 || v.etapa == Vinculo.ACONSELHADO || v.resposta > 0 || v.confianca <= -30)
			return null;
		if (c.etapa != Caderno.NADA && c.par == p.id())
			return d.centro(c.etapa == Caderno.CASADO ? d.um("Chegou o meu lugar favorito: você.", "Oi, meu amor. Guardei a ponta do pão, que você gosta.", "Que saudade! Faz o quê, duas horas?") : d.um("Oi! Eu estava ensaiando o que dizer e esqueci tudo.", "Você chegou, e o dia mudou de cor.", "Passei a manhã toda olhando para a esquina."), "");
		String s = switch (humor.humor()) {
			case LUTO -> "Oi... Hoje eu estou devagar. Mas fica um pouco.";
			case IRRITADO -> "Oi. Já aviso: hoje eu não estou para brincadeira.";
			case SONO -> "Aaah... Desculpa o bocejo. Não é com você.";
			case FOME -> "Oi! Você não teria um sanduíche aí, teria?";
			case APAIXONADO -> "Oi! Que dia, hein? Que céu! Que calçada!";
			case ALEGRE -> "Oi! Hoje eu acordei cantando. A vizinhança que me perdoe.";
			case SAUDADE -> "Oi... Eu estava longe daqui, em pensamento.";
			case PREOCUPADO -> "Ah, oi! Desculpa, eu estava fazendo conta de cabeça.";
			default -> null;
		};
		return s == null || d.r.nextInt(5) < 2 ? null : d.centro(s, humor.humor().aviso().trim());
	}

	// ================================================================ Menu

	@Override
	public void opcoes(Dialogo d, List<Opcao> o) {
		o.add(op(Atitude.CURIOSA, c.etapa != Caderno.NADA && c.par == p.id() ? "Vamos falar de nós." : "Queria falar de outra coisa.", () -> menu(d, d.um("Pode falar.", "Diga. Estou ouvindo.", "Claro. O que é?"), "")));
	}

	Quadro menu(Dialogo d, String fala, String motivo) {
		List<Opcao> o = new ArrayList<>();
		for (Pendencia x : List.copyOf(c.pendencias))
			if (x.tipo() == Tipo.SEGREDO && x.alvo() == p.id() && x.extra() < 100) {
				Pessoa dono = Pessoa.de(x.quem());
				o.add(op(Atitude.SINCERA, "Preciso te contar uma coisa sobre " + dono.nome() + ".", () -> contar(d, x, dono)));
				break;
			}
		Romance.opcoes(this, d, o);
		o.add(op(Atitude.CURIOSA, "Como vai a sua família?", () -> familia(d)));
		if (!falouHumor && humor.humor() != Humor.TRANQUILO)
			o.add(op(Atitude.CURIOSA, "Você parece " + humor.humor().rotulo + ". O que houve?", () -> humor(d)));
		Meta m = Meta.de(p, hoje);
		o.add(op(Atitude.CURIOSA, "O que você quer fazer esta semana?", () -> meta(d, m)));
		if (v.confianca >= 28 && c.pendente(Tipo.SEGREDO, p.id()) == null)
			o.add(op(Atitude.SILENCIO, "Pode confiar em mim.", () -> segredo(d)));
		if (v.confianca >= 20 && Vida.laco(l, onde, p, d.m.outro()) == Pessoa.Laco.ESTREMECIDO)
			o.add(op(Atitude.SINCERA, "O que há entre você e " + d.m.outro().nome() + "?", () -> antiga(d)));
		if (v.confianca >= 0 && c.pendente(Tipo.PROMESSA, p.id()) == null)
			o.add(op(Atitude.GENTIL, "Volto amanhã para te ver.", () -> {
				c.pendurar(new Pendencia(Tipo.PROMESSA, p.id(), 0, hoje + 1, 0));
				return d.centro(d.um("Amanhã? Então está marcado. Vou te esperar!", "Olha que eu acredito, hein? Amanhã!"), p.nome() + " vai lembrar. A promessa ficou no Diário de pessoas.");
			}));
		while (o.size() > 7)
			o.removeLast();
		o.add(Dialogo.livre("Nada. Só queria te ouvir.", () -> d.centro(d.um("Então puxa outro assunto, que eu gosto de conversa.", "Isso já é muita coisa."), "")));
		return d.quadro(fala, motivo, o);
	}

	// ================================================================ Família

	private Quadro familia(Dialogo d) {
		Familia f = Familias.de(l, onde, p);
		soube(Caderno.FAMILIA);
		List<Pessoa> outros = new ArrayList<>(f.todos());
		outros.removeIf(x -> x.id() == p.id());
		if (outros.isEmpty())
			return menu(d, d.um("Moro sozinh{o|a}. Quer dizer, eu e as plantas. Elas escutam bem.", "Sou eu e o meu rádio. Tem dia que é paz, tem dia que é silêncio demais."), mudou(v.mudar(2)));
		StringBuilder s = new StringBuilder();
		for (int i = 0; i < outros.size(); i++) {
			Pessoa x = outros.get(i);
			s.append(i == 0 ? "" : i == outros.size() - 1 ? " e " : ", ").append(x.nome()).append(", ").append(f.parentesco(p, x));
			if (x.crianca())
				s.append(", de ").append(x.idade()).append(" anos");
		}
		return parentes(d, f, outros, "Lá em casa somos eu, " + s + "." + (f.lar() == null ? "" : " Moramos na " + f.lar().endereco() + "."), mudou(v.mudar(2)));
	}

	private Quadro parentes(Dialogo d, Familia f, List<Pessoa> outros, String fala, String motivo) {
		List<Opcao> o = new ArrayList<>();
		for (Pessoa x : outros.subList(0, Math.min(5, outros.size())))
			o.add(op(Atitude.CURIOSA, "Como está " + x.nome() + "?", () -> {
				Humor.Estado h = Humor.de(l, onde, x);
				int gosta = sp.getData(RegistroConvivio.VINCULOS).confiancaCom(x.id());
				String s = x.crianca() ? new String[]{"Aprendeu a assobiar. Assobia o dia inteiro. O dia inteiro!", "Perdeu um dente e agora sorri para todo mundo, até para o carteiro.", "Quer um cachorro. Já escolheu até o nome.", "Fez um desenho da família. Eu saí com seis dedos."}[Pessoa.sorte(x.id(), 71 + hoje % 5, 4)]
						: p.falar("{outro} está " + h.humor().rotulo + ". Esta semana quer " + Meta.de(x, hoje).quer.replace("{outroTodo}", "uma pessoa da rua").replace("{sonho}", "uma viagem") + ".", x);
				return parentes(d, f, outros, s + (gosta >= 25 ? " E fala de você, viu? Bem!" : gosta <= -15 ? " Só não anda muito feliz com você. Conversem." : ""), "");
			}));
		o.add(Dialogo.livre("Que bom saber deles.", () -> menu(d, d.um("Família dá trabalho e dá sentido. Às vezes no mesmo minuto.", "Aparece lá um dia!"), "")));
		return d.quadro(fala, motivo, o);
	}

	// ================================================================ Humor e objetivo

	private Quadro humor(Dialogo d) {
		falouHumor = true;
		soube(Caderno.HUMOR);
		Humor h = humor.humor();
		if (h == Humor.ALEGRE || h == Humor.APAIXONADO)
			return menu(d, humor.motivo(), "Alegria dividida aumenta. " + mudou(v.mudar(3)));
		return d.quadro(humor.motivo(), "", List.of(
				d.tom(Atitude.GENTIL, h == Humor.LUTO ? "Sinto muito. Você não precisa passar por isso sem companhia." : "Dia assim cansa mesmo. Quer companhia um pouco?", () -> melhora(d, 6), () -> menu(d, d.um("Obrigad{o|a}. Mas hoje eu prefiro ficar quiet{o|a}.", "Eu sei que é de coração. Só não hoje."), mudou(v.mudar(1)))),
				d.tom(Atitude.SILENCIO, "(Ficar ali, sem pressa)", () -> melhora(d, 7), () -> menu(d, "Você vai ficar aí me olhando? ... Desculpa. É o dia.", mudou(v.mudar(1)))),
				op(Atitude.DURA, "Isso é frescura.", () -> menu(d, d.um("Tomara que ninguém te diga isso num dia ruim.", "Pronto. Era o que faltava."), mudou(v.mudar(-10))))));
	}

	private Quadro melhora(Dialogo d, int mais) {
		Humor.animar(l, p.id());
		consolou = true;
		if (humor.humor() != Humor.LUTO)
			humor = new Humor.Estado(Humor.TRANQUILO, "");
		d.efeitos.bomAto("Fez companhia a " + p.nome());
		return menu(d, d.um("Sabe que melhorou? Nem sei o que você fez. Acho que foi ficar.", "Pronto. Já respiro melhor. Obrigad{o|a}.", "Eu precisava disso, e não sabia pedir."), "O dia de " + p.nome() + " ficou mais leve. " + mudou(v.mudar(mais)));
	}

	private Quadro meta(Dialogo d, Meta m) {
		soube(Caderno.META);
		int semana = Math.floorDiv(hoje, 7);
		Pendencia x = c.pendente(Tipo.AJUDA, p.id());
		boolean ja = x != null && x.extra() == semana;
		String fala = "Quero " + d.diz(m.quer) + ". " + p.falar(m.andamento, d.m.outro(), "parte", Meta.parte(Meta.passo(hoje, ja)));
		List<Opcao> o = new ArrayList<>();
		if (!ja)
			o.add(op(Atitude.PRATICA, d.diz(m.ajuda), () -> {
				c.pendurar(new Pendencia(Tipo.AJUDA, p.id(), 0, hoje, semana));
				return menu(d, d.um("Sério? Isso adianta um dia inteiro! Depois eu te conto no que deu.", "Você me salvou. Semana que vem você vai saber o resultado!"), "Volte na semana que vem para saber. " + mudou(v.mudar(6)));
			}));
		o.add(op(Atitude.GENTIL, "Vai dar certo.", () -> menu(d, d.um("Com gente torcendo, até eu acredito.", "Tomara! Obrigad{o|a}."), mudou(v.mudar(1)))));
		return d.quadro(fala, ja ? "Você já ajudou nesta semana." : "", o);
	}

	// ================================================================ Segredos

	private Quadro segredo(Dialogo d) {
		Familia f = Familias.de(l, onde, p);
		Pessoa casa = f.todos().stream().filter(x -> x.id() != p.id() && !x.crianca()).findFirst().orElse(null), fora = d.m.outro();
		List<Segredo> v = new ArrayList<>(List.of(Segredo.FESTA, Segredo.AJUDA));
		if (casa != null)
			v.addAll(List.of(Segredo.SAUDE, Segredo.PARTIDA));
		else if (Vida.livre(l, p) && Vida.livre(l, fora) && p.laco(fora) != Pessoa.Laco.PARENTE)
			v.addAll(List.of(Segredo.AFETO, Segredo.AFETO));
		Segredo s = v.get((int) Math.floorMod(Pessoa.mistura(p.id(), 9000 + hoje / 3), (long) v.size()));
		Pessoa a = s == Segredo.AFETO || s == Segredo.AJUDA || casa == null ? fora : casa;
		c.pendurar(new Pendencia(Tipo.SEGREDO, p.id(), a.id(), hoje, s.ordinal()));
		return d.quadro("Então chega mais perto. " + sobre(s.confidencia, a), p.nome() + " confiou um segredo a você: " + s.nome + ". " + mudou(this.v.mudar(3)), List.of(
				op(Atitude.SILENCIO, "Não conto a ninguém.", () -> menu(d, d.um("Eu sei. Por isso contei a você.", "Obrigad{o|a}. Já pesa menos."), "Guardar ou contar terá consequência.")),
				op(Atitude.SINCERA, s.cuidar ? "Eu guardo, mas " + a.nome() + " devia saber." : "Eu guardo. Mas por que não conta você?", () -> menu(d, d.um("Porque ainda não achei as palavras. Vou pensar no que você disse.", "É... Eu sei. Só me falta coragem."), mudou(this.v.mudar(2))))));
	}

	private Quadro contar(Dialogo d, Pendencia x, Pessoa dono) {
		Segredo s = Segredo.porIndice(x.extra());
		return d.quadro("Sobre " + dono.nome() + "? Aconteceu alguma coisa?", "Pense bem: " + dono.nome() + " confiou em você.", List.of(
				op(Atitude.SINCERA, dono.falar(s.conta, p, "dono", dono.nome(), "alvo", p.nome()), () -> {
					c.pendurar(new Pendencia(Tipo.SEGREDO, x.quem(), x.alvo(), hoje, x.extra() + 100));
					return menu(d, p.falar(s.reacao, dono, "dono", dono.nome(), "alvo", p.nome()), s.cuidar ? "Você contou por cuidado. " + dono.nome() + " pode demorar a entender." : "O segredo não é mais segredo. " + dono.nome() + " vai saber.");
				}),
				op(Atitude.SILENCIO, "Nada, não. Só que é uma boa pessoa.", () -> menu(d, d.um("Ah, isso eu já sabia!", "É mesmo. Que susto você me deu."), "Você guardou o segredo."))));
	}

	// ================================================================ Desavença antiga

	/** Uma antipatia sem motivo conhecido. Quem tem a sensibilidade sente que é antiga, e nada além disso. */
	private Quadro antiga(Dialogo d) {
		Pessoa x = d.m.outro();
		boolean percebe = Mediunidade.tem(sp, Faculdade.SENSIBILIDADE); // sentir não é ver: a vidência não dá isto
		List<Opcao> o = new ArrayList<>();
		o.add(d.tom(Atitude.PRATICA, "Tente só um bom dia. Sem assunto, sem cobrança.", () -> paz(d, x, "Um bom dia. Isso eu consigo. Amanhã eu conto como foi.", ""), () -> menu(d, "Já tentei. Saiu mais \"dia\" do que \"bom\".", mudou(v.mudar(1)))));
		if (percebe)
			o.add(d.tom(Atitude.GENTIL, "Sinto que isso vem de longe. Não importa de onde: dá para recomeçar daqui.", () -> paz(d, x, "De longe... É essa a sensação! Uma briga que eu não lembro. Então não preciso continuar com ela, não é?",
					"O passado fica esquecido para que cada um recomece sem peso (O Livro dos Espíritos, q. 392 a 394). "), () -> menu(d, "De longe quanto? Você me deixou com a pulga atrás da orelha.", mudou(v.mudar(1)))));
		o.add(op(Atitude.DURA, "Aposto que " + x.nome() + " te fez mal em outra vida.", () -> menu(d, sobre("E o que eu faço com isso? Agora vou olhar para {L:ele|ela} e ver um bandido que eu nem conheço.", x),
				"Ninguém deve acusar por aquilo de que não se tem lembrança nem prova. " + mudou(v.mudar(-8)))));
		return d.quadro(sobre("Com {outro}? Olha, eu nem sei. Na primeira vez que a gente se viu, eu já fechei a cara. {L:Ele|Ela} também.", x), percebe ? "Você percebe um laço antigo entre os dois. Não vê motivo nem culpado." : "", o);
	}

	private Quadro paz(Dialogo d, Pessoa x, String fala, String porque) {
		Vida.entender(l, onde, p, x, true);
		d.efeitos.noticia(p.nomeCompleto() + " e " + x.nomeCompleto() + " voltaram a se cumprimentar. A rua inteira reparou.");
		d.efeitos.bomAto("Ajudou duas pessoas a se entenderem");
		return menu(d, fala, porque + mudou(v.mudar(8)));
	}
}
