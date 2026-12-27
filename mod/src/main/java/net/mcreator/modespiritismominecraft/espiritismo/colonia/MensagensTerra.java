package net.mcreator.modespiritismominecraft.espiritismo.colonia;

import com.mojang.brigadier.arguments.StringArgumentType;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;

import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * Mesas de comunicação do gabinete do Governador: um recado curto de Nosso Lar para quem ficou na Terra. Chega como sonho, não
 * como ordem nem previsão: o amigo comenta o sonho na próxima conversa; outro jogador, se encarnado, acorda com a frase na cabeça sem saber de quem veio. Um recado por dia.
 */
@EventBusSubscriber
public final class MensagensTerra {
	private static final String RECADO = "msgterra:", DIA = "msgterra_dia";
	public static final String[] FRASES = {"Estou bem. Não se preocupe comigo.", "Agradeço por tudo o que vivemos.", "Siga em paz e viva a sua vida, sem pressa.", "Perdoe o que deixei por dizer. Eu também perdoei."};
	private static final String[] SONHOS = {"Sonhei com alguém que me dizia: \"Estou bem\". Acordei com o peito leve, sem saber explicar.", "Sonhei que alguém me agradecia. Acordei com vontade de agradecer também.",
			"Tive um sonho calmo: uma voz conhecida me dizia para viver sem pressa. Abri a janela e fiz café.", "Sonhei com um pedido de perdão. Sabe aquela mágoa velha? Hoje cedo ela não estava mais lá."};

	private MensagensTerra() {
	}

	/** É uma das duas mesas do gabinete? */
	public static boolean mesa(ServerLevel l, BlockPos pos) {
		BlockPos g = l.dimension() == Planos.NOSSO_LAR ? ColoniaApi.local(l, "governadoria_gabinete") : null;
		return g != null && pos.getY() == g.getY() - 1 && pos.getZ() == g.getZ() + 4 && Math.abs(pos.getX() - g.getX()) == 5;
	}

	private static boolean perto(ServerPlayer p) {
		BlockPos g = p.level().dimension() == Planos.NOSSO_LAR ? ColoniaApi.local(p.level(), "governadoria_gabinete") : null;
		return g != null && g.closerToCenterThan(p.position(), 14);
	}

	private static long dia(ServerPlayer p) {
		return p.level().getServer().overworld().getOverworldClockTime() / 24000L + 1;
	}

	private static void diz(ServerPlayer p, ChatFormatting cor, String s) {
		p.sendSystemMessage(Component.literal(s).withStyle(cor));
	}

	private static MutableComponent botao(String texto, String comando) {
		return Component.literal("[" + texto + "]").withStyle(s -> s.withColor(ChatFormatting.AQUA).withClickEvent(new ClickEvent.RunCommand("/recado_terra " + comando)));
	}

	public static void abrir(ServerPlayer p) {
		diz(p, ChatFormatting.AQUA, "— Mensagens à Terra —");
		if (jaEnviouHoje(p)) {
			diz(p, ChatFormatting.WHITE, "O seu recado de hoje já seguiu. Amanhã a mesa atende você de novo.");
			return;
		}
		diz(p, ChatFormatting.WHITE, "Um recado curto, com carinho. Ele chega como um sonho bom: consola, mas não manda em ninguém nem adivinha o futuro.");
		MutableComponent quem = Component.literal("Para quem? ");
		int n = 0;
		for (ServerPlayer o : p.level().getServer().getPlayerList().getPlayers())
			if (o != p && o.level().dimension() != Planos.NOSSO_LAR && n++ < 4)
				quem.append(botao(o.getGameProfile().name(), "jogador:" + o.getUUID())).append(" ");
		List<Long> amigos = p.getData(RegistroConvivio.VINCULOS).amigos(10);
		for (int i = amigos.size() - 1; i >= Math.max(0, amigos.size() - 5); i--)
			quem.append(botao(Pessoa.de(amigos.get(i)).nomeCompleto(), "amigo:" + amigos.get(i))).append(" ");
		quem.append(botao("Quem sente a minha falta", "saudade"));
		p.sendSystemMessage(quem);
	}

	private static int escolher(ServerPlayer p, String quem) {
		if (!perto(p)) {
			diz(p, ChatFormatting.GRAY, "O recado se envia nas mesas do gabinete, no alto da Governadoria.");
			return 0;
		}
		diz(p, ChatFormatting.AQUA, "— Mensagens à Terra —");
		diz(p, ChatFormatting.WHITE, "O que você quer dizer?");
		for (int i = 0; i < FRASES.length; i++)
			p.sendSystemMessage(botao(FRASES[i], quem + " " + i));
		return 1;
	}

	/** O recado de hoje já seguiu? (vale para as mesas do gabinete e para o globo de cristal) */
	public static boolean jaEnviouHoje(ServerPlayer p) {
		return DadosNarrativa.valor(p, DIA, 0) == dia(p);
	}

	/** Entrega o recado {@code n} a "amigo:&lt;id&gt;", "jogador:&lt;uuid&gt;" ou "saudade". Devolve null, ou por que não foi. */
	@Nullable
	public static String entregar(ServerPlayer p, String quem, int n) {
		if (jaEnviouHoje(p))
			return "O seu recado de hoje já seguiu. Amanhã há outro.";
		String erro = "Essa pessoa não está ao alcance agora. Tente mais tarde.";
		if (n < 0 || n >= FRASES.length)
			return erro;
		try {
			if (quem.startsWith("amigo:")) {
				long id = Long.parseLong(quem.substring(6));
				if (!p.getData(RegistroConvivio.VINCULOS).amigos(10).contains(id))
					return erro;
				DadosNarrativa.definir(p, RECADO + id, n + 1);
			} else if (quem.startsWith("jogador:")) {
				ServerPlayer o = p.level().getServer().getPlayerList().getPlayer(UUID.fromString(quem.substring(8)));
				if (o == null)
					return erro;
				net.mcreator.modespiritismominecraft.espiritismo.bonus.Usos.entregar(o, "Uma lembrança de " + p.getGameProfile().name(), FRASES[n]);
			} else if (!quem.equals("saudade"))
				return erro;
		} catch (IllegalArgumentException e) { // comando digitado à mão
			return erro;
		}
		DadosNarrativa.definir(p, DIA, dia(p));
		return null;
	}

	/** Envia pelas mesas do gabinete e conta no chat. */
	public static int enviar(ServerPlayer p, String quem, int n) {
		if (!perto(p) || jaEnviouHoje(p)) {
			abrir(p);
			return 0;
		}
		String erro = entregar(p, quem, n);
		if (erro != null) {
			diz(p, ChatFormatting.WHITE, erro);
			return 0;
		}
		diz(p, ChatFormatting.AQUA, "— Mensagens à Terra —");
		diz(p, ChatFormatting.WHITE, "O globo pisca de leve, e o recado segue: \"" + FRASES[n] + "\"");
		diz(p, ChatFormatting.WHITE, quem.startsWith("amigo:") ? "Quando você voltar à Terra e encontrar " + Pessoa.de(Long.parseLong(quem.substring(6))).nome() + ", pergunte como anda o sono." : "Alguém, lá embaixo, vai acordar com o coração mais leve.");
		return 1;
	}

	/** O sonho que esta pessoa teve por causa de um recado do jogador (uma vez só), ou null. */
	@Nullable
	public static String sonho(Player p, long pessoa) {
		long n = DadosNarrativa.valor(p, RECADO + pessoa, 0);
		if (n <= 0)
			return null;
		DadosNarrativa.definir(p, RECADO + pessoa, 0);
		return SONHOS[(int) Math.min(n, SONHOS.length) - 1];
	}

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent event) {
		// StringArgumentType.string não aceita ":" sem aspas: o alvo e o número vêm juntos.
		event.getDispatcher().register(Commands.literal("recado_terra").then(Commands.argument("alvo", StringArgumentType.greedyString()).executes(c -> {
			String s = StringArgumentType.getString(c, "alvo").strip();
			ServerPlayer p = c.getSource().getPlayerOrException();
			int i = s.lastIndexOf(' ');
			return i > 0 && s.substring(i + 1).matches("[0-3]") ? enviar(p, s.substring(0, i), s.charAt(s.length() - 1) - '0') : escolher(p, s);
		})));
	}
}
