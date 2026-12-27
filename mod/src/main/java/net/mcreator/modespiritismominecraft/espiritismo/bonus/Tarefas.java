package net.mcreator.modespiritismominecraft.espiritismo.bonus;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia;
import net.mcreator.modespiritismominecraft.espiritismo.populacao.Ensinos;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;
import net.mcreator.modespiritismominecraft.espiritismo.tecnologia.Horas;

import java.util.ArrayList;
import java.util.List;

/** O que se faz em cada serviço. Ninguém é punido por errar: a pessoa explica melhor e se tenta de novo. */
final class Tarefas {
	private Tarefas() {
	}

	static Turno criar(ServerPlayer p, BlockPos centro, Tarefa t) {
		return switch (t) {
			case CAMARAS -> new Camaras(p, centro);
			case ACOLHIDA -> new Acolhida(p, centro);
			case MENSAGENS -> new Mensagens(p, centro);
			case ESTUDO -> new Estudo(p, centro);
			case CORO -> new Coro(p, centro);
			case AGUAS -> new Aguas(p, centro);
			case JARDINS -> new Jardins(p, centro);
		};
	}

	/** Um serviço que entra na ficha. */
	private abstract static class Servico extends Turno {
		final Tarefa tarefa;

		Servico(ServerPlayer p, BlockPos centro, Tarefa t) {
			super(p, centro, t.edificio);
			tarefa = t;
		}

		@Override
		String nome() {
			return tarefa.nome;
		}

		@Override
		void terminar() {
			contar(tarefa);
		}

		/** Embaralha {@code n} índices. */
		int[] ordem(int n) {
			int[] v = new int[n];
			for (int i = 0; i < n; i++) {
				int j = r.nextInt(i + 1);
				v[i] = v[j];
				v[j] = i;
			}
			return v;
		}
	}

	// ================================================================ Câmaras de Retificação

	static final class Camaras extends Servico {
		private static final String[] CUIDADOS = {"Ouvir com calma", "Oferecer água", "Aplicar um passe", "Ficar em silêncio"};
		/** Fala, cuidado que mais ajuda, dica se for outro, e como a pessoa responde. */
		private record Caso(String fala, int cuidado, String dica, String fim) {
		}

		private static final Caso[] CASOS = {new Caso("Eu deixei tanta coisa por dizer... Alguém tem um minuto?", 0, "Eu queria mesmo era falar.", "Falar aliviou. Nunca pensei."),
				new Caso("Repito a mesma história o dia todo. Todos se cansam de mim.", 0, "Você também não vai me escutar?", "Você ouviu até o fim. Hoje não preciso repetir."),
				new Caso("Que sede. Parece que a garganta ainda é a de antes.", 1, "É bondade sua, mas a sede não passa.", "Que água leve. A sede foi embora."),
				new Caso("Acordei agora e a boca está seca. Há quanto tempo durmo?", 1, "Depois, talvez. A boca está tão seca...", "Assim está melhor. Vou tentar me sentar."),
				new Caso("Sinto um peso no peito que não sai.", 2, "O peso continua aqui.", "Ficou leve... como quem abre uma janela."),
				new Caso("Minhas mãos não param de tremer.", 2, "Elas ainda tremem, olhe.", "Pararam. Suas mãos são quentes."),
				new Caso("Por favor... sem perguntas hoje.", 3, "Agora não. Só fique por perto.", "Que bom que você ficou. Já posso dormir."),
				new Caso("Há barulho demais dentro da minha cabeça.", 3, "Ainda é muito para mim.", "O silêncio ajudou. O barulho foi baixando.")};
		private final List<Caso> casos = new ArrayList<>();
		private final boolean pediram;

		Camaras(ServerPlayer p, BlockPos centro) {
			super(p, centro, Tarefa.CAMARAS);
			total = 4;
			objetivo = "Veja como está cada pessoa";
			int[] sorte = ordem(4), leito = ordem(4);
			double[][] leitos = {{-4, -5}, {4, -5}, {-8, 6}, {8, 6}};
			for (int i = 0; i < 4; i++) {
				casos.add(CASOS[sorte[i] * 2 + r.nextInt(2)]); // um de cada cuidado
				double[] o = leitos[leito[i]];
				Ponto a = ponto(o[0], 1.5625, o[1] - .5).pessoa(alguem(), "camisa", "DEITADO", lado(Direction.SOUTH));
				a.ativo("Perceber como está");
			}
			DadosBonus d = DadosBonus.de(p);
			pediram = d.n("pediu_camaras") > 0;
			if (pediram) {
				d.por("pediu_camaras", 0);
				d.salvar(p);
			}
		}

		@Override
		void usar(Ponto a) {
			String fala = casos.get(a.id).fala;
			conversar(a, "", pediram && a.id == 0 ? "Alguém pediu por mim, eu senti. " + fala : fala, "", CUIDADOS);
		}

		@Override
		void responder(Ponto a, int n) {
			Caso c = casos.get(a.id);
			if (n != c.cuidado) {
				conversar(a, "", c.dica, "", CUIDADOS);
				return;
			}
			dizer(c.fim);
			if (n == 1)
				Sons.aguaFluidificada(p.level(), a.id >= 0 ? BlockPos.containing(a.onde) : p.blockPosition());
			a.gesto = "PRECE";
			objetivo = "Há mais alguém esperando";
			pronto(a);
		}
	}

	// ================================================================ Receber quem chega

	static final class Acolhida extends Servico {
		private record Chegada(String fala, String[] opcoes, int boa, String dica, String anda, String fim) {
		}

		private static final Chegada[] CHEGADAS = {
				new Chegada("Onde estou? Isto é um hospital?", new String[]{"Você está em segurança. Venha comigo.", "Você morreu ontem.", "Pergunte a outra pessoa."}, 0, "Não entendi... O que faço agora?", "Está bem. Vou com você.", "Que lugar calmo. Vou ficar um pouco."),
				new Chegada("Preciso voltar! Minha família está me esperando.", new String[]{"Esqueça a família.", "Eles também são cuidados. Descanse primeiro.", "Não adianta chorar."}, 1, "Como posso ter calma assim?", "Então me mostre onde me sentar.", "Vou respirar. Depois penso no resto."),
				new Chegada("Eu não mereço estar num lugar tão bonito.", new String[]{"Talvez não mereça mesmo.", "Aqui ninguém pergunta isso. Entre.", "Primeiro prove que merece."}, 1, "Era o que eu temia.", "Ninguém nunca me disse isso.", "Que alívio. Acho que posso ficar."),
				new Chegada("Estou com frio e não sei por quê.", new String[]{"É só imaginação sua.", "Espere aí fora.", "Fique perto de mim. Há um leito pronto."}, 2, "O frio continua...", "Vamos devagar, por favor.", "Já está passando.")};
		private final Chegada[] quem = new Chegada[3];

		Acolhida(ServerPlayer p, BlockPos centro) {
			super(p, centro, Tarefa.ACOLHIDA);
			total = 3;
			objetivo = "Dê as boas-vindas junto à entrada";
			int[] s = ordem(4);
			for (int i = 0; i < 3; i++) {
				quem[i] = CHEGADAS[s[i]];
				ponto(-3 + i * 3, 1, 10.2).pessoa(alguem(), i == 1 ? "trabalho" : "camisa", "EM_PE", lado(Direction.NORTH)).ativo("Dar as boas-vindas");
			}
			double[][] lugares = {{-4, 5.1}, {4, 5.1}, {-14, 1.1}};
			for (double[] o : lugares)
				ponto(o[0], 1, o[1]);
		}

		@Override
		void usar(Ponto a) {
			if (a.id < 3) {
				conversar(a, "", quem[a.id].fala, "", quem[a.id].opcoes);
				return;
			}
			Ponto b = pontos.get(a.id - 3);
			b.segue = false;
			b.onde = a.onde.add(0, .5, 0);
			b.pose = "SENTADO";
			b.yaw = lado(Direction.NORTH);
			a.feito = true;
			a.ativo = false;
			for (int i = 0; i < 3; i++)
				if (!pontos.get(i).feito && i != b.id)
					pontos.get(i).ativo("Dar as boas-vindas");
			objetivo = "Há mais alguém junto à entrada";
			PacotesBonus.cartao(p, "Lugar encontrado", quem[b.id].fim);
			pronto(b);
		}

		@Override
		void responder(Ponto a, int n) {
			Chegada c = quem[a.id];
			if (n != c.boa) {
				conversar(a, "", c.dica, "", c.opcoes);
				return;
			}
			dizer(c.anda);
			for (int i = 0; i < 3; i++)
				pontos.get(i).ativo = false; // uma pessoa de cada vez
			a.segue = true;
			pontos.get(a.id + 3).ativo("Oferecer este lugar");
			objetivo = "Acompanhe sem pressa até o banco";
		}
	}

	// ================================================================ Mensagens à Terra

	static final class Mensagens extends Servico {
		private record Recado(String fala, String[] opcoes, int boa, String dica) {
		}

		private static final Recado[] RECADOS = {
				new Recado("Uma mãe pensa no filho que partiu e não dorme.", new String[]{"\"Pare de chorar.\"", "\"Estou bem, e o seu carinho me alcança.\"", "\"Volto no mês que vem.\""}, 1, "Não se dá ordem à saudade, nem se promete data."),
				new Recado("Um amigo quer saber se deve mudar de emprego.", new String[]{"\"Mude já: vai enriquecer.\"", "\"Não mude, eu vi o futuro.\"", "\"Pense com calma. Confio em você.\""}, 2, "A escolha é de quem está lá. Aqui não se adivinha."),
				new Recado("Dois irmãos não se falam desde a partilha da casa.", new String[]{"\"Sinto falta de ver vocês juntos.\"", "\"Um dos dois está certo: escolham.\"", "\"Briguem até resolver.\""}, 0, "Consolar sem tomar partido, lembra?"),
				new Recado("Uma avó acende o fogão e conversa com quem partiu.", new String[]{"\"Não fale mais comigo.\"", "\"Eu escuto. Coma bem e descanse.\"", "\"Apague o fogo, vai haver um acidente.\""}, 1, "Nada de susto. Ela só quer companhia.")};
		private final Recado[] recados = new Recado[3];

		Mensagens(ServerPlayer p, BlockPos centro) {
			super(p, centro, Tarefa.MENSAGENS);
			total = 3;
			objetivo = "Afine um aparelho de sintonia";
			int[] s = ordem(4);
			double[][] onde = {{15, -7}, {15, 7}, {15, 10}};
			for (int i = 0; i < 3; i++) {
				recados[i] = RECADOS[s[i]];
				ponto(onde[i][0], 1, onde[i][1]).ativo("Afinar a sintonia");
			}
		}

		@Override
		void usar(Ponto a) {
			afinado = false;
			conversar(a, "onda", "Junte a sua onda à que chega da Terra.", "" + a.id);
		}

		private boolean afinado;

		@Override
		void responder(Ponto a, int n) {
			Recado c = recados[a.id];
			if (!afinado) {
				afinado = true;
				Sons.prece(p);
				conversar(a, "", c.fala + " O que o recado deve dizer?", "", c.opcoes);
			} else if (n != c.boa)
				conversar(a, "", c.dica + " Tente outra frase.", "", c.opcoes);
			else {
				afinado = false;
				dizer("O recado seguiu como um sonho bom.");
				objetivo = "Outro pensamento está chegando";
				pronto(a);
			}
		}
	}

	// ================================================================ Círculo de estudo

	static final class Estudo extends Servico {
		private static final String[] ESTANTES = {"O Livro dos Espíritos", "O Evangelho segundo o Espiritismo", "O Céu e o Inferno", "Nosso Lar"};
		/** Pergunta, estante e o ensino (já conferido em {@link Ensinos}) que responde. */
		private record Duvida(String fala, int estante, String ensino) {
		}

		private static final Duvida[] DUVIDAS = {new Duvida("Descansar não é perder tempo? Dizem que está no livro das perguntas e respostas.", 0, "repouso"), new Duvida("Só trabalha quem faz força? Kardec fez essa pergunta aos Espíritos.", 0, "trabalho_lei"),
				new Duvida("Quem é o maior num grupo? Procuro a passagem que explica as palavras de Jesus.", 1, "maior_serve"), new Duvida("Cheguei tarde ao serviço. Há uma parábola sobre isso, não há?", 1, "ultima_hora"),
				new Duvida("Ser feliz é não ter o que fazer? É do livro que trata do futuro da alma.", 2, "felicidade_ativa"), new Duvida("Acordar aqui é sempre tão confuso? Queria ler sobre a passagem.", 2, "despertar"),
				new Duvida("Por que a hora de quem varre vale o mesmo? Foi o que André Luiz contou.", 3, "bonus_hora"), new Duvida("Posso só visitar, sem ajudar? André Luiz também quis isso.", 3, "servir_antes")};
		private final Duvida[] duvidas = new Duvida[3];
		private int aluno = -1, livro = -1;

		Estudo(ServerPlayer p, BlockPos centro) {
			super(p, centro, Tarefa.ESTUDO);
			total = 3;
			objetivo = "Ouça quem levantou a mão";
			int[] s = ordem(4);
			for (int i = 0; i < 3; i++) {
				duvidas[i] = DUVIDAS[s[i] * 2 + r.nextInt(2)];
				ponto(-3 + i * 3, 1.5, 1).pessoa(alguem(), "estudo", "SENTADO", lado(Direction.NORTH)).ativo("Ouvir a pergunta");
			}
			for (int i = 0; i < 4; i++)
				ponto(-7 + i * 14 / 3.0, 1, -9.6);
		}

		@Override
		void usar(Ponto a) {
			if (a.id >= 3) {
				livro = a.id - 3;
				objetivo = "Leve \"" + ESTANTES[livro] + "\" a quem perguntou";
				pontos.get(aluno).ativo("Entregar o livro");
				Sons.conversa(p);
			} else if (aluno < 0) {
				aluno = a.id;
				conversar(a, "", duvidas[a.id].fala, "", "Vou buscar o livro");
			} else if (livro >= 0) {
				Duvida d = duvidas[aluno];
				if (livro != d.estante) {
					conversar(a, "", "Folheei e não achei. " + d.fala, "", "Vou procurar em outra estante");
					return;
				}
				Ensinos.Ensino e = Ensinos.TODOS.stream().filter(x -> x.id().equals(d.ensino)).findFirst().orElseThrow();
				dizer(e.explica() + " (" + e.ref() + ")");
				aluno = livro = -1;
				for (int i = 0; i < pontos.size(); i++)
					if (i >= 3)
						pontos.get(i).ativo = false;
					else if (!pontos.get(i).feito && i != a.id)
						pontos.get(i).ativo("Ouvir a pergunta");
				objetivo = "Mais alguém tem uma pergunta";
				pronto(a);
			} else // fechou a tela antes de responder
				conversar(a, "", duvidas[aluno].fala, "", "Vou buscar o livro");
		}

		@Override
		void responder(Ponto a, int n) {
			livro = -1;
			for (int i = 0; i < 3; i++)
				pontos.get(i).ativo = false;
			for (int i = 0; i < 4; i++)
				pontos.get(3 + i).ativo(ESTANTES[i]);
			objetivo = "Procure nas estantes do fundo";
		}
	}

	// ================================================================ Ensaio do coro

	static final class Coro extends Servico {
		Coro(ServerPlayer p, BlockPos centro) {
			super(p, centro, Tarefa.CORO);
			total = 3;
			objetivo = "Ensaie com cada voz, no palco";
			for (int i = 0; i < 3; i++)
				ponto(-4 + i * 4, 2, i == 1 ? -7.9 : -9).pessoa(alguem(), "tunica", "EM_PE", lado(Direction.SOUTH)).ativo("Ensaiar esta voz");
		}

		@Override
		void usar(Ponto a) {
			StringBuilder s = new StringBuilder();
			for (int i = 0; i < 3 + feitos; i++)
				s.append(r.nextInt(5));
			conversar(a, "notas", "Ouça e repita comigo.", s.toString());
		}

		@Override
		void responder(Ponto a, int n) {
			a.gesto = "FALA";
			objetivo = "Falta outra voz";
			pronto(a);
		}

		@Override
		void terminar() {
			super.terminar();
			p.level().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.RECORDS, 1, 1);
		}
	}

	// ================================================================ Água para quem precisa

	static final class Aguas extends Servico {
		private final Ponto fonte;
		private Vec3 antes;

		Aguas(ServerPlayer p, BlockPos centro) {
			super(p, centro, Tarefa.AGUAS);
			total = 4;
			objetivo = "Prepare a água no magnetizador";
			fonte = ponto(0, 1, 6);
			fonte.rotulo = "Use o magnetizador";
			double[][] onde = {{-6.9, 9}, {6.9, 9}, {-13, 6.9}, {13, -5.1}};
			for (double[] o : onde)
				ponto(o[0], 1, o[1]).pessoa(alguem(), "camisa", "EM_PE", 0);
			for (int i = 1; i < 5; i++) {
				Vec3 d = fonte.onde.subtract(pontos.get(i).onde);
				pontos.get(i).yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
			}
			Moralidade.limparRecarga(p, "lar_agua");
		}

		boolean preparou(BlockPos pos) {
			if (carga > 0 || !pos.closerToCenterThan(fonte.onde, 4))
				return false;
			carga = 100;
			for (int i = 1; i < 5; i++)
				if (!pontos.get(i).feito)
					pontos.get(i).ativo("Oferecer a água");
			objetivo = "Leve a água devagar: sem correr nem pular";
			return true;
		}

		@Override
		void usar(Ponto a) {
			if (carga <= 0)
				return;
			a.gesto = "PRECE";
			objetivo = "Leve a água a quem ainda espera";
			Sons.aguaFluidificada(p.level(), p.blockPosition());
			pronto(a);
		}

		@Override
		void passo() {
			Vec3 agora = p.position();
			if (carga > 0 && antes != null && p.tickCount % 5 == 0) {
				boolean pressa = p.isSprinting() || !p.onGround() && Math.abs(agora.y - antes.y) > .3;
				if (pressa) {
					carga = Math.max(0, carga - 12);
					if (carga == 0) {
						Moralidade.limparRecarga(p, "lar_agua");
						for (int i = 1; i < 5; i++)
							pontos.get(i).ativo = false;
						objetivo = "A água acabou. Prepare outra jarra";
					}
					mandar();
				}
			}
			if (p.tickCount % 5 == 0)
				antes = agora;
		}
	}

	// ================================================================ Jardins de Cura

	static final class Jardins extends Servico {
		private static final int POR_REGADOR = 3;
		private final Ponto fonte;

		Jardins(ServerPlayer p, BlockPos centro) {
			super(p, centro, Tarefa.JARDINS);
			total = 6;
			carga = 0;
			objetivo = "Encha o regador na fonte";
			fonte = ponto(0, 1, 5).ativo("Encher o regador");
			double[][] onde = {{3, 7}, {-3, 7}, {7, 3}, {-7, 3}, {4, -7}, {-4, -7}};
			for (double[] o : onde)
				ponto(o[0], 1, o[1]).rotulo = "Regar o canteiro";
		}

		private Iterable<BlockPos> canteiro(Ponto a) {
			BlockPos c = BlockPos.containing(a.onde);
			return BlockPos.betweenClosed(c.offset(-1, 0, -1), c.offset(1, 0, 1));
		}

		/** Só os olhos de quem serve veem as flores murchas: o jardim de verdade continua inteiro. */
		private void pintar(Ponto a, boolean murcho) {
			for (BlockPos b : canteiro(a)) {
				var s = p.level().getBlockState(b);
				if (p.connection != null && s.getBlock() instanceof net.minecraft.world.level.block.FlowerBlock)
					p.connection.send(new ClientboundBlockUpdatePacket(b.immutable(), murcho ? Blocks.DEAD_BUSH.defaultBlockState() : s));
			}
		}

		@Override
		void passo() {
			// Repete para o caso de o lugar ter carregado depois do começo.
			if (p.tickCount % 40 == 0 && fonte.onde.distanceTo(p.position()) < 60)
				for (Ponto a : pontos)
					if (a != fonte && !a.feito)
						pintar(a, true);
		}

		@Override
		void usar(Ponto a) {
			if (a == fonte) {
				carga = 100;
				fonte.ativo = false;
				for (Ponto c : pontos)
					if (c != fonte && !c.feito)
						c.ativo("Regar o canteiro");
				objetivo = "Regue os canteiros murchos";
				p.level().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, .7F, 1.2F);
				return;
			}
			pintar(a, false);
			p.level().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.BONE_MEAL_USE, SoundSource.PLAYERS, 1, 1);
			carga = Math.max(0, carga - 100 / POR_REGADOR);
			if (carga < 100 / POR_REGADOR) {
				carga = 0;
				for (Ponto c : pontos)
					c.ativo = false;
				fonte.ativo("Encher o regador");
				objetivo = "O regador esvaziou: volte à fonte";
			}
			pronto(a);
		}

		@Override
		void limpar() {
			for (Ponto a : pontos)
				if (a != fonte)
					pintar(a, false);
		}
	}

	// ================================================================ Apresentação no Campo da Música

	/** Não é serviço: é descanso. A reserva só se gasta quando a música termina. */
	static final class Concerto extends Turno {
		static final int DURACAO = 20 * 75;
		private long comecou;

		Concerto(ServerPlayer p, BlockPos centro) {
			super(p, centro, "campo_da_musica");
			objetivo = "Vá até a plateia: seu lugar está guardado";
			ponto(0, 1, 2).ativo("Pedir que comecem");
			float olha = lado(Direction.SOUTH), palco = lado(Direction.NORTH);
			ponto(-3, 1.5, -8).pessoa(alguem(), "tunica", "SENTADO", palco); // ao piano
			for (double[] o : new double[][]{{0, -7}, {2.5, -8}, {4.5, -6.6}, {-1.5, -9}})
				ponto(o[0], 1, o[1]).pessoa(alguem(), "tunica", "EM_PE", olha);
			for (double[] o : new double[][]{{-5, 1}, {-3, 1}, {5, 1}, {4, 4}, {-6, 3}})
				ponto(o[0], 1.5, o[1]).pessoa(alguem(), "camisa", "SENTADO", palco);
			// Quem acabou de chegar vai junto, a convite.
			Ponto c = ponto(1.4, 1, 3).pessoa(alguem(), "vestido", "EM_PE", palco);
			c.rotulo = "Pessoa convidada";
			c.segue = true;
		}

		@Override
		String nome() {
			return "Campo da Música";
		}

		boolean tocando() {
			return comecou > 0;
		}

		private void musica(boolean toca) {
			if (p.connection == null)
				return;
			p.connection.send(new ClientboundStopSoundPacket(Sons.MUSICA_CAMPO_DA_MUSICA.getId(), SoundSource.RECORDS));
			if (toca) {
				Vec3 o = pontos.get(2).onde;
				var som = p.level().registryAccess().lookupOrThrow(Registries.SOUND_EVENT).wrapAsHolder(Sons.MUSICA_CAMPO_DA_MUSICA.get());
				p.connection.send(new ClientboundSoundPacket(som, SoundSource.RECORDS, o.x, o.y + 1, o.z, 3, 1, r.nextLong()));
			}
		}

		@Override
		void usar(Ponto a) {
			comecou = p.level().getGameTime();
			a.ativo = false;
			for (Ponto b : pontos)
				if (b.id >= 2 && b.id <= 5)
					b.gesto = b.id == 3 ? "ESTENDER" : "FALA";
			objetivo = "Escute. Não há mais nada a fazer agora";
			musica(true);
		}

		/** Testes: como se a música já estivesse no fim. */
		void adiantar() {
			comecou -= DURACAO;
		}

		@Override
		void passo() {
			if (comecou == 0)
				return;
			if (pontos.getFirst().onde.distanceTo(p.position()) > 40) {
				encerrar(p, "Você saiu antes do fim. O lugar continua guardado.");
				return;
			}
			if (p.level().getGameTime() - comecou >= DURACAO)
				pronto(pontos.getFirst());
		}

		@Override
		void limpar() {
			if (comecou > 0)
				musica(false);
		}

		@Override
		void terminar() {
			DadosBonus d = DadosBonus.de(p);
			d.por("reserva", Math.max(0, d.n("reserva") - 1));
			d.anotar((int) Horas.dia(p), "Uma noite no Campo da Música, com companhia", 0, 0);
			d.salvar(p);
			Bonus.descansar(p);
			Moralidade.alterarEnergia(p, 40);
			PacotesBonus.cartao(p, "Campo da Música", "A música fica com você. Descanso completo: quem veio junto sorriu pela primeira vez.");
		}
	}
}
