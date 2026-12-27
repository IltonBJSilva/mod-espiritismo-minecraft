package net.mcreator.modespiritismominecraft.espiritismo.bonus;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.Moralidade;
import net.mcreator.modespiritismominecraft.espiritismo.colonia.AparelhosColonia;
import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Um serviço em andamento: pontos no lugar, o que falta e a conversa aberta. Quem está em cada ponto é desenhado só para o jogador
 * que serve. Vive na memória: quem sai do mundo no meio recomeça depois, sem perder nada.
 */
public abstract class Turno {
	private static final Map<UUID, Turno> ABERTOS = new HashMap<>();
	static final double ALCANCE = 5.5;
	/** Sem nenhum avanço por tanto tempo, o turno se encerra sozinho. */
	private static final int PACIENCIA = 20 * 60 * 10;

	/** Um lugar do serviço. {@code rotulo} diz o que se faz ali; {@code quem} diferente de zero desenha uma pessoa. */
	static final class Ponto {
		final int id;
		Vec3 onde;
		float yaw;
		String rotulo = "", estilo = "tunica", pose = "EM_PE", gesto = "NENHUM";
		long quem;
		boolean ativo, feito, segue;

		private Ponto(int id, Vec3 onde) {
			this.id = id;
			this.onde = onde;
		}

		Ponto pessoa(long quem, String estilo, String pose, float yaw) {
			this.quem = quem | 1;
			this.estilo = estilo;
			this.pose = pose;
			this.yaw = yaw;
			return this;
		}

		Ponto ativo(String rotulo) {
			this.rotulo = rotulo;
			ativo = true;
			return this;
		}
	}

	final ServerPlayer p;
	final BlockPos centro;
	final String edificio;
	final RandomSource r;
	final List<Ponto> pontos = new ArrayList<>();
	String objetivo = "";
	int feitos, total = 1;
	/** Água no copo ou no regador, de 0 a 100; -1 quando não se carrega nada. */
	int carga = -1;
	/** O ponto com quem se conversa agora, ou -1. */
	int conversa = -1;
	int opcoes;
	private long avanco;

	Turno(ServerPlayer p, BlockPos centro, String edificio) {
		this.p = p;
		this.centro = centro;
		this.edificio = edificio;
		this.r = RandomSource.create(p.level().getGameTime() ^ p.getUUID().getLeastSignificantBits());
		avanco = p.level().getGameTime();
	}

	abstract String nome();

	/** O jogador usou um ponto ativo. */
	abstract void usar(Ponto a);

	/** Resposta {@code n} à conversa aberta com {@code a}. */
	void responder(Ponto a, int n) {
	}

	/** A cada tick do jogador. */
	void passo() {
	}

	/** Chegou ao fim pelo caminho certo. */
	abstract void terminar();

	/** Desfaz o que foi mostrado só para o jogador. */
	void limpar() {
	}

	// ================================================================ Montagem

	Ponto ponto(double x, double y, double z) {
		Ponto a = new Ponto(pontos.size(), AparelhosColonia.ponto(centro, edificio, x, y, z));
		pontos.add(a);
		return a;
	}

	float lado(Direction local) {
		return AparelhosColonia.virar(edificio, local).toYRot();
	}

	long alguem() {
		return r.nextLong() | 1;
	}

	/** Abre a conversa de um ponto. {@code modo}: "" (escolher), "onda" ou "notas" (com {@code extra}). */
	void conversar(Ponto a, String modo, String fala, String extra, String... opcoes) {
		conversa = a.id;
		this.opcoes = modo.isEmpty() ? opcoes.length : 1;
		CompoundTag t = new CompoundTag();
		t.putString("titulo", a.rotulo);
		t.putString("modo", modo);
		t.putString("fala", fala);
		t.putString("extra", extra);
		t.putLong("quem", a.quem);
		t.putString("estilo", a.estilo);
		ListTag l = new ListTag();
		for (String s : opcoes)
			l.add(StringTag.valueOf(s));
		t.put("opcoes", l);
		PacotesBonus.enviar(p, PacotesBonus.CONVERSA, t);
	}

	/** A conversa segue com um retorno curto e nenhuma pergunta. */
	void dizer(String s) {
		CompoundTag t = new CompoundTag();
		t.putString("modo", "fim");
		t.putString("fala", s);
		PacotesBonus.enviar(p, PacotesBonus.CONVERSA, t);
	}

	/** Mais uma parte pronta; a última encerra o serviço. */
	void pronto(Ponto a) {
		a.ativo = false;
		a.feito = true;
		feitos++;
		Sons.passe(p);
		if (feitos >= total) {
			ABERTOS.remove(p.getUUID());
			limpar();
			fechar();
			terminar();
		}
	}

	private void fechar() {
		CompoundTag t = new CompoundTag();
		t.putBoolean("fim", true);
		PacotesBonus.enviar(p, PacotesBonus.TURNO, t);
	}

	void mandar() {
		CompoundTag t = new CompoundTag();
		t.putString("nome", nome());
		t.putString("objetivo", objetivo);
		t.putInt("feitos", feitos);
		t.putInt("total", total);
		t.putInt("carga", carga);
		t.putString("cena", this instanceof Tarefas.Concerto c && c.tocando() ? "concerto" : "");
		ListTag l = new ListTag();
		for (Ponto a : pontos) {
			CompoundTag c = new CompoundTag();
			c.putDouble("x", a.onde.x);
			c.putDouble("y", a.onde.y);
			c.putDouble("z", a.onde.z);
			c.putFloat("yaw", a.yaw);
			c.putString("rotulo", a.rotulo);
			c.putLong("quem", a.quem);
			c.putString("estilo", a.estilo);
			c.putString("pose", a.pose);
			c.putString("gesto", a.gesto);
			c.putBoolean("ativo", a.ativo);
			c.putBoolean("feito", a.feito);
			c.putBoolean("segue", a.segue);
			l.add(c);
		}
		t.put("pontos", l);
		PacotesBonus.enviar(p, PacotesBonus.TURNO, t);
	}

	// ================================================================ Entrada

	@Nullable
	public static Turno de(ServerPlayer p) {
		return ABERTOS.get(p.getUUID());
	}

	static void comecar(Turno t) {
		encerrar(t.p, "");
		ABERTOS.put(t.p.getUUID(), t);
		t.mandar();
	}

	static void encerrar(ServerPlayer p, String motivo) {
		Turno t = ABERTOS.remove(p.getUUID());
		if (t == null)
			return;
		t.limpar();
		t.fechar();
		if (!motivo.isEmpty())
			PacotesBonus.cartao(p, t.nome(), motivo);
	}

	static boolean interagir(ServerPlayer p, int id) {
		Turno t = de(p);
		if (t == null || id < 0 || id >= t.pontos.size())
			return false;
		Ponto a = t.pontos.get(id);
		if (!a.ativo || a.onde.distanceTo(p.position()) > ALCANCE)
			return false;
		t.avanco = p.level().getGameTime();
		t.conversa = -1; // o que ficou aberto com outra pessoa se encerra aqui
		t.usar(a);
		if (de(p) == t)
			t.mandar();
		return true;
	}

	static boolean responder(ServerPlayer p, int n) {
		Turno t = de(p);
		if (t == null || t.conversa < 0 || n < 0 || n >= t.opcoes)
			return false;
		Ponto a = t.pontos.get(t.conversa);
		if (a.onde.distanceTo(p.position()) > ALCANCE + 2)
			return false;
		t.conversa = -1;
		t.avanco = p.level().getGameTime();
		t.responder(a, n);
		if (de(p) == t)
			t.mandar();
		return true;
	}

	static void tick(ServerPlayer p) {
		Turno t = de(p);
		if (t == null)
			return;
		if (t.p != p || !p.isAlive()) // renasceu ou trocou de mundo: o corpo é outro
			encerrar(p, "");
		else if (p.level().getGameTime() - t.avanco > PACIENCIA)
			encerrar(p, "O serviço ficou para outra hora. Ninguém se zangou.");
		else
			t.passo();
	}

	/** Gancho do magnetizador: a água ficou pronta. */
	public static void preparouAgua(ServerPlayer p, BlockPos pos) {
		if (de(p) instanceof Tarefas.Aguas t && t.preparou(pos))
			t.mandar();
	}

	/** Conta o serviço na ficha e agradece. */
	void contar(Tarefa f) {
		int b = Bonus.registrar(p, f);
		if (b > 0)
			Moralidade.ganhoRotina(p, 1, f.nome);
		Sons.missaoConcluida(p);
		String s = b == 0 ? "A ajuda valeu, e a ficha de hoje já está completa. Agora cuide de você."
				: "+" + b + " bônus-hora na sua ficha." + (Bonus.cheio(p) ? " Por hoje é o bastante." : Bonus.cansado(p) ? " Você fechou o turno: hora de descansar." : " A equipe agradece.");
		PacotesBonus.cartao(p, f.nome, s);
	}
}
