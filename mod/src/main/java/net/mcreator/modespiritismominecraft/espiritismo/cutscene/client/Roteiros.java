package net.mcreator.modespiritismominecraft.espiritismo.cutscene.client;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cutscene.AtorEntity;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.AtorEntity.Gesto;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.AtorEntity.Pose;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.Cutscene;
import net.mcreator.modespiritismominecraft.espiritismo.cutscene.Trajeto;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;

import static net.mcreator.modespiritismominecraft.espiritismo.cutscene.Trajeto.em;

import org.jspecify.annotations.Nullable;

/** O que acontece em cada cena. Tempos em segundos; posições por {@code em(origem, rumo, direita, cima, frente)}. */
final class Roteiros {
	private Roteiros() {
	}

	static void montar(Cutscene c, Palco p) {
		switch (c) {
			case ABERTURA -> abertura(p);
			case DESPERTAR -> despertar(p);
			case CHEGADA -> chegada(p);
			case REENCONTRO -> reencontro(p);
			case AEROBUS -> aerobus(p);
			case GABINETE -> gabinete(p);
			case UMBRAL -> umbral(p);
			case SOCORRO -> socorro(p);
			case RENASCIMENTO -> renascimento(p);
			case CIDADE -> cidade(p);
		}
	}

	/** Mundo novo: do alto até alguém que acorda para a vida, com quem o protege logo atrás. */
	private static void abertura(Palco p) {
		Vec3 o = p.eu;
		float y = p.aberto(o, 32);
		AtorEntity voce = p.voce(o, y);
		Vec3 tras = p.perto(o, y + 150, 1.7);
		AtorEntity amigo = p.espirito("npc/mentor", tras, Palco.rumo(tras, o));
		p.musica = Sons.MUSICA_ABERTURA;

		p.tomada(5.5).camera(em(o, y, 14, 24, -20), em(o, y, 9, 13, -15), em(o, y, 5, 5, -9)).olha(em(o, y, 0, 6, 26), em(o, y, 0, 2, 4)).lente(66, 58).pivo = o.add(0, 2, 0);
		p.titulo(1, 5, "Uma nova vida", "na Terra, outra vez");

		p.tomada(6).camera(em(o, y, -2.6, 1.5, 3.4), em(o, y, -0.4, 1.7, 3.1), em(o, y, 1.4, 1.9, 3)).olha(em(o, y, 0, 1.45, 0), em(o, y, 0.2, 1.5, -0.4)).lente(56, 48);
		p.narra(6, 8.3, "Antes do primeiro passo, houve uma promessa.");
		p.narra(8.6, 11.3, "Você não se lembra dela. Quem ama você, sim.");
		p.em(6.6, () -> amigo.alfa(1));
		p.em(8.6, () -> amigo.gesto(Gesto.ESTENDER));
		p.luzes(6.6, 11, tras, 0.7, ParticleTypes.END_ROD, 1);
		p.som(6.6, Sons.PRECE, 0.4F, 1);

		p.tomada(5).camera(em(o, y, 1.6, 2, -3.4), em(o, y, 2.6, 3.4, -5.6)).olha(em(o, y, 0, 1.9, 3), em(o, y, 0, 3.5, 12)).lente(56, 64);
		p.em(12, () -> voce.gesto(Gesto.OLHAR_ALTO));
		p.em(13, () -> amigo.alfa(0));
		p.em(14, () -> voce.gesto(Gesto.NENHUM));
		Vec3 longe = p.perto(o, y, 5);
		p.em(14.2, () -> voce.ir(longe, 1.7));
		p.narra(12.2, 16, "Toda vida é uma chance de amar melhor.");
	}

	private record Cama(Vec3 meio, float cabeceira) {
	}

	/** A cama livre mais próxima. */
	private static @Nullable Cama cama(Palco p) {
		Cama r = null;
		double menor = 14 * 14;
		for (BlockPos b : BlockPos.betweenClosed(BlockPos.containing(p.eu).offset(-11, -2, -13), BlockPos.containing(p.eu).offset(11, 3, 13))) {
			BlockState s = p.level.getBlockState(b);
			if (!(s.getBlock() instanceof BedBlock) || s.getValue(BedBlock.PART) != BedPart.HEAD)
				continue;
			Direction d = s.getValue(BedBlock.FACING);
			Vec3 m = Vec3.atBottomCenterOf(b).add(-d.getStepX() * 0.5, 0.5625, -d.getStepZ() * 0.5);
			double q = m.distanceToSqr(p.eu);
			if (q < menor && p.level.getBlockState(b.above()).isAir() && p.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(b).inflate(0.8), e -> !(e instanceof net.minecraft.world.entity.player.Player)).isEmpty()) {
				menor = q;
				r = new Cama(m, d.toYRot());
			}
		}
		return r;
	}

	/** Depois da passagem: abrir os olhos numa cama limpa, entre pessoas que esperavam por isso. */
	private static void despertar(Palco p) {
		Cama k = cama(p);
		Vec3 o = k == null ? p.eu.add(0, 0.1, 0) : k.meio;
		float y = k == null ? p.aberto(p.eu, 8) : k.cabeceira + 180; // para onde se olha ao sentar
		double chao = k == null ? -0.1 : -0.5625;
		AtorEntity voce = p.voce(o, y);
		voce.poseInicial(Pose.DEITADO);
		// O lado com mais espaço fica para a câmera; quem cuida fica do outro.
		double lado = Trajeto.livre(p.level, o.add(0, 1, 0), Vec3.directionFromRotation(0, y + 90), 6) >= Trajeto.livre(p.level, o.add(0, 1, 0), Vec3.directionFromRotation(0, y - 90), 6) ? 1 : -1;
		Vec3 a = em(o, y, -lado * 1.05, chao, -0.35), b = em(o, y, -lado * 1.05, chao, 1.0);
		AtorEntity cuida = p.ator(Palco.pele("populacao/narcisa"), a, Palco.rumo(a, o)), medico = p.ator(Palco.pele("populacao/clarencio"), b, Palco.rumo(b, o));
		cuida.gesto(Gesto.CUIDAR);
		p.corInicio = Palco.BRANCO;
		p.musica = Sons.MUSICA_POSTO_DE_SOCORRO;
		p.som(0.2, Sons.PASSE, 0.5F, 1);

		// Do travesseiro, quase pelos olhos de quem acorda.
		p.tomada(4.6).camera(em(o, y, lado * 0.55, 0.75, -0.75), em(o, y, lado * 0.6, 0.85, -0.6)).olha(a.add(0, 1.5, 0), a.add(0, 1.6, 0)).fixa().lente(62, 54);
		p.diz(1.2, 4.3, "Respire devagar. Já passou.");
		p.luzes(0.5, 5, em(o, y, 0, 0.5, 0), 0.7, ParticleTypes.END_ROD, 1);

		p.tomada(5.2).camera(em(o, y, lado * 2.7, 1.5, 2.4), em(o, y, lado * 2.2, 1.35, 2)).olha(em(o, y, 0, 0.5, -0.1), em(o, y, 0, 0.8, 0)).lente(56, 50);
		p.em(5.6, () -> {
			cuida.gesto(Gesto.AMPARAR);
			voce.pose(Pose.SENTADO);
		});
		p.em(7.6, () -> cuida.gesto(Gesto.NENHUM));
		p.em(6.6, () -> medico.gesto(Gesto.FALA));
		p.diz(6.6, 9.6, "O corpo ficou na Terra. Você, não.");

		p.tomada(5.4).camera(em(o, y, lado * 1.9, 1.7, 3.2), em(o, y, lado * 2.6, 2.3, 4.6), em(o, y, lado * 3, 2.8, 6)).olha(em(o, y, 0, 0.8, 0)).lente(54, 62);
		p.em(10.6, () -> {
			medico.gesto(Gesto.ESTENDER);
			voce.gesto(Gesto.PRECE);
		});
		p.diz(10.4, 14.6, "Descanse. Aqui ninguém acorda sem companhia.");
		p.corFim = Palco.BRANCO;
	}

	/** A primeira vez nas ruas: alguém acompanha, e a cidade aparece inteira. */
	private static void chegada(Palco p) {
		Vec3 centro = p.pontos.get(1), o = p.eu;
		float y = Palco.rumo(o, centro);
		Vec3 ini = p.perto(o, y + 180, 3), fim = p.perto(o, y, 3.2);
		AtorEntity voce = p.voce(ini, y);
		Vec3 g = p.perto(ini, y + 80, 1.3), g2 = p.perto(fim, y + 80, 1.3);
		AtorEntity guia = p.ator(Palco.pele("populacao/lisias"), g, y);
		p.musica = Sons.MUSICA_NOSSO_LAR_DIA;
		p.som(0.1, Sons.CHEGADA_NOSSO_LAR, 0.9F, 1);

		p.tomada(4.6).camera(em(o, y, -1.6, 1.4, 6.5), em(o, y, -1, 1.6, 6)).olha(em(o, y, 0, 1.4, 0), em(o, y, 0.3, 1.5, 2)).lente(54, 50);
		p.em(0.3, () -> {
			voce.ir(fim, 1.6);
			guia.ir(g2, 1.6);
		});
		p.em(3.8, () -> {
			guia.olhar(centro);
			guia.gesto(Gesto.ESTENDER);
			voce.gesto(Gesto.OLHAR_ALTO);
		});
		p.diz(1, 4.3, "Venha ver onde você está.");

		p.tomada(7).camera(em(o, y, 1.2, 2.4, -3), em(o, y, 2, 9, -4), em(o, y, 0, 26, 2), em(o, y, -6, 40, 14)).olha(centro.add(0, 24, 0), centro.add(0, 14, 0)).lente(60, 70).pivo = o.add(0, 1.6, 0);
		p.titulo(6.6, 11.2, "Nosso Lar", "cidade de trabalho, estudo e recomeço");

		p.tomada(4.4).camera(em(fim, y, 2.2, 1.9, -3.2), em(fim, y, 1.3, 1.8, -2.5)).olha(em(fim, y, 0.3, 1.7, 2)).lente(58, 54);
		p.em(12, () -> {
			guia.olhar(voce.position());
			guia.gesto(Gesto.FALA);
			voce.gesto(Gesto.NENHUM);
			voce.olhar(guia.position());
		});
		p.diz(12.2, 15.6, "Fique o tempo que precisar. Esta casa também é sua.");
	}

	/** Alguém que a saudade nunca esqueceu. {@code a}: "nome|fala"; {@code b}: aparência. */
	private static void reencontro(Palco p) {
		String[] t = (p.a.isEmpty() ? "Alguém da família|Que bom ver você." : p.a).split("\\|", 2);
		Identifier pele = Identifier.tryParse(p.b);
		Vec3 o = p.eu;
		float y = p.aberto(o, 14);
		Vec3 la = p.perto(o, y, 9);
		if (la.distanceTo(o) < 2)
			la = em(o, y, 0, 0, 2.5);
		y = Palco.rumo(o, la);
		double d = la.distanceTo(o);
		Vec3 meio = em(o, y, 0, 0, d / 2), eu2 = em(o, y, 0, 0, d / 2 - 0.36), la2 = em(o, y, 0, 0, d / 2 + 0.36);
		AtorEntity voce = p.voce(o, y), quem = p.ator(pele == null ? Palco.pele("populacao/dalva") : pele, la, y);
		quem.gesto(Gesto.PRECE);
		p.musica = Sons.MUSICA_CENTRO_ESPIRITA;

		p.tomada(4.8).camera(em(o, y, 0.9, 1.9, -2.4), em(o, y, 0.75, 1.8, -1.5)).olha(la.add(0, 1.3, 0), la.add(0, 1.4, 0)).lente(52, 40);
		p.em(2.2, () -> {
			quem.gesto(Gesto.NENHUM);
			quem.olhar(o);
		});
		p.narra(1, 4.4, "Há rostos que a gente reconhece antes de ver.");

		p.tomada(4.8).camera(em(meio, y, 4.4, 1.3, -1), em(meio, y, 3.2, 1.4, 0.4)).olha(meio.add(0, 1.3, 0)).lente(62, 52);
		double passo = Math.max(1.2, (d / 2 - 0.36) / 3.4);
		p.em(4.8, () -> {
			voce.ir(eu2, passo);
			quem.ir(la2, passo);
		});
		p.em(6.2, () -> quem.gesto(Gesto.ESTENDER));
		p.em(8.5, () -> {
			voce.gesto(Gesto.ABRACO);
			quem.gesto(Gesto.ABRACO);
		});
		p.luzes(8.6, 14.5, meio, 0.9, ParticleTypes.END_ROD, 1);
		p.som(8.6, Sons.PRECE, 0.5F, 1.1F);

		p.tomada(6).camera(em(meio, y, 2, 1.7, -1.7), em(meio, y, 2.7, 1.8, 0.3), em(meio, y, 2, 1.9, 2.2)).olha(meio.add(0, 1.4, 0)).lente(50, 46);
		p.narra(9.9, 11.3, t[0] + ".");
		if (t.length > 1)
			p.diz(11.5, 15, t[1]);
	}

	/** A primeira viagem: a câmera acompanha o aeróbus por fora, sobre os jardins. */
	private static void aerobus(Palco p) {
		Entity v = p.level.getEntity(p.entidade);
		if (v == null)
			throw new IllegalStateException("o aeróbus não está à vista");
		p.musica = Sons.MUSICA_NOSSO_LAR_DIA;
		p.som(0, Sons.AEROBUS_CRUZEIRO, 0.4F, 1);
		p.tomada(4.6).noVeiculo(v).camera(new Vec3(9, 1.5, 7), new Vec3(8, 1, 1), new Vec3(8.5, 1.6, -4)).olha(new Vec3(0, 0.4, 0)).lente(56, 54);
		p.titulo(0.9, 4.4, "Sobre os jardins", "primeira viagem de aeróbus");
		p.tomada(4.8).noVeiculo(v).camera(new Vec3(-5, 6, -13), new Vec3(-2, 8.5, -15), new Vec3(3, 10, -16)).olha(new Vec3(0, -2, 14)).lente(62, 70);
		p.narra(5.2, 9, "Lá embaixo, cada janela acesa é alguém recomeçando.");
		p.tomada(4.6).noVeiculo(v).camera(new Vec3(-4, 0.8, 12), new Vec3(-6, 1.4, 9)).olha(new Vec3(0, 0.3, 0)).lente(54, 60);
	}

	/** Da escadaria do salão até o globo da Terra, no alto da Governadoria. */
	private static void gabinete(Palco p) {
		Vec3 c = p.pontos.get(1);
		// O palácio está sempre alinhado ao norte (-Z): dá para falar em coordenadas do centro.
		AtorEntity voce = p.voce(c.add(0, 3, 10.5), 180);
		p.musica = Sons.MUSICA_NOSSO_LAR_DIA;

		p.tomada(4.8).camera(c.add(3, 4.6, 14), c.add(2.4, 6.4, 11.5), c.add(1.8, 9, 8)).olha(c.add(0, 7, 3), c.add(0, 13, -3)).lente(62, 58).fixa();
		p.em(0.2, () -> voce.ir(c.add(0, 17, -5.6), 2.7));
		p.narra(1, 4.5, "Degrau por degrau, a cidade fica pequena.");

		// Um dos dois lances curvos.
		p.tomada(5).segue(voce, 1.2).camera(c.add(-1, 20, -3.4), c.add(-2.4, 23, -1), c.add(-2, 25, 1.6)).lente(66, 60).fixa();
		p.em(4.9, () -> {
			voce.setPos(curvo(c, 0));
			voce.setOldPosAndRot();
			voce.setYRot(90);
		});
		for (int i = 1; i <= 10; i++) {
			Vec3 q = curvo(c, i / 10.0);
			p.em(4.9 + (i - 1) * 0.48, () -> voce.ir(q, 3.1));
		}

		Vec3 chega = c.add(0, 26, 4.6);
		AtorEntity gov = p.ator(Palco.pele("populacao/governador"), c.add(1.9, 26, 2.6), 20);
		p.tomada(6.4).camera(c.add(3.4, 28.4, 8), c.add(1, 28, 8.4), c.add(-2.6, 28.8, 8)).olha(c.add(0, 29.6, 1), c.add(0, 33, 0)).lente(66, 74);
		p.em(9.7, () -> {
			voce.setPos(c.add(-1, 26, 6.6));
			voce.setOldPosAndRot();
			voce.ir(chega, 1.3);
		});
		p.em(11.4, () -> gov.gesto(Gesto.ESTENDER));
		p.em(12, () -> voce.gesto(Gesto.OLHAR_ALTO));
		p.som(11, Sons.LUGAR_DESCOBERTO, 0.6F, 1);
		p.diz(11.2, 15.6, "Daqui se vê a Terra. Olhe bem: ela nunca esteve longe.");
	}

	private static Vec3 curvo(Vec3 c, double t) {
		double g = Math.toRadians(38 + 122 * t), r = 7.4;
		return c.add(-Math.sin(g) * r, 17 + 9 * t, -Math.cos(g) * r);
	}

	/** Névoa e silêncio; ninguém ali está fora da vista de quem procura. */
	private static void umbral(Palco p) {
		Vec3 o = p.eu;
		float y = p.aberto(o, 26);
		AtorEntity voce = p.voce(o, y);
		voce.poseInicial(Pose.AJOELHADO);
		voce.gesto(Gesto.CABISBAIXO);
		Vec3 longe = p.perto(o, y, 17), perto = p.perto(o, y, 9);
		AtorEntity luz = p.espirito("npc/socorrista", longe, y + 180);
		p.musica = Sons.MUSICA_UMBRAL;
		p.som(0, Sons.AMBIENTE_VENTO_UMBRAL, 0.7F, 1);

		p.tomada(5).camera(em(o, y, 5, 5.5, -7), em(o, y, 3, 3, -5), em(o, y, 1.8, 1.6, -3.6)).olha(em(o, y, 0, 1, 1)).lente(64, 56);
		p.narra(1.2, 4.6, "Aqui a névoa tem o peso do que se guardou.");

		p.tomada(4.8).camera(em(o, y, -1.7, 0.9, 2.2), em(o, y, -1.1, 1.05, 2)).olha(em(o, y, 0, 1, 0)).lente(52, 46);
		p.em(7, () -> voce.gesto(Gesto.PRECE));
		p.som(7.4, Sons.PRECE, 0.6F, 1);
		p.em(7.8, () -> {
			voce.gesto(Gesto.NENHUM);
			luz.alfa(1);
		});

		p.tomada(6).camera(em(o, y, 1.1, 1.5, -2.6), em(o, y, 0.8, 1.7, -2)).olha(em(o, y, 0, 1.3, 6), em(o, y, 0, 1.5, 9)).lente(56, 44);
		p.luzes(8.5, 15.5, longe, 1.1, ParticleTypes.END_ROD, 2);
		p.em(9.9, () -> luz.ir(perto, 1.5));
		p.em(10.8, () -> voce.pose(Pose.EM_PE));
		p.narra(11, 15.2, "Mas ninguém aqui foi esquecido.");
	}

	/** Dois samaritanos amparam quem pediu ajuda até o Posto de Socorro. */
	private static void socorro(Palco p) {
		Vec3 porta = p.pontos.get(1), patio = p.pontos.get(2), centro = p.pontos.get(3);
		float y = Palco.rumo(porta, patio.distanceTo(porta) > 1.5 ? patio : centro); // para dentro
		Vec3 fora = p.perto(porta, y + 180, 11), limiar = p.perto(porta, y + 180, 2);
		float r = Palco.rumo(fora, limiar);
		AtorEntity voce = p.voce(fora, r);
		voce.gesto(Gesto.CABISBAIXO);
		AtorEntity a = p.ator(Palco.pele("npc/socorrista"), em(fora, r, 0.72, 0, -0.1), r), b = p.ator(Palco.pele("populacao/ambrosio"), em(fora, r, -0.72, 0, -0.1), r);
		a.gesto(Gesto.AMPARAR);
		b.gesto(Gesto.AMPARAR);
		p.musica = Sons.MUSICA_POSTO_DE_SOCORRO;
		p.som(0, Sons.AMBIENTE_VENTO_UMBRAL, 0.5F, 1);

		double passo = Math.max(0.8, fora.distanceTo(limiar) / 9.2);
		p.tomada(5).camera(em(fora, r, 3.2, 1.4, 5.4), em(fora, r, 2.6, 1.5, 6.2)).olha(em(fora, r, 0, 1.2, 0.6), em(fora, r, 0, 1.3, 3)).lente(56, 52);
		p.em(0.2, () -> {
			voce.ir(limiar, passo);
			a.ir(em(limiar, r, 0.72, 0, -0.1), passo);
			b.ir(em(limiar, r, -0.72, 0, -0.1), passo);
		});
		p.diz(1.2, 4.6, "Apoie-se em nós. Falta pouco.");

		p.tomada(4.6).camera(em(fora, r, -1.6, 2, -2.6), em(fora, r, -1, 2.4, 0.2)).olha(porta.add(0, 2, 0)).lente(58, 50);
		p.narra(5.6, 9.2, "No meio da névoa, uma casa com as luzes acesas.");

		// Já do lado de dentro.
		Vec3 dentro = p.perto(patio, y, 1.6);
		p.tomada(5.4).camera(em(patio, y, 2.6, 1.7, 3.6), em(patio, y, 1.9, 1.6, 3.2)).olha(patio.add(0, 1.2, 0)).lente(56, 50);
		p.em(9.6, () -> {
			AtorEntity[] q = {voce, a, b};
			double[] lado = {0, 0.72, -0.72};
			for (int i = 0; i < 3; i++) {
				q[i].setPos(em(patio, y, lado[i], 0, -1));
				q[i].setYRot(y);
				q[i].setOldPosAndRot();
				q[i].ir(em(dentro, y, lado[i], 0, -0.8), 0.8);
			}
		});
		p.em(12, () -> {
			voce.gesto(Gesto.NENHUM);
			a.gesto(Gesto.FALA);
			b.gesto(Gesto.NENHUM);
			a.olhar(voce.position());
			b.olhar(voce.position());
		});
		p.luzes(11, 14.5, patio, 1.2, ParticleTypes.END_ROD, 1);
		p.som(11, Sons.PASSE, 0.5F, 1);
		p.diz(11, 14.6, "Pronto. Você está entre amigos.");
	}

	/** O véu do esquecimento, e a Terra de novo. */
	private static void renascimento(Palco p) {
		Vec3 o = p.eu;
		float y = p.aberto(o, 26);
		AtorEntity voce = p.voce(o, y);
		voce.poseInicial(Pose.AJOELHADO);
		voce.gesto(Gesto.CABISBAIXO);
		Vec3 q = p.perto(o, y + 40, 1.5);
		AtorEntity amigo = p.espirito("npc/mentor", q, Palco.rumo(q, o));
		amigo.alfaJa(1);
		amigo.gesto(Gesto.ESTENDER);
		p.corInicio = Palco.BRANCO;
		p.musica = Sons.MUSICA_ABERTURA;
		p.som(0.1, Sons.PASSE, 0.5F, 0.9F);

		p.tomada(5).camera(em(o, y, 2.6, 1.3, 2.4), em(o, y, 2.9, 1.3, 1)).olha(em(o, y, 0, 1.1, 0.4)).lente(56, 50);
		p.luzes(0.2, 5, o, 1.1, ParticleTypes.END_ROD, 2);
		p.diz(1.2, 4.6, "Vá em paz. Seguimos por perto.");

		p.tomada(5).camera(em(o, y, -1.4, 1.2, 3.4), em(o, y, -0.6, 1.7, 3.2)).olha(em(o, y, 0, 1.1, 0), em(o, y, 0, 1.5, 0)).lente(54, 48);
		p.em(4.4, () -> amigo.alfa(0));
		p.em(5.4, () -> {
			voce.gesto(Gesto.NENHUM);
			voce.pose(Pose.EM_PE);
		});
		p.em(7.6, () -> voce.gesto(Gesto.OLHAR_ALTO));
		p.narra(5.6, 9.6, "O que você aprendeu ficou. O resto, a vida ensina de novo.");

		p.tomada(5).camera(em(o, y, 1.4, 1.8, -2.8), em(o, y, 3, 5, -6), em(o, y, 5, 11, -11)).olha(em(o, y, 0, 2, 6), em(o, y, 0, 3, 14)).lente(58, 68).pivo = o.add(0, 1.6, 0);
		Vec3 anda = p.perto(o, y, 6);
		p.em(10.2, () -> {
			voce.gesto(Gesto.NENHUM);
			voce.ir(anda, 1.6);
		});
		p.titulo(10.8, 14.6, "Outra vez, a vida", "e tudo por aprender");
	}

	/** Do meio-fio até acima dos telhados. */
	private static void cidade(Palco p) {
		Vec3 x = p.pontos.get(1), o = p.eu;
		// A rua corre nos eixos; a câmera segue por ela até o cruzamento.
		float y = Math.round((Palco.rumo(o, x)) / 90F) * 90F;
		AtorEntity voce = p.voce(o, y);
		voce.gesto(Gesto.OLHAR_ALTO);
		p.musica = Sons.MUSICA_ABERTURA;
		p.som(0, Sons.AMBIENTE_CIDADE, 0.5F, 1);

		p.tomada(4.4).camera(em(o, y, -1.6, 0.9, 2.6), em(o, y, -0.9, 1.1, 2.4)).olha(em(o, y, 0, 1.6, 0), em(o, y, 0, 2.2, 0)).lente(66, 60);
		p.narra(0.9, 4, "Tanta gente, e nenhuma por acaso.");

		p.tomada(7).camera(em(x, y, 0, 3, -26), em(x, y, 0, 9, -14), em(x, y, 0, 26, -4), em(x, y, 0, 46, 0)).olha(em(x, y, 0, 6, 12), em(x, y, 0, 14, 40), em(x, y, 0, 18, 60)).lente(64, 72).pivo = x.add(0, 3, 0);
		p.titulo(5.4, 10.8, p.a.isEmpty() ? "Cidade grande" : p.a, "milhares de janelas");

		p.tomada(4.2).camera(em(o, y, 1.2, 2, -3), em(o, y, 0.8, 1.9, -2.2)).olha(em(o, y, 0, 2, 5)).lente(60, 54);
		p.em(11.6, () -> voce.gesto(Gesto.NENHUM));
		p.narra(11.8, 15.2, "Cada rosto é um encontro possível.");
	}
}
