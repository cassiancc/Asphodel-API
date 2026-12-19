package cc.cassian.asphodel.events;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.item.Item;
import java.util.function.Consumer;
import java.util.function.Predicate;
//? fabric{
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
//?}
//? neoforge {
/*import cc.cassian.asphodel.neoforge.ForgeUtil;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
*///?}

public final class DefaultComponentEvent {
	static void modify(String modId, Predicate<? super Item> items, Consumer<DefaultComponentAccess> access) {
		//? fabric && >26{
		DefaultItemComponentEvents.MODIFY.register(context -> {
			context.modify((Predicate<Item>) items, (builder, level, item1) -> {
				var access1 = new DefaultComponentAccess(builder, level, item1);
				access.accept(access1);
			});
		});
		//?} else if fabric {
		/*DefaultItemComponentEvents.MODIFY.register(context -> {
			context.modify((Predicate<Item>) items, (builder, item) -> {
				var access1 = new DefaultComponentAccess(builder, RegistryAccess.EMPTY, item);
				access.accept(access1);
			});
		});
		*///?} else if neoforge && >26 {
		/*ForgeUtil.getEventBus(modId).addListener(ModifyDefaultComponentsEvent.class, event->{
			event.modifyMatching((item, components) -> items.test(item), (builder, provider, item) -> {
				var access1 = new DefaultComponentAccess(builder, provider, item);
				access.accept(access1);
			});
		});
		*///?} else if neoforge {
		/*ForgeUtil.getEventBus(modId).addListener(ModifyDefaultComponentsEvent.class, event->{
			event.getAllItems().filter(items).forEach(i-> {
				var builder = DataComponentMap.builder();
				var access1 = new DefaultComponentAccess(builder, RegistryAccess.EMPTY, i);
				access.accept(access1);
				DataComponentMap compPatch = builder.build();
				if (!compPatch.isEmpty()) {
					i.modifyDefaultComponentsFrom(convert(builder.build()));
				}
			});
		});
		*///?}
	}

	private static DataComponentPatch convert(DataComponentMap map) {
		DataComponentPatch.Builder patch = DataComponentPatch.builder();
		map.forEach(patch::set);
		return patch.build();
	}

	public record DefaultComponentAccess(DataComponentMap.Builder builder, HolderLookup.Provider registries, Item item) {
		/**
		 * Prior to 26.1, this will always return {@link RegistryAccess#EMPTY}.
		 */
		@Override
		public HolderLookup.Provider registries() {
			return registries;
		}
	}
}
