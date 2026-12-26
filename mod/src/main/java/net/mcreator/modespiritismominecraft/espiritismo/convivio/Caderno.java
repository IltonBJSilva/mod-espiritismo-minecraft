package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** O que o jogador guarda das pessoas: quem conheceu, o que ouviu, o que prometeu, com quem vive e os filhos. */
public final class Caderno {
	/** O que se sabe de alguém (bits). */
	static final int FAMILIA = 1, TRABALHO = 2, SOBRE = 4, META = 8, PROBLEMA = 16, HUMOR = 32;
	private static final int TETO = 300;

	/** Só o que a ficha não gera sozinha é escrito ("" = igual à ficha). */
	static final class Ficha {
		static final Codec<Ficha> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.LONG.fieldOf("id").forGetter(f -> f.id), Codec.STRING.optionalFieldOf("visual", "").forGetter(f -> f.visual),
				Codec.STRING.optionalFieldOf("nome", "").forGetter(f -> f.nome), Codec.STRING.optionalFieldOf("papel", "").forGetter(f -> f.papel),
				Codec.INT.listOf().fieldOf("n").forGetter(f -> List.of(f.x, f.z, f.desde, f.ultimo, f.sabe))).apply(i, (id, v, n, p, k) -> {
					Ficha f = new Ficha(id);
					f.visual = v;
					f.nome = n;
					f.papel = p;
					if (k.size() >= 5) {
						f.x = k.get(0);
						f.z = k.get(1);
						f.desde = k.get(2);
						f.ultimo = k.get(3);
						f.sabe = k.get(4);
					}
					return f;
				}));
		final long id;
		String visual = "", nome = "", papel = "";
		int x, z, desde, ultimo, sabe;

		Ficha(long id) {
			this.id = id;
		}

		Pessoa pessoa() {
			Pessoa p = visual.isEmpty() ? Pessoa.de(id) : visual.startsWith("crianca") ? Pessoa.de(id).comIdade((Integer.parseInt(visual.substring(visual.indexOf(':') + 1)) - 44) / 3) : Pessoa.de(id, visual);
			return papel.isEmpty() ? p : p.naFuncao(papel);
		}

		String comoSeChama() {
			return nome.isEmpty() ? pessoa().nomeCompleto() : nome;
		}
	}

	/** Pendências. A ordem é salva: só acrescente no fim. */
	enum Tipo {
		/** {@code dia}: quando ficou de voltar. */
		PROMESSA,
		/** {@code alvo}: de quem é; {@code extra}: {@link Segredo} e, somado a 100, se foi contado. */
		SEGREDO,
		/** Ajudou no objetivo da semana {@code extra}. */
		AJUDA
	}

	record Pendencia(Tipo tipo, long quem, long alvo, int dia, int extra) {
		static final Codec<Pendencia> CODEC = Codec.LONG.listOf().xmap(l -> new Pendencia(Tipo.values()[Mth.clamp(l.get(0).intValue(), 0, Tipo.values().length - 1)], l.get(1), l.get(2), l.get(3).intValue(), l.get(4).intValue()),
				p -> List.of((long) p.tipo.ordinal(), p.quem, p.alvo, (long) p.dia, (long) p.extra));
	}

	/** Um filho do jogador. {@code cuidado}: último dia em que recebeu atenção; {@code carinho}: 0 a 100. */
	record Filho(long id, String nome, String sobrenome, int idade, int chegou, int cuidado, int carinho) {
		static final Codec<Filho> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.LONG.fieldOf("id").forGetter(Filho::id), Codec.STRING.fieldOf("nome").forGetter(Filho::nome), Codec.STRING.fieldOf("sobrenome").forGetter(Filho::sobrenome),
				Codec.INT.fieldOf("idade").forGetter(Filho::idade), Codec.INT.fieldOf("chegou").forGetter(Filho::chegou), Codec.INT.fieldOf("cuidado").forGetter(Filho::cuidado),
				Codec.INT.fieldOf("carinho").forGetter(Filho::carinho)).apply(i, Filho::new));

		int anos(int dia) {
			return Math.min(13, idade + Math.max(0, dia - chegou) / 10);
		}

		Pessoa pessoa(int dia) {
			return Pessoa.de(id).chamada(nome, sobrenome).comIdade(Math.max(2, anos(dia)));
		}

		Filho cuidado(int dia, int mais) {
			return new Filho(id, nome, sobrenome, idade, chegou, dia, Mth.clamp(carinho + mais, 0, 100));
		}
	}

	/** Etapas da vida a dois. */
	static final int NADA = 0, NAMORO = 1, NOIVADO = 2, CASADO = 3;

	final Map<Long, Ficha> fichas = new LinkedHashMap<>();
	final List<Pendencia> pendencias = new ArrayList<>();
	final List<Filho> filhos = new ArrayList<>();
	/** Quem já disse que não quer namorar: não se insiste. */
	final List<Long> naos = new ArrayList<>();
	long par;
	int etapa, desde;
	/** Dia em que chega um filho por adoção (0 = ninguém a caminho). */
	int chega;

	static final Codec<Caderno> CODEC = RecordCodecBuilder.create(i -> i.group(Ficha.CODEC.listOf().optionalFieldOf("fichas", List.of()).forGetter(c -> List.copyOf(c.fichas.values())),
			Pendencia.CODEC.listOf().optionalFieldOf("pendencias", List.of()).forGetter(c -> List.copyOf(c.pendencias)), Filho.CODEC.listOf().optionalFieldOf("filhos", List.of()).forGetter(c -> List.copyOf(c.filhos)),
			Codec.LONG.listOf().optionalFieldOf("naos", List.of()).forGetter(c -> List.copyOf(c.naos)), Codec.LONG.listOf().optionalFieldOf("par", List.of()).forGetter(c -> List.of(c.par, (long) c.etapa, (long) c.desde, (long) c.chega)))
			.apply(i, (f, p, h, n, par) -> {
				Caderno c = new Caderno();
				f.forEach(x -> c.fichas.put(x.id, x));
				c.pendencias.addAll(p);
				c.filhos.addAll(h);
				c.naos.addAll(n);
				if (par.size() >= 4) {
					c.par = par.get(0);
					c.etapa = par.get(1).intValue();
					c.desde = par.get(2).intValue();
					c.chega = par.get(3).intValue();
				}
				return c;
			}));

	public static Caderno de(ServerPlayer p) {
		return p.getData(RegistroConvivio.CADERNO);
	}

	/** Depois de mudar: marca para salvar. */
	static void guardar(ServerPlayer p) {
		p.setData(RegistroConvivio.CADERNO, p.getData(RegistroConvivio.CADERNO));
	}

	/** Anota que conversou com {@code p} em {@code onde}. */
	Ficha anotar(Pessoa p, String nome, Vec3 onde, int dia) {
		Ficha f = fichas.remove(p.id());
		if (f == null) {
			f = new Ficha(p.id());
			f.desde = dia;
		}
		Pessoa base = Pessoa.de(p.id());
		f.visual = base.visual().equals(p.visual()) ? "" : p.visual();
		f.nome = nome.equals(p.nomeCompleto()) && nome.equals(f.pessoa().nomeCompleto()) ? "" : nome;
		f.papel = p.funcao();
		f.x = Mth.floor(onde.x);
		f.z = Mth.floor(onde.z);
		f.ultimo = dia;
		fichas.put(p.id(), f); // a mais recente fica no fim
		if (fichas.size() > TETO)
			for (Long id : List.copyOf(fichas.keySet()))
				if (id != par && pendencias.stream().noneMatch(x -> x.quem == id || x.alvo == id)) {
					fichas.remove(id);
					break;
				}
		return f;
	}

	void soube(long id, int bits) {
		Ficha f = fichas.get(id);
		if (f != null)
			f.sabe |= bits;
	}

	@Nullable
	Pendencia pendente(Tipo t, long quem) {
		for (Pendencia p : pendencias)
			if (p.tipo == t && p.quem == quem)
				return p;
		return null;
	}

	/** Troca (ou põe) a pendência deste tipo com esta pessoa. */
	void pendurar(Pendencia n) {
		pendencias.removeIf(p -> p.tipo == n.tipo && p.quem == n.quem);
		pendencias.add(n);
		while (pendencias.size() > 60)
			pendencias.removeFirst();
	}

	void resolver(@Nullable Pendencia p) {
		pendencias.remove(p);
	}

	public boolean casado() {
		return etapa == CASADO;
	}

	/** Quem namora, noiva ou é casado com o jogador; null se ninguém. */
	@Nullable
	public Pessoa companhia() {
		if (etapa == NADA)
			return null;
		Ficha f = fichas.get(par);
		return f == null ? Pessoa.de(par) : f.pessoa();
	}
}
