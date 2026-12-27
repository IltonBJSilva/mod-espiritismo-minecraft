package net.mcreator.modespiritismominecraft.espiritismo.lojapropria.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.client.TelaPessoas;
import net.mcreator.modespiritismominecraft.espiritismo.lojapropria.LojaPropria;
import net.mcreator.modespiritismominecraft.espiritismo.lojapropria.Ramo;
import net.mcreator.modespiritismominecraft.espiritismo.lojapropria.RedeLoja;
import net.mcreator.modespiritismominecraft.espiritismo.transito.client.TelaRua;

/** A loja do jogador: abrir o negócio, cuidar dele ou comprar no de outra pessoa. Só mostra e pede; quem faz as contas é o servidor. */
public class TelaMinhaLoja extends TelaRua {
	private static final String[] ABAS = {"Balcão", "Estoque", "Encomendar", "Equipe", "Livro-caixa", "Ajustes"};
	private static final int B_VERDE = 0x2F6B45, B_AZUL = 0x2C4C7A, B_OURO = 0x7A5A24, B_VERM = 0x7A3A2C, B_CINZA = 0x36405A;
	/** Lembra a aba entre uma visita e outra. */
	private static int aba;

	private final int modo;
	private CompoundTag d;
	private int rolagem, maxRolagem, ramo, ticks, certeza;
	private boolean mobiliar = true;
	private String resposta = "", nome = "";
	private int respostaAte;
	private EditBox campo;

	private TelaMinhaLoja(RedeLoja.Tela t) {
		super(t.modo() == RedeLoja.NOVA ? "Abrir uma loja" : t.dados().getStringOr("nome", "Loja"), t.modo() == RedeLoja.NOVA ? 0xF0C24E : Ramo.de(t.dados().getIntOr("ramo", 0)).cor, 440, 244);
		modo = t.modo();
		por(t.dados());
		ramo = d.getIntOr("ramo", 0);
		nome = d.getStringOr("nome", "");
	}

	private void por(CompoundTag t) {
		d = t;
		String r = d.getStringOr("resposta", "");
		if (!r.isEmpty()) {
			resposta = r;
			respostaAte = ticks + 90;
		}
	}

	public static void receber(RedeLoja.Tela t) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.screen instanceof TelaMinhaLoja m && m.modo == t.modo() && m.d.getLongOr("chave", 0) == t.dados().getLongOr("chave", 0) && m.cor == cor(t))
			m.por(t.dados());
		else if ((t.abrir() || mc.screen instanceof TelaMinhaLoja) && mc.player != null) {
			TelaMinhaLoja n = new TelaMinhaLoja(t);
			mc.setScreen(n);
		}
	}

	private static int cor(RedeLoja.Tela t) {
		return t.modo() == RedeLoja.NOVA ? 0xF0C24E : Ramo.de(t.dados().getIntOr("ramo", 0)).cor;
	}

	@Override
	protected void init() {
		super.init();
		campo = new EditBox(font, px + 12, py + 44, pw / 2 - 20, 16, Component.literal("Nome da loja"));
		campo.setMaxLength(LojaPropria.LETRAS);
		campo.setHint(Component.literal("Nome da loja…"));
		campo.setValue(nome);
		campo.setResponder(s -> nome = s);
		addRenderableWidget(campo);
	}

	private void pedir(int acao, int a, int b, int c, long quem, String texto) {
		ClientPacketDistributor.sendToServer(new RedeLoja.Pedido(acao, d.getLongOr("chave", 0), a, b, c, quem, texto));
	}

	private void pedir(int acao, int a, int b) {
		pedir(acao, a, b, 0, 0, "");
	}

	@Override
	public void tick() {
		super.tick();
		if (++ticks % 40 == 0 && modo != RedeLoja.NOVA)
			pedir(RedeLoja.VER, 0, 0); // outra pessoa pode ter comprado; quem trabalha pode ter vendido
		if (certeza > 0)
			certeza--;
	}

	private static ItemStack pilha(String id) {
		Identifier i = Identifier.tryParse(id);
		return i == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.getValue(i));
	}

	private static int[] n(CompoundTag t) {
		return t.getIntArray("n").orElse(new int[8]);
	}

	@Override
	protected String canto() {
		return modo == RedeLoja.NOVA ? caber(d.getStringOr("endereco", ""), pw / 2) : modo == RedeLoja.DONO ? "Gaveta " + d.getIntOr("caixa", 0) + "  ·  Carteira " + d.getIntOr("carteira", 0) : "Você tem " + Carteira.nome(d.getIntOr("carteira", 0));
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g) {
		boolean escreve = modo == RedeLoja.NOVA || modo == RedeLoja.DONO && aba == 5;
		campo.visible = escreve;
		if (!escreve)
			campo.setFocused(false);
		maxRolagem = 0;
		if (modo == RedeLoja.NOVA)
			nova(g);
		else if (modo == RedeLoja.FREGUESIA)
			freguesia(g);
		else {
			int w = (pw - 16) / ABAS.length;
			for (int i = 0; i < ABAS.length; i++) {
				int k = i;
				botao(g, px + 8 + i * w, py + 29, w - 3, 15, ABAS[i], aba == i ? tom(cor, 0.55F) : B_CINZA, true, () -> {
					aba = k;
					rolagem = 0;
				});
			}
			switch (aba) {
				case 0 -> balcao(g);
				case 1 -> estoque(g);
				case 2 -> encomendar(g);
				case 3 -> equipe(g);
				case 4 -> livro(g);
				default -> ajustes(g);
			}
		}
		if (escreve)
			campo.extractRenderState(g, mx, my, parcial);
		rolagem = Math.clamp(rolagem, 0, Math.max(0, maxRolagem));
		if (ticks < respostaAte && !resposta.isEmpty())
			meio(g, caber(resposta, pw - 20), px + pw / 2, py + ph - 12, OURO);
	}

	private void linhas(GuiGraphicsExtractor g, String t, int x, int y, int w, int cor, int max) {
		for (var l : font.split(Component.literal(t), w)) {
			if (max-- <= 0)
				return;
			g.text(font, l, x, y, cor);
			y += 10;
		}
	}

	// ================================================================ Abrir o negócio

	private void ramos(GuiGraphicsExtractor g, int x, int y, int w) {
		Ramo[] r = Ramo.values();
		for (int i = 0; i < r.length; i++) {
			int k = i, by = y + i * 19;
			boolean em = em(x, by, w, 17);
			g.fill(x, by, x + w, by + 17, ramo == i ? 0xFF000000 | tom(r[i].cor, 0.45F) : em ? 0xFF33405F : 0xFF1C2742);
			g.outline(x, by, w, 17, ramo == i ? 0xFF000000 | r[i].cor : 0x40FFFFFF);
			g.fakeItem(r[i].icone(), x + 3, by);
			g.text(font, caber(r[i].nome, w - 28), x + 24, by + 5, ramo == i ? 0xFFFFFFFF : CLARO);
			area(x, by, w, 17, () -> ramo = k);
		}
	}

	private void amostra(GuiGraphicsExtractor g, int x, int y, int w) {
		Ramo r = Ramo.de(ramo);
		for (int i = 0; i < r.artigos.size(); i++) {
			int ix = x + i % (w / 20) * 20, iy = y + i / (w / 20) * 20;
			g.fill(ix, iy, ix + 18, iy + 18, 0xFF10182C);
			g.fakeItem(r.artigos.get(i).pilha(1), ix + 1, iy + 1);
		}
	}

	private void nova(GuiGraphicsExtractor g) {
		int m = px + pw / 2 + 2, w = pw / 2 - 12;
		g.text(font, "Como vai se chamar?", px + 12, py + 32, OURO);
		g.text(font, "O que vai vender?", px + 12, py + 66, OURO);
		ramos(g, px + 12, py + 78, w - 8);
		caixa(g, m, py + 32, w, ph - 78);
		placa(g, m + w / 2, py + 40, nome);
		g.text(font, "Você pode ter na prateleira:", m + 8, py + 92, CLARO);
		amostra(g, m + 8, py + 104, w - 16);
		boolean ja = d.getBooleanOr("montada", false);
		int by = py + ph - 62;
		if (ja)
			g.text(font, "A mobília já está no lugar.", m + 8, by, SUAVE);
		else {
			g.fill(m + 8, by - 1, m + 18, by + 9, 0xFF10182C);
			g.outline(m + 8, by - 1, 10, 10, 0x80FFFFFF);
			if (mobiliar)
				g.fill(m + 10, by + 1, m + 16, by + 7, VERDE);
			g.text(font, caber("Montar balcão e prateleiras", w - 30), m + 22, by, CLARO);
			area(m + 8, by - 2, w - 16, 12, () -> mobiliar = !mobiliar);
		}
		botao(g, m, py + ph - 42, w, 20, "Abrir este negócio", B_VERDE, !nome.isBlank(), () -> pedir(RedeLoja.CRIAR, ramo, mobiliar ? 1 : 0, 0, 0, nome));
	}

	/** A plaquinha de madeira com o nome, como vai ficar na porta. */
	private void placa(GuiGraphicsExtractor g, int cx, int y, String n) {
		int w = 130;
		g.fillGradient(cx - w / 2, y, cx + w / 2, y + 40, 0xFF8A6238, 0xFF6E4A28);
		g.outline(cx - w / 2, y, w, 40, 0xFF4A3018);
		for (int k = 1; k < 4; k++)
			g.fill(cx - w / 2 + 1, y + k * 10, cx + w / 2 - 1, y + k * 10 + 1, 0x30000000);
		meio(g, "✿", cx, y + 5, OURO);
		meio(g, caber(n.isBlank() ? "Sua loja" : n, w - 8), cx, y + 17, 0xFFFFF3D8);
		meio(g, "Aberta", cx, y + 28, 0xFFD8C090);
	}

	// ================================================================ Balcão

	private void balcao(GuiGraphicsExtractor g) {
		boolean aberta = d.getBooleanOr("aberta", false), aqui = d.getBooleanOr("aqui", false);
		int x = px + 8, y = py + 50, w = pw / 2 - 12, h = ph - 68;
		caixa(g, x, y, w, h);
		botao(g, x + 6, y + 6, w - 12, 20, aberta ? "Aberta  ·  fechar as portas" : "Fechada  ·  abrir as portas", aberta ? B_VERDE : B_VERM, aberta || aqui, () -> pedir(RedeLoja.ABRIR, 0, 0));
		int conf = d.getIntOr("confianca", 50);
		barra(g, x + 6, y + 33, w - 12, "Confiança do bairro", conf + " de 100", conf / 100F, conf >= 60 ? 0x8FD98A : conf >= 30 ? 0xF0C24E : 0xE8826B);
		int mov = d.getIntOr("movimento", 10), entrou = d.getIntOr("entraram", 0);
		barra(g, x + 6, y + 53, w - 12, "Movimento de hoje", entrou + " de uns " + mov, entrou / (float) mov, 0x70B0E0);
		int c = d.getIntOr("caixa", 0), car = d.getIntOr("carteira", 0);
		g.text(font, "Na gaveta: " + Carteira.nome(c), x + 6, y + 74, OURO);
		int b = (w - 18) / 3;
		botao(g, x + 6, y + 85, b, 15, "Levar tudo", B_OURO, aqui && c > 0, () -> pedir(RedeLoja.SACAR, c, 0));
		botao(g, x + 9 + b, y + 85, b, 15, "Levar 50", B_OURO, aqui && c >= 50, () -> pedir(RedeLoja.SACAR, 50, 0));
		botao(g, x + 12 + 2 * b, y + 85, b, 15, "Pôr 50", B_AZUL, aqui && car >= 50, () -> pedir(RedeLoja.DEPOSITAR, 50, 0));
		g.text(font, "Caderno", x + 6, y + 107, OURO);
		ListTag l = d.getListOrEmpty("caderno");
		if (l.isEmpty())
			linhas(g, "Nenhum fiado nem pedido especial.", x + 6, y + 119, w - 12, SUAVE, 2);
		for (int i = 0; i < l.size() && y + 119 + i * 11 < y + h - 9; i++)
			g.text(font, caber(l.getStringOr(i, ""), w - 12), x + 6, y + 119 + i * 11, CLARO);
		int x2 = x + w + 8;
		caixa(g, x2, y, w, h);
		g.text(font, "Recados", x2 + 6, y + 6, OURO);
		l = d.getListOrEmpty("recados");
		int ty = y + 19;
		for (int i = rolagem; i < l.size(); i++) {
			var p = font.split(Component.literal(l.getStringOr(i, "")), w - 14);
			if (ty + p.size() * 10 > y + h - 4) {
				maxRolagem = l.size() - 1;
				break;
			}
			for (var s : p) {
				g.text(font, s, x2 + 6, ty, i == 0 ? CLARO : SUAVE);
				ty += 10;
			}
			ty += 4;
		}
		maxRolagem = Math.max(maxRolagem, rolagem);
	}

	// ================================================================ Estoque

	private static int corPreco(int preco, int justo) {
		double r = preco / (double) Math.max(1, justo);
		return r <= 1.1 ? VERDE : r <= 1.4 ? OURO : VERMELHO;
	}

	private void estoque(GuiGraphicsExtractor g) {
		boolean aqui = d.getBooleanOr("aqui", false);
		int x = px + 8, y = py + 50, w = pw * 66 / 100, h = ph - 68, lin = 25;
		ListTag l = d.getListOrEmpty("produtos");
		caixa(g, x, y, w, h);
		if (l.isEmpty())
			linhas(g, "As prateleiras estão vazias. Ponha peças da mochila, ao lado, ou faça uma encomenda ao fornecedor.", x + 8, y + 10, w - 16, SUAVE, 4);
		int cabem = (h - 4) / lin;
		maxRolagem = l.size() - cabem;
		String dica = "";
		for (int i = 0; i < cabem && i + rolagem < l.size(); i++) {
			CompoundTag t = l.getCompoundOrEmpty(i + rolagem);
			int[] n = n(t);
			int ly = y + 3 + i * lin, passo = minecraft.hasShiftDown() ? 5 : 1;
			g.fill(x + 3, ly, x + w - 3, ly + lin - 2, 0x30FFFFFF);
			ItemStack s = pilha(t.getStringOr("item", ""));
			g.fakeItem(s, x + 6, ly + 3);
			g.text(font, caber(s.getHoverName().getString(), w - 172), x + 26, ly + 3, CLARO);
			g.text(font, n[1] + " no estoque", x + 26, ly + 13, n[1] < n[4] ? VERMELHO : SUAVE);
			int bx = x + w - 140;
			botao(g, bx, ly + 4, 13, 14, "−", B_AZUL, n[2] > 1, () -> pedir(RedeLoja.PRECO, n[0], n[2] - passo));
			meio(g, "" + n[2], bx + 30, ly + 3, corPreco(n[2], n[3]));
			meio(g, n[4] > 1 ? "por " + n[4] : "cada", bx + 30, ly + 13, SUAVE);
			botao(g, bx + 47, ly + 4, 13, 14, "+", B_AZUL, true, () -> pedir(RedeLoja.PRECO, n[0], n[2] + passo));
			botao(g, bx + 63, ly + 4, 36, 14, "Justo " + n[3], B_VERDE, n[2] != n[3], () -> pedir(RedeLoja.PRECO, n[0], n[3]));
			botao(g, bx + 102, ly + 4, 33, 14, "Tirar", B_VERM, aqui, () -> pedir(RedeLoja.RETIRAR, n[0], Math.min(64, Math.max(1, n[1]))));
			if (em(x + 3, ly, w - 145, lin - 2))
				dica = "De cada dez pessoas que olham, umas " + Math.round(n[5] / 10F) + " levam por este preço.";
		}
		int x2 = x + w + 6, w2 = px + pw - 8 - x2;
		caixa(g, x2, y, w2, h);
		g.text(font, caber("Da sua mochila", w2 - 10), x2 + 6, y + 6, OURO);
		ListTag m = d.getListOrEmpty("mochila");
		int col = Math.max(1, (w2 - 10) / 21);
		for (int i = 0; i < m.size(); i++) {
			CompoundTag t = m.getCompoundOrEmpty(i);
			int[] n = n(t);
			int ix = x2 + 6 + i % col * 21, iy = y + 19 + i / col * 21;
			if (iy + 20 > y + h - 34)
				break;
			boolean em = em(ix, iy, 19, 19);
			g.fill(ix, iy, ix + 19, iy + 19, em ? 0xFF3A6B50 : 0xFF10182C);
			ItemStack s = pilha(t.getStringOr("item", "")).copyWithCount(n[1]);
			g.fakeItem(s, ix + 1, iy + 1);
			g.itemDecorations(font, s, ix + 1, iy + 1);
			if (aqui)
				area(ix, iy, 19, 19, () -> pedir(RedeLoja.ABASTECER, n[0], 64));
		}
		linhas(g, !aqui ? "Vá até a loja para mexer no estoque." : m.isEmpty() ? "Nada do seu ramo na mochila." : "Clique para pôr na loja.", x2 + 6, y + h - 32, w2 - 10, SUAVE, 3);
		if (!dica.isEmpty() && ticks >= respostaAte)
			meio(g, caber(dica, pw - 20), px + pw / 2, py + ph - 12, SUAVE);
	}

	// ================================================================ Fornecedor

	private void encomendar(GuiGraphicsExtractor g) {
		Ramo r = Ramo.de(d.getIntOr("ramo", 0));
		int[] vem = d.getIntArray("vem").orElse(new int[0]), tem = d.getIntArray("tem").orElse(new int[0]);
		int y = py + 50, w = (pw - 22) / 2, lin = 25, cabem = (ph - 82) / lin, tudo = d.getIntOr("caixa", 0) + d.getIntOr("carteira", 0);
		g.text(font, caber("O fornecedor entrega na manhã seguinte. Paga-se com a gaveta e, se faltar, com a carteira.", pw - 18), px + 9, y, SUAVE);
		int linhasTotal = (r.artigos.size() + 1) / 2;
		maxRolagem = linhasTotal - cabem;
		for (int i = 0; i < cabem * 2 && i + rolagem * 2 < r.artigos.size(); i++) {
			int k = i + rolagem * 2;
			Ramo.Artigo a = r.artigos.get(k);
			int x = px + 8 + i % 2 * (w + 6), ly = y + 13 + i / 2 * lin;
			g.fill(x, ly, x + w, ly + lin - 2, 0x30FFFFFF);
			ItemStack s = a.pilha(1);
			g.fakeItem(s, x + 3, ly + 3);
			g.text(font, caber((a.porcao() > 1 ? a.porcao() + " × " : "") + s.getHoverName().getString(), w - 92), x + 23, ly + 3, CLARO);
			int chega = k < vem.length ? vem[k] : 0;
			g.text(font, caber(a.custo() + " v" + (chega > 0 ? " · vem " + chega : k < tem.length && tem[k] > 0 ? " · há " + tem[k] : ""), w - 92), x + 23, ly + 13, chega > 0 ? VERDE : SUAVE);
			for (int b = 0; b < 2; b++) {
				int quantos = b == 0 ? 1 : 5;
				botao(g, x + w - 66 + b * 33, ly + 4, 30, 14, "+" + quantos, B_AZUL, tudo >= quantos * a.custo(), () -> pedir(RedeLoja.ENCOMENDAR, k, quantos));
			}
		}
	}

	// ================================================================ Equipe

	private void equipe(GuiGraphicsExtractor g) {
		int x = px + 8, y = py + 50, w = pw / 2 - 12, h = ph - 68;
		ListTag l = d.getListOrEmpty("equipe");
		int devido = 0;
		for (int i = 0; i < 2; i++) {
			int ly = y + i * 70;
			caixa(g, x, ly, w, 66);
			if (i >= l.size()) {
				linhas(g, l.isEmpty() && i == 0 ? "Sem equipe, quem passa se serve e deixa o dinheiro: vende menos quando você está longe." : "Há lugar para mais uma pessoa.", x + 8, ly + 12, w - 16, SUAVE, 4);
				continue;
			}
			CompoundTag t = l.getCompoundOrEmpty(i);
			int[] n = n(t);
			long id = t.getLongOr("id", 0);
			devido += n[3];
			TelaPessoas.rosto(g, t.getStringOr("visual", ""), x + 6, ly + 6, 22);
			g.text(font, caber(t.getStringOr("nome", ""), w - 42), x + 34, ly + 6, CLARO);
			g.text(font, n[5] != 0 ? "De folga hoje" : n[3] > 0 ? "A receber: " + n[3] : n[1] < n[0] ? "Acha justo " + n[0] + " por dia" : "Trabalhando", x + 34, ly + 17, n[3] > 0 || n[1] < n[0] ? VERMELHO : SUAVE);
			barra(g, x + 6, ly + 32, w - 12, "Ânimo", n[2] + "", n[2] / 100F, n[2] >= 60 ? 0x8FD98A : n[2] >= 25 ? 0xF0C24E : 0xE8826B);
			botao(g, x + 6, ly + 50, 12, 13, "−", B_AZUL, n[1] > 4, () -> pedir(RedeLoja.SALARIO, -1, 0, 0, id, ""));
			meio(g, n[1] + "/dia", x + 39, ly + 53, OURO);
			botao(g, x + 60, ly + 50, 12, 13, "+", B_AZUL, n[1] < 40, () -> pedir(RedeLoja.SALARIO, 1, 0, 0, id, ""));
			botao(g, x + 76, ly + 50, 56, 13, n[4] != 0 ? "Com folga" : "Sem folga", n[4] != 0 ? B_VERDE : B_VERM, true, () -> pedir(RedeLoja.FOLGA, 0, 0, 0, id, ""));
			boolean certo = certeza > 0;
			botao(g, x + w - 58, ly + 50, 52, 13, certo ? "Certeza?" : "Dispensar", B_CINZA, true, () -> {
				if (certeza > 0)
					pedir(RedeLoja.DISPENSAR, 0, 0, 0, id, "");
				certeza = certo ? 0 : 80;
			});
		}
		if (devido > 0)
			botao(g, x, y + h - 18, w, 17, "Acertar com a equipe: " + Carteira.nome(devido), B_OURO, true, () -> pedir(RedeLoja.ACERTAR, 0, 0));
		int x2 = x + w + 8;
		caixa(g, x2, y, w, h);
		ListTag c = d.getListOrEmpty("candidatos");
		g.text(font, c.isEmpty() ? "O que dizem da loja" : "Quem procura trabalho", x2 + 6, y + 6, OURO);
		if (c.isEmpty())
			linhas(g, d.getStringOr("dizem", ""), x2 + 6, y + 20, w - 12, CLARO, 6);
		for (int i = 0; i < c.size() && y + 20 + (i + 1) * 25 <= y + h; i++) {
			CompoundTag t = c.getCompoundOrEmpty(i);
			long id = t.getLongOr("id", 0);
			int ly = y + 19 + i * 25;
			TelaPessoas.rosto(g, t.getStringOr("visual", ""), x2 + 7, ly + 2, 18);
			g.text(font, caber(t.getStringOr("nome", ""), w - 92), x2 + 31, ly + 2, CLARO);
			g.text(font, caber(t.getIntOr("amizade", 0) >= 15 ? "Amizade · " + n(t)[0] + "/dia" : n(t)[0] + " por dia", w - 92), x2 + 31, ly + 12, t.getIntOr("amizade", 0) >= 15 ? VERDE : SUAVE);
			botao(g, x2 + w - 58, ly + 4, 52, 14, "Contratar", B_VERDE, true, () -> pedir(RedeLoja.CONTRATAR, 0, 0, 0, id, ""));
		}
	}

	// ================================================================ Livro-caixa

	private void livro(GuiGraphicsExtractor g) {
		ListTag l = d.getListOrEmpty("livro");
		int x = px + 8, y = py + 50, w = pw - 16, h = ph - 68, gh = h - 74;
		// Papel pautado
		g.fillGradient(x, y, x + w, y + h, 0xFFF3E9D0, 0xFFE4D6B4);
		g.outline(x, y, w, h, 0xFF8A6238);
		for (int k = y + 14; k < y + h - 2; k += 10)
			g.fill(x + 2, k, x + w - 2, k + 1, 0x183A5A8A);
		g.fill(x + 22, y + 1, x + 23, y + h - 1, 0x50C05050);
		if (l.isEmpty()) {
			meio(g, "A primeira página está em branco.", x + w / 2, y + h / 2, 0xFF6A5638);
			return;
		}
		int maior = 10, vendas = 0, gastos = 0, itens = 0, gente = 0;
		for (int i = 0; i < l.size(); i++) {
			int[] n = n(l.getCompoundOrEmpty(i));
			int gasto = n[2] + n[3] + n[4];
			maior = Math.max(maior, Math.max(n[1], gasto));
			vendas += n[1];
			gastos += gasto;
			itens += n[5];
			gente += n[6];
		}
		int base = y + gh, faixa = (w - 40) / 14;
		String[] dica = null;
		for (int i = 0; i < l.size(); i++) {
			int[] n = n(l.getCompoundOrEmpty(i));
			int bx = x + 32 + i * faixa, a = Math.round((gh - 26F) * n[1] / maior), b = Math.round((gh - 26F) * (n[2] + n[3] + n[4]) / maior), larg = Math.max(4, faixa / 2 - 3);
			g.fillGradient(bx, base - a, bx + larg, base, 0xFF5FAE6E, 0xFF3E8650);
			g.fillGradient(bx + larg + 1, base - b, bx + 2 * larg + 1, base, 0xFFD98A5A, 0xFFB0603A);
			meio(g, "" + (n[0] + 1), bx + larg, base + 3, 0xFF6A5638);
			if (em(bx - 2, y + 2, faixa, gh + 10)) {
				g.fill(bx - 2, y + 14, bx + 2 * larg + 3, base, 0x20000000);
				dica = new String[]{"Dia " + (n[0] + 1) + ":  vendas " + n[1] + "  ·  compras " + n[2] + "  ·  salários " + n[3] + "  ·  outros " + n[4]};
			}
		}
		g.fill(x + 26, base, x + w - 6, base + 1, 0xFF6A5638);
		g.fill(x + 30, y + 5, x + 36, y + 11, 0xFF4E9A5E);
		g.text(font, "Vendas", x + 39, y + 4, 0xFF3A2E1C, false);
		g.fill(x + 90, y + 5, x + 96, y + 11, 0xFFC4744A);
		g.text(font, "Gastos", x + 99, y + 4, 0xFF3A2E1C, false);
		int ty = base + 17;
		if (dica != null)
			g.text(font, caber(dica[0], w - 36), x + 28, ty, 0xFF3A2E1C, false);
		else
			g.text(font, "Passe o mouse num dia para ver os detalhes.", x + 28, ty, 0xFF8A7650, false);
		int lucro = vendas - gastos, q = (w - 32) / 4;
		String[][] r = {{"Vendas", "" + vendas}, {"Gastos", "" + gastos}, {lucro >= 0 ? "Lucro" : "Falta recuperar", "" + Math.abs(lucro)}, {"Fregueses", "" + gente}};
		for (int i = 0; i < 4; i++) {
			g.text(font, caber(r[i][0], q - 4), x + 28 + i * q, ty + 17, 0xFF8A7650, false);
			g.text(font, r[i][1], x + 28 + i * q, ty + 28, i == 2 ? lucro >= 0 ? 0xFF2F7A42 : 0xFFA8482C : 0xFF3A2E1C, false);
		}
	}

	// ================================================================ Ajustes

	private void ajustes(GuiGraphicsExtractor g) {
		int w = pw / 2 - 20, m = px + pw / 2 + 2;
		campo.setY(py + 50);
		ramos(g, px + 12, py + 72, w);
		caixa(g, m, py + 50, pw / 2 - 10, ph - 68);
		placa(g, m + pw / 4 - 5, py + 57, nome);
		botao(g, m + 8, py + 104, pw / 2 - 26, 17, "Guardar nome e ramo", B_VERDE, !nome.isBlank() && (ramo != d.getIntOr("ramo", 0) || !nome.equals(d.getStringOr("nome", ""))), () -> pedir(RedeLoja.MUDAR, ramo, 0, 0, 0, nome));
		botao(g, m + 8, py + 124, pw / 2 - 26, 17, "Mostrar o caminho", B_AZUL, !d.getBooleanOr("aqui", false), () -> {
			pedir(RedeLoja.ROTA, 0, 0);
			onClose();
		});
		boolean certo = certeza > 0;
		botao(g, m + 8, py + 144, pw / 2 - 26, 17, certo ? "Certeza? Clique outra vez" : "Encerrar o negócio", B_VERM, d.getBooleanOr("aqui", false), () -> {
			if (certeza > 0)
				pedir(RedeLoja.ENCERRAR, 0, 0);
			certeza = certo ? 0 : 80;
		});
		linhas(g, "Ao encerrar, a mercadoria e o dinheiro da gaveta voltam para você, e o ponto continua seu.", m + 8, py + 166, pw / 2 - 26, SUAVE, 5);
	}

	// ================================================================ Quem compra

	private void freguesia(GuiGraphicsExtractor g) {
		ListTag l = d.getListOrEmpty("produtos");
		int y = py + 44, w = (pw - 22) / 2, lin = 26, cabem = (ph - 64) / lin, tenho = d.getIntOr("carteira", 0);
		g.text(font, caber(Ramo.de(d.getIntOr("ramo", 0)).nome + " de " + d.getStringOr("de", ""), pw - 20), px + 9, py + 31, SUAVE);
		if (l.isEmpty())
			meio(g, "As prateleiras estão vazias agora.", px + pw / 2, py + ph / 2, SUAVE);
		maxRolagem = (l.size() + 1) / 2 - cabem;
		for (int i = 0; i < cabem * 2 && i + rolagem * 2 < l.size(); i++) {
			CompoundTag t = l.getCompoundOrEmpty(i + rolagem * 2);
			int[] n = n(t);
			int x = px + 8 + i % 2 * (w + 6), ly = y + i / 2 * lin;
			g.fill(x, ly, x + w, ly + lin - 2, 0x30FFFFFF);
			ItemStack s = pilha(t.getStringOr("item", ""));
			g.fakeItem(s, x + 3, ly + 4);
			g.text(font, caber((n[4] > 1 ? n[4] + " × " : "") + s.getHoverName().getString(), w - 82), x + 23, ly + 3, CLARO);
			g.text(font, "Restam " + n[1], x + 23, ly + 14, SUAVE);
			botao(g, x + w - 55, ly + 4, 51, 16, n[2] + " v", B_VERDE, tenho >= n[2], () -> pedir(RedeLoja.COMPRAR, n[0], 1, n[2], 0, ""));
		}
	}

	// ================================================================ Entrada

	@Override
	public boolean mouseScrolled(double x, double y, double dx, double dy) {
		rolagem = Math.clamp(rolagem - (int) Math.signum(dy), 0, Math.max(0, maxRolagem));
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent e) {
		if (campo.visible && campo.isFocused() && !e.isEscape()) {
			campo.keyPressed(e); // a tecla do inventário também é letra
			return true;
		}
		return super.keyPressed(e);
	}
}
