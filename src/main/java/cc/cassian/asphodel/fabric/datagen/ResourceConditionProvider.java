package cc.cassian.asphodel.fabric.datagen;

import cc.cassian.asphodel.AsphodelAPI;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.impl.resource.conditions.conditions.AllModsLoadedResourceCondition;
import net.fabricmc.fabric.impl.resource.conditions.conditions.AnyModsLoadedResourceCondition;
import net.fabricmc.fabric.impl.resource.conditions.conditions.FalseResourceCondition;
import net.fabricmc.fabric.impl.resource.conditions.conditions.TrueResourceCondition;
import net.minecraft.core.HolderLookup;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;

public interface ResourceConditionProvider {
	default JsonElement addResourceConditions(JsonObject dataObject, HolderLookup.Provider lookup, ResourceCondition[] conditions) {
		addFabricResourceConditions(dataObject, lookup, conditions);
		if (bridgeNeoForgeResourceConditions()) {
			addNeoForgeResourceConditions(dataObject, conditions);
		}
		return dataObject;
	}

	private void addFabricResourceConditions(JsonObject dataObject, HolderLookup.Provider registryLookup, ResourceCondition[] conditions) {
		var array = new JsonArray();
		for (ResourceCondition condition : conditions) {
			array.add(encode(condition, registryLookup));
		}
		dataObject.add("fabric:load_conditions", array);
	}

	private <T extends ResourceCondition> JsonElement encode(T resourceCondition, HolderLookup.Provider registryLookup) {
		ResourceConditionType<? super T> type = (ResourceConditionType<? super T>) resourceCondition.getType();
		var ops = registryLookup.createSerializationContext(JsonOps.INSTANCE);
		JsonObject object = type.codec().codec().encodeStart(ops, resourceCondition).getOrThrow().getAsJsonObject();
		object.addProperty("condition", type.id().toString());
		return object;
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
	default boolean bridgeNeoForgeResourceConditions() {
		return false;
	}
}
