package net.mcreator.modespiritismominecraft.espiritismo.inicio.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FileUtil;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.ArrayList;
import java.util.List;

/** Criar um mundo escolhendo como viver a jornada. O resto das opções continua na tela completa do jogo. */
public class TelaCriarMundo extends Screen {
	private record Modo(String nome, String texto, GameType tipo, boolean umaVida) {
	}

	private static final List<Modo> MODOS = List.of(
			new Modo("Jornada", "Sobreviver, estudar e servir. O modo recomendado.", GameType.SURVIVAL, false),
			new Modo("Explorar", "Modo criativo: voe, construa e conheça tudo.", GameType.CREATIVE, false),
			new Modo("Grande prova", "Difícil, e com uma única chance neste mundo (modo extremo).", GameType.SURVIVAL, true));
	private static final Difficulty[] DIFICULDADES = {Difficulty.PEACEFUL, Difficulty.EASY, Difficulty.NORMAL, Difficulty.HARD};

	private final Screen anterior;
	private EditBox nome, semente;
	private int modo;
	private Difficulty dificuldade = Difficulty.NORMAL;
	private Boolean comandos;
	private final List<Estilo.Botao> modos = new ArrayList<>(), difs = new ArrayList<>();
	private Estilo.Botao trapacas;
	private int px, pw, y0;

	public TelaCriarMundo(Screen anterior) {
		super(Component.literal("Criar novo mundo"));
		this.anterior = anterior;
	}

	@Override
	protected void init() {
		ClienteInicio.criando = false; // voltou para cá: a criação anterior falhou ou foi cancelada
		pw = Math.min(width - 24, 400);
		px = (width - pw) / 2;
		y0 = Math.max(38, (height - 210) / 2 + 24);
		int m = (pw - 8) / 2;
		nome = addRenderableWidget(new EditBox(font, px, y0 + 10, m, 18, nome, Component.literal("Nome do mundo")));
		nome.setMaxLength(32);
		nome.setHint(Component.literal("Minha jornada"));
		semente = addRenderableWidget(new EditBox(font, px + m + 8, y0 + 10, m, 18, semente, Component.literal("Semente")));
		semente.setHint(Component.literal("Vazio = mundo sorteado"));
		modos.clear();
		difs.clear();
		int w = (pw - 8) / 3;
		for (int i = 0; i < MODOS.size(); i++) {
			int k = i;
			modos.add(addRenderableWidget(new Estilo.Botao(px + i * (w + 4), y0 + 44, w, 22, MODOS.get(i).nome(), true, b -> {
				modo = k;
				comandos = null;
				marcar();
			})));
		}
		int d = (pw - 12) / 4;
		for (int i = 0; i < DIFICULDADES.length; i++) {
			Difficulty q = DIFICULDADES[i];
			difs.add(addRenderableWidget(new Estilo.Botao(px + i * (d + 4), y0 + 96, d, 19, q.getDisplayName().getString(), true, b -> {
				dificuldade = q;
				marcar();
			})));
		}
		trapacas = addRenderableWidget(new Estilo.Botao(px, y0 + 121, pw, 19, "", true, b -> {
			comandos = !comandos();
			marcar();
		}));
		addRenderableWidget(new Estilo.Botao(px, height - 27, w, 19, "Voltar", true, b -> onClose()));
		addRenderableWidget(new Estilo.Botao(px + w + 4, height - 27, w, 19, "Mais opções", true, b -> CreateWorldScreen.openFresh(minecraft, () -> minecraft.setScreen(this))));
		addRenderableWidget(new Estilo.Botao(px + (w + 4) * 2, height - 27, w, 19, "Começar", true, b -> criar())).marcado = true;
		marcar();
	}

	private boolean comandos() {
		return comandos != null ? comandos : MODOS.get(modo).tipo() == GameType.CREATIVE;
	}

	private void marcar() {
		boolean umaVida = MODOS.get(modo).umaVida();
		for (int i = 0; i < modos.size(); i++)
			modos.get(i).marcado = i == modo;
		for (int i = 0; i < difs.size(); i++) {
			difs.get(i).marcado = umaVida ? DIFICULDADES[i] == Difficulty.HARD : DIFICULDADES[i] == dificuldade;
			difs.get(i).active = !umaVida || DIFICULDADES[i] == Difficulty.HARD;
		}
		trapacas.active = !umaVida;
		trapacas.marcado = !umaVida && comandos();
		trapacas.setMessage(Component.literal("Comandos (trapaças): " + (!umaVida && comandos() ? "ligados" : "desligados")));
	}

	private void criar() {
		Modo m = MODOS.get(modo);
		String s = nome.getValue().isBlank() ? "Minha jornada" : nome.getValue().trim();
		try {
			String pasta = FileUtil.findAvailableName(minecraft.getLevelSource().getBaseDir(), s, "");
			var dif = new LevelSettings.DifficultySettings(m.umaVida() ? Difficulty.HARD : dificuldade, m.umaVida(), false);
			// As construções do mod dependem de "gerar estruturas", por isso ficam sempre ligadas aqui.
			var opcoes = new WorldOptions(WorldOptions.parseSeed(semente.getValue()).orElse(WorldOptions.randomSeed()), true, false);
			ClienteInicio.criando = true;
			minecraft.createWorldOpenFlows().createFreshLevel(pasta, new LevelSettings(s, m.tipo(), dif, !m.umaVida() && comandos(), WorldDataConfiguration.DEFAULT), opcoes, WorldPresets::createNormalWorldDimensions, this);
		} catch (Exception e) {
			ClienteInicio.criando = false;
			ModEspiritismoMinecraftMod.LOGGER.error("Menu inicial: não foi possível criar o mundo", e);
			CreateWorldScreen.openFresh(minecraft, () -> minecraft.setScreen(this));
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		g.fill(0, 0, width, height, 0x70060C1C);
		Estilo.luzes(g, width, height, mx, my);
		Estilo.painel(g, px - 8, y0 - 8, pw + 16, 156);
		Estilo.titulo(g, font, "Criar novo mundo", px - 6, y0 - 28, 1.6F, Estilo.CLARO);
		g.text(font, "Nome", px, y0, Estilo.OURO);
		g.text(font, "Semente", px + (pw - 8) / 2 + 8, y0, Estilo.OURO);
		g.text(font, "Como você quer viver esta jornada?", px, y0 + 33, Estilo.OURO);
		int sobre = modo;
		for (int i = 0; i < modos.size(); i++)
			if (modos.get(i).isHovered())
				sobre = i;
		g.centeredText(font, MODOS.get(sobre).texto(), px + pw / 2, y0 + 70, Estilo.SUAVE);
		g.text(font, "Dificuldade", px, y0 + 85, Estilo.OURO);
		super.extractRenderState(g, mx, my, a);
	}

	@Override
	public void onClose() {
		minecraft.setScreen(anterior);
	}
}
