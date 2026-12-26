package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import com.mojang.serialization.Codec;

import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

/** O que uma pessoa guarda de UM jogador. */
public final class Vinculo {
	/** Quantas pessoas cada jogador lembra; a que está há mais tempo sem conversa sai primeiro. */
	public static final int TETO = 300;
	/** Etapas do problema: ainda não contou; contou; ouviu um conselho e vai pensar. */
	static final int NAO_CONTOU = 0, CONTOU = 1, ACONSELHADO = 2;

	int confianca, encontros, dia = -1, etapa, ciclo, diaConselho, resposta;
	/** Vai seguir o conselho quando chegar o dia? */
	boolean segue;

	public int confianca() {
		return confianca;
	}

	public int encontros() {
		return encontros;
	}

	/** Um fato fora da conversa que aproxima (ou afasta). */
	public void aproximar(int d) {
		mudar(d);
		encontros = Math.max(1, encontros);
	}

	/** @return quanto mudou de verdade */
	int mudar(int d) {
		int antes = confianca;
		confianca = Mth.clamp(confianca + d, -100, 100);
		return confianca - antes;
	}

	private List<Long> lista(long id) {
		return List.of(id, (long) confianca, (long) encontros, (long) dia, (long) etapa, (long) ciclo, (long) diaConselho, (long) resposta, segue ? 1L : 0L);
	}

	/** Todos os vínculos de um jogador (attachment), por id da pessoa, do mais antigo ao mais recente. */
	public static final class Todos {
		public static final Codec<Todos> CODEC = Codec.LONG.listOf().listOf().xmap(l -> {
			Todos t = new Todos();
			for (List<Long> v : l)
				if (v.size() >= 9) {
					Vinculo k = t.de(v.get(0));
					k.confianca = Mth.clamp(v.get(1).intValue(), -100, 100);
					k.encontros = v.get(2).intValue();
					k.dia = v.get(3).intValue();
					k.etapa = Mth.clamp(v.get(4).intValue(), 0, 2);
					k.ciclo = Math.max(0, v.get(5).intValue());
					k.diaConselho = v.get(6).intValue();
					k.resposta = Math.max(0, v.get(7).intValue());
					k.segue = v.get(8) != 0;
				}
			return t;
		}, t -> {
			List<List<Long>> l = new ArrayList<>();
			t.mapa.forEach((id, k) -> l.add(k.lista(id)));
			return l;
		});

		private final LinkedHashMap<Long, Vinculo> mapa = new LinkedHashMap<>(16, 0.75F, true);

		/** O vínculo com esta pessoa (novo se nunca se viram). */
		public Vinculo de(long id) {
			Vinculo v = mapa.get(id);
			if (v == null) {
				mapa.put(id, v = new Vinculo());
				if (mapa.size() > TETO)
					mapa.remove(mapa.keySet().iterator().next());
			}
			return v;
		}

		/** Quem tem pelo menos esta confiança no jogador. */
		public List<Long> amigos(int confianca) {
			List<Long> l = new ArrayList<>();
			mapa.forEach((id, v) -> {
				if (v.confianca >= confianca)
					l.add(id);
			});
			return l;
		}

		/** A confiança desta pessoa, sem criar um vínculo novo. */
		int confiancaCom(long id) {
			for (var e : mapa.entrySet())
				if (e.getKey() == id)
					return e.getValue().confianca;
			return 0;
		}

		int cicloCom(long id) {
			for (var e : mapa.entrySet())
				if (e.getKey() == id)
					return e.getValue().ciclo;
			return 0;
		}

		public int quantos() {
			return mapa.size();
		}

		public void esquecer() {
			mapa.clear();
		}
	}
}
