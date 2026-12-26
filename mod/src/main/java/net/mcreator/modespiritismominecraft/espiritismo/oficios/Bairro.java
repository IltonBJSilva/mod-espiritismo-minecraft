package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.server.level.ServerLevel;

import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;

import java.util.HashMap;
import java.util.Map;

/** O que cada cidade grande guarda: o clima do bairro, o projeto em andamento e onde ficam os balcões. */
public final class Bairro {
	static final int VOTACAO = 0, OBRA = 1, PRONTO = 2;

	static final Codec<Bairro> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.optionalFieldOf("clima", 50).forGetter(b -> b.clima), Codec.INT.optionalFieldOf("fase", 0).forGetter(b -> b.fase),
			Codec.INT.optionalFieldOf("projeto", 0).forGetter(b -> b.projeto), Codec.INT.optionalFieldOf("progresso", 0).forGetter(b -> b.progresso), Codec.INT.optionalFieldOf("erguido", 0).forGetter(b -> b.erguido),
			Codec.INT.optionalFieldOf("prontos", 0).forGetter(b -> b.prontos), Codec.INT.optionalFieldOf("dia", 0).forGetter(b -> b.dia), Codec.unboundedMap(Codec.STRING, Codec.LONG).optionalFieldOf("postos", Map.of()).forGetter(b -> b.postos))
			.apply(i, (c, f, p, g, e, n, d, m) -> {
				Bairro b = new Bairro();
				b.clima = c;
				b.fase = f;
				b.projeto = p;
				b.progresso = g;
				b.erguido = e;
				b.prontos = n;
				b.dia = d;
				b.postos.putAll(m);
				return b;
			}));

	/** Todas as cidades, pela chave de {@link Enderecos#chave}. */
	static final class Todos {
		static final Codec<Todos> CODEC = Codec.unboundedMap(Codec.STRING, Bairro.CODEC).xmap(m -> {
			Todos t = new Todos();
			t.de.putAll(m);
			return t;
		}, t -> t.de);
		final Map<String, Bairro> de = new HashMap<>();
	}

	int clima = 50, fase, projeto, progresso;
	/** Quanto do progresso já está de pé no mundo. */
	int erguido;
	int prontos, dia;
	final Map<String, Long> postos = new HashMap<>();

	static Bairro de(ServerLevel l, Malha.Cidade c) {
		return l.getData(RegistroOficios.BAIRROS).de.computeIfAbsent(Enderecos.chave(c), k -> new Bairro());
	}

	static void salvar(ServerLevel l) {
		l.setData(RegistroOficios.BAIRROS, l.getData(RegistroOficios.BAIRROS));
	}

	void clima(int v) {
		clima = Math.clamp(clima + v, 0, 100);
	}

	String nomeDoClima() {
		return clima >= 85 ? "Em festa" : clima >= 65 ? "Acolhedor" : clima >= 40 ? "Tranquilo" : clima >= 20 ? "Desanimado" : "Pesado";
	}
}
