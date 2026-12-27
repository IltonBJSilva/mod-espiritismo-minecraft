package net.mcreator.modespiritismominecraft.espiritismo.comercio;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.ArrayList;
import java.util.List;

/**
 * O que cada tipo de loja vende e o que ela compra. As dez primeiras são as dos prédios, na ordem das placas ({@code Obra}): não mude a
 * ordem nem os nomes, porque as cidades já construídas guardam as placas escritas.
 * Listas: "item*quantidade=preço", separadas por espaço; "~" no começo é item do mod.
 */
public enum Loja {
	PADARIA("Padaria", "Pão Quentinho", 0xE8B26A, "bread*3=8 ~pao_caseiro*1=5 cookie*6=7 cake*1=18 pumpkin_pie*1=9 honey_bottle*1=8 ~refresco_maca*1=5", "wheat*6=5 egg*6=5 sugar*8=6 cocoa_beans*6=6 pumpkin*2=5"),
	FARMACIA("Farmácia", "do Bairro", 0x8FD8C8, "~kit_higiene*1=12 golden_carrot*2=16 golden_apple*1=60 glass_bottle*4=5 milk_bucket*1=14 sponge*1=40", "honeycomb*4=10 glistering_melon_slice*2=8 brown_mushroom*4=5"),
	PAPELARIA("Papelaria", "Caderno Novo", 0x9FB8F0, "writable_book*1=14 paper*12=8 name_tag*1=30 item_frame*2=8 ink_sac*4=6 feather*4=5 ~marcador_pagina*1=6 ~caderno_psicografia*1=20 spyglass*1=30", "sugar_cane*8=6 glow_ink_sac*2=8"),
	MERCADINHO("Mercadinho", "Boa Compra", 0xF0A868, "apple*4=8 dried_kelp*8=5 cooked_chicken*2=9 mushroom_stew*1=8 torch*16=8 bucket*1=16 chest*1=8 lead*1=12 ~cesta_basica*1=30 map*1=10",
			"carrot*8=6 potato*8=6 beetroot*8=6 melon_slice*12=5 sweet_berries*8=6 cod*4=8 salmon*4=9"),
	SALAO("Salão de", "Cabeleireiro", 0xF2A7C8, "shears*1=12 light_blue_dye*4=6 pink_dye*4=6 yellow_dye*4=6 black_dye*4=6 white_dye*4=6 brown_dye*4=6 player_head*1=25", "bone_meal*8=5"),
	LANCHONETE("Lanchonete", "Bom Dia", 0xF0D06A, "cooked_beef*2=12 baked_potato*4=9 rabbit_stew*1=12 beetroot_soup*1=8 ~refresco_maca*1=5 ~sopa_fraterna*1=8 honey_bottle*1=8", "beef*3=9 porkchop*3=9 chicken*3=7 mutton*3=8 rabbit*2=7"),
	ROUPAS("Loja de Roupas", "Ponto e Linha", 0xC8A0E8, "leather_helmet*1=16 leather_chestplate*1=28 leather_leggings*1=24 leather_boots*1=14 ~agasalho*1=22 white_bed*1=18 white_carpet*6=9 white_banner*1=12", "white_wool*4=8 leather*3=9 string*8=8 rabbit_hide*4=6"),
	SEBO("Sebo", "Página Virada", 0xC8A070, "book*3=10 bookshelf*1=22 lectern*1=20 writable_book*1=12 painting*1=14 music_disc_cat*1=60 clock*1=30 compass*1=26", "amethyst_shard*4=9"),
	FLORICULTURA("Floricultura", "Jardim", 0xF08CA8, "flower_pot*2=6 poppy*4=4 blue_orchid*2=6 allium*2=6 azure_bluet*4=5 sunflower*1=5 rose_bush*1=5 oak_sapling*2=6 cherry_sapling*2=12 flowering_azalea*1=10 moss_block*4=8 ~vaso_flores*1=14",
			"wheat_seeds*16=4 vine*8=5 lily_pad*4=6"),
	FERRAGENS("Ferragens", "e Consertos", 0xA8B4C0, "iron_pickaxe*1=36 iron_axe*1=34 iron_shovel*1=18 lantern*4=14 ladder*8=8 rail*8=12 glass*16=12 bricks*16=16 white_concrete*16=14 ~extintor*1=45 ~luminaria_mesa*1=22 ~filtro_barro*1=26 ~caixa_registradora*1=70 ~hidrante*1=40",
			"iron_ingot*2=9 copper_ingot*6=8 coal*8=9 gold_ingot*1=9 cobblestone*32=5 clay_ball*8=6"),
	/** O prédio da Oficina: conserto e venda de veículos. */
	AUTOMOVEIS("Oficina", "e Automóveis", 0x7FC0E8,
			"~carro_patinete_amarelo*1=90 ~carro_patinete_turquesa*1=90 ~carro_bicicleta_vermelha*1=130 ~carro_bicicleta_verde*1=130 ~carro_bicicleta_azul*1=130 ~carro_hatch_vermelho*1=900 ~carro_hatch_azul*1=900 ~carro_hatch_branco*1=900 ~carro_hatch_verde*1=900 "
					+ "~carro_seda_prata*1=1150 ~carro_seda_preto*1=1150 ~carro_seda_vinho*1=1150 ~carro_taxi*1=1050 ~carro_picape_vermelha*1=1400 ~carro_picape_azul*1=1400 ~carro_suv_grafite*1=1600 ~carro_suv_areia*1=1600 ~carro_moto_vermelha*1=520 ~carro_moto_azul*1=520 ~carro_antigo_creme*1=800 ~carro_antigo_celeste*1=800 ~carro_perua_verde*1=1200 ~carro_perua_prata*1=1200 "
					+ "~carro_van_branca*1=1700 ~carro_van_azul*1=1700 ~carro_caminhao_azul*1=2100 ~carro_caminhao_laranja*1=2100 ~carro_conversivel_vermelho*1=2300 ~carro_conversivel_amarelo*1=2300",
			"redstone*8=8 slime_ball*4=8 quartz*8=9"),
	/** Barraca sem placa: o que a feira tem. */
	FEIRA("Banca", "da Feira", 0xA8D98A, "apple*4=7 glow_berries*6=6 cocoa_beans*4=8 melon_seeds*4=5 pumpkin_seeds*4=5 ~pao_caseiro*1=5 ~flor_gratidao*1=6", "wheat*6=5 carrot*8=6 potato*8=6 beetroot*8=6 egg*6=5 pumpkin*2=5"),
	/** Só saldo, saque e câmbio. */
	BANCO("Caixa", "Eletrônico", 0x7FA8E8, "", ""),
	/** Encomenda pela tela da casa. */
	MOVEIS("Casa Nova", "Móveis", 0xC89868,
			"~sofa*1=60 ~poltrona*1=48 ~cama_casal*1=70 ~berco*1=55 ~mesa_jantar*1=30 ~estante_sala*1=52 ~armario_roupa*1=58 ~criado_mudo*1=28 ~fogao*1=90 ~geladeira*1=110 ~pia_cozinha*1=45 ~chuveiro*1=65 ~televisao*1=140 ~radio_mesa*1=50 ~luminaria_pe*1=32 ~tapete_sala*1=18 ~quadro_parede*1=24 ~vaso_flores*1=14 ~prateleira_loja*1=34 ~vitrine_loja*1=38 ~banca_loja*1=26 ~balcao_loja*1=22 ~caixa_registradora*1=70", "");

	/** Quantas são lojas de prédio, com placa. */
	public static final int DE_PLACA = 10;

	public record Oferta(Identifier item, int quantos, int preco) {
		public Item tipo() {
			return BuiltInRegistries.ITEM.getValue(item);
		}

		public ItemStack pilha() {
			return new ItemStack(tipo(), quantos);
		}
	}

	public final String linha1, linha2;
	public final int cor;
	public final List<Oferta> vende, compra;

	Loja(String linha1, String linha2, int cor, String vende, String compra) {
		this.linha1 = linha1;
		this.linha2 = linha2;
		this.cor = cor;
		this.vende = ler(vende);
		this.compra = ler(compra);
	}

	private static List<Oferta> ler(String s) {
		List<Oferta> l = new ArrayList<>();
		for (String o : s.isEmpty() ? new String[0] : s.split(" ")) {
			int a = o.indexOf('*'), b = o.indexOf('=');
			boolean nosso = o.charAt(0) == '~';
			l.add(new Oferta(Identifier.fromNamespaceAndPath(nosso ? ModEspiritismoMinecraftMod.MODID : "minecraft", o.substring(nosso ? 1 : 0, a)), Integer.parseInt(o.substring(a + 1, b)), Integer.parseInt(o.substring(b + 1))));
		}
		return List.copyOf(l);
	}

	public String nome() {
		return linha1 + " " + linha2;
	}

	/** Quantas vezes por dia cada coisa pode ser comprada. */
	public int estoque(int i) {
		return this == AUTOMOVEIS ? 1 : 4 + (i * 7 + ordinal()) % 5;
	}

	/** A loja cuja placa tem estas linhas, ou null. */
	static Loja daPlaca(String l1, String l2) {
		for (int i = 0; i < DE_PLACA; i++)
			if (values()[i].linha1.equals(l1) && values()[i].linha2.equals(l2))
				return values()[i];
		return null;
	}

	// ================================================================ Preços

	static int sorte(long semente, int dia, int i, int n) {
		long h = semente * 0x9E3779B97F4A7C15L + dia * 0xC2B2AE3D27D4EB4FL + i * 0x165667B19E3779F9L;
		h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
		h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
		return Math.floorMod((int) (h ^ h >>> 31), n);
	}

	/** A coisa em promoção hoje nesta loja (posição na lista). */
	int promocao(long semente, int dia) {
		return vende.isEmpty() ? -1 : sorte(semente, dia, -1, vende.size());
	}

	/** Preço de hoje: varia até 12% para cada lado, cai um quarto na promoção e sobe conforme o estoque diminui. */
	int preco(int i, long semente, int dia, int levados) {
		double f = (0.88 + sorte(semente, dia, i, 25) / 100.0) * (i == promocao(semente, dia) ? 0.75 : 1) * (1 + 0.05 * levados);
		return Math.max(1, (int) Math.round(vende.get(i).preco * f));
	}

	/** Quanto a loja paga hoje: cai 8% a cada lote que a mesma pessoa vende, até 40% do preço. */
	int paga(int i, long semente, int dia, int vendidos) {
		double f = (0.9 + sorte(semente, dia, 1000 + i, 21) / 100.0) * Math.max(0.4, 1 - 0.08 * vendidos);
		return Math.max(1, (int) Math.round(compra.get(i).preco * f));
	}
}
