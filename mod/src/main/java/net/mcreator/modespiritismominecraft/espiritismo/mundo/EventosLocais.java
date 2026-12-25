package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.npc.Prece;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;

/**
 * O que o jogador faz nos locais de {@link PlantasLocais}, guardado como marcas em {@link DadosNarrativa} e lido pelas
 * missões da Central: {@code leu:<livro>}, {@link #PLANTOU} e {@link #OROU}. Só no servidor.
 */
@EventBusSubscriber
public final class EventosLocais {
	public static final String LEU = "leu:", PLANTOU = "horta:plantou", OROU = "gruta:orou";

	private EventosLocais() {
	}

	/** Chamado no registro do mod: liga a prece feita na gruta à missão. */
	static void registrar() {
		Prece.AO_ORAR.add(p -> {
			if (em(p, p.blockPosition(), Modelo.GRUTA_DA_PRECE))
				orou(p);
		});
	}

	/** A posição está dentro da construção {@code modelo}? */
	public static boolean em(Player p, BlockPos pos, Modelo modelo) {
		return p.level() instanceof ServerLevel sl
				&& sl.structureManager().getStructureWithPieceAt(pos, h -> h.value() instanceof EstruturaEspirita ee && ee.modelo() == modelo).isValid();
	}

	@SubscribeEvent
	public static void aoLerAtril(PlayerInteractEvent.RightClickBlock event) {
		if (event.getLevel().getBlockEntity(event.getPos()) instanceof LecternBlockEntity atril && atril.hasBook())
			leu(event.getEntity(), LivrosLocais.id(atril.getBook()));
	}

	/** Se alguém tirou o livro do atril, ler o livro na mão também vale. */
	@SubscribeEvent
	public static void aoLerNaMao(PlayerInteractEvent.RightClickItem event) {
		leu(event.getEntity(), LivrosLocais.id(event.getItemStack()));
	}

	@SubscribeEvent
	public static void aoPlantar(BlockEvent.EntityPlaceEvent event) {
		if (event.getPlacedBlock().getBlock() instanceof CropBlock && event.getEntity() instanceof Player p && em(p, event.getPos(), Modelo.HORTA_COMUNITARIA))
			plantou(p);
	}

	public static void leu(Player p, String livro) {
		if (livro != null)
			marcar(p, LEU + livro, "Leitura guardada. Veja o próximo passo na Central de Jornadas (tecla K).");
	}

	public static void plantou(Player p) {
		marcar(p, PLANTOU, "Você plantou na horta da comunidade. Quando crescer, colha, replante e doe: a caixa de doações fica no galpão.");
	}

	public static void orou(Player p) {
		marcar(p, OROU, "Um momento de silêncio e prece, guardado na sua jornada.");
	}

	private static void marcar(Player p, String marca, String aviso) {
		if (!p.level().isClientSide() && !p.isSpectator() && DadosNarrativa.marcar(p, marca))
			p.sendSystemMessage(Component.literal(aviso).withStyle(ChatFormatting.AQUA));
	}
}
