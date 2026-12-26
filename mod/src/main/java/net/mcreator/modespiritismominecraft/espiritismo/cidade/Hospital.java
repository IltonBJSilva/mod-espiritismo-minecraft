package net.mcreator.modespiritismominecraft.espiritismo.cidade;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Vinculo;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.itens.RegistroMoveis;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

/**
 * Quem se feriu numa batida fica internado de dois a três dias no hospital da cidade, recebe visitas e volta para casa. O mundo
 * guarda a lista; as pessoas nas camas só existem enquanto há um jogador por perto.
 */
@EventBusSubscriber
public final class Hospital {
	/** Ferido leve: ninguém morre. {@code amigos}: jogadores que ajudaram ou visitaram e ainda não receberam o agradecimento. */
	public record Internado(long pessoa, int rx, int rz, int alta, List<UUID> amigos, List<UUID> visitaram, int diaVisita) {
		static final Codec<Internado> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.LONG.fieldOf("pessoa").forGetter(Internado::pessoa), Codec.INT.fieldOf("rx").forGetter(Internado::rx),
				Codec.INT.fieldOf("rz").forGetter(Internado::rz), Codec.INT.fieldOf("alta").forGetter(Internado::alta), UUIDUtil.STRING_CODEC.listOf().fieldOf("amigos").forGetter(Internado::amigos),
				UUIDUtil.STRING_CODEC.listOf().fieldOf("visitaram").forGetter(Internado::visitaram), Codec.INT.fieldOf("dia_visita").forGetter(Internado::diaVisita)).apply(i, Internado::new));
	}

	private static final int TETO = 24, LEITOS = 4, ESQUECE = 12;
	private static final double PERTO = 56;
	private static final Map<Long, FiguraEntity> NAS_CAMAS = new HashMap<>();
	private static final Map<Long, FiguraEntity> COMPANHIA = new HashMap<>();
	private static final Map<Malha.Cidade, List<BlockPos>> CAMAS = new HashMap<>();

	private Hospital() {
	}

	// ================================================================ Lista

	private static List<Internado> lista(ServerLevel l) {
		return l.getData(RegistroCidade.INTERNADOS);
	}

	public static boolean internado(ServerLevel l, long id) {
		int d = Cidades.dia(l);
		for (Internado i : lista(l))
			if (i.pessoa == id && d < i.alta)
				return true;
		return false;
	}

	public static int quantos(ServerLevel l) {
		int d = Cidades.dia(l);
		return (int) lista(l).stream().filter(i -> d < i.alta).count();
	}

	public static void internar(ServerLevel l, Vec3 onde, Pessoa p, Set<UUID> ajudaram) {
		List<Malha.Cidade> c = Metropoles.perto(l, BlockPos.containing(onde));
		int rx = c.isEmpty() ? 0 : c.getFirst().rx(), rz = c.isEmpty() ? 0 : c.getFirst().rz();
		List<Internado> v = new ArrayList<>(lista(l));
		v.removeIf(i -> i.pessoa == p.id());
		v.add(new Internado(p.id(), rx, rz, Cidades.dia(l) + 2 + l.getRandom().nextInt(2), List.copyOf(ajudaram), List.of(), -1));
		while (v.size() > TETO)
			v.removeFirst();
		l.setData(RegistroCidade.INTERNADOS, v);
		Cidades.noticiar(l, onde, p.nomeCompleto() + " se feriu de leve numa batida e está no hospital. Vai ficar bem.");
	}

	private static void trocar(ServerLevel l, Internado antes, @Nullable Internado depois) {
		List<Internado> v = new ArrayList<>(lista(l));
		int k = v.indexOf(antes);
		if (k < 0)
			return;
		if (depois == null)
			v.remove(k);
		else
			v.set(k, depois);
		l.setData(RegistroCidade.INTERNADOS, v);
	}

	/** Alguém que já teve alta, mora por aqui e quer agradecer a este jogador; ao devolver, considera agradecido. */
	@Nullable
	public static Pessoa querAgradecer(ServerLevel l, ServerPlayer p) {
		for (Internado i : lista(l))
			if (Cidades.dia(l) >= i.alta && i.amigos.contains(p.getUUID()) && Cidades.mora(l, p.position(), i.pessoa))
				return Pessoa.de(i.pessoa);
		return null;
	}

	public static void agradeceu(ServerLevel l, long pessoa, UUID jogador) {
		for (Internado i : List.copyOf(lista(l)))
			if (i.pessoa == pessoa)
				trocar(l, i, new Internado(i.pessoa, i.rx, i.rz, i.alta, i.amigos.stream().filter(u -> !u.equals(jogador)).toList(), i.visitaram, i.diaVisita));
	}

	/** Adianta a alta de todos (ferramenta de testes). */
	public static void darAlta(ServerLevel l) {
		int d = Cidades.dia(l);
		l.setData(RegistroCidade.INTERNADOS, lista(l).stream().map(i -> new Internado(i.pessoa, i.rx, i.rz, Math.min(i.alta, d), i.amigos, i.visitaram, i.diaVisita)).toList());
	}

	// ================================================================ Camas

	@SubscribeEvent
	public static void aoPassarTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel l) || l.getGameTime() % 20 != 7 || lista(l).isEmpty())
			return;
		int d = Cidades.dia(l);
		for (Internado i : List.copyOf(lista(l))) {
			if (d >= i.alta) {
				FiguraEntity f = NAS_CAMAS.remove(i.pessoa);
				if (f != null)
					Cidades.noticiar(l, f.position(), Pessoa.de(i.pessoa).nomeCompleto() + " teve alta e voltou para casa.");
				if (i.amigos.isEmpty() || d > i.alta + ESQUECE)
					trocar(l, i, null);
			}
		}
		for (ServerPlayer p : l.players()) {
			Malha.Cidade c = Metropoles.em(l, p.blockPosition());
			if (c == null)
				continue;
			int[] h = Urbanismo.de(c).maisPerto(Modelo.HOSPITAL_GERAL, p.getX(), p.getZ());
			if (h == null || Math.hypot(h[0] - p.getX(), h[1] - p.getZ()) > PERTO)
				continue;
			ocupar(l, c, h, d);
		}
	}

	private static void ocupar(ServerLevel l, Malha.Cidade c, int[] h, int d) {
		List<BlockPos> camas = CAMAS.get(c);
		if (camas == null) {
			camas = camas(l, c, h);
			if (camas == null)
				return;
			CAMAS.put(c, camas);
		}
		int n = 0;
		for (Internado i : lista(l)) {
			if (d >= i.alta || i.rx != c.rx() || i.rz != c.rz() || n >= Math.min(LEITOS, camas.size()))
				continue;
			BlockPos cama = camas.get(n++);
			BlockState s = l.getBlockState(cama);
			FiguraEntity f = NAS_CAMAS.get(i.pessoa);
			if (f != null && !f.isRemoved()) {
				f.manter(100);
				manter(COMPANHIA.get(i.pessoa));
				continue;
			}
			if (!(s.getBlock() instanceof BedBlock)) {
				CAMAS.remove(c);
				return;
			}
			// A cama ocupa dois blocos: a pessoa fica no meio, com a cabeça no travesseiro.
			Vec3 frente = s.getValue(BedBlock.FACING).getUnitVec3(), meio = Vec3.atBottomCenterOf(cama).subtract(frente.scale(0.5)).add(0, 0.56, 0);
			Pessoa p = Pessoa.de(i.pessoa);
			f = FiguraEntity.criar(l, meio, s.getValue(BedBlock.FACING).toYRot(), p, FiguraEntity.Pose.DEITADA, false);
			if (f == null)
				return;
			FiguraEntity eu = f;
			f.papel(sp -> visitar(sp, eu, i.pessoa));
			NAS_CAMAS.put(i.pessoa, f);
			if (n % 2 == 1) { // alguém da família faz companhia
				Vec3 lado = frente.yRot((float) Math.PI / 2);
				Vec3 pe = meio.add(lado.scale(1)).subtract(frente.scale(0.4)).add(0, -0.56, 0);
				Pessoa q = Cidades.conhecido(l, meio, p);
				FiguraEntity a = FiguraEntity.criar(l, pe, 0, q, FiguraEntity.Pose.EM_PE, false);
				if (a != null) {
					a.olhar(meio);
					a.papel(sp -> familia(sp, a, p));
					COMPANHIA.put(i.pessoa, a);
				}
			}
		}
	}

	private static void manter(@Nullable FiguraEntity f) {
		if (f != null)
			f.manter(100);
	}

	/** Travesseiros do térreo do hospital, ou null se ainda não está todo carregado. */
	@Nullable
	private static List<BlockPos> camas(ServerLevel l, Malha.Cidade c, int[] h) {
		Urbanismo u = Urbanismo.de(c);
		Urbanismo.Lote o = u.lotePerto(h[0], h[1]);
		if (o == null || o.modelo() != Modelo.HOSPITAL_GERAL)
			return null;
		int x0 = u.mundoX(o.u()), z0 = u.mundoZ(o.v()), y = Metropoles.piso(l, c);
		for (int x = x0; x < x0 + o.a() + 15; x += 16)
			for (int z = z0; z < z0 + o.b() + 15; z += 16)
				if (!l.isLoaded(new BlockPos(Math.min(x, x0 + o.a() - 1), y, Math.min(z, z0 + o.b() - 1))))
					return null;
		List<BlockPos> r = new ArrayList<>();
		for (BlockPos p : BlockPos.betweenClosed(x0, y + 1, z0, x0 + o.a() - 1, y + 3, z0 + o.b() - 1)) {
			BlockState s = l.getBlockState(p);
			if (s.getBlock() instanceof BedBlock && s.getValue(BedBlock.PART) == BedPart.HEAD)
				r.add(p.immutable());
		}
		return r;
	}

	// ================================================================ Visita

	private static Dialogo.Quadro quadro(Vinculo v, String fala, String motivo, List<Dialogo.Opcao> o) {
		return new Dialogo.Quadro(fala, motivo, v.confianca(), o);
	}

	private static Dialogo.Opcao op(Atitude a, String texto, Supplier<Dialogo.Quadro> f) {
		return new Dialogo.Opcao(a, texto, -1, f);
	}

	/** Conta uma visita por dia. */
	private static boolean conta(ServerPlayer sp, long id) {
		int d = Cidades.dia(sp.level());
		for (Internado i : List.copyOf(lista(sp.level())))
			if (i.pessoa == id && !(i.diaVisita == d && i.visitaram.contains(sp.getUUID()))) {
				List<UUID> hoje = new ArrayList<>(i.diaVisita == d ? i.visitaram : List.of()), amigos = new ArrayList<>(i.amigos);
				hoje.add(sp.getUUID());
				if (!amigos.contains(sp.getUUID()))
					amigos.add(sp.getUUID());
				trocar(sp.level(), i, new Internado(i.pessoa, i.rx, i.rz, i.alta, amigos, hoje, d));
				return true;
			}
		return false;
	}

	private static int faltam(ServerLevel l, long id) {
		for (Internado i : lista(l))
			if (i.pessoa == id)
				return Math.max(0, i.alta - Cidades.dia(l));
		return 0;
	}

	private static void visitar(ServerPlayer sp, FiguraEntity f, long id) {
		Pessoa p = f.pessoa();
		Vinculo v = sp.getData(RegistroConvivio.VINCULOS).de(id);
		if (!Estados.encarnado(sp)) {
			Conversas.roteiro(sp, f, p, "em recuperação", () -> quadro(v, "(" + p.nome() + " dorme. Ao lado da cama, amigos espirituais velam em silêncio.)", "", List.of(op(Atitude.SILENCIO, "(Orar junto com eles)",
					() -> quadro(v, "(" + p.nome() + " respira fundo e sorri, sem acordar.)", "A prece ampara quem sofre. Quem trata o corpo é a medicina.", List.of())))));
			return;
		}
		boolean primeira = conta(sp, id);
		if (primeira) {
			v.aproximar(8);
			if (Moralidade.pronto(sp, "visita_hospital", 6000))
				Moralidade.ganhoRotina(sp, 1, "Visitou " + p.nome() + " no hospital");
		}
		int dias = faltam(sp.level(), id);
		String quando = dias <= 1 ? "Amanhã eu volto para casa!" : "O médico disse que em " + dias + " dias eu volto para casa.";
		Conversas.roteiro(sp, f, p, "em recuperação", () -> cabeceira(sp, v, p, (primeira ? "Você veio! Hospital é um lugar comprido quando ninguém aparece. " : "Voltou! Senta aí. ") + quando,
				primeira ? "Confiança +8. Visitar quem está doente é caridade." : "", new boolean[3]));
	}

	private static Dialogo.Quadro cabeceira(ServerPlayer sp, Vinculo v, Pessoa p, String fala, String motivo, boolean[] feito) {
		List<Dialogo.Opcao> o = new ArrayList<>();
		if (!feito[0])
			o.add(op(Atitude.CURIOSA, "Como está a perna?", () -> {
				feito[0] = true;
				return cabeceira(sp, v, p, "Melhor! Foi só uma torção feia. A fisioterapeuta já me fez andar até a janela e voltar.", "", feito);
			}));
		if (!feito[1])
			o.add(op(Atitude.GENTIL, "Trouxe uma coisa para você.", () -> {
				ItemStack i = agrado(sp);
				if (i.isEmpty())
					return cabeceira(sp, v, p, "A sua visita já é o presente. E não ocupa a mesinha.", "Se quiser, traga uma flor ou algo de comer.", feito);
				feito[1] = true;
				boolean flor = !i.has(DataComponents.FOOD);
				i.shrink(1);
				v.aproximar(6);
				return cabeceira(sp, v, p, flor ? "Que linda! Vou pôr na janela, para o quarto inteiro ver." : "Você adivinhou! A comida daqui é boa, mas não tem gosto de casa. Vou perguntar à enfermeira se posso.", "Confiança +6.", feito);
			}));
		if (!feito[2])
			o.add(op(Atitude.SILENCIO, "Posso fazer uma prece por você?", () -> {
				feito[2] = true;
				v.aproximar(3);
				return cabeceira(sp, v, p, p.falar("Pode. ", p) + p.fe() + " Mas prece de amigo eu aceito em qualquer língua.", "A prece ampara e acalma. O tratamento continua com os médicos (O Evangelho segundo o Espiritismo, cap. XXVIII).", feito);
			}));
		o.add(op(Atitude.SAIR, "Melhoras! Até logo.", () -> quadro(v, "Obrigado pela companhia. Quando eu sair daqui, te procuro!".replace("Obrigado", p.mulher() ? "Obrigada" : "Obrigado"), "", List.of())));
		return quadro(v, fala, motivo, o);
	}

	/** Flor ou comida na mão ou na mochila. */
	private static ItemStack agrado(ServerPlayer sp) {
		for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
			ItemStack s = sp.getInventory().getItem(i);
			if (s.is(ItemTags.SMALL_FLOWERS) || s.is(RegistroMoveis.FLOR_GRATIDAO.get()) || s.is(net.minecraft.world.item.Items.APPLE) || s.is(RegistroMoveis.PAO_CASEIRO.get()) || s.is(net.minecraft.world.item.Items.BREAD)
					|| s.is(net.minecraft.world.item.Items.COOKIE))
				return s;
		}
		return ItemStack.EMPTY;
	}

	private static void familia(ServerPlayer sp, FiguraEntity f, Pessoa doente) {
		if (!Estados.encarnado(sp))
			return;
		Vinculo v = sp.getData(RegistroConvivio.VINCULOS).de(f.pessoa().id());
		Conversas.roteiro(sp, f, f.pessoa(), "acompanhante", () -> quadro(v, f.pessoa().falar("Quando o telefone tocou, o meu chão sumiu. Agora já dá até para rir. {outro} é {relacao}, sabia?", doente), "", List.of(op(Atitude.GENTIL,
				"E você, já comeu? Já descansou?", () -> {
					v.aproximar(4);
					return quadro(v, "Ninguém pergunta por quem acompanha... Vou tomar um café. Obrigado por lembrar de mim.".replace("Obrigado", f.pessoa().mulher() ? "Obrigada" : "Obrigado"), "Confiança +4. Quem cuida também precisa de cuidado.", List.of());
				}), op(Atitude.SAIR, "Força! Vai dar tudo certo.", () -> quadro(v, "Vai, sim. Já está dando.", "", List.of())))));
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		NAS_CAMAS.clear();
		COMPANHIA.clear();
		CAMAS.clear();
	}
}
