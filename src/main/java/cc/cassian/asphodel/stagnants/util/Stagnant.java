package cc.cassian.asphodel.stagnants.util;

import cc.cassian.asphodel.references.Identifiable;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.particles.ParticleOptions;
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
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.ToIntFunction;

public class Stagnant implements Identifiable {

	public static final Codec<Stagnant> CODEC = Identifier.CODEC.xmap(
			Stagnants::get,
			Stagnant::asphodel$identifier
	);

	public static final StreamCodec<ByteBuf, Stagnant> STREAM_CODEC = Identifier.STREAM_CODEC.map(
			Stagnants::get,
			Stagnant::asphodel$identifier
	);

	private final Properties properties;
	private @Nullable String descriptionId = null;

	public Stagnant(Stagnant.Properties properties) {
		this.properties = properties;
	}

	/// Prefer [cc.cassian.asphodel.stagnants.client.StagnantRenderUtils] methods rather than checking this directly.
	@ApiStatus.OverrideOnly
	public Integer getTint(StagnantStack stack) {
		return properties.tint;
	}

	public @Nullable ParticleOptions splashParticle(StagnantStack stack) {
		return properties.particle;
	}

	@Override
	public Identifier asphodel$identifier() {
		return properties.id;
	}

	/// Prefer [cc.cassian.asphodel.stagnants.client.StagnantRenderUtils] methods rather than checking this directly.
	@ApiStatus.OverrideOnly
	public @Nullable Identifier getTexturePath() {
		return properties.texture;
	}

	/// Display name of the stagnant stack. May be affected by the stack's components, especially [net.minecraft.core.component.DataComponents#CUSTOM_NAME].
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

	/// Creates the translation key of the stagnant.
	protected String getOrCreateDescriptionId() {
		if (this.descriptionId == null) {
			this.descriptionId = Util.makeDescriptionId("stagnant", asphodel$identifier());
		}

		return this.descriptionId;
	}

	public boolean is(Stagnant fluid) {
		return this.equals(fluid);
	}

	public final boolean is(Fluid fluid) {
		return this.equals(Stagnants.getFluid(fluid));
	}

	public final boolean is(ResourceKey<Fluid> fluid) {
		return this.equals(Stagnants.getFluid(fluid));
	}

	public boolean isEmpty() {
		return this.is(Stagnants.EMPTY);
	}

	public int lightEmission(StagnantStack stack) {
		return properties.lightEmission.applyAsInt(stack);
	}

	@Override
	public int hashCode() {
		return Objects.hash(asphodel$identifier());
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == this) return true;
		if (obj == null || obj.getClass() != this.getClass()) return false;
		var that = (Stagnant) obj;
		return Objects.equals(this.asphodel$identifier(), that.asphodel$identifier()) && this.properties.equals(that.properties);
	}

	/// The components of every stagnant of this type. For individual instances of this fluid, set components on [StagnantStack].
	public DataComponentMap getBaseComponents() {
		return DataComponentMap.EMPTY;
	}

	public static class Properties {
		private final Identifier id;
		private Integer tint = -1;
		private @Nullable Identifier texture = null;
		private @Nullable ParticleOptions particle = null;
		private ToIntFunction<StagnantStack> lightEmission = (stack)->0;

		public Properties(Identifier id) {
			this.id = id;
		}

		public Properties tint(Integer tint) {
			this.tint = tint;
			return this;
		}

		public Properties texture(Identifier texture) {
			this.texture = texture;
			return this;
		}

		public Properties particle(ParticleOptions particle) {
			this.particle = particle;
			return this;
		}

		public Properties lightEmission(ToIntFunction<StagnantStack> light) {
			this.lightEmission = light;
			return this;
		}

		public Properties lightEmission(int light) {
			this.lightEmission = (stack)-> light;
			return this;
		}
	}
}
