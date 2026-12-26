package net.mcreator.modespiritismominecraft.espiritismo.narrativa;

import net.neoforged.neoforge.network.PacketDistributor;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import net.mcreator.modespiritismominecraft.espiritismo.dimensao.ConstrucoesUmbral;
import net.mcreator.modespiritismominecraft.espiritismo.BussolaEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.Objetivo;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Memoria;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.MoradorEntity;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfil;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfis;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Povoamento;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Zonas;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Mapa dos Caminhos (PROMPT V3 §17.4): um item que abre uma tela simples com os pontos conhecidos e a posição do jogador.
 * <ul>
 * <li><b>Nosso Lar</b>: os locais nomeados de {@code ColoniaApi.local} (ministérios, serviços, portões, praça...) e os
 * moradores das histórias que o jogador já conheceu (se estiverem por perto).</li>
 * <li><b>Mundo normal</b>: o Centro do tutorial e os Centros Espíritas/locais especiais que o jogador já localizou —
 * o mapa procura o mais próximo ao ser aberto (com recarga) e GUARDA o que achou: ele cresce com a exploração.</li>
 * <li><b>Umbral</b>: o Posto de Socorro.</li>
 * </ul>
 * Clicar num ponto marca-o como objetivo (a seta do HUD que já existe). O mapa não teleporta nem revela nada mágico:
 * é papel e orientação.
 */
public final class Mapa {
	private Mapa() {
	}

	public static final int MINISTERIO = 0, SERVICO = 1, PORTAO = 2, CONVIVENCIA = 3, PESSOA = 4, CENTRO = 5, ESPECIAL = 6, SOCORRO = 7;
	public static final String[] LEGENDA = {"Ministério", "Serviço", "Portão", "Convivência", "Morador que você conhece", "Centro Espírita", "Local especial", "Posto de Socorro"};
	public static final int[] CORES = {0xFF8FD3FF, 0xFF7FD67F, 0xFFBBBBBB, 0xFFFFD86B, 0xFFFFA0C8, 0xFFFFD86B, 0xFFD0A0FF, 0xFF7FD67F};
	public static final int MAX_GUARDADOS = 24;
	private static final int RECARGA_BUSCA = 600;

	/** {@code pos} = BlockPos.asLong (o cliente devolve esse valor ao marcar o objetivo). */
	public record Ponto(String nome, long pos, int tipo) {
		public BlockPos bloco() {
			return BlockPos.of(pos);
		}
	}

	private static final String[][] LOCAIS_NOSSO_LAR = {{"governadoria", "3"}, {"regeneracao", "0"}, {"auxilio", "0"}, {"comunicacao", "0"}, {"esclarecimento", "0"},
			{"elevacao", "0"}, {"uniao_divina", "0"}, {"camaras_retificacao", "1"}, {"hospital", "1"}, {"biblioteca", "1"}, {"escola", "1"}, {"estacao_aerobus", "1"},
			{"praca", "3"}, {"bosque", "3"}, {"residencias", "3"}, {"chegada", "2"}, {"portao_norte", "2"}, {"portao_sul", "2"}, {"portao_leste", "2"}, {"portao_oeste", "2"}};

	private static final Map<String, String> NOMES_EXTRAS = Map.of("portao_norte", "Portão Norte", "portao_sul", "Portão Sul", "portao_leste", "Portão Leste", "portao_oeste",
			"Portão Oeste");

	public static String titulo(ServerLevel l) {
		if (l.dimension() == Planos.NOSSO_LAR)
			return "Mapa de Nosso Lar";
		if (l.dimension() == Planos.UMBRAL)
			return "Mapa do Umbral: Posto de Socorro";
		return "Mapa dos Centros e locais conhecidos";
	}

	/**
	 * Pontos conhecidos pelo jogador na dimensão atual. {@code procurar}: no mundo normal, procura o Centro e o local
	 * especial mais próximos (operação mais cara, com recarga) e guarda o que achar.
	 */
	public static List<Ponto> pontos(ServerPlayer p, boolean procurar) {
		ServerLevel l = p.level();
		List<Ponto> r = new ArrayList<>();
		if (l.dimension() == Planos.NOSSO_LAR) {
			for (String[] loc : LOCAIS_NOSSO_LAR) {
				BlockPos pos = ColoniaApi.local(l, loc[0]);
				if (pos != null)
					r.add(new Ponto(NOMES_EXTRAS.getOrDefault(loc[0], Zonas.nome(loc[0])), pos.asLong(), Integer.parseInt(loc[1])));
			}
			Memoria mem = Memoria.de(p);
			for (Perfil perfil : Perfis.fixos()) {
				if (!mem.tem("conheceu:" + perfil.id()))
					continue;
				MoradorEntity m = Povoamento.nomeado(l, perfil.id());
				if (m != null)
					r.add(new Ponto(perfil.nome(), m.blockPosition().asLong(), PESSOA));
			}
		} else if (l.dimension() == Planos.UMBRAL) {
			BlockPos posto = Planos.ponto(l, "posto_porta");
			if (posto != null)
				r.add(new Ponto("Posto de Socorro", posto.asLong(), SOCORRO));
			for (int i = 1; i < ConstrucoesUmbral.POSTOS; i++) { // só os que já foram encontrados
				BlockPos b = ConstrucoesUmbral.ponto(l, i, "_porta");
				if (b != null)
					r.add(new Ponto(i == ConstrucoesUmbral.TRANSITORIA ? "Casa Transitória" : "Posto avançado nº " + i, b.asLong(), SOCORRO));
			}
		} else {
			if (l == l.getServer().overworld()) {
				BlockPos tutorial = Jornada.centro(l);
				if (tutorial != null)
					r.add(new Ponto("Centro Espírita (início da jornada)", tutorial.asLong(), CENTRO));
			}
			if (procurar && Moralidade.pronto(p, "mapa_busca", RECARGA_BUSCA)) {
				guardarLugar(p, "centro", l.findNearestMapStructure(BussolaEspiritual.CENTROS, p.blockPosition(), 48, false));
				guardarLugar(p, "especial", l.findNearestMapStructure(BussolaEspiritual.ESPECIAIS, p.blockPosition(), 64, false));
			}
			for (var c : Metropoles.perto(l, p.blockPosition()).stream().limit(4).toList())
				r.add(new Ponto(c.nome() + (c.metropole() ? " (metrópole)" : " (cidade)"), Metropoles.entrada(l, c, p.blockPosition()).asLong(), CONVIVENCIA));
			String dim = l.dimension().identifier().toString();
			for (Map.Entry<String, Long> e : DadosNarrativa.de(p).valores("mapa:" + dim + ":").entrySet()) {
				boolean especial = e.getKey().startsWith("especial");
				r.add(new Ponto(especial ? "Local especial" : "Centro Espírita", e.getValue(), especial ? ESPECIAL : CENTRO));
			}
		}
		return r;
	}

	/** Guarda um lugar localizado (se for novo e houver espaço). Devolve true se guardou. */
	public static boolean guardarLugar(Player p, String tipo, BlockPos pos) {
		if (pos == null)
			return false;
		String prefixo = "mapa:" + p.level().dimension().identifier() + ":";
		Map<String, Long> ja = DadosNarrativa.de(p).valores(prefixo);
		// A busca devolve o centro do chunk inicial: compara por proximidade (mesma estrutura = menos de 48 blocos).
		for (long v : ja.values()) {
			BlockPos o = BlockPos.of(v);
			if (Math.abs(o.getX() - pos.getX()) < 48 && Math.abs(o.getZ() - pos.getZ()) < 48)
				return false;
		}
		if (ja.size() >= MAX_GUARDADOS)
			return false;
		DadosNarrativa.definir(p, prefixo + tipo + ja.size(), pos.asLong());
		DadosNarrativa.marcar(p, "visto:" + (tipo.equals("especial") ? "Local especial" : "Centro Espírita") + " em x " + pos.getX() + ", z " + pos.getZ());
		p.sendSystemMessage(Component.literal("Novo lugar anotado no mapa.").withStyle(ChatFormatting.AQUA));
		return true;
	}

	public static void abrir(ServerPlayer p) {
		List<Ponto> pontos = pontos(p, true);
		if (p.connection == null)
			return;
		PacketDistributor.sendToPlayer(p, new PacotesNarrativa.AbrirMapa(titulo(p.level()), pontos));
	}

	/** O cliente pediu para marcar um ponto como objetivo: só vale se o ponto estiver mesmo no mapa do jogador. */
	public static boolean marcarObjetivo(ServerPlayer p, long pos) {
		for (Ponto pt : pontos(p, false))
			if (pt.pos() == pos) {
				Objetivo.definir(p, pt.bloco());
				p.sendSystemMessage(Component.literal("Objetivo marcado: " + pt.nome() + Jornada.direcao(p, pt.bloco().getCenter()) + ". Siga a seta no canto da tela.")
						.withStyle(ChatFormatting.AQUA));
				return true;
			}
		return false;
	}
}
