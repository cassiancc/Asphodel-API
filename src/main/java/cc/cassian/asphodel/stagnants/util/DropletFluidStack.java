package cc.cassian.asphodel.stagnants.util;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.level.material.Fluid;

public record DropletFluidStack(Fluid fluid, long droplets, DataComponentPatch patch) {
	public FluidVariant asFluidVariant() {
		return FluidVariant.of(fluid, patch);
	}
}