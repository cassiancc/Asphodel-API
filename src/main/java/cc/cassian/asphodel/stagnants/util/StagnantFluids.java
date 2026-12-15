package cc.cassian.asphodel.stagnants.util;

import cc.cassian.asphodel.AsphodelAPI;
import cc.cassian.asphodel.stagnants.PotionStagnantFluid;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.material.Fluid;

import java.util.HashMap;
import java.util.Map;

public final class StagnantFluids {
	private static final HashMap<Identifier, StagnantFluid> STAGNANT_FLUIDS = new HashMap<>();
	public static PotionStagnantFluid POTION = new PotionStagnantFluid();
	public static StagnantFluid MILK = new StagnantFluid.Builder(Identifier.withDefaultNamespace("milk")).setTexture(AsphodelAPI.id("block/milk_still")).create();
	public static StagnantFluid SLIME = new StagnantFluid.Builder(Identifier.withDefaultNamespace("slime")).setTexture(AsphodelAPI.id("block/slime_block")).create();
	public static StagnantFluid HONEY = new StagnantFluid.Builder(Identifier.withDefaultNamespace("honey")).setTexture(AsphodelAPI.id("block/honey_block_top")).create();

	public static void bootstrap() {
		BuiltInRegistries.FLUID.entrySet().forEach(StagnantFluids::addFluid);
		addFluid(POTION, MILK, SLIME, HONEY);
	}

	private static void addFluid(Map.Entry<ResourceKey<Fluid>, Fluid> entry) {
		addFluid(entry.getKey().asphodel$identifier(), entry.getValue());
	}

	public static void addFluid(Identifier id, Fluid fluid) {
		STAGNANT_FLUIDS.putIfAbsent(id, new StagnantFluid(fluid));
	}

	public static StagnantFluid getFluid(Identifier id) {
		return STAGNANT_FLUIDS.get(id);
	}

	public static StagnantFluid getFluid(Fluid fluid) {
		return STAGNANT_FLUIDS.get(fluid.asphodel$identifier());
	}

	public static void addFluid(StagnantFluid... fluids) {
		for (StagnantFluid fluid : fluids) {
			STAGNANT_FLUIDS.putIfAbsent(fluid.asphodel$identifier(), fluid);
		}
	}
}
