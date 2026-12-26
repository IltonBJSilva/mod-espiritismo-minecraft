package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.seguranca.ConfigEspiritismo;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Agenda;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Aparencia;

import javax.annotation.Nullable;

import java.util.UUID;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;

/**
 * Povoamento de Nosso Lar por proximidade (§3.5 / §14.2):
 * <ul>
 * <li>Os moradores vêm do {@link Censo} (milhares, um índice por pessoa). Só ganham corpo os que, pelo {@link Horario},
 * deveriam estar a até {@value #RAIO_ZONA} blocos do jogador: poucos por vez, com cota por lugar e limite por região
 * ({@code moradoresPorRegiao}). Nunca há dois corpos do mesmo índice ({@link #corpoRepetido}).</li>
 * <li>Esses corpos são "temporários": não são salvos no disco e somem quando não há jogador a {@value MoradorEntity#RAIO_DESPAWN}
 * blocos. Logo, recarregar o mundo nunca os duplica.</li>
 * <li>Personagens nomeados: um de cada por nível. O UUID oficial fica no attachment {@link RegistroPopulacao#PERSONAGENS};
 * qualquer outra cópia que tente entrar no nível é recusada ({@link #duplicata}).</li>
 * </ul>
 */
public final class Povoamento {
	private Povoamento() {
	}

	public static final int INTERVALO = 40;
	public static final int RAIO_ZONA = 72;
	public static final int RAIO_NOMEADO = 80;
	public static final int RAIO_REGIAO = 96;

	public static void tick(Player p) {
		if (!(p.level() instanceof ServerLevel l) || l.dimension() != Planos.NOSSO_LAR || p.isSpectator())
			return;
		garantirNomeados(l, p);
		povoar(l, p);
		UsoAparelhos.tick(l, p);
	}

	// ---------------------------------------------------------------- Moradores registrados (ver Censo)

	/** Índice → o ÚNICO corpo daquela pessoa agora, em qualquer dimensão. */
	private static final Map<Integer, MoradorEntity> CORPOS = new HashMap<>();
	/** Quem está fora de cena sem corpo (ex.: passageiro do aeróbus): índice → tick em que a reserva vence. */
	private static final Map<Integer, Long> RESERVADOS = new HashMap<>();

	/** Lugar → índices de quem deveria estar lá agora, os habituais primeiro. Refeito a cada {@value #VALIDADE} ticks. */
	private static Map<String, List<Integer>> presentes = Map.of();
	private static long presentesAte = Long.MIN_VALUE;
	private static final int VALIDADE = 200;

	static void esquecerPresentes() {
		presentes = Map.of();
		presentesAte = Long.MIN_VALUE;
	}

	static void limpar() {
		CORPOS.clear();
		RESERVADOS.clear();
		presentes = Map.of();
		presentesAte = Long.MIN_VALUE;
		Locais.limpar();
		RotinaCidadaoGoal.limpar();
	}

	/** Corpos presentes no mundo (cópia barata para percorrer sem susto). */
	public static List<MoradorEntity> corpos() {
		return List.copyOf(CORPOS.values());
	}

	@Nullable
	public static MoradorEntity corpo(int indice) {
		MoradorEntity m = CORPOS.get(indice);
		if (m != null && (m.isRemoved() || m.indice() != indice)) {
			CORPOS.remove(indice);
			return null;
		}
		return m;
	}

	static boolean livre(ServerLevel l, int indice) {
		if (corpo(indice) != null)
			return false;
		Long r = RESERVADOS.get(indice);
		if (r != null && l.getServer().overworld().getGameTime() < r)
			return false;
		RESERVADOS.remove(indice);
		return true;
	}

	/** Tira a pessoa de cena por um tempo, sem deixar que outro corpo dela surja (o atual, se houver, some). */
	static void reservar(ServerLevel l, int indice, int ticks) {
		MoradorEntity m = corpo(indice);
		if (m != null)
			m.discard();
		RESERVADOS.put(indice, l.getServer().overworld().getGameTime() + ticks);
	}

	static void liberar(int indice) {
		RESERVADOS.remove(indice);
	}

	/**
	 * Ao entrar no nível: garante um corpo por índice. Um morador salvo (posto por ovo) tem preferência sobre o
	 * temporário; dois salvos com a mesma pessoa: o segundo passa a ser outra pessoa livre.
	 *
	 * @return true se este corpo não deve entrar
	 */
	static boolean corpoRepetido(ServerLevel l, MoradorEntity m) {
		int i = m.indice();
		if (i < 0)
			return false;
		MoradorEntity atual = corpo(i);
		if (atual != null && atual != m) {
			if (m.temporario())
				return true;
			if (atual.temporario())
				atual.discard();
			else {
				darIdentidade(l, m);
				return false;
			}
		}
		CORPOS.put(i, m);
		return false;
	}

	/** Dá ao corpo a identidade de um morador sem corpo (de preferência alguém da zona dele). */
	static void darIdentidade(ServerLevel l, MoradorEntity m) {
		int i = escolher(l, m.zona().isEmpty() ? "praca" : m.zona(), null);
		CORPOS.values().removeIf(x -> x == m);
		m.definirPerfil(Censo.de(l).get(i).perfil());
		CORPOS.put(i, m);
	}

	private static Map<String, List<Integer>> presentes(ServerLevel l) {
		long agora = l.getGameTime();
		if (agora < presentesAte && presentesAte - agora <= VALIDADE)
			return presentes;
		Censo censo = Censo.de(l);
		long relogio = Locais.relogio(l);
		int dia = (int) Math.floorMod(relogio / 24000L, 1000L), total = Censo.total();
		Map<String, List<long[]>> por = new HashMap<>();
		for (int i = 0; i < total; i++) {
			Cidadao c = censo.get(i);
			String z = Locais.chave(c, Horario.em(c, relogio).zona());
			// Dois terços são os rostos de sempre naquele lugar; o resto reveza com os dias.
			long ordem = Aparencia.sorteio(c.semente, i % 3 == 0 ? 300 + dia : 299, 1 << 20);
			por.computeIfAbsent(z, k -> new ArrayList<>()).add(new long[]{ordem, i});
		}
		Map<String, List<Integer>> r = new HashMap<>();
		por.forEach((z, v) -> {
			v.sort((a, b) -> Long.compare(a[0], b[0]));
			r.put(z, v.stream().map(x -> (int) x[1]).toList());
		});
		presentes = r;
		presentesAte = agora + VALIDADE;
		return r;
	}

	/** Quem aparece neste lugar: alguém que o jogador já conhece, o laço de quem está ali ou um habitual sem corpo. */
	static int escolher(ServerLevel l, String lugar, @Nullable Player p) {
		List<Integer> v = presentes(l).getOrDefault(lugar, List.of());
		if (!v.isEmpty() && l.getRandom().nextInt(3) == 0) {
			MemoriaMoradores mem = p == null ? null : MemoriaMoradores.de(p);
			for (int i : v)
				if ((mem != null && mem.conhece(i) || corpo(Censo.de(l).laco(i)) != null) && livre(l, i))
					return i;
		}
		for (int i : v)
			if (livre(l, i))
				return i;
		// Ninguém tem hora marcada ali: um morador qualquer sem corpo.
		int total = Censo.total(), i = l.getRandom().nextInt(total);
		while (!livre(l, i))
			i = (i + 1) % total;
		return i;
	}

	/** Quantos corpos cabem em volta de cada jogador agora. */
	public static int limite(ServerLevel l) {
		double d = Math.min(2.0, ConfigEspiritismo.densidade(l.dimension()));
		return (int) Math.round(Math.min(120, ConfigEspiritismo.moradoresPorRegiao() * d) * Horario.ritmo(Locais.relogio(l)));
	}

	/** Cria, aos poucos, os moradores que deveriam estar perto do jogador. Devolve quantos criou. */
	public static int povoar(ServerLevel l, Player p) {
		int limite = limite(l), perto = 0;
		Map<String, Integer> ocupacao = new HashMap<>();
		for (MoradorEntity m : corpos())
			if (m.level() == l && m.distanceToSqr(p) < RAIO_REGIAO * RAIO_REGIAO) {
				perto++;
				ocupacao.merge(m.zona(), 1, Integer::sum);
			}
		int vagas = Math.min(limite - perto, ConfigEspiritismo.limiteTipo("morador_nosso_lar") - CORPOS.size());
		if (perto > limite)
			recolher(l, Math.min(3, perto - limite)); // a noite chegou: a cidade se esvazia aos poucos
		int criar = Math.min(vagas, perto < limite / 2 ? 4 : 2), criados = 0;
		if (criar <= 0)
			return 0;
		int passantes = 0;
		for (MoradorEntity m : corpos())
			if (m.level() == l && m.rotina() != null && m.rotina().passante() && m.distanceToSqr(p) < RAIO_REGIAO * RAIO_REGIAO)
				passantes++;
		for (int k = 0; k < 2 && criados < criar && passantes + k < limite * PASSANTES; k++)
			criados += passante(l, p);
		if (criados >= criar)
			return criados;
		List<Locais.Local> locais = new ArrayList<>();
		for (Locais.Local x : Locais.todos(l))
			if (distH2(p, x.pos()) < RAIO_ZONA * RAIO_ZONA && ocupacao.getOrDefault(x.chave(), 0) < x.cota() && !presentes(l).getOrDefault(x.chave(), List.of()).isEmpty())
				locais.add(x);
		if (locais.isEmpty())
			return 0;
		int t = Agenda.horaDoDia(Locais.relogio(l));
		for (int k = 0; k < 6 && criados < criar; k++) {
			Locais.Local x = locais.get(l.getRandom().nextInt(locais.size()));
			if (ocupacao.getOrDefault(x.chave(), 0) >= x.cota())
				continue;
			// Metade já está no lugar; metade vem chegando pela rua.
			BlockPos rua = l.getRandom().nextInt(2) == 0 ? naRua(l, p, x.pos()) : null;
			BlockPos pos = rua != null ? rua : Zonas.chao(l, x.pos(), l.getRandom(), x.cota() > 5 ? 9 : 5);
			if (pos == null || !l.isPositionEntityTicking(pos) || aVista(l, p, pos))
				continue;
			MoradorEntity m = corporificar(l, escolher(l, x.chave(), p), x.chave(), pos);
			if (m == null)
				continue;
			criados++;
			ocupacao.merge(x.chave(), 1, Integer::sum);
			// De manhã e na volta, muita gente vai em equipe: os colegas seguem em fila.
			boolean horaDeIr = t < 2000 || t > 7800 && t < 9500;
			if (rua != null && !x.chave().startsWith("casa:") && l.getRandom().nextInt(horaDeIr ? 2 : 6) == 0)
				criados += equipe(l, m, x, p, Math.min(3, vagas - criados));
		}
		return criados;
	}

	/** Tira de cena até {@code quantos} moradores temporários que nenhum jogador está vendo. */
	private static void recolher(ServerLevel l, int quantos) {
		for (MoradorEntity m : corpos()) {
			if (quantos <= 0)
				return;
			if (m.level() == l && m.temporario() && l.players().stream().noneMatch(p -> percebe(p, m))) {
				m.discard();
				quantos--;
			}
		}
	}

	private static boolean percebe(Player p, MoradorEntity m) {
		double d = m.distanceToSqr(p);
		if (d < 24 * 24)
			return true;
		return p.getLookAngle().dot(m.getEyePosition().subtract(p.getEyePosition()).normalize()) > 0 && p.hasLineOfSight(m);
	}

	/** Parte do limite de corpos reservada a quem só está de passagem: numa cidade enorme, são eles que dão vida às ruas. */
	private static final double PASSANTES = 0.35;

	/** Um morador qualquer que surge fora da vista e atravessa a rua em direção ao outro lado do jogador. */
	private static int passante(ServerLevel l, Player p) {
		double a = l.getRandom().nextDouble() * Math.PI * 2;
		BlockPos de = pontoDeRua(l, p.position(), a, 28, 60);
		BlockPos para = de == null || aVista(l, p, de) ? null : pontoDeRua(l, p.position(), Math.atan2(p.getZ() - de.getZ(), p.getX() - de.getX()), 24, 60);
		if (para == null || para.distSqr(de) < 400)
			return 0;
		int total = Censo.total(), i = l.getRandom().nextInt(total);
		for (int k = 0; k < 50 && (!livre(l, i) || Censo.de(l).get(i).grau == Grau.RECEM_CHEGADO); k++)
			i = (i + 1) % total;
		MoradorEntity m = corporificar(l, i, "rua", de);
		if (m == null || m.rotina() == null)
			return 0;
		m.rotina().passar(para);
		return 1;
	}

	/** Ponto de rua (de pé, em área ativa) a {@code min}–{@code max} blocos de {@code centro}, de preferência para o lado {@code angulo}. */
	@Nullable
	static BlockPos pontoDeRua(ServerLevel l, Vec3 centro, double angulo, int min, int max) {
		if (!Locais.tracadoAtual(l))
			return null;
		BlockPos o = Locais.centro(l);
		for (int k = 0; k < 14; k++) {
			double a = angulo + (l.getRandom().nextDouble() - 0.5) * Math.min(Math.PI * 2, 1.2 + k * 0.4), r = min + l.getRandom().nextInt(max - min + 1);
			BlockPos b = BlockPos.containing(centro.x + Math.cos(a) * r, o.getY() + 1, centro.z + Math.sin(a) * r);
			if (!Ruas.rua(b.getX() - o.getX(), b.getZ() - o.getZ()) || !l.isPositionEntityTicking(b))
				continue;
			BlockPos pos = Zonas.chao(l, b, l.getRandom(), 1);
			if (pos != null)
				return pos;
		}
		return null;
	}

	private static int equipe(ServerLevel l, MoradorEntity guia, Locais.Local x, Player p, int quantos) {
		int n = 0;
		MoradorEntity ultimo = guia;
		for (int k = 0; k < quantos; k++) {
			BlockPos pos = Zonas.chao(l, ultimo.blockPosition().offset(l.getRandom().nextInt(3) - 1, 0, l.getRandom().nextInt(3) - 1), l.getRandom(), 2);
			MoradorEntity m = pos == null ? null : corporificar(l, escolher(l, x.chave(), p), x.chave(), pos);
			if (m == null)
				break;
			m.rotina().guia = ultimo;
			ultimo = m;
			n++;
		}
		return n;
	}

	/** Um ponto de rua a 24–60 blocos do jogador, de onde alguém vem chegando a {@code alvo}. */
	@Nullable
	private static BlockPos naRua(ServerLevel l, Player p, BlockPos alvo) {
		if (!Locais.tracadoAtual(l))
			return null;
		BlockPos o = Locais.centro(l);
		for (int k = 0; k < 10; k++) {
			double a = l.getRandom().nextDouble() * Math.PI * 2, r = 24 + l.getRandom().nextInt(36);
			int x = (int) (p.getX() + Math.cos(a) * r), z = (int) (p.getZ() + Math.sin(a) * r);
			double dx = x - alvo.getX(), dz = z - alvo.getZ();
			if (dx * dx + dz * dz < 250 || !Ruas.rua(x - o.getX(), z - o.getZ()))
				continue;
			BlockPos pos = Zonas.chao(l, new BlockPos(x, o.getY() + 1, z), l.getRandom(), 1);
			if (pos != null)
				return pos;
		}
		return null;
	}

	/** Surgiria diante dos olhos do jogador? (perto demais, ou à vista a menos de 32 blocos) */
	private static boolean aVista(ServerLevel l, Player p, BlockPos pos) {
		double d = pos.distSqr(p.blockPosition());
		if (d < 100)
			return true;
		if (d > 32 * 32)
			return false;
		Vec3 olho = p.getEyePosition(), alvo = Vec3.atCenterOf(pos).add(0, 0.8, 0);
		if (p.getLookAngle().dot(alvo.subtract(olho).normalize()) < 0.2)
			return false; // atrás do jogador
		return l.clip(new ClipContext(olho, alvo, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS;
	}

	/** Dá corpo temporário (não salvo) ao morador {@code indice}; null se ele já tem corpo ou se o nível recusou. */
	@Nullable
	public static MoradorEntity corporificar(ServerLevel l, int indice, String zona, BlockPos pos) {
		if (!livre(l, indice))
			return null;
		MoradorEntity m = RegistroPopulacao.MORADOR.get().create(l, EntitySpawnReason.EVENT);
		if (m == null)
			return null;
		m.definirZona(zona);
		m.definirPerfil(Censo.de(l).get(indice).perfil());
		m.marcarTemporario();
		m.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, l.getRandom().nextFloat() * 360F, 0);
		return l.addFreshEntity(m) ? m : null;
	}

	/** Alguém que já estava em {@code pos} quando o jogador chegar: só fora da vista dele e dentro do limite da região. */
	@Nullable
	static MoradorEntity surgir(ServerLevel l, Player p, BlockPos pos, String zona) {
		int perto = 0;
		for (MoradorEntity m : corpos())
			if (m.level() == l && m.distanceToSqr(p) < RAIO_REGIAO * RAIO_REGIAO)
				perto++;
		if (perto >= limite(l) + 4 || !Zonas.cabe(l, pos) || aVista(l, p, pos))
			return null;
		return corporificar(l, escolher(l, zona, p), zona, pos);
	}

	/** Um morador qualquer da zona, com corpo temporário em {@code pos}. */
	@Nullable
	public static MoradorEntity criarGenerico(ServerLevel l, String zona, BlockPos pos) {
		return corporificar(l, escolher(l, zona, null), zona, pos);
	}

	/** Quantos moradores temporários há num raio (para testes e depuração). */
	public static int contarGenericos(ServerLevel l, BlockPos centro, int raio) {
		return l.getEntitiesOfClass(MoradorEntity.class, new AABB(centro).inflate(raio), MoradorEntity::temporario).size();
	}

	// ---------------------------------------------------------------- Nomeados (um de cada)

	public static Map<String, String> registro(ServerLevel l) {
		return l.getData(RegistroPopulacao.PERSONAGENS);
	}

	static void registrar(ServerLevel l, String perfil, @Nullable UUID uuid) {
		Map<String, String> m = new HashMap<>(registro(l));
		if (uuid == null)
			m.remove(perfil);
		else
			m.put(perfil, uuid.toString());
		l.setData(RegistroPopulacao.PERSONAGENS, m);
	}

	/** A entidade oficial do personagem, se estiver carregada. */
	@Nullable
	public static MoradorEntity nomeado(ServerLevel l, String perfil) {
		String u = registro(l).get(perfil);
		if (u == null)
			return null;
		Entity e;
		try {
			e = l.getEntity(UUID.fromString(u));
		} catch (IllegalArgumentException ex) {
			return null;
		}
		return e instanceof MoradorEntity m && m.isAlive() && perfil.equals(m.perfilId()) ? m : null;
	}

	static void garantirNomeados(ServerLevel l, Player p) {
		for (Perfil perfil : Perfis.nomeadosNossoLar()) {
			BlockPos alvo = Zonas.posicao(l, perfil.local());
			if (alvo == null || distH2(p, alvo) > RAIO_NOMEADO * RAIO_NOMEADO || !l.isPositionEntityTicking(alvo))
				continue;
			garantir(l, perfil, alvo);
		}
	}

	/** Garante UM personagem nomeado perto de {@code alvo} (área carregada). Idempotente. */
	@Nullable
	public static MoradorEntity garantir(ServerLevel l, Perfil perfil, BlockPos alvo) {
		return garantir(l, perfil, alvo, perfil.categoria() == Perfil.Categoria.HISTORICO && Perfis.AMELIE.equals(perfil.id())
				? RegistroPopulacao.AMELIE.get() : RegistroPopulacao.PERSONAGEM.get());
	}

	@Nullable
	static MoradorEntity garantir(ServerLevel l, Perfil perfil, BlockPos alvo, EntityType<MoradorEntity> tipo) {
		MoradorEntity m = nomeado(l, perfil.id());
		if (m != null) {
			// Perdeu-se longe do seu lugar (ex.: a colônia mudou o ponto da zona): volta quando ninguém está olhando.
			if (perdido(l, perfil, m.blockPosition(), alvo) && l.getNearestPlayer(m, 24) == null) {
				BlockPos pos = Zonas.chao(l, alvo, l.getRandom(), 4);
				if (pos != null) {
					m.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, m.getYRot(), 0);
					m.setHomeTo(pos, 8);
				}
			}
			return m;
		}
		for (MoradorEntity o : l.getEntitiesOfClass(MoradorEntity.class, new AABB(alvo).inflate(64), o -> o.isAlive() && perfil.id().equals(o.perfilId()))) {
			registrar(l, perfil.id(), o.getUUID()); // registro perdido: adota o que já existe
			return o;
		}
		BlockPos pos = Zonas.chao(l, alvo, l.getRandom(), 4);
		if (pos == null)
			pos = alvo;
		MoradorEntity novo = tipo.create(l, EntitySpawnReason.EVENT);
		if (novo == null)
			return null;
		novo.definirPerfil(perfil);
		novo.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, l.getRandom().nextFloat() * 360F, 0);
		novo.setHomeTo(pos, 8);
		registrar(l, perfil.id(), novo.getUUID()); // registra ANTES de entrar no nível (a checagem de duplicata aceita)
		l.addFreshEntity(novo);
		return novo;
	}

	/** Distância (horizontal) além da qual o personagem é considerado longe de uma zona do perfil. */
	public static final int RAIO_PERDIDO = 96;

	/**
	 * O personagem só está "perdido" se estiver longe de TODAS as zonas do seu perfil (local, descanso, rotina e,
	 * para quem anda, as zonas do tipo). Assim a ida ao descanso ou à rotina não o faz ser puxado de volta.
	 */
	public static boolean perdido(ServerLevel l, Perfil perfil, BlockPos pos, BlockPos local) {
		if (perto(pos, local))
			return false;
		List<String> zonas = new ArrayList<>();
		zonas.add(perfil.descanso());
		zonas.addAll(perfil.rotina());
		if (perfil.tipo().atividade == TipoNpc.Atividade.ANDAR)
			zonas.addAll(perfil.tipo().zonas);
		for (String z : zonas) {
			if (z == null || z.isEmpty())
				continue;
			BlockPos c = Zonas.posicao(l, z);
			if (c != null && perto(pos, c))
				return false;
		}
		return true;
	}

	private static boolean perto(BlockPos a, BlockPos b) {
		double dx = a.getX() - b.getX(), dz = a.getZ() - b.getZ();
		return dx * dx + dz * dz <= (double) RAIO_PERDIDO * RAIO_PERDIDO;
	}

	/**
	 * Ao entrar no nível (criação ou carregamento do disco): se for personagem nomeado e o "oficial" registrado estiver
	 * CARREGADO, esta cópia é recusada. Se não houver registro, ou se o oficial estiver descarregado (ex.: Amélie numa
	 * casa de Kardec distante), esta passa a ser a oficial — assim o personagem aparece onde o jogador está, e nunca há
	 * dois carregados ao mesmo tempo (o antigo é recusado quando o seu chunk voltar a carregar).
	 *
	 * @return true se a entidade é duplicata e não deve entrar
	 */
	public static boolean duplicata(ServerLevel l, MoradorEntity m) {
		if (!m.nomeado())
			return false;
		String u = registro(l).get(m.perfilId());
		if (u != null && u.equals(m.getUUID().toString()))
			return false;
		if (u != null && nomeado(l, m.perfilId()) != null)
			return true;
		registrar(l, m.perfilId(), m.getUUID());
		return false;
	}

	/** Ao sair do nível: se o oficial foi morto/removido (não apenas descarregado), libera o registro. */
	public static void aoSair(ServerLevel l, MoradorEntity m) {
		CORPOS.values().removeIf(x -> x == m);
		if (m.rotina() != null)
			m.rotina().encerrar();
		Entity.RemovalReason r = m.getRemovalReason();
		if (!m.nomeado() || r == null || !r.shouldDestroy())
			return;
		if (m.getUUID().toString().equals(registro(l).get(m.perfilId())))
			registrar(l, m.perfilId(), null);
	}

	private static double distH2(Player p, BlockPos c) {
		double dx = p.getX() - (c.getX() + 0.5), dz = p.getZ() - (c.getZ() + 0.5);
		return dx * dx + dz * dz;
	}
}
