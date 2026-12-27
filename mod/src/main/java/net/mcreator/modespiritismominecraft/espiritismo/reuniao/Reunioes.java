package net.mcreator.modespiritismominecraft.espiritismo.reuniao;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.BibliotecaApi;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Trilhas;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.itens.RegistroItens;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Faculdade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.npc.TrabalhadorEntity;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Porta de entrada: convite, agenda, reuniões em andamento e o grupo que se junta na hora marcada. */
@EventBusSubscriber
public final class Reunioes {
	/** Distância até quem dirige para participar. */
	private static final double PERTO = 26;
	private static final int OLHAR = 100;

	private static final List<Reuniao> AGORA = new ArrayList<>();
	/** O grupo sentado, esperando a hora, em cada mesa. */
	private static final Map<BlockPos, List<FiguraEntity>> ESPERA = new HashMap<>();
	private static final Map<UUID, Mesa> MESAS = new HashMap<>();
	private static final Map<UUID, Integer> AVISADOS = new HashMap<>();

	private Reunioes() {
	}

	// ================================================================ Convite

	private static @Nullable TrabalhadorEntity dirigente(ServerLevel l, net.minecraft.world.phys.Vec3 de, double raio) {
		return l.getEntitiesOfClass(TrabalhadorEntity.class, net.minecraft.world.phys.AABB.ofSize(de, raio * 2, 20, raio * 2), t -> t.papel() == TrabalhadorEntity.Papel.DIRIGENTE && t.isAlive()).stream()
				.min(Comparator.comparingDouble(t -> t.distanceToSqr(de))).orElse(null);
	}

	/** Chamado quando se conversa com quem dirige um Centro: põe a opção na própria tela da conversa. */
	public static void convidar(Player p, TrabalhadorEntity t) {
		if (!(p instanceof ServerPlayer sp) || !(p.level() instanceof ServerLevel l) || l.dimension() != Level.OVERWORLD || Mesa.procurar(l, t.blockPosition()) == null)
			return;
		sp.sendSystemMessage(Component.literal(Preparo.naHora(l) ? "A reunião mediúnica é agora." : "Reunião mediúnica: terças e quintas, às 19h. Se for preciso, reunimos o grupo antes.").withStyle(ChatFormatting.GRAY));
		sp.sendSystemMessage(Component.literal("[Participar da reunião]").withStyle(s -> s.withClickEvent(new ClickEvent.RunCommand("/reuniao"))));
	}

	/** Abre o convite com as quatro funções; devolve false se aqui não há reunião. */
	public static boolean abrir(ServerPlayer p) {
		ServerLevel l = p.level();
		TrabalhadorEntity d = dirigente(l, p.position(), PERTO);
		if (l.dimension() != Level.OVERWORLD || Estados.noPlanoEspiritual(p)) {
			p.sendOverlayMessage(Component.literal("Esta reunião acontece nos Centros da Terra."));
			return false;
		}
		Mesa m = d == null ? null : Mesa.procurar(l, d.blockPosition());
		if (m == null) {
			p.sendOverlayMessage(Component.literal("A reunião pede uma casa séria e alguém que a dirija. Procure um Centro Espírita."));
			return false;
		}
		PacotesReuniao.mandar(p, "convite", convite(p, m));
		return true;
	}

	static CompoundTag convite(ServerPlayer p, Mesa m) {
		ServerLevel l = p.level();
		Reuniao r = em(m);
		CompoundTag t = new CompoundTag();
		t.putString("quando", Preparo.naHora(l) ? "Dia de reunião: o grupo já está na mesa." : "Dias certos: terças e quintas, às 19h. Próxima " + Preparo.proxima(l.getOverworldClockTime()) + ".");
		String impede = r != null && !r.aberta() ? "A reunião já começou. Para não quebrar o silêncio, espere a próxima." : r == null && Preparo.jaFoiHoje(p, l) ? "Você já participou hoje. A prática tem medida: volte amanhã." : "";
		t.putString("impede", impede);
		t.putInt("total", Preparo.total(p));
		t.putInt("seguiram", Preparo.quantos(p, Preparo.ENCAMINHADO));
		t.putInt("voltam", Preparo.quantos(p, Preparo.VOLTA));
		ListTag fs = new ListTag();
		for (Funcao f : Funcao.values()) {
			CompoundTag c = new CompoundTag();
			c.putBoolean("ocupada", r != null && !r.vaga(f));
			c.putBoolean("faculdade", f != Funcao.MEDIUM || Mediunidade.tem(p, Faculdade.PSICOFONIA));
			ListTag rs = new ListTag();
			for (Preparo.Requisito q : Preparo.requisitos(p, f)) {
				CompoundTag x = new CompoundTag();
				x.putString("texto", q.texto());
				x.putBoolean("feito", q.feito());
				x.putString("modulo", q.modulo());
				rs.add(x);
			}
			c.put("requisitos", rs);
			fs.add(c);
		}
		t.put("funcoes", fs);
		return t;
	}

	// ================================================================ Começar

	static @Nullable Reuniao em(Mesa m) {
		return AGORA.stream().filter(r -> !r.acabou() && r.mesa.centro().equals(m.centro())).findFirst().orElse(null);
	}

	static @Nullable Reuniao de(ServerPlayer p) {
		return AGORA.stream().filter(r -> !r.acabou() && r.gente.stream().anyMatch(g -> g.id.equals(p.getUUID()))).findFirst().orElse(null);
	}

	/** Pedido vindo da tela: confere tudo de novo antes de sentar a pessoa. */
	static boolean sentar(ServerPlayer p, Funcao f) {
		ServerLevel l = p.level();
		TrabalhadorEntity d = dirigente(l, p.position(), PERTO);
		Mesa m = d == null || l.dimension() != Level.OVERWORLD || Estados.noPlanoEspiritual(p) ? null : Mesa.procurar(l, d.blockPosition());
		if (m == null || !Preparo.pode(p, f) || de(p) != null)
			return false;
		Reuniao r = em(m);
		if (r != null)
			return r.aberta() && r.entrar(p, f);
		return !Preparo.jaFoiHoje(p, l) && comecar(p, m, d, f, Reuniao.Opcoes.COMUM) != null;
	}

	/** Começa já, sem conferir preparo nem agenda. */
	static @Nullable Reuniao comecar(ServerPlayer p, Mesa m, @Nullable TrabalhadorEntity d, Funcao f, Reuniao.Opcoes o) {
		Reuniao antes = de(p);
		if (antes != null)
			antes.sair(p);
		dispensar(m.centro());
		Reuniao r = new Reuniao(p.level(), m, o, p, f);
		if (!r.entrar(p, f)) {
			r.encerrar();
			return null;
		}
		AGORA.add(r);
		r.reunir(d);
		return r;
	}

	/** Para a Ferramenta do Desenvolvedor: false se não há mesa por perto. */
	public static boolean comecarJa(ServerPlayer p, Funcao f, Reuniao.Opcoes o) {
		TrabalhadorEntity d = dirigente(p.level(), p.position(), 40);
		Mesa m = Mesa.procurar(p.level(), p.blockPosition());
		if (m == null && d != null)
			m = Mesa.procurar(p.level(), d.blockPosition());
		if (m == null)
			return false;
		Reuniao r = em(m);
		if (r != null)
			r.encerrar();
		return comecar(p, m, d, f, o) != null;
	}

	/** Há uma mesa ao alcance de quem dirige, perto daqui? */
	public static boolean temMesa(ServerPlayer p) {
		TrabalhadorEntity d = dirigente(p.level(), p.position(), 40);
		return Mesa.procurar(p.level(), p.blockPosition()) != null || d != null && Mesa.procurar(p.level(), d.blockPosition()) != null;
	}

	// ================================================================ Pedidos da tela

	static void pedido(ServerPlayer p, String acao, int n, int valor, String texto) {
		switch (acao) {
			case "sentar" -> {
				if (!sentar(p, Funcao.de(valor)))
					abrir(p); // algo mudou: mostra o convite atualizado
			}
			case "responder" -> {
				Reuniao r = de(p);
				if (r != null)
					r.responder(p, n, valor);
			}
			case "sair" -> {
				Reuniao r = de(p);
				if (r != null) {
					ModEspiritismoMinecraftMod.LOGGER.debug("Reunião: {} pediu para sair", p.getUUID());
					r.sair(p);
				}
			}
			case "estudar" -> {
				if (Trilhas.MODULOS.containsKey(texto))
					BibliotecaApi.abrirTrilha(p, texto);
			}
			default -> {
			}
		}
	}

	// ================================================================ Eventos

	/** Clicar na mesa mediúnica abre o convite; agachado, o bloco responde com a dica de sempre. */
	@SubscribeEvent
	public static void aoClicarNaMesa(PlayerInteractEvent.RightClickBlock e) {
		if (e.getHand() != InteractionHand.MAIN_HAND || e.getEntity().isShiftKeyDown() || !e.getItemStack().isEmpty() || !e.getLevel().getBlockState(e.getPos()).is(RegistroItens.MESA_MEDIUNICA.get()))
			return;
		e.setCanceled(true);
		e.setCancellationResult(InteractionResult.SUCCESS);
		if (e.getEntity() instanceof ServerPlayer p)
			abrir(p);
	}

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent e) {
		e.getDispatcher().register(Commands.literal("reuniao").executes(c -> abrir(c.getSource().getPlayerOrException()) ? 1 : 0));
	}

	@SubscribeEvent
	public static void aoPassar(LevelTickEvent.Post e) {
		if (!(e.getLevel() instanceof ServerLevel l) || l.dimension() != Level.OVERWORLD)
			return;
		for (Reuniao r : List.copyOf(AGORA)) {
			r.tick();
			if (r.acabou())
				AGORA.remove(r);
		}
		if (l.getGameTime() % OLHAR == 0)
			hora(l);
	}

	/** Na hora marcada, quem está no Centro vê o grupo se sentar. Fora dela, ninguém procura nada. */
	private static void hora(ServerLevel l) {
		if (!Preparo.naHora(l)) {
			MESAS.clear();
			if (!ESPERA.isEmpty())
				List.copyOf(ESPERA.keySet()).forEach(Reunioes::dispensar);
			lembrar(l);
			return;
		}
		for (ServerPlayer p : l.players()) {
			if (p.isSpectator() || de(p) != null || Preparo.jaFoiHoje(p, l))
				continue;
			TrabalhadorEntity d = dirigente(l, p.position(), PERTO);
			if (d == null)
				continue;
			if (!MESAS.containsKey(d.getUUID())) // guarda também o "não há mesa", para não procurar de novo
				MESAS.put(d.getUUID(), Mesa.procurar(l, d.blockPosition()));
			Mesa m = MESAS.get(d.getUUID());
			if (m != null && em(m) == null)
				esperar(l, m);
		}
		ESPERA.keySet().removeIf(b -> ESPERA.get(b).stream().allMatch(net.minecraft.world.entity.Entity::isRemoved));
	}

	static void esperar(ServerLevel l, Mesa m) {
		List<FiguraEntity> v = ESPERA.get(m.centro());
		if (v == null || v.stream().allMatch(net.minecraft.world.entity.Entity::isRemoved)) {
			v = new ArrayList<>();
			for (int i = 0; i < m.lugares().size() - 1; i++) { // sobra uma cadeira: a de quem joga
				Mesa.Lugar x = m.lugares().get(i);
				FiguraEntity f = FiguraEntity.criar(l, x.pos(), x.giro(), Reuniao.pessoa(m, i), FiguraEntity.Pose.SENTADA, false);
				if (f != null)
					v.add(f.papel(Reunioes::abrir));
			}
			ESPERA.put(m.centro(), v);
		}
		v.forEach(f -> f.manter(OLHAR * 2));
	}

	private static void dispensar(BlockPos b) {
		List<FiguraEntity> v = ESPERA.remove(b);
		if (v != null)
			v.forEach(net.minecraft.world.entity.Entity::discard);
	}

	/** Um cartão no fim da tarde, só para quem já participou alguma vez. */
	private static void lembrar(ServerLevel l) {
		long t = Math.floorMod(l.getOverworldClockTime(), 24000L);
		int dia = Cidades.dia(l);
		if (t < Preparo.INICIO - 1500 || t >= Preparo.INICIO || !Preparo.diaCerto(dia))
			return;
		for (ServerPlayer p : l.players())
			if (Preparo.total(p) > 0 && !Preparo.jaFoiHoje(p, l) && !Integer.valueOf(dia).equals(AVISADOS.put(p.getUUID(), dia)))
				p.sendSystemMessage(Component.literal("✦ Hoje tem reunião no Centro, às 19h.").withStyle(ChatFormatting.AQUA));
	}

	@SubscribeEvent
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent e) {
		if (e.getEntity() instanceof ServerPlayer p) {
			Reuniao r = de(p);
			if (r != null)
				r.sair(p);
		}
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent e) {
		AGORA.clear();
		ESPERA.clear();
		MESAS.clear();
		AVISADOS.clear();
	}
}
