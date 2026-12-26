package net.mcreator.modespiritismominecraft.espiritismo.transito;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.LinhaOnibus;

import java.util.List;

/** Ônibus de linha: segue o circuito, para nos pontos, leva até quatro jogadores e ninguém desce em movimento. */
public class OnibusEntity extends CarroTransitoEntity {
	public static final int TARIFA = 3;
	private static final int JOGADORES = 4, PARADO = 120;
	private LinhaOnibus linha;
	/** Ponto para onde vai (ou em que está) e quando sai dele. */
	private int ponto;
	private long partida;
	private int noPonto;
	private boolean pedido, marcado;

	public OnibusEntity(EntityType<? extends OnibusEntity> tipo, Level level) {
		super(tipo, level);
	}

	void preparar(LinhaOnibus linha, int ponto, long partida) {
		this.linha = linha;
		this.ponto = ponto;
		this.partida = partida;
	}

	public int ponto() {
		return ponto;
	}

	public LinhaOnibus linha() {
		return linha;
	}

	public boolean noPonto() {
		return noPonto > 0;
	}

	@Override
	public void tick() {
		if (level() instanceof ServerLevel l && linha != null)
			servir(l);
		super.tick();
	}

	private void servir(ServerLevel l) {
		for (Entity e : List.copyOf(getPassengers()))
			if (e instanceof ServerPlayer p) {
				if (p.isShiftKeyDown() && noPonto == 0) { // em movimento, Shift puxa a cordinha
					p.setShiftKeyDown(false);
					if (!pedido) {
						pedido = true;
						l.playSound(null, blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.NEUTRAL, 0.7F, 1.4F);
					}
				}
				if (tickCount % 20 == 0) {
					int d = Onibus.destino(p);
					p.sendOverlayMessage(Component.literal(noPonto > 0 ? linha.nome(ponto) + " · Shift para descer"
							: (pedido || d == ponto ? "Descendo em: " : "Próximo ponto: ") + linha.nome(ponto) + (pedido || d >= 0 ? "" : " · Shift para descer nele")).withStyle(ChatFormatting.AQUA));
				}
			}
		if (noPonto == 0) {
			if (!marcado && tickCount % 10 == 0)
				marcado = pararEm(l, linha.parada(ponto, getY()), 150);
			if (marcado && chegou())
				chegar(l);
			return;
		}
		noPonto++;
		if (noPonto > PARADO && (countPlayerPassengers() > 0 || l.getGameTime() >= partida)) {
			noPonto = 0;
			marcado = false;
			ponto = (ponto + 1) % linha.pontos();
			partida = Onibus.proxima(l, ponto);
			seguirViagem();
		}
	}

	private void chegar(ServerLevel l) {
		noPonto = 1;
		l.playSound(null, blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.NEUTRAL, 0.4F, 1.5F);
		trocarGente();
		for (Entity e : List.copyOf(getPassengers()))
			if (e instanceof ServerPlayer p && (pedido || Onibus.destino(p) == ponto)) {
				Onibus.destino(p, -1);
				p.stopRiding();
			}
		pedido = false;
	}

	// ================================================================ Passageiros

	/** Os quatro primeiros bancos ficam livres para quem joga. */
	@Override
	public String[] ocupantes() {
		String[] o = super.ocupantes();
		for (int i = 1; i <= JOGADORES; i++)
			o[i] = "";
		return o;
	}

	@Override
	protected boolean canAddPassenger(Entity e) {
		return e instanceof Player && getPassengers().size() < JOGADORES;
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand, Vec3 onde) {
		if (hand != InteractionHand.MAIN_HAND || player.getVehicle() == this)
			return InteractionResult.PASS;
		if (!(player instanceof ServerPlayer p))
			return InteractionResult.SUCCESS;
		if (velocidade() > 0) {
			aviso(p, "Espere o ônibus parar no ponto.");
			return InteractionResult.SUCCESS_SERVER;
		}
		if (!p.startRiding(this)) {
			aviso(p, "Este está cheio. O próximo já vem.");
			return InteractionResult.SUCCESS_SERVER;
		}
		aviso(p, Carteira.pagar(p, TARIFA) ? "Passagem: " + Carteira.nome(TARIFA) : "Gratuidade: boa viagem!");
		return InteractionResult.SUCCESS_SERVER;
	}

	private static void aviso(ServerPlayer p, String t) {
		p.sendOverlayMessage(Component.literal(t).withStyle(ChatFormatting.AQUA));
	}

	@Override
	protected void positionRider(Entity e, Entity.MoveFunction mover) {
		int i = getPassengers().indexOf(e);
		if (i < 0)
			return;
		Vec3 a = position().add(modelo().assento(i + 1, getYRot()));
		mover.accept(e, a.x, a.y - e.getVehicleAttachmentPoint(this).y, a.z);
		if (level().isClientSide()) { // o olhar acompanha a curva
			float d = Mth.wrapDegrees(getYRot() - yRotO);
			e.setYRot(e.getYRot() + d);
			e.setYHeadRot(e.getYHeadRot() + d);
		}
	}

	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity e) {
		return linha != null && noPonto > 0 ? linha.calcada(ponto, getY()) : position().add(rumo().cross(new Vec3(0, 1, 0)).scale(3.6));
	}

	/** Quem sair do mundo a bordo volta em pé, na rua: o ônibus nunca é salvo. */
	@Override
	public boolean hasExactlyOnePlayerPassenger() {
		return false;
	}
}
