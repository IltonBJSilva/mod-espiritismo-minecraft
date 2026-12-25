package net.mcreator.modespiritismominecraft.espiritismo.umbral2;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.ChatFormatting;

import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Perturbacao;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.ConstrucoesUmbral;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.UUID;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Necessidades espirituais SUBJETIVAS (PROMPT §26.4; GAMEPLAY §2): sede, fome, frio e exaustão, separadas da fome
 * vanilla (que fica congelada no Umbral). Fonte: sensação real, porém íntima, ligada ao perispírito (LE q. 257) e
 * os relatos de Nosso Lar cap. 2 e Memórias de um Suicida 1ª parte cap. I.
 * <p>
 * Regras fundamentais: (1) NUNCA causam dano nem morte: cada barra trava num piso de desconforto;
 * (2) a moralidade só muda a VELOCIDADE (×0,8 a ×1,2), nunca zera nem bloqueia a recuperação; (3) o alívio
 * verdadeiro é o acolhimento (posto, Mirante, hospital), gradual; comida comum não serve; (4) no máximo
 * {@link ConfigUmbral2#maxEfeitos()} efeitos ao mesmo tempo; (5) os efeitos respeitam a acessibilidade.
 * Valores internos em milésimos de ponto (0–100 000).
 */
public final class Necessidades {
	public static final int ESCALA = 1000;
	public static final int MAX = 100 * ESCALA;

	public enum Tipo {
		SEDE("Sede", 85), FOME("Fome", 85), FRIO("Frio", 80), EXAUSTAO("Cansaço", 90);

		public final String nome;
		/** Piso de desconforto (pontos): a barra nunca passa disso. */
		public final int piso;

		Tipo(String nome, int piso) {
			this.nome = nome;
			this.piso = piso;
		}
	}

	/** Os quatro valores (milésimos). */
	public record Valores(int sede, int fome, int frio, int exaustao) {
		public static final Valores ZERO = new Valores(0, 0, 0, 0);
		public static final Codec<Valores> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("sede").forGetter(Valores::sede), Codec.INT.fieldOf("fome").forGetter(Valores::fome),
				Codec.INT.fieldOf("frio").forGetter(Valores::frio), Codec.INT.fieldOf("exaustao").forGetter(Valores::exaustao)).apply(i, Valores::new));
		public static final StreamCodec<RegistryFriendlyByteBuf, Valores> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Valores::sede, ByteBufCodecs.VAR_INT, Valores::fome,
				ByteBufCodecs.VAR_INT, Valores::frio, ByteBufCodecs.VAR_INT, Valores::exaustao, Valores::new);

		public int get(Tipo t) {
			return switch (t) {
				case SEDE -> sede;
				case FOME -> fome;
				case FRIO -> frio;
				case EXAUSTAO -> exaustao;
			};
		}

		public Valores com(Tipo t, int v) {
			int n = Math.clamp(v, 0, t.piso * ESCALA);
			return switch (t) {
				case SEDE -> new Valores(n, fome, frio, exaustao);
				case FOME -> new Valores(sede, n, frio, exaustao);
				case FRIO -> new Valores(sede, fome, n, exaustao);
				case EXAUSTAO -> new Valores(sede, fome, frio, n);
			};
		}

		/** Valor em pontos (0–100). */
		public int pontos(Tipo t) {
			return get(t) / ESCALA;
		}

		public int maior() {
			int m = 0;
			for (Tipo t : Tipo.values())
				m = Math.max(m, pontos(t));
			return m;
		}
	}

	/** Efeitos sensoriais/mecânicos possíveis, em ordem de PRIORIDADE (GAMEPLAY §2.2). */
	public enum Efeito {
		EXAUSTAO, PERTURBACAO, FRIO, SEDE, FOME
	}

	private static final Identifier MOD_LENTIDAO = Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "umb2_necessidades_lentidao");
	/** Última posição (para saber se andou/correu/parou). Transiente. */
	private static final Map<UUID, double[]> ULTIMA = new ConcurrentHashMap<>();

	// Chaves em RegistroUmbral2.DADOS
	static final String K_REC = "nec_rec_", K_VEL = "nec_vel_", K_PRECE_ATE = "nec_prece_ate", K_FLUID_ATE = "nec_fluid_ate", K_CONGELA_ATE = "nec_congela_ate",
			K_FOME_VANILLA = "nec_fome_vanilla", K_FALA = "nec_fala";

	private Necessidades() {
	}

	// ================================================================ Regras puras

	/** Fator da moralidade: ×0,8 (moral 100) a ×1,2 (moral 0). Nunca zera. */
	public static double fatorMoral(int moral) {
		return 0.8 + 0.4 * (1.0 - Math.clamp(moral, 0, 100) / 100.0);
	}

	/**
	 * Variação por MINUTO (pontos; negativo = recupera) de uma necessidade, fora de áreas de amparo. Regra pura.
	 * {@code movimento}: 0 parado, 1 andando, 2 correndo, 3 descansando (parado e agachado).
	 */
	public static double taxaMinuto(Tipo t, Regiao r, int moral, int perturbacao, int movimento, boolean prece, double multServidor) {
		if (r == null || r.amparo())
			return -1.0;
		double fm = fatorMoral(moral) * multServidor;
		double p50 = perturbacao >= 50 ? 1.2 : 1.0;
		return switch (t) {
			case SEDE -> 1.2 * r.multSede * p50 * fm * (prece ? 0.5 : 1.0);
			case FOME -> 0.8 * r.multFome * fm * (prece ? 0.5 : 1.0);
			case FRIO -> r.frioMin <= 0 ? -0.5 : r.frioMin * (movimento == 0 || movimento == 3 ? 0.7 : 1.0) * fm;
			case EXAUSTAO -> switch (movimento) {
				case 0 -> -1.0;
				case 3 -> -2.0;
				case 2 -> 2.0 * (perturbacao >= 50 ? 1.3 : 1.0) * fm;
				default -> 0.6 * (perturbacao >= 50 ? 1.3 : 1.0) * fm;
			};
		};
	}

	/** Aplica {@code segundos} de variação (taxa por minuto) respeitando o piso. Regra pura. */
	public static Valores avancar(Valores v, Tipo t, double taxaMinuto, int segundos) {
		long delta = Math.round(taxaMinuto * ESCALA * segundos / 60.0);
		return v.com(t, (int) Math.clamp(v.get(t) + delta, 0, (long) MAX));
	}

	/**
	 * Efeitos ativos (no máximo {@code max}), por prioridade: exaustão &gt; perturbação &gt; frio &gt; sede &gt; fome;
	 * cada um a partir de 70. Regra pura.
	 */
	public static List<Efeito> efeitosAtivos(Valores v, int perturbacao, int max) {
		List<Efeito> r = new ArrayList<>();
		for (Efeito e : Efeito.values()) {
			if (r.size() >= max)
				break;
			boolean ativo = switch (e) {
				case EXAUSTAO -> v.pontos(Tipo.EXAUSTAO) >= 70;
				case PERTURBACAO -> perturbacao >= 70;
				case FRIO -> v.pontos(Tipo.FRIO) >= 70;
				case SEDE -> v.pontos(Tipo.SEDE) >= 70;
				case FOME -> v.pontos(Tipo.FOME) >= 70;
			};
			if (ativo)
				r.add(e);
		}
		return r;
	}

	/** Lentidão (fração, negativa) somada dos efeitos ativos; {@code pref} 0 completo, 1 reduzido, 2 desligado. Regra pura. */
	public static double lentidao(List<Efeito> efeitos, int pref) {
		double s = 0;
		for (Efeito e : efeitos)
			s += switch (e) {
				case EXAUSTAO -> -0.15;
				case FRIO, FOME -> -0.10;
				default -> 0;
			};
		return pref == 2 ? 0 : pref == 1 ? s / 2 : s;
	}

	// ================================================================ Acesso

	public static Valores get(Player p) {
		return p.getData(RegistroUmbral2.NECESSIDADES);
	}

	public static void set(Player p, Valores v) {
		if (!v.equals(get(p)))
			p.setData(RegistroUmbral2.NECESSIDADES, v);
	}

	public static int pontos(Player p, Tipo t) {
		return get(p).pontos(t);
	}

	/** Define em pontos (comando de administrador e testes). O piso continua valendo. */
	public static void definir(Player p, Tipo t, int pontos) {
		set(p, get(p).com(t, pontos * ESCALA));
	}

	/** Alívio imediato de {@code pontos}, sem descer abaixo de {@code teto} pontos (ex.: a Fonte Turva não passa de 40). */
	public static int aliviar(Player p, Tipo t, int pontos, int teto) {
		Valores v = get(p);
		int antes = v.get(t);
		if (antes <= teto * ESCALA)
			return 0;
		int novo = Math.max(teto * ESCALA, antes - pontos * ESCALA);
		set(p, v.com(t, novo));
		return (antes - novo) / ESCALA;
	}

	/** Recuperação GRADUAL: tira {@code pontos} ao longo de {@code segundos} (água, caldo, lareira, leito). */
	public static void recuperarAosPoucos(Player p, Tipo t, int pontos, int segundos) {
		long resto = RegistroUmbral2.dado(p, K_REC + t.name()) + (long) pontos * ESCALA;
		RegistroUmbral2.dado(p, K_REC + t.name(), resto);
		RegistroUmbral2.dado(p, K_VEL + t.name(), Math.max(1, (long) pontos * ESCALA / Math.max(1, segundos)));
	}

	/** Há recuperação gradual em curso para {@code t}? */
	public static boolean recuperando(Player p, Tipo t) {
		return RegistroUmbral2.dado(p, K_REC + t.name()) > 0;
	}

	/** Congela a subida de todas as necessidades por {@code ticks} (conversa com trabalhador). */
	public static void congelar(Player p, int ticks) {
		RegistroUmbral2.dado(p, K_CONGELA_ATE, p.level().getGameTime() + ticks);
	}

	/** Prece: por 60 s, sede e fome sobem pela metade (recarga de 2 min). */
	public static void aoOrar(Player p) {
		if (!(p instanceof ServerPlayer sp) || sp.level().dimension() != Planos.UMBRAL)
			return;
		if (!Moralidade.pronto(sp, "umb2_prece_necessidades", 2 * 60 * 20))
			return;
		RegistroUmbral2.dado(sp, K_PRECE_ATE, sp.level().getGameTime() + 60 * 20);
		if (get(sp).maior() >= 40)
			sp.sendOverlayMessage(Component.literal("A prece acalma: a sede e a fome pesam menos por um tempo.").withStyle(ChatFormatting.AQUA));
	}

	/** Água fluidificada: só ACELERA a recuperação já em curso (×1,5 por 60 s). Não cura nada sozinha (§26.4 regra 8). */
	public static void aguaFluidificada(Player p) {
		RegistroUmbral2.dado(p, K_FLUID_ATE, p.level().getGameTime() + 60 * 20);
	}

	// ================================================================ Tick (a cada segundo)

	/** As necessidades sobem neste estado? (Só no Umbral, fora do acolhimento/tratamento.) */
	public static boolean ativasNoEstado(EstadoEspiritual e) {
		return e == EstadoEspiritual.NO_UMBRAL_ORIENTADO || e == EstadoEspiritual.NO_UMBRAL_PERTURBADO;
	}

	static void tickSegundo(ServerPlayer p, Regiao regiao) {
		if (p.isCreative() || p.isSpectator()) {
			aplicarEfeitos(p, List.of());
			return;
		}
		Valores v = get(p);
		boolean noUmbral = p.level().dimension() == Planos.UMBRAL;
		int mov = movimento(p);
		if (!noUmbral) {
			// Fora do Umbral: tudo volta ao normal depressa, sem efeitos.
			for (Tipo t : Tipo.values())
				v = avancar(v, t, -5.0, 1);
			set(p, v);
			aplicarEfeitos(p, List.of());
			RegistroUmbral2.dado(p, K_FOME_VANILLA, 0);
			return;
		}
		congelarFomeVanilla(p);
		EstadoEspiritual e = Estados.get(p);
		ServerLevel level = (ServerLevel) p.level();
		boolean amparo = regiao == null || regiao.amparo() || !ativasNoEstado(e) || ConstrucoesUmbral.distanciaPosto(level, p.blockPosition()) <= 20
				|| net.mcreator.modespiritismominecraft.espiritismo.dimensao.Escudos.protegido(level, p.blockPosition());
		aplicarSegundo(p, regiao, amparo, mov);
	}

	/**
	 * Um segundo de necessidades (sem checar dimensão: usado pelo tick e pelos GameTests). Nunca causa dano: só
	 * altera os valores (com piso), a lentidão leve e as falas internas.
	 */
	public static void aplicarSegundo(ServerPlayer p, Regiao regiao, boolean amparo, int mov) {
		long agora = p.level().getGameTime();
		Valores v = get(p);
		boolean congelado = RegistroUmbral2.dado(p, K_CONGELA_ATE) > agora;
		boolean prece = RegistroUmbral2.dado(p, K_PRECE_ATE) > agora;
		double mult = ConfigUmbral2.multiplicadorNecessidades();
		for (Tipo t : Tipo.values()) {
			double taxa;
			if (amparo)
				taxa = regiao == Regiao.COLONIA ? -3.0 : -1.0;
			else {
				taxa = taxaMinuto(t, regiao, Moralidade.get(p), Perturbacao.get(p), mov, prece, mult);
				if (congelado && taxa > 0)
					taxa = 0;
			}
			v = avancar(v, t, taxa, 1);
			// Recuperação gradual pendente
			long resto = RegistroUmbral2.dado(p, K_REC + t.name());
			if (resto > 0) {
				long vel = RegistroUmbral2.dado(p, K_VEL + t.name());
				if (RegistroUmbral2.dado(p, K_FLUID_ATE) > agora)
					vel = vel * 3 / 2;
				long tira = Math.min(resto, Math.max(1, vel));
				v = v.com(t, (int) Math.max(0, v.get(t) - tira));
				RegistroUmbral2.dado(p, K_REC + t.name(), resto - tira);
				if (v.get(t) == 0)
					RegistroUmbral2.dado(p, K_REC + t.name(), 0);
			}
		}
		set(p, v);
		int pref = Perturbacao.preferencia(p);
		List<Efeito> ef = efeitosAtivos(v, Perturbacao.get(p), ConfigUmbral2.maxEfeitos());
		aplicarEfeitos(p, ef);
		falaInterna(p, v, amparo, pref);
	}

	/** 0 parado, 1 andando, 2 correndo, 3 descansando (parado e agachado). */
	private static int movimento(ServerPlayer p) {
		double[] u = ULTIMA.get(p.getUUID());
		double x = p.getX(), z = p.getZ();
		ULTIMA.put(p.getUUID(), new double[]{x, z});
		if (u == null)
			return 0;
		double d = Math.sqrt((x - u[0]) * (x - u[0]) + (z - u[1]) * (z - u[1]));
		if (d < 0.3)
			return p.isShiftKeyDown() ? 3 : 0;
		return p.isSprinting() || d > 5.0 ? 2 : 1;
	}

	static void esquecer(Player p) {
		ULTIMA.remove(p.getUUID());
	}

	/** A barra de fome vanilla fica congelada no Umbral (as necessidades são outras). */
	private static void congelarFomeVanilla(ServerPlayer p) {
		long guardada = RegistroUmbral2.dado(p, K_FOME_VANILLA);
		if (guardada == 0) {
			RegistroUmbral2.dado(p, K_FOME_VANILLA, p.getFoodData().getFoodLevel() + 1L);
			return;
		}
		int alvo = (int) guardada - 1;
		if (p.getFoodData().getFoodLevel() != alvo)
			p.getFoodData().setFoodLevel(alvo);
	}

	private static void aplicarEfeitos(ServerPlayer p, List<Efeito> ef) {
		AttributeInstance vel = p.getAttribute(Attributes.MOVEMENT_SPEED);
		if (vel == null)
			return;
		double l = lentidao(ef, Perturbacao.preferencia(p));
		AttributeModifier atual = vel.getModifier(MOD_LENTIDAO);
		if (l == 0) {
			if (atual != null)
				vel.removeModifier(MOD_LENTIDAO);
		} else if (atual == null || atual.amount() != l)
			vel.addOrUpdateTransientModifier(new AttributeModifier(MOD_LENTIDAO, l, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
		if (ef.contains(Efeito.EXAUSTAO) && p.isSprinting())
			p.setSprinting(false);
	}

	// Falas internas: descrevem a sensação, sem dano, sem tela vermelha, sem animação grotesca.
	private static final Map<Tipo, String[]> FALAS = Map.of(Tipo.SEDE, new String[]{"Preciso de água...", "A garganta parece seca, embora não haja corpo."}, Tipo.FOME,
			new String[]{"Uma fraqueza, como lembrança de fome.", "Lembro da mesa de casa..."}, Tipo.FRIO, new String[]{"Um frio que vem de dentro.", "Encolho-me. Onde há abrigo?"},
			Tipo.EXAUSTAO, new String[]{"Tanto cansaço... posso parar um pouco (agachar parado descansa).", "As pernas pesam. Repousar ajuda."});

	private static void falaInterna(ServerPlayer p, Valores v, boolean amparo, int pref) {
		if (amparo)
			return;
		Tipo pior = null;
		for (Tipo t : Tipo.values())
			if (v.pontos(t) >= 40 && (pior == null || v.pontos(t) > v.pontos(pior)))
				pior = t;
		if (pior == null || !Moralidade.pronto(p, "umb2_fala_" + pior.name(), (pref == 1 ? 300 : 150) * 20))
			return;
		String[] f = FALAS.get(pior);
		String texto = f[p.getRandom().nextInt(f.length)];
		if (v.pontos(pior) >= 70)
			texto += " Um posto ou o Mirante acolhem. Pedir ajuda: tecla H.";
		p.sendOverlayMessage(Component.literal(texto).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
	}
}
