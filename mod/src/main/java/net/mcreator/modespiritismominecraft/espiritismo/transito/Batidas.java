package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Vinculo;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

/**
 * Batida leve com o socorro completo: susto, vizinhos que param, ambulância que abre caminho, equipe com a maca e hospital. Do
 * outro lado, amigos espirituais amparam quem se feriu; só os vê quem os percebe. Uma de cada vez, sem sangue e sem morte.
 */
@EventBusSubscriber
public final class Batidas {
	private static final int MINIMO = 6000, VARIA = 8000;
	private static final double LONGE = 130;

	enum Fase {
		VAI_BATER, SUSTO, ESPERA, CHEGANDO, CUIDADO, VOLTA, FIM
	}

	static final class Ocorrencia {
		final ServerLevel l;
		final Gerente g;
		final CarroTransitoEntity a, b;
		Fase fase = Fase.VAI_BATER;
		int t;
		Vec3 lugar, rumo, direita;
		Pessoa quem, motorista;
		@Nullable FiguraEntity ferido, outro, maca;
		final List<FiguraEntity> equipe = new ArrayList<>(), amigos = new ArrayList<>();
		@Nullable CarroTransitoEntity ambulancia;
		boolean chamada;
		final Set<UUID> ajudaram = new HashSet<>();

		Ocorrencia(ServerLevel l, Gerente g, CarroTransitoEntity a, CarroTransitoEntity b) {
			this.l = l;
			this.g = g;
			this.a = a;
			this.b = b;
		}

		void fase(Fase f) {
			fase = f;
			t = 0;
		}

		List<FiguraEntity> todos() {
			List<FiguraEntity> r = new ArrayList<>(equipe);
			r.addAll(amigos);
			for (FiguraEntity f : new FiguraEntity[]{ferido, outro, maca})
				if (f != null)
					r.add(f);
			return r;
		}
	}

	private static @Nullable Ocorrencia atual;
	private static long proxima = -1;

	private Batidas() {
	}

	/** Nome da etapa em andamento, ou "" (ferramenta de testes e robô). */
	public static String etapa() {
		return atual == null ? "" : atual.fase.name();
	}

	/** Onde está acontecendo, ou null. */
	@Nullable
	public static Vec3 onde() {
		return atual == null ? null : atual.lugar != null ? atual.lugar : atual.b.position();
	}

	// ================================================================ Começo

	@SubscribeEvent
	public static void aoPassarTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel l))
			return;
		if (atual != null) {
			if (atual.l == l && !andar(atual)) {
				atual = null;
				proxima = l.getGameTime() + MINIMO + l.getRandom().nextInt(VARIA);
			}
			return;
		}
		if (Transito.gerente == null || Transito.gerente.carros.isEmpty() || l.getGameTime() % 20 != 3 || !ConfigTransito.batidas())
			return;
		long agora = l.getGameTime();
		if (proxima < 0 || proxima - agora > MINIMO + VARIA)
			proxima = agora + MINIMO / 2 + l.getRandom().nextInt(VARIA);
		if (agora >= proxima)
			for (ServerPlayer p : l.players())
				if (!p.isSpectator() && procurar(l, Transito.gerente, p.position()))
					return;
	}

	/** Dois carros seguidos na mesma rua, perto do ponto: o da frente freia, o de trás está distraído. */
	private static boolean procurar(ServerLevel l, Gerente g, Vec3 p) {
		for (CarroTransitoEntity a : g.carros) {
			double d = Pessoas.plano(a.position(), p);
			if (d < 10 || d > 52 || !serve(l, a))
				continue;
			for (CarroTransitoEntity b : g.carros) {
				if (b == a || !serve(l, b) || !b.trecho().id().equals(a.trecho().id()) || b.velocidade() < 0.12)
					continue;
				Vec3 r = a.rumo(), v = a.position().subtract(b.position());
				double folga = v.dot(r) - a.modelo().meioComprimento - b.modelo().meioComprimento;
				if (folga > 1 && folga < 14 && Math.abs(v.x * r.z - v.z * r.x) < 0.8) {
					atual = comecar(l, g, a, b);
					return true;
				}
			}
		}
		return false;
	}

	private static boolean serve(ServerLevel l, CarroTransitoEntity c) {
		if (c.isRemoved() || c.level() != l || c.modelo() == ModeloCarro.ONIBUS || c.modelo().servico() || c.modelo().leve() || !c.trecho().id().startsWith("c:"))
			return false;
		Vec3[] p = c.trecho().pontos(); // no meio do quarteirão, longe dos cruzamentos
		return Pessoas.plano(c.position(), p[p.length - 1]) > 11;
	}

	static Ocorrencia comecar(ServerLevel l, Gerente g, CarroTransitoEntity a, CarroTransitoEntity b) {
		Ocorrencia o = new Ocorrencia(l, g, a, b);
		a.prender(true);
		a.sinais(CarroTransitoEntity.PISCA, true);
		b.distrair(a);
		return o;
	}

	/** Provoca uma batida perto do jogador, criando os dois carros se preciso; false se já há uma ou não há rua. */
	public static boolean provocar(ServerPlayer p) {
		Gerente g = Transito.gerente;
		if (g == null || atual != null)
			return false;
		ServerLevel l = p.level();
		if (procurar(l, g, p.position()))
			return true;
		RandomSource r = l.getRandom();
		for (int i = 0; i < 40; i++) {
			Trecho t = g.vias.sortear(l, p.position(), 14, 46, r, false);
			if (t == null || !t.id().startsWith("c:") || t.pontos().length < 34)
				continue;
			Vec3[] q = t.pontos();
			CarroTransitoEntity b = g.criarCarro(l, t, ModeloCarro.HATCH.aparencia(0x3E74B8, false));
			CarroTransitoEntity a = b == null ? null : g.criarCarro(l, new Trecho(t.id(), java.util.Arrays.copyOfRange(q, 9, q.length), t.velocidade(), false), ModeloCarro.SEDA.aparencia(0xC23B32, false));
			if (a == null) {
				if (b != null)
					b.discard();
				continue;
			}
			atual = comecar(l, g, a, b);
			return true;
		}
		return false;
	}

	// ================================================================ Etapas

	/** @return false quando acabou */
	static boolean andar(Ocorrencia o) {
		o.t++;
		boolean perto = false;
		for (ServerPlayer p : o.l.players())
			perto |= Pessoas.plano(p.position(), o.b.position()) < LONGE;
		if (!perto || o.a.isRemoved() || o.b.isRemoved()) { // ninguém para ver: resolve de uma vez
			if (o.quem != null && o.fase != Fase.FIM)
				Hospital.internar(o.l, o.lugar, o.quem, o.ajudaram);
			encerrar(o);
			return false;
		}
		o.todos().forEach(f -> f.manter(60));
		switch (o.fase) {
			case VAI_BATER -> {
				double folga = Pessoas.plano(o.a.position(), o.b.position()) - o.a.modelo().meioComprimento - o.b.modelo().meioComprimento;
				if (folga <= 0.12)
					bater(o);
				else if (o.t > 160) {
					encerrar(o);
					return false;
				}
			}
			case SUSTO -> susto(o);
			case ESPERA -> espera(o);
			case CHEGANDO -> chegando(o);
			case CUIDADO -> cuidado(o);
			case VOLTA -> volta(o);
			case FIM -> {
				if (o.outro != null && o.outro.parada() && o.t > 5) {
					o.outro.discard();
					o.outro = null;
					o.a.sinais(CarroTransitoEntity.VAZIO, false);
				}
				if (o.outro == null && o.t > 30) {
					encerrar(o);
					return false;
				}
			}
		}
		return true;
	}

	private static void bater(Ocorrencia o) {
		o.b.prender(true);
		o.b.distrair(null);
		o.b.sinais(CarroTransitoEntity.PISCA, true);
		o.rumo = o.b.rumo();
		o.direita = new Vec3(-o.rumo.z, 0, o.rumo.x);
		// Na calçada, logo atrás do carro que bateu: a fila deixa espaço ali.
		o.lugar = o.b.position().subtract(o.rumo.scale(o.b.modelo().meioComprimento + 1.7)).add(o.direita.scale(4.3));
		Vec3 choque = o.b.position().add(o.rumo.scale(o.b.modelo().meioComprimento)).add(0, 0.7, 0);
		o.l.sendParticles(ParticleTypes.POOF, choque.x, choque.y, choque.z, 10, 0.5, 0.2, 0.5, 0.02);
		o.l.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, choque.x, choque.y + 0.4, choque.z, 4, 0.4, 0.1, 0.4, 0.01);
		Sons.junto(o.b, Sons.BATIDA, SoundSource.NEUTRAL, 1F, 1F);
		RandomSource r = o.l.getRandom();
		o.quem = Cidades.sortear(o.l, o.lugar, r, id -> Hospital.internado(o.l, id));
		o.motorista = Cidades.sortear(o.l, o.lugar, r, id -> id == o.quem.id());
		o.fase(Fase.SUSTO);
	}

	private static float yaw(Vec3 d) {
		return (float) Math.toDegrees(Math.atan2(-d.x, d.z));
	}

	private static void susto(Ocorrencia o) {
		if (o.t == 30) {
			o.a.sinais(CarroTransitoEntity.VAZIO, true);
			o.ferido = FiguraEntity.criar(o.l, o.lugar, yaw(o.direita.scale(-1)), o.quem, FiguraEntity.Pose.SENTADA, false);
			o.outro = FiguraEntity.criar(o.l, o.a.position().add(o.direita.scale(1.6)), yaw(o.direita), o.motorista, FiguraEntity.Pose.EM_PE, false);
			if (o.ferido == null || o.outro == null) {
				o.fase(Fase.FIM);
				return;
			}
			o.ferido.papel(p -> falarComFerido(o, p));
			o.outro.papel(p -> motorista(o, p));
			o.outro.ir(o.lugar.add(o.rumo.scale(1.7)), 0.15);
			Rodas.balao(o.ferido, "Ai... Foi só um susto. Mas a minha perna está doendo.", 110, 0);
			for (int i = 0; i < 2; i++) { // o outro lado do socorro
				String v = i == 0 ? "voluntario_f_1" : "voluntario_m_2";
				FiguraEntity e = FiguraEntity.criar(o.l, o.lugar.subtract(o.rumo.scale(i == 0 ? 0.8 : -0.5)).add(o.direita.scale(0.8)), 0, Pessoa.de(7001 + i, v), i == 0 ? FiguraEntity.Pose.AJOELHADA : FiguraEntity.Pose.EM_PE, true);
				if (e != null) {
					e.olhar(o.lugar);
					e.papel(p -> amigo(o, e, p));
					o.amigos.add(e);
				}
			}
		} else if (o.t == 80 && o.outro != null)
			Rodas.balao(o.outro, "Meu Deus! Você está bem? Não se mexe, eu fico aqui.", 100, 0);
		else if (o.t > 40 && o.t % 20 == 0)
			curiosos(o);
		if (o.t == 170 && !o.chamada) {
			o.chamada = true;
			Entity e = o.outro;
			Rodas.balao(e, "Já liguei para o 192. A ambulância está vindo!", 90, 0);
		}
		if (o.chamada && o.t > 60) {
			chamar(o);
			o.fase(Fase.ESPERA);
		}
	}

	/** Até três pessoas param para ver se podem ajudar. */
	private static void curiosos(Ocorrencia o) {
		int n = 0;
		for (PedestreEntity p : o.g.pedestres)
			if (!p.isRemoved() && p.level() == o.l && Pessoas.plano(p.position(), o.lugar) < 11 && Pessoas.plano(p.position(), o.lugar) > 1.6 && !p.procurando() && !Rodas.conversando(p) && n++ < 3)
				p.parar(o.lugar, 45);
	}

	private static void chamar(Ocorrencia o) {
		Gerente g = o.g;
		Trecho destino = g.vias.contraria(o.l, o.b.trecho());
		if (destino == null)
			return;
		List<Trecho> rota = g.vias.chegada(o.l, destino, o.l.getRandom());
		for (int corte : new int[]{0, 24, 40}) {
			Trecho inicio = rota.isEmpty() ? destino : rota.getFirst();
			Vec3[] q = inicio.pontos();
			if (rota.isEmpty() && corte > 0 || q.length - corte < 12)
				break;
			Vias guiada = rota.isEmpty() ? g.vias : new Vias() {
				@Override
				public Trecho sortear(ServerLevel l, Vec3 perto, double min, double max, RandomSource r, boolean calcada) {
					return g.vias.sortear(l, perto, min, max, r, calcada);
				}

				@Override
				public Trecho seguinte(ServerLevel l, Trecho t, RandomSource r, boolean calcada) {
					return t.id().equals(inicio.id()) ? rota.get(1) : t.id().equals(rota.get(1).id()) ? destino : g.vias.seguinte(l, t, r, calcada);
				}
			};
			CarroTransitoEntity c = g.criarCarro(o.l, new Trecho(inicio.id(), java.util.Arrays.copyOfRange(q, corte, q.length), inicio.velocidade(), false), ModeloCarro.AMBULANCIA.aparencia(0xFFFFFF, false), guiada);
			if (c == null)
				continue;
			// Para um pouco depois do ferido, com as portas de trás na direção dele.
			Vec3 alvo = o.lugar.subtract(o.rumo.scale(ModeloCarro.AMBULANCIA.meioComprimento + 1)).subtract(o.direita.scale(9.3));
			if (!c.pararEm(o.l, alvo, 200)) {
				c.discard();
				continue;
			}
			c.sinais(CarroTransitoEntity.SIRENE, true);
			o.ambulancia = c;
			return;
		}
	}

	private static void sirene(Ocorrencia o) {
		if (o.ambulancia == null || o.ambulancia.isRemoved())
			return;
		if (o.t % 58 == 1)
			Sons.junto(o.ambulancia, Sons.SIRENE, SoundSource.NEUTRAL, 0.9F, 1F);
		if (o.t % 10 == 0)
			o.g.vias.abrir(o.l, o.ambulancia.trecho());
	}

	private static void espera(Ocorrencia o) {
		if (o.t % 20 == 0)
			curiosos(o);
		if (o.ferido == null || o.outro == null) {
			o.fase(Fase.FIM);
			return;
		}
		sirene(o);
		if (o.t % 260 == 120)
			Rodas.balao(o.ferido, o.ajudaram.isEmpty() ? "Está demorando ou sou eu que estou com medo?" : "Com companhia, o medo diminui.", 90, o.ajudaram.isEmpty() ? 0 : 2);
		boolean chegou = o.ambulancia != null && o.ambulancia.chegou();
		if (!chegou && o.t < (o.ambulancia == null || o.ambulancia.isRemoved() ? 200 : 1500))
			return;
		Vec3 portas;
		if (chegou) {
			o.ambulancia.prender(true);
			portas = o.ambulancia.position().subtract(o.ambulancia.rumo().scale(ModeloCarro.AMBULANCIA.meioComprimento + 0.8));
		} else { // a rua travou: a equipe vem a pé pela calçada
			if (o.ambulancia != null)
				o.ambulancia.discard();
			o.ambulancia = null;
			portas = o.lugar.subtract(o.rumo.scale(22));
		}
		for (int i = 0; i < 2; i++) {
			FiguraEntity e = FiguraEntity.criar(o.l, portas.add(o.rumo.scale(i == 0 ? -0.8 : 0.8)), 0, Pessoa.de(7101 + i, i == 0 ? "saude_f_1" : "saude_m_0").naFuncao(i == 0 ? "socorrista" : "condutor de ambulância"), FiguraEntity.Pose.EM_PE, false);
			if (e != null) {
				e.ir(o.lugar.add(o.rumo.scale(i == 0 ? -0.95 : 0.8)).subtract(o.direita.scale(0.5)), 0.13);
				e.papel(p -> equipe(e, p));
				o.equipe.add(e);
			}
		}
		o.maca = FiguraEntity.criar(o.l, portas, yaw(o.direita), o.quem, FiguraEntity.Pose.SO_MACA, false);
		if (o.maca == null || o.equipe.isEmpty()) {
			o.fase(Fase.FIM);
			return;
		}
		o.maca.ir(o.lugar.subtract(o.direita.scale(1.7)), 0.12);
		o.outro.ir(o.lugar.add(o.rumo.scale(2.6)), 0.12);
		o.fase(Fase.CHEGANDO);
	}

	private static void chegando(Ocorrencia o) {
		if (!o.maca.parada() && o.t < 400)
			return;
		o.equipe.forEach(e -> e.olhar(o.lugar));
		o.equipe.getFirst().pose(FiguraEntity.Pose.AJOELHADA);
		Rodas.balao(o.equipe.getFirst(), "Oi, " + o.quem.nome() + ". Somos do socorro. Respira comigo, devagar.", 90, 2);
		o.fase(Fase.CUIDADO);
	}

	private static void cuidado(Ocorrencia o) {
		if (o.t == 95)
			Rodas.balao(o.ferido, "A perna dói, mas eu sinto o pé.", 70, 0);
		if (o.t == 165)
			Rodas.balao(o.equipe.getLast(), "Ótimo sinal. Vamos com calma até o hospital.", 70, 2);
		if (o.t < 225)
			return;
		o.ferido.discard();
		o.ferido = null;
		o.maca.visual(o.quem.visual());
		o.maca.pose(FiguraEntity.Pose.NA_MACA);
		o.equipe.forEach(e -> e.pose(FiguraEntity.Pose.EM_PE));
		boolean carro = o.ambulancia != null && !o.ambulancia.isRemoved();
		Vec3 para = carro ? o.ambulancia.position().subtract(o.ambulancia.rumo().scale(ModeloCarro.AMBULANCIA.meioComprimento + 0.9)) : o.lugar.subtract(o.rumo.scale(24));
		Vec3 d = para.subtract(o.maca.position()).multiply(1, 0, 1).normalize();
		o.maca.ir(para, 0.11);
		for (int i = 0; i < o.equipe.size(); i++)
			o.equipe.get(i).ir(para.add(d.scale(i == 0 ? -1.7 : 1.2)), 0.11);
		for (FiguraEntity e : o.amigos) { // vão junto
			e.pose(FiguraEntity.Pose.EM_PE);
			e.ir(para.add(o.direita.scale(0.9)), 0.11);
		}
		o.fase(Fase.VOLTA);
	}

	private static void volta(Ocorrencia o) {
		if (!o.maca.parada() && o.t < 500)
			return;
		o.equipe.forEach(Entity::discard);
		o.amigos.forEach(Entity::discard);
		o.equipe.clear();
		o.amigos.clear();
		o.maca.discard();
		o.maca = null;
		if (o.ambulancia != null && !o.ambulancia.isRemoved()) {
			o.ambulancia.prender(false);
			o.ambulancia.seguirViagem();
			Sons.junto(o.ambulancia, Sons.SIRENE, SoundSource.NEUTRAL, 0.9F, 1F);
		}
		Hospital.internar(o.l, o.lugar, o.quem, o.ajudaram);
		if (o.outro != null) {
			Rodas.balao(o.outro, "Vai ficar tudo bem. Vou avisar a família e passo no hospital.", 100, 2);
			o.outro.ir(o.a.position().add(o.direita.scale(1.5)), 0.13);
		}
		for (ServerPlayer p : o.l.players())
			if (o.ajudaram.contains(p.getUUID()))
				p.sendSystemMessage(net.minecraft.network.chat.Component.literal(o.quem.nomeCompleto() + " foi para o Hospital Geral da cidade. Que tal uma visita?").withStyle(net.minecraft.ChatFormatting.AQUA));
		o.fase(Fase.FIM);
	}

	private static void encerrar(Ocorrencia o) {
		o.todos().forEach(Entity::discard);
		for (CarroTransitoEntity c : new CarroTransitoEntity[]{o.a, o.b}) {
			c.distrair(null);
			c.prender(false);
			c.sinais(CarroTransitoEntity.PISCA | CarroTransitoEntity.VAZIO, false);
		}
		if (o.ambulancia != null && !o.ambulancia.isRemoved()) {
			o.ambulancia.prender(false);
			o.ambulancia.seguirViagem();
		}
	}

	// ================================================================ Conversas

	private static Dialogo.Quadro quadro(int confianca, String fala, String motivo, List<Dialogo.Opcao> o) {
		return new Dialogo.Quadro(fala, motivo, confianca, o);
	}

	private static void falarComFerido(Ocorrencia o, ServerPlayer p) {
		if (!Estados.encarnado(p)) {
			Conversas.roteiro(p, o.ferido, o.quem, "ferimento leve", () -> quadro(0, "(" + o.quem.nome() + " não vê você. Está com medo e repete baixinho: \"Vai passar, vai passar.\")", "", List.of(
					new Dialogo.Opcao(Atitude.GENTIL, "(Inspirar calma)", -1, () -> {
						Rodas.balao(o.ferido, "Engraçado... Me deu uma paz agora.", 80, 2);
						return quadro(0, "(A respiração vai ficando mais lenta. " + o.quem.nome() + " não sabe por quê.)", "Os Espíritos influem nos pensamentos mais do que imaginamos (O Livro dos Espíritos, q. 459). Sugerem; não obrigam.", List.of());
					}), new Dialogo.Opcao(Atitude.SILENCIO, "(Orar com os amigos que amparam)", -1, () -> quadro(0, "(Vocês oram juntos. A sirene já se ouve ao longe.)", "", List.of())))));
			return;
		}
		Vinculo v = p.getData(RegistroConvivio.VINCULOS).de(o.quem.id());
		Conversas.roteiro(p, o.ferido, o.quem, "ferimento leve", () -> socorrer(o, p, v, EnumSet.noneOf(Atitude.class), "Oi... Você viu o que houve? Eu não vi nada, só o barulho. A minha perna dói.", ""));
	}

	private static void ajudou(Ocorrencia o, ServerPlayer p, Vinculo v, int quanto) {
		v.aproximar(quanto);
		if (o.ajudaram.add(p.getUUID()) && Moralidade.pronto(p, "socorro_na_rua", 6000))
			Moralidade.ganhoRotina(p, 2, "Ajudou " + o.quem.nome() + " depois de uma batida");
	}

	/** O que se deve (e o que não se deve) fazer até a equipe chegar. */
	private static Dialogo.Quadro socorrer(Ocorrencia o, ServerPlayer p, Vinculo v, Set<Atitude> feito, String fala, String motivo) {
		List<Dialogo.Opcao> l = new ArrayList<>();
		if (!o.chamada)
			l.add(new Dialogo.Opcao(Atitude.PRATICA, "Vou ligar para o 192 agora.", -1, () -> {
				o.chamada = true;
				ajudou(o, p, v, 8);
				return socorrer(o, p, v, feito, "Obrigad" + (o.quem.mulher() ? "a" : "o") + ". Eu nem lembrava o número.", "Confiança +8. No Brasil, o SAMU atende pelo 192, de graça. Diga onde é, o que houve e se a pessoa responde.");
			}));
		if (!feito.contains(Atitude.GENTIL))
			l.add(new Dialogo.Opcao(Atitude.GENTIL, "Estou aqui com você. Vamos respirar devagar.", -1, () -> {
				feito.add(Atitude.GENTIL);
				ajudou(o, p, v, 10);
				return socorrer(o, p, v, feito, "Devagar... Está bem. Fica aqui até eles chegarem?", "Confiança +10. Acalmar e fazer companhia já é primeiro socorro.");
			}));
		if (!feito.contains(Atitude.CURIOSA))
			l.add(new Dialogo.Opcao(Atitude.CURIOSA, "Quer que eu ajude você a se levantar?", -1, () -> {
				feito.add(Atitude.CURIOSA);
				return socorrer(o, p, v, feito, "Acho melhor não... Quando mexo, dói mais.", "Isso mesmo: não se movimenta quem se feriu, a não ser que haja perigo no lugar.");
			}));
		if (!feito.contains(Atitude.NEUTRA))
			l.add(new Dialogo.Opcao(Atitude.NEUTRA, "Toma um pouco de água.", -1, () -> {
				feito.add(Atitude.NEUTRA);
				return socorrer(o, p, v, feito, "Melhor eu perguntar à equipe antes, não é?", "Boa intenção, mas não se dá água, comida ou remédio a quem vai ser examinado.");
			}));
		if (!feito.contains(Atitude.SILENCIO))
			l.add(new Dialogo.Opcao(Atitude.SILENCIO, "(Segurar a mão e orar em silêncio)", -1, () -> {
				feito.add(Atitude.SILENCIO);
				ajudou(o, p, v, 6);
				o.l.sendParticles(ParticleTypes.END_ROD, o.lugar.x, o.lugar.y + 1.2, o.lugar.z, 6, 0.4, 0.3, 0.4, 0.01);
				return socorrer(o, p, v, feito, "Não sei o que você fez, mas parou de tremer aqui dentro.", "Confiança +6. A prece ampara; quem trata é a equipe de saúde.");
			}));
		l.add(new Dialogo.Opcao(Atitude.SAIR, "Força. A ajuda já vem.", -1, () -> quadro(v.confianca(), "Valeu. De verdade.", "", List.of())));
		return quadro(v.confianca(), fala, motivo, l);
	}

	private static void motorista(Ocorrencia o, ServerPlayer p) {
		if (!Estados.encarnado(p) || o.outro == null)
			return;
		Vinculo v = p.getData(RegistroConvivio.VINCULOS).de(o.motorista.id());
		Conversas.roteiro(p, o.outro, o.motorista, "motorista", () -> quadro(v.confianca(), "Eu freei por causa de um cachorro. O carro de trás não viu. De quem é a culpa? Nem sei mais.", "", List.of(
				new Dialogo.Opcao(Atitude.SINCERA, "Agora importa mais quem se machucou. A culpa a gente conversa depois.", -1, () -> {
					v.aproximar(6);
					return quadro(v.confianca(), "Tem razão. Lata a gente desamassa. Vou ficar ao lado de " + o.quem.nome() + ".", "Confiança +6.", List.of());
				}), new Dialogo.Opcao(Atitude.GENTIL, "E você, se machucou?", -1, () -> {
					v.aproximar(6);
					return quadro(v.confianca(), "Só as mãos que não param de tremer. Obrigad" + (o.motorista.mulher() ? "a" : "o") + " por perguntar.", "Confiança +6.", List.of());
				}), new Dialogo.Opcao(Atitude.SAIR, "Vou ver se precisam de ajuda.", -1, () -> quadro(v.confianca(), "Vai, sim. Quanto mais gente ajudando, melhor.", "", List.of())))));
	}

	private static void equipe(FiguraEntity e, ServerPlayer p) {
		if (Estados.encarnado(p))
			Rodas.balao(e, "Obrigada por abrir espaço. Assim a gente trabalha melhor.", 80, 0);
	}

	private static void amigo(Ocorrencia o, FiguraEntity e, ServerPlayer p) {
		Conversas.roteiro(p, e, e.pessoa(), "Espírito amigo", () -> quadro(0, "Que bom que você nos vê. Chegamos antes da sirene. " + o.quem.nome() + " tem quem o ame dos dois lados.".replace(" o ame", o.quem.mulher() ? " a ame" : " o ame"), "", List.of(
				new Dialogo.Opcao(Atitude.CURIOSA, "Por que não impediram a batida?", -1, () -> quadro(0, "Avisamos os dois: um pressentimento, uma vontade de ir mais devagar. Mas cada um dirige a própria vida. O que nunca falta é o amparo depois.",
						"Os bons Espíritos aconselham e sustentam, sem tirar a liberdade de ninguém (O Livro dos Espíritos, q. 495 e 501). Um acidente não é castigo.", List.of())),
				new Dialogo.Opcao(Atitude.PRATICA, "Como posso ajudar?", -1, () -> quadro(0, "Como se ajuda aí: chame a equipe, fale com calma, fique por perto. A sua mão ele sente mais do que a nossa.".replace(" ele ", o.quem.mulher() ? " ela " : " ele "), "", List.of())))));
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		atual = null;
		proxima = -1;
	}
}
