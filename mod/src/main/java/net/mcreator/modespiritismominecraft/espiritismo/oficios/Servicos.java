package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import org.jspecify.annotations.Nullable;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.Objetivo;
import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.gps.Gps;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.transito.CarroEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Motor das tarefas: põe no mundo quem espera, confere o que foi feito, paga e emenda a próxima do turno. */
@EventBusSubscriber
public final class Servicos {
	/** O que existe no mundo por causa da tarefa de um jogador (nada disso é salvo). */
	static final class Cena {
		final FiguraEntity[] gente;
		int espera = -1, papo;
		Vec3 antes = Vec3.ZERO;

		Cena(int n) {
			gente = new FiguraEntity[Math.max(1, n)];
		}
	}

	private static final Map<UUID, Cena> CENAS = new HashMap<>();
	/** Jogador → quando chega a próxima tarefa do turno. */
	private static final Map<UUID, Long> PROXIMA = new HashMap<>();
	private static final Block[] FLORES = {Blocks.POPPY, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.PINK_TULIP, Blocks.ORANGE_TULIP, Blocks.ALLIUM, Blocks.AZURE_BLUET};

	private Servicos() {
	}

	public static Servico atual(ServerPlayer p) {
		return Carreira.de(p).servico;
	}

	/** Quem espera por este jogador no ponto {@code i}, ou null (testes e robô). */
	@Nullable
	public static FiguraEntity figura(ServerPlayer p, int i) {
		Cena c = CENAS.get(p.getUUID());
		return c == null || i >= c.gente.length ? null : c.gente[i];
	}

	// ================================================================ Começo e fim

	/** Sorteia uma tarefa deste tipo na cidade em que o jogador está e começa; false se aqui não dá. */
	public static boolean oferecer(ServerPlayer p, Tarefa t) {
		if (!atual(p).vazio())
			return false;
		Malha.Cidade c = Enderecos.cidade(p.level(), p.position());
		Servico s = c == null ? null : Pauta.montar(p, c, t);
		if (s == null)
			return false;
		comecar(p, s);
		return true;
	}

	static void comecar(ServerPlayer p, Servico s) {
		Carreira c = Carreira.de(p);
		c.servico = s;
		Carreira.salvar(p);
		CENAS.remove(p.getUUID());
		Item i = Pauta.leva(s.tipo());
		if (i != null)
			p.getInventory().placeItemBackInInventory(new ItemStack(i, s.pontos().size()));
		guiar(p, s);
		Canal.cartao(p, Pauta.icone(s.tipo()), s.tipo().nome, Pauta.instrucao(s, p.level().getGameTime()));
		hud(p);
	}

	static void trocar(ServerPlayer p, Servico s) {
		Carreira.de(p).servico = s;
		Carreira.salvar(p);
		guiar(p, s);
		hud(p);
	}

	/** Aponta o GPS para o próximo passo. */
	static void guiar(ServerPlayer p, Servico s) {
		BlockPos o = s.destino() != 0 && (s.etapa() > 0 && s.tipo().jeito != Tarefa.Jeito.PONTOS || s.pontos().isEmpty()) ? BlockPos.of(s.destino()) : s.proximo() >= 0 ? s.ponto(s.proximo()) : null;
		if (o != null)
			Gps.ir(p, o.getX(), o.getZ());
	}

	static void errar(ServerPlayer p) {
		Servico s = atual(p);
		if (!s.vazio()) {
			Carreira.de(p).servico = s.errar();
			Carreira.salvar(p);
		}
	}

	/** O ponto {@code i} está resolvido. */
	static void feito(ServerPlayer p, int i) {
		Servico s = atual(p);
		if (s.vazio() || i >= s.pontos().size() || s.feito(i))
			return;
		s = s.fazer(i);
		trocar(p, s);
		if (s.faltam() == 0)
			concluir(p);
	}

	/** Quanto vale a tarefa agora, com gorjeta de pontualidade e desconto por erro. */
	static int pagamento(Servico s, long agora) {
		double q = Math.max(0.4, 1 - s.erros() * 0.15);
		return (int) Math.round(s.paga() * q * (s.prazo() > 0 && agora <= s.prazo() ? 1.3 : 1));
	}

	static void concluir(ServerPlayer p) {
		Carreira c = Carreira.de(p);
		Servico s = c.servico;
		Tarefa t = s.tipo();
		if (t == null)
			return;
		c.servico = Servico.NENHUM;
		soltar(p);
		Objetivo.limpar(p);
		Vec3 onde = p.position();
		String cidade = cidade(p);
		if (t.profissao == null) {
			c.voluntario++;
			if (t == Tarefa.MUTIRAO && Enderecos.cidade(p.level(), onde) instanceof Malha.Cidade q)
				Projetos.avancar(p, q, Projetos.POR_MUTIRAO);
			if (cidade != null)
				OficiosApi.somarReputacao(p, cidade, 3);
			OficiosApi.somarClima(p.level(), onde, 2);
			if (Moralidade.pronto(p, "voluntariado", 6000))
				Moralidade.ganhoRotina(p, 2, "Trabalho voluntário");
			Canal.cartao(p, Pauta.icone(t), "A cidade agradece", t == Tarefa.MUTIRAO ? "A obra andou bastante hoje." : t == Tarefa.SOPA ? "Ninguém saiu com fome." : "A conversa plantou uma ideia.");
		} else {
			int antes = c.nivel(t.profissao), v = pagamento(s, p.level().getGameTime());
			c.pratica.merge(t.profissao.name(), 1, Integer::sum);
			c.hoje++;
			Carteira.receber(p, v, t.nome);
			if (cidade != null)
				OficiosApi.somarReputacao(p, cidade, 1);
			if (Moralidade.pronto(p, "trabalho_honesto", 12000))
				Moralidade.ganhoRotina(p, 1, "Trabalho bem feito");
			int agora = c.nivel(t.profissao);
			String texto = "+" + Carteira.nome(v) + (s.erros() == 0 ? " · sem nenhum erro" : "");
			if (agora > antes)
				texto = "Você subiu de nível: " + Profissao.NIVEIS[agora] + "! O salário também sobe.";
			if (c.turno >= 0 && ++c.turno >= Carreira.TURNO) {
				int bonus = t.profissao.base + 4 * agora;
				Carteira.guardar(p, bonus);
				texto = "Turno completo: mais " + Carteira.nome(bonus) + " de prêmio. Bom descanso!";
				encerrarTurno(p);
			} else if (c.turno >= 0)
				PROXIMA.put(p.getUUID(), p.level().getGameTime() + 100);
			Canal.cartao(p, Pauta.icone(t), t.nome + ": feito", texto);
		}
		p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.35F, 1.5F);
		Carreira.salvar(p);
		hud(p);
	}

	@Nullable
	private static String cidade(ServerPlayer p) {
		Malha.Cidade c = Enderecos.cidade(p.level(), p.position());
		return c == null ? null : Enderecos.chave(c);
	}

	/** Larga a tarefa e o turno, sem castigo: outra pessoa assume. */
	public static void desistir(ServerPlayer p) {
		Carreira c = Carreira.de(p);
		Servico s = c.servico;
		if (!s.vazio()) {
			tirar(p, Pauta.leva(s.tipo()), s.faltam());
			if (s.tipo() == Tarefa.CORRIDA_COM_COMPRAS)
				tirar(p, RegistroOficios.SACOLA.get(), 1);
			if (s.tipo().jeito == Tarefa.Jeito.PONTOS && s.etapa() == 1)
				for (int i = 0; i < s.pontos().size(); i++)
					if (!s.feito(i) && p.level().isLoaded(s.ponto(i)))
						limpar(p.level(), s.ponto(i), null);
			c.servico = Servico.NENHUM;
			soltar(p);
			Objetivo.limpar(p);
			Canal.cartao(p, "celular", "Tarefa devolvida", "Sem problema: outra pessoa assume daqui.");
		}
		if (c.turno >= 0)
			encerrarTurno(p);
		Carreira.salvar(p);
		hud(p);
	}

	static void encerrarTurno(ServerPlayer p) {
		Carreira.de(p).turno = -1;
		PROXIMA.remove(p.getUUID());
		Taxi.devolver(p);
	}

	static void agendarProxima(ServerPlayer p, int ticks) {
		PROXIMA.put(p.getUUID(), p.level().getGameTime() + ticks);
	}

	private static void soltar(ServerPlayer p) {
		Cena c = CENAS.remove(p.getUUID());
		if (c != null)
			for (FiguraEntity f : c.gente)
				if (f != null) {
					f.stopRiding();
					f.manter(100); // despede-se e volta para dentro
					f.papel(q -> Rodas.balao(f, "Valeu de novo. Vá com calma!", 60, 0));
				}
	}

	static int contar(ServerPlayer p, Item i) {
		int n = 0;
		for (int k = 0; k < p.getInventory().getContainerSize(); k++)
			if (p.getInventory().getItem(k).is(i))
				n += p.getInventory().getItem(k).getCount();
		return n;
	}

	/** Tira até {@code n}; false (sem mexer) se não houver tantos. */
	static boolean tirar(ServerPlayer p, @Nullable Item i, int n) {
		if (i == null || contar(p, i) < n)
			return i == null;
		for (int k = 0; k < p.getInventory().getContainerSize() && n > 0; k++) {
			ItemStack s = p.getInventory().getItem(k);
			if (s.is(i)) {
				int m = Math.min(n, s.getCount());
				s.shrink(m);
				n -= m;
			}
		}
		return true;
	}

	// ================================================================ Painel do serviço

	/** Atualiza o cartão fixo com a tarefa em andamento. */
	static void hud(ServerPlayer p) {
		Carreira c = Carreira.de(p);
		CompoundTag t = new CompoundTag();
		Servico s = c.servico;
		if (!s.vazio()) {
			t.putString("item", Pauta.icone(s.tipo()));
			t.putString("titulo", s.tipo().nome);
			if (c.turno >= 0 && s.tipo().profissao != null)
				t.putString("conta", (c.turno + 1) + "/" + Carreira.TURNO);
			t.putString("texto", Pauta.instrucao(s, p.level().getGameTime()));
			t.putInt("cor", s.tipo().profissao == null ? 0xD9709F : s.tipo().profissao.cor);
			t.putLong("prazo", s.prazo());
		} else if (c.turno >= 0) {
			t.putString("item", Pauta.icone(Tarefa.de(c.profissao()).getFirst()));
			t.putString("titulo", "Turno de " + c.profissao().nome.toLowerCase(java.util.Locale.ROOT));
			t.putString("texto", "Esperando a próxima tarefa…");
			t.putInt("cor", c.profissao().cor);
		}
		Canal.mandar(p, "hud", t);
	}

	/** Quem usa a ferramenta fora de hora vê de novo o que falta fazer. */
	static void lembrar(ServerPlayer p) {
		Servico s = atual(p);
		p.sendOverlayMessage(Component.literal(s.vazio() ? "Sem tarefa agora. A agência de empregos fica perto da prefeitura." : Pauta.instrucao(s, p.level().getGameTime())));
	}

	// ================================================================ A cada instante

	@SubscribeEvent
	public static void aoPassar(PlayerTickEvent.Post ev) {
		if (!(ev.getEntity() instanceof ServerPlayer p) || p.tickCount % 5 != 2 || p.level().dimension() != Level.OVERWORLD)
			return;
		Carreira c = Carreira.de(p);
		if (c.servico.vazio()) {
			Long q = PROXIMA.get(p.getUUID());
			if (c.turno >= 0 && (q == null || p.level().getGameTime() >= q)) {
				List<Tarefa> v = Tarefa.de(c.profissao());
				Tarefa t = v.get((c.pratica(c.profissao()) + c.turno) % v.size()); // uma de cada, em rodízio
				if (!oferecer(p, t))
					agendarProxima(p, 200);
			}
			return;
		}
		Cena x = CENAS.computeIfAbsent(p.getUUID(), k -> new Cena(c.servico.pontos().size()));
		switch (c.servico.tipo().jeito) {
			case CARONA -> Taxi.andar(p, c.servico, x);
			case GENTE -> gente(p, c.servico, x);
			case JUNTO -> junto(p, c.servico, x);
			case PONTOS -> pontos(p, c.servico);
			case FOTO -> {
			}
		}
		if (p.tickCount % 200 == 2)
			hud(p);
	}

	/** Garante (ou recolhe) a figura do ponto {@code i} conforme a distância; devolve-a, ou null se está longe. */
	@Nullable
	static FiguraEntity presente(ServerPlayer p, Servico s, Cena x, int i) {
		FiguraEntity f = x.gente[i];
		double d = p.position().distanceTo(s.pe(i));
		if (f != null && f.isRemoved())
			f = x.gente[i] = null;
		if (f == null && d < 44) {
			Pessoa q = Pauta.quem(s, i);
			f = x.gente[i] = FiguraEntity.criar(p.level(), s.pe(i).add(0, Pauta.sentada(s.tipo()) ? 0.5 : 0, 0), Pauta.giro(p.level(), s, i), q, Pauta.sentada(s.tipo()) ? FiguraEntity.Pose.SENTADA : FiguraEntity.Pose.EM_PE, false);
			if (f != null) {
				FiguraEntity g = f;
				f.papel(j -> {
					Servico k = atual(j);
					if (!j.getUUID().equals(p.getUUID()) || k.semente() != s.semente())
						Rodas.balao(g, "Estou esperando uma pessoa.", 60, 0);
					else if (k.feito(i))
						Rodas.balao(g, "Já me ajudou muito. Valeu!", 60, 0);
					else
						Conversas.roteiro(j, g, q, Pauta.papel(k.tipo()), () -> Falas.comecar(j, atual(j), i, q));
				});
				String b = Pauta.chamada(s.tipo(), i);
				if (!b.isEmpty())
					Rodas.balao(f, b, 100, 0);
			}
		}
		if (f != null)
			f.manter(60);
		return f;
	}

	private static void gente(ServerPlayer p, Servico s, Cena x) {
		for (int i = 0; i < s.pontos().size(); i++) {
			FiguraEntity f = presente(p, s, x, i);
			if (f != null && f.pose() == FiguraEntity.Pose.EM_PE && p.distanceTo(f) < 14)
				f.olhar(p.position());
		}
	}

	/** Alguém que caminha ao lado do jogador até o destino. */
	private static void junto(ServerPlayer p, Servico s, Cena x) {
		if (s.etapa() == 0) {
			gente(p, s, x);
			return;
		}
		FiguraEntity f = x.gente[0];
		if (f == null || f.isRemoved()) { // voltou ao jogo no meio do caminho: a pessoa está ao lado
			f = x.gente[0] = FiguraEntity.criar(p.level(), p.position().add(1.5, 0, 0), 0, Pauta.quem(s, 0), FiguraEntity.Pose.EM_PE, false);
			if (f == null)
				return;
		}
		f.manter(100);
		Vec3 fim = Vec3.atBottomCenterOf(BlockPos.of(s.destino()));
		if (f.position().distanceTo(fim) < 7) {
			f.ir(fim, 0.12);
			Rodas.balao(f, "Chegamos. Tem até sopa! Foi bom não vir sem companhia.", 100, 0);
			feito(p, 0);
			return;
		}
		double d = p.distanceTo(f);
		if (d > 3) {
			Vec3 v = p.position().subtract(f.position());
			f.ir(f.position().add(v.normalize().scale(v.length() - 2)), d > 8 ? 0.26 : 0.16);
		} else
			f.ir(null, 0);
		if (d > 18 && x.papo % 24 == 0)
			Rodas.balao(f, "Espera! Meu passo é curto.", 60, 0);
		else if (x.papo % 90 == 40)
			Rodas.balao(f, Falas.CAMINHO[x.papo / 90 % Falas.CAMINHO.length], 120, 0);
		x.papo++;
	}

	// ================================================================ Pontos na rua

	private static BlockState peca(Tarefa t) {
		return (t == Tarefa.CANTEIROS ? RegistroOficios.CANTEIRO_SECO : t == Tarefa.LIMPEZA ? RegistroOficios.LIXO : RegistroOficios.MATERIAL).get().defaultBlockState();
	}

	/** Escolhe os lugares quando o jogador chega perto e põe lá o que cuidar. */
	private static void pontos(ServerPlayer p, Servico s) {
		ServerLevel l = p.level();
		BlockPos o = BlockPos.of(s.destino());
		if (s.etapa() != 0 || p.position().distanceTo(o.getCenter()) > 40)
			return;
		RandomSource r = RandomSource.create(s.semente());
		List<Long> v = new ArrayList<>();
		for (int volta = 0; volta < 2 && v.size() < 5; volta++)
			for (int k = 0; k < 400 && v.size() < 5; k++) {
				BlockPos b = Pauta.canto(l, s, o, r);
				if (b == null || !l.isLoaded(b) || !l.getBlockState(b).isAir() || !l.getBlockState(b.above()).isAir() || !l.getBlockState(b.below()).isFaceSturdy(l, b.below(), net.minecraft.core.Direction.UP)
						|| volta == 0 && s.tipo() == Tarefa.CANTEIROS && !l.getBlockState(b.below()).is(Blocks.GRASS_BLOCK) || !l.canSeeSky(b))
					continue;
				boolean longe = true;
				for (long q : v)
					longe &= BlockPos.of(q).distManhattan(b) > 3;
				if (longe)
					v.add(b.asLong());
			}
		if (v.isEmpty())
			return;
		for (long b : v)
			l.setBlockAndUpdate(BlockPos.of(b), peca(s.tipo()).setValue(HorizontalDirectionalBlock.FACING, net.minecraft.core.Direction.from2DDataValue(r.nextInt(4))));
		trocar(p, s.pontos(v).etapa(1));
	}

	/** Clicou num canteiro seco, no lixo ou no material: vale também para quem não está em serviço. */
	static void cuidar(ServerPlayer p, BlockPos pos) {
		ServerLevel l = p.level();
		BlockState b = l.getBlockState(pos);
		if (b.is(RegistroOficios.CANTEIRO_SECO) && contar(p, RegistroOficios.REGADOR.get()) == 0 && contar(p, net.minecraft.world.item.Items.WATER_BUCKET) == 0) {
			p.sendOverlayMessage(Component.literal("Precisa de um regador (ou de um balde de água)."));
			return;
		}
		Servico s = atual(p);
		int i = s.vazio() || s.tipo().jeito != Tarefa.Jeito.PONTOS ? -1 : s.pontos().indexOf(pos.asLong());
		if (b.is(RegistroOficios.MATERIAL) && i < 0) {
			p.sendOverlayMessage(Component.literal("Material da obra do bairro. Para ajudar, fale com a placa do projeto."));
			return;
		}
		limpar(l, pos, p);
		if (i >= 0)
			feito(p, i);
	}

	private static void limpar(ServerLevel l, BlockPos pos, @Nullable ServerPlayer p) {
		BlockState b = l.getBlockState(pos);
		Vec3 c = Vec3.atBottomCenterOf(pos);
		if (b.is(RegistroOficios.CANTEIRO_SECO)) {
			BlockState flor = FLORES[Math.floorMod(pos.hashCode(), FLORES.length)].defaultBlockState();
			l.setBlockAndUpdate(pos, flor.canSurvive(l, pos) ? flor : Blocks.AIR.defaultBlockState());
			l.sendParticles(ParticleTypes.SPLASH, c.x, c.y + 0.6, c.z, 24, 0.4, 0.2, 0.4, 0);
			l.sendParticles(ParticleTypes.HAPPY_VILLAGER, c.x, c.y + 0.5, c.z, 8, 0.4, 0.3, 0.4, 0);
			if (p != null)
				l.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 0.5F, 1.5F);
		} else if (b.is(RegistroOficios.LIXO) || b.is(RegistroOficios.MATERIAL)) {
			l.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
			l.sendParticles(b.is(RegistroOficios.LIXO) ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.POOF, c.x, c.y + 0.4, c.z, 8, 0.3, 0.2, 0.3, 0.01);
			if (p != null)
				l.playSound(null, pos, b.is(RegistroOficios.LIXO) ? SoundEvents.ITEM_PICKUP : SoundEvents.STONE_PLACE, SoundSource.PLAYERS, 0.6F, 1F);
		}
	}

	// ================================================================ Foto e jogos de mesa

	static void fotografar(ServerPlayer p) {
		Servico s = atual(p);
		p.level().playSound(null, p.blockPosition(), SoundEvents.SPYGLASS_USE, SoundSource.PLAYERS, 0.8F, 1.6F);
		Canal.mandar(p, "flash", new CompoundTag());
		if (s.vazio() || s.tipo() != Tarefa.FOTO) {
			p.sendOverlayMessage(Component.literal("Clique! Sem pauta de foto agora, essa fica para o álbum."));
			return;
		}
		Vec3 alvo = Vec3.atCenterOf(BlockPos.of(s.destino())), d = alvo.subtract(p.getEyePosition());
		double longe = d.horizontalDistance();
		if (longe > 60)
			p.sendOverlayMessage(Component.literal("Daqui não aparece direito. Chegue mais perto."));
		else if (longe < 12)
			p.sendOverlayMessage(Component.literal("Perto demais: só saiu parede. Dê uns passos para trás."));
		else if (d.normalize().dot(p.getLookAngle()) < 0.86)
			p.sendOverlayMessage(Component.literal("Saiu a rua inteira, menos o assunto. Mire em " + s.lugar() + "."));
		else {
			Cidades.noticiar(p.level(), p.position(), "A foto da capa de hoje mostra " + s.lugar() + ", por " + p.getName().getString() + ".");
			feito(p, 0);
		}
	}

	@SubscribeEvent
	public static void aoEntrar(PlayerEvent.PlayerLoggedInEvent e) {
		if (e.getEntity() instanceof ServerPlayer p)
			hud(p);
	}

	@SubscribeEvent
	public static void aoSair(PlayerEvent.PlayerLoggedOutEvent e) {
		Cena c = CENAS.remove(e.getEntity().getUUID());
		if (c != null)
			for (FiguraEntity f : c.gente)
				if (f != null)
					f.discard();
		PROXIMA.remove(e.getEntity().getUUID());
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent e) {
		CENAS.clear();
		PROXIMA.clear();
	}
}
