package cc.cassian.asphodel.stagnants;

import cc.cassian.asphodel.Platform;
import cc.cassian.asphodel.stagnants.util.Stagnant;
import cc.cassian.asphodel.stagnants.util.StagnantConstants;
import cc.cassian.asphodel.stagnants.util.StagnantStack;
import cc.cassian.asphodel.stagnants.util.Stagnants;
import cc.cassian.asphodel.util.FluidRendererUtils;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.material.Fluid;

/// A stagnant backed by a vanilla [Fluid].
public class StagnantFluid extends Stagnant {
	private final Fluid fluid;

	public StagnantFluid(Fluid fluid) {
		super(fluid.asphodel$identifier(), null, null);
		this.fluid = fluid;
	}

	public StagnantFluid(Holder<Fluid> fluid) {
		super(fluid.value().asphodel$identifier(), null, null);
		this.fluid = fluid.value();
	}

	public Fluid getFluid() {
		return fluid;
	}

	@Override
	public Integer getTint(StagnantStack stack) {
		if (Platform.INSTANCE.isClientSide()) return FluidRendererUtils.getSprite(fluid, stack.getComponentsPatch()).tint();
		return super.getTint(stack);
	}

	@Override
	public String getDescriptionId() {
		return fluid.asphodel$identifier().toLanguageKey("block");
	}

	@Override
	public DataComponentMap getBaseComponents() {
		//? if >=26 {
		Holder.Reference<Fluid> fluidReference = fluid.builtInRegistryHolder();
		if (fluidReference.areComponentsBound())
			return fluidReference.components();
		//?}
		return DataComponentMap.EMPTY;
	}
}
