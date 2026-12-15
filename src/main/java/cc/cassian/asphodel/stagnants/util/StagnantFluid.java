package cc.cassian.asphodel.stagnants.util;

import cc.cassian.asphodel.references.Identifiable;
import cc.cassian.asphodel.util.CommonUtils;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public class StagnantFluid implements Identifiable {
	private final @Nullable Fluid fluid;
	private final Identifier id;
	private final @Nullable Integer tint;
	private final @Nullable Identifier texture;

	public static final Codec<StagnantFluid> CODEC = Identifier.CODEC.xmap(
			StagnantFluids::getFluid,
			StagnantFluid::asphodel$identifier
	);

	public static final StreamCodec<ByteBuf, StagnantFluid> STREAM_CODEC = Identifier.STREAM_CODEC.map(
			StagnantFluids::getFluid,
			StagnantFluid::asphodel$identifier
	);

	public StagnantFluid(Fluid fluid) {
		this.id = fluid.asphodel$identifier();
		this.fluid = fluid;
		this.tint = null;
		this.texture = null;
	}

	public StagnantFluid(Identifier id, Integer tint, Identifier texture) {
		this.id = id;
		this.fluid = null;
		this.tint = tint;
		this.texture = texture;
	}

	public @Nullable Fluid getFluid() {
		return fluid;
	}

	public Integer getTint(StagnantFluidStack stack) {
		return tint;
	}

	@Override
	public Identifier asphodel$identifier() {
		return id;
	}

	public Identifier getTexturePath() {
		if (texture == null) {
			return CommonUtils.id(id.getNamespace(), "block/"+id.getPath()+"_still");
		}
		return texture;
	}

	public static class Builder {
		private final Identifier id;
		private Integer tint = null;
		private Identifier texture = null;

		public Builder(Identifier id) {
			this.id = id;
		}

		public Builder setTint(Integer tint) {
			this.tint = tint;
			return this;
		}

		public Builder setTexture(Identifier texture) {
			this.texture = texture;
			return this;
		}

		public StagnantFluid create() {
			return new StagnantFluid(id, tint, texture);
		}
	}
}
