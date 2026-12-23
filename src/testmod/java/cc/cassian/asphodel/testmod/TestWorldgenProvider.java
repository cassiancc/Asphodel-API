//? fabric {
//~ if <26 'FabricPackOutput'->'FabricDataOutput' {
package cc.cassian.asphodel.testmod;

import cc.cassian.asphodel.fabric.datagen.WorldGenerationModifierProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.data.worldgen.features.AquaticFeatures;
import net.minecraft.world.entity.EntityTypeIds;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class TestWorldgenProvider extends WorldGenerationModifierProvider {
	public TestWorldgenProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
		super(output, registryLookupFuture);
	}

	@Override
	protected void addModifiers() {
		enableFabric();
		enableNeoForge();
		enableLithostitched();
//		addSpawns("add_spawns", getHolderSet(Biomes.BADLANDS), List.of(new WeightedSpawner(EntityTypes.PIG, 1, 10)));
//		removeSpawns("remove_spawns", getHolderSet(Biomes.BADLANDS), getHolderSet(EntityTypeIds.PIG));
	}
}
//~}
//?}