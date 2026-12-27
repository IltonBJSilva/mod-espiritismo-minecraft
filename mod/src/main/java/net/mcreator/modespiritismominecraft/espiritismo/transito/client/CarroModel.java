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
	private final ModelPart[] piscas = new ModelPart[4], giros = new ModelPart[2];
	private final ModelPart capacete;
	/** Folhas das portas do metrô: lado (d, e), porta e folha. */
	private final ModelPart[] portas = new ModelPart[8];

	public CarroModel(ModelPart raiz) {
		super(raiz);
		for (int i = 0; i < 4; i++)
			rodas[i] = raiz.hasChild("roda" + i) ? raiz.getChild("roda" + i) : null;
		luminoso = raiz.hasChild("luminoso") ? raiz.getChild("luminoso") : null;
		for (int i = 0; i < 4; i++)
			piscas[i] = raiz.hasChild("pisca" + i) ? raiz.getChild("pisca" + i) : null;
		for (int i = 0; i < 2; i++)
			giros[i] = raiz.hasChild(i == 0 ? "giroe" : "girod") ? raiz.getChild(i == 0 ? "giroe" : "girod") : null;
		capacete = raiz.hasChild("capacete") ? raiz.getChild("capacete") : null;
		for (int i = 0; i < 8; i++) {
			String n = "porta" + (i < 4 ? "d" : "e") + i / 2 % 2 + i % 2;
			portas[i] = raiz.hasChild(n) ? raiz.getChild(n) : null;
		}
	}

	@Override
	public void setupAnim(CarroRenderer.Estado e) {
		super.setupAnim(e);
		for (int i = 0; i < 4; i++) {
			if (rodas[i] == null)
				continue; // bicicleta e patinete têm só a 0 e a 2
			rodas[i].xRot = e.giroRodas;
			if (i < 2)
				rodas[i].yRot = e.volante;
		}
		if (luminoso != null)
			luminoso.visible = e.taxi;
		int t = (int) e.ageInTicks;
		for (int i = 0; i < 4; i++)
			if (piscas[i] != null)
				piscas[i].visible = (e.pisca || (e.setas & (i % 2 == 0 ? 1 : 2)) != 0) && t % 14 < 8;
		if (capacete != null) // quem mora na cidade só anda de moto com capacete
			capacete.visible = e.ocupantes.length > 0 && !e.ocupantes[0].isEmpty();
		for (int i = 0; i < 8; i++)
			if (portas[i] != null)
				portas[i].z = (i % 2 == 0 ? -9F : 9F) * (i < 4 ? e.portaDireita : e.portaEsquerda);
		// Dois lampejos de um lado, dois do outro.
		for (int i = 0; i < 2; i++)
			if (giros[i] != null)
				giros[i].visible = e.sirene && t / 8 % 2 == i && t % 4 < 3;
	}

	static PartDefinition roda(PartDefinition r, int i, float x, float y, float z) {
		return r.addOrReplaceChild("roda" + i, CubeListBuilder.create(), PartPose.offset(x, y, z));
	}

	public static void p(PartDefinition r, String nome, int u, int v, boolean espelho, float x, float y, float z, float w, float h, float d, float px, float py, float pz, float rx,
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
		p(r, "pisca0", 96, 165, false, -15.2F, 13.8F, -34F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 96, 165, false, 12F, 13.8F, -34F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 96, 165, false, -15.2F, 13.8F, 31.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 96, 165, false, 12F, 13.8F, 31.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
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
		p(r, "pisca0", 114, 166, false, -15.2F, 13.8F, -37F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 114, 166, false, 12F, 13.8F, -37F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 114, 166, false, -15.2F, 13.8F, 35.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 114, 166, false, 12F, 13.8F, 35.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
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
		p(r, "pisca0", 84, 195, false, -18.2F, 15F, -65F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 84, 195, false, 15F, 15F, -65F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 84, 195, false, -18.2F, 15F, 63.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 84, 195, false, 15F, 15F, 63.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	public static LayerDefinition ambulancia_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -15F, 6F, -31F);
		PartDefinition roda1 = roda(r, 1, 15F, 6F, -31F);
		PartDefinition roda2 = roda(r, 2, -15F, 6F, 28F);
		PartDefinition roda3 = roda(r, 3, 15F, 6F, 28F);
		return LayerDefinition.create(m, 512, 256);
	}

	public static LayerDefinition ambulancia_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -15F, 6F, -31F);
		PartDefinition roda1 = roda(r, 1, 15F, 6F, -31F);
		PartDefinition roda2 = roda(r, 2, -15F, 6F, 28F);
		PartDefinition roda3 = roda(r, 3, 15F, 6F, 28F);
		p(r, "frente0", 0, 186, false, -15.5F, -1F, -6.5F, 31F, 1F, 13F, 0F, 10.5F, -46F, -1.5708F, 0F, 0F);
		p(r, "capo", 214, 186, false, -16.75F, -1F, -4.25F, 33.5F, 1F, 8.5F, 0F, 18.25F, -42F, -0.3029F, 0F, 0F);
		p(r, "parabrisa", 225, 161, false, -16.75F, -1F, -8.5F, 33.5F, 1F, 17F, 0F, 26.25F, -33F, -0.9332F, 0F, 0F);
		p(r, "testa", 130, 186, false, -16.25F, -1F, -4.75F, 32.5F, 1F, 9.5F, 0F, 36.5F, -25F, -0.8622F, 0F, 0F);
		p(r, "costas", 0, 54, false, -16.75F, -1F, -18F, 33.5F, 1F, 36F, 0F, 22F, 46F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 84, 200, false, -6.75F, -1F, -2F, 13.5F, 1F, 4F, 16.2076F, 10.6262F, -44.9906F, -0.6771F, -0.0759F, -1.5099F);
		p(r, "quinafe", 84, 200, true, -6.75F, -1F, -2F, 13.5F, 1F, 4F, -16.2076F, 10.6262F, -44.9906F, -0.6771F, 0.0759F, 1.5099F);
		p(r, "ladod0", 298, 186, false, -7.75F, -1F, -4.25F, 15.5F, 1F, 8.5F, 17F, 11.2635F, -40.9189F, 0F, -0.1651F, -1.5708F);
		p(r, "ladoe0", 346, 186, false, -7.75F, -1F, -4.25F, 15.5F, 1F, 8.5F, -17F, 11.2635F, -40.9189F, 0F, 0.1651F, 1.5708F);
		p(r, "ladod1", 201, 126, false, -12.25F, -1F, -12.5F, 24.5F, 1F, 25F, 17F, 16.1814F, -31.435F, 0F, -0.5937F, -1.5708F);
		p(r, "ladoe1", 300, 126, false, -12.25F, -1F, -12.5F, 24.5F, 1F, 25F, -17F, 16.1814F, -31.435F, 0F, 0.5937F, 1.5708F);
		p(r, "ladod2", 399, 126, false, -15.75F, -1F, -11.75F, 31.5F, 1F, 23.5F, 17F, 20.6943F, -24.2383F, 0F, -0.5281F, -1.5708F);
		p(r, "ladoe2", 0, 161, false, -15.75F, -1F, -11.75F, 31.5F, 1F, 23.5F, -17F, 20.6943F, -24.2383F, 0F, 0.5281F, 1.5708F);
		p(r, "ladod3", 139, 54, false, -18F, -1F, -17F, 36F, 1F, 34F, 17F, 22F, -5F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 279, 54, false, -18F, -1F, -17F, 36F, 1F, 34F, -17F, 22F, -5F, 0F, 0F, 1.5708F);
		p(r, "ladod4", 0, 91, false, -18F, -1F, -17F, 36F, 1F, 34F, 17F, 22F, 29F, 0F, 0F, -1.5708F);
		p(r, "ladoe4", 140, 91, false, -18F, -1F, -17F, 36F, 1F, 34F, -17F, 22F, 29F, 0F, 0F, 1.5708F);
		p(r, "teto0", 280, 91, false, -16.75F, -1F, -17F, 33.5F, 1F, 34F, 0F, 40F, -5F, 0F, 0F, 0F);
		p(r, "piso0", 92, 0, false, -16F, 6F, -44F, 32F, 1F, 45F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "teto1", 0, 126, false, -16.75F, -1F, -17F, 33.5F, 1F, 34F, 0F, 40F, 29F, 0F, 0F, 0F);
		p(r, "piso1", 92, 0, false, -16F, 6F, 1F, 32F, 1F, 45F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco0", 142, 161, false, -12.6F, 6.5F, -39F, 25.2F, 6.5F, 16F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco1", 142, 161, false, -12.6F, 6.5F, 20F, 25.2F, 6.5F, 16F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "divisoria", 135, 126, false, -16F, 7F, -13F, 32F, 32F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 370, 161, false, -15.6F, 11F, -38F, 31.2F, 7.6F, 7F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "volante", 0, 200, false, -3.4F, -3.4F, -0.5F, 6.8F, 6.8F, 1F, -8F, 20.4F, -29.5F, -0.6F, 0F, 0F);
		p(r, "assentoe", 88, 186, false, -13.5F, 9.6F, -27F, 11F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe", 344, 161, false, -5.5F, 0F, 0F, 11F, 14F, 2F, -8F, 10.8F, -17.4F, 0.1F, 0F, 0F);
		p(r, "retroe", 16, 200, false, -20.1F, 21F, -35F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "assentod", 88, 186, false, 2.5F, 9.6F, -27F, 11F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod", 344, 161, false, -5.5F, 0F, 0F, 11F, 14F, 2F, 8F, 10.8F, -17.4F, 0.1F, 0F, 0F);
		p(r, "retrod", 16, 200, false, 17.1F, 21F, -35F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "leito", 246, 0, false, -5F, 14F, -6F, 10F, 3F, 40F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "leito_pe", 346, 0, false, -3.5F, 7F, -2F, 7F, 7F, 32F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "armario", 0, 0, false, -16F, 22F, -8F, 6F, 14F, 40F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "barra", 26, 200, false, -12F, 40F, -19F, 24F, 1.2F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "cupulae", 452, 186, false, -11.6F, 41.2F, -18.6F, 9.2F, 3.2F, 4.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "cupulad", 479, 186, false, 2.4F, 41.2F, -18.6F, 9.2F, 3.2F, 4.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_face", 110, 161, false, -2F, -6F, -6F, 4F, 12F, 12F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 110, 161, false, -2F, -6F, -6F, 4F, 12F, 12F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 110, 161, false, -2F, -6F, -6F, 4F, 12F, 12F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 110, 161, false, -2F, -6F, -6F, 4F, 12F, 12F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 326, 161, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	public static LayerDefinition ambulancia_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -15F, 6F, -31F);
		PartDefinition roda1 = roda(r, 1, 15F, 6F, -31F);
		PartDefinition roda2 = roda(r, 2, -15F, 6F, 28F);
		PartDefinition roda3 = roda(r, 3, 15F, 6F, 28F);
		p(r, "parabrisa", 225, 161, false, -16.75F, -1F, -8.5F, 33.5F, 1F, 17F, 0F, 26.25F, -33F, -0.9332F, 0F, 0F);
		p(r, "costas", 0, 54, false, -16.75F, -1F, -18F, 33.5F, 1F, 36F, 0F, 22F, 46F, 1.5708F, 0F, 0F);
		p(r, "ladod1", 201, 126, false, -12.25F, -1F, -12.5F, 24.5F, 1F, 25F, 17F, 16.1814F, -31.435F, 0F, -0.5937F, -1.5708F);
		p(r, "ladoe1", 300, 126, false, -12.25F, -1F, -12.5F, 24.5F, 1F, 25F, -17F, 16.1814F, -31.435F, 0F, 0.5937F, 1.5708F);
		p(r, "ladod2", 399, 126, false, -15.75F, -1F, -11.75F, 31.5F, 1F, 23.5F, 17F, 20.6943F, -24.2383F, 0F, -0.5281F, -1.5708F);
		p(r, "ladoe2", 0, 161, false, -15.75F, -1F, -11.75F, 31.5F, 1F, 23.5F, -17F, 20.6943F, -24.2383F, 0F, 0.5281F, 1.5708F);
		p(r, "ladod3", 139, 54, false, -18F, -1F, -17F, 36F, 1F, 34F, 17F, 22F, -5F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 279, 54, false, -18F, -1F, -17F, 36F, 1F, 34F, -17F, 22F, -5F, 0F, 0F, 1.5708F);
		p(r, "divisoria", 135, 126, false, -16F, 7F, -13F, 32F, 32F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	public static LayerDefinition ambulancia_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -15F, 6F, -31F);
		PartDefinition roda1 = roda(r, 1, 15F, 6F, -31F);
		PartDefinition roda2 = roda(r, 2, -15F, 6F, 28F);
		PartDefinition roda3 = roda(r, 3, 15F, 6F, 28F);
		p(r, "frente0", 0, 186, false, -15.5F, -1F, -6.5F, 31F, 1F, 13F, 0F, 10.5F, -46F, -1.5708F, 0F, 0F);
		p(r, "costas", 0, 54, false, -16.75F, -1F, -18F, 33.5F, 1F, 36F, 0F, 22F, 46F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 84, 200, false, -6.75F, -1F, -2F, 13.5F, 1F, 4F, 16.2076F, 10.6262F, -44.9906F, -0.6771F, -0.0759F, -1.5099F);
		p(r, "quinafe", 84, 200, true, -6.75F, -1F, -2F, 13.5F, 1F, 4F, -16.2076F, 10.6262F, -44.9906F, -0.6771F, 0.0759F, 1.5099F);
		p(r, "giroe", 394, 186, false, -11.8F, 41F, -18.8F, 9.6F, 3.6F, 4.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "girod", 423, 186, false, 2.2F, 41F, -18.8F, 9.6F, 3.6F, 4.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca0", 119, 200, false, -16.8F, 15.2F, -47F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 119, 200, false, 13.6F, 15.2F, -47F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 119, 200, false, -16.8F, 15.2F, 45.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 119, 200, false, 13.6F, 15.2F, 45.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	public static LayerDefinition suv_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 7.3F, -22F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 7.3F, -22F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 7.3F, 21.5F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 7.3F, 21.5F);
		p(r, "frente0", 0, 151, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 10.9F, -35F, -1.5708F, 0F, 0F);
		p(r, "capo0", 111, 163, false, -15.25F, -1F, -2.25F, 30.5F, 1F, 4.5F, 0F, 16.4F, -33F, -0.1974F, 0F, 0F);
		p(r, "capo1", 0, 122, false, -15.5F, -1F, -7.25F, 31F, 1F, 14.5F, 0F, 18F, -24F, -0.1698F, 0F, 0F);
		p(r, "teto", 123, 0, false, -13F, -1F, -17.25F, 26F, 1F, 34.5F, 0F, 30.3F, 10.75F, 0F, 0F, 0F);
		p(r, "luneta", 152, 138, false, -15.25F, -1F, -5.5F, 30.5F, 1F, 11F, 0F, 25.45F, 30.3F, 1.128F, 0F, 0F);
		p(r, "costas0", 0, 170, false, -15.25F, -1F, -1.75F, 30.5F, 1F, 3.5F, 0F, 19.1F, 33.3F, 1.1342F, 0F, 0F);
		p(r, "costas", 0, 138, false, -14.25F, -1F, -6F, 28.5F, 1F, 12F, 0F, 11.7F, 34F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 64, 163, false, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, 14.5577F, 11.1016F, -32.9838F, -0.445F, -0.0813F, -1.5321F);
		p(r, "quinafe", 64, 163, true, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, -14.5577F, 11.1016F, -32.9838F, -0.445F, 0.0813F, 1.5321F);
		p(r, "paralamad", 166, 105, false, -6.75F, -1F, -7.75F, 13.5F, 1F, 15.5F, 15.5F, 11.9044F, -23.9489F, 0F, -0.0855F, -1.5708F);
		p(r, "paralamae", 166, 105, true, -6.75F, -1F, -7.75F, 13.5F, 1F, 15.5F, -15.5F, 11.9044F, -23.9489F, 0F, 0.0855F, 1.5708F);
		p(r, "portasd", 62, 51, false, -7F, -1F, -14.25F, 14F, 1F, 28.5F, 15.5F, 12.65F, -2.9984F, 0F, -0.0107F, -1.5708F);
		p(r, "portase", 62, 51, true, -7F, -1F, -14.25F, 14F, 1F, 28.5F, -15.5F, 12.65F, -2.9984F, 0F, 0.0107F, 1.5708F);
		p(r, "traseirad", 166, 82, false, -7F, -1F, -10.25F, 14F, 1F, 20.5F, 15.5F, 12.65F, 20.9978F, 0F, 0.015F, -1.5708F);
		p(r, "traseirae", 166, 82, true, -7F, -1F, -10.25F, 14F, 1F, 20.5F, -15.5F, 12.65F, 20.9978F, 0F, -0.015F, 1.5708F);
		p(r, "quinatd", 215, 151, false, -6.75F, -1F, -3.25F, 13.5F, 1F, 6.5F, 14.8867F, 12.1226F, 32.4153F, 0.4196F, 0.2198F, -1.4738F);
		p(r, "quinate", 215, 151, true, -6.75F, -1F, -3.25F, 13.5F, 1F, 6.5F, -14.8867F, 12.1226F, 32.4153F, 0.4196F, -0.2198F, 1.4738F);
		p(r, "cabined", 0, 0, false, -5.75F, -1F, -25F, 11.5F, 1F, 50F, 14.25F, 25.074F, 7.7139F, -0.0039F, -0.0162F, -1.3337F);
		p(r, "cabinee", 0, 0, true, -5.75F, -1F, -25F, 11.5F, 1F, 50F, -14.25F, 25.074F, 7.7139F, -0.0039F, 0.0162F, 1.3337F);
		p(r, "retroe", 68, 170, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, -16.8F, 19.4F, -14F, 0F, 0F, 0F);
		p(r, "retrod", 68, 170, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, 16.8F, 19.4F, -14F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition suv_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 7.3F, -22F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 7.3F, -22F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 7.3F, 21.5F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 7.3F, 21.5F);
		p(r, "frente0", 0, 151, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 10.9F, -35F, -1.5708F, 0F, 0F);
		p(r, "parabrisa", 0, 105, false, -15.25F, -1F, -7.75F, 30.5F, 1F, 15.5F, 0F, 24.75F, -11.75F, -0.8132F, 0F, 0F);
		p(r, "teto", 123, 0, false, -13F, -1F, -17.25F, 26F, 1F, 34.5F, 0F, 30.3F, 10.75F, 0F, 0F, 0F);
		p(r, "trilho-1", 0, 51, false, -11.5F, 29.1F, -4F, 1F, 1F, 30F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "trilho1", 0, 51, false, 10.5F, 29.1F, -4F, 1F, 1F, 30F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "travessa0", 106, 170, false, -11F, 29.5F, 0F, 22F, 0.5F, 1F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "travessa1", 106, 170, false, -11F, 29.5F, 11F, 22F, 0.5F, 1F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "travessa2", 106, 170, false, -11F, 29.5F, 22F, 22F, 0.5F, 1F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "estepe", 127, 138, false, -5F, 6.5F, 34F, 10F, 10F, 2.5F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "luneta", 152, 138, false, -15.25F, -1F, -5.5F, 30.5F, 1F, 11F, 0F, 25.45F, 30.3F, 1.128F, 0F, 0F);
		p(r, "costas", 0, 138, false, -14.25F, -1F, -6F, 28.5F, 1F, 12F, 0F, 11.7F, 34F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 64, 163, false, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, 14.5577F, 11.1016F, -32.9838F, -0.445F, -0.0813F, -1.5321F);
		p(r, "quinafe", 64, 163, true, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, -14.5577F, 11.1016F, -32.9838F, -0.445F, 0.0813F, 1.5321F);
		p(r, "paralamad", 166, 105, false, -6.75F, -1F, -7.75F, 13.5F, 1F, 15.5F, 15.5F, 11.9044F, -23.9489F, 0F, -0.0855F, -1.5708F);
		p(r, "paralamae", 166, 105, true, -6.75F, -1F, -7.75F, 13.5F, 1F, 15.5F, -15.5F, 11.9044F, -23.9489F, 0F, 0.0855F, 1.5708F);
		p(r, "portasd", 62, 51, false, -7F, -1F, -14.25F, 14F, 1F, 28.5F, 15.5F, 12.65F, -2.9984F, 0F, -0.0107F, -1.5708F);
		p(r, "portase", 62, 51, true, -7F, -1F, -14.25F, 14F, 1F, 28.5F, -15.5F, 12.65F, -2.9984F, 0F, 0.0107F, 1.5708F);
		p(r, "traseirad", 166, 82, false, -7F, -1F, -10.25F, 14F, 1F, 20.5F, 15.5F, 12.65F, 20.9978F, 0F, 0.015F, -1.5708F);
		p(r, "traseirae", 166, 82, true, -7F, -1F, -10.25F, 14F, 1F, 20.5F, -15.5F, 12.65F, 20.9978F, 0F, -0.015F, 1.5708F);
		p(r, "quinatd", 215, 151, false, -6.75F, -1F, -3.25F, 13.5F, 1F, 6.5F, 14.8867F, 12.1226F, 32.4153F, 0.4196F, 0.2198F, -1.4738F);
		p(r, "quinate", 215, 151, true, -6.75F, -1F, -3.25F, 13.5F, 1F, 6.5F, -14.8867F, 12.1226F, 32.4153F, 0.4196F, -0.2198F, 1.4738F);
		p(r, "cabined", 0, 0, false, -5.75F, -1F, -25F, 11.5F, 1F, 50F, 14.25F, 25.074F, 7.7139F, -0.0039F, -0.0162F, -1.3337F);
		p(r, "cabinee", 0, 0, true, -5.75F, -1F, -25F, 11.5F, 1F, 50F, -14.25F, 25.074F, 7.7139F, -0.0039F, 0.0162F, 1.3337F);
		p(r, "piso0", 0, 82, false, -12F, 3.5F, -33F, 24F, 1F, 22F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "piso1", 0, 82, false, -12F, 3.5F, -11.3333F, 24F, 1F, 22F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "piso2", 0, 82, false, -12F, 3.5F, 10.3333F, 24F, 1F, 22F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "poco0", 92, 82, false, -11.4F, 4.5F, -29F, 22.8F, 7.5F, 14F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "poco1", 92, 105, false, -11.4F, 4.5F, 14.5F, 22.8F, 3F, 14F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "motor", 0, 163, false, -14.4F, 9F, -20F, 28.8F, 4F, 3F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "painel", 150, 151, false, -14F, 12F, -17F, 28F, 5.2F, 4.5F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "mostrador", 78, 170, false, -11F, 17.2F, -15F, 7F, 1.4F, 2F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "volante", 97, 163, false, -3F, -3F, -0.5F, 6F, 6F, 1F, -7.5F, 17.8F, -10F, -0.45F, 0F, 0F);
		p(r, "assentoe", 81, 138, false, -13.5F, 4.4F, -7F, 12F, 1.8F, 11F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "encostoe", 149, 122, false, -6F, 0F, 0F, 12F, 13F, 2F, -7.5F, 7.3F, 3F, 0.12F, 0F, 0F);
		p(r, "apoioe", 181, 163, false, -3F, 13F, 0.2F, 6F, 4F, 1.6F, -7.5F, 7.3F, 3F, 0.12F, 0F, 0F);
		p(r, "retroe", 68, 170, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, -16.8F, 19.4F, -14F, 0F, 0F, 0F);
		p(r, "assentod", 81, 138, false, 1.5F, 4.4F, -7F, 12F, 1.8F, 11F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "encostod", 149, 122, false, -6F, 0F, 0F, 12F, 13F, 2F, 7.5F, 7.3F, 3F, 0.12F, 0F, 0F);
		p(r, "apoiod", 181, 163, false, -3F, 13F, 0.2F, 6F, 4F, 1.6F, 7.5F, 7.3F, 3F, 0.12F, 0F, 0F);
		p(r, "retrod", 68, 170, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, 16.8F, 19.4F, -14F, 0F, 0F, 0F);
		p(r, "bancot", 76, 151, false, -13.5F, 4.4F, 9F, 27F, 1.8F, 10F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "encostot", 91, 122, false, -13.5F, 0F, 0F, 27F, 12.5F, 2F, 0F, 7.3F, 19F, 0.1F, 0F, 0F);
		p(roda0, "r0_face", 147, 51, false, -2F, -7.3F, -7.3F, 4F, 14.6F, 14.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 147, 51, false, -2F, -7.3F, -7.3F, 4F, 14.6F, 14.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 147, 51, false, -2F, -7.3F, -7.3F, 4F, 14.6F, 14.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 147, 51, false, -2F, -7.3F, -7.3F, 4F, 14.6F, 14.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 235, 82, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition suv_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 7.3F, -22F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 7.3F, -22F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 7.3F, 21.5F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 7.3F, 21.5F);
		p(r, "parabrisa", 0, 105, false, -15.25F, -1F, -7.75F, 30.5F, 1F, 15.5F, 0F, 24.75F, -11.75F, -0.8132F, 0F, 0F);
		p(r, "luneta", 152, 138, false, -15.25F, -1F, -5.5F, 30.5F, 1F, 11F, 0F, 25.45F, 30.3F, 1.128F, 0F, 0F);
		p(r, "cabined", 0, 0, false, -5.75F, -1F, -25F, 11.5F, 1F, 50F, 14.25F, 25.074F, 7.7139F, -0.0039F, -0.0162F, -1.3337F);
		p(r, "cabinee", 0, 0, true, -5.75F, -1F, -25F, 11.5F, 1F, 50F, -14.25F, 25.074F, 7.7139F, -0.0039F, 0.0162F, 1.3337F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition suv_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 7.3F, -22F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 7.3F, -22F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 7.3F, 21.5F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 7.3F, 21.5F);
		p(r, "frente0", 0, 151, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 10.9F, -35F, -1.5708F, 0F, 0F);
		p(r, "costas", 0, 138, false, -14.25F, -1F, -6F, 28.5F, 1F, 12F, 0F, 11.7F, 34F, 1.5708F, 0F, 0F);
		p(r, "quinatd", 215, 151, false, -6.75F, -1F, -3.25F, 13.5F, 1F, 6.5F, 14.8867F, 12.1226F, 32.4153F, 0.4196F, 0.2198F, -1.4738F);
		p(r, "quinate", 215, 151, true, -6.75F, -1F, -3.25F, 13.5F, 1F, 6.5F, -14.8867F, 12.1226F, 32.4153F, 0.4196F, -0.2198F, 1.4738F);
		p(r, "mostrador", 78, 170, false, -11F, 17.2F, -15F, 7F, 1.4F, 2F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "pisca0", 96, 170, false, -15.2F, 13.8F, -36F, 3.2F, 2F, 1.6F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 96, 170, false, 12F, 13.8F, -36F, 3.2F, 2F, 1.6F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 96, 170, false, -15.2F, 13.8F, 33.4F, 3.2F, 2F, 1.6F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 96, 170, false, 12F, 13.8F, 33.4F, 3.2F, 2F, 1.6F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition picape_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 7.3F, -23F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 7.3F, -23F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 7.3F, 27F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 7.3F, 27F);
		p(r, "frente0", 129, 112, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 10.9F, -36F, -1.5708F, 0F, 0F);
		p(r, "capo0", 0, 135, false, -15.25F, -1F, -2.25F, 30.5F, 1F, 4.5F, 0F, 16.4F, -34F, -0.1974F, 0F, 0F);
		p(r, "capo1", 155, 59, false, -15.5F, -1F, -7.75F, 31F, 1F, 15.5F, 0F, 18F, -24.5F, -0.1587F, 0F, 0F);
		p(r, "teto", 145, 98, false, -13F, -1F, -6F, 26F, 1F, 12F, 0F, 30.3F, -0.5F, 0F, 0F, 0F);
		p(r, "luneta", 46, 112, false, -15.25F, -1F, -5.5F, 30.5F, 1F, 11F, 0F, 25.05F, 6.95F, 1.3013F, 0F, 0F);
		p(r, "costas", 0, 98, false, -14.25F, -1F, -6.5F, 28.5F, 1F, 13F, 0F, 12.3F, 40F, 1.5708F, 0F, 0F);
		p(r, "fundo_cabine", 83, 98, false, -14.6F, 5F, 8F, 29.2F, 12.6F, 1.4F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "quinafd", 172, 125, false, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, 14.5577F, 11.1016F, -33.9838F, -0.445F, -0.0813F, -1.5321F);
		p(r, "quinafe", 172, 125, true, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, -14.5577F, 11.1016F, -33.9838F, -0.445F, 0.0813F, 1.5321F);
		p(r, "paralamad", 95, 59, false, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, 15.5F, 11.9038F, -24.4523F, 0F, -0.0798F, -1.5708F);
		p(r, "paralamae", 95, 59, true, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, -15.5F, 11.9038F, -24.4523F, 0F, 0.0798F, 1.5708F);
		p(r, "portasd", 0, 31, false, -7F, -1F, -13.25F, 14F, 1F, 26.5F, 15.5F, 12.65F, -3.9983F, 0F, -0.0115F, -1.5708F);
		p(r, "portase", 0, 31, true, -7F, -1F, -13.25F, 14F, 1F, 26.5F, -15.5F, 12.65F, -3.9983F, 0F, 0.0115F, 1.5708F);
		p(r, "traseirad", 116, 0, false, -7.5F, -1F, -14.25F, 15F, 1F, 28.5F, 15.5F, 12.95F, 23.0016F, 0F, -0.0107F, -1.5708F);
		p(r, "traseirae", 116, 0, true, -7.5F, -1F, -14.25F, 15F, 1F, 28.5F, -15.5F, 12.95F, 23.0016F, 0F, 0.0107F, 1.5708F);
		p(r, "quinatd", 65, 125, false, -7.25F, -1F, -3.5F, 14.5F, 1F, 7F, 14.8867F, 12.7226F, 38.4153F, 0.4196F, 0.2198F, -1.4738F);
		p(r, "quinate", 65, 125, true, -7.25F, -1F, -3.5F, 14.5F, 1F, 7F, -14.8867F, 12.7226F, 38.4153F, 0.4196F, -0.2198F, 1.4738F);
		p(r, "cabined", 81, 31, false, -5.75F, -1F, -12.75F, 11.5F, 1F, 25.5F, 14.25F, 24.8681F, -4.3861F, -0.0036F, -0.0156F, -1.342F);
		p(r, "cabinee", 81, 31, true, -5.75F, -1F, -12.75F, 11.5F, 1F, 25.5F, -14.25F, 24.8681F, -4.3861F, -0.0036F, 0.0156F, 1.342F);
		p(r, "retroe", 86, 135, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, -16.8F, 19.4F, -14F, 0F, 0F, 0F);
		p(r, "retrod", 86, 135, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, 16.8F, 19.4F, -14F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition picape_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 7.3F, -23F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 7.3F, -23F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 7.3F, 27F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 7.3F, 27F);
		p(r, "frente0", 129, 112, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 10.9F, -36F, -1.5708F, 0F, 0F);
		p(r, "parabrisa", 0, 81, false, -15.25F, -1F, -7.75F, 30.5F, 1F, 15.5F, 0F, 24.75F, -11.75F, -0.8132F, 0F, 0F);
		p(r, "teto", 145, 98, false, -13F, -1F, -6F, 26F, 1F, 12F, 0F, 30.3F, -0.5F, 0F, 0F, 0F);
		p(r, "luneta", 46, 112, false, -15.25F, -1F, -5.5F, 30.5F, 1F, 11F, 0F, 25.05F, 6.95F, 1.3013F, 0F, 0F);
		p(r, "costas", 0, 98, false, -14.25F, -1F, -6.5F, 28.5F, 1F, 13F, 0F, 12.3F, 40F, 1.5708F, 0F, 0F);
		p(r, "cacamba", 0, 0, false, -14F, 9F, 9.4F, 28F, 1F, 30F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "quinafd", 172, 125, false, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, 14.5577F, 11.1016F, -33.9838F, -0.445F, -0.0813F, -1.5321F);
		p(r, "quinafe", 172, 125, true, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, -14.5577F, 11.1016F, -33.9838F, -0.445F, 0.0813F, 1.5321F);
		p(r, "paralamad", 95, 59, false, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, 15.5F, 11.9038F, -24.4523F, 0F, -0.0798F, -1.5708F);
		p(r, "paralamae", 95, 59, true, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, -15.5F, 11.9038F, -24.4523F, 0F, 0.0798F, 1.5708F);
		p(r, "portasd", 0, 31, false, -7F, -1F, -13.25F, 14F, 1F, 26.5F, 15.5F, 12.65F, -3.9983F, 0F, -0.0115F, -1.5708F);
		p(r, "portase", 0, 31, true, -7F, -1F, -13.25F, 14F, 1F, 26.5F, -15.5F, 12.65F, -3.9983F, 0F, 0.0115F, 1.5708F);
		p(r, "traseirad", 116, 0, false, -7.5F, -1F, -14.25F, 15F, 1F, 28.5F, 15.5F, 12.95F, 23.0016F, 0F, -0.0107F, -1.5708F);
		p(r, "traseirae", 116, 0, true, -7.5F, -1F, -14.25F, 15F, 1F, 28.5F, -15.5F, 12.95F, 23.0016F, 0F, 0.0107F, 1.5708F);
		p(r, "quinatd", 65, 125, false, -7.25F, -1F, -3.5F, 14.5F, 1F, 7F, 14.8867F, 12.7226F, 38.4153F, 0.4196F, 0.2198F, -1.4738F);
		p(r, "quinate", 65, 125, true, -7.25F, -1F, -3.5F, 14.5F, 1F, 7F, -14.8867F, 12.7226F, 38.4153F, 0.4196F, -0.2198F, 1.4738F);
		p(r, "cabined", 81, 31, false, -5.75F, -1F, -12.75F, 11.5F, 1F, 25.5F, 14.25F, 24.8681F, -4.3861F, -0.0036F, -0.0156F, -1.342F);
		p(r, "cabinee", 81, 31, true, -5.75F, -1F, -12.75F, 11.5F, 1F, 25.5F, -14.25F, 24.8681F, -4.3861F, -0.0036F, 0.0156F, 1.342F);
		p(r, "piso0", 155, 31, false, -12F, 3.5F, -34F, 24F, 1F, 24F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "piso1", 155, 31, false, -12F, 3.5F, -10F, 24F, 1F, 24F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "piso2", 155, 31, false, -12F, 3.5F, 14F, 24F, 1F, 24F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "poco0", 0, 59, false, -11.4F, 4.5F, -30F, 22.8F, 7.5F, 14F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "poco1", 92, 81, false, -11.4F, 4.5F, 20F, 22.8F, 3F, 14F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "motor", 108, 125, false, -14.4F, 9F, -20F, 28.8F, 4F, 3F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "painel", 0, 125, false, -14F, 12F, -17F, 28F, 5.2F, 4.5F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "mostrador", 96, 135, false, -11F, 17.2F, -15F, 7F, 1.4F, 2F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "volante", 205, 125, false, -3F, -3F, -0.5F, 6F, 6F, 1F, -7.5F, 17.8F, -10F, -0.45F, 0F, 0F);
		p(r, "assentoe", 0, 112, false, -13.5F, 4.4F, -7F, 12F, 1.8F, 11F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "encostoe", 166, 81, false, -6F, 0F, 0F, 12F, 13F, 2F, -7.5F, 7.3F, 3F, 0.12F, 0F, 0F);
		p(r, "apoioe", 70, 135, false, -3F, 13F, 0.2F, 6F, 4F, 1.6F, -7.5F, 7.3F, 3F, 0.12F, 0F, 0F);
		p(r, "retroe", 86, 135, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, -16.8F, 19.4F, -14F, 0F, 0F, 0F);
		p(r, "assentod", 0, 112, false, 1.5F, 4.4F, -7F, 12F, 1.8F, 11F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "encostod", 166, 81, false, -6F, 0F, 0F, 12F, 13F, 2F, 7.5F, 7.3F, 3F, 0.12F, 0F, 0F);
		p(r, "apoiod", 70, 135, false, -3F, 13F, 0.2F, 6F, 4F, 1.6F, 7.5F, 7.3F, 3F, 0.12F, 0F, 0F);
		p(r, "retrod", 86, 135, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, 16.8F, 19.4F, -14F, 0F, 0F, 0F);
		p(roda0, "r0_face", 203, 0, false, -2F, -7.3F, -7.3F, 4F, 14.6F, 14.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 203, 0, false, -2F, -7.3F, -7.3F, 4F, 14.6F, 14.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 203, 0, false, -2F, -7.3F, -7.3F, 4F, 14.6F, 14.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 203, 0, false, -2F, -7.3F, -7.3F, 4F, 14.6F, 14.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 74, 59, false, -1.95F, -7.27F, -3.25F, 3.9F, 14.54F, 6.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition picape_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 7.3F, -23F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 7.3F, -23F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 7.3F, 27F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 7.3F, 27F);
		p(r, "parabrisa", 0, 81, false, -15.25F, -1F, -7.75F, 30.5F, 1F, 15.5F, 0F, 24.75F, -11.75F, -0.8132F, 0F, 0F);
		p(r, "luneta", 46, 112, false, -15.25F, -1F, -5.5F, 30.5F, 1F, 11F, 0F, 25.05F, 6.95F, 1.3013F, 0F, 0F);
		p(r, "cabined", 81, 31, false, -5.75F, -1F, -12.75F, 11.5F, 1F, 25.5F, 14.25F, 24.8681F, -4.3861F, -0.0036F, -0.0156F, -1.342F);
		p(r, "cabinee", 81, 31, true, -5.75F, -1F, -12.75F, 11.5F, 1F, 25.5F, -14.25F, 24.8681F, -4.3861F, -0.0036F, 0.0156F, 1.342F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition picape_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 7.3F, -23F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 7.3F, -23F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 7.3F, 27F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 7.3F, 27F);
		p(r, "frente0", 129, 112, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 10.9F, -36F, -1.5708F, 0F, 0F);
		p(r, "costas", 0, 98, false, -14.25F, -1F, -6.5F, 28.5F, 1F, 13F, 0F, 12.3F, 40F, 1.5708F, 0F, 0F);
		p(r, "quinatd", 65, 125, false, -7.25F, -1F, -3.5F, 14.5F, 1F, 7F, 14.8867F, 12.7226F, 38.4153F, 0.4196F, 0.2198F, -1.4738F);
		p(r, "quinate", 65, 125, true, -7.25F, -1F, -3.5F, 14.5F, 1F, 7F, -14.8867F, 12.7226F, 38.4153F, 0.4196F, -0.2198F, 1.4738F);
		p(r, "mostrador", 96, 135, false, -11F, 17.2F, -15F, 7F, 1.4F, 2F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "pisca0", 114, 135, false, -15.2F, 13.8F, -37F, 3.2F, 2F, 1.6F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 114, 135, false, 12F, 13.8F, -37F, 3.2F, 2F, 1.6F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 114, 135, false, -15.2F, 13.8F, 39.4F, 3.2F, 2F, 1.6F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 114, 135, false, 12F, 13.8F, 39.4F, 3.2F, 2F, 1.6F, 0F, 1.8F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition bicicleta_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, 0F, 5.5F, -9.5F);
		PartDefinition roda2 = roda(r, 2, 0F, 5.5F, 9F);
		p(r, "garfo-0.9", 48, 0, false, -0.25F, 0F, -0.25F, 0.5F, 9F, 0.5F, -0.9F, 5.5F, -9.5F, 0.3588F, 0F, 0F);
		p(r, "baixo-0.9", 70, 0, false, -0.25F, 0F, -0.25F, 0.5F, 8.5F, 0.5F, -0.9F, 5.5F, 9F, -1.6332F, 0F, 0F);
		p(r, "tirante-0.9", 50, 0, false, -0.25F, 0F, -0.25F, 0.5F, 9.5F, 0.5F, -0.9F, 5.5F, 9F, -0.6414F, 0F, 0F);
		p(r, "garfo0.9", 48, 0, false, -0.25F, 0F, -0.25F, 0.5F, 9F, 0.5F, 0.9F, 5.5F, -9.5F, 0.3588F, 0F, 0F);
		p(r, "baixo0.9", 70, 0, false, -0.25F, 0F, -0.25F, 0.5F, 8.5F, 0.5F, 0.9F, 5.5F, 9F, -1.6332F, 0F, 0F);
		p(r, "tirante0.9", 50, 0, false, -0.25F, 0F, -0.25F, 0.5F, 9.5F, 0.5F, 0.9F, 5.5F, 9F, -0.6414F, 0F, 0F);
		p(r, "direcao", 94, 0, false, -0.5F, 0F, -0.5F, 1F, 6.5F, 1F, 0F, 11.5F, -7.2F, 0.3514F, 0F, 0F);
		p(r, "cano_cima", 44, 0, false, -0.5F, 0F, -0.5F, 1F, 10F, 1F, 0F, 13.4F, -6.4F, 1.6116F, 0F, 0F);
		p(r, "cano_baixo", 36, 0, false, -0.5F, 0F, -0.5F, 1F, 11F, 1F, 0F, 12F, -7F, 2.2896F, 0F, 0F);
		p(r, "cano_selim", 40, 0, false, -0.5F, 0F, -0.5F, 1F, 10.5F, 1F, 0F, 5F, 1F, 0.2934F, 0F, 0F);
		return LayerDefinition.create(m, 128, 128);
	}

	public static LayerDefinition bicicleta_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, 0F, 5.5F, -9.5F);
		PartDefinition roda2 = roda(r, 2, 0F, 5.5F, 9F);
		p(roda0, "r0_face", 0, 0, false, -0.5F, -5.5F, -5.5F, 1F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 24, 0, false, -0.45F, -5.47F, -2.5F, 0.9F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 24, 0, false, -0.45F, -5.47F, -2.5F, 0.9F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 24, 0, false, -0.45F, -5.47F, -2.5F, 0.9F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 24, 0, false, -0.45F, -5.47F, -2.5F, 0.9F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 0, 0, false, -0.5F, -5.5F, -5.5F, 1F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 24, 0, false, -0.45F, -5.47F, -2.5F, 0.9F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 24, 0, false, -0.45F, -5.47F, -2.5F, 0.9F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 24, 0, false, -0.45F, -5.47F, -2.5F, 0.9F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 24, 0, false, -0.45F, -5.47F, -2.5F, 0.9F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(r, "guidao", 69, 22, false, -5.5F, 17.2F, -5.6F, 11F, 1F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "selim", 98, 0, false, -1.75F, 14.6F, 1.4F, 3.5F, 1.2F, 5.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "farol", 54, 22, false, -1F, 14.6F, -8.4F, 2F, 2F, 1.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "coroa", 116, 0, false, 1F, 3.4F, -0.6F, 0.5F, 3.2F, 3.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe_de_vela0", 52, 22, false, -2.05F, 5F, 0.75F, 0.5F, 4F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pedal0", 61, 22, false, -3.9F, 8.8F, 0.1F, 2F, 0.5F, 1.8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pe_de_vela1", 52, 22, false, 1.55F, 1F, 0.75F, 0.5F, 4F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pedal1", 61, 22, false, 1.9F, 0.9F, 0.1F, 2F, 0.5F, 1.8F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "cesta_f", 22, 22, false, -3.5F, 12F, -14F, 7F, 4.5F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "cesta_t", 37, 22, false, -3.5F, 12F, -9.4F, 7F, 4.5F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "cesta_e", 52, 0, false, -3.5F, 12F, -13.5F, 0.5F, 4.5F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "cesta_d", 61, 0, false, 3F, 12F, -13.5F, 0.5F, 4.5F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "cesta_b", 0, 22, false, -3.5F, 12F, -13.5F, 7F, 0.5F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "bagageiro", 72, 0, false, -2F, 11.6F, 5.4F, 4F, 0.5F, 7F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "refletor", 93, 22, false, -0.75F, 9.6F, 14.2F, 1.5F, 1.5F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 128, 128);
	}

	public static LayerDefinition bicicleta_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, 0F, 5.5F, -9.5F);
		PartDefinition roda2 = roda(r, 2, 0F, 5.5F, 9F);
		return LayerDefinition.create(m, 128, 128);
	}

	public static LayerDefinition bicicleta_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, 0F, 5.5F, -9.5F);
		PartDefinition roda2 = roda(r, 2, 0F, 5.5F, 9F);
		p(r, "farol", 54, 22, false, -1F, 14.6F, -8.4F, 2F, 2F, 1.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "refletor", 93, 22, false, -0.75F, 9.6F, 14.2F, 1.5F, 1.5F, 0.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 128, 128);
	}

	public static LayerDefinition patinete_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, 0F, 2.5F, -9.5F);
		PartDefinition roda2 = roda(r, 2, 0F, 2.5F, 9F);
		p(r, "prancha", 4, 0, false, -2.75F, 2.4F, -6F, 5.5F, 1.2F, 13F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pescoco", 77, 0, false, -0.75F, 0F, -0.75F, 1.5F, 4.5F, 1.5F, 0F, 3F, -6F, -0.6389F, 0F, 0F);
		p(r, "haste", 0, 0, false, -0.5F, 0F, -0.5F, 1F, 17F, 1F, 0F, 2.5F, -9.5F, 0.1622F, 0F, 0F);
		p(r, "paralama", 62, 0, false, -1.25F, 5F, 6.6F, 2.5F, 0.5F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 128, 128);
	}

	public static LayerDefinition patinete_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, 0F, 2.5F, -9.5F);
		PartDefinition roda2 = roda(r, 2, 0F, 2.5F, 9F);
		p(roda0, "r0_face", 41, 0, false, -0.75F, -2.5F, -2.5F, 1.5F, 5F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 54, 0, false, -0.7F, -2.47F, -1.25F, 1.4F, 4.94F, 2.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 54, 0, false, -0.7F, -2.47F, -1.25F, 1.4F, 4.94F, 2.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 54, 0, false, -0.7F, -2.47F, -1.25F, 1.4F, 4.94F, 2.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 54, 0, false, -0.7F, -2.47F, -1.25F, 1.4F, 4.94F, 2.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 41, 0, false, -0.75F, -2.5F, -2.5F, 1.5F, 5F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 54, 0, false, -0.7F, -2.47F, -1.25F, 1.4F, 4.94F, 2.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 54, 0, false, -0.7F, -2.47F, -1.25F, 1.4F, 4.94F, 2.5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 54, 0, false, -0.7F, -2.47F, -1.25F, 1.4F, 4.94F, 2.5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 54, 0, false, -0.7F, -2.47F, -1.25F, 1.4F, 4.94F, 2.5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(r, "prancha", 4, 0, false, -2.75F, 2.4F, -6F, 5.5F, 1.2F, 13F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "guidao", 88, 0, false, -5F, 18.6F, -7.4F, 10F, 1F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "visor", 110, 0, false, -1F, 19.6F, -7.6F, 2F, 0.5F, 1.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "farol", 83, 0, false, -0.75F, 15F, -8.8F, 1.5F, 1.5F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 128, 128);
	}

	public static LayerDefinition patinete_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, 0F, 2.5F, -9.5F);
		PartDefinition roda2 = roda(r, 2, 0F, 2.5F, 9F);
		return LayerDefinition.create(m, 128, 128);
	}

	public static LayerDefinition patinete_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, 0F, 2.5F, -9.5F);
		PartDefinition roda2 = roda(r, 2, 0F, 2.5F, 9F);
		p(r, "visor", 110, 0, false, -1F, 19.6F, -7.6F, 2F, 0.5F, 1.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "farol", 83, 0, false, -0.75F, 15F, -8.8F, 1.5F, 1.5F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 128, 128);
	}

	public static LayerDefinition policia_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 5.5F, -22.5F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 5.5F, -22.5F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 5.5F, 22F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 5.5F, 22F);
		p(r, "frente0", 0, 176, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 9.1F, -36F, -1.5708F, 0F, 0F);
		p(r, "capo0", 91, 198, false, -15.25F, -1F, -2.25F, 30.5F, 1F, 4.5F, 0F, 14.6F, -34F, -0.1974F, 0F, 0F);
		p(r, "capo1", 120, 125, false, -15.5F, -1F, -7.75F, 31F, 1F, 15.5F, 0F, 16.2F, -24.5F, -0.1587F, 0F, 0F);
		p(r, "teto", 0, 76, false, -13F, -1F, -11.75F, 26F, 1F, 23.5F, 0F, 28.5F, 5.25F, 0F, 0F, 0F);
		p(r, "luneta", 166, 143, false, -15.25F, -1F, -7.25F, 30.5F, 1F, 14.5F, 0F, 23.55F, 22.25F, 0.756F, 0F, 0F);
		p(r, "mala", 150, 176, false, -15.5F, -1F, -4.5F, 31F, 1F, 9F, 0F, 18.1F, 31.75F, 0.1171F, 0F, 0F);
		p(r, "costas", 17, 160, false, -14.25F, -1F, -7F, 28.5F, 1F, 14F, 0F, 10.8F, 36F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 209, 188, false, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, 14.5577F, 9.3016F, -33.9838F, -0.445F, -0.0813F, -1.5321F);
		p(r, "quinafe", 0, 198, false, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, -14.5577F, 9.3016F, -33.9838F, -0.445F, 0.0813F, 1.5321F);
		p(r, "paralamad", 0, 125, false, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, 15.5F, 10.1038F, -24.4523F, 0F, -0.0798F, -1.5708F);
		p(r, "paralamae", 60, 125, false, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, -15.5F, 10.1038F, -24.4523F, 0F, 0.0798F, 1.5708F);
		p(r, "portasd", 0, 46, false, -7F, -1F, -14.25F, 14F, 1F, 28.5F, 15.5F, 10.85F, -2.9984F, 0F, -0.0107F, -1.5708F);
		p(r, "portase", 85, 46, false, -7F, -1F, -14.25F, 14F, 1F, 28.5F, -15.5F, 10.85F, -2.9984F, 0F, 0.0107F, 1.5708F);
		p(r, "traseirad", 0, 101, false, -7.25F, -1F, -11.25F, 14.5F, 1F, 22.5F, 15.5F, 11.125F, 22.0014F, 0F, -0.0114F, -1.5708F);
		p(r, "traseirae", 74, 101, false, -7.25F, -1F, -11.25F, 14.5F, 1F, 22.5F, -15.5F, 11.125F, 22.0014F, 0F, 0.0114F, 1.5708F);
		p(r, "quinatd", 129, 188, false, -7.25F, -1F, -2.75F, 14.5F, 1F, 5.5F, 14.8621F, 11.0292F, 34.4721F, 0.4123F, 0.1254F, -1.5161F);
		p(r, "quinate", 169, 188, false, -7.25F, -1F, -2.75F, 14.5F, 1F, 5.5F, -14.8621F, 11.0292F, 34.4721F, 0.4123F, -0.1254F, 1.5161F);
		p(r, "cabined", 0, 0, false, -5.75F, -1F, -22.5F, 11.5F, 1F, 45F, 14.25F, 23.2484F, 5.1574F, -0.0041F, -0.0172F, -1.337F);
		p(r, "cabinee", 113, 0, false, -5.75F, -1F, -22.5F, 11.5F, 1F, 45F, -14.25F, 23.2484F, 5.1574F, -0.0041F, 0.0172F, 1.337F);
		p(r, "retroe", 44, 205, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, -16.8F, 17.6F, -14F, 0F, 0F, 0F);
		p(r, "retrod", 44, 205, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, 16.8F, 17.6F, -14F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition policia_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 5.5F, -22.5F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 5.5F, -22.5F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 5.5F, 22F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 5.5F, 22F);
		p(r, "frente0", 0, 176, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 9.1F, -36F, -1.5708F, 0F, 0F);
		p(r, "parabrisa", 0, 143, false, -15.25F, -1F, -7.75F, 30.5F, 1F, 15.5F, 0F, 22.95F, -11.75F, -0.8132F, 0F, 0F);
		p(r, "teto", 0, 76, false, -13F, -1F, -11.75F, 26F, 1F, 23.5F, 0F, 28.5F, 5.25F, 0F, 0F, 0F);
		p(r, "barra", 0, 205, false, -9F, 28.5F, -0.5F, 18F, 1F, 4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "cupulae", 161, 198, false, -8.6F, 29.5F, 0F, 7.2F, 2.4F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "cupulad", 182, 198, false, 1.4F, 29.5F, 0F, 7.2F, 2.4F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "luneta", 166, 143, false, -15.25F, -1F, -7.25F, 30.5F, 1F, 14.5F, 0F, 23.55F, 22.25F, 0.756F, 0F, 0F);
		p(r, "costas", 17, 160, false, -14.25F, -1F, -7F, 28.5F, 1F, 14F, 0F, 10.8F, 36F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 209, 188, false, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, 14.5577F, 9.3016F, -33.9838F, -0.445F, -0.0813F, -1.5321F);
		p(r, "quinafe", 0, 198, false, -5.5F, -1F, -2.75F, 11F, 1F, 5.5F, -14.5577F, 9.3016F, -33.9838F, -0.445F, 0.0813F, 1.5321F);
		p(r, "paralamad", 0, 125, false, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, 15.5F, 10.1038F, -24.4523F, 0F, -0.0798F, -1.5708F);
		p(r, "paralamae", 60, 125, false, -6.75F, -1F, -8.25F, 13.5F, 1F, 16.5F, -15.5F, 10.1038F, -24.4523F, 0F, 0.0798F, 1.5708F);
		p(r, "portasd", 0, 46, false, -7F, -1F, -14.25F, 14F, 1F, 28.5F, 15.5F, 10.85F, -2.9984F, 0F, -0.0107F, -1.5708F);
		p(r, "portase", 85, 46, false, -7F, -1F, -14.25F, 14F, 1F, 28.5F, -15.5F, 10.85F, -2.9984F, 0F, 0.0107F, 1.5708F);
		p(r, "traseirad", 0, 101, false, -7.25F, -1F, -11.25F, 14.5F, 1F, 22.5F, 15.5F, 11.125F, 22.0014F, 0F, -0.0114F, -1.5708F);
		p(r, "traseirae", 74, 101, false, -7.25F, -1F, -11.25F, 14.5F, 1F, 22.5F, -15.5F, 11.125F, 22.0014F, 0F, 0.0114F, 1.5708F);
		p(r, "quinatd", 129, 188, false, -7.25F, -1F, -2.75F, 14.5F, 1F, 5.5F, 14.8621F, 11.0292F, 34.4721F, 0.4123F, 0.1254F, -1.5161F);
		p(r, "quinate", 169, 188, false, -7.25F, -1F, -2.75F, 14.5F, 1F, 5.5F, -14.8621F, 11.0292F, 34.4721F, 0.4123F, -0.1254F, 1.5161F);
		p(r, "cabined", 0, 0, false, -5.75F, -1F, -22.5F, 11.5F, 1F, 45F, 14.25F, 23.2484F, 5.1574F, -0.0041F, -0.0172F, -1.337F);
		p(r, "cabinee", 113, 0, false, -5.75F, -1F, -22.5F, 11.5F, 1F, 45F, -14.25F, 23.2484F, 5.1574F, -0.0041F, 0.0172F, 1.337F);
		p(r, "piso0", 99, 76, false, -12F, 3.5F, -34F, 24F, 1F, 23F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso1", 99, 76, false, -12F, 3.5F, -11.3333F, 24F, 1F, 23F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "piso2", 99, 76, false, -12F, 3.5F, 11.3333F, 24F, 1F, 23F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco0", 148, 101, false, -11.4F, 4.5F, -29.5F, 22.8F, 7.5F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco1", 92, 143, false, -11.4F, 4.5F, 15F, 22.8F, 3F, 14F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "motor", 65, 188, false, -14.4F, 9F, -20F, 28.8F, 4F, 3F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 0, 188, false, -14F, 12F, -17F, 28F, 5.2F, 4.5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "mostrador", 54, 205, false, -11F, 17.2F, -15F, 7F, 1.4F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "volante", 77, 198, false, -3F, -3F, -0.5F, 6F, 6F, 1F, -7.5F, 16F, -10F, -0.45F, 0F, 0F);
		p(r, "assentoe", 188, 160, false, -13.5F, 4.4F, -7F, 12F, 1.8F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe", 160, 160, false, -6F, 0F, 0F, 12F, 13F, 2F, -7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "apoioe", 203, 198, false, -3F, 13F, 0.2F, 6F, 4F, 1.6F, -7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "retroe", 44, 205, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, -16.8F, 17.6F, -14F, 0F, 0F, 0F);
		p(r, "assentod", 188, 160, false, 1.5F, 4.4F, -7F, 12F, 1.8F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod", 160, 160, false, -6F, 0F, 0F, 12F, 13F, 2F, 7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "apoiod", 203, 198, false, -3F, 13F, 0.2F, 6F, 4F, 1.6F, 7.5F, 5.5F, 3F, 0.12F, 0F, 0F);
		p(r, "retrod", 44, 205, false, -1.5F, 0F, -1F, 3F, 2.6F, 2F, 16.8F, 17.6F, -14F, 0F, 0F, 0F);
		p(r, "bancot", 76, 176, false, -13.5F, 4.4F, 9F, 27F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostot", 102, 160, false, -13.5F, 0F, 0F, 27F, 12.5F, 2F, 0F, 5.5F, 19F, 0.1F, 0F, 0F);
		p(roda0, "r0_face", 222, 101, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 222, 101, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 222, 101, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 222, 101, false, -1.75F, -5.5F, -5.5F, 3.5F, 11F, 11F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 0, 160, false, -1.7F, -5.47F, -2.5F, 3.4F, 10.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition policia_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 5.5F, -22.5F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 5.5F, -22.5F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 5.5F, 22F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 5.5F, 22F);
		p(r, "parabrisa", 0, 143, false, -15.25F, -1F, -7.75F, 30.5F, 1F, 15.5F, 0F, 22.95F, -11.75F, -0.8132F, 0F, 0F);
		p(r, "luneta", 166, 143, false, -15.25F, -1F, -7.25F, 30.5F, 1F, 14.5F, 0F, 23.55F, 22.25F, 0.756F, 0F, 0F);
		p(r, "cabined", 0, 0, false, -5.75F, -1F, -22.5F, 11.5F, 1F, 45F, 14.25F, 23.2484F, 5.1574F, -0.0041F, -0.0172F, -1.337F);
		p(r, "cabinee", 113, 0, false, -5.75F, -1F, -22.5F, 11.5F, 1F, 45F, -14.25F, 23.2484F, 5.1574F, -0.0041F, 0.0172F, 1.337F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition policia_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -13.7F, 5.5F, -22.5F);
		PartDefinition roda1 = roda(r, 1, 13.7F, 5.5F, -22.5F);
		PartDefinition roda2 = roda(r, 2, -13.7F, 5.5F, 22F);
		PartDefinition roda3 = roda(r, 3, 13.7F, 5.5F, 22F);
		p(r, "frente0", 0, 176, false, -13.75F, -1F, -5.25F, 27.5F, 1F, 10.5F, 0F, 9.1F, -36F, -1.5708F, 0F, 0F);
		p(r, "giroe", 33, 198, false, -8.8F, 29.3F, -0.2F, 7.6F, 2.8F, 3.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "girod", 55, 198, false, 1.2F, 29.3F, -0.2F, 7.6F, 2.8F, 3.4F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "costas", 17, 160, false, -14.25F, -1F, -7F, 28.5F, 1F, 14F, 0F, 10.8F, 36F, 1.5708F, 0F, 0F);
		p(r, "quinatd", 129, 188, false, -7.25F, -1F, -2.75F, 14.5F, 1F, 5.5F, 14.8621F, 11.0292F, 34.4721F, 0.4123F, 0.1254F, -1.5161F);
		p(r, "quinate", 169, 188, false, -7.25F, -1F, -2.75F, 14.5F, 1F, 5.5F, -14.8621F, 11.0292F, 34.4721F, 0.4123F, -0.1254F, 1.5161F);
		p(r, "mostrador", 54, 205, false, -11F, 17.2F, -15F, 7F, 1.4F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca0", 72, 205, false, -15.2F, 13.8F, -37F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 72, 205, false, 12F, 13.8F, -37F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 72, 205, false, -15.2F, 13.8F, 35.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 72, 205, false, 12F, 13.8F, 35.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 256, 256);
	}

	public static LayerDefinition bombeiros_pintura() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -15F, 6F, -31F);
		PartDefinition roda1 = roda(r, 1, 15F, 6F, -31F);
		PartDefinition roda2 = roda(r, 2, -15F, 6F, 28F);
		PartDefinition roda3 = roda(r, 3, 15F, 6F, 28F);
		return LayerDefinition.create(m, 512, 256);
	}

	public static LayerDefinition bombeiros_casco() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -15F, 6F, -31F);
		PartDefinition roda1 = roda(r, 1, 15F, 6F, -31F);
		PartDefinition roda2 = roda(r, 2, -15F, 6F, 28F);
		PartDefinition roda3 = roda(r, 3, 15F, 6F, 28F);
		p(r, "frente0", 0, 192, false, -15.5F, -1F, -6.5F, 31F, 1F, 13F, 0F, 10.5F, -46F, -1.5708F, 0F, 0F);
		p(r, "capo", 214, 192, false, -16.75F, -1F, -4.25F, 33.5F, 1F, 8.5F, 0F, 18.25F, -42F, -0.3029F, 0F, 0F);
		p(r, "parabrisa", 225, 167, false, -16.75F, -1F, -8.5F, 33.5F, 1F, 17F, 0F, 26.25F, -33F, -0.9332F, 0F, 0F);
		p(r, "testa", 130, 192, false, -16.25F, -1F, -4.75F, 32.5F, 1F, 9.5F, 0F, 36.5F, -25F, -0.8622F, 0F, 0F);
		p(r, "costas", 78, 58, false, -16.75F, -1F, -18F, 33.5F, 1F, 36F, 0F, 22F, 46F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 84, 206, false, -6.75F, -1F, -2F, 13.5F, 1F, 4F, 16.2076F, 10.6262F, -44.9906F, -0.6771F, -0.0759F, -1.5099F);
		p(r, "quinafe", 84, 206, true, -6.75F, -1F, -2F, 13.5F, 1F, 4F, -16.2076F, 10.6262F, -44.9906F, -0.6771F, 0.0759F, 1.5099F);
		p(r, "ladod0", 298, 192, false, -7.75F, -1F, -4.25F, 15.5F, 1F, 8.5F, 17F, 11.2635F, -40.9189F, 0F, -0.1651F, -1.5708F);
		p(r, "ladoe0", 346, 192, false, -7.75F, -1F, -4.25F, 15.5F, 1F, 8.5F, -17F, 11.2635F, -40.9189F, 0F, 0.1651F, 1.5708F);
		p(r, "ladod1", 201, 132, false, -12.25F, -1F, -12.5F, 24.5F, 1F, 25F, 17F, 16.1814F, -31.435F, 0F, -0.5937F, -1.5708F);
		p(r, "ladoe1", 300, 132, false, -12.25F, -1F, -12.5F, 24.5F, 1F, 25F, -17F, 16.1814F, -31.435F, 0F, 0.5937F, 1.5708F);
		p(r, "ladod2", 399, 132, false, -15.75F, -1F, -11.75F, 31.5F, 1F, 23.5F, 17F, 20.6943F, -24.2383F, 0F, -0.5281F, -1.5708F);
		p(r, "ladoe2", 0, 167, false, -15.75F, -1F, -11.75F, 31.5F, 1F, 23.5F, -17F, 20.6943F, -24.2383F, 0F, 0.5281F, 1.5708F);
		p(r, "ladod3", 217, 58, false, -18F, -1F, -17F, 36F, 1F, 34F, 17F, 22F, -5F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 357, 58, false, -18F, -1F, -17F, 36F, 1F, 34F, -17F, 22F, -5F, 0F, 0F, 1.5708F);
		p(r, "ladod4", 0, 97, false, -18F, -1F, -17F, 36F, 1F, 34F, 17F, 22F, 29F, 0F, 0F, -1.5708F);
		p(r, "ladoe4", 140, 97, false, -18F, -1F, -17F, 36F, 1F, 34F, -17F, 22F, 29F, 0F, 0F, 1.5708F);
		p(r, "teto0", 280, 97, false, -16.75F, -1F, -17F, 33.5F, 1F, 34F, 0F, 40F, -5F, 0F, 0F, 0F);
		p(r, "piso0", 207, 0, false, -16F, 6F, -44F, 32F, 1F, 45F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "teto1", 0, 132, false, -16.75F, -1F, -17F, 33.5F, 1F, 34F, 0F, 40F, 29F, 0F, 0F, 0F);
		p(r, "piso1", 207, 0, false, -16F, 6F, 1F, 32F, 1F, 45F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco0", 142, 167, false, -12.6F, 6.5F, -39F, 25.2F, 6.5F, 16F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "poco1", 142, 167, false, -12.6F, 6.5F, 20F, 25.2F, 6.5F, 16F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "divisoria", 135, 132, false, -16F, 7F, -13F, 32F, 32F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "painel", 370, 167, false, -15.6F, 11F, -38F, 31.2F, 7.6F, 7F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "volante", 0, 206, false, -3.4F, -3.4F, -0.5F, 6.8F, 6.8F, 1F, -8F, 20.4F, -29.5F, -0.6F, 0F, 0F);
		p(r, "assentoe", 88, 192, false, -13.5F, 9.6F, -27F, 11F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostoe", 344, 167, false, -5.5F, 0F, 0F, 11F, 14F, 2F, -8F, 10.8F, -17.4F, 0.1F, 0F, 0F);
		p(r, "retroe", 16, 206, false, -20.1F, 21F, -35F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "assentod", 88, 192, false, 2.5F, 9.6F, -27F, 11F, 1.8F, 10F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "encostod", 344, 167, false, -5.5F, 0F, 0F, 11F, 14F, 2F, 8F, 10.8F, -17.4F, 0.1F, 0F, 0F);
		p(r, "retrod", 16, 206, false, 17.1F, 21F, -35F, 3F, 6.4F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "leito", 361, 0, false, -5F, 14F, -6F, 10F, 3F, 40F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "leito_pe", 0, 58, false, -3.5F, 7F, -2F, 7F, 7F, 32F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "armario", 115, 0, false, -16F, 22F, -8F, 6F, 14F, 40F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "barra", 26, 206, false, -12F, 40F, -19F, 24F, 1.2F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "cupulae", 452, 192, false, -11.6F, 41.2F, -18.6F, 9.2F, 3.2F, 4.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "cupulad", 479, 192, false, 2.4F, 41.2F, -18.6F, 9.2F, 3.2F, 4.2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "escada-1", 0, 0, false, -5.75F, 42.4F, -11F, 1.5F, 2F, 56F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "escada1", 0, 0, false, 4.25F, 42.4F, -11F, 1.5F, 2F, 56F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "degrau0", 161, 206, false, -4.25F, 43F, -8F, 8.5F, 1F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "degrau1", 161, 206, false, -4.25F, 43F, -2F, 8.5F, 1F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "degrau2", 161, 206, false, -4.25F, 43F, 4F, 8.5F, 1F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "degrau3", 161, 206, false, -4.25F, 43F, 10F, 8.5F, 1F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "degrau4", 161, 206, false, -4.25F, 43F, 16F, 8.5F, 1F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "degrau5", 161, 206, false, -4.25F, 43F, 22F, 8.5F, 1F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "degrau6", 161, 206, false, -4.25F, 43F, 28F, 8.5F, 1F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "degrau7", 161, 206, false, -4.25F, 43F, 34F, 8.5F, 1F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "degrau8", 161, 206, false, -4.25F, 43F, 40F, 8.5F, 1F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "suporte0", 119, 206, false, -7F, 40F, -10F, 14F, 2.4F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "suporte1", 119, 206, false, -7F, 40F, 40F, 14F, 2.4F, 2F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_face", 110, 167, false, -2F, -6F, -6F, 4F, 12F, 12F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b0", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda0, "r0_b1", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda0, "r0_b2", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda0, "r0_b3", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda1, "r1_face", 110, 167, false, -2F, -6F, -6F, 4F, 12F, 12F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b0", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda1, "r1_b1", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda1, "r1_b2", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda1, "r1_b3", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda2, "r2_face", 110, 167, false, -2F, -6F, -6F, 4F, 12F, 12F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b0", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda2, "r2_b1", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda2, "r2_b2", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda2, "r2_b3", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		p(roda3, "r3_face", 110, 167, false, -2F, -6F, -6F, 4F, 12F, 12F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b0", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(roda3, "r3_b1", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 0.7854F, 0F, 0F);
		p(roda3, "r3_b2", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 1.5708F, 0F, 0F);
		p(roda3, "r3_b3", 326, 167, false, -1.95F, -5.97F, -2.5F, 3.9F, 11.94F, 5F, 0F, 0F, 0F, 2.3562F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	public static LayerDefinition bombeiros_vidro() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -15F, 6F, -31F);
		PartDefinition roda1 = roda(r, 1, 15F, 6F, -31F);
		PartDefinition roda2 = roda(r, 2, -15F, 6F, 28F);
		PartDefinition roda3 = roda(r, 3, 15F, 6F, 28F);
		p(r, "parabrisa", 225, 167, false, -16.75F, -1F, -8.5F, 33.5F, 1F, 17F, 0F, 26.25F, -33F, -0.9332F, 0F, 0F);
		p(r, "costas", 78, 58, false, -16.75F, -1F, -18F, 33.5F, 1F, 36F, 0F, 22F, 46F, 1.5708F, 0F, 0F);
		p(r, "ladod1", 201, 132, false, -12.25F, -1F, -12.5F, 24.5F, 1F, 25F, 17F, 16.1814F, -31.435F, 0F, -0.5937F, -1.5708F);
		p(r, "ladoe1", 300, 132, false, -12.25F, -1F, -12.5F, 24.5F, 1F, 25F, -17F, 16.1814F, -31.435F, 0F, 0.5937F, 1.5708F);
		p(r, "ladod2", 399, 132, false, -15.75F, -1F, -11.75F, 31.5F, 1F, 23.5F, 17F, 20.6943F, -24.2383F, 0F, -0.5281F, -1.5708F);
		p(r, "ladoe2", 0, 167, false, -15.75F, -1F, -11.75F, 31.5F, 1F, 23.5F, -17F, 20.6943F, -24.2383F, 0F, 0.5281F, 1.5708F);
		p(r, "ladod3", 217, 58, false, -18F, -1F, -17F, 36F, 1F, 34F, 17F, 22F, -5F, 0F, 0F, -1.5708F);
		p(r, "ladoe3", 357, 58, false, -18F, -1F, -17F, 36F, 1F, 34F, -17F, 22F, -5F, 0F, 0F, 1.5708F);
		p(r, "divisoria", 135, 132, false, -16F, 7F, -13F, 32F, 32F, 1F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}

	public static LayerDefinition bombeiros_luz() {
		MeshDefinition m = new MeshDefinition();
		PartDefinition r = m.getRoot();
		PartDefinition roda0 = roda(r, 0, -15F, 6F, -31F);
		PartDefinition roda1 = roda(r, 1, 15F, 6F, -31F);
		PartDefinition roda2 = roda(r, 2, -15F, 6F, 28F);
		PartDefinition roda3 = roda(r, 3, 15F, 6F, 28F);
		p(r, "frente0", 0, 192, false, -15.5F, -1F, -6.5F, 31F, 1F, 13F, 0F, 10.5F, -46F, -1.5708F, 0F, 0F);
		p(r, "costas", 78, 58, false, -16.75F, -1F, -18F, 33.5F, 1F, 36F, 0F, 22F, 46F, 1.5708F, 0F, 0F);
		p(r, "quinafd", 84, 206, false, -6.75F, -1F, -2F, 13.5F, 1F, 4F, 16.2076F, 10.6262F, -44.9906F, -0.6771F, -0.0759F, -1.5099F);
		p(r, "quinafe", 84, 206, true, -6.75F, -1F, -2F, 13.5F, 1F, 4F, -16.2076F, 10.6262F, -44.9906F, -0.6771F, 0.0759F, 1.5099F);
		p(r, "giroe", 394, 192, false, -11.8F, 41F, -18.8F, 9.6F, 3.6F, 4.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "girod", 423, 192, false, 2.2F, 41F, -18.8F, 9.6F, 3.6F, 4.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca0", 151, 206, false, -16.8F, 15.2F, -47F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca1", 151, 206, false, 13.6F, 15.2F, -47F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca2", 151, 206, false, -16.8F, 15.2F, 45.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		p(r, "pisca3", 151, 206, false, 13.6F, 15.2F, 45.4F, 3.2F, 2F, 1.6F, 0F, 0F, 0F, 0F, 0F, 0F);
		return LayerDefinition.create(m, 512, 256);
	}
}
