package net.mcreator.modespiritismominecraft.espiritismo.lojapropria;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Humor;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Cartorio;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Decoracao;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Imovel;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Moradia;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Quem entra na loja enquanto há jogador por perto: caminha, olha a prateleira, decide, paga e sai. Só existe cena em loja aberta, de dia,
 * com alguém a menos de {@link #PERTO} blocos; o resto do movimento é calculado em {@link Conta}.
 */
@EventBusSubscriber
final class Fregueses {
	static final int PERTO = 26, JUNTOS = 3;

	enum Fase {
		CHEGA, OLHA, AO_CAIXA, NO_CAIXA, SAI
	}

	enum Quer {
		COMPRAR, PECHINCHA, FIADO, ESPECIAL, TROCO, SEM_DINHEIRO, DEFEITO, BAZAR, PROCEDENCIA;

		boolean dilema() {
			return ordinal() >= TROCO.ordinal();
		}
	}

	static final class Freguesa {
		final Cena c;
		final Pessoa quem;
		final FiguraEntity f;
		Quer quer = Quer.COMPRAR;
		/** Veio de propósito com esta vontade (Ferramenta do Desenvolvedor)? */
		boolean decidida;
		Fase fase = Fase.CHEGA;
		int t, passo, olhadas;
		List<BlockPos> caminho = List.of();
		BlockPos olha;
		/** O que escolheu, quantas porções e por quanto (o preço que viu na etiqueta). */
		int produto = -1, porcoes, valor;
		/** A conversa já deu em alguma coisa? Garante que nada acontece duas vezes. */
		boolean resolvida;

		Freguesa(Cena c, Pessoa quem, FiguraEntity f) {
			this.c = c;
			this.quem = quem;
			this.f = f;
		}

		boolean resolver() {
			boolean r = !resolvida;
			resolvida = true;
			t = 0;
			return r;
		}
	}

	static final class Cena {
		final ServerLevel l;
		final LojaDona o;
		final Imovel i;
		final List<Freguesa> gente = new ArrayList<>();
		final Map<Long, FiguraEntity> equipe = new HashMap<>();
		List<BlockPos> expositores = List.of();
		/** Onde fica quem compra e quem atende. */
		BlockPos caixa, cliente, atende;
		int versao = -1, espera = 100;

		Cena(ServerLevel l, LojaDona o, Imovel i) {
			this.l = l;
			this.o = o;
			this.i = i;
		}

		void ler() {
			expositores = Arrumacao.expositores(l, i);
			caixa = Arrumacao.caixa(l, i);
			cliente = atende = null;
			if (caixa == null)
				return;
			Direction d = l.getBlockState(caixa).getValue(BlocoOrientado.FACING);
			BlockPos base = caixa.getY() > i.chegada().getY() ? caixa.below() : caixa;
			// Ao lado da caixa, para as duas pessoas se verem por cima do balcão.
			for (Direction lado : new Direction[]{d.getClockWise(), d.getCounterClockWise()}) {
				BlockPos b = base.relative(lado);
				if (l.getBlockState(b).is(RegistroLoja.BALCAO.get()) && l.getBlockState(b.above()).isAir() && Decoracao.livre(l, b.relative(d)) && Decoracao.livre(l, b.relative(d.getOpposite()))) {
					cliente = b.relative(d);
					atende = b.relative(d.getOpposite());
					return;
				}
			}
			if (Decoracao.livre(l, base.relative(d)))
				cliente = base.relative(d);
			if (Decoracao.livre(l, base.relative(d.getOpposite())))
				atende = base.relative(d.getOpposite());
			if (cliente == null)
				cliente = i.chegada();
			if (atende == null)
				atende = cliente;
		}

		ServerPlayer dono() {
			ServerPlayer p = l.getServer().getPlayerList().getPlayer(o.dono);
			return p != null && p.level() == l && p.isAlive() && i.contem(p.blockPosition()) ? p : null;
		}

		boolean atendida() {
			return !equipe.isEmpty();
		}
	}

	static final Map<Long, Cena> CENAS = new HashMap<>();

	private Fregueses() {
	}

	static void limpar() {
		CENAS.clear();
	}

	/** Desfaz a cena desta loja (negócio encerrado, equipe trocada). */
	static void parar(long chave) {
		Cena c = CENAS.remove(chave);
		if (c == null)
			return;
		c.gente.forEach(g -> g.f.discard());
		c.equipe.values().forEach(FiguraEntity::discard);
	}

	// ================================================================ Quem está perto

	@SubscribeEvent
	public static void tick(ServerTickEvent.Post e) {
		MinecraftServer s = e.getServer();
		if (s.getTickCount() % 40 == 21)
			ver(s);
		if (!CENAS.isEmpty())
			for (Cena c : List.copyOf(CENAS.values()))
				for (Freguesa g : List.copyOf(c.gente))
					passar(g);
	}

	private static long hora(ServerLevel l) {
		return Math.floorMod(l.getOverworldClockTime(), 24000L);
	}

	private static void ver(MinecraftServer s) {
		ServerLevel l = s.overworld();
		for (LojaDona o : Livro.de(s).lojas.values()) {
			BlockPos k = BlockPos.of(o.chave);
			boolean perto = l.players().stream().anyMatch(p -> p.blockPosition().distSqr(k) < PERTO * PERTO);
			Cena c = CENAS.get(o.chave);
			if (!perto) {
				if (c != null)
					parar(o.chave);
				continue;
			}
			if (c == null || c.o != o) {
				var x = Cartorio.de(s).posses.get(o.chave);
				Imovel i = x == null ? null : x.imovel(l);
				if (i == null || !Arrumacao.carregado(l, i))
					continue;
				parar(o.chave);
				CENAS.put(o.chave, c = new Cena(l, o, i));
			}
			if (c.versao != o.versao) {
				c.versao = o.versao;
				Arrumacao.mostrar(l, c.i, o.naPrateleira());
				Arrumacao.placa(l, o, c.i);
			}
			boolean dia = hora(l) < 12500;
			equipe(c, o.aberta && dia);
			if (!o.aberta || !dia) {
				c.gente.forEach(g -> {
					if (g.fase != Fase.SAI && !Conversas.ocupado(g.f))
						sair(g, "");
				});
				continue;
			}
			c.espera -= 40;
			if (c.espera <= 0 && c.gente.size() < JUNTOS) {
				c.espera = Math.clamp(12500 / Math.max(1, Conta.demanda(o, o.dia) * 2), 240, 1200) + l.getRandom().nextInt(200);
				chamar(c, null);
			}
		}
	}

	/** Põe a equipe do dia no lugar, ou a manda para casa. */
	private static void equipe(Cena c, boolean trabalha) {
		int n = 0;
		for (LojaDona.Empregado e : c.o.equipe) {
			FiguraEntity f = c.equipe.get(e.id);
			if (!trabalha || e.descansa(c.o.dia)) {
				if (f != null) {
					f.discard();
					c.equipe.remove(e.id);
				}
				continue;
			}
			if (f != null && !f.isRemoved()) {
				f.manter(100);
				n++;
				continue;
			}
			c.ler();
			if (c.atende == null)
				return;
			BlockPos q = c.atende;
			if (n > 0 || c.equipe.values().stream().anyMatch(x -> !x.isRemoved() && x.blockPosition().equals(c.atende)))
				for (BlockPos x : c.expositores) {
					BlockPos y = x.relative(c.l.getBlockState(x).getValue(BlocoOrientado.FACING));
					if (Decoracao.livre(c.l, y) && !y.equals(c.cliente) && !y.equals(c.atende) && y.distManhattan(c.i.chegada()) > 2) {
						q = y;
						break;
					}
				}
			f = FiguraEntity.criar(c.l, q.getBottomCenter(), 0, Pessoa.de(e.id), FiguraEntity.Pose.EM_PE, false);
			if (f == null)
				return;
			f.olhar(q.equals(c.atende) ? c.cliente.getCenter() : c.i.chegada().getCenter());
			FiguraEntity quem = f;
			f.papel(p -> Atendimento.equipe(p, c, e, quem));
			f.manter(100);
			c.equipe.put(e.id, f);
			n++;
		}
		c.equipe.keySet().removeIf(id -> c.o.equipe.stream().noneMatch(e -> e.id == id));
	}

	// ================================================================ Chegada

	/** Alguém entra agora. {@code quer} null: a vontade é sorteada. Devolve quem veio, ou null se não deu. */
	static Freguesa chamar(Cena c, Quer quer) {
		c.ler();
		if (c.cliente == null)
			return null;
		ServerLevel l = c.l;
		RandomSource r = l.getRandom();
		BlockPos fora = Decoracao.fora(c.i);
		Pessoa q = Cidades.sortear(l, fora.getCenter(), r, id -> c.gente.stream().anyMatch(g -> g.quem.id() == id) || c.o.equipe.stream().anyMatch(e -> e.id == id));
		if (q.crianca())
			return null;
		List<BlockPos> rua = rua(l, c.i, fora);
		FiguraEntity f = FiguraEntity.criar(l, rua.get(0).getBottomCenter(), 0, q, FiguraEntity.Pose.EM_PE, false);
		if (f == null)
			return null;
		Freguesa g = new Freguesa(c, q, f);
		if (quer != null) {
			g.quer = quer;
			g.decidida = true;
		}
		else if (c.dono() != null) { // pedidos que precisam de conversa só quando quem é dono está na loja
			int s = r.nextInt(100);
			if (c.o.ultimoDilema != c.o.dia && s < 22) {
				g.quer = Quer.values()[Quer.TROCO.ordinal() + r.nextInt(5)];
				c.o.ultimoDilema = c.o.dia;
			} else
				g.quer = s < 36 ? Quer.PECHINCHA : s < 44 ? Quer.FIADO : s < 53 ? Quer.ESPECIAL : Quer.COMPRAR;
		}
		c.o.entraram++;
		c.o.hoje().fregueses++;
		f.papel(p -> Atendimento.clicar(p, g));
		List<BlockPos> dentro = List.of();
		for (int k = 0; k < 4 && dentro.isEmpty() && !c.expositores.isEmpty(); k++)
			dentro = ate(c, fora, g, c.expositores.get(r.nextInt(c.expositores.size())));
		if (dentro.isEmpty())
			dentro = Decoracao.caminho(l, c.i, fora, c.cliente, true);
		if (dentro.isEmpty())
			dentro = List.of(fora, c.i.entrada(), c.i.chegada());
		g.caminho = new ArrayList<>(rua);
		g.caminho.addAll(dentro);
		c.gente.add(g);
		return g;
	}

	private static List<BlockPos> ate(Cena c, BlockPos de, Freguesa g, BlockPos expositor) {
		BlockState s = c.l.getBlockState(expositor);
		if (!(s.getBlock() instanceof ExpositorBlock))
			return List.of();
		BlockPos frente = expositor.relative(s.getValue(BlocoOrientado.FACING)).atY(c.i.chegada().getY());
		if (frente.equals(c.atende) || c.gente.stream().anyMatch(x -> x != g && !x.caminho.isEmpty() && x.caminho.getLast().equals(frente)))
			return List.of();
		List<BlockPos> r = Decoracao.caminho(c.l, c.i, de, frente, false);
		if (!r.isEmpty())
			g.olha = expositor;
		return r;
	}

	/** Alguns passos do lado de fora, para ninguém aparecer do nada na porta. */
	private static List<BlockPos> rua(ServerLevel l, Imovel i, BlockPos fora) {
		BlockPos d = fora.subtract(i.entrada());
		List<BlockPos> r = new ArrayList<>(List.of(fora));
		for (int k = 1; k <= 4; k++) {
			BlockPos q = fora.offset(d.getX() * k, 0, d.getZ() * k);
			if (!Decoracao.livre(l, q))
				break;
			r.add(0, q);
		}
		return r;
	}

	// ================================================================ Andamento

	private static void andar(Freguesa g, Runnable chegou) {
		if (!g.f.parada())
			return;
		if (g.passo >= 2 && g.c.i.porta(g.caminho.get(g.passo - 2)) && g.c.gente.stream().noneMatch(x -> x != g && x.f.blockPosition().distManhattan(g.caminho.get(g.passo - 2)) <= 1))
			Moradia.porta(g.c.l, g.caminho.get(g.passo - 2), false);
		if (g.passo >= g.caminho.size()) {
			chegou.run();
			return;
		}
		BlockPos q = g.caminho.get(g.passo++);
		if (g.c.i.porta(q))
			Moradia.porta(g.c.l, q, true);
		g.f.ir(q.getBottomCenter(), 0.12);
	}

	private static void rumo(Freguesa g, Fase fase, List<BlockPos> c) {
		g.caminho = c;
		g.passo = Math.min(1, c.size());
		g.t = 0;
		g.fase = fase;
	}

	private static BlockPos aqui(Freguesa g) {
		return g.caminho.isEmpty() ? g.f.blockPosition() : g.caminho.get(Math.clamp(g.passo - 1, 0, g.caminho.size() - 1));
	}

	static void sair(Freguesa g, String fala) {
		if (!fala.isEmpty())
			Rodas.balao(g.f, fala, 80, 0);
		if (g.fase == Fase.SAI)
			return;
		BlockPos fora = Decoracao.fora(g.c.i), aqui = aqui(g);
		List<BlockPos> rua = rua(g.c.l, g.c.i, fora).reversed(), r = new ArrayList<>();
		if (!rua.contains(aqui)) {
			List<BlockPos> c = Decoracao.caminho(g.c.l, g.c.i, aqui, fora, false);
			r.addAll(c.isEmpty() ? List.of(aqui, g.c.i.chegada(), g.c.i.entrada()) : c.subList(0, c.size() - 1));
		}
		r.addAll(rua);
		rumo(g, Fase.SAI, r);
	}

	private static void tirar(Freguesa g) {
		g.f.discard();
		g.c.gente.remove(g);
	}

	private static void passar(Freguesa g) {
		Cena c = g.c;
		if (g.f.isRemoved() || CENAS.get(c.o.chave) != c) {
			tirar(g);
			return;
		}
		g.f.manter(100);
		g.t++;
		boolean falando = Conversas.ocupado(g.f);
		switch (g.fase) {
			case CHEGA -> andar(g, () -> {
				g.fase = Fase.OLHA;
				g.t = 0;
				if (g.olha != null)
					g.f.olhar(g.olha.getCenter());
			});
			case OLHA -> {
				if (g.t == 20 && g.olhadas == 0)
					Rodas.balao(g.f, saudacao(c), 60, 0);
				if (g.t < 80 + (int) (g.quem.id() & 31) || falando)
					return;
				if (g.produto >= 0 || g.quer != Quer.COMPRAR && g.quer != Quer.PECHINCHA && g.quer != Quer.FIADO)
					aoCaixa(g);
				else
					escolher(g);
			}
			case AO_CAIXA -> andar(g, () -> {
				g.fase = Fase.NO_CAIXA;
				g.t = 0;
				g.f.olhar(c.atende.getCenter());
				ServerPlayer d = c.dono();
				if (d != null && (!c.atendida() || g.quer != Quer.COMPRAR)) {
					Rodas.balao(g.f, g.quer == Quer.COMPRAR ? "Pode me atender?" : "Posso falar com você um instante?", 120, 0);
					LojaPropria.avisar(d, g.quem.nomeCompleto() + " está no balcão", ChatFormatting.AQUA);
				}
			});
			case NO_CAIXA -> {
				if (falando)
					return;
				if (g.resolvida) {
					if (g.t > 30)
						sair(g, "");
				} else
					esperar(g);
			}
			default -> {
				andar(g, () -> tirar(g));
				if (g.t > 900)
					tirar(g);
			}
		}
	}

	private static String saudacao(Cena c) {
		int n = c.o.naPrateleira().size();
		RandomSource r = c.l.getRandom();
		return n == 0 ? "Ué, as prateleiras estão vazias…" : c.o.confianca >= 70 ? r.nextBoolean() ? "Todo mundo fala bem daqui!" : "Eu sempre volto a esta loja." : c.o.confianca < 30 ? "Vamos ver se é como dizem…" : n >= 8 ? "Quanta coisa bonita!" : r.nextBoolean() ? "Com licença, só vou olhar." : "Que lugar simpático.";
	}

	/** Olha a prateleira e decide: leva, pechincha, olha mais um pouco ou vai embora dizendo por quê. */
	private static void escolher(Freguesa g) {
		Cena c = g.c;
		RandomSource r = c.l.getRandom();
		List<LojaDona.Produto> l = c.o.naPrateleira();
		if (l.isEmpty()) {
			sair(g, "Hoje não tem nada. Volto outro dia.");
			return;
		}
		LojaDona.Produto p = l.get(r.nextInt(l.size()));
		Ramo.Artigo a = c.o.artigo(p);
		ServerPlayer d = c.l.getServer().getPlayerList().getPlayer(c.o.dono);
		int amizade = d == null ? 0 : d.getData(RegistroConvivio.VINCULOS).de(g.quem.id()).confianca();
		int humor = switch (Humor.de(c.l, g.f.position(), g.quem).humor()) {
			case ALEGRE, APAIXONADO -> 6;
			case TRANQUILO -> 2;
			case IRRITADO, FOME, SONO -> -5;
			default -> 0;
		};
		double chance = Conta.chance(p.preco, a.justo(), c.o.confianca, amizade, humor);
		double caro = p.preco / (double) a.justo();
		if (!g.decidida && caro <= 1.02 && g.quer == Quer.PECHINCHA)
			g.quer = Quer.COMPRAR; // já está em conta
		if (g.quer != Quer.COMPRAR ? caro <= 2.5 : r.nextDouble() < chance) {
			g.produto = p.id;
			g.porcoes = Conta.porcoes(p.preco, p.quantos / a.porcao(), r);
			g.valor = g.porcoes * p.preco;
			Rodas.balao(g.f, caro < 0.9 ? "Que preço bom! " + Conta.nome(p.item) + "." : "Vou levar: " + Conta.nome(p.item) + ".", 70, 0);
			g.t = 40;
			return;
		}
		if (++g.olhadas < 2 && c.expositores.size() > 1) {
			Rodas.balao(g.f, caro > 1.25 ? Conta.nome(p.item) + " por " + p.preco + "? Hum…" : "Deixa eu ver mais aquilo ali…", 70, 0);
			List<BlockPos> k = ate(c, aqui(g), g, c.expositores.get(r.nextInt(c.expositores.size())));
			if (!k.isEmpty()) {
				rumo(g, Fase.CHEGA, k);
				return;
			}
		}
		sair(g, caro > 1.25 ? "Está caro para mim hoje." : c.o.confianca < 30 ? "Vou pensar melhor e volto." : "Hoje não vou levar nada. Obrigado!".replace("Obrigado", g.quem.mulher() ? "Obrigada" : "Obrigado"));
	}

	private static void aoCaixa(Freguesa g) {
		Cena c = g.c;
		if (c.gente.stream().anyMatch(x -> x != g && (x.fase == Fase.AO_CAIXA || x.fase == Fase.NO_CAIXA)))
			return; // espera a vez olhando a loja
		List<BlockPos> k = Decoracao.caminho(c.l, c.i, aqui(g), c.cliente, false);
		if (k.isEmpty())
			k = Decoracao.caminho(c.l, c.i, aqui(g), c.cliente, true);
		rumo(g, Fase.AO_CAIXA, k.isEmpty() ? List.of(aqui(g)) : k);
	}

	private static void esperar(Freguesa g) {
		Cena c = g.c;
		boolean dono = c.dono() != null;
		if (c.atendida()) {
			if (g.quer == Quer.COMPRAR && g.t > 60 || g.quer == Quer.PECHINCHA && g.t > (dono ? 700 : 80))
				vender(g, g.valor, g.quem.mulher() ? "Obrigada! Até a próxima." : "Obrigado! Até a próxima.");
			else if (g.t > (dono ? 1000 : 100))
				desistir(g);
			return;
		}
		if (g.t == 420)
			Rodas.balao(g.f, "Tem alguém aí?", 60, 0);
		if (g.t < (dono ? 900 : 160))
			return;
		if (g.quer == Quer.COMPRAR && c.o.confianca >= 30)
			vender(g, g.valor, "Deixei o dinheiro no balcão!");
		else
			desistir(g);
	}

	private static void desistir(Freguesa g) {
		if (g.quer.dilema())
			g.c.o.ultimoDilema = g.c.o.dia - 1; // a situação fica para outra hora
		sair(g, "Volto numa hora melhor.");
	}

	/** A venda se completa: só agora a mercadoria sai do estoque. */
	static boolean vender(Freguesa g, int valor, String fala) {
		if (!g.resolver())
			return false;
		LojaDona o = g.c.o;
		if (!o.vender(g.produto, g.porcoes, valor)) {
			Rodas.balao(g.f, "Ah, acabou? Fica para a próxima.", 80, 0);
			return false;
		}
		g.c.l.playSound(null, g.c.caixa == null ? g.f.blockPosition() : g.c.caixa, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.4F, 1.4F);
		ServerPlayer d = g.c.dono();
		if (d != null && valor > 0)
			LojaPropria.avisar(d, "+" + Carteira.nome(valor) + " na gaveta", ChatFormatting.GOLD);
		if (!fala.isEmpty())
			Rodas.balao(g.f, fala, 80, 0);
		return true;
	}

	static Cena cena(ServerLevel l, long chave) {
		return l.dimension() == Level.OVERWORLD ? CENAS.get(chave) : null;
	}
}
