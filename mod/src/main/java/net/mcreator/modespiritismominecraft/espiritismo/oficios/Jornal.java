package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import org.jspecify.annotations.Nullable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;

import java.util.ArrayList;
import java.util.List;

/** O jornal do dia: só publica o que aconteceu de verdade neste mundo. */
final class Jornal {
	static final int PRECO = 2;

	private Jornal() {
	}

	/** Um fato recente para a reportagem, ou null se nada aconteceu. */
	static Cidades.@Nullable Noticia fato(ServerLevel l, Malha.Cidade c, RandomSource r) {
		List<Cidades.Noticia> v = new ArrayList<>(Cidades.noticias(l, new net.minecraft.world.phys.Vec3(c.x(), 0, c.z())));
		v.removeIf(n -> n.texto().startsWith("Reportagem") || n.texto().startsWith("A foto") || c.distancia(n.x(), n.z()) > c.raio());
		return v.isEmpty() ? null : v.get(r.nextInt(v.size()));
	}

	/** Na banca lê-se a capa de graça; levar o exemplar custa pouco. */
	static void banca(ServerPlayer p) {
		pagina(p, Folha.JORNAL, true);
	}

	static void ler(ServerPlayer p) {
		pagina(p, Folha.JORNAL, false);
	}

	static void pagina(ServerPlayer p, int estilo, boolean vende) {
		ServerLevel l = p.level();
		Malha.Cidade c = Enderecos.cidade(l, p.position());
		int hoje = Cidades.dia(l);
		Folha f = new Folha(estilo, estilo == Folha.JORNAL ? "Folha da Cidade" : "Notícias", (c == null ? "Edição da região" : c.nome()) + " · dia " + (hoje + 1), 0x5FA3A0);
		List<Cidades.Noticia> v = Cidades.noticias(l, p.position());
		if (v.isEmpty())
			f.texto("Dia calmo: nenhuma notícia por aqui. Às vezes essa é a melhor manchete.");
		for (int i = 0; i < Math.min(8, v.size()); i++) {
			Cidades.Noticia n = v.get(i);
			int d = hoje - n.dia();
			f.cartao(i == 0 ? "jornal" : "", d <= 0 ? "Hoje" : d == 1 ? "Ontem" : "Há " + d + " dias", n.texto());
		}
		if (c != null) {
			Bairro b = Bairro.de(l, c);
			f.cartao("", "O bairro", "Clima: " + b.nomeDoClima().toLowerCase(java.util.Locale.ROOT) + "." + (b.fase == Bairro.OBRA ? " " + Projetos.TIPOS[b.projeto].nome() + " está " + b.progresso + "% pronta." : b.fase == Bairro.VOTACAO ? " O destino do estacionamento vazio está em votação." : ""));
		}
		if (vende)
			f.cartao("jornal", "Levar um exemplar", Carteira.nome(PRECO)).botao("Comprar", "jornal", "", 0);
		f.mandar(p);
	}

	static void comprar(ServerPlayer p) {
		if (net.minecraft.core.BlockPos.betweenClosedStream(p.getBoundingBox().inflate(7, 3, 7)).noneMatch(b -> p.level().getBlockState(b).is(RegistroOficios.BANCA)))
			return;
		if (Carteira.pagar(p, PRECO))
			p.getInventory().placeItemBackInInventory(new ItemStack(RegistroOficios.JORNAL.get()));
		p.sendOverlayMessage(net.minecraft.network.chat.Component.literal("Você tem " + Carteira.nome(Carteira.saldo(p)) + "."));
	}
}
