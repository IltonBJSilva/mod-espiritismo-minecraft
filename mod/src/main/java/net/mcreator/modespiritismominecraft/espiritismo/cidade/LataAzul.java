package net.mcreator.modespiritismominecraft.espiritismo.cidade;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.mediunidade.Mediunidade;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.ColoniaApi;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Atitude;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Conversas;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Opcao;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Quadro;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Rodas;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

/**
 * "A lata azul": pai e filha que não se falam desde que Helena desencarnou, vistos de três lados. O encarnado junta o que cada um
 * conta; o médium ouve Helena (ou só vê os gestos dela) e confere antes de transmitir; o Espírito trabalha com ela, inspirando. Qualquer lado resolve; os
 * outros continuam abertos depois. Personagens fictícios.
 */
@EventBusSubscriber
public final class LataAzul {
	public static final String ENCARNADO = "tl_enc", MEDIUM = "tl_med", ESPIRITO = "tl_esp", FIM = "tl_fim";
	private static final String PAI = "tl_pai", FILHA = "tl_filha", RECADO = "tl_recado", LATA = "tl_lata";
	private static final Pessoa ANSELMO = pessoa(8101, "morador_m_3", "Anselmo", "marceneiro aposentado"), ROSA = pessoa(8102, "morador_f_1", "Rosa", "costureira"), HELENA = pessoa(8103, "morador_f_7", "Helena", "Espírito");
	/** Para quem só ouve: uma voz sem rosto. Para quem só vê: uma senhora sem nome. */
	private static final Pessoa VOZ = pessoa(8103, "morador_f_7", "Voz de", "Helena", ""), SENHORA = pessoa(8103, "morador_f_7", "Uma", "senhora", "");
	/** Recado conferido só pelos gestos. */
	private static final String GESTO = "tl_gesto";

	private static @Nullable FiguraEntity anselmo, rosa, helena, helenaNossoLar;

	private LataAzul() {
	}

	private static Pessoa pessoa(long id, String visual, String nome, String funcao) {
		return pessoa(id, visual, nome, "Prado", funcao);
	}

	private static Pessoa pessoa(long id, String visual, String nome, String sobrenome, String funcao) {
		Pessoa p = Pessoa.de(id, visual);
		return new Pessoa(id, p.mulher(), nome, sobrenome, p.oficio(), visual, p.jeito(), p.gosto(), p.sonho(), p.fe(), p.mania(), funcao);
	}

	// ================================================================ Presença

	@SubscribeEvent
	public static void aoPassarTick(LevelTickEvent.Post event) {
		if (!(event.getLevel() instanceof ServerLevel l) || l.getGameTime() % 20 != 13)
			return;
		for (ServerPlayer p : l.players()) {
			if (l.dimension() == Planos.NOSSO_LAR) {
				BlockPos b = ColoniaApi.local(l, "comunicacao");
				if (b != null && Math.hypot(b.getX() - p.getX(), b.getZ() - p.getZ()) < 48)
					helenaNossoLar = garantir(l, helenaNossoLar, perto(l, Vec3.atBottomCenterOf(b)), HELENA, false, LataAzul::helena);
				continue;
			}
			Vec3[] v = lugares(l, p.position());
			if (v == null)
				continue;
			anselmo = garantir(l, anselmo, v[0], ANSELMO, false, LataAzul::anselmo);
			rosa = garantir(l, rosa, v[1], ROSA, false, LataAzul::rosa);
			helena = garantir(l, helena, v[2], HELENA, true, LataAzul::helena);
			if (DadosNarrativa.tem(p, FIM) && anselmo != null && rosa != null) {
				anselmo.olhar(rosa.position());
				rosa.olhar(anselmo.position());
			}
			return;
		}
	}

	/** Em frente ao centro da avenida: o pai de um lado da porta, a filha do outro, Helena entre os dois. */
	@Nullable
	private static Vec3[] lugares(ServerLevel l, Vec3 p) {
		Malha.Cidade c = Metropoles.em(l, BlockPos.containing(p));
		int[] q = c == null ? null : Urbanismo.de(c).maisPerto(Modelo.CENTRO_URBANO, p.x, p.z);
		if (q == null || Math.hypot(q[0] - p.x, q[1] - p.z) > 48 || !l.isLoaded(new BlockPos(q[0], 0, q[1])))
			return null;
		Urbanismo.Lote o = Urbanismo.de(c).lotePerto(q[0], q[1]);
		Direction lado = (o == null ? Direction.NORTH : o.frente()).getClockWise();
		Vec3 m = new Vec3(q[0] + 0.5, Metropoles.piso(l, c) + 1, q[1] + 0.5), d = lado.getUnitVec3();
		return new Vec3[]{perto(l, m.add(d.scale(5))), perto(l, m.subtract(d.scale(5))), perto(l, m.add(d.scale(2)))};
	}

	/** O lugar livre mais próximo do pedido. */
	private static Vec3 perto(ServerLevel l, Vec3 p) {
		for (int r = 0; r <= 4; r++)
			for (int a = -r; a <= r; a++)
				for (int b = -r; b <= r; b++)
					if (Math.max(Math.abs(a), Math.abs(b)) == r && Festas.livre(l, p.add(a, 0, b)))
						return p.add(a, 0, b);
		return p;
	}

	@Nullable
	private static FiguraEntity garantir(ServerLevel l, @Nullable FiguraEntity f, Vec3 onde, Pessoa quem, boolean espirito, java.util.function.BiConsumer<FiguraEntity, ServerPlayer> papel) {
		if (f != null && !f.isRemoved() && f.level() == l && f.position().distanceTo(onde) < 8) {
			f.manter(100);
			return f;
		}
		if (f != null)
			f.discard();
		FiguraEntity n = FiguraEntity.criar(l, onde, l.getRandom().nextFloat() * 360, quem, FiguraEntity.Pose.EM_PE, espirito);
		if (n != null)
			n.papel(p -> papel.accept(n, p));
		return n;
	}

	// ================================================================ Conversas

	private static Quadro q(String fala, String motivo, Opcao... o) {
		return new Quadro(fala, motivo, 0, List.of(o));
	}

	private static Opcao op(Atitude a, String texto, Supplier<Quadro> f) {
		return new Opcao(a, texto, -1, f);
	}

	private static boolean tem(Player p, String m) {
		return DadosNarrativa.tem(p, m);
	}

	private static void anselmo(FiguraEntity f, ServerPlayer p) {
		if (!Estados.encarnado(p)) {
			Conversas.roteiro(p, f, ANSELMO, ANSELMO.trabalho(), () -> inspirar(f, p));
			return;
		}
		Conversas.roteiro(p, f, ANSELMO, ANSELMO.trabalho(), () -> {
			if (tem(p, FIM))
				return q("A Rosa vem jantar toda quinta. A gente lê uma carta por semana, para durar. Obrigado, viu?", "");
			if (tem(p, LATA))
				return q("A lata está aqui comigo. Eu ainda não abri. Queria abrir com a Rosa, mas não sei como chamar. Fala com ela por mim?", "Procure Rosa, do outro lado da porta.");
			List<Opcao> o = new ArrayList<>();
			if (tem(p, PAI) && tem(p, FILHA))
				o.add(op(Atitude.PRATICA, "A Rosa contou que a mãe costurava com a lata ao lado. O senhor olhou dentro da máquina de costura?", () -> {
					DadosNarrativa.marcar(p, ENCARNADO);
					achou(p);
					return q("Da máquina? Eu nunca mais levantei aquela tampa. Doía olhar... Espera. Eu volto já. ... Estava lá! Estava lá o tempo todo!", "Você juntou o que cada um sabia. Fale com Rosa.");
				}));
			o.add(op(Atitude.CURIOSA, "O que o senhor procura?", () -> {
				DadosNarrativa.marcar(p, PAI);
				return q("Uma lata azul, de biscoito. A minha Helena guardava as cartas nela. Ela partiu há um ano, e a lata sumiu. A Rosa acha que eu joguei fora. Desde então, a gente não se fala.", "Ouça também Rosa, do outro lado da porta.");
			}));
			if (tem(p, GESTO) && !tem(p, RECADO))
				o.add(op(Atitude.GENTIL, "Posso contar uma coisa que eu vi? O senhor julga por si.", () -> q("Viu o quê?", "",
						op(Atitude.SINCERA, "Uma senhora costurando e assobiando. Ela mostrou um fio de prumo e apontou para o senhor.", () -> {
							DadosNarrativa.marcar(p, MEDIUM);
							achou(p);
							return q("Fio de prumo... Ela me chamava de \"meu prumo\". Ninguém sabia disso. E costurando? (Ele levanta a tampa da máquina de costura.) A lata. Helena, minha velha teimosa...",
									"Você contou só o que viu, sem inventar o resto: assim se trata uma comunicação (O Livro dos Médiuns, cap. XXIV). Fale com Rosa.");
						}))));
			if (tem(p, RECADO))
				o.add(op(Atitude.GENTIL, "Tenho um recado, e quero dar com cuidado. O senhor pode ouvir e julgar por si?", () -> q("Recado de quem?", "",
						op(Atitude.SINCERA, "De alguém que assobiava ao costurar e chamava o senhor de \"meu prumo\".", () -> {
							DadosNarrativa.marcar(p, MEDIUM);
							achou(p);
							return q("\"Meu prumo\"... Ninguém sabia disso. Ninguém. (Ele levanta a tampa da máquina de costura.) A lata. Helena, minha velha teimosa...",
									"Você conferiu antes de transmitir e deixou que ele julgasse: assim se trata uma comunicação (O Livro dos Médiuns, cap. XXIV). Fale com Rosa.");
						}))));
			o.add(op(Atitude.SAIR, "Espero que o senhor encontre.", () -> q("Eu também. Obrigado por parar.", "")));
			return new Quadro("Boa tarde. Desculpe, eu fico aqui parado... O pessoal do centro tem sido bom comigo. Mas tem coisa que a gente perde e não sabe onde procurar.", "", 0, o);
		});
	}

	private static Quadro inspirar(FiguraEntity f, ServerPlayer p) {
		if (tem(p, ESPIRITO))
			return q("(Anselmo não vê você, mas sorri sem motivo.)", "");
		if (!tem(p, "tl_plano"))
			return q("(Anselmo olha para as próprias mãos. Uma senhora, Espírito como você, está ali perto e parece conhecê-lo.)", "Fale com Helena, perto daqui ou no Ministério da Comunicação, em Nosso Lar.");
		return q("(Anselmo pensa: \"Onde foi parar aquela lata?\")", "", op(Atitude.DURA, "(Gritar que está na máquina!)", () -> q("(Ele esfrega a testa, inquieto. Não entendeu nada.)", "Inspirar não é impor. Tente com calma: fale de novo com ele.")),
				op(Atitude.GENTIL, "(Lembrar com ele o assobio de Helena ao costurar)", () -> {
					DadosNarrativa.marcar(p, ESPIRITO);
					((ServerLevel) f.level()).sendParticles(p, ParticleTypes.END_ROD, false, false, f.getX(), f.getY() + 2, f.getZ(), 8, 0.3, 0.3, 0.3, 0.01);
					Rodas.balao(f, "Engraçado... Lembrei da Helena assobiando na máquina. A máquina!", 120, 2);
					if (!tem(p, FIM))
						achou(p);
					return q("(Uma lembrança boa abre caminho. Anselmo levanta a cabeça.)", "Os Espíritos influem em nossos pensamentos (O Livro dos Espíritos, q. 459), mas quem decide é ele.");
				}));
	}

	private static void achou(ServerPlayer p) {
		DadosNarrativa.marcar(p, LATA);
	}

	private static void rosa(FiguraEntity f, ServerPlayer p) {
		if (!Estados.encarnado(p)) {
			Conversas.roteiro(p, f, ROSA, ROSA.trabalho(), () -> {
				if (tem(p, LATA) && !tem(p, FIM))
					return q("(Rosa olha para o pai, do outro lado da porta. Quer ir. Tem medo.)", "", op(Atitude.GENTIL, "(Inspirar coragem)", () -> {
						reconciliar(p, f);
						return q("(Ela respira fundo e atravessa. \"Pai? Eu também errei.\")", "Os dois decidiram. Vocês só ajudaram a lembrar do amor que já existia.");
					}));
				return q("(Rosa está com raiva e com saudade. As duas coisas moram juntas.)", "");
			});
			return;
		}
		Conversas.roteiro(p, f, ROSA, ROSA.trabalho(), () -> {
			if (tem(p, FIM))
				return q("Sabia que a minha mãe escreveu uma carta para cada aniversário meu? Até os quarenta. O pai chora em todas. Eu também.", "");
			if (tem(p, LATA))
				return q("Vi o meu pai com uma coisa azul na mão. É... é a lata?", "",
						op(Atitude.GENTIL, "É. Ele não abriu. Quer abrir com você.", () -> {
							reconciliar(p, f);
							return q("Ele esperou por mim? ... Pai! Pai, desculpa. Eu falei tanta coisa.", "Reconciliar-se com quem está a caminho conosco (O Evangelho segundo o Espiritismo, cap. X, itens 5 e 6).");
						}), op(Atitude.SINCERA, "Estava na máquina de costura. Ele não jogou nada fora.", () -> {
							reconciliar(p, f);
							return q("Um ano. Um ano sem falar com ele por causa de uma tampa fechada... Vou lá. Agora.", "Quantas mágoas são só uma pergunta que ninguém fez?");
						}));
			return q("Se veio falar do meu pai, perdeu a viagem. Ele jogou fora a lata azul da minha mãe. As cartas dela. Quem faz isso?", "",
					op(Atitude.CURIOSA, "Como era essa lata? Onde ela ficava?", () -> {
						DadosNarrativa.marcar(p, FILHA);
						return q("Azul, amassada de um lado. Vivia perto da máquina de costura. Ela costurava, assobiava e parava para escrever. Ninguém podia mexer.", tem(p, PAI) ? "Conte isso a Anselmo." : "Ouça também Anselmo, do outro lado da porta.");
					}), op(Atitude.SINCERA, "Você perguntou a ele o que aconteceu?", () -> {
						DadosNarrativa.marcar(p, FILHA);
						return q("Perguntar? Eu gritei. ... Não. Perguntar mesmo, não. A lata vivia ao lado da máquina de costura, e quando fui ver, não estava.", tem(p, PAI) ? "Conte isso a Anselmo." : "Ouça também Anselmo, do outro lado da porta.");
					}), op(Atitude.SAIR, "Desculpe. Até logo.", () -> q("Não é com você. Desculpa.", "")));
		});
	}

	private static void helena(FiguraEntity f, ServerPlayer p) {
		if (Estados.encarnado(p) && Mediunidade.ehEspirito(f) && !Mediunidade.ouve(p, f)) {
			Conversas.roteiro(p, f, SENHORA, "só você a vê", () -> {
				if (tem(p, FIM) || tem(p, MEDIUM))
					return q("(Ela olha para os dois, sorri e leva a mão ao peito. Você não ouve nada, e nem precisa.)", "");
				return q("(Uma senhora move os lábios depressa. Você não ouve nada.)", "A vidência mostra; não traz as palavras (O Livro dos Médiuns, itens 167 a 171).",
						op(Atitude.CURIOSA, "(Mostrar que não ouve e pedir um sinal)", () -> {
							DadosNarrativa.marcar(p, GESTO);
							return q("(Ela pensa. Costura no ar, com uma agulha que não existe, e faz bico de quem assobia. Depois segura um fio de prumo invisível e aponta para o senhor parado ali perto.)",
									"Conte a Anselmo só o que você viu. Ele é que sabe o que significa.");
						}), op(Atitude.SILENCIO, "(Orar por ela em silêncio)", () -> q("(Ela fecha os olhos, mais serena. Depois volta a olhar para o senhor parado ali perto.)", "")));
			});
			return;
		}
		if (Estados.encarnado(p)) {
			boolean ve = Mediunidade.ve(p, f);
			Conversas.roteiro(p, f, ve ? HELENA : VOZ, ve ? "Espírito" : "você só ouve", () -> {
				if (tem(p, MEDIUM))
					return q("Obrigada por ter perguntado antes de acreditar. Quem confere, protege os que ama.", "");
				if (tem(p, FIM)) {
					DadosNarrativa.marcar(p, MEDIUM);
					return q((ve ? "Você me vê?" : "Você me ouve?") + " Então diga a eles... não, não diga nada. Eles já estão conversando. Era tudo o que eu queria.", "Nem toda comunicação precisa ser transmitida. Discernir também é tarefa do médium.");
				}
				return q("Você me ouve? Ah, graças a Deus. Sou Helena. Aquele ali é o meu Anselmo, e aquela é a Rosa. A lata está dentro da máquina de costura!", "",
						op(Atitude.ESTUDO, "Preciso conferir: me diga algo que só a família saiba.", () -> {
							DadosNarrativa.marcar(p, RECADO);
							return q("Faz bem em pedir. Eu assobiava ao costurar, e chamava o Anselmo de \"meu prumo\", porque ele nunca me deixou entortar. Conte com calma, sim? Ele anda frágil.",
									"Uma comunicação se examina pelo conteúdo e pelas provas de identidade (O Livro dos Médiuns, cap. XXIV). Fale com Anselmo.");
						}), op(Atitude.PRATICA, "Vou correndo contar a ele!", () -> q("Calma, meu bem. E se eu não fosse quem digo? Pergunte primeiro. Eu não me ofendo.", "Os bons Espíritos não se ofendem com o exame (O Livro dos Médiuns, cap. XXIV). Fale com ela outra vez.")));
			});
			return;
		}
		Conversas.roteiro(p, f, HELENA, "Espírito", () -> {
			if (tem(p, ESPIRITO))
				return q("Viu como ele sorriu? A gente não some da vida de quem ama. Só muda o jeito de ajudar.", "");
			return q("Que bom ter companhia! Tento ajudar o meu Anselmo a achar a lata das cartas. Mas quando eu me aflijo, ele se aflige também.", "",
					op(Atitude.CURIOSA, "Como se fala com quem não nos ouve?", () -> {
						DadosNarrativa.marcar(p, "tl_plano");
						return q("Com lembrança boa. Eu assobiava ao costurar. Se você o ajudar a lembrar disso, o resto ele faz sozinho. Vá até ele, em frente ao centro da avenida, e pense nisso com carinho.", "Vá até Anselmo, na Terra, ainda como Espírito.");
					}), op(Atitude.SILENCIO, "Vamos orar por eles.", () -> {
						DadosNarrativa.marcar(p, "tl_plano");
						return q("(Vocês oram.) Agora estou serena. Lembre a ele o meu assobio ao costurar: é por aí que ele chega à lata.", "Vá até Anselmo, na Terra, ainda como Espírito.");
					}));
		});
	}

	private static void reconciliar(ServerPlayer p, FiguraEntity f) {
		if (!DadosNarrativa.marcar(p, FIM))
			return;
		if (Moralidade.pronto(p, "lata_azul", 6000))
			Moralidade.ganhoRotina(p, 3, "Ajudou Anselmo e Rosa a se reencontrarem");
		DadosNarrativa.anotar(p, "A lata azul: às vezes falta só uma pergunta para acabar uma mágoa.");
		if (anselmo != null && !anselmo.isRemoved() && anselmo.level() == f.level()) {
			Vec3 d = anselmo.position().subtract(f.position());
			if (d.length() > 2)
				f.ir(anselmo.position().subtract(d.normalize().scale(1.3)), 0.12);
			Rodas.balao(anselmo, "Filha... Vamos abrir juntos?", 120, 2);
		}
	}

	/** Recomeça a história para este jogador (ferramenta de testes). */
	public static void recomecar(Player p) {
		for (String m : Set.of(ENCARNADO, MEDIUM, ESPIRITO, FIM, GESTO, PAI, FILHA, RECADO, LATA, "tl_plano"))
			DadosNarrativa.desmarcar(p, m);
	}

	@SubscribeEvent
	public static void aoParar(ServerStoppedEvent event) {
		anselmo = rosa = helena = helenaNossoLar = null;
	}
}
