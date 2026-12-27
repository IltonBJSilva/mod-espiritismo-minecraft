package net.mcreator.modespiritismominecraft.espiritismo.vidas;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;

import java.util.ArrayList;
import java.util.List;

/** Um Espírito ligado ao jogador: o mesmo em todas as vidas, com um rosto diferente em cada uma. */
public final class Alma {
	/** Etapas do reencontro na vida atual. */
	public static final int PRESSENTIR = 0, CONHECER = 1, APROXIMAR = 2, ACEITAR = 3, PAZ = 4, COMBINADO = 5;

	/** Quem foi numa das vidas do jogador. */
	public record Rosto(int vida, String nome, String papel, String visual) {
		static final Codec<Rosto> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("vida").forGetter(Rosto::vida), Codec.STRING.fieldOf("nome").forGetter(Rosto::nome), Codec.STRING.optionalFieldOf("papel", "").forGetter(Rosto::papel),
				Codec.STRING.optionalFieldOf("visual", "morador_f_0").forGetter(Rosto::visual)).apply(i, Rosto::new));
	}

	static final Codec<Alma> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("laco").forGetter(a -> a.laco.ordinal()), Codec.STRING.optionalFieldOf("como", "").forGetter(a -> a.como),
			Rosto.CODEC.listOf().optionalFieldOf("rostos", List.of()).forGetter(a -> List.copyOf(a.rostos)), Codec.LONG.optionalFieldOf("id", 0L).forGetter(a -> a.id), Codec.STRING.optionalFieldOf("visual", "").forGetter(a -> a.visual),
			Codec.INT.listOf().optionalFieldOf("n", List.of()).forGetter(a -> List.of(a.forca, a.paz ? 1 : 0, a.etapa, a.quando, a.recusas, a.x, a.y, a.z))).apply(i, (l, c, r, id, v, n) -> {
				Alma a = new Alma(Laco.porIndice(l), c, 0);
				a.rostos.addAll(r);
				a.id = id;
				a.visual = v;
				if (n.size() >= 8) {
					a.forca = n.get(0);
					a.paz = n.get(1) != 0;
					a.etapa = n.get(2);
					a.quando = n.get(3);
					a.recusas = n.get(4);
					a.x = n.get(5);
					a.y = n.get(6);
					a.z = n.get(7);
				}
				return a;
			}));

	Laco laco;
	/** O que houve entre os dois: só se lê no plano espiritual. */
	String como;
	int forca;
	boolean paz;
	final List<Rosto> rostos = new ArrayList<>();

	/** Na vida atual: 0 = não voltou desta vez. */
	long id;
	String visual = "";
	/** {@code quando}: dia do próximo passo; {@code recusas}: quantas vezes a pessoa ainda não aceitou, ou o jogador faltou. */
	int etapa, quando, recusas, x, y, z;

	Alma(Laco laco, String como, int forca) {
		this.laco = laco;
		this.como = como;
		this.forca = forca;
	}

	public Laco laco() {
		return laco;
	}

	public boolean paz() {
		return paz;
	}

	public int etapa() {
		return etapa;
	}

	public int quando() {
		return quando;
	}

	public List<Rosto> rostos() {
		return List.copyOf(rostos);
	}

	/** Voltou nesta vida. */
	public boolean presente() {
		return id != 0;
	}

	/** Quem é agora, na Terra. */
	public Pessoa pessoa() {
		return Pessoa.de(id, visual);
	}

	public String papel() {
		Pessoa p = pessoa();
		return p.crianca() ? p.idade() + " anos" : laco == Laco.DIVIDA ? "tem uma oficina" : laco == Laco.PROMESSA ? "toca violão" : p.trabalho();
	}

	/** Quem acompanha a criança: sai do id, para ser sempre o mesmo. */
	public Pessoa responsavel() {
		if (!pessoa().crianca())
			return null;
		long o = id + 104_729;
		return Pessoa.de(o, "morador" + (id % 3 == 0 ? "_m_" : "_f_") + (id % 2 == 0 ? 1 : 4));
	}
}
