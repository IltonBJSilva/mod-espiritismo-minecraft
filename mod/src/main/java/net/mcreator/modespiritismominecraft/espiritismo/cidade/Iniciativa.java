package net.mcreator.modespiritismominecraft.espiritismo.cidade;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Motivo;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.transito.ConfigTransito;
import net.mcreator.modespiritismominecraft.espiritismo.transito.PedestreEntity;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Transito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

/** Os moradores também procuram o jogador: quem já confia nele atravessa a rua para falar, pedir, convidar ou agradecer. */
@EventBusSubscriber
public final class Iniciativa {
	/** Confiança a partir da qual alguém toma a iniciativa. */
	public static final int AMIGO = 25;
	private static final int ENTRE = 3600, VARIA = 3600;
	private static final Map<UUID, Long> PROXIMA = new HashMap<>();

	private Iniciativa() {
	}

	@SubscribeEvent
	public static void aoPassarTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel l) || l.getGameTime() % 100 != 41 || !ConfigTransito.iniciativa())
			return;
		long agora = l.getGameTime();
		for (ServerPlayer p : List.copyOf(l.players())) {
			Long q = PROXIMA.get(p.getUUID());
			if (q == null || q - agora > ENTRE + VARIA)
				PROXIMA.put(p.getUUID(), agora + 1200);
			else if (agora >= q && !p.isSpectator() && !p.isPassenger() && Estados.encarnado(p) && Metropoles.em(l, p.blockPosition()) != null && procurar(p, null) != null)
				PROXIMA.put(p.getUUID(), agora + ENTRE + l.getRandom().nextInt(VARIA));
		}
	}

	/** Alguém vai até o jogador; null se ninguém tem motivo ou não há calçada livre por perto. */
	@Nullable
	public static PedestreEntity procurar(ServerPlayer p, @Nullable Motivo forcado) {
		ServerLevel l = p.level();
		RandomSource r = l.getRandom();
		Pessoa quem = forcado == null || forcado == Motivo.GRATIDAO ? Hospital.querAgradecer(l, p) : null;
		Motivo m = quem != null ? Motivo.GRATIDAO : forcado;
		if (quem == null) {
			List<Long> amigos = new ArrayList<>(p.getData(RegistroConvivio.VINCULOS).amigos(AMIGO));
			amigos.removeIf(id -> Hospital.internado(l, id) || !Cidades.mora(l, p.position(), id));
			if (!amigos.isEmpty())
				quem = Pessoa.de(amigos.get(r.nextInt(amigos.size())));
			else if (forcado != null) // ferramenta de testes: qualquer morador
				quem = Cidades.sortear(l, p.position(), r, id -> Hospital.internado(l, id));
			else
				return null;
		}
		if (m == null) {
			Motivo[] v = {Motivo.CUMPRIMENTO, Motivo.PEDIDO, Motivo.APRESENTAR, Motivo.CONVITE};
			m = v[r.nextInt(Festas.podeConvidar(p) ? 4 : 3)];
		}
		PedestreEntity e = naRua(l, p, quem);
		if (e == null)
			e = Transito.trazer(p, quem);
		if (e != null)
			e.procurar(p, m);
		return e;
	}

	@Nullable
	private static PedestreEntity naRua(ServerLevel l, ServerPlayer p, Pessoa quem) {
		for (PedestreEntity e : l.getEntitiesOfClass(PedestreEntity.class, p.getBoundingBox().inflate(40, 4, 40)))
			if (e.pessoa() != null && e.pessoa().id() == quem.id())
				return e;
		return null;
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		PROXIMA.clear();
	}
}
