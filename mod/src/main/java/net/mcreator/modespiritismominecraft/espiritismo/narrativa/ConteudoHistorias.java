package net.mcreator.modespiritismominecraft.espiritismo.narrativa;

import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias.Desfecho;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias.Historia;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias.Requisito;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias.TipoRequisito;

import java.util.List;

import static net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias.CONFIANCA_ALTA;
import static net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias.ESPERA;
import static net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias.PIOR;
import static net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias.com;
import static net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias.comItem;
import static net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias.depoisDeTempo;
import static net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias.etapa;
import static net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias.fim;
import static net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias.op;
import static net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias.se;

/**
 * Textos das seis histórias pessoais (PROMPT V3 §19.2). Personagens e enredos são ORIGINAIS do jogo (fictícios).
 * As referências doutrinárias são ditas pelo narrador, fora das falas, sempre como paráfrase com indicação da obra.
 * Cada história: 3 etapas com escolhas, 3 desfechos (do de maior confiança para o mais difícil) e uma conversa de
 * reparação para quem chegou ao desfecho mais difícil.
 */
final class ConteudoHistorias {
	private ConteudoHistorias() {
	}

	static void registrar() {
		relogioParado();
		janelaAcesa();
		bracosCruzados();
		pressaDeCurar();
		duasColunas();
		linhaEAgulha();
	}

	// ---------------------------------------------------------------- 1. O Espírito que não aceita o desencarne
	private static void relogioParado() {
		Historias.registrar(new Historia("relogio_parado", "horacio", "O relógio parado", "Quem não consegue aceitar que desencarnou",
				"a perturbação que pode seguir a morte do corpo, mais ou menos longa conforme cada um (LE, q. 163 a 165)", true,
				List.of(etapa("Você vai sair daqui hoje? Então me faça um favor: avise o rapaz da loja que segunda-feira eu reabro. Já mandei três recados e ninguém me responde.",
						op("Conte-me da loja. Como ela é?", 2, "É pequena, na esquina da praça. Cheira a óleo fino e a madeira... Engraçado. Faz tempo que não sinto esse cheiro."),
						op("Pode deixar: segunda-feira o senhor está lá.", -1, "Ótimo! ...Você disse isso depressa demais. Os enfermeiros também desviam o olhar quando falo da loja."),
						op("O senhor morreu, seu Horácio. Não há mais loja.", -2, "Que brincadeira é essa? Estou aqui, falando, com dor nas costas e tudo! Com licença, vou descansar.")),
						depoisDeTempo("Agora não: estou tentando dar corda no meu relógio de bolso, e ele não quer andar. Volte daqui a pouco.",
								"Meu relógio parou às quatro e dez e não há corda que o faça andar. E reparei noutra coisa: minha mulher veio me ver... e falava comigo como quem fala com um retrato.",
								op("O que o senhor acha que isso quer dizer?", 2, "Acho... acho que eu já sabia e não queria saber. (Ele fica em silêncio, com o relógio na mão.)"),
								op("Talvez ela só estivesse cansada.", -1, "Talvez. Você é gentil. Mas gentileza que esconde as coisas me deixa mais sozinho."),
								op("É o que já lhe disseram: o corpo morreu, o senhor não.", 0, "Dito assim, parece simples. Para mim não é. Mas pelo menos você não fugiu da conversa."),
								comItem("livro_consolo", false, "Posso ler uma página para o senhor?", 1, "Leia devagar... Então continuamos sendo nós mesmos. É. Isso eu sinto.")),
						depoisDeTempo("Estou pensando numa coisa e ainda não terminei de pensar. Daqui a pouco eu lhe digo.",
								"Andei pensando. Se o relógio parou e eu continuo, então o que anda em mim não é de corda. Diga-me com franqueza: o que acontece comigo agora?",
								op("Ninguém vai apressá-lo. Há tratamento, descanso e, quando quiser, trabalho.", 2,
										"Trabalho? Aqui há relógios? ...Não? Então aprendo outra coisa. Sempre fui bom com peças pequenas e delicadas."),
								op("Não sei tudo. Posso perguntar ao Lísias junto com o senhor.", 1, "Gosto de quem diz que não sabe. Passei a vida fingindo saber a hora certa de tudo."),
								op("Agora o senhor precisa aceitar, e pronto.", -2, "E pronto? Sessenta anos de vida não cabem num \"e pronto\"."))),
				List.of(fim("aceitou", CONFIANCA_ALTA,
						"Eu morri, não foi? Pode dizer: eu mesmo já disse. E, veja só, continuo aqui, teimoso como sempre. Pedi para ajudar na oficina quando tiver alta. Obrigado por me deixar chegar a isso com as minhas pernas.",
						"Seu Horácio disse por conta própria que desencarnou. Você não o empurrou: fez perguntas e esperou.",
						"O relógio continua parado, e já não brigo com ele. Guardo de lembrança.",
						"Hoje falei com um senhor recém-chegado. Disse a ele o que me disseram: aqui ninguém vai apressar você."),
						fim("aos_poucos", 0,
								"Ainda não entendo tudo, e não vou fingir que entendo. Mas parei de mandar recados para a loja. Um passo de cada vez, como ponteiro de segundos.",
								"Seu Horácio ainda tem dúvidas, mas deixou de brigar com os enfermeiros. A aceitação segue no tempo dele.",
								"Tem dia em que acordo achando que é segunda-feira. Depois lembro, e respiro."),
						fim("fechou", PIOR, "Prefiro não falar mais disso hoje. Não leve a mal: preciso do meu canto.",
								"A conversa com Seu Horácio não saiu bem e ele se fechou. Os enfermeiros continuam com ele.")),
				etapa("Ah, é você. Fui ríspido da outra vez... e você também teve pressa, convenhamos. Quer tentar de novo, do começo?",
						op("Quero. Desta vez eu só escuto.", 1, "Então sente. Vou lhe contar como se monta um relógio de parede..."),
						op("Só passei para saber como o senhor está.", 1, "Estou melhor. Obrigado por perguntar sem querer nada em troca."),
						op("O senhor é que precisa mudar.", -1, "Então ainda não é hoje. Sem mágoa."))));
	}

	// ---------------------------------------------------------------- 2. A saudade da família
	private static void janelaAcesa() {
		Historias.registrar(new Historia("janela_acesa", "marina", "A janela acesa", "A recém-chegada que sente saudade da família",
				"a perda dos entes queridos e a esperança do reencontro (LE, q. 934 a 936; ESE, cap. V, item 21)", true,
				List.of(etapa("Você sabe se daqui dá para ir até a Terra? Só uma noite. Eu entraria pela cozinha, ajeitaria as cobertas deles e voltaria antes do sol.",
						op("Sua saudade é amor, não é defeito. Como eles se chamam?", 2, "Pedro e Aninha. (Ela sorri pela primeira vez.) O Pedro esconde os legumes embaixo do arroz."),
						op("Vá, sim. Mãe é mãe: eles precisam de você.", -2,
								"Eu sabia! ...Mas o orientador disse que, aflita assim, eu só os deixaria mais inquietos. Agora não sei em quem acreditar."),
						op("É melhor esquecer. Eles vão seguir a vida.", -2, "Esquecer? (Ela se encolhe.) Então é isso que esperam de mim aqui?"),
						op("Não sei responder. Posso ficar aqui com você um pouco?", 1, "Pode. Faz bem não estar sozinha com esse pensamento.")),
						com(new Requisito(TipoRequisito.AGENDA, "prece_crepusculo", 0),
								"Dizem que ao entardecer a cidade inteira faz uma prece na praça. Não tenho coragem de ir sozinha. Se você for, me conta como é?",
								"participe da Prece do crepúsculo na praça (ao entardecer; veja a Agenda) e volte a falar com Marina",
								"Você foi à prece! Eu fiquei olhando de longe. Quando todos se calaram, pensei nos meus filhos sem aquela dor de sempre. Durou pouco. Como se faz para durar mais?",
								op("Orando por eles com calma, em vez de correr até eles.", 2, "Orar por eles... Isso eu posso fazer daqui. É como deixar a luz da cozinha acesa de outro jeito."),
								op("Trabalhando: quem se ocupa sofre menos.", 0, "Talvez. Mas não quero trabalhar para fugir. Quero trabalhar quando puder pensar neles em paz."),
								op("Não dura. Saudade é para sempre.", -1, "Então por que todos aqui me falam em esperança?")),
						depoisDeTempo("Estou tentando escrever os nomes deles sem chorar em cima do papel. Volte daqui a pouco, sim?",
								"A Dona Benedita me disse que há reencontros, quando chega a hora, e que o afeto não se perde. Eu queria acreditar. O que você acha?",
								op("Os que se amam se reencontram. A hora ninguém marca; da espera a gente pode cuidar.", 2, "Cuidar da espera. Gosto disso. É coisa que mãe sabe fazer.",
										"(Sobre a perda dos entes queridos: LE, q. 934 a 936.)"),
								op("Tenho certeza: mês que vem você os vê.", -2, "Mês que vem?! ...Você não tem como saber. Não me prometa o que não é seu para prometer."),
								op("Não sei. Mas vejo que aqui ninguém é esquecido.", 1, "Isso eu também vejo."))),
				List.of(fim("serena", CONFIANCA_ALTA,
						"Hoje fiz minha primeira prece inteira por eles, sem chorar no meio. E pedi à Dona Benedita para ajudar na recepção: quem chega com saudade vai encontrar alguém que entende. Obrigada por não me mandar esquecer, nem correr.",
						"Marina aprendeu a cuidar da saudade com prece e passou a acolher recém-chegados. Você não prometeu o que não podia.",
						"Recebi hoje uma senhora que deixou três netos. Ficamos caladas um tempo. Depois oramos.", "A janela continua acesa, só que agora é dentro de mim."),
						fim("em_caminho", 0, "Ainda choro, não vou mentir. Mas já não fico olhando o portão. Fico por aqui, onde me ajudam.",
								"Marina ainda sofre, mas ficou onde pode ser cuidada. A saudade dela segue sendo tratada, sem pressa.",
								"Hoje foi um dia melhor. Amanhã não sei, e está tudo bem não saber."),
						fim("fechou", PIOR, "Prefiro ficar sozinha agora. Cada um me diz uma coisa, e já não sei o que sentir.",
								"Marina se fechou, confusa com conselhos apressados. Os orientadores do Auxílio continuam ao lado dela.")),
				etapa("Você voltou. Da outra vez suas palavras me confundiram. Depois pensei: talvez você também não soubesse o que dizer.",
						op("Não sabia mesmo. Desculpe. Posso só ouvir?", 1, "Pode. Hoje eu queria falar do Pedro..."),
						op("Trouxe só a minha companhia.", 1, "É o que eu mais precisava. Sente aqui."),
						op("Eu disse o que era certo.", -1, "Pode ser. Mas o certo dito na hora errada também machuca."))));
	}

	// ---------------------------------------------------------------- 3. Quem rejeita ajuda por medo
	private static void bracosCruzados() {
		Historias.registrar(new Historia("bracos_cruzados", "tome", "De braços cruzados", "Quem rejeita ajuda por medo e desconfiança",
				"o livre-arbítrio: ajuda se oferece, não se impõe (LE, q. 843 a 850)", true,
				List.of(etapa("Lá vem mais um me dizer que eu preciso entrar, tomar banho, deitar em cama limpa. Lá fora também me ofereceram abrigo. Depois cobraram. O que é que VOCÊ quer?",
						op("Nada. Posso sentar aqui perto, sem falar?", 2, "(Ele descruza um braço.) Sente. Mas eu fico de olho."),
						op("Você precisa ir ao Auxílio agora. É para o seu bem.", -2, "Para o meu bem. Foi com essa frase que me enganaram. Não dou mais um passo."),
						comItem("sopa_fraterna", true, "Trouxe uma sopa. Fica aqui no banco; você decide.", 2,
								"(Ele espera você se afastar e só então pega a tigela.) ...Está quente. Ninguém mandou você trazer?"),
						op("Quero entender por que você não confia em ninguém.", 0, "Curioso, você. Pergunta demais logo de saída.")),
						depoisDeTempo("Ainda estou aqui. Ninguém me expulsou do banco. Estranho. Volte depois: estou observando.",
								"Observei o portão um tempão. Gente entra carregada e sai andando. Ninguém paga nada. Qual é o truque? O que vocês ganham com isso?",
								op("Aqui ninguém cobra: quem recebeu de graça dá de graça.", 2, "De graça. Faz tempo que não ouço isso sem um porém.",
										"(\"Dai gratuitamente o que gratuitamente haveis recebido\": Mateus 10:8, estudado em ESE, cap. XXVI.)"),
								op("Ganhamos méritos para subir mais depressa.", -1, "Ah. Então eu sou o degrau de alguém. Pelo menos você foi sincero."),
								op("Não sei o que os outros ganham. Eu só não quis deixar você sozinho.", 1, "Hum. Nisso eu consigo acreditar.")),
						depoisDeTempo("Tem um ministro que conversa comigo de vez em quando. Não manda em mim; só conversa. Volte depois.",
								"O tal Clarêncio passou por aqui. Disse que a porta fica aberta e que a escolha é minha. Escolha minha! Faz anos que ninguém me deixa escolher. E se eu disser não?",
								op("Então é não. E você continua bem-vindo quando quiser.", 2, "(Ele olha para o chão por um tempo.) É a primeira vez que um \"não\" meu vale alguma coisa."),
								op("Você não vai dizer não. Seria burrice.", -2, "Pronto. Lá vem a ordem disfarçada de conselho."),
								op("Eu ficaria triste, mas a decisão é sua.", 1, "Triste, é? ...Não precisava dizer. Mas guardei."))),
				List.of(fim("entrou", CONFIANCA_ALTA,
						"Decidi. Vou até o Ministério do Auxílio. Andando, com as minhas pernas, e se não gostar volto para o banco. Você pode ir comigo até a metade do caminho. Só até a metade.",
						"Tomé aceitou ajuda por escolha própria. O que o convenceu não foi um argumento: foi ninguém o ter forçado.",
						"Estou em tratamento. Ainda sento perto da porta, por via das dúvidas.", "Ontem deixei uma sopa no banco do portão. Tem gente nova lá."),
						fim("no_banco", 0, "Ainda não entro. Mas aceito a água e a manta que deixam aqui. Diga aos outros que o Tomé do banco não morde.",
								"Tomé continua perto do portão, aceitando o pouco que quer aceitar. É o tempo dele, e a colônia respeita.", "O banco é bom. Dá para ver o céu daqui."),
						fim("afastou", PIOR, "Chega. Vou para o outro lado do portão, onde ninguém me dá conselho.",
								"Tomé se afastou ao se sentir pressionado. Os orientadores sabem onde ele está, e ninguém desistiu dele.")),
				etapa("Você de novo. Voltei para o banco, se quer saber. Lá fora é pior. Mas não pense que foi por sua causa.",
						op("Não penso. Fico contente de ver você.", 1, "...Tá bom. Pode sentar."),
						op("Desculpe se o pressionei. A escolha é sua.", 1, "É. É minha. Bom ouvir isso de você."),
						op("Viu? Eu tinha razão.", -1, "E continua tendo pressa de ter razão."))));
	}

	// ---------------------------------------------------------------- 4. O trabalhador que aprende paciência
	private static void pressaDeCurar() {
		Historias.registrar(new Historia("pressa_de_curar", "cassio", "A pressa de curar", "O trabalhador que precisa respeitar o tempo de recuperação do outro",
				"a paciência como forma de caridade (ESE, cap. IX, item 7)", false,
				List.of(etapa("É a Lúcia, uma paciente. Três semanas, e ela ainda acorda assustada toda noite! Já expliquei tudo a ela duas vezes, com desenho. O que mais eu faço para ela melhorar logo?",
						op("O que ela consegue fazer hoje que antes não conseguia?", 2,
								"Hoje? Bem... ela já atravessa o corredor sozinha. Eu nem tinha anotado isso. Só anotei o que faltava."),
						op("Seja firme. Às vezes é corpo mole.", -2, "Foi o que pensei! ...Mas quando falei mais alto, ela passou dois dias sem abrir a boca."),
						op("Pergunte à Irmã Narcisa como ela faz.", 1, "A Narcisa só diz para esperar COM ela. Eu sempre espero POR ela, olhando o relógio."),
						se(p -> Estados.get(p).precisaDeCuidado(), "Eu também estou em tratamento. Quando me apressam, eu pioro.", 3,
								"Você é paciente? E eu aqui lhe pedindo conselho de enfermagem! (Ele ri, sem graça.) Pois me conte mais: é isso que preciso ouvir.")),
						depoisDeTempo("Agora não posso: estou tentando ficar sentado ao lado de um leito, sem falar nada, por dez minutos. É mais difícil do que parece.",
								"Tentei só ficar ao lado dela, calado. Ela dormiu melhor! Mas hoje piorou de novo e quase desisti. Será que não sirvo para isto?",
								op("Recaída faz parte. A sua paciência também tem recaídas.", 2, "(Ele ri.) Minha paciência em tratamento. Faz sentido: sou paciente da minha pressa."),
								op("Talvez não sirva mesmo.", -2, "...É. Talvez. (Ele arruma os frascos sem olhar para você.)"),
								comItem("manta_repouso", false, "Leve uma manta para ela. Às vezes cuidar é só isso.", 2,
										"Uma manta. Sem explicação, sem desenho... Vou buscar uma no armário. E vou ficar quieto."),
								op("Peça mais serviço: ocupado, você não pensa nisso.", -1, "Mais serviço para quem já corre demais? Acho que é o contrário do que preciso.")),
						depoisDeTempo("Daqui a pouco! Estou aprendendo a dobrar lençol devagar. Parece bobagem, mas a Narcisa mandou.",
								"A Lúcia me disse hoje que eu parei de olhar o relógio. Nem percebi. Mas se a melhora dela não depende da minha pressa, depende de quê? Qual é o meu papel?",
								op("Estar presente e fazer bem a sua parte. O tempo é dela.", 2, "Minha parte, o tempo dela. Vou escrever isso na porta do armário."),
								op("Nenhum. Tanto faz o que você faça.", -1, "Tanto faz? Não. Isso também não é verdade: quando gritei, ela piorou."),
								op("Aprender com ela. Quem cuida também é cuidado.", 1, "Aprender com a paciente. A Narcisa vai gostar de ouvir isso."))),
				List.of(fim("aprendeu", CONFIANCA_ALTA,
						"Pedi à Irmã Narcisa para me acompanhar por uns tempos. Não para aprender mais técnica: para aprender a esperar junto. E a Lúcia dormiu a noite inteira. Não fui eu. Mas eu estava lá.",
						"Cássio descobriu que respeitar o tempo do outro também é cuidar.", "Hoje fiquei meia hora ao lado de um leito sem dar um conselho. Recorde pessoal.",
						"Devagar também se chega. Quem diria que eu ia dizer isso."),
						fim("tentando", 0, "Ainda me pego batendo o pé no corredor. Mas agora percebo quando bato. Já é alguma coisa, não é?",
								"Cássio continua apressado, mas já percebe a própria pressa. É um começo.", "Respira, Cássio. Respira. ...Ah, olá! Estava falando sozinho."),
						fim("desanimou", PIOR, "Pedi uns dias nas oficinas. Lá as coisas ficam prontas quando a gente termina. Aqui... ainda não sei lidar.",
								"Cássio afastou-se da enfermaria por uns dias, desanimado. Muita gente recomeça depois de uma pausa.")),
				etapa("Voltei da oficina. Consertar cadeira é fácil; fiquei com saudade do difícil. Você acha que devo tentar de novo?",
						op("Acho. E desta vez sem relógio.", 1, "Sem relógio. Combinado."),
						op("Só você sabe. Mas a Lúcia perguntou por você.", 1, "Perguntou? ...Então vou lá. Devagar."),
						op("Melhor ficar na oficina.", -1, "Pode ser. Vou pensar mais uns dias."))));
	}

	// ---------------------------------------------------------------- 5. O médium que confunde percepções
	private static void duasColunas() {
		Historias.registrar(new Historia("duas_colunas", "olavo", "O que eu vi e o que eu concluí", "O médium que precisa distinguir percepção de interpretação",
				"a influência moral do médium e a identidade dos Espíritos (LM, caps. XX e XXIV)", false,
				List.of(etapa("Que bom que veio! Ontem, perto da fonte, vi um vulto luminoso. Senti na hora: é um grande nome da História, e traz um recado importante para VOCÊ. Quer saber qual é?",
						op("Antes: o que exatamente você viu? E o que é conclusão sua?", 2,
								"O que eu vi... uma claridade, alta, parada. O resto, o nome, o recado... (ele coça a cabeça) o resto eu completei. De novo."),
						op("Que honra! Qual é o recado?", -1,
								"É que você tem uma grande missão! ...Hum. Digo isso a todo mundo, e todo mundo gosta. É justamente o que me preocupa."),
						op("Você inventa essas coisas.", -2, "Não invento! Eu VI. O que fiz com o que vi é outra conversa, e você não quis ter."),
						op("Eu não vejo Espíritos. Posso ajudar anotando o que você descreve?", 2,
								"Anotar? Separar o que vi do que acho? Nunca ninguém se ofereceu para isso. Era o que me faltava na Terra: alguém de fora da empolgação.")),
						com(new Requisito(TipoRequisito.LEU, "o_livro_dos_mediuns", 0),
								"Estou relendo O Livro dos Médiuns. Você já estudou? Leia ao menos um trecho e voltamos a conversar: sozinho eu me empolgo.",
								"leia um trecho de O Livro dos Médiuns (o livro ou a ficha na Biblioteca) e volte a falar com Olavo",
								"Você leu! Então me ajude. Na Terra recebi mensagens assinadas por nomes ilustres e nunca desconfiei. Um nome famoso na assinatura prova alguma coisa?",
								op("Não. Julga-se a mensagem pelo conteúdo, não pela assinatura.", 2,
										"Pelo conteúdo: linguagem, bom senso, utilidade. Se eu tivesse feito isso, teria rasgado metade dos meus cadernos.",
										"(Sobre a identidade dos Espíritos: LM, cap. XXIV.)"),
								op("Se você sentiu que era verdade, então era.", -2, "Foi exatamente assim que me enganei por trinta anos. Sentir forte não é saber."),
								op("Compare com o que outros médiuns, noutros lugares, receberam.", 2,
										"A concordância. Eu nunca comparei nada com ninguém: achava que era desconfiar dos Espíritos.",
										"(O controle universal do ensino dos Espíritos: ESE, Introdução, item II.)")),
						depoisDeTempo("Estou fazendo um exercício com papel e lápis. Dê-me um tempinho e eu lhe mostro.",
								"Fiz um exercício: numa coluna, o que percebi; noutra, o que deduzi. A segunda ficou três vezes maior! Estou envergonhado. Devo largar de vez a mediunidade?",
								op("Largar, não. Estudar, e passar tudo pelo crivo da razão.", 2,
										"O crivo da razão. Antes rejeitar dez verdades que aceitar uma só falsidade... É duro, mas é honesto.",
										"(O conselho de examinar tudo com rigor está em LM, cap. XX, item 230.)"),
								op("Sim. Você só causou confusão.", -2, "...Talvez. Mas a faculdade não some porque eu tenho vergonha dela."),
								op("A vergonha passa. A segunda coluna já é o começo do discernimento.", 1, "O começo. Depois de trinta anos de mediunidade, um começo. Aceito."))),
				List.of(fim("discernimento", CONFIANCA_ALTA,
						"O Professor Ambrósio me chamou para o grupo de estudo: vou contar meus enganos aos novatos. Quem diria que erro bem contado serve! E da luz na fonte fiquei só com o que vi: uma claridade bonita. Já é bastante.",
						"Olavo aprendeu a separar o que percebe do que conclui. Você ajudou perguntando, sem precisar ver nada.",
						"Hoje um novato me perguntou como saber se uma mensagem é boa. Respondi: leia sem olhar a assinatura.", "Duas colunas. Carrego o caderno para todo lado."),
						fim("estudando", 0, "Continuo me empolgando, confesso. Mas agora, antes de anunciar, eu escrevo as duas colunas.",
								"Olavo ainda se empolga, mas criou o hábito de conferir antes de anunciar.", "Vi uma coisa curiosa hoje. Ainda estou na primeira coluna; depois lhe conto."),
						fim("ofendido", PIOR, "Vou estudar sozinho por uns tempos. Entre quem me bajula e quem me acusa, ainda não achei com quem conversar.",
								"Olavo se ofendeu e preferiu estudar sozinho. A porta do grupo de estudo continua aberta para ele.")),
				etapa("Ah, olá. Fiquei pensando na nossa conversa. Fui vaidoso; você também foi apressado comigo. Quer ver as minhas duas colunas?",
						op("Quero. Leia a primeira para mim.", 1, "A primeira: uma claridade, alta, parada. Só isso. Curta, não é? E é a única que eu posso garantir."),
						op("Desculpe o jeito. Continua valendo se eu só anotar?", 1, "Continua. Pegue o lápis."),
						op("Só se você admitir que errou.", -1, "Já admiti, para mim mesmo. Para plateia, ainda não consigo."))));
	}

	// ---------------------------------------------------------------- 6. Quem encontra na caridade um recomeço
	private static void linhaEAgulha() {
		Historias.registrar(new Historia("linha_e_agulha", "dalva", "Linha e agulha", "Quem encontra na caridade um recomeço",
				"arrependimento, expiação e reparação (CI, 1ª parte, cap. VII) e a caridade discreta (ESE, cap. XIII)", false,
				List.of(etapa("Sabe por que costuro? Na Terra tive uma tecelagem grande, e muita gente passou frio trabalhando para mim. Cheguei aqui com esse frio por dentro. Um dia me deram agulha e linha. O que você acha: adianta?",
						op("O que mudou em você desde o primeiro agasalho?", 2,
								"No primeiro, chorei em cima do pano. No décimo, pensei em quem ia vestir. Hoje nem me lembro de mim enquanto costuro. Acho que foi isso que mudou."),
						op("Você já sofreu bastante. Esqueça o passado.", -1, "Esquecer é fácil de dizer. Eu não quero esquecer: quero consertar. É diferente."),
						op("Depois do que fez, é o mínimo.", -2, "(Ela baixa os olhos para a costura.) É. É o mínimo. Sei disso melhor do que você."),
						op("Não sei se adianta. Mas alguém está aquecido por causa disso.", 1, "É o que a Marta me diz. Um de cada vez.")),
						com(new Requisito(TipoRequisito.ITEM_OU_TEMPO, "agasalho", ESPERA * 2),
								"Hoje faltou pano e a fila de recém-chegados é grande. Se tiver um agasalho pronto, traga na mão que eu ponho junto com os meus. Se não tiver, não faz mal: volte mais tarde e entregamos os que houver.",
								"volte a falar com Dalva mais tarde (se puder, com um Agasalho na mão)",
								"Vamos entregar juntos? Tem uma regra só: quem recebe não fica sabendo quem costurou. Você estranha?",
								op("Não. Assim ninguém fica devendo nada a ninguém.", 2, "Isso. A mão esquerda não precisa saber o que faz a direita.", "(A caridade discreta: ESE, cap. XIII.)"),
								comItem("agasalho", true, "Trouxe este agasalho. Ponha na pilha, sem nome.", 2,
										"Sem nome. Você entendeu a regra antes de eu explicar. Obrigada, em nome de quem nunca vai saber."),
								op("Estranho, sim. As pessoas deviam agradecer a você.", -1, "Se eu costurasse para ouvir agradecimento, estaria de novo cobrando alguma coisa. Já cobrei demais."),
								op("Posso entregar e só observar como você faz?", 1, "Pode. Olhe as mãos de quem recebe: é ali que se vê se o tamanho serviu.")),
						depoisDeTempo("Estou no meio de uma bainha e, se parar agora, perco o ponto. Volte daqui a pouco.",
								"Hoje reconheci um dos que receberam agasalho: foi operário meu. Ele não me reconheceu. Tive vontade de pedir perdão ali mesmo, de joelhos. Devo?",
								op("O que faria bem a ele? Comece por aí, não pelo seu alívio.", 2,
										"A ele... faria bem ficar em paz, sem um susto desses agora. Então espero. E costuro o próximo no tamanho dele."),
								op("Vá já. Tire esse peso de você.", -1, "Tirar o peso de mim e pôr nele, que mal chegou? Não. Seria fazer de novo o que sempre fiz."),
								op("Reparar você já está reparando. O perdão vem na hora dele.", 2,
										"Arrepender-se, expiar, reparar... O Professor Ambrósio diz que é o terceiro que completa os outros dois.",
										"(Arrependimento, expiação e reparação: CI, 1ª parte, cap. VII.)"),
								op("Melhor ele nunca saber.", 0, "Nunca é muito tempo. Um dia ele vai saber, e quero que nesse dia já exista algum bem feito entre nós."))),
				List.of(new Desfecho("recomeco", CONFIANCA_ALTA,
						"Tenho novidade: vou ensinar costura a quem chega sem saber o que fazer das mãos. E leve isto: é um dos cartões que entrego junto com os agasalhos. Se quiser ajudar lá no mundo, sempre há uma caixa de doações esperando.",
						"Dalva fez da costura um recomeço: reparar pelo bem, sem alarde.",
						List.of("Minha primeira aluna furou o dedo três vezes e riu nas três. Vai ser boa costureira.", "Ponto por ponto. Não conheço outro jeito."), "cartao_acolhimento"),
						fim("costurando", 0, "Sigo costurando. Tem dia em que o frio volta. Aí faço mais um.",
								"Dalva continua reparando o passado um agasalho de cada vez, com dias melhores e piores.", "Hoje foram quatro. Amanhã, quem sabe, cinco."),
						fim("recolhida", PIOR, "Com licença. Hoje prefiro costurar calada.", "Dalva se recolheu depois de uma palavra dura. Ela não parou de costurar.")),
				etapa("Ah, é você. Pensei no que conversamos. A sua palavra doeu, mas não era mentira inteira. Quer me ajudar a dobrar estes agasalhos?",
						op("Quero. E desculpe a dureza.", 1, "Desculpado. Dobre assim, com a gola para cima."),
						op("Ajudo. Não vim julgar.", 1, "Então somos dois aprendendo a não julgar. Pegue aquela pilha."),
						op("Só vim ver se você continua.", -1, "Continuo. Com ou sem plateia."))));
	}
}
