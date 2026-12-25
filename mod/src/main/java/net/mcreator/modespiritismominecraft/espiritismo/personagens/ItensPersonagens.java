package net.mcreator.modespiritismominecraft.espiritismo.personagens;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.Objetivo;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.BibliotecaApi;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.Catalogo;
import net.mcreator.modespiritismominecraft.espiritismo.itens.ObraItem;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Central;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Lugares;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Missoes;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.personagens.Personagem.Plano;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.MoradorEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Itens "Pelos livros". Nenhum é amuleto: servem para ler, anotar, encontrar pessoas, beber e ajudar em segredo. */
public final class ItensPersonagens {
	private ItensPersonagens() {
	}

	private static void dicas(Consumer<Component> b, List<String> linhas) {
		for (String s : linhas)
			b.accept(Component.literal(s).withStyle(ChatFormatting.GRAY));
	}

	/** Item simples com dica; a ação (se houver) roda no servidor. */
	public static class ItemComDica extends Item {
		private final List<String> dica;
		private final Consumer<ServerPlayer> acao;

		public ItemComDica(Properties p, Consumer<ServerPlayer> acao, String... dica) {
			super(p);
			this.acao = acao;
			this.dica = List.of(dica);
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			if (acao == null)
				return super.use(level, player, hand);
			if (player instanceof ServerPlayer sp)
				acao.accept(sp);
			return InteractionResult.SUCCESS;
		}

		@Override
		public void appendHoverText(ItemStack s, TooltipContext c, TooltipDisplay d, Consumer<Component> b, TooltipFlag f) {
			dicas(b, dica);
		}
	}

	/** Volume da coleção: abre como livro; agachado abre a ficha na Biblioteca (herdado de ObraItem). */
	public static class VolumeItem extends ObraItem {
		public VolumeItem(Properties p) {
			super(p);
		}

		@Override
		public void appendHoverText(ItemStack s, TooltipContext c, TooltipDisplay d, Consumer<Component> b, TooltipFlag f) {
			dicas(b, List.of("Resumo original do mod, com referências.", "Use para ler; agache e use para a ficha na Biblioteca."));
		}
	}

	// ================================================================ Caderneta

	/** Lista os livros com o progresso; cada linha abre os personagens daquele livro. */
	public static void caderneta(ServerPlayer p) {
		if (!Moralidade.pronto(p, "caderneta_livros", 20))
			return;
		p.level().playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1F, 1.2F);
		int n = (int) Personagens.todos().stream().filter(x -> Conversa.respondeu(p, x)).count();
		p.sendSystemMessage(Component.literal("✦ Caderneta dos Livros: conversas " + n + "/" + Personagens.todos().size() + ", retratos " + RetratoBlock.vistos(p) + "/" + Pioneiros.TODOS.size()).withStyle(ChatFormatting.GOLD));
		for (String obra : Personagens.obras()) {
			List<Personagem> l = Personagens.daObra(obra);
			long ok = l.stream().filter(x -> Conversa.respondeu(p, x)).count();
			p.sendSystemMessage(Component.literal("  " + (ok == l.size() ? "✔ " : "• ")).withStyle(ok == l.size() ? ChatFormatting.GREEN : ChatFormatting.GRAY)
					.append(Conversa.botao(Personagens.titulo(obra), "/personagem livro " + obra, "Ver quem procurar e onde")).append(Component.literal(" " + ok + "/" + l.size()).withStyle(ChatFormatting.GRAY)));
		}
	}

	/** Quem é de cada livro e onde está; o botão aponta a seta do HUD se for no mesmo plano. */
	public static boolean livro(ServerPlayer p, String obra) {
		Catalogo.Obra o = Catalogo.get(obra);
		List<Personagem> l = Personagens.daObra(obra);
		if (o == null || l.isEmpty())
			return false;
		p.sendSystemMessage(Component.literal("✦ " + o.titulo()).withStyle(ChatFormatting.GOLD).append(Component.literal(" — " + o.autoria() + ", " + o.ano()).withStyle(ChatFormatting.GRAY)));
		for (Personagem x : l) {
			MutableComponent m = Component.literal("  " + (Conversa.respondeu(p, x) ? "✔ " : "• ") + x.nome()).withStyle(ChatFormatting.AQUA)
					.append(Component.literal(" (" + x.capitulos() + "): " + x.onde() + ". ").withStyle(ChatFormatting.GRAY));
			p.sendSystemMessage(m.append(Conversa.botao("Apontar", "/personagem apontar " + x.id(), "A seta no canto da tela mostra o caminho")));
		}
		p.sendSystemMessage(Component.literal("  ").append(Conversa.botao("Abrir na Biblioteca", "/personagem obra " + obra, "Ficha, contexto e direitos da obra")));
		return true;
	}

	/** Aponta a seta do HUD. Devolve false se o personagem está em outro plano ou o lugar ainda não foi achado. */
	public static boolean apontar(ServerPlayer p, Personagem x) {
		ServerLevel l = p.level();
		PersonagemEntity e = Aparecimento.oficial(l, x.id());
		BlockPos pos = e != null ? e.blockPosition() : x.plano() == Plano.TERRA ? Lugares.localizar(p, Lugares.get(x.local())) : Aparecimento.posicao(l, x);
		if (pos == null) {
			String plano = switch (x.plano()) {
				case TERRA -> "na Terra";
				case NOSSO_LAR -> "em Nosso Lar";
				case UMBRAL -> "no Umbral, e ir até lá é opcional";
			};
			Conversa.nota(p, x.nome() + " fica " + plano + ": " + x.onde() + ". Se você já está nesse plano, tente de novo daqui a pouco.");
			return false;
		}
		Objetivo.definir(p, pos);
		Conversa.nota(p, "A seta aponta para " + x.nome() + " (" + x.onde() + ").");
		return true;
	}

	// ================================================================ Psicoscópio de estudo

	/** Ficha de um personagem: livro, capítulos, papel e o que é adaptação do jogo. */
	public static void ficha(ServerPlayer p, Personagem x) {
		p.sendSystemMessage(Component.literal("✦ " + x.nome()).withStyle(ChatFormatting.GOLD).append(Component.literal(" — " + x.papel()).withStyle(ChatFormatting.GRAY)));
		p.sendSystemMessage(Component.literal("Livro: " + Conversa.origem(x) + ". Ensina: " + x.ensina()).withStyle(ChatFormatting.WHITE));
		if (!x.adaptacao().isEmpty())
			Conversa.nota(p, "No jogo: " + x.adaptacao());
	}

	/** Olhando para alguém: diz de onde vem. Sem ninguém à vista: aponta o personagem não visitado mais próximo deste plano. */
	public static void psicoscopio(ServerPlayer p) {
		if (!Moralidade.pronto(p, "psicoscopio", 20))
			return;
		if (ProjectileUtil.getHitResultOnViewVector(p, e -> e instanceof LivingEntity && e.isPickable() && !e.isSpectator(), 16) instanceof EntityHitResult h) {
			examinar(p, h.getEntity());
			return;
		}
		ServerLevel l = p.level();
		Personagem melhor = null;
		double md = Double.MAX_VALUE;
		for (Personagem x : Personagens.todos()) {
			if (Conversa.respondeu(p, x))
				continue;
			PersonagemEntity e = Aparecimento.oficial(l, x.id());
			BlockPos b = e != null ? e.blockPosition() : Aparecimento.posicao(l, x);
			double d = b == null ? Double.MAX_VALUE : b.distSqr(p.blockPosition());
			if (d < md) {
				md = d;
				melhor = x;
			}
		}
		if (melhor == null)
			Conversa.nota(p, "Ninguém dos livros por perto. A Caderneta dos Livros mostra onde cada um está.");
		else
			apontar(p, melhor);
	}

	static void examinar(ServerPlayer p, Entity e) {
		if (e instanceof PersonagemEntity pe && pe.personagem() != null)
			ficha(p, pe.personagem());
		else if (e instanceof MoradorEntity m && m.perfil() != null)
			Conversa.nota(p, m.perfil().nome() + ": " + (m.nomeado() && !m.perfil().fonte().isEmpty() ? m.perfil().fonte() : "personagem criado para o jogo (" + m.perfil().tipo().rotulo + ")") + ".");
		else
			Conversa.nota(p, e.getDisplayName().getString() + ": não é personagem de livro.");
	}

	// ================================================================ Casa mental

	/** Três andares (No Mundo Maior, cap. 3) ligados ao que o jogador está fazendo. É imagem de estudo, não diagnóstico. */
	public static void casaMental(ServerPlayer p) {
		if (!Moralidade.pronto(p, "casa_mental", 40))
			return;
		Missoes.Missao m = Central.seguida(p);
		if (m == null)
			m = Missoes.proxima(p, null);
		Personagem u = Conversa.ultimo(p);
		p.sendSystemMessage(Component.literal("✦ Casa mental: três andares para pensar o dia").withStyle(ChatFormatting.GOLD));
		p.sendSystemMessage(Component.literal("  Alto, o ideal: ").withStyle(ChatFormatting.AQUA).append(Component.literal(u == null ? "o que você gostaria de aprender? Converse com alguém dos livros." : u.ensina()).withStyle(ChatFormatting.WHITE)));
		p.sendSystemMessage(Component.literal("  Meio, o esforço de hoje: ").withStyle(ChatFormatting.YELLOW).append(Component.literal(m == null ? "escolha uma tarefa simples e termine." : m.titulo() + ". " + m.objetivo()).withStyle(ChatFormatting.WHITE)));
		p.sendSystemMessage(Component.literal("  Embaixo, o hábito: ").withStyle(ChatFormatting.GREEN).append(Component.literal("o que você tem repetido? ").withStyle(ChatFormatting.WHITE)).append(Conversa.botao("Abrir o diário", "/diario", "Relê o caminho até aqui")));
		Conversa.nota(p, "Imagem do livro No Mundo Maior, cap. 3. Serve para refletir; não é diagnóstico.");
	}

	// ================================================================ Ficha de estudo

	/** Gasta uma ficha e guarda no Diário o que ensinou o último personagem com quem se conversou. */
	public static class FichaItem extends ItemComDica {
		public FichaItem(Properties p) {
			super(p, null, "Guarda no Diário a lição da última conversa com um personagem de livro.", "Gasta uma ficha por anotação.");
		}

		@Override
		public InteractionResult use(Level level, Player player, InteractionHand hand) {
			if (!level.isClientSide())
				anotar(player, player.getItemInHand(hand));
			return InteractionResult.SUCCESS;
		}
	}

	public static boolean anotar(Player p, ItemStack ficha) {
		Personagem u = Conversa.ultimo(p);
		if (u == null) {
			Conversa.nota(p, "Converse primeiro com um personagem dos livros. A Caderneta dos Livros mostra onde encontrá-los.");
			return false;
		}
		if (!DadosNarrativa.marcar(p, u.marca("ficha"))) {
			Conversa.nota(p, "A lição de " + u.nome() + " já está no seu Diário.");
			return false;
		}
		DadosNarrativa.anotar(p, u.nome() + ": " + u.ensina());
		if (!p.isCreative())
			ficha.shrink(1);
		Conversa.nota(p, "Anotado no Diário: " + u.ensina() + " (" + u.referencia() + ")");
		return true;
	}

	// ================================================================ Embrulho sem nome

	/** Ajuda em segredo (ESE, cap. XIII, item 4). Quem recebe não sabe de quem veio, e o jogador não vê pontuação. */
	public static boolean entregar(Player p, LivingEntity quem, ItemStack embrulho) {
		if (p.level().isClientSide() || !Moralidade.pronto(p, "embrulho_sem_nome", 40))
			return false;
		if (!p.isCreative())
			embrulho.shrink(1);
		if (Moralidade.pronto(p, "embrulho_bem", 2400))
			Moralidade.caridadeOculta(p, 2);
		DadosNarrativa.marcar(p, "livro:embrulho");
		if (p.level() instanceof ServerLevel l)
			l.sendParticles(ParticleTypes.HAPPY_VILLAGER, quem.getX(), quem.getY() + 1.6, quem.getZ(), 5, 0.3, 0.3, 0.3, 0);
		Conversa.nota(p, "Você deixou o embrulho e seguiu caminho. Ninguém precisa saber quem foi. (O Evangelho segundo o Espiritismo, cap. XIII, item 4)");
		return true;
	}

	static void manual(ServerPlayer p) {
		BibliotecaApi.abrirEvangelhoNoLar(p);
	}
}
