package cc.cassian.asphodel.mixin;

//? if >=26.3 && fabric {
import cc.cassian.asphodel.fabric.datagen.MultiversionedRecipeOutput;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.injection.At;
//?}
//? if >=26.3 {
import net.minecraft.data.recipes.RecipeUnlockAdvancementBuilder;
//? }
import net.minecraft.world.item.crafting.Recipe;
import org.spongepowered.asm.mixin.Mixin;

//~ if >=26.3 'Recipe.'-> 'RecipeUnlockAdvancementBuilder.'
@Mixin(RecipeUnlockAdvancementBuilder.class)
//~ if >=26.3 'interface'-> 'abstract class'
public abstract class RecipeUnlockAdvancementBuilderMixin {
	//? if >=26.3 && fabric {
	@WrapOperation(method = "build", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/HolderGetter;getOrThrow(Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/core/Holder$Reference;"))
	private <T extends Recipe<?>> Holder.Reference<T> mixin(
			HolderGetter instance, ResourceKey<T> resourceKey, Operation<Holder.Reference<T>> original, @Local(argsOnly = true) final RecipeOutput output
	) {
		if (output instanceof MultiversionedRecipeOutput multiversionedRecipeOutput) {
			return (Holder.Reference<T>) multiversionedRecipeOutput.fakeRecipe((ResourceKey<Recipe<?>>) resourceKey);
		}
		return original.call(instance, resourceKey);
	}
	//?}
}
