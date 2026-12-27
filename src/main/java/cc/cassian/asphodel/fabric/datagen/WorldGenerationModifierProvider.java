//? fabric {
//~ if <26 'FabricPackOutput'->'FabricDataOutput' {
package cc.cassian.asphodel.fabric.datagen;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import cc.cassian.asphodel.util.CommonUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
//? if >=26.3 {
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
//?}
import net.minecraft.data.*;
import net.minecraft.resources.Identifier;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
//? if >26 {
import net.minecraft.util.random.Weighted;
//?}

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public abstract class WorldGenerationModifierProvider implements DataProvider {
	private final FabricPackOutput packOutput;
	private final Map<Identifier, BiomeModifier> MODIFIERS = new HashMap<>();
	private final List<BiomeModifier.Loader> ENABLED_LOADERS = new ArrayList<>(3);
	private final HolderLookup.Provider registryLookup;

	public WorldGenerationModifierProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
		this.packOutput = output;
		try {
			this.registryLookup = registryLookupFuture.get();
		} catch (InterruptedException | ExecutionException e) {
			throw new RuntimeException(e);
		}
	}

	protected abstract void addModifiers();

	protected BiomeModifier addFeatures(String id, HolderSet<Biome> biomes, HolderSet<PlacedFeature> features, GenerationStep.Decoration step) {
		AddFeaturesBiomeModifier addFeaturesBiomeModifier = new AddFeaturesBiomeModifier(biomes, features, step);
		MODIFIERS.put(id(id), addFeaturesBiomeModifier);
		return addFeaturesBiomeModifier;
	}

	protected BiomeModifier removeFeatures(String id, HolderSet<Biome> biomes, HolderSet<PlacedFeature> features, List<GenerationStep.Decoration> steps) {
		RemoveFeaturesBiomeModifier removeFeaturesBiomeModifier = new RemoveFeaturesBiomeModifier(biomes, features, steps);
		MODIFIERS.put(id(id),removeFeaturesBiomeModifier);
		return removeFeaturesBiomeModifier;
	}

	protected BiomeModifier addSpawns(String id, HolderSet<Biome> biomes, List<WeightedSpawner> spawners) {
		AddSpawnsBiomeModifier addSpawnsBiomeModifier = new AddSpawnsBiomeModifier(biomes, spawners);
		MODIFIERS.put(id(id),addSpawnsBiomeModifier);
		return addSpawnsBiomeModifier;
	}

	protected BiomeModifier removeSpawns(String id, HolderSet<Biome> biomes, HolderSet<EntityType<?>> entityTypes) {
		RemoveSpawnsBiomeModifier removeSpawnsBiomeModifier = new RemoveSpawnsBiomeModifier(biomes, entityTypes);
		MODIFIERS.put(id(id),removeSpawnsBiomeModifier);
		return removeSpawnsBiomeModifier;
	}

//	protected BiomeModifier addCarvers(String id, HolderSet<Biome> biomes, HolderSet<WorldCarver> carvers) {
//		AddCarversBiomeModifier addCarversBiomeModifier = new AddCarversBiomeModifier(biomes, carvers);
//		MODIFIERS.put(id(id),addCarversBiomeModifier);
//		return addCarversBiomeModifier;
//	}
//
//	protected BiomeModifier removeCarvers(String id, HolderSet<Biome> biomes, HolderSet<WorldCarver> carvers) {
//		RemoveCarversBiomeModifier removeCarversBiomeModifier = new RemoveCarversBiomeModifier(biomes, carvers);
//		MODIFIERS.put(id(id),removeCarversBiomeModifier);
//		return removeCarversBiomeModifier;
//	}

	Identifier id(String path) {
		return CommonUtils.id(packOutput.getModId(), path);
	}

	/**
	 * Enable generation of Fabric's biome modifier format.
	 * Note: Fabric API's biome modifiers are only supported on 26.2+. On lower versions, Lithostitched must be used.
	 */
	protected void enableFabric() {
		ENABLED_LOADERS.add(BiomeModifier.Loader.FABRIC);
	}

	/**
	 * Enable generation of NeoForge's biome modifier format.
	 */
	protected void enableNeoForge() {
		ENABLED_LOADERS.add(BiomeModifier.Loader.NEOFORGE);
	}

	/**
	 * Enable generation of Lithostitched's biome modifier format.
	 * Note: Lithostitched is a third party API. It must be installed separately.
	 */
	@Deprecated
	protected void enableLithostitched() {
		ENABLED_LOADERS.add(BiomeModifier.Loader.LITHOSTITCHED);
	}

	@Override
	public CompletableFuture<?> run(CachedOutput cache) {
		addModifiers();
		ArrayList<CompletableFuture<?>> futures = new ArrayList<>();
		MODIFIERS.forEach((id, modifier) -> {
			ENABLED_LOADERS.forEach(loader -> {
				futures.add(DataProvider.saveStable(
								cache,
								modifier.encode(loader, registryLookup),
								this.packOutput.createPathProvider(PackOutput.Target.DATA_PACK, loader.location()).json(id)
						)
				);
			});
		});
		return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
	}

	protected static <T extends Registry<E>, E> JsonElement encode(ResourceKey<T> key, HolderSet<E> biomes, HolderLookup.Provider registries) {
		//~ if >=26.3 'homogeneousList'->'holderSet'
		return encode(RegistryCodecs.holderSet(key), biomes, registries);
	}

	protected static <T> JsonElement encode(Codec<T> codec, T value, HolderLookup.Provider registries) {
		return codec.encodeStart(registries.createSerializationContext(JsonOps.INSTANCE), value).getOrThrow();
	}

	@Override
	public String getName() {
		return "%s World Generation".formatted(packOutput.getModId());
	}

	public interface BiomeModifier {
		String getType(Loader loader);

		JsonObject encode(Loader loader, HolderLookup.Provider registries);

		enum Loader {
			FABRIC("fabric", "biome_modifier"),
			NEOFORGE("neoforge", "biome_modifier"),
			LITHOSTITCHED("lithostitched", "worldgen_modifier");

			private final String namespace;
			private final String path;

			Loader(String namespace, String path) {
				this.namespace = namespace;
				this.path = path;
			}

			String location() {
				return namespace + "/" + path;
			}

			public String id(String path) {
				return namespace + ":" + path ;
			}
		}
	}

	private record AddFeaturesBiomeModifier(HolderSet<Biome> biomes, HolderSet<PlacedFeature> features,
											GenerationStep.Decoration step) implements BiomeModifier {
		public String getType(Loader loader) {
			return switch (loader) {
				case FABRIC, NEOFORGE -> loader.id("add_features");
				case LITHOSTITCHED -> "lithostitched:add_features";
			};
		}

		@Override
		public JsonObject encode(Loader loader, HolderLookup.Provider registries) {
			var object = new JsonObject();
			object.addProperty("type", this.getType(loader));
			object.add("biomes", WorldGenerationModifierProvider.encode(Registries.BIOME, biomes(), registries));
			object.add("features", WorldGenerationModifierProvider.encode(Registries.PLACED_FEATURE, features(), registries));
			object.add("step", WorldGenerationModifierProvider.encode(GenerationStep.Decoration.CODEC, step, registries));
			return object;
		}
	}

	private record RemoveFeaturesBiomeModifier(HolderSet<Biome> biomes, HolderSet<PlacedFeature> features,
											   List<GenerationStep.Decoration> steps) implements BiomeModifier {
		public String getType(Loader loader) {
			return switch (loader) {
				case FABRIC, NEOFORGE -> loader.id("remove_features");
				case LITHOSTITCHED -> "lithostitched:remove_features";
			};
		}

		@Override
		public JsonObject encode(Loader loader, HolderLookup.Provider registries) {
			var object = new JsonObject();
			object.addProperty("type", this.getType(loader));
			object.add("biomes", WorldGenerationModifierProvider.encode(Registries.BIOME, biomes(), registries));
			object.add("features", WorldGenerationModifierProvider.encode(Registries.PLACED_FEATURE, features(), registries));
			object.add("steps", WorldGenerationModifierProvider.encode(GenerationStep.Decoration.CODEC.listOf(), steps, registries));
			return object;
		}
	}

	public record AddSpawnsBiomeModifier(HolderSet<Biome> biomes,
										  List<WeightedSpawner> spawners) implements BiomeModifier {

		public String getType(Loader loader) {
			return switch (loader) {
				case FABRIC, NEOFORGE -> loader.id("add_spawns");
				case LITHOSTITCHED -> "lithostitched:add_biome_spawns";
			};
		}

		@Override
		public JsonObject encode(Loader loader, HolderLookup.Provider registries) {
			var object = new JsonObject();
			object.addProperty("type", this.getType(loader));
			object.add("biomes", WorldGenerationModifierProvider.encode(Registries.BIOME, biomes(), registries));
			object.add("spawners", WeightedSpawner.encodeList(spawners, loader, registries));
			return object;
		}
	}

	private record RemoveSpawnsBiomeModifier(HolderSet<Biome> biomes,
											 HolderSet<EntityType<?>> entityTypes) implements BiomeModifier {
		public String getType(Loader loader) {
			return switch (loader) {
				case FABRIC, NEOFORGE -> loader.id("remove_features");
				case LITHOSTITCHED -> "lithostitched:remove_biome_spawns";
			};
		}

		@Override
		public JsonObject encode(Loader loader, HolderLookup.Provider registries) {
			var object = new JsonObject();
			object.addProperty("type", this.getType(loader));
			object.add("biomes", WorldGenerationModifierProvider.encode(Registries.BIOME, biomes(), registries));
			object.add(loader.equals(Loader.LITHOSTITCHED) ? "mobs" : "entity_types", WorldGenerationModifierProvider.encode(Registries.ENTITY_TYPE, entityTypes, registries));
			return object;
		}
	}

//	private record AddCarversBiomeModifier(HolderSet<Biome> biomes,
//										   HolderSet<WorldCarver> carvers) implements BiomeModifier {
//		//TODO
//	}
//
//	private record RemoveCarversBiomeModifier(HolderSet<Biome> biomes,
//											  HolderSet<WorldCarver> carvers) implements BiomeModifier {
//		//TODO
//	}

	public record WeightedSpawner(MobSpawnSettings.SpawnerData spawnerData, int weight) {
		//? if =1.21.1 {
		/*public WeightedSpawner(MobSpawnSettings.SpawnerData spawnerData) {
			this(spawnerData, spawnerData.getWeight().asInt());
		}
		*///?}

		public WeightedSpawner(EntityType<?> entityType, int minCount, int maxCount, int weight) {
			//? if >=26.3 {
			this(new MobSpawnSettings.SpawnerData(entityType, UniformInt.of(minCount, maxCount)), weight);
			//?} else if >26 {
			/*this(new MobSpawnSettings.SpawnerData(entityType, minCount, maxCount), weight);
			*///?} else {
			/*this(new MobSpawnSettings.SpawnerData(entityType, weight, minCount, maxCount), weight);
			*///?}
		}

		public WeightedSpawner(EntityType<?> entityType, int count, int weight) {
			//? if >=26.3 {
			this(new MobSpawnSettings.SpawnerData(entityType, ConstantInt.of(count)), weight);
			//?} else if >26 {
			/*this(new MobSpawnSettings.SpawnerData(entityType, count, count), weight);
			*///?} else {
			/*this(new MobSpawnSettings.SpawnerData(entityType, weight, count, count), weight);
			*///?}
		}

		public JsonElement encode(BiomeModifier.Loader loader, HolderLookup.Provider registries) {
			//? if >26 {
			if (loader.equals(BiomeModifier.Loader.FABRIC)) {
				Weighted<MobSpawnSettings.SpawnerData> weighted = new Weighted<>(spawnerData, weight);
				return WorldGenerationModifierProvider.encode(Weighted.codec(MobSpawnSettings.SpawnerData.CODEC), weighted, registries);
			} else {
				var object = new JsonObject();
				object.add("count", WorldGenerationModifierProvider.encode(MobSpawnSettings.SpawnerData.CODEC.codec(), spawnerData, registries));
				object.addProperty("weight", weight);
				return object;
			}
			//?} else {
			/*return WorldGenerationModifierProvider.encode(MobSpawnSettings.SpawnerData.CODEC, spawnerData, registries);
			*///?}
		}

		private static JsonArray encodeList(List<WeightedSpawner> spawners, BiomeModifier.Loader loader, HolderLookup.Provider registries) {
			var array = new JsonArray();
			for (WeightedSpawner spawner : spawners) {
				array.add(spawner.encode(loader, registries));
			}
			return array;
		}
	}

	//? if >26 {
	private HolderSet.Direct<Biome> getBiomes(List<ResourceKey<Biome>> biomes) {
		return HolderSet.direct(biomes.stream().map(registryLookup::getOrThrow).toList());
	}

	private HolderSet.Direct<Biome> getBiomes(ResourceKey<Biome> biomes) {
		return HolderSet.direct(registryLookup.getOrThrow(biomes));
	}

	private HolderSet.Named<Biome> getBiomes(TagKey<Biome> biomes) {
		return registryLookup.getOrThrow(biomes);
	}

	public <T> Holder<T> getOrThrow(ResourceKey<T> key) {
		return registryLookup.getOrThrow(key);
	}

	public <T> HolderSet<T> getHolderSet(ResourceKey<T> key) {
		return HolderSet.direct(registryLookup.getOrThrow(key));
	}

	public <T> HolderSet.Named<T> getHolderSet(TagKey<T> key) {
		return registryLookup.getOrThrow(key);
	}

	public <T> HolderSet<T> getHolderSet(List<ResourceKey<T>> keys) {
		return HolderSet.direct(keys.stream().map(registryLookup::getOrThrow).toList());
	}
	//?} else {
	/*private HolderSet.Direct<Biome> getBiomes(List<ResourceKey<Biome>> biomes) {
		return HolderSet.direct(biomes.stream().map(key->registryLookup.lookupOrThrow(key.registryKey()).getOrThrow(key)).toList());
	}

	private HolderSet.Direct<Biome> getBiomes(ResourceKey<Biome> biomes) {
		return HolderSet.direct(registryLookup.lookupOrThrow(biomes.registryKey()).getOrThrow(biomes));
	}

	private HolderSet.Named<Biome> getBiomes(TagKey<Biome> biomes) {
		return registryLookup.lookupOrThrow(biomes.registry()).getOrThrow(biomes);
	}

	public <T> Holder<T> getOrThrow(ResourceKey<T> key) {
		return registryLookup.lookupOrThrow(key.registryKey()).getOrThrow(key);
	}

	public <T> HolderSet<T> getHolderSet(ResourceKey<T> key) {
		return HolderSet.direct(registryLookup.lookupOrThrow(key.registryKey()).getOrThrow(key));
	}

	public <T> HolderSet.Named<T> getHolderSet(TagKey<T> key) {
		return registryLookup.lookupOrThrow(key.registry()).getOrThrow(key);
	}

	public <T> HolderSet<T> getHolderSet(List<ResourceKey<T>> keys) {
		return HolderSet.direct(keys.stream().map(key->registryLookup.lookupOrThrow(key.registryKey()).getOrThrow(key)).toList());
	}
	*///?}
}
//~}
//?}