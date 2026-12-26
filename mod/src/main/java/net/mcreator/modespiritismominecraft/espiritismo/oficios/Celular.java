package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import net.mcreator.modespiritismominecraft.espiritismo.comercio.Carteira;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Cidades;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.RegistroConvivio;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Vinculo;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.transito.Transito;

import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/** O celular: cada aplicativo é uma página montada aqui, com o que é verdade naquele momento. */
public final class Celular {
	/** Ponto de entrada para a área de lazer: se definido, o aplicativo Câmera abre a câmera dela. */
	public static Consumer<ServerPlayer> cameraExterna;
	private static final Map<UUID, Long> CONVITE = new java.util.HashMap<>();

	private Celular() {
	}

	static void abrir(ServerPlayer p, String app) {
		if (Servicos.contar(p, RegistroOficios.CELULAR.get()) == 0) {
			p.sendOverlayMessage(Component.literal("Você ainda não tem celular. A agência de empregos, perto da prefeitura, dá um."));
			return;
		}
		ServerLevel l = p.level();
		switch (app) {
			case "contatos" -> contatos(p);
			case "taxi" -> Taxi.pagina(p);
			case "noticias" -> Jornal.pagina(p, Folha.CELULAR, false);
			case "emprego" -> Agencia.pagina(p, Folha.CELULAR);
			case "bairro" -> Projetos.pagina(p, Folha.CELULAR);
			case "emergencia" -> new Folha(Folha.CELULAR, "Emergência", "Ligação sem custo", 0xD0574A).cartao("minecraft:light_blue_dye", "190 Polícia", "Conflito, dano ou insegurança.").botao("Ligar", "emergencia", "", 190)
					.cartao("maleta_socorro", "192 Ambulância", "Alguém ferido ou passando mal.").botao("Ligar", "emergencia", "", 192).cartao("minecraft:water_bucket", "193 Bombeiros", "Fogo, fumaça ou resgate.")
					.botao("Ligar", "emergencia", "", 193).mandar(p);
			case "carteira" -> {
				Folha f = new Folha(Folha.CELULAR, "Carteira", p.getName().getString(), 0xC9A23F).cartao("vintem", Carteira.nome(Carteira.saldo(p)), "Disponível agora");
				if (Carteira.divida(p) > 0)
					f.cartao("minecraft:bricks", "Conserto a pagar", Carteira.nome(Carteira.divida(p)) + ". Metade de cada ganho vai abatendo.");
				f.mandar(p);
			}
			case "identidade" -> {
				Malha.Cidade c = Enderecos.cidade(l, p.position());
				Carreira k = Carreira.de(p);
				int r = c == null ? 0 : OficiosApi.reputacao(p, Enderecos.chave(c));
				Folha f = new Folha(Folha.CELULAR, "Identidade", p.getName().getString(), 0x7C6FC4).cartao(k.profissao() == null ? "prancheta" : Pauta.icone(Tarefa.de(k.profissao()).getFirst()), k.profissao() == null ? "Sem profissão ainda" : k.profissao().nome,
						k.profissao() == null ? "Passe na agência de empregos." : Profissao.NIVEIS[k.nivel(k.profissao())] + " · " + k.pratica(k.profissao()) + " tarefas feitas");
				if (c != null)
					f.cartao("placa_projeto", c.nome(), OficiosApi.fama(r)).barra(r);
				f.cartao("sopa_fraterna", "Voluntariado", k.voluntario == 1 ? "1 ajuda" : k.voluntario + " ajudas").mandar(p);
			}
			case "camera" -> {
				if (cameraExterna != null)
					cameraExterna.accept(p);
				else {
					Folha.fechar(p);
					Canal.mandar(p, "camera", new net.minecraft.nbt.CompoundTag());
				}
			}
			default -> new Folha(Folha.APLICATIVOS, "", Carteira.nome(Carteira.saldo(p)), 0x3E5C9A).cartao("minecraft:filled_map", "Mapa", "").botao("", "mapa", "", 0).cartao("minecraft:player_head", "Contatos", "").botao("", "celular", "contatos", 0)
					.cartao("chave_taxi", "Táxi", "").botao("", "celular", "taxi", 0).cartao("vintem", "Carteira", "").botao("", "celular", "carteira", 0).cartao("jornal", "Notícias", "").botao("", "celular", "noticias", 0)
					.cartao("prancheta", "Emprego", "").botao("", "celular", "emprego", 0).cartao("placa_projeto", "Bairro", "").botao("", "celular", "bairro", 0).cartao("minecraft:name_tag", "Identidade", "")
					.botao("", "celular", "identidade", 0).cartao("camera_reportagem", "Câmera", "").botao("", "celular", "camera", 0).cartao("maleta_socorro", "Emergência", "").botao("", "celular", "emergencia", 0).mandar(p);
		}
	}

	private static void contatos(ServerPlayer p) {
		ServerLevel l = p.level();
		Vinculo.Todos v = p.getData(RegistroConvivio.VINCULOS);
		Folha f = new Folha(Folha.CELULAR, "Contatos", "Gente que você conhece nesta cidade", 0x4E9A7A);
		int n = 0;
		for (long id : v.amigos(1))
			if (Cidades.mora(l, p.position(), id) && n++ < 20) {
				Pessoa q = Pessoa.de(id);
				f.cartao("minecraft:player_head", q.nomeCompleto(), q.trabalho()).barra(Math.min(100, v.de(id).confianca() * 100 / Vinculo.TETO)).botao("Ligar", "ligar", String.valueOf(id), 0).botao("Chamar aqui", "chamar", String.valueOf(id), 0);
			}
		if (n == 0)
			f.texto("Ninguém ainda. Converse com as pessoas na rua: quem gosta da conversa aparece aqui.");
		f.mandar(p);
	}

	/** Ligar: uma palavra amiga por dia aproxima. Chamar: a pessoa vem a pé, se conhece você o bastante. */
	static void ligar(ServerPlayer p, String qual, boolean vir) {
		long id;
		try {
			id = Long.parseLong(qual);
		} catch (NumberFormatException e) {
			return;
		}
		ServerLevel l = p.level();
		Vinculo v = p.getData(RegistroConvivio.VINCULOS).de(id);
		if (Servicos.contar(p, RegistroOficios.CELULAR.get()) == 0 || v.confianca() < 1 || !Cidades.mora(l, p.position(), id))
			return;
		Pessoa q = Pessoa.de(id);
		if (vir) {
			long agora = l.getGameTime();
			String r = v.confianca() < 25 ? "Hoje não vai dar, mas agradeço o convite." : agora < CONVITE.getOrDefault(p.getUUID(), 0L) ? "Já tem gente a caminho, não tem?" : Transito.trazer(p, q) == null ? "Estou longe daí agora. Fica para outra hora?" : "Estou indo! Me espera aí.";
			if (r.startsWith("Estou indo"))
				CONVITE.put(p.getUUID(), agora + 1200);
			Canal.cartao(p, "celular", q.nome(), "“" + r + "”");
			Folha.fechar(p);
			return;
		}
		Carreira c = Carreira.de(p);
		int hoje = Cidades.dia(l);
		boolean nova = c.dias.getOrDefault("ligou:" + id, -1) != hoje;
		if (nova) {
			c.dias.entrySet().removeIf(e -> e.getKey().startsWith("ligou:") && e.getValue() != hoje);
			c.dias.put("ligou:" + id, hoje);
			Carreira.salvar(p);
			v.aproximar(2);
			p.setData(RegistroConvivio.VINCULOS, p.getData(RegistroConvivio.VINCULOS));
		}
		String fofoca = Cidades.noticia(l, p.position(), p.getRandom(), q);
		Canal.cartao(p, "celular", q.nome(), nova ? fofoca == null ? "“Que bom ouvir sua voz! Por aqui, tudo em paz.”" : "“Ficou sabendo? " + fofoca + "”" : "“De novo? Que saudade é essa! Amanhã a gente se fala.”");
	}

	static void irAte(ServerPlayer p, String qual) {
		if (qual.equals("projeto"))
			Projetos.irAte(p);
		Folha.fechar(p);
	}
}
