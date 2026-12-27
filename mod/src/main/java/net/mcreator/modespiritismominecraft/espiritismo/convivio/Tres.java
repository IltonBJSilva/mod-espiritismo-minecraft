package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Opcao;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Quadro;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Faculdade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;

import java.util.ArrayList;
import java.util.List;

/** Conversa a três: o jogador entra na conversa (ou na briga) de dois moradores. */
final class Tres {
	/** Um desentendimento: como cada um conta, o que os dois têm em comum e como se resolve. */
	private record Briga(String a, String b, String comum, String acordo) {
	}

	private static final Briga[] BRIGAS = {
			new Briga("Emprestei a minha escada em março. Em março! Já fez aniversário e nada.", "A escada quebrou na minha mão. Fiquei com vergonha de contar e fui deixando.", "um esperou uma palavra, e o outro teve vergonha de dizer", "Então a gente conserta a escada. Sábado, no meu quintal."),
			new Briga("Todo dia, às onze da noite, música alta. Eu acordo às cinco!", "É a única hora em que eu consigo ensaiar. E ninguém nunca bateu na minha porta para pedir.", "os dois estão cansados e ninguém tinha batido na porta", "Ensaio até as nove. E você vai ouvir uma vez, com café."),
			new Briga("Contei uma coisa em confiança e a rua inteira ficou sabendo.", "Eu contei só para uma pessoa. Para pedir ajuda para você! Eu não sabia o que fazer.", "um se sentiu exposto, e o outro ficou sem saber como ajudar", "Da próxima vez, me pergunta antes. E... obrigad{o|a} por se importar."),
			new Briga("Combinamos de cuidar da horta em dupla. Eu reguei sozinh{o|a} o mês inteiro.", "Minha filha adoeceu. Eu não tinha cabeça para alface, e nem para avisar.", "faltou um recado, e sobrou cansaço dos dois lados", "Hoje a gente colhe em dupla. E você leva a maior parte para casa."),
			new Briga("Na festa, você riu de mim na frente de todo mundo.", "Eu ri porque fiquei nervos{o|a}. Quando vi a sua cara, já era tarde.", "um ficou com a risada, e o outro ficou com a culpa", "Me desculpa. E da próxima vez você ri de mim. Material não falta.")};
	/** Papo em paz: duas ideias, e pedem a opinião do jogador. */
	private static final String[][] IDEIAS = {{"Para a praça, eu quero um pé de ipê. Dá sombra e flor.", "Eu prefiro uma mesa de xadrez. Dá conversa.", "O ipê", "A mesa de xadrez", "O ipê, com a mesa embaixo"},
			{"No mutirão, a gente devia pintar o muro da escola.", "Primeiro a goteira da biblioteca. Livro molhado não seca.", "O muro da escola", "A goteira da biblioteca", "A goteira de manhã e o muro à tarde"},
			{"Bolo de festa tem que ser de fubá.", "De chocolate! Ninguém chora por fubá.", "Fubá", "Chocolate", "Fubá com cobertura de chocolate"}};

	private final ServerPlayer sp;
	private final ServerLevel l;
	private final Entity ea;
	private final Pessoa a, b;
	private final Vinculo va, vb;
	private final Briga k;
	private boolean ouviuA, ouviuB, antigo;

	private Tres(ServerPlayer sp, Entity ea, Pessoa a, Pessoa b) {
		this.sp = sp;
		this.ea = ea;
		this.a = a;
		this.b = b;
		l = sp.level();
		var t = sp.getData(RegistroConvivio.VINCULOS);
		va = t.de(a.id());
		vb = t.de(b.id());
		va.aproximar(0);
		vb.aproximar(0);
		k = BRIGAS[(int) Math.floorMod(a.id() ^ b.id(), (long) BRIGAS.length)];
	}

	/** @param briga eles estavam se estranhando */
	static Quadro abrir(ServerPlayer sp, Entity ea, Pessoa a, Pessoa b, boolean briga) {
		Tres t = new Tres(sp, ea, a, b);
		return briga ? t.mesa("Olha, foi bom você chegar. Diz para " + b.nome() + " que eu tenho razão!", "", false) : t.opiniao();
	}

	/** Uma fala de {@code a} ou de {@code b} ({@code segundo}). */
	private Quadro q(boolean segundo, String modelo, String motivo, List<Opcao> o) {
		return new Quadro(segundo ? b.falar(modelo, a) : a.falar(modelo, b), motivo, segundo ? vb.confianca : va.confianca, o, segundo);
	}

	private static Opcao op(Atitude at, String s, java.util.function.Supplier<Quadro> f) {
		return new Opcao(at, s, -1, f);
	}

	private Quadro mesa(String fala, String motivo, boolean segundo) {
		List<Opcao> o = new ArrayList<>();
		if (!ouviuA)
			o.add(op(Atitude.CURIOSA, "Ouvir o lado de " + a.nome(), () -> {
				ouviuA = true;
				return mesa(k.a, "", false);
			}));
		if (!ouviuB)
			o.add(op(Atitude.CURIOSA, "Ouvir o lado de " + b.nome(), () -> {
				ouviuB = true;
				return mesa(k.b, "", true);
			}));
		int c = Mth.clamp(18 + (ouviuA ? 28 : 0) + (ouviuB ? 28 : 0) + (antigo ? 10 : 0) + (va.confianca + vb.confianca) / 8 + (a.jeito() == Jeito.ESTOURADO ? -8 : 0) + (b.jeito() == Jeito.ESTOURADO ? -8 : 0), 5, 95);
		o.add(new Opcao(Atitude.SINCERA, ouviuA && ouviuB ? "O que eu ouvi foi isto: " + k.comum + "." : "Calma. Vocês dois se gostam, não vale a pena.", c, () -> sp.getRandom().nextInt(100) < c ? paz() : falhou()));
		if (!antigo && Mediunidade.tem(sp, Faculdade.SENSIBILIDADE))
			o.add(op(Atitude.SILENCIO, "(Sentir o que há entre os dois)", () -> {
				antigo = true;
				return mesa("Que foi? Você ficou em silêncio de repente...", "Um laço antigo, de afeto e de mágoa. Não há culpado à vista, só uma chance nova. Dizer mais do que isso seria acusar.", false);
			}));
		o.add(op(Atitude.PRATICA, "Tomar o partido de " + a.nome(), () -> partido(true)));
		o.add(op(Atitude.PRATICA, "Tomar o partido de " + b.nome(), () -> partido(false)));
		o.add(op(Atitude.DURA, "Isso! Não deixa barato!", this::pior));
		o.add(op(Atitude.SAIR, "Deixar os dois se resolverem.", () -> q(false, "Está bem. Isso é entre nós, mesmo.", "", List.of())));
		return q(segundo, fala, motivo, o);
	}

	private Quadro paz() {
		Vida.entender(l, ea.position(), a, b, true);
		int da = va.mudar(10), db = vb.mudar(10);
		if (Moralidade.pronto(sp, "convivio_paz", 6000))
			Moralidade.ganhoRotina(sp, 2, "Ajudou duas pessoas a fazerem as pazes");
		Cidades.noticiar(l, ea.position(), a.nomeCompleto() + " e " + b.nomeCompleto() + " fizeram as pazes. Alguém parou para ouvir os dois.");
		casas(15);
		l.sendParticles(ParticleTypes.HEART, ea.getX(), ea.getY() + 2.1, ea.getZ(), 5, 0.6, 0.2, 0.6, 0);
		return q(true, k.acordo, a.nome() + " +" + da + ", " + b.nome() + " +" + db + ". Quem fez as pazes foram os dois; você ajudou a ouvir.", List.of(op(Atitude.SAIR, "Que bom ver vocês assim.", () -> q(false, "Vem tomar um café com a gente qualquer dia!", "", List.of()))));
	}

	private Quadro falhou() {
		return mesa(ouviuA && ouviuB ? "Falando assim parece simples. Mas ainda está entalado." : "Você nem ouviu a história direito!", ouviuA && ouviuB ? "Às vezes é preciso tentar de novo." : "Ouça os dois lados antes.", sp.getRandom().nextBoolean());
	}

	private Quadro partido(boolean deA) {
		Vida.entender(l, ea.position(), a, b, false);
		int bem = (deA ? va : vb).mudar(5), mal = (deA ? vb : va).mudar(-9);
		return q(deA, "Ah, é? Já vi que combinaram antes. Passar bem!", (deA ? a : b).nome() + " +" + bem + ", " + (deA ? b : a).nome() + " " + mal + ". Um lado ganhou a discussão, e os dois perderam a conversa.", List.of());
	}

	private Quadro pior() {
		Vida.entender(l, ea.position(), a, b, false);
		va.mudar(-6);
		vb.mudar(-6);
		if (Moralidade.pronto(sp, "convivio_mal", 6000))
			Moralidade.alterar(sp, -1, "Pôs lenha na fogueira");
		casas(-25);
		Rodas.balao(ea, "Chega! Não quero mais conversa!", 80, 1);
		return q(true, "Quer saber? Não falo mais com {outro}. E nem com quem acha graça nisso.", "Os dois saíram mais magoados, e a mágoa vai junto para casa.", List.of());
	}

	private void casas(int d) {
		for (Pessoa p : new Pessoa[]{a, b}) {
			Familia.Lar r = Familias.lar(l, ea.position(), p);
			if (r != null)
				Ambientes.mudar(l, r, d);
		}
	}

	private Quadro opiniao() {
		String[] i = IDEIAS[sp.getRandom().nextInt(IDEIAS.length)];
		return q(false, i[0] + " E você, o que acha?", b.nome() + " pensa diferente: \"" + i[1] + "\"", List.of(
				op(Atitude.SINCERA, i[2] + ".", () -> fim(true, "Eu sabia! Obrigad{o|a} pelo voto.", va.mudar(3))),
				op(Atitude.SINCERA, i[3] + ".", () -> fim(false, "Rá! Dois a um!", vb.mudar(3))),
				op(Atitude.GENTIL, i[4] + "!", () -> {
					int d = va.mudar(4);
					vb.mudar(4);
					return fim(false, "Por que a gente não pensou nisso? Fechado!", d);
				}), op(Atitude.SAIR, "Continuem, só estou de passagem.", () -> q(false, "Vai lá! A gente decide no par ou ímpar.", "", List.of()))));
	}

	private Quadro fim(boolean deA, String fala, int d) {
		return q(!deA, fala, "Confiança +" + d + ".", List.of());
	}
}
