package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;

/** A vida de trabalho e vizinhança de um jogador: profissão, prática, turno, tarefa em mãos, reputação por cidade. */
public final class Carreira {
	/** Tarefas num turno, e turnos num dia. */
	public static final int TURNO = 3, POR_DIA = 9;

	static final Codec<Carreira> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.optionalFieldOf("profissao", "").forGetter(c -> c.profissao), Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("pratica", Map.of()).forGetter(c -> c.pratica),
			Codec.INT.optionalFieldOf("turno", -1).forGetter(c -> c.turno), Codec.INT.optionalFieldOf("hoje", 0).forGetter(c -> c.hoje), Codec.INT.optionalFieldOf("dia", 0).forGetter(c -> c.dia),
			Servico.CODEC.optionalFieldOf("servico", Servico.NENHUM).forGetter(c -> c.servico), Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("reputacao", Map.of()).forGetter(c -> c.reputacao),
			Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("dias", Map.of()).forGetter(c -> c.dias), Codec.INT.optionalFieldOf("horas", 0).forGetter(c -> c.voluntario))
			.apply(i, (p, x, t, h, d, s, r, m, v) -> {
				Carreira c = new Carreira();
				c.profissao = p;
				c.pratica.putAll(x);
				c.turno = t;
				c.hoje = h;
				c.dia = d;
				c.servico = s;
				c.reputacao.putAll(r);
				c.dias.putAll(m);
				c.voluntario = v;
				return c;
			}));

	String profissao = "";
	final Map<String, Integer> pratica = new HashMap<>(), reputacao = new HashMap<>();
	/** Assunto → último dia em que aconteceu (voto, sangue, curso...). */
	final Map<String, Integer> dias = new HashMap<>();
	/** Tarefas feitas neste turno, ou -1 fora dele. */
	int turno = -1;
	int hoje, dia, voluntario;
	Servico servico = Servico.NENHUM;

	static Carreira de(Player p) {
		return p.getData(RegistroOficios.CARREIRA);
	}

	/** Marca para salvar. */
	static void salvar(Player p) {
		p.setData(RegistroOficios.CARREIRA, de(p));
	}

	@Nullable
	Profissao profissao() {
		return Profissao.de(profissao);
	}

	int pratica(@Nullable Profissao p) {
		return p == null ? 0 : pratica.getOrDefault(p.name(), 0);
	}

	int nivel(@Nullable Profissao p) {
		return Profissao.nivel(pratica(p));
	}
}
