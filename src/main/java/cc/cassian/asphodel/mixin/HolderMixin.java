package cc.cassian.asphodel.mixin;

import cc.cassian.asphodel.references.Identifiable;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Optional;

@Mixin(Holder.class)
public interface HolderMixin extends Identifiable {

	@Shadow
	public abstract Optional<ResourceKey<?>> unwrapKey();

	@Override
	default Identifier asphodel$identifier() {
		//~ if >26 'location'->'identifier'
		return unwrapKey().orElseThrow().identifier();
	}

	@Override
	default ResourceKey<?> asphodel$key() {
		return unwrapKey().orElseThrow();
	}
}
