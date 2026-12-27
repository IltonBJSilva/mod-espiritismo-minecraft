package net.mcreator.modespiritismominecraft.espiritismo.imprevistos;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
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
import net.mcreator.modespiritismominecraft.espiritismo.oficios.OficiosApi;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

/** O que se vê de uma {@link Obra} quando há alguém por perto: sinalização, máquinas, equipe e quem precisa de ajuda. Nada disto se salva. */
final class Canteiro {
	/** Cones que afunilam a pista na entrada do desvio (avanço, lado). O jogador pode colocá-los. */
	static final double[][] FUNIL = {{18.6, 4.1}, {20.6, 2.9}, {22.6, 1.4}};
	private static final String[] CONVERSA = {"Mais um palmo e a gente chega nele.", "Cuidado com o pé aí, Zé!", "Hoje rende. O tempo ajudou.", "Quem fez esse cano fez bem. Durou a vida toda.", "Bom dia! Pode passar pelo corredor.",
			"Depois do almoço a gente fecha esse lado.", "Olha o caminhão! Segura um pouquinho.", "Minha filha passa aqui todo dia para a escola."};

	private final ServerLevel l;
	private final Obra o;
	private final List<PecaRuaEntity> pecas = new ArrayList<>();
	private final Map<String, PecaRuaEntity> por = new HashMap<>();
	final List<FiguraEntity> equipe = new ArrayList<>();
	/** Marcas do chão que ainda esperam um cone. */
	final PecaRuaEntity[] marcas = new PecaRuaEntity[FUNIL.length];
	private int etapa = -1, t;
	private boolean dia, desvioPronto;
	// ---- Quem pede companhia para atravessar
	@Nullable FiguraEntity idoso;
	private @Nullable ServerPlayer guia;
	private int passo, idosoVida;

	private static final double[][] CAMINHO = {{23, 7}, {26.4, 7}, {33, 7}, {39.6, 7}, {43, 6.8}};

	Canteiro(ServerLevel l, Obra o) {
		this.l = l;
		this.o = o;
	}

	private void peca(String nome, Peca p, double a, double lado, float giro, int estado) {
		PecaRuaEntity e = PecaRuaEntity.criar(l, p, o.ponto(a, lado), o.d.toYRot() + giro, estado);
		if (e != null) {
			pecas.add(e);
			por.put(nome, e);
		}
	}

	private @Nullable FiguraEntity pessoa(int n, String visual, String funcao, double a, double lado, double y, double olhaA, double olhaLado, FiguraEntity.Pose pose) {
		FiguraEntity f = FiguraEntity.criar(l, o.ponto(a, lado).add(0, y, 0), 0, Pessoa.de(7600 + n + o.i * 8L + o.j * 64L, visual).naFuncao(funcao), pose, false);
		if (f != null) {
			f.olhar(o.ponto(olhaA, olhaLado));
			f.papel(p -> falar(f, p));
			equipe.add(f);
		}
		return f;
	}

	/** Monta (ou refaz, na troca de etapa e de turno) tudo o que fica no lugar. */
	private void montar() {
		pecas.forEach(Entity::discard);
		equipe.forEach(Entity::discard);
		pecas.clear();
		por.clear();
		equipe.clear();
		for (PecaRuaEntity m : marcas)
			if (m != null)
				m.discard();
		java.util.Arrays.fill(marcas, null);
		etapa = o.etapa;
		dia = Obras.trabalho(l);
		desvioPronto = o.ajudou(Obra.DESVIO);
		boolean fim = o.etapa() == Obra.Etapa.CURA;
		for (int k = 0; k < FUNIL.length; k++) {
			if (o.etapa() == Obra.Etapa.SINALIZACAO && !o.ajudou(Obra.DESVIO))
				marcar(k);
			else
				peca("cone" + k, Peca.CONE, FUNIL[k][0], FUNIL[k][1], 0, 0);
			peca("volta" + k, Peca.CONE, 64 - FUNIL[k][0], FUNIL[k][1], 0, 0);
		}
		for (int s = 0; s < 2; s++) { // quem controla a vez de cada lado
			double a = s == 0 ? 17.7 : 64 - 17.7, lado = s == 0 ? 5.6 : -5.6;
			if (!o.fechada)
				peca("vez" + s, Peca.PARE_SIGA, a, lado, s * 180F, 0);
		}
		for (double a = 26.6; a < 39.5; a += 3.2)
			if (fim)
				peca("eixo" + a, Peca.CONE, a, 0.4, 0, 0);
			else
				peca("eixo" + a, Peca.BARREIRA, a, 0.4, 90, 0);
		if (fim)
			return;
		peca("frente", Peca.BARREIRA, 25, 2.6, 0, 0);
		peca("fundo", Peca.BARREIRA, 39.6, 2.6, 0, 0);
		peca("placa", Peca.PLACA, 24.2, 3.2, 180, 0);
		peca("placa2", Peca.PLACA, 40.4, 3.2, 0, 0);
		for (double a : new double[]{24.9, 28.2, 31.4, 34.6, 39.7})
			peca("luz" + a, Peca.BALIZADOR, a, 0.35, 0, 0);
		if (o.fechada)
			for (int s = 0; s < 2; s++) {
				double a = s == 0 ? 25 : 39.6, b = s == 0 ? 10.5 : 53.5;
				peca("lado" + s, Peca.BARREIRA, a, -2.6, 0, 0);
				peca("longe" + s, Peca.PLACA, b, s == 0 ? 2.5 : -2.5, s == 0 ? 180 : 0, 0);
				peca("bal" + s, Peca.BALIZADOR, b, s == 0 ? 1.2 : -1.2, 0, 0);
			}
		for (int k = 0; k < 4; k++)
			peca("passarela" + k, Peca.PASSARELA, 28.5 + 3 * k, 7, 0, 0);
		if (o.etapa() == Obra.Etapa.BRITA || o.etapa() == Obra.Etapa.ASFALTO)
			peca("maquina", Peca.ROLO, 27.6, 2.4, 0, dia ? 1 : 0);
		else
			peca("maquina", Peca.ESCAVADEIRA, 27.7, 2.45, 0, dia && o.etapa() != Obra.Etapa.SINALIZACAO && o.etapa() != Obra.Etapa.CANO ? 1 : 0);
		if (o.etapa().ordinal() >= Obra.Etapa.VALA.ordinal() && o.etapa() != Obra.Etapa.ASFALTO)
			peca("monte", Peca.MONTE, 38.3, 2.5, 0, 0);
		if (o.etapa().ordinal() < Obra.Etapa.CANO.ordinal())
			peca("canos", Peca.CANOS, 32.8, 4.4, 0, 0);
		peca("apoio", Peca.APOIO, 27.2, 4.45, 90, 0);
		if (!dia)
			return;
		pessoa(0, "operario_f_0", "mestre de obras", 24.6, 6.6, 0, 20, 5, FiguraEntity.Pose.EM_PE);
		var trabalha = o.etapa() == Obra.Etapa.SINALIZACAO ? FiguraEntity.Pose.EM_PE : FiguraEntity.Pose.TRABALHANDO;
		pessoa(1, "operario_m_1", "operário da obra", 30.2, 4.5, 0, 33, 2.5, trabalha);
		if (o.etapa() == Obra.Etapa.CANO)
			pessoa(2, "operario_m_0", "encanador da obra", 36, 1.6, -0.93, 34, 2.6, FiguraEntity.Pose.AJOELHADA);
		else
			pessoa(2, "operario_m_0", "operário da obra", 36.6, 4.5, 0, 34, 2.5, trabalha);
		if (!o.fechada) {
			pessoa(3, "operario_f_1", "sinaleira", 18.3, 5.7, 0, 12, 2.5, FiguraEntity.Pose.EM_PE);
			pessoa(4, "operario_m_1", "sinaleiro", 64 - 18.3, -5.7, 0, 52, -2.5, FiguraEntity.Pose.EM_PE);
		}
	}

	private void marcar(int k) {
		PecaRuaEntity m = PecaRuaEntity.criar(l, Peca.MARCA, o.ponto(FUNIL[k][0], FUNIL[k][1]), o.d.toYRot(), 0);
		if (m == null)
			return;
		marcas[k] = m;
		m.papel(p -> por(p, k));
	}

	/** O jogador põe um cone na marca {@code k}. */
	void por(ServerPlayer p, int k) {
		if (marcas[k] == null || !Estados.encarnado(p))
			return;
		if (!gastar(p, RegistroImprevistos.CONES.get())) {
			p.sendOverlayMessage(net.minecraft.network.chat.Component.literal("Peça os cones à mestre de obras, na entrada do corredor."));
			return;
		}
		marcas[k].discard();
		marcas[k] = null;
		peca("cone" + k, Peca.CONE, FUNIL[k][0], FUNIL[k][1], 0, 0);
		l.playSound(null, p.blockPosition(), SoundEvents.WOOD_PLACE, SoundSource.PLAYERS, 0.8F, 1.3F);
		for (PecaRuaEntity m : marcas)
			if (m != null)
				return;
		desvioPronto = true;
		ajudar(p, Obra.DESVIO, "Sinalizou um desvio");
		if (!equipe.isEmpty())
			Rodas.balao(equipe.getFirst(), "Ficou na linha certinha! Agora ninguém se assusta na curva.", 110, 2);
	}

	private static boolean gastar(ServerPlayer p, Item i) {
		for (int k = 0; k < p.getInventory().getContainerSize(); k++)
			if (p.getInventory().getItem(k).is(i)) {
				p.getInventory().getItem(k).shrink(1);
				return true;
			}
		return false;
	}

	void ajudar(ServerPlayer p, int qual, String motivo) {
		if (o.ajudou(qual))
			return;
		o.ajudas |= qual;
		Obras.salvar(l);
		if (Moralidade.pronto(p, "ajuda_obra_" + qual, 6000)) {
			Moralidade.ganhoRotina(p, 1, motivo);
			OficiosApi.somarReputacao(p, 2);
		}
		l.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 1.2, p.getZ(), 8, 0.5, 0.5, 0.5, 0);
	}

	// ================================================================ A cada instante

	void tick() {
		t++;
		if (etapa != o.etapa || t % 20 == 0 && (dia != Obras.trabalho(l) || desvioPronto != o.ajudou(Obra.DESVIO)) || t % 40 == 0 && pecas.stream().anyMatch(Entity::isRemoved))
			montar();
		if (t % 20 == 1) {
			pecas.forEach(e -> e.manter(60));
			equipe.forEach(e -> e.manter(60));
			for (PecaRuaEntity m : marcas)
				if (m != null)
					m.manter(60);
			chao();
			boolean escuro = l.isDarkOutside() || l.isRaining();
			por.forEach((n, e) -> {
				if (e.peca() == Peca.BALIZADOR || e.peca() == Peca.BARREIRA)
					e.estado(escuro ? 1 : 0);
			});
		}
		if (t % 5 == 0)
			for (int s = 0; s < 2; s++) {
				PecaRuaEntity v = por.get("vez" + s);
				if (v != null)
					v.estado(Interdicoes.aberta(l.getGameTime(), s == 0 ? Interdicoes.NESTA : Interdicoes.NA_OUTRA) ? 1 : 0);
			}
		if (dia)
			barulho();
		if (idoso != null)
			acompanhar();
	}

	private void chao() {
		for (int c = 0; c < Obra.COLUNAS; c++)
			for (int f = 0; f < 3; f++) {
				var p = o.cava(c, f);
				if (!l.isLoaded(p))
					continue;
				var s = o.visto(c, f);
				if (s != null && Obras.asfalto(l, p))
					Falsos.por(l, p, s, o.dono());
				else
					Falsos.tirar(l, p);
			}
	}

	private void barulho() {
		var r = l.getRandom();
		int c = Math.min(Obra.COLUNAS - 1, (int) ((long) o.progresso * Obra.COLUNAS / Obra.DURACAO));
		Vec3 onde = o.ponto(Obra.CAVA + c, 2.5);
		SoundEvent som = null;
		var po = switch (o.etapa()) {
			case QUEBRA -> {
				som = t % 46 < 24 && t % 4 == 0 ? SoundEvents.STONE_HIT : null;
				yield Blocks.COBBLESTONE;
			}
			case VALA -> {
				som = t % 34 == 0 ? SoundEvents.GRAVEL_BREAK : null;
				yield Blocks.DIRT;
			}
			case CANO -> {
				som = t % 60 < 24 && t % 8 == 0 ? SoundEvents.COPPER_HIT : null;
				yield null;
			}
			case BRITA -> {
				som = t % 40 == 0 ? SoundEvents.GRAVEL_PLACE : null;
				yield Blocks.GRAVEL;
			}
			case ASFALTO -> {
				if (t % 8 == 0)
					l.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, onde.x, onde.y + 0.1, onde.z, 1, 0.8, 0, 0.8, 0.004);
				yield null;
			}
			default -> null;
		};
		if (som != null) {
			l.playSound(null, onde.x, onde.y, onde.z, som, SoundSource.NEUTRAL, 0.45F, 0.8F + r.nextFloat() * 0.3F);
			if (po != null)
				l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, po.defaultBlockState()), onde.x, onde.y + 0.15, onde.z, 6, 0.6, 0.1, 0.6, 0.05);
		}
		if (t % 900 == 300 && equipe.size() > 2)
			Rodas.balao(equipe.get(r.nextInt(equipe.size())), CONVERSA[r.nextInt(CONVERSA.length)], 100, 0);
	}

	/** Tira tudo e mostra de novo a rua como ela é. */
	void desmontar() {
		pecas.forEach(Entity::discard);
		equipe.forEach(Entity::discard);
		for (PecaRuaEntity m : marcas)
			if (m != null)
				m.discard();
		if (idoso != null)
			idoso.discard();
		idoso = null;
		Falsos.tirarTodos(l, o.dono());
	}

	@Nullable
	PecaRuaEntity achar(Peca p) {
		return pecas.stream().filter(e -> e.peca() == p && !e.isRemoved()).findFirst().orElse(null);
	}

	// ================================================================ Conversa com a equipe

	private void falar(FiguraEntity f, ServerPlayer p) {
		if (!Estados.encarnado(p)) {
			Rodas.balao(f, "Bateu um vento bom agora. Deu até ânimo.", 80, 2);
			return;
		}
		Pessoa q = f.pessoa();
		boolean chefe = equipe.indexOf(f) == 0;
		if (!chefe && entregar(f, p))
			return;
		int c = p.getData(RegistroConvivio.VINCULOS).de(q.id()).confianca();
		Conversas.roteiro(p, f, q, chefe ? "mestre de obras" : "trabalha na obra", () -> chefe ? chefe(p, c, "Oi! Estamos trocando " + o.motivo.nome + ". Etapa de agora: " + o.etapa().nome.toLowerCase(java.util.Locale.ROOT) + ".", "")
				: new Dialogo.Quadro(equipe.indexOf(f) > 2 ? "Seguro um lado, solto o outro. Todo mundo chega, é só esperar a vez." : "Pode passar pelo corredor de madeira, viu? Aqui dentro é só com capacete.", "", c,
						List.of(new Dialogo.Opcao(Atitude.GENTIL, "Bom trabalho para vocês.", -1, () -> new Dialogo.Quadro("Valeu! Quando ficar pronto, passa aqui para ver.", "", c, List.of())))));
	}

	/** Entrega o que o jogador trouxe; true se havia o que entregar. */
	boolean entregar(FiguraEntity f, ServerPlayer p) {
		for (int qual : new int[]{Obra.AGUA, Obra.FERRAMENTAS})
			if (!o.ajudou(qual) && gastar(p, qual == Obra.AGUA ? RegistroImprevistos.AGUA.get() : RegistroImprevistos.FERRAMENTAS.get())) {
				l.playSound(null, f.blockPosition(), qual == Obra.AGUA ? SoundEvents.GENERIC_DRINK.value() : SoundEvents.CHAIN_PLACE, SoundSource.NEUTRAL, 0.8F, 1F);
				Rodas.balao(f, qual == Obra.AGUA ? "Água geladinha! Chegou na hora certa. Vou dividir com o pessoal." : "Era essa a chave que faltava. Agora vai!", 110, 2);
				ajudar(p, qual, qual == Obra.AGUA ? "Levou água à equipe da obra" : "Levou ferramentas à equipe da obra");
				return true;
			}
		return false;
	}

	private static void dar(ServerPlayer p, Item i, int n) {
		int tem = p.getInventory().countItem(i);
		if (tem < n)
			p.getInventory().placeItemBackInInventory(new ItemStack(i, n - tem));
	}

	Dialogo.Quadro chefe(ServerPlayer p, int c, String fala, String motivo) {
		List<Dialogo.Opcao> v = new ArrayList<>();
		if (o.etapa() == Obra.Etapa.SINALIZACAO && !o.ajudou(Obra.DESVIO))
			v.add(new Dialogo.Opcao(Atitude.PRATICA, "Posso ajudar a sinalizar o desvio.", -1, () -> {
				dar(p, RegistroImprevistos.CONES.get(), FUNIL.length);
				return new Dialogo.Quadro("Que bom! Toma três cones. Põe um em cada marca amarela, com calma e olhando os carros.", "Clique em cada marca no chão com os cones.", c, List.of());
			}));
		if (!o.ajudou(Obra.AGUA))
			v.add(new Dialogo.Opcao(Atitude.GENTIL, "O pessoal já bebeu água?", -1, () -> {
				dar(p, RegistroImprevistos.AGUA.get(), 1);
				return new Dialogo.Quadro("Nem deu tempo, com esse sol. Leva estas garrafas para quem está na vala?", "Entregue a alguém da equipe.", c, List.of());
			}));
		if (!o.ajudou(Obra.FERRAMENTAS))
			v.add(new Dialogo.Opcao(Atitude.PRATICA, "Falta alguma ferramenta?", -1, () -> {
				dar(p, RegistroImprevistos.FERRAMENTAS.get(), 1);
				return new Dialogo.Quadro("A caixa ficou aqui comigo e eles estão lá dentro. Você leva?", "Entregue a alguém da equipe.", c, List.of());
			}));
		v.add(new Dialogo.Opcao(Atitude.CURIOSA, "Quando a rua volta ao normal?", -1, () -> chefe(p, c, o.etapa() == Obra.Etapa.CURA ? "Falta só esfriar. Mais um pouquinho e tiramos os cones."
				: "Faltam " + (Obra.Etapa.values().length - o.etapa) + " etapas. De noite a gente descansa e deixa tudo iluminado. Vai ficar igualzinha, só que com cano novo.", "")));
		v.add(new Dialogo.Opcao(Atitude.SAIR, "Bom trabalho.", -1, () -> new Dialogo.Quadro("Vai pelo corredor, que é seguro!", "", c, List.of())));
		return new Dialogo.Quadro(fala, motivo, c, v);
	}

	// ================================================================ Atravessar junto

	/** Alguém de idade para na entrada do corredor, sem saber por onde ir. */
	boolean chamarIdoso() {
		if (idoso != null && !idoso.isRemoved() || o.etapa() == Obra.Etapa.CURA)
			return false;
		Pessoa q = null;
		for (int k = 0; k < 40 && (q == null || q.crianca() || !q.visual().matches("(morador|artesao)_[mf]_[37]")); k++)
			q = Cidades.sortear(l, o.meio(), l.getRandom(), id -> false);
		if (!q.visual().matches("(morador|artesao)_[mf]_[37]"))
			q = Pessoa.de(q.id(), l.getRandom().nextBoolean() ? "morador_f_3" : "morador_m_7");
		Pessoa quem = q;
		idoso = FiguraEntity.criar(l, o.ponto(CAMINHO[0][0], CAMINHO[0][1]), 0, quem, FiguraEntity.Pose.EM_PE, false);
		if (idoso == null)
			return false;
		idoso.olhar(o.ponto(30, 3));
		idoso.papel(this::pedido);
		idosoVida = 3600;
		passo = 0;
		guia = null;
		Rodas.balao(idoso, "Ih... Fecharam a rua. E agora, por onde eu passo?", 120, 1);
		return true;
	}

	private void pedido(ServerPlayer p) {
		if (!Estados.encarnado(p) || passo >= CAMINHO.length) {
			Rodas.balao(idoso, "Vou com Deus. Tudo se ajeita.", 80, 2);
			return;
		}
		Pessoa q = idoso.pessoa();
		int c = p.getData(RegistroConvivio.VINCULOS).de(q.id()).confianca();
		if (guia == p) {
			Rodas.balao(idoso, "Vou no meu passo, viu? Joelho não tem pressa.", 80, 0);
			return;
		}
		Conversas.roteiro(p, idoso, q, "quer atravessar a obra", () -> new Dialogo.Quadro("Com esse barulho todo eu me atrapalho. Dá para passar por ali?", "", c, List.of(
				new Dialogo.Opcao(Atitude.GENTIL, "Dá, sim. Vamos juntos, no seu passo.", -1, () -> {
					guia = p;
					passo = 1;
					return new Dialogo.Quadro("Ah, que gentileza. Vamos conversando.", "Ande devagar pelo corredor de madeira. Se você se afastar, " + q.nome() + " espera.", c, List.of());
				}), new Dialogo.Opcao(Atitude.PRATICA, "É só seguir o corredor de madeira.", -1, () -> new Dialogo.Quadro("Sei... Vou tomar coragem e daqui a pouco vou.", "", c, List.of())))));
	}

	private void acompanhar() {
		if (idoso.isRemoved() || --idosoVida <= 0) {
			idoso.discard();
			idoso = null;
			return;
		}
		idoso.manter(60);
		if (guia == null || passo >= CAMINHO.length) {
			if (passo >= CAMINHO.length && idoso.parada())
				idosoVida = Math.min(idosoVida, 100);
			return;
		}
		if (guia.isRemoved() || guia.level() != l || guia.distanceToSqr(idoso) > 40 * 40) {
			guia = null;
			idoso.ir(null, 0);
			return;
		}
		boolean junto = guia.distanceToSqr(idoso) < 5.5 * 5.5;
		if (!junto) {
			idoso.ir(null, 0);
			idoso.olhar(guia.position());
			if (t % 160 == 0)
				Rodas.balao(idoso, "Espera um pouquinho?", 60, 1);
			return;
		}
		Vec3 alvo = o.ponto(CAMINHO[passo][0], CAMINHO[passo][1]);
		if (idoso.position().distanceTo(alvo) < 0.2) {
			passo++;
			if (passo == 3)
				Rodas.balao(idoso, "Trabalhei em obra também, sabia? Naquele tempo era tudo na enxada.", 110, 0);
			if (passo >= CAMINHO.length) {
				chegou(guia);
				return;
			}
			alvo = o.ponto(CAMINHO[passo][0], CAMINHO[passo][1]);
		}
		idoso.ir(alvo, 0.075);
	}

	private void chegou(ServerPlayer p) {
		Rodas.balao(idoso, "Pronto! Com companhia nem senti medo. Deus lhe pague.", 130, 2);
		p.getData(RegistroConvivio.VINCULOS).de(idoso.pessoa().id()).aproximar(12);
		ajudar(p, Obra.IDOSO, "Acompanhou alguém pela obra");
	}
}
