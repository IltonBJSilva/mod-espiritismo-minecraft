package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import org.jspecify.annotations.Nullable;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Batidas;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Bombeiros;
import net.mcreator.modespiritismominecraft.espiritismo.transito.ModeloCarro;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Viatura;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** 190, 192 e 193: se o socorro já está a caminho, avisa; senão manda a viatura, e alguém desce para ajudar de verdade. */
@EventBusSubscriber
public final class Emergencia {
	private static final class Chamado {
		int numero, t, fase; // 0 vem, 1 anda até o jogador, 2 atende, 3 volta
		@Nullable Viatura carro;
		@Nullable FiguraEntity figura;
		Pessoa quem;
		Vec3 desce;
		boolean resolvido;
	}

	private static final Map<UUID, Chamado> ABERTOS = new HashMap<>();

	private Emergencia() {
	}

	/** Fase do chamado deste jogador (0 a 3), ou -1 (robô). */
	public static int fase(ServerPlayer p) {
		Chamado c = ABERTOS.get(p.getUUID());
		return c == null ? -1 : c.fase;
	}

	static void ligar(ServerPlayer p, int n) {
		if (n != 190 && n != 192 && n != 193 || Servicos.contar(p, RegistroOficios.CELULAR.get()) == 0)
			return;
		Folha.fechar(p);
		String icone = n == 192 ? "maleta_socorro" : "celular";
		Vec3 o = n == 192 && !Batidas.etapa().isEmpty() ? Batidas.onde() : n == 193 && !Bombeiros.etapa().isEmpty() ? Bombeiros.onde() : null;
		if (o != null && o.distanceTo(p.position()) < 120) {
			Canal.cartao(p, icone, "Central " + n, "Já temos equipe a caminho dessa ocorrência. Obrigado por ligar!".replace("Obrigado", "Agradecemos"));
			return;
		}
		if (ABERTOS.containsKey(p.getUUID())) {
			Canal.cartao(p, icone, "Central " + n, "Já há uma equipe indo até você.");
			return;
		}
		Chamado c = new Chamado();
		c.numero = n;
		c.carro = Viatura.mandar(p.level(), p.position(), n == 190 ? ModeloCarro.POLICIA : n == 192 ? ModeloCarro.AMBULANCIA : ModeloCarro.BOMBEIROS, 0xFFFFFF, false);
		if (c.carro == null) {
			Canal.cartao(p, icone, "Central " + n, "Não há rua para a equipe chegar aí. Vá para perto de uma rua da cidade e ligue de novo.");
			return;
		}
		String sexo = p.getRandom().nextBoolean() ? "_f_" : "_m_";
		c.quem = Pessoa.de(7400 + p.getRandom().nextInt(80), (n == 190 ? "policial" : n == 192 ? "saude" : "bombeiro") + sexo + p.getRandom().nextInt(2)).naFuncao(n == 190 ? "policial do bairro" : n == 192 ? "socorrista" : "do corpo de bombeiros");
		ABERTOS.put(p.getUUID(), c);
		Canal.cartao(p, icone, "Central " + n, "Equipe a caminho. Fique onde está, em lugar seguro.");
	}

	@SubscribeEvent
	public static void aoPassar(PlayerTickEvent.Post e) {
		if (!(e.getEntity() instanceof ServerPlayer p) || !(ABERTOS.get(p.getUUID()) instanceof Chamado c))
			return;
		c.t++;
		if (!andar(p, c)) {
			ABERTOS.remove(p.getUUID());
			if (c.figura != null)
				c.figura.discard();
			c.carro.embora();
		}
	}

	private static void fase(Chamado c, int f) {
		c.fase = f;
		c.t = 0;
	}

	private static boolean andar(ServerPlayer p, Chamado c) {
		if (!p.isAlive() || c.carro.sumiu() || p.distanceTo(c.carro.entidade()) > 260 && c.fase > 0)
			return false;
		if (c.figura != null)
			c.figura.manter(60);
		switch (c.fase) {
			case 0 -> {
				c.carro.passar();
				if (!c.carro.chegou())
					return c.t < 1600;
				c.desce = c.carro.porta(p.position());
				c.figura = FiguraEntity.criar(p.level(), c.desce, 0, c.quem, FiguraEntity.Pose.EM_PE, false);
				if (c.figura == null)
					return false;
				c.figura.papel(q -> {
					if (q == p && !c.resolvido)
						falar(p, c);
					else
						Rodas.balao(c.figura, "Tudo sob controle por aqui.", 60, 0);
				});
				fase(c, 1);
			}
			case 1 -> {
				Vec3 u = p.position().subtract(c.figura.position());
				if (u.horizontalDistance() < 3) {
					c.figura.ir(null, 0);
					c.figura.olhar(p.position());
					fase(c, 2);
					falar(p, c);
				} else if (c.t % 10 == 1)
					c.figura.ir(c.figura.position().add(u.normalize().scale(u.horizontalDistance() - 2.2)), 0.2);
				return c.t < 1200;
			}
			case 2 -> {
				if (c.resolvido && c.t > 40) {
					c.figura.ir(c.desce, 0.15);
					fase(c, 3);
				}
				return c.t < 1200;
			}
			default -> {
				return !c.figura.parada() && c.t < 400 || c.t < 40;
			}
		}
		return true;
	}

	private static void falar(ServerPlayer p, Chamado c) {
		Conversas.roteiro(p, c.figura, c.quem, c.quem.trabalho(), () -> {
			boolean ferido = p.getHealth() < p.getMaxHealth() || !p.getActiveEffects().isEmpty(), fogo = c.numero == 193 && !fogos(p).isEmpty();
			String oi = switch (c.numero) {
				case 190 -> "Recebi seu chamado. Está tudo bem com você?";
				case 192 -> ferido ? "Calma, já estou aqui. Vou cuidar disso." : "Recebi seu chamado. Quem precisa de ajuda?";
				default -> fogo ? "Já vi o fogo. Afaste-se um pouco, por favor." : "Não vejo fogo daqui. O que houve?";
			};
			return new Dialogo.Quadro(oi, "", 0, List.of(Falas.op(Atitude.SINCERA, c.numero == 193 && fogo ? "Pode apagar, estou longe." : ferido && c.numero == 192 ? "Obrigado. Pode cuidar.".replace("Obrigado", "Ainda bem que veio") : "Eu me assustei. Pode olhar em volta comigo?", () -> resolver(p, c)),
					Falas.op(Atitude.CURIOSA, "Só queria saber se vocês vinham mesmo.", () -> {
						c.resolvido = true;
						return new Dialogo.Quadro("Vimos, sempre. Mas enquanto eu venho aqui, outra pessoa espera. Conto com você, está bem?", "O número é para quando alguém precisa.", 0, List.of());
					})));
		});
	}

	private static List<BlockPos> fogos(ServerPlayer p) {
		return BlockPos.betweenClosedStream(p.blockPosition().offset(-10, -4, -10), p.blockPosition().offset(10, 8, 10)).filter(b -> p.level().getBlockState(b).getBlock() instanceof BaseFireBlock).map(BlockPos::immutable).toList();
	}

	private static Dialogo.Quadro resolver(ServerPlayer p, Chamado c) {
		c.resolvido = true;
		ServerLevel l = p.level();
		String r;
		if (c.numero == 192) {
			p.setHealth(p.getMaxHealth());
			p.removeAllEffects();
			p.clearFire();
			l.sendParticles(ParticleTypes.HEART, p.getX(), p.getY() + 1.6, p.getZ(), 6, 0.4, 0.3, 0.4, 0);
			r = "Pronto, está tudo em ordem. Beba água, descanse e não pule de telhado, combinado?";
		} else if (c.numero == 193) {
			List<BlockPos> v = fogos(p);
			for (BlockPos b : v) {
				l.setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
				l.sendParticles(ParticleTypes.CLOUD, b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.01);
			}
			p.clearFire();
			r = v.isEmpty() ? "Olhei tudo: nada queimando. Melhor um alarme à toa do que um incêndio sem aviso." : "Fogo apagado. Fez bem em ligar logo.";
		} else {
			List<net.minecraft.world.entity.monster.Monster> v = l.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, p.getBoundingBox().inflate(24));
			v.forEach(m -> {
				l.sendParticles(ParticleTypes.POOF, m.getX(), m.getY() + 1, m.getZ(), 8, 0.3, 0.5, 0.3, 0.01);
				m.discard();
			});
			r = v.isEmpty() ? "Dei uma volta com os olhos e está tudo calmo. Fico por perto mais um pouco." : "Afastei o que rondava por aqui. Pode ir em paz.";
		}
		return new Dialogo.Quadro(r, "", 0, List.of());
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent e) {
		ABERTOS.clear();
	}
}
