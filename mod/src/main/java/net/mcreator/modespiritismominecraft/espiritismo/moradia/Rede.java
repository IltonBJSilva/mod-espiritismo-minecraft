package net.mcreator.modespiritismominecraft.espiritismo.moradia;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Comercio;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Loja;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Gps;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Cartorio.Posse;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** As duas telas da moradia: a imobiliária e a casa. O servidor monta os dados e faz as contas; a tela só mostra e pede. */
@EventBusSubscriber
public final class Rede {
	public static final int COMPRAR = 0, ALUGAR = 1, ROTA = 2, TRANCAR = 3, DEVOLVER = 4, ACERTO = 5, CEDER = 6, CONVIDAR = 7, CHAVE_AMIGO = 8, MOVEIS = 9, PROCURAR = 10, VER = 11, LOJA = 12;
	private static final int NA_LISTA = 40;

	private Rede() {
	}

	private static Identifier id(String p) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, p);
	}

	/** Servidor → cliente. {@code lar}: tela da casa; senão, a imobiliária. {@code abrir} false só atualiza a que estiver aberta. */
	public record Tela(boolean lar, boolean abrir, CompoundTag dados) implements CustomPacketPayload {
		public static final Type<Tela> TYPE = new Type<>(id("moradia_tela"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Tela> CODEC = StreamCodec.of((b, t) -> b.writeBoolean(t.lar).writeBoolean(t.abrir).writeNbt(t.dados), b -> new Tela(b.readBoolean(), b.readBoolean(), b.readNbt()));

		@Override
		public Type<Tela> type() {
			return TYPE;
		}
	}

	/** Cliente → servidor. {@code alvo}: chave do imóvel; {@code outro}: pessoa convidada ou opção. */
	public record Pedido(int acao, long alvo, String outro) implements CustomPacketPayload {
		public static final Type<Pedido> TYPE = new Type<>(id("moradia_pedido"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Pedido> CODEC = StreamCodec.of((b, p) -> b.writeVarInt(p.acao).writeLong(p.alvo).writeUtf(p.outro, 64), b -> new Pedido(b.readVarInt(), b.readLong(), b.readUtf(64)));

		@Override
		public Type<Pedido> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		PayloadRegistrar r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("moradia-1");
		r.playToClient(Tela.TYPE, Tela.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.tela(msg)));
		r.playToServer(Pedido.TYPE, Pedido.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer p)
				tratar(p, msg);
		}));
	}

	private static final class Cliente {
		static void tela(Tela t) {
			net.mcreator.modespiritismominecraft.espiritismo.moradia.client.TelaMoradia.receber(t);
		}
	}

	private static void mandar(ServerPlayer p, Tela t) {
		if (p.connection != null && p.connection.hasChannel(t)) // jogador de teste não tem tela
			PacketDistributor.sendToPlayer(p, t);
	}

	private static CompoundTag ficha(ServerPlayer p, Imovel i) {
		CompoundTag t = new CompoundTag();
		t.putLong("chave", i.chave());
		t.putInt("tipo", i.tipo().ordinal());
		t.putString("endereco", i.endereco());
		t.putString("cidade", i.cidade());
		t.putInt("preco", Moradia.precoPara(p, i));
		t.putInt("aluguel", i.aluguel());
		t.putInt("area", i.area());
		t.putInt("dist", (int) Math.sqrt(p.blockPosition().distSqr(i.entrada())));
		List<Integer> c = new ArrayList<>();
		for (BoundingBox b : i.dentro())
			c.addAll(List.of(b.minX(), b.minZ(), b.maxX(), b.maxZ()));
		t.putIntArray("caixas", c.stream().mapToInt(x -> x).toArray());
		t.putIntArray("portas", i.portas().stream().flatMapToInt(q -> java.util.stream.IntStream.of(q.getX(), q.getZ())).toArray());
		t.putInt("frente", i.frente().get2DDataValue());
		return t;
	}

	/** Lista o que está livre, do mais perto ao mais longe; {@code placa} mostra primeiro o prédio daquela placa. */
	static void imobiliaria(ServerPlayer p, BlockPos placa) {
		mandar(p, new Tela(false, true, lista(p, placa, "")));
	}

	/** Só lojas e salas: para quem procura um ponto. */
	public static void pontos(ServerPlayer p) {
		mandar(p, new Tela(false, true, lista(p, null, "", 2)));
	}

	static CompoundTag lista(ServerPlayer p, BlockPos placa, String resposta) {
		return lista(p, placa, resposta, 0);
	}

	/** @param filtro 0 = tudo, 1 = moradias, 2 = pontos de comércio */
	static CompoundTag lista(ServerPlayer p, BlockPos placa, String resposta, int filtro) {
		ServerLevel l = Moradia.terra(p);
		Cartorio c = Cartorio.de(l.getServer());
		BlockPos de = placa == null ? p.blockPosition() : placa;
		ListTag r = new ListTag();
		if (p.level() == l)
			Imoveis.daCidade(l, de).stream().filter(i -> {
				Posse o = c.posses.get(i.chave());
				return (filtro == 0 || i.comercial() == (filtro == 2)) && (o == null || o.aluguel && o.dono.equals(p.getUUID()));
			}).sorted(Comparator.comparingDouble(i -> (i.placa().equals(placa) ? 0 : 1e9) + i.entrada().distSqr(de))).limit(NA_LISTA).forEach(i -> r.add(ficha(p, i)));
		CompoundTag t = new CompoundTag();
		t.put("lista", r);
		t.putString("resposta", resposta);
		t.putInt("filtro", filtro);
		t.putBoolean("tenho", !c.de(p.getUUID()).isEmpty());
		return t;
	}

	/** A tela da casa. {@code chave} 0 = a em que a pessoa está, ou a primeira. */
	static void lar(ServerPlayer p, long chave, String resposta, boolean abrir) {
		CompoundTag t = casa(p, chave, resposta);
		if (t == null)
			imobiliaria(p, null);
		else
			mandar(p, new Tela(true, abrir, t));
	}

	static CompoundTag casa(ServerPlayer p, long chave, String resposta) {
		ServerLevel l = Moradia.terra(p);
		List<Posse> minhas = Cartorio.de(l.getServer()).de(p.getUUID()).stream().filter(o -> o.imovel(l) != null).toList();
		if (minhas.isEmpty())
			return null;
		Posse aqui = p.level() == l ? Moradia.posseEm(l, p.blockPosition()) : null;
		Posse o = Moradia.minha(p, chave);
		if (o == null || o.imovel(l) == null)
			o = minhas.contains(aqui) ? aqui : minhas.get(0);
		Imovel i = o.imovel(l);
		CompoundTag t = ficha(p, i);
		ListTag todas = new ListTag();
		for (Posse x : minhas) {
			CompoundTag k = new CompoundTag();
			k.putLong("chave", x.chave);
			k.putString("nome", x.imovel(l).tipo().nome);
			todas.add(k);
		}
		int hoje = Cidades.dia(l);
		t.put("minhas", todas);
		t.putBoolean("alugado", o.aluguel);
		t.putBoolean("trancada", o.trancada);
		t.putBoolean("cedida", o.cedida != 0);
		t.putString("ocupante", o.cedida == 0 ? "" : Pessoa.de(o.cedida).nomeCompleto());
		t.putInt("renda", Moradia.renda(o));
		t.putInt("revenda", Moradia.revenda(o));
		t.putInt("semanal", o.semanal);
		t.putInt("vence", o.vence - hoje);
		t.putInt("devido", o.devido);
		t.putInt("parcelas", o.parcelas);
		t.putBoolean("aqui", o == aqui);
		t.putString("loja", net.mcreator.modespiritismominecraft.espiritismo.lojapropria.LojaPropria.nome(l, o.chave));
		if (o == aqui && i.moradia()) {
			Decoracao d = Decoracao.ler(l, i);
			t.putInt("conforto", d.conforto());
			t.putString("sugestao", d.sugestao());
		}
		ListTag amigos = new ListTag();
		for (Pessoa q : Visitas.amigos(p)) {
			CompoundTag k = new CompoundTag();
			k.putString("id", Long.toString(q.id()));
			k.putString("nome", q.nomeCompleto());
			k.putInt("confianca", p.getData(RegistroConvivio.VINCULOS).de(q.id()).confianca());
			amigos.add(k);
		}
		t.put("amigos", amigos);
		ListTag jogadores = new ListTag();
		for (ServerPlayer q : l.getServer().getPlayerList().getPlayers())
			if (q != p && !o.convidados.containsKey(q.getUUID()))
				jogadores.add(jogador(q.getUUID(), q.getName().getString(), false));
		o.convidados.forEach((u, n) -> jogadores.add(jogador(u, n, true)));
		t.put("jogadores", jogadores);
		t.putString("resposta", resposta);
		return t;
	}

	private static CompoundTag jogador(UUID u, String nome, boolean entra) {
		CompoundTag k = new CompoundTag();
		k.putString("id", u.toString());
		k.putString("nome", nome);
		k.putBoolean("entra", entra);
		return k;
	}

	static void tratar(ServerPlayer p, Pedido m) {
		if (!p.isAlive())
			return;
		ServerLevel l = Moradia.terra(p);
		Posse o = Moradia.minha(p, m.alvo);
		switch (m.acao) {
			case COMPRAR, ALUGAR -> {
				Imovel i = p.level() == l ? Imoveis.porChave(l, m.alvo) : null;
				String erro = i == null ? "Este imóvel não está mais disponível." : Moradia.fechar(p, i, m.acao == ALUGAR);
				if (erro == null) {
					Gps.ir(p, i.calcada().getX(), i.calcada().getZ());
					lar(p, m.alvo, "É seu! A chave está com você e o GPS mostra o caminho.", true);
				} else
					mandar(p, new Tela(false, false, lista(p, null, erro)));
			}
			case ROTA -> {
				Imovel i = p.level() == l ? Imoveis.porChave(l, m.alvo) : null;
				if (i != null)
					Gps.ir(p, i.calcada().getX(), i.calcada().getZ());
			}
			case PROCURAR -> mandar(p, new Tela(false, true, lista(p, null, "", Math.clamp(numero(m.outro), 0, 2))));
			case VER -> lar(p, m.alvo, "", true);
			case MOVEIS -> Comercio.abrir(p, Loja.MOVEIS, p.blockPosition());
			default -> {
				if (o == null)
					return;
				String r = "";
				switch (m.acao) {
					case TRANCAR -> Moradia.trancar(p, o);
					case DEVOLVER -> {
						int v = Moradia.revenda(o);
						String erro = Moradia.devolver(p, o);
						if (erro == null) {
							mandar(p, new Tela(false, true, lista(p, null, v > 0 ? "Vendido por " + v + " vinténs. Seus móveis foram com você." : "Chaves entregues. Seus móveis foram com você.")));
							return;
						}
						r = erro;
					}
					case ACERTO -> r = o.aluguel ? Moradia.acertar(p, o, m.outro.isEmpty() ? -1 : m.outro.charAt(0) - '0') : "";
					case LOJA -> {
						net.mcreator.modespiritismominecraft.espiritismo.lojapropria.LojaPropria.abrirTela(p, o);
						return;
					}
					case CEDER -> r = o.aluguel || o.imovel(l).tipo() != Imovel.Tipo.SALA ? "" : Moradia.ceder(p, o);
					case CONVIDAR -> r = Visitas.convidar(p, numero(m.outro));
					case CHAVE_AMIGO -> {
						for (ServerPlayer q : l.getServer().getPlayerList().getPlayers())
							if (q != p && q.getUUID().toString().equals(m.outro) && !o.convidados.containsKey(q.getUUID())) {
								o.convidados.put(q.getUUID(), q.getName().getString());
								lar(p, m.alvo, q.getName().getString() + " agora entra sem bater.", false);
								return;
							}
						o.convidados.keySet().removeIf(u -> u.toString().equals(m.outro));
					}
					default -> {
						return;
					}
				}
				lar(p, m.alvo, r, false);
			}
		}
	}

	private static long numero(String s) {
		try {
			return Long.parseLong(s);
		} catch (NumberFormatException e) {
			return 0;
		}
	}
}
