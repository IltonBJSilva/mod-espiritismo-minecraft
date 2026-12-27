package net.mcreator.modespiritismominecraft.espiritismo.viagem;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.imprevistos.Apagoes;
import net.mcreator.modespiritismominecraft.espiritismo.imprevistos.Obras;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.LinhaOnibus;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;

/** Transporte e imprevistos da cidade: obra não fecha a rua do metrô nem a da rodoviária, e sem luz a estação para. */
final class Ligacoes {
	private Ligacoes() {
	}

	static void registrar() {
		Obras.RESERVAS.add(Ligacoes::reservada);
	}

	private static boolean reservada(ServerLevel l, Urbanismo u, int i, int j, Direction d) {
		Malha.Cidade c = u.cidade;
		LinhaOnibus o = LinhaOnibus.de(c);
		Integer chao = o == null ? null : o.chao(l);
		if (chao == null)
			return false;
		for (int k = 0; k < Metro.planta(c, chao).size(); k++) {
			Metro.Viva v = Metro.viva(l, c, chao, k);
			if (!v.semLugar() && naRua(u, i, j, d, v.est().ponto(Estacao.MEIO, 0, 8)))
				return true;
		}
		Terminal t = Terminal.de(c, chao);
		return t != null && passa(t, u, i, j, d);
	}

	/** O ônibus de viagem usa esta rua para entrar na rodoviária ou sair dela? */
	static boolean passa(Terminal t, Urbanismo u, int i, int j, Direction d) {
		for (Vec3[] caminho : new Vec3[][]{t.chegada, t.saida})
			for (Vec3 p : caminho)
				if (naRua(u, i, j, d, p))
					return true;
		return false;
	}

	/** O ponto fica na rua que sai do cruzamento (i, j) na direção {@code d}, sem contar os próprios cruzamentos? */
	static boolean naRua(Urbanismo u, int i, int j, Direction d, Vec3 p) {
		double x = p.x - u.mundoX(i * Urbanismo.QUADRA) - 0.5, z = p.z - u.mundoZ(j * Urbanismo.QUADRA) - 0.5;
		double ao = x * d.getStepX() + z * d.getStepZ(), a = Math.abs(x * d.getStepZ()) + Math.abs(z * d.getStepX());
		return ao > Urbanismo.MEIA_RUA && ao < Urbanismo.QUADRA - Urbanismo.MEIA_RUA && a < Urbanismo.MEIA_RUA;
	}

	/** "" se há energia nas duas entradas da estação. */
	static String semLuz(ServerLevel l, Estacao e) {
		for (int n = 0; n < 2; n++)
			if (Apagoes.semLuz(l, e.entrada(n).getX(), e.entrada(n).getZ()))
				return "Falta de luz na região.";
		return "";
	}

	/** Há uma obra na rua sobre este lugar? A estação espera a obra acabar para nascer. */
	static boolean emObra(ServerLevel l, Estacao e) {
		Vec3 p = e.ponto(Estacao.MEIO, 0, 8);
		return Obras.em(l, p.x, p.z) != null;
	}
}
