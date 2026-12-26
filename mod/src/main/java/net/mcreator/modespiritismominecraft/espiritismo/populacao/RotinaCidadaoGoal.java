package net.mcreator.modespiritismominecraft.espiritismo.populacao;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.modespiritismominecraft.espiritismo.seguranca.ConfigEspiritismo;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Postura;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Aparencia;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.EnumSet;
import java.util.ArrayList;

/**
 * A vida de um morador registrado: vai aonde o {@link Horario} manda, pelas {@link Ruas}, e lá trabalha, estuda, conversa
 * em roda, senta, ouve música ou ora; de tempos em tempos sai a passeio e volta. Barato: decide a cada meio segundo, no
 * máximo {@value #CAMINHOS_POR_TICK} cálculos de caminho por tick em toda a cidade, e quase nada longe do jogador.
 */
public class RotinaCidadaoGoal extends Goal {
	public static final int CAMINHOS_POR_TICK = 3;
	/** Além disto (blocos) não há encenação nem conversa. */
	public static final int PERTO = 40;
	private static final int PASSO_DIRETO = 28;

	private static long tickDoOrcamento;
	private static int gastos;
	/** Banco → índice de quem está sentado (ou indo sentar). */
	private static final Map<BlockPos, Integer> OCUPADOS = new HashMap<>();
	/** Última mensagem na barra de ação por jogador (não vira spam). */
	private static final Map<java.util.UUID, Long> AVISOS = new HashMap<>();

	private enum Fase {
		DECIDIR, ANDANDO, PARADO
	}

	private final MoradorEntity m;
	private Fase fase = Fase.DECIDIR;
	private String zonaAtual = "";
	private Horario.Afazer afazer = Horario.Afazer.CONVIVENCIA;
	@Nullable
	private BlockPos destino;
	private boolean passeio;
	/** Só está de passagem: atravessa as ruas em volta do jogador, sem se prender a um lugar. */
	private boolean passante;
	private List<int[]> rota = List.of();
	private int trecho, falhas, vez;
	private long ateQuando, proximaAcao;
	/** Aparelho da cidade que vai usar, ou null. */
	@Nullable
	private net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia.Posto aparelho;
	@Nullable
	private Locais.Banco banco;
	/** Centro da roda de conversa em que está. */
	@Nullable
	BlockPos roda;
	/** De quem vem atrás, na fila da equipe. */
	@Nullable
	MoradorEntity guia;

	public RotinaCidadaoGoal(MoradorEntity m) {
		this.m = m;
		setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
	}

	static void limpar() {
		OCUPADOS.clear();
		AVISOS.clear();
	}

	@Override
	public boolean canUse() {
		return m.cidadao() != null && m.level() instanceof ServerLevel;
	}

	@Override
	public void start() {
		if (fase == Fase.ANDANDO)
			fase = Fase.DECIDIR; // foi interrompido (atenção ao jogador): refaz o caminho
	}

	@Override
	public void stop() {
		m.getNavigation().stop();
	}

	/** Saiu do mundo: libera o banco. */
	void encerrar() {
		if (banco != null)
			OCUPADOS.remove(banco.pos(), m.indice());
		banco = null;
	}

	public Horario.Afazer afazer() {
		return afazer;
	}

	/** Vai usar um aparelho da cidade por um tempo; depois volta à rotina. */
	void usar(net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia.Posto a) {
		if (m.level() instanceof ServerLevel l && m.cidadao() != null) {
			levantar(l);
			Horario.Momento mom = Horario.em(m.cidadao(), Locais.relogio(l));
			zonaAtual = Locais.chave(m.cidadao(), mom.zona());
			afazer = mom.afazer();
		}
		aparelho = a;
		vez = 0;
		passeio = true;
		roda = null;
		guia = null;
		destino = a.diante();
		fase = Fase.DECIDIR;
	}

	/** O aparelho que está usando ou para o qual caminha. */
	@Nullable
	public BlockPos aparelho() {
		return aparelho == null ? null : aparelho.pos();
	}

	/** Livre para ser chamado a um aparelho? */
	boolean disponivel() {
		return aparelho == null && !passante && guia == null && banco == null && fase == Fase.PARADO && afazer != Horario.Afazer.PRECE;
	}

	/** Para depuração e testes. */
	public String estado() {
		return fase + " " + afazer + " zona " + zonaAtual + " em " + m.blockPosition().toShortString() + " destino " + (destino == null ? "-" : destino.toShortString()) + " trecho " + trecho + "/" + rota.size()
				+ " falhas " + falhas + (guia == null ? "" : " segue " + guia.indice()) + (m.getNavigation().isDone() ? " sem caminho" : "") + (m.longe() ? " longe" : "") + (m.onGround() ? "" : " no ar");
	}

	public boolean passante() {
		return passante;
	}

	/** Vira passante: vai até {@code alvo} e, chegando, segue para outro ponto de rua ou sai de cena. */
	void passar(BlockPos alvo) {
		passante = passeio = true;
		destino = alvo;
		zonaAtual = "rua";
		afazer = Horario.Afazer.CAMINHO;
		fase = Fase.DECIDIR;
	}

	private void seguirAdiante(ServerLevel l) {
		Player p = l.getNearestPlayer(m, 96);
		BlockPos alvo = m.temporario() && !visto(l, 32) ? null : p == null ? null : Povoamento.pontoDeRua(l, p.position(), Math.atan2(p.getZ() - m.getZ(), p.getX() - m.getX()), 24, 60);
		if (alvo != null)
			passar(alvo);
		else if (m.temporario() && !visto(l, 32))
			m.discard();
		else {
			passante = passeio = false; // sem rua por perto: volta à rotina
			destino = null;
			fase = Fase.DECIDIR;
		}
	}

	public boolean andando() {
		return fase == Fase.ANDANDO;
	}

	@Nullable
	public BlockPos destino() {
		return destino;
	}

	private static boolean orcamento(ServerLevel l) {
		if (l.getGameTime() != tickDoOrcamento) {
			tickDoOrcamento = l.getGameTime();
			gastos = 0;
		}
		return gastos++ < CAMINHOS_POR_TICK;
	}

	@Override
	public void tick() {
		Cidadao c = m.cidadao();
		if (c == null || !(m.level() instanceof ServerLevel l))
			return;
		long agora = l.getGameTime();
		if (fase == Fase.ANDANDO)
			andar(l, c);
		if (agora < proximaAcao)
			return;
		proximaAcao = agora + (m.longe() ? 40 : 10);
		Horario.Momento mom = Horario.em(c, Locais.relogio(l));
		String zona = Locais.chave(c, mom.zona());
		if (passante) {
			if (fase == Fase.DECIDIR)
				decidir(l, c, mom);
			return;
		}
		if (!zona.equals(zonaAtual)) { // mudou o horário: novo destino
			zonaAtual = zona;
			aparelho = null;
			afazer = mom.afazer();
			passeio = false;
			fase = Fase.DECIDIR;
		} else if (afazer != mom.afazer()) {
			afazer = mom.afazer();
			if (fase == Fase.PARADO)
				chegou(l, c);
		}
		switch (fase) {
			case DECIDIR -> decidir(l, c, mom);
			case PARADO -> parado(l, c);
			case ANDANDO -> {
			}
		}
	}

	// ================================================================ Ir

	private void decidir(ServerLevel l, Cidadao c, Horario.Momento mom) {
		if (guia != null) {
			if (seguindo()) {
				levantar(l);
				fase = Fase.ANDANDO;
				return;
			}
			guia = null;
		}
		if (!passeio || destino == null) {
			BlockPos p = Locais.posicao(l, mom.zona(), c);
			if (p == null) { // fora de Nosso Lar: fica por aqui
				destino = m.blockPosition();
				parar(l, c);
				return;
			}
			destino = p;
		}
		BlockPos aqui = m.blockPosition();
		if (dist2(aqui, destino) < 64) {
			parar(l, c);
			return;
		}
		if (!orcamento(l))
			return; // tenta de novo daqui a meio segundo
		levantar(l);
		m.definirPostura(Postura.NORMAL);
		rota = List.of();
		trecho = 0;
		if (Locais.tracadoAtual(l)) {
			BlockPos o = Locais.centro(l);
			rota = Ruas.rota(aqui.getX() - o.getX(), aqui.getZ() - o.getZ(), destino.getX() - o.getX(), destino.getZ() - o.getZ());
		}
		fase = Fase.ANDANDO;
		falhas = 0;
		proximoTrecho(l);
	}

	private double passo() {
		return 0.72 + Aparencia.sorteio(m.cidadao().semente, 95, 16) * 0.01; // passo de passeio: cerca de 1,5 a 2 blocos por segundo
	}

	private void proximoTrecho(ServerLevel l) {
		Vec3 alvo;
		BlockPos o = Locais.centro(l);
		if (trecho < rota.size() && o != null) {
			int[] p = rota.get(trecho);
			// Cada um anda pelo seu lado da rua, para não irem todos na mesma linha.
			int lado = trecho == rota.size() - 1 ? 0 : Aparencia.sorteio(m.cidadao().semente, 96, 5) - 2;
			int dx = p[0] + lado, dz = p[1] - lado;
			if (lado != 0 && !Ruas.rua(dx, dz)) {
				dx = p[0];
				dz = p[1];
			}
			BlockPos chao = Zonas.chao(l, new BlockPos(o.getX() + dx, o.getY() + 1, o.getZ() + dz), m.getRandom(), 2);
			if (chao == null) {
				falhas += 2;
				return;
			}
			alvo = Vec3.atBottomCenterOf(chao);
		} else {
			alvo = Vec3.atBottomCenterOf(destino);
			Vec3 dif = alvo.subtract(m.position());
			if (dif.horizontalDistance() > PASSO_DIRETO)
				alvo = m.position().add(dif.normalize().scale(PASSO_DIRETO));
		}
		if (!m.getNavigation().moveTo(alvo.x, alvo.y, alvo.z, passo()))
			falhas++;
	}

	private boolean seguindo() {
		return guia != null && guia.isAlive() && guia.rotina() != null && guia.rotina().andando() && m.distanceToSqr(guia) < 400;
	}

	private void andar(ServerLevel l, Cidadao c) {
		if (guia != null) {
			if (!seguindo()) {
				guia = null;
				fase = Fase.DECIDIR;
			} else if ((m.tickCount & 7) == 0) {
				double d = m.distanceToSqr(guia);
				if (d > 5)
					m.getNavigation().moveTo(guia, d > 30 ? 0.98 : 0.86);
				else
					m.getNavigation().stop();
			}
			return;
		}
		if (destino == null) {
			fase = Fase.DECIDIR;
			return;
		}
		if (dist2(m.blockPosition(), destino) < 9) {
			parar(l, c);
			return;
		}
		BlockPos o = Locais.centro(l);
		boolean ultimo = trecho >= rota.size();
		if (!ultimo && o != null) {
			int[] p = rota.get(trecho);
			double dx = m.getX() - o.getX() - p[0], dz = m.getZ() - o.getZ() - p[1];
			if (dx * dx + dz * dz < 20) { // emenda o próximo trecho antes de parar: o passo não engasga
				if (!orcamento(l))
					return;
				trecho++;
				falhas = 0;
				proximoTrecho(l);
				return;
			}
		}
		if (m.getNavigation().isDone() && (m.tickCount + m.getId()) % 10 < 2 && orcamento(l)) {
			if (++falhas > 5) {
				desistir(l, c);
				return;
			}
			if (falhas > 2 && !ultimo)
				trecho++;
			proximoTrecho(l);
		}
	}

	/** Sem caminho: se ninguém está vendo, sai de cena (outro virá); senão, fica por ali mesmo. */
	private void desistir(ServerLevel l, Cidadao c) {
		if (m.temporario() && !visto(l, 28)) {
			m.discard();
			return;
		}
		destino = m.blockPosition();
		parar(l, c);
	}

	private boolean visto(ServerLevel l, double raio) {
		Player p = l.getNearestPlayer(m, 64);
		return p != null && (p.distanceToSqr(m) < raio * raio || p.hasLineOfSight(m));
	}

	// ================================================================ Ficar

	private void parar(ServerLevel l, Cidadao c) {
		if (passante) {
			seguirAdiante(l);
			return;
		}
		fase = Fase.PARADO;
		m.getNavigation().stop();
		// Quem gosta de sossego fica mais; quem anda no serviço, menos.
		int base = aparelho != null ? 500 : c.tarefa().gesto() == Tabelas.Gesto.ANDAR && afazer == Horario.Afazer.TRABALHO ? 160 : passeio ? 240 : 700;
		ateQuando = l.getGameTime() + base + m.getRandom().nextInt(base);
		chegou(l, c);
	}

	private void chegou(ServerLevel l, Cidadao c) {
		levantar(l);
		roda = null;
		if (aparelho != null)
			return; // parado() cuida do resto
		BlockPos aqui = m.blockPosition();
		boolean senta = switch (afazer) {
			case REFEICAO, MUSICA, ESPERA -> m.getRandom().nextInt(4) != 0;
			case ESTUDO, CONVIVENCIA -> m.getRandom().nextInt(2) == 0;
			case PRECE, DESCANSO -> m.getRandom().nextInt(3) == 0;
			case TRABALHO -> c.grau == Grau.RECEM_CHEGADO && m.getRandom().nextInt(3) != 0;
			case CAMINHO -> false;
		};
		if (senta && sentar(l, aqui))
			return;
		if (afazer == Horario.Afazer.CONVIVENCIA || afazer == Horario.Afazer.REFEICAO || afazer == Horario.Afazer.ESPERA || afazer == Horario.Afazer.PRECE)
			entrarNaRoda(l, aqui);
		else {
			BlockPos p = Zonas.chao(l, aqui, m.getRandom(), 4);
			if (p != null && !p.equals(aqui))
				m.getNavigation().moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.6);
		}
		encenar(l, c);
	}

	private void entrarNaRoda(ServerLevel l, BlockPos aqui) {
		Cidadao c = m.cidadao();
		for (MoradorEntity o : Povoamento.corpos()) {
			RotinaCidadaoGoal r = o.rotina();
			if (o == m || o.level() != l || r == null || r.roda == null || r.fase != Fase.PARADO || o.distanceToSqr(m) > 100)
				continue;
			List<MoradorEntity> g = daRoda(l, r.roda);
			boolean amigo = g.stream().anyMatch(x -> x.indice() == c.laco);
			if (g.size() >= (amigo ? 5 : 4))
				continue;
			roda = r.roda;
			for (int k = 0; k < 6; k++) { // lugar livre em volta
				double a = (g.size() * 2 + k) * Math.PI / 3;
				BlockPos p = BlockPos.containing(roda.getX() + 0.5 + Math.cos(a) * 1.7, roda.getY(), roda.getZ() + 0.5 + Math.sin(a) * 1.7);
				if (Zonas.cabe(l, p) && g.stream().noneMatch(x -> x.blockPosition().equals(p))) {
					m.getNavigation().moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.65);
					return;
				}
			}
			return;
		}
		Direction d = m.getDirection();
		roda = aqui.relative(d, 2);
	}

	static List<MoradorEntity> daRoda(ServerLevel l, BlockPos roda) {
		List<MoradorEntity> g = new ArrayList<>();
		for (MoradorEntity o : Povoamento.corpos())
			if (o.level() == l && o.rotina() != null && roda.equals(o.rotina().roda) && o.rotina().fase == Fase.PARADO && o.distanceToSqr(Vec3.atCenterOf(roda)) < 25)
				g.add(o);
		g.sort((a, b) -> Integer.compare(a.indice(), b.indice()));
		return g;
	}

	private boolean sentar(ServerLevel l, BlockPos aqui) {
		OCUPADOS.values().removeIf(i -> Povoamento.corpo(i) == null);
		Locais.Banco melhor = null;
		double d = 100;
		for (Locais.Banco b : Locais.bancos(l, destino)) {
			double x = b.pos().distSqr(aqui);
			if (x < d && !OCUPADOS.containsKey(b.pos()) && b.frente().equals(Locais.assento(l, b.pos()))) {
				d = x;
				melhor = b;
			}
		}
		if (melhor == null)
			return false;
		banco = melhor;
		OCUPADOS.put(melhor.pos(), m.indice());
		BlockPos f = melhor.pos().relative(melhor.frente());
		m.getNavigation().moveTo(f.getX() + 0.5, f.getY(), f.getZ() + 0.5, 0.65);
		return true;
	}

	private void levantar(ServerLevel l) {
		if (banco == null)
			return;
		if (m.sentado()) {
			BlockPos f = banco.pos().relative(banco.frente());
			if (Zonas.cabe(l, f))
				m.setPos(f.getX() + 0.5, f.getY(), f.getZ() + 0.5);
		}
		OCUPADOS.remove(banco.pos(), m.indice());
		banco = null;
		m.definirPostura(Postura.NORMAL);
	}

	private void parado(ServerLevel l, Cidadao c) {
		long agora = l.getGameTime();
		if (banco != null && !m.sentado()) {
			BlockPos f = banco.pos().relative(banco.frente());
			if (m.distanceToSqr(Vec3.atBottomCenterOf(f)) < 1.8) {
				m.getNavigation().stop();
				// Na metade baixa do banco, com as pernas para fora.
				m.snapTo(banco.pos().getX() + 0.5 + banco.frente().getStepX() * 0.28, banco.pos().getY() + 0.5, banco.pos().getZ() + 0.5 + banco.frente().getStepZ() * 0.28, banco.frente().toYRot(), 0);
				m.setYBodyRot(banco.frente().toYRot());
				m.definirPostura(Postura.SENTADO);
			} else if (m.getNavigation().isDone() && ++falhas > 6) {
				falhas = 0;
				levantar(l);
			}
		}
		if (agora > ateQuando) {
			mudar(l, c);
			return;
		}
		if (aparelho != null) {
			if (!UsoAparelhos.usar(l, m, aparelho, vez++))
				mudar(l, c);
			return;
		}
		if (!m.longe() && m.getNavigation().isDone())
			encenar(l, c);
	}

	/** Cansou de ficar ali: sai a passeio, volta ao ponto ou, à noite, recolhe-se. */
	private void mudar(ServerLevel l, Cidadao c) {
		if (afazer == Horario.Afazer.DESCANSO && zonaAtual.startsWith("casa:") && m.temporario() && !visto(l, 24)) {
			m.discard(); // entrou em casa
			return;
		}
		if (aparelho != null)
			segurar(Items.AIR);
		aparelho = null;
		int chance = switch (afazer) {
			case CONVIVENCIA, CAMINHO -> 70;
			case TRABALHO -> c.grau == Grau.RECEM_CHEGADO ? 25 : c.tarefa().gesto() == Tabelas.Gesto.ANDAR ? 95 : 40;
			case REFEICAO, DESCANSO -> 30;
			case ESPERA -> 15;
			default -> 8;
		};
		if (!passeio && m.getRandom().nextInt(100) < chance) {
			BlockPos p = lugarDePasseio(l);
			if (p != null) {
				passeio = true;
				destino = p;
				fase = Fase.DECIDIR;
				return;
			}
		}
		passeio = false;
		destino = null;
		fase = Fase.DECIDIR;
	}

	/** Outro lugar da cidade a 20–70 blocos (o mensageiro entrega um recado, o jardineiro busca uma muda...). */
	@Nullable
	private BlockPos lugarDePasseio(ServerLevel l) {
		List<BlockPos> v = new ArrayList<>();
		BlockPos aqui = m.blockPosition();
		for (Locais.Local x : Locais.todos(l)) {
			double d = dist2(aqui, x.pos());
			if (d > 400 && d < 4900)
				v.add(x.pos());
		}
		return v.isEmpty() ? null : v.get(m.getRandom().nextInt(v.size()));
	}

	// ================================================================ Encenar

	private void encenar(ServerLevel l, Cidadao c) {
		vez++;
		boolean sentado = m.sentado();
		Postura p = Postura.NORMAL;
		Item mao = Items.AIR;
		SimpleParticleType brilho = null;
		switch (afazer) {
			case TRABALHO -> {
				switch (c.tarefa().gesto()) {
					case VARRER -> {
						p = Postura.VARRENDO;
						mao = Items.BRUSH;
					}
					case JARDIM -> {
						p = Postura.CUIDANDO;
						mao = Items.IRON_HOE;
						brilho = ParticleTypes.HAPPY_VILLAGER;
					}
					case LER -> {
						p = Postura.LENDO;
						mao = Items.BOOK;
					}
					case ESCREVER -> {
						p = Postura.LENDO;
						mao = Items.WRITABLE_BOOK;
					}
					case CONSERTAR -> {
						p = Postura.CUIDANDO;
						mao = Items.SHEARS;
					}
					case SERVIR -> {
						p = vez % 6 < 3 ? Postura.GESTO : Postura.NORMAL;
						mao = Items.BOWL;
					}
					case ATENDER, ENSINAR -> {
						p = vez % 8 < 4 ? Postura.GESTO : Postura.NORMAL;
						mao = c.tarefa().gesto() == Tabelas.Gesto.ENSINAR ? Items.BOOK : Items.AIR;
						olharAlguem(l);
					}
					case CANTAR -> brilho = ParticleTypes.NOTE;
					default -> {
					}
				}
			}
			case ESTUDO -> {
				p = Postura.LENDO;
				mao = Items.BOOK;
			}
			case REFEICAO -> {
				p = Postura.BEBENDO;
				mao = Items.BOWL;
			}
			case MUSICA -> brilho = ParticleTypes.NOTE;
			case PRECE -> p = Postura.PRECE;
			default -> {
			}
		}
		if (roda != null && afazer != Horario.Afazer.PRECE && !sentado) {
			Postura q = conversarNaRoda(l, c);
			if (q != null)
				p = q;
		}
		if (sentado)
			p = p == Postura.LENDO ? Postura.SENTADO_LENDO : p == Postura.BEBENDO ? Postura.SENTADO_BEBENDO : Postura.SENTADO;
		m.definirPostura(p);
		segurar(mao);
		double q = ConfigEspiritismo.particulas();
		if (brilho != null && m.getRandom().nextFloat() < 0.06 * q)
			l.sendParticles(brilho, m.getX(), m.getY() + (brilho == ParticleTypes.NOTE ? 2.1 : 0.4), m.getZ(), 1, 0.3, 0.1, 0.3, 0);
	}

	/** Um fala por vez, com gesto; os outros olham para quem fala. Devolve a postura (null = sozinho). */
	@Nullable
	private Postura conversarNaRoda(ServerLevel l, Cidadao c) {
		List<MoradorEntity> g = daRoda(l, roda);
		if (g.size() < 2)
			return null;
		long turno = l.getGameTime() / 90;
		MoradorEntity fala = g.get((int) Math.floorMod(turno + roda.hashCode(), (long) g.size()));
		if (fala != m) {
			m.getLookControl().setLookAt(fala, 20F, 20F);
			return Postura.NORMAL;
		}
		m.getLookControl().setLookAt(g.get((g.indexOf(m) + 1) % g.size()), 20F, 20F);
		Player p = l.getNearestPlayer(m, 6);
		if (p != null && vez % 5 == 0)
			avisar(p, 1600, c.primeiro() + ": \"" + Falas.entreouvida(c, (int) turno, Locais.relogio(l)) + "\"");
		return Postura.GESTO;
	}

	private void olharAlguem(ServerLevel l) {
		for (MoradorEntity o : Povoamento.corpos())
			if (o != m && o.level() == l && o.distanceToSqr(m) < 20) {
				m.getLookControl().setLookAt(o, 20F, 20F);
				return;
			}
	}

	private void segurar(Item item) {
		if (!m.getItemBySlot(EquipmentSlot.MAINHAND).is(item))
			m.setItemSlot(EquipmentSlot.MAINHAND, item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item));
	}

	/** Mensagem discreta na barra de ação, com intervalo por jogador. Devolve se mostrou. */
	static boolean avisar(Player p, int intervalo, String texto) {
		long agora = p.level().getGameTime();
		Long antes = AVISOS.get(p.getUUID());
		if (antes != null && agora >= antes && agora - antes < intervalo)
			return false;
		AVISOS.put(p.getUUID(), agora);
		p.sendOverlayMessage(net.minecraft.network.chat.Component.literal(texto));
		return true;
	}

	private static double dist2(BlockPos a, BlockPos b) {
		double x = a.getX() - b.getX(), z = a.getZ() - b.getZ();
		return x * x + z * z;
	}
}
