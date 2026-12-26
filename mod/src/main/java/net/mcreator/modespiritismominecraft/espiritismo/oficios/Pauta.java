package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;

import java.util.ArrayList;
import java.util.List;

/** Monta cada tarefa com gente e endereços de verdade da cidade, e diz como ela aparece (ícone, instrução, quem espera). */
final class Pauta {
	private Pauta() {
	}

	/** Uma tarefa nova na cidade {@code c}, ou null se falta algum lugar para ela. */
	@Nullable
	static Servico montar(ServerPlayer p, Malha.Cidade c, Tarefa t) {
		ServerLevel l = p.level();
		RandomSource r = RandomSource.create(l.getGameTime() * 31 + p.getUUID().hashCode());
		Vec3 aqui = p.position();
		long agora = l.getGameTime(), semente = r.nextLong();
		List<Long> pontos = new ArrayList<>();
		Enderecos.Porta a = null, b = null;
		long destino = 0, prazo = 0;
		int extra = 0;
		switch (t) {
			case CORRIDA, CORRIDA_COM_HORA, CORRIDA_COM_COMPRAS -> {
				a = Enderecos.casa(l, c, aqui, 40, 150, r);
				if (a == null)
					return null;
				Vec3 de = a.pos().getCenter();
				if (t == Tarefa.CORRIDA_COM_HORA)
					b = longe(l, c, de, r, Modelo.RODOVIARIA, Modelo.HOSPITAL_GERAL, Modelo.ESCOLA_GRANDE, Modelo.TEATRO);
				else if (t == Tarefa.CORRIDA)
					b = longe(l, c, de, r, Modelo.PREFEITURA, Modelo.PARQUE, Modelo.BIBLIOTECA_CENTRAL, Modelo.CENTRO_URBANO, Modelo.MERCADO, Modelo.GALERIA);
				if (b == null)
					b = Enderecos.casa(l, c, de, 140, 420, r);
				double d = b.pos().getCenter().distanceTo(de);
				extra = (int) (d / 14);
				if (t == Tarefa.CORRIDA_COM_HORA)
					prazo = agora + 700 + (long) (d * 4) + (long) (aqui.distanceTo(de) * 5);
				pontos.add(a.pos().asLong());
			}
			case AULA -> {
				a = Enderecos.perto(l, c, aqui, Modelo.ESCOLA_GRANDE);
				if (a != null) {
					for (int[] k : new int[][]{{5, 4}, {3, 6}, {5, 8}})
						pontos.add(Enderecos.local(Urbanismo.de(c), Metropoles.piso(l, c), a.lote(), k[0], 1, k[1]).asLong());
				} else if ((a = Enderecos.perto(l, c, aqui, Modelo.ESCOLINHA)) != null)
					pontos.addAll(Enderecos.calcada(a, 3));
			}
			case REFORCO, REMEDIOS, VISITA, CESTA -> {
				a = Enderecos.casa(l, c, aqui, 60, 240, r);
				prazo = t == Tarefa.REMEDIOS && a != null ? agora + 1000 + (long) (a.pos().getCenter().distanceTo(aqui) * 7) : 0;
			}
			case CHAMADO -> {
				a = Enderecos.casa(l, c, aqui, 50, 190, r);
				prazo = a == null ? 0 : agora + 700 + (long) (a.pos().getCenter().distanceTo(aqui) * 6);
			}
			case PRESSAO, CONVITE -> {
				a = Enderecos.perto(l, c, aqui, r.nextBoolean() ? Modelo.PRACINHA : Modelo.PARQUE, Modelo.PARQUE);
				if (a != null)
					pontos.addAll(Enderecos.calcada(a, 3));
			}
			case CANTEIROS, LIMPEZA -> {
				a = Enderecos.perto(l, c, aqui, r.nextInt(3) == 0 ? Modelo.PARQUE : Modelo.PRACINHA, Modelo.PARQUE);
				destino = a == null ? 0 : a.pos().asLong();
			}
			case MUTIRAO -> {
				Bairro q = Bairro.de(l, c);
				Projetos.Terreno o = q.fase == Bairro.OBRA ? Projetos.terreno(l, c, q) : null;
				if (o == null)
					return null;
				return new Servico(t.name(), 0, List.of(), List.of(), 0, 0, o.placa().asLong(), "obra: " + Projetos.TIPOS[q.projeto].nome(), "", 0, 0, semente);
			}
			case FEIRA -> a = Enderecos.perto(l, c, aqui, Modelo.HOSPEDARIA, Modelo.MERCADO);
			case MARMITAS, JORNAIS -> {
				a = Enderecos.casa(l, c, aqui, 40, 160, r);
				Enderecos.Porta q = a;
				for (int i = 0; i < 3 && q != null; i++) {
					if (!pontos.contains(q.pos().asLong()))
						pontos.add(q.pos().asLong());
					q = Enderecos.casa(l, c, q.pos().getCenter(), 25, 110, r);
				}
				prazo = t == Tarefa.MARMITAS ? agora + 3600 : 0;
				extra = 4;
			}
			case REPORTAGEM -> {
				Cidades.Noticia n = Jornal.fato(l, c, r);
				a = n == null ? Enderecos.casa(l, c, aqui, 60, 220, r) : proximo(l, c, n.x(), n.z());
				if (a != null)
					pontos.addAll(Enderecos.calcada(a, 2));
			}
			case FOTO -> {
				Modelo[] m = {Modelo.PREFEITURA, Modelo.BIBLIOTECA_CENTRAL, Modelo.TEATRO, Modelo.HOSPITAL_GERAL, Modelo.ESCOLA_GRANDE, Modelo.CENTRO_URBANO, Modelo.GALERIA};
				a = Enderecos.perto(l, c, aqui, m[r.nextInt(m.length)], Modelo.PREFEITURA);
				if (a != null) {
					Urbanismo u = Urbanismo.de(c);
					destino = new BlockPos(u.mundoX(a.lote().u() + a.lote().a() / 2), a.pos().getY() + 5, u.mundoZ(a.lote().v() + a.lote().b() / 2)).asLong();
					pontos.add(a.pos().relative(a.lote().frente(), 10).asLong());
				}
			}
			case ACOLHER -> {
				b = Enderecos.perto(l, c, aqui, Modelo.CENTRO_COMUNITARIO, Modelo.CASA_DA_SOPA);
				if (b == null)
					return null;
				a = Enderecos.casa(l, c, b.pos().getCenter(), 45, 130, r);
			}
			case SOPA -> {
				a = Enderecos.perto(l, c, aqui, Modelo.CASA_DA_SOPA);
				if (a != null)
					for (int x : new int[]{4, 6, 9, 11})
						pontos.add(Enderecos.local(Urbanismo.de(c), Metropoles.piso(l, c), a.lote(), x, 1, 1).asLong());
			}
		}
		if (a == null)
			return null;
		if (pontos.isEmpty() && t.jeito != Tarefa.Jeito.PONTOS)
			pontos.add(a.pos().asLong());
		List<Long> gente = new ArrayList<>();
		for (int i = 0; i < Math.max(1, pontos.size()); i++)
			gente.add(Cidades.sortear(l, aqui, r, gente::contains).id());
		int paga = t.profissao == null ? 0 : (int) Math.round((t.profissao.base + extra) * (1 + 0.2 * Carreira.de(p).nivel(t.profissao)));
		return new Servico(t.name(), 0, gente, pontos, 0, 0, b != null ? b.pos().asLong() : destino, a.nome(), b == null ? "" : b.nome(), paga, prazo, semente);
	}

	private static Enderecos.@Nullable Porta longe(ServerLevel l, Malha.Cidade c, Vec3 de, RandomSource r, Modelo... m) {
		List<Enderecos.Porta> v = new ArrayList<>();
		for (Modelo x : m) {
			Enderecos.Porta q = Enderecos.perto(l, c, de, x);
			if (q != null && q.pos().getCenter().distanceTo(de) > 90)
				v.add(q);
		}
		return v.isEmpty() ? null : v.get(r.nextInt(v.size()));
	}

	/** A porta mais próxima do ponto, qualquer que seja o prédio. */
	private static Enderecos.Porta proximo(ServerLevel l, Malha.Cidade c, int x, int z) {
		Urbanismo u = Urbanismo.de(c);
		Urbanismo.Lote melhor = null;
		double d = 1e18;
		for (Urbanismo.Lote o : u.lotes) {
			double e = Math.hypot(u.mundoX(o.u() + o.a() / 2) - x, u.mundoZ(o.v() + o.b() / 2) - z);
			if (e < d) {
				d = e;
				melhor = o;
			}
		}
		return melhor == null ? null : Enderecos.porta(l, c, melhor);
	}

	/** Um lugar para pôr canteiro, lixo ou material: dentro do lote da praça, ou em volta da placa da obra. */
	@Nullable
	static BlockPos canto(ServerLevel l, Servico s, BlockPos centro, RandomSource r) {
		Malha.Cidade c = Enderecos.cidade(l, centro.getCenter());
		if (c == null || s.tipo() == Tarefa.MUTIRAO)
			return l.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, centro.offset(r.nextInt(17) - 8, 0, r.nextInt(17) - 8));
		Urbanismo u = Urbanismo.de(c);
		Urbanismo.Lote o = u.lotePerto(centro.getX(), centro.getZ());
		if (o == null)
			return centro.offset(r.nextInt(13) - 6, 0, r.nextInt(13) - 6);
		return new BlockPos(u.mundoX(o.u() + r.nextInt(o.a())), centro.getY(), u.mundoZ(o.v() + r.nextInt(o.b())));
	}

	// ================================================================ Aparência

	static Pessoa quem(Servico s, int i) {
		long id = i < s.gente().size() ? s.gente().get(i) : s.semente() + i;
		String v = switch (s.tipo()) {
			case FEIRA -> "hospedeiro";
			case SOPA, ACOLHER -> "faminto";
			default -> "";
		};
		return v.isEmpty() ? Pessoa.de(id) : Pessoa.de(id, v + (id % 2 == 0 ? "_f_" : "_m_") + Math.floorMod(id >> 3, v.equals("faminto") ? 2 : 3));
	}

	static boolean sentada(Tarefa t) {
		return t == Tarefa.AULA;
	}

	/** Na sala, a turma olha para a lousa; na rua, tanto faz. */
	static float giro(ServerLevel l, Servico s, int i) {
		if (s.tipo() != Tarefa.AULA)
			return 0;
		Malha.Cidade c = Enderecos.cidade(l, s.pe(i));
		Urbanismo u = c == null ? null : Urbanismo.de(c);
		Urbanismo.Lote o = u == null ? null : u.lotePerto(s.ponto(i).getX(), s.ponto(i).getZ());
		if (o == null)
			return 0;
		BlockPos a = Enderecos.local(u, 0, o, 3, 0, 5), b = Enderecos.local(u, 0, o, 9, 0, 5); // a lousa fica do lado x maior
		return Direction.getApproximateNearest(b.getX() - a.getX(), 0, b.getZ() - a.getZ()).toYRot();
	}

	static String papel(Tarefa t) {
		return switch (t) {
			case AULA, REFORCO -> "turma de jovens e adultos";
			case CHAMADO, PRESSAO, REMEDIOS -> "em atendimento";
			case FEIRA -> "cozinha da hospedaria";
			case MARMITAS -> "à espera do almoço";
			case REPORTAGEM -> "testemunha";
			case VISITA, CESTA -> "família acompanhada";
			case ACOLHER -> "sem casa por enquanto";
			case SOPA -> "na fila da sopa";
			default -> "da vizinhança";
		};
	}

	/** O que a pessoa diz ao avistar o jogador ("" = nada). */
	static String chamada(Tarefa t, int i) {
		return switch (t) {
			case CORRIDA -> "Táxi! Aqui!";
			case CORRIDA_COM_HORA -> "Táxi! Estou em cima da hora!";
			case CORRIDA_COM_COMPRAS -> "Táxi! Cabe um monte de sacola?";
			case AULA -> i == 0 ? "Oba, a aula vai começar!" : "";
			case CHAMADO -> "Aqui! Alguém pode me ajudar?";
			case MARMITAS -> "Chegou o almoço?";
			case PRESSAO -> i == 0 ? "É aqui que mede a pressão?" : "";
			case REPORTAGEM -> i == 0 ? "É do jornal? Eu vi tudo!" : "Eu também vi, viu?";
			default -> "";
		};
	}

	/** Item que acompanha a tarefa (um por ponto), ou null. */
	@Nullable
	static Item leva(@Nullable Tarefa t) {
		return t == null ? null : switch (t) {
			case REMEDIOS -> RegistroOficios.REMEDIOS.get();
			case MARMITAS -> RegistroOficios.MARMITA.get();
			case JORNAIS -> RegistroOficios.JORNAL.get();
			case CESTA -> net.mcreator.modespiritismominecraft.espiritismo.itens.RegistroItens.CESTA_BASICA.get();
			default -> null;
		};
	}

	static String icone(Tarefa t) {
		return switch (t) {
			case CORRIDA, CORRIDA_COM_HORA, CORRIDA_COM_COMPRAS -> "chave_taxi";
			case AULA, REFORCO -> "livro_chamada";
			case CHAMADO, PRESSAO -> "maleta_socorro";
			case REMEDIOS -> "remedios";
			case CANTEIROS -> "regador_jardim";
			case LIMPEZA -> "lixo_rua";
			case FEIRA -> "colher_pau";
			case MARMITAS -> "marmita";
			case REPORTAGEM, FOTO -> "camera_reportagem";
			case JORNAIS -> "jornal";
			case VISITA -> "prancheta";
			case CESTA -> "cesta_basica";
			case ACOLHER -> "agasalho";
			case SOPA -> "sopa_fraterna";
			case CONVITE -> "minecraft:red_dye";
			case MUTIRAO -> "material_obra";
		};
	}

	/** O que a cozinha pede na tarefa FEIRA: dois ingredientes comuns e a quantidade. */
	static Object[][] feira(long semente) {
		Object[][] v = {{Items.POTATO, 8, "batatas"}, {Items.CARROT, 8, "cenouras"}, {Items.WHEAT, 12, "trigos"}, {Items.APPLE, 4, "maçãs"}, {Items.EGG, 6, "ovos"}, {Items.BEETROOT, 6, "beterrabas"}, {Items.PUMPKIN, 2, "abóboras"},
				{Items.BREAD, 4, "pães"}};
		int a = (int) Math.floorMod(semente, (long) v.length), b = (a + 1 + (int) Math.floorMod(semente >> 8, (long) v.length - 1)) % v.length;
		return new Object[][]{v[a], v[b]};
	}

	static String instrucao(Servico s, long agora) {
		Tarefa t = s.tipo();
		int n = s.faltam(), tudo = s.pontos().size();
		String conta = tudo > 1 ? " (" + (tudo - n) + " de " + tudo + ")" : "";
		return switch (t) {
			case CORRIDA, CORRIDA_COM_HORA, CORRIDA_COM_COMPRAS -> s.etapa() == 0 ? "Busque de carro quem espera em " + s.lugar() + "." : s.etapa() == 1 ? "Leve a pessoa até " + s.ate() + ". Pare perto da porta." : "Leve a sacola até a porta.";
			case AULA -> "Tire as dúvidas da turma, na primeira sala da " + s.lugar() + conta + ".";
			case REFORCO -> "Alguém ficou para trás na matéria. Vá até " + s.lugar() + ".";
			case CHAMADO -> "Alguém passou mal em " + s.lugar() + ". Escute e escolha o cuidado certo.";
			case PRESSAO -> "Meça a pressão de quem está em frente: " + s.lugar() + conta + ".";
			case REMEDIOS -> "Leve os remédios até " + s.lugar() + " e explique como tomar.";
			case CANTEIROS -> s.etapa() == 0 ? "Vá até a " + s.lugar() + ": os canteiros estão secos." : "Regue os canteiros secos" + conta + ". Clique em cada um.";
			case LIMPEZA -> s.etapa() == 0 ? "Vá até a " + s.lugar() + ": sobrou lixo por lá." : "Recolha o lixo" + conta + ". Clique em cada monte.";
			case MARMITAS -> "Entregue as marmitas ainda quentes" + conta + ".";
			case FEIRA -> {
				Object[][] f = feira(s.semente());
				yield "Leve " + f[0][1] + " " + f[0][2] + " e " + f[1][1] + " " + f[1][2] + " até " + s.lugar() + ".";
			}
			case REPORTAGEM -> "Ouça as testemunhas em " + s.lugar() + conta + " e escolha a manchete.";
			case FOTO -> "Fotografe: " + s.lugar() + ". Use a câmera a alguns passos, mirando o prédio.";
			case JORNAIS -> "Entregue os jornais do dia" + conta + ".";
			case VISITA -> "Visite uma família em " + s.lugar() + ". Primeiro escute; depois encaminhe.";
			case CESTA -> "Leve a cesta básica até " + s.lugar() + ".";
			case ACOLHER -> s.etapa() == 0 ? "Alguém está dormindo na rua perto de " + s.lugar() + ". Vá conversar, sem pressa." : "Caminhe junto até o abrigo: " + s.ate() + ".";
			case SOPA -> "Sirva quem está na varanda da Casa da Sopa" + conta + ". Cada um precisa de um prato diferente.";
			case CONVITE -> "Converse com quem passa em " + s.lugar() + conta + " sobre doar sangue.";
			case MUTIRAO -> s.etapa() == 0 ? "Vá até a " + s.lugar() + "." : "Carregue e assente o material" + conta + ". Clique em cada pilha.";
		} + (s.prazo() > agora ? " Há gorjeta para quem chega cedo." : "");
	}
}
