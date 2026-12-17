package cc.cassian.asphodel.stagnants.util;

import cc.cassian.asphodel.AsphodelAPI;
import cc.cassian.asphodel.stagnants.StagnantFluid;
import cc.cassian.asphodel.stagnants.StagnantPotion;
import cc.cassian.asphodel.util.RegistryUtils;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class Stagnants {
	private static final HashMap<Identifier, Supplier<Stagnant>> STAGNANT_FLUIDS = new HashMap<>();
	public static final StagnantFluid EMPTY = new StagnantFluid(Fluids.EMPTY);
	public static final StagnantPotion POTION = new StagnantPotion();
	public static final Stagnant MILK = BuiltInRegistries.FLUID.containsKey(Identifier.withDefaultNamespace("milk")) ? new StagnantFluid(RegistryUtils.getValue(BuiltInRegistries.FLUID, Identifier.withDefaultNamespace("milk"))) : new Stagnant(new Stagnant.Properties(Identifier.withDefaultNamespace("milk")).texture(AsphodelAPI.id("block/milk_still")));
	public static final Stagnant SLIME = new Stagnant(new Stagnant.Properties(Identifier.withDefaultNamespace("slime")).texture(AsphodelAPI.id("block/slime_block")).particle(ParticleTypes.ITEM_SLIME));
	public static final Stagnant HONEY = new Stagnant(new Stagnant.Properties(Identifier.withDefaultNamespace("honey")).texture(AsphodelAPI.id("block/honey_block_top")).particle(ParticleTypes.LANDING_HONEY));

	public static void bootstrap() {
		addFluid(EMPTY, POTION, MILK, SLIME, HONEY);
		BuiltInRegistries.FLUID.entrySet().forEach(Stagnants::addFluid);
		addAlias(Identifier.withDefaultNamespace("air"), Identifier.withDefaultNamespace("empty"));
	}

	private static void addFluid(Map.Entry<ResourceKey<Fluid>, Fluid> entry) {
		addFluid(entry.getKey().asphodel$identifier(), entry.getValue());
	}

	public static void addAlias(Identifier idThatDoesNotExist, Identifier idThatExists) {
		STAGNANT_FLUIDS.putIfAbsent(idThatDoesNotExist, Stagnants.STAGNANT_FLUIDS.get(idThatExists));
	}

	public static void addFluid(Identifier id, Fluid fluid) {
		STAGNANT_FLUIDS.putIfAbsent(id, ()-> new StagnantFluid(fluid));
	}

	public static Stagnant get(Identifier id) {
		return STAGNANT_FLUIDS.get(id).get();
	}

	public static boolean containsKey(Identifier id) {
		return STAGNANT_FLUIDS.containsKey(id);
	}

	public static StagnantFluid getFluid(Fluid fluid) {
		return (StagnantFluid) STAGNANT_FLUIDS.get(fluid.asphodel$identifier());
	}

	public static StagnantFluid getFluid(Holder<Fluid> fluid) {
		return (StagnantFluid) STAGNANT_FLUIDS.get(fluid.value().asphodel$identifier());
	}

	public static StagnantFluid getFluid(ResourceKey<Fluid> fluid) {
		return (StagnantFluid) STAGNANT_FLUIDS.get(fluid.asphodel$identifier());
	}

	public static void addFluid(Stagnant... fluids) {
		for (Stagnant fluid : fluids) {
			STAGNANT_FLUIDS.putIfAbsent(fluid.asphodel$identifier(), ()-> fluid);
		}
	}
}
