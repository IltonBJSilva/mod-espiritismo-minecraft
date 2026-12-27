package net.mcreator.modespiritismominecraft.espiritismo.comercio;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Vinténs de cada jogador. Servem para comprar coisas e serviços da cidade; nunca moralidade, passe, prece ou atendimento espiritual:
 * "Dai gratuitamente o que gratuitamente recebestes" (O Evangelho segundo o Espiritismo, cap. XXVI).
 */
public final class Carteira {
	public static final int MAXIMO = 9_999_999;
	/** Câmbio: quanto se recebe por uma esmeralda e quanto custa uma. */
	public static final int COMPRA_ESMERALDA = 10, VENDE_ESMERALDA = 12;

	private Carteira() {
	}

	public static int saldo(Player p) {
		return p.getData(RegistroComercio.SALDO);
	}

	/** Vida nova: ninguém nasce devendo dinheiro. */
	public static void recomecar(Player p) {
		p.setData(RegistroComercio.DIVIDA, 0);
	}

	public static int divida(Player p) {
		return p.getData(RegistroComercio.DIVIDA);
	}

	private static void por(Player p, int v) {
		p.setData(RegistroComercio.SALDO, Math.clamp(v, 0, MAXIMO));
	}

	/** "1 vintém", "12 vinténs". */
	public static String nome(int v) {
		return v + (v == 1 ? " vintém" : " vinténs");
	}

	/** Entrada sem desconto (câmbio, depósito, venda desfeita). */
	public static void guardar(Player p, int v) {
		if (v > 0)
			por(p, (int) Math.min(MAXIMO, (long) saldo(p) + v));
	}

	/** Ganho de trabalho ou venda: metade abate o que ainda se deve. Devolve o que entrou na carteira. */
	public static int receber(Player p, int v, String motivo) {
		int abate = Math.min(divida(p), (v + 1) / 2);
		if (abate > 0)
			p.setData(RegistroComercio.DIVIDA, divida(p) - abate);
		guardar(p, v - abate);
		p.sendOverlayMessage(Component.literal("+" + nome(v - abate) + " · " + motivo + (abate > 0 ? " (" + abate + " foram para o conserto que você deve)" : "")).withStyle(ChatFormatting.GOLD));
		tocar(p, 1.3F);
		return v - abate;
	}

	/** Tira {@code v} se houver; false (sem mexer em nada) se faltar. */
	public static boolean pagar(Player p, int v) {
		if (v < 0 || saldo(p) < v)
			return false;
		por(p, saldo(p) - v);
		return true;
	}

	/** Cobra o que der e anota o resto como dívida, que os próximos ganhos abatem. Devolve quanto ficou devendo. */
	public static int cobrar(Player p, int v) {
		int agora = Math.min(saldo(p), v);
		pagar(p, agora);
		if (v > agora)
			p.setData(RegistroComercio.DIVIDA, Math.min(MAXIMO, divida(p) + v - agora));
		return v - agora;
	}

	/** Tira da carteira em cédulas e moedas; false se faltar. */
	public static boolean sacar(Player p, int v) {
		if (v <= 0 || v > 64 * 50 || !pagar(p, v))
			return false;
		for (var m : new MoedaItem[]{RegistroComercio.CEDULA_50.get(), RegistroComercio.CEDULA_10.get(), RegistroComercio.VINTEM.get()}) {
			if (v >= m.valor)
				p.getInventory().placeItemBackInInventory(new ItemStack(m, v / m.valor));
			v %= m.valor;
		}
		return true;
	}

	static void tocar(Player p, float tom) {
		p.level().playSound(null, p.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 0.5F, tom);
	}
}
