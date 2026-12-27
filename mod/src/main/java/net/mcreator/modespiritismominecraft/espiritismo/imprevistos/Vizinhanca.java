package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita;
import net.mcreator.modespiritismominecraft.espiritismo.oficios.OficiosApi;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jspecify.annotations.Nullable;

/** A calçada durante uma {@link Apagao}: vizinhos com velas, quem precisa de ajuda e a equipe da luz. Nada disto se salva. */
final class Vizinhanca {
	/** Vizinhos sem vela: lado do quarteirão a partir do armário, avanço. */
	static final double[][] ESCURAS = {{0, 21}, {0, 46}, {1, 16}};
	private static final String[] CONVERSA = {"Olha quanta estrela! Com a luz acesa a gente esquece delas.", "Vem para a calçada, que aqui está mais fresco.", "Lembra quando a gente contava história no escuro?", "Já bati na porta da Dona do 12. Ela está bem.",
			"Desliguei a geladeira da tomada, por garantia.", "Quem precisar carregar o telefone, o vizinho do gerador deixa."};

	private final ServerLevel l;
	private final Apagao a;
	/** Muda a cada montagem: identifica o painel que está aberto na tela. */
	final int semente;
	private final List<PecaRuaEntity> pecas = new ArrayList<>();
	private final List<FiguraEntity> gente = new ArrayList<>();
	private final Set<Long> nomes = new HashSet<>();
	final FiguraEntity[] semVela = new FiguraEntity[ESCURAS.length];
	@Nullable FiguraEntity doente, gerador, velas, eletricista;
	@Nullable PecaRuaEntity elevador;
	private @Nullable PecaRuaEntity armario, caminhao, motor, motorHospital;
	private @Nullable Vec3 corredor, saida;
	private boolean equipe, voltou;
	private int t;

	Vizinhanca(ServerLevel l, Apagao a) {
		this.l = l;
		this.a = a;
		semente = l.getRandom().nextInt(1 << 30);
		montar();
	}

	// ================================================================ Montagem

	private @Nullable PecaRuaEntity peca(Peca p, Vec3 onde, Direction frente, int estado) {
		PecaRuaEntity e = PecaRuaEntity.criar(l, p, onde, frente.toYRot(), estado);
		if (e != null)
			pecas.add(e);
		return e;
	}

	/** Vela ou lampião com um clarão que só existe na tela. */
	private void chama(Peca p, Vec3 onde) {
		if (peca(p, onde, Direction.SOUTH, 0) == null)
			return;
		BlockPos b = BlockPos.containing(onde);
		if (l.getBlockState(b).isAir())
			Falsos.por(l, b, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, p == Peca.VELA ? 9 : 12), a.dono() + ":chama");
	}

	private Pessoa alguem(boolean idoso) {
		Pessoa q = null;
		for (int k = 0; k < 60; k++) {
			q = Cidades.sortear(l, a.meio(), l.getRandom(), nomes::contains);
			if (!nomes.contains(q.id()) && !q.crianca() && (!idoso || q.idoso()))
				break;
		}
		nomes.add(q.id());
		return q;
	}

	private @Nullable FiguraEntity pessoa(Pessoa q, Vec3 onde, Vec3 olha) {
		FiguraEntity f = FiguraEntity.criar(l, onde, 0, q, FiguraEntity.Pose.EM_PE, false);
		if (f != null) {
			f.olhar(olha);
			gente.add(f);
		}
		return f;
	}

	private void montar() {
		Obra r = a.rua, s = a.rua(a.lado + 1);
		armario = peca(Peca.TRANSFORMADOR, a.armario(), r.d.getCounterClockWise(), 0);
		if (armario != null)
			armario.papel(p -> {
				if (eletricista != null)
					equipe(p);
				else
					p.sendOverlayMessage(Component.literal(a.fase == Apagao.Fase.VOLTA ? "Tudo certo por aqui." : "Rede elétrica é só com a equipe: ela tem luvas e treino. Já está a caminho."));
			});
		velas = pessoa(alguem(true), r.ponto(14.5, 7.1), r.ponto(14.5, 2));
		if (velas != null) {
			chama(Peca.VELA, r.ponto(15.4, 7.3));
			chama(Peca.VELA, r.ponto(13.7, 7.4));
			velas.papel(this::donaDasVelas);
		}
		for (int k = 0; k < ESCURAS.length; k++) {
			Obra o = a.rua(a.lado + (int) ESCURAS[k][0]);
			double av = ESCURAS[k][1];
			FiguraEntity f = semVela[k] = pessoa(alguem(false), o.ponto(av, 7.1), o.ponto(av, 2));
			int n = k;
			if (f != null)
				f.papel(p -> receberVela(p, n));
			if ((a.velas >> k & 1) != 0)
				chama(Peca.VELA, o.ponto(av + 0.8, 7.2));
		}
		doente = pessoa(alguem(true), s.ponto(25, 7.1), s.ponto(25, 2));
		if (doente != null) {
			chama(Peca.LAMPIAO, s.ponto(25.8, 7.3));
			doente.papel(this::remedio);
			if (a.ajudou(Apagao.REMEDIO))
				peca(Peca.TERMICA, s.ponto(24.1, 7.3), s.d.getCounterClockWise(), 0);
		}
		motor = peca(Peca.GERADOR, s.ponto(43.6, 7.2), s.d.getCounterClockWise(), 0);
		gerador = pessoa(alguem(false), s.ponto(41.6, 7.1), s.ponto(41.6, 2));
		if (gerador != null) {
			gerador.papel(this::donoDoGerador);
			chama(Peca.LAMPIAO, s.ponto(42.3, 6.7));
		}
		FiguraEntity x = pessoa(alguem(false), r.ponto(50, 7), r.ponto(51.5, 7)), z = pessoa(alguem(false), r.ponto(51.6, 7), r.ponto(50, 7));
		chama(Peca.LAMPIAO, r.ponto(50.8, 7.4));
		for (FiguraEntity f : new FiguraEntity[]{x, z})
			if (f != null)
				f.papel(p -> Rodas.balao(f, CONVERSA[l.getRandom().nextInt(CONVERSA.length)], 110, 0));
		hospital();
		if (!a.ajudou(Apagao.ELEVADOR))
			elevador();
	}

	/** Quem tem hospital no quarteirão ouve o gerador dele. */
	private void hospital() {
		int q = Urbanismo.QUADRA;
		for (Urbanismo.Lote o : a.u.lotes)
			if (Luzes.temGerador(o.modelo()) && o.u() >= a.i * q && o.u() < (a.i + a.n) * q && o.v() >= a.j * q && o.v() < (a.j + a.n) * q) {
				Direction f = o.frente(), lado = f.getClockWise();
				double cx = a.u.mundoX(0) + o.u() + o.a() / 2.0 + f.getStepX() * (o.a() / 2.0 - 0.9) + lado.getStepX() * (o.a() / 2.0 - 1.4),
						cz = a.u.mundoZ(0) + o.v() + o.b() / 2.0 + f.getStepZ() * (o.b() / 2.0 - 0.9) + lado.getStepZ() * (o.b() / 2.0 - 1.4);
				Vec3 p = new Vec3(cx, a.y, cz);
				if (motorHospital == null && l.isPositionEntityTicking(BlockPos.containing(p)) && l.getBlockState(BlockPos.containing(p)).getCollisionShape(l, BlockPos.containing(p)).isEmpty())
					motorHospital = peca(Peca.GERADOR, p, f, 0);
			}
	}

	/** Um prédio do quarteirão com alguém preso entre dois andares. */
	private void elevador() {
		int q = Urbanismo.QUADRA;
		for (Urbanismo.Lote o : a.u.lotes) {
			if (o.modelo() != Modelo.PREDIO_BAIXO && o.modelo() != Modelo.PREDIO_MEDIO && o.modelo() != Modelo.PREDIO_ALTO || o.u() < a.qi * q || o.u() >= (a.qi + 1) * q || o.v() < a.qj * q || o.v() >= (a.qj + 1) * q)
				continue;
			PecaEspirita p = new PecaEspirita(o.modelo(), o.estilo(), a.u.mundoX(o.u()), a.y - 1, a.u.mundoZ(o.v()), o.direcao(), false, o.variante(), "");
			// Fim do corredor de entrada, na parede do lado do balcão.
			BlockPos c1 = p.posicaoLocal(9, 1, 8), c2 = p.posicaoLocal(9, 1, 9), w1 = p.posicaoLocal(10, 1, 8), w2 = p.posicaoLocal(10, 1, 9), meio = p.posicaoLocal(8, 1, 8);
			if (!l.isPositionEntityTicking(c1) || !l.getBlockState(c1).isAir() || !l.getBlockState(c2).isAir() || !l.getBlockState(w1).isSolid() || !l.getBlockState(w2).isSolid() || !l.getBlockState(w1.above()).isSolid())
				continue;
			Vec3 centro = c1.getBottomCenter().add(c2.getBottomCenter()).scale(0.5), fora = Vec3.atLowerCornerOf(c1.subtract(w1));
			elevador = peca(Peca.ELEVADOR, centro.subtract(fora.scale(0.49)), Direction.getApproximateNearest(fora), 0);
			if (elevador == null)
				return;
			corredor = meio.getBottomCenter();
			saida = c2.getBottomCenter().add(fora.scale(0.2));
			elevador.quem = alguem(false);
			elevador.papel(this::preso);
			chama(Peca.LAMPIAO, p.posicaoLocal(9, 1, 7).getBottomCenter());
			return;
		}
	}

	/** O caminhão encosta, uma faixa fica para os carros e a equipe começa. */
	private void chegar() {
		equipe = true;
		Obra r = a.rua;
		double poste = a.poste();
		boolean antes = poste < 32;
		if (a.livre) {
			for (int k = 0; k < Canteiro.FUNIL.length; k++) {
				peca(Peca.CONE, r.ponto(Canteiro.FUNIL[k][0], Canteiro.FUNIL[k][1]), r.d, 0);
				peca(Peca.CONE, r.ponto(64 - Canteiro.FUNIL[k][0], Canteiro.FUNIL[k][1]), r.d, 0);
			}
			for (double k = 25; k < 40; k += 2.9)
				peca(Peca.BALIZADOR, r.ponto(k, 0.5), r.d, 1);
			for (int k = 0; k < 2; k++)
				vez[k] = peca(Peca.PARE_SIGA, k == 0 ? r.ponto(17.7, 5.6) : r.ponto(64 - 17.7, -5.6), k == 0 ? r.d : r.d.getOpposite(), 0);
			caminhao = peca(Peca.CAMINHAO, r.ponto(poste + (antes ? 2.2 : -2.2), 2.3), antes ? r.d : r.d.getOpposite(), 1);
		}
		double b = a.armario().subtract(r.ponto(0, 0)).dot(Vec3.atLowerCornerOf(r.d.getUnitVec3i()));
		eletricista = pessoa(Pessoa.de(7710, "eletricista_f_0").naFuncao("eletricista"), r.ponto(b + (antes ? -1.1 : 1.1), 6.1), a.armario());
		if (eletricista != null)
			eletricista.papel(this::equipe);
		FiguraEntity o = pessoa(Pessoa.de(7711, "eletricista_m_1").naFuncao("eletricista"), r.ponto(b, 6), a.armario());
		if (o != null) {
			o.pose(FiguraEntity.Pose.TRABALHANDO);
			o.papel(p -> Rodas.balao(o, "Primeiro desliga, depois confere, só então põe a mão. Sempre nessa ordem.", 110, 0));
		}
	}

	private @Nullable ServerPlayer ajudante;
	private int abreEm;
	private final PecaRuaEntity[] vez = new PecaRuaEntity[2];
	private @Nullable FiguraEntity noCesto;

	private void subirCesto() {
		Obra r = a.rua;
		double poste = a.poste();
		peca(Peca.CESTO, r.ponto(poste, 4.6), r.d.getClockWise(), 0);
		noCesto = pessoa(Pessoa.de(7712, "eletricista_m_0").naFuncao("eletricista"), r.ponto(poste, 4.6).add(0, 2.76, 0), r.ponto(poste, 6));
		if (noCesto != null)
			noCesto.pose(FiguraEntity.Pose.TRABALHANDO);
	}

	// ================================================================ A cada instante

	void tick() {
		t++;
		if (t % 20 == 1) {
			pecas.removeIf(Entity::isRemoved);
			pecas.forEach(e -> e.manter(60));
			gente.forEach(f -> f.manter(60));
		}
		if (a.fase == Apagao.Fase.EQUIPE && !equipe && (a.livre || a.t > 500))
			chegar();
		if (caminhao != null && a.fase == Apagao.Fase.EQUIPE && a.t > 0 && caminhao.estado() == 1 && caminhao.tickCount > 110) {
			caminhao.estado(0);
			subirCesto();
		}
		if (ajudante != null && t >= abreEm) {
			if (!ajudante.isRemoved() && a.fase == Apagao.Fase.EQUIPE)
				PacotesImprevistos.mandar(ajudante, new PacotesImprevistos.Painel(semente));
			ajudante = null;
		}
		if (t % 5 == 0)
			for (int s = 0; s < 2; s++)
				if (vez[s] != null)
					vez[s].estado(Interdicoes.aberta(l.getGameTime(), s == 0 ? Interdicoes.NESTA : Interdicoes.NA_OUTRA) ? 1 : 0);
		var r = l.getRandom();
		if (a.fase != Apagao.Fase.VOLTA) {
			if (armario != null && t % 30 == 0 && r.nextInt(3) == 0) {
				l.sendParticles(ParticleTypes.ELECTRIC_SPARK, armario.getX(), armario.getY() + 1.4, armario.getZ(), 7, 0.4, 0.3, 0.4, 0.05);
				l.playSound(null, armario.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.15F, 1.9F);
			}
			for (PecaRuaEntity g : new PecaRuaEntity[]{motor, motorHospital})
				if (g != null && t % 12 == 0) {
					l.playSound(null, g.blockPosition(), SoundEvents.MINECART_RIDING, SoundSource.BLOCKS, 0.16F, 0.62F);
					l.sendParticles(ParticleTypes.SMOKE, g.getX(), g.getY() + 1.6, g.getZ(), 1, 0.05, 0.05, 0.05, 0.01);
				}
			if (t % 340 == 60)
				pedidos();
		} else if (!voltou && a.t > 30)
			comemorar();
		if (a.fase == Apagao.Fase.VOLTA && a.t == Apagao.FIM - 95 && caminhao != null) {
			gente.stream().filter(f -> f.visual().startsWith("eletricista")).forEach(Entity::discard);
			pecas.stream().filter(e -> e.peca() == Peca.CESTO).forEach(Entity::discard);
			gente.removeIf(Entity::isRemoved);
			caminhao.estado(2);
		}
	}

	/** De vez em quando, quem precisa se faz ouvir. */
	private void pedidos() {
		int k = t / 340 % 4;
		if (k == 0 && !a.ajudou(Apagao.VELAS))
			for (int i = 0; i < semVela.length; i++)
				if (semVela[i] != null && (a.velas >> i & 1) == 0) {
					Rodas.balao(semVela[i], "Não acho nem o fósforo nesse escuro...", 110, 1);
					break;
				}
		if (k == 1 && doente != null && !a.ajudou(Apagao.REMEDIO))
			Rodas.balao(doente, "E o remédio, meu Deus? Ele não pode esquentar.", 110, 1);
		if (k == 2 && elevador != null && elevador.estado() == 0)
			Rodas.balao(elevador, "Oi? Tem alguém aí fora? O elevador parou!", 110, 1);
		if (k == 3 && velas != null)
			Rodas.balao(velas, "Tenho vela sobrando. Quem leva para os vizinhos?", 110, 0);
	}

	private void comemorar() {
		voltou = true;
		String[] v = {"Voltou! Viva a equipe!", "Olha lá, acendeu!", "Que alívio. Vou passar um café para todo mundo."};
		int k = 0;
		for (FiguraEntity f : gente)
			if (!f.visual().startsWith("eletricista") && k < 6) {
				if (k < v.length)
					Rodas.balao(f, v[k], 120, 2);
				if (k++ % 2 == 0)
					f.pose(FiguraEntity.Pose.FESTA);
			}
		if (elevador != null && elevador.estado() == 0)
			abrir(null);
	}

	void ajudar(ServerPlayer p, int qual, String motivo) {
		if (a.ajudou(qual))
			return;
		a.ajudas |= qual;
		Apagoes.salvar(l);
		if (Moralidade.pronto(p, "ajuda_luz_" + qual, 6000)) {
			Moralidade.ganhoRotina(p, 1, motivo);
			OficiosApi.somarReputacao(p, 2);
		}
		l.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1.2, p.getZ(), 8, 0.5, 0.5, 0.5, 0);
	}

	/** Os fios estão no lugar. */
	void pronto() {
		if (eletricista != null)
			Rodas.balao(eletricista, "Tudo ligado. Pode armar a chave geral!", 100, 2);
	}

	void desmontar() {
		pecas.forEach(Entity::discard);
		gente.forEach(Entity::discard);
		Falsos.tirarTodos(l, a.dono() + ":chama");
	}

	// ================================================================ Conversas

	private static boolean gastar(ServerPlayer p, Item i) {
		for (int k = 0; k < p.getInventory().getContainerSize(); k++)
			if (p.getInventory().getItem(k).is(i)) {
				p.getInventory().getItem(k).shrink(1);
				return true;
			}
		return false;
	}

	private boolean espirito(FiguraEntity f, ServerPlayer p) {
		if (Estados.encarnado(p))
			return false;
		Rodas.balao(f, "No escuro a gente reza mais, já reparou? E acalma.", 90, 2);
		return true;
	}

	private static int confianca(ServerPlayer p, Pessoa q) {
		return p.getData(RegistroConvivio.VINCULOS).de(q.id()).confianca();
	}

	private static Dialogo.Quadro fim(String fala, String motivo, int c) {
		return new Dialogo.Quadro(fala, motivo, c, List.of());
	}

	private void donaDasVelas(ServerPlayer p) {
		if (espirito(velas, p))
			return;
		Pessoa q = velas.pessoa();
		int c = confianca(p, q);
		if (a.ajudou(Apagao.VELAS)) {
			Rodas.balao(velas, "A rua ficou parecendo presépio. Que bonito ver isso.", 110, 2);
			return;
		}
		Conversas.roteiro(p, velas, q, "tem velas para dividir", () -> new Dialogo.Quadro("Guardo vela para essas horas. Três vizinhos estão no escuro, e minhas pernas não dão conta.", "", c,
				List.of(new Dialogo.Opcao(Atitude.GENTIL, "Eu levo para eles.", -1, () -> {
					int falta = ESCURAS.length - Integer.bitCount(a.velas), tem = p.getInventory().countItem(RegistroImprevistos.VELAS.get());
					if (tem < falta)
						p.getInventory().placeItemBackInInventory(new ItemStack(RegistroImprevistos.VELAS.get(), falta - tem));
					return fim("Deus te acompanhe. Põe num pires, longe da cortina!", "Entregue a quem está sem luz na calçada.", c);
				}), new Dialogo.Opcao(Atitude.SAIR, "Agora não consigo.", -1, () -> fim("Tudo bem. Alguém há de passar.", "", c)))));
	}

	/** Entrega uma vela ao vizinho {@code k}. */
	void receberVela(ServerPlayer p, int k) {
		FiguraEntity f = semVela[k];
		if (f == null || espirito(f, p))
			return;
		if ((a.velas >> k & 1) != 0) {
			Rodas.balao(f, "Já dá para achar a chinela. E para conversar melhor.", 90, 2);
			return;
		}
		if (!gastar(p, RegistroImprevistos.VELAS.get())) {
			Rodas.balao(f, "Você teria uma vela? Lá na esquina tem uma vizinha com várias.", 110, 1);
			return;
		}
		a.velas |= 1 << k;
		Obra o = a.rua(a.lado + (int) ESCURAS[k][0]);
		chama(Peca.VELA, o.ponto(ESCURAS[k][1] + 0.8, 7.2));
		l.playSound(null, f.blockPosition(), SoundEvents.FLINTANDSTEEL_USE, SoundSource.NEUTRAL, 0.6F, 1.1F);
		Rodas.balao(f, new String[]{"Que claridade boa! Agradece a ela por mim.", "Chegou em boa hora. As crianças já estavam com medo.", "Uma luzinha só e a casa já é outra."}[k], 110, 2);
		p.getData(RegistroConvivio.VINCULOS).de(f.pessoa().id()).aproximar(5);
		if (Integer.bitCount(a.velas) == ESCURAS.length)
			ajudar(p, Apagao.VELAS, "Levou velas aos vizinhos");
		else
			Apagoes.salvar(l);
	}

	void remedio(ServerPlayer p) {
		if (espirito(doente, p))
			return;
		Pessoa q = doente.pessoa();
		if (a.ajudou(Apagao.REMEDIO)) {
			Rodas.balao(doente, "Está geladinho, guardado na caixa. Durmo em paz.", 100, 2);
			return;
		}
		if (gastar(p, RegistroImprevistos.TERMICA.get())) {
			Obra s = a.rua(a.lado + 1);
			peca(Peca.TERMICA, s.ponto(24.1, 7.3), s.d.getCounterClockWise(), 0);
			Rodas.balao(doente, "Com gelo e tudo! Assim o remédio aguenta até amanhã. Que Deus lhe pague.", 130, 2);
			p.getData(RegistroConvivio.VINCULOS).de(q.id()).aproximar(12);
			ajudar(p, Apagao.REMEDIO, "Ajudou a guardar um remédio");
			return;
		}
		int c = confianca(p, q);
		Conversas.roteiro(p, doente, q, "precisa de ajuda", () -> new Dialogo.Quadro("Meu remédio tem de ficar na geladeira, e ela já está esquentando. Não sei o que fazer.", "", c,
				List.of(new Dialogo.Opcao(Atitude.GENTIL, "Calma. Alguém aqui perto deve ter gelo.", -1, () -> fim("Será? Dizem que na outra ponta da calçada ligaram um gerador.", "Procure quem está com o gerador, na mesma calçada.", c)),
						new Dialogo.Opcao(Atitude.PRATICA, "Deixe a geladeira fechada por enquanto.", -1, () -> fim("Boa ideia, não abro mais. Mas gelo ia me deixar em paz.", "O vizinho do gerador, na mesma calçada, pode ter gelo.", c)))));
	}

	private void donoDoGerador(ServerPlayer p) {
		if (espirito(gerador, p))
			return;
		Pessoa q = gerador.pessoa();
		int c = confianca(p, q);
		Conversas.roteiro(p, gerador, q, "ligou um gerador", () -> new Dialogo.Quadro("Liguei a geladeira do bairro todo aqui! Fica do lado de fora, por causa da fumaça. Precisa de alguma coisa?", "", c,
				a.ajudou(Apagao.REMEDIO) ? List.of() : List.of(new Dialogo.Opcao(Atitude.PRATICA, "Tem gelo? É para guardar o remédio de uma pessoa.", -1, () -> {
					if (p.getInventory().countItem(RegistroImprevistos.TERMICA.get()) == 0)
						p.getInventory().placeItemBackInInventory(RegistroImprevistos.TERMICA.toStack());
					return fim("Claro! Leva a caixa térmica inteira. Remédio não espera.", "Leve a caixa a quem pediu, na mesma calçada.", c);
				}), new Dialogo.Opcao(Atitude.SAIR, "Só passei para ver se está tudo bem.", -1, () -> fim("Tudo em ordem. Boa noite para você.", "", c)))));
	}

	/** Falar com quem está preso, pela porta do elevador. */
	void preso(ServerPlayer p) {
		if (elevador.estado() != 0)
			return;
		if (!Estados.encarnado(p)) {
			Rodas.balao(elevador, "Engraçado... de repente me deu uma calma.", 90, 2);
			return;
		}
		Pessoa q = elevador.quem;
		int c = confianca(p, q);
		Conversas.roteiro(p, elevador, q, "do outro lado da porta", () -> acalmar(p, q, c, 0, "Parou no meio do caminho, e está tudo escuro! Falta ar aqui dentro."));
	}

	private static final String[][] FALAS = {
			{"Oi! Estou aqui na porta e não vou embora.", "Tem ar, sim: o elevador é ventilado. Respire devagar comigo.", "Fica quieto que já vem alguém."},
			{"Inspire contando até quatro... agora solte.", "A equipe da luz já foi chamada.", "Tente forçar a porta aí por dentro."},
			{"Me conta: o que você ia fazer hoje à noite?", "Vou usar a chave de emergência. Fique longe da porta.", "É só um elevador, não é para tanto."}};
	private static final String[][] RESPOSTAS = {
			{"Ai, que bom ouvir uma voz. Fica aí, por favor.", "Ventilado? Está bem... estou tentando.", "Falar é fácil para quem está do lado de fora..."},
			{"Quatro... isso. Meu coração já está mais manso.", "Então é só esperar. Melhor assim.", "Forçar? Fiquei com mais medo. Melhor não mexer."},
			{"Ia ligar para minha irmã. Faz tempo que não ligo. Hoje eu ligo!", "Estou encostado no fundo. Pode abrir!", "Queria ver você aqui..."}};
	private static final Atitude[] TOM = {Atitude.GENTIL, Atitude.PRATICA, Atitude.DURA};

	private Dialogo.Quadro acalmar(ServerPlayer p, Pessoa q, int c, int passo, String fala) {
		if (passo >= FALAS.length) {
			abrir(p);
			return fim(fala, "A chave de emergência girou e a porta abriu.", c);
		}
		List<Dialogo.Opcao> v = new ArrayList<>();
		for (int k = 0; k < 3; k++) {
			int n = k;
			v.add(new Dialogo.Opcao(TOM[k], FALAS[passo][k], -1, () -> acalmar(p, q, c, n == 2 ? passo : passo + 1, RESPOSTAS[passo][n])));
		}
		return new Dialogo.Quadro(fala, passo == 0 ? "Fale com calma: quem está preso escuta mais o tom do que as palavras." : "", c, v);
	}

	void abrir(@Nullable ServerPlayer p) {
		elevador.estado(1);
		l.playSound(null, elevador.blockPosition(), SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 0.9F, 0.8F);
		Pessoa q = elevador.quem;
		FiguraEntity f = pessoa(q, elevador.position(), corredor);
		if (f != null) {
			f.ir(saida, 0.05);
			Rodas.balao(f, p == null ? "A luz voltou e a porta abriu! Ufa." : "Nunca vou esquecer essa voz do outro lado da porta.", 140, 2);
			f.papel(x -> Rodas.balao(f, "Vou de escada por uns dias. Faz bem para o coração!", 100, 0));
		}
		if (p != null) {
			p.getData(RegistroConvivio.VINCULOS).de(q.id()).aproximar(14);
			ajudar(p, Apagao.ELEVADOR, "Acalmou alguém preso no elevador");
		}
	}

	private void equipe(ServerPlayer p) {
		if (espirito(eletricista, p))
			return;
		Pessoa q = eletricista.pessoa();
		int c = confianca(p, q);
		if (a.fase != Apagao.Fase.EQUIPE) {
			Rodas.balao(eletricista, "Serviço feito. Obrigada pela paciência, pessoal!", 90, 2);
			return;
		}
		Conversas.roteiro(p, eletricista, q, "equipe da luz", () -> new Dialogo.Quadro("Achamos o defeito: os fios deste armário queimaram. Já desliguei a chave geral.", "", c,
				List.of(new Dialogo.Opcao(Atitude.PRATICA, "Posso ajudar a religar?", -1, () -> {
					ajudante = p;
					abreEm = t + 50; // o tempo de ler a resposta
					return fim("Pode! Está tudo desligado. Põe estas luvas e liga cada fio no borne da mesma cor.", "", c);
				}), new Dialogo.Opcao(Atitude.CURIOSA, "Demora muito?", -1, () -> fim("Com mais um par de mãos, um minuto. Só nós, uns quatro.", "", c)),
						new Dialogo.Opcao(Atitude.SAIR, "Bom trabalho.", -1, () -> fim("Valeu! Cuidado na esquina: sem sinal, todo mundo para e olha.", "", c)))));
	}

	Vec3 corredor() {
		return corredor;
	}

	/** Para os testes e as ações: quantas peças de um tipo há na cena. */
	long quantas(Peca x) {
		return pecas.stream().filter(e -> !e.isRemoved() && e.peca() == x).count();
	}
}
