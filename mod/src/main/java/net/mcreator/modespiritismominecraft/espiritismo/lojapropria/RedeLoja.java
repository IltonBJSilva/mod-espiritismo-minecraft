package net.mcreator.modespiritismominecraft.espiritismo.lojapropria;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Gps;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Cartorio;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Cartorio.Posse;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Imovel;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Moradia;

import java.util.List;

/** As telas da loja: a de abrir o negócio, a de quem é dono e a de quem compra. O servidor confere tudo de novo a cada pedido. */
@EventBusSubscriber
public final class RedeLoja {
	public static final int NOVA = 0, DONO = 1, FREGUESIA = 2;
	public static final int VER = 0, CRIAR = 1, ABRIR = 2, ABASTECER = 3, RETIRAR = 4, PRECO = 5, ENCOMENDAR = 6, SACAR = 7, DEPOSITAR = 8, CONTRATAR = 9, DISPENSAR = 10, SALARIO = 11, FOLGA = 12, ACERTAR = 13, MUDAR = 14, ENCERRAR = 15,
			COMPRAR = 16, ROTA = 17;

	private RedeLoja() {
	}

	private static Identifier id(String p) {
		return Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, p);
	}

	public record Tela(int modo, boolean abrir, CompoundTag dados) implements CustomPacketPayload {
		public static final Type<Tela> TYPE = new Type<>(id("loja_propria_tela"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Tela> CODEC = StreamCodec.of((b, t) -> b.writeVarInt(t.modo).writeBoolean(t.abrir).writeNbt(t.dados), b -> new Tela(b.readVarInt(), b.readBoolean(), b.readNbt()));

		@Override
		public Type<Tela> type() {
			return TYPE;
		}
	}

	/** {@code alvo}: chave do ponto; {@code a}, {@code b}, {@code c}: números da ação; {@code quem}: pessoa da equipe. */
	public record Pedido(int acao, long alvo, int a, int b, int c, long quem, String texto) implements CustomPacketPayload {
		public static final Type<Pedido> TYPE = new Type<>(id("loja_propria_pedido"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Pedido> CODEC = StreamCodec.of(
				(b, p) -> b.writeVarInt(p.acao).writeLong(p.alvo).writeVarInt(p.a).writeVarInt(p.b).writeVarInt(p.c).writeLong(p.quem).writeUtf(p.texto, 48),
				b -> new Pedido(b.readVarInt(), b.readLong(), b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readLong(), b.readUtf(48)));

		@Override
		public Type<Pedido> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registrar(RegisterPayloadHandlersEvent event) {
		var r = event.registrar(ModEspiritismoMinecraftMod.MODID).versioned("lojapropria-1");
		r.playToClient(Tela.TYPE, Tela.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> Cliente.tela(msg)));
		r.playToServer(Pedido.TYPE, Pedido.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
			if (ctx.player() instanceof ServerPlayer p)
				tratar(p, msg);
		}));
	}

	private static final class Cliente {
		static void tela(Tela t) {
			net.mcreator.modespiritismominecraft.espiritismo.lojapropria.client.TelaMinhaLoja.receber(t);
		}
	}

	private static void mandar(ServerPlayer p, Tela t) {
		if (p.connection != null && p.connection.hasChannel(t)) // jogador de teste não tem tela
			PacketDistributor.sendToPlayer(p, t);
	}

	// ================================================================ O que cada tela mostra

	static void nova(ServerPlayer p, Posse o, String resposta) {
		Imovel i = o.imovel(Moradia.terra(p));
		CompoundTag t = new CompoundTag();
		t.putLong("chave", o.chave);
		t.putString("endereco", i.endereco());
		t.putString("resposta", resposta);
		t.putBoolean("montada", Livro.de(p.level().getServer()).montadas.contains(o.chave));
		mandar(p, new Tela(NOVA, true, t));
	}

	static void dono(ServerPlayer p, LojaDona o, String resposta, boolean abrir) {
		mandar(p, new Tela(DONO, abrir, ficha(p, o, resposta)));
	}

	static void freguesia(ServerPlayer p, LojaDona o, String resposta, boolean abrir) {
		CompoundTag t = new CompoundTag();
		t.putLong("chave", o.chave);
		t.putString("nome", o.nome);
		t.putString("de", o.nomeDono);
		t.putInt("ramo", o.ramo.ordinal());
		t.putInt("carteira", Carteira.saldo(p));
		t.putString("resposta", resposta);
		t.put("produtos", produtos(o, o.naPrateleira()));
		mandar(p, new Tela(FREGUESIA, abrir, t));
	}

	private static ListTag produtos(LojaDona o, List<LojaDona.Produto> l) {
		ListTag r = new ListTag();
		for (LojaDona.Produto x : l) {
			Ramo.Artigo a = o.artigo(x);
			CompoundTag k = new CompoundTag();
			k.putString("item", x.item.toString());
			k.putIntArray("n", new int[]{x.id, x.quantos, x.preco, a == null ? 0 : a.justo(), a == null ? 1 : a.porcao(), a == null ? 0 : (int) Math.round(100 * Conta.chance(x.preco, a.justo(), o.confianca, 0, 0))});
			r.add(k);
		}
		return r;
	}

	private static CompoundTag gente(ServerPlayer p, Pessoa q, int... n) {
		CompoundTag k = new CompoundTag();
		k.putLong("id", q.id());
		k.putString("nome", q.nomeCompleto());
		k.putString("faz", q.trabalho());
		k.putString("visual", q.visual());
		k.putInt("amizade", p.getData(RegistroConvivio.VINCULOS).de(q.id()).confianca());
		k.putIntArray("n", n);
		return k;
	}

	static CompoundTag ficha(ServerPlayer p, LojaDona o, String resposta) {
		CompoundTag t = new CompoundTag();
		Posse x = Cartorio.de(p.level().getServer()).posses.get(o.chave);
		Imovel i = x == null ? null : x.imovel(Moradia.terra(p));
		t.putLong("chave", o.chave);
		t.putString("nome", o.nome);
		t.putString("endereco", i == null ? "" : i.endereco());
		t.putInt("ramo", o.ramo.ordinal());
		t.putBoolean("aberta", o.aberta);
		t.putBoolean("aqui", LojaPropria.noLugar(p, o.chave));
		t.putInt("carteira", Carteira.saldo(p));
		t.putInt("caixa", o.caixa);
		t.putInt("confianca", o.confianca);
		t.putInt("movimento", Conta.demanda(o, o.dia));
		t.putInt("entraram", o.entraram);
		t.putInt("sozinha", (int) Math.min(100, Math.round(100 * Conta.equipe(o, o.dia))));
		t.putString("dizem", Atendimento.dizem(o));
		t.putString("resposta", resposta);
		t.put("produtos", produtos(o, o.produtos));
		ListTag l = new ListTag();
		for (int v = 0; v < 36; v++) {
			ItemStack s = p.getInventory().getItem(v);
			Ramo.Artigo a = o.ramo.aceita(s);
			if (a == null)
				continue;
			CompoundTag k = new CompoundTag();
			k.putString("item", a.id().toString());
			k.putIntArray("n", new int[]{v, s.getCount()});
			l.add(k);
		}
		t.put("mochila", l);
		int[] vem = new int[o.ramo.artigos.size()], tem = new int[vem.length];
		for (int k = 0; k < vem.length; k++) {
			Identifier item = o.ramo.artigos.get(k).id();
			vem[k] = o.encomendas.stream().filter(e -> e.item().equals(item)).mapToInt(LojaDona.Encomenda::quantos).sum();
			tem[k] = o.produto(item) == null ? 0 : o.produto(item).quantos;
		}
		t.putIntArray("vem", vem);
		t.putIntArray("tem", tem);
		l = new ListTag();
		for (LojaDona.Empregado e : o.equipe)
			l.add(gente(p, Pessoa.de(e.id), e.pede, e.salario, e.animo, e.devido, e.folga ? 1 : 0, e.descansa(o.dia) ? 1 : 0));
		t.put("equipe", l);
		l = new ListTag();
		if (o.equipe.size() < LojaDona.EQUIPE)
			for (Pessoa q : LojaPropria.candidatos(p, o))
				l.add(gente(p, q, LojaPropria.pede(q.id())));
		t.put("candidatos", l);
		l = new ListTag();
		for (LojaDona.Fiado f : o.fiados)
			l.add(StringTag.valueOf(Pessoa.de(f.quem()).nomeCompleto() + " deve " + f.valor() + ", " + dias(f.volta() - o.dia)));
		for (LojaDona.Especial e : o.especiais)
			l.add(StringTag.valueOf(Pessoa.de(e.quem()).nomeCompleto() + " espera " + e.quantos() + " × " + Conta.nome(e.item()) + " (" + e.paga() + "), até " + dias(e.ate() - o.dia)));
		t.put("caderno", l);
		l = new ListTag();
		for (LojaDona.Pagina g : o.livro) {
			CompoundTag k = new CompoundTag();
			k.putIntArray("n", new int[]{g.dia, g.vendas, g.compras, g.salarios, g.outros, g.itens, g.fregueses});
			l.add(k);
		}
		t.put("livro", l);
		l = new ListTag();
		for (String s : o.recados)
			l.add(StringTag.valueOf(s));
		t.put("recados", l);
		l = new ListTag();
		for (LojaDona y : Livro.de(p.level().getServer()).de(p.getUUID())) {
			CompoundTag k = new CompoundTag();
			k.putLong("chave", y.chave);
			k.putString("nome", y.nome);
			l.add(k);
		}
		t.put("minhas", l);
		return t;
	}

	private static String dias(int n) {
		return n <= 0 ? "hoje" : n == 1 ? "amanhã" : "daqui a " + n + " dias";
	}

	// ================================================================ Pedidos

	static void tratar(ServerPlayer p, Pedido m) {
		if (!p.isAlive() || !Estados.encarnado(p))
			return;
		if (m.acao == CRIAR) {
			Posse x = Cartorio.de(p.level().getServer()).posses.get(m.alvo);
			String r = LojaPropria.criar(p, m.alvo, m.texto, Ramo.de(m.a), m.b != 0);
			if (r == null)
				dono(p, LojaPropria.minha(p, m.alvo), "Bem-vinda ao bairro, " + LojaPropria.nome(p.level(), m.alvo) + "!", true);
			else if (x != null && x.dono.equals(p.getUUID()) && x.imovel(Moradia.terra(p)) != null)
				nova(p, x, r);
			return;
		}
		LojaDona o = LojaPropria.minha(p, m.alvo);
		if (o == null) { // não é de quem pediu: só pode comprar
			LojaDona x = LojaPropria.loja(p.level(), m.alvo);
			if (x == null || m.acao != COMPRAR && m.acao != VER || !LojaPropria.noLugar(p, m.alvo))
				return;
			freguesia(p, x, m.acao == COMPRAR ? LojaPropria.comprar(p, x, m.a, m.b, m.c) : "", false);
			return;
		}
		String r = switch (m.acao) {
			case ABRIR -> LojaPropria.abrirFechar(p, o);
			case ABASTECER -> LojaPropria.abastecer(p, o, m.a, m.b);
			case RETIRAR -> LojaPropria.retirar(p, o, m.a, m.b);
			case PRECO -> LojaPropria.preco(o, m.a, m.b);
			case ENCOMENDAR -> LojaPropria.encomendar(p, o, m.a, m.b);
			case SACAR -> LojaPropria.sacar(p, o, m.a);
			case DEPOSITAR -> LojaPropria.depositar(p, o, m.a);
			case CONTRATAR -> LojaPropria.contratar(p, o, m.quem);
			case DISPENSAR -> LojaPropria.dispensar(p, o, m.quem);
			case SALARIO -> LojaPropria.salario(o, m.quem, m.a);
			case FOLGA -> LojaPropria.folga(o, m.quem);
			case ACERTAR -> LojaPropria.acertar(p, o);
			case MUDAR -> LojaPropria.mudar(p, o, m.texto, Ramo.de(m.a));
			default -> "";
		};
		if (m.acao == ENCERRAR) {
			if (LojaPropria.noLugar(p, o.chave)) {
				LojaPropria.fechar(p, o.chave);
				LojaPropria.avisar(p, "Negócio encerrado. O ponto continua seu.", net.minecraft.ChatFormatting.GOLD);
				nova(p, Cartorio.de(p.level().getServer()).posses.get(o.chave), "Tudo o que era da loja voltou para você.");
				return;
			}
			r = "Vá até a loja para encerrar o negócio.";
		} else if (m.acao == ROTA) {
			Imovel i = Cartorio.de(p.level().getServer()).posses.get(o.chave).imovel(Moradia.terra(p));
			if (i != null)
				Gps.ir(p, i.calcada().getX(), i.calcada().getZ());
			return;
		}
		dono(p, o, r, false);
	}
}
