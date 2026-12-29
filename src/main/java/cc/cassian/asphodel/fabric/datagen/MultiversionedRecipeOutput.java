//? fabric {
package cc.cassian.asphodel.fabric.datagen;

import com.google.gson.JsonElement;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
//? if >=26.3 {
import net.minecraft.core.registries.EmptyTagLookupWrapper;
//?}
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.stream.Stream;

public class MultiversionedRecipeOutput implements RecipeOutput {
	private final Map<Identifier, JsonElement> ADVANCEMENTS;
	private final Map<Identifier, JsonElement> RECIPES;
	private final HolderLookup.Provider registryLookup;

	public MultiversionedRecipeOutput(Map<Identifier, JsonElement> recipes, Map<Identifier, JsonElement> advancements, HolderLookup.Provider registryLookup) {
		this.RECIPES = recipes;
		this.ADVANCEMENTS = advancements;
		this.registryLookup = registryLookup;
	}

	//? if >26 {
	@Override
	public void accept(ResourceKey<Recipe<?>> id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
		RECIPES.put(id.asphodel$identifier(), MultiversionedRecipeProvider.encode(recipe, registryLookup));
		if (advancement != null) {
			ADVANCEMENTS.put(advancement.id(), MultiversionedRecipeProvider.encode(advancement.value(), registryLookup));
		}
	}
	//?} else {
	/*@Override
	public void accept(Identifier id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
		RECIPES.put(id, MultiversionedRecipeProvider.encode(recipe, registryLookup));
		if (advancement != null) {
			ADVANCEMENTS.put(advancement.id(), MultiversionedRecipeProvider.encode(advancement.value(), registryLookup));
		}
	}
	*///?}

	@SuppressWarnings("all")
	@Override
	public Advancement.Builder advancement() {
		return Advancement.Builder.recipeAdvancement().parent(RecipeBuilder.ROOT_RECIPE_ADVANCEMENT);
	}

	//? if =26.1 || 26.2 {
			/*@Override
			public void includeRootAdvancement() {

			}
			*///?}

	//? if >=26.3 {
	@Override
	public <S> HolderGetter<S> lookup(ResourceKey<? extends Registry<? extends S>> key) {
		return registryLookup.lookupOrThrow(key);
	}

	@Override
	public <S> Stream<Holder.Reference<S>> listContextElements(ResourceKey<? extends Registry<? extends S>> key) {
		return Stream.empty();
	}

	public Holder<Recipe<?>> fakeRecipe(ResourceKey<Recipe<?>> recipeResourceKey) {
		var recipe = registryLookup.lookupOrThrow(Registries.RECIPE);
		return Holder.Reference.createStandAlone(recipe instanceof EmptyTagLookupWrapper<Recipe<?>> wrapper ? wrapper.parent() : recipe, recipeResourceKey);
	}
	//?}
}
//?}