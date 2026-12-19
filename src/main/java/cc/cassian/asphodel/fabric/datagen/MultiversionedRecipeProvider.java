//? fabric {
//~ if <26 'FabricPackOutput'->'FabricDataOutput' {
package cc.cassian.asphodel.fabric.datagen;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Stream;

import cc.cassian.asphodel.AsphodelAPI;
import cc.cassian.asphodel.util.CommonUtils;
import com.google.common.base.Preconditions;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.impl.resource.conditions.conditions.*;
import net.minecraft.advancements.Advancement;
//? if >=26.2 {
import net.minecraft.advancements.predicates.*;
import net.minecraft.advancements.triggers.*;
//?} else if >26 {
/*import net.minecraft.advancements.*;
import net.minecraft.advancements.criterion.*;
*///?} else {
/*import net.minecraft.advancements.*;
import net.minecraft.advancements.critereon.*;
*///?}
import net.minecraft.core.*;
//? if >1.21 {
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.advancements.AdvancementHolder;
//?}
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.*;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
//? if >=26
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SuspiciousEffectHolder;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

//? if =1.20.1
//import static net.minecraft.data.recipes.RecipeProvider.has;
import static net.minecraft.data.recipes.RecipeProvider.insideOf;

public abstract class MultiversionedRecipeProvider implements DataProvider {
	//? if >1.21 {
	protected final RecipeOutput output;
	//?} else {
	/*protected final Consumer<FinishedRecipe> output;
	*///?}
	private final FabricPackOutput packOutput;
	private final Map<Identifier, JsonElement> RECIPES = new HashMap<>();
	private final Map<Identifier, JsonElement> ADVANCEMENTS = new HashMap<>();
	//? if >26
	private final HolderGetter<Item> items = BuiltInRegistries.ITEM;
	private final HolderLookup.Provider registryLookup;

	public MultiversionedRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
		this.packOutput = output;
		try {
			this.registryLookup = registryLookupFuture.get();
		} catch (InterruptedException | ExecutionException e) {
			throw new RuntimeException(e);
		}
		//? if >1.21 {
		this.output = new RecipeOutput() {
			//? if >26 {
			@Override
			public void accept(ResourceKey<Recipe<?>> id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
				RECIPES.put(id.asphodel$identifier(), encode(recipe));
				if (advancement != null) {
					ADVANCEMENTS.put(advancement.id(), encode(advancement.value()));
				}
			}
			//?} else {
			/*@Override
			public void accept(Identifier id, Recipe<?> recipe, @Nullable AdvancementHolder advancement) {
				RECIPES.put(id, encode(recipe));
				if (advancement != null) {
					ADVANCEMENTS.put(advancement.id(), encode(advancement.value()));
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
				try {
					return registryLookupFuture.get().lookupOrThrow(key);
				} catch (InterruptedException | ExecutionException e) {
					throw new RuntimeException(e);
				}
			}

			@Override
			public <S> Stream<Holder.Reference<S>> listContextElements(ResourceKey<? extends Registry<? extends S>> key) {
				return Stream.empty();
			}
			//?}
		};
		//?} else {
		/*this.output = finishedRecipe -> {
			RECIPES.put(finishedRecipe.getId(), finishedRecipe.serializeRecipe());
			ADVANCEMENTS.put(finishedRecipe.getAdvancementId(), finishedRecipe.serializeAdvancement());
		};
		*///?}
	}

	protected RecipeOutput withConditions(RecipeOutput output, ResourceCondition... conditions) {
		Preconditions.checkArgument(conditions.length > 0, "Must add at least one condition.");
		return new RecipeOutput() {
			//? if >26
			@Override
			public void accept(ResourceKey<Recipe<?>> key, Recipe<?> recipe, @Nullable AdvancementHolder advancementHolder) {
				accept(key.asphodel$identifier(), recipe, advancementHolder);
			}

			//? if <26
			//@Override
			public void accept(Identifier key, Recipe<?> recipe, @Nullable AdvancementHolder advancementHolder) {
				RECIPES.put(key, addResourceConditions(recipe, conditions));
				if (advancementHolder != null) {
					ADVANCEMENTS.put(advancementHolder.id(), addResourceConditions(advancementHolder, conditions));
				}
			}

			@Override
			public Advancement.Builder advancement() {
				return output.advancement();
			}

			public void includeRootAdvancement() {
			}


			//? if >=26.3 {
			@Override
			public <S> HolderGetter<S> lookup(ResourceKey<? extends Registry<? extends S>> key) {
				return output.lookup(key);
			}

			@Override
			public <S> Stream<Holder.Reference<S>> listContextElements(ResourceKey<? extends Registry<? extends S>> key) {
				return output.listContextElements(key);
			}
			//?}
		};
	}

	private JsonElement addResourceConditions(Recipe<?> dataObject, ResourceCondition[] conditions) {
		return addResourceConditions(encode(dataObject).getAsJsonObject(), conditions);
	}

	private JsonElement addResourceConditions(AdvancementHolder dataObject, ResourceCondition[] conditions) {
		return addResourceConditions(encode(dataObject).getAsJsonObject(), conditions);
	}

	private JsonElement addResourceConditions(JsonObject dataObject, ResourceCondition[] conditions) {
		addFabricResourceConditions(dataObject, conditions);
		if (bridgeNeoForgeResourceConditions()) {
			addNeoForgeResourceConditions(dataObject, conditions);
		}
		return dataObject;
	}

	private void addFabricResourceConditions(JsonObject dataObject, ResourceCondition[] conditions) {
		var array = new JsonArray();
		for (ResourceCondition condition : conditions) {
			array.add(encode(condition));
		}
		dataObject.add("fabric:load_conditions", array);
	}

	private void addNeoForgeResourceConditions(JsonObject dataObject, ResourceCondition[] conditions) {
		var array = new JsonArray();
		for (ResourceCondition condition : conditions) {
			if (condition instanceof AllModsLoadedResourceCondition(List<String> modIds)) {
				var object = new JsonObject();
				object.addProperty("type","neoforge:mod_loaded");
				object.addProperty("modid",modIds.getFirst());
			} else if (condition instanceof AnyModsLoadedResourceCondition(List<String> modIds)) {
				var object = new JsonObject();
				object.addProperty("type","neoforge:mod_loaded");
				object.addProperty("modid",modIds.getFirst());
			} else if (condition instanceof TrueResourceCondition) {
				var object = new JsonObject();
				//~ if >26 'true'->'always' {
				object.addProperty("type","neoforge:always");
				//~}
			} else if (condition instanceof FalseResourceCondition) {
				var object = new JsonObject();
				//~ if >26 'false'->'never' {
				object.addProperty("type","neoforge:never");
				//~}
			} else {
				AsphodelAPI.LOGGER.info("Unaware of NeoForge equivalent to Fabric resource condition: {}", dataObject);
			}
		}
		dataObject.add("neoforge:conditions", array);
	}

	/**
	 * Whether to attempt bridging Fabric resource conditions to NeoForge equivalents. Experimental, not all resource conditions are supported.
	 */
	@ApiStatus.Experimental
	protected boolean bridgeNeoForgeResourceConditions() {
		return false;
	}

	public void oneToOneConversionRecipe(final ItemLike product, final ItemLike resource, final @Nullable String group) {
		this.oneToOneConversionRecipe(product, resource, group, 1);
	}

	public void oneToOneConversionRecipe(final ItemLike product, final ItemLike resource, final @Nullable String group, final int productCount) {
		this.shapeless(RecipeCategory.MISC, product, productCount).requires(resource).group(group).unlockedBy(getHasName(resource), has(resource)).save(this.output, getConversionRecipeName(product, resource));
	}

	//? if >1.21 {
	public void oreSmelting(final List<ItemLike> smeltables, final RecipeCategory craftingCategory, final CookingBookCategory cookingCategory, final ItemLike result, final float experience, final int cookingTime, final String group) {
		this.oreCooking(SmeltingRecipe::new, smeltables, craftingCategory, cookingCategory, result, experience, cookingTime, group, "_from_smelting");
	}

	public void oreBlasting(final List<ItemLike> smeltables, final RecipeCategory craftingCategory, final CookingBookCategory cookingCategory, final ItemLike result, final float experience, final int cookingTime, final String group) {
		this.oreCooking(BlastingRecipe::new, smeltables, craftingCategory, cookingCategory, result, experience, cookingTime, group, "_from_blasting");
	}

	public final <T extends AbstractCookingRecipe> void oreCooking(final AbstractCookingRecipe.Factory<T> factory, final List<ItemLike> smeltables, final RecipeCategory craftingCategory, final CookingBookCategory cookingCategory, final ItemLike result, final float experience, final int cookingTime, final String group, final String fromDesc) {
		for(ItemLike item : smeltables) {
			SimpleCookingRecipeBuilder.generic(Ingredient.of(item), craftingCategory,
					//? if >26
					cookingCategory,
					result, experience, cookingTime,
					//? if <26
					//null,
					factory).group(group).unlockedBy(getHasName(item), has(item)).save(this.output, getItemName(result) + fromDesc + "_" + getItemName(item));
		}
	}
	//?}

	//? if >26 {
	public void netheriteSmithing(final Item base, final RecipeCategory category, final Item result) {
		SmithingTransformRecipeBuilder.smithing(Ingredient.of(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), Ingredient.of(base), this.tag(ItemTags.NETHERITE_TOOL_MATERIALS), category, result).unlocks("has_netherite_ingot", has(ItemTags.NETHERITE_TOOL_MATERIALS)).save(this.output, getItemName(result) + "_smithing");
	}
	//?}

	public void twoByTwoPacker(final RecipeCategory category, final ItemLike result, final ItemLike ingredient) {
		this.shaped(category, result, 1).define('#', ingredient).pattern("##").pattern("##").unlockedBy(getHasName(ingredient), has(ingredient)).save(this.output);
	}

	public void threeByThreePacker(final RecipeCategory category, final ItemLike result, final ItemLike ingredient, final String unlockedBy) {
		this.shapeless(category, result).requires(ingredient, 9).unlockedBy(unlockedBy, has(ingredient)).save(this.output);
	}

	public void threeByThreePacker(final RecipeCategory category, final ItemLike result, final ItemLike ingredient) {
		this.threeByThreePacker(category, result, ingredient, getHasName(ingredient));
	}

	public void planksFromLog(final ItemLike result, final TagKey<Item> logs, final int count) {
		this.shapeless(RecipeCategory.BUILDING_BLOCKS, result, count).requires(logs).group("planks").unlockedBy("has_log", has(logs)).save(this.output);
	}

	public void planksFromLogs(final ItemLike result, final TagKey<Item> logs, final int count) {
		this.shapeless(RecipeCategory.BUILDING_BLOCKS, result, count).requires(logs).group("planks").unlockedBy("has_logs", has(logs)).save(this.output);
	}

	public void woodFromLogs(final ItemLike result, final ItemLike log) {
		this.shaped(RecipeCategory.BUILDING_BLOCKS, result, 3).define('#', log).pattern("##").pattern("##").group("bark").unlockedBy("has_log", has(log)).save(this.output);
	}

	public void woodenBoat(final ItemLike result, final ItemLike planks) {
		this.shaped(RecipeCategory.TRANSPORTATION, result).define('#', planks).pattern("# #").pattern("###").group("boat").unlockedBy("in_water", insideOf(Blocks.WATER)).save(this.output);
	}

	public void chestBoat(final ItemLike chestBoat, final ItemLike boat) {
		this.shapeless(RecipeCategory.TRANSPORTATION, chestBoat).requires(Blocks.CHEST).requires(boat).group("chest_boat").unlockedBy("has_boat", has(ItemTags.BOATS)).save(this.output);
	}

	public final RecipeBuilder buttonBuilder(final ItemLike result, final Ingredient base) {
		return this.shapeless(RecipeCategory.REDSTONE, result).requires(base);
	}

	public RecipeBuilder doorBuilder(final ItemLike result, final Ingredient base) {
		return this.shaped(RecipeCategory.REDSTONE, result, 3).define('#', base).pattern("##").pattern("##").pattern("##");
	}

	public final RecipeBuilder fenceBuilder(final ItemLike result, final Ingredient base) {
		int count = result == Blocks.NETHER_BRICK_FENCE ? 6 : 3;
		Item base2 = result == Blocks.NETHER_BRICK_FENCE ? Items.NETHER_BRICK : Items.STICK;
		return this.shaped(RecipeCategory.DECORATIONS, result, count).define('W', base).define('#', base2).pattern("W#W").pattern("W#W");
	}

	public final RecipeBuilder fenceGateBuilder(final ItemLike result, final Ingredient planks) {
		return this.shaped(RecipeCategory.REDSTONE, result).define('#', Items.STICK).define('W', planks).pattern("#W#").pattern("#W#");
	}

	public void pressurePlate(final ItemLike result, final ItemLike base) {
		this.pressurePlateBuilder(RecipeCategory.REDSTONE, result, Ingredient.of(base)).unlockedBy(getHasName(base), has(base)).save(this.output);
	}

	public final RecipeBuilder pressurePlateBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
		return this.shaped(category, result).define('#', base).pattern("##");
	}

	public void slab(final RecipeCategory category, final ItemLike result, final ItemLike base) {
		this.slabBuilder(category, result, Ingredient.of(base)).unlockedBy(getHasName(base), has(base)).save(this.output);
	}

	public void shelf(final ItemLike result, final ItemLike strippedLogs) {
		this.shaped(RecipeCategory.DECORATIONS, result, 6).define('#', strippedLogs).pattern("###").pattern("   ").pattern("###").group("shelf").unlockedBy(getHasName(strippedLogs), has(strippedLogs)).save(this.output);
	}

	public RecipeBuilder slabBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
		return this.shaped(category, result, 6).define('#', base).pattern("###");
	}

	public RecipeBuilder stairBuilder(final ItemLike result, final Ingredient base) {
		return this.shaped(RecipeCategory.BUILDING_BLOCKS, result, 4).define('#', base).pattern("#  ").pattern("## ").pattern("###");
	}

	public RecipeBuilder trapdoorBuilder(final ItemLike result, final Ingredient base) {
		return this.shaped(RecipeCategory.REDSTONE, result, 2).define('#', base).pattern("###").pattern("###");
	}

	public final RecipeBuilder signBuilder(final ItemLike result, final Ingredient planks) {
		return this.shaped(RecipeCategory.DECORATIONS, result, 3).group("sign").define('#', planks).define('X', Items.STICK).pattern("###").pattern("###").pattern(" X ");
	}

	public RecipeBuilder hangingSignBuilder(final ItemLike result, final Ingredient ingredient) {
		//~ if >26 'Items.CHAIN'->'Items.IRON_CHAIN'
		return this.shaped(RecipeCategory.DECORATIONS, result, 6).group("hanging_sign").define('#', ingredient).define('X', Items.IRON_CHAIN).pattern("X X").pattern("###").pattern("###");
	}

	public void colorItemWithDye(final List<Item> dyes, final List<Item> items, final String groupName, final RecipeCategory category) {
		this.colorWithDye(dyes, items, null, groupName, category);
	}

	public void colorWithDye(final List<Item> dyes, final List<Item> dyedItems, final @Nullable Item uncoloredItem, final String groupName, final RecipeCategory category) {
		for(int dyeIndex = 0; dyeIndex < dyes.size(); ++dyeIndex) {
			Item dye = dyes.get(dyeIndex);
			Item dyedItem = dyedItems.get(dyeIndex);
			Stream<Item> sourceItems = dyedItems.stream().filter((b) -> !b.equals(dyedItem));
			if (uncoloredItem != null) {
				sourceItems = Stream.concat(sourceItems, Stream.of(uncoloredItem));
			}

			this.shapeless(category, dyedItem).requires(dye).requires(ingredient(sourceItems)).group(groupName).unlockedBy("has_needed_dye", has(dye)).save(this.output, "dye_" + getItemName(dyedItem));
		}

	}

	public static Ingredient ingredient(Stream<Item> sourceItems) {
		//? if >26 {
		return Ingredient.of(sourceItems);
		//?} else {
		/*return Ingredient.of(sourceItems.toArray(Item[]::new));
		*///?}
	}

	public void carpet(final ItemLike result, final ItemLike sourceItem) {
		this.shaped(RecipeCategory.DECORATIONS, result, 3).define('#', sourceItem).pattern("##").group("carpet").unlockedBy(getHasName(sourceItem), has(sourceItem)).save(this.output);
	}

	public void bedFromPlanksAndWool(final ItemLike result, final ItemLike wool) {
		this.shaped(RecipeCategory.DECORATIONS, result).define('#', wool).define('X', ItemTags.PLANKS).pattern("###").pattern("XXX").group("bed").unlockedBy(getHasName(wool), has(wool)).save(this.output);
	}

	//? if >26 {
	public void banner(final ItemLike result, final ItemLike wool) {
		this.shaped(RecipeCategory.DECORATIONS, result).define('#', wool).define('|', Items.STICK).pattern("###").pattern("###").pattern(" | ").group("banner").unlockedBy(getHasName(wool), has(wool)).save(this.output);
		SpecialRecipeBuilder.special(() -> new BannerDuplicateRecipe(Ingredient.of(result), new ItemStackTemplate(result.asItem()))).save(this.output, getItemName(result) + "_duplicate");
	}
	//?}

	public void stainedGlassFromGlassAndDye(final ItemLike result, final ItemLike dye) {
		this.shaped(RecipeCategory.BUILDING_BLOCKS, result, 8).define('#', Blocks.GLASS).define('X', dye).pattern("###").pattern("#X#").pattern("###").group("stained_glass").unlockedBy("has_glass", has(Blocks.GLASS)).save(this.output);
	}

	public void dryGhast(final ItemLike result) {
		this.shaped(RecipeCategory.BUILDING_BLOCKS, result, 1).define('#', Items.GHAST_TEAR).define('X', Items.SOUL_SAND).pattern("###").pattern("#X#").pattern("###").group("dry_ghast").unlockedBy(getHasName(Items.GHAST_TEAR), has(Items.GHAST_TEAR)).save(this.output);
	}

	//? if >26 {
	public void harness(final ItemLike result, final ItemLike wool) {
		this.shaped(RecipeCategory.COMBAT, result).define('#', wool).define('G', Items.GLASS).define('L', Items.LEATHER).pattern("LLL").pattern("G#G").group("harness").unlockedBy("has_dried_ghast", has(Blocks.DRIED_GHAST)).save(this.output);
	}
	//?}

	public void stainedGlassPaneFromStainedGlass(final ItemLike result, final ItemLike stainedGlass) {
		this.shaped(RecipeCategory.DECORATIONS, result, 16).define('#', stainedGlass).pattern("###").pattern("###").group("stained_glass_pane").unlockedBy("has_glass", has(stainedGlass)).save(this.output);
	}

	public void stainedGlassPaneFromGlassPaneAndDye(final ItemLike result, final ItemLike dye) {
		this.shaped(RecipeCategory.DECORATIONS, result, 8).define('#', Blocks.GLASS_PANE).define('$', dye).pattern("###").pattern("#$#").pattern("###").group("stained_glass_pane").unlockedBy("has_glass_pane", has(Blocks.GLASS_PANE)).unlockedBy(getHasName(dye), has(dye)).save(this.output, getConversionRecipeName(result, Blocks.GLASS_PANE));
	}

	public void coloredTerracottaFromTerracottaAndDye(final ItemLike result, final ItemLike dye) {
		this.shaped(RecipeCategory.BUILDING_BLOCKS, result, 8).define('#', Blocks.TERRACOTTA).define('X', dye).pattern("###").pattern("#X#").pattern("###").group("stained_terracotta").unlockedBy("has_terracotta", has(Blocks.TERRACOTTA)).save(this.output);
	}

	public void concretePowder(final ItemLike result, final ItemLike dye) {
		this.shapeless(RecipeCategory.BUILDING_BLOCKS, result, 8).requires(dye).requires(Blocks.SAND, 4).requires(Blocks.GRAVEL, 4).group("concrete_powder").unlockedBy("has_sand", has(Blocks.SAND)).unlockedBy("has_gravel", has(Blocks.GRAVEL)).save(this.output);
	}

	public void candle(final ItemLike result, final ItemLike dye) {
		this.shapeless(RecipeCategory.DECORATIONS, result).requires(Blocks.CANDLE).requires(dye).group("dyed_candle").unlockedBy(getHasName(dye), has(dye)).save(this.output);
	}

	public void wall(final RecipeCategory category, final ItemLike result, final ItemLike base) {
		this.wallBuilder(category, result, Ingredient.of(base)).unlockedBy(getHasName(base), has(base)).save(this.output);
	}

	public final RecipeBuilder wallBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
		return this.shaped(category, result, 6).define('#', base).pattern("###").pattern("###");
	}

	public final RecipeBuilder bricksBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
		return this.shaped(category, result, 4).define('#', base).pattern("##").pattern("##");
	}

	public final RecipeBuilder tilesBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
		return this.shaped(category, result, 4).define('#', base).pattern("##").pattern("##");
	}

	public final RecipeBuilder pillarBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
		return this.shaped(category, result, 2).define('#', base).pattern("#").pattern("#");
	}

	public void polished(final RecipeCategory category, final ItemLike result, final ItemLike base) {
		this.polishedBuilder(category, result, Ingredient.of(base)).unlockedBy(getHasName(base), has(base)).save(this.output);
	}

	public final RecipeBuilder polishedBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
		return this.shaped(category, result, 4).define('S', base).pattern("SS").pattern("SS");
	}

	public void cut(final RecipeCategory category, final ItemLike result, final ItemLike base) {
		this.cutBuilder(category, result, Ingredient.of(base)).unlockedBy(getHasName(base), has(base)).save(this.output);
	}

	public final ShapedRecipeBuilder cutBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
		return this.shaped(category, result, 4).define('#', base).pattern("##").pattern("##");
	}

	public void chiseled(final RecipeCategory category, final ItemLike result, final ItemLike base) {
		this.chiseledBuilder(category, result, Ingredient.of(base)).unlockedBy(getHasName(base), has(base)).save(this.output);
	}

	public void mosaicBuilder(final RecipeCategory category, final ItemLike result, final ItemLike base) {
		this.shaped(category, result).define('#', base).pattern("#").pattern("#").unlockedBy(getHasName(base), has(base)).save(this.output);
	}

	public ShapedRecipeBuilder chiseledBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
		return this.shaped(category, result).define('#', base).pattern("#").pattern("#");
	}

	public ShapedRecipeBuilder carpetBuilder(final RecipeCategory category, final ItemLike result, final Ingredient base) {
		return this.shaped(category, result, 3).define('#', base).pattern("##").group("carpet");
	}

	public void stonecutterResultFromBase(final RecipeCategory category, final ItemLike result, final ItemLike base) {
		this.stonecutterResultFromBase(category, result, base, 1);
	}

	public void stonecutterResultFromBase(final RecipeCategory category, final ItemLike result, final ItemLike base, final int count) {
		SingleItemRecipeBuilder builder = SingleItemRecipeBuilder.stonecutting(Ingredient.of(base), category, result, count).unlockedBy(getHasName(base), has(base));
		String name = getConversionRecipeName(result, base);
		builder.save(this.output, name + "_stonecutting");
	}

	public final void smeltingResultFromBase(final ItemLike result, final ItemLike base) {
		SimpleCookingRecipeBuilder.smelting(Ingredient.of(base), RecipeCategory.BUILDING_BLOCKS,
				//? if >26
				CookingBookCategory.BLOCKS,
				result, 0.1F, 200).unlockedBy(getHasName(base), has(base)).save(this.output);
	}

	public void nineBlockStorageRecipes(final RecipeCategory unpackedFormCategory, final ItemLike unpackedForm, final RecipeCategory packedFormCategory, final ItemLike packedForm) {
		this.nineBlockStorageRecipes(unpackedFormCategory, unpackedForm, packedFormCategory, packedForm, getSimpleRecipeName(packedForm), null, getSimpleRecipeName(unpackedForm), null);
	}

	public void nineBlockStorageRecipesWithCustomPacking(final RecipeCategory unpackedFormCategory, final ItemLike unpackedForm, final RecipeCategory packedFormCategory, final ItemLike packedForm, final String packingRecipeId, final String packingRecipeGroup) {
		this.nineBlockStorageRecipes(unpackedFormCategory, unpackedForm, packedFormCategory, packedForm, packingRecipeId, packingRecipeGroup, getSimpleRecipeName(unpackedForm), null);
	}

	public void nineBlockStorageRecipesRecipesWithCustomUnpacking(final RecipeCategory unpackedFormCategory, final ItemLike unpackedForm, final RecipeCategory packedFormCategory, final ItemLike packedForm, final String unpackingRecipeId, final String unpackingRecipeGroup) {
		this.nineBlockStorageRecipes(unpackedFormCategory, unpackedForm, packedFormCategory, packedForm, getSimpleRecipeName(packedForm), null, unpackingRecipeId, unpackingRecipeGroup);
	}

	public final void nineBlockStorageRecipes(final RecipeCategory unpackedFormCategory, final ItemLike unpackedForm, final RecipeCategory packedFormCategory, final ItemLike packedForm, final String packingRecipeId, final @Nullable String packingRecipeGroup, final String unpackingRecipeId, final @Nullable String unpackingRecipeGroup) {
		this.shapeless(unpackedFormCategory, unpackedForm, 9).requires(packedForm).group(unpackingRecipeGroup).unlockedBy(getHasName(packedForm), has(packedForm)).save(this.output, keyToSave(unpackingRecipeId));
		this.shaped(packedFormCategory, packedForm).define('#', unpackedForm).pattern("###").pattern("###").pattern("###").group(packingRecipeGroup).unlockedBy(getHasName(unpackedForm), has(unpackedForm)).save(this.output, keyToSave(packingRecipeId));
	}

	//? if >26 {
	private static ResourceKey<Recipe<?>> keyToSave(String packingRecipeId) {
		return ResourceKey.create(Registries.RECIPE, Identifier.parse(packingRecipeId));
	}
	//?} else {
	/*private static Identifier keyToSave(String packingRecipeId) {
		return CommonUtils.parseId(packingRecipeId);
	}
	*///?}

	public void copySmithingTemplate(final ItemLike smithingTemplate, final ItemLike baseMaterial) {
		this.shaped(RecipeCategory.MISC, smithingTemplate, 2).define('#', Items.DIAMOND).define('C', baseMaterial).define('S', smithingTemplate).pattern("#S#").pattern("#C#").pattern("###").unlockedBy(getHasName(smithingTemplate), has(smithingTemplate)).save(this.output);
	}

	public void copySmithingTemplate(final ItemLike smithingTemplate, final Ingredient baseMaterials) {
		this.shaped(RecipeCategory.MISC, smithingTemplate, 2).define('#', Items.DIAMOND).define('C', baseMaterials).define('S', smithingTemplate).pattern("#S#").pattern("#C#").pattern("###").unlockedBy(getHasName(smithingTemplate), has(smithingTemplate)).save(this.output);
	}

	//? if >1.21 {
	public final <T extends AbstractCookingRecipe> void simpleCookingRecipe(final String source, final AbstractCookingRecipe.Factory<T> factory, final int cookingTime, final ItemLike base, final ItemLike result, final float experience) {
		SimpleCookingRecipeBuilder builder = SimpleCookingRecipeBuilder.generic(Ingredient.of(base), RecipeCategory.FOOD,
				//? if >26
				CookingBookCategory.FOOD,
				result, experience, cookingTime,
				//? if <26
				//null,
				factory).unlockedBy(getHasName(base), has(base));
		String itemName = getItemName(result);
		builder.save(this.output, itemName + "_from_" + source);
	}
	//?}

	public void grate(final Block grateBlock, final Block material) {
		this.shaped(RecipeCategory.BUILDING_BLOCKS, grateBlock, 4).define('M', material).pattern(" M ").pattern("M M").pattern(" M ").group(getItemName(grateBlock)).unlockedBy(getHasName(material), has(material)).save(this.output);
	}

	public void copperBulb(final Block copperBulb, final Block copperMaterial) {
		this.shaped(RecipeCategory.REDSTONE, copperBulb, 4).define('C', copperMaterial).define('R', Items.REDSTONE).define('B', Items.BLAZE_ROD).pattern(" C ").pattern("CBC").pattern(" R ").unlockedBy(getHasName(copperMaterial), has(copperMaterial)).group(getItemName(copperBulb)).save(this.output);
	}

	public void waxedChiseled(final Block result, final Block material) {
		this.shaped(RecipeCategory.BUILDING_BLOCKS, result).define('M', material).pattern(" M ").pattern(" M ").group(getItemName(result)).unlockedBy(getHasName(material), has(material)).save(this.output);
	}

	//? if >26 {
	public void suspiciousStew(final Item item, final SuspiciousEffectHolder effectHolder) {
		ItemStackTemplate stew = new ItemStackTemplate(Items.SUSPICIOUS_STEW, DataComponentPatch.builder().set(DataComponents.SUSPICIOUS_STEW_EFFECTS, effectHolder.getSuspiciousEffects()).build());
		//? if >=26.3 {
		var mushrooms = ItemTags.MUSHROOMS;
		//?} else {
		/*var mushrooms = ConventionalItemTags.MUSHROOMS;
		*///?}
		ShapelessRecipeBuilder builder = this.shapeless(RecipeCategory.FOOD, stew).requires(Items.BOWL).requires(mushrooms).requires(mushrooms).requires(item).group("suspicious_stew").unlockedBy(getHasName(item), has(item));
		String itemName = getItemName(stew.item().value());
		builder.save(this.output, itemName + "_from_" + getItemName(item));
	}

	public void dyedItem(final Item target, final String group) {
		CustomCraftingRecipeBuilder.customCrafting(RecipeCategory.MISC, (commonInfo, bookInfo) -> new DyeRecipe(commonInfo, bookInfo, Ingredient.of(target), this.tag(ItemTags.DYES), new ItemStackTemplate(target))).unlockedBy(getHasName(target), has(target)).group(group).save(this.output, getItemName(target) + "_dyed");
	}

	public void dyedShulkerBoxRecipe(final Item dye, final Item dyedResult) {
		TransmuteRecipeBuilder.transmute(RecipeCategory.DECORATIONS, this.tag(ItemTags.SHULKER_BOXES), Ingredient.of(dye), dyedResult).group("shulker_box_dye").unlockedBy("has_shulker_box", has(ItemTags.SHULKER_BOXES)).save(this.output);
	}

	public void dyedBundleRecipe(final Item dye, final Item dyedResult) {
		TransmuteRecipeBuilder.transmute(RecipeCategory.TOOLS, this.tag(ItemTags.BUNDLES), Ingredient.of(dye), dyedResult).group("bundle_dye").unlockedBy(getHasName(dye), has(dye)).save(this.output);
	}

	public void cushionRecipe(final Item woolSlab, final Item result) {
		this.shaped(RecipeCategory.DECORATIONS, result, 1).define('#', woolSlab).group("cushion").unlockedBy(getHasName(woolSlab), has(woolSlab)).pattern("###").save(this.output);
	}

	//?}

	//? if >1.21 {

	public Criterion<BredAnimalsTrigger.TriggerInstance> bredAnimal() {
		return CriteriaTriggers.BRED_ANIMALS.createCriterion(new BredAnimalsTrigger.TriggerInstance(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()));
	}

	public final Criterion<InventoryChangeTrigger.TriggerInstance> has(final MinMaxBounds.Ints count, final ItemLike item) {
		return inventoryTrigger(ItemPredicate.Builder.item().of(
				//? if >26
				this.items,
				item).withCount(count));
	}

	public Criterion<InventoryChangeTrigger.TriggerInstance> has(final ItemLike item) {
		return inventoryTrigger(ItemPredicate.Builder.item().of(
				//? if >26
				this.items,
				item));
	}

	public Criterion<InventoryChangeTrigger.TriggerInstance> has(final TagKey<Item> tag) {
		return inventoryTrigger(ItemPredicate.Builder.item().of(
				//? if >26
				this.items,
				tag));
	}

	public static Criterion<InventoryChangeTrigger.TriggerInstance> inventoryTrigger(final ItemPredicate.Builder... predicates) {
		return inventoryTrigger(Arrays.stream(predicates).map(ItemPredicate.Builder::build).toArray(ItemPredicate[]::new));
	}

	public static Criterion<InventoryChangeTrigger.TriggerInstance> inventoryTrigger(final ItemPredicate... predicates) {
		return CriteriaTriggers.INVENTORY_CHANGED.createCriterion(new InventoryChangeTrigger.TriggerInstance(Optional.empty(), InventoryChangeTrigger.TriggerInstance.Slots.ANY, List.of(predicates)));
	}
	//?}

	public static String getHasName(final ItemLike baseBlock) {
		return "has_" + getItemName(baseBlock);
	}

	public static String getItemName(final ItemLike itemLike) {
		return itemLike.asItem().asphodel$identifier().getPath();
	}

	public static String getSimpleRecipeName(final ItemLike itemLike) {
		return getItemName(itemLike);
	}

	public static String getConversionRecipeName(final ItemLike product, final ItemLike material) {
		return getItemName(product) + "_from_" + getItemName(material);
	}

	public static String getSmeltingRecipeName(final ItemLike product) {
		return getItemName(product) + "_from_smelting";
	}

	public static String getBlastingRecipeName(final ItemLike product) {
		return getItemName(product) + "_from_blasting";
	}

	public Ingredient tag(final TagKey<Item> id) {
		//? if >26 {
		return Ingredient.of(this.items.getOrThrow(id));
		//?} else {
		/*return Ingredient.of(id);
		*///?}
	}

	public ShapedRecipeBuilder shaped(final RecipeCategory category, final ItemLike item) {
		return ShapedRecipeBuilder.shaped(
				//? if >26
				this.items,
				category, item);
	}

	public ShapedRecipeBuilder shaped(final RecipeCategory category, final ItemLike item, final int count) {
		return ShapedRecipeBuilder.shaped(
				//? if >26
				this.items,
				category, item, count);
	}

	//? if >26 {
	public ShapelessRecipeBuilder shapeless(final RecipeCategory category, final ItemStackTemplate result) {
		return ShapelessRecipeBuilder.shapeless(this.items, category, result);
	}
	//?}

	public ShapelessRecipeBuilder shapeless(final RecipeCategory category, final ItemLike item) {
		return ShapelessRecipeBuilder.shapeless(
				//? if >26
				this.items,
				category, item);
	}

	public ShapelessRecipeBuilder shapeless(final RecipeCategory category, final ItemLike item, final int count) {
		return ShapelessRecipeBuilder.shapeless(
				//? if >26
				this.items,
				category, item, count);
	}

	protected abstract void buildRecipes();

	/**
	 * By default, recipes will be placed in your mod's namespace to avoid overwriting vanilla recipes. This can be reconfigured as necessary.
	 */
	public String recipeNamespace(String originalNamespace) {
		return packOutput.getModId();
	}

	@Override
	public CompletableFuture<?> run(CachedOutput cache) {
		buildRecipes();

		ArrayList<CompletableFuture<?>> futures = new ArrayList<>();
		futures.addAll(RECIPES.entrySet().stream().map(x ->
				DataProvider.saveStable(
						cache,
						x.getValue(),
						this.packOutput.createPathProvider(PackOutput.Target.DATA_PACK, "recipe"
								//? if <1.21
								//+"s"
						).json(CommonUtils.id(recipeNamespace(x.getKey().getNamespace()), x.getKey().getPath()))
				)
		).toList());
		futures.addAll(ADVANCEMENTS.entrySet().stream().map(x ->
				DataProvider.saveStable(
						cache,
						x.getValue(),
						this.packOutput.createPathProvider(PackOutput.Target.DATA_PACK, "advancement"
								//? if <1.21
								//+"s"
								).json(CommonUtils.id(recipeNamespace(x.getKey().getNamespace()), x.getKey().getPath()))
				)
		).toList());
		return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
	}

	//? if >1.21 {
	private <T extends RecipeInput, A extends Recipe<T>> JsonElement encode(A recipe) {
		RecipeSerializer<A> serializer = (RecipeSerializer<A>) recipe.getSerializer();
		var ops = registryLookup.createSerializationContext(JsonOps.INSTANCE);
		return serializer.codec().codec().encodeStart(ops, recipe).getOrThrow();
	}

	private <T extends ResourceCondition> JsonElement encode(T resourceCondition) {
		ResourceConditionType<? super T> type = (ResourceConditionType<? super T>) resourceCondition.getType();
		var ops = registryLookup.createSerializationContext(JsonOps.INSTANCE);
		JsonObject object = type.codec().codec().encodeStart(ops, resourceCondition).getOrThrow().getAsJsonObject();
		object.addProperty("condition", type.id().toString());
		return object;
	}

	private JsonElement encode(AdvancementHolder advancement) {
		return encode(advancement.value());
	}

	private JsonElement encode(Advancement advancement) {
		var ops = registryLookup.createSerializationContext(JsonOps.INSTANCE);
		return Advancement.CODEC.encodeStart(ops, advancement).getOrThrow();
	}
	//?}

	@Override
	public String getName() {
		return "%s Recipes".formatted(packOutput.getModId());
	}
}
//~}
//?}