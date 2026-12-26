package net.mcreator.modespiritismominecraft.espiritismo.convivio.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.LecternBlock;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.PacotesConvivio;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Tira do chat o que tem lugar melhor. Quem foi clicado responde numa tela ({@link TelaFala}); quem fala sozinho por perto ganha
 * balão; aviso curto vira cartão no canto. O resto segue para o chat. É tudo no cliente: o servidor manda as mesmas mensagens.
 */
@EventBusSubscriber(Dist.CLIENT)
public final class FalasNaTela {
	/** Depois do clique, tudo o que chegar neste tempo é resposta da pessoa. */
	private static final long JANELA = 1500, CARTAO = 6500;
	private static final int BALAO_PERTO = 24, MAX_CARTOES = 4;
	/** "&lt;Nome&gt; fala" ou "[Nome] fala". */
	static final Pattern FALA = Pattern.compile("^(?:<([^>]{1,60})>|\\[([^\\]]{1,60})\\]) (.+)$", Pattern.DOTALL);
	private static final String[] AVISOS = {"✦ ", "⚙ ", "Novo lugar anotado", "Objetivo marcado", "Levado a ", "Ponto de renascimento"};

	private record Cartao(String texto, List<FormattedCharSequence> linhas, int cor, long desde) {
	}

	private static final List<Cartao> CARTOES = new ArrayList<>();
	private static int alvo = -1;
	private static long ate;

	private FalasNaTela() {
	}

	/** Começa a ouvir a resposta de {@code entidade} (-1 = um quadro, sem rosto). */
	static void ouvir(int entidade) {
		alvo = entidade;
		ate = Util.getMillis() + JANELA;
	}

	private static boolean doMod(Entity e) {
		return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals(ModEspiritismoMinecraftMod.MODID);
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void aoClicarEmAlguem(PlayerInteractEvent.EntityInteract event) {
		if (event.getLevel().isClientSide() && event.getEntity() == Minecraft.getInstance().player && doMod(event.getTarget()))
			ouvir(event.getTarget().getId());
	}

	/** Os atris das estações e dos ministérios também respondem com opções. */
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void aoClicarNoAtril(PlayerInteractEvent.RightClickBlock event) {
		if (event.getLevel().isClientSide() && event.getEntity() == Minecraft.getInstance().player && event.getLevel().getBlockState(event.getPos()).getBlock() instanceof LecternBlock)
			ouvir(-1);
	}

	@SubscribeEvent
	public static void aoReceber(ClientChatReceivedEvent.System event) {
		Minecraft mc = Minecraft.getInstance();
		if (event.isOverlay() || event.isCanceled() || mc.level == null || mc.player == null)
			return;
		String s = event.getMessage().getString();
		if (Util.getMillis() < ate && (mc.screen == null || mc.screen instanceof TelaFala)) {
			TelaFala.receber(alvo, event.getMessage());
			event.setCanceled(true);
			return;
		}
		Matcher m = FALA.matcher(s);
		if (m.matches()) {
			String nome = m.group(1) != null ? m.group(1) : m.group(2);
			for (Entity e : mc.level.getEntities(mc.player, mc.player.getBoundingBox().inflate(BALAO_PERTO), FalasNaTela::doMod))
				if (e.getName().getString().equals(nome) || e.getDisplayName().getString().equals(nome)) {
					Baloes.receber(new PacotesConvivio.Balao(e.getId(), m.group(3), 60 + m.group(3).length() * 2, 0));
					event.setCanceled(true);
					return;
				}
			if (event.getMessage().getStyle().getClickEvent() == null && s.length() < 260 && ehDoMod(m)) {
				cartao(event.getMessage());
				event.setCanceled(true);
			}
			return;
		}
		for (String a : AVISOS)
			if (s.startsWith(a) && s.length() < 180) {
				cartao(event.getMessage());
				event.setCanceled(true);
				return;
			}
	}

	/** "&lt;Nome&gt;" de um jogador continua no chat. */
	private static boolean ehDoMod(Matcher m) {
		String nome = m.group(1);
		return nome != null && Minecraft.getInstance().getConnection() != null
				&& Minecraft.getInstance().getConnection().getOnlinePlayers().stream().noneMatch(j -> j.getProfile().name().equals(nome));
	}

	private static void cartao(Component c) {
		String s = c.getString();
		CARTOES.removeIf(x -> x.texto.equals(s)); // repetido: só renova
		var cor = c.getStyle().getColor();
		CARTOES.add(new Cartao(s, Minecraft.getInstance().font.split(Component.literal(s), 170), cor == null ? 0xFFF6F1E4 : 0xFF000000 | cor.getValue(), Util.getMillis()));
		while (CARTOES.size() > MAX_CARTOES)
			CARTOES.removeFirst();
	}

	@SubscribeEvent
	public static void camada(RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.EFFECTS, Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "avisos"), FalasNaTela::desenhar);
	}

	private static void desenhar(GuiGraphicsExtractor g, DeltaTracker delta) {
		Minecraft mc = Minecraft.getInstance();
		if (CARTOES.isEmpty() || mc.options.hideGui)
			return;
		long agora = Util.getMillis();
		CARTOES.removeIf(c -> agora - c.desde > CARTAO);
		int y = 34;
		for (Cartao c : CARTOES) {
			long t = agora - c.desde;
			float k = Mth.clamp(Math.min(t / 220F, (CARTAO - t) / 400F), 0F, 1F);
			int w = 184, h = c.linhas.size() * 10 + 9, x = g.guiWidth() - Math.round((w + 6) * (1 - (1 - k) * (1 - k)));
			g.fillGradient(x, y, x + w, y + h, 0xD8182542, 0xE00C1428);
			g.fill(x, y, x + 2, y + h, 0xFFF0D48A);
			for (int i = 0; i < c.linhas.size(); i++)
				g.text(mc.font, c.linhas.get(i), x + 8, y + 5 + i * 10, c.cor);
			y += Math.round((h + 4) * k);
		}
	}

	@SubscribeEvent
	public static void aoSair(ClientPlayerNetworkEvent.LoggingOut event) {
		CARTOES.clear();
		ate = 0;
	}
}
