package cc.cassian.asphodel.stagnants.util;

import cc.cassian.asphodel.references.Identifiable;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;

import java.util.Objects;

public final class StagnantFluidStack implements DataComponentHolder, Identifiable {
	private final StagnantFluid fluid;
	private final long droplets;
	private final DataComponentPatch patch;
	private final PatchedDataComponentMap components;

	public static final Codec<StagnantFluidStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
					StagnantFluid.CODEC.fieldOf("id").forGetter(StagnantFluidStack::getFluid),
					Codec.LONG.fieldOf("count").forGetter(StagnantFluidStack::getDroplets),
					DataComponentPatch.CODEC.fieldOf("components").forGetter(StagnantFluidStack::getComponentsPatch)
			)
			.apply(instance, StagnantFluidStack::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, StagnantFluidStack> STREAM_CODEC = StreamCodec.composite(
			StagnantFluid.STREAM_CODEC,
			StagnantFluidStack::getFluid,
			//~ if >26 'ByteBufCodecs.VAR_LONG'->'ByteBufCodecs.LONG'
			ByteBufCodecs.LONG,
			StagnantFluidStack::getDroplets,
			DataComponentPatch.STREAM_CODEC,
			StagnantFluidStack::getComponentsPatch,
			StagnantFluidStack::new
	);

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

	public StagnantFluidStack(StagnantFluid fluid) {
		this(fluid, 81000, DataComponentPatch.EMPTY);
	}

	public StagnantFluidStack(Fluid fluid) {
		this(StagnantFluids.getFluid(fluid), 81000, DataComponentPatch.EMPTY);
	}

	public StagnantFluidStack(Fluid fluid, long droplets) {
		this(StagnantFluids.getFluid(fluid), droplets, DataComponentPatch.EMPTY);
	}

	public StagnantFluidStack(StagnantFluid fluid, long droplets) {
		this(fluid, droplets, DataComponentPatch.EMPTY);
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

	public boolean test(StagnantFluidStack fluid) {
		return equals(fluid);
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

	@Override
	public Identifier asphodel$identifier() {
		return getFluid().asphodel$identifier();
	}
}
