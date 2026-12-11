package cc.cassian.asphodel.stagnants.util;

import cc.cassian.asphodel.AsphodelAPI;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.material.Fluid;

import java.util.HashMap;
import java.util.Map;

public class StagnantFluids {
	public static HashMap<Identifier, StagnantFluid> STAGNANT_FLUIDS = new HashMap<>();
	public static StagnantFluid MILK = new StagnantFluid(Identifier.withDefaultNamespace("milk"), null, null, AsphodelAPI.id("block/milk_still"));
	public static StagnantFluid SLIME = new StagnantFluid(Identifier.withDefaultNamespace("slime"), null, null, AsphodelAPI.id("block/slime_block"));
	public static StagnantFluid HONEY = new StagnantFluid(Identifier.withDefaultNamespace("honey"), null, null, AsphodelAPI.id("block/honey_block_top"));

	public static void bootstrap() {
		BuiltInRegistries.FLUID.entrySet().forEach(StagnantFluids::addFluid);
	}

	private static void addFluid(Map.Entry<ResourceKey<Fluid>, Fluid> entry) {
		addFluid(entry.getKey().asphodel$identifier(), entry.getValue());
	}

	public static void addFluid(Identifier id, Fluid fluid) {
		STAGNANT_FLUIDS.putIfAbsent(id, new StagnantFluid(fluid));
	}

	public static void addFluid(StagnantFluid fluid) {
		STAGNANT_FLUIDS.putIfAbsent(fluid.asphodel$identifier(), fluid);
	}
}
