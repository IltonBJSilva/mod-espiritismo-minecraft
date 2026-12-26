package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.ChamaBlock;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.RegistroComercio;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

/**
 * Incêndio pequeno num prédio: a família já saiu e espera na calçada, o caminhão vem pela rua e a equipe apaga. O jogador pode ajudar
 * com o extintor que a vizinhança empresta. O fogo não queima nenhum bloco e ninguém se fere.
 */
@EventBusSubscriber
public final class Bombeiros {
	private static final int MINIMO = 14000, VARIA = 16000, MAX_CHAMAS = 14;

	private enum Fase {
		FOGO, COMBATE, FIM
	}

	private static final class Incendio {
		final ServerLevel l;
		final Vec3 frente, dentro;
		final List<BlockPos> lugares;
		final Set<BlockPos> chamas = new HashSet<>();
		final Pessoa dona, filho;
		final List<FiguraEntity> gente = new ArrayList<>(), equipe = new ArrayList<>();
		final Set<UUID> ajudaram = new HashSet<>(), comExtintor = new HashSet<>();
		@Nullable CarroTransitoEntity caminhao;
		Fase fase = Fase.FOGO;
		int t;

		Incendio(ServerLevel l, Vec3 frente, Vec3 dentro, List<BlockPos> lugares) {
			this.l = l;
			this.frente = frente;
			this.dentro = dentro;
			this.lugares = lugares;
			RandomSource r = l.getRandom();
			dona = Cidades.sortear(l, frente, r, id -> false);
			filho = Cidades.sortear(l, frente, r, id -> id == dona.id());
		}

		void fase(Fase f) {
			fase = f;
			t = 0;
		}
	}

	private static @Nullable Incendio atual;
	private static long proximo = -1;

	private Bombeiros() {
	}

	public static String etapa() {
		return atual == null ? "" : atual.fase.name();
	}

	@Nullable
	public static Vec3 onde() {
		return atual == null ? null : atual.frente;
	}

	/** A chama em {@code pos} ainda faz parte de um incêndio? */
	public static boolean queima(ServerLevel l, BlockPos pos) {
		return atual != null && atual.l == l && atual.fase != Fase.FIM && atual.chamas.contains(pos);
	}

	/** O jogador apagou uma chama. */
	public static void ajudou(Player p) {
		if (atual != null && Pessoas.plano(p.position(), atual.frente) < 40)
			atual.ajudaram.add(p.getUUID());
	}

	// ================================================================ Começo

	@SubscribeEvent
	public static void aoPassar(LevelTickEvent.Post e) {
		if (!(e.getLevel() instanceof ServerLevel l) || l.dimension() != Level.OVERWORLD)
			return;
		if (atual != null) {
			if (atual.l == l && !andar(atual)) {
				acabar(atual);
				atual = null;
				proximo = l.getGameTime() + MINIMO + l.getRandom().nextInt(VARIA);
			}
			return;
		}
		long agora = l.getGameTime();
		if (agora % 40 != 9 || l.players().isEmpty() || !ConfigTransito.incendios())
			return;
		if (proximo < 0 || proximo - agora > MINIMO + VARIA)
			proximo = agora + MINIMO / 2 + l.getRandom().nextInt(VARIA);
		if (agora >= proximo && Batidas.etapa().isEmpty())
			for (ServerPlayer p : l.players())
				if (!p.isSpectator() && provocar(p))
					return;
	}

	private static boolean serve(Modelo m) {
		return switch (m) {
			case CASA_TERREA, CASA_SOBRADO, CASA_VARANDA, SOBRADO_LOJA, PREDIO_BAIXO, PREDIO_MEDIO -> true;
			default -> false;
		};
	}

	/** Começa um incêndio num prédio perto do jogador; false se já há um ou não há lugar. */
	public static boolean provocar(ServerPlayer p) {
		ServerLevel l = p.level();
		Malha.Cidade c = atual != null || l.dimension() != Level.OVERWORLD ? null : Metropoles.em(l, p.blockPosition());
		if (c == null)
			return false;
		Urbanismo u = Urbanismo.de(c);
		int y = Metropoles.piso(l, c) + 1;
		List<Urbanismo.Lote> perto = new ArrayList<>(u.lotes);
		perto.removeIf(o -> !serve(o.modelo()) || distancia(u, o, p) < 12 || distancia(u, o, p) > 48);
		perto.sort(Comparator.comparingDouble(o -> distancia(u, o, p)));
		for (Urbanismo.Lote o : perto) {
			int fx = o.frente().getStepX(), fz = o.frente().getStepZ();
			Vec3 frente = new Vec3(u.mundoX(o.u() + o.a() / 2 + fx * (o.a() / 2 + 2)) + 0.5, y, u.mundoZ(o.v() + o.b() / 2 + fz * (o.b() / 2 + 2)) + 0.5);
			if (!l.isPositionEntityTicking(BlockPos.containing(frente)))
				continue;
			List<BlockPos> lugares = new ArrayList<>();
			for (BlockPos b : BlockPos.betweenClosed(u.mundoX(o.u() + 1), y, u.mundoZ(o.v() + 1), u.mundoX(o.u() + o.a() - 2), y + 6, u.mundoZ(o.v() + o.b() - 2)))
				if (l.getBlockState(b).isAir() && l.getBlockState(b.below()).isFaceSturdy(l, b.below(), net.minecraft.core.Direction.UP) && b.getCenter().distanceTo(frente) < 11 && !l.canSeeSky(b))
					lugares.add(b.immutable());
			if (lugares.size() < 8)
				continue;
			lugares.sort(Comparator.comparingDouble(b -> b.getCenter().distanceToSqr(frente) + (b.getY() - y) * 6 + Math.floorMod(b.hashCode(), 9)));
			Incendio i = new Incendio(l, frente, new Vec3(-fx, 0, -fz), new ArrayList<>(lugares.subList(0, Math.min(40, lugares.size()))));
			atual = i;
			for (int k = 0; k < 6; k++)
				acender(i);
			Vec3 lado = new Vec3(-i.dentro.z, 0, i.dentro.x);
			for (int k = 0; k < 2; k++) {
				Pessoa q = k == 0 ? i.dona : i.filho;
				FiguraEntity f = FiguraEntity.criar(l, frente.add(lado.scale(3.5 + k * 1.3)), 0, q, FiguraEntity.Pose.EM_PE, false);
				if (f != null) {
					f.olhar(frente.add(i.dentro.scale(4)));
					f.papel(s -> falar(i, f, q, s));
					i.gente.add(f);
				}
			}
			if (!i.gente.isEmpty())
				Rodas.balao(i.gente.getFirst(), "Fogo! Todo mundo já saiu? Alguém liga para o 193!", 110, 1);
			for (ServerPlayer s : l.players())
				if (Pessoas.plano(s.position(), frente) < 60)
					s.sendSystemMessage(net.minecraft.network.chat.Component.literal("✦ Há fumaça num prédio aqui perto. Os bombeiros já foram chamados.").withStyle(net.minecraft.ChatFormatting.GOLD));
			if (Transito.gerente != null)
				i.caminhao = Socorro.enviar(l, Transito.gerente, frente, ModeloCarro.BOMBEIROS);
			return true;
		}
		return false;
	}

	private static double distancia(Urbanismo u, Urbanismo.Lote o, ServerPlayer p) {
		return Math.hypot(u.mundoX(o.u() + o.a() / 2) - p.getX(), u.mundoZ(o.v() + o.b() / 2) - p.getZ());
	}

	private static void acender(Incendio i) {
		for (BlockPos b : i.lugares)
			if (!i.chamas.contains(b) && i.l.getBlockState(b).isAir()) {
				i.chamas.add(b);
				i.l.setBlock(b, RegistroComercio.CHAMA.get().defaultBlockState(), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
				i.l.scheduleTick(b, RegistroComercio.CHAMA.get(), 40);
				i.lugares.remove(b);
				return;
			}
	}

	// ================================================================ Etapas

	private static boolean andar(Incendio i) {
		i.t++;
		boolean perto = false;
		for (ServerPlayer p : i.l.players())
			perto |= Pessoas.plano(p.position(), i.frente) < 120;
		if (!perto)
			return false;
		i.gente.forEach(f -> f.manter(60));
		i.equipe.forEach(f -> f.manter(60));
		i.chamas.removeIf(b -> !i.l.getBlockState(b).is(RegistroComercio.CHAMA));
		if (i.fase != Fase.FIM && i.t % 8 == 0) { // coluna de fumaça vista de longe
			Vec3 f = i.frente.add(i.dentro.scale(3));
			i.l.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, f.x, f.y + 5, f.z, 1 + i.chamas.size() / 5, 1.2, 0.5, 1.2, 0.01);
		}
		switch (i.fase) {
			case FOGO -> {
				if (Transito.gerente != null)
					Socorro.sirene(i.l, Transito.gerente, i.caminhao, i.t, 0.84F);
				if (i.chamas.isEmpty()) {
					i.fase(Fase.FIM);
					break;
				}
				if (i.t % 170 == 0 && i.chamas.size() < MAX_CHAMAS)
					acender(i);
				boolean carro = i.caminhao != null && !i.caminhao.isRemoved(), chegou = carro && i.caminhao.chegou();
				if (chegou || i.t > (carro ? 1500 : 400))
					descer(i, chegou);
			}
			case COMBATE -> combate(i);
			case FIM -> {
				if (i.t == 20 && !i.gente.isEmpty())
					Rodas.balao(i.gente.getFirst(), "Apagou! Parede a gente pinta. Graças a Deus estamos todos aqui.", 120, 2);
				if (i.t == 60)
					i.equipe.forEach(f -> f.ir(i.caminhao != null && !i.caminhao.isRemoved() ? Socorro.porta(i.caminhao, i.frente) : i.frente.add(i.dentro.scale(-3)), 0.13));
				if (i.t > 60)
					i.equipe.removeIf(f -> {
						if (f.parada())
							f.discard();
						return f.isRemoved();
					});
				if (i.t == 200)
					Socorro.embora(i.caminhao);
				return i.t < 500;
			}
		}
		return true;
	}

	private static void descer(Incendio i, boolean chegou) {
		Vec3 lado = new Vec3(-i.dentro.z, 0, i.dentro.x), de;
		if (chegou) {
			i.caminhao.prender(true);
			de = Socorro.porta(i.caminhao, i.frente);
		} else { // rua travada: a equipe vem pela calçada
			if (i.caminhao != null)
				i.caminhao.discard();
			i.caminhao = null;
			de = i.frente.add(lado.scale(-18));
		}
		for (int k = 0; k < 3; k++) {
			Pessoa q = Pessoa.de(7301 + k, new String[]{"bombeiro_f_0", "bombeiro_m_1", "bombeiro_m_0"}[k]).naFuncao(k == 0 ? "comandante do resgate" : "resgate");
			FiguraEntity f = FiguraEntity.criar(i.l, de.add(lado.scale((k - 1) * 0.9)), 0, q, FiguraEntity.Pose.EM_PE, false);
			if (f != null) {
				f.ir(i.frente.add(lado.scale((k - 1) * 1.7)), 0.17);
				f.papel(s -> Rodas.balao(f, "Fique atrás de mim, por favor. Fumaça engana.", 80, 0));
				i.equipe.add(f);
			}
		}
		if (!i.equipe.isEmpty())
			Rodas.balao(i.equipe.getFirst(), "Alguém lá dentro? Não? Então água nele!", 90, 0);
		i.fase(Fase.COMBATE);
	}

	private static void combate(Incendio i) {
		if (i.chamas.isEmpty() || i.t > 1200) {
			i.chamas.forEach(b -> ChamaBlock.apagar(i.l, b));
			i.fase(Fase.FIM);
			return;
		}
		if (i.t % 2 != 0)
			return;
		int k = 0;
		List<BlockPos> alvos = new ArrayList<>(i.chamas);
		alvos.sort(Comparator.comparingDouble(b -> b.getCenter().distanceToSqr(i.frente)));
		for (FiguraEntity f : i.equipe) {
			if (!f.parada())
				continue;
			BlockPos b = alvos.get(k++ % alvos.size());
			f.olhar(b.getCenter());
			Vec3 bico = f.position().add(0, 1.2, 0), d = b.getCenter().subtract(bico);
			for (double s = 0.1; s < 1; s += 0.9 / Math.max(3, d.length() * 1.5)) { // o jato faz um arco
				Vec3 q = bico.add(d.scale(s)).add(0, Math.sin(s * Math.PI) * 0.8, 0);
				i.l.sendParticles(ParticleTypes.SPLASH, q.x, q.y, q.z, 1, 0.05, 0.05, 0.05, 0);
				i.l.sendParticles(ParticleTypes.FALLING_WATER, q.x, q.y, q.z, 1, 0.05, 0.05, 0.05, 0);
			}
			if (i.t % 12 == 0)
				i.l.playSound(null, f.blockPosition(), SoundEvents.GENERIC_SPLASH, SoundSource.NEUTRAL, 0.25F, 1.4F);
		}
		if (k > 0 && i.t % 34 == 0)
			ChamaBlock.apagar(i.l, alvos.getFirst());
	}

	private static void acabar(Incendio i) {
		for (BlockPos b : i.chamas)
			if (i.l.isLoaded(b))
				ChamaBlock.apagar(i.l, b);
		i.gente.forEach(Entity::discard);
		i.equipe.forEach(Entity::discard);
		Socorro.embora(i.caminhao);
		for (ServerPlayer p : i.l.players())
			if (i.ajudaram.contains(p.getUUID()) && Moralidade.pronto(p, "ajudou_incendio", 12000)) {
				Moralidade.ganhoRotina(p, 2, "Ajudou num incêndio");
				p.getData(RegistroConvivio.VINCULOS).de(i.dona.id()).aproximar(15);
			}
		if (!i.ajudaram.isEmpty())
			Cidades.noticiar(i.l, i.frente, "Pegou fogo na casa de " + i.dona.nome() + ", e gente da rua ajudou a apagar.");
	}

	// ================================================================ Conversa

	private static void falar(Incendio i, FiguraEntity f, Pessoa q, ServerPlayer p) {
		if (!Estados.encarnado(p)) {
			Rodas.balao(f, "De repente me deu uma calma... Vai dar tudo certo.", 90, 2);
			return;
		}
		int c = p.getData(RegistroConvivio.VINCULOS).de(q.id()).confianca();
		Conversas.roteiro(p, f, q, "mora aqui", () -> quadro(i, q, p, c, i.fase == Fase.FIM ? "Obrigad" + (q.mulher() ? "a" : "o") + " por ficar com a gente." : "Foi a panela no fogão. Saí um minuto só! Estamos todos aqui fora, só falta apagar.", ""));
	}

	private static Dialogo.Quadro quadro(Incendio i, Pessoa q, ServerPlayer p, int c, String fala, String motivo) {
		List<Dialogo.Opcao> o = new ArrayList<>();
		if (i.fase != Fase.FIM && !i.comExtintor.contains(p.getUUID()))
			o.add(new Dialogo.Opcao(Atitude.PRATICA, "Tem extintor? O fogo ainda está pequeno.", -1, () -> {
				i.comExtintor.add(p.getUUID());
				p.getInventory().placeItemBackInInventory(new ItemStack(RegistroComercio.EXTINTOR.get()));
				return quadro(i, q, p, c, "O do corredor! Toma. Mire na base da chama e não entre se a fumaça baixar.", "Segure o clique com o extintor na mão. Se o fogo crescer, saia: bens se refazem.");
			}));
		if (i.fase != Fase.FIM)
			o.add(new Dialogo.Opcao(Atitude.CURIOSA, "Já ligaram para os bombeiros?", -1, () -> quadro(i, q, p, c, "Já, no 193. Disseram para não voltar por nada, nem pelos documentos.", "Em incêndio: sair, avisar, ligar 193 e não voltar.")));
		o.add(new Dialogo.Opcao(Atitude.GENTIL, "Respira. O importante é que vocês estão bem.", -1, () -> {
			p.getData(RegistroConvivio.VINCULOS).de(q.id()).aproximar(5);
			return new Dialogo.Quadro("É... Eu estava pensando na televisão. Olha que bobagem.", "Confiança +5.", c, List.of());
		}));
		o.add(new Dialogo.Opcao(Atitude.SAIR, "Força aí.", -1, () -> new Dialogo.Quadro("Valeu.", "", c, List.of())));
		return new Dialogo.Quadro(fala, motivo, c, o);
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent e) {
		atual = null;
		proximo = -1;
	}
}
