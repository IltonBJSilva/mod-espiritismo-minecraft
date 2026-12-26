package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Postura;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia.Posto;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Aparelho;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.AparelhoBlock;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Musicas;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Tecnologia;

/** Os moradores usam os aparelhos da cidade à vista do jogador: só os que estão perto dele, um usuário por aparelho. */
public final class UsoAparelhos {
	/** Até onde se chama alguém para um aparelho, e a que distância do jogador os aparelhos têm vida. */
	private static final int CHAMA = 26, PERTO = 56;

	private UsoAparelhos() {
	}

	/** O morador que usa este aparelho ou vai até ele, ou null. */
	@org.jspecify.annotations.Nullable
	public static MoradorEntity usuario(BlockPos pos) {
		for (MoradorEntity m : Povoamento.corpos())
			if (m.rotina() != null && pos.equals(m.rotina().aparelho()))
				return m;
		return null;
	}

	static void tick(ServerLevel l, Player p) {
		for (Posto a : AparelhosColonia.postos(l)) {
			double d = a.pos().distToCenterSqr(p.position());
			if (d > PERTO * PERTO || a.tipo() == Aparelho.VOLITACAO || !l.isPositionEntityTicking(a.pos()) || AparelhoBlock.em(l, a.pos()) != a.tipo() || usuario(a.pos()) != null)
				continue;
			if (l.getRandom().nextInt(4) != 0 || ocupadoPorJogador(l, a))
				continue;
			chamar(l, a, d > 20 * 20 ? p : null);
			return; // um de cada vez
		}
	}

	private static boolean ocupadoPorJogador(ServerLevel l, Posto a) {
		return l.getNearestPlayer(a.diante().getX() + .5, a.pos().getY(), a.diante().getZ() + .5, 1.6, false) != null;
	}

	/** Chama o morador livre mais próximo; se não há nenhum e o jogador está longe da cena, alguém já está lá. */
	public static boolean chamar(ServerLevel l, Posto a, @org.jspecify.annotations.Nullable Player longe) {
		MoradorEntity melhor = null;
		double d = CHAMA * CHAMA;
		for (MoradorEntity m : Povoamento.corpos()) {
			double x = m.blockPosition().distSqr(a.pos());
			if (m.level() == l && m.temporario() && m.rotina() != null && m.rotina().disponivel() && x < d && Math.abs(m.getY() - a.pos().getY()) < 3) {
				d = x;
				melhor = m;
			}
		}
		if (melhor == null && longe != null)
			melhor = Povoamento.surgir(l, longe, a.diante(), Zonas.COTA.containsKey(a.edificio()) ? a.edificio() : "praca");
		if (melhor == null)
			return false;
		melhor.rotina().usar(a);
		return true;
	}

	/** Manda este morador usar o aparelho agora (testes e depuração). */
	public static void mandar(MoradorEntity m, Posto a) {
		m.rotina().usar(a);
	}

	/** Um passo de quem está diante do aparelho. Devolve false para desistir. */
	static boolean usar(ServerLevel l, MoradorEntity m, Posto a, int vez) {
		if (AparelhoBlock.em(l, a.pos()) != a.tipo())
			return false;
		Vec3 lugar = Vec3.atBottomCenterOf(a.diante());
		if (m.position().distanceToSqr(lugar) > .6) {
			if (ocupadoPorJogador(l, a))
				return false; // o jogador chegou primeiro
			if (m.getNavigation().isDone()) {
				if (vez > 24 && m.position().distanceToSqr(lugar) > 9)
					return false;
				m.getNavigation().moveTo(lugar.x, lugar.y, lugar.z, 0, .65);
			}
			return true;
		}
		m.getNavigation().stop();
		float giro = a.frente().getOpposite().toYRot();
		m.setYRot(giro);
		m.setYBodyRot(giro);
		m.setYHeadRot(giro);
		m.getLookControl().setLookAt(a.pos().getX() + .5, a.pos().getY() + 1.3, a.pos().getZ() + .5);
		m.definirPostura(switch (a.tipo()) {
			case LEITO, MUSICA -> Postura.CUIDANDO;
			case ARQUIVO -> Postura.LENDO;
			case MAGNETIZADOR -> vez % 16 < 10 ? Postura.PRECE : Postura.GESTO;
			case GLOBO -> vez % 12 < 8 ? Postura.GESTO : Postura.ACENO;
			default -> vez % 10 < 4 ? Postura.GESTO : Postura.NORMAL;
		});
		if (!m.getMainHandItem().isEmpty())
			m.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
		if (a.tipo() == Aparelho.ARQUIVO)
			m.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOOK));
		if (vez % 6 == 0) {
			AparelhoBlock.acender(l, a.pos(), 5);
			if (a.tipo() == Aparelho.LEITO && Tecnologia.paciente(l, a.pos()) != 0)
				l.sendParticles(ParticleTypes.END_ROD, a.pos().getX() + .5, a.pos().getY() + 1, a.pos().getZ() + .5, 2, .3, .2, .3, .01);
		}
		// Quem cuida da música escolhe uma, se o aparelho está quieto.
		if (a.tipo() == Aparelho.MUSICA && vez % 40 == 5 && l.getBlockEntity(a.pos()) instanceof net.mcreator.modespiritismominecraft.espiritismo.tecnologia.AparelhoEntity e && !e.tocando())
			Tecnologia.tocar(l, a.pos(), 1 + m.getRandom().nextInt(Musicas.TODAS.size()));
		return true;
	}
}
