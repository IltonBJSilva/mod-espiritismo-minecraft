package net.mcreator.modespiritismominecraft.espiritismo.tecnologia;

import net.minecraft.sounds.SoundEvent;

import net.mcreator.modespiritismominecraft.espiritismo.som.Sons;

import java.util.List;
import java.util.function.Supplier;

/** As músicas do aparelho das Oficinas: todas já são do próprio mod. */
public final class Musicas {
	public record Musica(String nome, String sobre, int segundos, int cor, Supplier<SoundEvent> som) {
	}

	public static final List<Musica> TODAS = List.of(new Musica("Manhã na colônia", "Clara e leve, para começar o serviço", 112, 0xFFE08A, Sons.MUSICA_NOSSO_LAR_DIA),
			new Musica("Campo da Música", "Um coro que se ouve de longe", 125, 0xF2A9C8, Sons.MUSICA_CAMPO_DA_MUSICA), new Musica("Noite serena", "Devagar, para quem vai repousar", 114, 0x9FB4F2, Sons.MUSICA_NOSSO_LAR_NOITE),
			new Musica("Casa de prece", "Recolhida, boa para pensar em alguém", 136, 0xB9E4C9, Sons.MUSICA_CENTRO_ESPIRITA), new Musica("Sala de estudo", "Atenta, para ler e aprender", 133, 0xE3C79B, Sons.MUSICA_CASA_DE_KARDEC),
			new Musica("Mãos que socorrem", "Firme e mansa, das equipes dos Postos", 103, 0x9FE3EE, Sons.MUSICA_POSTO_DE_SOCORRO));

	private Musicas() {
	}
}
