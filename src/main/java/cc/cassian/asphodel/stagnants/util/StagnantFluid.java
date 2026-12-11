package cc.cassian.asphodel.stagnants.util;

import cc.cassian.asphodel.references.Identifiable;
import cc.cassian.asphodel.util.CommonUtils;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public class StagnantFluid implements Identifiable {
	private final @Nullable Fluid fluid;
	private final Identifier id;
	private final Integer tint;
	private final DataComponentPatch patch;
	private final Identifier texture;

	public StagnantFluid(Fluid fluid) {
		this(fluid, DataComponentPatch.EMPTY);
	}

	public StagnantFluid(Fluid fluid, DataComponentPatch patch) {
		this.id = fluid.builtInRegistryHolder().asphodel$identifier();
		this.fluid = fluid;
		this.tint = null;
		this.patch = patch;
		this.texture = null;
	}

	public StagnantFluid(Identifier id) {
		this(id, null, DataComponentPatch.EMPTY);
	}

	public StagnantFluid(Identifier id, Integer tint) {
		this(id, tint, DataComponentPatch.EMPTY);
	}

	public StagnantFluid(Identifier id, Integer tint, DataComponentPatch patch) {
		this(id, tint, patch, null);
	}

	public StagnantFluid(Identifier id, Integer tint, DataComponentPatch patch, Identifier texture) {
		this.id = id;
		this.fluid = null;
		this.tint = tint;
		this.patch = patch;
		this.texture = texture;
	}

	public @Nullable Fluid getFluid() {
		return fluid;
	}

	public Integer getTint() {
		return tint;
	}

	@Override
	public Identifier asphodel$identifier() {
		return id;
	}

	public DataComponentPatch getComponents() {
		if (patch == null) return DataComponentPatch.EMPTY;
		return patch;
	}

	public Identifier getTexturePath() {
		if (texture == null) {
			return CommonUtils.id(id.getNamespace(), "block/"+id.getPath()+"_still");
		}
		return texture;
	}
}
