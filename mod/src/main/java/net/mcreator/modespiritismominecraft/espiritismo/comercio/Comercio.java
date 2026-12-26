package net.mcreator.modespiritismominecraft.espiritismo.comercio;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import com.mojang.brigadier.arguments.IntegerArgumentType;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.pessoas.CidadaoEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Lojas: abrem pela placa, pela caixa registradora ou falando com quem atende. O servidor faz todas as contas; a tela só pede.
 * Preço e estoque mudam a cada dia do jogo.
 */
@EventBusSubscriber
public final class Comercio {
	private static final double ALCANCE = 9;

	/** @param resta quantas vezes ainda dá para comprar hoje (ou -1) */
	public record Linha(ItemStack item, int preco, int resta, boolean promocao) {
	}

	private record Aberta(Loja loja, BlockPos pos) {
	}

	private static final Map<UUID, Aberta> ABERTAS = new HashMap<>();
	/** O que já foi comprado e vendido hoje. */
	private static final Map<String, Integer> HOJE = new HashMap<>();
	private static int dia = Integer.MIN_VALUE;

	private Comercio() {
	}

	// ================================================================ Pacotes

	private static Identifier id(String p) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, p);
	}

	/** Servidor → cliente: mostra ou atualiza a loja. {@code servico} vazio = nada a oferecer; {@code paga} 0 = é só um recado. */
	public record Vitrine(int loja, List<Linha> vende, List<Linha> compra, String servico, int paga, boolean andamento, int divida) implements CustomPacketPayload {
		public static final Type<Vitrine> TYPE = new Type<>(id("loja_vitrine"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Vitrine> CODEC = StreamCodec.of((b, v) -> {
			b.writeVarInt(v.loja);
			for (List<Linha> l : List.of(v.vende, v.compra)) {
				b.writeVarInt(l.size());
				for (Linha x : l) {
					ItemStack.STREAM_CODEC.encode(b, x.item);
					b.writeVarInt(x.preco).writeVarInt(x.resta + 1).writeBoolean(x.promocao);
				}
			}
			b.writeUtf(v.servico, 256).writeVarInt(v.paga).writeBoolean(v.andamento);
			b.writeVarInt(v.divida);
		}, b -> {
			int loja = b.readVarInt();
			List<List<Linha>> r = new ArrayList<>();
			for (int k = 0; k < 2; k++) {
				List<Linha> l = new ArrayList<>();
				for (int n = Math.min(64, b.readVarInt()); n > 0; n--)
					l.add(new Linha(ItemStack.STREAM_CODEC.decode(b), b.readVarInt(), b.readVarInt() - 1, b.readBoolean()));
				r.add(l);
			}
			return new Vitrine(loja, r.get(0), r.get(1), b.readUtf(256), b.readVarInt(), b.readBoolean(), b.readVarInt());
		});

		@Override
		public Type<Vitrine> type() {
			return TYPE;
		}
	}

	public static final int COMPRAR = 0, VENDER = 1, TROCAR_ESMERALDA = 2, PEDIR_ESMERALDA = 3, SACAR = 4, GUARDAR = 5, SERVICO = 6, DESISTIR = 7;

	/** Cliente → servidor. {@code i} é a posição na lista; {@code n}, quantas vezes (ou o valor do saque). */
	public record Pedido(int acao, int i, int n) implements CustomPacketPayload {
		public static final Type<Pedido> TYPE = new Type<>(id("loja_pedido"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Pedido> CODEC = StreamCodec.of((b, p) -> b.writeVarInt(p.acao).writeVarInt(p.i).writeVarInt(p.n), b -> new Pedido(b.readVarInt(), b.readVarInt(), b.readVarInt()));

		@Override
		public Type<Pedido> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("comercio-1");
		r.playToClient(Vitrine.TYPE, Vitrine.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.vitrine(msg)));
		r.playToServer(Pedido.TYPE, Pedido.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer p)
				tratar(p, msg);
		}));
	}

	/** Isolado para não carregar classes de cliente no servidor dedicado. */
	private static final class Cliente {
		static void vitrine(Vitrine v) {
			net.mcreator.modespiritismominecraft.espiritismo.comercio.client.TelaLoja.receber(v);
		}
	}

	// ================================================================ Achar a loja

	/** Loja da placa em {@code pos}, ou null. Vale nos dois lados. */
	public static Loja daPlaca(Level l, BlockPos pos) {
		return l.getBlockEntity(pos) instanceof SignBlockEntity s ? daPlaca(s) : null;
	}

	private static Loja daPlaca(SignBlockEntity s) {
		var t = s.getFrontText();
		return Loja.daPlaca(t.getMessage(1, false).getString(), t.getMessage(2, false).getString());
	}

	/** Loja da placa mais próxima até {@code raio} blocos (no mesmo andar ou quase), ou null. */
	public static Loja lojaPerto(ServerLevel l, BlockPos pos, int raio) {
		Loja melhor = null;
		double d = raio * raio + 1;
		for (int cx = pos.getX() - raio >> 4; cx <= pos.getX() + raio >> 4; cx++)
			for (int cz = pos.getZ() - raio >> 4; cz <= pos.getZ() + raio >> 4; cz++)
				if (l.hasChunk(cx, cz))
					for (BlockEntity e : l.getChunk(cx, cz).getBlockEntities().values())
						if (e instanceof SignBlockEntity s && Math.abs(s.getBlockPos().getY() - pos.getY()) < 5 && s.getBlockPos().distSqr(pos) < d) {
							Loja o = daPlaca(s);
							if (o != null) {
								melhor = o;
								d = s.getBlockPos().distSqr(pos);
							}
						}
		return melhor;
	}

	/** Atende numa loja? Pela roupa, que os dois lados conhecem. */
	public static boolean vendedor(CidadaoEntity e) {
		return e.visual().startsWith("comerciante_") || e.visual().startsWith("artesao_");
	}

	/** Quem atende abre a loja dele; false se aqui não há o que vender. */
	public static boolean atender(ServerPlayer p, CidadaoEntity e) {
		if (!e.getData(net.mcreator.modespiritismominecraft.espiritismo.mundo.RegistroMundo.PAPEL).startsWith("cidade:"))
			return false;
		Loja l = e.visual().startsWith("artesao_") ? Loja.AUTOMOVEIS : lojaPerto(p.level(), e.blockPosition(), 14);
		abrir(p, l == null ? Loja.FEIRA : l, e.blockPosition());
		e.parar(p.position(), 60);
		return true;
	}

	@SubscribeEvent
	public static void naPlaca(PlayerInteractEvent.RightClickBlock e) {
		if (e.getHand() != InteractionHand.MAIN_HAND || e.getEntity().isSecondaryUseActive())
			return;
		Loja l = daPlaca(e.getLevel(), e.getPos());
		if (l == null)
			return;
		e.setCanceled(true);
		e.setCancellationResult(InteractionResult.SUCCESS);
		if (e.getEntity() instanceof ServerPlayer p)
			abrir(p, l, e.getPos());
	}

	// ================================================================ Atendimento

	public static void abrir(ServerPlayer p, Loja l, BlockPos pos) {
		if (!Estados.encarnado(p)) {
			p.sendOverlayMessage(Component.literal("Deste lado, dinheiro não compra nada: aqui vale o bem que se faz.").withStyle(ChatFormatting.LIGHT_PURPLE));
			return;
		}
		ABERTAS.put(p.getUUID(), new Aberta(l, pos.immutable()));
		mandar(p);
	}

	/** {@code p} está sendo atendido agora em {@code l}? */
	public static boolean naLoja(ServerPlayer p, Loja l) {
		Aberta a = ABERTAS.get(p.getUUID());
		return a != null && a.loja == l && p.position().distanceTo(a.pos.getCenter()) <= ALCANCE;
	}

	private static long semente(Aberta a) {
		return a.pos.asLong() * 31 + a.loja.ordinal();
	}

	private static String chave(Aberta a, int i, UUID quem) {
		return semente(a) + ":" + i + (quem == null ? "" : ":" + quem);
	}

	private static int hoje(ServerPlayer p) {
		int d = Cidades.dia(p.level());
		if (d != dia) {
			dia = d;
			HOJE.clear();
		}
		return d;
	}

	/** O que a tela mostra a {@code p} agora, ou null sem loja aberta. */
	static Vitrine vitrine(ServerPlayer p) {
		Aberta a = ABERTAS.get(p.getUUID());
		if (a == null)
			return null;
		int d = hoje(p);
		List<Linha> v = new ArrayList<>(), c = new ArrayList<>();
		for (int i = 0; i < a.loja.vende.size(); i++) {
			int levados = HOJE.getOrDefault(chave(a, i, null), 0);
			v.add(new Linha(a.loja.vende.get(i).pilha(), a.loja.preco(i, semente(a), d, levados), Math.max(0, a.loja.estoque(i) - levados), i == a.loja.promocao(semente(a), d)));
		}
		for (int i = 0; i < a.loja.compra.size(); i++)
			c.add(new Linha(a.loja.compra.get(i).pilha(), a.loja.paga(i, semente(a), d, HOJE.getOrDefault(chave(a, 100 + i, p.getUUID()), 0)), -1, false));
		Entregas.Entrega e = Entregas.atual(p);
		boolean andamento = !e.vazia();
		if (!andamento && a.loja != Loja.BANCO)
			e = Entregas.proposta(p, a.pos);
		String s = e == null || e.vazia() ? "" : e.lugar();
		return new Vitrine(a.loja.ordinal(), v, c, s, s.isEmpty() ? 0 : e.paga(), andamento, Carteira.divida(p));
	}

	private static void mandar(ServerPlayer p) {
		Vitrine v = vitrine(p);
		if (p.connection != null && p.connection.hasChannel(v)) // jogador de teste não tem tela
			PacketDistributor.sendToPlayer(p, v);
	}

	static int contar(ServerPlayer p, Item i) {
		int n = 0;
		for (int k = 0; k < p.getInventory().getContainerSize(); k++)
			if (p.getInventory().getItem(k).is(i) && !p.getInventory().getItem(k).isDamaged())
				n += p.getInventory().getItem(k).getCount();
		return n;
	}

	private static void tirar(ServerPlayer p, Item i, int n) {
		for (int k = 0; k < p.getInventory().getContainerSize() && n > 0; k++) {
			ItemStack s = p.getInventory().getItem(k);
			if (s.is(i) && !s.isDamaged()) {
				int m = Math.min(n, s.getCount());
				s.shrink(m);
				n -= m;
			}
		}
	}

	static void tratar(ServerPlayer p, Pedido m) {
		Aberta a = ABERTAS.get(p.getUUID());
		if (a == null || p.position().distanceTo(a.pos.getCenter()) > ALCANCE || !p.isAlive() || !Estados.encarnado(p))
			return;
		int d = hoje(p), n = Math.clamp(m.n, 1, 64);
		switch (m.acao) {
			case COMPRAR -> {
				if (m.i < 0 || m.i >= a.loja.vende.size())
					return;
				String k = chave(a, m.i, null);
				for (; n > 0; n--) {
					int levados = HOJE.getOrDefault(k, 0);
					if (levados >= a.loja.estoque(m.i) || !Carteira.pagar(p, a.loja.preco(m.i, semente(a), d, levados)))
						break;
					HOJE.put(k, levados + 1);
					p.getInventory().placeItemBackInInventory(a.loja.vende.get(m.i).pilha());
					Carteira.tocar(p, 1.1F);
				}
			}
			case VENDER -> {
				if (m.i < 0 || m.i >= a.loja.compra.size())
					return;
				var o = a.loja.compra.get(m.i);
				String k = chave(a, 100 + m.i, p.getUUID());
				int total = 0;
				for (; n > 0 && contar(p, o.tipo()) >= o.quantos(); n--) {
					tirar(p, o.tipo(), o.quantos());
					total += a.loja.paga(m.i, semente(a), d, HOJE.merge(k, 1, Integer::sum) - 1);
				}
				if (total > 0)
					Carteira.receber(p, total, "Venda");
			}
			case TROCAR_ESMERALDA -> {
				n = Math.min(n, contar(p, Items.EMERALD));
				tirar(p, Items.EMERALD, n);
				Carteira.guardar(p, n * Carteira.COMPRA_ESMERALDA);
				Carteira.tocar(p, 1.2F);
			}
			case PEDIR_ESMERALDA -> {
				if (Carteira.pagar(p, n * Carteira.VENDE_ESMERALDA)) {
					p.getInventory().placeItemBackInInventory(new ItemStack(Items.EMERALD, n));
					Carteira.tocar(p, 0.9F);
				}
			}
			case SACAR -> {
				if (Carteira.sacar(p, m.n))
					Carteira.tocar(p, 0.9F);
			}
			case GUARDAR -> {
				int v = 0;
				for (MoedaItem x : new MoedaItem[]{RegistroComercio.VINTEM.get(), RegistroComercio.CEDULA_10.get(), RegistroComercio.CEDULA_50.get()}) {
					int c = contar(p, x);
					tirar(p, x, c);
					v += c * x.valor;
				}
				Carteira.guardar(p, v);
				Carteira.tocar(p, 1.2F);
			}
			case SERVICO -> {
				if (a.loja != Loja.BANCO)
					Entregas.pegar(p, a.pos);
			}
			case DESISTIR -> Entregas.desistir(p);
			default -> {
				return;
			}
		}
		mandar(p);
	}

	@SubscribeEvent
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent e) {
		ABERTAS.remove(e.getEntity().getUUID());
	}

	/** {@code /carteira}: saldo; {@code /carteira dar <jogador> <valor>}: passa dinheiro a outra pessoa. */
	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent ev) {
		ev.getDispatcher().register(Commands.literal("carteira").executes(c -> {
			ServerPlayer p = c.getSource().getPlayerOrException();
			int v = Carteira.saldo(p), d = Carteira.divida(p);
			p.sendSystemMessage(Component.literal("✦ Você tem " + Carteira.nome(v) + "." + (d > 0 ? " Falta pagar " + Carteira.nome(d) + " de um conserto." : "")).withStyle(ChatFormatting.GOLD));
			return v;
		}).then(Commands.literal("dar").then(Commands.argument("jogador", EntityArgument.player()).then(Commands.argument("valor", IntegerArgumentType.integer(1, Carteira.MAXIMO)).executes(c -> {
			ServerPlayer p = c.getSource().getPlayerOrException(), q = EntityArgument.getPlayer(c, "jogador");
			int v = IntegerArgumentType.getInteger(c, "valor");
			if (p == q || !Carteira.pagar(p, v)) {
				c.getSource().sendFailure(Component.literal(p == q ? "Escolha outra pessoa." : "Você só tem " + Carteira.nome(Carteira.saldo(p)) + "."));
				return 0;
			}
			Carteira.guardar(q, v);
			p.sendSystemMessage(Component.literal("✦ Você deu " + Carteira.nome(v) + " a " + q.getName().getString() + ".").withStyle(ChatFormatting.GOLD));
			q.sendSystemMessage(Component.literal("✦ " + p.getName().getString() + " deu " + Carteira.nome(v) + " a você.").withStyle(ChatFormatting.GOLD));
			return v;
		})))));
	}
}
