package net.mcreator.modespiritismominecraft.espiritismo.dimensao;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.umbral2.RegistroUmbral2;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Necessidades;
import net.mcreator.modespiritismominecraft.espiritismo.npc.EspiritoEntity;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;

import java.util.List;

/**
 * O que se faz nos postos além de repousar e conversar: servir-se de caldo e água, levar caldo a quem está no leito,
 * conhecer as defesas (agulha de aviso e geradores) e ver o quadro de rotas.
 */
public final class AcoesPostos {
	/** Marcas em {@link DadosNarrativa} usadas pelas missões. */
	public static final String CALDOS = "posto_caldos", AGULHA = "posto_agulha", GERADOR = "posto_gerador";
	public static final int CALDOS_MISSAO = 3;
	private static final String K_CALDO = "posto_caldo_ate";
	private static final int VALIDADE = 5 * 60 * 20;

	private AcoesPostos() {
	}

	public static boolean conheceDefesas(Player p) {
		return DadosNarrativa.tem(p, AGULHA) && DadosNarrativa.tem(p, GERADOR);
	}

	/** Clique num bloco de um posto. Devolve true se o clique foi tratado. */
	static boolean cliqueBloco(ServerPlayer p, BlockPos pos, BlockState s) {
		ServerLevel level = (ServerLevel) p.level();
		int i = ConstrucoesUmbral.indiceEm(level, pos);
		if (i < 0 || ConstrucoesUmbral.versaoDoTracado(level, i) < ConstrucoesUmbral.VERSAO)
			return false;
		if (s.getBlock() instanceof BedBlock)
			return comCaldo(p) && levarAoLeito(p, level, pos);
		if (s.is(Blocks.WATER_CAULDRON)) {
			if (pos.equals(ConstrucoesUmbral.ponto(level, i, "_caldo")))
				caldo(p);
			else
				agua(p);
			return true;
		}
		if (s.is(Blocks.CARTOGRAPHY_TABLE)) {
			rotas(p);
			return true;
		}
		BlockPos agulha = ConstrucoesUmbral.ponto(level, i, "_agulha");
		if (agulha != null && agulha.getX() == pos.getX() && agulha.getZ() == pos.getZ() && Math.abs(pos.getY() - agulha.getY()) <= 1) {
			agulha(p, level, agulha);
			return true;
		}
		for (int k = 0; k < 8; k++) {
			BlockPos g = ConstrucoesUmbral.ponto(level, i, "_gerador_" + k);
			if (g != null && g.getX() == pos.getX() && g.getZ() == pos.getZ() && pos.getY() >= g.getY() && pos.getY() <= g.getY() + 2) {
				gerador(p);
				return true;
			}
		}
		return false;
	}

	/** Clique num assistido em repouso. Devolve true se o clique foi tratado. */
	static boolean cliqueEntidade(ServerPlayer p, Entity e) {
		if (!e.entityTags().contains(EquipePostos.TAG_PACIENTE))
			return false;
		if (comCaldo(p))
			entregar(p, e);
		else
			msg(p, ChatFormatting.GRAY, "Alguém repousa aqui. Um caldo morno faria bem: sirva-se no caldeirão do refeitório e volte. Ou ore em silêncio (tecla B).");
		return true;
	}

	// ---------------------------------------------------------------- Caldo e água

	static boolean comCaldo(Player p) {
		return RegistroUmbral2.dado(p, K_CALDO) > p.level().getGameTime();
	}

	static void caldo(ServerPlayer p) {
		p.level().playSound(null, p.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.6F, 0.9F);
		if (Moralidade.pronto(p, "posto_caldo", 2 * 60 * 20)) {
			Necessidades.recuperarAosPoucos(p, Necessidades.Tipo.FOME, 40, 30);
			Necessidades.recuperarAosPoucos(p, Necessidades.Tipo.FRIO, 30, 30);
			msg(p, ChatFormatting.GREEN, "Você toma o caldo devagar. O corpo espiritual se refaz aos poucos.");
		}
		if (!Estados.podeSocorrer(p)) {
			msg(p, ChatFormatting.GRAY, "Por enquanto, cuide de si. Quando estiver sereno, poderá levar caldo a quem está nos leitos.");
			return;
		}
		RegistroUmbral2.dado(p, K_CALDO, p.level().getGameTime() + VALIDADE);
		msg(p, ChatFormatting.AQUA, "Você separa mais uma tigela. Leve-a a alguém deitado num leito e clique na pessoa.");
	}

	static void agua(ServerPlayer p) {
		p.level().playSound(null, p.blockPosition(), SoundEvents.GENERIC_DRINK.value(), SoundSource.PLAYERS, 0.5F, 1F);
		if (Moralidade.pronto(p, "posto_agua", 60 * 20)) {
			Necessidades.recuperarAosPoucos(p, Necessidades.Tipo.SEDE, 50, 20);
			msg(p, ChatFormatting.GREEN, "Água fresca. A sede vai passando.");
		} else
			p.sendOverlayMessage(Component.literal("Você já bebeu. Fique à vontade, sem pressa.").withStyle(ChatFormatting.GRAY));
	}

	private static boolean levarAoLeito(ServerPlayer p, ServerLevel level, BlockPos cama) {
		List<Entity> l = level.getEntitiesOfClass(Entity.class, new AABB(cama).inflate(1.2), e -> e.entityTags().contains(EquipePostos.TAG_PACIENTE));
		if (l.isEmpty())
			return false;
		entregar(p, l.getFirst());
		return true;
	}

	static void entregar(ServerPlayer p, Entity e) {
		RegistroUmbral2.dado(p, K_CALDO, 0);
		((ServerLevel) p.level()).sendParticles(ParticleTypes.HEART, e.getX(), e.getY() + 0.8, e.getZ(), 3, 0.3, 0.2, 0.3, 0);
		long n = DadosNarrativa.somar(p, CALDOS, 1);
		msg(p, ChatFormatting.GREEN, "Você ampara a cabeça de quem repousa e oferece o caldo, sem pressa e sem perguntas." + (n < CALDOS_MISSAO ? " (" + n + " de " + CALDOS_MISSAO + ")" : ""));
		if (Moralidade.pronto(p, "posto_caldo_entregue", 10 * 60 * 20))
			Moralidade.alterar(p, 1, "levou caldo a quem repousa");
	}

	// ---------------------------------------------------------------- Defesas

	private static void agulha(ServerPlayer p, ServerLevel level, BlockPos pos) {
		DadosNarrativa.marcar(p, AGULHA);
		level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.7F, 1.2F);
		List<Entity> l = level.getEntitiesOfClass(Entity.class, new AABB(pos).inflate(80), e -> Escudos.barrado(e) || e instanceof EspiritoEntity s && s.tipo() == EspiritoEntity.Tipo.SOFREDOR && !e.entityTags().contains(EquipePostos.TAG_PACIENTE));
		if (l.isEmpty())
			msg(p, ChatFormatting.AQUA, "A agulha está quieta: ninguém se aproxima agora.");
		else {
			Entity e = l.stream().min(java.util.Comparator.comparingDouble(x -> x.distanceToSqr(pos.getCenter()))).get();
			msg(p, ChatFormatting.AQUA, "A agulha aponta para " + rumo(e.getX() - pos.getX(), e.getZ() - pos.getZ()) + ", a " + Math.round(Math.sqrt(e.distanceToSqr(pos.getCenter()))) + " blocos: "
					+ (Escudos.barrado(e) ? "alguém agitado. O escudo vai afastá-lo sem o ferir." : "alguém que sofre. Para ele, a entrada está livre."));
		}
		msg(p, ChatFormatting.GRAY, "A agulha de aviso é descrita em Obreiros da Vida Eterna, cap. 4: a equipe se prepara antes, para não precisar revidar.");
	}

	private static void gerador(ServerPlayer p) {
		DadosNarrativa.marcar(p, GERADOR);
		p.level().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.6F, 1F);
		msg(p, ChatFormatting.AQUA, "Este gerador alimenta as faixas de luz do chão. Quem vem agredir é empurrado de volta, sem se machucar.");
		msg(p, ChatFormatting.GRAY, "As faixas em volta da casa são de Obreiros da Vida Eterna, cap. 10. Proteger-se não exige ferir ninguém.");
	}

	static String rumo(double dx, double dz) {
		String[] r = {"leste", "sudeste", "sul", "sudoeste", "oeste", "noroeste", "norte", "nordeste"};
		return r[Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(dz, dx)) / 45), 8)];
	}

	private static void rotas(ServerPlayer p) {
		msg(p, ChatFormatting.AQUA, "Quadro de rotas. Escolha um caminho; a seta no canto da tela mostra a direção. Dentro dos escudos você está protegido; entre eles, siga as lanternas.");
		p.sendSystemMessage(rota("Casa Transitória", "umb_transitoria"));
		p.sendSystemMessage(rota("Posto avançado mais próximo", "umb_avancado"));
		msg(p, ChatFormatting.GRAY, "Para sair do Umbral, use o atril do arquivo. Ir mais longe é sempre opcional.");
	}

	private static Component rota(String nome, String missao) {
		return Component.literal("• " + nome + " ").withStyle(ChatFormatting.WHITE).append(Component.literal("[Seguir]").withStyle(Style.EMPTY.withColor(ChatFormatting.GREEN)
				.withClickEvent(new ClickEvent.RunCommand("/jornadas seguir " + missao)).withHoverEvent(new HoverEvent.ShowText(Component.literal("Mostrar o caminho até lá")))));
	}

	private static void msg(ServerPlayer p, ChatFormatting cor, String s) {
		p.sendSystemMessage(Component.literal(s).withStyle(cor));
	}
}
