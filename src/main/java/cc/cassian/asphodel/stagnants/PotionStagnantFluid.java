package cc.cassian.asphodel.stagnants;

import cc.cassian.asphodel.stagnants.util.StagnantFluid;
import cc.cassian.asphodel.stagnants.util.StagnantFluidStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.alchemy.PotionContents;

public class PotionStagnantFluid extends StagnantFluid {

	public PotionStagnantFluid() {
		super(Identifier.withDefaultNamespace("potion"), -1, Identifier.withDefaultNamespace("blocks/water_still"));
	}

	@Override
	public Integer getTint(StagnantFluidStack stack) {
		return stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getColor();
	}
}
