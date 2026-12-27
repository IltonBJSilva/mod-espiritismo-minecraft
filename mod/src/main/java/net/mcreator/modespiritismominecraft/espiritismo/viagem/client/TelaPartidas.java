package net.mcreator.modespiritismominecraft.espiritismo.viagem.client;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.transito.client.TelaRua;
import net.mcreator.modespiritismominecraft.espiritismo.viagem.Viagem;

/** Painel da rodoviária: próxima partida, a passagem que se tem e as cidades para onde dá para ir. */
public final class TelaPartidas extends TelaRua {
	private static final int AZUL = 0x2F6F8E, LINHA = 25;
	private Viagem.Partidas q;
	private int pagina;

	private TelaPartidas(Viagem.Partidas q) {
		super("Rodoviária · " + q.cidade(), AZUL, 440, 232);
		this.q = q;
	}

	public static void receber(Viagem.Partidas q) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.screen instanceof TelaPartidas t)
			t.q = q;
		else
			mc.setScreen(new TelaPartidas(q));
	}

	@Override
	protected String canto() {
		return Carteira.nome(Carteira.saldo(minecraft.player));
	}

	private static String relogio(long ticks) {
		long s = Math.max(0, ticks / 20);
		return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
	}

	@Override
	protected void conteudo(GuiGraphicsExtractor g) {
		int x = px + 8, y = py + 32, w = 136, h = ph - 40, cx = x + w / 2;
		caixa(g, x, y, w, h);
		long agora = minecraft.level.getGameTime(), falta = q.partida() - agora;
		if (falta < 0)
			falta = Viagem.proxima(agora) - agora;
		if (!q.suspenso().isEmpty()) {
			meio(g, "Partidas suspensas", cx, y + 12, VERMELHO);
			int k = y + 28;
			for (var l : font.split(net.minecraft.network.chat.Component.literal(q.suspenso()), w - 16)) {
				g.text(font, l, cx - font.width(l) / 2, k, CLARO);
				k += 10;
			}
		} else {
			meio(g, q.naPlataforma() ? "Na plataforma! Sai em" : "Próxima partida em", cx, y + 10, SUAVE);
			String t = relogio(falta);
			g.pose().pushMatrix();
			g.pose().translate(cx, y + 24);
			g.pose().scale(3F, 3F);
			g.text(font, t, -font.width(t) / 2, 0, OURO, true);
			g.pose().popMatrix();
			meio(g, "depois, uma por minuto", cx, y + 54, SUAVE);
		}
		g.fill(x + 10, y + 70, x + w - 10, y + 71, 0x40FFFFFF);
		boolean tem = !q.bilhete().isEmpty();
		if (tem) { // a passagem
			int by = y + 80;
			g.fill(x + 10, by, x + w - 10, by + 40, 0xFFF3E9CF);
			g.fill(x + 10, by, x + w - 10, by + 12, 0xFF000000 | AZUL);
			for (int k = by + 2; k < by + 40; k += 5)
				g.fill(x + w - 30, k, x + w - 29, k + 3, 0x70304050);
			g.text(font, "PASSAGEM", x + 15, by + 2, 0xFFFFFFFF, false);
			var linhas = font.split(net.minecraft.network.chat.Component.literal(q.bilhete()), w - 46);
			for (int k = 0; k < Math.min(2, linhas.size()); k++)
				g.text(font, linhas.get(k), x + 15, by + 16 + k * 10, 0xFF26384A, false);
			meio(g, "Clique no ônibus parado", cx, y + 130, CLARO);
			meio(g, "para embarcar.", cx, y + 141, CLARO);
		} else {
			meio(g, "Escolha uma cidade", cx, y + 84, CLARO);
			meio(g, "e embarque na", cx, y + 95, CLARO);
			meio(g, "plataforma.", cx, y + 106, CLARO);
		}
		meio(g, "Sem dinheiro, é grátis.", cx, y + h - 26, VERDE);
		meio(g, "Seus bichos vão junto.", cx, y + h - 15, SUAVE);

		int lx = x + w + 8, lw = px + pw - 8 - lx, n = q.destinos().size(), cabem = Math.max(1, (h - 24) / LINHA), paginas = Math.max(1, (n + cabem - 1) / cabem);
		pagina = Math.clamp(pagina, 0, paginas - 1);
		caixa(g, lx, y, lw, h);
		g.text(font, "Destinos", lx + 10, y + 7, CLARO);
		if (paginas > 1) {
			String s = pagina + 1 + "/" + paginas;
			botao(g, lx + lw - 74, y + 4, 16, 14, "<", AZUL, pagina > 0, () -> pagina--);
			g.text(font, s, lx + lw - 40 - font.width(s) / 2, y + 7, SUAVE);
			botao(g, lx + lw - 22, y + 4, 16, 14, ">", AZUL, pagina < paginas - 1, () -> pagina++);
		}
		if (n == 0)
			meio(g, "Nenhuma cidade alcançável daqui.", lx + lw / 2, y + h / 2 - 4, SUAVE);
		int saldo = Carteira.saldo(minecraft.player);
		for (int i = 0; i < cabem && pagina * cabem + i < n; i++) {
			Viagem.Destino d = q.destinos().get(pagina * cabem + i);
			int ly = y + 22 + i * LINHA;
			boolean meu = tem && d.rx() == q.brx() && d.rz() == q.brz();
			g.fill(lx + 5, ly, lx + lw - 5, ly + LINHA - 2, meu ? 0x702F9E6F : em(lx + 5, ly, lw - 10, LINHA - 2) ? 0x38FFFFFF : 0x18FFFFFF);
			g.fill(lx + 5, ly, lx + 7, ly + LINHA - 2, 0xFF000000 | (d.conhecida() ? 0xF0D48A : AZUL));
			int bw = 62;
			g.text(font, caber(d.nome(), lw - bw - 26), lx + 12, ly + 3, d.conhecida() ? OURO : CLARO);
			g.text(font, caber(km(d.distancia()) + " a " + d.rumo() + (d.metropole() ? " · metrópole" : "") + (d.conhecida() ? " · já visitada" : ""), lw - bw - 26), lx + 12, ly + 13, SUAVE);
			botao(g, lx + lw - bw - 9, ly + 4, bw, 15, meu ? "Comprada" : saldo < d.preco() ? "Grátis" : Carteira.nome(d.preco()), saldo < d.preco() ? 0x3E8A5A : AZUL, !meu && q.suspenso().isEmpty(),
					() -> ClientPacketDistributor.sendToServer(new Viagem.Comprar(d.rx(), d.rz())));
		}
	}

	private static String km(int blocos) {
		return blocos < 1000 ? blocos + " blocos" : blocos / 1000 + "." + String.format("%03d", blocos % 1000) + " blocos";
	}
}
