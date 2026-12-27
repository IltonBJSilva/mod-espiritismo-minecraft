package net.mcreator.modespiritismominecraft.espiritismo.tecnologia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.aparencia.Aparencia;
import net.mcreator.modespiritismominecraft.espiritismo.biblioteca.BibliotecaApi;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.MensagensTerra;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.dimensao.Planos;
import net.mcreator.modespiritismominecraft.espiritismo.estado.Estados;
import net.mcreator.modespiritismominecraft.espiritismo.itens.Fluidificacao;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Lugares;
import net.mcreator.modespiritismominecraft.espiritismo.jornadas.Missoes;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Agenda;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.DadosNarrativa;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Diario;
import net.mcreator.modespiritismominecraft.espiritismo.narrativa.Historias;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;
import net.mcreator.modespiritismominecraft.init.ModEspiritismoMinecraftModItems;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** O que cada aparelho de Nosso Lar faz, no servidor. */
public final class Tecnologia {
	public static final int PENSAR = 1, APELO = 2, CUIDAR = 3, REPOUSAR = 4, PREPARAR = 5, TOCAR = 6, VOLITAR = 7;
	/** Tempo mínimo entre abrir a tela e terminar um cuidado ou um preparo. */
	static final int MINIMO = 60;
	private static final int RECARGA_REPOUSO = 6000, RECARGA_AGUA = 6000, TURNO = 3600, OUVEM = 48;
	/** Quando cada jogador abriu a tela em que está. */
	private static final Map<ServerPlayer, Long> ABRIU = new WeakHashMap<>();

	private Tecnologia() {
	}

	private static long relogio(ServerPlayer p) {
		return p.level().getServer().overworld().getOverworldClockTime();
	}

	private static boolean alcanca(ServerPlayer p, BlockPos pos) {
		return p.isAlive() && !p.isSpectator() && pos.closerToCenterThan(p.position(), 9);
	}

	public static void abrir(ServerPlayer p, BlockPos pos) {
		Aparelho a = AparelhoBlock.em(p.level(), pos);
		if (a == null || !alcanca(p, pos))
			return;
		if (a == Aparelho.PAINEL) {
			AparelhoBlock.acender(p.level(), pos, 20);
			net.mcreator.modespiritismominecraft.espiritismo.bonus.Usos.abrir(p, "");
			return;
		}
		ABRIU.put(p, p.level().getGameTime());
		AparelhoBlock.acender(p.level(), pos, 20);
		p.level().playSound(null, pos, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, .7F, 1.3F);
		Pacotes.enviar(p, pos, a.ordinal(), dados(p, pos, a, ""));
	}

	/** O que a tela mostra. {@code aviso}: resposta ao que o jogador acabou de fazer. */
	public static CompoundTag dados(ServerPlayer p, BlockPos pos, Aparelho a, String aviso) {
		CompoundTag t = new CompoundTag();
		t.putString("aviso", aviso);
		t.putLong("horas", Horas.total(p));
		t.putLong("dia", Horas.dia(p));
		switch (a) {
			case GLOBO -> globo(p, t);
			case RECEPTOR -> {
				long r = relogio(p);
				Agenda.Evento e = Agenda.atual(r), n = Agenda.proximo(r);
				t.putInt("relogio", Agenda.horaDoDia(r));
				t.putString("agora", e == null ? "Hora de convívio livre." : e.titulo() + ".");
				t.putString("depois", n == null ? "" : Agenda.hora(n.inicio()) + " " + n.titulo());
				t.putBoolean("orou", Horas.hoje(p, Horas.Servico.APELO) > 0);
			}
			case PAINEL -> { // a ficha de serviço tem rede própria (bonus.Usos)
			}
			case LEITO -> {
				t.putBoolean("ocupado", paciente(p.level(), pos) != 0);
				t.putLong("paciente", paciente(p.level(), pos));
				t.putInt("espera", (int) Moralidade.restante(p, "lar_repouso"));
				t.putInt("energia", Moralidade.energia(p));
				t.putInt("hoje", Horas.hoje(p, Horas.Servico.LEITO));
			}
			case MAGNETIZADOR -> t.putInt("espera", (int) Moralidade.restante(p, "lar_agua"));
			case MUSICA -> {
			}
			case ARQUIVO -> arquivo(p, t);
			case VOLITACAO -> {
				t.putLong("melhor", DadosNarrativa.valor(p, "lar_voo_melhor", 0));
				t.putBoolean("voando", Volitacao.voando(p));
			}
		}
		return t;
	}

	/** Testes: como se a tela já estivesse aberta há tempo bastante. */
	static void adiantar(ServerPlayer p) {
		ABRIU.put(p, p.level().getGameTime() - MINIMO);
	}

	private static void resposta(ServerPlayer p, BlockPos pos, Aparelho a, String aviso) {
		Pacotes.enviar(p, pos, a.ordinal(), dados(p, pos, a, aviso));
	}

	/** Pedido da tela. Devolve true se foi atendido. */
	public static boolean pedir(ServerPlayer p, BlockPos pos, int acao, String alvo, int n) {
		Aparelho a = AparelhoBlock.em(p.level(), pos);
		if (a == null || !alcanca(p, pos))
			return false;
		boolean calma = p.level().getGameTime() - ABRIU.getOrDefault(p, Long.MAX_VALUE / 2) >= MINIMO;
		return switch (acao) {
			case PENSAR -> a == Aparelho.GLOBO && pensar(p, pos, alvo, n);
			case APELO -> a == Aparelho.RECEPTOR && apelo(p, pos, n);
			case CUIDAR -> a == Aparelho.LEITO && calma && cuidar(p, pos);
			case REPOUSAR -> a == Aparelho.LEITO && calma && repousar(p, pos);
			case PREPARAR -> a == Aparelho.MAGNETIZADOR && calma && preparar(p, pos);
			case TOCAR -> a == Aparelho.MUSICA && tocar(p.level(), pos, n);
			case VOLITAR -> a == Aparelho.VOLITACAO && Volitacao.comecar(p, pos);
			default -> false;
		};
	}

	private static String horas(int n) {
		return n == 0 ? " (O serviço de hoje já estava contado, e a ajuda valeu do mesmo jeito.)" : n == 1 ? " Mais 1 hora de serviço." : " Mais " + n + " horas de serviço.";
	}

	// ================================================================ Globo de cristal

	/** Na Terra é noite alta? Então a maior parte das pessoas dorme. */
	static boolean dormem(long relogio) {
		int h = Agenda.horaDoDia(relogio);
		return h > 14500 && h < 23000;
	}

	private static String fazendo(Pessoa q, long relogio) {
		int h = Agenda.horaDoDia(relogio);
		return dormem(relogio) ? "Dorme agora. O corpo descansa e o pensamento fica livre: é a melhor hora para se encontrarem."
				: h < 1500 ? "Acaba de acordar e põe a água do café no fogo." : h < 6000 ? "Está no meio do dia de trabalho: " + q.trabalho() + "." : h < 9000 ? "Almoçou e conversa um pouco. Gosta de " + q.gosto() + "."
						: h < 12000 ? "Termina as tarefas e pensa no sonho de sempre: \"" + q.sonho() + "\"." : "Volta para casa. Por um instante parou e olhou para o céu.";
	}

	private static void globo(ServerPlayer p, CompoundTag t) {
		ListTag l = new ListTag();
		long r = relogio(p);
		for (ServerPlayer o : p.level().getServer().getPlayerList().getPlayers())
			if (o != p && o.level().dimension() != Planos.NOSSO_LAR && l.size() < 6) {
				CompoundTag c = new CompoundTag();
				c.putString("chave", "jogador:" + o.getUUID());
				c.putString("nome", o.getGameProfile().name());
				c.putString("fazendo", "Segue a jornada em outro lugar. Um pensamento seu pode chegar como sonho.");
				l.add(c);
			}
		List<Long> amigos = p.getData(RegistroConvivio.VINCULOS).amigos(10);
		for (int i = amigos.size() - 1; i >= 0 && l.size() < 24; i--) {
			Pessoa q = Pessoa.de(amigos.get(i));
			CompoundTag c = new CompoundTag();
			c.putString("chave", "amigo:" + q.id());
			c.putString("nome", q.nomeCompleto());
			c.putString("visual", q.visual());
			c.putString("sub", q.trabalho());
			c.putString("fazendo", fazendo(q, r));
			l.add(c);
		}
		t.put("pessoas", l);
		t.putBoolean("noite", dormem(r));
		t.putBoolean("enviou", MensagensTerra.jaEnviouHoje(p));
	}

	private static boolean pensar(ServerPlayer p, BlockPos pos, String alvo, int n) {
		if (Horas.total(p) < Horas.PARA_O_GLOBO) {
			resposta(p, pos, Aparelho.GLOBO, "Primeiro uma hora de serviço, depois o pedido. Os leitos de luz e o reservatório aceitam ajuda agora.");
			return false;
		}
		String erro = MensagensTerra.entregar(p, alvo, n);
		if (erro != null) {
			resposta(p, pos, Aparelho.GLOBO, erro);
			return false;
		}
		if (alvo.startsWith("amigo:") && dormem(relogio(p)))
			p.getData(RegistroConvivio.VINCULOS).de(Long.parseLong(alvo.substring(6))).aproximar(3);
		Sons.prece(p);
		AparelhoBlock.acender(p.level(), pos, 15);
		resposta(p, pos, Aparelho.GLOBO, alvo.startsWith("amigo:") ? "O pensamento chegou como um sonho bom. Quando se encontrarem na Terra, pergunte como foi a noite."
				: alvo.startsWith("jogador:") ? "O pensamento seguiu. A quem está encarnado, chega como sonho, sem dizer de quem veio." : "Alguém, lá embaixo, vai acordar mais leve sem saber por quê.");
		return true;
	}

	// ================================================================ Receptor

	private static boolean apelo(ServerPlayer p, BlockPos pos, int canal) {
		if (canal != Noticias.apelo(Horas.dia(p)) || Horas.hoje(p, Horas.Servico.APELO) > 0)
			return false;
		int h = Horas.servir(p, Horas.Servico.APELO);
		Sons.prece(p);
		Fluidificacao.registrarPrece(p.level(), p.blockPosition());
		AparelhoBlock.acender(p.level(), pos, 15);
		resposta(p, pos, Aparelho.RECEPTOR, "A prece seguiu. Do outro lado, alguém agradeceu com um aceno." + horas(h));
		return true;
	}

	// ================================================================ Leito de luz

	/** Quem descansa neste leito agora (semente da aparência), ou 0. Reveza com o tempo; leitos vizinhos se alternam. */
	public static long paciente(Level l, BlockPos pos) {
		long turno = l.getGameTime() / TURNO;
		return (pos.getX() + pos.getZ() + turno & 1) == 0 ? 0 : Aparencia.mistura(pos.asLong() ^ turno * 31) | 1;
	}

	private static boolean cuidar(ServerPlayer p, BlockPos pos) {
		if (paciente(p.level(), pos) == 0)
			return false;
		int h = Horas.servir(p, Horas.Servico.LEITO);
		ABRIU.put(p, p.level().getGameTime());
		Sons.passe(p);
		AparelhoBlock.acender(p.level(), pos, 12);
		if (h > 0)
			Moralidade.ganhoRotina(p, 1, "Cuidado nos leitos de Nosso Lar");
		resposta(p, pos, Aparelho.LEITO, "A respiração de quem descansa ficou mais calma." + horas(h));
		return true;
	}

	private static boolean repousar(ServerPlayer p, BlockPos pos) {
		if (paciente(p.level(), pos) != 0 || !Moralidade.pronto(p, "lar_repouso", RECARGA_REPOUSO))
			return false;
		for (MobEffectInstance e : List.copyOf(p.getActiveEffects()))
			if (e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
				p.removeEffect(e.getEffect());
		p.heal(p.getMaxHealth());
		p.getFoodData().eat(6, .6F);
		p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 0, true, false));
		Moralidade.alterarEnergia(p, 50);
		Sons.passe(p);
		AparelhoBlock.acender(p.level(), pos, 12);
		net.mcreator.modespiritismominecraft.espiritismo.bonus.Bonus.descansar(p);
		resposta(p, pos, Aparelho.LEITO, "Você se levanta sem peso. A energia voltou, e o corpo espiritual se refez.");
		return true;
	}

	// ================================================================ Magnetizador

	private static boolean preparar(ServerPlayer p, BlockPos pos) {
		if (!Moralidade.pronto(p, "lar_agua", RECARGA_AGUA))
			return false;
		int h = Horas.servir(p, Horas.Servico.AGUA);
		Fluidificacao.registrarPrece(p.level(), pos);
		ItemStack agua = new ItemStack(ModEspiritismoMinecraftModItems.AGUA_FLUIDIFICADA.get(), 1);
		for (int i = 0; i < 2; i++)
			if (!p.getInventory().add(agua.copy()))
				p.drop(agua.copy(), false);
		Sons.aguaFluidificada(p.level(), pos);
		AparelhoBlock.acender(p.level(), pos, 25);
		net.mcreator.modespiritismominecraft.espiritismo.bonus.Turno.preparouAgua(p, pos);
		resposta(p, pos, Aparelho.MAGNETIZADOR, "A água guardou o seu pensamento. Duas garrafas ficam com você; o resto segue para quem precisa." + horas(h));
		return true;
	}

	// ================================================================ Música

	/** Toca a música {@code n} (1 em diante) para quem está por perto; 0 para. */
	public static boolean tocar(ServerLevel l, BlockPos pos, int n) {
		if (n < 0 || n > Musicas.TODAS.size())
			return false;
		for (ServerPlayer o : l.players())
			if (o.connection != null && pos.closerToCenterThan(o.position(), OUVEM * 2))
				for (Musicas.Musica m : Musicas.TODAS)
					o.connection.send(new ClientboundStopSoundPacket(m.som().get().location(), SoundSource.RECORDS));
		l.blockEvent(pos, l.getBlockState(pos).getBlock(), AparelhoEntity.MUSICA, n);
		if (n > 0) {
			var som = l.registryAccess().lookupOrThrow(Registries.SOUND_EVENT).wrapAsHolder(Musicas.TODAS.get(n - 1).som().get());
			// Volume 3: o som alcança as ruas em volta das Oficinas.
			for (ServerPlayer o : l.players())
				if (o.connection != null && pos.closerToCenterThan(o.position(), OUVEM))
					o.connection.send(new ClientboundSoundPacket(som, SoundSource.RECORDS, pos.getX() + .5, pos.getY() + 1, pos.getZ() + .5, 3F, 1F, l.getRandom().nextLong()));
		}
		return true;
	}

	// ================================================================ Arquivo das memórias

	private static void memoria(ListTag l, Item icone, String cena, String titulo, String texto) {
		CompoundTag c = new CompoundTag();
		c.putString("icone", BuiltInRegistries.ITEM.getKey(icone).toString());
		c.putString("cena", cena);
		c.putString("titulo", titulo);
		c.putString("texto", texto);
		l.add(c);
	}

	private static String muitos(List<String> v, int max) {
		List<String> f = v.subList(Math.max(0, v.size() - max), v.size());
		String s = f.size() < 2 ? String.join("", f) : String.join(", ", f.subList(0, f.size() - 1)) + " e " + f.getLast();
		return v.size() > max ? s + ", entre outros" : s;
	}

	/** Só mostra o que o jogador viveu de verdade. */
	private static void arquivo(ServerPlayer p, CompoundTag t) {
		ListTag l = new ListTag();
		DadosNarrativa d = DadosNarrativa.de(p);
		memoria(l, Items.LANTERN, "nosso_lar", "Agora", "Situação de hoje: " + Diario.nomeEstado(Estados.get(p)) + ". O arquivo guarda o caminho, e não uma nota.");
		List<String> lugares = new ArrayList<>(), feitas = new ArrayList<>(), amigos = new ArrayList<>();
		for (Lugares.Lugar x : Lugares.TODOS.values())
			if (Lugares.descoberto(p, x.id()))
				lugares.add(x.nome());
		if (!lugares.isEmpty())
			memoria(l, Items.FILLED_MAP, "bosque", lugares.size() == 1 ? "Um lugar conhecido" : lugares.size() + " lugares conhecidos", "Você já esteve em " + muitos(lugares, 4) + ".");
		for (Missoes.Missao m : Missoes.TODAS.values())
			if (Missoes.estado(p, m) == Missoes.CONCLUIDA)
				feitas.add("\"" + m.titulo() + "\"");
		if (!feitas.isEmpty())
			memoria(l, Items.WRITTEN_BOOK, "nosso_lar", feitas.size() == 1 ? "Uma missão cumprida" : feitas.size() + " missões cumpridas", "Entre elas: " + muitos(feitas, 3) + ".");
		List<Long> ids = p.getData(RegistroConvivio.VINCULOS).amigos(10);
		for (long id : ids)
			amigos.add(Pessoa.de(id).nome());
		if (!amigos.isEmpty())
			memoria(l, Items.CORNFLOWER, "terra", amigos.size() == 1 ? "Uma amizade na Terra" : amigos.size() + " amizades na Terra", muitos(amigos, 5) + (amigos.size() == 1 ? " lembra de você." : " lembram de você."));
		int obras = BibliotecaApi.progresso(p).lidas().size(), modulos = BibliotecaApi.progresso(p).modulos().size();
		if (obras + modulos > 0)
			memoria(l, Items.BOOKSHELF, "alvorada", "Estudos", "Obras abertas: " + obras + ". Temas estudados: " + modulos + ".");
		int hist = Historias.concluidas(p);
		if (hist > 0)
			memoria(l, Items.WRITABLE_BOOK, "moradia", "Histórias ouvidas", hist == 1 ? "Uma pessoa confiou a você a própria história até o fim." : hist + " pessoas confiaram a você a própria história até o fim.");
		long horas = Horas.total(p);
		if (horas > 0)
			memoria(l, Items.CLOCK, "postos", horas == 1 ? "1 hora de serviço" : horas + " horas de serviço", "Tempo dado a quem precisava. O que se serviu não se perde.");
		long voo = d.valor("lar_voo_melhor", 0);
		if (voo > 0)
			memoria(l, Items.FEATHER, "bosque", "Primeira volitação", "Você atravessou os anéis de luz sobre o lago em " + voo / 20 + " segundos.");
		List<String> r = d.reflexoes();
		if (!r.isEmpty())
			memoria(l, Items.FEATHER, "alvorada", "Palavras suas", "\"" + r.getLast() + "\"");
		t.put("memorias", l);
	}

}
