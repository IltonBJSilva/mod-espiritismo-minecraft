package net.mcreator.modespiritismominecraft.espiritismo.metropole;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.RegistroCidade;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.SemaforoBlock;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.SinalPedestreBlock;
import net.mcreator.modespiritismominecraft.espiritismo.transito.ConfigTransito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.jspecify.annotations.Nullable;

/**
 * Sinais das cidades. A cor sai do relógio do mundo e do cruzamento, sem guardar nada: blocos, carros e pedestres fazem a mesma
 * conta e nunca discordam. Os postes são colocados uma única vez por cruzamento, também nas cidades que já existiam.
 */
@EventBusSubscriber
public final class Semaforos {
	/** Um ciclo: a rua leste-oeste abre primeiro; depois do amarelo, um instante com tudo fechado; então a norte-sul. */
	public static final int VERDE = 200, AMARELO = 40, LIMPA = 20, MEIO = VERDE + AMARELO + LIMPA, CICLO = 2 * MEIO;
	/** Tempo em que o pedestre pode começar a atravessar, e até quando o verde pisca para quem já está na faixa. */
	public static final int SIGA = 100, PISCA = 230;
	private static final int PERTO = 96;

	public enum Luz implements StringRepresentable {
		VERMELHO, AMARELO, VERDE, DESLIGADO;

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	public enum Sinal implements StringRepresentable {
		PARE, SIGA, PISCA, APAGADO;

		@Override
		public String getSerializedName() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	/** Um cruzamento com sinais. */
	public record Esquina(Urbanismo u, int i, int j) {
		long chave() {
			return BlockPos.asLong(u.mundoX(i * Urbanismo.QUADRA), 0, u.mundoZ(j * Urbanismo.QUADRA));
		}

		/** Cruzamentos vizinhos abrem em tempos diferentes. */
		int desvio() {
			return Math.floorMod((i * 3 + j * 5) * 40, CICLO) + ADIANTO.getOrDefault(chave(), 0);
		}
	}

	/** Quanto o botão (ou uma ambulância) adiantou cada cruzamento. */
	private static final Map<Long, Integer> ADIANTO = new HashMap<>();

	private Semaforos() {
	}

	// ================================================================ Conta

	public static int momento(long tempo, int desvio) {
		return (int) Math.floorMod(tempo + desvio, (long) CICLO);
	}

	/** @param ruaX a rua em que o carro anda é a leste-oeste */
	public static Luz luz(int m, boolean ruaX) {
		int k = ruaX ? m : Math.floorMod(m - MEIO, CICLO);
		return k < VERDE ? Luz.VERDE : k < VERDE + AMARELO ? Luz.AMARELO : Luz.VERMELHO;
	}

	/** @param ruaX a rua atravessada é a leste-oeste: só se anda enquanto a outra está aberta */
	public static Sinal pedestre(int m, boolean ruaX) {
		int k = ruaX ? Math.floorMod(m - MEIO, CICLO) : m;
		return k < SIGA ? Sinal.SIGA : k < PISCA ? Sinal.PISCA : Sinal.PARE;
	}

	/** Ticks até alguma luz deste cruzamento mudar. */
	public static int ateMudar(int m) {
		int k = m % MEIO;
		for (int x : new int[]{SIGA, VERDE, PISCA, VERDE + AMARELO, MEIO})
			if (k < x)
				return x - k;
		return 1;
	}

	/** Falta energia neste cruzamento? */
	public static boolean apagado(ServerLevel l, Esquina e) {
		return net.mcreator.modespiritismominecraft.espiritismo.imprevistos.Apagoes.semLuz(l, e.u.mundoX(e.i * Urbanismo.QUADRA), e.u.mundoZ(e.j * Urbanismo.QUADRA));
	}

	public static int momento(ServerLevel l, @Nullable Esquina e) {
		return momento(l.getGameTime(), e == null ? 0 : e.desvio());
	}

	// ================================================================ Onde

	/** Nem toda esquina tem sinal: as avenidas sempre, as outras uma sim, uma não. Precisa de três ruas; os portões ficam livres. */
	public static boolean tem(Urbanismo u, int i, int j) {
		int ruas = 0;
		for (Direction d : Direction.Plane.HORIZONTAL) {
			if (Trafego.portao(u, i, j, d))
				return false;
			ruas += Trafego.rua(u, i, j, d) ? 1 : 0;
		}
		return ruas >= 3 && (i == u.n / 2 || j == u.n / 2 || (i + j) % 2 == 0);
	}

	/** O cruzamento com sinais mais próximo do ponto, até {@code raio} blocos do centro dele, ou null. */
	@Nullable
	public static Esquina esquina(ServerLevel l, double x, double z, double raio) {
		Malha m = Metropoles.malha(l);
		Malha.Cidade c = m == null ? null : m.em(x, z, 16);
		if (c == null)
			return null;
		Urbanismo u = Urbanismo.de(c);
		double a = x - u.mundoX(0), b = z - u.mundoZ(0);
		int i = (int) Math.round(a / Urbanismo.QUADRA), j = (int) Math.round(b / Urbanismo.QUADRA);
		return Math.max(Math.abs(a - i * Urbanismo.QUADRA), Math.abs(b - j * Urbanismo.QUADRA)) <= raio && tem(u, i, j) ? new Esquina(u, i, j) : null;
	}

	// ================================================================ Pedidos

	/** O pedestre apertou o botão: a rua {@code ruaX} fecha mais cedo. false = já vai fechar ou já está fechada. */
	public static boolean pedirTravessia(ServerLevel l, Esquina e, boolean ruaX) {
		int k = Math.floorMod(momento(l, e) - (ruaX ? 0 : MEIO), CICLO), falta = VERDE - k;
		if (falta <= 40)
			return false;
		adiantar(l, e, falta - 40);
		return true;
	}

	/** Uma ambulância vem pela rua {@code ruaX}: abre para ela e segura aberto. */
	public static void abrirPara(ServerLevel l, Esquina e, boolean ruaX) {
		int k = Math.floorMod(momento(l, e) - (ruaX ? 0 : MEIO), CICLO);
		if (k >= 80 && k < VERDE)
			adiantar(l, e, 60 - k);
		else if (k >= MEIO && k < MEIO + VERDE)
			adiantar(l, e, MEIO + VERDE - k);
	}

	private static void adiantar(ServerLevel l, Esquina e, int ticks) {
		ADIANTO.merge(e.chave(), ticks, (a, b) -> (a + b) % CICLO);
		Integer y = Metropoles.pisoOuPedir(l, e.u.cidade);
		if (y != null)
			atualizar(l, e, y);
	}

	/** Acerta já as luzes do cruzamento, sem esperar a próxima mudança. */
	public static void atualizar(ServerLevel l, Esquina e, int y) {
		for (Direction d : Direction.Plane.HORIZONTAL)
			for (BlockPos p : luzes(e, d, y))
				if (l.isLoaded(p) && l.getBlockState(p).getBlock() instanceof Aceso b)
					b.acertar(l, p, l.getBlockState(p));
	}

	/** Bloco que mostra uma luz e sabe se atualizar. */
	public interface Aceso {
		void acertar(ServerLevel l, BlockPos p, BlockState s);
	}

	// ================================================================ Postes

	/** Bloco a {@code antes} do centro do cruzamento, para quem chega na direção {@code d}, e {@code lado} blocos à direita. */
	private static BlockPos ponto(Esquina e, Direction d, double antes, double lado, int y) {
		double x = -d.getStepX() * antes - d.getStepZ() * lado, z = -d.getStepZ() * antes + d.getStepX() * lado;
		return BlockPos.containing(e.u.mundoX(0) + e.i * Urbanismo.QUADRA + x, y, e.u.mundoZ(0) + e.j * Urbanismo.QUADRA + z);
	}

	private static BlockPos[] luzes(Esquina e, Direction d, int y) {
		return new BlockPos[]{ponto(e, d, 8.5, 2.5, y + 5), ponto(e, d, 8.5, 5.5, y + 2), ponto(e, d, 8.5, -5.5, y + 2)};
	}

	/** Coloca os postes das ruas que chegam aqui; onde já houver algo no lugar, não mexe. */
	public static int montar(ServerLevel l, Esquina e, int y) {
		int feitos = 0, m = momento(l, e);
		BlockState poste = RegistroCidade.POSTE.get().defaultBlockState();
		for (Direction d : Direction.Plane.HORIZONTAL) {
			if (!Trafego.rua(e.u, e.i, e.j, d.getOpposite()))
				continue;
			Direction direita = d.getClockWise();
			boolean ruaX = d.getAxis() == Direction.Axis.X;
			Map<BlockPos, BlockState> b = new java.util.LinkedHashMap<>();
			BlockState ped = RegistroCidade.PEDESTRE.get().defaultBlockState().setValue(SinalPedestreBlock.SINAL, pedestre(m, ruaX));
			for (int k : new int[]{1, 3, 4, 5})
				b.put(ponto(e, d, 8.5, 5.5, y + k), poste);
			// Cada bonequinho olha para quem vem da outra calçada.
			b.put(ponto(e, d, 8.5, 5.5, y + 2), ped.setValue(HorizontalDirectionalBlock.FACING, direita.getOpposite()));
			for (double k : new double[]{4.5, 3.5})
				b.put(ponto(e, d, 8.5, k, y + 5), poste.setValue(RotatedPillarBlock.AXIS, direita.getAxis()));
			b.put(ponto(e, d, 8.5, 2.5, y + 5), RegistroCidade.SEMAFORO.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d.getOpposite()).setValue(SemaforoBlock.LUZ, luz(m, ruaX)));
			b.put(ponto(e, d, 8.5, -5.5, y + 1), poste);
			b.put(ponto(e, d, 8.5, -5.5, y + 2), ped.setValue(HorizontalDirectionalBlock.FACING, direita));
			boolean livre = l.getBlockState(ponto(e, d, 8.5, 5.5, y)).isSolid() && l.getBlockState(ponto(e, d, 8.5, -5.5, y)).isSolid();
			for (BlockPos p : b.keySet())
				livre &= l.getBlockState(p).isAir() || l.getBlockState(p).is(BlockTags.LEAVES);
			if (!livre)
				continue;
			b.forEach((p, s) -> l.setBlock(p, s, Block.UPDATE_ALL));
			feitos++;
		}
		return feitos;
	}

	@SubscribeEvent
	public static void aoPassarTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel l) || l.getGameTime() % 10 != 0 || l.players().isEmpty() || !ConfigTransito.semaforos())
			return;
		Malha m = Metropoles.malha(l);
		if (m == null)
			return;
		for (ServerPlayer p : l.players()) {
			Malha.Cidade c = m.em(p.getX(), p.getZ(), PERTO);
			Integer y = c == null ? null : Metropoles.pisoOuPedir(l, c);
			if (y == null || Math.abs(p.getY() - y) > 80)
				continue;
			Urbanismo u = Urbanismo.de(c);
			int i0 = Math.round((float) (p.getX() - u.mundoX(0)) / Urbanismo.QUADRA), j0 = Math.round((float) (p.getZ() - u.mundoZ(0)) / Urbanismo.QUADRA);
			for (int i = i0 - 1; i <= i0 + 1; i++)
				for (int j = j0 - 1; j <= j0 + 1; j++)
					if (i >= 0 && j >= 0 && i <= u.n && j <= u.n && tem(u, i, j) && colocar(l, new Esquina(u, i, j), y))
						return; // um por vez
		}
	}

	private static boolean colocar(ServerLevel l, Esquina e, int y) {
		List<Long> prontos = l.getData(RegistroCidade.ESQUINAS);
		if (prontos.contains(e.chave()))
			return false;
		for (int a = -12; a <= 12; a += 12)
			for (int b = -12; b <= 12; b += 12)
				if (!l.isLoaded(ponto(e, Direction.SOUTH, a, b, y)))
					return false;
		montar(l, e, y);
		List<Long> n = new ArrayList<>(prontos);
		n.add(e.chave());
		l.setData(RegistroCidade.ESQUINAS, n);
		return true;
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		ADIANTO.clear();
	}
}
