package net.mcreator.modespiritismominecraft.espiritismo.depuracao;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

import net.mcreator.modespiritismominecraft.espiritismo.ClasseEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.Jornada;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.Pacotes;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.Aerobus;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.FrotaAerobus;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.LayoutColonia;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Central;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Lugares;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Missoes;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.PerfilMediunico;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Personagem;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Personagens;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfil;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Perfis;
import net.mcreator.modespiritismominecraft.espiritismo.umbral2.Necessidades;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

/** Catálogo de tudo que a Ferramenta do Desenvolvedor faz. O menu mostra a lista; só o servidor executa. */
@EventBusSubscriber
public final class Acoes {
	public static final String NOVIDADES = "Novidades", IR = "Ir para", JOGADOR = "Jogador", MISSOES = "Missões", NPCS = "NPCs", ITENS = "Itens", CONSTRUIR = "Construir", TELAS = "Telas", EVENTOS = "Eventos", SONS = "Sons",
			CONFERIR = "Conferir";
	/** Etiqueta do que a ferramenta criou, para limpar depois. */
	public static final String ETIQUETA = "espiritismo_dev";
	/** Técnicas ou que só existem com dados próprios (rota, assento, linha do aeróbus, perfil). */
	private static final Set<String> SEM_OVO = Set.of("assento", "aerobus", "ponto_aerobus", "carro_transito", "pedestre", "figura", "personagem_nosso_lar", "personagem_literario", "ator_de_cena", "lazer_adereco", "lazer_figura", "lazer_assento", "bola", "bicho", "onibus_linha", "peca_rua", "rodoviario", "trem_metro");
	private static final int PRAZO_CONFIRMAR = 100, PASSO_PASSEIO = 160;

	/** {@code comando}: linha de comando que a ação roda, ou null se é código. */
	public record Acao(String id, String aba, String nome, String dica, String comando, Consumer<ServerPlayer> fazer) {
	}

	private record Confirmacao(String acao, long ate) {
	}

	private static final class Passeio {
		final List<Lugares.Lugar> faltam;
		int espera;

		Passeio(List<Lugares.Lugar> faltam) {
			this.faltam = faltam;
		}
	}

	private static Map<String, Acao> todas;
	private static final Map<UUID, Confirmacao> CONFIRMAR = new HashMap<>();
	private static final Map<UUID, Passeio> PASSEIOS = new HashMap<>();

	private Acoes() {
	}

	/** Montado no primeiro uso, com todos os registros prontos. */
	public static Map<String, Acao> todas() {
		if (todas == null) {
			todas = new LinkedHashMap<>();
			novidades();
			ir();
			jogador();
			missoes();
			npcs();
			lazer();
			itens();
			for (Modelo m : Modelo.values())
				a("construir:" + m.id, CONSTRUIR, titulo(m.id), m.largura + " × " + m.profundidade + " × " + m.altura + " blocos. Nasce ao norte, com a entrada virada para você.", p -> construir(p, m));
			telas();
			eventos();
			sons();
			conferir();
			lares();
			lojaPropria();
			tecnologias();
			net.mcreator.modespiritismominecraft.espiritismo.convivio.AcoesGente.todas(Acoes::a);
			net.mcreator.modespiritismominecraft.espiritismo.leis.AcoesLeis.todas(Acoes::a);
			net.mcreator.modespiritismominecraft.espiritismo.imprevistos.AcoesImprevistos.todas(Acoes::a);
			net.mcreator.modespiritismominecraft.espiritismo.bonus.AcoesBonus.todas(Acoes::a);
			net.mcreator.modespiritismominecraft.espiritismo.reuniao.AcoesReuniao.todas(Acoes::a, p -> levar(p, Lugares.get("met_centro")));
		}
		return todas;
	}

	private static void a(String id, String aba, String nome, String dica, Consumer<ServerPlayer> fazer) {
		if (todas.put(id, new Acao(id, aba, nome, dica, null, fazer)) != null)
			throw new IllegalStateException("ação repetida: " + id);
	}

	private static void c(String id, String aba, String nome, String dica, String comando) {
		if (todas.put(id, new Acao(id, aba, nome, dica.isEmpty() ? "/" + comando : dica + " (/" + comando + ")", comando, p -> comando(p, comando))) != null)
			throw new IllegalStateException("ação repetida: " + id);
	}

	private static void metro(ServerPlayer p, String problema) {
		if (!problema.isEmpty())
			erro(p, problema);
	}

	private static void comando(ServerPlayer p, String linha) {
		p.level().getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack(), linha);
	}

	private static final Map<String, String> ACENTOS = new HashMap<>();
	static {
		for (String s : "prédio médio térrea comunitário saúde rodoviária espírita consultório auditório colégio mansão médium vidência audiência estável".split(" "))
			ACENTOS.put(java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", ""), s);
		ACENTOS.putAll(Map.of("kardec", "Kardec", "allan", "Allan", "chico", "Chico", "haroldo", "Haroldo", "pedro", "Pedro", "leopoldo", "Leopoldo", "umbral", "Umbral", "lar", "Lar", "nosso", "Nosso"));
	}

	/** "casa_da_sopa" → "Casa da sopa". */
	private static String titulo(String id) {
		StringBuilder b = new StringBuilder();
		for (String x : id.split("_"))
			b.append(b.isEmpty() ? "" : " ").append(ACENTOS.getOrDefault(x, x));
		String s = b.toString();
		return Character.toUpperCase(s.charAt(0)) + s.substring(1);
	}

	static void aviso(ServerPlayer p, String texto) {
		p.sendSystemMessage(Component.literal("⚙ " + texto).withStyle(ChatFormatting.AQUA));
	}

	private static void erro(ServerPlayer p, String texto) {
		p.sendSystemMessage(Component.literal("⚙ " + texto).withStyle(ChatFormatting.RED));
	}

	// ================================================================ Abrir e executar

	public static void abrir(ServerPlayer p) {
		if (!Ferramenta.conferir(p))
			return;
		List<PacotesDev.Linha> l = new ArrayList<>();
		for (Acao a : todas().values()) {
			Missoes.Missao m = a.id().startsWith("missao:") ? Missoes.get(a.id().substring(7)) : null;
			String marca = m == null ? "" : switch (Missoes.estado(p, m)) {
				case Missoes.CONCLUIDA -> "✔ ";
				case Missoes.BLOQUEADA -> "✖ ";
				default -> "• ";
			};
			l.add(new PacotesDev.Linha(a.id(), a.aba(), marca + a.nome(), a.dica()));
		}
		PacketDistributor.sendToPlayer(p, new PacotesDev.Abrir(Diagnostico.resumo(p), l));
	}

	/** Executa uma ação do catálogo; false se não há permissão, o id não existe ou deu erro. */
	public static boolean executar(ServerPlayer p, String id) {
		if (!Ferramenta.conferir(p))
			return false;
		Acao a = todas().get(id);
		if (a == null)
			return false;
		try {
			a.fazer().accept(p);
		} catch (RuntimeException e) {
			com.mojang.logging.LogUtils.getLogger().error("[Desenvolvedor] {} falhou", id, e);
			erro(p, "\"" + a.nome() + "\" deu erro: " + e + ". Detalhes no log.");
			return false;
		}
		return true;
	}

	/** Ações que apagam progresso pedem um segundo clique em até 5 segundos. */
	private static boolean confirmado(ServerPlayer p, String acao, String oQue) {
		long agora = p.level().getServer().getTickCount();
		Confirmacao c = CONFIRMAR.remove(p.getUUID());
		if (c != null && c.acao().equals(acao) && agora <= c.ate())
			return true;
		CONFIRMAR.put(p.getUUID(), new Confirmacao(acao, agora + PRAZO_CONFIRMAR));
		p.sendSystemMessage(Component.literal("⚙ " + oQue + " Clique de novo em até 5 segundos para confirmar.").withStyle(ChatFormatting.YELLOW));
		return false;
	}

	// ================================================================ Novidades

	/** Onde a novidade acontece: o botão leva até lá antes de começar. */
	private enum Onde {
		AQUI, CIDADE, NOSSO_LAR
	}

	/** Ações que cada botão da aba Novidades roda, em ordem. O teste confere se todas existem. */
	public static final Map<String, List<String>> PASSOS = new LinkedHashMap<>();

	private static void n(String id, Onde onde, String nome, String dica, String... passos) {
		PASSOS.put("novo:" + id, List.of(passos));
		String leva = switch (onde) {
			case AQUI -> "";
			case CIDADE -> " Leva a uma cidade grande, se preciso.";
			case NOSSO_LAR -> " Leva a Nosso Lar, se preciso.";
		};
		a("novo:" + id, NOVIDADES, nome, dica + leva, p -> {
			if (onde == Onde.NOSSO_LAR && p.level().dimension() != Planos.NOSSO_LAR && !levar(p, Lugares.get("nl_governadoria")))
				return;
			if (onde == Onde.CIDADE && (p.level().dimension() != Level.OVERWORLD || net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles.em(p.level(), p.blockPosition()) == null)
					&& !levar(p, Lugares.get("met_centro")))
				return;
			for (String x : passos)
				if (!executar(p, x))
					return;
		});
	}

	/** O que entrou na versão mais nova, pronto para experimentar com um clique. Trocar a lista a cada versão. */
	private static void novidades() {
		n("cenas", Onde.AQUI, "Cutscenes: rever as dez", "O álbum das cenas. Segure Espaço para pular.", "cena:lista");
		n("cena_nl", Onde.NOSSO_LAR, "Cutscene: chegada a Nosso Lar", "Pule segurando Espaço ou com Esc.", "cena:chegada");
		n("cena_cidade", Onde.CIDADE, "Cutscene: a primeira cidade grande", "Pule segurando Espaço ou com Esc.", "cena:cidade");
		n("globo", Onde.NOSSO_LAR, "Globo de cristal", "Veja quem ficou na Terra e mande um bom pensamento.", "lar:horas", "lar:globo_cristal", "lar:usar");
		n("receptor", Onde.NOSSO_LAR, "Receptor de imagens", "Outras colônias e pedidos de prece.", "lar:receptor_imagens", "lar:usar");
		n("painel", Onde.NOSSO_LAR, "Painel das horas", "Sete serviços, a sua ficha e o que se pede com os bônus-hora.", "lar:painel_horas", "lar:usar");
		n("leito", Onde.NOSSO_LAR, "Leito de luz", "Repouse, ou cuide de alguém.", "lar:novo_dia", "lar:leito_de_luz", "lar:usar");
		n("agua", Onde.NOSSO_LAR, "Magnetizador de águas", "Junte a sua onda à da água.", "lar:novo_dia", "lar:magnetizador_agua", "lar:usar");
		n("musica", Onde.NOSSO_LAR, "Aparelho de música", "Seis músicas para o ambiente.", "lar:aparelho_musica", "lar:usar");
		n("arquivo", Onde.NOSSO_LAR, "Arquivo das memórias", "A sua história até aqui.", "lar:arquivo_memorias", "lar:usar");
		n("voo", Onde.NOSSO_LAR, "Treino de volitação", "Começa o voo já: passe pelos dez anéis sobre o lago.", "lar:voar");
		n("familia", Onde.CIDADE, "Família em frente de casa", "Converse com cada pessoa; depois veja o Diário (tecla Z).", "gente:familia");
		n("vida", Onde.CIDADE, "Acontecimento na cidade", "Namoro, casamento, bebê ou mudança entre moradores; a notícia sai no jornal.", "gente:vida", "oficio:jornal");
		n("casa", Onde.CIDADE, "Casa própria, já mobiliada", "Compra a casa mais próxima e põe os móveis.", "lares:comprar", "lares:mobiliar");
		n("apartamento", Onde.CIDADE, "Alugar apartamento", "O mais próximo, com chave.", "lares:alugar");
		n("moveis", Onde.CIDADE, "Os 17 móveis em fila", "Num piso acima dos prédios. Clique em cada um para usar.", "lares:mostruario");
		n("onibus", Onde.CIDADE, "Ônibus", "Leva ao ponto e chama o ônibus. Clique nele para subir.", "rua:ponto", "rua:onibus");
		n("oficina", Onde.CIDADE, "Oficina e veículos novos", "Com dinheiro na carteira: compre, faça a volta de teste, lave e pinte.", "dinheiro:mais", "loja:automoveis");
		n("empregos", Onde.CIDADE, "Agência de empregos", "Leva ao balcão, onde se escolhe a profissão.", "oficio:posto_agencia", "oficio:agencia");
		n("taxista", Onde.CIDADE, "Primeiro serviço de taxista", "Começa uma corrida e traz o táxi.", "oficio:corrida");
		n("celular", Onde.CIDADE, "Celular", "Entrega o aparelho e abre (tecla U).", "celular:inicio");
		n("jornal", Onde.CIDADE, "Jornal do dia", "Com fatos do seu mundo.", "oficio:jornal");
		n("obra", Onde.CIDADE, "Projeto do bairro", "Leva ao terreno e faz a obra andar 30%. Repita para ver crescer.", "oficio:obra_30");
		n("futebol", Onde.CIDADE, "Futebol no parque", "Começa uma partida.", "lazer:futebol");
		n("cinema", Onde.CIDADE, "Cinema ao ar livre", "O filme começa em dez segundos.", "lazer:cinema");
		n("roda", Onde.CIDADE, "Roda de violão", "No parque mais próximo.", "lazer:roda");
		n("junina", Onde.CIDADE, "Festa junina", "As outras oito festas estão na aba Eventos.", "festa:junina");
		n("cachorro", Onde.AQUI, "Adotar um cachorro", "Já chega com nome e confiando em você.", "lazer:cachorro");
		n("gato", Onde.AQUI, "Adotar um gato", "Já chega com nome e confiando em você.", "lazer:gato");
		n("foto", Onde.AQUI, "Modo foto", "O mesmo da tecla Y. Enter tira a foto.", "lazer:foto");
		n("album", Onde.AQUI, "Álbum de fotos", "", "lazer:album");
		n("dia", Onde.AQUI, "Passar um dia", "Renova lojas, jornal, turnos e serviços.", "dia:mais");
	}

	// ================================================================ Ir para

	private static void ir() {
		c("ir:terra", IR, "Plano: Terra", "", "espiritismo_plano ir terra");
		c("ir:nosso_lar", IR, "Plano: Nosso Lar", "", "espiritismo_plano ir nosso_lar");
		c("ir:umbral", IR, "Plano: Umbral", "", "espiritismo_plano ir umbral");
		a("ir:passeio", IR, "Passeio automático", "Leva a cada lugar do plano atual, um a cada 8 segundos. Clique de novo para parar. Conta como visita nas missões.", Acoes::passeio);
		for (Lugares.Lugar l : Lugares.TODOS.values())
			a("lugar:" + l.id(), IR, l.plano().nome + ": " + l.nome(), "Leva direto até lá, trocando de plano se preciso. Conta como visita nas missões."
					+ (l.plano() == Lugares.Plano.TERRA ? " A primeira busca pode parar o jogo por alguns segundos." : ""), p -> levar(p, l));
		c("ir:vale", IR, "Umbral: praça do Vale", "Tema sensível.", "espiritismo_vale ir vale");
		c("ir:vale_mirante", IR, "Umbral: mirante do Vale", "Tema sensível.", "espiritismo_vale ir mirante");
		LayoutColonia.destinosAerobus().forEach((id, nome) -> a("estacao:" + id, IR, "Estação do aeróbus: " + nome, LayoutColonia.linhaDe(id), p -> {
			ServerLevel nl = plano(p, Planos.NOSSO_LAR);
			if (nl != null)
				chegar(p, nl, ColoniaApi.local(nl, id), nome);
		}));
	}

	/** Leva o jogador ao plano, se já não está nele; null (com aviso) se não deu. */
	private static ServerLevel plano(ServerPlayer p, ResourceKey<Level> chave) {
		if (p.level().dimension() != chave && !Planos.ir(p, chave) || p.level().dimension() != chave) {
			erro(p, "Não foi possível ir ao plano " + chave.identifier() + ".");
			return null;
		}
		return p.level();
	}

	private static boolean chegar(ServerPlayer p, ServerLevel l, BlockPos pos, String nome) {
		if (pos == null) {
			erro(p, nome + ": lugar não encontrado neste mundo (mundo plano ou sem estruturas?).");
			return false;
		}
		if (!Planos.teleportar(p, l, pos, "ferramenta do desenvolvedor")) {
			erro(p, nome + ": não há chão seguro perto de " + pos.toShortString() + ".");
			return false;
		}
		aviso(p, nome + ": " + p.blockPosition().toShortString());
		return true;
	}

	static boolean levar(ServerPlayer p, Lugares.Lugar l) {
		if (l.id().equals("umb_colonia") || l.id().equals("umb_vale")) {
			comando(p, "espiritismo_vale ir " + (l.id().equals("umb_vale") ? "entrada" : "colonia"));
			return true;
		}
		ServerLevel level = plano(p, switch (l.plano()) {
			case TERRA -> Level.OVERWORLD;
			case NOSSO_LAR -> Planos.NOSSO_LAR;
			case UMBRAL -> Planos.UMBRAL;
		});
		if (level == null)
			return false;
		Moralidade.limparRecarga(p, "lugar_busca");
		BlockPos pos = Lugares.localizar(p, l);
		if (pos != null && l.plano() == Lugares.Plano.TERRA) {
			// A busca de estruturas devolve só o chunk, sem altura.
			level.getChunk(pos);
			if (pos.getY() <= level.getMinY() + 1 || pos.getY() == 0)
				pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
		}
		return chegar(p, level, pos, l.nome());
	}

	/** Aproxima o jogador do que acabou de acontecer, a {@code dist} blocos, olhando para lá. */
	public static void verDePerto(ServerPlayer p, net.minecraft.world.phys.@org.jspecify.annotations.Nullable Vec3 alvo, double dist) {
		if (alvo == null)
			return;
		var d = p.position().subtract(alvo).multiply(1, 0, 1);
		if (d.length() > dist + 1) {
			var q = alvo.add(d.normalize().scale(dist));
			Planos.teleportar(p, p.level(), BlockPos.containing(q), "ferramenta do desenvolvedor");
		}
		p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, alvo.add(0, 1.4, 0));
	}

	private static void passeio(ServerPlayer p) {
		if (PASSEIOS.remove(p.getUUID()) != null) {
			aviso(p, "Passeio encerrado.");
			return;
		}
		Lugares.Plano aqui = Lugares.Plano.de(p.level());
		List<Lugares.Lugar> l = new ArrayList<>(Lugares.TODOS.values().stream().filter(x -> x.plano() == aqui && Lugares.visivel(p, x)).toList());
		PASSEIOS.put(p.getUUID(), new Passeio(l));
		aviso(p, "Passeio por " + l.size() + " lugares (" + aqui.nome + "). Feche o menu e aprecie; para parar, clique de novo em Passeio automático.");
	}

	@SubscribeEvent
	public static void tick(ServerTickEvent.Post e) {
		if (PASSEIOS.isEmpty())
			return;
		for (UUID u : List.copyOf(PASSEIOS.keySet())) {
			ServerPlayer p = e.getServer().getPlayerList().getPlayer(u);
			Passeio x = PASSEIOS.get(u);
			if (p == null || x.faltam.isEmpty() && x.espera <= 0 || !Ferramenta.permitido(p)) {
				PASSEIOS.remove(u);
				if (p != null)
					aviso(p, "Passeio concluído.");
			} else if (x.espera-- <= 0) {
				x.espera = PASSO_PASSEIO;
				levar(p, x.faltam.removeFirst());
			}
		}
	}

	@SubscribeEvent
	public static void parou(ServerStoppedEvent e) {
		PASSEIOS.clear();
		CONFIRMAR.clear();
		Montagem.esquecerTudo();
	}

	// ================================================================ Jogador

	private static void jogador() {
		for (int v : new int[]{0, 20, 50, 80, 100})
			a("moral:" + v, JOGADOR, "Moralidade " + v, Moralidade.descricao(v), p -> {
				Moralidade.set(p, v);
				aviso(p, Diagnostico.resumo(p));
			});
		c("energia:cheia", JOGADOR, "Energia cheia", "", "espiritismo energia_cheia");
		a("energia:zero", JOGADOR, "Energia zerada", "Para testar habilidades sem energia.", p -> Moralidade.alterarEnergia(p, -Moralidade.ENERGIA_MAX));
		a("recargas", JOGADOR, "Zerar tempos de espera", "Habilidades, prece, buscas e comandos podem ser usados de novo na hora.", p -> {
			p.removeData(Moralidade.RECARGAS);
			aviso(p, "Tempos de espera zerados.");
		});
		a("curar", JOGADOR, "Curar e alimentar", "Vida e fome cheias, sem efeitos nem fogo.", p -> {
			p.setHealth(p.getMaxHealth());
			p.getFoodData().eat(20, 1F);
			p.removeAllEffects();
			p.clearFire();
		});
		for (int v : new int[]{0, 30, 60, 90})
			c("perturbacao:" + v, JOGADOR, "Perturbação " + v, "", "espiritismo_plano perturbacao " + v);
		for (ClasseEspiritual x : ClasseEspiritual.values())
			a("classe:" + x.name(), JOGADOR, "Caminho: " + titulo(x.name().toLowerCase()), "Troca o caminho sem passar pela escolha.", p -> {
				Moralidade.definirClasse(p, x);
				aviso(p, Diagnostico.resumo(p));
			});
		for (PerfilMediunico x : PerfilMediunico.values())
			c("mediunico:" + x.name(), JOGADOR, "Mediunidade: " + titulo(x.name().toLowerCase()), "", "espiritismo_mediunidade admin definir @s " + x.name().toLowerCase());
		c("mediunico:limpar", JOGADOR, "Mediunidade: escolher de novo", "", "espiritismo_mediunidade admin limpar @s");
		for (EstadoEspiritual x : EstadoEspiritual.values())
			c("estado:" + x.name(), JOGADOR, "Estado: " + titulo(x.name().toLowerCase()), "", "espiritismo_plano estado " + x.name().toLowerCase());
		for (Necessidades.Tipo t : Necessidades.Tipo.values())
			for (int v : new int[]{0, 80})
				a("necessidade:" + t.name() + ":" + v, JOGADOR, t.nome + " no Umbral: " + v, "Necessidade do corpo espiritual no Umbral.", p -> Necessidades.definir(p, t, v));
		for (String[] m : new String[][]{{"creative", "Modo criativo"}, {"survival", "Modo sobrevivência"}, {"spectator", "Modo espectador"}})
			c("modo:" + m[0], JOGADOR, m[1], "", "gamemode " + m[0]);
	}

	// ================================================================ Missões

	private static void missoes() {
		for (int i = Jornada.FALAR_KARDEC; i <= Jornada.CONCLUIDA; i++)
			c("etapa:" + i, MISSOES, i == Jornada.CONCLUIDA ? "Tutorial: concluído" : "Tutorial: etapa " + (i + 1), "", "espiritismo jornada " + i);
		a("lugares:todos", MISSOES, "Marcar todos os lugares como visitados", "Conclui as missões de visita.", p -> {
			for (Lugares.Lugar l : Lugares.TODOS.values())
				DadosNarrativa.marcar(p, l.marca());
			Central.avisarHud(p);
			aviso(p, Lugares.TODOS.size() + " lugares marcados.");
		});
		a("lugares:nenhum", MISSOES, "Esquecer os lugares visitados", "As missões de visita voltam a ficar abertas.", p -> {
			if (!confirmado(p, "lugares:nenhum", "Isto apaga os lugares visitados deste jogador."))
				return;
			for (Lugares.Lugar l : Lugares.TODOS.values())
				DadosNarrativa.desmarcar(p, l.marca());
			Central.avisarHud(p);
			aviso(p, "Lugares esquecidos.");
		});
		a("zerar", MISSOES, "Recomeçar do zero", "Apaga TODO o progresso do mod neste jogador (moral, missões, diário, leituras, caminho), como num mundo novo. Os itens ficam.", p -> {
			if (!confirmado(p, "zerar", "Isto apaga todo o seu progresso no mod, sem volta."))
				return;
			NeoForgeRegistries.ATTACHMENT_TYPES.entrySet().stream().filter(x -> Diagnostico.doMod(x.getKey().identifier())).forEach(x -> p.removeData(x.getValue()));
			Central.avisarHud(p);
			aviso(p, "Progresso zerado. Saia do mundo e entre de novo para começar como um jogador novo.");
		});
		for (Missoes.Missao m : Missoes.TODAS.values())
			a("missao:" + m.id(), MISSOES, m.titulo(), (m.lugar().isEmpty() ? "Segue esta missão." : "Segue esta missão e leva ao lugar dela.") + " Objetivo: " + m.objetivo(), p -> {
				Lugares.Lugar l = Lugares.get(m.lugar());
				if (l == null || levar(p, l))
					Central.seguir(p, m.id());
			});
	}

	// ================================================================ Lazer, bichos e festas

	private static void lazer() {
		record Cena(String id, String nome, String dica) {
		}
		for (Cena x : List.of(new Cena("FUTEBOL", "Futebol na quadra", "Começa uma pelada no parque mais próximo."), new Cena("RODA", "Roda de violão", "Começa a cantoria no parque mais próximo."),
				new Cena("CINEMA", "Cinema ao ar livre", "Monta o telão na quadra. O filme começa dez segundos depois."), new Cena("FEIRA", "Feira livre", "Monta as barracas na entrada do parque."), new Cena("MURAL", "Mural do parque", "Põe o mural na entrada do parque.")))
			a("lazer:" + x.id.toLowerCase(java.util.Locale.ROOT), EVENTOS, x.nome, x.dica, p -> {
				if (!net.mcreator.modespiritismominecraft.espiritismo.lazer.Programa.agora(p, x.id, null))
					erro(p, "Não há parque com espaço por perto. Vá a uma cidade grande.");
				else
					verDePerto(p, net.mcreator.modespiritismominecraft.espiritismo.lazer.Programa.onde(x.id), 11);
			});
		for (var f : net.mcreator.modespiritismominecraft.espiritismo.lazer.Calendario.Festa.values())
			a("festa:" + f.name().toLowerCase(java.util.Locale.ROOT), EVENTOS, "Festa: " + f.nome, "Monta a decoração e a festa no parque mais próximo.", p -> {
				if (!net.mcreator.modespiritismominecraft.espiritismo.lazer.Programa.agora(p, "FESTA", f))
					erro(p, "Não há parque com espaço por perto. Vá a uma cidade grande.");
				else
					verDePerto(p, net.mcreator.modespiritismominecraft.espiritismo.lazer.Programa.onde("FESTA"), 11);
			});
		a("lazer:bicho", EVENTOS, "Bicho perdido por perto", "Um cachorro ou gato perdido aparece na calçada.", p -> {
			if (net.mcreator.modespiritismominecraft.espiritismo.lazer.Programa.perderAgora(p) == null)
				erro(p, "Não há calçada livre por perto. Vá a uma rua de cidade grande.");
		});
		for (int tipo : new int[]{0, 3})
			a(tipo == 0 ? "lazer:cachorro" : "lazer:gato", NPCS, tipo == 0 ? "Adotar um cachorro" : "Adotar um gato", "Aparece ao seu lado, com nome, e já segue você.",
					p -> net.mcreator.modespiritismominecraft.espiritismo.lazer.BichoEntity.adotado(p, tipo + p.getRandom().nextInt(3)));
		a("lazer:foto", TELAS, "Modo foto", "O mesmo da tecla Y.", p -> net.mcreator.modespiritismominecraft.espiritismo.lazer.PacotesLazer.mandar(p, "modo_foto", new net.minecraft.nbt.CompoundTag()));
		a("lazer:album", TELAS, "Álbum de fotos", "", p -> net.mcreator.modespiritismominecraft.espiritismo.lazer.PacotesLazer.mandar(p, "album", new net.minecraft.nbt.CompoundTag()));
		a("lazer:programa", TELAS, "Programa do parque e festas do ano", "O mesmo que o mural ou /lazer.", net.mcreator.modespiritismominecraft.espiritismo.lazer.Programa::abrir);
	}

	// ================================================================ NPCs

	private static void npcs() {
		a("npc:limpar", NPCS, "Remover o que criei aqui", "Remove as criaturas e carros criados por este menu que estejam carregados.", p -> {
			int n = 0;
			for (ServerLevel l : p.level().getServer().getAllLevels()) {
				List<Entity> meus = new ArrayList<>();
				for (Entity e : l.getAllEntities())
					if (e.entityTags().contains(ETIQUETA))
						meus.add(e);
				meus.forEach(Entity::discard);
				n += meus.size();
			}
			aviso(p, n + " removidos.");
		});
		for (EntityType<?> t : BuiltInRegistries.ENTITY_TYPE) {
			Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(t);
			if (Diagnostico.doMod(id) && !SEM_OVO.contains(id.getPath()))
				a("npc:" + id, NPCS, titulo(id.getPath()), "Cria um à sua frente (" + id + ").", p -> criar(p, t));
		}
		a("convivio:conversa", NPCS, "Fazer dois moradores conversarem", "Escolhe duas pessoas livres perto de você, na cidade.", p -> {
			if (!net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas.juntar(p.level(), p, true))
				erro(p, "Não há duas pessoas livres e próximas aqui. Vá a uma rua com pedestres.");
		});
		a("convivio:falar", NPCS, "Conversar com o morador mais próximo", "Abre a conversa com escolhas.", p -> {
			Entity e = p.level().getEntities(p, p.getBoundingBox().inflate(7), x -> x instanceof net.mcreator.modespiritismominecraft.espiritismo.convivio.Falante f && f.pessoa() != null && !(x instanceof net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity)).stream()
					.min(java.util.Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
			if (e == null || !net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas.abrir(p, e))
				erro(p, "Ninguém por perto para conversar.");
		});
		a("convivio:esquecer", NPCS, "Fazer os moradores me esquecerem", "Zera a confiança e as lembranças das pessoas das cidades.", p -> {
			var t = p.getData(net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio.VINCULOS);
			aviso(p, t.quantos() + " pessoas esqueceram você.");
			t.esquecer();
		});
		a("cidade:semaforo", NPCS, "Ir até um semáforo", "Leva à calçada do cruzamento com sinais mais próximo, na cidade em que você está.", p -> {
			var c = net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles.em(p.level(), p.blockPosition());
			if (c == null) {
				erro(p, "Vá primeiro a uma cidade grande (aba dos lugares ou /cidades).");
				return;
			}
			var u = net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo.de(c);
			int q = net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo.QUADRA;
			double melhor = Double.MAX_VALUE;
			int mx = 0, mz = 0;
			for (int i = 0; i <= u.n; i++)
				for (int j = 0; j <= u.n; j++) {
					double d = Math.hypot(u.mundoX(i * q) - p.getX(), u.mundoZ(j * q) - p.getZ());
					if (net.mcreator.modespiritismominecraft.espiritismo.metropole.Semaforos.tem(u, i, j) && d < melhor) {
						melhor = d;
						mx = u.mundoX(i * q);
						mz = u.mundoZ(j * q);
					}
				}
			p.teleportTo(p.level(), mx + 6.5, net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles.piso(p.level(), c) + 1, mz + 12.5, Set.of(), 160F, 0F, true);
			aviso(p, "Os postes aparecem em instantes. Clique no sinal de pedestre para pedir a travessia.");
		});
		a("cidade:internar", NPCS, "Internar um morador", "Sem esperar a batida: alguém da cidade vai para o Hospital Geral, e você pode visitar.", p -> {
			var quem = net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades.sortear(p.level(), p.position(), p.level().getRandom(), x -> net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.internado(p.level(), x));
			net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.internar(p.level(), p.position(), quem, Set.of(p.getUUID()));
			aviso(p, quem.nomeCompleto() + " está no Hospital Geral da cidade.");
		});
		a("cidade:batida", NPCS, "Batida com socorro completo", "Na cidade: dois carros batem perto de você e a ambulância vem.", p -> {
			if (!net.mcreator.modespiritismominecraft.espiritismo.transito.Batidas.provocar(p))
				erro(p, "Já há uma batida em andamento, ou não há rua de cidade livre por perto.");
		});
		a("cidade:incendio", NPCS, "Incêndio com bombeiros", "Na cidade: fogo num prédio perto, família na calçada e o caminhão chegando.", p -> {
			if (!net.mcreator.modespiritismominecraft.espiritismo.transito.Bombeiros.provocar(p))
				erro(p, "Já há um incêndio em andamento, ou não há casa de cidade grande entre 12 e 48 blocos.");
		});
		// ---- Ruas (ônibus e veículos)
		a("rua:ponto", NPCS, "Ir ao ponto de ônibus", "Na cidade: o mais próximo. Clique na placa para ver os horários.", p -> {
			if (!net.mcreator.modespiritismominecraft.espiritismo.transito.Onibus.irAoPonto(p))
				erro(p, "Aqui não há linha de ônibus. Vá a uma cidade grande.");
		});
		a("rua:onibus", NPCS, "Chamar o ônibus agora", "Vem para o ponto mais próximo sem esperar o horário.", p -> {
			if (net.mcreator.modespiritismominecraft.espiritismo.transito.Onibus.chamar(p) == null)
				erro(p, "A rua está ocupada ou aqui não há linha. Tente de novo perto de um ponto.");
		});
		a("rua:gastar", NPCS, "Sujar e amassar o veículo perto", "Para testar a lavagem e o conserto da Oficina.", p -> {
			var c = net.mcreator.modespiritismominecraft.espiritismo.transito.Oficina.perto(p, p.position(), 24);
			if (c == null)
				erro(p, "Não há veículo seu por perto.");
			else {
				c.sujar(90);
				c.amassar(80);
				c.abastecer(20);
			}
		});
		// ---- Viagem (ônibus entre cidades)
		a("viagem:rodoviaria", IR, "Ir à rodoviária", "Plataforma da cidade em que você está, ou da mais próxima.", p -> {
			if (!net.mcreator.modespiritismominecraft.espiritismo.viagem.Viagem.irAoTerminal(p))
				erro(p, "Nenhuma cidade grande por perto.");
		});
		a("viagem:partir", EVENTOS, "Partir agora para outra cidade", "Na cidade: com a passagem que você tem, ou para a cidade mais próxima, sem esperar o horário.", p -> {
			if (!net.mcreator.modespiritismominecraft.espiritismo.viagem.Viagem.partirAgora(p))
				erro(p, "Vá a uma cidade grande para partir dela.");
		});
		a("metro:ir", IR, "Ir ao metrô", "Plataforma mais próxima, na cidade em que você está; constrói se ainda não houver.", p -> metro(p, net.mcreator.modespiritismominecraft.espiritismo.viagem.Metro.irAoMetro(p)));
		a("metro:trem", EVENTOS, "Chamar o trem agora", "Na estação ou perto dela: vem sem esperar o horário.", p -> metro(p, net.mcreator.modespiritismominecraft.espiritismo.viagem.Metro.chamarTrem(p)));
		a("metro:construir", CONSTRUIR, "Estação de metrô aqui perto", "Na cidade: constrói já a estação mais próxima, se o subsolo estiver livre, ou refaz o acabamento da que existe.", p -> metro(p, net.mcreator.modespiritismominecraft.espiritismo.viagem.Metro.construirPerto(p)));
		a("cidade:policia", NPCS, "Visita da polícia", "Como se você tivesse quebrado algo: a viatura vem e alguém conversa com você.", p -> {
			var d = new net.mcreator.modespiritismominecraft.espiritismo.cidade.ProtecaoCidade.Dano(p.level(), p.getUUID());
			d.chamada = true;
			net.mcreator.modespiritismominecraft.espiritismo.transito.Policia.chamar(p, d);
		});
		// Profissões, celular e bairro
		for (var t : net.mcreator.modespiritismominecraft.espiritismo.oficios.Tarefa.values())
			a("oficio:" + t.name().toLowerCase(java.util.Locale.ROOT), MISSOES, (t.profissao == null ? "Voluntariado" : t.profissao.nome) + ": " + t.nome, "Numa cidade grande: começa esta tarefa agora, com a ferramenta.", p -> {
				String e = net.mcreator.modespiritismominecraft.espiritismo.oficios.AcoesOficios.tarefa(p, t);
				if (!e.isEmpty())
					erro(p, e);
			});
		a("oficio:ponto", MISSOES, "Ir até o ponto da tarefa", "Pula o caminho até quem espera, ou até o destino.", p -> {
			String e = net.mcreator.modespiritismominecraft.espiritismo.oficios.AcoesOficios.irAoPonto(p);
			if (!e.isEmpty())
				erro(p, e);
		});
		a("oficio:nivel", JOGADOR, "Subir um nível na profissão", "Se ainda não há profissão, começa como taxista.", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.oficios.AcoesOficios.nivel(p)));
		a("oficio:taxi_aqui", MISSOES, "Trazer o táxi do turno", "Só durante um turno de taxista.", net.mcreator.modespiritismominecraft.espiritismo.oficios.AcoesOficios::taxi);
		for (String app : new String[]{"inicio", "contatos", "taxi", "carteira", "noticias", "emprego", "bairro", "identidade", "emergencia"})
			a("celular:" + app, TELAS, "Celular: " + app, "Entrega o aparelho, se faltar, e abre.", p -> net.mcreator.modespiritismominecraft.espiritismo.oficios.AcoesOficios.celular(p, app));
		a("oficio:agencia", TELAS, "Agência de empregos", "A página do balcão, sem ir até lá (para escolher a profissão é preciso estar no balcão).", net.mcreator.modespiritismominecraft.espiritismo.oficios.AcoesOficios::agencia);
		a("oficio:jornal", TELAS, "Jornal do dia", "", net.mcreator.modespiritismominecraft.espiritismo.oficios.AcoesOficios::jornal);
		for (var t : net.mcreator.modespiritismominecraft.espiritismo.oficios.Posto.values())
			a("oficio:posto_" + t.name().toLowerCase(java.util.Locale.ROOT), IR, "Balcão: " + t.name().toLowerCase(java.util.Locale.ROOT), "Na cidade grande em que você está.", p -> {
				String e = net.mcreator.modespiritismominecraft.espiritismo.oficios.AcoesOficios.posto(p, t);
				if (!e.isEmpty())
					erro(p, e);
			});
		for (int v : new int[]{0, 30, 100})
			a("oficio:obra_" + v, EVENTOS, v == 0 ? "Ir ao terreno do bairro" : "Obra do bairro: +" + v + "%", "Leva até o terreno e faz a obra andar.", p -> {
				String e = net.mcreator.modespiritismominecraft.espiritismo.oficios.AcoesOficios.obra(p, v);
				if (!e.isEmpty())
					erro(p, e);
			});
		a("dinheiro:mais", JOGADOR, "Ganhar 500 vinténs", "Para testar as lojas.", p -> net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira.guardar(p, 500));
		a("dinheiro:zerar", JOGADOR, "Esvaziar a carteira", "", p -> net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira.pagar(p, net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira.saldo(p)));
		for (var loja : net.mcreator.modespiritismominecraft.espiritismo.comercio.Loja.values())
			a("loja:" + loja.name().toLowerCase(java.util.Locale.ROOT), TELAS, "Loja: " + loja.nome(), "Abre aqui mesmo, sem precisar ir até ela.", p -> net.mcreator.modespiritismominecraft.espiritismo.comercio.Comercio.abrir(p, loja, p.blockPosition()));
		a("cidade:alta", NPCS, "Dar alta a todos do hospital", "Quem você ajudou passa a procurar você para agradecer.", p -> {
			aviso(p, net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.quantos(p.level()) + " pessoas tiveram alta.");
			net.mcreator.modespiritismominecraft.espiritismo.cidade.Hospital.darAlta(p.level());
		});
		for (var m : net.mcreator.modespiritismominecraft.espiritismo.convivio.Motivo.values())
			a("cidade:vem_" + m.name().toLowerCase(java.util.Locale.ROOT), NPCS, "Morador vem até você: " + m.name().toLowerCase(java.util.Locale.ROOT), "Alguém atravessa a rua para falar com você.", p -> {
				if (net.mcreator.modespiritismominecraft.espiritismo.cidade.Iniciativa.procurar(p, m) == null)
					erro(p, "Não há calçada de cidade livre por perto.");
			});
		a("cidade:festa", NPCS, "Festa no parque agora", "Marca a festa para hoje no parque mais próximo e muda a hora para o entardecer.", p -> {
			long falta = Math.floorMod(11000 - p.level().getOverworldClockTime(), 24000L); // avança: "time set" voltaria o calendário ao dia zero
			p.level().getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withSuppressedOutput(), "time add " + falta);
			if (!net.mcreator.modespiritismominecraft.espiritismo.cidade.Festas.agora(p))
				erro(p, "Não há parque nesta cidade.");
		});
		a("cidade:lata_azul", NPCS, "Recomeçar a história da lata azul", "Anselmo, Rosa e Helena, em frente ao centro da cidade grande.", p -> {
			net.mcreator.modespiritismominecraft.espiritismo.cidade.LataAzul.recomecar(p);
			aviso(p, "A história recomeçou.");
		});
		a("colonia:gabinete", IR, "Gabinete do Governador", "Em Nosso Lar: o alto da Governadoria, com as mesas de mensagens à Terra.", p -> {
			var pos = p.level().dimension() == Planos.NOSSO_LAR ? net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi.local(p.level(), "governadoria_gabinete") : null;
			if (pos == null)
				erro(p, "Vá primeiro para Nosso Lar.");
			else
				p.teleportTo(p.level(), pos.getX() + 0.5, pos.getY() - 1, pos.getZ() + 9.5, Set.of(), 180F, 0F, true);
		});
		a("aerobus", NPCS, "Chamar o aeróbus", "Em Nosso Lar: um aeróbus desce na estação mais próxima.", p -> {
			ServerLevel l = p.level();
			if (l.dimension() != Planos.NOSSO_LAR) {
				erro(p, "O aeróbus só voa em Nosso Lar.");
				return;
			}
			Map<String, Long> pontos = Planos.pontos(l);
			String e = Aerobus.estacaoProxima(pontos, p.blockPosition(), 64);
			if (e == null)
				erro(p, "Chegue a menos de 64 blocos de uma estação (aba Ir para).");
			else
				aviso(p, FrotaAerobus.chamar(l, pontos, e) == null ? "Todos os aeróbus estão ocupados." : "Aeróbus descendo em " + LayoutColonia.destinosAerobus().get(e) + ".");
		});
		for (Perfil x : Perfis.todos().values())
			if (x.nomeado())
				c("perfil:" + x.id(), NPCS, "Personagem: " + x.nome(), "Traz até você.", "espiritismo_populacao personagem " + x.id());
		for (Personagem x : Personagens.todos())
			c("livro:" + x.id(), NPCS, "Personagem de livro: " + x.nome(), x.papel(), "personagem trazer " + x.id());
	}

	private static void criar(ServerPlayer p, EntityType<?> t) {
		BlockPos onde = BlockPos.containing(p.position().add(p.getForward().multiply(1, 0, 1).normalize().scale(3)));
		Entity e = t.spawn(p.level(), onde, EntitySpawnReason.COMMAND);
		if (e == null) {
			erro(p, "Não foi possível criar " + t.getDescription().getString() + " aqui.");
			return;
		}
		e.addTag(ETIQUETA);
		aviso(p, t.getDescription().getString() + " em " + onde.toShortString() + ".");
	}

	// ================================================================ Itens

	private static List<Item> itensDoMod() {
		return BuiltInRegistries.ITEM.stream().filter(i -> Diagnostico.doMod(BuiltInRegistries.ITEM.getKey(i))).toList();
	}

	private static void itens() {
		a("itens:todos", ITENS, "Todos os itens, em caixas", "Um de cada item do mod, em caixas de shulker.", p -> {
			List<Item> l = itensDoMod();
			for (int i = 0; i < l.size(); i += 27) {
				ItemStack caixa = new ItemStack(Items.SHULKER_BOX);
				caixa.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(l.subList(i, Math.min(l.size(), i + 27)).stream().map(ItemStack::new).toList()));
				caixa.set(DataComponents.CUSTOM_NAME, Component.literal("Itens do mod " + (i / 27 + 1)));
				dar(p, caixa);
			}
			aviso(p, l.size() + " itens em " + (l.size() + 26) / 27 + " caixas.");
		});
		for (Item i : itensDoMod())
			a("item:" + BuiltInRegistries.ITEM.getKey(i), ITENS, "", BuiltInRegistries.ITEM.getKey(i).toString(), p -> dar(p, new ItemStack(i, Math.min(16, i.getDefaultMaxStackSize()))));
	}

	private static void dar(ServerPlayer p, ItemStack s) {
		if (!p.getInventory().add(s))
			p.drop(s, false);
	}

	// ================================================================ Construir

	private static void construir(ServerPlayer p, Modelo m) {
		if (p.level() != p.level().getServer().overworld()) {
			erro(p, "Construa na Terra: Nosso Lar e o Umbral têm traçado próprio.");
			return;
		}
		Montagem.colocar(p, m);
		aviso(p, titulo(m.id) + " erguido ao norte. Para tirar: aba Conferir, \"Desfazer a última construção\".");
	}

	// ================================================================ Telas

	private static void telas() {
		c("tela:guia", TELAS, "Livro de Missões", "", "guia");
		c("tela:jornadas", TELAS, "Central de Jornadas", "", "jornadas");
		c("tela:biblioteca", TELAS, "Biblioteca", "", "biblioteca");
		c("tela:trilha", TELAS, "Biblioteca: trilha de estudo", "", "biblioteca trilha");
		c("tela:glossario", TELAS, "Biblioteca: glossário", "", "biblioteca glossario");
		c("tela:diario", TELAS, "Diário da jornada", "", "diario");
		c("tela:mapa", TELAS, "Mapa", "", "mapa");
		c("tela:gps", TELAS, "GPS da Terra", "Mapa das cidades com busca e rota pelas ruas (tecla M).", "gps");
		c("tela:agenda", TELAS, "Agenda", "", "agenda");
		c("tela:evangelho", TELAS, "Evangelho no Lar", "", "evangelho_no_lar");
		a("tela:caminho", TELAS, "Escolha do caminho", "Médium, Doutrinador ou Trabalhador.", p -> PacketDistributor.sendToPlayer(p, new Pacotes.AbrirEscolhaClasse()));
		c("tela:mediunidade", TELAS, "Perfil mediúnico", "Abre a escolha se o perfil ainda não foi definido.", "espiritismo_mediunidade perfil");
		c("tela:vale", TELAS, "Painel do Vale", "Tema sensível.", "espiritismo_vale painel");
	}

	// ================================================================ Eventos

	private static void eventos() {
		c("sonho:bom", EVENTOS, "Sonho: desdobramento", "Visita a Nosso Lar durante o sono.", "espiritismo_plano sonho desdobramento");
		c("sonho:ruim", EVENTOS, "Sonho: pesadelo", "", "espiritismo_plano sonho pesadelo");
		c("sonho:fim", EVENTOS, "Acordar do sonho", "", "espiritismo_plano sonho acordar");
		a("desencarnar", EVENTOS, "Desencarnar", "Testa a passagem de verdade: o destino depende da moralidade. Você pode perder os itens.", p -> {
			if (confirmado(p, "desencarnar", "Seu personagem vai desencarnar e pode largar os itens."))
				comando(p, "kill @s");
		});
		c("reencarnar", EVENTOS, "Reencarnar", "", "espiritismo_plano reencarnar");
		c("prece", EVENTOS, "Fazer prece", "", "espiritismo_prece");
		c("socorro", EVENTOS, "Pedir socorro", "Chama o socorrista, no Umbral.", "espiritismo_socorro pedir");
		c("resgatar", EVENTOS, "Ser resgatado", "", "espiritismo_plano resgatar");
		c("caravana", EVENTOS, "Chegada da caravana", "No Vale do Umbral.", "espiritismo_vale caravana");
		c("evangelho", EVENTOS, "Iniciar Evangelho no Lar", "", "evangelho_no_lar iniciar");
		for (String[] h : new String[][]{{"day", "Amanhecer"}, {"noon", "Meio-dia"}, {"night", "Noite"}, {"midnight", "Meia-noite"}})
			c("hora:" + h[0], EVENTOS, "Hora: " + h[1], "", "time set " + h[0]);
		c("dia:mais", EVENTOS, "Passar um dia", "Renova lojas, jornal, turnos e serviços.", "time add 24000");
		for (String[] t : new String[][]{{"clear", "limpo"}, {"rain", "chuva"}, {"thunder", "tempestade"}})
			c("tempo:" + t[0], EVENTOS, "Tempo: " + t[1], "", "weather " + t[0]);
		// ---- Cenas de câmera
		for (var x : net.mcreator.modespiritismominecraft.espiritismo.cutscene.Cutscene.values())
			a("cena:" + x.id(), EVENTOS, "Cena: " + x.titulo, x.resumo + " " + x.quando, p -> {
				if (!net.mcreator.modespiritismominecraft.espiritismo.cutscene.Cutscenes.forcar(p, x))
					erro(p, "A cena não cabe aqui e agora. " + x.quando);
			});
		c("cena:lista", TELAS, "Cenas vividas", "O álbum das cenas, para rever.", "cenas");
		a("cena:esquecer", EVENTOS, "Esquecer as cenas vistas", "Todas voltam a tocar na primeira vez.", net.mcreator.modespiritismominecraft.espiritismo.cutscene.Cutscenes::esquecer);
	}

	// ================================================================ Sons

	private static void sons() {
		c("som:parar", SONS, "Parar todos os sons", "", "stopsound @s");
		for (SoundEvent s : BuiltInRegistries.SOUND_EVENT) {
			Identifier id = BuiltInRegistries.SOUND_EVENT.getKey(s);
			if (Diagnostico.doMod(id))
				a("som:" + id, SONS, titulo(id.getPath().replace('.', ' ')), "Toca só para você (" + id + ").", p -> p.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundEntityPacket(
						BuiltInRegistries.SOUND_EVENT.wrapAsHolder(s), SoundSource.MASTER, p, 1F, 1F, p.getRandom().nextLong())));
		}
	}

	// ================================================================ Moradia

	private static void lares() {
		c("lares:imobiliaria", TELAS, "Imobiliária", "Casas, apartamentos e salas livres.", "imoveis procurar");
		c("lares:casa", TELAS, "Minha casa", "", "imoveis");
		a("lares:comprar", EVENTOS, "Comprar a casa mais próxima", "Dá o dinheiro, compra e leva para dentro.", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.moradia.Ensaio.morar(p, false, net.mcreator.modespiritismominecraft.espiritismo.moradia.Imovel.Tipo.CASA)));
		a("lares:alugar", EVENTOS, "Alugar o apartamento mais próximo", "Dá o dinheiro, aluga e leva para dentro.", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.moradia.Ensaio.morar(p, true, net.mcreator.modespiritismominecraft.espiritismo.moradia.Imovel.Tipo.APARTAMENTO)));
		a("lares:sala", EVENTOS, "Comprar a sala comercial mais próxima", "", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.moradia.Ensaio.morar(p, false, net.mcreator.modespiritismominecraft.espiritismo.moradia.Imovel.Tipo.SALA)));
		a("lares:mobiliar", EVENTOS, "Mobiliar esta casa", "Encosta os móveis novos nas paredes livres.", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.moradia.Ensaio.mobiliar(p)));
		a("lares:vitrine", CONSTRUIR, "Móveis da casa em fila", "Todos os móveis novos, à sua frente.", net.mcreator.modespiritismominecraft.espiritismo.moradia.Ensaio::vitrine);
		a("lares:mostruario", CONSTRUIR, "Móveis da casa num piso no alto", "Ergue um piso acima dos prédios e põe os móveis nele.", net.mcreator.modespiritismominecraft.espiritismo.moradia.Ensaio::mostruario);
		a("lares:visita", NPCS, "Receber uma visita", "Alguém amigo bate à porta da casa em que você está.", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.moradia.Ensaio.visita(p)));
		a("lares:bolo", NPCS, "Bolo de boas-vindas", "O vizinho traz um bolo.", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.moradia.Ensaio.bolo(p)));
		a("lares:semana", EVENTOS, "Vencer o aluguel", "Como se uma semana tivesse passado.", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.moradia.Ensaio.semana(p)));
		a("lares:devolver", EVENTOS, "Entregar as chaves", "Desfaz a compra ou o aluguel da casa em que você está.", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.moradia.Ensaio.devolver(p)));
	}

	// ================================================================ Loja própria

	private static void lojaPropria() {
		c("negocio:tela", TELAS, "Minha loja", "A sua loja ou, se ainda não há, os pontos livres.", "minhaloja");
		c("negocio:pontos", TELAS, "Pontos para abrir loja", "Lojas e salas livres da cidade.", "minhaloja pontos");
		a("negocio:pronta", EVENTOS, "Ganhar uma loja pronta (floricultura)", "Compra o ponto livre mais próximo, monta, abastece e abre.", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.lojapropria.EnsaioLoja.pronta(p, net.mcreator.modespiritismominecraft.espiritismo.moradia.Imovel.Tipo.LOJA, net.mcreator.modespiritismominecraft.espiritismo.lojapropria.Ramo.FLORICULTURA)));
		a("negocio:sala", EVENTOS, "Ganhar uma sala comercial com loja (papelaria)", "Compra o ponto livre mais próximo, monta, abastece e abre.", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.lojapropria.EnsaioLoja.pronta(p, net.mcreator.modespiritismominecraft.espiritismo.moradia.Imovel.Tipo.SALA, net.mcreator.modespiritismominecraft.espiritismo.lojapropria.Ramo.PAPELARIA)));
		a("negocio:padaria", EVENTOS, "Ganhar outra loja pronta (padaria)", "Compra o ponto livre mais próximo, monta, abastece e abre.", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.lojapropria.EnsaioLoja.pronta(p, net.mcreator.modespiritismominecraft.espiritismo.moradia.Imovel.Tipo.LOJA, net.mcreator.modespiritismominecraft.espiritismo.lojapropria.Ramo.PADARIA)));
		a("negocio:encher", EVENTOS, "Encher o estoque da loja", "", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.lojapropria.EnsaioLoja.encher(p)));
		a("negocio:fregueses", EVENTOS, "Chamar três fregueses", "De dia, dentro da loja aberta.", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.lojapropria.EnsaioLoja.fregueses(p)));
		a("negocio:dia", EVENTOS, "Passar um dia de movimento", "Faz as contas de um dia, sem mexer no relógio.", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.lojapropria.EnsaioLoja.passarDia(p)));
		a("negocio:equipe", EVENTOS, "Contratar alguém para a loja", "", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.lojapropria.EnsaioLoja.equipe(p)));
		String[][] casos = {{"PECHINCHA", "Freguês que pechincha"}, {"FIADO", "Freguês que pede fiado"}, {"ESPECIAL", "Pedido especial"}, {"TROCO", "Dilema: dinheiro a mais"}, {"SEM_DINHEIRO", "Dilema: freguês sem dinheiro"}, {"DEFEITO", "Dilema: produto com defeito"},
				{"BAZAR", "Dilema: doação ao bazar"}, {"PROCEDENCIA", "Dilema: mercadoria sem nota"}};
		for (String[] x : casos)
			a("negocio:" + x[0].toLowerCase(java.util.Locale.ROOT), NPCS, x[1], "De dia, dentro da sua loja aberta. Atenda no balcão.", p -> aviso(p, net.mcreator.modespiritismominecraft.espiritismo.lojapropria.EnsaioLoja.situacao(p, x[0])));
		a("negocio:moveis", ITENS, "Móveis de loja", "Prateleira, vitrine, banca e balcão.", net.mcreator.modespiritismominecraft.espiritismo.lojapropria.EnsaioLoja::moveis);
	}

	// ================================================================ Tecnologias de Nosso Lar

	private static net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia.Posto aparelhoPerto(ServerPlayer p) {
		return net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia.postos(p.level()).stream().min(java.util.Comparator.comparingDouble(x -> x.pos().distToCenterSqr(p.position()))).orElse(null);
	}

	private static void tecnologias() {
		int[] n = new int[16];
		for (var t : net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Aparelho.values())
			a("lar:" + t.id, IR, t.nome, "Em Nosso Lar: diante deste aparelho. Repita para ir ao próximo do mesmo tipo.", p -> {
				var l = net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia.postos(p.level()).stream().filter(x -> x.tipo() == t).toList();
				if (l.isEmpty()) {
					erro(p, "Vá primeiro para Nosso Lar.");
					return;
				}
				var x = l.get(n[t.ordinal()]++ % l.size());
				var o = x.pos().relative(x.frente(), 3).getBottomCenter();
				p.teleportTo(p.level(), o.x, o.y, o.z, java.util.Set.of(), x.frente().getOpposite().toYRot(), 0F, true);
			});
		a("lar:usar", TELAS, "Tela do aparelho mais próximo", "Em Nosso Lar, perto de um aparelho.", p -> {
			var x = aparelhoPerto(p);
			if (x == null || !x.pos().closerToCenterThan(p.position(), 7))
				erro(p, "Nenhum aparelho por perto.");
			else
				net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Tecnologia.abrir(p, x.pos());
		});
		a("lar:horas", JOGADOR, "Mais 3 horas de serviço", "Abre o globo e o treino de volitação.", p -> {
			net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa.somar(p, "lar_horas:LEITO", 3);
			aviso(p, "Horas de serviço: " + net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Horas.total(p));
		});
		a("lar:novo_dia", JOGADOR, "Repetir os serviços de hoje", "Zera as contas do dia e as esperas dos aparelhos de Nosso Lar.", p -> {
			for (var s : net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Horas.Servico.values())
				net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa.definir(p, "lar_hoje:" + s.name(), 0);
			net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa.definir(p, "msgterra_dia", 0);
			net.mcreator.modespiritismominecraft.espiritismo.Moralidade.limparRecarga(p, "lar_repouso");
			net.mcreator.modespiritismominecraft.espiritismo.Moralidade.limparRecarga(p, "lar_agua");
			aviso(p, "Pronto: tudo pode ser feito de novo.");
		});
		a("lar:voar", EVENTOS, "Começar o treino de volitação", "Em Nosso Lar: leva ao marco do lago e já começa o voo.", p -> {
			var x = net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia.postos(p.level()).stream().filter(q -> q.tipo() == net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Aparelho.VOLITACAO).findFirst().orElse(null);
			if (x == null) {
				erro(p, "Vá primeiro para Nosso Lar.");
				return;
			}
			if (net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Horas.total(p) < 3)
				executar(p, "lar:horas");
			var o = x.pos().relative(x.frente(), 2).getBottomCenter();
			p.teleportTo(p.level(), o.x, o.y, o.z, java.util.Set.of(), x.frente().toYRot(), 0F, true);
			if (!net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Tecnologia.pedir(p, x.pos(), net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Tecnologia.VOLITAR, "", 0))
				erro(p, "O treino não começou. Se já está voando, termine a volta.");
		});
		a("lar:morador", NPCS, "Chamar morador ao aparelho", "Em Nosso Lar: alguém vem usar o aparelho mais próximo.", p -> {
			var x = aparelhoPerto(p);
			if (x == null || !net.mcreator.modespiritismominecraft.espiritismo.populacao.UsoAparelhos.chamar(p.level(), x, null))
				erro(p, "Nenhum morador livre por perto.");
			else
				aviso(p, "Alguém vem usar: " + x.tipo().nome + ".");
		});
		a("lar:conferir", CONFERIR, "Aparelhos de Nosso Lar", "Diz se os aparelhos dos lugares carregados estão no lugar.", p -> {
			int certos = 0, longe = 0;
			var l = net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia.postos(p.level());
			for (var x : l)
				if (!p.level().isLoaded(x.pos()))
					longe++;
				else if (net.mcreator.modespiritismominecraft.espiritismo.tecnologia.AparelhoBlock.em(p.level(), x.pos()) == x.tipo())
					certos++;
				else
					erro(p, "Falta " + x.tipo().nome + " em " + x.edificio() + " (" + x.pos().toShortString() + ").");
			aviso(p, l.isEmpty() ? "Vá primeiro para Nosso Lar." : certos + " aparelhos no lugar; " + longe + " fora da área carregada.");
		});
	}

	// ================================================================ Conferir

	private static void conferir() {
		a("conferir:tudo", CONFERIR, "Conferir o mod inteiro", "Procura lugares sem destino, missões soltas, entidades com erro, nomes, modelos e sons que faltam. Grava um relatório em arquivo.", Diagnostico::rodar);
		a("conferir:desempenho", CONFERIR, "Desempenho", "Tempo por tick, memória e quantas entidades há em cada plano.", Diagnostico::desempenho);
		a("conferir:desfazer", CONFERIR, "Desfazer a última construção", "Devolve o terreno como estava antes da última construção da aba Construir.",
				p -> aviso(p, Montagem.desfazer(p) ? "Terreno devolvido." : "Não há construção para desfazer."));
		c("conferir:estado", CONFERIR, "Meu estado espiritual", "", "espiritismo_plano estado");
		c("conferir:populacao", CONFERIR, "Moradores e personagens", "", "espiritismo_populacao info");
		c("conferir:colonia", CONFERIR, "Construção de Nosso Lar", "", "colonia status");
		c("conferir:postos", CONFERIR, "Postos do Umbral", "", "espiritismo_plano postos");
		c("conferir:vale", CONFERIR, "Região do Umbral e necessidades", "", "espiritismo_vale info");
		c("conferir:cidades", CONFERIR, "Cidades grandes próximas", "", "cidades");
		c("conferir:entidades", CONFERIR, "Contar entidades", "", "espiritismo_admin entidades contar");
		c("conferir:orfas", CONFERIR, "Limpar entidades temporárias perdidas", "", "espiritismo_admin entidades limpar");
		c("conferir:seguro", CONFERIR, "Voltar ao último local seguro", "", "espiritismo_admin teleporte ultimo_seguro");
		c("conferir:config", CONFERIR, "Configurações do mod", "", "espiritismo_admin config");
	}
}
