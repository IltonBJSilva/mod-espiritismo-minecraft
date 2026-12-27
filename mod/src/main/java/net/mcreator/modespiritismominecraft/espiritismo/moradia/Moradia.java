package net.mcreator.modespiritismominecraft.espiritismo.moradia;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.ProtecaoCidade;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.itens.AssentoBlock;
import net.mcreator.modespiritismominecraft.espiritismo.itens.BlocoOrientado;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.moradia.Cartorio.Posse;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Casa própria nas cidades grandes. Para outras áreas do mod: {@link #casaDe}, {@link #casas}, {@link #posseEm}, {@link #libera},
 * {@link #emCasa}. Tudo aqui roda no servidor.
 */
@EventBusSubscriber
public final class Moradia {
	/** Quantos imóveis uma pessoa pode ter ao mesmo tempo. */
	public static final int LIMITE = 5;
	/** Dias de jogo entre aluguéis e de um contrato. */
	public static final int SEMANA = 7, CONTRATO = 28;
	private static final double PERTO = 56;

	private Moradia() {
	}

	// ================================================================ Para as outras áreas

	/** A casa ou o apartamento da pessoa (o primeiro que ela conseguiu), ou null. */
	public static Imovel casaDe(ServerPlayer p) {
		ServerLevel l = terra(p);
		for (Posse o : Cartorio.de(l.getServer()).de(p.getUUID()))
			if (o.imovel(l) != null && o.imovel(l).moradia())
				return o.imovel(l);
		return null;
	}

	/** Tudo o que a pessoa tem ou aluga. */
	public static List<Imovel> casas(ServerPlayer p) {
		ServerLevel l = terra(p);
		return Cartorio.de(l.getServer()).de(p.getUUID()).stream().map(o -> o.imovel(l)).filter(java.util.Objects::nonNull).toList();
	}

	/** Quem tem este lugar (por dentro ou na porta), ou null. */
	public static Posse posseEm(Level level, BlockPos pos) {
		if (!(level instanceof ServerLevel l) || l.dimension() != Level.OVERWORLD)
			return null;
		for (Posse o : Cartorio.de(l.getServer()).todas()) {
			BlockPos k = BlockPos.of(o.chave);
			if (Math.abs(k.getX() - pos.getX()) > 20 || Math.abs(k.getZ() - pos.getZ()) > 20)
				continue;
			Imovel i = o.imovel(l);
			if (i != null && (i.contem(pos) || i.porta(pos)))
				return o;
		}
		return null;
	}

	/** O jogador pode construir e quebrar aqui porque é a casa dele? */
	public static boolean libera(Player p, BlockPos pos) {
		Posse o = posseEm(p.level(), pos);
		return o != null && o.dono.equals(p.getUUID());
	}

	/** O imóvel do próprio jogador em que ele está agora, ou null. */
	public static Imovel emCasa(ServerPlayer p) {
		Posse o = posseEm(p.level(), p.blockPosition());
		return o != null && o.dono.equals(p.getUUID()) ? o.imovel(p.level()) : null;
	}

	/** O que se quebra em casa própria cai no chão; no imóvel alugado, só o que o próprio inquilino pôs. */
	public static boolean guardaOsBlocos(Player p, BlockPos pos) {
		Posse o = posseEm(p.level(), pos);
		return o != null && o.dono.equals(p.getUUID()) && !o.aluguel;
	}

	public static ServerLevel terra(ServerPlayer p) {
		return p.level().getServer().overworld();
	}

	static Posse posse(ServerPlayer p, long chave) {
		return Cartorio.de(p.level().getServer()).posses.get(chave);
	}

	static Posse minha(ServerPlayer p, long chave) {
		Posse o = posse(p, chave);
		return o != null && o.dono.equals(p.getUUID()) ? o : null;
	}

	static void avisar(ServerPlayer p, String t, ChatFormatting cor) {
		p.sendOverlayMessage(Component.literal(t).withStyle(cor));
	}

	// ================================================================ Contratos

	/** Preço à vista para esta pessoa: quem já aluga desconta parte do que pagou, até um décimo do valor. */
	static int precoPara(ServerPlayer p, Imovel i) {
		Posse o = posse(p, i.chave());
		return o != null && o.dono.equals(p.getUUID()) && o.aluguel ? i.preco() - Math.min(i.preco() / 10, o.pago * 3 / 10) : i.preco();
	}

	/** Quanto se recebe ao vender de volta. */
	static int revenda(Posse o) {
		return o.aluguel ? 0 : o.pago * 85 / 100;
	}

	/** Compra ou aluga; devolve o motivo se não der, ou null se deu certo. */
	public static String fechar(ServerPlayer p, Imovel i, boolean aluguel) {
		ServerLevel l = terra(p);
		Cartorio c = Cartorio.de(l.getServer());
		Posse antiga = c.posses.get(i.chave());
		if (!Estados.encarnado(p))
			return "Deste lado, ninguém precisa de escritura.";
		if (antiga != null && (!antiga.dono.equals(p.getUUID()) || !antiga.aluguel || aluguel))
			return antiga.dono.equals(p.getUUID()) ? "Este já é seu." : "Este imóvel já tem gente.";
		if (antiga == null && c.de(p.getUUID()).size() >= LIMITE)
			return "Você já cuida de " + LIMITE + " imóveis. Devolva um para pegar outro.";
		if (antiga != null && antiga.devido > 0)
			return "Antes, acerte o aluguel que ficou para trás.";
		int v = aluguel ? i.aluguel() : precoPara(p, i);
		if (!Carteira.pagar(p, v))
			return "Faltam " + Carteira.nome(v - Carteira.saldo(p)) + ".";
		int hoje = Cidades.dia(l);
		Posse o = new Posse(i.chave(), p.getUUID(), p.getName().getString(), aluguel);
		o.pago = v;
		o.semanal = i.aluguel();
		o.vence = hoje + SEMANA;
		o.fim = hoje + CONTRATO;
		o.desde = hoje;
		o.recebidoAte = hoje;
		if (antiga != null) {
			o.desde = antiga.desde;
			o.bolo = antiga.bolo;
			o.convidados.putAll(antiga.convidados);
			o.retrato = antiga.retrato;
			o.trancada = antiga.trancada;
		}
		c.posses.put(o.chave, o);
		retratar(l, o);
		if (antiga == null) {
			ItemStack k = new ItemStack(RegistroMoradia.CHAVE.get());
			k.set(DataComponents.CUSTOM_NAME, Component.literal("Chave · " + i.endereco()).withStyle(s -> s.withItalic(false)));
			p.getInventory().placeItemBackInInventory(k);
		}
		placas(l, i.placa());
		p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5F, 1.2F);
		return null;
	}

	/** Entrega as chaves: os móveis vão com a pessoa e o lugar volta a ser como era. Devolve o motivo se não der, ou null. */
	public static String devolver(ServerPlayer p, Posse o) {
		ServerLevel l = terra(p);
		Imovel i = o.imovel(l);
		if (i == null) {
			net.mcreator.modespiritismominecraft.espiritismo.lojapropria.LojaPropria.encerrar(p, o.chave);
			Cartorio.de(l.getServer()).posses.remove(o.chave);
			return null;
		}
		if (p.level() != l || Math.sqrt(p.blockPosition().distSqr(i.entrada())) > PERTO || !carregado(l, i))
			return "Vá até lá para fazer a mudança e entregar as chaves.";
		if (o.devido > 0 && !Carteira.pagar(p, o.devido))
			return "Falta acertar " + Carteira.nome(o.devido) + " de aluguel. Dá para dividir.";
		net.mcreator.modespiritismominecraft.espiritismo.lojapropria.LojaPropria.encerrar(p, o.chave); // estoque e caixa voltam para a pessoa
		Visitas.acabar(p);
		mudanca(p, l, o, i);
		Carteira.guardar(p, revenda(o));
		Cartorio.de(l.getServer()).posses.remove(o.chave);
		placas(l, i.placa());
		return null;
	}

	private static boolean carregado(ServerLevel l, Imovel i) {
		for (BoundingBox b : i.dentro())
			if (!l.hasChunksAt(b.minX(), b.minZ(), b.maxX(), b.maxZ()))
				return false;
		return true;
	}

	/** Guarda como o lugar era, na primeira vez em que ele está carregado. */
	public static void retratar(ServerLevel l, Posse o) {
		if (o.retrato == null && o.imovel(l) != null && carregado(l, o.imovel(l)))
			o.retrato = Cartorio.Retrato.tirar(l, o.imovel(l));
	}

	private static void mudanca(ServerPlayer p, ServerLevel l, Posse o, Imovel i) {
		retratar(l, o);
		List<ItemStack> leva = new ArrayList<>();
		int[] k = {0};
		boolean inteiro = o.retrato.tamanho() == i.dentro().stream().mapToInt(b -> b.getXSpan() * b.getYSpan() * b.getZSpan()).sum();
		List<Runnable> depois = new ArrayList<>();
		Cartorio.Retrato.percorrer(i, pos -> {
			BlockState s = l.getBlockState(pos), era = inteiro ? o.retrato.em(k[0]++) : s;
			BlockEntity e = l.getBlockEntity(pos);
			if (e instanceof Container c)
				for (int n = 0; n < c.getContainerSize(); n++)
					leva.add(c.removeItemNoUpdate(n));
			if (s == era)
				return;
			if (!s.isAir() && (ProtecaoCidade.deJogador(l, pos) || !o.aluguel && !s.is(era.getBlock())))
				leva.addAll(Block.getDrops(s, l, pos, e));
			ProtecaoCidade.esquecer(l, pos);
			depois.add(() -> l.setBlock(pos, era, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS));
		});
		// Tira tudo antes de refazer: camas e portas têm duas metades.
		depois.forEach(Runnable::run);
		for (BoundingBox b : i.dentro())
			for (ItemEntity e : l.getEntitiesOfClass(ItemEntity.class, AABB.of(b))) {
				leva.add(e.getItem().copy());
				e.discard();
			}
		for (ItemStack s : juntar(leva))
			p.getInventory().placeItemBackInInventory(s);
	}

	private static List<ItemStack> juntar(List<ItemStack> l) {
		List<ItemStack> r = new ArrayList<>();
		for (ItemStack s : l) {
			for (ItemStack o : r)
				if (!s.isEmpty() && ItemStack.isSameItemSameComponents(o, s)) {
					int n = Math.min(s.getCount(), o.getMaxStackSize() - o.getCount());
					o.grow(n);
					s.shrink(n);
				}
			if (!s.isEmpty())
				r.add(s);
		}
		return r;
	}

	// ---------------------------------------------------------------- Aluguel

	/** Uma vez por semana, e só quando a pessoa está no jogo: ausência não vira dívida acumulada. */
	static void aluguel(ServerPlayer p, Posse o, int hoje) {
		if (o.aluguel) {
			if (o.parcelas > 0 && o.recebidoAte < hoje && o.devido > 0) {
				int v = (o.devido + o.parcelas - 1) / o.parcelas;
				if (Carteira.pagar(p, v)) {
					o.pago += v;
					o.devido -= v;
					o.parcelas = o.devido == 0 ? 0 : o.parcelas - 1;
					o.recebidoAte = hoje;
					avisar(p, "Parcela do aluguel paga: " + Carteira.nome(v) + (o.devido == 0 ? ". Tudo em dia!" : ""), ChatFormatting.GOLD);
				}
			}
			if (hoje >= o.vence) {
				o.vence = hoje + SEMANA;
				if (Carteira.pagar(p, o.semanal)) {
					o.pago += o.semanal;
					avisar(p, "Aluguel da semana pago: " + Carteira.nome(o.semanal), ChatFormatting.GOLD);
				} else {
					// Atraso não rende juros, não passa de quatro semanas e não põe ninguém na rua.
					o.devido = Math.min(o.devido + o.semanal, 4 * o.semanal);
					avisar(p, "O aluguel ficou para depois. Dá para dividir ou adiar: abra /imoveis", ChatFormatting.YELLOW);
				}
			}
			if (hoje >= o.fim) {
				o.fim = hoje + CONTRATO;
				o.conversou = false;
			}
		} else if (o.cedida != 0 && hoje - o.recebidoAte >= SEMANA) {
			o.recebidoAte = hoje;
			Carteira.receber(p, renda(o), "Aluguel da sua sala");
		}
	}

	/** O que uma sala cedida rende por semana. */
	static int renda(Posse o) {
		return Math.max(5, o.pago * 4 / 100);
	}

	static final int PAGAR = 0, DIVIDIR = 1, ADIAR = 2, RENEGOCIAR = 3;

	/** As conversas com a imobiliária. Devolve o que ela responde. */
	static String acertar(ServerPlayer p, Posse o, int como) {
		int hoje = Cidades.dia(terra(p));
		switch (como) {
			case PAGAR -> {
				if (o.devido == 0)
					return "Está tudo em dia.";
				if (!Carteira.pagar(p, o.devido))
					return "Ainda faltam " + Carteira.nome(o.devido - Carteira.saldo(p)) + ". Quer dividir?";
				o.pago += o.devido;
				o.devido = o.parcelas = 0;
				return "Recebido. Obrigado pela confiança!";
			}
			case DIVIDIR -> {
				if (o.devido == 0)
					return "Está tudo em dia.";
				o.parcelas = 4;
				o.recebidoAte = hoje;
				return "Combinado: quatro parcelas, uma por dia, sem juros.";
			}
			case ADIAR -> {
				if (o.vence - hoje > SEMANA)
					return "Já adiamos esta semana. Fique em paz até lá.";
				o.vence += SEMANA;
				return "Sem problema: o próximo aluguel ficou para daqui a " + (o.vence - hoje) + " dias.";
			}
			case RENEGOCIAR -> {
				if (o.conversou)
					return "Já fizemos o melhor preço deste contrato. Na renovação conversamos de novo.";
				o.conversou = true;
				boolean aperto = o.devido > 0 || Carteira.saldo(p) < o.semanal * 2;
				o.semanal = Math.max(o.semanal * 7 / 10, o.semanal - Math.max(1, o.semanal * (aperto ? 15 : 5) / 100));
				return aperto ? "Entendo o aperto. Fica por " + Carteira.nome(o.semanal) + " por semana." : "Bom inquilino merece desconto: " + Carteira.nome(o.semanal) + " por semana.";
			}
			default -> {
				return "";
			}
		}
	}

	/** Sala comercial própria: um profissional do bairro passa a usá-la e paga por semana. */
	static String ceder(ServerPlayer p, Posse o) {
		if (net.mcreator.modespiritismominecraft.espiritismo.lojapropria.LojaPropria.tem(p.level(), o.chave))
			return "A sua loja funciona aqui. Encerre a loja antes de ceder a sala.";
		if (o.cedida != 0) {
			o.cedida = 0;
			return "A sala voltou para você.";
		}
		ServerLevel l = terra(p);
		o.cedida = Cidades.sortear(l, o.imovel(l).entrada().getCenter(), p.getRandom(), id -> false).id();
		o.recebidoAte = Cidades.dia(l);
		return net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa.de(o.cedida).nomeCompleto() + " vai trabalhar aqui e paga " + Carteira.nome(renda(o)) + " por semana.";
	}

	// ================================================================ Portas, blocos e baús

	private static boolean isento(ServerPlayer p) {
		return !p.gameMode.getGameModeForPlayer().isSurvival();
	}

	private static void refazer(ServerLevel l, BlockPos pos) {
		for (BlockPos q : new BlockPos[]{pos, pos.above(), pos.below()})
			if (l.getBlockState(q).getBlock() instanceof DoorBlock)
				l.getChunkSource().blockChanged(q);
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void usar(PlayerInteractEvent.RightClickBlock e) {
		if (!(e.getEntity() instanceof ServerPlayer p))
			return;
		BlockPos pos = e.getPos();
		Posse o = posseEm(p.level(), pos);
		if (o == null)
			return;
		Imovel i = o.imovel(p.level());
		boolean dono = o.dono.equals(p.getUUID());
		BlockState s = p.level().getBlockState(pos);
		if (net.mcreator.modespiritismominecraft.espiritismo.lojapropria.LojaPropria.clicar(p, o, pos, s, e.getHand())) {
			e.setCanceled(true);
			e.setCancellationResult(InteractionResult.SUCCESS);
			return;
		}
		if (s.is(RegistroMoradia.PLACA))
			return;
		if (dono)
			retratar(p.level(), o);
		if (i.porta(pos) && s.getBlock() instanceof DoorBlock) {
			boolean livre = !o.trancada || o.entra(p.getUUID()) || net.mcreator.modespiritismominecraft.espiritismo.lojapropria.LojaPropria.aberta(p.level(), o.chave);
			if (dono && p.getItemInHand(e.getHand()).is(RegistroMoradia.CHAVE.get())) {
				negar(e);
				trancar(p, o);
				refazer(p.level(), pos);
			} else if (!livre && !isento(p)) {
				negar(e);
				refazer(p.level(), pos);
				if (e.getHand() == InteractionHand.MAIN_HAND)
					bater(p, o, pos);
			}
			return;
		}
		if (dono || isento(p))
			return;
		boolean bau = p.level().getBlockEntity(pos) instanceof Container, sentar = s.getBlock() instanceof AssentoBlock || s.getBlock() instanceof DoorBlock;
		if (bau || !sentar && !o.entra(p.getUUID())) {
			negar(e);
			avisar(p, bau ? "O que está guardado aqui é de " + o.nomeDono + "." : "Esta casa é de " + o.nomeDono + ".", ChatFormatting.YELLOW);
		} else
			e.setUseItem(net.minecraft.util.TriState.FALSE);
	}

	private static void negar(PlayerInteractEvent.RightClickBlock e) {
		e.setCanceled(true);
		e.setCancellationResult(InteractionResult.FAIL);
	}

	static void trancar(ServerPlayer p, Posse o) {
		o.trancada = !o.trancada;
		p.level().playSound(null, p.blockPosition(), SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 0.6F, o.trancada ? 0.9F : 1.3F);
		avisar(p, o.trancada ? "Porta trancada: só entra quem você convidou" : "Porta destrancada: a casa está aberta a quem chegar", ChatFormatting.GOLD);
	}

	private static void bater(ServerPlayer p, Posse o, BlockPos porta) {
		p.level().playSound(null, porta, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 1, 0.8F);
		avisar(p, "Você bateu à porta de " + o.nomeDono + ".", ChatFormatting.YELLOW);
		ServerPlayer d = p.level().getServer().getPlayerList().getPlayer(o.dono);
		if (d != null && d != p)
			avisar(d, p.getName().getString() + " bateu à sua porta (" + o.imovel(p.level()).endereco() + ")", ChatFormatting.AQUA);
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void quebrar(BreakBlockEvent e) {
		if (!(e.getPlayer() instanceof ServerPlayer p) || isento(p))
			return;
		Posse o = posseEm(p.level(), e.getPos());
		if (o == null)
			return;
		if (o.dono.equals(p.getUUID())) {
			retratar(p.level(), o);
			meu = ProtecaoCidade.deJogador(p.level(), e.getPos()) ? e.getPos().immutable() : null;
			return;
		}
		e.setCanceled(true);
		avisar(p, "Esta casa é de " + o.nomeDono + ". Só quem mora nela mexe aqui.", ChatFormatting.YELLOW);
	}

	/** O bloco que o dono acabou de quebrar e que ele mesmo tinha posto. */
	private static BlockPos meu;

	/** No imóvel alugado, o que é do prédio não vai para a mochila; o que o inquilino pôs, vai. */
	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void cair(BlockDropsEvent e) {
		if (!(e.getBreaker() instanceof ServerPlayer p) || isento(p) || !libera(p, e.getPos()))
			return;
		if (e.getPos().equals(meu))
			ProtecaoCidade.esquecer(p.level(), meu);
		else if (!guardaOsBlocos(p, e.getPos()))
			e.setCanceled(true);
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void colocar(BlockEvent.EntityPlaceEvent e) {
		if (!(e.getEntity() instanceof ServerPlayer p))
			return;
		Posse o = posseEm(p.level(), e.getPos());
		if (o == null)
			return;
		if (o.dono.equals(p.getUUID()))
			ProtecaoCidade.marcar(p.level(), e.getPos());
		else if (!isento(p))
			e.setCanceled(true);
	}

	@SubscribeEvent
	public static void explodir(ExplosionEvent.Detonate e) {
		if (e.getLevel() instanceof ServerLevel l && l.dimension() == Level.OVERWORLD && !Cartorio.de(l.getServer()).posses.isEmpty())
			e.getAffectedBlocks().removeIf(b -> posseEm(l, b) != null);
	}

	// ================================================================ Placas "à venda"

	/** Põe ou tira a placa do lote em que {@code onde} está. */
	static void placas(ServerLevel l, BlockPos onde) {
		List<Imovel> todos = Imoveis.noLote(l, onde);
		if (todos.isEmpty())
			return;
		BlockPos p = todos.get(0).placa();
		if (!l.isLoaded(p))
			return;
		Cartorio c = Cartorio.de(l.getServer());
		boolean vaga = todos.stream().anyMatch(i -> !c.posses.containsKey(i.chave()));
		BlockState s = l.getBlockState(p);
		if (vaga && (s.isAir() || s.canBeReplaced()) && l.getBlockState(p.below()).isFaceSturdy(l, p.below(), net.minecraft.core.Direction.UP))
			l.setBlock(p, RegistroMoradia.PLACA.get().defaultBlockState().setValue(BlocoOrientado.FACING, todos.get(0).frente()), 3);
		else if (!vaga && s.is(RegistroMoradia.PLACA))
			l.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
	}

	private static void placasPerto(ServerPlayer p, Set<Long> vistos) {
		Malha.Cidade c = Metropoles.em(p.level(), p.blockPosition());
		if (c == null)
			return;
		Urbanismo u = Urbanismo.de(c);
		int cx = p.blockPosition().getX() >> 4, cz = p.blockPosition().getZ() >> 4;
		for (int x = cx - 4; x <= cx + 4; x++)
			for (int z = cz - 4; z <= cz + 4; z++)
				if (vistos.add((long) x << 32 | z & 0xFFFFFFFFL))
					for (Urbanismo.Lote o : u.lotesNoChunk(x, z)) {
						List<Imovel> i = Imoveis.doLote(p.level(), u, o);
						if (!i.isEmpty())
							placas(p.level(), i.get(0).placa());
					}
	}

	@SubscribeEvent
	public static void tick(ServerTickEvent.Post e) {
		int t = e.getServer().getTickCount();
		if (t % 60 == 7) {
			Set<Long> vistos = new HashSet<>();
			for (ServerPlayer p : e.getServer().getPlayerList().getPlayers())
				if (p.level().dimension() == Level.OVERWORLD)
					placasPerto(p, vistos);
		}
		if (t % 100 != 31)
			return;
		Cartorio c = Cartorio.de(e.getServer());
		int hoje = Cidades.dia(e.getServer().overworld());
		for (ServerPlayer p : e.getServer().getPlayerList().getPlayers()) {
			for (Posse o : c.de(p.getUUID())) {
				o.nomeDono = p.getName().getString();
				retratar(e.getServer().overworld(), o);
				aluguel(p, o, hoje);
			}
		}
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent e) {
		Visitas.limpar();
	}

	/** {@code /imoveis}: a tela da imobiliária; {@code /imoveis meus}: o que é seu. */
	@SubscribeEvent
	public static void comandos(RegisterCommandsEvent ev) {
		ev.getDispatcher().register(Commands.literal("imoveis").executes(c -> {
			ServerPlayer p = c.getSource().getPlayerOrException();
			if (casas(p).isEmpty())
				Rede.imobiliaria(p, null);
			else
				Rede.lar(p, 0, "", true);
			return 1;
		}).then(Commands.literal("procurar").executes(c -> {
			Rede.imobiliaria(c.getSource().getPlayerOrException(), null);
			return 1;
		})));
	}

	/** Metade de baixo da porta. */
	static BlockPos base(BlockState s, BlockPos p) {
		return s.hasProperty(DoorBlock.HALF) && s.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? p.below() : p;
	}

	/** Abre ou fecha a porta do imóvel (as visitas e os fregueses passam por ela). */
	public static void porta(ServerLevel l, BlockPos p, boolean abrir) {
		BlockState s = l.getBlockState(p);
		if (s.getBlock() instanceof DoorBlock d && s.getValue(DoorBlock.OPEN) != abrir)
			d.setOpen(null, l, s, p, abrir);
	}
}
