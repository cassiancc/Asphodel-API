package cc.cassian.asphodel.stagnants.util;

import cc.cassian.asphodel.references.Identifiable;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
//? fabric {
import net.fabricmc.fabric.api.transfer.v1.fluid.CauldronFluidContent;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
//?}
import net.minecraft.core.Holder;
import net.minecraft.core.component.*;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
//? neoforge {
/*import net.neoforged.neoforge.fluids.CauldronFluidContent;
import net.neoforged.neoforge.fluids.FluidStack;
//? if >26
//import net.neoforged.neoforge.fluids.FluidStackTemplate;
*///?}
import org.jspecify.annotations.Nullable;

import java.util.Objects;

/// A representation of an individual instance of a Stagnant - akin to an [net.minecraft.world.item.ItemStack] to an [net.minecraft.world.item.Item].
public final class StagnantStack implements DataComponentHolder, Identifiable {
	public static final StagnantStack EMPTY = new StagnantStack(Stagnants.EMPTY);
	private final Stagnant stagnant;
	private final long droplets;
	private final DataComponentPatch patch;
	private final DataComponentMap components;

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

	//? fabric && >26 {
	public StagnantStack(FluidVariant variant, long droplets) {
		this(Stagnants.getFluid(variant.getFluid()), droplets, variant.getComponentsPatch());
	}
	//?} else if fabric {
	/*public StagnantStack(FluidVariant variant, long droplets) {
		this(Stagnants.getFluid(variant.getFluid()), droplets, variant.getComponents());
	}
	*///?} else if neoforge && >26 {
	/*public StagnantStack(FluidStack stack) {
		this(Stagnants.getFluid(stack.getFluid()), stack.amount()*81L, stack.getComponentsPatch());
	}
	public StagnantStack(FluidStackTemplate stack) {
		this(Stagnants.getFluid(stack.fluid()), stack.amount()*81L, stack.components());
	}
	*///?} else {
	/*public StagnantStack(FluidStack stack) {
		this(Stagnants.getFluid(stack.getFluid()), stack.getAmount()*81L, stack.getComponentsPatch());
	}
	*///?}

	public static StagnantStack createFromCauldron(AbstractCauldronBlock block) {
		return createFromCauldron(block, block.defaultBlockState());
	}

	public static StagnantStack createFromCauldron(AbstractCauldronBlock block, BlockState state) {
		var content = CauldronFluidContent.getForBlock(block);
		if (content != null) {
			return new StagnantStack(content.fluid, content.currentLevel(state)
			//? neoforge
			//* 81L
			);
		}
		return EMPTY;
	}

	public static StagnantStack createFromBucket(BucketItem item) {
		return item.asphodel$getStagnantStack();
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

	public int lightEmission() {
		return stagnant.lightEmission(this);
	}

	public DataComponentPatch getComponentsPatch() {
		return patch;
	}

	public Component getName() {
		Component customName = this.get(DataComponents.CUSTOM_NAME);
		return customName != null ? customName : this.getStagnant().getName(this);
	}

	public @Nullable ParticleOptions splashParticle() {
		return stagnant.splashParticle(this);
	}

	public StagnantStack withCount(long droplets) {
		return new StagnantStack(stagnant, droplets, patch);
	}

	public StagnantStack shrink(long droplets) {
		return new StagnantStack(stagnant, this.droplets- droplets, patch);
	}

	public StagnantStack grow(long droplets) {
		return new StagnantStack(stagnant, this.droplets + droplets, patch);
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
