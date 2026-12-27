package net.mcreator.modespiritismominecraft.espiritismo.bonus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A ficha de serviço de UM jogador, salva com ele: contas, histórico e cartas que ainda não foram contadas por quem as recebeu. */
public final class DadosBonus {
	public static final int LINHAS = 40;
	private final Map<String, Integer> contas;
	private final List<Linha> historico;
	final Map<String, String> cartas;

	/** Uma linha da ficha. {@code bonus} positivo entrou, negativo foi usado, zero é só lembrança. */
	public record Linha(int dia, String texto, int horas, int bonus) {
		static final Codec<Linha> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("dia").forGetter(Linha::dia), Codec.STRING.fieldOf("texto").forGetter(Linha::texto),
				Codec.INT.optionalFieldOf("horas", 0).forGetter(Linha::horas), Codec.INT.optionalFieldOf("bonus", 0).forGetter(Linha::bonus)).apply(i, Linha::new));
	}

	public static final Codec<DadosBonus> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("contas", Map.of()).forGetter(d -> Map.copyOf(d.contas)),
			Linha.CODEC.listOf().optionalFieldOf("historico", List.of()).forGetter(d -> List.copyOf(d.historico)),
			Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("cartas", Map.of()).forGetter(d -> Map.copyOf(d.cartas))).apply(i, DadosBonus::new));

	public DadosBonus() {
		this(Map.of(), List.of(), Map.of());
	}

	private DadosBonus(Map<String, Integer> contas, List<Linha> historico, Map<String, String> cartas) {
		this.contas = new HashMap<>(contas);
		this.historico = new ArrayList<>(historico);
		this.cartas = new HashMap<>(cartas);
	}

	public static DadosBonus de(Player p) {
		return p.getData(RegistroBonus.DADOS);
	}

	void salvar(Player p) {
		p.setData(RegistroBonus.DADOS, this);
	}

	public int n(String conta) {
		return contas.getOrDefault(conta, 0);
	}

	void por(String conta, int v) {
		contas.put(conta, v);
	}

	void somar(String conta, int v) {
		contas.merge(conta, v, Integer::sum);
	}

	int soma(String prefixo) {
		int s = 0;
		for (var e : contas.entrySet())
			if (e.getKey().startsWith(prefixo))
				s += e.getValue();
		return s;
	}

	void anotar(int dia, String texto, int horas, int bonus) {
		historico.add(new Linha(dia, texto, horas, bonus));
		while (historico.size() > LINHAS)
			historico.removeFirst();
	}

	public List<Linha> historico() {
		return List.copyOf(historico);
	}
}
