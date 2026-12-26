package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Opcao;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Dialogo.Quadro;

import java.util.ArrayList;
import java.util.List;

/** Conversa com criança: curta, brincalhona e sem peso. */
final class Criancas {
	private static final String[] FAZ = {"Estou contando formiga. Já são quarenta e onze.", "Estou andando sem pisar na linha. Se pisar, vira jacaré.", "Estou esperando a nuvem que parece um cavalo voltar.", "Nada. Mas é um nada muito legal."},
			CHARADA = {"O que é, o que é: quanto mais se tira, maior fica? ... O buraco!", "O que é, o que é: cai em pé e corre deitada? ... A chuva!", "O que é, o que é: tem coroa, mas não é rei? ... O abacaxi!", "O que é, o que é: tem dentes, mas não morde? ... O pente!"},
			BRINCA = {"Está com você! Rá! Eu corro mais!", "Um, dois, três, estátua! ... Você mexeu o olho!", "Eu sou o motorista e você é o ônibus."},
			POR = {"Por que a lua vem atrás da gente?", "Por que gente grande diz \"já vou\" e não vai?", "Os passarinhos sonham?"};

	private Criancas() {
	}

	static Quadro abrir(ServerPlayer sp, Pessoa p, Vec3 onde, Vinculo v) {
		boolean nova = v.encontros == 0;
		if (v.dia != Cidades.dia(sp.level()))
			v.encontros++;
		v.dia = Cidades.dia(sp.level());
		return menu(sp, p, onde, v, nova ? "Oi! Eu sou " + p.nome() + " e tenho " + p.idade() + " anos. Quase " + (p.idade() + 1) + "." : v.confianca > 20 ? "Você! Eu contei de você lá em casa!" : "Oi de novo!", "", 0);
	}

	private static String um(ServerPlayer sp, String[] v) {
		return v[sp.getRandom().nextInt(v.length)];
	}

	private static Quadro menu(ServerPlayer sp, Pessoa p, Vec3 onde, Vinculo v, String fala, String motivo, int feito) {
		ServerLevel l = sp.level();
		List<Opcao> o = new ArrayList<>();
		if ((feito & 1) == 0)
			o.add(Assuntos.op(Atitude.CURIOSA, "O que você está fazendo?", () -> menu(sp, p, onde, v, um(sp, FAZ), "Confiança +" + v.mudar(2) + ".", feito | 1)));
		if ((feito & 2) == 0)
			o.add(Assuntos.op(Atitude.GENTIL, "Quer brincar um pouco?", () -> {
				Humor.animar(l, p.id());
				return menu(sp, p, onde, v, um(sp, BRINCA), "Brincar também é cuidar. Confiança +" + v.mudar(5) + ".", feito | 2);
			}));
		if ((feito & 4) == 0)
			o.add(Assuntos.op(Atitude.CURIOSA, "Sabe alguma adivinha?", () -> menu(sp, p, onde, v, um(sp, CHARADA), "Confiança +" + v.mudar(2) + ".", feito | 4)));
		if ((feito & 8) == 0)
			o.add(Assuntos.op(Atitude.CURIOSA, "Quem mora com você?", () -> {
				Caderno.de(sp).soube(p.id(), Caderno.FAMILIA);
				Familia f = Familias.de(l, onde, p);
				StringBuilder s = new StringBuilder();
				for (Pessoa x : f.todos())
					if (x.id() != p.id())
						s.append(s.isEmpty() ? "" : ", ").append(f.parentesco(p, x)).append(" ").append(x.nome());
				return menu(sp, p, onde, v, s.isEmpty() ? "Um montão de gente. E um gato que não é nosso." : "Mora " + s + "... e um gato que não é nosso.", "", feito | 8);
			}));
		if ((feito & 16) == 0 && feito != 0)
			o.add(Assuntos.op(Atitude.SILENCIO, "Quer me perguntar alguma coisa?", () -> d(sp, p, onde, v, um(sp, POR), feito | 16)));
		o.add(new Opcao(Atitude.SAIR, "Tchau! Fique perto de casa.", -1, () -> new Quadro("Tchau! Olha, eu sei ir pulando num pé só!", "", v.confianca, List.of())));
		return new Quadro(fala, motivo, v.confianca, o);
	}

	private static Quadro d(ServerPlayer sp, Pessoa p, Vec3 onde, Vinculo v, String pergunta, int feito) {
		return new Quadro(pergunta, "", v.confianca, List.of(
				Assuntos.op(Atitude.SINCERA, "Não sei. Vamos descobrir?", () -> menu(sp, p, onde, v, "Gente grande que não sabe! Gostei de você.", "Confiança +" + v.mudar(4) + ".", feito)),
				Assuntos.op(Atitude.GENTIL, "Boa pergunta! O que você acha?", () -> menu(sp, p, onde, v, "Eu acho que é porque sim. Mas um sim bem grande.", "Confiança +" + v.mudar(4) + ".", feito))));
	}
}
