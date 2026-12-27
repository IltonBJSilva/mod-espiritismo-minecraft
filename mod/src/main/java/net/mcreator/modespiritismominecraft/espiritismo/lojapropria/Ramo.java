package net.mcreator.modespiritismominecraft.espiritismo.lojapropria;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.mcreator.modespiritismominecraft.ModEspiritismoMinecraftMod;

import java.util.ArrayList;
import java.util.List;

/**
 * O que cada ramo pode vender: "item*porção=preço justo", separados por espaço; "~" é item do mod. Só o que está aqui entra no estoque,
 * e por isso nenhum artigo religioso, livro espírita, prece ou atendimento pode ir para a prateleira. A ordem é gravada: só acrescente no fim.
 */
public enum Ramo {
	PADARIA("Padaria e café", "bread", 0xE8B26A, "bread*1=3 cookie*2=3 cake*1=18 pumpkin_pie*1=9 honey_bottle*1=8 ~pao_caseiro*1=5 ~refresco_maca*1=5 ~bolo_de_fuba*1=12 ~arroz_de_leite*1=8 ~canjica*1=8 ~rabanada*1=7 baked_potato*2=5"),
	MERCEARIA("Mercearia", "apple", 0xF0A868, "apple*2=4 carrot*4=4 potato*4=4 beetroot*4=4 melon_slice*4=3 sweet_berries*4=4 egg*4=5 sugar*4=4 dried_kelp*4=3 cod*2=5 salmon*2=7 cooked_chicken*1=5 ~cesta_basica*1=30"),
	FLORICULTURA("Floricultura", "poppy", 0xF08CA8, "poppy*2=3 dandelion*2=3 blue_orchid*1=3 allium*1=3 azure_bluet*2=3 sunflower*1=5 rose_bush*1=5 oak_sapling*1=4 cherry_sapling*1=7 flowering_azalea*1=10 flower_pot*1=3 ~vaso_flores*1=14 ~buque_flores*1=12"),
	PAPELARIA("Papelaria", "writable_book", 0x9FB8F0, "paper*4=3 book*1=4 writable_book*1=14 ink_sac*2=4 feather*2=3 name_tag*1=30 item_frame*1=4 map*1=10 compass*1=26 clock*1=30 bookshelf*1=22 spyglass*1=30"),
	ROUPAS("Roupas e tecidos", "leather_chestplate", 0xC8A0E8, "leather_helmet*1=16 leather_chestplate*1=28 leather_leggings*1=24 leather_boots*1=14 ~agasalho*1=22 white_wool*2=5 string*4=5 white_carpet*3=5 white_banner*1=12 white_bed*1=18 leather*1=4"),
	FERRAGENS("Ferragens", "iron_pickaxe", 0xA8B4C0, "torch*8=5 lantern*1=4 ladder*4=5 bricks*8=9 glass*4=4 iron_ingot*1=7 iron_pickaxe*1=36 iron_axe*1=34 iron_shovel*1=18 bucket*1=16 shears*1=12 chest*1=8 ~extintor*1=45"),
	PRESENTES("Casa e presentes", "painting", 0xD8C078, "painting*1=14 flower_pot*1=3 music_disc_cat*1=60 ~quadro_parede*1=24 ~tapete_sala*1=18 ~luminaria_mesa*1=22 ~radio_mesa*1=50 ~criado_mudo*1=28 ~poltrona*1=48 ~mesa_jantar*1=30 ~berco*1=55 ~televisao*1=140");

	/** Um produto: vendido em porções de {@code porcao}, por {@code justo} vinténs cada porção. */
	public record Artigo(Identifier id, int porcao, int justo) {
		public Item item() {
			return BuiltInRegistries.ITEM.getValue(id);
		}

		public ItemStack pilha(int n) {
			return new ItemStack(item(), n);
		}

		/** Quanto o fornecedor cobra por porção. */
		public int custo() {
			return (int) Math.ceil(justo * 0.62);
		}
	}

	public final String nome;
	public final int cor;
	public final List<Artigo> artigos;
	private final String simbolo;

	Ramo(String nome, String simbolo, int cor, String lista) {
		this.nome = nome;
		this.simbolo = simbolo;
		this.cor = cor;
		List<Artigo> l = new ArrayList<>();
		for (String s : lista.split(" ")) {
			int a = s.indexOf('*'), b = s.indexOf('=');
			boolean nosso = s.charAt(0) == '~';
			l.add(new Artigo(Identifier.fromNamespaceAndPath(nosso ? ModEspiritismoMinecraftMod.MODID : "minecraft", s.substring(nosso ? 1 : 0, a)), Integer.parseInt(s.substring(a + 1, b)), Integer.parseInt(s.substring(b + 1))));
		}
		artigos = List.copyOf(l);
	}

	public ItemStack icone() {
		return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(simbolo)));
	}

	public static Ramo de(int i) {
		return values()[Math.clamp(i, 0, values().length - 1)];
	}

	/** O artigo com este id, ou null se o ramo não trabalha com ele. */
	public Artigo artigo(Identifier id) {
		for (Artigo a : artigos)
			if (a.id.equals(id))
				return a;
		return null;
	}

	/** O artigo desta pilha; null se não é do ramo ou se a peça é usada, encantada, tingida, escrita ou renomeada. */
	public Artigo aceita(ItemStack s) {
		if (s.isEmpty())
			return null;
		Artigo a = artigo(BuiltInRegistries.ITEM.getKey(s.getItem()));
		return a != null && ItemStack.isSameItemSameComponents(s, new ItemStack(s.getItem())) ? a : null;
	}
}
