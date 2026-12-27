package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia.Edificio;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Aparelho;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.AparelhoBlock;

import java.util.ArrayList;
import java.util.List;

/** Onde fica cada aparelho da cidade. A mesma tabela serve ao desenho dos prédios, aos moradores e à Ferramenta do Desenvolvedor. */
public final class AparelhosColonia {
	/** Coordenadas locais do edifício (ver {@link Quadro}); {@code frente} é o lado de quem usa. */
	record Lugar(Aparelho tipo, String edificio, int x, int y, int z, Direction frente) {
	}

	/** Um aparelho na cidade: {@code pos} do bloco e {@code frente} já no mundo. */
	public record Posto(Aparelho tipo, String edificio, BlockPos pos, Direction frente) {
		public BlockPos diante() {
			return pos.relative(frente);
		}
	}

	private static final Direction S = Direction.SOUTH, N = Direction.NORTH, W = Direction.WEST;
	static final List<Lugar> LUGARES = List.of(new Lugar(Aparelho.GLOBO, "comunicacao", 0, 1, -2, S), new Lugar(Aparelho.RECEPTOR, "comunicacao", 14, 1, -11, S),
			new Lugar(Aparelho.RECEPTOR, "governadoria", -9, 3, -3, S), new Lugar(Aparelho.PAINEL, "governadoria", 9, 3, -3, S), new Lugar(Aparelho.RECEPTOR, "hospital", 0, 1, 6, S),
			new Lugar(Aparelho.LEITO, "hospital", -5, 1, -14, S), new Lugar(Aparelho.LEITO, "hospital", 4, 1, -14, S), new Lugar(Aparelho.LEITO, "regeneracao", 0, 1, -5, S),
			new Lugar(Aparelho.LEITO, "regeneracao", -13, 1, -7, S), new Lugar(Aparelho.LEITO, "regeneracao", -13, 1, -4, S), new Lugar(Aparelho.PAINEL, "oficinas", 6, 1, -5, S),
			new Lugar(Aparelho.MUSICA, "oficinas", -6, 1, -5, S), new Lugar(Aparelho.MUSICA, "elevacao", 9, 1, -6, S), new Lugar(Aparelho.MAGNETIZADOR, "reservatorio", 0, 1, 6, S),
			new Lugar(Aparelho.MAGNETIZADOR, "uniao_divina", 0, 1, 6, S), new Lugar(Aparelho.ARQUIVO, "esclarecimento", 8, 1, -8, S), new Lugar(Aparelho.ARQUIVO, "esclarecimento", -14, 1, 8, N),
			new Lugar(Aparelho.VOLITACAO, "pavilhao_aguas", 8, 1, 9, S), // o quadro de serviço de cada Ministério
			new Lugar(Aparelho.PAINEL, "regeneracao", 10, 1, 3, W), new Lugar(Aparelho.PAINEL, "auxilio", 10, 1, 3, W), new Lugar(Aparelho.PAINEL, "comunicacao", 10, 1, 3, W),
			new Lugar(Aparelho.PAINEL, "esclarecimento", 10, 1, 3, W), new Lugar(Aparelho.PAINEL, "elevacao", 10, 1, 3, W), new Lugar(Aparelho.PAINEL, "uniao_divina", 10, 1, 3, W));

	private static BlockPos centroDosPostos;
	private static List<Posto> postos = List.of();

	private AparelhosColonia() {
	}

	/** Põe os aparelhos deste edifício no desenho. */
	static void desenhar(Lote l, Edificio e) {
		Quadro q = null;
		for (Lugar a : LUGARES)
			if (a.edificio.equals(e.id())) {
				if (q == null)
					q = new Quadro(l, e);
				q.s(a.x, a.y, a.z, AparelhoBlock.estado(a.tipo, a.frente));
			}
	}

	/** Todos os aparelhos da cidade com centro em {@code centro}. */
	public static List<Posto> em(BlockPos centro) {
		List<Posto> v = new ArrayList<>();
		Lote l = new Lote(centro, null);
		for (Lugar a : LUGARES) {
			Edificio e = LayoutColonia.edificio(a.edificio);
			if (e != null) {
				Quadro q = new Quadro(l, e);
				v.add(new Posto(a.tipo, a.edificio, q.p(a.x, a.y, a.z), q.d(a.frente)));
			}
		}
		return v;
	}

	/** Um ponto dentro de um edifício da cidade com centro em {@code centro}, a partir das coordenadas locais dele. */
	public static Vec3 ponto(BlockPos centro, String edificio, double x, double y, double z) {
		Quadro q = new Quadro(new Lote(centro, null), LayoutColonia.edificio(edificio));
		BlockPos o = q.p(0, 0, 0), a = q.p(1, 0, 0).subtract(o), b = q.p(0, 0, 1).subtract(o);
		return Vec3.atBottomCenterOf(o).add(a.getX() * x + b.getX() * z, y, a.getZ() * x + b.getZ() * z);
	}

	/** Direção do desenho do edifício → direção no mundo. */
	public static Direction virar(String edificio, Direction local) {
		return new Quadro(new Lote(BlockPos.ZERO, null), LayoutColonia.edificio(edificio)).d(local);
	}

	/** Mundos já construídos recebem aqui os aparelhos novos, sem refazer o prédio: só os que estão perto, e só onde há lugar vago. */
	public static void repor(ServerLevel level, BlockPos perto) {
		for (Posto a : postos(level))
			if (a.pos.closerThan(perto, 32) && level.isLoaded(a.pos) && level.getBlockState(a.pos).isAir() && !level.getBlockState(a.pos.below()).isAir())
				level.setBlock(a.pos, AparelhoBlock.estado(a.tipo, a.frente), 3);
	}

	/** Os aparelhos de Nosso Lar neste mundo (vazio fora de lá). O bloco pode ainda não estar lá num mundo que se atualiza. */
	public static synchronized List<Posto> postos(ServerLevel level) {
		BlockPos c = ColoniaApi.local(level, "centro");
		if (c == null)
			return List.of();
		if (!c.equals(centroDosPostos)) {
			postos = List.copyOf(em(c));
			centroDosPostos = c;
		}
		return postos;
	}
}
