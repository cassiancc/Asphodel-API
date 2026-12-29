//? fabric {
//~ if <26 'FabricPackOutput'->'FabricDataOutput' {
package cc.cassian.asphodel.testmod;

import cc.cassian.asphodel.fabric.datagen.MultiversionedRecipeProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

//? if =1.20.1
//import static net.minecraft.data.recipes.RecipeProvider.has;

public class TestRecipeProvider extends MultiversionedRecipeProvider {
	public TestRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
		super(output, registryLookupFuture);
	}

	@Override
	protected void buildRecipes() {
		shapeless(RecipeCategory.MISC, Items.STONE)
				.requires(Items.COBBLESTONE)
				.unlockedBy(getHasName(Items.COBBLESTONE), has(Items.COBBLESTONE))
				.save(withConditions(output, ResourceConditions.allModsLoaded("pyrite_2")), "test");
	}
}
//~}
//?}