package net.mcreator.modespiritismominecraft.espiritismo.tecnologia;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** As tecnologias de Nosso Lar. A forma vale para a frente voltada ao norte. */
public enum Aparelho {
	GLOBO("globo_cristal", "Globo de cristal", 11, Shapes.or(Block.box(0, 0, 0, 16, 3, 16), Block.box(3, 3, 3, 13, 10, 13))),
	RECEPTOR("receptor_imagens", "Receptor de imagens", 9, Shapes.or(Block.box(3, 0, 5, 13, 9, 14), Block.box(1, 9, 3, 15, 11.6, 14.4))),
	PAINEL("painel_horas", "Painel das horas", 9, Block.box(1, 0, 5, 15, 24, 13)),
	LEITO("leito_de_luz", "Leito de luz", 10, Shapes.or(Block.box(.6, 0, 0, 15.4, 9, 31), Block.box(.6, 0, 31, 15.4, 13, 32))),
	MAGNETIZADOR("magnetizador_agua", "Magnetizador de águas", 11, Shapes.or(Block.box(1, 0, 1, 15, 1.6, 15), Block.box(5, 1.6, 5, 11, 7, 11), Block.box(1, 7, 1, 15, 10.4, 15))),
	MUSICA("aparelho_musica", "Aparelho de música", 8, Shapes.or(Block.box(1, 0, 4, 15, 10.2, 14), Block.box(1, 10.2, 7.6, 15, 24, 10.4))),
	ARQUIVO("arquivo_memorias", "Arquivo das memórias", 9, Shapes.or(Block.box(2, 0, 4, 14, 10, 14), Block.box(1.4, 10, 3.6, 14.6, 11.8, 14.6))),
	VOLITACAO("marco_volitacao", "Marco da volitação", 12, Shapes.or(Block.box(0, 0, 0, 16, 3, 16), Block.box(5.8, 3, 5.8, 10.2, 12, 10.2)));

	public final String id, nome;
	final int luz;
	final VoxelShape forma;

	Aparelho(String id, String nome, int luz, VoxelShape forma) {
		this.id = id;
		this.nome = nome;
		this.luz = luz;
		this.forma = forma;
	}
}
