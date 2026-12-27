package net.mcreator.modespiritismominecraft.espiritismo.gps.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

import net.mcreator.modespiritismominecraft.espiritismo.gps.Ruas;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Tipo;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Mapa;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * GPS da Terra: mapa das cidades com ruas, prédios e estradas, busca por nome, filtro por assunto e lista por distância. Clicar
 * num lugar traça a rota pelas ruas; clicar num ponto qualquer do mapa também serve de destino.
 */
public class TelaGps extends Screen {
	private static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4, SUAVE = 0xFFAEB8CC, TINTA = 0xFF33302A;
	private static final int LINHA = 24;

	private record Lugar(String nome, String onde, String chave, int x, int z, Tipo tipo, boolean discreto) {
	}

	private final List<Lugar> todos = new ArrayList<>();
	private List<Lugar> lista = new ArrayList<>();
	private static String busca = "";
	private static Tipo filtro;
	private int px, py, pw, ph, mx, my, mw, mh, lx, lw, ly, lh, rolagem;
	private double escala = 0.5, cx, cz;
	private boolean arrastou, noMapa, centrado;

	private TelaGps(List<Mapa.Ponto> conhecidos) {
		super(Component.literal("GPS da Terra"));
		if (ClienteGps.ruas != null)
			for (Malha.Cidade c : ClienteGps.ruas.cidades) {
				por(c.nome(), c.metropole() ? "metrópole" : "cidade", c.x(), c.z(), Tipo.CIDADES, false);
				Urbanismo u = Urbanismo.de(c);
				for (Urbanismo.Lote l : u.lotes) {
					Tipo t = Tipo.de(l.modelo());
					if (t == null)
						continue;
					int fx = l.frente().getStepX(), fz = l.frente().getStepZ();
					int x = l.u() + l.a() / 2 + fx * (l.a() / 2 + 1), z = l.v() + l.b() / 2 + fz * (l.b() / 2 + 1);
					boolean vertical = fx != 0;
					int k = Math.round((vertical ? x : z) / (float) Urbanismo.QUADRA);
					por(Tipo.nome(l.modelo()), u.nomeDaRua(vertical, k) + " · " + c.nome(), u.mundoX(x), u.mundoZ(z), t,
							l.modelo() == Modelo.SOBRADO_LOJA || l.modelo() == Modelo.PRACINHA || l.modelo() == Modelo.HORTA);
				}
			}
		net.mcreator.modespiritismominecraft.espiritismo.viagem.Metro.noGps.forEach(m -> por("Metrô: " + m.nome(), "estação · " + m.cidade(), m.x(), m.z(), Tipo.TRANSPORTE, false));
		for (Mapa.Ponto p : conhecidos)
			if (todos.stream().noneMatch(l -> l.tipo == Tipo.CIDADES && p.nome().startsWith(l.nome)))
				por(p.nome(), "lugar conhecido", p.bloco().getX(), p.bloco().getZ(), Tipo.CONHECIDOS, false);
	}

	private void por(String nome, String onde, int x, int z, Tipo t, boolean discreto) {
		todos.add(new Lugar(nome, onde, simples(nome + " " + onde + " " + t.nome), x, z, t, discreto));
	}

	public static void abrir(List<Mapa.Ponto> conhecidos) {
		Minecraft.getInstance().setScreen(new TelaGps(conhecidos));
	}

	/** Para as gravações: procura {@code texto} na tela aberta; null vai ao segundo resultado da busca feita. */
	public static void demonstrar(String texto) {
		if (!(Minecraft.getInstance().screen instanceof TelaGps t))
			return;
		if (texto != null) {
			busca = texto;
			t.escala = 0.3;
			t.rebuildWidgets();
		} else if (!t.lista.isEmpty()) {
			Lugar l = t.lista.get(Math.min(1, t.lista.size() - 1));
			busca = "";
			t.ir(l.nome, l.x, l.z);
		}
	}

	private static String simples(String s) {
		return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
	}

	@Override
	protected void init() {
		pw = Math.min(width - 12, 680);
		ph = Math.min(height - 12, 390);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
		lw = Mth.clamp(pw / 3, 140, 200);
		lx = px + 8;
		mx = lx + lw + 8;
		my = py + 24;
		mw = px + pw - 8 - mx;
		mh = ph - 44;
		if (!centrado && minecraft.player != null) {
			cx = minecraft.player.getX();
			cz = minecraft.player.getZ();
			centrado = true;
			// Longe de tudo, abre mostrando a cidade mais próxima junto.
			if (ClienteGps.ruas != null)
				ClienteGps.ruas.cidades.stream().min(Comparator.comparingDouble(c -> c.distancia(cx, cz))).ifPresent(c -> {
				double d = c.distancia(cx, cz) - c.raio();
				if (d > 0) {
					escala = Mth.clamp(Math.min(mw, mh) / 2.0 / (d + 2.2 * c.raio()), 0.03, 0.5);
					cx = (cx + c.x()) / 2;
					cz = (cz + c.z()) / 2;
				}
			});
		}
		EditBox caixa = new EditBox(font, lx, my, lw, 16, Component.literal("Buscar"));
		caixa.setHint(Component.literal("Buscar: hospital, rua, cidade…").withColor(0x8892A6));
		caixa.setMaxLength(40);
		caixa.setValue(busca);
		caixa.setResponder(s -> {
			busca = s;
			filtrar();
		});
		addRenderableWidget(caixa);
		ly = my + 20 + (Tipo.values().length + 1) / 2 * 13 + 3;
		lh = my + mh - ly;
		int bx = px + pw - 8;
		bx -= 92;
		addRenderableWidget(Button.builder(Component.literal(ClienteGps.ligado() ? "Minimapa: sim" : "Minimapa: não"), b -> {
			ClienteGps.alternar();
			b.setMessage(Component.literal(ClienteGps.ligado() ? "Minimapa: sim" : "Minimapa: não"));
		}).bounds(bx, py + 5, 92, 16).build());
		bx -= 66;
		addRenderableWidget(Button.builder(Component.literal("Onde estou"), b -> {
			cx = minecraft.player.getX();
			cz = minecraft.player.getZ();
			escala = 0.6;
		}).bounds(bx, py + 5, 62, 16).build());
		if (ClienteGps.rota != null) {
			bx -= 70;
			addRenderableWidget(Button.builder(Component.literal("Parar rota"), b -> {
				ClienteGps.parar();
				onClose();
			}).bounds(bx, py + 5, 66, 16).build());
		}
		filtrar();
	}

	private double distancia(Lugar l) {
		return Math.hypot(l.x - minecraft.player.getX(), l.z - minecraft.player.getZ());
	}

	private void filtrar() {
		String[] termos = simples(busca).trim().split("\\s+");
		lista = todos.stream().filter(l -> (filtro == null || l.tipo == filtro) && (!l.discreto || filtro != null || !busca.isBlank())).filter(l -> {
			for (String t : termos)
				if (!l.chave.contains(t))
					return false;
			return true;
		}).sorted(Comparator.comparingDouble(this::distancia)).limit(200).toList();
		rolagem = 0;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int a, int b, float t) {
		super.extractBackground(g, a, b, t);
		g.fillGradient(px, py, px + pw, py + ph, 0xF0182542, 0xF80C1428);
		g.outline(px, py, pw, ph, 0xA0F0D48A);
	}

	private int telaX(double x) {
		return mx + mw / 2 + (int) Math.round((x - cx) * escala);
	}

	private int telaZ(double z) {
		return my + mh / 2 + (int) Math.round((z - cz) * escala);
	}

	private boolean dentroDoMapa(double x, double y) {
		return x >= mx && x < mx + mw && y >= my && y < my + mh;
	}

	private int chipX(int i) {
		return lx + i % 2 * (lw / 2 + 1);
	}

	private int chipY(int i) {
		return my + 20 + i / 2 * 13;
	}

	private Tipo chip(double x, double y) {
		for (Tipo t : Tipo.values()) {
			int i = t.ordinal();
			if (x >= chipX(i) && x < chipX(i) + lw / 2 - 1 && y >= chipY(i) && y < chipY(i) + 12)
				return t;
		}
		return null;
	}

	/** Lugar sob o mouse: na lista ou no mapa (o mais perto do ponto). */
	private Lugar sob(double x, double y) {
		if (x >= lx && x < lx + lw && y >= ly && y < ly + lh) {
			int i = (int) (y - ly + rolagem) / LINHA;
			return i < lista.size() ? lista.get(i) : null;
		}
		if (!dentroDoMapa(x, y))
			return null;
		Lugar r = null;
		double melhor = Math.max(6, 10 * escala);
		for (Lugar l : lista) {
			double d = Math.hypot(telaX(l.x) - x, telaZ(l.z) - y);
			if (d < melhor) {
				melhor = d;
				r = l;
			}
		}
		return r;
	}

	private String curto(String s, int w) {
		return font.width(s) <= w ? s : font.plainSubstrByWidth(s, w - font.width("…")) + "…";
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int a, int b, float t) {
		var j = minecraft.player;
		if (j == null)
			return;
		if (ClienteGps.ruas == null) {
			g.text(font, "Procurando as ruas. Feche e abra de novo em alguns segundos.", px + 10, py + ph / 2, CLARO);
			super.extractRenderState(g, a, b, t);
			return;
		}
		g.text(font, title, px + 10, py + 9, OURO);
		Lugar foco = sob(a, b);
		mapa(g, foco);
		// Assuntos
		Tipo sobre = chip(a, b);
		for (Tipo k : Tipo.values()) {
			int x = chipX(k.ordinal()), y = chipY(k.ordinal()), w = lw / 2 - 1;
			g.fill(x, y, x + w, y + 12, k == filtro ? 0xFF2F4672 : k == sobre ? 0xFF24365A : 0xC0141E36);
			g.fill(x + 2, y + 3, x + 8, y + 9, k.cor);
			g.text(font, curto(k.nome, w - 12), x + 11, y + 2, k == filtro ? OURO : CLARO, false);
		}
		// Lista
		rolagem = Mth.clamp(rolagem, 0, Math.max(0, lista.size() * LINHA - lh));
		g.enableScissor(lx, ly, lx + lw, ly + lh);
		for (int i = rolagem / LINHA; i < lista.size() && i * LINHA - rolagem < lh; i++) {
			Lugar l = lista.get(i);
			int y = ly + i * LINHA - rolagem;
			g.fill(lx, y, lx + lw, y + LINHA - 2, l == foco ? 0xFF2A3C60 : 0xC0141E36);
			g.fill(lx, y, lx + 3, y + LINHA - 2, l.tipo.cor);
			String d = ClienteGps.metros(distancia(l));
			g.text(font, d, lx + lw - font.width(d) - 4, y + 2, OURO, false);
			g.text(font, curto(l.nome, lw - 16 - font.width(d)), lx + 7, y + 2, CLARO, false);
			g.text(font, curto(l.onde, lw - 12), lx + 7, y + 12, SUAVE, false);
		}
		g.disableScissor();
		if (lista.isEmpty())
			g.text(font, "Nada encontrado por aqui.", lx + 4, ly + 6, SUAVE);
		String pe = ClienteGps.rota != null ? "Rota: " + ClienteGps.destino() + ", " + ClienteGps.metros(ClienteGps.rota.falta(ClienteGps.rota.onde(j.getX(), j.getZ())))
				: "Clique num lugar para traçar a rota. Arraste para mover; use a roda para aproximar.";
		g.text(font, curto(pe, pw - 18), px + 10, py + ph - 14, SUAVE);
		super.extractRenderState(g, a, b, t);
	}

	private void mapa(GuiGraphicsExtractor g, Lugar foco) {
		var j = minecraft.player;
		g.enableScissor(mx, my, mx + mw, my + mh);
		g.fill(mx, my, mx + mw, my + mh, ClienteGps.CHAO);
		double rx = mw / 2.0 / escala, rz = mh / 2.0 / escala;
		g.pose().pushMatrix();
		g.pose().translate(mx + mw / 2, my + mh / 2);
		ClienteGps.mundo(g, cx, cz, escala, rx, rz, filtro);
		ClienteGps.desenharRota(g, cx, cz, escala, rx, rz, j.getX(), j.getZ());
		g.pose().popMatrix();
		List<int[]> usados = new ArrayList<>();
		for (Malha.Cidade c : ClienteGps.ruas.cidades)
			if (escala < 0.35)
				texto(g, c.nome(), telaX(c.x()), escala < 0.11 ? telaZ(c.z()) - 4 : telaZ(c.z() - c.raio() - 24) - 4, usados);
		if (escala >= 0.45) { // nomes das ruas que passam pelo meio da vista
			List<String> ditos = new ArrayList<>();
			for (Ruas.Via v : ClienteGps.ruas.vias) {
				double x = (v.x[0] + v.x[v.x.length - 1]) / 2, z = (v.z[0] + v.z[v.z.length - 1]) / 2;
				if (v.estrada || Math.abs(x - cx) > rx - 30 || Math.abs(z - cz) > rz - 12 || ditos.contains(v.nome))
					continue;
				if (texto(g, v.nome, telaX(x), telaZ(z) - 4, usados))
					ditos.add(v.nome);
			}
		}
		// Alfinetes: só com busca ou assunto escolhido, para não cobrir o mapa.
		if (filtro != null || !busca.isBlank())
			for (int i = Math.min(lista.size(), 60) - 1; i >= 0; i--) {
				Lugar l = lista.get(i);
				if (l != foco && dentroDoMapa(telaX(l.x), telaZ(l.z)))
					ClienteGps.alfinete(g, telaX(l.x), telaZ(l.z), l.tipo.cor);
			}
		var o = net.mcreator.modespiritismominecraft.espiritismo.Objetivo.get(j);
		if (o != null)
			ClienteGps.alfinete(g, telaX(o.getX()), telaZ(o.getZ()), 0xFFE0382E);
		if (foco != null) {
			int x = telaX(foco.x), z = telaZ(foco.z);
			ClienteGps.alfinete(g, x, z, foco.tipo.cor);
			int w = Math.max(font.width(foco.nome), font.width(foco.onde)) + 8, tx = Mth.clamp(x - w / 2, mx + 2, Math.max(mx + 2, mx + mw - w - 2)), ty = z - 38 < my ? z + 4 : z - 38;
			if (dentroDoMapa(x, z)) {
				g.fill(tx, ty, tx + w, ty + 24, 0xF0182542);
				g.outline(tx, ty, w, 24, 0xA0F0D48A);
				g.text(font, foco.nome, tx + 4, ty + 3, OURO, false);
				g.text(font, foco.onde, tx + 4, ty + 13, CLARO, false);
			}
		}
		g.pose().pushMatrix();
		g.pose().translate(telaX(j.getX()), telaZ(j.getZ()));
		g.pose().rotate((float) Math.toRadians(j.getYRot() + 180));
		ClienteGps.seta(g);
		g.pose().popMatrix();
		// Régua e norte.
		double passo = 32;
		while (passo * escala < 40)
			passo *= 2;
		int w = (int) Math.round(passo * escala), ex = mx + 8, ey = my + mh - 10;
		g.fill(ex - 3, ey - 5, ex + w + 8 + font.width((int) passo + " m"), ey + 7, 0xB0FFFFFF);
		g.fill(ex, ey, ex + w, ey + 2, TINTA);
		g.text(font, (int) passo + " m", ex + w + 4, ey - 3, TINTA, false);
		g.fill(mx + mw - 18, my + 5, mx + mw - 5, my + 18, 0xD0182542);
		g.text(font, "N", mx + mw - 14, my + 8, OURO, false);
		g.disableScissor();
		g.outline(mx - 1, my - 1, mw + 2, mh + 2, 0x80F0D48A);
	}

	private boolean texto(GuiGraphicsExtractor g, String s, int x, int y, List<int[]> usados) {
		int w = font.width(s), e = x - w / 2;
		for (int[] u : usados)
			if (e < u[0] + u[2] && e + w > u[0] && y < u[1] + 11 && y + 11 > u[1])
				return false;
		usados.add(new int[]{e, y, w});
		g.fill(e - 2, y - 1, e + w + 2, y + 9, 0xC8FFFFFF);
		g.text(font, s, e, y, TINTA, false);
		return true;
	}

	// ================================================================ Mouse

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		arrastou = false;
		noMapa = dentroDoMapa(e.x(), e.y());
		if (super.mouseClicked(e, duplo))
			return true;
		Tipo t = chip(e.x(), e.y());
		if (t != null) {
			filtro = t == filtro ? null : t;
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1F));
			filtrar();
			return true;
		}
		setFocused(null);
		return true;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
		if (!noMapa)
			return super.mouseDragged(e, dx, dy);
		arrastou |= Math.abs(dx) + Math.abs(dy) > 0.5;
		cx -= dx / escala;
		cz -= dy / escala;
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent e) {
		boolean mapa = noMapa && dentroDoMapa(e.x(), e.y());
		noMapa = false;
		Lugar l = arrastou ? null : sob(e.x(), e.y());
		if (l != null)
			ir(l.nome, l.x, l.z);
		else if (mapa && !arrastou)
			ir("Ponto no mapa", (int) Math.floor(cx + (e.x() - mx - mw / 2.0) / escala), (int) Math.floor(cz + (e.y() - my - mh / 2.0) / escala));
		else
			return super.mouseReleased(e);
		return true;
	}

	private void ir(String nome, int x, int z) {
		minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1F));
		ClienteGps.ir(nome, x, z);
		onClose();
	}

	@Override
	public boolean mouseScrolled(double x, double y, double dx, double dy) {
		if (!dentroDoMapa(x, y))
			rolagem = Mth.clamp(rolagem - (int) (dy * LINHA), 0, Math.max(0, lista.size() * LINHA - lh));
		else {
			double wx = cx + (x - mx - mw / 2.0) / escala, wz = cz + (y - my - mh / 2.0) / escala;
			escala = Mth.clamp(escala * Math.pow(1.25, dy), 0.02, 3);
			cx = wx - (x - mx - mw / 2.0) / escala;
			cz = wz - (y - my - mh / 2.0) / escala;
		}
		return true;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
