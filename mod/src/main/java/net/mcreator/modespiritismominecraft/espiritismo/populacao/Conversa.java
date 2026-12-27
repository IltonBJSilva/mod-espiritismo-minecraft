package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.commands.Commands;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.populacao.Falario.Topico;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Postura;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.Jornada;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * Conversa com os moradores registrados: saudação (ou reencontro), jornadas quando for o caso e um menu clicável com
 * quatro perguntas. Os cliques chegam por {@code /morador perguntar}, conferido no servidor (pessoa presente a até
 * {@value #ALCANCE} blocos, com intervalo).
 */
@EventBusSubscriber
public final class Conversa {
	private Conversa() {
	}

	public static final int ALCANCE = 8;

	static void iniciar(Player p, MoradorEntity m, Cidadao c, Perfil perfil) {
		ServerLevel l = (ServerLevel) m.level();
		long relogio = Locais.relogio(l);
		MemoriaMoradores.Lembranca antes = MemoriaMoradores.falar(p, c.indice, relogio);
		boolean primeiro = antes.encontros() == 0;
		if (c.conhecido())
			Memoria.marcar(p, "conheceu:" + perfil.id()); // os escritos à mão continuam no Diário como sempre
		boolean emCuidado = Estados.get(p).precisaDeCuidado(), nossoLar = l.dimension() == Planos.NOSSO_LAR;
		Perfil.Contexto ctx = new Perfil.Contexto(p, Estados.get(p), nossoLar, primeiro, Memoria.de(p));
		if (primeiro) {
			Dialogos.falar(p, perfil, c.conhecido() ? perfil.apresentacao() : Falas.montar(c, Topico.SAUDACAO, 0, relogio, Map.of()));
			if (JornadaRecemChegado.conversar(p, m, perfil, ctx))
				return;
		} else {
			// As jornadas têm prioridade quando a pessoa participa da etapa atual.
			if (JornadaRecemChegado.conversar(p, m, perfil, ctx) || SaidaAcompanhada.conversar(p, perfil))
				return;
			Perfil.Fala f = c.conhecido() && !emCuidado && nossoLar ? perfil.proximaExplicacao(ctx) : null;
			if (f != null) {
				Memoria.marcar(p, "explicou:" + perfil.id() + ":" + f.chave());
				Dialogos.falar(p, perfil, f.texto());
			} else {
				boolean outroDia = antes.dia() != (int) (Math.floorDiv(relogio, 24000L) & 0xFFFFF);
				Dialogos.falar(p, perfil, resposta(c, emCuidado ? Topico.CUIDADO : outroDia ? Topico.REENCONTRO : Topico.CASUAL, antes.falas(), relogio));
			}
		}
		if (primeiro && emCuidado)
			Dialogos.falar(p, perfil, resposta(c, Topico.CUIDADO, 0, relogio));
		menu(p, c);
	}

	/** O que se diz a quem pede serviço, antes de mostrar o quadro. */
	private static final String[] SERVICO = {"Sempre há. Veja o quadro e escolha o que combina com você.", "Que pergunta boa. Olhe a lista de hoje.", "Comece por uma coisa pequena. Todas valem a mesma hora.",
			"Nas Câmaras pedem companhia, e o serviço ali é dos mais delicados.", "Escolha com calma, e depois descanse. As duas coisas fazem parte."};

	private static String resposta(Cidadao c, Topico t, int vez, long relogio) {
		return Falas.montar(c, t, vez, relogio, Map.of());
	}

	// ================================================================ Menu

	private static void menu(Player p, Cidadao c) {
		MutableComponent s = Component.literal("  ");
		opcao(s, "Quem é você?", c, "quem");
		opcao(s, "O que faz aqui?", c, "faz");
		opcao(s, "Me ensina algo?", c, "ensina");
		opcao(s, "Onde fica...?", c, "onde");
		if (p.level().dimension() == Planos.NOSSO_LAR && c.grau != Grau.RECEM_CHEGADO && !Estados.get(p).precisaDeCuidado())
			opcao(s, "Tem serviço para mim?", c, "servico");
		p.sendSystemMessage(s);
	}

	private static void opcao(MutableComponent s, String texto, Cidadao c, String topico) {
		s.append(Component.literal("[" + texto + "]").withStyle(e -> e.withColor(ChatFormatting.GOLD).withClickEvent(new ClickEvent.RunCommand("/morador perguntar " + c.indice + " " + topico))
				.withHoverEvent(new HoverEvent.ShowText(Component.literal("Clique para perguntar a " + c.primeiro()))))).append(" ");
	}

	/** Locais que existem na cidade atual, mais a pessoa de quem este morador gosta. */
	private static void submenu(Player p, ServerLevel l, Cidadao c) {
		MutableComponent s = Component.literal("  ");
		for (Falas.Lugar x : Falas.LUGARES)
			if (Zonas.real(l, x.zona()) != null)
				opcao(s, Texto.maiuscula(x.nome().substring(2)), c, "onde " + x.zona());
		opcao(s, c.outro().nome(), c, "laco");
		p.sendSystemMessage(s);
	}

	/** Resposta a uma pergunta do menu. Devolve false se não vale (longe, cedo demais, tópico desconhecido). */
	public static boolean perguntar(Player p, int indice, String topico, String arg) {
		MoradorEntity m = indice < 0 ? null : Povoamento.corpo(indice);
		if (m == null || m.level() != p.level() || m.distanceToSqr(p) > ALCANCE * ALCANCE || !m.isAlive()) {
			Dialogos.narrar(p, "Essa pessoa já não está por perto.");
			return false;
		}
		if (!Moralidade.pronto(p, "pop_perguntar", 10))
			return false;
		ServerLevel l = (ServerLevel) m.level();
		Cidadao c = m.cidadao();
		Perfil perfil = m.perfil();
		long relogio = Locais.relogio(l);
		if (topico.equals("servico") && l.dimension() == Planos.NOSSO_LAR && p instanceof net.minecraft.server.level.ServerPlayer sp) {
			Dialogos.falar(p, perfil, SERVICO[Math.floorMod(c.indice + MemoriaMoradores.falar(p, indice, relogio).falas(), SERVICO.length)]);
			net.mcreator.modespiritismominecraft.espiritismo.bonus.Usos.abrir(sp, "");
			return true;
		}
		Topico t = switch (topico) {
			case "quem" -> Topico.QUEM;
			case "faz" -> Topico.FAZ;
			case "ensina" -> Topico.ENSINA;
			case "laco" -> Topico.LACO;
			case "onde" -> Topico.ONDE_SABE;
			default -> null;
		};
		if (t == null)
			return false;
		m.getLookControl().setLookAt(p, 30F, 30F);
		if (!m.sentado())
			m.definirPostura(Postura.GESTO);
		if (t == Topico.ONDE_SABE && arg.isEmpty()) {
			submenu(p, l, c);
			return true;
		}
		// Quem está em sofrimento recebe acolhimento, não lição.
		if (t == Topico.ENSINA && Estados.get(p).precisaDeCuidado())
			t = Topico.CUIDADO;
		int vez = MemoriaMoradores.falar(p, indice, relogio).falas();
		String fala;
		if (t == Topico.ONDE_SABE) {
			Falas.Lugar x = Falas.LUGARES.stream().filter(k -> k.zona().equals(arg)).findFirst().orElse(null);
			if (x == null)
				return false;
			BlockPos alvo = Zonas.real(l, x.zona());
			boolean sabe = alvo != null && Falas.conhece(c, x.zona());
			fala = Falas.montar(c, sabe ? Topico.ONDE_SABE : Topico.ONDE_NAO_SABE, vez, relogio, Map.of("lugar", x.nome(), "direcao", sabe ? direcao(p, alvo) : "?"));
		} else
			fala = Falas.montar(c, t, vez, relogio, Map.of());
		if (t == Topico.ENSINA && c.grau != Grau.RECEM_CHEGADO) {
			Ensinos.Ensino e = Falas.ensino(c, vez);
			if (Memoria.leu(p, e.obra()))
				fala += c.grau == Grau.BENFEITOR ? " Você já abriu esse livro. Abra outra vez." : " Pelo que sei, você já abriu essa obra: releia com isso em mente.";
		}
		if (t == Topico.LACO)
			fala += paradeiro(p, l, c);
		Dialogos.falar(p, perfil, fala);
		menu(p, c);
		return true;
	}

	/** "a uns 120 blocos daqui, ao norte". */
	static String direcao(Player p, BlockPos alvo) {
		String d = Jornada.direcao(p, Vec3.atBottomCenterOf(alvo)).trim();
		return d.isEmpty() ? "bem aqui, a poucos passos" : d.substring(1, d.length() - 1);
	}

	/** Onde o laço está agora, pelo horário dele (e pela presença real, se tiver corpo). */
	private static String paradeiro(Player p, ServerLevel l, Cidadao c) {
		if (l.dimension() != Planos.NOSSO_LAR)
			return "";
		Cidadao o = c.outro();
		MoradorEntity corpo = Povoamento.corpo(o.indice);
		String quem = o.mulher ? "ela" : "ele";
		if (corpo != null && corpo.level() == l)
			return " Olhe, " + quem + " está por perto agora: " + direcao(p, corpo.blockPosition()) + ".";
		BlockPos onde = Locais.posicao(l, Horario.em(o, Locais.relogio(l)).zona(), o);
		return onde == null ? "" : " A esta hora " + quem + " deve estar " + direcao(p, onde) + ".";
	}

	// ================================================================ Comando do menu

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("morador").then(Commands.literal("perguntar")
				.then(Commands.argument("indice", IntegerArgumentType.integer(0, Censo.MAXIMO - 1)).then(Commands.argument("topico", StringArgumentType.word())
						.executes(x -> perguntar(x.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(x, "indice"), StringArgumentType.getString(x, "topico"), "") ? 1 : 0)
						.then(Commands.argument("lugar", StringArgumentType.word()).executes(x -> perguntar(x.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(x, "indice"),
								StringArgumentType.getString(x, "topico"), StringArgumentType.getString(x, "lugar")) ? 1 : 0))))));
	}

	/** Linhas para o Diário: os moradores registrados que o jogador conheceu, do mais recente ao mais antigo. */
	public static List<String> linhasDoDiario(ServerLevel l, Player p, int maximo) {
		List<Integer> v = MemoriaMoradores.de(p).emOrdem();
		List<String> r = new ArrayList<>();
		for (int i = v.size() - 1; i >= 0 && r.size() < maximo; i--) {
			Cidadao c = Censo.de(l).get(v.get(i));
			if (!c.conhecido())
				r.add("+" + c.nome() + " — " + c.papel() + ", " + c.tarefa().onde() + ". Laço: " + c.outro().nome() + ".");
		}
		return r;
	}
}
