package cc.cassian.asphodel.mixin;

import cc.cassian.asphodel.fluid.AsphodelFluid;
import cc.cassian.asphodel.references.Identifiable;
import cc.cassian.asphodel.stagnants.util.Stagnant;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Fluid.class)
public abstract class FluidMixin implements Identifiable, AsphodelFluid {
	@Shadow
	@Final
	private Holder.Reference<Fluid> builtInRegistryHolder;

	@Shadow
	protected abstract BlockState createLegacyBlock(FluidState fluidState);

	@Shadow
	public abstract FluidState defaultFluidState();

	@Override
	public Identifier asphodel$identifier() {
		//~ if >26 'location'->'identifier'
		return builtInRegistryHolder.key().identifier();
	}

	@Override
	public Stagnant.Properties asphodel$fluidProperties() {
		var fluid = (Fluid) (Object) this;
		Stagnant.Properties properties = new Stagnant.Properties(fluid.asphodel$identifier());
		ParticleOptions dripParticle = defaultFluidState().getDripParticle();
		if (dripParticle != null) properties = properties.particle(dripParticle);
		BlockState legacyBlock = createLegacyBlock(defaultFluidState());
		if (legacyBlock != null) properties = properties.lightEmission(legacyBlock.getLightEmission());
		return properties;
	}

	@Override
	public ResourceKey<Fluid> asphodel$key() {
		return builtInRegistryHolder.key();
	}
}
