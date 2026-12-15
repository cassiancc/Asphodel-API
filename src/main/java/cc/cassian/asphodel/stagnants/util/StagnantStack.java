package cc.cassian.asphodel.stagnants.util;

import cc.cassian.asphodel.references.Identifiable;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.material.Fluid;

import java.util.Objects;

public final class StagnantStack implements DataComponentHolder, Identifiable {
	public static final StagnantStack EMPTY = new StagnantStack(Stagnants.EMPTY);
	private final Stagnant stagnant;
	private final long droplets;
	private final DataComponentPatch patch;
	private final PatchedDataComponentMap components;

	public static final Codec<StagnantStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
					Stagnant.CODEC.fieldOf("id").forGetter(StagnantStack::getStagnant),
					Codec.LONG.fieldOf("count").forGetter(StagnantStack::getDroplets),
					DataComponentPatch.CODEC.fieldOf("components").forGetter(StagnantStack::getComponentsPatch)
			)
			.apply(instance, StagnantStack::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, StagnantStack> STREAM_CODEC = StreamCodec.composite(
			Stagnant.STREAM_CODEC,
			StagnantStack::getStagnant,
			//~ if >26 'ByteBufCodecs.VAR_LONG'->'ByteBufCodecs.LONG'
			ByteBufCodecs.LONG,
			StagnantStack::getDroplets,
			DataComponentPatch.STREAM_CODEC,
			StagnantStack::getComponentsPatch,
			StagnantStack::new
	);

	public StagnantStack(Stagnant stagnant, long droplets, DataComponentPatch patch) {
		this.stagnant = stagnant;
		this.droplets = droplets;
		this.patch = patch;
		this.components = PatchedDataComponentMap.fromPatch(stagnant.getBaseComponents(), patch);
	}

	public StagnantStack(Stagnant stagnant) {
		this(stagnant, StagnantConstants.BUCKET, DataComponentPatch.EMPTY);
	}

	public StagnantStack(Fluid fluid) {
		this(Stagnants.getFluid(fluid), StagnantConstants.BUCKET, DataComponentPatch.EMPTY);
	}

	public StagnantStack(Fluid fluid, long droplets) {
		this(Stagnants.getFluid(fluid), droplets, DataComponentPatch.EMPTY);
	}

	public StagnantStack(Stagnant stagnant, long droplets) {
		this(stagnant, droplets, DataComponentPatch.EMPTY);
	}

	@Override
	public DataComponentMap getComponents() {
		return components;
	}

	public Stagnant getStagnant() {
		return stagnant;
	}

	public long getDroplets() {
		return droplets;
	}

	public boolean is(Identifier fluid) {
		return this.stagnant.asphodel$identifier().equals(fluid);
	}
	
	public boolean is(Stagnant fluid) {
		return this.stagnant.is(fluid);
	}

	public boolean is(Fluid fluid) {
		return this.stagnant.is(fluid);
	}

	public boolean is(ResourceKey<Fluid> fluid) {
		return this.stagnant.is(fluid);
	}

	public boolean isEmpty() {
		return stagnant.isEmpty() || droplets == 0;
	}

	public boolean test(StagnantStack fluid) {
		return equals(fluid);
	}

	public DataComponentPatch getComponentsPatch() {
		return patch;
	}

	public Component getName() {
		Component customName = this.get(DataComponents.CUSTOM_NAME);
		return customName != null ? customName : this.getStagnant().getName(this);
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == this) return true;
		if (obj == null || obj.getClass() != this.getClass()) return false;
		var that = (StagnantStack) obj;
		return Objects.equals(this.stagnant, that.stagnant) &&
				this.droplets == that.droplets &&
				Objects.equals(this.patch, that.patch);
	}

	@Override
	public int hashCode() {
		return Objects.hash(stagnant, droplets, patch);
	}

	@Override
	public String toString() {
		return "StagnantFluidStack[" +
				"fluid=" + stagnant + ", " +
				"droplets=" + droplets + ", " +
				"patch=" + patch + ']';
	}

	public int getTint() {
		return stagnant.getTint(this);
	}

	@Override
	public Identifier asphodel$identifier() {
		return getStagnant().asphodel$identifier();
	}
}
