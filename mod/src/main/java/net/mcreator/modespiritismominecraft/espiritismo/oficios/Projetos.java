package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import org.jspecify.annotations.Nullable;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Gps;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.EstruturaCidade;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.PecaEspirita;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** A horta ou a praça que o bairro escolhe e ergue aos poucos, no lugar de um estacionamento vazio, à vista de todos. */
@EventBusSubscriber
public final class Projetos {
	public record Tipo(String nome, Modelo modelo, String item, String descricao) {
	}

	/** @param placa onde fica a placa do projeto, na calçada */
	record Terreno(Urbanismo.Lote lote, BlockPos placa, BlockPos canto) {
	}

	static final Tipo[] TIPOS = {new Tipo("Horta do bairro", Modelo.HORTA, "minecraft:carrot", "Canteiros de verdura para quem quiser colher e aprender a plantar."),
			new Tipo("Praça do bairro", Modelo.PRACINHA, "minecraft:oak_sapling", "Sombra, bancos e lugar para as crianças. O bairro se encontra ali.")};
	/** Vinténs por doação, e quanto cada ajuda soma ao progresso. */
	static final int DOACAO = 20, POR_DOACAO = 6, POR_MATERIAL = 8, POR_MUTIRAO = 20, POR_DIA = 5;

	/** Os blocos que faltam erguer, na ordem, e o progresso em que a lista foi feita. */
	private static final class Obra {
		final List<BlockPos> onde = new ArrayList<>();
		final List<BlockState> que = new ArrayList<>();
		int de, feitos;
	}

	private static final Map<String, Obra> OBRAS = new HashMap<>();

	private Projetos() {
	}

	@Nullable
	static Terreno terreno(ServerLevel l, Malha.Cidade c, Bairro b) {
		Urbanismo u = Urbanismo.de(c);
		List<Urbanismo.Lote> v = new ArrayList<>();
		for (Urbanismo.Lote o : u.lotes)
			if (o.modelo() == Modelo.ESTACIONAMENTO)
				v.add(o);
		int i = b.fase == Bairro.PRONTO ? b.prontos - 1 : b.prontos;
		if (i < 0 || i >= v.size())
			return null;
		double meio = c.raio();
		v.sort(Comparator.comparingDouble(o -> Math.hypot(o.u() + 8 - meio, o.v() + 8 - meio)));
		Urbanismo.Lote o = v.get(i);
		int piso = Metropoles.piso(l, c);
		return new Terreno(o, Enderecos.local(u, piso, o, 2, 1, -1), new BlockPos(u.mundoX(o.u()), piso, u.mundoZ(o.v())));
	}

	// ================================================================ Placa

	static void abrir(ServerPlayer p) {
		pagina(p, Folha.BALCAO);
	}

	static void pagina(ServerPlayer p, int estilo) {
		ServerLevel l = p.level();
		Malha.Cidade c = Enderecos.cidade(l, p.position());
		if (c == null) {
			new Folha(estilo, "Projeto do bairro", "", 0x5BA867).texto("Os projetos do bairro acontecem nas cidades grandes. Aqui não há nenhum.").mandar(p);
			return;
		}
		Bairro b = Bairro.de(l, c);
		Terreno t = terreno(l, c, b);
		Folha f = new Folha(estilo, "Projeto do bairro", c.nome() + " · clima " + b.nomeDoClima().toLowerCase(java.util.Locale.ROOT), 0x5BA867);
		if (t == null)
			f.texto("Todos os terrenos vagos da cidade já viraram lugar de encontro. Que coisa boa.");
		else if (b.fase == Bairro.VOTACAO) {
			f.texto("Este estacionamento vive vazio. Os vizinhos votaram e deu empate: falta o seu voto. O que ele deve virar?");
			for (int i = 0; i < TIPOS.length; i++)
				f.cartao(TIPOS[i].item, TIPOS[i].nome, TIPOS[i].descricao).botao("Votar", "voto", "", i);
		} else if (b.fase == Bairro.OBRA) {
			f.texto("Primeiro sai o estacionamento; depois a obra sobe, com o que cada um pode dar. Volte para ver crescer.");
			f.cartao(TIPOS[b.projeto].item, TIPOS[b.projeto].nome, b.progresso + "% da obra pronta").barra(b.progresso).botao("Ver no mapa", "ir", "projeto", 0);
			f.cartao("minecraft:oak_planks", "Doar material", "16 tábuas ou 16 pedregulhos: +" + POR_MATERIAL + "%").botao("Entregar", "material", "", 0);
			f.cartao("material_obra", "Mutirão", "Assentar material com as próprias mãos: +" + POR_MUTIRAO + "%").botao("Participar", "voluntario", "MUTIRAO", 0);
			f.cartao("cedula_10", "Doar vinténs", Carteira.nome(DOACAO) + ": +" + POR_DOACAO + "%").botao("Doar", "doar", "", 0);
		} else
			f.texto("Ficou pronto, e foi feito por todos. Em alguns dias o bairro escolhe o próximo.").cartao(TIPOS[b.projeto].item, TIPOS[b.projeto].nome, "Obra concluída").barra(100).botao("Ver no mapa", "ir", "projeto", 0);
		f.mandar(p);
	}

	private static Malha.Cidade aqui(ServerPlayer p, int fase) {
		Malha.Cidade c = Enderecos.cidade(p.level(), p.position());
		return c == null || Bairro.de(p.level(), c).fase != fase || terreno(p.level(), c, Bairro.de(p.level(), c)) == null ? null : c;
	}

	static void votar(ServerPlayer p, int i) {
		Malha.Cidade c = aqui(p, Bairro.VOTACAO);
		if (c == null || i < 0 || i >= TIPOS.length)
			return;
		Bairro b = Bairro.de(p.level(), c);
		b.projeto = i;
		b.fase = Bairro.OBRA;
		b.progresso = 6;
		b.erguido = 0;
		b.dia = Cidades.dia(p.level());
		Bairro.salvar(p.level());
		Cidades.noticiar(p.level(), p.position(), "Bairro decide: o estacionamento vazio vai virar " + TIPOS[i].nome.toLowerCase(java.util.Locale.ROOT) + ".");
		abrir(p);
	}

	static void doar(ServerPlayer p, int n) {
		Malha.Cidade c = aqui(p, Bairro.OBRA);
		if (c == null)
			return;
		if (!Carteira.pagar(p, DOACAO)) {
			p.sendOverlayMessage(net.minecraft.network.chat.Component.literal("Faltam vinténs. Trabalho no mutirão vale até mais."));
			return;
		}
		avancar(p, c, POR_DOACAO);
		abrir(p);
	}

	static void material(ServerPlayer p) {
		Malha.Cidade c = aqui(p, Bairro.OBRA);
		if (c == null)
			return;
		for (int k = 0; k < p.getInventory().getContainerSize(); k++) {
			ItemStack s = p.getInventory().getItem(k);
			if (s.getCount() >= 16 && (s.is(ItemTags.PLANKS) || s.is(Items.COBBLESTONE))) {
				s.shrink(16);
				avancar(p, c, POR_MATERIAL);
				abrir(p);
				return;
			}
		}
		p.sendOverlayMessage(net.minecraft.network.chat.Component.literal("Leve um monte de 16 tábuas ou de 16 pedregulhos."));
	}

	/** Soma ao progresso da cidade do jogador (também para testes e para o robô). */
	public static void avancar(ServerPlayer p, Malha.Cidade c, int v) {
		Bairro b = Bairro.de(p.level(), c);
		if (b.fase != Bairro.OBRA)
			return;
		b.progresso = Math.min(100, b.progresso + v);
		b.clima(1);
		OficiosApi.somarReputacao(p, Enderecos.chave(c), 2);
		if (Moralidade.pronto(p, "projeto_bairro", 6000))
			Moralidade.ganhoRotina(p, 1, "Ajudou na obra do bairro");
		Bairro.salvar(p.level());
	}

	// ================================================================ Obra

	/** Chamado de tempos em tempos para cada jogador numa cidade grande. */
	static void cuidar(ServerPlayer p, Malha.Cidade c) {
		ServerLevel l = p.level();
		Bairro b = Bairro.de(l, c);
		int hoje = Cidades.dia(l);
		if (b.fase == Bairro.OBRA && b.dia != hoje) {
			b.progresso = Math.min(100, b.progresso + POR_DIA * Math.clamp(hoje - b.dia, 0, 4)); // os vizinhos também trabalham
			b.dia = hoje;
			Bairro.salvar(l);
		} else if (b.fase == Bairro.PRONTO && hoje - b.dia >= 4) {
			b.fase = Bairro.VOTACAO;
			Bairro.salvar(l);
		}
		Terreno t = terreno(l, c, b);
		if (t == null || p.position().distanceTo(t.canto.getCenter()) > 56 || !l.hasChunksAt(t.canto.offset(-2, 0, -2), t.canto.offset(17, 0, 17)))
			return;
		if (b.fase != Bairro.PRONTO && !l.getBlockState(t.placa).is(RegistroOficios.PLACA_PROJETO))
			l.setBlockAndUpdate(t.placa, RegistroOficios.PLACA_PROJETO.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, t.lote.frente()));
		if (b.fase != Bairro.OBRA || b.erguido >= b.progresso)
			return;
		String k = Enderecos.chave(c);
		Obra o = OBRAS.get(k);
		if (o == null)
			OBRAS.put(k, o = planejar(l, t, b));
		int alvo = b.progresso >= 100 ? o.onde.size() : o.onde.size() * (b.progresso - o.de) / Math.max(1, 100 - o.de), passo = Math.max(12, o.onde.size() / 60);
		for (; o.feitos < alvo && passo-- > 0; o.feitos++) {
			BlockPos q = o.onde.get(o.feitos);
			l.setBlock(q, o.que.get(o.feitos), Block.UPDATE_CLIENTS | Block.UPDATE_SKIP_ALL_SIDEEFFECTS);
			if (o.feitos % 6 == 0)
				l.sendParticles(ParticleTypes.POOF, q.getX() + 0.5, q.getY() + 0.8, q.getZ() + 0.5, 2, 0.3, 0.1, 0.3, 0.01);
			if (passo % 24 == 0)
				l.playSound(null, q, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.7F, 0.9F + l.getRandom().nextFloat() * 0.3F);
		}
		if (o.feitos < alvo)
			return;
		b.erguido = b.progresso;
		if (b.progresso >= 100) {
			OBRAS.remove(k);
			l.setBlockAndUpdate(t.placa, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
			b.fase = Bairro.PRONTO;
			b.prontos++;
			b.dia = hoje;
			b.clima(15);
			String nome = TIPOS[b.projeto].nome;
			Cidades.noticiar(l, t.canto.getCenter(), nome + " fica pronta, e a vizinhança inteira aparece para ver.");
			Canal.cartao(p, TIPOS[b.projeto].item, nome + " está de pé!", "Feita por muitas mãos, inclusive as suas.");
		}
		Bairro.salvar(l);
	}

	/** Constrói tudo de uma vez, anota e devolve o que ainda não é hora de mostrar (no mesmo instante: ninguém vê). */
	private static Obra planejar(ServerLevel l, Terreno t, Bairro b) {
		Obra o = new Obra();
		o.de = b.erguido;
		Modelo m = TIPOS[b.projeto].modelo;
		BlockPos c = t.canto;
		BoundingBox caixa = new BoundingBox(c.getX(), Math.max(l.getMinY(), c.getY() - 3), c.getZ(), c.getX() + 15, c.getY() + m.altura + 2, c.getZ() + 15);
		List<BlockPos> onde = new ArrayList<>();
		List<BlockState> antes = new ArrayList<>();
		for (BlockPos q : BlockPos.betweenClosed(caixa.minX(), caixa.minY(), caixa.minZ(), caixa.maxX(), caixa.maxY(), caixa.maxZ())) {
			onde.add(q.immutable());
			antes.add(l.getBlockState(q));
		}
		new PecaEspirita(m, t.lote.estilo(), c.getX(), c.getY(), c.getZ(), t.lote.direcao(), false, 1 << EstruturaCidade.BIT_PAVIMENTO, "").construir(l, caixa);
		record Troca(BlockPos onde, BlockState que) {
		}
		List<Troca> v = new ArrayList<>();
		for (int i = 0; i < onde.size(); i++) {
			BlockState d = l.getBlockState(onde.get(i));
			if (d != antes.get(i)) {
				v.add(new Troca(onde.get(i), d));
				l.setBlock(onde.get(i), antes.get(i), Block.UPDATE_CLIENTS | Block.UPDATE_SKIP_ALL_SIDEEFFECTS);
			}
		}
		v.sort(Comparator.comparingInt(q -> q.que.isAir() ? -q.onde.getY() - 10000 : q.onde.getY())); // primeiro sai o que havia, de cima para baixo
		for (Troca q : v) {
			o.onde.add(q.onde);
			o.que.add(q.que);
		}
		return o;
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent e) {
		OBRAS.clear();
	}

	static void irAte(ServerPlayer p) {
		Malha.Cidade c = Enderecos.cidade(p.level(), p.position());
		Terreno t = c == null ? null : terreno(p.level(), c, Bairro.de(p.level(), c));
		if (t != null)
			Gps.ir(p, t.placa.getX(), t.placa.getZ());
	}
}
