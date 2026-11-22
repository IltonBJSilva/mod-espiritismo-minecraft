package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;

import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.RandomSource;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import java.util.function.Function;
import java.util.Optional;
import java.util.List;
import java.util.Comparator;
import java.util.ArrayList;

/**
 * Cidade procedural: uma grade de lotes de 16 x 16 blocos (cada lote é uma {@link PecaEspirita} com um {@link Modelo}
 * de lote, alguns ocupam 2 x 1 ou 2 x 2 células), ruas na borda de cada lote, praça no centro, prédios públicos perto
 * do centro, casas e hortas em volta e quatro estradas de saída ({@link PecaEstrada}) que acompanham o terreno.
 * <p>
 * Geração: tudo é decidido aqui, no chunk de início, de forma determinística (seed + posição). O piso da cidade é um
 * só (mediana das alturas amostradas); terreno acidentado demais, água (rio, lago, mar) ou altura abaixo do nível do
 * mar rejeitam o local. A adaptação {@code beard_box} nivela o chão de cada lote; as estradas ficam fora dela.
 * O centro fica no chunk de início e nada passa de 8 chunks dele (limite das referências de estrutura).
 */
public class EstruturaCidade extends Structure {
	public enum Porte implements StringRepresentable {
		POVOADO("povoado", 4, 7, "Povoado de "),
		CIDADE_PEQUENA("cidade_pequena", 6, 9, ""),
		CIDADE_MEDIA("cidade_media", 8, 10, "");

		public static final Codec<Porte> CODEC = StringRepresentable.fromEnum(Porte::values);
		public final String id;
		/** Lado da grade, em células de 16 blocos. */
		public final int celulas;
		/** Diferença máxima de altura (para a mediana) de um lote construído; lotes fora disso ficam vazios. */
		public final int tolerancia;
		public final String prefixo;

		Porte(String id, int celulas, int tolerancia, String prefixo) {
			this.id = id;
			this.celulas = celulas;
			this.tolerancia = tolerancia;
			this.prefixo = prefixo;
		}

		@Override
		public String getSerializedName() {
			return id;
		}

		/** Comprimento de cada estrada de saída (mantém tudo a até 8 chunks do início). */
		public int estrada() {
			return (7 - celulas / 2) * 16 + 8;
		}
	}

	public static final MapCodec<EstruturaCidade> CODEC = RecordCodecBuilder.mapCodec(
			i -> i.group(settingsCodec(i), Porte.CODEC.fieldOf("porte").forGetter(e -> e.porte)).apply(i, EstruturaCidade::new));

	/** Nomes fictícios (topônimos comuns no Brasil; nenhuma cidade real é retratada). */
	public static final String[] NOMES = {"Esperança", "Boa Vista", "Recanto da Paz", "Vale Verde", "Monte Alegre", "Bom Retiro", "Pedra Branca", "Alvorada", "Nova Aurora",
			"Campo Belo", "Rio Claro", "Água Limpa", "Serra Azul", "Bela Vista", "Primavera", "Jardim das Flores", "Nova Esperança", "Sol Nascente", "Boa Esperança",
			"Morada Nova", "Lagoa Serena", "Vista Alegre", "Bom Sossego", "Fraternidade"};

	// bits de variante dos lotes
	public static final int BIT_RUA_LESTE = 0, BIT_RUA_FUNDO = 1, BIT_MORADOR = 2, BIT_PAVIMENTO = 3, BIT_SUB = 4;

	private final Porte porte;

	public EstruturaCidade(Structure.StructureSettings settings, Porte porte) {
		super(settings);
		this.porte = porte;
	}

	public Porte porte() {
		return porte;
	}

	@Override
	public StructureType<?> type() {
		return RegistroMundo.CIDADE.get();
	}

	@Override
	protected Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext ctx) {
		int n = porte.celulas;
		ChunkPos c = ctx.chunkPos();
		int minX = (c.x() - n / 2) * 16, minZ = (c.z() - n / 2) * 16;
		ChunkGenerator gen = ctx.chunkGenerator();
		// Uma amostra no meio de cada célula. Célula com água (rio, lago) ou desnível grande fica VAZIA (sem lote):
		// a cidade contorna rios e morros em vez de aterrá-los. Vazias demais (ou no centro) rejeitam o local.
		int[][] alturas = new int[n][n];
		boolean[][] agua = new boolean[n][n];
		List<Integer> secas = new ArrayList<>();
		for (int i = 0; i < n; i++)
			for (int j = 0; j < n; j++) {
				int x = minX + i * 16 + 8, z = minZ + j * 16 + 8;
				int h = gen.getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, ctx.heightAccessor(), ctx.randomState());
				int fundo = gen.getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, ctx.heightAccessor(), ctx.randomState());
				alturas[i][j] = h;
				agua[i][j] = h != fundo;
				if (!agua[i][j])
					secas.add(h);
			}
		if (secas.size() < n * n * 3 / 4)
			return Optional.empty();
		secas.sort(null);
		int y = secas.get(secas.size() / 2);
		if (y < gen.getSeaLevel() || y > ctx.heightAccessor().getMaxY() - 40)
			return Optional.empty();
		boolean[][] vazio = new boolean[n][n];
		int vazios = 0;
		for (int i = 0; i < n; i++)
			for (int j = 0; j < n; j++)
				if (agua[i][j] || Math.abs(alturas[i][j] - y) > porte.tolerancia) {
					vazio[i][j] = true;
					vazios++;
				}
		if (vazios > n * n / 4)
			return Optional.empty();
		for (int i = n / 2 - 1; i <= n / 2; i++)
			for (int j = n / 2 - 1; j <= n / 2; j++)
				if (vazio[i][j])
					return Optional.empty(); // a praça e o centro precisam de chão
		int cx = minX + n * 8, cz = minZ + n * 8;
		Holder<Biome> bioma = ctx.biomeSource().getNoiseBiome(QuartPos.fromBlock(cx), QuartPos.fromBlock(y), QuartPos.fromBlock(cz), ctx.randomState().sampler());
		RandomSource r = ctx.random();
		Direction dir = Direction.Plane.HORIZONTAL.getRandomDirection(r);
		Estilo central = Estilo.doBioma(bioma, r);
		List<StructurePiece> pecas = planejar(porte, minX, minZ, y, dir, central, rr -> Estilo.doBioma(bioma, rr), r, vazio);
		return Optional.of(new Structure.GenerationStub(new BlockPos(cx, y, cz), b -> pecas.forEach(b::addPiece)));
	}

	// ================================================================== planta da cidade

	/** Um lote planejado, em células (u, v) da grade local da cidade. */
	public record Lote(Modelo modelo, int u, int v, int a, int b) {
	}

	/**
	 * Planeja a cidade inteira (lotes + estradas). Público e independente do gerador de terreno, para os testes.
	 *
	 * @param minX     canto oeste (bloco) da grade
	 * @param minZ     canto norte (bloco) da grade
	 * @param y        piso comum
	 * @param dir      orientação de todas as peças (gira a cidade inteira)
	 * @param central  estilo dos prédios públicos
	 * @param estiloCasa estilo de cada casa (sorteio por bioma)
	 */
	public static List<StructurePiece> planejar(Porte porte, int minX, int minZ, int y, Direction dir, Estilo central, Function<RandomSource, Estilo> estiloCasa,
			RandomSource r) {
		return planejar(porte, minX, minZ, y, dir, central, estiloCasa, r, null);
	}

	/** @param vazio células sem lote (água, morro), em coordenadas de MUNDO relativas a (minX, minZ); pode ser null */
	public static List<StructurePiece> planejar(Porte porte, int minX, int minZ, int y, Direction dir, Estilo central, Function<RandomSource, Estilo> estiloCasa,
			RandomSource r, @javax.annotation.Nullable boolean[][] vazio) {
		int n = porte.celulas;
		String nome = porte.prefixo + NOMES[r.nextInt(NOMES.length)];
		int tamanho = n * 16;
		BoundingBox cidade = new BoundingBox(minX, y, minZ, minX + tamanho - 1, y + 11, minZ + tamanho - 1);
		// Converte as células vazias (mundo) para a grade local (u, v) da orientação sorteada.
		boolean[][] bloqueio = new boolean[n][n];
		if (vazio != null)
			for (int u = 0; u < n; u++)
				for (int v = 0; v < n; v++) {
					BlockPos c = mapear(cidade, dir, u * 16 + 8, v * 16 + 8);
					bloqueio[u][v] = vazio[(c.getX() - minX) / 16][(c.getZ() - minZ) / 16];
				}
		List<Lote> lotes = lotes(porte, r, bloqueio);
		List<StructurePiece> pecas = new ArrayList<>();
		int moradoresMax = ConfigMundo.moradoresMax(porte), moradores = 0;
		for (Lote l : lotes) {
			int var = 0;
			if (l.u() + l.a() == n)
				var |= 1 << BIT_RUA_LESTE;
			if (l.v() + l.b() == n)
				var |= 1 << BIT_RUA_FUNDO;
			if (porte != Porte.POVOADO)
				var |= 1 << BIT_PAVIMENTO;
			var |= r.nextInt(16) << BIT_SUB;
			boolean casa = l.modelo() == Modelo.CASA_TERREA || l.modelo() == Modelo.CASA_SOBRADO || l.modelo() == Modelo.CASA_VARANDA || l.modelo() == Modelo.HORTA;
			if (!casa || (moradores < moradoresMax && r.nextInt(10) < 7)) {
				var |= 1 << BIT_MORADOR;
				if (casa)
					moradores++;
			}
			Estilo est = casa ? estiloCasa.apply(r) : central;
			BoundingBox bb = caixa(cidade, dir, l.u() * 16, l.v() * 16, l.a() * 16, l.b() * 16, y, 12);
			pecas.add(new PecaEspirita(l.modelo(), est, bb.minX(), y, bb.minZ(), dir, true, var, nome));
		}
		// Estradas de saída (meio de cada lado), largura 3, alinhadas com a rua da coluna/linha do meio.
		int meio = (n / 2) * 16, L = porte.estrada();
		// {u0, v0, du, dv, u da ponta de fora, v da ponta de fora, u de dentro, v de dentro}
		int[][] saidas = {{meio, -L, 3, L, meio + 1, -L, meio + 1, -1}, {meio, tamanho, 3, L, meio + 1, tamanho + L - 1, meio + 1, tamanho},
				{-L, meio, L, 3, -L, meio + 1, -1, meio + 1}, {tamanho, meio, L, 3, tamanho + L - 1, meio + 1, tamanho, meio + 1}};
		for (int[] s : saidas) {
			BoundingBox bb = caixa(cidade, dir, s[0], s[1], s[2], s[3], y - 48, 96);
			BlockPos fora = mapear(cidade, dir, s[4], s[5]), dentro = mapear(cidade, dir, s[6], s[7]);
			Direction saida = Direction.getApproximateNearest(fora.getX() - dentro.getX(), 0, fora.getZ() - dentro.getZ());
			pecas.add(new PecaEstrada(bb, central, nome, fora.getX(), fora.getZ(), saida));
		}
		return pecas;
	}

	/** Lotes da cidade, por porte. */
	public static List<Lote> lotes(Porte porte, RandomSource r, boolean[][] bloqueio) {
		int n = porte.celulas;
		boolean[][] ocupado = new boolean[n][n];
		for (int u = 0; u < n; u++)
			for (int v = 0; v < n; v++)
				ocupado[u][v] = bloqueio[u][v];
		List<Lote> lotes = new ArrayList<>();
		// Ordem das células: do centro para fora, com pequeno sorteio nos empates.
		List<int[]> ordem = new ArrayList<>();
		double meio = (n - 1) / 2.0;
		for (int u = 0; u < n; u++)
			for (int v = 0; v < n; v++)
				ordem.add(new int[]{u, v, (int) (((u - meio) * (u - meio) + (v - meio) * (v - meio)) * 100 + r.nextInt(60))});
		ordem.sort(Comparator.comparingInt(o -> o[2]));

		// Praça no centro.
		if (n >= 6)
			colocar(lotes, ocupado, Modelo.PRACA, n / 2 - 1, n / 2 - 1, 2, 2);
		else
			colocar(lotes, ocupado, Modelo.PRACINHA, n / 2 - 1, n / 2 - 1, 1, 1);

		List<Modelo> publicos = switch (porte) {
			case POVOADO -> List.of(Modelo.CENTRO_BAIRRO, Modelo.MERCADO, Modelo.ESCOLINHA, Modelo.POSTO_SAUDE, Modelo.HORTA);
			case CIDADE_PEQUENA -> List.of(Modelo.CENTRO_BAIRRO, Modelo.ESCOLA, Modelo.POSTO_SAUDE, Modelo.MERCADO, Modelo.BIBLIOTECA, Modelo.HOSPEDARIA, Modelo.OFICINA,
					Modelo.CENTRO_COMUNITARIO, Modelo.HORTA, Modelo.PRACINHA);
			case CIDADE_MEDIA -> List.of(Modelo.CENTRO_CIDADE, Modelo.ESCOLA, Modelo.HOSPITAL, Modelo.MERCADO, Modelo.MERCADO, Modelo.BIBLIOTECA, Modelo.HOSPEDARIA,
					Modelo.OFICINA, Modelo.CENTRO_COMUNITARIO, Modelo.CENTRO_BAIRRO, Modelo.ESCOLINHA, Modelo.HORTA, Modelo.HORTA, Modelo.PRACINHA);
		};
		for (Modelo m : publicos) {
			int a = m.largura / 16, b = m.profundidade / 16;
			for (int[] o : ordem)
				if (cabe(ocupado, o[0], o[1], a, b)) {
					colocar(lotes, ocupado, m, o[0], o[1], a, b);
					break;
				}
		}
		Modelo[] casas = {Modelo.CASA_TERREA, Modelo.CASA_TERREA, Modelo.CASA_SOBRADO, Modelo.CASA_VARANDA, Modelo.CASA_VARANDA};
		for (int[] o : ordem)
			if (!ocupado[o[0]][o[1]]) {
				int s = r.nextInt(20);
				Modelo m = s < 2 ? Modelo.HORTA : s < 3 ? Modelo.PRACINHA : casas[r.nextInt(casas.length)];
				colocar(lotes, ocupado, m, o[0], o[1], 1, 1);
			}
		return lotes;
	}

	private static boolean cabe(boolean[][] ocupado, int u, int v, int a, int b) {
		int n = ocupado.length;
		if (u + a > n || v + b > n)
			return false;
		for (int i = u; i < u + a; i++)
			for (int j = v; j < v + b; j++)
				if (ocupado[i][j])
					return false;
		return true;
	}

	private static void colocar(List<Lote> lotes, boolean[][] ocupado, Modelo m, int u, int v, int a, int b) {
		for (int i = u; i < u + a; i++)
			for (int j = v; j < v + b; j++)
				ocupado[i][j] = true;
		lotes.add(new Lote(m, u, v, a, b));
	}

	/**
	 * Coordenada local da cidade (u, v) para o mundo, com as mesmas fórmulas de {@code StructurePiece.getWorldX/Z}:
	 * assim cada lote, com a mesma orientação, encaixa exatamente na grade.
	 */
	public static BlockPos mapear(BoundingBox cidade, Direction dir, int u, int v) {
		int x, z;
		switch (dir) {
			case SOUTH -> {
				x = cidade.minX() + u;
				z = cidade.minZ() + v;
			}
			case WEST -> {
				x = cidade.maxX() - v;
				z = cidade.minZ() + u;
			}
			case EAST -> {
				x = cidade.minX() + v;
				z = cidade.minZ() + u;
			}
			default -> {
				x = cidade.minX() + u;
				z = cidade.maxZ() - v;
			}
		}
		return new BlockPos(x, cidade.minY(), z);
	}

	/** Caixa no mundo de um retângulo local (u0, v0, largura em u, profundidade em v). */
	public static BoundingBox caixa(BoundingBox cidade, Direction dir, int u0, int v0, int du, int dv, int y, int altura) {
		BlockPos a = mapear(cidade, dir, u0, v0), b = mapear(cidade, dir, u0 + du - 1, v0 + dv - 1);
		return new BoundingBox(Math.min(a.getX(), b.getX()), y, Math.min(a.getZ(), b.getZ()), Math.max(a.getX(), b.getX()), y + altura - 1, Math.max(a.getZ(), b.getZ()));
	}

	/** Só para os testes: monta um builder com as peças. */
	public static StructurePiecesBuilder construtor(List<StructurePiece> pecas) {
		StructurePiecesBuilder b = new StructurePiecesBuilder();
		pecas.forEach(b::addPiece);
		return b;
	}
}
