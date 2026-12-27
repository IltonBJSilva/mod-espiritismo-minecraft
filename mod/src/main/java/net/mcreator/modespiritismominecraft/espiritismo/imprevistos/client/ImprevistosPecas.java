package net.mcreator.modespiritismominecraft.espiritismo.imprevistos.client;

import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import net.mcreator.modespiritismominecraft.espiritismo.transito.client.CarroModel;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Peças das obras de rua e da falta de luz. ARQUIVO GERADO por {@code arte_fonte/imprevistos_3d.py}. */
final class ImprevistosPecas {
	private ImprevistosPecas() {
	}

	/** Modelo → as quatro camadas (pintura, casco, vidro, luz). */
	static Map<String, List<Supplier<LayerDefinition>>> todas() {
		Map<String, List<Supplier<LayerDefinition>>> m = new LinkedHashMap<>();
		m.put("rua_esteira", List.of(ImprevistosPecas::rua_esteira_pintura, ImprevistosPecas::rua_esteira_casco, ImprevistosPecas::rua_esteira_vidro, ImprevistosPecas::rua_esteira_luz));
		m.put("rua_torre", List.of(ImprevistosPecas::rua_torre_pintura, ImprevistosPecas::rua_torre_casco, ImprevistosPecas::rua_torre_vidro, ImprevistosPecas::rua_torre_luz));
		m.put("rua_lanca", List.of(ImprevistosPecas::rua_lanca_pintura, ImprevistosPecas::rua_lanca_casco, ImprevistosPecas::rua_lanca_vidro, ImprevistosPecas::rua_lanca_luz));
		m.put("rua_braco", List.of(ImprevistosPecas::rua_braco_pintura, ImprevistosPecas::rua_braco_casco, ImprevistosPecas::rua_braco_vidro, ImprevistosPecas::rua_braco_luz));
		m.put("rua_cacamba", List.of(ImprevistosPecas::rua_cacamba_pintura, ImprevistosPecas::rua_cacamba_casco, ImprevistosPecas::rua_cacamba_vidro, ImprevistosPecas::rua_cacamba_luz));
		m.put("rua_rolo", List.of(ImprevistosPecas::rua_rolo_pintura, ImprevistosPecas::rua_rolo_casco, ImprevistosPecas::rua_rolo_vidro, ImprevistosPecas::rua_rolo_luz));
		m.put("rua_passarela", List.of(ImprevistosPecas::rua_passarela_pintura, ImprevistosPecas::rua_passarela_casco, ImprevistosPecas::rua_passarela_vidro, ImprevistosPecas::rua_passarela_luz));
		m.put("rua_monte", List.of(ImprevistosPecas::rua_monte_pintura, ImprevistosPecas::rua_monte_casco, ImprevistosPecas::rua_monte_vidro, ImprevistosPecas::rua_monte_luz));
		m.put("rua_canos", List.of(ImprevistosPecas::rua_canos_pintura, ImprevistosPecas::rua_canos_casco, ImprevistosPecas::rua_canos_vidro, ImprevistosPecas::rua_canos_luz));
		m.put("rua_marca", List.of(ImprevistosPecas::rua_marca_pintura, ImprevistosPecas::rua_marca_casco, ImprevistosPecas::rua_marca_vidro, ImprevistosPecas::rua_marca_luz));
		m.put("rua_pare", List.of(ImprevistosPecas::rua_pare_pintura, ImprevistosPecas::rua_pare_casco, ImprevistosPecas::rua_pare_vidro, ImprevistosPecas::rua_pare_luz));
		m.put("rua_siga", List.of(ImprevistosPecas::rua_siga_pintura, ImprevistosPecas::rua_siga_casco, ImprevistosPecas::rua_siga_vidro, ImprevistosPecas::rua_siga_luz));
		m.put("rua_balizador", List.of(ImprevistosPecas::rua_balizador_pintura, ImprevistosPecas::rua_balizador_casco, ImprevistosPecas::rua_balizador_vidro, ImprevistosPecas::rua_balizador_luz));
		m.put("rua_apoio", List.of(ImprevistosPecas::rua_apoio_pintura, ImprevistosPecas::rua_apoio_casco, ImprevistosPecas::rua_apoio_vidro, ImprevistosPecas::rua_apoio_luz));
		m.put("rua_vela", List.of(ImprevistosPecas::rua_vela_pintura, ImprevistosPecas::rua_vela_casco, ImprevistosPecas::rua_vela_vidro, ImprevistosPecas::rua_vela_luz));
		m.put("rua_lampiao", List.of(ImprevistosPecas::rua_lampiao_pintura, ImprevistosPecas::rua_lampiao_casco, ImprevistosPecas::rua_lampiao_vidro, ImprevistosPecas::rua_lampiao_luz));
		m.put("rua_gerador", List.of(ImprevistosPecas::rua_gerador_pintura, ImprevistosPecas::rua_gerador_casco, ImprevistosPecas::rua_gerador_vidro, ImprevistosPecas::rua_gerador_luz));
		m.put("rua_transformador", List.of(ImprevistosPecas::rua_transformador_pintura, ImprevistosPecas::rua_transformador_casco, ImprevistosPecas::rua_transformador_vidro, ImprevistosPecas::rua_transformador_luz));
		m.put("rua_cesto", List.of(ImprevistosPecas::rua_cesto_pintura, ImprevistosPecas::rua_cesto_casco, ImprevistosPecas::rua_cesto_vidro, ImprevistosPecas::rua_cesto_luz));
		m.put("rua_termica", List.of(ImprevistosPecas::rua_termica_pintura, ImprevistosPecas::rua_termica_casco, ImprevistosPecas::rua_termica_vidro, ImprevistosPecas::rua_termica_luz));
		m.put("caminhao_luz", List.of(ImprevistosPecas::caminhao_luz_pintura, ImprevistosPecas::caminhao_luz_casco, ImprevistosPecas::caminhao_luz_vidro, ImprevistosPecas::caminhao_luz_luz));
		m.put("rua_elevador", List.of(ImprevistosPecas::rua_elevador_pintura, ImprevistosPecas::rua_elevador_casco, ImprevistosPecas::rua_elevador_vidro, ImprevistosPecas::rua_elevador_luz));
		m.put("rua_elevador_aberto", List.of(ImprevistosPecas::rua_elevador_aberto_pintura, ImprevistosPecas::rua_elevador_aberto_casco, ImprevistosPecas::rua_elevador_aberto_vidro, ImprevistosPecas::rua_elevador_aberto_luz));
		return m;
	}

	private static LayerDefinition rua_esteira_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_esteira_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "l-1", 0, 0, false, -17F, 1F, -23F, 8F, 9F, 46F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "lb-1", 108, 0, false, -16.9F, 0F, -20F, 7.8F, 11F, 40F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "l1", 0, 0, false, 9F, 1F, -23F, 8F, 9F, 46F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "lb1", 108, 0, false, 9.1F, 0F, -20F, 7.8F, 11F, 40F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "eixo", 0, 55, false, -10F, 3F, -11F, 20F, 6F, 22F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "coroa0", 84, 55, false, -9F, -1.5F, -3.75F, 18F, 3F, 7.5F, 0F, 10F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "coroa1", 84, 55, false, -9F, -1.5F, -3.75F, 18F, 3F, 7.5F, 0F, 10F, 0F, 0F, 0.7854F, 0F);
		CarroModel.p(r, "coroa2", 84, 55, false, -9F, -1.5F, -3.75F, 18F, 3F, 7.5F, 0F, 10F, 0F, 0F, 1.5708F, 0F);
		CarroModel.p(r, "coroa3", 84, 55, false, -9F, -1.5F, -3.75F, 18F, 3F, 7.5F, 0F, 10F, 0F, 0F, 2.3562F, 0F);
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_esteira_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_esteira_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_torre_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_torre_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "base", 0, 0, false, -15F, 0F, -14F, 30F, 11F, 32F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "peso", 58, 43, false, -14F, 1F, 18F, 28F, 9F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "motor", 0, 43, false, 0F, 11F, 2F, 14F, 4F, 15F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "escape", 148, 43, false, 9F, 15F, 11F, 2.5F, 7F, 2.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "cabine", 124, 0, false, -14.5F, 11F, -13F, 13F, 19F, 18F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "teto", 186, 0, false, -15F, 30F, -14F, 14F, 1.5F, 20F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "banco", 124, 43, false, -12F, 11.5F, -2F, 8F, 9F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "giro", 158, 43, false, -9.5F, 31.5F, -2F, 3F, 3F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_torre_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "cabine", 124, 0, false, -14.5F, 11F, -13F, 13F, 19F, 18F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_torre_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "giro", 158, 43, false, -9.5F, 31.5F, -2F, 3F, 3F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_lanca_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_lanca_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "viga", 0, 0, false, -3F, -3.5F, -44F, 6F, 7F, 46F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pistao", 104, 0, false, -1F, 3.5F, -30.8F, 2F, 2F, 24.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pino0", 157, 0, false, -4F, -4.34F, -2F, 8F, 9F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pino1", 157, 0, false, -4F, -4.34F, -2F, 8F, 9F, 4F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		CarroModel.p(r, "pino2", 157, 0, false, -4F, -4.34F, -2F, 8F, 9F, 4F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		CarroModel.p(r, "pino3", 157, 0, false, -4F, -4.34F, -2F, 8F, 9F, 4F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		CarroModel.p(r, "ponta0", 181, 0, false, -3.8F, -3.5F, -1.5F, 8F, 7F, 3F, 0F, 0F, -44F, 0F, 0F, 0F);
		CarroModel.p(r, "ponta1", 181, 0, false, -3.8F, -3.5F, -1.5F, 8F, 7F, 3F, 0F, 0F, -44F, 0.7854F, 0F, 0F);
		CarroModel.p(r, "ponta2", 181, 0, false, -3.8F, -3.5F, -1.5F, 8F, 7F, 3F, 0F, 0F, -44F, 1.5708F, 0F, 0F);
		CarroModel.p(r, "ponta3", 181, 0, false, -3.8F, -3.5F, -1.5F, 8F, 7F, 3F, 0F, 0F, -44F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_lanca_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_lanca_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_braco_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_braco_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "viga", 0, 0, false, -2.5F, -2.75F, -34F, 5F, 5.5F, 36F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pistao", 82, 0, false, -1F, 2.75F, -23.8F, 2F, 2F, 18.7F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pino0", 124, 0, false, -3.5F, -3.41F, -1.5F, 7F, 7F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pino1", 124, 0, false, -3.5F, -3.41F, -1.5F, 7F, 7F, 3F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		CarroModel.p(r, "pino2", 124, 0, false, -3.5F, -3.41F, -1.5F, 7F, 7F, 3F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		CarroModel.p(r, "pino3", 124, 0, false, -3.5F, -3.41F, -1.5F, 7F, 7F, 3F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		CarroModel.p(r, "ponta0", 144, 0, false, -3.3F, -2.75F, -1.25F, 7F, 5.5F, 2.5F, 0F, 0F, -34F, 0F, 0F, 0F);
		CarroModel.p(r, "ponta1", 144, 0, false, -3.3F, -2.75F, -1.25F, 7F, 5.5F, 2.5F, 0F, 0F, -34F, 0.7854F, 0F, 0F);
		CarroModel.p(r, "ponta2", 144, 0, false, -3.3F, -2.75F, -1.25F, 7F, 5.5F, 2.5F, 0F, 0F, -34F, 1.5708F, 0F, 0F);
		CarroModel.p(r, "ponta3", 144, 0, false, -3.3F, -2.75F, -1.25F, 7F, 5.5F, 2.5F, 0F, 0F, -34F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_braco_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_braco_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_cacamba_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_cacamba_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "costas", 64, 0, false, -7F, -11F, -1.5F, 14F, 12F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "fundo", 0, 18, false, -7F, -12F, 0.5F, 14F, 2F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "lado-1", 0, 0, false, -7F, -11F, 0.4F, 1F, 8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "lado1", 0, 0, false, 6F, -11F, 0.4F, 1F, 8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "d0", 50, 18, false, -6F, -11.8F, 11F, 1.4F, 1.2F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "d1", 50, 18, false, -2.4F, -11.8F, 11F, 1.4F, 1.2F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "d2", 50, 18, false, 1.2F, -11.8F, 11F, 1.4F, 1.2F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "d3", 50, 18, false, 4.8F, -11.8F, 11F, 1.4F, 1.2F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "terra", 22, 0, false, -6F, -10F, 0.6F, 12F, 5F, 9F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_cacamba_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_cacamba_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_rolo_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_rolo_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "tambor0", 0, 35, false, -13F, -9F, -3.75F, 26F, 18F, 7.5F, 0F, 9F, -17F, 0F, 0F, 0F);
		CarroModel.p(r, "tambor1", 0, 35, false, -13F, -9F, -3.75F, 26F, 18F, 7.5F, 0F, 9F, -17F, 0.7854F, 0F, 0F);
		CarroModel.p(r, "tambor2", 0, 35, false, -13F, -9F, -3.75F, 26F, 18F, 7.5F, 0F, 9F, -17F, 1.5708F, 0F, 0F);
		CarroModel.p(r, "tambor3", 0, 35, false, -13F, -9F, -3.75F, 26F, 18F, 7.5F, 0F, 9F, -17F, 2.3562F, 0F, 0F);
		CarroModel.p(r, "pneu-10", 180, 35, false, -3F, -8F, -3.5F, 6F, 16F, 7F, -10F, 8F, 15F, 0F, 0F, 0F);
		CarroModel.p(r, "pneu-11", 180, 35, false, -3F, -8F, -3.5F, 6F, 16F, 7F, -10F, 8F, 15F, 0.7854F, 0F, 0F);
		CarroModel.p(r, "pneu-12", 180, 35, false, -3F, -8F, -3.5F, 6F, 16F, 7F, -10F, 8F, 15F, 1.5708F, 0F, 0F);
		CarroModel.p(r, "pneu-13", 180, 35, false, -3F, -8F, -3.5F, 6F, 16F, 7F, -10F, 8F, 15F, 2.3562F, 0F, 0F);
		CarroModel.p(r, "garfo-1", 67, 35, false, -14.8F, 8F, -20F, 1.6F, 7F, 18F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pneu10", 206, 35, false, -3F, -8F, -3.5F, 6F, 16F, 7F, 10F, 8F, 15F, 0F, 0F, 0F);
		CarroModel.p(r, "pneu11", 206, 35, false, -3F, -8F, -3.5F, 6F, 16F, 7F, 10F, 8F, 15F, 0.7854F, 0F, 0F);
		CarroModel.p(r, "pneu12", 206, 35, false, -3F, -8F, -3.5F, 6F, 16F, 7F, 10F, 8F, 15F, 1.5708F, 0F, 0F);
		CarroModel.p(r, "pneu13", 206, 35, false, -3F, -8F, -3.5F, 6F, 16F, 7F, 10F, 8F, 15F, 2.3562F, 0F, 0F);
		CarroModel.p(r, "garfo1", 67, 35, false, 13.2F, 8F, -20F, 1.6F, 7F, 18F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "travessa", 102, 61, false, -14F, 14F, -10F, 28F, 3F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "chassi", 0, 0, false, -6F, 9F, -9F, 12F, 5F, 30F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "motor", 112, 35, false, -10F, 14F, 8F, 20F, 10F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "piso", 0, 61, false, -10F, 13F, -6F, 20F, 1.5F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "assento", 68, 61, false, -4F, 14.5F, 2F, 8F, 4F, 6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "volante", 178, 61, false, -3F, 20F, -4.5F, 6F, 1F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "coluna", 96, 61, false, -0.7F, 14F, -5F, 1.4F, 7F, 1.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "col-9-5", 107, 35, false, -9.6F, 14F, -5.6F, 1.2F, 23F, 1.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "col-920", 107, 35, false, -9.6F, 14F, 19.4F, 1.2F, 23F, 1.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "col9-5", 107, 35, false, 8.4F, 14F, -5.6F, 1.2F, 23F, 1.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "col920", 107, 35, false, 8.4F, 14F, 19.4F, 1.2F, 23F, 1.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "toldo", 84, 0, false, -11F, 37F, -8F, 22F, 1.5F, 31F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "giro", 166, 61, false, -1.5F, 38.5F, 6F, 3F, 3F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_rolo_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_rolo_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "giro", 166, 61, false, -1.5F, 38.5F, 6F, 3F, 3F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_passarela_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition rua_passarela_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "poste0", 0, 163, false, -16F, 0F, -23F, 2F, 43F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "viga0", 16, 163, false, -16F, 41F, -23F, 32F, 2F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "poste1", 0, 163, false, -16F, 0F, 21F, 2F, 43F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "viga1", 16, 163, false, -16F, 41F, 21F, 32F, 2F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "tabua0", 85, 0, false, -15.8F, 6F, -24F, 1.6F, 5F, 48F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "tabua1", 85, 0, false, -15.8F, 17F, -24F, 1.6F, 5F, 48F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "tela", 0, 0, false, -15.2F, 22F, -21F, 0.5F, 19F, 42F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "teto", 0, 113, false, -16.5F, 43F, -24F, 33F, 1.5F, 48F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "testeira", 0, 61, false, -17F, 40.5F, -24F, 1F, 4F, 48F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "fio", 162, 113, false, -13F, 41.6F, -22F, 0.5F, 0.5F, 44F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "lamp0", 8, 163, false, -13.8F, 39.4F, -15F, 2F, 2.2F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "lamp1", 8, 163, false, -13.8F, 39.4F, -1F, 2F, 2.2F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "lamp2", 8, 163, false, -13.8F, 39.4F, 13F, 2F, 2.2F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition rua_passarela_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition rua_passarela_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "lamp0", 8, 163, false, -13.8F, 39.4F, -15F, 2F, 2.2F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "lamp1", 8, 163, false, -13.8F, 39.4F, -1F, 2F, 2.2F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "lamp2", 8, 163, false, -13.8F, 39.4F, 13F, 2F, 2.2F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition rua_monte_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_monte_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "m0", 0, 0, false, -17F, 0F, -14F, 34F, 7F, 28F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "m1", 130, 0, false, -13F, 0F, -10F, 26F, 6F, 20F, 1F, 6F, -1F, 0F, 0.4F, 0F);
		CarroModel.p(r, "m2", 0, 35, false, -8.5F, 0F, -6.5F, 17F, 6F, 13F, -1F, 11F, 1F, 0F, 0.9F, 0F);
		CarroModel.p(r, "m3", 60, 35, false, -4.5F, 0F, -4F, 9F, 4F, 8F, 0F, 16F, 0F, 0F, 0.3F, 0F);
		CarroModel.p(r, "p0", 94, 35, false, 14F, 0F, 6F, 6F, 3.6F, 6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "p1", 118, 35, false, -20.5F, 0F, -10.5F, 5F, 3F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "p2", 138, 35, false, 9.5F, 0F, -17.5F, 5F, 3F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "p3", 158, 35, false, -14F, 0F, 13F, 4F, 2.4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pa", 124, 0, false, -1F, 0F, -0.6F, 1.6F, 26F, 1.2F, 6F, 12F, 2F, 0.35F, 0F, -0.3F);
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_monte_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_monte_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_canos_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition rua_canos_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "cano0", 0, 0, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, -9F, 3.2F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "cano1", 0, 0, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, -9F, 3.2F, 0F, 0F, 0F, 0.7854F);
		CarroModel.p(r, "cano2", 0, 0, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, -9F, 3.2F, 0F, 0F, 0F, 1.5708F);
		CarroModel.p(r, "cano3", 0, 0, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, -9F, 3.2F, 0F, 0F, 0F, 2.3562F);
		CarroModel.p(r, "cano1_0", 100, 0, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, -2.6F, 3.2F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "cano1_1", 100, 0, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, -2.6F, 3.2F, 0F, 0F, 0F, 0.7854F);
		CarroModel.p(r, "cano1_2", 100, 0, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, -2.6F, 3.2F, 0F, 0F, 0F, 1.5708F);
		CarroModel.p(r, "cano1_3", 100, 0, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, -2.6F, 3.2F, 0F, 0F, 0F, 2.3562F);
		CarroModel.p(r, "cano2_0", 0, 47, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, 3.8F, 3.2F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "cano2_1", 0, 47, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, 3.8F, 3.2F, 0F, 0F, 0F, 0.7854F);
		CarroModel.p(r, "cano2_2", 0, 47, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, 3.8F, 3.2F, 0F, 0F, 0F, 1.5708F);
		CarroModel.p(r, "cano2_3", 0, 47, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, 3.8F, 3.2F, 0F, 0F, 0F, 2.3562F);
		CarroModel.p(r, "cano3_0", 100, 47, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, -5.8F, 8.6F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "cano3_1", 100, 47, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, -5.8F, 8.6F, 0F, 0F, 0F, 0.7854F);
		CarroModel.p(r, "cano3_2", 100, 47, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, -5.8F, 8.6F, 0F, 0F, 0F, 1.5708F);
		CarroModel.p(r, "cano3_3", 100, 47, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, -5.8F, 8.6F, 0F, 0F, 0F, 2.3562F);
		CarroModel.p(r, "cano4_0", 0, 94, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, 0.6F, 8.6F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "cano4_1", 0, 94, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, 0.6F, 8.6F, 0F, 0F, 0F, 0.7854F);
		CarroModel.p(r, "cano4_2", 0, 94, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, 0.6F, 8.6F, 0F, 0F, 0F, 1.5708F);
		CarroModel.p(r, "cano4_3", 0, 94, false, -3F, -1.25F, -22F, 6F, 2.5F, 44F, 0.6F, 8.6F, 0F, 0F, 0F, 2.3562F);
		CarroModel.p(r, "calco-14", 100, 94, false, -14F, 0F, -15.5F, 22F, 1F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "calco14", 100, 94, false, -14F, 0F, 12.5F, 22F, 1F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition rua_canos_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition rua_canos_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 256);
	}

	private static LayerDefinition rua_marca_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_marca_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "anel", 0, 0, false, -9F, 0.3F, -9F, 18F, 0.2F, 18F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "seta0", 115, 0, false, -1.2F, 14F, -0.5F, 2.4F, 1.5F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "seta1", 104, 0, false, -2.1F, 15.5F, -0.5F, 4.2F, 1.5F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "seta2", 90, 0, false, -3F, 17F, -0.5F, 6F, 1.5F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "seta3", 72, 0, false, -3.9F, 18.5F, -0.5F, 7.8F, 1.5F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_marca_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_marca_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "anel", 0, 0, false, -9F, 0.3F, -9F, 18F, 0.2F, 18F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "seta0", 115, 0, false, -1.2F, 14F, -0.5F, 2.4F, 1.5F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "seta1", 104, 0, false, -2.1F, 15.5F, -0.5F, 4.2F, 1.5F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "seta2", 90, 0, false, -3F, 17F, -0.5F, 6F, 1.5F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "seta3", 72, 0, false, -3.9F, 18.5F, -0.5F, 7.8F, 1.5F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_pare_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_pare_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "disco", 5, 0, false, -8.5F, 24.5F, -0.5F, 17F, 17F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "haste", 0, 0, false, -0.6F, 0F, -0.6F, 1.2F, 25F, 1.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_pare_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_pare_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_siga_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_siga_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "disco", 5, 0, false, -8.5F, 24.5F, -0.5F, 17F, 17F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "haste", 0, 0, false, -0.6F, 0F, -0.6F, 1.2F, 25F, 1.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_siga_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_siga_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_balizador_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition rua_balizador_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "base", 12, 0, false, -4F, 0F, -4F, 8F, 2F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "haste", 0, 0, false, -1.5F, 2F, -1.5F, 3F, 14F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "luz", 44, 0, false, -2F, 16F, -2F, 4F, 5F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "tampa", 0, 17, false, -1.5F, 21F, -1.5F, 3F, 1F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition rua_balizador_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition rua_balizador_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "luz", 44, 0, false, -2F, 16F, -2F, 4F, 5F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition rua_apoio_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_apoio_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "tampo", 0, 0, false, -14F, 11F, -7F, 28F, 1.5F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pe-12-5", 0, 16, false, -12.8F, 0F, -5.8F, 1.6F, 11F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pe-125", 0, 16, false, -12.8F, 0F, 4.2F, 1.6F, 11F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pe12-5", 0, 16, false, 11.2F, 0F, -5.8F, 1.6F, 11F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pe125", 0, 16, false, 11.2F, 0F, 4.2F, 1.6F, 11F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "termica", 84, 0, false, -12F, 12.5F, -4F, 11F, 8F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "caixa", 7, 16, false, 2F, 12.5F, -3F, 10F, 5F, 6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "alca", 39, 16, false, 5F, 17.5F, -0.5F, 4F, 1.5F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_apoio_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_apoio_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 64);
	}

	private static LayerDefinition rua_vela_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 64, 32);
	}

	private static LayerDefinition rua_vela_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "pires", 8, 0, false, -2.5F, 0F, -2.5F, 5F, 0.6F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "cera", 0, 0, false, -1F, 0.6F, -1F, 2F, 5F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pavio", 33, 0, false, -0.25F, 5.6F, -0.25F, 0.5F, 0.8F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "chama", 28, 0, false, -0.6F, 6.2F, -0.6F, 1.2F, 2.4F, 1.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 64, 32);
	}

	private static LayerDefinition rua_vela_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 64, 32);
	}

	private static LayerDefinition rua_vela_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "chama", 28, 0, false, -0.6F, 6.2F, -0.6F, 1.2F, 2.4F, 1.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 64, 32);
	}

	private static LayerDefinition rua_lampiao_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition rua_lampiao_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "base", 21, 0, false, -3F, 0F, -3F, 6F, 3F, 6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "luz", 45, 0, false, -1.6F, 3F, -1.6F, 3.2F, 5F, 3.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "tampa", 0, 12, false, -3F, 9F, -3F, 6F, 1.5F, 6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "alca-1", 24, 12, false, -3.3F, 9F, -0.3F, 0.6F, 5F, 0.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "alca1", 24, 12, false, 2.7F, 9F, -0.3F, 0.6F, 5F, 0.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "punho", 27, 12, false, -3F, 13.6F, -0.4F, 6F, 0.8F, 0.8F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition rua_lampiao_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "vidro", 0, 0, false, -2.6F, 3F, -2.6F, 5.2F, 6F, 5.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition rua_lampiao_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "luz", 45, 0, false, -1.6F, 3F, -1.6F, 3.2F, 5F, 3.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition rua_gerador_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_gerador_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "corpo", 0, 0, false, -15F, 3F, -8F, 30F, 13F, 16F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "tanque", 124, 0, false, -10F, 16F, -5F, 16F, 4F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "escape", 176, 0, false, 9F, 16F, 2F, 3F, 8F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "led", 188, 0, false, 6F, 10F, -8.4F, 1.4F, 1.4F, 0.8F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pe-13", 92, 0, false, -13F, 0F, -7F, 2F, 3F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pe11", 92, 0, false, 11F, 0F, -7F, 2F, 3F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_gerador_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_gerador_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "led", 188, 0, false, 6F, 10F, -8.4F, 1.4F, 1.4F, 0.8F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 64);
	}

	private static LayerDefinition rua_transformador_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 128);
	}

	private static LayerDefinition rua_transformador_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "corpo", 0, 0, false, -12F, 2F, -6F, 24F, 27F, 12F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "base", 0, 39, false, -13F, 0F, -7F, 26F, 2F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "teto", 0, 55, false, -13F, 29F, -7F, 26F, 2F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 128, 128);
	}

	private static LayerDefinition rua_transformador_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 128);
	}

	private static LayerDefinition rua_transformador_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 128, 128);
	}

	private static LayerDefinition rua_cesto_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_cesto_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "braco1", 0, 0, false, -2F, 0F, -2F, 4F, 37F, 4F, 0F, 26F, 40F, -0.5124F, 0F, 0F);
		CarroModel.p(r, "braco2", 46, 0, false, -1.75F, 0F, -1.75F, 3.5F, 17.5F, 3.5F, 0F, 58F, 22F, -1.6879F, 0F, 0F);
		CarroModel.p(r, "junta0", 178, 0, false, -3F, -3F, -1.25F, 6F, 6F, 2.5F, 0F, 58F, 22F, 0F, 0F, 0F);
		CarroModel.p(r, "junta1", 178, 0, false, -3F, -3F, -1.25F, 6F, 6F, 2.5F, 0F, 58F, 22F, 0.7854F, 0F, 0F);
		CarroModel.p(r, "junta2", 178, 0, false, -3F, -3F, -1.25F, 6F, 6F, 2.5F, 0F, 58F, 22F, 1.5708F, 0F, 0F);
		CarroModel.p(r, "junta3", 178, 0, false, -3F, -3F, -1.25F, 6F, 6F, 2.5F, 0F, 58F, 22F, 2.3562F, 0F, 0F);
		CarroModel.p(r, "coluna", 60, 0, false, -4F, 18F, 37F, 8F, 9F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "lx-1", 16, 0, false, -7.5F, 44F, -7F, 1F, 13F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "lz-1", 148, 0, false, -7F, 44F, -7F, 14F, 13F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "lx1", 16, 0, false, 6.5F, 44F, -7F, 1F, 13F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "lz1", 148, 0, false, -7F, 44F, 6F, 14F, 13F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "fundo", 92, 0, false, -7F, 43F, -7F, 14F, 1F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_cesto_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_cesto_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_termica_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition rua_termica_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "corpo", 0, 0, false, -6F, 0F, -4F, 12F, 7F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "tampa", 0, 15, false, -6.5F, 7F, -4.5F, 13F, 2.5F, 9F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "alca", 44, 15, false, -4F, 9.5F, -0.5F, 8F, 1F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition rua_termica_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition rua_termica_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 64, 64);
	}

	private static LayerDefinition caminhao_luz_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "frente0", 282, 179, false, -15.5F, -1F, -9.5F, 31F, 1F, 19F, 0F, 12.5F, -60F, -1.5708F, 0F, 0F);
		CarroModel.p(r, "testa", 241, 205, false, -15.25F, -1F, -3.25F, 30.5F, 1F, 6.5F, 0F, 39.5F, -56.7F, -0.9736F, 0F, 0F);
		CarroModel.p(r, "teto", 172, 179, false, -16F, -1F, -11.5F, 32F, 1F, 23F, 0F, 42F, -43.5F, 0F, 0F, 0F);
		CarroModel.p(r, "fundo", 0, 47, false, -16F, -1F, -19.5F, 32F, 1F, 39F, 0F, 22.5F, -32F, 1.5708F, 0F, 0F);
		CarroModel.p(r, "quinafd", 446, 205, false, -9.5F, -1F, -1.5F, 19F, 1F, 3F, 16.2F, 12.5F, -59F, -0.6747F, 0F, -1.5708F);
		CarroModel.p(r, "quinafe", 446, 205, true, -9.5F, -1F, -1.5F, 19F, 1F, 3F, -16.2F, 12.5F, -59F, -0.6747F, 0F, 1.5708F);
		CarroModel.p(r, "colunad", 408, 205, false, -7.75F, -1F, -1.75F, 15.5F, 1F, 3.5F, 16.1F, 29.5F, -58.4F, -0.7843F, 0.0466F, -1.5242F);
		CarroModel.p(r, "colunae", 408, 205, true, -7.75F, -1F, -1.75F, 15.5F, 1F, 3.5F, -16.1F, 29.5F, -58.4F, -0.7843F, -0.0466F, 1.5242F);
		CarroModel.p(r, "ladod", 313, 149, false, -17F, -1F, -13F, 34F, 1F, 26F, 17F, 20F, -45F, 0F, 0F, -1.5708F);
		CarroModel.p(r, "ladoe", 313, 149, true, -17F, -1F, -13F, 34F, 1F, 26F, -17F, 20F, -45F, 0F, 0F, 1.5708F);
		CarroModel.p(r, "lado_cimad", 110, 179, false, -3F, -1F, -12.5F, 6F, 1F, 25F, 16.04F, 39.5F, -44.48F, -0.0194F, 0.0075F, -1.2042F);
		CarroModel.p(r, "lado_cimae", 110, 179, true, -3F, -1F, -12.5F, 6F, 1F, 25F, -16.04F, 39.5F, -44.48F, -0.0194F, -0.0075F, 1.2042F);
		CarroModel.p(r, "quebra_sol", 341, 205, false, -14.6F, 37F, -62F, 29.2F, 1F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "baud0", 142, 47, false, -21.5F, -1F, -15F, 43F, 1F, 30F, 18.5F, 33.5F, -14F, 0F, 0F, -1.5708F);
		CarroModel.p(r, "baue0", 288, 47, false, -21.5F, -1F, -15F, 43F, 1F, 30F, -18.5F, 33.5F, -14F, 0F, 0F, 1.5708F);
		CarroModel.p(r, "baud1", 0, 87, false, -21.5F, -1F, -15F, 43F, 1F, 30F, 18.5F, 33.5F, 16F, 0F, 0F, -1.5708F);
		CarroModel.p(r, "baue1", 146, 87, false, -21.5F, -1F, -15F, 43F, 1F, 30F, -18.5F, 33.5F, 16F, 0F, 0F, 1.5708F);
		CarroModel.p(r, "baud2", 268, 118, false, -21.5F, -1F, -14.5F, 43F, 1F, 29F, 18.5F, 33.5F, 45.5F, 0F, 0F, -1.5708F);
		CarroModel.p(r, "baue2", 0, 149, false, -21.5F, -1F, -14.5F, 43F, 1F, 29F, -18.5F, 33.5F, 45.5F, 0F, 0F, 1.5708F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition caminhao_luz_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "frente0", 282, 179, false, -15.5F, -1F, -9.5F, 31F, 1F, 19F, 0F, 12.5F, -60F, -1.5708F, 0F, 0F);
		CarroModel.p(r, "parabrisa", 0, 205, false, -15.5F, -1F, -7.75F, 31F, 1F, 15.5F, 0F, 29.5F, -59.2F, -1.4645F, 0F, 0F);
		CarroModel.p(r, "quinafd", 446, 205, false, -9.5F, -1F, -1.5F, 19F, 1F, 3F, 16.2F, 12.5F, -59F, -0.6747F, 0F, -1.5708F);
		CarroModel.p(r, "quinafe", 446, 205, true, -9.5F, -1F, -1.5F, 19F, 1F, 3F, -16.2F, 12.5F, -59F, -0.6747F, 0F, 1.5708F);
		CarroModel.p(r, "ladod", 313, 149, false, -17F, -1F, -13F, 34F, 1F, 26F, 17F, 20F, -45F, 0F, 0F, -1.5708F);
		CarroModel.p(r, "ladoe", 313, 149, true, -17F, -1F, -13F, 34F, 1F, 26F, -17F, 20F, -45F, 0F, 0F, 1.5708F);
		CarroModel.p(r, "pisoc", 0, 179, false, -15F, 8F, -58F, 30F, 1F, 25F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "painel", 119, 205, false, -15F, 14F, -57.6F, 30F, 7.6F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "volante", 315, 205, false, -3.4F, -3.4F, -0.5F, 6.8F, 6.8F, 1F, -8F, 23F, -50F, -0.8F, 0F, 0F);
		CarroModel.p(r, "assentoe", 189, 205, false, -13.5F, 12F, -45F, 11F, 1.8F, 9F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "encostoe", 93, 205, false, -5.5F, 0F, 0F, 11F, 14F, 1.6F, -8F, 13.4F, -36F, 0.06F, 0F, 0F);
		CarroModel.p(r, "assentod", 189, 205, false, 2.5F, 12F, -45F, 11F, 1.8F, 9F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "encostod", 93, 205, false, -5.5F, 0F, 0F, 11F, 14F, 1.6F, 8F, 13.4F, -36F, 0.06F, 0F, 0F);
		CarroModel.p(r, "retroe", 331, 205, false, -20.5F, 24F, -59F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "retrod", 331, 205, false, 17.5F, 24F, -59F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "longarina-1", 0, 0, false, -9.5F, 8F, -34F, 3F, 3F, 44F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "longarinat-1", 0, 0, false, -9.5F, 8F, 14F, 3F, 3F, 44F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "tanque-1", 382, 179, false, -16.5F, 5F, -14F, 7F, 6F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "barro-1", 229, 205, false, -17.1F, 3F, 46F, 5F, 8F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "longarina1", 0, 0, false, 6.5F, 8F, -34F, 3F, 3F, 44F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "longarinat1", 0, 0, false, 6.5F, 8F, 14F, 3F, 3F, 44F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "tanque1", 382, 179, false, 9.5F, 5F, -14F, 7F, 6F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "barro1", 229, 205, false, 12.1F, 3F, 46F, 5F, 8F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "r0_face", 276, 149, false, -2.25F, -7F, -7F, 4.5F, 14F, 14F, -14.6F, 7F, -47F, 0F, 0F, 0F);
		CarroModel.p(r, "r0_b0", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, -14.6F, 7F, -47F, 0F, 0F, 0F);
		CarroModel.p(r, "r0_b1", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, -14.6F, 7F, -47F, 0.7854F, 0F, 0F);
		CarroModel.p(r, "r0_b2", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, -14.6F, 7F, -47F, 1.5708F, 0F, 0F);
		CarroModel.p(r, "r0_b3", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, -14.6F, 7F, -47F, 2.3562F, 0F, 0F);
		CarroModel.p(r, "r1_face", 276, 149, false, -2.25F, -7F, -7F, 4.5F, 14F, 14F, 14.6F, 7F, -47F, 0F, 0F, 0F);
		CarroModel.p(r, "r1_b0", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 14.6F, 7F, -47F, 0F, 0F, 0F);
		CarroModel.p(r, "r1_b1", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 14.6F, 7F, -47F, 0.7854F, 0F, 0F);
		CarroModel.p(r, "r1_b2", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 14.6F, 7F, -47F, 1.5708F, 0F, 0F);
		CarroModel.p(r, "r1_b3", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 14.6F, 7F, -47F, 2.3562F, 0F, 0F);
		CarroModel.p(r, "r2_face", 276, 149, false, -2.25F, -7F, -7F, 4.5F, 14F, 14F, -14.6F, 7F, 36F, 0F, 0F, 0F);
		CarroModel.p(r, "r2_b0", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, -14.6F, 7F, 36F, 0F, 0F, 0F);
		CarroModel.p(r, "r2_b1", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, -14.6F, 7F, 36F, 0.7854F, 0F, 0F);
		CarroModel.p(r, "r2_b2", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, -14.6F, 7F, 36F, 1.5708F, 0F, 0F);
		CarroModel.p(r, "r2_b3", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, -14.6F, 7F, 36F, 2.3562F, 0F, 0F);
		CarroModel.p(r, "r3_face", 276, 149, false, -2.25F, -7F, -7F, 4.5F, 14F, 14F, 14.6F, 7F, 36F, 0F, 0F, 0F);
		CarroModel.p(r, "r3_b0", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 14.6F, 7F, 36F, 0F, 0F, 0F);
		CarroModel.p(r, "r3_b1", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 14.6F, 7F, 36F, 0.7854F, 0F, 0F);
		CarroModel.p(r, "r3_b2", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 14.6F, 7F, 36F, 1.5708F, 0F, 0F);
		CarroModel.p(r, "r3_b3", 424, 179, false, -2.2F, -6.97F, -3F, 4.4F, 13.94F, 6F, 14.6F, 7F, 36F, 2.3562F, 0F, 0F);
		CarroModel.p(r, "baud0", 142, 47, false, -21.5F, -1F, -15F, 43F, 1F, 30F, 18.5F, 33.5F, -14F, 0F, 0F, -1.5708F);
		CarroModel.p(r, "baue0", 288, 47, false, -21.5F, -1F, -15F, 43F, 1F, 30F, -18.5F, 33.5F, -14F, 0F, 0F, 1.5708F);
		CarroModel.p(r, "bauteto0", 292, 87, false, -18.5F, -1F, -15F, 37F, 1F, 30F, 0F, 55F, -14F, 0F, 0F, 0F);
		CarroModel.p(r, "baupiso0", 0, 118, false, -18.5F, 11F, -29F, 37F, 1F, 30F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "baud1", 0, 87, false, -21.5F, -1F, -15F, 43F, 1F, 30F, 18.5F, 33.5F, 16F, 0F, 0F, -1.5708F);
		CarroModel.p(r, "baue1", 146, 87, false, -21.5F, -1F, -15F, 43F, 1F, 30F, -18.5F, 33.5F, 16F, 0F, 0F, 1.5708F);
		CarroModel.p(r, "bauteto1", 134, 118, false, -18.5F, -1F, -15F, 37F, 1F, 30F, 0F, 55F, 16F, 0F, 0F, 0F);
		CarroModel.p(r, "baupiso1", 0, 118, false, -18.5F, 11F, 1F, 37F, 1F, 30F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "baud2", 268, 118, false, -21.5F, -1F, -14.5F, 43F, 1F, 29F, 18.5F, 33.5F, 45.5F, 0F, 0F, -1.5708F);
		CarroModel.p(r, "baue2", 0, 149, false, -21.5F, -1F, -14.5F, 43F, 1F, 29F, -18.5F, 33.5F, 45.5F, 0F, 0F, 1.5708F);
		CarroModel.p(r, "bauteto2", 144, 149, false, -18.5F, -1F, -14.5F, 37F, 1F, 29F, 0F, 55F, 45.5F, 0F, 0F, 0F);
		CarroModel.p(r, "baupiso2", 0, 118, false, -18.5F, 11F, 31F, 37F, 1F, 30F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "bau_frente", 94, 0, false, -18.5F, -1F, -21.5F, 37F, 1F, 43F, 0F, 33.5F, -29F, -1.5708F, 0F, 0F);
		CarroModel.p(r, "bau_porta", 254, 0, false, -18.5F, -1F, -21.5F, 37F, 1F, 43F, 0F, 33.5F, 60F, 1.5708F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition caminhao_luz_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "parabrisa", 0, 205, false, -15.5F, -1F, -7.75F, 31F, 1F, 15.5F, 0F, 29.5F, -59.2F, -1.4645F, 0F, 0F);
		CarroModel.p(r, "fundo", 0, 47, false, -16F, -1F, -19.5F, 32F, 1F, 39F, 0F, 22.5F, -32F, 1.5708F, 0F, 0F);
		CarroModel.p(r, "ladod", 313, 149, false, -17F, -1F, -13F, 34F, 1F, 26F, 17F, 20F, -45F, 0F, 0F, -1.5708F);
		CarroModel.p(r, "ladoe", 313, 149, true, -17F, -1F, -13F, 34F, 1F, 26F, -17F, 20F, -45F, 0F, 0F, 1.5708F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition caminhao_luz_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "frente0", 282, 179, false, -15.5F, -1F, -9.5F, 31F, 1F, 19F, 0F, 12.5F, -60F, -1.5708F, 0F, 0F);
		CarroModel.p(r, "quinafd", 446, 205, false, -9.5F, -1F, -1.5F, 19F, 1F, 3F, 16.2F, 12.5F, -59F, -0.6747F, 0F, -1.5708F);
		CarroModel.p(r, "quinafe", 446, 205, true, -9.5F, -1F, -1.5F, 19F, 1F, 3F, -16.2F, 12.5F, -59F, -0.6747F, 0F, 1.5708F);
		CarroModel.p(r, "bau_porta", 254, 0, false, -18.5F, -1F, -21.5F, 37F, 1F, 43F, 0F, 33.5F, 60F, 1.5708F, 0F, 0F);
		CarroModel.p(r, "pisca0", 490, 205, false, -17F, 14F, -61F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pisca1", 490, 205, false, 13.8F, 14F, -61F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pisca2", 490, 205, false, -17F, 14F, 59.6F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "pisca3", 490, 205, false, 13.8F, 14F, 59.6F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	private static LayerDefinition rua_elevador_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_elevador_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "folhas", 10, 0, false, -12F, 0F, -1F, 24F, 36F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "batente-1", 0, 0, false, -15F, 0F, -2F, 3F, 40F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "batente1", 0, 0, false, 12F, 0F, -2F, 3F, 40F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "verga", 60, 0, false, -12F, 36F, -2F, 24F, 4F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "visor", 117, 0, false, -3F, 36.8F, -2.4F, 6F, 2.4F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "botao", 112, 0, false, 12.6F, 19F, -2.6F, 1.8F, 4F, 0.7F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "emergencia", 130, 0, false, 12.9F, 20.4F, -3F, 1.2F, 1.2F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_elevador_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_elevador_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "emergencia", 130, 0, false, 12.9F, 20.4F, -3F, 1.2F, 1.2F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_elevador_aberto_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_elevador_aberto_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "folhas", 10, 0, false, -12F, 0F, -1F, 24F, 36F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "batente-1", 0, 0, false, -15F, 0F, -2F, 3F, 40F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "batente1", 0, 0, false, 12F, 0F, -2F, 3F, 40F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "verga", 60, 0, false, -12F, 36F, -2F, 24F, 4F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "visor", 117, 0, false, -3F, 36.8F, -2.4F, 6F, 2.4F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "botao", 112, 0, false, 12.6F, 19F, -2.6F, 1.8F, 4F, 0.7F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "emergencia", 130, 0, false, 12.9F, 20.4F, -3F, 1.2F, 1.2F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_elevador_aberto_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		return LayerDefinition.create(m, 256, 128);
	}

	private static LayerDefinition rua_elevador_aberto_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		CarroModel.p(r, "visor", 117, 0, false, -3F, 36.8F, -2.4F, 6F, 2.4F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		CarroModel.p(r, "emergencia", 130, 0, false, 12.9F, 20.4F, -3F, 1.2F, 1.2F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 128);
	}
}
