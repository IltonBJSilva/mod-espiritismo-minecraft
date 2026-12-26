package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Comercio;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Loja;

import org.jspecify.annotations.Nullable;

/** Serviços da Oficina: lavar, pintar, consertar, abastecer e a volta de teste. */
public final class Oficina {
	public static final int LAVAGEM = 8, PINTURA = 60, SEGUNDOS_DE_TESTE = 60;
	/** Distância a que a Oficina enxerga o veículo de quem é atendido. */
	public static final double ALCANCE = 28;
	/** Quem está sem dinheiro sai com isto no tanque, de cortesia. */
	public static final int CORTESIA = 30;
	/** Cores da cabine de pintura; a primeira é a de fábrica. */
	public static final int[] CORES = {-1, 0xF2F2EE, 0xB9BEC4, 0x2A2C31, 0xC2342C, 0x8E2F45, 0xE07A2C, 0xF2C330, 0x7FB04E, 0x2F6B4A, 0x35A7A0, 0x7CC4E0, 0x2F62A8, 0x3A3F8C, 0x7A4FA3, 0xD98CB0, 0x8A5A3B, 0xE4D6B4};

	private Oficina() {
	}

	/** Quanto custa {@code op} para o carro neste estado; 0 = não precisa. */
	public static int preco(CarroEntity c, int op) {
		return switch (op) {
			case PacotesCarro.LAVAR -> c.sujeira() > 0 ? LAVAGEM : 0;
			case PacotesCarro.CONSERTAR -> c.amassado() > 0 ? 6 + c.amassado() / 2 : 0;
			case PacotesCarro.ABASTECER -> c.tanque() < 100 ? Math.max(1, (100 - c.tanque()) / (c.modelo().estreito() ? 10 : 4)) : 0;
			case PacotesCarro.PINTAR -> PINTURA;
			default -> 0;
		};
	}

	static void servico(ServerPlayer p, CarroEntity c, int op, int valor) {
		if (!Comercio.naLoja(p, Loja.AUTOMOVEIS) || p.distanceTo(c) > ALCANCE)
			return;
		if (!c.podeMexer(p) || c.luz(CarroEntity.TESTE)) {
			aviso(p, "Este veículo não é seu.", ChatFormatting.GRAY);
			return;
		}
		fazer(p, c, op, valor);
	}

	/** false se não era preciso ou se faltou dinheiro. */
	static boolean fazer(ServerPlayer p, CarroEntity c, int op, int valor) {
		ServerLevel l = p.level();
		int preco = preco(c, op);
		if (preco == 0 || op == PacotesCarro.PINTAR && (valor < 0 || valor >= CORES.length || CORES[valor] == c.cor()))
			return false;
		if (!Carteira.pagar(p, preco)) {
			if (op != PacotesCarro.ABASTECER || c.tanque() >= CORTESIA)
				return false;
			c.abastecer(CORTESIA);
			aviso(p, "Por conta da casa: dá para rodar um bom pedaço.", ChatFormatting.AQUA);
			l.playSound(null, c.blockPosition(), SoundEvents.BREWING_STAND_BREW, SoundSource.NEUTRAL, 0.8F, 0.8F);
			return true;
		}
		switch (op) {
			case PacotesCarro.LAVAR -> c.lavar(l);
			case PacotesCarro.CONSERTAR -> {
				c.amassar(0);
				l.playSound(null, c.blockPosition(), SoundEvents.SMITHING_TABLE_USE, SoundSource.NEUTRAL, 0.8F, 1F);
			}
			case PacotesCarro.ABASTECER -> {
				c.abastecer(100);
				l.playSound(null, c.blockPosition(), SoundEvents.BREWING_STAND_BREW, SoundSource.NEUTRAL, 0.8F, 0.8F);
			}
			default -> {
				c.pintar(CORES[valor]);
				l.playSound(null, c.blockPosition(), SoundEvents.DYE_USE, SoundSource.NEUTRAL, 1F, 0.8F);
			}
		}
		return true;
	}

	private static void aviso(ServerPlayer p, String t, ChatFormatting cor) {
		p.sendOverlayMessage(Component.literal(t).withStyle(cor));
	}

	/** O veículo mais perto que {@code p} pode usar, ou null. */
	@Nullable
	public static CarroEntity perto(ServerPlayer p, Vec3 de, double raio) {
		CarroEntity melhor = null;
		for (CarroEntity c : p.level().getEntitiesOfClass(CarroEntity.class, new net.minecraft.world.phys.AABB(de, de).inflate(raio, 6, raio)))
			if (c.podeMexer(p) && !c.luz(CarroEntity.TESTE) && (melhor == null || c.distanceToSqr(de) < melhor.distanceToSqr(de)))
				melhor = c;
		return melhor;
	}

	/** Um minuto ao volante de qualquer veículo da vitrine, de graça; depois tudo volta para a loja. */
	@Nullable
	static CarroEntity testar(ServerPlayer p, int variante) {
		if (!Comercio.naLoja(p, Loja.AUTOMOVEIS) || p.isPassenger() || variante < 0 || variante >= VarianteCarro.values().length)
			return null;
		ServerLevel l = p.level();
		CarroItem item = RegistroTransito.CARROS.get(VarianteCarro.values()[variante]).get();
		Vec3 volta = p.position();
		CarroEntity c = null;
		// Na rua mais próxima, já na faixa certa; sem rua, no primeiro espaço aberto em volta.
		for (int k = 0; k < 24 && c == null && Transito.gerente != null; k++) {
			Trecho t = Transito.gerente.vias.sortear(l, volta, 6, 44, l.getRandom(), false);
			if (t == null)
				break;
			Vec3 a = t.pontos()[0], b = t.pontos()[1];
			if (l.isPositionEntityTicking(BlockPos.containing(a)) && l.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(a, a).inflate(5, 3, 5), e -> e instanceof Veiculo).isEmpty())
				c = item.colocar(l, a, (float) (Mth.atan2(-(b.x - a.x), b.z - a.z) * Mth.RAD_TO_DEG), p, ItemStack.EMPTY);
		}
		for (int k = 0; k < 48 && c == null; k++) {
			double g = k * 2.4, d = 4 + k * 0.35;
			BlockPos b = BlockPos.containing(volta.x + Math.cos(g) * d, volta.y + 0.2, volta.z + Math.sin(g) * d);
			if (l.isLoaded(b) && l.canSeeSky(b) && l.getBlockState(b.below()).isSolid())
				c = item.colocar(l, b.getBottomCenter(), p.getYRot(), p, ItemStack.EMPTY);
		}
		if (c == null) {
			aviso(p, "Agora não há espaço livre na rua para a volta de teste.", ChatFormatting.GRAY);
			return null;
		}
		p.closeContainer();
		c.testar(SEGUNDOS_DE_TESTE * 20, volta);
		if (!p.startRiding(c, true, true)) {
			c.discard();
			return null;
		}
		return c;
	}
}
