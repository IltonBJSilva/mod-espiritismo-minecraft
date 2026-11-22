package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;

import javax.annotation.Nullable;

import java.util.function.Predicate;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;

/**
 * Atividades da Mansão do Caminho (§13): cada setor tem um voluntário (aldeão que não negocia). Com as mãos vazias,
 * ele conversa sobre o setor; com algo útil na mão, recebe a ajuda. As entregas somam no MUTIRÃO SEMANAL coletivo do
 * mundo (cooperação multiplayer). Sem loja: não há item de recompensa; a moralidade sobe pouco, com recarga e dentro do
 * teto diário de rotina. Montar uma cesta básica no depósito (4 alimentos diferentes) ensina organização.
 */
public final class Mansao {
	/** Uma semana de jogo, em ticks. */
	public static final long SEMANA = 24000L * 7;
	public static final int ITENS_CESTA = 4;

	public enum Setor {
		ACOLHIMENTO("acolhimento", "Portaria e acolhimento", VillagerProfession.CARTOGRAPHER, "Atendente da portaria", null,
				"Seja bem-vindo(a)! Aqui a obra atende crianças, jovens, famílias e idosos. Leia o livro no atril para conhecer a história.",
				"Quem procura a casa é recebido com respeito, sem perguntas sobre crença e sem cobrança.",
				"Quer ajudar? A cozinha recebe alimentos, a escola material escolar, a creche cobertas de lã, as oficinas materiais, o zelador materiais de conserto."),
		REFEITORIO("refeitorio", "Refeitório", VillagerProfession.BUTCHER, "Voluntária da cozinha", s -> s.has(DataComponents.FOOD),
				"Aqui se preparam as refeições de alunos e assistidos. Alimento doado vira prato servido com carinho.",
				"Na cozinha ninguém trabalha sozinho: um descasca, outro cozinha, outro serve. É trabalho em equipe."),
		DEPOSITO("deposito", "Ação social", VillagerProfession.FARMER, "Voluntário da ação social", s -> s.has(DataComponents.FOOD),
				"Montamos cestas básicas para as famílias atendidas. Uma boa cesta tem alimentos variados.",
				"Organizar também é caridade: cada alimento no seu lugar evita desperdício.",
				"Traga " + ITENS_CESTA + " alimentos de tipos diferentes e montamos juntos uma cesta."),
		ESCOLA("escola", "Escolas", VillagerProfession.LIBRARIAN, "Educadora",
				s -> s.is(Items.PAPER) || s.is(Items.BOOK) || s.is(Items.WRITABLE_BOOK) || s.is(Items.FEATHER) || s.is(Items.INK_SAC),
				"Educar é ajudar cada criança a descobrir o que ela pode ser. Aqui as turmas vão da creche ao ensino médio.",
				"Papel, livros, penas e tinta sempre ajudam nas aulas.",
				"No contraturno há oficinas de arte e cursos que preparam para o trabalho."),
		CRECHE("creche", "Creche", VillagerProfession.SHEPHERD, "Cuidadora da creche", s -> s.is(ItemTags.WOOL) || s.is(ItemTags.WOOL_CARPETS),
				"Os pequenos chegam cedo e passam o dia aqui: cuidado, alimentação e muito carinho.",
				"Lã vira cobertor e tapete para as crianças."),
		SAUDE("saude", "Centro de saúde", VillagerProfession.NITWIT, "Voluntário da saúde", null,
				"Médicos e outros profissionais atendem de graça quem não pode pagar. Muitos são voluntários.",
				"Cuidar do corpo também é dever: o corpo é o instrumento do Espírito nesta vida."),
		CONVIVENCIA("convivencia", "Convivência de idosos", VillagerProfession.NITWIT, "Senhora da convivência", null,
				"Que bom ter companhia! Conversar, jogar e ouvir música faz bem para a alma.",
				"Na minha idade, o que mais faz falta é alguém que escute de verdade.",
				"Os mais velhos também ensinam. Pergunte e escute."),
		OFICINAS("oficinas", "Oficinas", VillagerProfession.MASON, "Instrutor das oficinas",
				s -> s.is(Items.STRING) || s.is(Items.LEATHER) || s.is(ItemTags.WOOL) || s.is(ItemTags.PLANKS) || s.is(Items.CLAY_BALL),
				"Aqui os jovens aprendem um ofício: artesanato, padaria, informática e muito mais.",
				"O trabalho é lei da natureza e dignifica a pessoa (O Livro dos Espíritos, q. 674).",
				"Linha, couro, lã, madeira e argila viram aula prática."),
		BIBLIOTECA("biblioteca", "Biblioteca", VillagerProfession.LIBRARIAN, "Bibliotecária",
				s -> s.is(Items.BOOK) || s.is(Items.WRITABLE_BOOK) || s.has(DataComponents.WRITTEN_BOOK_CONTENT),
				"Um livro bem escolhido é um amigo para a vida inteira.",
				"Livros doados entram no acervo e passam de mão em mão."),
		COORDENACAO("coordenacao", "Coordenação", VillagerProfession.CARTOGRAPHER, "Coordenadora", null),
		MANUTENCAO("manutencao", "Manutenção e jardim", VillagerProfession.TOOLSMITH, "Zelador",
				s -> s.is(ItemTags.PLANKS) || s.is(Items.GLASS) || s.is(Items.GLASS_PANE) || s.is(Items.BRICKS) || s.is(Items.STONE_BRICKS)
						|| s.is(Items.WHITE_CONCRETE) || s.is(Items.BONE_MEAL) || s.is(ItemTags.SAPLINGS) || s.is(Items.LANTERN),
				"Uma casa grande precisa de cuidado todos os dias: telha, vidro, pintura, jardim.",
				"Cuidar do espaço é cuidar de todos que passam por ele.",
				"Madeira, vidro, tijolos, adubo e mudas sempre têm uso aqui."),
		CASA_LAR("casa_lar", "Casas-lar", VillagerProfession.SHEPHERD, "Cuidadora do lar", null,
				"Cada casa-lar é uma família: poucas crianças, uma pessoa que cuida delas como de filhos.",
				"Criança precisa de comida, escola e, acima de tudo, de afeto e de exemplo.");

		public final String id, nome, nomeNpc;
		public final ResourceKey<VillagerProfession> profissao;
		@Nullable
		public final Predicate<ItemStack> aceita;
		public final String[] falas;

		Setor(String id, String nome, ResourceKey<VillagerProfession> profissao, String nomeNpc, @Nullable Predicate<ItemStack> aceita, String... falas) {
			this.id = id;
			this.nome = nome;
			this.profissao = profissao;
			this.nomeNpc = nomeNpc;
			this.aceita = aceita;
			this.falas = falas;
		}

		@Nullable
		public static Setor porId(String id) {
			for (Setor s : values())
				if (s.id.equals(id))
					return s;
			return null;
		}

		public boolean aceita(ItemStack s) {
			return aceita != null && !s.isEmpty() && aceita.test(s);
		}
	}

	private Mansao() {
	}

	@Nullable
	public static Setor setorDe(Villager v) {
		String papel = v.getData(RegistroMundo.PAPEL);
		return papel.startsWith("mansao:") ? Setor.porId(papel.substring(7)) : null;
	}

	private static void falar(Player p, Setor s, String texto) {
		p.sendSystemMessage(Component.literal("[" + s.nomeNpc + "] ").withStyle(ChatFormatting.GOLD).append(Component.literal(texto).withStyle(ChatFormatting.WHITE)));
	}

	/** Interação do jogador com um voluntário (servidor). */
	public static void interagir(Player player, Villager v, Setor s, ItemStack mao) {
		if (ConfigMundo.missoesMansao() && s.aceita(mao)) {
			entregar(player, s, mao);
			if (player.level() instanceof ServerLevel sl)
				sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, v.getX(), v.getY() + 1.8, v.getZ(), 6, 0.3, 0.3, 0.3, 0);
			return;
		}
		conversar(player, s);
	}

	public static void conversar(Player player, Setor s) {
		if (s == Setor.COORDENACAO) {
			falar(player, s, status(player));
			return;
		}
		Map<String, Long> prog = player.getData(RegistroMundo.PROGRESSO);
		long n = prog.getOrDefault("fala:" + s.id, 0L);
		prog.put("fala:" + s.id, n + 1);
		player.setData(RegistroMundo.PROGRESSO, prog);
		falar(player, s, s.falas[(int) (n % s.falas.length)]);
		if (s == Setor.CONVIVENCIA && Moralidade.pronto(player, "mansao_escutar", 24000)) {
			Moralidade.ganhoRotina(player, 1, "Companhia a quem precisa");
			player.sendSystemMessage(Component.literal("Ouvir com atenção também é caridade.").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		}
	}

	/**
	 * Entrega ajuda a um setor. Consome até 16 itens (no depósito, 1 por vez, para montar a cesta).
	 *
	 * @return quantos itens foram aceitos (0 se o setor não precisa disso)
	 */
	public static int entregar(Player player, Setor s, ItemStack mao) {
		if (!s.aceita(mao) || !(player.level() instanceof ServerLevel sl))
			return 0;
		int qtd;
		int unidades;
		if (s == Setor.DEPOSITO) {
			Map<String, Long> prog = player.getData(RegistroMundo.PROGRESSO);
			String chave = "cesta:" + BuiltInRegistries.ITEM.getKey(mao.getItem());
			if (prog.containsKey(chave)) {
				falar(player, s, "Já temos esse alimento nesta cesta. Traga um tipo diferente para ela ficar variada.");
				return 0;
			}
			prog.put(chave, 1L);
			qtd = 1;
			unidades = 1;
			long itens = prog.keySet().stream().filter(k -> k.startsWith("cesta:")).count();
			if (itens >= ITENS_CESTA) {
				prog.keySet().removeIf(k -> k.startsWith("cesta:"));
				prog.merge("cestas", 1L, Long::sum);
				unidades += 4;
				falar(player, s, "Cesta básica montada! Ela vai para uma família ainda esta semana. Obrigado por organizar comigo.");
				if (Moralidade.pronto(player, "mansao_cesta", 12000))
					Moralidade.ganhoRotina(player, 1, "Cesta básica montada");
			} else {
				falar(player, s, "Guardei na cesta (" + itens + " de " + ITENS_CESTA + " tipos de alimento).");
			}
			player.setData(RegistroMundo.PROGRESSO, prog);
		} else {
			qtd = Math.min(16, mao.getCount());
			unidades = qtd;
			falar(player, s, agradecimento(s, qtd));
		}
		if (!player.isCreative())
			mao.shrink(qtd);
		if (Moralidade.pronto(player, "mansao_" + s.id, 6000))
			Moralidade.ganhoRotina(player, 1, "Voluntariado na Mansão do Caminho");
		registrar(sl, player, s, unidades);
		return qtd;
	}

	private static String agradecimento(Setor s, int qtd) {
		String o = qtd == 1 ? "isto" : "estes " + qtd;
		return switch (s) {
			case REFEITORIO -> "Obrigada! Com " + o + " a cozinha prepara a refeição de amanhã.";
			case ESCOLA -> "Que bom! Isto vai direto para as salas de aula.";
			case CRECHE -> "As crianças vão dormir mais quentinhas. Obrigada!";
			case OFICINAS -> "Material para as aulas práticas. A turma agradece!";
			case BIBLIOTECA -> "Mais um livro no acervo, para passar de mão em mão.";
			case MANUTENCAO -> "Com isso dá para consertar e cuidar do jardim. Obrigado!";
			default -> "Obrigado pela ajuda!";
		};
	}

	// ---------------------------------------------------------------- mutirão semanal (coletivo)

	public static Map<String, Long> mutirao(ServerLevel level) {
		Map<String, Long> m = level.getData(RegistroMundo.MUTIRAO);
		long semana = level.getGameTime() / SEMANA;
		if (m.getOrDefault("semana", -1L) != semana) {
			m.clear();
			m.put("semana", semana);
			level.setData(RegistroMundo.MUTIRAO, m);
		}
		return m;
	}

	private static void registrar(ServerLevel level, Player player, Setor s, int unidades) {
		Map<String, Long> m = mutirao(level);
		long agora = level.getGameTime();
		// Trabalho em equipe: outro voluntário ajudou há pouco.
		String eu = player.getStringUUID();
		boolean equipe = m.entrySet().stream().anyMatch(en -> en.getKey().startsWith("u:") && !en.getKey().equals("u:" + eu) && agora - en.getValue() < 2400);
		if (equipe && Moralidade.pronto(player, "mansao_equipe", 6000))
			player.sendSystemMessage(Component.literal("Você e outros voluntários estão trabalhando juntos hoje. Em mutirão, o trabalho rende mais.")
					.withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
		m.put("u:" + eu, agora);
		long antes = m.getOrDefault("total", 0L);
		m.merge("total", (long) unidades, Long::sum);
		m.merge("s:" + s.id, (long) unidades, Long::sum);
		m.merge("c:" + eu, (long) unidades, Long::sum);
		int meta = ConfigMundo.metaMutirao();
		if (antes < meta && antes + unidades >= meta && !m.containsKey("concluido")) {
			m.put("concluido", agora);
			concluir(level, m);
		}
		level.setData(RegistroMundo.MUTIRAO, m);
	}

	private static void concluir(ServerLevel level, Map<String, Long> m) {
		Set<String> voluntarios = new HashSet<>();
		m.keySet().stream().filter(k -> k.startsWith("c:")).forEach(k -> voluntarios.add(k.substring(2)));
		for (ServerPlayer p : level.getServer().getPlayerList().getPlayers()) {
			if (!voluntarios.contains(p.getStringUUID()))
				continue;
			p.sendSystemMessage(Component.literal("Mutirão da semana na Mansão do Caminho concluído, com " + voluntarios.size() + " voluntário(s). Obrigado por fazer parte!")
					.withStyle(ChatFormatting.GREEN));
			if (voluntarios.size() >= 2)
				Moralidade.ganhoRotina(p, 2, "Mutirão cooperativo");
		}
	}

	/** Texto de situação do mutirão (dito pela coordenadora). */
	public static String status(Player player) {
		if (!(player.level() instanceof ServerLevel sl))
			return "";
		Map<String, Long> m = mutirao(sl);
		long total = m.getOrDefault("total", 0L);
		long voluntarios = m.keySet().stream().filter(k -> k.startsWith("c:")).count();
		Setor menor = null;
		long min = Long.MAX_VALUE;
		for (Setor s : Setor.values())
			if (s.aceita != null && m.getOrDefault("s:" + s.id, 0L) < min) {
				min = m.getOrDefault("s:" + s.id, 0L);
				menor = s;
			}
		String base = "Mutirão desta semana: " + Math.min(total, ConfigMundo.metaMutirao()) + " de " + ConfigMundo.metaMutirao() + " contribuições, " + voluntarios
				+ " voluntário(s).";
		if (m.containsKey("concluido"))
			return base + " Meta alcançada! O trabalho continua, mas agora com o coração leve.";
		return base + (menor != null ? " Quem mais precisa de ajuda agora: " + menor.nome + "." : "");
	}
}
