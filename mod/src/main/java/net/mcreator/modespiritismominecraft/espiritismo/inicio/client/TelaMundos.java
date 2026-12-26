package net.mcreator.modespiritismominecraft.espiritismo.inicio.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.level.storage.LevelSummary;

import com.google.common.hash.Hashing;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Mundos em cartões. Só a aparência é do mod: abrir, editar, refazer e apagar passam pela lista do próprio jogo
 * ({@link WorldSelectionList}), com os mesmos avisos e confirmações.
 */
public class TelaMundos extends Screen {
	private static final Identifier SEM_FOTO = Identifier.withDefaultNamespace("textures/misc/unknown_server.png");
	private static final int CARTAO = 60, VAO = 6, TOPO = 48, BASE = 34;

	private final Screen anterior;
	private WorldSelectionList lista;
	private CompletableFuture<List<LevelSummary>> busca;
	private boolean vazio;
	private EditBox procura;
	private String escolhido = "";
	private double rolagem;
	private final List<Button> doMundo = new ArrayList<>();
	private Button entrar;

	public TelaMundos(Screen anterior) {
		super(Component.literal("Meus mundos"));
		this.anterior = anterior;
	}

	/** Mundos salvos, do mais recente para o mais antigo. */
	static CompletableFuture<List<LevelSummary>> mundos(Minecraft mc) {
		try {
			return mc.getLevelSource().loadLevelSummaries(mc.getLevelSource().findLevelCandidates()).thenApply(l -> l.stream().sorted().toList()).exceptionally(e -> {
				ModEspiritismoMinecraftMod.LOGGER.warn("Menu inicial: não foi possível ler os mundos: {}", e.toString());
				return List.of();
			});
		} catch (Exception e) {
			ModEspiritismoMinecraftMod.LOGGER.warn("Menu inicial: não foi possível listar os mundos: {}", e.toString());
			return CompletableFuture.completedFuture(List.of());
		}
	}

	@Override
	protected void init() {
		// A cada volta a esta tela (depois de editar ou apagar) a pasta é lida de novo.
		fechar();
		vazio = false;
		busca = mundos(minecraft);
		procura = addRenderableWidget(new EditBox(font, width - 172, 16, 160, 18, procura, Component.literal("Procurar mundo")));
		procura.setHint(Component.literal("Procurar mundo..."));
		procura.setResponder(s -> rolagem = 0);
		doMundo.clear();
		int w = Math.min(width - 24, 460), x = (width - w) / 2, y = height - 27, n = 6, bw = (w - (n - 1) * 4) / n;
		entrar = acao(x, y, bw, "Entrar", WorldSelectionList.WorldListEntry::joinWorld);
		addRenderableWidget(new Estilo.Botao(x + (bw + 4), y, bw, 19, "Novo", true, b -> minecraft.setScreen(new TelaCriarMundo(this))));
		acao(x + (bw + 4) * 2, y, bw, "Editar", WorldSelectionList.WorldListEntry::editWorld);
		acao(x + (bw + 4) * 3, y, bw, "Refazer", WorldSelectionList.WorldListEntry::recreateWorld);
		acao(x + (bw + 4) * 4, y, bw, "Apagar", WorldSelectionList.WorldListEntry::deleteWorld);
		addRenderableWidget(new Estilo.Botao(x + (bw + 4) * 5, y, bw, 19, "Voltar", true, b -> onClose()));
		botoes();
	}

	private Button acao(int x, int y, int w, String s, Consumer<WorldSelectionList.WorldListEntry> f) {
		Button b = addRenderableWidget(new Estilo.Botao(x, y, w, 19, s, true, q -> {
			var e = entrada();
			if (e != null)
				f.accept(e);
		}));
		doMundo.add(b);
		return b;
	}

	private void botoes() {
		var e = entrada();
		LevelSummary m = e == null ? null : e.getLevelSummary();
		boolean[] pode = m == null ? new boolean[4] : new boolean[]{m.primaryActionActive(), m.canEdit(), m.canRecreate(), m.canDelete()};
		for (int i = 0; i < 4; i++)
			doMundo.get(i).active = pode[i];
	}

	@Override
	public void tick() {
		if (lista == null && busca != null && busca.isDone()) {
			vazio = busca.getNow(List.of()).isEmpty();
			busca = null;
			// Com a pasta vazia a lista do jogo abriria sozinha a tela de criação; aqui mostramos um convite.
			if (!vazio)
				lista = new WorldSelectionList.Builder(minecraft, this).width(300).height(100).filter("").build();
		}
		botoes();
	}

	private List<WorldSelectionList.WorldListEntry> entradas() {
		List<WorldSelectionList.WorldListEntry> r = new ArrayList<>();
		if (lista != null) {
			String f = procura.getValue().toLowerCase(Locale.ROOT).trim();
			for (var e : lista.children())
				if (e instanceof WorldSelectionList.WorldListEntry w && (w.getLevelName() + " " + w.getLevelSummary().getLevelId()).toLowerCase(Locale.ROOT).contains(f))
					r.add(w);
		}
		return r;
	}

	private WorldSelectionList.WorldListEntry entrada() {
		var l = entradas();
		for (var e : l)
			if (e.getLevelSummary().getLevelId().equals(escolhido))
				return e;
		if (l.isEmpty())
			return null;
		escolhido = l.getFirst().getLevelSummary().getLevelId();
		return l.getFirst();
	}

	// ================================================================ Grade

	private int colunas() {
		return Math.clamp((width - 24 + VAO) / 206, 1, 4);
	}

	private int largura() {
		return Math.min(230, (width - 24 - (colunas() - 1) * VAO) / colunas());
	}

	private int esquerda() {
		return (width - colunas() * largura() - (colunas() - 1) * VAO) / 2;
	}

	private int maximo(int n) {
		return Math.max(0, (n + colunas() - 1) / colunas() * (CARTAO + VAO) - VAO - (height - TOPO - BASE));
	}

	private int sob(double mx, double my, int n) {
		if (my < TOPO || my >= height - BASE)
			return -1;
		double u = mx - esquerda(), v = my - TOPO + rolagem;
		int c = (int) Math.floor(u / (largura() + VAO)), l = (int) (v / (CARTAO + VAO)), i = l * colunas() + c;
		return c < 0 || c >= colunas() || u % (largura() + VAO) >= largura() || v % (CARTAO + VAO) >= CARTAO || i >= n ? -1 : i;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		if (super.mouseClicked(e, duplo))
			return true;
		var l = entradas();
		int i = sob(e.x(), e.y(), l.size());
		if (i < 0)
			return false;
		String id = l.get(i).getLevelSummary().getLevelId();
		minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1F));
		// Na foto (como na lista do jogo) um clique já entra; no resto do cartão, dois.
		boolean foto = e.x() < esquerda() + i % colunas() * (largura() + VAO) + CARTAO;
		boolean entra = foto || duplo && id.equals(escolhido);
		escolhido = id;
		botoes();
		if (entra)
			l.get(i).joinWorld();
		return true;
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double dx, double dy) {
		rolagem = Math.clamp(rolagem - dy * 26, 0, maximo(entradas().size()));
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		if (e.isConfirmation() && !(getFocused() instanceof Button) && entrar.active) {
			entrar.onPress(e);
			return true;
		}
		return super.keyPressed(e);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		// A lista do jogo carrega os mundos ao ser desenhada; fica fora da tela.
		if (lista != null) {
			lista.setPosition(-4000, 0);
			lista.extractRenderState(g, -1, -1, a);
		}
		g.fill(0, 0, width, height, 0x70060C1C);
		Estilo.luzes(g, width, height, mx, my);
		Estilo.titulo(g, font, "Meus mundos", 14, 14, 2, Estilo.CLARO);
		var l = entradas();
		rolagem = Math.clamp(rolagem, 0, maximo(l.size()));
		if (l.isEmpty()) {
			String s = vazio ? "Nenhum mundo ainda. Clique em Novo para começar a sua jornada." : lista == null || lista.children().stream().noneMatch(e -> e instanceof WorldSelectionList.WorldListEntry) ? "Lendo os mundos..." : "Nenhum mundo com esse nome.";
			g.centeredText(font, s, width / 2, height / 2 - 10, Estilo.CLARO);
		}
		int foco = sob(mx, my, l.size());
		g.enableScissor(0, TOPO, width, height - BASE);
		for (int i = 0; i < l.size(); i++) {
			int x = esquerda() + i % colunas() * (largura() + VAO), y = TOPO + i / colunas() * (CARTAO + VAO) - (int) rolagem;
			if (y > height || y + CARTAO < 0)
				continue;
			cartao(g, l.get(i).getLevelSummary(), x, y, largura(), i == foco, i == foco && mx < x + CARTAO);
		}
		g.disableScissor();
		int max = maximo(l.size());
		if (max > 0) {
			int h = height - TOPO - BASE, b = Math.max(14, h * h / (h + max)), y = TOPO + (int) ((h - b) * rolagem / max);
			g.fill(width - 6, TOPO, width - 4, TOPO + h, 0x40FFFFFF);
			g.fill(width - 6, y, width - 4, y + b, Estilo.OURO);
		}
		super.extractRenderState(g, mx, my, a);
	}

	private void cartao(GuiGraphicsExtractor g, LevelSummary m, int x, int y, int w, boolean foco, boolean naFoto) {
		boolean sel = m.getLevelId().equals(escolhido);
		Estilo.painel(g, x, y, w, CARTAO);
		if (foco || sel)
			g.fillGradient(x, y, x + w, y + CARTAO, sel ? 0x60C79A45 : 0x305A7FB8, 0x205A7FB8);
		if (sel || foco)
			g.outline(x, y, w, CARTAO, sel ? Estilo.OURO : Estilo.SUAVE);
		int lado = CARTAO - 8;
		Estilo.imagem(g, foto(m), x + 4, y + 4, lado);
		if (naFoto) {
			g.fill(x + 4, y + 4, x + 4 + lado, y + 4 + lado, 0x90060C1C);
			g.centeredText(font, "Entrar", x + 4 + lado / 2, y + 4 + lado / 2 - 4, Estilo.OURO);
		}
		int tx = x + CARTAO + 3, tw = w - CARTAO - 8;
		linha(g, m.getLevelName(), tx, y + 7, tw, Estilo.CLARO);
		linha(g, m.isDisabled() ? m.getInfo().getString() : modo(m), tx, y + 20, tw, m.isDisabled() ? 0xFFFF9A8A : m.isHardcore() ? 0xFFFFB07A : Estilo.AZUL);
		linha(g, quando(m.getLastPlayed()), tx, y + 32, tw, Estilo.SUAVE);
		linha(g, m.getWorldVersionName().getString(), tx, y + 44, tw, 0xFF8995AE);
	}

	private void linha(GuiGraphicsExtractor g, String s, int x, int y, int w, int cor) {
		g.text(font, font.width(s) > w ? font.plainSubstrByWidth(s, w - 6) + "…" : s, x, y, cor);
	}

	private static String modo(LevelSummary m) {
		return m.isHardcore() ? "Grande prova" : m.getGameMode().getLongDisplayName().getString();
	}

	static String quando(long t) {
		if (t <= 0)
			return "Nunca jogado";
		long min = (Util.getEpochMillis() - t) / 60000;
		if (min < 2)
			return "Jogado agora há pouco";
		if (min < 60)
			return "Jogado há " + min + " minutos";
		if (min < 60 * 24)
			return "Jogado há " + min / 60 + (min < 120 ? " hora" : " horas");
		long d = min / 1440;
		return d < 30 ? "Jogado há " + d + (d == 1 ? " dia" : " dias") : "Jogado em " + new java.text.SimpleDateFormat("dd/MM/yyyy").format(new java.util.Date(t));
	}

	/** Mesmo endereço que a lista do jogo usa para a foto de cada mundo (ela é quem carrega). */
	private static Identifier foto(LevelSummary m) {
		String id = m.getLevelId();
		return m.getIcon() != null && Files.isRegularFile(m.getIcon())
				? Identifier.withDefaultNamespace("worlds/" + Util.sanitizeName(id, Identifier::validPathChar) + "/" + Hashing.sha1().hashUnencodedChars(id) + "/icon")
				: SEM_FOTO;
	}

	private void fechar() {
		if (lista != null)
			lista.children().forEach(WorldSelectionList.Entry::close);
		lista = null;
	}

	@Override
	public void removed() {
		fechar();
	}

	@Override
	public void onClose() {
		minecraft.setScreen(anterior);
	}
}
