package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import org.jspecify.annotations.Nullable;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;

/** Porta de entrada para as outras áreas: profissão, reputação e clima do bairro. Tudo no servidor. */
public final class OficiosApi {
	private static final String[] FAMA = {"Rosto novo", "Rosto conhecido", "Gente de confiança", "Gente da casa", "Orgulho do bairro"};

	private OficiosApi() {
	}

	/** "Taxista", "Docente"... ou "" para quem não escolheu. */
	public static String profissao(Player p) {
		Profissao o = Carreira.de(p).profissao();
		return o == null ? "" : o.nome;
	}

	@Nullable
	public static Profissao qual(Player p) {
		return Carreira.de(p).profissao();
	}

	/** Prática na profissão atual, de 0 a 4. */
	public static int nivel(Player p) {
		Carreira c = Carreira.de(p);
		return c.nivel(c.profissao());
	}

	public static boolean emTurno(Player p) {
		return Carreira.de(p).turno >= 0;
	}

	/** Reputação (0 a 100) na cidade em que o jogador está; 0 fora de cidade grande. */
	public static int reputacao(ServerPlayer p) {
		Malha.Cidade c = Enderecos.cidade(p.level(), p.position());
		return c == null ? 0 : reputacao(p, Enderecos.chave(c));
	}

	public static int reputacao(Player p, String cidade) {
		return Carreira.de(p).reputacao.getOrDefault(cidade, 0);
	}

	public static String fama(int reputacao) {
		return FAMA[reputacao >= 80 ? 4 : reputacao >= 45 ? 3 : reputacao >= 20 ? 2 : reputacao >= 5 ? 1 : 0];
	}

	/** Um bem (ou mal) feito à vista de todos na cidade em que o jogador está. */
	public static void somarReputacao(ServerPlayer p, int v) {
		Malha.Cidade c = Enderecos.cidade(p.level(), p.position());
		if (c != null)
			somarReputacao(p, Enderecos.chave(c), v);
	}

	public static void somarReputacao(Player p, String cidade, int v) {
		Carreira.de(p).reputacao.merge(cidade, Math.max(0, v), (a, b) -> Math.clamp(a + v, 0, 100));
		Carreira.salvar(p);
	}

	/** Clima do bairro (0 a 100; 50 é um dia comum), ou 50 fora de cidade grande. */
	public static int clima(ServerLevel l, Vec3 onde) {
		Malha.Cidade c = Enderecos.cidade(l, onde);
		return c == null ? 50 : Bairro.de(l, c).clima;
	}

	/** Melhora ou piora o clima do bairro em volta de {@code onde}. */
	public static void somarClima(ServerLevel l, Vec3 onde, int v) {
		Malha.Cidade c = Enderecos.cidade(l, onde);
		if (c != null) {
			Bairro.de(l, c).clima(v);
			Bairro.salvar(l);
		}
	}
}
