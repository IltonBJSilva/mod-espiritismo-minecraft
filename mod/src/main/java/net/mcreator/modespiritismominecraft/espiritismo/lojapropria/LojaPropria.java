package net.mcreator.modespiritismominecraft.espiritismo.lojapropria;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.RegistroComercio;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Cartorio;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Cartorio.Posse;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Imovel;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Moradia;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * A loja do jogador, do lado do servidor. Toda mudança de dinheiro ou mercadoria confere tudo antes e só então mexe, de uma vez:
 * o que sai de um lado entra do outro. Cada operação devolve o recado para a tela.
 */
@EventBusSubscriber
public final class LojaPropria {
	public static final int LETRAS = 28;

	private LojaPropria() {
	}

	// ================================================================ Para as outras áreas

	public static LojaDona loja(Level l, long chave) {
		return l.getServer() == null ? null : Livro.de(l.getServer()).lojas.get(chave);
	}

	public static boolean tem(Level l, long chave) {
		return loja(l, chave) != null;
	}

	public static boolean aberta(Level l, long chave) {
		LojaDona o = loja(l, chave);
		return o != null && o.aberta;
	}

	/** Nome da loja que funciona neste imóvel, ou vazio. */
	public static String nome(Level l, long chave) {
		LojaDona o = loja(l, chave);
		return o == null ? "" : o.nome;
	}

	static void avisar(ServerPlayer p, String t, ChatFormatting cor) {
		p.sendOverlayMessage(net.minecraft.network.chat.Component.literal(t).withStyle(cor));
	}

	static void som(ServerPlayer p, float tom) {
		p.level().playSound(null, p.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 0.5F, tom);
	}

	private static Posse posse(ServerPlayer p, long chave) {
		Posse o = Cartorio.de(p.level().getServer()).posses.get(chave);
		return o != null && o.dono.equals(p.getUUID()) ? o : null;
	}

	/** A loja desta chave, se for mesmo desta pessoa. */
	static LojaDona minha(ServerPlayer p, long chave) {
		LojaDona o = loja(p.level(), chave);
		return o != null && o.dono.equals(p.getUUID()) ? o : null;
	}

	/** A pessoa está dentro da loja ou à porta? */
	static boolean noLugar(ServerPlayer p, long chave) {
		if (p.level().dimension() != Level.OVERWORLD || !p.isAlive() || !Estados.encarnado(p))
			return false;
		Posse o = Cartorio.de(p.level().getServer()).posses.get(chave);
		Imovel i = o == null ? null : o.imovel(p.level());
		return i != null && (i.contem(p.blockPosition()) || p.blockPosition().distSqr(i.entrada()) <= 36);
	}

	private static final String VA = "Vá até a loja para mexer nisso.";

	// ================================================================ Abrir, mudar e encerrar o negócio

	/** Nome sem códigos de cor nem espaços sobrando; vazio se não sobrou nada. */
	static String limpar(String s) {
		StringBuilder b = new StringBuilder();
		s.codePoints().filter(c -> c != 0x00A7 && !Character.isISOControl(c)).forEach(b::appendCodePoint);
		String r = b.toString().strip().replaceAll("\\s+", " ");
		return r.length() > LETRAS ? r.substring(0, LETRAS).strip() : r;
	}

	/** Abre um negócio no ponto que a pessoa já tem. Devolve o motivo se não der, ou null. */
	static String criar(ServerPlayer p, long chave, String nome, Ramo ramo, boolean mobiliar) {
		ServerLevel l = Moradia.terra(p);
		Posse o = posse(p, chave);
		Imovel i = o == null ? null : o.imovel(l);
		nome = limpar(nome);
		if (i == null || !i.comercial())
			return "Primeiro, compre ou alugue um ponto.";
		if (o.cedida != 0)
			return "Peça a sala de volta antes de abrir a loja.";
		if (tem(l, chave))
			return "Já existe uma loja aqui.";
		if (nome.isEmpty())
			return "Falta dar um nome à loja.";
		if (!noLugar(p, chave))
			return VA;
		int ponto = i.tipo() == Imovel.Tipo.SALA ? 7 : i.andar() > 0 ? 9 : 12;
		LojaDona n = new LojaDona(chave, p.getUUID(), p.getName().getString(), nome, ramo, Cidades.dia(l), ponto);
		n.recado("A loja nasceu. Encha as prateleiras e abra as portas!");
		Livro v = Livro.de(l.getServer());
		v.lojas.put(chave, n);
		Moradia.retratar(l, o);
		if (mobiliar && !v.montadas.contains(chave) && Arrumacao.montar(l, i))
			v.montadas.add(chave);
		Arrumacao.placa(l, n, i);
		p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5F, 1.3F);
		return null;
	}

	static String mudar(ServerPlayer p, LojaDona o, String nome, Ramo ramo) {
		nome = limpar(nome);
		if (nome.isEmpty())
			return "Falta dar um nome à loja.";
		if (ramo != o.ramo) {
			for (LojaDona.Produto x : o.produtos)
				if (x.quantos > 0 && ramo.artigo(x.item) == null)
					return "Antes de mudar de ramo, retire do estoque: " + Conta.nome(x.item) + ".";
			if (o.encomendas.stream().anyMatch(e -> ramo.artigo(e.item()) == null) || o.especiais.stream().anyMatch(e -> ramo.artigo(e.item()) == null))
				return "Espere as encomendas deste ramo chegarem antes de mudar.";
			o.ramo = ramo;
			o.arrumarLista();
		}
		o.nome = nome;
		o.versao++;
		return "Pronto: " + nome + ", " + ramo.nome.toLowerCase(java.util.Locale.ROOT) + ".";
	}

	/** O imóvel vai ser entregue: a loja acaba junto e nada se perde. */
	public static void encerrar(ServerPlayer p, long chave) {
		fechar(p, chave);
		Livro.de(p.level().getServer()).montadas.remove(chave);
	}

	/** Encerra só o negócio: mercadoria, encomendas pagas, gaveta e fiados voltam para quem é dono. */
	static boolean fechar(ServerPlayer p, long chave) {
		LojaDona o = minha(p, chave);
		if (o == null)
			return false;
		ServerLevel l = Moradia.terra(p);
		Livro v = Livro.de(l.getServer());
		v.lojas.remove(chave); // primeiro sai do livro: ninguém mais compra dela
		Fregueses.parar(chave);
		int deve = 0;
		for (LojaDona.Empregado e : o.equipe)
			deve += e.devido;
		int gaveta = o.caixa;
		o.caixa = 0;
		for (LojaDona.Fiado f : o.fiados)
			gaveta += f.valor();
		o.fiados.clear();
		Carteira.guardar(p, gaveta);
		if (deve > 0)
			Carteira.cobrar(p, deve);
		for (LojaDona.Produto x : o.produtos) {
			v.guardar(p.getUUID(), x.item, x.quantos);
			x.quantos = 0;
		}
		for (LojaDona.Encomenda e : o.encomendas)
			v.guardar(p.getUUID(), e.item(), e.quantos());
		o.encomendas.clear();
		entregar(p);
		Posse x = posse(p, chave);
		if (x != null && x.imovel(l) != null) {
			Arrumacao.placaDeAntes(l, o, x.imovel(l));
			Arrumacao.mostrar(l, x.imovel(l), List.of());
		}
		return true;
	}

	/** Põe na mochila o que couber; devolve o que sobrou. */
	static int dar(ServerPlayer p, Identifier item, int n) {
		var i = BuiltInRegistries.ITEM.getValue(item);
		while (n > 0) {
			ItemStack s = new ItemStack(i);
			int m = Math.min(n, s.getMaxStackSize());
			s.setCount(m);
			p.getInventory().add(s);
			n -= m - s.getCount();
			if (!s.isEmpty())
				break;
		}
		return n;
	}

	/** Entrega o que estava guardado para esta pessoa, até onde a mochila deixar. */
	static void entregar(ServerPlayer p) {
		Livro v = Livro.de(p.level().getServer());
		Map<Identifier, Integer> m = v.guardados.get(p.getUUID());
		if (m == null)
			return;
		for (Identifier i : List.copyOf(m.keySet())) {
			int sobra = dar(p, i, m.get(i));
			if (sobra > 0)
				m.put(i, sobra);
			else
				m.remove(i);
		}
		if (m.isEmpty())
			v.guardados.remove(p.getUUID());
		else if (p.tickCount % 600 < 100)
			avisar(p, "Há mercadoria da sua antiga loja guardada: abra espaço na mochila", ChatFormatting.YELLOW);
	}

	static String abrirFechar(ServerPlayer p, LojaDona o) {
		if (o.aberta) {
			o.aberta = false;
			o.versao++;
			return "Loja fechada. Até amanhã!";
		}
		if (o.equipe.stream().anyMatch(e -> e.devido > 0))
			return "Antes, acerte com a equipe o que ficou para trás.";
		if (o.naPrateleira().isEmpty())
			return "As prateleiras estão vazias: ponha mercadoria primeiro.";
		if (!noLugar(p, o.chave))
			return VA;
		Imovel i = posse(p, o.chave).imovel(p.level());
		if (Arrumacao.caixa(p.level(), i) == null)
			return "Falta uma caixa registradora dentro da loja.";
		o.aberta = true;
		o.versao++;
		return "Portas abertas! Bom trabalho.";
	}

	// ================================================================ Estoque

	/** Passa mercadoria da mochila (espaço {@code vaga}) para o estoque. */
	static String abastecer(ServerPlayer p, LojaDona o, int vaga, int quantos) {
		if (!noLugar(p, o.chave))
			return VA;
		if (vaga < 0 || vaga >= 36)
			return "";
		ItemStack s = p.getInventory().getItem(vaga);
		Ramo.Artigo a = o.ramo.aceita(s);
		if (a == null)
			return s.isEmpty() ? "" : "Este ramo só trabalha com peças novas da sua lista.";
		int n = Math.min(Math.clamp(quantos, 1, UM_MONTE), Math.min(s.getCount(), o.cabe(a.id())));
		int m = o.guardar(a.id(), n);
		if (m == 0)
			return "Não cabe mais no estoque.";
		s.shrink(m);
		p.getInventory().setChanged();
		return m + " × " + Conta.nome(a.id()) + " no estoque.";
	}

	private static final int UM_MONTE = 64;

	/** Leva do estoque para a mochila. */
	static String retirar(ServerPlayer p, LojaDona o, int id, int quantos) {
		LojaDona.Produto x = o.produto(id);
		if (x == null)
			return "";
		if (!noLugar(p, o.chave))
			return VA;
		int n = o.tirar(x, Math.clamp(quantos, 1, LojaDona.UNIDADES)), sobra = dar(p, x.item, n);
		x.quantos += sobra; // o que não coube na mochila nunca saiu
		if (x.quantos == 0)
			o.produtos.remove(x);
		return n == sobra ? "A mochila está cheia." : (n - sobra) + " × " + Conta.nome(x.item) + " na mochila.";
	}

	static String preco(LojaDona o, int id, int novo) {
		LojaDona.Produto x = o.produto(id);
		if (x != null)
			x.preco = Math.clamp(novo, 1, LojaDona.PRECO);
		return "";
	}

	/** Pede ao fornecedor: paga agora (primeiro com a gaveta), chega na manhã seguinte. */
	static String encomendar(ServerPlayer p, LojaDona o, int artigo, int porcoes) {
		if (artigo < 0 || artigo >= o.ramo.artigos.size() || !Estados.encarnado(p))
			return "";
		Ramo.Artigo a = o.ramo.artigos.get(artigo);
		int n = Math.clamp(porcoes, 1, 16), unidades = n * a.porcao(), custo = n * a.custo();
		if (o.encomendas.size() >= LojaDona.ENCOMENDAS)
			return "O fornecedor já tem muitos pedidos seus. Espere a entrega.";
		if (o.cabe(a.id()) < unidades)
			return "Não vai caber no estoque.";
		if ((long) o.caixa + Carteira.saldo(p) < custo)
			return "Faltam " + Carteira.nome(custo - o.caixa - Carteira.saldo(p)) + " para este pedido.";
		int gaveta = Math.min(o.caixa, custo);
		if (!Carteira.pagar(p, custo - gaveta))
			return "Faltou dinheiro.";
		o.gasta(gaveta);
		o.hoje().compras += custo;
		o.encomendas.add(new LojaDona.Encomenda(a.id(), unidades, o.dia + 1));
		return "Pedido feito: " + unidades + " × " + Conta.nome(a.id()) + ". Chega amanhã cedo.";
	}

	// ================================================================ Dinheiro

	static String sacar(ServerPlayer p, LojaDona o, int v) {
		if (!noLugar(p, o.chave))
			return VA;
		v = Math.min(Math.min(v, o.caixa), Carteira.MAXIMO - Carteira.saldo(p));
		if (v <= 0 || !o.gasta(v))
			return "A gaveta está vazia.";
		Carteira.receber(p, v, "Da sua loja");
		return Carteira.nome(v) + " para a sua carteira.";
	}

	static String depositar(ServerPlayer p, LojaDona o, int v) {
		if (!noLugar(p, o.chave))
			return VA;
		v = Math.min(Math.min(v, Carteira.saldo(p)), Carteira.MAXIMO - o.caixa);
		if (v <= 0 || !Carteira.pagar(p, v))
			return "Falta dinheiro na carteira.";
		o.entra(v);
		som(p, 1.1F);
		return Carteira.nome(v) + " na gaveta.";
	}

	/** Outra pessoa compra na loja. {@code visto}: o preço que a tela dela mostrava. */
	static String comprar(ServerPlayer p, LojaDona o, int id, int porcoes, int visto) {
		if (!noLugar(p, o.chave))
			return "Chegue mais perto da loja.";
		if (!o.aberta)
			return "A loja está fechada.";
		if (o.dono.equals(p.getUUID()))
			return "";
		LojaDona.Produto x = o.produto(id);
		Ramo.Artigo a = x == null ? null : o.artigo(x);
		int n = Math.clamp(porcoes, 1, 16);
		if (a == null || x.quantos < n * a.porcao())
			return "Não há tanto assim na prateleira.";
		if (x.preco != visto)
			return "O preço mudou agora há pouco. Confira antes de levar.";
		int valor = n * x.preco;
		if ((long) o.caixa + valor > Carteira.MAXIMO || !Carteira.pagar(p, valor))
			return "Faltam " + Carteira.nome(Math.max(1, valor - Carteira.saldo(p))) + ".";
		if (!o.vender(id, n, valor)) { // já conferido; se algo mudou, desfaz
			Carteira.guardar(p, valor);
			return "Não há tanto assim na prateleira.";
		}
		o.hoje().fregueses++;
		int sobra = dar(p, x.item, n * a.porcao());
		if (sobra > 0) // mochila cheia: fica guardado no nome de quem comprou
			Livro.de(p.level().getServer()).guardar(p.getUUID(), x.item, sobra);
		som(p, 1.2F);
		return "Obrigado pela preferência!";
	}

	// ================================================================ Equipe

	/** Quem aceitaria trabalhar aqui: gente em quem você confia e alguns moradores, trocados a cada três dias. */
	static List<Pessoa> candidatos(ServerPlayer p, LojaDona o) {
		ServerLevel l = Moradia.terra(p);
		List<Long> r = new ArrayList<>();
		var v = p.getData(RegistroConvivio.VINCULOS);
		v.amigos(15).stream().limit(4).forEach(r::add);
		RandomSource s = RandomSource.create(o.chave ^ Math.floorDiv(o.dia, 3) * 7919L);
		for (int k = 0; k < 12 && r.size() < 6; k++) {
			long id = Cidades.sortear(l, BlockPos.of(o.chave).getCenter(), s, r::contains).id();
			if (!r.contains(id))
				r.add(id);
		}
		List<Long> ja = Livro.de(l.getServer()).lojas.values().stream().flatMap(x -> x.equipe.stream()).map(e -> e.id).toList();
		return r.stream().filter(id -> !ja.contains(id)).map(Pessoa::de).filter(q -> !q.crianca()).limit(6).toList();
	}

	/** O que esta pessoa acha justo receber por dia. */
	static int pede(long id) {
		return 8 + (int) Math.floorMod(id >>> 11, 6L);
	}

	static String contratar(ServerPlayer p, LojaDona o, long id) {
		if (o.equipe.size() >= LojaDona.EQUIPE)
			return "A equipe já está completa.";
		if (candidatos(p, o).stream().noneMatch(q -> q.id() == id))
			return "Essa pessoa já não está procurando trabalho.";
		LojaDona.Empregado e = new LojaDona.Empregado(id, pede(id));
		e.desde = o.dia;
		o.equipe.add(e);
		o.recado(Pessoa.de(id).nomeCompleto() + " entrou para a equipe.");
		Fregueses.parar(o.chave);
		return Pessoa.de(id).nome() + " começa hoje mesmo!";
	}

	private static LojaDona.Empregado empregado(LojaDona o, long id) {
		return o.equipe.stream().filter(e -> e.id == id).findFirst().orElse(null);
	}

	static String dispensar(ServerPlayer p, LojaDona o, long id) {
		LojaDona.Empregado e = empregado(o, id);
		if (e == null)
			return "";
		o.equipe.remove(e);
		int gaveta = Math.min(o.caixa, e.devido);
		o.gasta(gaveta);
		if (e.devido > gaveta)
			Carteira.cobrar(p, e.devido - gaveta);
		o.recado(Pessoa.de(id).nomeCompleto() + " saiu da equipe, com tudo acertado.");
		Fregueses.parar(o.chave);
		return "Contas acertadas com " + Pessoa.de(id).nome() + ". A porta fica aberta.";
	}

	static String salario(LojaDona o, long id, int d) {
		LojaDona.Empregado e = empregado(o, id);
		if (e != null)
			e.salario = Math.clamp(e.salario + Integer.signum(d), 4, 40);
		return "";
	}

	static String folga(LojaDona o, long id) {
		LojaDona.Empregado e = empregado(o, id);
		if (e == null)
			return "";
		e.folga = !e.folga;
		return e.folga ? Pessoa.de(id).nome() + " terá um dia de folga por semana." : Pessoa.de(id).nome() + " ficou sem folga. O cansaço vai aparecer.";
	}

	static String acertar(ServerPlayer p, LojaDona o) {
		int deve = o.equipe.stream().mapToInt(e -> e.devido).sum();
		if (deve == 0)
			return "Está tudo em dia.";
		if ((long) o.caixa + Carteira.saldo(p) < deve)
			return "Ainda faltam " + Carteira.nome(deve - o.caixa - Carteira.saldo(p)) + ". A equipe entende e espera.";
		int gaveta = Math.min(o.caixa, deve);
		if (!Carteira.pagar(p, deve - gaveta))
			return "";
		o.gasta(gaveta);
		o.hoje().salarios += deve;
		for (LojaDona.Empregado e : o.equipe)
			if (e.devido > 0) {
				e.devido = 0;
				e.animo = Math.min(100, e.animo + 12);
			}
		return "Tudo acertado. A equipe agradece a conversa franca.";
	}

	// ================================================================ Cliques

	/** Clique dentro de um imóvel com dono: na caixa ou na prateleira, abre a loja. Devolve true se já resolveu. */
	public static boolean clicar(ServerPlayer p, Posse o, BlockPos pos, BlockState s, InteractionHand mao) {
		boolean caixa = s.is(RegistroComercio.CAIXA_REGISTRADORA.get()), expositor = s.getBlock() instanceof ExpositorBlock;
		if (!caixa && !expositor || p.isSecondaryUseActive())
			return false;
		boolean dono = o.dono.equals(p.getUUID());
		Imovel i = o.imovel(p.level());
		if (!tem(p.level(), o.chave) && (!dono || !i.comercial()))
			return false;
		if (mao == InteractionHand.MAIN_HAND)
			if (dono)
				abrirTela(p, o);
			else
				visitar(p, loja(p.level(), o.chave));
		return true;
	}

	private static void visitar(ServerPlayer p, LojaDona o) {
		if (!Estados.encarnado(p))
			avisar(p, "Deste lado, dinheiro não compra nada: aqui vale o bem que se faz.", ChatFormatting.LIGHT_PURPLE);
		else if (o.aberta)
			RedeLoja.freguesia(p, o, "", true);
		else
			avisar(p, o.nome + " está fechada agora.", ChatFormatting.YELLOW);
	}

	/** A tela de quem é dono: cuidar da loja ou, se o ponto está vazio, abrir uma. */
	public static void abrirTela(ServerPlayer p, Posse o) {
		LojaDona x = minha(p, o.chave);
		if (!Estados.encarnado(p))
			avisar(p, "Deste lado, a loja fica para depois.", ChatFormatting.LIGHT_PURPLE);
		else if (x != null)
			RedeLoja.dono(p, x, "", true);
		else if (o.dono.equals(p.getUUID()) && o.imovel(Moradia.terra(p)) != null && o.imovel(Moradia.terra(p)).comercial())
			RedeLoja.nova(p, o, "");
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void naPlaca(PlayerInteractEvent.RightClickBlock e) {
		if (!(e.getEntity() instanceof ServerPlayer p) || p.level().dimension() != Level.OVERWORLD || p.isSecondaryUseActive())
			return;
		for (LojaDona o : Livro.de(p.level().getServer()).lojas.values()) {
			if (BlockPos.of(o.chave).distManhattan(e.getPos()) > 6)
				continue;
			Posse x = Cartorio.de(p.level().getServer()).posses.get(o.chave);
			Imovel i = x == null ? null : x.imovel(p.level());
			if (i == null || !e.getPos().equals(i.letreiro()))
				continue;
			e.setCanceled(true);
			e.setCancellationResult(InteractionResult.SUCCESS);
			if (e.getHand() == InteractionHand.MAIN_HAND)
				if (o.dono.equals(p.getUUID()))
					abrirTela(p, x);
				else
					visitar(p, o);
			return;
		}
	}

	// ================================================================ Tempo

	/** Põe as lojas desta pessoa em dia: o movimento de quando ela esteve longe. */
	static void emDia(ServerPlayer p) {
		int hoje = Cidades.dia(Moradia.terra(p)), vendeu = 0;
		String qual = "";
		for (LojaDona o : Livro.de(p.level().getServer()).de(p.getUUID())) {
			o.nomeDono = p.getName().getString();
			if (o.dia == hoje)
				continue;
			int v = Conta.passar(o, hoje);
			vendeu += v;
			if (v > 0)
				qual = o.nome;
		}
		if (vendeu > 0)
			avisar(p, qual + ": +" + Carteira.nome(vendeu) + " na gaveta desde ontem", ChatFormatting.GOLD);
	}

	@SubscribeEvent
	public static void tick(ServerTickEvent.Post e) {
		int t = e.getServer().getTickCount();
		if (t % 100 != 57)
			return;
		Livro v = Livro.de(e.getServer());
		if (v.lojas.isEmpty() && v.guardados.isEmpty())
			return;
		for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) {
			emDia(p);
			if (p.isAlive())
				entregar(p);
		}
	}

	// ================================================================ Para as cenas gravadas (robô de testes)

	/** Quem está agora no balcão da loja em que a pessoa se encontra, ou null. */
	public static net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity alguemNoBalcao(ServerPlayer p) {
		LojaDona o = EnsaioLoja.daqui(p);
		var c = o == null ? null : Fregueses.cena(p.level(), o.chave);
		return c == null ? null : c.gente.stream().filter(g -> g.fase == Fregueses.Fase.NO_CAIXA && !g.resolvida).map(g -> g.f).findFirst().orElse(null);
	}

	/** Onde fica quem atende. */
	public static BlockPos lugarDoBalcao(ServerPlayer p) {
		LojaDona o = EnsaioLoja.daqui(p);
		var c = o == null ? null : Fregueses.cena(p.level(), o.chave);
		if (c == null)
			return p.blockPosition();
		c.ler();
		return c.atende == null ? p.blockPosition() : c.atende;
	}

	/** Peças no estoque da loja em que a pessoa se encontra. */
	public static int pecas(ServerPlayer p) {
		LojaDona o = EnsaioLoja.daqui(p);
		return o == null ? 0 : o.unidades();
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent e) {
		Fregueses.limpar();
	}

	/** {@code /minhaloja}: a loja em que você está, ou a primeira; {@code /minhaloja pontos}: lojas e salas livres. */
	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent ev) {
		ev.getDispatcher().register(Commands.literal("minhaloja").executes(c -> {
			ServerPlayer p = c.getSource().getPlayerOrException();
			Posse aqui = Moradia.posseEm(p.level(), p.blockPosition());
			if (aqui != null && aqui.dono.equals(p.getUUID()) && aqui.imovel(p.level()).comercial()) {
				abrirTela(p, aqui);
				return 1;
			}
			List<LojaDona> l = Livro.de(p.level().getServer()).de(p.getUUID());
			if (l.isEmpty())
				net.mcreator.modespiritismominecraft.espiritismo.moradia.Rede.pontos(p);
			else
				RedeLoja.dono(p, l.get(0), "", true);
			return 1;
		}).then(Commands.literal("pontos").executes(c -> {
			net.mcreator.modespiritismominecraft.espiritismo.moradia.Rede.pontos(c.getSource().getPlayerOrException());
			return 1;
		})));
	}
}
