package net.mcreator.modespiritismominecraft.espiritismo.mundo;

import com.mojang.serialization.Codec;

import net.minecraft.util.StringRepresentable;

import javax.annotation.Nullable;

/**
 * Os modelos de construção que o tipo {@code construcao_espirita} sabe gerar. O tamanho é o lote inteiro
 * (x = largura, z = profundidade, com a frente/entrada em z = 0), em coordenadas locais da peça.
 */
public enum Modelo implements StringRepresentable {
	CENTRO_PEQUENO("centro_pequeno", 15, 18, 14, null),
	CENTRO_MEDIO("centro_medio", 27, 26, 10, null),
	CENTRO_GRANDE("centro_grande", 41, 40, 10, null),
	CASA_KARDEC("casa_kardec", 21, 21, 19, Estilo.PARIS),
	CASA_CHICO("casa_chico", 27, 22, 13, Estilo.MINEIRO),
	MANSAO_DO_CAMINHO("mansao_do_caminho", 89, 79, 12, Estilo.BAIANO),
	AUDITORIO_HAROLDO("auditorio_haroldo", 33, 36, 14, Estilo.AUDITORIO),
	// ---- locais dos trabalhadores e da comunidade (plantas em PlantasLocais)
	COLEGIO_ALLAN_KARDEC("colegio_allan_kardec", 37, 42, 19, Estilo.COLEGIO),
	CASA_PEDRO_LEOPOLDO("casa_pedro_leopoldo", 29, 34, 13, Estilo.CAIADO),
	CONSULTORIO_DOS_POBRES("consultorio_dos_pobres", 21, 28, 17, Estilo.CARIOCA),
	HORTA_COMUNITARIA("horta_comunitaria", 35, 31, 12, Estilo.RURAL),
	GRUTA_DA_PRECE("gruta_da_prece", 25, 28, 12, Estilo.NATURAL),
	// ---- lotes das cidades procedurais (múltiplos de 16; ruas nas bordas x = 0..2 e z = 0..2 do lote)
	CASA_TERREA("casa_terrea", 16, 16, 12, null, true),
	CASA_SOBRADO("casa_sobrado", 16, 16, 12, null, true),
	CASA_VARANDA("casa_varanda", 16, 16, 12, null, true),
	HORTA("horta", 16, 16, 12, null, true),
	PRACINHA("pracinha", 16, 16, 12, null, true),
	PRACA("praca", 32, 32, 12, null, true),
	CENTRO_BAIRRO("centro_bairro", 16, 16, 12, null, true),
	CENTRO_CIDADE("centro_cidade", 32, 32, 12, null, true),
	ESCOLINHA("escolinha", 16, 16, 12, null, true),
	ESCOLA("escola", 32, 16, 12, null, true),
	POSTO_SAUDE("posto_saude", 16, 16, 12, null, true),
	HOSPITAL("hospital", 32, 16, 12, null, true),
	MERCADO("mercado", 16, 16, 12, null, true),
	BIBLIOTECA("biblioteca", 16, 16, 12, null, true),
	HOSPEDARIA("hospedaria", 16, 16, 12, null, true),
	OFICINA("oficina", 16, 16, 12, null, true),
	CENTRO_COMUNITARIO("centro_comunitario", 16, 16, 12, null, true);

	public static final Codec<Modelo> CODEC = StringRepresentable.fromEnum(Modelo::values);

	public final String id;
	public final int largura, profundidade, altura;
	/** Estilo fixo (locais especiais) ou null para escolher pelo bioma. */
	@Nullable
	public final Estilo estiloFixo;
	/** Lote de cidade (não é estrutura isolada; não tem JSON próprio). */
	public final boolean lote;

	Modelo(String id, int largura, int profundidade, int altura, @Nullable Estilo estiloFixo) {
		this(id, largura, profundidade, altura, estiloFixo, false);
	}

	Modelo(String id, int largura, int profundidade, int altura, @Nullable Estilo estiloFixo, boolean lote) {
		this.lote = lote;
		this.id = id;
		this.largura = largura;
		this.profundidade = profundidade;
		this.altura = altura;
		this.estiloFixo = estiloFixo;
	}

	/** Um dos cinco locais desenhados em {@link PlantasLocais}. */
	public boolean novoLocal() {
		return !lote && ordinal() >= COLEGIO_ALLAN_KARDEC.ordinal();
	}

	@Override
	public String getSerializedName() {
		return id;
	}

	public static Modelo porId(String id) {
		for (Modelo m : values())
			if (m.id.equals(id))
				return m;
		return CENTRO_PEQUENO;
	}
}
