package net.mcreator.modespiritismominecraft.espiritismo.cidade;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.TriState;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;
import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.RegistroComercio;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Moradia;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.RegistroMundo;
import net.mcreator.modespiritismominecraft.espiritismo.transito.ConfigTransito;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Policia;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Casas e ruas das cidades da Terra. Dá para quebrar, mas devagar, sem ganhar os blocos, e quem insiste recebe a visita da polícia.
 * O que foi quebrado fica anotado e volta para o lugar. O que o próprio jogador construiu ele tira quando quiser; no criativo não há regra.
 */
@EventBusSubscriber
public final class ProtecaoCidade {
	/** Depois deste tanto, os vizinhos ligam para a polícia. */
	public static final int TOLERANCIA = 4;
	/** Vinténs por bloco no conserto. */
	public static final int POR_BLOCO = 4;
	/** Sem ninguém chamado, os vizinhos arrumam depois deste tempo. */
	private static final int ESQUECE = 2400;
	/** Prazo de quem prometeu consertar com as próprias mãos. */
	public static final int PRAZO = 12000;
	private static final Identifier LENTO = Identifier.fromNamespaceAndPath(ModEspiritismoMinecraftMod.MODID, "bairro_cuidado");

	private record Guardado(BlockState estado, CompoundTag dados) {
	}

	/** O que uma pessoa quebrou e ainda não foi resolvido. */
	public static final class Dano {
		public final ServerLevel l;
		public final UUID quem;
		private final Map<BlockPos, Guardado> blocos = new LinkedHashMap<>();
		/** Quebrados por ela, sem contar o que caiu junto. */
		private final Set<BlockPos> golpes = new HashSet<>();
		private int alertas;
		private long ultimo, prazo = -1;
		public boolean chamada;

		public Dano(ServerLevel l, UUID quem) {
			this.l = l;
			this.quem = quem;
		}

		public int quantos() {
			return golpes.size();
		}

		public int custo() {
			return Math.max(1, golpes.size()) * POR_BLOCO;
		}

		/** Guarda o bloco e os encostados nele (portas, tochas e placas caem junto). */
		public void anotar(BlockPos pos, BlockState antes) {
			golpes.add(pos.immutable());
			guardar(pos, antes);
			for (Direction d : Direction.values()) {
				BlockState s = l.getBlockState(pos.relative(d));
				if (!s.isAir() && s.getFluidState().isEmpty() && !s.is(RegistroComercio.CHAMA) && !deJogador(l, pos.relative(d)))
					guardar(pos.relative(d), s);
			}
			ultimo = l.getGameTime();
		}

		private void guardar(BlockPos pos, BlockState s) {
			if (blocos.containsKey(pos))
				return;
			BlockEntity e = l.getBlockEntity(pos);
			// O que estava guardado dentro já caiu no chão: baús voltam vazios.
			blocos.put(pos.immutable(), new Guardado(s, e == null || e instanceof Container ? null : e.saveWithFullMetadata(l.registryAccess())));
		}

		/** Quantos dos que ela quebrou ainda não estão como antes. */
		public int faltam() {
			int n = 0;
			for (BlockPos p : golpes)
				if (!l.getBlockState(p).is(blocos.get(p).estado.getBlock()))
					n++;
			return n;
		}

		/** Põe tudo de volta; devolve quantos blocos mudou. */
		public int consertar() {
			int n = 0;
			for (var e : blocos.entrySet()) {
				BlockState agora = l.getBlockState(e.getKey());
				if (agora.is(e.getValue().estado.getBlock()) || !golpes.contains(e.getKey()) && !agora.isAir())
					continue;
				l.setBlock(e.getKey(), e.getValue().estado, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
				if (e.getValue().dados != null) {
					BlockEntity b = BlockEntity.loadStatic(e.getKey(), e.getValue().estado, e.getValue().dados, l.registryAccess());
					if (b != null)
						l.setBlockEntity(b);
				}
				esquecer(l, e.getKey());
				n++;
			}
			return n;
		}

		/** A pessoa prometeu refazer sozinha. */
		public void prometer() {
			prazo = l.getGameTime() + PRAZO;
			chamada = false;
			alertas = 0;
		}
	}

	private static final Map<UUID, Dano> DANOS = new HashMap<>();
	private static final Map<ResourceKey<Level>, Set<BlockPos>> FOGO = new HashMap<>();
	/** Bloco de jogador que acabou de ser quebrado: este pode cair normalmente. */
	private static BlockPos livre;

	private ProtecaoCidade() {
	}

	public static Dano dano(Player p) {
		return DANOS.get(p.getUUID());
	}

	// ================================================================ Regras

	/** Faz parte de uma cidade ou vila do mod? (terreno fundo e céu ficam livres) */
	public static boolean cuidado(Level level, BlockPos pos) {
		if (!(level instanceof ServerLevel l) || l.dimension() != Level.OVERWORLD || !ConfigTransito.protecao() || !l.isLoaded(pos))
			return false;
		Malha.Cidade c = Metropoles.em(l, pos);
		if (c != null) {
			int y = pos.getY() - Metropoles.piso(l, c);
			return y >= -1 && y <= 90 || net.mcreator.modespiritismominecraft.espiritismo.viagem.Metro.protege(l, pos);
		}
		var s = l.structureManager();
		return s.getStructureWithPieceAt(pos, RegistroMundo.CIDADES).isValid() || s.getStructureWithPieceAt(pos, RegistroMundo.VILAS_GRANDES).isValid();
	}

	private static boolean isento(Player p) {
		return p.isCreative() || p.isSpectator();
	}

	/** Colheita, mato e flores não contam. */
	private static boolean conta(BlockState s, Level l, BlockPos pos) {
		return !s.isAir() && !s.canBeReplaced() && !s.is(BlockTags.CROPS) && !s.is(BlockTags.LEAVES) && s.getDestroySpeed(l, pos) != 0 && !s.is(RegistroComercio.CHAMA);
	}

	public static boolean deJogador(ServerLevel l, BlockPos pos) {
		return l.getChunkAt(pos).getExistingData(RegistroComercio.DE_JOGADORES).map(x -> x.contains(pos.asLong())).orElse(false);
	}

	public static void esquecer(ServerLevel l, BlockPos pos) {
		if (!deJogador(l, pos))
			return;
		List<Long> x = new ArrayList<>(l.getChunkAt(pos).getData(RegistroComercio.DE_JOGADORES));
		x.remove((Long) pos.asLong());
		l.getChunkAt(pos).setData(RegistroComercio.DE_JOGADORES, List.copyOf(x));
	}

	public static void marcar(ServerLevel l, BlockPos pos) {
		if (deJogador(l, pos))
			return;
		List<Long> x = new ArrayList<>(l.getChunkAt(pos).getData(RegistroComercio.DE_JOGADORES));
		x.add(pos.asLong());
		l.getChunkAt(pos).setData(RegistroComercio.DE_JOGADORES, List.copyOf(x));
	}

	private static void alerta(ServerPlayer p, Dano d, int peso) {
		d.alertas += peso;
		if (d.chamada)
			return;
		if (d.alertas >= TOLERANCIA) {
			d.chamada = true;
			p.sendSystemMessage(Component.literal("✦ Os vizinhos ouviram o quebra-quebra e ligaram para o 190.").withStyle(ChatFormatting.RED));
			if (Moralidade.pronto(p, "vandalismo", 2400))
				Moralidade.alterar(p, -2, "Estragou o que é dos outros");
			Policia.chamar(p, d);
		} else if (d.alertas == peso)
			p.sendSystemMessage(Component.literal("✦ Este lugar é de alguém. Se continuar, os vizinhos vão chamar a polícia.").withStyle(ChatFormatting.YELLOW));
	}

	// ================================================================ Eventos

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void quebrar(BreakBlockEvent e) {
		livre = null;
		if (!(e.getPlayer() instanceof ServerPlayer p) || isento(p) || !(e.getLevel() instanceof ServerLevel l) || !conta(e.getState(), l, e.getPos()) || !cuidado(l, e.getPos()))
			return;
		if (deJogador(l, e.getPos())) {
			esquecer(l, e.getPos());
			livre = e.getPos().immutable();
			return;
		}
		if (Moradia.libera(p, e.getPos())) // em casa própria, cada um faz a sua obra
			return;
		Dano d = DANOS.computeIfAbsent(p.getUUID(), k -> new Dano(l, k));
		d.anotar(e.getPos(), e.getState());
		alerta(p, d, 1);
	}

	/** O que é da casa não vai para a mochila de quem quebra. */
	@SubscribeEvent
	public static void cair(BlockDropsEvent e) {
		if (!(e.getBreaker() instanceof Player p) || isento(p) || e.getPos().equals(livre) || !conta(e.getState(), e.getLevel(), e.getPos()) || !cuidado(e.getLevel(), e.getPos()) || Moradia.guardaOsBlocos(p, e.getPos()))
			return;
		e.setCanceled(true);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void colocar(BlockEvent.EntityPlaceEvent e) {
		if (e.getEntity() instanceof ServerPlayer p && !isento(p) && e.getLevel() instanceof ServerLevel l && cuidado(l, e.getPos()))
			marcar(l, e.getPos());
	}

	/** Fogo e lava dentro da cidade: não. */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void acender(PlayerInteractEvent.RightClickBlock e) {
		var i = e.getItemStack().getItem();
		if (!(e.getEntity() instanceof ServerPlayer p) || isento(p) || !(i instanceof FlintAndSteelItem || i instanceof FireChargeItem || i instanceof BucketItem && e.getItemStack().is(Items.LAVA_BUCKET))
				|| !cuidado(e.getLevel(), e.getPos()))
			return;
		BlockState s = e.getLevel().getBlockState(e.getPos());
		if (s.is(BlockTags.CAMPFIRES) || s.is(BlockTags.CANDLES))
			return;
		e.setUseItem(TriState.FALSE);
		alerta(p, DANOS.computeIfAbsent(p.getUUID(), k -> new Dano((ServerLevel) e.getLevel(), k)), 2);
		DANOS.get(p.getUUID()).ultimo = e.getLevel().getGameTime();
	}

	@SubscribeEvent
	public static void explodir(ExplosionEvent.Detonate e) {
		if (!(e.getLevel() instanceof ServerLevel l) || l.dimension() != Level.OVERWORLD || e.getAffectedBlocks().isEmpty())
			return;
		int antes = e.getAffectedBlocks().size();
		e.getAffectedBlocks().removeIf(b -> cuidado(l, b) && !deJogador(l, b));
		if (antes > e.getAffectedBlocks().size() && e.getExplosion().getIndirectSourceEntity() instanceof ServerPlayer p && !isento(p)) {
			Dano d = DANOS.computeIfAbsent(p.getUUID(), k -> new Dano(l, k));
			d.ultimo = l.getGameTime();
			alerta(p, d, TOLERANCIA);
		}
	}

	@SubscribeEvent
	public static void vizinhos(BlockEvent.NeighborNotifyEvent e) {
		if (e.getState().getBlock() instanceof BaseFireBlock && e.getLevel() instanceof ServerLevel l && l.dimension() == Level.OVERWORLD && cuidado(l, e.getPos()))
			FOGO.computeIfAbsent(l.dimension(), k -> new HashSet<>()).add(e.getPos().immutable());
	}

	@SubscribeEvent
	public static void bichos(EntityMobGriefingEvent e) {
		Entity m = e.getEntity();
		// Aldeões e moradores cuidam da horta; monstros não mexem nas casas.
		if (m instanceof net.minecraft.world.entity.monster.Enemy && cuidado(m.level(), m.blockPosition()))
			e.setCanGrief(false);
	}

	@SubscribeEvent
	public static void devagar(PlayerTickEvent.Post e) {
		if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 10 != 3)
			return;
		var a = p.getAttribute(Attributes.BLOCK_BREAK_SPEED);
		if (a == null)
			return;
		boolean dentro = !isento(p) && cuidado(p.level(), p.blockPosition()) && !Moradia.libera(p, p.blockPosition());
		if (dentro != a.hasModifier(LENTO))
			if (dentro)
				a.addTransientModifier(new AttributeModifier(LENTO, -0.85, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
			else
				a.removeModifier(LENTO);
	}

	@SubscribeEvent
	public static void tick(ServerTickEvent.Post e) {
		if (!FOGO.isEmpty()) {
			FOGO.forEach((k, v) -> {
				ServerLevel l = e.getServer().getLevel(k);
				for (BlockPos b : v)
					if (l != null && l.getBlockState(b).getBlock() instanceof BaseFireBlock)
						l.setBlock(b, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			});
			FOGO.clear();
		}
		if (DANOS.isEmpty() || e.getServer().getTickCount() % 20 != 0)
			return;
		for (Iterator<Dano> i = DANOS.values().iterator(); i.hasNext();) {
			Dano d = i.next();
			long agora = d.l.getGameTime();
			if (d.chamada)
				continue; // a polícia resolve
			if (d.prazo >= 0 ? agora >= d.prazo || d.faltam() == 0 : agora - d.ultimo > ESQUECE) {
				i.remove();
				fechar(d, e.getServer().getPlayerList().getPlayer(d.quem), d.prazo >= 0);
			}
		}
	}

	/** Fim da história: o que faltar é refeito, e só isso é cobrado de quem prometeu e não fez. */
	private static void fechar(Dano d, ServerPlayer p, boolean prometido) {
		int faltam = d.faltam();
		d.consertar();
		if (!prometido || p == null)
			return;
		if (faltam == 0) {
			p.sendSystemMessage(Component.literal("✦ Tudo no lugar de novo. Os vizinhos viram e agradeceram.").withStyle(ChatFormatting.GREEN));
			Moralidade.ganhoRotina(p, 2, "Reparou o que estragou");
		} else
			cobrar(p, faltam * POR_BLOCO, "O prazo acabou e o bairro terminou o conserto.");
	}

	private static void cobrar(ServerPlayer p, int v, String texto) {
		int deve = Carteira.cobrar(p, v);
		p.sendSystemMessage(Component.literal("✦ " + texto + " Custou " + Carteira.nome(v) + "." + (deve > 0 ? " Ficaram faltando " + deve + ": saem dos seus próximos ganhos." : "")).withStyle(ChatFormatting.YELLOW));
	}

	/** Paga agora e tudo volta ao lugar. */
	public static void acertar(ServerPlayer p, Dano d) {
		DANOS.remove(p.getUUID(), d);
		int v = d.custo();
		d.consertar();
		cobrar(p, v, "Conserto pago.");
	}

	/** Ninguém conversou: o bairro conserta e cobra. */
	public static void aRevelia(ServerPlayer p, Dano d) {
		DANOS.remove(d.quem, d);
		int v = d.custo();
		d.consertar();
		if (p != null)
			cobrar(p, v, "O bairro consertou o que foi quebrado.");
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppingEvent e) {
		DANOS.values().forEach(Dano::consertar);
		DANOS.clear();
		FOGO.clear();
	}
}
