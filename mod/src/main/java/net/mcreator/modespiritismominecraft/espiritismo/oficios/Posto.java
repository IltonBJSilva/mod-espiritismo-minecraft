package net.mcreator.modespiritismominecraft.espiritismo.oficios;

import org.jspecify.annotations.Nullable;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.Vec3;

import net.mcreator.modespiritismominecraft.espiritismo.cidade.FiguraEntity;
import net.mcreator.modespiritismominecraft.espiritismo.convivio.Pessoa;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Malha;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Metropoles;
import net.mcreator.modespiritismominecraft.espiritismo.metropole.Urbanismo;
import net.mcreator.modespiritismominecraft.espiritismo.mundo.Modelo;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Balcões com gente que atende, montados num canto livre junto de um prédio público (também em cidades já visitadas). */
public enum Posto {
	AGENCIA(() -> RegistroOficios.POSTO_EMPREGO.get(), Modelo.PREFEITURA, "agência de empregos", "comerciante_f_1"), BANCA(() -> RegistroOficios.BANCA.get(), Modelo.PARQUE, "banca de jornal", "comerciante_m_2");

	final Supplier<Block> bloco;
	final Modelo predio;
	final String nome, visual;
	private static final Map<String, FiguraEntity> GENTE = new HashMap<>();

	Posto(Supplier<Block> bloco, Modelo predio, String nome, String visual) {
		this.bloco = bloco;
		this.predio = predio;
		this.nome = nome;
		this.visual = visual;
	}

	void atender(ServerPlayer p) {
		if (this == AGENCIA)
			Agencia.abrir(p);
		else
			Jornal.banca(p);
	}

	/** Em frente ao balcão, ou à porta do prédio enquanto o balcão não foi montado. */
	@Nullable
	public BlockPos onde(ServerLevel l, Malha.Cidade c, Vec3 de) {
		Long q = Bairro.de(l, c).postos.get(name());
		Enderecos.Porta o = Enderecos.perto(l, c, c == null ? de : new Vec3(c.x(), 0, c.z()), predio);
		return q != null && o != null ? BlockPos.of(q).relative(o.lote().frente(), 2) : o == null ? null : o.pos();
	}

	@EventBusSubscriber
	static final class Eventos {
		@SubscribeEvent
		public static void aoPassar(PlayerTickEvent.Post e) {
			if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 10 != 4 || p.level().dimension() != Level.OVERWORLD)
				return;
			Malha.Cidade c = Enderecos.cidade(p.level(), p.position());
			if (c == null)
				return;
			for (Posto t : Posto.values())
				t.cuidar(p, c);
			Projetos.cuidar(p, c);
		}

		@SubscribeEvent
		public static void aoParar(ServerStoppedEvent e) {
			GENTE.clear();
		}
	}

	private void cuidar(ServerPlayer p, Malha.Cidade c) {
		ServerLevel l = p.level();
		Enderecos.Porta o = Enderecos.perto(l, c, new Vec3(c.x(), 0, c.z()), predio);
		if (o == null || p.position().distanceTo(o.pos().getCenter()) > 52)
			return;
		Bairro b = Bairro.de(l, c);
		Direction f = o.lote().frente();
		Long q = b.postos.get(name());
		if (q == null) {
			BlockPos n = lugar(l, c, o.lote());
			if (n == null)
				return;
			l.setBlockAndUpdate(n, bloco.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, f));
			b.postos.put(name(), n.asLong());
			Bairro.salvar(l);
			q = n.asLong();
		}
		BlockPos n = BlockPos.of(q);
		if (!l.isLoaded(n) || !l.getBlockState(n).is(bloco.get()))
			return;
		String k = Enderecos.chave(c) + name();
		FiguraEntity g = GENTE.get(k);
		if (g == null || g.isRemoved()) {
			g = FiguraEntity.criar(l, Vec3.atBottomCenterOf(n.relative(f.getOpposite())), f.toYRot(), Pessoa.de(9100 + ordinal() + c.semente() % 1000 * 10, visual).naFuncao(nome), FiguraEntity.Pose.EM_PE, false);
			if (g == null)
				return;
			g.papel(this::atender);
			GENTE.put(k, g);
		}
		g.manter(80);
	}

	/** Vão livre de 3 de largura por 2 de fundo e 3 de altura, na frente do lote e longe da entrada; senão, na calçada. */
	@Nullable
	private static BlockPos lugar(ServerLevel l, Malha.Cidade c, Urbanismo.Lote o) {
		Urbanismo u = Urbanismo.de(c);
		int piso = Metropoles.piso(l, c), larg = o.frente().getAxis() == Direction.Axis.Z ? o.a() : o.b();
		for (int z : new int[]{0, 1, 2, 3, 4, -2})
			for (int d = 4; d < larg / 2 - 1; d++)
				for (int s : new int[]{1, -1}) {
					int x = larg / 2 + d * s;
					boolean livre = true;
					for (int a = -1; a <= 1 && livre; a++)
						for (int k = -1; k <= 1 && livre; k++)
							for (int y = 1; y <= 3 && livre; y++) {
								BlockPos q = Enderecos.local(u, piso, o, x + a, y, z + k);
								livre = l.isLoaded(q) && l.getBlockState(q).isAir() && (y > 1 || l.getBlockState(q.below()).isFaceSturdy(l, q.below(), Direction.UP)) && (y < 3 || l.canSeeSky(q));
							}
					if (livre)
						return Enderecos.local(u, piso, o, x, 1, z);
				}
		return null;
	}
}
