package net.mcreator.modespiritismominecraft.espiritismo.comercio;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.Objetivo;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Gps;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Tipo;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** O serviço das lojas: levar uma encomenda pela cidade, com o GPS, até quem espera na porta. Chegar no prazo rende gorjeta. */
@EventBusSubscriber
public final class Entregas {
	public static final int POR_DIA = 8;

	/** @param prazo tempo de jogo até quando há gorjeta */
	public record Entrega(int x, int y, int z, String lugar, int paga, long prazo, long quem) {
		static final Codec<Entrega> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("x").forGetter(Entrega::x), Codec.INT.fieldOf("y").forGetter(Entrega::y), Codec.INT.fieldOf("z").forGetter(Entrega::z),
				Codec.STRING.fieldOf("lugar").forGetter(Entrega::lugar), Codec.INT.fieldOf("paga").forGetter(Entrega::paga), Codec.LONG.fieldOf("prazo").forGetter(Entrega::prazo), Codec.LONG.fieldOf("quem").forGetter(Entrega::quem))
				.apply(i, Entrega::new));

		public boolean vazia() {
			return paga == 0;
		}

		Vec3 ponto() {
			return new Vec3(x + 0.5, y, z + 0.5);
		}
	}

	static final Entrega NENHUMA = new Entrega(0, 0, 0, "", 0, 0, 0);
	/** Quem espera na porta, por jogador. */
	private static final Map<UUID, FiguraEntity> ESPERANDO = new HashMap<>();
	private static final Map<UUID, int[]> FEITAS = new HashMap<>();

	private Entregas() {
	}

	public static Entrega atual(ServerPlayer p) {
		return p.getData(RegistroComercio.ENTREGA);
	}

	private static int feitas(ServerPlayer p) {
		int dia = Cidades.dia(p.level());
		int[] f = FEITAS.computeIfAbsent(p.getUUID(), k -> new int[]{dia, 0});
		if (f[0] != dia) {
			f[0] = dia;
			f[1] = 0;
		}
		return f[1];
	}

	static int pagamento(double distancia) {
		return 12 + (int) (distancia / 9);
	}

	/** A próxima encomenda desta loja para este jogador, ou null (fora de cidade grande ou já trabalhou bastante hoje). */
	static Entrega proposta(ServerPlayer p, BlockPos loja) {
		ServerLevel l = p.level();
		Malha.Cidade c = Metropoles.em(l, loja);
		int n = feitas(p);
		if (c == null || n >= POR_DIA)
			return null;
		Urbanismo u = Urbanismo.de(c);
		List<Entrega> r = new ArrayList<>();
		int y = Metropoles.piso(l, c) + 1;
		for (Urbanismo.Lote o : u.lotes) {
			int fx = o.frente().getStepX(), fz = o.frente().getStepZ();
			int a = o.u() + o.a() / 2 + fx * (o.a() / 2 + 1), b = o.v() + o.b() / 2 + fz * (o.b() / 2 + 1), x = u.mundoX(a), z = u.mundoZ(b);
			double d = Math.hypot(x - loja.getX(), z - loja.getZ());
			if (d < 70 || d > 420 || o.modelo() == net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo.ESTACIONAMENTO)
				continue;
			boolean vertical = fx != 0;
			String nome = o.modelo().id.startsWith("casa_") && Tipo.de(o.modelo()) == null ? "Casa" : Tipo.nome(o.modelo());
			r.add(new Entrega(x, y, z, nome + ", " + u.nomeDaRua(vertical, Math.round((vertical ? a : b) / (float) Urbanismo.QUADRA)), pagamento(d), (long) (d * 6) + 1200, 0));
		}
		if (r.isEmpty())
			return null;
		return r.get(Loja.sorte(loja.asLong(), Cidades.dia(l), 7000 + n * 31 + p.getUUID().hashCode() % 997, r.size()));
	}

	static boolean pegar(ServerPlayer p, BlockPos loja) {
		if (!atual(p).vazia())
			return false;
		Entrega e = proposta(p, loja);
		if (e == null)
			return false;
		comecar(p, new Entrega(e.x, e.y, e.z, e.lugar, e.paga, p.level().getGameTime() + e.prazo, Cidades.sortear(p.level(), e.ponto(), p.getRandom(), id -> false).id()));
		return true;
	}

	static void comecar(ServerPlayer p, Entrega e) {
		p.setData(RegistroComercio.ENTREGA, e);
		p.getInventory().placeItemBackInInventory(new ItemStack(RegistroComercio.ENCOMENDA.get()));
		Gps.ir(p, e.x, e.z);
		p.sendSystemMessage(Component.literal("✦ Entrega: " + e.lugar + ". O GPS mostra o caminho.").withStyle(ChatFormatting.AQUA));
	}

	private static void acabar(ServerPlayer p) {
		p.setData(RegistroComercio.ENTREGA, NENHUMA);
		Objetivo.limpar(p);
		FiguraEntity f = ESPERANDO.remove(p.getUUID());
		if (f != null)
			f.manter(120); // volta para dentro daqui a pouco
	}

	static void desistir(ServerPlayer p) {
		if (atual(p).vazia())
			return;
		tirar(p);
		acabar(p);
		p.sendOverlayMessage(Component.literal("Você devolveu a encomenda. Sem problema: outra pessoa leva."));
	}

	private static boolean tirar(ServerPlayer p) {
		for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
			ItemStack s = p.getInventory().getItem(i);
			if (s.is(RegistroComercio.ENCOMENDA)) {
				s.shrink(1);
				return true;
			}
		}
		return false;
	}

	/** Entrega e recebe; devolve o que foi pago, ou 0 se a encomenda não está com o jogador. */
	static int entregar(ServerPlayer p) {
		Entrega e = atual(p);
		if (e.vazia() || !tirar(p))
			return 0;
		boolean cedo = p.level().getGameTime() <= e.prazo;
		int v = e.paga + (cedo ? Math.max(2, e.paga * 3 / 10) : 0);
		feitas(p);
		FEITAS.get(p.getUUID())[1]++;
		acabar(p);
		Carteira.receber(p, v, cedo ? "Entrega no prazo, com gorjeta" : "Entrega feita");
		if (Moralidade.pronto(p, "trabalho_honesto", 12000))
			Moralidade.ganhoRotina(p, 1, "Trabalho bem feito");
		return v;
	}

	private static void falar(ServerPlayer p, FiguraEntity f, Pessoa quem) {
		int conf = p.getData(RegistroConvivio.VINCULOS).de(quem.id()).confianca();
		List<Dialogo.Opcao> o = new ArrayList<>();
		o.add(new Dialogo.Opcao(Atitude.GENTIL, "É para você. Cuidado, está um pouco pesada.", -1, () -> receber(p, quem, "Obrigad" + (quem.mulher() ? "a" : "o") + "! Eu já estava na janela esperando.", 3)));
		o.add(new Dialogo.Opcao(Atitude.PRATICA, "Entrega. Pode conferir.", -1, () -> receber(p, quem, "Tudo certo. Bom trabalho!", 1)));
		o.add(new Dialogo.Opcao(Atitude.SAIR, "Só um instante.", -1, () -> new Dialogo.Quadro("Eu espero.", "", conf, List.of())));
		Conversas.roteiro(p, f, quem, "à espera de uma encomenda", () -> new Dialogo.Quadro("Oi! Essa caixa é para mim?", "", conf, o));
	}

	private static Dialogo.Quadro receber(ServerPlayer p, Pessoa quem, String fala, int afeto) {
		var v = p.getData(RegistroConvivio.VINCULOS).de(quem.id());
		int pago = entregar(p);
		if (pago == 0)
			return new Dialogo.Quadro("Ué, mas cadê a caixa?", "A encomenda precisa estar com você. Se ela se perdeu, desista do serviço na loja e pegue outro.", v.confianca(), List.of());
		v.aproximar(afeto);
		return new Dialogo.Quadro(fala, "Você recebeu " + Carteira.nome(pago) + ". Todo trabalho útil é trabalho (O Livro dos Espíritos, q. 675).", v.confianca(), List.of());
	}

	@SubscribeEvent
	public static void aoPassar(PlayerTickEvent.Post ev) {
		if (!(ev.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 11)
			return;
		Entrega e = atual(p);
		if (e.vazia() || p.level().dimension() != net.minecraft.world.level.Level.OVERWORLD)
			return;
		FiguraEntity f = ESPERANDO.get(p.getUUID());
		boolean perto = p.position().distanceTo(e.ponto()) < 40;
		if (f != null && (f.isRemoved() || !perto)) {
			ESPERANDO.remove(p.getUUID());
			f.discard();
			f = null;
		}
		if (!perto)
			return;
		if (f == null) {
			Pessoa quem = Pessoa.de(e.quem);
			f = FiguraEntity.criar(p.level(), e.ponto(), 0, quem, FiguraEntity.Pose.EM_PE, false);
			if (f == null)
				return;
			FiguraEntity g = f;
			f.papel(s -> {
				if (s.getUUID().equals(p.getUUID()) && !atual(s).vazia())
					falar(s, g, quem);
				else
					Rodas.balao(g, "Estou esperando uma encomenda.", 60, 0);
			});
			ESPERANDO.put(p.getUUID(), f);
			Rodas.balao(f, "Será que é a minha encomenda?", 80, 0);
		}
		f.manter(100);
		f.olhar(p.position());
	}

	@SubscribeEvent
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent e) {
		Entity f = ESPERANDO.remove(e.getEntity().getUUID());
		if (f != null)
			f.discard();
	}
}
