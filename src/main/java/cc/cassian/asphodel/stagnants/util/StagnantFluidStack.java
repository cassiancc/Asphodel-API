package cc.cassian.asphodel.stagnants.util;

import net.minecraft.core.component.*;

import java.util.Objects;

public final class StagnantFluidStack implements DataComponentHolder {
	private final StagnantFluid fluid;
	private final long droplets;
	private final DataComponentPatch patch;
	private final PatchedDataComponentMap components;

	public StagnantFluidStack(StagnantFluid fluid, long droplets, DataComponentPatch patch) {
		this.fluid = fluid;
		this.droplets = droplets;
		this.patch = patch;
		//? if >26 {
		DataComponentMap map = fluid.getFluid() == null ? DataComponentMap.EMPTY : fluid.getFluid().builtInRegistryHolder().components();
		//?} else {
		/*DataComponentMap map = DataComponentMap.EMPTY;
		*///?}
		this.components = PatchedDataComponentMap.fromPatch(map, patch);
	}

	@Override
	public DataComponentMap getComponents() {
		return components;
	}

	public StagnantFluid getFluid() {
		return fluid;
	}

	public long getDroplets() {
		return droplets;
	}
	
	public boolean is(StagnantFluid fluid) {
		return this.fluid.equals(fluid);
	}

	public DataComponentPatch getComponentsPatch() {
		return patch;
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == this) return true;
		if (obj == null || obj.getClass() != this.getClass()) return false;
		var that = (StagnantFluidStack) obj;
		return Objects.equals(this.fluid, that.fluid) &&
				this.droplets == that.droplets &&
				Objects.equals(this.patch, that.patch);
	}

	@Override
	public int hashCode() {
		return Objects.hash(fluid, droplets, patch);
	}

	@Override
	public String toString() {
		return "StagnantFluidStack[" +
				"fluid=" + fluid + ", " +
				"droplets=" + droplets + ", " +
				"patch=" + patch + ']';
	}

	public int getTint() {
		return fluid.getTint(this);
	}
}
