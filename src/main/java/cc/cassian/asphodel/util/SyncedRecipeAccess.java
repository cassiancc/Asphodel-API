package cc.cassian.asphodel.util;

//? neoforge
//import cc.cassian.asphodel.neoforge.NeoForgeEvents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.Collection;
import java.util.Optional;

@SuppressWarnings("unused")
public interface SyncedRecipeAccess {
	/// Retrieve all synchronized recipes. Asphodel API does not synchronize recipes itself, you'll need to opt-in to that API via [cc.cassian.asphodel.events.EventDispatcher#syncRecipes(java.lang.Iterable, java.lang.Iterable).
	default Collection<RecipeHolder<?>> asphodel$getRecipes() {
		var level = (Level) this;
		//? if >26 {
		if (this instanceof ServerLevel serverLevel) {
			return serverLevel.recipeAccess().getRecipes();
		}
		//? fabric
		return level.recipeAccess().getSynchronizedRecipes().recipes();
		//? neoforge {
		/*return NeoForgeEvents.map.values();
		 *///?}
		 //?} else {
		 /*return level.getRecipeManager().getRecipes();
		 *///?}
	}

	/// Retrieve all synchronized recipes of a type. Asphodel API does not synchronize recipes itself, you'll need to opt-in to that API via [cc.cassian.asphodel.events.EventDispatcher#syncRecipes(java.lang.Iterable, java.lang.Iterable).
	default <T extends Recipe<R>, R extends RecipeInput> Collection<RecipeHolder<T>> asphodel$getAllOfType(RecipeType<T> type) {
		var level = (Level) this;
		//? if >26 {
		if (level instanceof ServerLevel serverLevel) {
			//? fabric
			return serverLevel.recipeAccess().getAllOfType(type);
			//? neoforge
			//return serverLevel.recipeAccess().recipeMap().byType(type);
		}
		//? fabric
		return level.recipeAccess().getSynchronizedRecipes().getAllOfType(type);
		//? neoforge {
		/*return NeoForgeEvents.map.byType(type);
		 *///?}
		 //?} else {
		 /*return level.getRecipeManager().getAllRecipesFor(type);
		 *///?}
	}

	/// Retrieve all synchronized recipes of a type that match a recipe input. Asphodel API does not synchronize recipes itself, you'll need to opt-in to that API via [cc.cassian.asphodel.events.EventDispatcher#syncRecipes(java.lang.Iterable, java.lang.Iterable).
	default <T extends Recipe<R>, R extends RecipeInput> Optional<RecipeHolder<T>> asphodel$getRecipeFor(RecipeType<T> type, R input) {
		var level = (Level) this;
		//? if >26 {
		if (level instanceof ServerLevel serverLevel)
			return serverLevel.recipeAccess().getRecipeFor(type, input, serverLevel);
		//? fabric
		return level.recipeAccess().getSynchronizedRecipes().getFirstMatch(type, input, level);
		//? neoforge {
		/*return NeoForgeEvents.map.getRecipesFor(type, input, level).findFirst();
		 *///?}
		 //?} else {
		 /*return level.getRecipeManager().getRecipeFor(type, input, level);
		 *///?}
	}

	/// Retrieve a synchronized recipe with a specific ID. Asphodel API does not synchronize recipes itself, you'll need to opt-in to that API via [cc.cassian.asphodel.events.EventDispatcher#syncRecipes(java.lang.Iterable, java.lang.Iterable).
	default Optional<RecipeHolder<?>> asphodel$getRecipe(ResourceKey<Recipe<?>> id) {
		var level = (Level) this;
		//? if >26 {
		if (level instanceof ServerLevel serverLevel)
			return serverLevel.recipeAccess().byKey(id);
		//? fabric {
		RecipeHolder<?> value = level.recipeAccess().getSynchronizedRecipes().get(id);
		return Optional.ofNullable(value);
		//?} else if neoforge {
		/*RecipeHolder<?> value = NeoForgeEvents.map.byKey(id);
		return Optional.ofNullable(value);
		*///?}
		//?} else {
		/*return level.getRecipeManager().byKey(id.asphodel$identifier());
		 *///?}
	}
}
