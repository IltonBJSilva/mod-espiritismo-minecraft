package net.mcreator.modespiritismominecraft.espiritismo.personagens;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;

import java.util.List;

/**
 * Conversa com um personagem literário: as falas vêm em ordem, depois recomeçam; a pergunta de discernimento pode ser
 * respondida (e repensada) quando o jogador quiser. Marcas em DadosNarrativa: {@code livro:<id>:conheceu},
 * {@code livro:<id>:respondeu}; valores {@code livro:<id>:fala}, {@code :escolha} (1..n) e {@code :quando}.
 */
public final class Conversa {
	private Conversa() {
	}

	/** Distância para ouvir a resposta (mesma regra das histórias). */
	public static final int ALCANCE = 8;

	// ---------------------------------------------------------------- Textos

	/** "Os Mensageiros (cap. 4)". */
	public static String origem(Personagem p) {
		return Personagens.titulo(p.obra()) + " (" + p.capitulos() + ")";
	}

	/** Rótulo obrigatório de toda fala. */
	public static String rotulo(Personagem p) {
		return "Personagem do livro " + Personagens.titulo(p.obra()) + "; fala adaptada para o jogo.";
	}

	static MutableComponent linha(Personagem p, String texto) {
		String nota = rotulo(p) + "\nOnde aparece no livro: " + p.capitulos() + "." + (p.adaptacao().isEmpty() ? "" : "\nNo jogo: " + p.adaptacao());
		return Component.literal(p.nome()).withStyle(s -> s.withColor(ChatFormatting.AQUA).withHoverEvent(new HoverEvent.ShowText(Component.literal(nota))))
				.append(Component.literal(": ").withStyle(ChatFormatting.GRAY)).append(Component.literal(texto).withStyle(ChatFormatting.WHITE));
	}

	static MutableComponent botao(String texto, String comando, String dica) {
		return Component.literal("[" + texto + "]").withStyle(s -> s.withColor(ChatFormatting.YELLOW).withClickEvent(new ClickEvent.RunCommand(comando))
				.withHoverEvent(new HoverEvent.ShowText(Component.literal(dica))));
	}

	static void nota(Player pl, String texto) {
		pl.sendSystemMessage(Component.literal(texto).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
	}

	// ---------------------------------------------------------------- Estado

	public static boolean conheceu(Player pl, Personagem p) {
		return DadosNarrativa.tem(pl, p.marca("conheceu"));
	}

	public static boolean respondeu(Player pl, Personagem p) {
		return DadosNarrativa.tem(pl, p.marca("respondeu"));
	}

	/** Índice da última escolha, ou -1. */
	public static int escolha(Player pl, Personagem p) {
		return (int) DadosNarrativa.valor(pl, p.marca("escolha"), 0) - 1;
	}

	/** O personagem com quem o jogador conversou por último, ou null. */
	public static Personagem ultimo(Player pl) {
		Personagem r = null;
		long melhor = -1;
		for (Personagem p : Personagens.todos()) {
			long q = DadosNarrativa.valor(pl, p.marca("quando"), -1);
			if (q > melhor) {
				melhor = q;
				r = p;
			}
		}
		return r;
	}

	/** Existe este personagem a até {@link #ALCANCE} blocos? */
	static boolean perto(Player pl, Personagem p) {
		return !pl.level().getEntitiesOfClass(PersonagemEntity.class, pl.getBoundingBox().inflate(ALCANCE), e -> p.id().equals(e.personagemId())).isEmpty();
	}

	// ---------------------------------------------------------------- Ações

	/** Próxima fala e o menu. Devolve o índice da fala dita. */
	public static int conversar(Player pl, Personagem p) {
		if (DadosNarrativa.marcar(pl, p.marca("conheceu"))) {
			nota(pl, "✦ " + rotulo(p) + " " + p.papel() + "." + (p.adaptacao().isEmpty() ? "" : " " + p.adaptacao()));
			tocar(pl);
		}
		DadosNarrativa.definir(pl, p.marca("quando"), pl.level().getGameTime());
		int i = (int) Math.floorMod(DadosNarrativa.valor(pl, p.marca("fala"), 0), (long) p.falas().size());
		DadosNarrativa.definir(pl, p.marca("fala"), i + 1);
		int e = escolha(pl, p);
		if (i == 0 && respondeu(pl, p) && e >= 0 && e < p.pergunta().opcoes().size())
			nota(pl, "Da outra vez você respondeu a " + p.nome() + ": \"" + p.pergunta().opcoes().get(e).texto() + "\"");
		pl.sendSystemMessage(linha(p, p.falas().get(i)));
		pl.sendSystemMessage(Component.literal("  ").append(botao("Ouvir mais", "/personagem ouvir " + p.id(), "Continua a conversa")).append(" ")
				.append(botao(respondeu(pl, p) ? "Repensar a pergunta" : "Pergunta para pensar", "/personagem pergunta " + p.id(), "Não vale nota: é para refletir")).append(" ")
				.append(botao("De que livro vem?", "/personagem livro " + p.obra(), "Mostra o livro, os capítulos e quem mais procurar")));
		return i;
	}

	public static void perguntar(Player pl, Personagem p) {
		pl.sendSystemMessage(linha(p, p.pergunta().texto()));
		List<Personagem.Opcao> o = p.pergunta().opcoes();
		for (int i = 0; i < o.size(); i++) {
			String cmd = "/personagem responder " + p.id() + " " + i, texto = o.get(i).texto();
			pl.sendSystemMessage(Component.literal("  [" + (i + 1) + "] ").withStyle(ChatFormatting.GOLD).append(Component.literal(texto)
					.withStyle(s -> s.withColor(ChatFormatting.YELLOW).withClickEvent(new ClickEvent.RunCommand(cmd)).withHoverEvent(new HoverEvent.ShowText(Component.literal("Clique para responder assim"))))));
		}
	}

	/** Registra a escolha. Na primeira resposta a um personagem de um livro, ele empresta o volume. */
	public static boolean responder(Player pl, Personagem p, int opcao) {
		if (opcao < 0 || opcao >= p.pergunta().opcoes().size())
			return false;
		Personagem.Opcao o = p.pergunta().opcoes().get(opcao);
		DadosNarrativa.marcar(pl, p.marca("conheceu"));
		DadosNarrativa.definir(pl, p.marca("quando"), pl.level().getGameTime());
		DadosNarrativa.definir(pl, p.marca("escolha"), opcao + 1);
		boolean primeira = DadosNarrativa.marcar(pl, p.marca("respondeu"));
		pl.sendSystemMessage(Component.literal("Você: " + o.texto()).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		pl.sendSystemMessage(linha(p, o.resposta()));
		nota(pl, "Para guardar: " + p.ensina() + " (" + p.referencia() + ")");
		if (primeira) {
			if (Moralidade.pronto(pl, "personagem_estudo", 1200))
				Moralidade.ganhoRotina(pl, 1, "Parou para pensar com " + p.nome());
			if (DadosNarrativa.marcar(pl, "livro_emprestado:" + p.obra())) {
				ItemStack s = Volumes.criar(p.obra());
				if (!s.isEmpty()) {
					nota(pl, p.nome() + " lhe empresta um resumo de \"" + Personagens.titulo(p.obra()) + "\".");
					if (!pl.getInventory().add(s))
						pl.drop(s, false);
				}
			}
			tocar(pl);
		}
		return true;
	}

	private static void tocar(Player pl) {
		pl.level().playSound(null, pl.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1F, 1.1F);
	}
}
