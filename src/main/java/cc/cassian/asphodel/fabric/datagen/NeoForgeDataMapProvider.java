//? fabric {
//~ if <26 'FabricPackOutput'->'FabricDataOutput' {
package cc.cassian.asphodel.fabric.datagen;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import cc.cassian.asphodel.references.Identifiable;
import cc.cassian.asphodel.util.CommonUtils;
import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.util.ExtraCodecs;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public abstract class NeoForgeDataMapProvider implements DataProvider {
	private final FabricPackOutput output;
	private final Map<Identifier, Float> compostables = new HashMap<>();
	//? if <26.3
	//private final Map<Identifier, Identifier> strippables = new HashMap<>();
	private final Map<Identifier, Identifier> oxidizables = new HashMap<>();
	private final Map<Identifier, Identifier> waxables = new HashMap<>();

	public NeoForgeDataMapProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
		this.output = output;
	}

	private final List<Consumer<BiConsumer<String, JsonElement>>> SUBMITTERS = List.of(
			this::generateCompostables,
			//? if <26.3
			//this::generateStrippables,
			this::generateOxidizables,
			this::generateWaxables
	);

	private void generateCompostables(BiConsumer<String, JsonElement> consumer) {
        Codec<Float> chance = ExtraCodecs.POSITIVE_FLOAT.fieldOf("chance").codec();
        Codec<Map<Identifier, Float>> mapCodec = Codec.unboundedMap(Identifier.CODEC, chance).fieldOf("values").codec();
        consumer.accept("item/compostables", mapCodec.encodeStart(JsonOps.INSTANCE, compostables).getOrThrow());
	}

	abstract void populateDataMaps();

	protected void addOxidizablePair(Identifiable first, Identifiable second) {
		oxidizables.put(first.asphodel$identifier(), second.asphodel$identifier());
	}

	protected void addOxidizablePair(Identifier first, Identifier second) {
		oxidizables.put(first, second);
	}

	protected void addWaxablePair(Identifiable first, Identifiable second) {
		waxables.put(first.asphodel$identifier(), second.asphodel$identifier());
	}

	protected void addWaxablePair(Identifier first, Identifier second) {
		waxables.put(first, second);
	}

	//? if <26.3 {
	/*protected void addStrippablePair(Identifiable first, Identifiable second) {
		strippables.put(first.asphodel$identifier(), second.asphodel$identifier());
	}

	protected void addStrippablePair(Identifier first, Identifier second) {
		strippables.put(first, second);
	}
	private void generateStrippables(BiConsumer<String, JsonElement> consumer) {
		Codec<Identifier> value = Identifier.CODEC.fieldOf("stripped_block").codec();
		Codec<Map<Identifier, Identifier>> mapCodec = Codec.unboundedMap(Identifier.CODEC, value).fieldOf("values").codec();
		consumer.accept("block/strippables", mapCodec.encodeStart(JsonOps.INSTANCE, strippables).getOrThrow());
	}
	*///?}

	protected void addCompostable(Identifiable item, Float value) {
		compostables.put(item.asphodel$identifier(), value);
	}

	protected void addCompostable(Identifier item, Float value) {
		compostables.put(item, value);
	}

	private void generateOxidizables(BiConsumer<String, JsonElement> consumer) {
		Codec<Identifier> value = Identifier.CODEC.fieldOf("next_oxidation_stage").codec();
		Codec<Map<Identifier, Identifier>> mapCodec = Codec.unboundedMap(Identifier.CODEC, value).fieldOf("values").codec();
		consumer.accept("block/oxidizables", mapCodec.encodeStart(JsonOps.INSTANCE, oxidizables).getOrThrow());
	}

	private void generateWaxables(BiConsumer<String, JsonElement> consumer) {
		Codec<Identifier> value = Identifier.CODEC.fieldOf("waxed").codec();
		Codec<Map<Identifier, Identifier>> mapCodec = Codec.unboundedMap(Identifier.CODEC, value).fieldOf("values").codec();
		consumer.accept("block/waxables", mapCodec.encodeStart(JsonOps.INSTANCE, waxables).getOrThrow());
	}

	private void collect(BiConsumer<String, JsonElement> consumer) {
		for (final var submitter : SUBMITTERS) {
			submitter.accept(consumer);
		}
	}

	@Override
	public CompletableFuture<?> run(CachedOutput cache) {
		populateDataMaps();

		final var elements = new HashMap<String, JsonElement>();

		collect((name, elem) -> {
			if (elements.put(name, elem) != null) {
				throw new IllegalArgumentException("An element with name " + name + " has already been added.");
			}
		});

		final var paths = this.output.createPathProvider(PackOutput.Target.DATA_PACK, "data_maps");

		return CompletableFuture.allOf(
				elements.entrySet().stream().map(x ->
								DataProvider.saveStable(
										cache,
										x.getValue(),
										paths.json(CommonUtils.id("neoforge", x.getKey()))
								)
						)
						.toArray(CompletableFuture[]::new)
		);
	}

	@Override
	public String getName() {
		return "Pyrite Data Maps";
	}
}
//~}
//?}