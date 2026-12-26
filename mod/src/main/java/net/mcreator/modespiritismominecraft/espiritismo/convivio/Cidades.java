package net.mcreator.modespiritismominecraft.espiritismo.convivio;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.LongPredicate;

/** Quem mora em cada região e o que se comenta por lá. */
public final class Cidades {
	/** Uma região de {@value #REGIAO} blocos tem {@value #MORADORES} pessoas nas calçadas: dá para reencontrar alguém. */
	public static final int REGIAO = 1024, MORADORES = 140;
	private static final int NOTICIAS = 80, DIAS = 8;
	private static final double ALCANCE = 1400;

	public record Noticia(String texto, int x, int z, int dia) {
		static final Codec<Noticia> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("texto").forGetter(Noticia::texto), Codec.INT.fieldOf("x").forGetter(Noticia::x), Codec.INT.fieldOf("z").forGetter(Noticia::z),
				Codec.INT.fieldOf("dia").forGetter(Noticia::dia)).apply(i, Noticia::new));
	}

	private Cidades() {
	}

	public static int dia(ServerLevel l) {
		return (int) Math.floorDiv(l.getOverworldClockTime(), 24000L); // o relógio anda ao dormir
	}

	private static long id(ServerLevel l, Vec3 onde, int n) {
		return id(l, Mth.floor(onde.x / REGIAO), Mth.floor(onde.z / REGIAO), n);
	}

	static long id(ServerLevel l, int rx, int rz, int n) {
		return Pessoa.mistura(l.getSeed() ^ (long) rx << 32 ^ rz & 0xFFFFFFFFL, n);
	}

	/** Um morador qualquer da região; tenta não repetir quem {@code ocupado} já diz que está na rua. */
	public static Pessoa sortear(ServerLevel l, Vec3 onde, RandomSource r, LongPredicate ocupado) {
		long id = 0;
		for (int i = 0; i < 12; i++) {
			id = id(l, onde, r.nextInt(MORADORES));
			if (!ocupado.test(id) && !Vida.fora(l, id))
				break;
		}
		return Pessoa.de(id);
	}

	/** Esta pessoa mora na região de {@code onde}? */
	public static boolean mora(ServerLevel l, Vec3 onde, long id) {
		for (int n = 0; n < MORADORES; n++)
			if (id(l, onde, n) == id)
				return true;
		return false;
	}

	/** Alguém que {@code p} conhece por ali (sempre a mesma pessoa, na mesma região). */
	public static Pessoa conhecido(ServerLevel l, Vec3 onde, Pessoa p) {
		int n = Pessoa.sorte(p.id(), 20, MORADORES);
		for (int k = 0; k < MORADORES; k++) {
			long o = id(l, onde, (n + k) % MORADORES);
			if (o != p.id() && !Vida.fora(l, o))
				return Pessoa.de(o);
		}
		return Pessoa.de(id(l, onde, n));
	}

	public static void noticiar(ServerLevel l, Vec3 onde, String texto) {
		List<Noticia> v = new ArrayList<>(l.getData(RegistroConvivio.NOTICIAS));
		v.removeIf(n -> n.texto.equals(texto) || Math.abs(dia(l) - n.dia) > DIAS);
		v.add(new Noticia(texto, Mth.floor(onde.x), Mth.floor(onde.z), dia(l)));
		while (v.size() > NOTICIAS)
			v.removeFirst();
		l.setData(RegistroConvivio.NOTICIAS, v);
	}

	/** Tudo o que aconteceu na região nos últimos dias, do mais novo ao mais antigo (jornal e celular). */
	public static List<Noticia> noticias(ServerLevel l, Vec3 onde) {
		List<Noticia> v = new ArrayList<>(l.getData(RegistroConvivio.NOTICIAS));
		v.removeIf(n -> Math.abs(dia(l) - n.dia) > DIAS || Math.hypot(n.x - onde.x, n.z - onde.z) > ALCANCE);
		return v.reversed();
	}

	/** O que se comenta por perto nos últimos dias, menos sobre as pessoas citadas (ninguém fofoca de si). */
	@Nullable
	public static String noticia(ServerLevel l, Vec3 onde, RandomSource r, Pessoa... menos) {
		List<String> v = new ArrayList<>();
		fora: for (Noticia n : l.getData(RegistroConvivio.NOTICIAS)) {
			if (Math.abs(dia(l) - n.dia) > DIAS || Math.hypot(n.x - onde.x, n.z - onde.z) > ALCANCE)
				continue;
			for (Pessoa p : menos)
				if (n.texto.contains(p.nomeCompleto()))
					continue fora;
			v.add(n.texto);
		}
		return v.isEmpty() ? null : v.get(r.nextInt(v.size()));
	}
}
