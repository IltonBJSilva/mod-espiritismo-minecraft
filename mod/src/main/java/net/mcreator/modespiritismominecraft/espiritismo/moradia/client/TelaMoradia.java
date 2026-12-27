package net.mcreator.modespiritismominecraft.espiritismo.moradia.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.RegistroComercio;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Imovel;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Rede;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.RegistroMoradia;

import java.util.ArrayList;
import java.util.List;

/** A imobiliária (lista, planta e preço) e a casa de quem mora (conforto, porta, aluguel, convites). Mesmo jeito da tela das lojas. */
public class TelaMoradia extends Screen {
	private static final int OURO = 0xFFF0D48A, CLARO = 0xFFF6F1E4, SUAVE = 0xFFAEB8CC, VERDE = 0xFF8FD98A, VERMELHO = 0xFFE8826B, COR = 0xFF3FA27C;
	private static final int B_VERDE = 0xFF2F6B45, B_AZUL = 0xFF2C4C7A, B_OURO = 0xFF7A5A24, B_VERM = 0xFF7A3A2C;
	private static final int[] TIPOS = {0xFFE0A060, 0xFF70B0E0, 0xFFB090E0, 0xFFF0C24E};

	private record Area(int x, int y, int w, int h, Runnable fazer) {
	}

	private boolean lar;
	private CompoundTag d;
	private int escolhido, rolagem, px, py, pw, ph, mx, my;
	private boolean certeza;
	private final List<Area> areas = new ArrayList<>();

	private TelaMoradia(Rede.Tela t) {
		super(Component.literal(t.lar() ? "Minha casa" : "Imobiliária"));
		lar = t.lar();
		d = t.dados();
	}

	public static void receber(Rede.Tela t) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.screen instanceof TelaMoradia m) {
			if (m.lar != t.lar())
				m.escolhido = m.rolagem = 0;
			m.lar = t.lar();
			m.d = t.dados();
			m.certeza = false;
		} else if (t.abrir() && mc.player != null)
			mc.setScreen(new TelaMoradia(t));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		pw = Math.min(width - 12, 440);
		ph = Math.min(height - 12, 244);
		px = (width - pw) / 2;
		py = (height - ph) / 2;
	}

	private void pedir(int acao, String outro) {
		CompoundTag f = lar ? d : ficha();
		ClientPacketDistributor.sendToServer(new Rede.Pedido(acao, f == null ? 0 : f.getLongOr("chave", 0), outro));
	}

	private CompoundTag ficha() {
		ListTag l = d.getListOrEmpty("lista");
		return l.isEmpty() ? null : l.getCompoundOrEmpty(Mth.clamp(escolhido, 0, l.size() - 1));
	}

	// ================================================================ Desenho

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
		super.extractRenderState(g, mx, my, a);
		this.mx = mx;
		this.my = my;
		areas.clear();
		g.fillGradient(px, py, px + pw, py + ph, 0xF61A2440, 0xF60C1222);
		g.fillGradient(px, py, px + pw, py + 22, 0xFF276450, 0xFF183E32);
		g.fill(px, py + 22, px + pw, py + 24, COR);
		g.outline(px, py, pw, ph, 0xFF338265);
		g.fakeItem(new ItemStack(RegistroMoradia.CHAVE.get()), px + 6, py + 3);
		g.text(font, lar ? "Minha casa" : "Imobiliária", px + 26, py + 7, 0xFFFFFFFF, true);
		int saldo = Carteira.saldo(minecraft.player);
		String s = Carteira.nome(saldo);
		int sx = px + pw - 10 - font.width(s);
		g.fakeItem(new ItemStack(RegistroComercio.VINTEM.get()), sx - 19, py + 3);
		g.text(font, s, sx, py + 7, OURO, true);
		if (lar)
			casa(g);
		else
			lista(g, saldo);
		String r = d.getStringOr("resposta", "");
		if (!r.isEmpty())
			g.text(font, corta(r, pw - 20), px + 10, py + ph - 12, OURO);
	}

	private String corta(String t, int w) {
		return font.width(t) <= w ? t : font.plainSubstrByWidth(t, w - 6) + "…";
	}

	private void lista(GuiGraphicsExtractor g, int saldo) {
		ListTag l = d.getListOrEmpty("lista");
		int x = px + 8, y = py + 46, w = pw * 52 / 100, h = 30, cabem = (ph - 64) / h;
		String[] filtros = {"Tudo", "Para morar", "Para abrir loja"};
		for (int i = 0, bx = x; i < 3; i++) {
			int k = i, bw = font.width(filtros[i]) + 12;
			botao(g, bx, py + 28, bw, 14, filtros[i], d.getIntOr("filtro", 0) == i ? 0xFF276450 : 0xFF202C4A, true, () -> {
				escolhido = rolagem = 0;
				pedir(Rede.PROCURAR, "" + k);
			});
			bx += bw + 3;
		}
		if (d.getBooleanOr("tenho", false)) {
			botao(g, px + pw - 176, py + 4, 62, 14, "Minha casa", B_AZUL, true, () -> pedir(Rede.VER, ""));
		}
		if (l.isEmpty()) {
			g.text(font, "Nenhum imóvel por aqui. Procure numa cidade grande.", x + 6, y + 20, SUAVE);
			return;
		}
		rolagem = Mth.clamp(rolagem, 0, Math.max(0, l.size() - cabem));
		escolhido = Mth.clamp(escolhido, 0, l.size() - 1);
		for (int i = rolagem; i < Math.min(l.size(), rolagem + cabem); i++) {
			CompoundTag f = l.getCompoundOrEmpty(i);
			int yy = y + (i - rolagem) * h, k = i, tipo = Mth.clamp(f.getIntOr("tipo", 0), 0, TIPOS.length - 1);
			boolean em = mx >= x && mx < x + w && my >= yy && my < yy + h - 2;
			g.fillGradient(x, yy, x + w, yy + h - 2, em ? 0xFF35486F : 0xFF25324F, em ? 0xFF24345A : 0xFF18223A);
			g.outline(x, yy, w, h - 2, i == escolhido ? COR : 0x40FFFFFF);
			g.fill(x, yy, x + 3, yy + h - 2, TIPOS[tipo]);
			String p = "" + f.getIntOr("preco", 0);
			g.text(font, corta(f.getStringOr("endereco", ""), w - 14), x + 8, yy + 5, CLARO);
			g.text(font, Imovel.Tipo.values()[tipo].nome + " · a " + f.getIntOr("dist", 0) + " m", x + 8, yy + 16, SUAVE);
			g.text(font, p, x + w - 6 - font.width(p), yy + 16, saldo >= f.getIntOr("preco", 0) ? OURO : VERMELHO, true);
			areas.add(new Area(x, yy, w, h - 2, () -> escolhido = k));
		}
		CompoundTag f = ficha();
		int dx = x + w + 6, dw = px + pw - 8 - dx, dh = ph - 64;
		painel(g, dx, y, dw, dh);
		planta(g, f, dx + 8, y + 6, dw - 16, dh - 104);
		int ty = y + dh - 94;
		for (var parte : font.split(Component.literal(f.getStringOr("endereco", "")), dw - 12)) {
			g.text(font, parte, dx + 6, ty, CLARO);
			ty += 10;
		}
		ty = y + dh - 62;
		g.text(font, "À venda: " + f.getIntOr("preco", 0), dx + 6, ty, OURO);
		g.text(font, "Aluguel: " + f.getIntOr("aluguel", 0) + " por semana", dx + 6, ty + 11, VERDE);
		int bw = (dw - 15) / 2, by = y + dh - 37;
		botao(g, dx + 5, by, bw, 15, "Comprar", B_VERDE, saldo >= f.getIntOr("preco", 0), () -> pedir(Rede.COMPRAR, ""));
		botao(g, dx + 10 + bw, by, bw, 15, "Alugar", B_OURO, saldo >= f.getIntOr("aluguel", 0), () -> pedir(Rede.ALUGAR, ""));
		botao(g, dx + 5, by + 18, dw - 10, 15, "Rota no GPS para visitar", B_AZUL, true, () -> {
			pedir(Rede.ROTA, "");
			onClose();
		});
	}

	/** Planta baixa com a entrada para baixo. */
	private void planta(GuiGraphicsExtractor g, CompoundTag f, int x, int y, int w, int h) {
		int[] c = f.getIntArray("caixas").orElse(new int[0]), p = f.getIntArray("portas").orElse(new int[0]);
		if (c.length < 4 || h < 20)
			return;
		int frente = f.getIntOr("frente", 0), a0 = 1 << 30, b0 = 1 << 30, a1 = -(1 << 30), b1 = a1;
		int[][] r = new int[c.length / 4 + p.length / 2][];
		for (int i = 0; i < r.length; i++) {
			boolean porta = i >= c.length / 4;
			int k = porta ? (i - c.length / 4) * 2 : i * 4;
			int[] u = girar(porta ? p[k] : c[k], porta ? p[k + 1] : c[k + 1], frente), v = girar(porta ? p[k] : c[k + 2], porta ? p[k + 1] : c[k + 3], frente);
			r[i] = new int[]{Math.min(u[0], v[0]), Math.min(u[1], v[1]), Math.max(u[0], v[0]) + 1, Math.max(u[1], v[1]) + 1};
			a0 = Math.min(a0, r[i][0]);
			b0 = Math.min(b0, r[i][1]);
			a1 = Math.max(a1, r[i][2]);
			b1 = Math.max(b1, r[i][3]);
		}
		int e = Math.max(2, Math.min(w / (a1 - a0 + 1), h / (b1 - b0 + 1))), ox = x + (w - (a1 - a0) * e) / 2, oy = y + (h - (b1 - b0) * e) / 2;
		for (int i = 0; i < c.length / 4; i++)
			g.fill(ox + (r[i][0] - a0) * e - 2, oy + (r[i][1] - b0) * e - 2, ox + (r[i][2] - a0) * e + 2, oy + (r[i][3] - b0) * e + 2, 0xFFE8E0CC);
		for (int i = 0; i < r.length; i++)
			g.fill(ox + (r[i][0] - a0) * e, oy + (r[i][1] - b0) * e, ox + (r[i][2] - a0) * e, oy + (r[i][3] - b0) * e, i < c.length / 4 ? 0xFF4A6488 : OURO);
		String m = f.getIntOr("area", 0) + " m²";
		g.text(font, m, ox + (r[0][0] + r[0][2] - 2 * a0) * e / 2 - font.width(m) / 2, oy + (r[0][1] + r[0][3] - 2 * b0) * e / 2 - 4, 0xFFFFFFFF, true);
	}

	/** Gira para a fachada ficar embaixo. {@code frente}: 0 sul, 1 oeste, 2 norte, 3 leste. */
	private static int[] girar(int x, int z, int frente) {
		return switch (frente) {
			case 1 -> new int[]{z, -x};
			case 2 -> new int[]{-x, -z};
			case 3 -> new int[]{-z, x};
			default -> new int[]{x, z};
		};
	}

	private void casa(GuiGraphicsExtractor g) {
		int x = px + 8, y = py + 30, w = pw / 2 - 11, h = ph - 48, x2 = x + w + 6;
		ListTag minhas = d.getListOrEmpty("minhas");
		if (minhas.size() > 1) {
			int bx = x;
			for (int i = 0; i < minhas.size(); i++) {
				CompoundTag k = minhas.getCompoundOrEmpty(i);
				long chave = k.getLongOr("chave", 0);
				String n = (i + 1) + ". " + k.getStringOr("nome", "").split(" ")[0];
				botao(g, bx, y, font.width(n) + 8, 13, n, chave == d.getLongOr("chave", 0) ? 0xFF276450 : 0xFF202C4A, true, () -> ClientPacketDistributor.sendToServer(new Rede.Pedido(Rede.VER, chave, "")));
				bx += font.width(n) + 11;
			}
			y += 16;
			h -= 16;
		}
		boolean alugado = d.getBooleanOr("alugado", false);
		painel(g, x, y, w, h);
		int ty = y + 6;
		for (var parte : font.split(Component.literal(d.getStringOr("endereco", "")), w - 12)) {
			g.text(font, parte, x + 6, ty, CLARO);
			ty += 10;
		}
		g.text(font, d.getStringOr("cidade", "") + (alugado ? " · alugado" : d.getIntOr("tipo", 0) < Imovel.Tipo.SALA.ordinal() ? " · casa própria" : " · ponto próprio"), x + 6, ty, SUAVE);
		ty += 14;
		if (d.getBooleanOr("aqui", false) && d.getIntOr("tipo", 0) < Imovel.Tipo.SALA.ordinal()) {
			int c = d.getIntOr("conforto", 0);
			g.text(font, "Conforto", x + 6, ty, SUAVE);
			g.fill(x + 56, ty, x + w - 32, ty + 8, 0xFF10182C);
			g.fill(x + 57, ty + 1, x + 57 + (w - 90) * c / 100, ty + 7, c > 60 ? VERDE : c > 30 ? OURO : VERMELHO);
			g.text(font, "" + c, x + w - 27, ty, CLARO);
			ty += 12;
			for (var parte : font.split(Component.literal(d.getStringOr("sugestao", "")), w - 12)) {
				g.text(font, parte, x + 6, ty, SUAVE);
				ty += 10;
			}
		} else
			g.text(font, d.getIntOr("tipo", 0) < 2 || !d.getBooleanOr("aqui", false) ? "A " + d.getIntOr("dist", 0) + " m daqui" : "Você está no seu ponto.", x + 6, ty, SUAVE);
		int bw = (w - 15) / 2, by = y + h - 19;
		if (!certeza)
			botao(g, x + 5, by, w - 10, 14, alugado ? "Entregar as chaves" : "Vender por " + d.getIntOr("revenda", 0), B_VERM, true, () -> certeza = true);
		else {
			botao(g, x + 5, by, bw, 14, "Sim, mudar", B_VERM, true, () -> pedir(Rede.DEVOLVER, ""));
			botao(g, x + 10 + bw, by, bw, 14, "Ficar", 0xFF202C4A, true, () -> certeza = false);
		}
		by -= 17;
		botao(g, x + 5, by, bw, 14, "Rota no GPS", B_AZUL, true, () -> pedir(Rede.ROTA, ""));
		botao(g, x + 10 + bw, by, bw, 14, "Outros imóveis", B_AZUL, true, () -> pedir(Rede.PROCURAR, ""));
		by -= 17;
		botao(g, x + 5, by, bw, 14, d.getBooleanOr("trancada", true) ? "Destrancar" : "Trancar", B_OURO, true, () -> pedir(Rede.TRANCAR, ""));
		botao(g, x + 10 + bw, by, bw, 14, "Comprar móveis", B_VERDE, true, () -> pedir(Rede.MOVEIS, ""));
		if (alugado) {
			int devido = d.getIntOr("devido", 0);
			by -= 17;
			if (devido > 0) {
				botao(g, x + 5, by, bw, 14, "Pagar " + devido, B_VERDE, Carteira.saldo(minecraft.player) >= devido, () -> pedir(Rede.ACERTO, "0"));
				botao(g, x + 10 + bw, by, bw, 14, d.getIntOr("parcelas", 0) > 0 ? "Em " + d.getIntOr("parcelas", 0) + " parcelas" : "Dividir em 4", B_OURO, d.getIntOr("parcelas", 0) == 0, () -> pedir(Rede.ACERTO, "1"));
			} else {
				botao(g, x + 5, by, bw, 14, "Adiar", B_OURO, true, () -> pedir(Rede.ACERTO, "2"));
				botao(g, x + 10 + bw, by, bw, 14, "Pedir desconto", B_OURO, true, () -> pedir(Rede.ACERTO, "3"));
			}
			g.text(font, "Aluguel " + d.getIntOr("semanal", 0) + " · vence em " + Math.max(0, d.getIntOr("vence", 0)) + " dias", x + 6, by - 11, devido > 0 ? VERMELHO : VERDE);
		} else if (d.getIntOr("tipo", 0) == Imovel.Tipo.SALA.ordinal() && d.getStringOr("loja", "").isEmpty()) {
			by -= 17;
			boolean cedida = d.getBooleanOr("cedida", false);
			botao(g, x + 5, by, w - 10, 14, cedida ? "Pedir a sala de volta" : "Ceder por " + d.getIntOr("renda", 0) + " por semana", B_OURO, true, () -> pedir(Rede.CEDER, ""));
			if (cedida)
				g.text(font, corta("Trabalha aqui: " + d.getStringOr("ocupante", ""), w - 12), x + 6, by - 11, VERDE);
		}
		w = px + pw - 8 - x2;
		if (d.getIntOr("tipo", 0) >= Imovel.Tipo.SALA.ordinal()) {
			ponto(g, x2, y, w, h);
			return;
		}
		// Visitas e chaves
		painel(g, x2, y, w, h);
		g.text(font, "Chamar para uma visita", x2 + 6, y + 6, OURO);
		ListTag amigos = d.getListOrEmpty("amigos"), jogadores = d.getListOrEmpty("jogadores");
		int yy = y + 19, fim = y + h - (jogadores.isEmpty() ? 4 : 20 + 16 * Math.min(3, jogadores.size()));
		if (amigos.isEmpty())
			for (var parte : font.split(Component.literal("Converse com os moradores na rua: quem confiar em você aceita o convite."), w - 12)) {
				g.text(font, parte, x2 + 6, yy, SUAVE);
				yy += 10;
			}
		int cabem = Math.max(1, (fim - yy) / 17);
		rolagem = Mth.clamp(rolagem, 0, Math.max(0, amigos.size() - cabem));
		for (int i = rolagem; i < Math.min(amigos.size(), rolagem + cabem); i++) {
			CompoundTag k = amigos.getCompoundOrEmpty(i);
			g.text(font, corta(k.getStringOr("nome", ""), w - 72), x2 + 6, yy + 3, CLARO);
			botao(g, x2 + w - 60, yy, 54, 14, "Convidar", B_VERDE, d.getBooleanOr("aqui", false), () -> pedir(Rede.CONVIDAR, k.getStringOr("id", "0")));
			yy += 17;
		}
		if (jogadores.isEmpty())
			return;
		yy = fim + 2;
		g.text(font, "Entram sem bater", x2 + 6, yy, OURO);
		yy += 12;
		for (int i = 0; i < Math.min(3, jogadores.size()); i++) {
			CompoundTag k = jogadores.getCompoundOrEmpty(i);
			boolean entra = k.getBooleanOr("entra", false);
			g.text(font, corta(k.getStringOr("nome", ""), w - 72), x2 + 6, yy + 3, entra ? VERDE : SUAVE);
			botao(g, x2 + w - 60, yy, 54, 14, entra ? "Tirar" : "Dar chave", entra ? B_VERM : B_AZUL, true, () -> pedir(Rede.CHAVE_AMIGO, k.getStringOr("id", "")));
			yy += 16;
		}
	}

	/** Num ponto comercial, a coluna da direita leva à loja. */
	private void ponto(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		painel(g, x, y, w, h);
		String nome = d.getStringOr("loja", "");
		g.pose().pushMatrix();
		g.pose().translate(x + w / 2F, y + 40);
		g.pose().scale(3, 3);
		g.fakeItem(new ItemStack(RegistroComercio.CAIXA_REGISTRADORA.get()), -8, -8);
		g.pose().popMatrix();
		int ty = y + 74;
		String t = nome.isEmpty() ? "Este ponto está vazio" : corta(nome, w - 12);
		g.text(font, t, x + (w - font.width(t)) / 2, ty, OURO);
		ty += 14;
		for (var parte : font.split(Component.literal(nome.isEmpty() ? "Escolha o ramo, dê um nome, encha as prateleiras e abra as portas para o bairro." : "Estoque, preços, equipe e livro-caixa ficam na tela da loja."), w - 16)) {
			g.text(font, parte, x + (w - font.width(parte)) / 2, ty, SUAVE);
			ty += 10;
		}
		botao(g, x + 8, y + h - 26, w - 16, 18, nome.isEmpty() ? "Abrir uma loja aqui" : "Cuidar da loja", B_VERDE, !d.getBooleanOr("cedida", false), () -> pedir(Rede.LOJA, ""));
	}

	private void painel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		g.fillGradient(x, y, x + w, y + h, 0xFF2A3A5E, 0xFF141D34);
		g.outline(x, y, w, h, 0x50FFFFFF);
	}

	private void botao(GuiGraphicsExtractor g, int x, int y, int w, int h, String texto, int cor, boolean ligado, Runnable fazer) {
		boolean em = ligado && mx >= x && mx < x + w && my >= y && my < y + h;
		g.fill(x, y, x + w, y + h, !ligado ? 0xFF262C3A : em ? clara(cor) : cor);
		g.outline(x, y, w, h, em ? 0xFFFFFFFF : 0x50FFFFFF);
		String t = corta(texto, w - 2);
		g.text(font, t, x + (w - font.width(t)) / 2, y + (h - 8) / 2 + 1, ligado ? 0xFFFFFFFF : 0xFF7A8294);
		if (ligado)
			areas.add(new Area(x, y, w, h, fazer));
	}

	private static int clara(int c) {
		return 0xFF000000 | Math.min(255, (c >> 16 & 255) * 4 / 3) << 16 | Math.min(255, (c >> 8 & 255) * 4 / 3) << 8 | Math.min(255, (c & 255) * 4 / 3);
	}

	// ================================================================ Entrada

	@Override
	public boolean mouseClicked(MouseButtonEvent e, boolean duplo) {
		for (Area a : areas)
			if (e.x() >= a.x && e.x() < a.x + a.w && e.y() >= a.y && e.y() < a.y + a.h) {
				minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.2F, 0.4F));
				a.fazer.run();
				return true;
			}
		return super.mouseClicked(e, duplo);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double dx, double dy) {
		rolagem -= (int) Math.signum(dy);
		return true;
	}

	@Override
	public boolean keyPressed(net.minecraft.client.input.KeyEvent e) {
		if (minecraft.options.keyInventory.matches(e)) {
			onClose();
			return true;
		}
		return super.keyPressed(e);
	}
}
