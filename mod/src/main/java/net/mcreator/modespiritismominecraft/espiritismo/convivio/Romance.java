package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Opcao;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Quadro;

import java.util.List;

/**
 * Vida a dois do jogador, com qualquer pessoa adulta que também queira. Tudo é por afeto: a outra pessoa pode dizer não, e o não é
 * respeitado; ninguém é comprado com presente; quem quer partir, parte com respeito.
 */
final class Romance {
	private static final int CONFIANCA = 48, NAMORO_DIAS = 3, FILHO_DIAS = 2, ESPERA = 3;

	private static final String[] VIVAS = {"Viva! Viva!", "Que felicidade!", "Eu sempre soube!", "Alguém tem um lenço?", "Vida longa aos dois!"};

	private Romance() {
	}

	static boolean podeGostar(Assuntos a) {
		Pessoa p = a.p;
		return ConfigGente.namoro() && !p.crianca() && p.idade() >= 21 && a.c.etapa == Caderno.NADA && a.v.confianca >= CONFIANCA && !a.c.naos.contains(p.id()) && !Familias.de(a.l, a.onde, p).casal() && Vida.livre(a.l, p);
	}

	/** A pessoa também quer? Sai dela (não de sorte repetida): a maioria de quem tem tanta confiança quer, mas não todas. */
	static boolean quer(Pessoa p, ServerPlayer sp) {
		return Math.floorMod(Pessoa.mistura(p.id() ^ sp.getUUID().getLeastSignificantBits(), 91), 100L) < 72;
	}

	static void opcoes(Assuntos a, Dialogo d, List<Opcao> o) {
		Caderno c = a.c;
		boolean par = c.etapa != Caderno.NADA && c.par == a.p.id();
		int dias = a.hoje - c.desde;
		if (podeGostar(a))
			o.add(Assuntos.op(Atitude.SINCERA, "Gosto de você. Mais do que como amizade.", () -> declarar(a, d)));
		else if (par && c.etapa == Caderno.NAMORO && dias >= NAMORO_DIAS && a.v.confianca >= 65)
			o.add(Assuntos.op(Atitude.SINCERA, "Quer se casar comigo?", () -> {
				c.etapa = Caderno.NOIVADO;
				c.desde = a.hoje;
				a.sp.getInventory().placeItemBackInInventory(new ItemStack(RegistroGente.BUQUE.get()));
				return d.centro(d.um("Quero! Quero, quero, quero. Deixa eu sentar um pouco.", "Achei que você nunca ia perguntar. Ou que eu ia ter que perguntar!"),
						"O buquê é para vocês. Quando quiser, fale com " + a.p.nome() + " para o casamento. " + a.mudou(a.v.mudar(10)));
			}));
		else if (par && c.etapa == Caderno.NOIVADO)
			o.add(Assuntos.op(Atitude.GENTIL, "Vamos nos casar agora, com quem estiver por perto?", () -> {
				casar(a.sp, a.p);
				return d.quadro(d.um("Agora? Com esta roupa? ... Com esta roupa! Vamos!", "Vamos! Quem passar na rua está convidado."), "Que seja por afeto, respeito e escolha dos dois.", List.of());
			}));
		else if (par && c.etapa == Caderno.CASADO && c.chega == 0 && c.filhos.size() < 3 && dias >= FILHO_DIAS)
			o.add(Assuntos.op(Atitude.SINCERA, "Vamos adotar uma criança?", () -> filho(a, d)));
		if (par) {
			o.add(Assuntos.op(Atitude.GENTIL, "Vim só dizer que te amo.", () -> {
				Humor.animar(a.l, a.p.id());
				return a.menu(d, d.um("Eu também. Hoje mais do que ontem, que choveu.", "Diz de novo, que passou um ônibus.", "Eu sei. Mas é sempre bom ouvir."), a.mudou(a.v.mudar(2)));
			}));
			o.add(Assuntos.op(Atitude.SINCERA, c.etapa == Caderno.CASADO ? "Acho que precisamos nos separar." : "Acho melhor terminarmos.", () -> d.quadro(d.um("É isso mesmo que você quer? Prefiro ouvir a verdade, mesmo que doa.", "Você pensou bem? Se pensou, eu escuto."), "Uma decisão séria. A outra pessoa merece respeito.", List.of(
					Assuntos.op(Atitude.SINCERA, "Sim. Quero que você fique bem.", () -> terminar(a, d)),
					Assuntos.op(Atitude.GENTIL, "Não. Eu falei sem pensar.", () -> a.menu(d, "Então respira. E me dá a mão.", ""))))));
		}
	}

	private static Quadro declarar(Assuntos a, Dialogo d) {
		if (!quer(a.p, a.sp)) {
			a.c.naos.add(a.p.id());
			return d.quadro(d.um("Eu fico feliz de verdade por você me dizer. Mas não sinto igual, e não quero te enganar.", "Gosto muito de você, como amizade. Só como amizade. Tudo bem?"), a.p.nome() + " respondeu com sinceridade. Um não também é cuidado.", List.of(
					Assuntos.op(Atitude.GENTIL, "Que bom que você disse a verdade. A amizade continua.", () -> d.centro(d.um("Continua! E agora ela vale mais.", "Ufa. Eu tinha medo de te perder."), a.mudou(a.v.mudar(5)))),
					Assuntos.op(Atitude.SILENCIO, "Entendo. Preciso de um tempo.", () -> d.centro("O tempo que você quiser. Eu continuo aqui.", ""))));
		}
		a.c.par = a.p.id();
		a.c.etapa = Caderno.NAMORO;
		a.c.desde = a.hoje;
		Vida.registrar(a.l, new Vida.Fato(Vida.Tipo.COM_JOGADOR, a.p.id(), a.sp.getUUID().getLeastSignificantBits(), a.hoje, Vida.rx(a.onde), Vida.rz(a.onde)));
		return d.centro(d.um("Eu também gosto de você! Pronto. Falei. Agora não consigo parar de rir.", "Ainda bem que você falou primeiro. Eu ia levar três anos."), "Vocês estão namorando. " + a.p.nome() + " vai aparecer perto da sua casa. " + a.mudou(a.v.mudar(8)));
	}

	/** Casa e chama a cerimônia. */
	static void casar(ServerPlayer sp, Pessoa p) {
		Caderno c = Caderno.de(sp);
		c.par = p.id();
		c.etapa = Caderno.CASADO;
		c.desde = Cidades.dia(sp.level());
		if (Vida.ultimo(sp.level(), Vida.Tipo.COM_JOGADOR, p.id()) == null)
			Vida.registrar(sp.level(), new Vida.Fato(Vida.Tipo.COM_JOGADOR, p.id(), sp.getUUID().getLeastSignificantBits(), c.desde, Vida.rx(sp.position()), Vida.rz(sp.position())));
		Caderno.guardar(sp);
		Cidades.noticiar(sp.level(), sp.position(), p.nomeCompleto() + " casou com " + sp.getGameProfile().name() + "! Teve flor, abraço e bolo no pano de prato.");
		var l = sp.level();
		l.sendParticles(ParticleTypes.CHERRY_LEAVES, sp.getX(), sp.getY() + 3, sp.getZ(), 90, 2.4, 0.6, 2.4, 0);
		l.sendParticles(ParticleTypes.HEART, sp.getX(), sp.getY() + 2, sp.getZ(), 12, 1.2, 0.5, 1.2, 0);
		for (int i = 0; i < 3; i++)
			l.playSound(null, sp.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.RECORDS, 0.9F, (float) Math.pow(2, new int[]{-6, -2, 1}[i] / 12.0));
		int n = 0;
		for (Entity e : l.getEntities(sp, sp.getBoundingBox().inflate(16, 4, 16), e -> e instanceof Falante f && f.pessoa() != null && f.pessoa().id() != p.id()))
			if (n < 5)
				Rodas.balao(e, VIVAS[n++], 120, 2);
		Passagem.cartao(sp, "Você e " + p.nome() + " se casaram!");
	}

	private static Quadro filho(Assuntos a, Dialogo d) {
		return d.quadro(d.um("Adotar? Eu pensei nisso a semana inteira e não sabia como dizer.", "Uma criança correndo pela casa? Vamos!"), "Família também é encontro de afetos.", List.of(
				Assuntos.op(Atitude.GENTIL, "Tem criança esperando por nós.", () -> {
					a.c.chega = a.hoje + ESPERA;
					return a.menu(d, "Amanhã cedo eu cuido dos papéis. E do quarto. E dos biscoitos.", "Chega em " + ESPERA + " dias, na casa onde você dorme. " + a.mudou(a.v.mudar(8)));
				}), Assuntos.op(Atitude.SINCERA, "Ainda não. Só queria conversar.", () -> a.menu(d, "Sem pressa. A conversa já foi boa.", ""))));
	}

	private static Quadro terminar(Assuntos a, Dialogo d) {
		a.c.etapa = Caderno.NADA;
		a.c.chega = 0;
		a.c.naos.add(a.p.id());
		Vida.retirar(a.l, f -> f.tipo() == Vida.Tipo.COM_JOGADOR && f.a() == a.p.id());
		a.v.mudar(-15);
		return d.quadro(a.c.filhos.isEmpty() ? "Dói. Mas obrigad" + (a.p.mulher() ? "a" : "o") + " por tudo o que foi bom. Fica bem." : "Dói. Mas continuamos família, e as crianças vão ter nós dois.", "Separaram-se com respeito.", List.of());
	}

	/** Chegou o dia: o filho chega em casa. Devolve quem chegou, ou null. */
	static Caderno.Filho chegou(ServerPlayer sp, int hoje) {
		Caderno c = Caderno.de(sp);
		if (c.chega == 0 || hoje < c.chega)
			return null;
		Pessoa par = c.companhia();
		String s = par == null ? "Silva" : par.sobrenome();
		long id = Pessoa.parente(sp.getUUID().getMostSignificantBits() ^ hoje, 60 + c.filhos.size(), Pessoa.CRIANCA, sp.getRandom().nextBoolean(), s);
		Caderno.Filho f = new Caderno.Filho(id, Pessoa.de(id).nome(), s, 5 + sp.getRandom().nextInt(4), hoje, hoje - 1, 50);
		c.filhos.add(f);
		c.chega = 0;
		Caderno.guardar(sp);
		return f;
	}
}
