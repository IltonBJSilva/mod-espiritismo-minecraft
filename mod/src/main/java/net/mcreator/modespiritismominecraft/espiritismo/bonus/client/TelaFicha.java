package net.mcreator.modespiritismominecraft.espiritismo.bonus.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.espiritismo.bonus.Bonus;
import net.mcreator.modespiritismominecraft.espiritismo.bonus.LarNaColonia.Enfeite;
import net.mcreator.modespiritismominecraft.espiritismo.bonus.PacotesBonus;
import net.mcreator.modespiritismominecraft.espiritismo.bonus.Tarefa;
import net.mcreator.modespiritismominecraft.espiritismo.bonus.Usos;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Horas;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.client.TelaAparelho;

/** O quadro de serviço: escolher onde ajudar, ver a própria ficha e fazer pedidos com os bônus-hora. */
public class TelaFicha extends TelaAparelho {
	private static final int SERVIR = 0, FICHA = 1, PEDIDOS = 2, CASA = 3, CARTA = 4, INTERCEDER = 5;
	private static final String[] ABAS = {"Servir", "Minha ficha", "Pedidos"};
	private int aba, escolha, rolagem;
	private boolean insiste;
	private EditBox caixa;
	private String carta = "";

	TelaFicha(CompoundTag d) {
		super("Ficha de serviço", d, 0xE8C070);
		avisar(d.getStringOr("aviso", ""));
	}

	void atualizar(CompoundTag novo) {
		d = novo;
		String a = novo.getStringOr("aviso", "");
		insiste = a.contains("mesmo assim");
		if (a.startsWith("✔") && aba == CARTA)
			carta = "";
		avisar(a);
		if (a.startsWith("✔") && aba > CASA)
			trocar(PEDIDOS);
	}

	/** Para as gravações. */
	public void mostrar(int aba) {
		trocar(aba);
	}

	public void escrever(String s) {
		carta = s;
		if (caixa != null)
			caixa.setValue(s);
	}

	public void enviar(int acao, String texto, int n) {
		TurnoCliente.pedir(acao, texto, n);
	}

	private void trocar(int n) {
		aba = n;
		escolha = rolagem = 0;
		rebuildWidgets();
	}

	private int saldo() {
		return d.getIntOr("saldo", 0);
	}

	@Override
	protected String cabeca() {
		int s = saldo();
		return s + " bônus-hora";
	}

	@Override
	protected void init() {
		super.init();
		caixa = null;
		if (aba == CARTA && d.getListOrEmpty("pessoas").size() > 0) {
			caixa = new EditBox(font, px + 150, py + 84, pw - 162, 18, Component.literal("Texto da carta"));
			caixa.setMaxLength(160);
			caixa.setHint(Component.literal("Escreva com carinho..."));
			caixa.setValue(carta);
			caixa.setResponder(s -> carta = s);
			addRenderableWidget(caixa);
			setInitialFocus(caixa);
		}
	}

	private static ItemStack icone(String id) {
		return new ItemStack(BuiltInRegistries.ITEM.getValue(id.contains(":") ? Identifier.parse(id) : Identifier.withDefaultNamespace(id)));
	}

	private String corta(String s, int w) {
		return font.width(s) <= w ? s : font.plainSubstrByWidth(s, w - 8) + "...";
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		int bw = (w - 12) / 3;
		for (int i = 0; i < 3; i++) {
			int n = i, bx = x + i * (bw + 6);
			boolean aqui = aba == i || i == PEDIDOS && aba > PEDIDOS;
			cartao(g, bx, y, bw, 15, aqui);
			centro(g, ABAS[i], bx + bw / 2, y + 4, aqui ? OURO : sobre(bx, y, bw, 15) ? CLARO : SUAVE);
			area(bx, y, bw, 15, () -> trocar(n));
		}
		y += 20;
		h -= 20;
		switch (aba) {
			case SERVIR -> servir(g, x, y, w, h);
			case FICHA -> ficha(g, x, y, w, h);
			case PEDIDOS -> pedidos(g, x, y, w);
			case CASA -> casa(g, x, y, w);
			case CARTA -> carta(g, x, y, w);
			default -> interceder(g, x, y, w);
		}
	}

	// ================================================================ Servir

	private void servir(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		String turno = d.getStringOr("turno", "");
		int lw = w * 46 / 100, alto = Math.min(22, (h - 2) / 7);
		for (Tarefa t : Tarefa.values()) {
			int i = t.ordinal(), yy = y + i * alto;
			cartao(g, x, yy, lw, alto - 2, escolha == i);
			item(g, icone(t.icone), x + 11, yy + alto / 2 - 1, .9F);
			g.text(font, corta(t.nome, lw - (t.peso > 1 ? 62 : 48)), x + 23, yy + (alto - 9) / 2, escolha == i ? CLARO : SUAVE);
			String b = (t.peso > 1 ? "x" + t.peso + "  " : "") + "+" + t.horas * t.peso;
			g.text(font, b, x + lw - 6 - font.width(b), yy + (alto - 9) / 2, OURO);
			area(x, yy, lw, alto - 2, () -> {
				escolha = i;
				insiste = false;
			});
		}
		Tarefa t = Tarefa.values()[Math.min(escolha, 6)];
		int sx = x + lw + 8, sw = w - lw - 8;
		cartao(g, sx, y, sw, 7 * alto - 2, false);
		imagem(g, "halo", sx + sw - 74, y - 8, 84, 84, alfa(0xFFE09A, .35F));
		item(g, icone(t.icone), sx + sw - 32, y + 32, 2.2F);
		g.text(font, t.ministerio.contains(",") ? t.ministerio : "Ministério: " + t.ministerio, sx + 8, y + 7, OURO);
		int ty = texto(g, t.resumo, sx + 8, y + 21, sw - 68, CLARO) + 4;
		if (t.peso > 1)
			ty = texto(g, "Serviço de sacrifício: cada hora conta em dobro.", sx + 8, ty, sw - 68, VERDE);
		int v = d.getListOrEmpty("tarefas").getCompoundOrEmpty(t.ordinal()).getIntOr("vezes", 0), by = y + 7 * alto - 26;
		dia(g, sx + 8, by - 24, sw - 16);
		if (!turno.isEmpty()) {
			botao(g, sx + 8, by, sw - 16, 18, "Encerrar: " + corta(turno, sw - 80), true, () -> {
				TurnoCliente.pedir(PacotesBonus.PARAR, "", 0);
				onClose();
			});
			return;
		}
		botao(g, sx + 8, by, sw - 16, 18, insiste ? "Ajudar mesmo assim" : v == 0 ? "Começar" : "Começar de novo (feito " + v + (v == 1 ? " vez)" : " vezes)"), true,
				() -> TurnoCliente.pedir(PacotesBonus.COMECAR, insiste ? "mesmo assim" : "", t.ordinal()));
	}

	/** As horas de hoje: oito do turno e quatro extras, que se abrem com o descanso. */
	private void dia(GuiGraphicsExtractor g, int x, int y, int w) {
		int hoje = d.getIntOr("hoje", 0), c = w / Bonus.LIMITE;
		boolean cansado = d.getBooleanOr("cansado", false), cheio = d.getBooleanOr("cheio", false);
		g.text(font, "Hoje: " + hoje + " h", x, y, SUAVE);
		String s = cheio ? "Dia completo" : cansado ? "Hora de descansar" : "";
		g.text(font, s, x + w - font.width(s), y, VERDE);
		for (int i = 0; i < Bonus.LIMITE; i++)
			g.fill(x + i * c, y + 11, x + (i + 1) * c - 2, y + 16, i < hoje ? i < Bonus.TURNO ? 0xFFFFE08A : 0xFF9BE8B4 : i < Bonus.TURNO ? 0x60FFFFFF : 0x28FFFFFF);
	}

	// ================================================================ Ficha

	private void ficha(GuiGraphicsExtractor g, int x, int y, int w, int h) {
		int lw = 140, cx = x + lw / 2, cy = y + 48;
		long total = d.getLongOr("horas", 0);
		imagem(g, "halo", cx - 60, cy - 60, 120, 120, alfa(0xFFE09A, .4F));
		// Vinte e quatro marcas: uma volta completa a cada 24 horas servidas.
		for (int i = 0; i < 24; i++) {
			double a = Math.PI * 2 * i / 24 - Math.PI / 2;
			int px = (int) Math.round(cx + Math.cos(a) * 42), py = (int) Math.round(cy + Math.sin(a) * 42);
			boolean feita = i < total % 24 || total > 0 && total % 24 == 0;
			g.fill(px - 2, py - 2, px + 2, py + 2, feita ? 0xFFFFE08A : 0x50FFFFFF);
		}
		String n = "" + total;
		g.pose().pushMatrix();
		g.pose().translate(cx, cy - 4);
		g.pose().scale(2.4F, 2.4F);
		g.text(font, n, -font.width(n) / 2, -5, 0xFFFFF3D0, true);
		g.pose().popMatrix();
		centro(g, "servidas", cx, cy + 11, SUAVE);
		dia(g, x + 4, y + 102, lw - 8);
		long outras = 0;
		for (Horas.Servico s : Horas.Servico.values())
			outras += d.getLongOr("s:" + s.name(), 0);
		g.text(font, "Nos Ministérios: " + (total - outras) + " h", x + 4, y + 124, CLARO);
		g.text(font, "Aparelhos e agenda: " + outras + " h", x + 4, y + 135, CLARO);
		texto(g, total >= Horas.PARA_VOLITAR ? "Globo e volitação abertos." : "Com 1 hora abre o globo; com 3, a volitação.", x + 4, y + 148, lw, SUAVE);
		int sx = x + lw + 10, sw = w - lw - 10;
		g.text(font, "Histórico", sx, y + 1, OURO);
		var l = d.getListOrEmpty("historico");
		int linhas = (h - 40) / 15;
		if (l.isEmpty())
			texto(g, "Sua história de serviço começa com a primeira hora.", sx, y + 16, sw, SUAVE);
		rolagem = Math.clamp(rolagem, 0, Math.max(0, l.size() - linhas));
		for (int i = 0; i < linhas && i + rolagem < l.size(); i++) {
			CompoundTag c = l.getCompoundOrEmpty(i + rolagem);
			int yy = y + 13 + i * 15, b = c.getIntOr("bonus", 0);
			g.fill(sx, yy, sx + sw, yy + 14, i % 2 == 0 ? 0x30FFFFFF : 0x18FFFFFF);
			String dia = "Dia " + c.getIntOr("dia", 0), v = b == 0 ? "" : (b > 0 ? "+" : "") + b;
			g.text(font, dia, sx + 4, yy + 3, SUAVE);
			g.text(font, corta(c.getStringOr("texto", ""), sw - 78), sx + 46, yy + 3, CLARO);
			g.text(font, v, sx + sw - 5 - font.width(v), yy + 3, b > 0 ? VERDE : AZUL);
		}
		centros(g, "O tempo servido nunca diminui. Quem volta à Terra deixa o saldo para a colônia; as horas e o lar ficam.", sx + sw / 2, y + h - 22, sw, SUAVE);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double dx, double dy) {
		rolagem -= (int) Math.signum(dy);
		return true;
	}

	// ================================================================ Pedidos

	private void pedido(GuiGraphicsExtractor g, int x, int y, int w, String icone, String nome, String sobre, String preco, String acao, boolean pode, Runnable fazer) {
		cartao(g, x, y, w, 56, false);
		item(g, icone(icone), x + 17, y + 18, 1.4F);
		g.text(font, nome, x + 34, y + 6, CLARO);
		texto(g, sobre, x + 34, y + 17, w - 40, SUAVE);
		g.text(font, preco, x + 8, y + 42, OURO);
		botao(g, x + w - 92, y + 38, 86, 14, acao, pode, fazer);
	}

	private void pedidos(GuiGraphicsExtractor g, int x, int y, int w) {
		int bw = (w - 6) / 2, k = d.getIntOr("interceder", 0);
		boolean lar = d.getBooleanOr("lar", false);
		pedido(g, x, y, bw, "jukebox", "Campo da Música", "Dois lugares na plateia.", d.getIntOr("reserva", 0) > 0 ? "já reservado" : Usos.RESERVA + " bônus", "Ir ouvir", true, () -> enviar(PacotesBonus.RESERVAR, "", 0));
		pedido(g, x + bw + 6, y, bw, "birch_door", lar ? "A sua casa" : "Um lar na colônia", lar ? "Enfeites e o caminho." : "Uma casa com seu nome.", lar ? "" : Usos.LAR + " bônus", lar ? "Cuidar" : "Pedir a casa", true, () -> {
			if (lar)
				trocar(CASA);
			else
				enviar(PacotesBonus.MORAR, "", 0);
		});
		pedido(g, x, y + 60, bw, "candle", "Pedir por alguém", k > 0 ? "Você pode fazer " + k + (k == 1 ? " pedido." : " pedidos.") : "Um a cada " + Bonus.POR_INTERCESSAO + " horas servidas.", "não gasta", "Escolher", k > 0, () -> trocar(INTERCEDER));
		pedido(g, x + bw + 6, y + 60, bw, "writable_book", "Carta à Terra", "Com as suas palavras.", Usos.CARTA + " bônus", "Escrever", true, () -> trocar(CARTA));
		centros(g, "No livro, um lar custa trinta mil bônus-hora. Os valores daqui são adaptação do jogo.", x + w / 2, y + 120, w - 20, OURO);
		centros(g, "Alimento, roupa, abrigo, prece, passe e socorro são de todos: aqui não se cobra por eles.", x + w / 2, y + 143, w - 20, SUAVE);
		centros(g, "Bônus-hora não é dinheiro. Não se vende, não se troca e não compra evolução.", x + w / 2, y + 165, w - 20, SUAVE);
	}

	private void voltar(GuiGraphicsExtractor g, int x, int y) {
		botao(g, x, y, 60, 14, "Voltar", true, () -> trocar(PEDIDOS));
	}

	private void casa(GuiGraphicsExtractor g, int x, int y, int w) {
		voltar(g, x, y);
		botao(g, x + w - 130, y, 130, 14, "Mostrar o caminho", true, () -> enviar(PacotesBonus.IR_PARA_CASA, "", 0));
		int bw = (w - 12) / 3, tem = d.getIntOr("enfeites", 0);
		for (Enfeite e : Enfeite.values()) {
			int i = e.ordinal(), cx = x + i % 3 * (bw + 6), cy = y + 20 + i / 3 * 70;
			boolean ja = (tem >> i & 1) == 1;
			cartao(g, cx, cy, bw, 66, ja);
			item(g, icone(e.icone), cx + bw / 2, cy + 18, 1.6F);
			centro(g, corta(e.nome, bw - 6), cx + bw / 2, cy + 35, CLARO);
			if (ja)
				centro(g, "Já está em casa", cx + bw / 2, cy + 51, VERDE);
			else
				botao(g, cx + 6, cy + 47, bw - 12, 14, Usos.ENFEITE + " bônus", saldo() >= Usos.ENFEITE, () -> enviar(PacotesBonus.DECORAR, "", i));
		}
	}

	/** Lista de pessoas; devolve a chave da escolhida. */
	private String pessoas(GuiGraphicsExtractor g, int x, int y, int w, int linhas, boolean camaras) {
		var l = d.getListOrEmpty("pessoas");
		int n = l.size() + (camaras ? 1 : 0);
		rolagem = Math.clamp(rolagem, 0, Math.max(0, n - linhas));
		String chave = "";
		for (int i = 0; i < n; i++) {
			boolean c = camaras && i == 0;
			CompoundTag q = l.getCompoundOrEmpty(camaras ? i - 1 : i);
			if (escolha == i)
				chave = c ? "camaras" : q.getStringOr("chave", "");
			int k = i, yy = y + (i - rolagem) * 26;
			if (i < rolagem || i >= rolagem + linhas)
				continue;
			cartao(g, x, yy, w, 24, escolha == i);
			g.text(font, corta(c ? "Alguém nas Câmaras" : q.getStringOr("nome", ""), w - 10), x + 6, yy + 4, CLARO);
			g.text(font, corta(c ? "Quem ainda não recebe visita" : q.getStringOr("sub", ""), w - 10), x + 6, yy + 14, SUAVE);
			area(x, yy, w, 24, () -> escolha = k);
		}
		return chave;
	}

	private void carta(GuiGraphicsExtractor g, int x, int y, int w) {
		voltar(g, x, y);
		if (d.getListOrEmpty("pessoas").isEmpty()) {
			centros(g, "Uma carta precisa de alguém que se lembre de você. Faça amizade na Terra e volte aqui.", x + w / 2, y + 60, w - 60, CLARO);
			return;
		}
		String quem = pessoas(g, x, y + 20, 130, 5, false);
		int sx = x + 141, sw = w - 141;
		g.text(font, "O que você quer dizer?", sx, y + 22, OURO);
		texto(g, "Console sem dar ordens nem prever o futuro. A carta chega como um sonho bom.", sx, y + 62, sw, SUAVE);
		String n = carta.length() + "/160";
		g.text(font, n, sx + sw - font.width(n), y + 22, SUAVE);
		botao(g, sx, y + 100, sw, 18, "Enviar (" + Usos.CARTA + " bônus)", !carta.isBlank() && saldo() >= Usos.CARTA, () -> enviar(PacotesBonus.CARTA, quem + "\n" + carta, 0));
	}

	private void interceder(GuiGraphicsExtractor g, int x, int y, int w) {
		voltar(g, x, y);
		String quem = pessoas(g, x, y + 20, w / 2 - 6, 5, true);
		int sx = x + w / 2 + 6, sw = w / 2 - 6;
		imagem(g, "halo", sx + sw / 2 - 40, y + 10, 80, 80, alfa(0xFFE09A, .5F));
		imagem(g, "coracao", sx + sw / 2 - 12, y + 38, 24, 24, 0xFFFFFFFF);
		int ty = centros(g, "Quem serviu pode pedir por outra pessoa. O pedido não gasta nada e não obriga ninguém: só leva companhia.", sx + sw / 2, y + 84, sw, SUAVE);
		botao(g, sx, ty + 6, sw, 18, "Pedir auxílio", d.getIntOr("interceder", 0) > 0 && !quem.isEmpty(), () -> enviar(PacotesBonus.INTERCEDER, quem, 0));
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		// Com a carta em edição, a tecla do inventário é só uma letra.
		if (caixa != null && caixa.isFocused() && !e.isEscape())
			return caixa.keyPressed(e) || true;
		return super.keyPressed(e);
	}
}
