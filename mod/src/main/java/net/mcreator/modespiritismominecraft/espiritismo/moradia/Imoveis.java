package net.mcreator.modespiritismominecraft.espiritismo.moradia;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Estilo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.EstruturaCidade;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tira da planta das cidades grandes o que se pode comprar ou alugar: casas sem morador, parte dos apartamentos, salas de
 * escritório e pontos de loja sem comerciante. As contas repetem os sorteios de {@code Obra}, {@code PlantasMetropole} e {@code PlantasMetropoleComercio}; se uma
 * planta mudar, mude aqui também (o robô confere as portas no mundo).
 */
@EventBusSubscriber
public final class Imoveis {
	private static final String[] EDIFICIOS = {"Ipê Amarelo", "Jacarandá", "Sabiá", "Bela Vista", "Aroeira", "Primavera", "Horizonte", "Boa Esperança", "Quaresmeira", "Rio Claro"};

	private record Chave(Malha.Cidade cidade, int u, int v) {
	}

	private static final Map<Chave, List<Imovel>> PRONTOS = new ConcurrentHashMap<>();
	/** Imóveis postos à mão, para os testes em mundo plano. */
	private static final Map<ResourceKey<Level>, Map<Long, Imovel>> EXTRAS = new ConcurrentHashMap<>();

	private Imoveis() {
	}

	public static void extra(ServerLevel l, Imovel i) {
		EXTRAS.computeIfAbsent(l.dimension(), k -> new ConcurrentHashMap<>()).put(i.chave(), i);
	}

	public static void tirarExtra(ServerLevel l, long chave) {
		Map<Long, Imovel> m = EXTRAS.get(l.dimension());
		if (m != null)
			m.remove(chave);
	}

	// ================================================================ Consultas

	/** O imóvel dessa chave, ou null se ali não há nenhum. */
	public static Imovel porChave(ServerLevel l, long chave) {
		Imovel e = EXTRAS.getOrDefault(l.dimension(), Map.of()).get(chave);
		if (e != null)
			return e;
		BlockPos p = BlockPos.of(chave);
		for (Imovel i : noLote(l, p))
			if (i.chave() == chave)
				return i;
		return null;
	}

	/** O imóvel em que o ponto está (por dentro ou na porta), ou null. */
	public static Imovel em(ServerLevel l, BlockPos p) {
		for (Imovel i : EXTRAS.getOrDefault(l.dimension(), Map.of()).values())
			if (i.contem(p) || i.porta(p))
				return i;
		for (Imovel i : noLote(l, p))
			if (i.contem(p) || i.porta(p))
				return i;
		return null;
	}

	/** Os imóveis do lote em que o ponto está (o prédio inteiro). */
	public static List<Imovel> noLote(ServerLevel l, BlockPos p) {
		Malha.Cidade c = Metropoles.em(l, p);
		if (c == null) {
			Collection<Imovel> x = EXTRAS.getOrDefault(l.dimension(), Map.of()).values();
			return x.stream().filter(i -> i.placa().equals(p) || i.contem(p) || i.porta(p)).toList();
		}
		Urbanismo u = Urbanismo.de(c);
		Urbanismo.Lote o = u.lote(u.u(p.getX()), u.v(p.getZ()));
		return o == null ? List.of() : doLote(l, u, o);
	}

	/** Tudo o que há na cidade em que o ponto está (ou na mais próxima). */
	public static List<Imovel> daCidade(ServerLevel l, BlockPos p) {
		Collection<Imovel> x = EXTRAS.getOrDefault(l.dimension(), Map.of()).values();
		List<Imovel> r = new ArrayList<>(x);
		Malha.Cidade c = Metropoles.em(l, p);
		if (c == null && x.isEmpty()) {
			List<Malha.Cidade> perto = Metropoles.perto(l, p);
			c = perto.isEmpty() ? null : perto.get(0);
		}
		if (c != null) {
			Urbanismo u = Urbanismo.de(c);
			for (Urbanismo.Lote o : u.lotes)
				r.addAll(doLote(l, u, o));
		}
		return r;
	}

	// ================================================================ Planta → imóveis

	/** Igual a {@code Obra.sorte}. */
	private static int sorte(int semente, int k, int n) {
		int h = semente * 0x9E3779B9 + k * 0x85EBCA6B;
		h ^= h >>> 15;
		h *= 0x2C1B3C6D;
		h ^= h >>> 13;
		return Math.floorMod(h, n);
	}

	static List<Imovel> doLote(ServerLevel l, Urbanismo u, Urbanismo.Lote o) {
		return switch (o.modelo()) {
			case CASA_TERREA, CASA_SOBRADO, CASA_VARANDA, PREDIO_BAIXO, PREDIO_MEDIO, PREDIO_ALTO, SOBRADO_LOJA, GALERIA -> PRONTOS.computeIfAbsent(new Chave(u.cidade, o.u(), o.v()), k -> calcular(l, u, o));
			default -> List.of();
		};
	}

	private static List<Imovel> calcular(ServerLevel l, Urbanismo u, Urbanismo.Lote o) {
		// A peça só serve para converter coordenadas locais em posições do mundo.
		PecaEspirita p = new PecaEspirita(o.modelo(), o.estilo(), u.mundoX(o.u()), Metropoles.piso(l, u.cidade), u.mundoZ(o.v()), o.direcao(), false, o.variante(), u.cidade.nome());
		boolean vertical = o.frente().getStepX() != 0;
		int canto = vertical ? o.u() : o.v(), fora = o.frente() == Direction.EAST || o.frente() == Direction.SOUTH ? 1 : 0;
		String rua = u.nomeDaRua(vertical, canto / Urbanismo.QUADRA + fora);
		double meio = u.n * Urbanismo.QUADRA / 2.0, d = Math.min(1, Math.hypot(o.u() + 8 - meio, o.v() + 8 - meio) / meio);
		double bairro = (u.cidade.metropole() ? 1.2 : 1) * (1.25 - 0.35 * d);
		int sorteLocal = (int) (u.cidade.semente() ^ o.u() * 7919L ^ o.v() * 104729L);
		return new Planta(p, o, rua, u.cidade.nome(), bairro, sorteLocal).ler();
	}

	/** Monta a lista de um lote a partir das coordenadas locais das plantas (z menor = frente). */
	private static final class Planta {
		final PecaEspirita p;
		final Urbanismo.Lote o;
		final String rua, cidade;
		final double bairro;
		final int local, semente;
		final List<Imovel> r = new ArrayList<>();

		Planta(PecaEspirita p, Urbanismo.Lote o, String rua, String cidade, double bairro, int local) {
			this.p = p;
			this.o = o;
			this.rua = rua;
			this.cidade = cidade;
			this.bairro = bairro;
			this.local = local;
			this.semente = o.variante() & 0xFFFFFF;
		}

		BoundingBox caixa(int x0, int y0, int z0, int x1, int y1, int z1) {
			return BoundingBox.fromCorners(p.posicaoLocal(x0, y0, z0), p.posicaoLocal(x1, y1, z1));
		}

		int preco(double base) {
			double unidade = 0.93 + Imoveis.sorte(local, 900 + r.size(), 15) / 100.0;
			return (int) Math.round(base * bairro * unidade / 10) * 10;
		}

		void por(Imovel.Tipo t, String endereco, int andar, double base, List<BoundingBox> dentro, List<BlockPos> portas, BlockPos placa, int rx, BlockPos chegada) {
			por(t, endereco, andar, base, dentro, portas, placa, rx, chegada, null);
		}

		void por(Imovel.Tipo t, String endereco, int andar, double base, List<BoundingBox> dentro, List<BlockPos> portas, BlockPos placa, int rx, BlockPos chegada, BlockPos letreiro) {
			r.add(new Imovel(portas.get(0).asLong(), t, cidade, endereco, andar, preco(base), dentro, portas, placa, p.posicaoLocal(rx, 1, -2), chegada, o.frente(), letreiro));
		}

		BlockPos at(int x, int y, int z) {
			return p.posicaoLocal(x, y, z);
		}

		List<Imovel> ler() {
			switch (o.modelo()) {
				case CASA_TERREA -> casa("Casa térrea", 1900, 5);
				case CASA_SOBRADO -> casa("Sobrado", 2600, 5);
				case CASA_VARANDA -> casa("Casa com varanda", 2300, 7);
				case SOBRADO_LOJA -> sobrado();
				case GALERIA -> galeria();
				default -> predio();
			}
			return List.copyOf(r);
		}

		void casa(String nome, int base, int z) {
			if ((o.variante() & 1 << EstruturaCidade.BIT_MORADOR) != 0)
				return; // já mora alguém
			por(Imovel.Tipo.CASA, nome + ", " + rua + ", " + (10 + Imoveis.sorte(local, 51, 480)), 0, base, List.of(caixa(3, 0, 3, 14, 11, 14)), List.of(at(7, 1, z)), at(9, 1, 3), 7, at(7, 1, z + 1));
		}

		void sobrado() {
			if (o.pessoas())
				return;
			int n = 10 + Imoveis.sorte(semente, 51, 480);
			por(Imovel.Tipo.APARTAMENTO, "Sobrado, " + rua + ", " + n + ", casa de cima", 1, 1900, List.of(caixa(2, 5, 3, 9, 7, 10)), List.of(at(10, 5, 5)), at(10, 1, 0), 12, at(9, 5, 5));
			por(Imovel.Tipo.LOJA, "Sobrado, " + rua + ", " + n + ", loja", 0, 1800, List.of(caixa(2, 1, 3, 9, 3, 10)), List.of(at(8, 1, 2), at(9, 1, 11)), at(10, 1, 0), 8, at(8, 1, 3), at(10, 2, 1));
		}

		/** Dos dezesseis pontos, um tem comerciante; metade dos outros está à espera de alguém. */
		void galeria() {
			String nome = "Galeria " + EDIFICIOS[Imoveis.sorte(semente, 50, 10)] + ", " + rua + ", loja ";
			int[][] vaos = {{2, 7}, {9, 14}, {16, 21}, {23, 29}};
			int numero = 0;
			for (int f = 0; f <= 6; f += 6)
				for (int k = 0; k < 4; k++)
					for (int lado = 0; lado < 2; lado++) {
						numero++;
						if (f == 0 && k == 1 && lado == 0 || Imoveis.sorte(local, 200 + numero, 2) == 0)
							continue;
						int za = vaos[k][0], zb = vaos[k][1], zm = (za + zb) / 2, x0 = lado == 0 ? 2 : 22;
						por(Imovel.Tipo.LOJA, nome + numero, f / 6, f == 0 ? 1700 : 1400, List.of(caixa(x0, f + 1, za, x0 + 7, f + 4, zb)), List.of(at(lado == 0 ? 10 : 21, f + 1, zm)), at(9, 1, 0), 15,
								at(lado == 0 ? 9 : 22, f + 1, zm), at(lado == 0 ? 11 : 20, f + 3, zm));
					}
		}

		void predio() {
			Modelo m = o.modelo();
			boolean vidro = o.estilo() == Estilo.URBANO_VIDRO, escritorios = switch (m) {
				case PREDIO_MEDIO -> Imoveis.sorte(semente, 12, 4) == 0 || vidro && Imoveis.sorte(semente, 12, 2) == 0;
				case PREDIO_ALTO -> Imoveis.sorte(semente, 12, 4) == 0 || vidro && Imoveis.sorte(semente, 12, 3) > 0;
				default -> false;
			};
			int n = m == Modelo.PREDIO_BAIXO ? 3 + Imoveis.sorte(semente, 10, 2) : m == Modelo.PREDIO_MEDIO ? 6 + Imoveis.sorte(semente, 10, 4) : 11 + Imoveis.sorte(semente, 10, 5);
			boolean comercio = escritorios || n > 4 ? Imoveis.sorte(semente, 24, 4) > 0 : Imoveis.sorte(semente, 24, 2) == 0;
			int numero = 10 + Imoveis.sorte(semente, 51, 990);
			String predio = "Ed. " + EDIFICIOS[Imoveis.sorte(semente, 50, 10)] + ", " + rua + ", " + numero;
			int cabem = m == Modelo.PREDIO_BAIXO ? 3 : 5, antes = r.size();
			for (int i = 1; i < n && r.size() - antes < cabem; i++) {
				int f = 4 * i;
				if (escritorios) {
					if (Imoveis.sorte(local, 60 + i, 4) == 0)
						por(Imovel.Tipo.SALA, predio + ", " + i + "º andar", i, 2300 + 30 * i, List.of(caixa(2, f + 1, 3, 13, f + 3, 7), caixa(2, f + 1, 8, 5, f + 3, 13), caixa(11, f + 1, 8, 13, f + 3, 13)),
								List.of(at(8, f + 1, 8), at(6, f + 1, 9), at(10, f + 1, 9)), at(10, 1, 0), 8, at(8, f + 1, 7), at(7, f + 2, 9));
					continue;
				}
				if (Imoveis.sorte(local, 60 + i * 2, 3) == 0)
					por(Imovel.Tipo.APARTAMENTO, predio + ", ap. " + i + "01", i, 1350 + 35 * i, List.of(caixa(2, f + 1, 3, 7, f + 3, 7), caixa(2, f + 1, 8, 5, f + 3, 13)), List.of(at(6, f + 1, 9)), at(10, 1, 0), 8,
							at(5, f + 1, 9));
				if (Imoveis.sorte(local, 61 + i * 2, 3) == 0 && !(i == 1 && !comercio && o.pessoas()))
					por(Imovel.Tipo.APARTAMENTO, predio + ", ap. " + i + "02", i, 1300 + 35 * i, List.of(caixa(9, f + 1, 3, 13, f + 3, 7), caixa(11, f + 1, 8, 13, f + 3, 13)), List.of(at(10, f + 1, 9)), at(10, 1, 0), 8,
							at(11, f + 1, 9));
			}
			// Por último, para não mudar o preço dos outros. Onde há gente, a loja da esquerda já tem comerciante.
			if (comercio && !o.pessoas())
				por(Imovel.Tipo.LOJA, predio + ", loja 1", 0, 1500, List.of(caixa(2, 1, 3, 5, 3, 13)), List.of(at(5, 1, 2)), at(10, 1, 0), 5, at(5, 1, 3), at(6, 2, 1));
			if (comercio)
				por(Imovel.Tipo.LOJA, predio + ", loja 2", 0, 1400, List.of(caixa(11, 1, 3, 13, 3, 13)), List.of(at(11, 1, 2)), at(10, 1, 0), 11, at(11, 1, 3), at(10, 2, 1));
		}
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent e) {
		PRONTOS.clear();
		EXTRAS.clear();
	}
}
