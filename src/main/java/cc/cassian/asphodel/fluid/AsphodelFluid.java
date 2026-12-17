package cc.cassian.asphodel.fluid;

import cc.cassian.asphodel.stagnants.util.Stagnant;

public interface AsphodelFluid {
	default Stagnant.Properties asphodel$fluidProperties() {
		throw new AssertionError("Unimplemented mixin!");
	}
}
