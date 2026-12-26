package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import java.util.List;
import java.util.function.Supplier;

/** Peças da segunda leva de veículos, do metrô e dos objetos de rua. ARQUIVO GERADO por {@code arte_fonte/veiculos_3d.py}. */
final class VeiculosPecas {
	private VeiculosPecas() {
	}

	/** As quatro camadas (pintura, casco, vidro, luz) do modelo. */
	static List<Supplier<LayerDefinition>> camadas(String modelo) {
		return switch (modelo) {
			case "moto" -> List.of(VeiculosPecas::moto_pintura, VeiculosPecas::moto_casco, VeiculosPecas::moto_vidro, VeiculosPecas::moto_luz);
			case "antigo" -> List.of(VeiculosPecas::antigo_pintura, VeiculosPecas::antigo_casco, VeiculosPecas::antigo_vidro, VeiculosPecas::antigo_luz);
			case "perua" -> List.of(VeiculosPecas::perua_pintura, VeiculosPecas::perua_casco, VeiculosPecas::perua_vidro, VeiculosPecas::perua_luz);
			case "conversivel" -> List.of(VeiculosPecas::conversivel_pintura, VeiculosPecas::conversivel_casco, VeiculosPecas::conversivel_vidro, VeiculosPecas::conversivel_luz);
			case "van" -> List.of(VeiculosPecas::van_pintura, VeiculosPecas::van_casco, VeiculosPecas::van_vidro, VeiculosPecas::van_luz);
			case "caminhao" -> List.of(VeiculosPecas::caminhao_pintura, VeiculosPecas::caminhao_casco, VeiculosPecas::caminhao_vidro, VeiculosPecas::caminhao_luz);
			case "lixo" -> List.of(VeiculosPecas::lixo_pintura, VeiculosPecas::lixo_casco, VeiculosPecas::lixo_vidro, VeiculosPecas::lixo_luz);
			case "escolar" -> List.of(VeiculosPecas::escolar_pintura, VeiculosPecas::escolar_casco, VeiculosPecas::escolar_vidro, VeiculosPecas::escolar_luz);
			case "rodoviario" -> List.of(VeiculosPecas::rodoviario_pintura, VeiculosPecas::rodoviario_casco, VeiculosPecas::rodoviario_vidro, VeiculosPecas::rodoviario_luz);
			case "metro_ponta" -> List.of(VeiculosPecas::metro_ponta_pintura, VeiculosPecas::metro_ponta_casco, VeiculosPecas::metro_ponta_vidro, VeiculosPecas::metro_ponta_luz);
			case "metro_meio" -> List.of(VeiculosPecas::metro_meio_pintura, VeiculosPecas::metro_meio_casco, VeiculosPecas::metro_meio_vidro, VeiculosPecas::metro_meio_luz);
			case "rua_cone" -> List.of(VeiculosPecas::rua_cone_pintura, VeiculosPecas::rua_cone_casco, VeiculosPecas::rua_cone_vidro, VeiculosPecas::rua_cone_luz);
			case "rua_barreira" -> List.of(VeiculosPecas::rua_barreira_pintura, VeiculosPecas::rua_barreira_casco, VeiculosPecas::rua_barreira_vidro, VeiculosPecas::rua_barreira_luz);
			case "rua_placa" -> List.of(VeiculosPecas::rua_placa_pintura, VeiculosPecas::rua_placa_casco, VeiculosPecas::rua_placa_vidro, VeiculosPecas::rua_placa_luz);
			case "rua_buraco" -> List.of(VeiculosPecas::rua_buraco_pintura, VeiculosPecas::rua_buraco_casco, VeiculosPecas::rua_buraco_vidro, VeiculosPecas::rua_buraco_luz);
			case "rua_sacos" -> List.of(VeiculosPecas::rua_sacos_pintura, VeiculosPecas::rua_sacos_casco, VeiculosPecas::rua_sacos_vidro, VeiculosPecas::rua_sacos_luz);
			case "rua_poca" -> List.of(VeiculosPecas::rua_poca_pintura, VeiculosPecas::rua_poca_casco, VeiculosPecas::rua_poca_vidro, VeiculosPecas::rua_poca_luz);
			default -> throw new IllegalArgumentException(modelo);
		};
	}

	private static void p(PartDefinition r, String nome, int u, int v, boolean espelho, float... n) {
		CarroModel.p(r, nome, u, v, espelho, n[0], n[1], n[2], n[3], n[4], n[5], n[6], n[7], n[8], n[9], n[10], n[11]);
	}

	private static LayerDefinition moto_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, 0F, 5.5F, -12.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, 0F, 5.5F, 12F);
		p(r, "farol", 56, 22, false, -2.4F, 13.6F, -11.5F, 4.8F, 4.8F, 3.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "tanque", 109, 0, false, -3.2F, 0F, 0F, 6.4F, 5F, 10F, 0F, 11.4F, -7.4F, -0.08F, 0F, 0F);
		p(r, "rabeta", 210, 0, false, -2.4F, 10.6F, 9F, 4.8F, 2F, 9F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "lamaf0", 73, 22, false, -2F, -1F, -1.75F, 4F, 1F, 3.5F, 0F, 11.1833F, -14.8748F, -0.3958F, 0F, 0F);
		p(r, "lamaf1", 88, 22, false, -2F, -1F, -1.75F, 4F, 1F, 3.5F, 0F, 11.5864F, -11.5539F, 0.1542F, 0F, 0F);
		p(r, "lamaf2", 103, 22, false, -2F, -1F, -1.75F, 4F, 1F, 3.5F, 0F, 10.1943F, -8.5122F, 0.7042F, 0F, 0F);
		p(r, "lamat0", 118, 22, false, -2F, -1F, -1.75F, 4F, 1F, 3.5F, 0F, 10.2277F, 8.0518F, -0.6958F, 0F, 0F);
		p(r, "lamat1", 133, 22, false, -2F, -1F, -1.75F, 4F, 1F, 3.5F, 0F, 11.5942F, 11.1051F, -0.1458F, 0F, 0F);
		p(r, "lamat2", 148, 22, false, -2F, -1F, -1.75F, 4F, 1F, 3.5F, 0F, 11.1632F, 14.4225F, 0.4042F, 0F, 0F);
		p(r, "capacete", 27, 0, false, -4.4F, 0F, -4.4F, 8.8F, 8.8F, 8.8F, 0F, 25.4F, 4F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition moto_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, 0F, 5.5F, -12.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, 0F, 5.5F, 12F);
		p(roda0, "r0_face", 0, 0, false, -1.25F, -5.5F, -5.5F, 2.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 94, 0, false, -1.2F, -5.47F, -2.5F, 2.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 94, 0, false, -1.2F, -5.47F, -2.5F, 2.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 94, 0, false, -1.2F, -5.47F, -2.5F, 2.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 94, 0, false, -1.2F, -5.47F, -2.5F, 2.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 0, 0, false, -1.25F, -5.5F, -5.5F, 2.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 94, 0, false, -1.2F, -5.47F, -2.5F, 2.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 94, 0, false, -1.2F, -5.47F, -2.5F, 2.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 94, 0, false, -1.2F, -5.47F, -2.5F, 2.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 94, 0, false, -1.2F, -5.47F, -2.5F, 2.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(r, "garfo-1", 202, 0, false, -0.4F, 0F, -0.4F, 0.8F, 12.5F, 0.8F, -1.9F, 5.5F, -12.5F, 0.4266F, 0F, 0F);
		p(r, "balanca-1", 206, 0, false, -0.5F, 0F, -0.5F, 1F, 10.5F, 1F, -2.1F, 5.5F, 12F, -1.4711F, 0F, 0F);
		p(r, "mola-1", 52, 22, false, -0.45F, 0F, -0.45F, 0.9F, 8.5F, 0.9F, -2.6F, 6F, 12F, -0.5191F, 0F, 0F);
		p(r, "escape-1", 142, 0, false, -4.3F, 4.4F, 2F, 1.8F, 1.8F, 13F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pedal-1", 188, 22, false, -5.8F, 4.4F, 1.4F, 3.2F, 0.7F, 1.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "punho-1", 198, 22, false, -8F, 17.6F, -5.4F, 3.2F, 1.2F, 1.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "retro-1", 223, 22, false, -7.2F, 20.4F, -6.4F, 2.4F, 1.8F, 0.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "haste-1", 186, 22, false, -0.2F, 0F, -0.2F, 0.4F, 3F, 0.4F, -5F, 18.2F, -5F, -0.3672F, 0F, 0F);
		p(r, "garfo1", 202, 0, false, -0.4F, 0F, -0.4F, 0.8F, 12.5F, 0.8F, 1.9F, 5.5F, -12.5F, 0.4266F, 0F, 0F);
		p(r, "balanca1", 206, 0, false, -0.5F, 0F, -0.5F, 1F, 10.5F, 1F, 2.1F, 5.5F, 12F, -1.4711F, 0F, 0F);
		p(r, "mola1", 52, 22, false, -0.45F, 0F, -0.45F, 0.9F, 8.5F, 0.9F, 2.6F, 6F, 12F, -0.5191F, 0F, 0F);
		p(r, "escape1", 142, 0, false, 2.5F, 4.4F, 2F, 1.8F, 1.8F, 13F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pedal1", 188, 22, false, 2.6F, 4.4F, 1.4F, 3.2F, 0.7F, 1.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "punho1", 198, 22, false, 4.8F, 17.6F, -5.4F, 3.2F, 1.2F, 1.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "retro1", 223, 22, false, 4.8F, 20.4F, -6.4F, 2.4F, 1.8F, 0.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "haste1", 186, 22, false, -0.2F, 0F, -0.2F, 0.4F, 3F, 0.4F, 5F, 18.2F, -5F, -0.3672F, 0F, 0F);
		p(r, "guidao", 0, 32, false, -5.4F, 17.8F, -5.2F, 10.8F, 0.8F, 0.8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "farol", 56, 22, false, -2.4F, 13.6F, -11.5F, 4.8F, 4.8F, 3.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 163, 22, false, -2F, 18.4F, -8F, 4F, 1.4F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "quadro", 63, 0, false, -1.2F, 6F, -7F, 2.4F, 2.4F, 13F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "motor", 172, 0, false, -3.4F, 5F, -5F, 6.8F, 6.4F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "tanque", 109, 0, false, -3.2F, 0F, 0F, 6.4F, 5F, 10F, 0F, 11.4F, -7.4F, -0.08F, 0F, 0F);
		p(r, "tampa", 207, 22, false, -1F, 16.6F, -4F, 2F, 0.6F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "selim", 0, 22, false, -3F, 11.6F, 2F, 6F, 2F, 7.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "selimt", 27, 22, false, -2.6F, 12.6F, 9F, 5.2F, 2.2F, 7F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "lanterna", 215, 22, false, -1.6F, 11F, 18F, 3.2F, 1.6F, 0.8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "placa", 175, 22, false, -2.4F, 7F, 18.4F, 4.8F, 3F, 0.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "capacete", 27, 0, false, -4.4F, 0F, -4.4F, 8.8F, 8.8F, 8.8F, 0F, 25.4F, 4F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition moto_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, 0F, 5.5F, -12.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, 0F, 5.5F, 12F);
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition moto_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, 0F, 5.5F, -12.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, 0F, 5.5F, 12F);
		p(r, "farol", 56, 22, false, -2.4F, 13.6F, -11.5F, 4.8F, 4.8F, 3.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 163, 22, false, -2F, 18.4F, -8F, 4F, 1.4F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "lanterna", 215, 22, false, -1.6F, 11F, 18F, 3.2F, 1.6F, 0.8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca0", 229, 22, false, -4.8F, 13.5F, -10.5F, 1.6F, 1.4F, 1.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 229, 22, false, 3.2F, 13.5F, -10.5F, 1.6F, 1.4F, 1.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 229, 22, false, -4.8F, 11F, 17F, 1.6F, 1.4F, 1.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 229, 22, false, 3.2F, 11F, 17F, 1.6F, 1.4F, 1.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition antigo_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -13.6F, 5.5F, -19.5F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 13.6F, 5.5F, -19.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -13.6F, 5.5F, 18.5F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 13.6F, 5.5F, 18.5F);
		p(r, "frente0", 106, 117, false, -10F, -1F, -2.25F, 20F, 1F, 4.5F, 0F, 7F, -30.75F, -1.6952F, 0F, 0F);
		p(r, "frente1", 0, 117, false, -11.25F, -1F, -2.5F, 22.5F, 1F, 5F, 0F, 11F, -29.75F, -1.0122F, 0F, 0F);
		p(r, "frente2", 79, 99, false, -12.5F, -1F, -3.75F, 25F, 1F, 7.5F, 0F, 14.7F, -25.25F, -0.4819F, 0F, 0F);
		p(r, "frente3", 0, 77, false, -13F, -1F, -4.75F, 26F, 1F, 9.5F, 0F, 17.4F, -17.5F, -0.2187F, 0F, 0F);
		p(r, "parabrisa", 153, 48, false, -13F, -1F, -5.75F, 26F, 1F, 11.5F, 0F, 23F, -9.75F, -0.9557F, 0F, 0F);
		p(r, "teto0", 0, 109, false, -12F, -1F, -3.5F, 24F, 1F, 7F, 0F, 28.4F, -3.25F, -0.2414F, 0F, 0F);
		p(r, "teto1", 144, 99, false, -12F, -1F, -4F, 24F, 1F, 8F, 0F, 29.2F, 4F, 0F, 0F, 0F);
		p(r, "teto2", 169, 88, false, -12F, -1F, -4.25F, 24F, 1F, 8.5F, 0F, 28.1F, 12F, 0.2684F, 0F, 0F);
		p(r, "cauda0", 35, 88, false, -12.5F, -1F, -4.25F, 25F, 1F, 8.5F, 0F, 24.25F, 19F, 0.7419F, 0F, 0F);
		p(r, "cauda1", 102, 88, false, -12.5F, -1F, -4.25F, 25F, 1F, 8.5F, 0F, 18.25F, 24.5F, 0.9151F, 0F, 0F);
		p(r, "cauda2", 62, 109, false, -11.5F, -1F, -3.5F, 23F, 1F, 7F, 0F, 12F, 28.5F, 1.1071F, 0F, 0F);
		p(r, "cauda3", 55, 117, false, -10.5F, -1F, -2.25F, 21F, 1F, 4.5F, 0F, 7F, 29.8F, 1.6705F, 0F, 0F);
		p(r, "lado0d", 46, 99, false, -4F, -1F, -4.25F, 8F, 1F, 8.5F, 11.024F, 8.236F, -28.26F, -0.4942F, -0.5021F, -1.3171F);
		p(r, "lado0e", 46, 99, true, -4F, -1F, -4.25F, 8F, 1F, 8.5F, -11.024F, 8.236F, -28.26F, -0.4942F, 0.5021F, 1.3171F);
		p(r, "lado1d", 180, 77, false, -6.25F, -1F, -4.75F, 12.5F, 1F, 9.5F, 12.1215F, 9.8823F, -23.3493F, -0.145F, -0.2069F, -1.5408F);
		p(r, "lado1e", 180, 77, true, -6.25F, -1F, -4.75F, 12.5F, 1F, 9.5F, -12.1215F, 9.8823F, -23.3493F, -0.145F, 0.2069F, 1.5408F);
		p(r, "lado2d", 0, 99, false, -7F, -1F, -4.5F, 14F, 1F, 9F, 12.8026F, 11.0051F, -16.455F, -0.0575F, -0.1134F, -1.5643F);
		p(r, "lado2e", 0, 99, true, -7F, -1F, -4.5F, 14F, 1F, 9F, -12.8026F, 11.0051F, -16.455F, -0.0575F, 0.1134F, 1.5643F);
		p(r, "lado3d", 69, 48, false, -7.25F, -1F, -6.75F, 14.5F, 1F, 13.5F, 13.1F, 11.45F, -6.4996F, -0.0154F, -0.0077F, -1.5707F);
		p(r, "lado3e", 69, 48, true, -7.25F, -1F, -6.75F, 14.5F, 1F, 13.5F, -13.1F, 11.45F, -6.4996F, -0.0154F, 0.0077F, 1.5707F);
		p(r, "lado4d", 0, 64, false, -7.25F, -1F, -6F, 14.5F, 1F, 12F, 13.2F, 11.5F, 6F, 0F, 0F, -1.5708F);
		p(r, "lado4e", 0, 64, true, -7.25F, -1F, -6F, 14.5F, 1F, 12F, -13.2F, 11.5F, 6F, 0F, 0F, 1.5708F);
		p(r, "lado5d", 147, 64, false, -7.25F, -1F, -5.25F, 14.5F, 1F, 10.5F, 12.9F, 11.45F, 16.9995F, 0.0599F, 0.01F, -1.5702F);
		p(r, "lado5e", 147, 64, true, -7.25F, -1F, -5.25F, 14.5F, 1F, 10.5F, -12.9F, 11.45F, 16.9995F, 0.0599F, -0.01F, 1.5702F);
		p(r, "lado6d", 133, 77, false, -6.75F, -1F, -5F, 13.5F, 1F, 10F, 12.161F, 10.5658F, 24.1952F, 0.2103F, 0.3495F, -1.4978F);
		p(r, "lado6e", 133, 77, true, -6.75F, -1F, -5F, 13.5F, 1F, 10F, -12.161F, 10.5658F, 24.1952F, 0.2103F, -0.3495F, 1.4978F);
		p(r, "lado7d", 0, 88, false, -4F, -1F, -4.75F, 8F, 1F, 9.5F, 11.2677F, 8.6969F, 27.8308F, 0.4932F, 0.669F, -1.249F);
		p(r, "lado7e", 0, 88, true, -4F, -1F, -4.75F, 8F, 1F, 9.5F, -11.2677F, 8.6969F, 27.8308F, 0.4932F, -0.669F, 1.249F);
		p(r, "cabinefd", 0, 48, false, -5.5F, -1F, -7.5F, 11F, 1F, 15F, 12.3705F, 23.3174F, -5.959F, -0.031F, -0.0797F, -1.4178F);
		p(r, "cabinefe", 0, 48, true, -5.5F, -1F, -7.5F, 11F, 1F, 15F, -12.3705F, 23.3174F, -5.959F, -0.031F, 0.0797F, 1.4178F);
		p(r, "cabinetd", 72, 0, false, -5.5F, -1F, -11.25F, 11F, 1F, 22.5F, 12.2648F, 23.1943F, 11.7617F, 0.0305F, 0.0619F, -1.4342F);
		p(r, "cabinete", 72, 0, true, -5.5F, -1F, -11.25F, 11F, 1F, 22.5F, -12.2648F, 23.1943F, 11.7617F, 0.0305F, -0.0619F, 1.4342F);
		p(r, "lamafd0", 155, 117, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, 14.1F, 6.8655F, -27.0697F, -1.3923F, 0F, 0F);
		p(r, "lamafe0", 177, 117, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, -14.1F, 6.8655F, -27.0697F, -1.3923F, 0F, 0F);
		p(r, "lamafd1", 199, 117, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, 14.1F, 10.6603F, -25.204F, -0.8354F, 0F, 0F);
		p(r, "lamafe1", 221, 117, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, -14.1F, 10.6603F, -25.204F, -0.8354F, 0F, 0F);
		p(r, "lamafd2", 0, 123, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, 14.1F, 12.8955F, -21.6143F, -0.2785F, 0F, 0F);
		p(r, "lamafe2", 22, 123, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, -14.1F, 12.8955F, -21.6143F, -0.2785F, 0F, 0F);
		p(r, "lamafd3", 44, 123, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, 14.1F, 12.8955F, -17.3857F, 0.2785F, 0F, 0F);
		p(r, "lamafe3", 66, 123, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, -14.1F, 12.8955F, -17.3857F, 0.2785F, 0F, 0F);
		p(r, "lamafd4", 88, 123, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, 14.1F, 10.6603F, -13.796F, 0.8354F, 0F, 0F);
		p(r, "lamafe4", 110, 123, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, -14.1F, 10.6603F, -13.796F, 0.8354F, 0F, 0F);
		p(r, "lamafd5", 132, 123, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, 14.1F, 6.8655F, -11.9303F, 1.3923F, 0F, 0F);
		p(r, "lamafe5", 154, 123, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, -14.1F, 6.8655F, -11.9303F, 1.3923F, 0F, 0F);
		p(r, "lamaf_borda-1", 0, 0, false, -17.5F, 4.5F, -28F, 1F, 9.5F, 17F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "lamaf_borda1", 0, 0, false, 16.5F, 4.5F, -28F, 1F, 9.5F, 17F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "lamatd0", 176, 123, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, 14.1F, 6.8655F, 10.9303F, -1.3923F, 0F, 0F);
		p(r, "lamate0", 198, 123, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, -14.1F, 6.8655F, 10.9303F, -1.3923F, 0F, 0F);
		p(r, "lamatd1", 220, 123, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, 14.1F, 10.6603F, 12.796F, -0.8354F, 0F, 0F);
		p(r, "lamate1", 0, 129, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, -14.1F, 10.6603F, 12.796F, -0.8354F, 0F, 0F);
		p(r, "lamatd2", 22, 129, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, 14.1F, 12.8955F, 16.3857F, -0.2785F, 0F, 0F);
		p(r, "lamate2", 44, 129, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, -14.1F, 12.8955F, 16.3857F, -0.2785F, 0F, 0F);
		p(r, "lamatd3", 66, 129, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, 14.1F, 12.8955F, 20.6143F, 0.2785F, 0F, 0F);
		p(r, "lamate3", 88, 129, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, -14.1F, 12.8955F, 20.6143F, 0.2785F, 0F, 0F);
		p(r, "lamatd4", 110, 129, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, 14.1F, 10.6603F, 24.204F, 0.8354F, 0F, 0F);
		p(r, "lamate4", 132, 129, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, -14.1F, 10.6603F, 24.204F, 0.8354F, 0F, 0F);
		p(r, "lamatd5", 154, 129, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, 14.1F, 6.8655F, 26.0697F, 1.3923F, 0F, 0F);
		p(r, "lamate5", 176, 129, false, -3.25F, -1F, -2.25F, 6.5F, 1F, 4.5F, -14.1F, 6.8655F, 26.0697F, 1.3923F, 0F, 0F);
		p(r, "lamat_borda-1", 36, 0, false, -17.5F, 4.5F, 10F, 1F, 9.5F, 17F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "lamat_borda1", 36, 0, false, 16.5F, 4.5F, 10F, 1F, 9.5F, 17F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 122, 109, false, -12F, 13F, -12.6F, 24F, 5F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition antigo_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -13.6F, 5.5F, -19.5F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 13.6F, 5.5F, -19.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -13.6F, 5.5F, 18.5F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 13.6F, 5.5F, 18.5F);
		p(r, "frente0", 106, 117, false, -10F, -1F, -2.25F, 20F, 1F, 4.5F, 0F, 7F, -30.75F, -1.6952F, 0F, 0F);
		p(r, "frente1", 0, 117, false, -11.25F, -1F, -2.5F, 22.5F, 1F, 5F, 0F, 11F, -29.75F, -1.0122F, 0F, 0F);
		p(r, "frente2", 79, 99, false, -12.5F, -1F, -3.75F, 25F, 1F, 7.5F, 0F, 14.7F, -25.25F, -0.4819F, 0F, 0F);
		p(r, "frente3", 0, 77, false, -13F, -1F, -4.75F, 26F, 1F, 9.5F, 0F, 17.4F, -17.5F, -0.2187F, 0F, 0F);
		p(r, "parabrisa", 153, 48, false, -13F, -1F, -5.75F, 26F, 1F, 11.5F, 0F, 23F, -9.75F, -0.9557F, 0F, 0F);
		p(r, "cauda0", 35, 88, false, -12.5F, -1F, -4.25F, 25F, 1F, 8.5F, 0F, 24.25F, 19F, 0.7419F, 0F, 0F);
		p(r, "cauda1", 102, 88, false, -12.5F, -1F, -4.25F, 25F, 1F, 8.5F, 0F, 18.25F, 24.5F, 0.9151F, 0F, 0F);
		p(r, "cauda2", 62, 109, false, -11.5F, -1F, -3.5F, 23F, 1F, 7F, 0F, 12F, 28.5F, 1.1071F, 0F, 0F);
		p(r, "lado0d", 46, 99, false, -4F, -1F, -4.25F, 8F, 1F, 8.5F, 11.024F, 8.236F, -28.26F, -0.4942F, -0.5021F, -1.3171F);
		p(r, "lado0e", 46, 99, true, -4F, -1F, -4.25F, 8F, 1F, 8.5F, -11.024F, 8.236F, -28.26F, -0.4942F, 0.5021F, 1.3171F);
		p(r, "lado1d", 180, 77, false, -6.25F, -1F, -4.75F, 12.5F, 1F, 9.5F, 12.1215F, 9.8823F, -23.3493F, -0.145F, -0.2069F, -1.5408F);
		p(r, "lado1e", 180, 77, true, -6.25F, -1F, -4.75F, 12.5F, 1F, 9.5F, -12.1215F, 9.8823F, -23.3493F, -0.145F, 0.2069F, 1.5408F);
		p(r, "lado2d", 0, 99, false, -7F, -1F, -4.5F, 14F, 1F, 9F, 12.8026F, 11.0051F, -16.455F, -0.0575F, -0.1134F, -1.5643F);
		p(r, "lado2e", 0, 99, true, -7F, -1F, -4.5F, 14F, 1F, 9F, -12.8026F, 11.0051F, -16.455F, -0.0575F, 0.1134F, 1.5643F);
		p(r, "lado3d", 69, 48, false, -7.25F, -1F, -6.75F, 14.5F, 1F, 13.5F, 13.1F, 11.45F, -6.4996F, -0.0154F, -0.0077F, -1.5707F);
		p(r, "lado3e", 69, 48, true, -7.25F, -1F, -6.75F, 14.5F, 1F, 13.5F, -13.1F, 11.45F, -6.4996F, -0.0154F, 0.0077F, 1.5707F);
		p(r, "lado4d", 0, 64, false, -7.25F, -1F, -6F, 14.5F, 1F, 12F, 13.2F, 11.5F, 6F, 0F, 0F, -1.5708F);
		p(r, "lado4e", 0, 64, true, -7.25F, -1F, -6F, 14.5F, 1F, 12F, -13.2F, 11.5F, 6F, 0F, 0F, 1.5708F);
		p(r, "lado5d", 147, 64, false, -7.25F, -1F, -5.25F, 14.5F, 1F, 10.5F, 12.9F, 11.45F, 16.9995F, 0.0599F, 0.01F, -1.5702F);
		p(r, "lado5e", 147, 64, true, -7.25F, -1F, -5.25F, 14.5F, 1F, 10.5F, -12.9F, 11.45F, 16.9995F, 0.0599F, -0.01F, 1.5702F);
		p(r, "lado6d", 133, 77, false, -6.75F, -1F, -5F, 13.5F, 1F, 10F, 12.161F, 10.5658F, 24.1952F, 0.2103F, 0.3495F, -1.4978F);
		p(r, "lado6e", 133, 77, true, -6.75F, -1F, -5F, 13.5F, 1F, 10F, -12.161F, 10.5658F, 24.1952F, 0.2103F, -0.3495F, 1.4978F);
		p(r, "lado7d", 0, 88, false, -4F, -1F, -4.75F, 8F, 1F, 9.5F, 11.2677F, 8.6969F, 27.8308F, 0.4932F, 0.669F, -1.249F);
		p(r, "lado7e", 0, 88, true, -4F, -1F, -4.75F, 8F, 1F, 9.5F, -11.2677F, 8.6969F, 27.8308F, 0.4932F, -0.669F, 1.249F);
		p(r, "cabinefd", 0, 48, false, -5.5F, -1F, -7.5F, 11F, 1F, 15F, 12.3705F, 23.3174F, -5.959F, -0.031F, -0.0797F, -1.4178F);
		p(r, "cabinefe", 0, 48, true, -5.5F, -1F, -7.5F, 11F, 1F, 15F, -12.3705F, 23.3174F, -5.959F, -0.031F, 0.0797F, 1.4178F);
		p(r, "cabinetd", 72, 0, false, -5.5F, -1F, -11.25F, 11F, 1F, 22.5F, 12.2648F, 23.1943F, 11.7617F, 0.0305F, 0.0619F, -1.4342F);
		p(r, "cabinete", 72, 0, true, -5.5F, -1F, -11.25F, 11F, 1F, 22.5F, -12.2648F, 23.1943F, 11.7617F, 0.0305F, -0.0619F, 1.4342F);
		p(r, "farol-1", 176, 109, false, -16.3F, 10.1F, -28.6F, 5F, 5F, 2.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "lanterna-1", 214, 129, false, -15.5F, 10.4F, 26F, 3F, 4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "estribo-1", 139, 0, false, -16.8F, 4.4F, -12F, 4F, 1F, 23F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "retro-1", 79, 135, false, -16.05F, 19F, -10.4F, 2.5F, 2.5F, 1.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "farol1", 191, 109, false, 11.3F, 10.1F, -28.6F, 5F, 5F, 2.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "lanterna1", 214, 129, false, 12.5F, 10.4F, 26F, 3F, 4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "estribo1", 139, 0, false, 12.8F, 4.4F, -12F, 4F, 1F, 23F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "retro1", 79, 135, false, 13.55F, 19F, -10.4F, 2.5F, 2.5F, 1.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pcf", 0, 135, false, -14F, 5F, -34F, 28F, 2F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pcf-1", 221, 109, false, -6.75F, 4.4F, -34.2F, 1.5F, 4F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pcf1", 221, 109, false, 5.25F, 4.4F, -34.2F, 1.5F, 4F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pct", 0, 135, false, -14F, 5F, 31.6F, 28F, 2F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pct-1", 221, 109, false, -6.75F, 4.4F, 31.4F, 1.5F, 4F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pct1", 221, 109, false, 5.25F, 4.4F, 31.4F, 1.5F, 4F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso0", 68, 27, false, -11F, 3.8F, -28F, 22F, 1F, 18.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso1", 68, 27, false, -11F, 3.8F, -9.5F, 22F, 1F, 18.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso2", 68, 27, false, -11F, 3.8F, 9F, 22F, 1F, 18.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco0", 0, 27, false, -10F, 4.8F, -26.5F, 20F, 7F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco1", 149, 27, false, -10F, 4.8F, 11.5F, 20F, 4F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "mostrador", 70, 135, false, -10F, 14F, -9.8F, 4F, 3.5F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "volante", 206, 109, false, -3.2F, -3.2F, -0.5F, 6.4F, 6.4F, 1F, -6.8F, 16.6F, -7F, -0.45F, 0F, 0F);
		p(r, "assentoe", 101, 64, false, -12.4F, 4.8F, -6F, 12F, 1.8F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe", 125, 48, false, -6F, 0F, 0F, 12F, 13F, 2F, -6.4F, 5.9F, 4F, 0.12F, 0F, 0F);
		p(r, "apoioe", 198, 129, false, -3F, 13F, 0.2F, 6F, 4F, 1.6F, -6.4F, 5.9F, 4F, 0.12F, 0F, 0F);
		p(r, "assentod", 101, 64, false, 0.4F, 4.8F, -6F, 12F, 1.8F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod", 125, 48, false, -6F, 0F, 0F, 12F, 13F, 2F, 6.4F, 5.9F, 4F, 0.12F, 0F, 0F);
		p(r, "apoiod", 198, 129, false, -3F, 13F, 0.2F, 6F, 4F, 1.6F, 6.4F, 5.9F, 4F, 0.12F, 0F, 0F);
		p(r, "bancot", 71, 77, false, -11F, 5F, 11F, 22F, 1.8F, 9F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostot", 53, 64, false, -11F, 0F, 0F, 22F, 11F, 2F, 0F, 6F, 20F, 0.2F, 0F, 0F);
		p(roda0, "r0_face", 193, 0, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 193, 0, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 193, 0, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 193, 0, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 52, 48, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition antigo_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -13.6F, 5.5F, -19.5F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 13.6F, 5.5F, -19.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -13.6F, 5.5F, 18.5F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 13.6F, 5.5F, 18.5F);
		p(r, "parabrisa", 153, 48, false, -13F, -1F, -5.75F, 26F, 1F, 11.5F, 0F, 23F, -9.75F, -0.9557F, 0F, 0F);
		p(r, "cauda0", 35, 88, false, -12.5F, -1F, -4.25F, 25F, 1F, 8.5F, 0F, 24.25F, 19F, 0.7419F, 0F, 0F);
		p(r, "cabinefd", 0, 48, false, -5.5F, -1F, -7.5F, 11F, 1F, 15F, 12.3705F, 23.3174F, -5.959F, -0.031F, -0.0797F, -1.4178F);
		p(r, "cabinefe", 0, 48, true, -5.5F, -1F, -7.5F, 11F, 1F, 15F, -12.3705F, 23.3174F, -5.959F, -0.031F, 0.0797F, 1.4178F);
		p(r, "cabinetd", 72, 0, false, -5.5F, -1F, -11.25F, 11F, 1F, 22.5F, 12.2648F, 23.1943F, 11.7617F, 0.0305F, 0.0619F, -1.4342F);
		p(r, "cabinete", 72, 0, true, -5.5F, -1F, -11.25F, 11F, 1F, 22.5F, -12.2648F, 23.1943F, 11.7617F, 0.0305F, -0.0619F, 1.4342F);
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition antigo_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -13.6F, 5.5F, -19.5F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 13.6F, 5.5F, -19.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -13.6F, 5.5F, 18.5F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 13.6F, 5.5F, 18.5F);
		p(r, "farol-1", 176, 109, false, -16.3F, 10.1F, -28.6F, 5F, 5F, 2.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "lanterna-1", 214, 129, false, -15.5F, 10.4F, 26F, 3F, 4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "farol1", 191, 109, false, 11.3F, 10.1F, -28.6F, 5F, 5F, 2.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "lanterna1", 214, 129, false, 12.5F, 10.4F, 26F, 3F, 4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "mostrador", 70, 135, false, -10F, 14F, -9.8F, 4F, 3.5F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca0", 60, 135, false, -15.6F, 15.4F, -28.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 60, 135, false, 12.4F, 15.4F, -28.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 60, 135, false, -15.6F, 15.4F, 26.2F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 60, 135, false, 12.4F, 15.4F, 26.2F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition perua_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -13.7F, 5.5F, -22.5F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 13.7F, 5.5F, -22.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -13.7F, 5.5F, 23F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 13.7F, 5.5F, 23F);
		p(r, "frente0", 0, 156, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 9.1F, -36F, -1.5708F, 0F, 0F);
		p(r, "capo0", 90, 168, false, -15.25F, -1F, -2.25F, 30.5F, 1F, 4.5F, 0F, 14.6F, -34F, -0.1974F, 0F, 0F);
		p(r, "capo1", 60, 107, false, -15.5F, -1F, -7.75F, 31F, 1F, 15.5F, 0F, 16.2F, -24.5F, -0.1587F, 0F, 0F);
		p(r, "teto", 126, 0, false, -13F, -1F, -17.25F, 26F, 1F, 34.5F, 0F, 28.5F, 10.75F, 0F, 0F, 0F);
		p(r, "luneta", 83, 142, false, -15.25F, -1F, -6F, 30.5F, 1F, 12F, 0F, 23.55F, 31F, 1.0259F, 0F, 0F);
		p(r, "costas0", 176, 168, false, -15.25F, -1F, -1.75F, 30.5F, 1F, 3.5F, 0F, 17.8F, 35.5F, 0.49F, 0F, 0F);
		p(r, "costas", 0, 142, false, -14.25F, -1F, -6.5F, 28.5F, 1F, 13F, 0F, 10.5F, 37F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 43, 168, false, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, 14.5577F, 9.3016F, -33.9838F, -0.445F, -0.0813F, -1.5321F);
		p(r, "quinafe", 43, 168, true, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, -14.5577F, 9.3016F, -33.9838F, -0.445F, 0.0813F, 1.5321F);
		p(r, "paralamad", 0, 107, false, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, 15.5F, 10.1038F, -24.4523F, 0F, -0.0798F, -1.5708F);
		p(r, "paralamae", 0, 107, true, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, -15.5F, 10.1038F, -24.4523F, 0F, 0.0798F, 1.5708F);
		p(r, "portasd", 0, 53, false, -7F, -1F, -14.25F, 14F, 1F, 28.5F, 15.5F, 10.85F, -2.9984F, 0F, -0.0107F, -1.5708F);
		p(r, "portase", 0, 53, true, -7F, -1F, -14.25F, 14F, 1F, 28.5F, -15.5F, 10.85F, -2.9984F, 0F, 0.0107F, 1.5708F);
		p(r, "traseirad", 145, 53, false, -7.5F, -1F, -11.75F, 15F, 1F, 23.5F, 15.5F, 11.15F, 22.502F, 0F, -0.013F, -1.5708F);
		p(r, "traseirae", 145, 53, true, -7.5F, -1F, -11.75F, 15F, 1F, 23.5F, -15.5F, 11.15F, 22.502F, 0F, 0.013F, 1.5708F);
		p(r, "quinatd", 0, 168, false, -7.25F, -1F, -3.5F, 14.5F, 1F, 7F, 14.8867F, 10.9226F, 35.4153F, 0.4196F, 0.2198F, -1.4738F);
		p(r, "quinate", 0, 168, true, -7.25F, -1F, -3.5F, 14.5F, 1F, 7F, -14.8867F, 10.9226F, 35.4153F, 0.4196F, -0.2198F, 1.4738F);
		p(r, "cabined", 0, 0, false, -5.75F, -1F, -25.75F, 11.5F, 1F, 51.5F, 14.25F, 23.2332F, 8.4266F, -0.0033F, -0.0137F, -1.3363F);
		p(r, "cabinee", 0, 0, true, -5.75F, -1F, -25.75F, 11.5F, 1F, 51.5F, -14.25F, 23.2332F, 8.4266F, -0.0033F, 0.0137F, 1.3363F);
		p(r, "retro-1", 244, 168, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, -16.8F, 17.6F, -14F, 0F, 0F, 0F);
		p(r, "retro1", 244, 168, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, 16.8F, 17.6F, -14F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition perua_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -13.7F, 5.5F, -22.5F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 13.7F, 5.5F, -22.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -13.7F, 5.5F, 23F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 13.7F, 5.5F, 23F);
		p(r, "frente0", 0, 156, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 9.1F, -36F, -1.5708F, 0F, 0F);
		p(r, "parabrisa", 153, 107, false, -15.25F, -1F, -7.75F, 30.5F, 1F, 15.5F, 0F, 22.95F, -11.75F, -0.8132F, 0F, 0F);
		p(r, "teto", 126, 0, false, -13F, -1F, -17.25F, 26F, 1F, 34.5F, 0F, 28.5F, 10.75F, 0F, 0F, 0F);
		p(r, "luneta", 83, 142, false, -15.25F, -1F, -6F, 30.5F, 1F, 12F, 0F, 23.55F, 31F, 1.0259F, 0F, 0F);
		p(r, "costas", 0, 142, false, -14.25F, -1F, -6.5F, 28.5F, 1F, 13F, 0F, 10.5F, 37F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 43, 168, false, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, 14.5577F, 9.3016F, -33.9838F, -0.445F, -0.0813F, -1.5321F);
		p(r, "quinafe", 43, 168, true, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, -14.5577F, 9.3016F, -33.9838F, -0.445F, 0.0813F, 1.5321F);
		p(r, "paralamad", 0, 107, false, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, 15.5F, 10.1038F, -24.4523F, 0F, -0.0798F, -1.5708F);
		p(r, "paralamae", 0, 107, true, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, -15.5F, 10.1038F, -24.4523F, 0F, 0.0798F, 1.5708F);
		p(r, "portasd", 0, 53, false, -7F, -1F, -14.25F, 14F, 1F, 28.5F, 15.5F, 10.85F, -2.9984F, 0F, -0.0107F, -1.5708F);
		p(r, "portase", 0, 53, true, -7F, -1F, -14.25F, 14F, 1F, 28.5F, -15.5F, 10.85F, -2.9984F, 0F, 0.0107F, 1.5708F);
		p(r, "traseirad", 145, 53, false, -7.5F, -1F, -11.75F, 15F, 1F, 23.5F, 15.5F, 11.15F, 22.502F, 0F, -0.013F, -1.5708F);
		p(r, "traseirae", 145, 53, true, -7.5F, -1F, -11.75F, 15F, 1F, 23.5F, -15.5F, 11.15F, 22.502F, 0F, 0.013F, 1.5708F);
		p(r, "quinatd", 0, 168, false, -7.25F, -1F, -3.5F, 14.5F, 1F, 7F, 14.8867F, 10.9226F, 35.4153F, 0.4196F, 0.2198F, -1.4738F);
		p(r, "quinate", 0, 168, true, -7.25F, -1F, -3.5F, 14.5F, 1F, 7F, -14.8867F, 10.9226F, 35.4153F, 0.4196F, -0.2198F, 1.4738F);
		p(r, "cabined", 0, 0, false, -5.75F, -1F, -25.75F, 11.5F, 1F, 51.5F, 14.25F, 23.2332F, 8.4266F, -0.0033F, -0.0137F, -1.3363F);
		p(r, "cabinee", 0, 0, true, -5.75F, -1F, -25.75F, 11.5F, 1F, 51.5F, -14.25F, 23.2332F, 8.4266F, -0.0033F, 0.0137F, 1.3363F);
		p(r, "trilho-1", 85, 53, false, -11.5F, 29.3F, -3F, 1F, 0.8F, 29F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "retro-1", 244, 168, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, -16.8F, 17.6F, -14F, 0F, 0F, 0F);
		p(r, "trilho1", 85, 53, false, 10.5F, 29.3F, -3F, 1F, 0.8F, 29F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "retro1", 244, 168, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, 16.8F, 17.6F, -14F, 0F, 0F, 0F);
		p(r, "travessa0", 28, 176, false, -10.5F, 30.1F, -1F, 21F, 0.5F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "travessa1", 28, 176, false, -10.5F, 30.1F, 7F, 21F, 0.5F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "travessa2", 28, 176, false, -10.5F, 30.1F, 15F, 21F, 0.5F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "travessa3", 28, 176, false, -10.5F, 30.1F, 23F, 21F, 0.5F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso0", 0, 83, false, -12F, 3.5F, -34F, 24F, 1F, 23F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso1", 0, 83, false, -12F, 3.5F, -11F, 24F, 1F, 23F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso2", 0, 83, false, -12F, 3.5F, 12F, 24F, 1F, 23F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco0", 94, 83, false, -11.4F, 4.5F, -29.5F, 22.8F, 7.5F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco1", 0, 125, false, -11.4F, 4.5F, 16F, 22.8F, 3F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 150, 156, false, -14F, 12F, -17F, 28F, 5.2F, 4.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "mostrador", 0, 176, false, -11F, 17.2F, -15F, 7F, 1.4F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "volante", 76, 168, false, -3F, -3F, -0.5F, 6F, 6F, 1F, -7.5F, 16F, -10F, -0.45F, 0F, 0F);
		p(r, "assentoe", 168, 142, false, -13.5F, 4.4F, -7F, 12F, 1.8F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe", 149, 125, false, -6F, 0F, 0F, 12F, 13F, 2F, -7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "apoioe", 160, 168, false, -3F, 13F, 0.2F, 6F, 4F, 1.6F, -7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "assentod", 168, 142, false, 1.5F, 4.4F, -7F, 12F, 1.8F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod", 149, 125, false, -6F, 0F, 0F, 12F, 13F, 2F, 7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "apoiod", 160, 168, false, -3F, 13F, 0.2F, 6F, 4F, 1.6F, 7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "bancot", 76, 156, false, -13.5F, 4.4F, 9F, 27F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostot", 91, 125, false, -13.5F, 0F, 0F, 27F, 12.5F, 2F, 0F, 5.5F, 19F, 0.1F, 0F, 0F);
		p(roda0, "r0_face", 168, 83, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 168, 83, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 168, 83, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 168, 83, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 74, 125, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition perua_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -13.7F, 5.5F, -22.5F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 13.7F, 5.5F, -22.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -13.7F, 5.5F, 23F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 13.7F, 5.5F, 23F);
		p(r, "parabrisa", 153, 107, false, -15.25F, -1F, -7.75F, 30.5F, 1F, 15.5F, 0F, 22.95F, -11.75F, -0.8132F, 0F, 0F);
		p(r, "luneta", 83, 142, false, -15.25F, -1F, -6F, 30.5F, 1F, 12F, 0F, 23.55F, 31F, 1.0259F, 0F, 0F);
		p(r, "cabined", 0, 0, false, -5.75F, -1F, -25.75F, 11.5F, 1F, 51.5F, 14.25F, 23.2332F, 8.4266F, -0.0033F, -0.0137F, -1.3363F);
		p(r, "cabinee", 0, 0, true, -5.75F, -1F, -25.75F, 11.5F, 1F, 51.5F, -14.25F, 23.2332F, 8.4266F, -0.0033F, 0.0137F, 1.3363F);
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition perua_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -13.7F, 5.5F, -22.5F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 13.7F, 5.5F, -22.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -13.7F, 5.5F, 23F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 13.7F, 5.5F, 23F);
		p(r, "frente0", 0, 156, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 9.1F, -36F, -1.5708F, 0F, 0F);
		p(r, "costas", 0, 142, false, -14.25F, -1F, -6.5F, 28.5F, 1F, 13F, 0F, 10.5F, 37F, 1.5708F, 0F, 0F);
		p(r, "quinatd", 0, 168, false, -7.25F, -1F, -3.5F, 14.5F, 1F, 7F, 14.8867F, 10.9226F, 35.4153F, 0.4196F, 0.2198F, -1.4738F);
		p(r, "quinate", 0, 168, true, -7.25F, -1F, -3.5F, 14.5F, 1F, 7F, -14.8867F, 10.9226F, 35.4153F, 0.4196F, -0.2198F, 1.4738F);
		p(r, "mostrador", 0, 176, false, -11F, 17.2F, -15F, 7F, 1.4F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca0", 18, 176, false, -15.2F, 14.6F, -37F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 18, 176, false, 12F, 14.6F, -37F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 18, 176, false, -15.2F, 14.6F, 36.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 18, 176, false, 12F, 14.6F, 36.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition conversivel_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -13.9F, 5.5F, -23.5F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 13.9F, 5.5F, -23.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -13.9F, 5.5F, 21.5F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 13.9F, 5.5F, 21.5F);
		p(r, "frente0", 60, 87, false, -13.25F, -1F, -3.75F, 26.5F, 1F, 7.5F, 0F, 7.2F, -37F, -1.5708F, 0F, 0F);
		p(r, "capo0", 0, 99, false, -15F, -1F, -3.25F, 30F, 1F, 6.5F, 0F, 11.7F, -34F, -0.2915F, 0F, 0F);
		p(r, "capo1", 134, 52, false, -16F, -1F, -8.75F, 32F, 1F, 17.5F, 0F, 13.6F, -22.5F, -0.1171F, 0F, 0F);
		p(r, "mala", 78, 0, false, -16F, -1F, -11.75F, 32F, 1F, 23.5F, 0F, 15.3F, 23.5F, 0.0608F, 0F, 0F);
		p(r, "costas", 158, 73, false, -15F, -1F, -5.5F, 30F, 1F, 11F, 0F, 9.1F, 35F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 137, 99, false, -4.5F, -1F, -3.5F, 9F, 1F, 7F, 14.5257F, 7.6079F, -34.4506F, -0.4836F, -0.125F, -1.5054F);
		p(r, "quinafe", 137, 99, true, -4.5F, -1F, -3.5F, 9F, 1F, 7F, -14.5257F, 7.6079F, -34.4506F, -0.4836F, 0.125F, 1.5054F);
		p(r, "paralamad", 74, 52, false, -5.5F, -1F, -9.5F, 11F, 1F, 19F, 15.8F, 8.552F, -22.9665F, 0F, -0.061F, -1.5708F);
		p(r, "paralamae", 74, 52, true, -5.5F, -1F, -9.5F, 11F, 1F, 19F, -15.8F, 8.552F, -22.9665F, 0F, 0.061F, 1.5708F);
		p(r, "portasd", 0, 0, false, -6.25F, -1F, -13.25F, 12.5F, 1F, 26.5F, 15.8F, 9.4503F, -0.9906F, 0F, -0.0269F, -1.5708F);
		p(r, "portase", 0, 0, true, -6.25F, -1F, -13.25F, 12.5F, 1F, 26.5F, -15.8F, 9.4503F, -0.9906F, 0F, 0.0269F, 1.5708F);
		p(r, "traseirad", 94, 28, false, -6.25F, -1F, -10.75F, 12.5F, 1F, 21.5F, 15.8F, 9.5002F, 22.4914F, 0F, 0.0286F, -1.5708F);
		p(r, "traseirae", 94, 28, true, -6.25F, -1F, -10.75F, 12.5F, 1F, 21.5F, -15.8F, 9.5002F, 22.4914F, 0F, -0.0286F, 1.5708F);
		p(r, "quinatd", 24, 107, false, -5.75F, -1F, -1.5F, 11.5F, 1F, 3F, 15.2011F, 9.1501F, 33.9982F, 0.5408F, 0.0367F, -1.5487F);
		p(r, "quinate", 24, 107, true, -5.75F, -1F, -1.5F, 11.5F, 1F, 3F, -15.2011F, 9.1501F, 33.9982F, 0.5408F, -0.0367F, 1.5487F);
		p(r, "retro-1", 53, 107, false, -1.5F, 0F, -1F, 3F, 2.2F, 1.6F, -16.8F, 14.8F, -11F, 0F, 0F, 0F);
		p(r, "retro1", 53, 107, false, -1.5F, 0F, -1F, 3F, 2.2F, 1.6F, 16.8F, 14.8F, -11F, 0F, 0F, 0F);
		p(r, "aerofolio", 183, 99, false, -13F, 17.4F, 30F, 26F, 0.8F, 4.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition conversivel_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -13.9F, 5.5F, -23.5F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 13.9F, 5.5F, -23.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -13.9F, 5.5F, 21.5F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 13.9F, 5.5F, 21.5F);
		p(r, "frente0", 60, 87, false, -13.25F, -1F, -3.75F, 26.5F, 1F, 7.5F, 0F, 7.2F, -37F, -1.5708F, 0F, 0F);
		p(r, "capo0", 0, 99, false, -15F, -1F, -3.25F, 30F, 1F, 6.5F, 0F, 11.7F, -34F, -0.2915F, 0F, 0F);
		p(r, "capo1", 134, 52, false, -16F, -1F, -8.75F, 32F, 1F, 17.5F, 0F, 13.6F, -22.5F, -0.1171F, 0F, 0F);
		p(r, "parabrisa", 0, 73, false, -14.5F, -1F, -6.5F, 29F, 1F, 13F, 0F, 19.3F, -9.75F, -0.8356F, 0F, 0F);
		p(r, "mala", 78, 0, false, -16F, -1F, -11.75F, 32F, 1F, 23.5F, 0F, 15.3F, 23.5F, 0.0608F, 0F, 0F);
		p(r, "costas", 158, 73, false, -15F, -1F, -5.5F, 30F, 1F, 11F, 0F, 9.1F, 35F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 137, 99, false, -4.5F, -1F, -3.5F, 9F, 1F, 7F, 14.5257F, 7.6079F, -34.4506F, -0.4836F, -0.125F, -1.5054F);
		p(r, "quinafe", 137, 99, true, -4.5F, -1F, -3.5F, 9F, 1F, 7F, -14.5257F, 7.6079F, -34.4506F, -0.4836F, 0.125F, 1.5054F);
		p(r, "paralamad", 74, 52, false, -5.5F, -1F, -9.5F, 11F, 1F, 19F, 15.8F, 8.552F, -22.9665F, 0F, -0.061F, -1.5708F);
		p(r, "paralamae", 74, 52, true, -5.5F, -1F, -9.5F, 11F, 1F, 19F, -15.8F, 8.552F, -22.9665F, 0F, 0.061F, 1.5708F);
		p(r, "portasd", 0, 0, false, -6.25F, -1F, -13.25F, 12.5F, 1F, 26.5F, 15.8F, 9.4503F, -0.9906F, 0F, -0.0269F, -1.5708F);
		p(r, "portase", 0, 0, true, -6.25F, -1F, -13.25F, 12.5F, 1F, 26.5F, -15.8F, 9.4503F, -0.9906F, 0F, 0.0269F, 1.5708F);
		p(r, "traseirad", 94, 28, false, -6.25F, -1F, -10.75F, 12.5F, 1F, 21.5F, 15.8F, 9.5002F, 22.4914F, 0F, 0.0286F, -1.5708F);
		p(r, "traseirae", 94, 28, true, -6.25F, -1F, -10.75F, 12.5F, 1F, 21.5F, -15.8F, 9.5002F, 22.4914F, 0F, -0.0286F, 1.5708F);
		p(r, "quinatd", 24, 107, false, -5.75F, -1F, -1.5F, 11.5F, 1F, 3F, 15.2011F, 9.1501F, 33.9982F, 0.5408F, 0.0367F, -1.5487F);
		p(r, "quinate", 24, 107, true, -5.75F, -1F, -1.5F, 11.5F, 1F, 3F, -15.2011F, 9.1501F, 33.9982F, 0.5408F, -0.0367F, 1.5487F);
		p(r, "capota", 73, 99, false, -13.4F, 15F, 8.6F, 26.8F, 2.6F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "fundo", 0, 87, false, -14.4F, 4F, 8F, 28.8F, 11F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "arco-1", 0, 107, false, -11F, 17.4F, 9F, 7F, 4F, 1.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "retro-1", 53, 107, false, -1.5F, 0F, -1F, 3F, 2.2F, 1.6F, -16.8F, 14.8F, -11F, 0F, 0F, 0F);
		p(r, "arco1", 0, 107, false, 4F, 17.4F, 9F, 7F, 4F, 1.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "retro1", 53, 107, false, -1.5F, 0F, -1F, 3F, 2.2F, 1.6F, 16.8F, 14.8F, -11F, 0F, 0F, 0F);
		p(r, "pe_aero-1", 17, 107, false, -9.5F, 14.4F, 31F, 1F, 3F, 2.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe_aero1", 17, 107, false, 8.5F, 14.4F, 31F, 1F, 3F, 2.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso0", 0, 28, false, -12F, 3.2F, -35F, 24F, 1F, 23F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso1", 0, 28, false, -12F, 3.2F, -12F, 24F, 1F, 23F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso2", 0, 28, false, -12F, 3.2F, 11F, 24F, 1F, 23F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco0", 0, 52, false, -11.4F, 4.2F, -30.5F, 22.8F, 6.5F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco1", 0, 52, false, -11.4F, 4.2F, 14.5F, 22.8F, 6.5F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 128, 87, false, -14F, 10F, -14F, 28F, 4.4F, 4.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "volante", 169, 99, false, -3F, -3F, -0.5F, 6F, 6F, 1F, -7.5F, 13.6F, -7F, -0.45F, 0F, 0F);
		p(r, "assentoe", 112, 73, false, -13.5F, 4F, -6F, 12F, 1.8F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe", 84, 73, false, -6F, 0F, 0F, 12F, 12F, 2F, -7.5F, 5F, 4F, 0.16F, 0F, 0F);
		p(r, "assentod", 112, 73, false, 1.5F, 4F, -6F, 12F, 1.8F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod", 84, 73, false, -6F, 0F, 0F, 12F, 12F, 2F, 7.5F, 5F, 4F, 0.16F, 0F, 0F);
		p(roda0, "r0_face", 162, 28, false, -2F, -5.5F, -5.5F, 4F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 162, 28, false, -2F, -5.5F, -5.5F, 4F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 162, 28, false, -2F, -5.5F, -5.5F, 4F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 162, 28, false, -2F, -5.5F, -5.5F, 4F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 233, 52, false, -1.95F, -5.47F, -2.5F, 3.9F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition conversivel_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -13.9F, 5.5F, -23.5F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 13.9F, 5.5F, -23.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -13.9F, 5.5F, 21.5F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 13.9F, 5.5F, 21.5F);
		p(r, "parabrisa", 0, 73, false, -14.5F, -1F, -6.5F, 29F, 1F, 13F, 0F, 19.3F, -9.75F, -0.8356F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition conversivel_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -13.9F, 5.5F, -23.5F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 13.9F, 5.5F, -23.5F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -13.9F, 5.5F, 21.5F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 13.9F, 5.5F, 21.5F);
		p(r, "frente0", 60, 87, false, -13.25F, -1F, -3.75F, 26.5F, 1F, 7.5F, 0F, 7.2F, -37F, -1.5708F, 0F, 0F);
		p(r, "costas", 158, 73, false, -15F, -1F, -5.5F, 30F, 1F, 11F, 0F, 9.1F, 35F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 137, 99, false, -4.5F, -1F, -3.5F, 9F, 1F, 7F, 14.5257F, 7.6079F, -34.4506F, -0.4836F, -0.125F, -1.5054F);
		p(r, "quinafe", 137, 99, true, -4.5F, -1F, -3.5F, 9F, 1F, 7F, -14.5257F, 7.6079F, -34.4506F, -0.4836F, 0.125F, 1.5054F);
		p(r, "quinatd", 24, 107, false, -5.75F, -1F, -1.5F, 11.5F, 1F, 3F, 15.2011F, 9.1501F, 33.9982F, 0.5408F, 0.0367F, -1.5487F);
		p(r, "quinate", 24, 107, true, -5.75F, -1F, -1.5F, 11.5F, 1F, 3F, -15.2011F, 9.1501F, 33.9982F, 0.5408F, -0.0367F, 1.5487F);
		p(r, "pisca0", 63, 107, false, -14.6F, 8F, -38F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 63, 107, false, 11.4F, 8F, -38F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 63, 107, false, -14.6F, 8F, 34.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 63, 107, false, 11.4F, 8F, 34.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition van_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -15F, 6F, -29F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 15F, 6F, -29F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -15F, 6F, 27F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 15F, 6F, 27F);
		p(r, "frente0", 0, 91, false, -15.5F, -1F, -6.25F, 31F, 1F, 12.5F, 0F, 10.2F, -43F, -1.5708F, 0F, 0F);
		p(r, "capo", 206, 91, false, -16.75F, -1F, -4.25F, 33.5F, 1F, 8.5F, 0F, 17.45F, -39F, -0.2567F, 0F, 0F);
		p(r, "testa", 290, 91, false, -16.25F, -1F, -4F, 32.5F, 1F, 8F, 0F, 36F, -22.5F, -0.8761F, 0F, 0F);
		p(r, "costas", 0, 0, false, -16.75F, -1F, -17.5F, 33.5F, 1F, 35F, 0F, 21.5F, 43F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 441, 91, false, -6.5F, -1F, -2F, 13F, 1F, 4F, 16.2048F, 10.3006F, -41.9939F, -0.6762F, -0.0608F, -1.5221F);
		p(r, "quinafe", 441, 91, true, -6.5F, -1F, -2F, 13F, 1F, 4F, -16.2048F, 10.3006F, -41.9939F, -0.6762F, 0.0608F, 1.5221F);
		p(r, "lado0d", 371, 91, false, -7.25F, -1F, -4F, 14.5F, 1F, 8F, 17F, 10.8334F, -37.941F, 0F, -0.1407F, -1.5708F);
		p(r, "lado0e", 371, 91, true, -7.25F, -1F, -4F, 14.5F, 1F, 8F, -17F, 10.8334F, -37.941F, 0F, 0.1407F, 1.5708F);
		p(r, "lado1d", 376, 36, false, -11.75F, -1F, -12.75F, 23.5F, 1F, 25.5F, 17F, 16.1239F, -28.2773F, 0F, -0.6273F, -1.5708F);
		p(r, "lado1e", 376, 36, true, -11.75F, -1F, -12.75F, 23.5F, 1F, 25.5F, -17F, 16.1239F, -28.2773F, 0F, 0.6273F, 1.5708F);
		p(r, "lado2d", 0, 67, false, -15.25F, -1F, -11.25F, 30.5F, 1F, 22.5F, 17F, 20.3971F, -21.8382F, 0F, -0.5404F, -1.5708F);
		p(r, "lado2e", 0, 67, true, -15.25F, -1F, -11.25F, 30.5F, 1F, 22.5F, -17F, 20.3971F, -21.8382F, 0F, 0.5404F, 1.5708F);
		p(r, "lado3d", 0, 36, false, -17.5F, -1F, -15F, 35F, 1F, 30F, 17F, 21.5F, -5F, 0F, 0F, -1.5708F);
		p(r, "lado3e", 0, 36, true, -17.5F, -1F, -15F, 35F, 1F, 30F, -17F, 21.5F, -5F, 0F, 0F, 1.5708F);
		p(r, "lado4d", 137, 0, false, -17.5F, -1F, -16.5F, 35F, 1F, 33F, 17F, 21.5F, 26.5F, 0F, 0F, -1.5708F);
		p(r, "lado4e", 137, 0, true, -17.5F, -1F, -16.5F, 35F, 1F, 33F, -17F, 21.5F, 26.5F, 0F, 0F, 1.5708F);
		p(r, "teto0", 130, 36, false, -16.75F, -1F, -15F, 33.5F, 1F, 30F, 0F, 39F, -5F, 0F, 0F, 0F);
		p(r, "teto1", 273, 0, false, -16.75F, -1F, -16.5F, 33.5F, 1F, 33F, 0F, 39F, 26.5F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition van_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -15F, 6F, -29F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 15F, 6F, -29F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -15F, 6F, 27F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 15F, 6F, 27F);
		p(r, "frente0", 0, 91, false, -15.5F, -1F, -6.25F, 31F, 1F, 12.5F, 0F, 10.2F, -43F, -1.5708F, 0F, 0F);
		p(r, "parabrisa", 221, 67, false, -16.75F, -1F, -9F, 33.5F, 1F, 18F, 0F, 25.75F, -30F, -0.967F, 0F, 0F);
		p(r, "costas", 0, 0, false, -16.75F, -1F, -17.5F, 33.5F, 1F, 35F, 0F, 21.5F, 43F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 441, 91, false, -6.5F, -1F, -2F, 13F, 1F, 4F, 16.2048F, 10.3006F, -41.9939F, -0.6762F, -0.0608F, -1.5221F);
		p(r, "quinafe", 441, 91, true, -6.5F, -1F, -2F, 13F, 1F, 4F, -16.2048F, 10.3006F, -41.9939F, -0.6762F, 0.0608F, 1.5221F);
		p(r, "lado0d", 371, 91, false, -7.25F, -1F, -4F, 14.5F, 1F, 8F, 17F, 10.8334F, -37.941F, 0F, -0.1407F, -1.5708F);
		p(r, "lado0e", 371, 91, true, -7.25F, -1F, -4F, 14.5F, 1F, 8F, -17F, 10.8334F, -37.941F, 0F, 0.1407F, 1.5708F);
		p(r, "lado1d", 376, 36, false, -11.75F, -1F, -12.75F, 23.5F, 1F, 25.5F, 17F, 16.1239F, -28.2773F, 0F, -0.6273F, -1.5708F);
		p(r, "lado1e", 376, 36, true, -11.75F, -1F, -12.75F, 23.5F, 1F, 25.5F, -17F, 16.1239F, -28.2773F, 0F, 0.6273F, 1.5708F);
		p(r, "lado2d", 0, 67, false, -15.25F, -1F, -11.25F, 30.5F, 1F, 22.5F, 17F, 20.3971F, -21.8382F, 0F, -0.5404F, -1.5708F);
		p(r, "lado2e", 0, 67, true, -15.25F, -1F, -11.25F, 30.5F, 1F, 22.5F, -17F, 20.3971F, -21.8382F, 0F, 0.5404F, 1.5708F);
		p(r, "lado3d", 0, 36, false, -17.5F, -1F, -15F, 35F, 1F, 30F, 17F, 21.5F, -5F, 0F, 0F, -1.5708F);
		p(r, "lado3e", 0, 36, true, -17.5F, -1F, -15F, 35F, 1F, 30F, -17F, 21.5F, -5F, 0F, 0F, 1.5708F);
		p(r, "lado4d", 137, 0, false, -17.5F, -1F, -16.5F, 35F, 1F, 33F, 17F, 21.5F, 26.5F, 0F, 0F, -1.5708F);
		p(r, "lado4e", 137, 0, true, -17.5F, -1F, -16.5F, 35F, 1F, 33F, -17F, 21.5F, 26.5F, 0F, 0F, 1.5708F);
		p(r, "piso0", 257, 36, false, -16F, 6F, -41F, 32F, 1F, 27.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso1", 257, 36, false, -16F, 6F, -13.5F, 32F, 1F, 27.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso2", 257, 36, false, -16F, 6F, 14F, 32F, 1F, 27.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco0", 138, 67, false, -12.6F, 6.5F, -37F, 25.2F, 6F, 16F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco1", 324, 67, false, -12.6F, 6.5F, 19F, 25.2F, 3F, 16F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 87, 91, false, -15.6F, 11F, -35F, 31.2F, 7F, 7F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "volante", 416, 91, false, -3.2F, -3.2F, -0.5F, 6.4F, 6.4F, 1F, -8F, 19.6F, -26.4F, -0.6F, 0F, 0F);
		p(r, "assento0e", 164, 91, false, -13.5F, 9F, -25F, 11F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto0e", 425, 67, false, -5.5F, 0F, 0F, 11F, 13F, 2F, -8F, 10.2F, -15F, 0.1F, 0F, 0F);
		p(r, "assento0d", 164, 91, false, 2.5F, 9F, -25F, 11F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto0d", 425, 67, false, -5.5F, 0F, 0F, 11F, 13F, 2F, 8F, 10.2F, -15F, 0.1F, 0F, 0F);
		p(r, "assento1e", 164, 91, false, -13.5F, 9F, -6F, 11F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto1e", 425, 67, false, -5.5F, 0F, 0F, 11F, 13F, 2F, -8F, 10.2F, 4F, 0.1F, 0F, 0F);
		p(r, "assento1d", 164, 91, false, 2.5F, 9F, -6F, 11F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto1d", 425, 67, false, -5.5F, 0F, 0F, 11F, 13F, 2F, 8F, 10.2F, 4F, 0.1F, 0F, 0F);
		p(r, "assento2e", 164, 91, false, -13.5F, 9F, 12F, 11F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto2e", 425, 67, false, -5.5F, 0F, 0F, 11F, 13F, 2F, -8F, 10.2F, 22F, 0.1F, 0F, 0F);
		p(r, "assento2d", 164, 91, false, 2.5F, 9F, 12F, 11F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto2d", 425, 67, false, -5.5F, 0F, 0F, 11F, 13F, 2F, 8F, 10.2F, 22F, 0.1F, 0F, 0F);
		p(r, "assento3e", 164, 91, false, -13.5F, 9F, 28F, 11F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto3e", 425, 67, false, -5.5F, 0F, 0F, 11F, 13F, 2F, -8F, 10.2F, 38F, 0.1F, 0F, 0F);
		p(r, "assento3d", 164, 91, false, 2.5F, 9F, 28F, 11F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto3d", 425, 67, false, -5.5F, 0F, 0F, 11F, 13F, 2F, 8F, 10.2F, 38F, 0.1F, 0F, 0F);
		p(r, "retroe", 431, 91, false, -20.1F, 20F, -32F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "retrod", 431, 91, false, 17.1F, 20F, -32F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_face", 106, 67, false, -2F, -6F, -6F, 4F, 12F, 12F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 106, 67, false, -2F, -6F, -6F, 4F, 12F, 12F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 106, 67, false, -2F, -6F, -6F, 4F, 12F, 12F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 106, 67, false, -2F, -6F, -6F, 4F, 12F, 12F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 407, 67, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition van_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -15F, 6F, -29F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 15F, 6F, -29F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -15F, 6F, 27F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 15F, 6F, 27F);
		p(r, "parabrisa", 221, 67, false, -16.75F, -1F, -9F, 33.5F, 1F, 18F, 0F, 25.75F, -30F, -0.967F, 0F, 0F);
		p(r, "costas", 0, 0, false, -16.75F, -1F, -17.5F, 33.5F, 1F, 35F, 0F, 21.5F, 43F, 1.5708F, 0F, 0F);
		p(r, "lado1d", 376, 36, false, -11.75F, -1F, -12.75F, 23.5F, 1F, 25.5F, 17F, 16.1239F, -28.2773F, 0F, -0.6273F, -1.5708F);
		p(r, "lado1e", 376, 36, true, -11.75F, -1F, -12.75F, 23.5F, 1F, 25.5F, -17F, 16.1239F, -28.2773F, 0F, 0.6273F, 1.5708F);
		p(r, "lado2d", 0, 67, false, -15.25F, -1F, -11.25F, 30.5F, 1F, 22.5F, 17F, 20.3971F, -21.8382F, 0F, -0.5404F, -1.5708F);
		p(r, "lado2e", 0, 67, true, -15.25F, -1F, -11.25F, 30.5F, 1F, 22.5F, -17F, 20.3971F, -21.8382F, 0F, 0.5404F, 1.5708F);
		p(r, "lado3d", 0, 36, false, -17.5F, -1F, -15F, 35F, 1F, 30F, 17F, 21.5F, -5F, 0F, 0F, -1.5708F);
		p(r, "lado3e", 0, 36, true, -17.5F, -1F, -15F, 35F, 1F, 30F, -17F, 21.5F, -5F, 0F, 0F, 1.5708F);
		p(r, "lado4d", 137, 0, false, -17.5F, -1F, -16.5F, 35F, 1F, 33F, 17F, 21.5F, 26.5F, 0F, 0F, -1.5708F);
		p(r, "lado4e", 137, 0, true, -17.5F, -1F, -16.5F, 35F, 1F, 33F, -17F, 21.5F, 26.5F, 0F, 0F, 1.5708F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition van_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -15F, 6F, -29F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 15F, 6F, -29F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -15F, 6F, 27F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 15F, 6F, 27F);
		p(r, "frente0", 0, 91, false, -15.5F, -1F, -6.25F, 31F, 1F, 12.5F, 0F, 10.2F, -43F, -1.5708F, 0F, 0F);
		p(r, "costas", 0, 0, false, -16.75F, -1F, -17.5F, 33.5F, 1F, 35F, 0F, 21.5F, 43F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 441, 91, false, -6.5F, -1F, -2F, 13F, 1F, 4F, 16.2048F, 10.3006F, -41.9939F, -0.6762F, -0.0608F, -1.5221F);
		p(r, "quinafe", 441, 91, true, -6.5F, -1F, -2F, 13F, 1F, 4F, -16.2048F, 10.3006F, -41.9939F, -0.6762F, 0.0608F, 1.5221F);
		p(r, "pisca0", 475, 91, false, -16.8F, 16F, -44F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 475, 91, false, 13.6F, 16F, -44F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 475, 91, false, -16.8F, 16F, 42.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 475, 91, false, 13.6F, 16F, 42.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition caminhao_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -14.6F, 7F, -47F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 14.6F, 7F, -47F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -14.6F, 7F, 36F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 14.6F, 7F, 36F);
		p(r, "frente0", 282, 179, false, -15.5F, -1F, -9.5F, 31F, 1F, 19F, 0F, 12.5F, -60F, -1.5708F, 0F, 0F);
		p(r, "testa", 241, 205, false, -15.25F, -1F, -3.25F, 30.5F, 1F, 6.5F, 0F, 39.5F, -56.7F, -0.9736F, 0F, 0F);
		p(r, "teto", 172, 179, false, -16F, -1F, -11.5F, 32F, 1F, 23F, 0F, 42F, -43.5F, 0F, 0F, 0F);
		p(r, "fundo", 0, 47, false, -16F, -1F, -19.5F, 32F, 1F, 39F, 0F, 22.5F, -32F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 446, 205, false, -9.5F, -1F, -1.5F, 19F, 1F, 3F, 16.2F, 12.5F, -59F, -0.6747F, 0F, -1.5708F);
		p(r, "quinafe", 446, 205, true, -9.5F, -1F, -1.5F, 19F, 1F, 3F, -16.2F, 12.5F, -59F, -0.6747F, 0F, 1.5708F);
		p(r, "colunad", 408, 205, false, -7.75F, -1F, -1.75F, 15.5F, 1F, 3.5F, 16.1F, 29.5F, -58.4F, -0.7843F, 0.0466F, -1.5242F);
		p(r, "colunae", 408, 205, true, -7.75F, -1F, -1.75F, 15.5F, 1F, 3.5F, -16.1F, 29.5F, -58.4F, -0.7843F, -0.0466F, 1.5242F);
		p(r, "ladod", 313, 149, false, -17F, -1F, -13F, 34F, 1F, 26F, 17F, 20F, -45F, 0F, 0F, -1.5708F);
		p(r, "ladoe", 313, 149, true, -17F, -1F, -13F, 34F, 1F, 26F, -17F, 20F, -45F, 0F, 0F, 1.5708F);
		p(r, "lado_cimad", 110, 179, false, -3F, -1F, -12.5F, 6F, 1F, 25F, 16.04F, 39.5F, -44.48F, -0.0194F, 0.0075F, -1.2042F);
		p(r, "lado_cimae", 110, 179, true, -3F, -1F, -12.5F, 6F, 1F, 25F, -16.04F, 39.5F, -44.48F, -0.0194F, -0.0075F, 1.2042F);
		p(r, "quebra_sol", 341, 205, false, -14.6F, 37F, -62F, 29.2F, 1F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "baud0", 142, 47, false, -21.5F, -1F, -15F, 43F, 1F, 30F, 18.5F, 33.5F, -14F, 0F, 0F, -1.5708F);
		p(r, "baue0", 288, 47, false, -21.5F, -1F, -15F, 43F, 1F, 30F, -18.5F, 33.5F, -14F, 0F, 0F, 1.5708F);
		p(r, "baud1", 0, 87, false, -21.5F, -1F, -15F, 43F, 1F, 30F, 18.5F, 33.5F, 16F, 0F, 0F, -1.5708F);
		p(r, "baue1", 146, 87, false, -21.5F, -1F, -15F, 43F, 1F, 30F, -18.5F, 33.5F, 16F, 0F, 0F, 1.5708F);
		p(r, "baud2", 268, 118, false, -21.5F, -1F, -14.5F, 43F, 1F, 29F, 18.5F, 33.5F, 45.5F, 0F, 0F, -1.5708F);
		p(r, "baue2", 0, 149, false, -21.5F, -1F, -14.5F, 43F, 1F, 29F, -18.5F, 33.5F, 45.5F, 0F, 0F, 1.5708F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition caminhao_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -14.6F, 7F, -47F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 14.6F, 7F, -47F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -14.6F, 7F, 36F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 14.6F, 7F, 36F);
		p(r, "frente0", 282, 179, false, -15.5F, -1F, -9.5F, 31F, 1F, 19F, 0F, 12.5F, -60F, -1.5708F, 0F, 0F);
		p(r, "parabrisa", 0, 205, false, -15.5F, -1F, -7.75F, 31F, 1F, 15.5F, 0F, 29.5F, -59.2F, -1.4645F, 0F, 0F);
		p(r, "quinafd", 446, 205, false, -9.5F, -1F, -1.5F, 19F, 1F, 3F, 16.2F, 12.5F, -59F, -0.6747F, 0F, -1.5708F);
		p(r, "quinafe", 446, 205, true, -9.5F, -1F, -1.5F, 19F, 1F, 3F, -16.2F, 12.5F, -59F, -0.6747F, 0F, 1.5708F);
		p(r, "ladod", 313, 149, false, -17F, -1F, -13F, 34F, 1F, 26F, 17F, 20F, -45F, 0F, 0F, -1.5708F);
		p(r, "ladoe", 313, 149, true, -17F, -1F, -13F, 34F, 1F, 26F, -17F, 20F, -45F, 0F, 0F, 1.5708F);
		p(r, "pisoc", 0, 179, false, -15F, 8F, -58F, 30F, 1F, 25F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 119, 205, false, -15F, 14F, -57.6F, 30F, 7.6F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "volante", 315, 205, false, -3.4F, -3.4F, -0.5F, 6.8F, 6.8F, 1F, -8F, 23F, -50F, -0.8F, 0F, 0F);
		p(r, "assentoe", 189, 205, false, -13.5F, 12F, -45F, 11F, 1.8F, 9F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe", 93, 205, false, -5.5F, 0F, 0F, 11F, 14F, 1.6F, -8F, 13.4F, -36F, 0.06F, 0F, 0F);
		p(r, "assentod", 189, 205, false, 2.5F, 12F, -45F, 11F, 1.8F, 9F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod", 93, 205, false, -5.5F, 0F, 0F, 11F, 14F, 1.6F, 8F, 13.4F, -36F, 0.06F, 0F, 0F);
		p(r, "retroe", 331, 205, false, -20.5F, 24F, -59F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "retrod", 331, 205, false, 17.5F, 24F, -59F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "longarina-1", 0, 0, false, -9.5F, 8F, -34F, 3F, 3F, 44F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "longarinat-1", 0, 0, false, -9.5F, 8F, 14F, 3F, 3F, 44F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "tanque-1", 382, 179, false, -16.5F, 5F, -14F, 7F, 6F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "barro-1", 229, 205, false, -17.1F, 3F, 46F, 5F, 8F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "longarina1", 0, 0, false, 6.5F, 8F, -34F, 3F, 3F, 44F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "longarinat1", 0, 0, false, 6.5F, 8F, 14F, 3F, 3F, 44F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "tanque1", 382, 179, false, 9.5F, 5F, -14F, 7F, 6F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "barro1", 229, 205, false, 12.1F, 3F, 46F, 5F, 8F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_face", 276, 149, false, -2.25F, -7F, -7F, 4.5F, 14F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 276, 149, false, -2.25F, -7F, -7F, 4.5F, 14F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 276, 149, false, -2.25F, -7F, -7F, 4.5F, 14F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 276, 149, false, -2.25F, -7F, -7F, 4.5F, 14F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(r, "baud0", 142, 47, false, -21.5F, -1F, -15F, 43F, 1F, 30F, 18.5F, 33.5F, -14F, 0F, 0F, -1.5708F);
		p(r, "baue0", 288, 47, false, -21.5F, -1F, -15F, 43F, 1F, 30F, -18.5F, 33.5F, -14F, 0F, 0F, 1.5708F);
		p(r, "bauteto0", 292, 87, false, -18.5F, -1F, -15F, 37F, 1F, 30F, 0F, 55F, -14F, 0F, 0F, 0F);
		p(r, "baupiso0", 0, 118, false, -18.5F, 11F, -29F, 37F, 1F, 30F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "baud1", 0, 87, false, -21.5F, -1F, -15F, 43F, 1F, 30F, 18.5F, 33.5F, 16F, 0F, 0F, -1.5708F);
		p(r, "baue1", 146, 87, false, -21.5F, -1F, -15F, 43F, 1F, 30F, -18.5F, 33.5F, 16F, 0F, 0F, 1.5708F);
		p(r, "bauteto1", 134, 118, false, -18.5F, -1F, -15F, 37F, 1F, 30F, 0F, 55F, 16F, 0F, 0F, 0F);
		p(r, "baupiso1", 0, 118, false, -18.5F, 11F, 1F, 37F, 1F, 30F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "baud2", 268, 118, false, -21.5F, -1F, -14.5F, 43F, 1F, 29F, 18.5F, 33.5F, 45.5F, 0F, 0F, -1.5708F);
		p(r, "baue2", 0, 149, false, -21.5F, -1F, -14.5F, 43F, 1F, 29F, -18.5F, 33.5F, 45.5F, 0F, 0F, 1.5708F);
		p(r, "bauteto2", 144, 149, false, -18.5F, -1F, -14.5F, 37F, 1F, 29F, 0F, 55F, 45.5F, 0F, 0F, 0F);
		p(r, "baupiso2", 0, 118, false, -18.5F, 11F, 31F, 37F, 1F, 30F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "bau_frente", 94, 0, false, -18.5F, -1F, -21.5F, 37F, 1F, 43F, 0F, 33.5F, -29F, -1.5708F, 0F, 0F);
		p(r, "bau_porta", 254, 0, false, -18.5F, -1F, -21.5F, 37F, 1F, 43F, 0F, 33.5F, 60F, 1.5708F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition caminhao_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -14.6F, 7F, -47F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 14.6F, 7F, -47F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -14.6F, 7F, 36F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 14.6F, 7F, 36F);
		p(r, "parabrisa", 0, 205, false, -15.5F, -1F, -7.75F, 31F, 1F, 15.5F, 0F, 29.5F, -59.2F, -1.4645F, 0F, 0F);
		p(r, "fundo", 0, 47, false, -16F, -1F, -19.5F, 32F, 1F, 39F, 0F, 22.5F, -32F, 1.5708F, 0F, 0F);
		p(r, "ladod", 313, 149, false, -17F, -1F, -13F, 34F, 1F, 26F, 17F, 20F, -45F, 0F, 0F, -1.5708F);
		p(r, "ladoe", 313, 149, true, -17F, -1F, -13F, 34F, 1F, 26F, -17F, 20F, -45F, 0F, 0F, 1.5708F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition caminhao_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -14.6F, 7F, -47F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 14.6F, 7F, -47F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -14.6F, 7F, 36F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 14.6F, 7F, 36F);
		p(r, "frente0", 282, 179, false, -15.5F, -1F, -9.5F, 31F, 1F, 19F, 0F, 12.5F, -60F, -1.5708F, 0F, 0F);
		p(r, "quinafd", 446, 205, false, -9.5F, -1F, -1.5F, 19F, 1F, 3F, 16.2F, 12.5F, -59F, -0.6747F, 0F, -1.5708F);
		p(r, "quinafe", 446, 205, true, -9.5F, -1F, -1.5F, 19F, 1F, 3F, -16.2F, 12.5F, -59F, -0.6747F, 0F, 1.5708F);
		p(r, "bau_porta", 254, 0, false, -18.5F, -1F, -21.5F, 37F, 1F, 43F, 0F, 33.5F, 60F, 1.5708F, 0F, 0F);
		p(r, "pisca0", 490, 205, false, -17F, 14F, -61F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 490, 205, false, 13.8F, 14F, -61F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 490, 205, false, -17F, 14F, 59.6F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 490, 205, false, 13.8F, 14F, 59.6F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition lixo_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -14.6F, 7F, -45F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 14.6F, 7F, -45F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -14.6F, 7F, 26F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 14.6F, 7F, 26F);
		p(r, "frente0", 180, 133, false, -15.5F, -1F, -9.5F, 31F, 1F, 19F, 0F, 12.5F, -58F, -1.5708F, 0F, 0F);
		p(r, "testa", 234, 171, false, -15.25F, -1F, -3.25F, 30.5F, 1F, 6.5F, 0F, 39.5F, -54.7F, -0.9736F, 0F, 0F);
		p(r, "teto", 386, 107, false, -16F, -1F, -11F, 32F, 1F, 22F, 0F, 42F, -42F, 0F, 0F, 0F);
		p(r, "fundo", 94, 0, false, -16F, -1F, -19.5F, 32F, 1F, 39F, 0F, 22.5F, -31F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 275, 182, false, -9.5F, -1F, -1.5F, 19F, 1F, 3F, 16.2F, 12.5F, -57F, -0.6747F, 0F, -1.5708F);
		p(r, "quinafe", 275, 182, true, -9.5F, -1F, -1.5F, 19F, 1F, 3F, -16.2F, 12.5F, -57F, -0.6747F, 0F, 1.5708F);
		p(r, "colunad", 227, 182, false, -7.75F, -1F, -1.75F, 15.5F, 1F, 3.5F, 16.1F, 29.5F, -56.4F, -0.7843F, 0.0466F, -1.5242F);
		p(r, "colunae", 227, 182, true, -7.75F, -1F, -1.75F, 15.5F, 1F, 3.5F, -16.1F, 29.5F, -56.4F, -0.7843F, -0.0466F, 1.5242F);
		p(r, "ladod", 0, 107, false, -17F, -1F, -12.5F, 34F, 1F, 25F, 17F, 20F, -43.5F, 0F, 0F, -1.5708F);
		p(r, "ladoe", 0, 107, true, -17F, -1F, -12.5F, 34F, 1F, 25F, -17F, 20F, -43.5F, 0F, 0F, 1.5708F);
		p(r, "lado_cimad", 326, 107, false, -3F, -1F, -12F, 6F, 1F, 24F, 16.0396F, 39.5F, -42.9791F, -0.0203F, 0.0078F, -1.204F);
		p(r, "lado_cimae", 326, 107, true, -3F, -1F, -12F, 6F, 1F, 24F, -16.0396F, 39.5F, -42.9791F, -0.0203F, -0.0078F, 1.204F);
		p(r, "quebra_sol", 160, 182, false, -14.6F, 37F, -60F, 29.2F, 1F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "caixad0", 0, 47, false, -17.5F, -1F, -14.5F, 35F, 1F, 29F, 18F, 28.5F, -13.5F, 0F, 0F, -1.5708F);
		p(r, "caixae0", 128, 47, false, -17.5F, -1F, -14.5F, 35F, 1F, 29F, -18F, 28.5F, -13.5F, 0F, 0F, 1.5708F);
		p(r, "ombro0d", 220, 77, false, -3.25F, -1F, -14.5F, 6.5F, 1F, 29F, 15.5F, 48F, -13.5F, 0F, 0F, -0.6747F);
		p(r, "ombro0e", 220, 77, true, -3.25F, -1F, -14.5F, 6.5F, 1F, 29F, -15.5F, 48F, -13.5F, 0F, 0F, 0.6747F);
		p(r, "cteto0", 0, 77, false, -13F, -1F, -14.5F, 26F, 1F, 29F, 0F, 50F, -13.5F, 0F, 0F, 0F);
		p(r, "caixad1", 256, 47, false, -17.5F, -1F, -14.5F, 35F, 1F, 29F, 18F, 28.5F, 15.5F, 0F, 0F, -1.5708F);
		p(r, "caixae1", 384, 47, false, -17.5F, -1F, -14.5F, 35F, 1F, 29F, -18F, 28.5F, 15.5F, 0F, 0F, 1.5708F);
		p(r, "ombro1d", 291, 77, false, -3.25F, -1F, -14.5F, 6.5F, 1F, 29F, 15.5F, 48F, 15.5F, 0F, 0F, -0.6747F);
		p(r, "ombro1e", 291, 77, true, -3.25F, -1F, -14.5F, 6.5F, 1F, 29F, -15.5F, 48F, 15.5F, 0F, 0F, 0.6747F);
		p(r, "cteto1", 110, 77, false, -13F, -1F, -14.5F, 26F, 1F, 29F, 0F, 50F, 15.5F, 0F, 0F, 0F);
		p(r, "caixa_frente", 236, 0, false, -18F, -1F, -17.5F, 36F, 1F, 35F, 0F, 28.5F, -28F, -1.5708F, 0F, 0F);
		p(r, "caixa_frente2", 0, 182, false, -18F, -1F, -2F, 36F, 1F, 4F, 0F, 48F, -28F, -1.5708F, 0F, 0F);
		p(r, "comp0d", 0, 133, false, -18.25F, -1F, -9.75F, 36.5F, 1F, 19.5F, 18F, 26.2707F, 35.7366F, 0F, 0.2111F, -1.5708F);
		p(r, "comp0e", 0, 133, true, -18.25F, -1F, -9.75F, 36.5F, 1F, 19.5F, -18F, 26.2707F, 35.7366F, 0F, -0.2111F, 1.5708F);
		p(r, "comp1d", 118, 107, false, -12.5F, -1F, -12.5F, 25F, 1F, 25F, 18F, 22.5F, 46F, 0F, 0.7854F, -1.5708F);
		p(r, "comp1e", 118, 107, true, -12.5F, -1F, -12.5F, 25F, 1F, 25F, -18F, 22.5F, 46F, 0F, -0.7854F, 1.5708F);
		p(r, "comp_teto", 383, 133, false, -18F, -1F, -8.75F, 36F, 1F, 17.5F, 0F, 43F, 38F, 0.3588F, 0F, 0F);
		p(r, "caixa_tras", 80, 182, false, -18F, -1F, -2F, 36F, 1F, 4F, 0F, 48F, 30F, 1.5708F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition lixo_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -14.6F, 7F, -45F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 14.6F, 7F, -45F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -14.6F, 7F, 26F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 14.6F, 7F, 26F);
		p(r, "frente0", 180, 133, false, -15.5F, -1F, -9.5F, 31F, 1F, 19F, 0F, 12.5F, -58F, -1.5708F, 0F, 0F);
		p(r, "parabrisa", 96, 154, false, -15.5F, -1F, -7.75F, 31F, 1F, 15.5F, 0F, 29.5F, -57.2F, -1.4645F, 0F, 0F);
		p(r, "quinafd", 275, 182, false, -9.5F, -1F, -1.5F, 19F, 1F, 3F, 16.2F, 12.5F, -57F, -0.6747F, 0F, -1.5708F);
		p(r, "quinafe", 275, 182, true, -9.5F, -1F, -1.5F, 19F, 1F, 3F, -16.2F, 12.5F, -57F, -0.6747F, 0F, 1.5708F);
		p(r, "ladod", 0, 107, false, -17F, -1F, -12.5F, 34F, 1F, 25F, 17F, 20F, -43.5F, 0F, 0F, -1.5708F);
		p(r, "ladoe", 0, 107, true, -17F, -1F, -12.5F, 34F, 1F, 25F, -17F, 20F, -43.5F, 0F, 0F, 1.5708F);
		p(r, "pisoc", 218, 107, false, -15F, 8F, -56F, 30F, 1F, 24F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 352, 154, false, -15F, 14F, -55.6F, 30F, 7.6F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "volante", 308, 171, false, -3.4F, -3.4F, -0.5F, 6.8F, 6.8F, 1F, -8F, 23F, -48F, -0.8F, 0F, 0F);
		p(r, "assentoe", 182, 171, false, -13.5F, 12F, -44F, 11F, 1.8F, 9F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe", 256, 154, false, -5.5F, 0F, 0F, 11F, 14F, 1.6F, -8F, 13.4F, -35F, 0.06F, 0F, 0F);
		p(r, "assentod", 182, 171, false, 2.5F, 12F, -44F, 11F, 1.8F, 9F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod", 256, 154, false, -5.5F, 0F, 0F, 11F, 14F, 1.6F, 8F, 13.4F, -35F, 0.06F, 0F, 0F);
		p(r, "retroe", 324, 171, false, -20.5F, 24F, -57F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "retrod", 324, 171, false, 17.5F, 24F, -57F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "longarina-1", 0, 0, false, -9.5F, 8F, -33F, 3F, 3F, 44F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "longarinat-1", 0, 0, false, -9.5F, 8F, 0F, 3F, 3F, 44F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "tanque-1", 280, 133, false, -16.5F, 5F, -13F, 7F, 6F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "barro-1", 222, 171, false, -17.1F, 3F, 36F, 5F, 8F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "longarina1", 0, 0, false, 6.5F, 8F, -33F, 3F, 3F, 44F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "longarinat1", 0, 0, false, 6.5F, 8F, 0F, 3F, 3F, 44F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "tanque1", 280, 133, false, 9.5F, 5F, -13F, 7F, 6F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "barro1", 222, 171, false, 12.1F, 3F, 36F, 5F, 8F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_face", 362, 77, false, -2.25F, -7F, -7F, 4.5F, 14F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 362, 77, false, -2.25F, -7F, -7F, 4.5F, 14F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 362, 77, false, -2.25F, -7F, -7F, 4.5F, 14F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 362, 77, false, -2.25F, -7F, -7F, 4.5F, 14F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 362, 133, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(r, "caixad0", 0, 47, false, -17.5F, -1F, -14.5F, 35F, 1F, 29F, 18F, 28.5F, -13.5F, 0F, 0F, -1.5708F);
		p(r, "caixae0", 128, 47, false, -17.5F, -1F, -14.5F, 35F, 1F, 29F, -18F, 28.5F, -13.5F, 0F, 0F, 1.5708F);
		p(r, "cpiso0", 378, 0, false, -18F, 10F, -28F, 36F, 1F, 29F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "caixad1", 256, 47, false, -17.5F, -1F, -14.5F, 35F, 1F, 29F, 18F, 28.5F, 15.5F, 0F, 0F, -1.5708F);
		p(r, "caixae1", 384, 47, false, -17.5F, -1F, -14.5F, 35F, 1F, 29F, -18F, 28.5F, 15.5F, 0F, 0F, 1.5708F);
		p(r, "cpiso1", 378, 0, false, -18F, 10F, 1F, 36F, 1F, 29F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "comp_costas", 0, 171, false, -18F, -1F, -5F, 36F, 1F, 10F, 0F, 35.5F, 48F, 1.1526F, 0F, 0F);
		p(r, "boca", 112, 133, false, -16.5F, 11F, 38F, 33F, 20F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pa", 189, 154, false, -16F, 0F, 0F, 32F, 14F, 1.5F, 0F, 16F, 41F, 0.5F, 0F, 0F);
		p(r, "cuba", 0, 154, false, -17F, 9F, 38F, 34F, 3F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "beira", 350, 171, false, -18F, 12F, 51F, 36F, 4F, 1.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "sacos", 286, 154, false, -12F, 12F, 40F, 24F, 5F, 9F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "estribo", 92, 171, false, -18F, 5F, 53F, 36F, 1.2F, 9F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "braco-1", 322, 133, false, -14F, 5.4F, 42F, 2F, 2F, 18F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pega-1", 282, 154, false, -16F, 20F, 54.5F, 1F, 14F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pega-120", 265, 182, false, -16F, 20F, 50.5F, 1F, 1F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pega-133", 265, 182, false, -16F, 33F, 50.5F, 1F, 1F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "braco1", 322, 133, false, 12F, 5.4F, 42F, 2F, 2F, 18F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pega1", 282, 154, false, 15F, 20F, 54.5F, 1F, 14F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pega120", 265, 182, false, 15F, 20F, 50.5F, 1F, 1F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pega133", 265, 182, false, 15F, 33F, 50.5F, 1F, 1F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "giro_base", 425, 171, false, -3F, 42F, -47F, 6F, 1F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "sinaleiro", 334, 171, false, -2F, 43F, -46.5F, 4F, 2.6F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition lixo_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -14.6F, 7F, -45F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 14.6F, 7F, -45F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -14.6F, 7F, 26F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 14.6F, 7F, 26F);
		p(r, "parabrisa", 96, 154, false, -15.5F, -1F, -7.75F, 31F, 1F, 15.5F, 0F, 29.5F, -57.2F, -1.4645F, 0F, 0F);
		p(r, "fundo", 94, 0, false, -16F, -1F, -19.5F, 32F, 1F, 39F, 0F, 22.5F, -31F, 1.5708F, 0F, 0F);
		p(r, "ladod", 0, 107, false, -17F, -1F, -12.5F, 34F, 1F, 25F, 17F, 20F, -43.5F, 0F, 0F, -1.5708F);
		p(r, "ladoe", 0, 107, true, -17F, -1F, -12.5F, 34F, 1F, 25F, -17F, 20F, -43.5F, 0F, 0F, 1.5708F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition lixo_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -14.6F, 7F, -45F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 14.6F, 7F, -45F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -14.6F, 7F, 26F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 14.6F, 7F, 26F);
		p(r, "frente0", 180, 133, false, -15.5F, -1F, -9.5F, 31F, 1F, 19F, 0F, 12.5F, -58F, -1.5708F, 0F, 0F);
		p(r, "quinafd", 275, 182, false, -9.5F, -1F, -1.5F, 19F, 1F, 3F, 16.2F, 12.5F, -57F, -0.6747F, 0F, -1.5708F);
		p(r, "quinafe", 275, 182, true, -9.5F, -1F, -1.5F, 19F, 1F, 3F, -16.2F, 12.5F, -57F, -0.6747F, 0F, 1.5708F);
		p(r, "beira", 350, 171, false, -18F, 12F, 51F, 36F, 4F, 1.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "sinaleiro", 334, 171, false, -2F, 43F, -46.5F, 4F, 2.6F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca0", 319, 182, false, -17F, 14F, -59F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 319, 182, false, 13.8F, 14F, -59F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 319, 182, false, -17F, 14F, 52.2F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 319, 182, false, 13.8F, 14F, 52.2F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition escolar_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -16.8F, 7.5F, -41F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 16.8F, 7.5F, -41F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -16.8F, 7.5F, 38F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 16.8F, 7.5F, 38F);
		p(r, "frente0", 211, 173, false, -18F, -1F, -7F, 36F, 1F, 14F, 0F, 12F, -64F, -1.5708F, 0F, 0F);
		p(r, "frente1", 0, 173, false, -18F, -1F, -11F, 36F, 1F, 22F, 0F, 29.7F, -62.75F, -1.4545F, 0F, 0F);
		p(r, "frente2", 384, 173, false, -18F, -1F, -3.25F, 36F, 1F, 6.5F, 0F, 43.2F, -60.25F, -1.1509F, 0F, 0F);
		p(r, "costas", 0, 0, false, -18F, -1F, -20.5F, 36F, 1F, 41F, 0F, 25.5F, 64F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 0, 196, false, -20.75F, -1F, -3F, 41.5F, 1F, 6F, 18.5419F, 25.3374F, -60.8726F, -0.6738F, 0.1891F, -1.6311F);
		p(r, "quinafe", 0, 196, true, -20.75F, -1F, -3F, 41.5F, 1F, 6F, -18.5419F, 25.3374F, -60.8726F, -0.6738F, -0.1891F, 1.6311F);
		p(r, "ladod0", 274, 108, false, -20.25F, -1F, -15.25F, 40.5F, 1F, 30.5F, 19F, 25.2F, -47.25F, 0F, 0F, -1.5708F);
		p(r, "ladoe0", 0, 141, false, -20.25F, -1F, -15.25F, 40.5F, 1F, 30.5F, -19F, 25.2F, -47.25F, 0F, 0F, 1.5708F);
		p(r, "teto0", 180, 141, false, -18.75F, -1F, -13.5F, 37.5F, 1F, 27F, 0F, 46F, -45.5F, 0F, 0F, 0F);
		p(r, "ladod1", 154, 0, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, -16F, 0F, 0F, -1.5708F);
		p(r, "ladoe1", 299, 0, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, -16F, 0F, 0F, 1.5708F);
		p(r, "teto1", 145, 75, false, -18.75F, -1F, -16F, 37.5F, 1F, 32F, 0F, 46F, -16F, 0F, 0F, 0F);
		p(r, "ladod2", 0, 42, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, 16F, 0F, 0F, -1.5708F);
		p(r, "ladoe2", 145, 42, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, 16F, 0F, 0F, 1.5708F);
		p(r, "teto2", 284, 75, false, -18.75F, -1F, -16F, 37.5F, 1F, 32F, 0F, 46F, 16F, 0F, 0F, 0F);
		p(r, "ladod3", 290, 42, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, 48F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 0, 75, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, 48F, 0F, 0F, 1.5708F);
		p(r, "teto3", 0, 108, false, -18.75F, -1F, -16F, 37.5F, 1F, 32F, 0F, 46F, 48F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition escolar_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -16.8F, 7.5F, -41F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 16.8F, 7.5F, -41F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -16.8F, 7.5F, 38F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 16.8F, 7.5F, 38F);
		p(r, "frente0", 211, 173, false, -18F, -1F, -7F, 36F, 1F, 14F, 0F, 12F, -64F, -1.5708F, 0F, 0F);
		p(r, "frente1", 0, 173, false, -18F, -1F, -11F, 36F, 1F, 22F, 0F, 29.7F, -62.75F, -1.4545F, 0F, 0F);
		p(r, "frente2", 384, 173, false, -18F, -1F, -3.25F, 36F, 1F, 6.5F, 0F, 43.2F, -60.25F, -1.1509F, 0F, 0F);
		p(r, "costas", 0, 0, false, -18F, -1F, -20.5F, 36F, 1F, 41F, 0F, 25.5F, 64F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 0, 196, false, -20.75F, -1F, -3F, 41.5F, 1F, 6F, 18.5419F, 25.3374F, -60.8726F, -0.6738F, 0.1891F, -1.6311F);
		p(r, "quinafe", 0, 196, true, -20.75F, -1F, -3F, 41.5F, 1F, 6F, -18.5419F, 25.3374F, -60.8726F, -0.6738F, -0.1891F, 1.6311F);
		p(r, "ladod0", 274, 108, false, -20.25F, -1F, -15.25F, 40.5F, 1F, 30.5F, 19F, 25.2F, -47.25F, 0F, 0F, -1.5708F);
		p(r, "ladoe0", 0, 141, false, -20.25F, -1F, -15.25F, 40.5F, 1F, 30.5F, -19F, 25.2F, -47.25F, 0F, 0F, 1.5708F);
		p(r, "teto0", 180, 141, false, -18.75F, -1F, -13.5F, 37.5F, 1F, 27F, 0F, 46F, -45.5F, 0F, 0F, 0F);
		p(r, "piso0", 139, 108, false, -18F, 7F, -63F, 36F, 1F, 31.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod1", 154, 0, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, -16F, 0F, 0F, -1.5708F);
		p(r, "ladoe1", 299, 0, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, -16F, 0F, 0F, 1.5708F);
		p(r, "teto1", 145, 75, false, -18.75F, -1F, -16F, 37.5F, 1F, 32F, 0F, 46F, -16F, 0F, 0F, 0F);
		p(r, "piso1", 139, 108, false, -18F, 7F, -31.5F, 36F, 1F, 31.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod2", 0, 42, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, 16F, 0F, 0F, -1.5708F);
		p(r, "ladoe2", 145, 42, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, 16F, 0F, 0F, 1.5708F);
		p(r, "teto2", 284, 75, false, -18.75F, -1F, -16F, 37.5F, 1F, 32F, 0F, 46F, 16F, 0F, 0F, 0F);
		p(r, "piso2", 139, 108, false, -18F, 7F, 0F, 36F, 1F, 31.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod3", 290, 42, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, 48F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 0, 75, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, 48F, 0F, 0F, 1.5708F);
		p(r, "teto3", 0, 108, false, -18.75F, -1F, -16F, 37.5F, 1F, 32F, 0F, 46F, 48F, 0F, 0F, 0F);
		p(r, "piso3", 139, 108, false, -18F, 7F, 31.5F, 36F, 1F, 31.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "aviso0", 95, 196, false, -13F, 46F, -61F, 4F, 3F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "aviso1", 95, 196, false, 9F, 46F, -61F, 4F, 3F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "aviso2", 95, 196, false, -13F, 46F, 60F, 4F, 3F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "aviso3", 95, 196, false, 9F, 46F, 60F, 4F, 3F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco0", 309, 141, false, -14.5F, 8F, -50.5F, 29F, 8F, 19F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco1", 309, 141, false, -14.5F, 8F, 28.5F, 29F, 8F, 19F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 137, 173, false, -16F, 8F, -61F, 32F, 12F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "volante", 366, 173, false, -4F, -4F, -0.5F, 8F, 8F, 1F, -11F, 22F, -53.5F, -0.9F, 0F, 0F);
		p(r, "assento0", 332, 173, false, -15.5F, 12F, -51F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe0", 469, 173, false, -12.5F, 8F, -49F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto0", 311, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, -11F, 13F, -43F, 0.1F, 0F, 0F);
		p(r, "assento1", 332, 173, false, -16.5F, 12F, -27F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe1", 469, 173, false, -13.5F, 8F, -25F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto1", 311, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, -12F, 13F, -19F, 0.1F, 0F, 0F);
		p(r, "assento2", 332, 173, false, 7.5F, 12F, -27F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe2", 469, 173, false, 10.5F, 8F, -25F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto2", 311, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, 12F, 13F, -19F, 0.1F, 0F, 0F);
		p(r, "assento3", 332, 173, false, -16.5F, 12F, -11F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe3", 469, 173, false, -13.5F, 8F, -9F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto3", 311, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, -12F, 13F, -3F, 0.1F, 0F, 0F);
		p(r, "assento4", 332, 173, false, 7.5F, 12F, -11F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe4", 469, 173, false, 10.5F, 8F, -9F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto4", 311, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, 12F, 13F, -3F, 0.1F, 0F, 0F);
		p(r, "assento5", 332, 173, false, -16.5F, 12F, 5F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe5", 469, 173, false, -13.5F, 8F, 7F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto5", 311, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, -12F, 13F, 13F, 0.1F, 0F, 0F);
		p(r, "assento6", 332, 173, false, -16.5F, 12F, 21F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe6", 469, 173, false, -13.5F, 8F, 23F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto6", 311, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, -12F, 13F, 29F, 0.1F, 0F, 0F);
		p(r, "assento7", 332, 173, false, 7.5F, 12F, 21F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe7", 469, 173, false, 10.5F, 8F, 23F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto7", 311, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, 12F, 13F, 29F, 0.1F, 0F, 0F);
		p(r, "assento8", 332, 173, false, -16.5F, 12F, 45F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe8", 469, 173, false, -13.5F, 8F, 47F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto8", 311, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, -12F, 13F, 53F, 0.1F, 0F, 0F);
		p(r, "assento9", 332, 173, false, 7.5F, 12F, 45F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe9", 469, 173, false, 10.5F, 8F, 47F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto9", 311, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, 12F, 13F, 53F, 0.1F, 0F, 0F);
		p(r, "retroe", 483, 173, false, -22F, 28F, -63F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "retrod", 483, 173, false, 19F, 28F, -63F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_face", 142, 141, false, -2F, -7.5F, -7.5F, 4F, 15F, 15F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 142, 141, false, -2F, -7.5F, -7.5F, 4F, 15F, 15F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 142, 141, false, -2F, -7.5F, -7.5F, 4F, 15F, 15F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 142, 141, false, -2F, -7.5F, -7.5F, 4F, 15F, 15F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 116, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition escolar_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -16.8F, 7.5F, -41F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 16.8F, 7.5F, -41F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -16.8F, 7.5F, 38F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 16.8F, 7.5F, 38F);
		p(r, "frente1", 0, 173, false, -18F, -1F, -11F, 36F, 1F, 22F, 0F, 29.7F, -62.75F, -1.4545F, 0F, 0F);
		p(r, "frente2", 384, 173, false, -18F, -1F, -3.25F, 36F, 1F, 6.5F, 0F, 43.2F, -60.25F, -1.1509F, 0F, 0F);
		p(r, "costas", 0, 0, false, -18F, -1F, -20.5F, 36F, 1F, 41F, 0F, 25.5F, 64F, 1.5708F, 0F, 0F);
		p(r, "ladod0", 274, 108, false, -20.25F, -1F, -15.25F, 40.5F, 1F, 30.5F, 19F, 25.2F, -47.25F, 0F, 0F, -1.5708F);
		p(r, "ladoe0", 0, 141, false, -20.25F, -1F, -15.25F, 40.5F, 1F, 30.5F, -19F, 25.2F, -47.25F, 0F, 0F, 1.5708F);
		p(r, "ladod1", 154, 0, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, -16F, 0F, 0F, -1.5708F);
		p(r, "ladoe1", 299, 0, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, -16F, 0F, 0F, 1.5708F);
		p(r, "ladod2", 0, 42, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, 16F, 0F, 0F, -1.5708F);
		p(r, "ladoe2", 145, 42, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, 16F, 0F, 0F, 1.5708F);
		p(r, "ladod3", 290, 42, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, 48F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 0, 75, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, 48F, 0F, 0F, 1.5708F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition escolar_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -16.8F, 7.5F, -41F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 16.8F, 7.5F, -41F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -16.8F, 7.5F, 38F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 16.8F, 7.5F, 38F);
		p(r, "frente0", 211, 173, false, -18F, -1F, -7F, 36F, 1F, 14F, 0F, 12F, -64F, -1.5708F, 0F, 0F);
		p(r, "frente2", 384, 173, false, -18F, -1F, -3.25F, 36F, 1F, 6.5F, 0F, 43.2F, -60.25F, -1.1509F, 0F, 0F);
		p(r, "costas", 0, 0, false, -18F, -1F, -20.5F, 36F, 1F, 41F, 0F, 25.5F, 64F, 1.5708F, 0F, 0F);
		p(r, "aviso0", 95, 196, false, -13F, 46F, -61F, 4F, 3F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "aviso1", 95, 196, false, 9F, 46F, -61F, 4F, 3F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "aviso2", 95, 196, false, -13F, 46F, 60F, 4F, 3F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "aviso3", 95, 196, false, 9F, 46F, 60F, 4F, 3F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca0", 107, 196, false, -18.2F, 15.4F, -65F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 107, 196, false, 15F, 15.4F, -65F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 107, 196, false, -18.2F, 15.4F, 63.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 107, 196, false, 15F, 15.4F, 63.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition rodoviario_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -16.8F, 7.5F, -41F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 16.8F, 7.5F, -41F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -16.8F, 7.5F, 38F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 16.8F, 7.5F, 38F);
		p(r, "frente0", 328, 176, false, -18F, -1F, -7F, 36F, 1F, 14F, 0F, 12F, -64F, -1.5708F, 0F, 0F);
		p(r, "frente1", 96, 176, false, -18F, -1F, -11F, 36F, 1F, 22F, 0F, 29.7F, -62.75F, -1.4545F, 0F, 0F);
		p(r, "frente2", 0, 203, false, -18F, -1F, -4.5F, 36F, 1F, 9F, 0F, 44.7F, -60.25F, -1.2879F, 0F, 0F);
		p(r, "costas", 0, 0, false, -18F, -1F, -22F, 36F, 1F, 44F, 0F, 27F, 64F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 142, 203, false, -22.25F, -1F, -3.25F, 44.5F, 1F, 6.5F, 18.5419F, 26.8374F, -60.8726F, -0.6745F, 0.1861F, -1.6349F);
		p(r, "quinafe", 142, 203, true, -22.25F, -1F, -3.25F, 44.5F, 1F, 6.5F, -18.5419F, 26.8374F, -60.8726F, -0.6745F, -0.1861F, 1.6349F);
		p(r, "ladod0", 0, 144, false, -21.75F, -1F, -15.25F, 43.5F, 1F, 30.5F, 19F, 26.7F, -47.25F, 0F, 0F, -1.5708F);
		p(r, "ladoe0", 148, 144, false, -21.75F, -1F, -15.25F, 43.5F, 1F, 30.5F, -19F, 26.7F, -47.25F, 0F, 0F, 1.5708F);
		p(r, "ladod1", 272, 0, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, 19F, 26.7F, -16F, 0F, 0F, -1.5708F);
		p(r, "ladoe1", 0, 45, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, -19F, 26.7F, -16F, 0F, 0F, 1.5708F);
		p(r, "ladod2", 151, 45, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, 19F, 26.7F, 16F, 0F, 0F, -1.5708F);
		p(r, "ladoe2", 302, 45, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, -19F, 26.7F, 16F, 0F, 0F, 1.5708F);
		p(r, "ladod3", 0, 78, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, 19F, 26.7F, 48F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 151, 78, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, -19F, 26.7F, 48F, 0F, 0F, 1.5708F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition rodoviario_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -16.8F, 7.5F, -41F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 16.8F, 7.5F, -41F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -16.8F, 7.5F, 38F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 16.8F, 7.5F, 38F);
		p(r, "frente0", 328, 176, false, -18F, -1F, -7F, 36F, 1F, 14F, 0F, 12F, -64F, -1.5708F, 0F, 0F);
		p(r, "frente1", 96, 176, false, -18F, -1F, -11F, 36F, 1F, 22F, 0F, 29.7F, -62.75F, -1.4545F, 0F, 0F);
		p(r, "frente2", 0, 203, false, -18F, -1F, -4.5F, 36F, 1F, 9F, 0F, 44.7F, -60.25F, -1.2879F, 0F, 0F);
		p(r, "costas", 0, 0, false, -18F, -1F, -22F, 36F, 1F, 44F, 0F, 27F, 64F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 142, 203, false, -22.25F, -1F, -3.25F, 44.5F, 1F, 6.5F, 18.5419F, 26.8374F, -60.8726F, -0.6745F, 0.1861F, -1.6349F);
		p(r, "quinafe", 142, 203, true, -22.25F, -1F, -3.25F, 44.5F, 1F, 6.5F, -18.5419F, 26.8374F, -60.8726F, -0.6745F, -0.1861F, 1.6349F);
		p(r, "ladod0", 0, 144, false, -21.75F, -1F, -15.25F, 43.5F, 1F, 30.5F, 19F, 26.7F, -47.25F, 0F, 0F, -1.5708F);
		p(r, "ladoe0", 148, 144, false, -21.75F, -1F, -15.25F, 43.5F, 1F, 30.5F, -19F, 26.7F, -47.25F, 0F, 0F, 1.5708F);
		p(r, "teto0", 334, 144, false, -18.75F, -1F, -13.5F, 37.5F, 1F, 27F, 0F, 49F, -45.5F, 0F, 0F, 0F);
		p(r, "piso0", 278, 111, false, -18F, 7F, -63F, 36F, 1F, 31.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod1", 272, 0, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, 19F, 26.7F, -16F, 0F, 0F, -1.5708F);
		p(r, "ladoe1", 0, 45, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, -19F, 26.7F, -16F, 0F, 0F, 1.5708F);
		p(r, "teto1", 302, 78, false, -18.75F, -1F, -16F, 37.5F, 1F, 32F, 0F, 49F, -16F, 0F, 0F, 0F);
		p(r, "piso1", 278, 111, false, -18F, 7F, -31.5F, 36F, 1F, 31.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod2", 151, 45, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, 19F, 26.7F, 16F, 0F, 0F, -1.5708F);
		p(r, "ladoe2", 302, 45, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, -19F, 26.7F, 16F, 0F, 0F, 1.5708F);
		p(r, "teto2", 0, 111, false, -18.75F, -1F, -16F, 37.5F, 1F, 32F, 0F, 49F, 16F, 0F, 0F, 0F);
		p(r, "piso2", 278, 111, false, -18F, 7F, 0F, 36F, 1F, 31.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod3", 0, 78, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, 19F, 26.7F, 48F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 151, 78, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, -19F, 26.7F, 48F, 0F, 0F, 1.5708F);
		p(r, "teto3", 139, 111, false, -18.75F, -1F, -16F, 37.5F, 1F, 32F, 0F, 49F, 48F, 0F, 0F, 0F);
		p(r, "piso3", 278, 111, false, -18F, 7F, 31.5F, 36F, 1F, 31.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ar", 160, 0, false, -11F, 49F, 0F, 22F, 3F, 34F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco0", 0, 176, false, -14.5F, 8F, -50.5F, 29F, 8F, 19F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco1", 0, 176, false, -14.5F, 8F, 28.5F, 29F, 8F, 19F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 233, 176, false, -16F, 8F, -61F, 32F, 12F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "volante", 124, 203, false, -4F, -4F, -0.5F, 8F, 8F, 1F, -11F, 22F, -53.5F, -0.9F, 0F, 0F);
		p(r, "assento0", 90, 203, false, -15.5F, 12F, -51F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe0", 244, 203, false, -12.5F, 8F, -49F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto0", 307, 176, false, -4.5F, 0F, 0F, 9F, 15F, 1.5F, -11F, 13F, -43F, 0.1F, 0F, 0F);
		p(r, "assento1", 90, 203, false, -16.5F, 12F, -27F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe1", 244, 203, false, -13.5F, 8F, -25F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto1", 307, 176, false, -4.5F, 0F, 0F, 9F, 15F, 1.5F, -12F, 13F, -19F, 0.1F, 0F, 0F);
		p(r, "assento2", 90, 203, false, 7.5F, 12F, -27F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe2", 244, 203, false, 10.5F, 8F, -25F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto2", 307, 176, false, -4.5F, 0F, 0F, 9F, 15F, 1.5F, 12F, 13F, -19F, 0.1F, 0F, 0F);
		p(r, "assento3", 90, 203, false, -16.5F, 12F, -11F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe3", 244, 203, false, -13.5F, 8F, -9F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto3", 307, 176, false, -4.5F, 0F, 0F, 9F, 15F, 1.5F, -12F, 13F, -3F, 0.1F, 0F, 0F);
		p(r, "assento4", 90, 203, false, 7.5F, 12F, -11F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe4", 244, 203, false, 10.5F, 8F, -9F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto4", 307, 176, false, -4.5F, 0F, 0F, 9F, 15F, 1.5F, 12F, 13F, -3F, 0.1F, 0F, 0F);
		p(r, "assento5", 90, 203, false, -16.5F, 12F, 5F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe5", 244, 203, false, -13.5F, 8F, 7F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto5", 307, 176, false, -4.5F, 0F, 0F, 9F, 15F, 1.5F, -12F, 13F, 13F, 0.1F, 0F, 0F);
		p(r, "assento6", 90, 203, false, -16.5F, 12F, 21F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe6", 244, 203, false, -13.5F, 8F, 23F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto6", 307, 176, false, -4.5F, 0F, 0F, 9F, 15F, 1.5F, -12F, 13F, 29F, 0.1F, 0F, 0F);
		p(r, "assento7", 90, 203, false, 7.5F, 12F, 21F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe7", 244, 203, false, 10.5F, 8F, 23F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto7", 307, 176, false, -4.5F, 0F, 0F, 9F, 15F, 1.5F, 12F, 13F, 29F, 0.1F, 0F, 0F);
		p(r, "assento8", 90, 203, false, -16.5F, 12F, 45F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe8", 244, 203, false, -13.5F, 8F, 47F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto8", 307, 176, false, -4.5F, 0F, 0F, 9F, 15F, 1.5F, -12F, 13F, 53F, 0.1F, 0F, 0F);
		p(r, "assento9", 90, 203, false, 7.5F, 12F, 45F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe9", 244, 203, false, 10.5F, 8F, 47F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto9", 307, 176, false, -4.5F, 0F, 0F, 9F, 15F, 1.5F, 12F, 13F, 53F, 0.1F, 0F, 0F);
		p(r, "retroe", 258, 203, false, -22F, 28F, -63F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "retrod", 258, 203, false, 19F, 28F, -63F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_face", 296, 144, false, -2F, -7.5F, -7.5F, 4F, 15F, 15F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 296, 144, false, -2F, -7.5F, -7.5F, 4F, 15F, 15F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 296, 144, false, -2F, -7.5F, -7.5F, 4F, 15F, 15F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 296, 144, false, -2F, -7.5F, -7.5F, 4F, 15F, 15F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 212, 176, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition rodoviario_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -16.8F, 7.5F, -41F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 16.8F, 7.5F, -41F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -16.8F, 7.5F, 38F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 16.8F, 7.5F, 38F);
		p(r, "frente1", 96, 176, false, -18F, -1F, -11F, 36F, 1F, 22F, 0F, 29.7F, -62.75F, -1.4545F, 0F, 0F);
		p(r, "costas", 0, 0, false, -18F, -1F, -22F, 36F, 1F, 44F, 0F, 27F, 64F, 1.5708F, 0F, 0F);
		p(r, "ladod0", 0, 144, false, -21.75F, -1F, -15.25F, 43.5F, 1F, 30.5F, 19F, 26.7F, -47.25F, 0F, 0F, -1.5708F);
		p(r, "ladoe0", 148, 144, false, -21.75F, -1F, -15.25F, 43.5F, 1F, 30.5F, -19F, 26.7F, -47.25F, 0F, 0F, 1.5708F);
		p(r, "ladod1", 272, 0, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, 19F, 26.7F, -16F, 0F, 0F, -1.5708F);
		p(r, "ladoe1", 0, 45, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, -19F, 26.7F, -16F, 0F, 0F, 1.5708F);
		p(r, "ladod2", 151, 45, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, 19F, 26.7F, 16F, 0F, 0F, -1.5708F);
		p(r, "ladoe2", 302, 45, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, -19F, 26.7F, 16F, 0F, 0F, 1.5708F);
		p(r, "ladod3", 0, 78, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, 19F, 26.7F, 48F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 151, 78, false, -21.75F, -1F, -16F, 43.5F, 1F, 32F, -19F, 26.7F, 48F, 0F, 0F, 1.5708F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition rodoviario_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = CarroModel.roda(r, 0, -16.8F, 7.5F, -41F);
		PartDefinition roda1 = CarroModel.roda(r, 1, 16.8F, 7.5F, -41F);
		PartDefinition roda2 = CarroModel.roda(r, 2, -16.8F, 7.5F, 38F);
		PartDefinition roda3 = CarroModel.roda(r, 3, 16.8F, 7.5F, 38F);
		p(r, "frente0", 328, 176, false, -18F, -1F, -7F, 36F, 1F, 14F, 0F, 12F, -64F, -1.5708F, 0F, 0F);
		p(r, "frente2", 0, 203, false, -18F, -1F, -4.5F, 36F, 1F, 9F, 0F, 44.7F, -60.25F, -1.2879F, 0F, 0F);
		p(r, "costas", 0, 0, false, -18F, -1F, -22F, 36F, 1F, 44F, 0F, 27F, 64F, 1.5708F, 0F, 0F);
		p(r, "pisca0", 268, 203, false, -18.2F, 15.4F, -65F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 268, 203, false, 15F, 15.4F, -65F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 268, 203, false, -18.2F, 15.4F, 63.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 268, 203, false, 15F, 15.4F, 63.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition metro_ponta_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		p(r, "frente0", 203, 365, false, -18.75F, -1F, -8.25F, 37.5F, 1F, 16.5F, 0F, 11F, -79.4F, -1.6208F, 0F, 0F);
		p(r, "frente1", 35, 365, false, -18.75F, -1F, -10.5F, 37.5F, 1F, 21F, 0F, 29.2F, -77.9F, -1.3866F, 0F, 0F);
		p(r, "quinad", 389, 365, false, -20.25F, -1F, -3.25F, 40.5F, 1F, 6.5F, 19.5844F, 22.7359F, -74.5291F, -0.6064F, 0.1132F, -1.5745F);
		p(r, "quinae", 389, 365, true, -20.25F, -1F, -3.25F, 40.5F, 1F, 6.5F, -19.5844F, 22.7359F, -74.5291F, -0.6064F, -0.1132F, 1.5745F);
		p(r, "ladod0", 252, 172, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, 21F, 22.5F, -58.7F, 0F, 0F, -1.5708F);
		p(r, "ladoe0", 0, 205, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, -21F, 22.5F, -58.7F, 0F, 0F, 1.5708F);
		p(r, "ladod1", 140, 205, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, 21F, 22.5F, -28.1F, 0F, 0F, -1.5708F);
		p(r, "ladoe1", 280, 205, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, -21F, 22.5F, -28.1F, 0F, 0F, 1.5708F);
		p(r, "ladod2", 0, 237, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, 21F, 22.5F, 2.5F, 0F, 0F, -1.5708F);
		p(r, "ladoe2", 140, 237, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, -21F, 22.5F, 2.5F, 0F, 0F, 1.5708F);
		p(r, "ladod3", 280, 237, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, 21F, 22.5F, 33.1F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 0, 269, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, -21F, 22.5F, 33.1F, 0F, 0F, 1.5708F);
		p(r, "ladod4", 140, 269, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, 21F, 22.5F, 63.7F, 0F, 0F, -1.5708F);
		p(r, "ladoe4", 280, 269, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, -21F, 22.5F, 63.7F, 0F, 0F, 1.5708F);
		return LayerDefinition.create(m, 512, 512);
	}

	private static LayerDefinition metro_ponta_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		p(r, "frente0", 203, 365, false, -18.75F, -1F, -8.25F, 37.5F, 1F, 16.5F, 0F, 11F, -79.4F, -1.6208F, 0F, 0F);
		p(r, "frente1", 35, 365, false, -18.75F, -1F, -10.5F, 37.5F, 1F, 21F, 0F, 29.2F, -77.9F, -1.3866F, 0F, 0F);
		p(r, "frente2", 0, 391, false, -18F, -1F, -3.5F, 36F, 1F, 7F, 0F, 42.4F, -74.5F, -1.1071F, 0F, 0F);
		p(r, "quinad", 389, 365, false, -20.25F, -1F, -3.25F, 40.5F, 1F, 6.5F, 19.5844F, 22.7359F, -74.5291F, -0.6064F, 0.1132F, -1.5745F);
		p(r, "quinae", 389, 365, true, -20.25F, -1F, -3.25F, 40.5F, 1F, 6.5F, -19.5844F, 22.7359F, -74.5291F, -0.6064F, -0.1132F, 1.5745F);
		p(r, "painel", 311, 365, false, -17F, 8F, -75F, 34F, 12F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "cabine_parede", 258, 129, false, -20F, 8F, -57F, 40F, 34F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "costas", 0, 129, false, -20.5F, -1F, -21F, 41F, 1F, 42F, 0F, 24F, 79F, 1.5708F, 0F, 0F);
		p(r, "sanfona", 340, 129, false, -9F, 7F, 79F, 18F, 33F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod0", 252, 172, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, 21F, 22.5F, -58.7F, 0F, 0F, -1.5708F);
		p(r, "ladoe0", 0, 205, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, -21F, 22.5F, -58.7F, 0F, 0F, 1.5708F);
		p(r, "ombro0d", 126, 333, false, -3.25F, -1F, -15.5F, 6.5F, 1F, 31F, 18.5F, 44F, -58.7F, 0F, 0F, -0.6747F);
		p(r, "ombro0e", 126, 333, true, -3.25F, -1F, -15.5F, 6.5F, 1F, 31F, -18.5F, 44F, -58.7F, 0F, 0F, 0.6747F);
		p(r, "teto0", 0, 301, false, -16F, -1F, -15.5F, 32F, 1F, 31F, 0F, 46F, -58.7F, 0F, 0F, 0F);
		p(r, "piso0", 0, 172, false, -20.5F, 6.5F, -74F, 41F, 1.5F, 31F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod1", 140, 205, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, 21F, 22.5F, -28.1F, 0F, 0F, -1.5708F);
		p(r, "ladoe1", 280, 205, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, -21F, 22.5F, -28.1F, 0F, 0F, 1.5708F);
		p(r, "ombro1d", 201, 333, false, -3.25F, -1F, -15.5F, 6.5F, 1F, 31F, 18.5F, 44F, -28.1F, 0F, 0F, -0.6747F);
		p(r, "ombro1e", 201, 333, true, -3.25F, -1F, -15.5F, 6.5F, 1F, 31F, -18.5F, 44F, -28.1F, 0F, 0F, 0.6747F);
		p(r, "teto1", 126, 301, false, -16F, -1F, -15.5F, 32F, 1F, 31F, 0F, 46F, -28.1F, 0F, 0F, 0F);
		p(r, "piso1", 0, 172, false, -20.5F, 6.5F, -43.4F, 41F, 1.5F, 31F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod2", 0, 237, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, 21F, 22.5F, 2.5F, 0F, 0F, -1.5708F);
		p(r, "ladoe2", 140, 237, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, -21F, 22.5F, 2.5F, 0F, 0F, 1.5708F);
		p(r, "ombro2d", 276, 333, false, -3.25F, -1F, -15.5F, 6.5F, 1F, 31F, 18.5F, 44F, 2.5F, 0F, 0F, -0.6747F);
		p(r, "ombro2e", 276, 333, true, -3.25F, -1F, -15.5F, 6.5F, 1F, 31F, -18.5F, 44F, 2.5F, 0F, 0F, 0.6747F);
		p(r, "teto2", 252, 301, false, -16F, -1F, -15.5F, 32F, 1F, 31F, 0F, 46F, 2.5F, 0F, 0F, 0F);
		p(r, "piso2", 0, 172, false, -20.5F, 6.5F, -12.8F, 41F, 1.5F, 31F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod3", 280, 237, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, 21F, 22.5F, 33.1F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 0, 269, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, -21F, 22.5F, 33.1F, 0F, 0F, 1.5708F);
		p(r, "ombro3d", 351, 333, false, -3.25F, -1F, -15.5F, 6.5F, 1F, 31F, 18.5F, 44F, 33.1F, 0F, 0F, -0.6747F);
		p(r, "ombro3e", 351, 333, true, -3.25F, -1F, -15.5F, 6.5F, 1F, 31F, -18.5F, 44F, 33.1F, 0F, 0F, 0.6747F);
		p(r, "teto3", 378, 301, false, -16F, -1F, -15.5F, 32F, 1F, 31F, 0F, 46F, 33.1F, 0F, 0F, 0F);
		p(r, "piso3", 0, 172, false, -20.5F, 6.5F, 17.8F, 41F, 1.5F, 31F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod4", 140, 269, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, 21F, 22.5F, 63.7F, 0F, 0F, -1.5708F);
		p(r, "ladoe4", 280, 269, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, -21F, 22.5F, 63.7F, 0F, 0F, 1.5708F);
		p(r, "ombro4d", 426, 333, false, -3.25F, -1F, -15.5F, 6.5F, 1F, 31F, 18.5F, 44F, 63.7F, 0F, 0F, -0.6747F);
		p(r, "ombro4e", 426, 333, true, -3.25F, -1F, -15.5F, 6.5F, 1F, 31F, -18.5F, 44F, 63.7F, 0F, 0F, 0.6747F);
		p(r, "teto4", 0, 333, false, -16F, -1F, -15.5F, 32F, 1F, 31F, 0F, 46F, 63.7F, 0F, 0F, 0F);
		p(r, "piso4", 0, 172, false, -20.5F, 6.5F, 48.4F, 41F, 1.5F, 31F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portad00", 166, 129, false, 19.8F, 8F, -48F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portad01", 188, 129, false, 19.8F, 8F, -38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portad10", 210, 129, false, 19.8F, 8F, 28F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portad11", 232, 129, false, 19.8F, 8F, 38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae00", 166, 129, false, -20.8F, 8F, -48F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae01", 188, 129, false, -20.8F, 8F, -38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae10", 210, 129, false, -20.8F, 8F, 28F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae11", 232, 129, false, -20.8F, 8F, 38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "bancoe0", 152, 365, false, -20F, 13F, -26F, 9F, 1.6F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe0", 0, 365, false, -19.9F, 14.6F, -26F, 1F, 9F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "bancoe1", 152, 365, false, -20F, 13F, -9F, 9F, 1.6F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe1", 0, 365, false, -19.9F, 14.6F, -9F, 1F, 9F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "bancoe2", 152, 365, false, -20F, 13F, 9F, 9F, 1.6F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe2", 0, 365, false, -19.9F, 14.6F, 9F, 1F, 9F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "basee", 258, 0, false, -19.5F, 8F, -26F, 5F, 5F, 52F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "barrae", 0, 0, false, -11.4F, 37F, -54F, 0.8F, 0.8F, 128F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcae0", 86, 391, false, -11.4F, 32.4F, -24F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcae1", 86, 391, false, -11.4F, 32.4F, -14.6F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcae2", 86, 391, false, -11.4F, 32.4F, -5.2F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcae3", 86, 391, false, -11.4F, 32.4F, 4.2F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcae4", 86, 391, false, -11.4F, 32.4F, 13.6F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcae5", 86, 391, false, -11.4F, 32.4F, 23F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "bancod0", 152, 365, false, 11F, 13F, -26F, 9F, 1.6F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod0", 0, 365, false, 18.9F, 14.6F, -26F, 1F, 9F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "bancod1", 152, 365, false, 11F, 13F, -9F, 9F, 1.6F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod1", 0, 365, false, 18.9F, 14.6F, -9F, 1F, 9F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "bancod2", 152, 365, false, 11F, 13F, 9F, 9F, 1.6F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod2", 0, 365, false, 18.9F, 14.6F, 9F, 1F, 9F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "based", 258, 0, false, 14.5F, 8F, -26F, 5F, 5F, 52F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "barrad", 0, 0, false, 10.6F, 37F, -54F, 0.8F, 0.8F, 128F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcad0", 86, 391, false, 10.6F, 32.4F, -24F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcad1", 86, 391, false, 10.6F, 32.4F, -14.6F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcad2", 86, 391, false, 10.6F, 32.4F, -5.2F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcad3", 86, 391, false, 10.6F, 32.4F, 4.2F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcad4", 86, 391, false, 10.6F, 32.4F, 13.6F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcad5", 86, 391, false, 10.6F, 32.4F, 23F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "mastro0", 254, 129, false, -0.5F, 8F, -38.5F, 1F, 37.4F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "mastro1", 254, 129, false, -0.5F, 8F, -0.5F, 1F, 37.4F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "mastro2", 254, 129, false, -0.5F, 8F, 37.5F, 1F, 37.4F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "truque0", 144, 172, false, -14F, 0F, -65F, 28F, 6.5F, 26F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "truque1", 144, 172, false, -14F, 0F, 39F, 28F, 6.5F, 26F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 512);
	}

	private static LayerDefinition metro_ponta_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		p(r, "frente1", 35, 365, false, -18.75F, -1F, -10.5F, 37.5F, 1F, 21F, 0F, 29.2F, -77.9F, -1.3866F, 0F, 0F);
		p(r, "frente2", 0, 391, false, -18F, -1F, -3.5F, 36F, 1F, 7F, 0F, 42.4F, -74.5F, -1.1071F, 0F, 0F);
		p(r, "cabine_parede", 258, 129, false, -20F, 8F, -57F, 40F, 34F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod0", 252, 172, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, 21F, 22.5F, -58.7F, 0F, 0F, -1.5708F);
		p(r, "ladoe0", 0, 205, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, -21F, 22.5F, -58.7F, 0F, 0F, 1.5708F);
		p(r, "ladod1", 140, 205, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, 21F, 22.5F, -28.1F, 0F, 0F, -1.5708F);
		p(r, "ladoe1", 280, 205, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, -21F, 22.5F, -28.1F, 0F, 0F, 1.5708F);
		p(r, "ladod2", 0, 237, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, 21F, 22.5F, 2.5F, 0F, 0F, -1.5708F);
		p(r, "ladoe2", 140, 237, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, -21F, 22.5F, 2.5F, 0F, 0F, 1.5708F);
		p(r, "ladod3", 280, 237, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, 21F, 22.5F, 33.1F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 0, 269, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, -21F, 22.5F, 33.1F, 0F, 0F, 1.5708F);
		p(r, "ladod4", 140, 269, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, 21F, 22.5F, 63.7F, 0F, 0F, -1.5708F);
		p(r, "ladoe4", 280, 269, false, -19.5F, -1F, -15.5F, 39F, 1F, 31F, -21F, 22.5F, 63.7F, 0F, 0F, 1.5708F);
		p(r, "portad00", 166, 129, false, 19.8F, 8F, -48F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portad01", 188, 129, false, 19.8F, 8F, -38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portad10", 210, 129, false, 19.8F, 8F, 28F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portad11", 232, 129, false, 19.8F, 8F, 38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae00", 166, 129, false, -20.8F, 8F, -48F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae01", 188, 129, false, -20.8F, 8F, -38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae10", 210, 129, false, -20.8F, 8F, 28F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae11", 232, 129, false, -20.8F, 8F, 38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 512);
	}

	private static LayerDefinition metro_ponta_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		p(r, "frente0", 203, 365, false, -18.75F, -1F, -8.25F, 37.5F, 1F, 16.5F, 0F, 11F, -79.4F, -1.6208F, 0F, 0F);
		p(r, "frente2", 0, 391, false, -18F, -1F, -3.5F, 36F, 1F, 7F, 0F, 42.4F, -74.5F, -1.1071F, 0F, 0F);
		p(r, "teto0", 0, 301, false, -16F, -1F, -15.5F, 32F, 1F, 31F, 0F, 46F, -58.7F, 0F, 0F, 0F);
		p(r, "teto1", 126, 301, false, -16F, -1F, -15.5F, 32F, 1F, 31F, 0F, 46F, -28.1F, 0F, 0F, 0F);
		p(r, "teto2", 252, 301, false, -16F, -1F, -15.5F, 32F, 1F, 31F, 0F, 46F, 2.5F, 0F, 0F, 0F);
		p(r, "teto3", 378, 301, false, -16F, -1F, -15.5F, 32F, 1F, 31F, 0F, 46F, 33.1F, 0F, 0F, 0F);
		p(r, "teto4", 0, 333, false, -16F, -1F, -15.5F, 32F, 1F, 31F, 0F, 46F, 63.7F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 512);
	}

	private static LayerDefinition metro_meio_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		p(r, "ladod0", 146, 172, false, -19.5F, -1F, -16F, 39F, 1F, 32F, 21F, 22.5F, -63.2F, 0F, 0F, -1.5708F);
		p(r, "ladoe0", 288, 172, false, -19.5F, -1F, -16F, 39F, 1F, 32F, -21F, 22.5F, -63.2F, 0F, 0F, 1.5708F);
		p(r, "ladod1", 0, 206, false, -19.5F, -1F, -16F, 39F, 1F, 32F, 21F, 22.5F, -31.6F, 0F, 0F, -1.5708F);
		p(r, "ladoe1", 142, 206, false, -19.5F, -1F, -16F, 39F, 1F, 32F, -21F, 22.5F, -31.6F, 0F, 0F, 1.5708F);
		p(r, "ladod2", 284, 206, false, -19.5F, -1F, -16F, 39F, 1F, 32F, 21F, 22.5F, 0F, 0F, 0F, -1.5708F);
		p(r, "ladoe2", 0, 239, false, -19.5F, -1F, -16F, 39F, 1F, 32F, -21F, 22.5F, 0F, 0F, 0F, 1.5708F);
		p(r, "ladod3", 142, 239, false, -19.5F, -1F, -16F, 39F, 1F, 32F, 21F, 22.5F, 31.6F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 284, 239, false, -19.5F, -1F, -16F, 39F, 1F, 32F, -21F, 22.5F, 31.6F, 0F, 0F, 1.5708F);
		p(r, "ladod4", 0, 272, false, -19.5F, -1F, -16F, 39F, 1F, 32F, 21F, 22.5F, 63.2F, 0F, 0F, -1.5708F);
		p(r, "ladoe4", 142, 272, false, -19.5F, -1F, -16F, 39F, 1F, 32F, -21F, 22.5F, 63.2F, 0F, 0F, 1.5708F);
		return LayerDefinition.create(m, 512, 512);
	}

	private static LayerDefinition metro_meio_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		p(r, "frente0", 0, 129, false, -20.5F, -1F, -21F, 41F, 1F, 42F, 0F, 24F, -79F, -1.5708F, 0F, 0F);
		p(r, "costas", 166, 129, false, -20.5F, -1F, -21F, 41F, 1F, 42F, 0F, 24F, 79F, 1.5708F, 0F, 0F);
		p(r, "sanfona", 424, 129, false, -9F, 7F, 79F, 18F, 33F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod0", 146, 172, false, -19.5F, -1F, -16F, 39F, 1F, 32F, 21F, 22.5F, -63.2F, 0F, 0F, -1.5708F);
		p(r, "ladoe0", 288, 172, false, -19.5F, -1F, -16F, 39F, 1F, 32F, -21F, 22.5F, -63.2F, 0F, 0F, 1.5708F);
		p(r, "ombro0d", 108, 338, false, -3.25F, -1F, -16F, 6.5F, 1F, 32F, 18.5F, 44F, -63.2F, 0F, 0F, -0.6747F);
		p(r, "ombro0e", 108, 338, true, -3.25F, -1F, -16F, 6.5F, 1F, 32F, -18.5F, 44F, -63.2F, 0F, 0F, 0.6747F);
		p(r, "teto0", 284, 272, false, -16F, -1F, -16F, 32F, 1F, 32F, 0F, 46F, -63.2F, 0F, 0F, 0F);
		p(r, "piso0", 0, 172, false, -20.5F, 6.5F, -79F, 41F, 1.5F, 32F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod1", 0, 206, false, -19.5F, -1F, -16F, 39F, 1F, 32F, 21F, 22.5F, -31.6F, 0F, 0F, -1.5708F);
		p(r, "ladoe1", 142, 206, false, -19.5F, -1F, -16F, 39F, 1F, 32F, -21F, 22.5F, -31.6F, 0F, 0F, 1.5708F);
		p(r, "ombro1d", 185, 338, false, -3.25F, -1F, -16F, 6.5F, 1F, 32F, 18.5F, 44F, -31.6F, 0F, 0F, -0.6747F);
		p(r, "ombro1e", 185, 338, true, -3.25F, -1F, -16F, 6.5F, 1F, 32F, -18.5F, 44F, -31.6F, 0F, 0F, 0.6747F);
		p(r, "teto1", 0, 305, false, -16F, -1F, -16F, 32F, 1F, 32F, 0F, 46F, -31.6F, 0F, 0F, 0F);
		p(r, "piso1", 0, 172, false, -20.5F, 6.5F, -47.4F, 41F, 1.5F, 32F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod2", 284, 206, false, -19.5F, -1F, -16F, 39F, 1F, 32F, 21F, 22.5F, 0F, 0F, 0F, -1.5708F);
		p(r, "ladoe2", 0, 239, false, -19.5F, -1F, -16F, 39F, 1F, 32F, -21F, 22.5F, 0F, 0F, 0F, 1.5708F);
		p(r, "ombro2d", 262, 338, false, -3.25F, -1F, -16F, 6.5F, 1F, 32F, 18.5F, 44F, 0F, 0F, 0F, -0.6747F);
		p(r, "ombro2e", 262, 338, true, -3.25F, -1F, -16F, 6.5F, 1F, 32F, -18.5F, 44F, 0F, 0F, 0F, 0.6747F);
		p(r, "teto2", 128, 305, false, -16F, -1F, -16F, 32F, 1F, 32F, 0F, 46F, 0F, 0F, 0F, 0F);
		p(r, "piso2", 0, 172, false, -20.5F, 6.5F, -15.8F, 41F, 1.5F, 32F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod3", 142, 239, false, -19.5F, -1F, -16F, 39F, 1F, 32F, 21F, 22.5F, 31.6F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 284, 239, false, -19.5F, -1F, -16F, 39F, 1F, 32F, -21F, 22.5F, 31.6F, 0F, 0F, 1.5708F);
		p(r, "ombro3d", 339, 338, false, -3.25F, -1F, -16F, 6.5F, 1F, 32F, 18.5F, 44F, 31.6F, 0F, 0F, -0.6747F);
		p(r, "ombro3e", 339, 338, true, -3.25F, -1F, -16F, 6.5F, 1F, 32F, -18.5F, 44F, 31.6F, 0F, 0F, 0.6747F);
		p(r, "teto3", 256, 305, false, -16F, -1F, -16F, 32F, 1F, 32F, 0F, 46F, 31.6F, 0F, 0F, 0F);
		p(r, "piso3", 0, 172, false, -20.5F, 6.5F, 15.8F, 41F, 1.5F, 32F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod4", 0, 272, false, -19.5F, -1F, -16F, 39F, 1F, 32F, 21F, 22.5F, 63.2F, 0F, 0F, -1.5708F);
		p(r, "ladoe4", 142, 272, false, -19.5F, -1F, -16F, 39F, 1F, 32F, -21F, 22.5F, 63.2F, 0F, 0F, 1.5708F);
		p(r, "ombro4d", 416, 338, false, -3.25F, -1F, -16F, 6.5F, 1F, 32F, 18.5F, 44F, 63.2F, 0F, 0F, -0.6747F);
		p(r, "ombro4e", 416, 338, true, -3.25F, -1F, -16F, 6.5F, 1F, 32F, -18.5F, 44F, 63.2F, 0F, 0F, 0.6747F);
		p(r, "teto4", 384, 305, false, -16F, -1F, -16F, 32F, 1F, 32F, 0F, 46F, 63.2F, 0F, 0F, 0F);
		p(r, "piso4", 0, 172, false, -20.5F, 6.5F, 47.4F, 41F, 1.5F, 32F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portad00", 332, 129, false, 19.8F, 8F, -48F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portad01", 354, 129, false, 19.8F, 8F, -38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portad10", 376, 129, false, 19.8F, 8F, 28F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portad11", 398, 129, false, 19.8F, 8F, 38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae00", 332, 129, false, -20.8F, 8F, -48F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae01", 354, 129, false, -20.8F, 8F, -38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae10", 376, 129, false, -20.8F, 8F, 28F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae11", 398, 129, false, -20.8F, 8F, 38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "bancoe0", 35, 371, false, -20F, 13F, -26F, 9F, 1.6F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe0", 0, 371, false, -19.9F, 14.6F, -26F, 1F, 9F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "bancoe1", 35, 371, false, -20F, 13F, -9F, 9F, 1.6F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe1", 0, 371, false, -19.9F, 14.6F, -9F, 1F, 9F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "bancoe2", 35, 371, false, -20F, 13F, 9F, 9F, 1.6F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe2", 0, 371, false, -19.9F, 14.6F, 9F, 1F, 9F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "basee", 258, 0, false, -19.5F, 8F, -26F, 5F, 5F, 52F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "barrae", 0, 0, false, -11.4F, 37F, -74F, 0.8F, 0.8F, 128F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcae0", 86, 371, false, -11.4F, 32.4F, -24F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcae1", 86, 371, false, -11.4F, 32.4F, -14.6F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcae2", 86, 371, false, -11.4F, 32.4F, -5.2F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcae3", 86, 371, false, -11.4F, 32.4F, 4.2F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcae4", 86, 371, false, -11.4F, 32.4F, 13.6F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcae5", 86, 371, false, -11.4F, 32.4F, 23F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "bancod0", 35, 371, false, 11F, 13F, -26F, 9F, 1.6F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod0", 0, 371, false, 18.9F, 14.6F, -26F, 1F, 9F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "bancod1", 35, 371, false, 11F, 13F, -9F, 9F, 1.6F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod1", 0, 371, false, 18.9F, 14.6F, -9F, 1F, 9F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "bancod2", 35, 371, false, 11F, 13F, 9F, 9F, 1.6F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod2", 0, 371, false, 18.9F, 14.6F, 9F, 1F, 9F, 16.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "based", 258, 0, false, 14.5F, 8F, -26F, 5F, 5F, 52F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "barrad", 0, 0, false, 10.6F, 37F, -74F, 0.8F, 0.8F, 128F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcad0", 86, 371, false, 10.6F, 32.4F, -24F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcad1", 86, 371, false, 10.6F, 32.4F, -14.6F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcad2", 86, 371, false, 10.6F, 32.4F, -5.2F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcad3", 86, 371, false, 10.6F, 32.4F, 4.2F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcad4", 86, 371, false, 10.6F, 32.4F, 13.6F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "alcad5", 86, 371, false, 10.6F, 32.4F, 23F, 0.8F, 4.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "mastro0", 420, 129, false, -0.5F, 8F, -38.5F, 1F, 37.4F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "mastro1", 420, 129, false, -0.5F, 8F, -0.5F, 1F, 37.4F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "mastro2", 420, 129, false, -0.5F, 8F, 37.5F, 1F, 37.4F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "truque0", 0, 338, false, -14F, 0F, -65F, 28F, 6.5F, 26F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "truque1", 0, 338, false, -14F, 0F, 39F, 28F, 6.5F, 26F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 512);
	}

	private static LayerDefinition metro_meio_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		p(r, "ladod0", 146, 172, false, -19.5F, -1F, -16F, 39F, 1F, 32F, 21F, 22.5F, -63.2F, 0F, 0F, -1.5708F);
		p(r, "ladoe0", 288, 172, false, -19.5F, -1F, -16F, 39F, 1F, 32F, -21F, 22.5F, -63.2F, 0F, 0F, 1.5708F);
		p(r, "ladod1", 0, 206, false, -19.5F, -1F, -16F, 39F, 1F, 32F, 21F, 22.5F, -31.6F, 0F, 0F, -1.5708F);
		p(r, "ladoe1", 142, 206, false, -19.5F, -1F, -16F, 39F, 1F, 32F, -21F, 22.5F, -31.6F, 0F, 0F, 1.5708F);
		p(r, "ladod2", 284, 206, false, -19.5F, -1F, -16F, 39F, 1F, 32F, 21F, 22.5F, 0F, 0F, 0F, -1.5708F);
		p(r, "ladoe2", 0, 239, false, -19.5F, -1F, -16F, 39F, 1F, 32F, -21F, 22.5F, 0F, 0F, 0F, 1.5708F);
		p(r, "ladod3", 142, 239, false, -19.5F, -1F, -16F, 39F, 1F, 32F, 21F, 22.5F, 31.6F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 284, 239, false, -19.5F, -1F, -16F, 39F, 1F, 32F, -21F, 22.5F, 31.6F, 0F, 0F, 1.5708F);
		p(r, "ladod4", 0, 272, false, -19.5F, -1F, -16F, 39F, 1F, 32F, 21F, 22.5F, 63.2F, 0F, 0F, -1.5708F);
		p(r, "ladoe4", 142, 272, false, -19.5F, -1F, -16F, 39F, 1F, 32F, -21F, 22.5F, 63.2F, 0F, 0F, 1.5708F);
		p(r, "portad00", 332, 129, false, 19.8F, 8F, -48F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portad01", 354, 129, false, 19.8F, 8F, -38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portad10", 376, 129, false, 19.8F, 8F, 28F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portad11", 398, 129, false, 19.8F, 8F, 38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae00", 332, 129, false, -20.8F, 8F, -48F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae01", 354, 129, false, -20.8F, 8F, -38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae10", 376, 129, false, -20.8F, 8F, 28F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "portae11", 398, 129, false, -20.8F, 8F, 38F, 1F, 32F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 512);
	}

	private static LayerDefinition metro_meio_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		p(r, "teto0", 284, 272, false, -16F, -1F, -16F, 32F, 1F, 32F, 0F, 46F, -63.2F, 0F, 0F, 0F);
		p(r, "teto1", 0, 305, false, -16F, -1F, -16F, 32F, 1F, 32F, 0F, 46F, -31.6F, 0F, 0F, 0F);
		p(r, "teto2", 128, 305, false, -16F, -1F, -16F, 32F, 1F, 32F, 0F, 46F, 0F, 0F, 0F, 0F);
		p(r, "teto3", 256, 305, false, -16F, -1F, -16F, 32F, 1F, 32F, 0F, 46F, 31.6F, 0F, 0F, 0F);
		p(r, "teto4", 384, 305, false, -16F, -1F, -16F, 32F, 1F, 32F, 0F, 46F, 63.2F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 512);
	}

	private static LayerDefinition rua_cone_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition rua_cone_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		p(r, "base", 0, 0, false, -4F, 0F, -4F, 8F, 1F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "c0", 32, 0, false, -2.75F, 1F, -2.75F, 5.5F, 3F, 5.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "c1", 0, 9, false, -2.25F, 4F, -2.25F, 4.5F, 3F, 4.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "c2", 18, 9, false, -1.7F, 7F, -1.7F, 3.4F, 3F, 3.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "c3", 32, 9, false, -1.2F, 10F, -1.2F, 2.4F, 2.6F, 2.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition rua_cone_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition rua_cone_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition rua_barreira_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_barreira_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		p(r, "tabua0", 8, 0, false, -24F, 7F, -1F, 48F, 4.5F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "tabua1", 8, 0, false, -24F, 14F, -1F, 48F, 4.5F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe-1-1", 0, 0, false, -1F, 0F, -1F, 2F, 20F, 2F, -20F, 0F, -6F, 0.3F, 0F, 0F);
		p(r, "pe-11", 0, 0, false, -1F, 0F, -1F, 2F, 20F, 2F, -20F, 0F, 6F, -0.3F, 0F, 0F);
		p(r, "luz-1", 108, 0, false, -21.5F, 19.4F, -1.5F, 3F, 3.5F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe1-1", 0, 0, false, -1F, 0F, -1F, 2F, 20F, 2F, 20F, 0F, -6F, 0.3F, 0F, 0F);
		p(r, "pe11", 0, 0, false, -1F, 0F, -1F, 2F, 20F, 2F, 20F, 0F, 6F, -0.3F, 0F, 0F);
		p(r, "luz1", 108, 0, false, 18.5F, 19.4F, -1.5F, 3F, 3.5F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_barreira_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_barreira_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		p(r, "luz-1", 108, 0, false, -21.5F, 19.4F, -1.5F, 3F, 3.5F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "luz1", 108, 0, false, 18.5F, 19.4F, -1.5F, 3F, 3.5F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_placa_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_placa_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		p(r, "chapa", 0, 0, false, -12F, 10F, -0.5F, 24F, 18F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe-1", 50, 0, false, -8.75F, 0F, -0.6F, 1.5F, 10F, 1.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "apoio-1", 56, 0, false, -9F, 0F, -5F, 2F, 1F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe1", 50, 0, false, 7.25F, 0F, -0.6F, 1.5F, 10F, 1.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "apoio1", 56, 0, false, 7F, 0F, -5F, 2F, 1F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_placa_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_placa_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_buraco_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_buraco_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		p(r, "chao", 0, 0, false, -20F, 0.1F, -14F, 40F, 0.2F, 28F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "monte0", 206, 0, false, 18F, 0F, -11F, 10F, 5F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "monte1", 170, 0, false, 20.5F, 0F, -1.5F, 9F, 7F, 9F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "monte2", 0, 29, false, 18F, 0F, 5F, 8F, 3F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "cavalete", 136, 0, false, -30F, 0F, -5F, 8F, 9F, 9F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_buraco_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_buraco_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_sacos_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_sacos_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		p(r, "saco0", 0, 0, false, -7.5F, 0F, -3.5F, 7F, 7F, 7F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "no0", 76, 0, false, -5F, 7F, -1F, 2F, 1.6F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "saco1", 28, 0, false, 0.4F, 0F, -2F, 6F, 6F, 6F, 0F, 0F, 0F, 0F, 0.3F, 0F);
		p(r, "no1", 84, 0, false, 2.4F, 6F, 0F, 2F, 1.6F, 2F, 0F, 0F, 0F, 0F, 0.3F, 0F);
		p(r, "saco2", 52, 0, false, -3F, 0F, -7.6F, 6F, 5F, 6F, 0F, 0F, 0F, 0F, 0.6F, 0F);
		p(r, "no2", 92, 0, false, -1F, 5F, -5.6F, 2F, 1.6F, 2F, 0F, 0F, 0F, 0F, 0.6F, 0F);
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_sacos_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_sacos_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_poca_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_poca_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_poca_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		p(r, "agua", 0, 0, false, -28F, 0.3F, -18F, 56F, 0.2F, 36F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_poca_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();

		return LayerDefinition.create(m, 256, 64);
	}
}
