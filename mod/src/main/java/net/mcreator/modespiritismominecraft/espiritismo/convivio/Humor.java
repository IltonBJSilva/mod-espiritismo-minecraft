package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital;

import java.util.HashMap;
import java.util.Map;

/**
 * Como a pessoa está hoje, e por quê. Muda o passo, os pensamentos em voz alta, a saudação e a paciência. Sai da ficha, do dia,
 * da hora e do que aconteceu com a família; só o ânimo que o jogador deu fica guardado, até a noite.
 */
public enum Humor {
	//        rótulo             cor      passo  tato  postura
	TRANQUILO("em paz", 0xBFE3C8, 1F, 4, 0F), ALEGRE("alegre", 0xF6D878, 1.12F, 10, -0.12F), SONO("com sono", 0xA9B4DC, 0.72F, -6, 0.32F), FOME("com fome", 0xF0B070, 1.15F, -8, 0.1F),
	PREOCUPADO("com preocupação", 0x9FC4E8, 1.05F, -3, 0.3F), SAUDADE("com saudade", 0xC9B2E6, 0.8F, 2, 0.34F), IRRITADO("sem paciência", 0xE8826B, 1.22F, -15, 0.05F), APAIXONADO("nas nuvens", 0xF2A7B5, 0.95F, 8, -0.2F),
	LUTO("de coração apertado", 0x9AA3B5, 0.7F, 0, 0.4F);

	public final String rotulo;
	public final int cor;
	/** Quanto anda mais depressa ou mais devagar; quanto baixa a cabeça (radianos). */
	public final float passo, cabeca;
	final int tato;

	Humor(String rotulo, int cor, float passo, int tato, float cabeca) {
		this.rotulo = rotulo;
		this.cor = cor;
		this.passo = passo;
		this.tato = tato;
		this.cabeca = cabeca;
	}

	/** @param motivo frase curta, dita pela pessoa */
	public record Estado(Humor humor, String motivo) {
	}

	private static final Map<Humor, String[]> PORQUE = Map.of(
			TRANQUILO, new String[]{"Dormi bem e o café estava bom. Não peço mais nada.", "Hoje não tem nada de errado. Estou até com medo de falar alto.", "Acordei cedo e vi o sol nascer da janela."},
			ALEGRE, new String[]{"Recebi uma notícia boa logo cedo, e ela ainda está fazendo efeito.", "Um desconhecido me deu bom dia cantando. Pegou em mim.", "Consegui terminar uma coisa que eu adiava fazia um mês!", "Achei uma foto antiga da família toda rindo."},
			SONO, new String[]{"Dormi mal. Virei para um lado, para o outro, e o relógio olhando para mim.", "O cachorro da vizinha latiu até as três.", "Fiquei pensando na vida até tarde, e a vida não respondeu."},
			FOME, new String[]{"Saí sem comer nada. Agora qualquer nuvem parece um pão de queijo.", "O almoço atrasou, e o meu humor foi junto."},
			PREOCUPADO, new String[]{"Tem uma conta que vence amanhã e o dinheiro só entra depois.", "Estou esperando uma resposta e ela não chega.", "Prometi mais do que cabe no dia."},
			SAUDADE, new String[]{"Tocou no rádio a música que a minha mãe cantava.", "Hoje faz anos que um amigo foi morar longe.", "Senti cheiro de bolo de fubá na rua e voltei trinta anos."},
			IRRITADO, new String[]{"Fecharam o meu caminho, pisaram no meu pé e ainda reclamaram.", "Já pedi três vezes a mesma coisa hoje. Três!", "Discuti por bobagem e ainda estou com a frase boa que não falei na hora."});

	private static final Map<Humor, String[]> PENSA = Map.of(
			TRANQUILO, new String[]{"Dia bom para andar sem pressa.", "Olha que céu.", "Uma coisa de cada vez."}, ALEGRE, new String[]{"♪ Lá, lá, lá... ♪", "Que dia bonito!", "Hoje eu cumprimento até o poste."},
			SONO, new String[]{"Aaah... que sono.", "Mais cinco minutinhos...", "Cadê o meu café?"}, FOME, new String[]{"Que cheiro de pão é esse?", "Minha barriga está falando sozinha.", "Será que ainda tem almoço?"},
			PREOCUPADO, new String[]{"E se não der certo?", "Vai dar. Tem que dar.", "O que foi que eu esqueci?"}, SAUDADE, new String[]{"Parece que foi ontem...", "Onde será que anda aquela gente?", "Essa rua tinha um pé de manga."},
			IRRITADO, new String[]{"Hoje não é o meu dia.", "Ninguém olha por onde anda!", "Respira. Conta até dez."}, APAIXONADO, new String[]{"Será que já posso ligar de novo?", "♪ Hm, hm, hm... ♪", "Até o ônibus lotado ficou bonito."},
			LUTO, new String[]{"Hoje eu só queria um abraço.", "Um dia depois do outro.", "Ainda ouço a sua risada."});

	/** Quem o jogador animou hoje: id → dia. */
	private static final Map<Long, Integer> ANIMADOS = new HashMap<>();

	/** Como {@code p}, vista em {@code onde}, está agora. */
	public static Estado de(ServerLevel l, Vec3 onde, Pessoa p) {
		int dia = Cidades.dia(l);
		for (Vida.Fato f : Vida.fatos(l)) {
			int faz = dia - f.dia();
			if (faz < 0 || faz > 7 || f.tipo() == Vida.Tipo.DIA)
				continue;
			if (f.tipo() == Vida.Tipo.DESPEDIDA && faz <= 6 && (f.b() == p.id() || Familias.de(l, onde, p).membro(f.b()) != null))
				return new Estado(LUTO, Pessoa.de(f.a()).nome() + " partiu faz " + (faz == 0 ? "poucas horas" : faz == 1 ? "um dia" : faz + " dias") + ". Foi em paz, mas a cadeira da sala ficou grande demais.");
			if (f.a() != p.id() && f.b() != p.id())
				continue;
			if (f.tipo() == Vida.Tipo.BEBE && faz <= 3)
				return new Estado(ALEGRE, "Chegou gente nova em casa: " + Pessoa.de(f.b()).nome() + "! Não durmo, e nunca estive tão bem.");
			if (f.tipo() == Vida.Tipo.CASAMENTO && faz <= 4)
				return new Estado(APAIXONADO, "Casei faz " + (faz <= 1 ? "um dia" : faz + " dias") + ". Ainda olho para a aliança para ter certeza.");
			if (f.tipo() == Vida.Tipo.NAMORO && faz <= 4 && Vida.namora(l, p.id()) != null)
				return new Estado(APAIXONADO, "Estou namorando " + Pessoa.de(f.a() == p.id() ? f.b() : f.a()).nome() + ". Pronto, falei.");
		}
		Familia fam = Familias.de(l, onde, p);
		for (Pessoa o : fam.todos())
			if (o.id() != p.id() && Hospital.internado(l, o.id()))
				return new Estado(PREOCUPADO, o.nome() + ", " + fam.parentesco(p, o) + ", está no hospital. Dizem que vai ficar bem, e eu repito isso a cada cinco minutos.");
		if (ANIMADOS.getOrDefault(p.id(), -1) == dia)
			return new Estado(ALEGRE, "Alguém parou para me ouvir hoje. Faz diferença.");
		Estado e = base(p, dia, (int) Math.floorMod(l.getOverworldClockTime(), 24000L));
		if (fam.lar() != null) { // casa em paz ajuda a acordar melhor; casa pesada, não
			int v = Ambientes.valor(l, fam.lar());
			if (v > 45 && (e.humor == IRRITADO || e.humor == PREOCUPADO))
				return new Estado(TRANQUILO, "A casa anda tão em paz que eu saio de lá mais leve.");
			if (v < -45 && (e.humor == TRANQUILO || e.humor == ALEGRE))
				return new Estado(PREOCUPADO, "O clima lá em casa anda pesado. Todo mundo fala baixo e bate porta.");
		}
		return e;
	}

	/** O humor que sai só da ficha, do dia e da hora. */
	static Estado base(Pessoa p, int dia, int hora) {
		long k = Pessoa.mistura(p.id(), 7000 + dia);
		int s = (int) Math.floorMod(k, 100L);
		int calma = p.jeito() == Jeito.ESTOURADO ? 10 : p.jeito() == Jeito.SERENO ? -8 : 0;
		Humor h = s < 34 - calma ? TRANQUILO : s < 58 - calma ? ALEGRE : s < 68 ? SONO : s < 78 ? PREOCUPADO : s < 88 ? SAUDADE : IRRITADO;
		if (h == TRANQUILO && hora > 5000 && hora < 7000 && (k >>> 8 & 3) == 0)
			h = FOME;
		String[] m = PORQUE.get(h);
		return new Estado(h, m[(int) Math.floorMod(k >>> 16, (long) m.length)]);
	}

	/** O jogador fez bem a esta pessoa: o resto do dia dela melhora. */
	static void animar(ServerLevel l, long id) {
		ANIMADOS.put(id, Cidades.dia(l));
		if (ANIMADOS.size() > 400)
			ANIMADOS.values().removeIf(d -> d < Cidades.dia(l));
	}

	/** Acorda bem, sem saber por quê. */
	static void animarAmanha(ServerLevel l, long id) {
		ANIMADOS.put(id, Cidades.dia(l) + 1);
	}

	static void esquecer() {
		ANIMADOS.clear();
	}

	/** Pensamento em voz alta de quem passa. */
	String pensamento(net.minecraft.util.RandomSource r) {
		String[] v = PENSA.get(this);
		return v[r.nextInt(v.length)];
	}

	/** Alguém com este humor ouve pior ou melhor do que o de costume? */
	String aviso() {
		return switch (this) {
			case SONO, FOME, IRRITADO -> "Hoje a paciência está curta (" + rotulo + "). ";
			case ALEGRE, APAIXONADO -> "Hoje o coração está aberto (" + rotulo + "). ";
			default -> "";
		};
	}
}
