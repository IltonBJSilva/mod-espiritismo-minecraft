package net.mcreator.modespiritismominecraft.espiritismo.cutscene;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.level.Level;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.AerobusEntity;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.VooAerobus;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.estado.EstadoEspiritual;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;

import java.util.List;

/** Liga cada cena ao momento do jogo em que ela acontece, e protege quem está assistindo. */
@EventBusSubscriber
public final class Gatilhos {
	/** Fôlego entre uma cena e outra. */
	private static final int INTERVALO = 20 * 20, ANTES_DO_REENCONTRO = 90 * 20;
	/** Trechos de rota que ainda faltam, no mínimo, para a cena do aeróbus caber na viagem. */
	private static final int FALTA_DE_VIAGEM = 150;

	/** Nas gravações automáticas (robô) as cenas só tocam quando o roteiro da gravação pede. */
	private static volatile boolean automaticas = System.getProperty("espiritismo.robo") == null;

	private Gatilhos() {
	}

	public static void automaticas(boolean sim) {
		automaticas = sim;
	}

	@EventBusSubscriber
	public static final class Preparo {
		@SubscribeEvent
		public static void preparar(FMLCommonSetupEvent event) {
			event.enqueueWork(() -> Estados.AO_MUDAR.add((jogador, antes) -> {
				if (jogador instanceof ServerPlayer p)
					mudouEstado(p, antes, Estados.get(p));
			}));
		}
	}

	private static void pedir(ServerPlayer p, Cutscene c, int espera) {
		if (automaticas)
			Cutscenes.tocar(p, c, c == Cutscene.REENCONTRO ? familiar(p) : Ancoras.Dados.NENHUM, espera);
	}

	// ================================================================ Momentos

	/** Antes das boas-vindas do núcleo, que marcam a história como começada. */
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void entrou(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer p && p.level().dimension() == Level.OVERWORLD && !p.getData(Moralidade.RECARGAS).containsKey("historia_inicio"))
			pedir(p, Cutscene.ABERTURA, 30);
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void renasceu(PlayerEvent.PlayerRespawnEvent event) {
		if (event.getEntity() instanceof ServerPlayer p && p.level().dimension() == Planos.NOSSO_LAR && !event.isEndConquered())
			pedir(p, Cutscene.DESPERTAR, 10);
	}

	private static void mudouEstado(ServerPlayer p, EstadoEspiritual antes, EstadoEspiritual agora) {
		ResourceKey<Level> d = p.level().dimension();
		if (antes == EstadoEspiritual.REENCARNANDO && agora == EstadoEspiritual.ENCARNADO_ESTAVEL && d == Level.OVERWORLD)
			pedir(p, Cutscene.RENASCIMENTO, 10);
		else if (antes == EstadoEspiritual.EM_RESGATE && agora == EstadoEspiritual.EM_ACOLHIMENTO && d == Planos.UMBRAL)
			pedir(p, Cutscene.SOCORRO, 10);
	}

	/** Uma vez por segundo: as cenas que dependem de onde o jogador está. */
	@SubscribeEvent
	public static void aoTick(PlayerTickEvent.Post event) {
		if (!automaticas || !(event.getEntity() instanceof ServerPlayer p) || (p.tickCount + p.getId()) % 20 != 0 || p.tickCount < 60 || Cutscenes.ocupado(p) || !Cutscenes.livre(p))
			return;
		ServerLevel l = p.level();
		if (l.dimension() == Planos.NOSSO_LAR)
			nossoLar(p, l);
		else if (l.dimension() == Planos.UMBRAL) {
			if (!Cutscenes.jaViu(p, Cutscene.UMBRAL))
				pedir(p, Cutscene.UMBRAL, 0);
		} else if (l.dimension() == Level.OVERWORLD && !Cutscenes.jaViu(p, Cutscene.CIDADE) && Cutscenes.descanso(p) > INTERVALO && l.canSeeSky(p.blockPosition().above())) {
			var c = Metropoles.em(l, p.blockPosition());
			if (c != null && c.metropole())
				pedir(p, Cutscene.CIDADE, 0);
		}
	}

	private static void nossoLar(ServerPlayer p, ServerLevel l) {
		if (p.getVehicle() instanceof AerobusEntity a) {
			if (!Cutscenes.jaViu(p, Cutscene.AEROBUS) && a.voo() != null && a.voo().fase() == VooAerobus.Fase.PERCURSO && a.voo().falta() > FALTA_DE_VIAGEM)
				pedir(p, Cutscene.AEROBUS, 0);
			return;
		}
		if (Cutscenes.descanso(p) < INTERVALO)
			return;
		if (!Cutscenes.jaViu(p, Cutscene.GABINETE)) {
			BlockPos g = ColoniaApi.local(l, "governadoria_gabinete");
			if (g != null && Math.abs(g.getY() - p.getY()) < 3 && p.distanceToSqr(g.getX(), p.getY(), g.getZ()) < 11 * 11) {
				pedir(p, Cutscene.GABINETE, 0);
				return;
			}
		}
		if (!l.canSeeSky(p.blockPosition().above()) || !ColoniaApi.dentroDaMuralha(l, p.blockPosition()))
			return;
		if (!Cutscenes.jaViu(p, Cutscene.CHEGADA))
			pedir(p, Cutscene.CHEGADA, 0);
		else if (!Cutscenes.jaViu(p, Cutscene.REENCONTRO) && Estados.get(p) == EstadoEspiritual.EM_NOSSO_LAR && Cutscenes.descanso(p) > ANTES_DO_REENCONTRO)
			pedir(p, Cutscene.REENCONTRO, 0);
	}

	/** Quem espera o jogador em Nosso Lar: sempre a mesma pessoa para ele. */
	static Ancoras.Dados familiar(ServerPlayer p) {
		boolean avo = (p.getUUID().getLeastSignificantBits() & 1) == 0;
		String pele = ModEspiritismoMinecraftMod.MODID + ":textures/";
		return new Ancoras.Dados(List.of(), -1, (avo ? "Sua avó" : "Seu avô") + "|Você demorou. Que bom que demorou.", pele + (avo ? "populacao/benedita.png" : "populacao/sebastiao.png"));
	}

	// ================================================================ Proteção

	/** Nada machuca quem assiste, exceto o que nunca respeita proteção (o vazio e os comandos). */
	@SubscribeEvent
	public static void dano(EntityInvulnerabilityCheckEvent event) {
		if (event.getEntity() instanceof ServerPlayer p && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) && Cutscenes.protegido(p))
			event.setInvulnerable(true);
	}

	@SubscribeEvent
	public static void alvo(LivingChangeTargetEvent event) {
		if (event.getNewAboutToBeSetTarget() instanceof ServerPlayer p && Cutscenes.emCena(p))
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void morreu(LivingDeathEvent event) {
		if (event.getEntity() instanceof ServerPlayer p)
			Cutscenes.morreu(p);
	}

	/** Antes do salvamento, para o jogador ficar guardado no lugar certo. */
	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void saiu(PlayerEvent.PlayerLoggedOutEvent event) {
		if (event.getEntity() instanceof ServerPlayer p)
			Cutscenes.saiu(p);
	}

	@SubscribeEvent
	public static void tick(ServerTickEvent.Post event) {
		Cutscenes.tick(event.getServer());
	}

	@SubscribeEvent
	public static void parou(ServerStoppedEvent event) {
		Cutscenes.limpar();
	}

	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("cenas").executes(c -> {
			Cutscenes.abrirLista(c.getSource().getPlayerOrException());
			return 1;
		}));
	}
}
