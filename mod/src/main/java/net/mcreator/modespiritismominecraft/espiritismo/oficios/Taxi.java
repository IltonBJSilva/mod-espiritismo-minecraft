package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.transito.CarroEntity;
import net.mcreator.modespiritismominecraft.espiritismo.transito.ModeloCarro;
import net.mcreator.modespiritismominecraft.espiritismo.transito.RegistroTransito;
import net.mcreator.modespiritismominecraft.espiritismo.transito.VarianteCarro;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Viatura;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Os dois lados do táxi: dirigir (o carro emprestado e o passageiro) e chamar pelo celular (o carro que vem buscar). */
@EventBusSubscriber
public final class Taxi {
	private static final String MARCA = "ofi_taxi";
	private static final Modelo[] LUGARES = {Modelo.PREFEITURA, Modelo.PARQUE, Modelo.HOSPITAL_GERAL, Modelo.RODOVIARIA, Modelo.ESCOLA_GRANDE, Modelo.BIBLIOTECA_CENTRAL, Modelo.CENTRO_BAIRRO, Modelo.MERCADO, Modelo.HOSPEDARIA, Modelo.CASA_DA_SOPA};
	private static final String[] ICONES = {"prancheta", "minecraft:oak_sapling", "maleta_socorro", "minecraft:minecart", "livro_chamada", "minecraft:bookshelf", "minecraft:lectern", "minecraft:apple", "minecraft:red_bed", "sopa_fraterna"};

	private static final class Chamada {
		Viatura carro;
		Enderecos.Porta destino;
		int preco, t;
		boolean avisou;
	}

	private static final Map<UUID, CarroEntity> EMPRESTADO = new HashMap<>();
	private static final Map<UUID, Chamada> CHAMADAS = new HashMap<>();

	private Taxi() {
	}

	// ================================================================ Dirigir

	/** Traz o táxi do turno para a rua mais próxima. */
	static void trazer(ServerPlayer p) {
		Carreira k = Carreira.de(p);
		if (k.profissao() != Profissao.TAXISTA || k.turno < 0 && k.servico.vazio()) {
			p.sendOverlayMessage(Component.literal("O carro é do serviço: comece um turno de taxista na agência ou no celular."));
			return;
		}
		CarroEntity antigo = EMPRESTADO.get(p.getUUID());
		if (p.getVehicle() != null || antigo != null && antigo.isVehicle())
			return;
		ServerLevel l = p.level();
		Malha.Cidade c = Enderecos.cidade(l, p.position());
		float[] giro = {0};
		Vec3 q = c == null ? null : Enderecos.asfalto(l, c, p.position(), giro);
		if (q == null) {
			p.sendOverlayMessage(Component.literal("Não há rua livre aqui perto. Chegue mais perto de uma rua."));
			return;
		}
		if (antigo != null)
			antigo.discard();
		CarroEntity n = new CarroEntity(RegistroTransito.CARRO.get(), l);
		n.preparar(VarianteCarro.TAXI, UUID.randomUUID()); // de ninguém: não vira item no inventário
		n.addTag(MARCA);
		n.snapTo(q.x, q.y, q.z, giro[0], 0);
		EMPRESTADO.put(p.getUUID(), n);
		l.addFreshEntity(n);
		p.sendOverlayMessage(Component.literal("O táxi está na rua, a poucos passos."));
	}

	static void devolver(ServerPlayer p) {
		CarroEntity c = EMPRESTADO.remove(p.getUUID());
		if (c != null) {
			c.ejectPassengers();
			c.discard();
		}
	}

	/** Passageiro: espera na calçada, entra quando o carro para ao lado, conversa e desce no destino. */
	static void andar(ServerPlayer p, Servico s, Servicos.Cena x) {
		if (s.etapa() == 2) {
			Servicos.presente(p, s, x, 0);
			return;
		}
		CarroEntity c = p.getVehicle() instanceof CarroEntity v ? v : null;
		boolean parado = c != null && Math.abs(c.velocidade()) < 0.08;
		if (s.etapa() == 0) {
			FiguraEntity f = Servicos.presente(p, s, x, 0);
			if (f == null)
				return;
			f.olhar(p.position());
			if (!parado || c.position().distanceTo(f.position()) > 11)
				return;
			f.pose(FiguraEntity.Pose.SENTADA);
			if (!f.startRiding(c)) {
				f.pose(FiguraEntity.Pose.EM_PE);
				return;
			}
			Rodas.balao(f, s.tipo() == Tarefa.CORRIDA_COM_HORA ? "Toca para " + s.ate() + "! Estou em cima da hora." : "Para " + s.ate() + ", por favor. Sem pressa.", 120, 0);
			Servicos.trocar(p, s.etapa(1));
			return;
		}
		FiguraEntity f = x.gente[0];
		if (f == null || f.isRemoved() || f.getVehicle() == null) { // voltou ao jogo, ou trocou de carro
			if (f != null)
				f.discard();
			x.gente[0] = null;
			if (c == null)
				return;
			f = x.gente[0] = FiguraEntity.criar(p.level(), c.position(), 0, Pauta.quem(s, 0), FiguraEntity.Pose.SENTADA, false);
			if (f == null || !f.startRiding(c))
				return;
		}
		f.manter(100);
		x.papo++;
		if (x.papo % 100 == 50)
			Rodas.balao(f, Falas.NO_TAXI[x.papo / 100 % Falas.NO_TAXI.length], 110, 0);
		BlockPos d = BlockPos.of(s.destino());
		if (!parado || c.position().distanceTo(d.getCenter()) > 13)
			return;
		f.stopRiding();
		f.pose(FiguraEntity.Pose.EM_PE);
		Vec3 porta = Vec3.atBottomCenterOf(d);
		f.setPos(c.position().add(porta.subtract(c.position()).normalize().scale(1.8)));
		f.ir(porta, 0.12);
		if (s.tipo() == Tarefa.CORRIDA_COM_COMPRAS) {
			p.getInventory().placeItemBackInInventory(new ItemStack(RegistroOficios.SACOLA.get()));
			Rodas.balao(f, "Pode me ajudar com esta sacola até a porta?", 120, 0);
			Servicos.trocar(p, s.pontos(List.of(s.destino())).etapa(2));
			return;
		}
		Rodas.balao(f, "Chegamos! Dirige bem, viu?", 100, 0);
		Servicos.feito(p, 0);
	}

	// ================================================================ Chamar

	static void pagina(ServerPlayer p) {
		ServerLevel l = p.level();
		Malha.Cidade c = Enderecos.cidade(l, p.position());
		Folha f = new Folha(Folha.CELULAR, "Táxi", "Para onde?", 0xE0B030);
		if (c == null)
			f.texto("Nenhum carro atende aqui. O táxi roda nas cidades grandes.");
		else
			for (int i = 0; i < LUGARES.length; i++) {
				Enderecos.Porta q = Enderecos.perto(l, c, p.position(), LUGARES[i]);
				if (q != null && q.pos().getCenter().distanceTo(p.position()) > 40)
					f.cartao(ICONES[i], q.nome(), Carteira.nome(preco(p, q))).botao("Chamar", "taxi", "", i);
			}
		f.mandar(p);
	}

	private static int preco(ServerPlayer p, Enderecos.Porta q) {
		return 2 + (int) (q.pos().getCenter().distanceTo(p.position()) / 60);
	}

	static void chamar(ServerPlayer p, int i) {
		Malha.Cidade c = Enderecos.cidade(p.level(), p.position());
		if (c == null || i < 0 || i >= LUGARES.length || p.isPassenger() || Servicos.contar(p, RegistroOficios.CELULAR.get()) == 0)
			return;
		Folha.fechar(p);
		Enderecos.Porta q = Enderecos.perto(p.level(), c, p.position(), LUGARES[i]);
		if (q == null)
			return;
		if (CHAMADAS.containsKey(p.getUUID())) {
			Canal.cartao(p, "chave_taxi", "Táxi", "Já tem um carro vindo. Aguarde na calçada.");
			return;
		}
		Chamada k = new Chamada();
		k.destino = q;
		k.preco = preco(p, q);
		if (Carteira.saldo(p) < k.preco) {
			Canal.cartao(p, "chave_taxi", "Táxi", "A corrida custa " + Carteira.nome(k.preco) + ". Faltam " + (k.preco - Carteira.saldo(p)) + ".");
			return;
		}
		k.carro = Viatura.mandar(p.level(), p.position(), ModeloCarro.SEDA, 0xF0C23A, true);
		if (k.carro == null) {
			Canal.cartao(p, "chave_taxi", "Táxi", "Nenhum carro consegue chegar aí. Vá até a calçada de uma rua e tente de novo.");
			return;
		}
		CHAMADAS.put(p.getUUID(), k);
		Canal.cartao(p, "chave_taxi", "Táxi a caminho", "Espere na calçada. Quando ele parar, clique no carro para entrar.");
	}

	/** Situação do táxi chamado: "", "VEM" ou "ESPERA" (robô). */
	public static String etapa(ServerPlayer p) {
		Chamada k = CHAMADAS.get(p.getUUID());
		return k == null ? "" : k.avisou ? "ESPERA" : "VEM";
	}

	@SubscribeEvent
	public static void aoPassar(PlayerTickEvent.Post e) {
		if (!(e.getEntity() instanceof ServerPlayer p))
			return;
		Chamada k = CHAMADAS.get(p.getUUID());
		if (k == null)
			return;
		k.t++;
		k.carro.passar();
		if (!k.avisou && k.carro.chegou()) {
			k.avisou = true;
			k.t = 0;
			Canal.cartao(p, "chave_taxi", "O táxi chegou", "Clique no carro amarelo para entrar.");
		}
		if (k.carro.sumiu() || k.t > (k.avisou ? 1200 : 1800) || p.distanceTo(k.carro.entidade()) > 260) {
			k.carro.embora();
			CHAMADAS.remove(p.getUUID());
			Canal.cartao(p, "chave_taxi", "Táxi", "O carro precisou ir embora. Nada foi cobrado.");
		}
	}

	@SubscribeEvent
	public static void aoClicar(PlayerInteractEvent.EntityInteract e) {
		if (e.getEntity() instanceof ServerPlayer p && CHAMADAS.get(p.getUUID()) instanceof Chamada k && k.avisou && k.carro.entidade() == e.getTarget()) {
			e.setCanceled(true);
			e.setCancellationResult(InteractionResult.SUCCESS);
			viajar(p);
		}
	}

	/** Entra no táxi que espera: a tela escurece, a cidade passa e se paga na chegada. */
	public static void viajar(ServerPlayer p) {
		Chamada k = CHAMADAS.remove(p.getUUID());
		if (k == null)
			return;
		CompoundTag t = new CompoundTag();
		t.putString("texto", "A caminho de " + k.destino.nome());
		Canal.mandar(p, "viagem", t);
		ModEspiritismoMinecraftMod.queueServerWork(30, () -> {
			k.carro.embora();
			if (p.isRemoved() || !Carteira.pagar(p, k.preco))
				return;
			Vec3 d = Vec3.atBottomCenterOf(k.destino.pos());
			p.teleportTo(d.x, d.y, d.z);
			ModEspiritismoMinecraftMod.queueServerWork(45, () -> Canal.cartao(p, "chave_taxi", k.destino.nome(), "Corrida: " + Carteira.nome(k.preco) + "."));
		});
	}

	// ================================================================ Limpeza

	/** Táxi emprestado que ficou salvo no mundo (jogo fechado no meio do turno) não volta. */
	@SubscribeEvent
	public static void aoSurgir(EntityJoinLevelEvent e) {
		if (e.loadedFromDisk() && e.getEntity() instanceof CarroEntity c && c.entityTags().contains(MARCA))
			e.setCanceled(true);
	}

	@SubscribeEvent
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent e) {
		if (e.getEntity() instanceof ServerPlayer p)
			devolver(p);
		Chamada k = CHAMADAS.remove(e.getEntity().getUUID());
		if (k != null)
			k.carro.embora();
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent e) {
		EMPRESTADO.clear();
		CHAMADAS.clear();
	}
}
