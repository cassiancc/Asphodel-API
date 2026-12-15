package cc.cassian.asphodel.stagnants.util;

import cc.cassian.asphodel.references.Identifiable;
import cc.cassian.asphodel.util.CommonUtils;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
//? if >=26 {
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
*///?}
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public class Stagnant implements Identifiable {

	private final Identifier id;
	private final @Nullable Integer tint;
	private final @Nullable Identifier texture;

	public static final Codec<Stagnant> CODEC = Identifier.CODEC.xmap(
			Stagnants::get,
			Stagnant::asphodel$identifier
	);

	public static final StreamCodec<ByteBuf, Stagnant> STREAM_CODEC = Identifier.STREAM_CODEC.map(
			Stagnants::get,
			Stagnant::asphodel$identifier
	);
	private @Nullable String descriptionId = null;

	public Stagnant(Identifier id, Integer tint, Identifier texture) {
		this.id = id;
		this.tint = tint;
		this.texture = texture;
	}

	public Integer getTint(StagnantStack stack) {
		return tint;
	}

	@Override
	public Identifier asphodel$identifier() {
		return id;
	}

	public Identifier getTexturePath() {
		return texture;
	}

	public Component getName(StagnantStack stack) {
		return Component.translatable(this.getDescriptionId(stack));
	}

	/// Stack-sensitive overload of [#getDescriptionId()]. Will fall back to [#getDescriptionId()] if stack context does not affect translation.
	public String getDescriptionId(StagnantStack stack) {
		return this.getDescriptionId();
	}

	/// The translation key of the stagnant.
	public String getDescriptionId() {
		return this.getOrCreateDescriptionId();
	}

	protected String getOrCreateDescriptionId() {
		if (this.descriptionId == null) {
			this.descriptionId = Util.makeDescriptionId("stagnant", asphodel$identifier());
		}

		return this.descriptionId;
	}

	public boolean is(Stagnant fluid) {
		return this.equals(fluid);
	}

	public boolean is(Fluid fluid) {
		return this.equals(Stagnants.getFluid(fluid));
	}

	public boolean is(ResourceKey<Fluid> fluid) {
		return this.equals(Stagnants.getFluid(fluid));
	}

	public boolean isEmpty() {
		return this.equals(Stagnants.EMPTY);
	}

	/// The components of every stagnant of this type. For individual instances of this fluid, set components on [StagnantStack].
	public DataComponentMap getBaseComponents() {
		return DataComponentMap.EMPTY;
	}

	public static class Builder {
		private final Identifier id;
		private @Nullable Integer tint = null;
		private @Nullable Identifier texture = null;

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

		public Stagnant create() {
			return new Stagnant(id, tint, texture);
		}
	}
}
