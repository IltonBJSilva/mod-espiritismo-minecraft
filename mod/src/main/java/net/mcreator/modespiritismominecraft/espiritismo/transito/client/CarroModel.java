package net.mcreator.modespiritismominecraft.espiritismo.transito.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * Modelos dos carros. ARQUIVO GERADO por {@code arte_fonte/carros_3d.py} (mude lá e rode o script de novo).
 * y para cima, frente para -z, origem no chão. Quatro camadas com a mesma geometria: pintura (tingida), casco, vidro e luz.
 */
public final class CarroModel extends EntityModel<CarroRenderer.Estado> {
	private final ModelPart[] rodas = new ModelPart[4];
	private final ModelPart luminoso;

	public CarroModel(ModelPart raiz) {
		super(raiz);
		for (int i = 0; i < 4; i++)
			rodas[i] = raiz.getChild("roda" + i);
		luminoso = raiz.hasChild("luminoso") ? raiz.getChild("luminoso") : null;
	}

	@Override
	public void setupAnim(CarroRenderer.Estado e) {
		super.setupAnim(e);
		for (int i = 0; i < 4; i++) {
			rodas[i].xRot = e.giroRodas;
			if (i < 2)
				rodas[i].yRot = e.volante;
		}
		if (luminoso != null)
			luminoso.visible = e.taxi;
	}

	private static PartDefinition roda(PartDefinition r, int i, float x, float y, float z) {
		return r.addOrReplaceChild("roda" + i, CubeListBuilder.create(), PartPose.offset(x, y, z));
	}

	private static void p(PartDefinition r, String nome, int u, int v, boolean espelho, float x, float y, float z, float w, float h, float d, float px, float py, float pz, float rx,
			float ry, float rz) {
		r.addOrReplaceChild(nome, CubeListBuilder.create().texOffs(u, v).mirror(espelho).addBox(x, y, z, w, h, d), PartPose.offsetAndRotation(px, py, pz, rx, ry, rz));
	}

	public static LayerDefinition hatch_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 5.5F, -20.5F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 5.5F, -20.5F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 5.5F, 19.5F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 5.5F, 19.5F);
		p(r, "frente0", 0, 146, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 9.1F, -33F, -1.5708F, 0F, 0F);
		p(r, "capo0", 111, 158, false, -15.25F, -1F, -2.25F, 30.5F, 1F, 4.5F, 0F, 14.6F, -31F, -0.1974F, 0F, 0F);
		p(r, "capo1", 0, 132, false, -15.5F, -1F, -6.25F, 31F, 1F, 12.5F, 0F, 16.2F, -23F, -0.1974F, 0F, 0F);
		p(r, "teto", 0, 49, false, -13F, -1F, -14F, 26F, 1F, 28F, 0F, 28.5F, 7.5F, 0F, 0F, 0F);
		p(r, "luneta", 0, 117, false, -15.25F, -1F, -7F, 30.5F, 1F, 14F, 0F, 23.45F, 26F, 0.8429F, 0F, 0F);
		p(r, "costas0", 0, 165, false, -15.25F, -1F, -1.75F, 30.5F, 1F, 3.5F, 0F, 17.1F, 31.25F, 1.0475F, 0F, 0F);
		p(r, "costas", 87, 132, false, -14.25F, -1F, -6F, 28.5F, 1F, 12F, 0F, 9.9F, 32F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 64, 158, false, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, 14.5577F, 9.3016F, -30.9838F, -0.445F, -0.0813F, -1.5321F);
		p(r, "quinafe", 64, 158, true, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, -14.5577F, 9.3016F, -30.9838F, -0.445F, 0.0813F, 1.5321F);
		p(r, "paralamad", 147, 117, false, -6.75F, -1F, -6.75F, 13.5F, 1F, 13.5F, 15.5F, 10.1059F, -22.9406F, 0F, -0.0997F, -1.5708F);
		p(r, "paralamae", 147, 117, true, -6.75F, -1F, -6.75F, 13.5F, 1F, 13.5F, -15.5F, 10.1059F, -22.9406F, 0F, 0.0997F, 1.5708F);
		p(r, "portasd", 119, 0, false, -7F, -1F, -14.25F, 14F, 1F, 28.5F, 15.5F, 10.85F, -2.9984F, 0F, -0.0107F, -1.5708F);
		p(r, "portase", 119, 0, true, -7F, -1F, -14.25F, 14F, 1F, 28.5F, -15.5F, 10.85F, -2.9984F, 0F, 0.0107F, 1.5708F);
		p(r, "traseirad", 103, 78, false, -7F, -1F, -9.25F, 14F, 1F, 18.5F, 15.5F, 10.85F, 19.9975F, 0F, 0.0167F, -1.5708F);
		p(r, "traseirae", 103, 78, true, -7F, -1F, -9.25F, 14F, 1F, 18.5F, -15.5F, 10.85F, 19.9975F, 0F, -0.0167F, 1.5708F);
		p(r, "quinatd", 215, 146, false, -6.75F, -1F, -3.25F, 13.5F, 1F, 6.5F, 14.8867F, 10.3226F, 30.4153F, 0.4196F, 0.2198F, -1.4738F);
		p(r, "quinate", 215, 146, true, -6.75F, -1F, -3.25F, 13.5F, 1F, 6.5F, -14.8867F, 10.3226F, 30.4153F, 0.4196F, -0.2198F, 1.4738F);
		p(r, "cabined", 0, 0, false, -5.75F, -1F, -24F, 11.5F, 1F, 48F, 14.25F, 23.1941F, 6.6799F, -0.003F, -0.0129F, -1.3389F);
		p(r, "cabinee", 0, 0, true, -5.75F, -1F, -24F, 11.5F, 1F, 48F, -14.25F, 23.1941F, 6.6799F, -0.003F, 0.0129F, 1.3389F);
		p(r, "retroe", 68, 165, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, -16.8F, 17.6F, -14F, 0F, 0F, 0F);
		p(r, "retrod", 68, 165, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, 16.8F, 17.6F, -14F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition hatch_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 5.5F, -20.5F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 5.5F, -20.5F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 5.5F, 19.5F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 5.5F, 19.5F);
		p(r, "frente0", 0, 146, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 9.1F, -33F, -1.5708F, 0F, 0F);
		p(r, "parabrisa", 0, 100, false, -15.25F, -1F, -7.75F, 30.5F, 1F, 15.5F, 0F, 22.95F, -11.75F, -0.8132F, 0F, 0F);
		p(r, "teto", 0, 49, false, -13F, -1F, -14F, 26F, 1F, 28F, 0F, 28.5F, 7.5F, 0F, 0F, 0F);
		p(r, "luneta", 0, 117, false, -15.25F, -1F, -7F, 30.5F, 1F, 14F, 0F, 23.45F, 26F, 0.8429F, 0F, 0F);
		p(r, "costas", 87, 132, false, -14.25F, -1F, -6F, 28.5F, 1F, 12F, 0F, 9.9F, 32F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 64, 158, false, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, 14.5577F, 9.3016F, -30.9838F, -0.445F, -0.0813F, -1.5321F);
		p(r, "quinafe", 64, 158, true, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, -14.5577F, 9.3016F, -30.9838F, -0.445F, 0.0813F, 1.5321F);
		p(r, "paralamad", 147, 117, false, -6.75F, -1F, -6.75F, 13.5F, 1F, 13.5F, 15.5F, 10.1059F, -22.9406F, 0F, -0.0997F, -1.5708F);
		p(r, "paralamae", 147, 117, true, -6.75F, -1F, -6.75F, 13.5F, 1F, 13.5F, -15.5F, 10.1059F, -22.9406F, 0F, 0.0997F, 1.5708F);
		p(r, "portasd", 119, 0, false, -7F, -1F, -14.25F, 14F, 1F, 28.5F, 15.5F, 10.85F, -2.9984F, 0F, -0.0107F, -1.5708F);
		p(r, "portase", 119, 0, true, -7F, -1F, -14.25F, 14F, 1F, 28.5F, -15.5F, 10.85F, -2.9984F, 0F, 0.0107F, 1.5708F);
		p(r, "traseirad", 103, 78, false, -7F, -1F, -9.25F, 14F, 1F, 18.5F, 15.5F, 10.85F, 19.9975F, 0F, 0.0167F, -1.5708F);
		p(r, "traseirae", 103, 78, true, -7F, -1F, -9.25F, 14F, 1F, 18.5F, -15.5F, 10.85F, 19.9975F, 0F, -0.0167F, 1.5708F);
		p(r, "quinatd", 215, 146, false, -6.75F, -1F, -3.25F, 13.5F, 1F, 6.5F, 14.8867F, 10.3226F, 30.4153F, 0.4196F, 0.2198F, -1.4738F);
		p(r, "quinate", 215, 146, true, -6.75F, -1F, -3.25F, 13.5F, 1F, 6.5F, -14.8867F, 10.3226F, 30.4153F, 0.4196F, -0.2198F, 1.4738F);
		p(r, "cabined", 0, 0, false, -5.75F, -1F, -24F, 11.5F, 1F, 48F, 14.25F, 23.1941F, 6.6799F, -0.003F, -0.0129F, -1.3389F);
		p(r, "cabinee", 0, 0, true, -5.75F, -1F, -24F, 11.5F, 1F, 48F, -14.25F, 23.1941F, 6.6799F, -0.003F, 0.0129F, 1.3389F);
		p(r, "piso0", 108, 49, false, -12F, 3.5F, -31F, 24F, 1F, 20.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso1", 108, 49, false, -12F, 3.5F, -10.6667F, 24F, 1F, 20.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso2", 108, 49, false, -12F, 3.5F, 9.6667F, 24F, 1F, 20.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco0", 0, 78, false, -11.4F, 4.5F, -27.5F, 22.8F, 7.5F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco1", 92, 100, false, -11.4F, 4.5F, 12.5F, 22.8F, 3F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "motor", 0, 158, false, -14.4F, 9F, -20F, 28.8F, 4F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 150, 146, false, -14F, 12F, -17F, 28F, 5.2F, 4.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "mostrador", 78, 165, false, -11F, 17.2F, -15F, 7F, 1.4F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "volante", 97, 158, false, -3F, -3F, -0.5F, 6F, 6F, 1F, -7.5F, 16F, -10F, -0.45F, 0F, 0F);
		p(r, "assentoe", 168, 132, false, -13.5F, 4.4F, -7F, 12F, 1.8F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe", 201, 117, false, -6F, 0F, 0F, 12F, 13F, 2F, -7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "apoioe", 181, 158, false, -3F, 13F, 0.2F, 6F, 4F, 1.6F, -7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "retroe", 68, 165, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, -16.8F, 17.6F, -14F, 0F, 0F, 0F);
		p(r, "assentod", 168, 132, false, 1.5F, 4.4F, -7F, 12F, 1.8F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod", 201, 117, false, -6F, 0F, 0F, 12F, 13F, 2F, 7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "apoiod", 181, 158, false, -3F, 13F, 0.2F, 6F, 4F, 1.6F, 7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "retrod", 68, 165, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, 16.8F, 17.6F, -14F, 0F, 0F, 0F);
		p(r, "bancot", 76, 146, false, -13.5F, 4.4F, 9F, 27F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostot", 89, 117, false, -13.5F, 0F, 0F, 27F, 12.5F, 2F, 0F, 5.5F, 19F, 0.1F, 0F, 0F);
		p(roda0, "r0_face", 74, 78, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 74, 78, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 74, 78, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 74, 78, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 166, 100, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition hatch_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 5.5F, -20.5F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 5.5F, -20.5F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 5.5F, 19.5F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 5.5F, 19.5F);
		p(r, "parabrisa", 0, 100, false, -15.25F, -1F, -7.75F, 30.5F, 1F, 15.5F, 0F, 22.95F, -11.75F, -0.8132F, 0F, 0F);
		p(r, "luneta", 0, 117, false, -15.25F, -1F, -7F, 30.5F, 1F, 14F, 0F, 23.45F, 26F, 0.8429F, 0F, 0F);
		p(r, "cabined", 0, 0, false, -5.75F, -1F, -24F, 11.5F, 1F, 48F, 14.25F, 23.1941F, 6.6799F, -0.003F, -0.0129F, -1.3389F);
		p(r, "cabinee", 0, 0, true, -5.75F, -1F, -24F, 11.5F, 1F, 48F, -14.25F, 23.1941F, 6.6799F, -0.003F, 0.0129F, 1.3389F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition hatch_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 5.5F, -20.5F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 5.5F, -20.5F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 5.5F, 19.5F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 5.5F, 19.5F);
		p(r, "frente0", 0, 146, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 9.1F, -33F, -1.5708F, 0F, 0F);
		p(r, "costas", 87, 132, false, -14.25F, -1F, -6F, 28.5F, 1F, 12F, 0F, 9.9F, 32F, 1.5708F, 0F, 0F);
		p(r, "quinatd", 215, 146, false, -6.75F, -1F, -3.25F, 13.5F, 1F, 6.5F, 14.8867F, 10.3226F, 30.4153F, 0.4196F, 0.2198F, -1.4738F);
		p(r, "quinate", 215, 146, true, -6.75F, -1F, -3.25F, 13.5F, 1F, 6.5F, -14.8867F, 10.3226F, 30.4153F, 0.4196F, -0.2198F, 1.4738F);
		p(r, "mostrador", 78, 165, false, -11F, 17.2F, -15F, 7F, 1.4F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition seda_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 5.5F, -22.5F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 5.5F, -22.5F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 5.5F, 22F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 5.5F, 22F);
		p(r, "frente0", 0, 144, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 9.1F, -36F, -1.5708F, 0F, 0F);
		p(r, "capo0", 0, 166, false, -15.25F, -1F, -2.25F, 30.5F, 1F, 4.5F, 0F, 14.6F, -34F, -0.1974F, 0F, 0F);
		p(r, "capo1", 0, 95, false, -15.5F, -1F, -7.75F, 31F, 1F, 15.5F, 0F, 16.2F, -24.5F, -0.1587F, 0F, 0F);
		p(r, "teto", 0, 46, false, -13F, -1F, -11.75F, 26F, 1F, 23.5F, 0F, 28.5F, 5.25F, 0F, 0F, 0F);
		p(r, "luneta", 74, 112, false, -15.25F, -1F, -7.25F, 30.5F, 1F, 14.5F, 0F, 23.55F, 22.25F, 0.756F, 0F, 0F);
		p(r, "mala", 150, 144, false, -15.5F, -1F, -4.5F, 31F, 1F, 9F, 0F, 18.1F, 31.75F, 0.1171F, 0F, 0F);
		p(r, "costas", 0, 129, false, -14.25F, -1F, -7F, 28.5F, 1F, 14F, 0F, 10.8F, 36F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 195, 156, false, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, 14.5577F, 9.3016F, -33.9838F, -0.445F, -0.0813F, -1.5321F);
		p(r, "quinafe", 195, 156, true, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, -14.5577F, 9.3016F, -33.9838F, -0.445F, 0.0813F, 1.5321F);
		p(r, "paralamad", 177, 71, false, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, 15.5F, 10.1038F, -24.4523F, 0F, -0.0798F, -1.5708F);
		p(r, "paralamae", 177, 71, true, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, -15.5F, 10.1038F, -24.4523F, 0F, 0.0798F, 1.5708F);
		p(r, "portasd", 113, 0, false, -7F, -1F, -14.25F, 14F, 1F, 28.5F, 15.5F, 10.85F, -2.9984F, 0F, -0.0107F, -1.5708F);
		p(r, "portase", 113, 0, true, -7F, -1F, -14.25F, 14F, 1F, 28.5F, -15.5F, 10.85F, -2.9984F, 0F, 0.0107F, 1.5708F);
		p(r, "traseirad", 0, 71, false, -7.25F, -1F, -11.25F, 14.5F, 1F, 22.5F, 15.5F, 11.125F, 22.0014F, 0F, -0.0114F, -1.5708F);
		p(r, "traseirae", 0, 71, true, -7.25F, -1F, -11.25F, 14.5F, 1F, 22.5F, -15.5F, 11.125F, 22.0014F, 0F, 0.0114F, 1.5708F);
		p(r, "quinatd", 155, 156, false, -7.25F, -1F, -2.75F, 14.5F, 1F, 5.5F, 14.8621F, 11.0292F, 34.4721F, 0.4123F, 0.1254F, -1.5161F);
		p(r, "quinate", 155, 156, true, -7.25F, -1F, -2.75F, 14.5F, 1F, 5.5F, -14.8621F, 11.0292F, 34.4721F, 0.4123F, -0.1254F, 1.5161F);
		p(r, "cabined", 0, 0, false, -5.75F, -1F, -22.5F, 11.5F, 1F, 45F, 14.25F, 23.2484F, 5.1574F, -0.0041F, -0.0172F, -1.337F);
		p(r, "cabinee", 0, 0, true, -5.75F, -1F, -22.5F, 11.5F, 1F, 45F, -14.25F, 23.2484F, 5.1574F, -0.0041F, 0.0172F, 1.337F);
		p(r, "retroe", 86, 166, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, -16.8F, 17.6F, -14F, 0F, 0F, 0F);
		p(r, "retrod", 86, 166, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, 16.8F, 17.6F, -14F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition seda_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 5.5F, -22.5F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 5.5F, -22.5F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 5.5F, 22F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 5.5F, 22F);
		p(r, "frente0", 0, 144, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 9.1F, -36F, -1.5708F, 0F, 0F);
		p(r, "parabrisa", 93, 95, false, -15.25F, -1F, -7.75F, 30.5F, 1F, 15.5F, 0F, 22.95F, -11.75F, -0.8132F, 0F, 0F);
		p(r, "teto", 0, 46, false, -13F, -1F, -11.75F, 26F, 1F, 23.5F, 0F, 28.5F, 5.25F, 0F, 0F, 0F);
		p(r, "luneta", 74, 112, false, -15.25F, -1F, -7.25F, 30.5F, 1F, 14.5F, 0F, 23.55F, 22.25F, 0.756F, 0F, 0F);
		p(r, "costas", 0, 129, false, -14.25F, -1F, -7F, 28.5F, 1F, 14F, 0F, 10.8F, 36F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 195, 156, false, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, 14.5577F, 9.3016F, -33.9838F, -0.445F, -0.0813F, -1.5321F);
		p(r, "quinafe", 195, 156, true, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, -14.5577F, 9.3016F, -33.9838F, -0.445F, 0.0813F, 1.5321F);
		p(r, "paralamad", 177, 71, false, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, 15.5F, 10.1038F, -24.4523F, 0F, -0.0798F, -1.5708F);
		p(r, "paralamae", 177, 71, true, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, -15.5F, 10.1038F, -24.4523F, 0F, 0.0798F, 1.5708F);
		p(r, "portasd", 113, 0, false, -7F, -1F, -14.25F, 14F, 1F, 28.5F, 15.5F, 10.85F, -2.9984F, 0F, -0.0107F, -1.5708F);
		p(r, "portase", 113, 0, true, -7F, -1F, -14.25F, 14F, 1F, 28.5F, -15.5F, 10.85F, -2.9984F, 0F, 0.0107F, 1.5708F);
		p(r, "traseirad", 0, 71, false, -7.25F, -1F, -11.25F, 14.5F, 1F, 22.5F, 15.5F, 11.125F, 22.0014F, 0F, -0.0114F, -1.5708F);
		p(r, "traseirae", 0, 71, true, -7.25F, -1F, -11.25F, 14.5F, 1F, 22.5F, -15.5F, 11.125F, 22.0014F, 0F, 0.0114F, 1.5708F);
		p(r, "quinatd", 155, 156, false, -7.25F, -1F, -2.75F, 14.5F, 1F, 5.5F, 14.8621F, 11.0292F, 34.4721F, 0.4123F, 0.1254F, -1.5161F);
		p(r, "quinate", 155, 156, true, -7.25F, -1F, -2.75F, 14.5F, 1F, 5.5F, -14.8621F, 11.0292F, 34.4721F, 0.4123F, -0.1254F, 1.5161F);
		p(r, "cabined", 0, 0, false, -5.75F, -1F, -22.5F, 11.5F, 1F, 45F, 14.25F, 23.2484F, 5.1574F, -0.0041F, -0.0172F, -1.337F);
		p(r, "cabinee", 0, 0, true, -5.75F, -1F, -22.5F, 11.5F, 1F, 45F, -14.25F, 23.2484F, 5.1574F, -0.0041F, 0.0172F, 1.337F);
		p(r, "piso0", 99, 46, false, -12F, 3.5F, -34F, 24F, 1F, 23F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso1", 99, 46, false, -12F, 3.5F, -11.3333F, 24F, 1F, 23F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso2", 99, 46, false, -12F, 3.5F, 11.3333F, 24F, 1F, 23F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco0", 74, 71, false, -11.4F, 4.5F, -29.5F, 22.8F, 7.5F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco1", 0, 112, false, -11.4F, 4.5F, 15F, 22.8F, 3F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "motor", 91, 156, false, -14.4F, 9F, -20F, 28.8F, 4F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 0, 156, false, -14F, 12F, -17F, 28F, 5.2F, 4.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "mostrador", 96, 166, false, -11F, 17.2F, -15F, 7F, 1.4F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "volante", 228, 156, false, -3F, -3F, -0.5F, 6F, 6F, 1F, -7.5F, 16F, -10F, -0.45F, 0F, 0F);
		p(r, "assentoe", 171, 129, false, -13.5F, 4.4F, -7F, 12F, 1.8F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe", 143, 129, false, -6F, 0F, 0F, 12F, 13F, 2F, -7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "apoioe", 70, 166, false, -3F, 13F, 0.2F, 6F, 4F, 1.6F, -7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "retroe", 86, 166, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, -16.8F, 17.6F, -14F, 0F, 0F, 0F);
		p(r, "assentod", 171, 129, false, 1.5F, 4.4F, -7F, 12F, 1.8F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod", 143, 129, false, -6F, 0F, 0F, 12F, 13F, 2F, 7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "apoiod", 70, 166, false, -3F, 13F, 0.2F, 6F, 4F, 1.6F, 7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "retrod", 86, 166, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, 16.8F, 17.6F, -14F, 0F, 0F, 0F);
		p(r, "bancot", 76, 144, false, -13.5F, 4.4F, 9F, 27F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostot", 85, 129, false, -13.5F, 0F, 0F, 27F, 12.5F, 2F, 0F, 5.5F, 19F, 0.1F, 0F, 0F);
		p(r, "luminoso", 65, 156, false, -5F, 28.5F, 0F, 10F, 4.2F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_face", 148, 71, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 148, 71, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 148, 71, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 148, 71, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 164, 112, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition seda_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 5.5F, -22.5F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 5.5F, -22.5F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 5.5F, 22F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 5.5F, 22F);
		p(r, "parabrisa", 93, 95, false, -15.25F, -1F, -7.75F, 30.5F, 1F, 15.5F, 0F, 22.95F, -11.75F, -0.8132F, 0F, 0F);
		p(r, "luneta", 74, 112, false, -15.25F, -1F, -7.25F, 30.5F, 1F, 14.5F, 0F, 23.55F, 22.25F, 0.756F, 0F, 0F);
		p(r, "cabined", 0, 0, false, -5.75F, -1F, -22.5F, 11.5F, 1F, 45F, 14.25F, 23.2484F, 5.1574F, -0.0041F, -0.0172F, -1.337F);
		p(r, "cabinee", 0, 0, true, -5.75F, -1F, -22.5F, 11.5F, 1F, 45F, -14.25F, 23.2484F, 5.1574F, -0.0041F, 0.0172F, 1.337F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition seda_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 5.5F, -22.5F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 5.5F, -22.5F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 5.5F, 22F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 5.5F, 22F);
		p(r, "frente0", 0, 144, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 9.1F, -36F, -1.5708F, 0F, 0F);
		p(r, "costas", 0, 129, false, -14.25F, -1F, -7F, 28.5F, 1F, 14F, 0F, 10.8F, 36F, 1.5708F, 0F, 0F);
		p(r, "quinatd", 155, 156, false, -7.25F, -1F, -2.75F, 14.5F, 1F, 5.5F, 14.8621F, 11.0292F, 34.4721F, 0.4123F, 0.1254F, -1.5161F);
		p(r, "quinate", 155, 156, true, -7.25F, -1F, -2.75F, 14.5F, 1F, 5.5F, -14.8621F, 11.0292F, 34.4721F, 0.4123F, -0.1254F, 1.5161F);
		p(r, "mostrador", 96, 166, false, -11F, 17.2F, -15F, 7F, 1.4F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "luminoso", 65, 156, false, -5F, 28.5F, 0F, 10F, 4.2F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition onibus_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -16.8F, 7.5F, -43F);
		PartDefinition roda1 = roda(r, 1, 16.8F, 7.5F, -43F);
		PartDefinition roda2 = roda(r, 2, -16.8F, 7.5F, 40F);
		PartDefinition roda3 = roda(r, 3, 16.8F, 7.5F, 40F);
		p(r, "frente0", 208, 173, false, -18F, -1F, -7.5F, 36F, 1F, 15F, 0F, 12.5F, -64F, -1.5708F, 0F, 0F);
		p(r, "frente1", 0, 173, false, -18F, -1F, -10.25F, 36F, 1F, 20.5F, 0F, 30.2F, -63F, -1.4731F, 0F, 0F);
		p(r, "frente2", 0, 195, false, -18F, -1F, -3F, 36F, 1F, 6F, 0F, 43.2F, -61.25F, -1.3091F, 0F, 0F);
		p(r, "costas", 0, 0, false, -18F, -1F, -20.5F, 36F, 1F, 41F, 0F, 25.5F, 64F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 392, 173, false, -20.5F, -1F, -3.5F, 41F, 1F, 7F, 18.5419F, 25.3374F, -61.6226F, -0.6771F, 0.1749F, -1.6491F);
		p(r, "quinafe", 392, 173, true, -20.5F, -1F, -3.5F, 41F, 1F, 7F, -18.5419F, 25.3374F, -61.6226F, -0.6771F, -0.1749F, 1.6491F);
		p(r, "ladod0", 274, 108, false, -20.25F, -1F, -15.25F, 40.5F, 1F, 30.5F, 19F, 25.2F, -47.25F, 0F, 0F, -1.5708F);
		p(r, "ladoe0", 0, 141, false, -20.25F, -1F, -15.25F, 40.5F, 1F, 30.5F, -19F, 25.2F, -47.25F, 0F, 0F, 1.5708F);
		p(r, "ladod1", 158, 0, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, -16F, 0F, 0F, -1.5708F);
		p(r, "ladoe1", 303, 0, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, -16F, 0F, 0F, 1.5708F);
		p(r, "ladod2", 0, 42, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, 16F, 0F, 0F, -1.5708F);
		p(r, "ladoe2", 145, 42, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, 16F, 0F, 0F, 1.5708F);
		p(r, "ladod3", 290, 42, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, 48F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 0, 75, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, 48F, 0F, 0F, 1.5708F);
		return LayerDefinition.create(m, 512, 256);
	}

	public static LayerDefinition onibus_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -16.8F, 7.5F, -43F);
		PartDefinition roda1 = roda(r, 1, 16.8F, 7.5F, -43F);
		PartDefinition roda2 = roda(r, 2, -16.8F, 7.5F, 40F);
		PartDefinition roda3 = roda(r, 3, 16.8F, 7.5F, 40F);
		p(r, "frente0", 208, 173, false, -18F, -1F, -7.5F, 36F, 1F, 15F, 0F, 12.5F, -64F, -1.5708F, 0F, 0F);
		p(r, "frente1", 0, 173, false, -18F, -1F, -10.25F, 36F, 1F, 20.5F, 0F, 30.2F, -63F, -1.4731F, 0F, 0F);
		p(r, "frente2", 0, 195, false, -18F, -1F, -3F, 36F, 1F, 6F, 0F, 43.2F, -61.25F, -1.3091F, 0F, 0F);
		p(r, "costas", 0, 0, false, -18F, -1F, -20.5F, 36F, 1F, 41F, 0F, 25.5F, 64F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 392, 173, false, -20.5F, -1F, -3.5F, 41F, 1F, 7F, 18.5419F, 25.3374F, -61.6226F, -0.6771F, 0.1749F, -1.6491F);
		p(r, "quinafe", 392, 173, true, -20.5F, -1F, -3.5F, 41F, 1F, 7F, -18.5419F, 25.3374F, -61.6226F, -0.6771F, -0.1749F, 1.6491F);
		p(r, "ladod0", 274, 108, false, -20.25F, -1F, -15.25F, 40.5F, 1F, 30.5F, 19F, 25.2F, -47.25F, 0F, 0F, -1.5708F);
		p(r, "ladoe0", 0, 141, false, -20.25F, -1F, -15.25F, 40.5F, 1F, 30.5F, -19F, 25.2F, -47.25F, 0F, 0F, 1.5708F);
		p(r, "teto0", 142, 141, false, -18.75F, -1F, -14.25F, 37.5F, 1F, 28.5F, 0F, 46F, -46.25F, 0F, 0F, 0F);
		p(r, "piso0", 139, 108, false, -18F, 7F, -63F, 36F, 1F, 31.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ladod1", 158, 0, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, -16F, 0F, 0F, -1.5708F);
		p(r, "ladoe1", 303, 0, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, -16F, 0F, 0F, 1.5708F);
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
		p(r, "ar0", 408, 141, false, -9F, 46F, -41F, 18F, 3F, 20F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "ar1", 408, 141, false, -9F, 46F, 20F, 18F, 3F, 20F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco0", 312, 141, false, -14.5F, 8F, -52.5F, 29F, 8F, 19F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco1", 312, 141, false, -14.5F, 8F, 30.5F, 29F, 8F, 19F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 134, 173, false, -16F, 8F, -61F, 32F, 12F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "volante", 365, 173, false, -4F, -4F, -0.5F, 8F, 8F, 1F, -11F, 22F, -53.5F, -0.9F, 0F, 0F);
		p(r, "assento0", 331, 173, false, -15.5F, 12F, -51F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe0", 488, 173, false, -12.5F, 8F, -49F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto0", 310, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, -11F, 13F, -43F, 0.1F, 0F, 0F);
		p(r, "assento1", 331, 173, false, -16.5F, 12F, -27F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe1", 488, 173, false, -13.5F, 8F, -25F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto1", 310, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, -12F, 13F, -19F, 0.1F, 0F, 0F);
		p(r, "assento2", 331, 173, false, 7.5F, 12F, -27F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe2", 488, 173, false, 10.5F, 8F, -25F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto2", 310, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, 12F, 13F, -19F, 0.1F, 0F, 0F);
		p(r, "assento3", 331, 173, false, -16.5F, 12F, -11F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe3", 488, 173, false, -13.5F, 8F, -9F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto3", 310, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, -12F, 13F, -3F, 0.1F, 0F, 0F);
		p(r, "assento4", 331, 173, false, 7.5F, 12F, -11F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe4", 488, 173, false, 10.5F, 8F, -9F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto4", 310, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, 12F, 13F, -3F, 0.1F, 0F, 0F);
		p(r, "assento5", 331, 173, false, -16.5F, 12F, 5F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe5", 488, 173, false, -13.5F, 8F, 7F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto5", 310, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, -12F, 13F, 13F, 0.1F, 0F, 0F);
		p(r, "assento6", 331, 173, false, -16.5F, 12F, 21F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe6", 488, 173, false, -13.5F, 8F, 23F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto6", 310, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, -12F, 13F, 29F, 0.1F, 0F, 0F);
		p(r, "assento7", 331, 173, false, 7.5F, 12F, 21F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe7", 488, 173, false, 10.5F, 8F, 23F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto7", 310, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, 12F, 13F, 29F, 0.1F, 0F, 0F);
		p(r, "assento8", 331, 173, false, -16.5F, 12F, 45F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe8", 488, 173, false, -13.5F, 8F, 47F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto8", 310, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, -12F, 13F, 53F, 0.1F, 0F, 0F);
		p(r, "assento9", 331, 173, false, 7.5F, 12F, 45F, 9F, 1.6F, 8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe9", 488, 173, false, 10.5F, 8F, 47F, 3F, 4F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encosto9", 310, 173, false, -4.5F, 0F, 0F, 9F, 13F, 1.5F, 12F, 13F, 53F, 0.1F, 0F, 0F);
		p(r, "mastro0", 154, 0, false, 4.5F, 8F, -22.5F, 1F, 37F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "mastro1", 154, 0, false, -5.5F, 8F, -0.5F, 1F, 37F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "mastro2", 154, 0, false, 4.5F, 8F, 23.5F, 1F, 37F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "retroe", 383, 173, false, -22F, 28F, -63F, 3F, 7F, 1.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "retrod", 383, 173, false, 19F, 28F, -63F, 3F, 7F, 1.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_face", 274, 141, false, -2F, -7.5F, -7.5F, 4F, 15F, 15F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 274, 141, false, -2F, -7.5F, -7.5F, 4F, 15F, 15F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 274, 141, false, -2F, -7.5F, -7.5F, 4F, 15F, 15F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 274, 141, false, -2F, -7.5F, -7.5F, 4F, 15F, 15F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 113, 173, false, -1.95F, -7.47F, -3.25F, 3.9F, 14.94F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	public static LayerDefinition onibus_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -16.8F, 7.5F, -43F);
		PartDefinition roda1 = roda(r, 1, 16.8F, 7.5F, -43F);
		PartDefinition roda2 = roda(r, 2, -16.8F, 7.5F, 40F);
		PartDefinition roda3 = roda(r, 3, 16.8F, 7.5F, 40F);
		p(r, "frente1", 0, 173, false, -18F, -1F, -10.25F, 36F, 1F, 20.5F, 0F, 30.2F, -63F, -1.4731F, 0F, 0F);
		p(r, "costas", 0, 0, false, -18F, -1F, -20.5F, 36F, 1F, 41F, 0F, 25.5F, 64F, 1.5708F, 0F, 0F);
		p(r, "ladod0", 274, 108, false, -20.25F, -1F, -15.25F, 40.5F, 1F, 30.5F, 19F, 25.2F, -47.25F, 0F, 0F, -1.5708F);
		p(r, "ladoe0", 0, 141, false, -20.25F, -1F, -15.25F, 40.5F, 1F, 30.5F, -19F, 25.2F, -47.25F, 0F, 0F, 1.5708F);
		p(r, "ladod1", 158, 0, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, -16F, 0F, 0F, -1.5708F);
		p(r, "ladoe1", 303, 0, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, -16F, 0F, 0F, 1.5708F);
		p(r, "ladod2", 0, 42, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, 16F, 0F, 0F, -1.5708F);
		p(r, "ladoe2", 145, 42, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, 16F, 0F, 0F, 1.5708F);
		p(r, "ladod3", 290, 42, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, 19F, 25.2F, 48F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 0, 75, false, -20.25F, -1F, -16F, 40.5F, 1F, 32F, -19F, 25.2F, 48F, 0F, 0F, 1.5708F);
		return LayerDefinition.create(m, 512, 256);
	}

	public static LayerDefinition onibus_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -16.8F, 7.5F, -43F);
		PartDefinition roda1 = roda(r, 1, 16.8F, 7.5F, -43F);
		PartDefinition roda2 = roda(r, 2, -16.8F, 7.5F, 40F);
		PartDefinition roda3 = roda(r, 3, 16.8F, 7.5F, 40F);
		p(r, "frente0", 208, 173, false, -18F, -1F, -7.5F, 36F, 1F, 15F, 0F, 12.5F, -64F, -1.5708F, 0F, 0F);
		p(r, "frente2", 0, 195, false, -18F, -1F, -3F, 36F, 1F, 6F, 0F, 43.2F, -61.25F, -1.3091F, 0F, 0F);
		p(r, "costas", 0, 0, false, -18F, -1F, -20.5F, 36F, 1F, 41F, 0F, 25.5F, 64F, 1.5708F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}
}
