package cc.cassian.asphodel.client.events;

import com.mojang.serialization.MapCodec;
//? if >26 {
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
//?}
import net.minecraft.resources.Identifier;
//? if >=26.4 {
/*import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
*///?}
//? fabric && >26 {
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties;
//?}
//? neoforge && >26 && <26.4 {
/*import cc.cassian.asphodel.neoforge.ForgeUtil;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;
*///?}

public final class ItemPropertyEvents {
	//? if >26 {
	static void registerRangeSelectItemProperty(String modId, Identifier id, MapCodec<? extends RangeSelectItemModelProperty> properties) {
		//? if >=26.4 {
		/*Registry.register(BuiltInClientRegistries.RANGE_SELECT_ITEM_MODEL_PROPERTY_TYPE, id, properties);
		*///?} fabric{
		RangeSelectItemModelProperties.ID_MAPPER.put(id, properties);
		//?} else if neoforge {
		/*ForgeUtil.getEventBus(modId).addListener(RegisterRangeSelectItemModelPropertyEvent.class, event->{
			event.register(id, properties);
		});
		*///?}
	}
	static void registerTintSourceType(String modId, Identifier id, MapCodec<? extends ItemTintSource> properties) {
		//? if >=26.4 {
		/*Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, id, properties);
		*///?} fabric{
		ItemTintSources.ID_MAPPER.put(id, properties);
		 //?} else if neoforge {
		/*ForgeUtil.getEventBus(modId).addListener(RegisterColorHandlersEvent.ItemTintSources.class, event->{
			event.register(id, properties);
		});
		*///?}
	}
	//?}
}
