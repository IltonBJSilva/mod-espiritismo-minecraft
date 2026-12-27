package net.mcreator.modespiritismominecraft.espiritismo.vidas;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

/** As vidas do jogador e quem caminhou com ele. Na Terra, nada do passado sai daqui para a tela. */
public final class Vidas {
	static final int TETO_VIDAS = 12, TETO_ALMAS = 24;

	/** O resumo de uma vida que terminou. {@code dias} -1: não se sabe. */
	public record Passada(int numero, int dias, List<String> linhas) {
		static final Codec<Passada> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("numero").forGetter(Passada::numero), Codec.INT.optionalFieldOf("dias", -1).forGetter(Passada::dias),
				Codec.STRING.listOf().optionalFieldOf("linhas", List.of()).forGetter(Passada::linhas)).apply(i, Passada::new));
	}

	public static final Codec<Vidas> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.optionalFieldOf("atual", 1).forGetter(v -> v.atual), Codec.INT.optionalFieldOf("inicio", -1).forGetter(v -> v.inicio),
			Codec.INT.optionalFieldOf("caixinha", 0).forGetter(v -> v.caixinha), Passada.CODEC.listOf().optionalFieldOf("passadas", List.of()).forGetter(v -> List.copyOf(v.passadas)),
			Alma.CODEC.listOf().optionalFieldOf("almas", List.of()).forGetter(v -> List.copyOf(v.almas))).apply(i, (a, n, c, p, l) -> {
				Vidas v = new Vidas();
				v.atual = Math.max(1, a);
				v.inicio = n;
				v.caixinha = c;
				v.passadas.addAll(p);
				v.almas.addAll(l);
				return v;
			}));

	/** Número da vida atual e o dia em que começou (-1: antes de o jogo contar). */
	int atual = 1, inicio = -1;
	/** Vida em que o jogador ganhou a caixinha de música pela última vez. */
	int caixinha;
	final List<Passada> passadas = new ArrayList<>();
	final List<Alma> almas = new ArrayList<>();

	public static Vidas de(ServerPlayer p) {
		return p.getData(RegistroVidas.VIDAS);
	}

	static void guardar(ServerPlayer p) {
		p.setData(RegistroVidas.VIDAS, de(p));
	}

	public int atual() {
		return atual;
	}

	public List<Passada> passadas() {
		return List.copyOf(passadas);
	}

	public List<Alma> almas() {
		return List.copyOf(almas);
	}

	/** Quem voltou nesta vida. */
	public List<Alma> presentes() {
		return almas.stream().filter(Alma::presente).toList();
	}
}
