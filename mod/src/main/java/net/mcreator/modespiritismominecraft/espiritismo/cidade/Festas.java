package net.mcreator.modespiritismominecraft.espiritismo.cidade;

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
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;

/** Festa de bairro no parque, ao entardecer. O convite fica guardado no jogador; nenhum bloco é colocado. */
@EventBusSubscriber
public final class Festas {
	public static final int COMECO = 10500, FIM = 13500;
	private static final int PESSOAS = 8;
	/** Melodia própria, em semitons a partir do fá sustenido do bloco musical (-1 = pausa); baixo a cada quatro notas. */
	private static final int[] MELODIA = {8, 12, 15, -1, 13, 12, 10, -1, 8, 10, 12, 8, 10, -1, 5, -1, 8, 12, 15, 17, 15, -1, 12, 13, 12, 10, 8, 10, 8, -1, -1, -1}, BAIXO = {8, 13, 10, 15, 8, 13, 15, 8};
	private static final String[] FALAS = {"Fui eu que fiz o bolo. Pode repetir!", "Essa música é do tempo da minha avó.", "Você veio! Agora a festa está completa.", "Eu não sei dançar. Mas quem é que está olhando?", "Trouxe suco, copo e a família inteira.",
			"Coisa boa é vizinho que vira amigo.", "Quem ficou sozinho em casa? Vamos chamar!", "Mais uma! Só mais uma música!"};

	private static final List<FiguraEntity> GENTE = new ArrayList<>();
	private static @Nullable Vec3 roda;
	/** Por que a última festa não começou (para o robô de testes). */
	public static String porque = "";

	private Festas() {
	}

	private static int hora(ServerLevel l) {
		return (int) Math.floorMod(l.getOverworldClockTime(), 24000L);
	}

	public static boolean podeConvidar(ServerPlayer p) {
		return hora(p.level()) < COMECO - 1500 && DadosNarrativa.valor(p, "festa_dia", -1) < Cidades.dia(p.level()) && parque(p.level(), p.position()) != null;
	}

	@Nullable
	private static int[] parque(ServerLevel l, Vec3 p) {
		Malha.Cidade c = Metropoles.em(l, BlockPos.containing(p));
		return c == null ? null : Urbanismo.de(c).maisPerto(Modelo.PARQUE, p.x, p.z);
	}

	/** Guarda o convite e devolve onde e quando será. */
	public static String marcar(ServerPlayer p) {
		ServerLevel l = p.level();
		int[] q = parque(l, p.position());
		if (q == null)
			return "Eu te aviso quando marcarem o dia.";
		boolean hoje = hora(l) < FIM - 500;
		DadosNarrativa.definir(p, "festa_dia", Cidades.dia(l) + (hoje ? 0 : 1));
		DadosNarrativa.definir(p, "festa_x", q[0]);
		DadosNarrativa.definir(p, "festa_z", q[1]);
		return "É " + (hoje ? "hoje" : "amanhã") + ", ao entardecer, no parque (" + q[0] + ", " + q[1] + ").";
	}

	@SubscribeEvent
	public static void aoPassarTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel l) || l.dimension() != net.minecraft.world.level.Level.OVERWORLD)
			return;
		if (roda != null && !GENTE.isEmpty() && GENTE.getFirst().level() == l)
			tocar(l, roda);
		if (l.getGameTime() % 20 != 11)
			return;
		int h = hora(l);
		if (h < COMECO || h > FIM) {
			porque = "fora da hora: " + h;
			acabar();
			return;
		}
		for (ServerPlayer p : l.players()) {
			if (DadosNarrativa.valor(p, "festa_dia", -1) != Cidades.dia(l)) {
				porque = "convite para o dia " + DadosNarrativa.valor(p, "festa_dia", -1) + ", hoje é " + Cidades.dia(l);
				continue;
			}
			long x = DadosNarrativa.valor(p, "festa_x", 0), z = DadosNarrativa.valor(p, "festa_z", 0);
			if (Math.hypot(p.getX() - x, p.getZ() - z) > 64 || Metropoles.em(l, p.blockPosition()) == null) {
				porque = "longe do parque: " + p.blockPosition().toShortString() + " para " + x + ", " + z;
				continue;
			}
			if (GENTE.isEmpty() && !comecar(l, (int) x, (int) z))
				return;
			GENTE.removeIf(FiguraEntity::isRemoved);
			GENTE.forEach(f -> f.manter(80));
			if (roda != null && p.position().distanceTo(roda) < 12 && !GENTE.isEmpty())
				participar(p);
			return;
		}
		acabar();
	}

	/** Começa a festa agora no parque mais próximo (ferramenta de testes e robô). */
	public static boolean agora(ServerPlayer p) {
		int[] q = parque(p.level(), p.position());
		if (q == null)
			return false;
		DadosNarrativa.definir(p, "festa_dia", Cidades.dia(p.level()));
		DadosNarrativa.definir(p, "festa_x", q[0]);
		DadosNarrativa.definir(p, "festa_z", q[1]);
		return true;
	}

	/** Centro da roda, ou null se não há festa. */
	@Nullable
	public static Vec3 onde() {
		return roda;
	}

	private static boolean comecar(ServerLevel l, int x, int z) {
		Malha.Cidade c = Metropoles.em(l, new BlockPos(x, 0, z));
		Urbanismo.Lote o = c == null ? null : Urbanismo.de(c).lotePerto(x, z);
		if (o == null)
			return false;
		int y = Metropoles.piso(l, c) + 1;
		Vec3 melhor = null;
		int lugares = 0;
		// Do portão para dentro, o ponto com mais espaço em volta.
		var lado = o.frente().getClockWise();
		for (int k = 4; k <= 44 && lugares < PESSOAS; k += 2)
			for (int s = 0; s <= 36 && lugares < PESSOAS; s += 2) {
			int d = s % 4 == 0 ? s / 2 : -(s + 2) / 2; // do meio para os lados
			Vec3 m = new Vec3(x + 0.5 - o.frente().getStepX() * k + lado.getStepX() * d, y, z + 0.5 - o.frente().getStepZ() * k + lado.getStepZ() * d);
			int n = 0;
			for (int i = 0; i < PESSOAS; i++)
				n += livre(l, lugar(m, i)) ? 1 : 0;
			if (n > lugares) {
				lugares = n;
				melhor = m;
			}
		}
		if (melhor == null || lugares < 4) {
			porque = "só " + lugares + " lugares livres no parque (piso " + y + ")";
			return false;
		}
		Set<Long> ja = new HashSet<>();
		for (int i = 0; i < PESSOAS; i++) {
			Vec3 p = lugar(melhor, i);
			if (!livre(l, p))
				continue;
			Pessoa q = Cidades.sortear(l, p, l.getRandom(), id -> ja.contains(id) || Hospital.internado(l, id));
			ja.add(q.id());
			FiguraEntity f = FiguraEntity.criar(l, p, 0, q, FiguraEntity.Pose.FESTA, false);
			if (f == null)
				continue;
			f.olhar(melhor);
			f.papel(sp -> {
				if (!Estados.encarnado(sp))
					return;
				Rodas.balao(f, FALAS[l.getRandom().nextInt(FALAS.length)], 80, 2);
				if (Moralidade.pronto(sp, "festa_" + q.id(), 6000))
					sp.getData(RegistroConvivio.VINCULOS).de(q.id()).aproximar(3);
			});
			GENTE.add(f);
		}
		porque = GENTE.isEmpty() ? "o parque ainda não estava carregado" : "";
		roda = GENTE.isEmpty() ? null : melhor;
		return roda != null;
	}

	private static Vec3 lugar(Vec3 meio, int i) {
		double a = Math.PI * 2 * i / PESSOAS;
		return meio.add(Math.cos(a) * 3.4, 0, Math.sin(a) * 3.4);
	}

	public static boolean livre(ServerLevel l, Vec3 p) {
		BlockPos b = BlockPos.containing(p);
		return l.isLoaded(b) && l.getBlockState(b).getCollisionShape(l, b).isEmpty() && l.getBlockState(b.above()).getCollisionShape(l, b.above()).isEmpty() && l.getBlockState(b.below()).isFaceSturdy(l, b.below(), net.minecraft.core.Direction.UP);
	}

	private static void participar(ServerPlayer p) {
		int d = Cidades.dia(p.level());
		if (DadosNarrativa.valor(p, "festa_foi", -1) == d)
			return;
		DadosNarrativa.definir(p, "festa_foi", d);
		if (Estados.encarnado(p))
			Moralidade.ganhoRotina(p, 1, "Festejou com os vizinhos");
		p.sendOverlayMessage(net.minecraft.network.chat.Component.literal("A festa do bairro: conviver também é aprender (O Livro dos Espíritos, q. 766)."));
		Cidades.noticiar(p.level(), p.position(), "A festa no parque foi boa demais. Teve até quem não sabia dançar dançando.");
	}

	private static void tocar(ServerLevel l, Vec3 p) {
		long t = l.getGameTime();
		if (t % 4 != 0)
			return;
		int k = (int) (t / 4 % (MELODIA.length * 2)), n = MELODIA[k % MELODIA.length];
		if (n >= 0)
			l.playSound(null, p.x, p.y + 1, p.z, k < MELODIA.length ? SoundEvents.NOTE_BLOCK_GUITAR.value() : SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.RECORDS, 0.9F, (float) Math.pow(2, (n - 12) / 12.0));
		if (k % 4 == 0)
			l.playSound(null, p.x, p.y + 1, p.z, SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.RECORDS, 0.7F, (float) Math.pow(2, (BAIXO[k / 4 % BAIXO.length] - 12) / 12.0));
		if (k % 2 == 0)
			l.playSound(null, p.x, p.y + 1, p.z, SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.RECORDS, 0.35F, 1F);
		if (k % 8 == 0)
			l.sendParticles(ParticleTypes.NOTE, p.x, p.y + 2.3, p.z, 3, 1.5, 0.3, 1.5, 0.5);
	}

	private static void acabar() {
		GENTE.forEach(FiguraEntity::discard);
		GENTE.clear();
		roda = null;
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		GENTE.clear();
		roda = null;
	}
}
