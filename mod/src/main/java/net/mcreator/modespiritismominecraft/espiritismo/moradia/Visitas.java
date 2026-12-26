package net.mcreator.modespiritismominecraft.espiritismo.moradia;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.itens.AssentoBlock;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Cartorio.Posse;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Gente que vem à casa do jogador: bate à porta, espera, entra, senta e fala do que vê. É o amigo convidado ou o vizinho que traz o bolo
 * de boas-vindas. Uma visita por jogador de cada vez.
 */
@EventBusSubscriber
public final class Visitas {
	/** Confiança mínima de quem aceita convite. */
	public static final int AMIZADE = 20;
	private static final int ESPERA = 1400, FICA = 2600;

	enum Fase {
		A_CAMINHO, NA_PORTA, ENTRANDO, SENTADA, SAINDO
	}

	private static final class Visita {
		final ServerPlayer dono;
		final Imovel i;
		final Pessoa quem;
		/** Veio só trazer o bolo? */
		final boolean bolo;
		FiguraEntity f;
		Fase fase = Fase.A_CAMINHO;
		int t, passo, fala;
		List<BlockPos> caminho = List.of();
		BlockPos lugar;
		List<String> comentarios = List.of();
		boolean conversou;

		Visita(ServerPlayer dono, Imovel i, Pessoa quem, boolean bolo, int demora) {
			this.dono = dono;
			this.i = i;
			this.quem = quem;
			this.bolo = bolo;
			this.t = -demora;
		}
	}

	private static final Map<UUID, Visita> AGORA = new HashMap<>();
	/** Há quantos ticks a pessoa está em casa, para o bolo não chegar no primeiro minuto. */
	private static final Map<UUID, Integer> EM_CASA = new HashMap<>();

	private Visitas() {
	}

	/** Fase da visita de agora, ou null sem visita. */
	static Fase fase(ServerPlayer p) {
		Visita v = AGORA.get(p.getUUID());
		return v == null ? null : v.fase;
	}

	static FiguraEntity figura(ServerPlayer p) {
		Visita v = AGORA.get(p.getUUID());
		return v == null ? null : v.f;
	}

	static void limpar() {
		AGORA.clear();
		EM_CASA.clear();
	}

	/** Os amigos que podem ser convidados, do mais próximo ao menos. */
	static List<Pessoa> amigos(ServerPlayer p) {
		var v = p.getData(RegistroConvivio.VINCULOS);
		return v.amigos(AMIZADE).stream().sorted((a, b) -> v.de(b).confianca() - v.de(a).confianca()).limit(12).map(Pessoa::de).toList();
	}

	/** Convite. Devolve o que a pessoa responde. */
	public static String convidar(ServerPlayer p, long id) {
		Imovel i = Moradia.emCasa(p);
		Pessoa q = Pessoa.de(id);
		if (i == null)
			return "Convide quando você estiver em casa.";
		if (p.getData(RegistroConvivio.VINCULOS).de(id).confianca() < AMIZADE)
			return "Vocês ainda não são próximos. Converse mais na rua.";
		if (AGORA.containsKey(p.getUUID()))
			return "Você já tem visita.";
		AGORA.put(p.getUUID(), new Visita(p, i, q, false, 120));
		return q.nome() + ": “Já estou indo!”";
	}

	static boolean bolo(ServerPlayer p, Imovel i) {
		if (AGORA.containsKey(p.getUUID()))
			return false;
		// O vizinho de um endereço é sempre o mesmo.
		Pessoa q = Cidades.sortear(p.level(), i.entrada().getCenter(), RandomSource.create(i.placa().asLong() * 31), id -> false);
		AGORA.put(p.getUUID(), new Visita(p, i, q, true, 10));
		return true;
	}

	/** A visita se despede. */
	static void acabar(ServerPlayer p) {
		Visita v = AGORA.get(p.getUUID());
		if (v != null)
			sair(v);
	}

	private static void tirar(Visita v) {
		if (v.f != null)
			v.f.discard();
		AGORA.remove(v.dono.getUUID(), v);
	}

	// ================================================================ Andamento

	private static void andar(Visita v, Runnable chegou) {
		if (!v.f.parada())
			return;
		if (v.passo >= 2 && v.i.porta(v.caminho.get(v.passo - 2)))
			Moradia.porta(v.dono.level(), v.caminho.get(v.passo - 2), false);
		if (v.passo >= v.caminho.size()) {
			chegou.run();
			return;
		}
		BlockPos q = v.caminho.get(v.passo++);
		if (v.i.porta(q))
			Moradia.porta(v.dono.level(), q, true);
		v.f.ir(q.getBottomCenter(), 0.11);
	}

	private static void sair(Visita v) {
		if (v.f == null || v.f.isRemoved()) {
			tirar(v);
			return;
		}
		if (v.fase == Fase.SAINDO)
			return;
		v.f.pose(FiguraEntity.Pose.EM_PE);
		BlockPos fora = Decoracao.fora(v.i);
		List<BlockPos> volta = new ArrayList<>(List.of(fora));
		if (v.fase != Fase.NA_PORTA) {
			BlockPos aqui = v.caminho.get(Math.clamp(v.passo - 1, 0, v.caminho.size() - 1));
			List<BlockPos> c = Decoracao.caminho(v.dono.level(), v.i, aqui, fora, false);
			volta = new ArrayList<>(c.isEmpty() ? List.of(v.i.entrada(), fora) : c);
		}
		volta.add(fora.offset(fora.subtract(v.i.entrada())));
		v.caminho = volta;
		v.passo = 0;
		v.t = 0;
		v.fase = Fase.SAINDO;
	}

	private static void entrar(Visita v) {
		ServerLevel l = v.dono.level();
		Decoracao d = Decoracao.ler(l, v.i);
		BlockPos fora = Decoracao.fora(v.i);
		v.comentarios = d.comentarios(v.quem, v.dono.getRandom());
		v.caminho = List.of();
		List<BlockPos> lugares = new ArrayList<>(d.lugares);
		lugares.sort(Comparator.comparingDouble(q -> q.distSqr(v.dono.blockPosition()) - (l.getBlockState(q).getBlock() instanceof Moveis.Poltrona ? 100 : 0)));
		for (BlockPos q : lugares) {
			List<BlockPos> c = AssentoBlock.ocupado(l, q) ? List.of() : Decoracao.caminho(l, v.i, fora, q, true);
			if (!c.isEmpty()) {
				v.caminho = c;
				v.lugar = q;
				break;
			}
		}
		if (v.caminho.isEmpty()) // sem assento: fica em pé perto de quem convidou, ou logo na entrada
			v.caminho = Decoracao.caminho(l, v.i, fora, v.dono.blockPosition(), true);
		if (v.caminho.isEmpty())
			v.caminho = List.of(fora, v.i.entrada(), v.i.chegada());
		v.passo = 1;
		v.t = 0;
		v.fase = Fase.ENTRANDO;
		Rodas.balao(v.f, "Com licença!", 50, 0);
	}

	private static void clicar(Visita v, ServerPlayer p) {
		if (p != v.dono)
			Rodas.balao(v.f, "Vim falar com " + v.dono.getName().getString() + ".", 60, 0);
		else if (v.bolo && v.fase == Fase.NA_PORTA)
			Conversas.roteiro(p, v.f, v.quem, "da casa ao lado", () -> conversaBolo(v));
		else if (v.fase == Fase.NA_PORTA)
			entrar(v);
		else if (v.fase == Fase.SENTADA)
			Conversas.roteiro(p, v.f, v.quem, "de visita", () -> conversa(v));
	}

	private static int confianca(Visita v) {
		return v.dono.getData(RegistroConvivio.VINCULOS).de(v.quem.id()).confianca();
	}

	private static Dialogo.Quadro conversaBolo(Visita v) {
		List<Dialogo.Opcao> r = new ArrayList<>();
		r.add(new Dialogo.Opcao(Atitude.GENTIL, "Que carinho! Apareça um dia para um café.", -1, () -> receber(v, 14, "Venho sim! E, se precisar de açúcar, a porta é aquela ali.")));
		r.add(new Dialogo.Opcao(Atitude.CURIOSA, "Como é morar aqui?", -1, () -> receber(v, 10, "Rua boa, gente boa. Depois das dez a gente faz silêncio, e domingo tem gente no parque.")));
		return new Dialogo.Quadro("Oi! Eu moro aqui do lado. Vi a mudança e fiz um bolo de boas-vindas.", "", confianca(v), r);
	}

	private static Dialogo.Quadro receber(Visita v, int afeto, String fala) {
		Posse o = Moradia.posse(v.dono, v.i.chave());
		if (o != null && !o.bolo) {
			o.bolo = true;
			v.dono.getInventory().placeItemBackInInventory(new ItemStack(Items.CAKE));
			v.dono.getData(RegistroConvivio.VINCULOS).de(v.quem.id()).aproximar(afeto);
		}
		v.conversou = true;
		v.t = 0;
		return new Dialogo.Quadro(fala, "Você ganhou um bolo e uma amizade na vizinhança.", confianca(v), List.of());
	}

	private static Dialogo.Quadro conversa(Visita v) {
		Decoracao d = Decoracao.ler(v.dono.level(), v.i);
		List<Dialogo.Opcao> o = new ArrayList<>();
		o.add(new Dialogo.Opcao(Atitude.CURIOSA, "O que você achou da casa?", -1, () -> {
			List<String> c = d.comentarios(v.quem, v.dono.getRandom());
			agradar(v);
			return new Dialogo.Quadro(c.get(0) + (c.size() > 1 ? " " + c.get(1) : ""), "Conforto da casa: " + d.conforto() + " de 100. " + d.sugestao(), confianca(v), List.of());
		}));
		o.add(new Dialogo.Opcao(Atitude.GENTIL, "Gostei da companhia. Volte sempre!", -1, () -> {
			agradar(v);
			sair(v);
			return new Dialogo.Quadro("A porta lá de casa também está aberta.", "", confianca(v), List.of());
		}));
		return new Dialogo.Quadro("Que bom estar aqui! Fazia tempo que eu queria conhecer o seu canto.", "", confianca(v), o);
	}

	/** Aproxima no máximo uma vez por dia. */
	private static void agradar(Visita v) {
		if (Moralidade.pronto(v.dono, "visita:" + v.quem.id(), 18000))
			v.dono.getData(RegistroConvivio.VINCULOS).de(v.quem.id()).aproximar(4);
	}

	@SubscribeEvent
	public static void tick(ServerTickEvent.Post e) {
		for (Visita v : AGORA.isEmpty() ? List.<Visita>of() : new ArrayList<>(AGORA.values()))
			passar(v);
		if (e.getServer().getTickCount() % 40 != 13)
			return;
		for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) {
			Imovel i = Moradia.emCasa(p);
			if (i == null || !i.moradia()) {
				EM_CASA.remove(p.getUUID());
				continue;
			}
			long h = Math.floorMod(p.level().getOverworldClockTime(), 24000L);
			if (EM_CASA.merge(p.getUUID(), 40, Integer::sum) >= 900 && h < 12500 && !Moradia.posse(p, i.chave()).bolo)
				bolo(p, i);
		}
	}

	private static void passar(Visita v) {
		ServerLevel l = v.dono.level();
		v.t++;
		BlockPos fora = Decoracao.fora(v.i);
		if (v.dono.isRemoved() || l != l.getServer().overworld() || v.dono.blockPosition().distSqr(fora) > 70 * 70) {
			tirar(v);
			return;
		}
		if (v.fase == Fase.A_CAMINHO) {
			if (v.t < 0)
				return;
			v.f = FiguraEntity.criar(l, fora.getBottomCenter(), 0, v.quem, FiguraEntity.Pose.EM_PE, false);
			if (v.f == null) { // a rua ainda não está ativa: espera um pouco
				if (v.t > 200)
					tirar(v);
				return;
			}
			v.f.olhar(v.i.entrada().getCenter());
			v.f.papel(p -> clicar(v, p));
			v.fase = Fase.NA_PORTA;
			v.t = 0;
		}
		if (v.f.isRemoved()) {
			tirar(v);
			return;
		}
		v.f.manter(100);
		boolean falando = Conversas.ocupado(v.f);
		switch (v.fase) {
			case NA_PORTA -> {
				if (v.t % 300 == 1 && !falando && !v.conversou) {
					l.playSound(null, v.i.entrada(), SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 1, 0.7F);
					Rodas.balao(v.f, v.bolo ? "Oi, vizinhança nova! Trouxe uma coisinha." : "Ó de casa! Sou eu, " + v.quem.nome() + "!", 100, 0);
					Moradia.avisar(v.dono, "Bateram à porta: " + v.quem.nomeCompleto(), ChatFormatting.AQUA);
				}
				BlockState porta = l.getBlockState(v.i.entrada());
				if (!v.bolo && v.t > 20 && porta.getBlock() instanceof DoorBlock && porta.getValue(DoorBlock.OPEN))
					entrar(v);
				else if (v.t > (v.conversou ? 60 : ESPERA) && !falando)
					sair(v);
			}
			case ENTRANDO -> andar(v, () -> {
				v.fase = Fase.SENTADA;
				v.t = 0;
				if (v.lugar != null) {
					v.f.setPos(v.lugar.getX() + 0.5, v.lugar.getY() + 0.5, v.lugar.getZ() + 0.5);
					v.f.setYRot(Decoracao.rumo(l.getBlockState(v.lugar)));
					v.f.pose(FiguraEntity.Pose.SENTADA);
				}
			});
			case SENTADA -> {
				if (v.lugar == null)
					v.f.olhar(v.dono.position());
				if (v.t % 240 == 40 && v.fala < v.comentarios.size() && !falando)
					Rodas.balao(v.f, v.comentarios.get(v.fala++), 120, 0);
				if (v.t > FICA && !falando) {
					Rodas.balao(v.f, "Está na minha hora. Foi ótimo!", 80, 0);
					sair(v);
				}
			}
			default -> {
				andar(v, () -> tirar(v));
				if (v.t > 600)
					tirar(v);
			}
		}
	}

	@SubscribeEvent
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent e) {
		EM_CASA.remove(e.getEntity().getUUID());
		Visita v = AGORA.get(e.getEntity().getUUID());
		if (v != null)
			tirar(v);
	}
}
