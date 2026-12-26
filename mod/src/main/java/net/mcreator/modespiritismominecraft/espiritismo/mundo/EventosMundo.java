package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;

import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.Jornada;

import javax.annotation.Nullable;

import java.util.UUID;
import java.util.Map;
import java.util.List;
import java.util.HashMap;

/**
 * Vida no mundo normal: conversa com aldeões que têm papel (cidades e Mansão), boas-vindas e provas de caridade ao
 * entrar numa cidade, e o retorno dos voluntários da Mansão aos seus setores. Tudo no servidor; verificação a cada 2 s
 * por jogador (barata: só lê as referências de estrutura do chunk).
 */
@EventBusSubscriber
public final class EventosMundo {
	/** Último lugar (cidade/Mansão) em que cada jogador estava; transitório. */
	private static final Map<UUID, String> LUGAR = new HashMap<>();

	private static final Map<String, String[]> FALAS = Map.ofEntries( //
			Map.entry("cidade:morador", new String[]{"Bom dia! Aqui todo mundo se conhece.", "A praça é onde a gente se encontra no fim da tarde.",
					"Cada um tem sua crença, e a gente se respeita. Assim é bom de viver.", "Se precisar de alguma coisa, é só bater na porta."}),
			Map.entry("cidade:agricultor", new String[]{"A terra devolve com fartura o cuidado que recebe.", "Sobrou colheita? Tem sempre quem precise."}),
			Map.entry("cidade:comerciante", new String[]{"Preço justo e peso certo: é assim que se ganha freguês.", "A feira é o coração da cidade."}),
			Map.entry("cidade:professora", new String[]{"Ensinar é a minha forma de ajudar.", "Toda criança aprende quando alguém acredita nela.",
					"Hoje a aula é sobre respeito às diferenças."}),
			Map.entry("cidade:agente_saude", new String[]{"Água limpa, boa comida e descanso: metade da saúde está aí.", "Visito as casas para saber quem precisa de cuidado."}),
			Map.entry("cidade:bibliotecaria", new String[]{"Pode ler à vontade. O livro do atril é um guia para quem chega.", "A biblioteca é de todos."}),
			Map.entry("cidade:hospedeiro", new String[]{"Viajante é sempre bem recebido por aqui.", "Descanse. A estrada continua amanhã."}),
			Map.entry("cidade:artesao", new String[]{"Trabalho bem feito é uma forma de oração sem palavras.", "Quer aprender o ofício? Paciência é a primeira ferramenta."}),
			Map.entry("cidade:voluntaria", new String[]{"Aqui a comunidade se organiza: mutirões, sopa, reforço escolar.", "Ninguém é tão pobre que não possa ajudar."}),
			Map.entry("cidade:visitante", new String[]{"Vim procurar uma palavra de consolo. Aqui ninguém me cobrou nada.", "Ainda tenho muitas dúvidas, mas me sinto acolhido."}));

	private EventosMundo() {
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void aoInteragir(PlayerInteractEvent.EntityInteract event) {
		if (!(event.getTarget() instanceof Villager v) || event.getLevel().isClientSide())
			return;
		String papel = v.getData(RegistroMundo.PAPEL);
		if (papel.isEmpty() || Jornada.faminto(v))
			return; // aldeão comum, ou faminto (a caridade do núcleo trata)
		Player player = event.getEntity();
		ItemStack mao = event.getItemStack();
		Mansao.Setor setor = Mansao.setorDe(v);
		if (setor != null) {
			// Voluntário da Mansão: não é loja; conversa e recebe ajuda.
			event.setCanceled(true);
			event.setCancellationResult(InteractionResult.SUCCESS);
			if (event.getHand() == InteractionHand.MAIN_HAND && Moralidade.pronto(player, "mansao_clique", 10))
				Mansao.interagir(player, v, setor, mao);
			return;
		}
		if (event.getHand() != InteractionHand.MAIN_HAND || (mao.has(DataComponents.FOOD) && player.isShiftKeyDown()))
			return;
		if (mao.isEmpty() && player.isShiftKeyDown())
			return; // agachado e de mãos vazias: conversa com escolhas (CidadaoEntity)
		String fala = falaCidade(papel, player.level().getGameTime());
		if (fala != null && Moralidade.pronto(player, "fala_cidade", 100)) {
			String nome = v.hasCustomName() ? v.getCustomName().getString() : "Morador";
			player.sendSystemMessage(Component.literal("[" + nome + "] ").withStyle(ChatFormatting.GOLD).append(Component.literal(fala).withStyle(ChatFormatting.WHITE)));
			if (Moralidade.pronto(player, "dica_conversa", 48000))
				player.sendSystemMessage(Component.literal("Para conversar de verdade, agache e clique de mãos vazias.").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		}
	}

	@Nullable
	public static String falaCidade(String papel, long tempo) {
		String[] f = FALAS.get(papel);
		return f == null ? null : f[(int) ((tempo / 200) % f.length)];
	}

	@SubscribeEvent
	public static void aoTick(PlayerTickEvent.Post event) {
		if (!(event.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 40 != 0 || !(sp.level() instanceof ServerLevel sl) || sl.dimension() != Level.OVERWORLD)
			return;
		verificar(sp, sl);
	}

	/** O que há no lugar do jogador (público para os testes). */
	public static void verificar(Player player, ServerLevel sl) {
		BlockPos pos = player.blockPosition();
		StructureStart cidade = sl.structureManager().getStructureWithPieceAt(pos, RegistroMundo.CIDADES);
		StructureStart mansao = cidade.isValid() ? StructureStart.INVALID_START
				: sl.structureManager().getStructureWithPieceAt(pos, h -> h.value() instanceof EstruturaEspirita ee && ee.modelo() == Modelo.MANSAO_DO_CAMINHO);
		String lugar = cidade.isValid() ? "cidade:" + cidade.getChunkPos() : mansao.isValid() ? "mansao:" + mansao.getChunkPos() : "";
		String antes = LUGAR.put(player.getUUID(), lugar);
		if (!lugar.isEmpty() && !lugar.equals(antes)) {
			if (cidade.isValid())
				entrouNaCidade(player, nomeDaCidade(cidade));
			else if (ConfigMundo.boasVindas() && Moralidade.pronto(player, "boasvindas_" + lugar, 24000))
				player.sendSystemMessage(Component.literal("Mansão do Caminho: obra social de educação, saúde e assistência. Converse com os voluntários de cada setor para saber como ajudar.")
						.withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
		}
		if (mansao.isValid())
			chamarVoluntarios(sl, player);
	}

	/** Boas-vindas e, de vez em quando, uma prova de caridade com um aldeão faminto. */
	public static void entrouNaCidade(Player player, String nome) {
		if (ConfigMundo.boasVindas() && Moralidade.pronto(player, "boasvindas_" + nome, 24000))
			player.sendOverlayMessage(Component.literal("Você chegou a " + nome).withStyle(ChatFormatting.GOLD));
		if (ConfigMundo.caridadeNasCidades() && Moralidade.pronto(player, "caridade_cidade", 24000))
			Jornada.garantirAldeaoFaminto(player, false);
	}

	public static String nomeDaCidade(StructureStart start) {
		for (StructurePiece p : start.getPieces()) {
			if (p instanceof PecaEspirita pe && !pe.rotulo().isEmpty())
				return pe.rotulo();
			if (p instanceof PecaEstrada pe && !pe.nome().isEmpty())
				return pe.nome();
		}
		return "uma cidade";
	}

	/** Voluntários da Mansão que se afastaram do seu setor voltam andando (sem teleporte). */
	private static void chamarVoluntarios(ServerLevel sl, Player player) {
		List<Villager> lista = sl.getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(64), v -> v.getData(RegistroMundo.POSTO) != 0L);
		for (Villager v : lista) {
			BlockPos posto = BlockPos.of(v.getData(RegistroMundo.POSTO));
			if (v.blockPosition().distSqr(posto) > 10 * 10 && v.getNavigation().isDone())
				v.getNavigation().moveTo(posto.getX() + 0.5, posto.getY(), posto.getZ() + 0.5, 0.6);
		}
	}
}
