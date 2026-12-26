package net.mcreator.modespiritismominecraft.espiritismo.som.client;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.blaze3d.platform.InputConstants;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.client.TeclasEspirituais;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.som.Cena;
import net.mcreator.modespiritismominecraft.espiritismo.som.Leito;
import net.mcreator.modespiritismominecraft.espiritismo.som.Regente;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;
import net.mcreator.modespiritismominecraft.espiritismo.som.Trilha;

/**
 * Som no cliente. Música: usa a vaga do MusicManager do jogo (SelectMusicEvent), então nada toca por cima da música
 * do Minecraft e valem o volume, a frequência e o aviso "tocando agora" do próprio jogo. Ambientes: laços suaves.
 */
@EventBusSubscriber(value = Dist.CLIENT)
public final class ClienteSom {
	/** Sem tecla definida de fábrica: fica em Opções, Controles, Espiritismo. */
	public static final KeyMapping LIGAR_MUSICA = new KeyMapping("key.mod_espiritismo_minecraft.musica_do_mod", InputConstants.UNKNOWN.getValue(), TeclasEspirituais.CATEGORIA);

	private static final int PROCURA = 40, RAIO = 12, ALTURA = 5, FOLHAGEM_MIN = 14;
	private static final Regente REGENTE = new Regente();
	private static Cena cena = Cena.VAZIA;
	private static Laco leito, agua, jardim;
	private static Leito leitoAtual = Leito.NENHUM;
	private static int relogio;
	private static boolean ganhoMexido;

	private ClienteSom() {
	}

	public static void cena(Cena nova) {
		cena = nova;
	}

	// ---------------------------------------------------------------- Sons de tela

	/** Som de interface (só para este jogador, categoria Interface). */
	public static void tela(SoundEvent som, float volume) {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(som, 1F, volume));
	}

	public static void livroAbrir() {
		tela(Sons.LIVRO_ABRIR.get(), 0.7F);
	}

	public static void livroPagina() {
		tela(Sons.LIVRO_PAGINA.get(), 0.7F);
	}

	// ---------------------------------------------------------------- Música

	private static Trilha trilhaDe(SoundInstance s) {
		Identifier id = s == null ? null : s.getIdentifier();
		if (id == null || !id.getNamespace().equals(Sons.NS))
			return null;
		for (Trilha t : Trilha.values())
			if (t.som != null && t.som.getId().equals(id))
				return t;
		return null;
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void escolherMusica(SelectMusicEvent event) {
		Minecraft mc = Minecraft.getInstance();
		SoundInstance tocando = event.getPlayingMusic();
		if (mc.player == null) {
			aberturaNaTelaInicial(event, tocando);
			return;
		}
		Music normal = event.getOriginalMusic();
		boolean chefe = normal == Musics.END_BOSS || normal == Musics.CREDITS;
		Trilha quer = !ConfigSom.musica() || chefe || net.mcreator.modespiritismominecraft.espiritismo.tecnologia.AparelhoEntity.tocaPerto(mc.player) ? Trilha.NENHUMA : cena.trilha();
		Regente.Acao acao = REGENTE.tick(quer, trilhaDe(tocando), tocando != null);
		Trilha t = REGENTE.desejada();
		if (acao == Regente.Acao.ABAIXAR) {
			mc.getSoundManager().updateCategoryVolume(SoundSource.MUSIC, mc.getMusicVolume() * REGENTE.ganho());
			ganhoMexido = true;
			event.setMusic(musica(Trilha.UMBRAL, Regente.PAUSA_MIN, Regente.PAUSA_MAX, false)); // só segura a vaga: "false" não corta nem troca o que está abaixando
			return;
		}
		if (ganhoMexido && acao != Regente.Acao.TROCAR) {
			mc.getSoundManager().updateCategoryVolume(SoundSource.MUSIC, mc.getMusicVolume());
			ganhoMexido = false;
		}
		if (t == Trilha.NENHUMA) {
			if (acao == Regente.Acao.TROCAR)
				event.setMusic(normal == null ? null : new Music(normal.sound(), normal.minDelay(), normal.maxDelay(), true));
			return;
		}
		int[] e = REGENTE.espera();
		event.setMusic(musica(t, e[0], e[1], acao == Regente.Acao.TROCAR));
	}

	private static Music musica(Trilha t, int min, int max, boolean troca) {
		return new Music(t.som, min, max, troca);
	}

	private static final int ESPERANDO = 0, TOCANDO = 1, DESCANSO = 2, PRONTO = 3;
	private static int abertura = ESPERANDO;

	/** O tema de abertura toca uma vez por sessão; depois a tela inicial volta à música do Minecraft. */
	private static void aberturaNaTelaInicial(SelectMusicEvent event, SoundInstance tocando) {
		if (ganhoMexido) {
			Minecraft.getInstance().getSoundManager().updateCategoryVolume(SoundSource.MUSIC, 1F);
			ganhoMexido = false;
		}
		Music normal = event.getOriginalMusic();
		if (abertura == PRONTO || normal != Musics.MENU)
			return;
		if (!ConfigSom.musica() || tocando != null && trilhaDe(tocando) != Trilha.ABERTURA) {
			abertura = PRONTO;
			return;
		}
		if (tocando != null)
			abertura = TOCANDO;
		else if (abertura == TOCANDO)
			abertura = DESCANSO;
		event.setMusic(abertura == DESCANSO ? new Music(normal.sound(), 600, 1200, false) : musica(Trilha.ABERTURA, 20, 40, false));
	}

	// ---------------------------------------------------------------- Ambientes

	private static void sair(Laco l) {
		if (l != null)
			l.sair();
	}

	private static Laco tocar(Laco l) {
		Minecraft.getInstance().getSoundManager().play(l);
		return l;
	}

	private static boolean vivo(Laco l) {
		return l != null && !l.isStopped() && Minecraft.getInstance().getSoundManager().isActive(l);
	}

	/** Mantém um laço posicional: cria, desloca ou deixa sumir ({@code onde} nulo). */
	private static Laco ponto(Laco l, SoundEvent som, float volume, Vec3 onde) {
		if (onde == null) {
			sair(l);
			return l;
		}
		if (!vivo(l))
			return tocar(Laco.em(som, volume, onde));
		l.voltar();
		l.mover(onde);
		return l;
	}

	@SubscribeEvent
	public static void aoTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		while (LIGAR_MUSICA.consumeClick())
			definir(!ConfigSom.musica(), ConfigSom.ambiente());
		LocalPlayer p = mc.player;
		if (p == null || mc.level == null || mc.isPaused() || ++relogio % PROCURA != 0)
			return;
		boolean liga = ConfigSom.ambiente();
		Leito quer = liga ? cena.leito() : Leito.NENHUM;
		if (quer != leitoAtual || quer != Leito.NENHUM && !vivo(leito)) {
			sair(leito);
			leito = quer == Leito.NENHUM ? null : tocar(Laco.doAr(quer.som.get(), quer.volume));
			leitoAtual = quer;
		}
		Vec3[] achado = liga && mc.level.dimension() == Planos.NOSSO_LAR ? procurar(mc.level, p.blockPosition(), p.position()) : new Vec3[2];
		agua = ponto(agua, Sons.AMBIENTE_FONTE.get(), 0.8F, achado[0]);
		jardim = ponto(jardim, Sons.AMBIENTE_JARDIM.get(), cena.trilha() == Trilha.NOSSO_LAR_NOITE ? 0.25F : 0.6F, achado[1]);
	}

	/** {água exposta mais próxima, centro da folhagem e das flores por perto}: funciona em qualquer traçado da cidade. */
	private static Vec3[] procurar(Level level, BlockPos aqui, Vec3 eu) {
		Vec3 perto = null, soma = Vec3.ZERO;
		int plantas = 0;
		for (BlockPos b : BlockPos.betweenClosed(aqui.offset(-RAIO, -ALTURA, -RAIO), aqui.offset(RAIO, ALTURA, RAIO))) {
			BlockState s = level.getBlockState(b);
			if (s.isAir())
				continue;
			if (s.getFluidState().is(FluidTags.WATER)) {
				Vec3 c = b.getCenter();
				if ((perto == null || c.distanceToSqr(eu) < perto.distanceToSqr(eu)) && level.getBlockState(b.above()).isAir())
					perto = c;
			} else if (s.is(BlockTags.LEAVES) || s.is(BlockTags.FLOWERS)) {
				plantas++;
				soma = soma.add(b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5);
			}
		}
		return new Vec3[]{perto, plantas < FOLHAGEM_MIN ? null : soma.scale(1.0 / plantas)};
	}

	// ---------------------------------------------------------------- Ligar e desligar

	private static void definir(boolean musica, boolean ambiente) {
		ConfigSom.definir(musica, ambiente);
		LocalPlayer p = Minecraft.getInstance().player;
		if (p != null)
			p.sendOverlayMessage(Component.literal("Sons do mod: músicas " + (musica ? "ligadas" : "desligadas") + ", ambientes " + (ambiente ? "ligados" : "desligados")).withStyle(ChatFormatting.AQUA));
	}

	@SubscribeEvent
	public static void teclas(RegisterKeyMappingsEvent event) {
		event.register(LIGAR_MUSICA);
	}

	/** {@code /espiritismo_som musica|ambiente|tudo ligar|desligar}. */
	@SubscribeEvent
	public static void comandos(RegisterClientCommandsEvent event) {
		var raiz = Commands.literal("espiritismo_som");
		for (String oque : new String[]{"musica", "ambiente", "tudo"})
			raiz.then(Commands.literal(oque).then(Commands.argument("estado", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(new String[]{"ligar", "desligar"}, b)).executes(c -> {
				String e = StringArgumentType.getString(c, "estado");
				if (!e.equals("ligar") && !e.equals("desligar")) {
					c.getSource().sendFailure(Component.literal("Use: ligar ou desligar."));
					return 0;
				}
				boolean v = e.equals("ligar");
				definir(oque.equals("ambiente") ? ConfigSom.musica() : v, oque.equals("musica") ? ConfigSom.ambiente() : v);
				return 1;
			})));
		event.getDispatcher().register(raiz);
	}

	@SubscribeEvent
	public static void aoSair(ClientPlayerNetworkEvent.LoggingOut event) {
		cena = Cena.VAZIA;
		REGENTE.esquecer();
		sair(leito);
		sair(agua);
		sair(jardim);
		leito = agua = jardim = null;
		leitoAtual = Leito.NENHUM;
	}
}
