package net.mcreator.modespiritismominecraft.espiritismo.populacao.teste;

import net.mcreator.modespiritismominecraft.espiritismo.populacao.Horario;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Grau;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Falas;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Falario.Topico;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Cidadao;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Censo;

import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;

/** Grava fichas e conversas de exemplo (variável de ambiente ESPIRITISMO_AMOSTRA = pasta). Só ferramenta de revisão. */
final class Amostra {
	private Amostra() {
	}

	static void gravar(String pasta, Censo censo) {
		StringBuilder s = new StringBuilder("# Amostra de moradores registrados de Nosso Lar\n\nGerada pelo próprio código do jogo (semente de teste). O grau aparece aqui só para revisão: no jogo ele nunca é exibido.\n\n## 40 fichas\n");
		List<Cidadao> v = new ArrayList<>();
		for (int i = 0; i < 40; i++)
			v.add(censo.get(24 + i * 121));
		for (Cidadao c : v) {
			s.append("\n### ").append(c.nome()).append(" (nº ").append(c.indice).append(")\n\n");
			s.append("- ").append(c.mulher ? "Mulher" : "Homem").append(", ").append(c.idade).append(" anos aparentes, ").append(c.origem()).append("; foi ").append(c.profissao().nome(c.mulher)).append(".\n");
			s.append("- Chegou ").append(c.tempo()).append("; ").append(c.papel()).append(" ").append(c.tarefa().onde()).append(c.noturno ? " (turno da noite)" : "").append("; mora ").append(c.bairro()).append(". Grau: ")
					.append(c.grau.name().toLowerCase(java.util.Locale.ROOT)).append(".\n");
			s.append("- Gosta de ").append(c.gosto().texto()).append("; está aprendendo ").append(c.aprendizado()).append(".\n");
			s.append("- Laço: ").append(c.outro().nome()).append(" (nº ").append(c.laco).append(", ").append(c.relacao.name().toLowerCase(java.util.Locale.ROOT)).append(").\n");
			s.append("- Dia: ");
			String ultimo = "";
			for (int h = 0; h < 24; h++) {
				Horario.Momento m = Horario.em(c, 24000 + h * 1000L);
				String t = m.afazer().name().toLowerCase(java.util.Locale.ROOT) + " (" + m.zona() + ")";
				if (!t.equals(ultimo))
					s.append(ultimo.isEmpty() ? "" : " → ").append((h + 6) % 24).append("h ").append(t);
				ultimo = t;
			}
			s.append(".\n");
		}
		s.append("\n## Conversas por grau\n");
		for (Grau g : Grau.values()) {
			s.append("\n### ").append(g.name().toLowerCase(java.util.Locale.ROOT)).append("\n");
			int n = 0;
			for (int i = 300; n < 3; i++) {
				Cidadao c = censo.get(i);
				if (c.grau != g)
					continue;
				n++;
				s.append("\n**").append(c.nome()).append("**, ").append(c.papel()).append("\n\n");
				Map<String, String> onde = Map.of("lugar", "a Biblioteca", "direcao", "a 120 blocos, ao leste");
				Object[][] roteiro = {{"(primeiro encontro)", Topico.SAUDACAO}, {"Quem é você?", Topico.QUEM}, {"O que faz aqui?", Topico.FAZ}, {"Me ensina algo?", Topico.ENSINA},
						{"Onde fica a Biblioteca?", Falas.conhece(c, "biblioteca") ? Topico.ONDE_SABE : Topico.ONDE_NAO_SABE}, {"(sobre o laço)", Topico.LACO}, {"(volta outro dia)", Topico.REENCONTRO}, {"(de novo)", Topico.CASUAL},
						{"(jogador em sofrimento)", Topico.CUIDADO}};
				for (int k = 0; k < roteiro.length; k++)
					s.append("- *").append(roteiro[k][0]).append("* ").append(Falas.montar(c, (Topico) roteiro[k][1], k, 3000 + k * 1500L, onde)).append("\n");
			}
		}
		try {
			Files.writeString(Path.of(pasta, "amostra_moradores.md"), s);
			var img = new java.awt.image.BufferedImage(64 * 10, 64 * 4, java.awt.image.BufferedImage.TYPE_INT_ARGB);
			for (int i = 0; i < v.size(); i++)
				img.setRGB(i % 10 * 64, i / 10 * 64, 64, 64, TestesMoradores.skin(v.get(i).aparencia()), 0, 64);
			javax.imageio.ImageIO.write(img, "png", Path.of(pasta, "build", "amostra_skins.png").toFile());
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}
}
