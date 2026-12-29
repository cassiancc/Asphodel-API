package cc.cassian.asphodel.client.events;

import cc.cassian.asphodel.AsphodelAPI;
import cc.cassian.asphodel.client.util.InputUtil;
import cc.cassian.asphodel.client.util.TooltipWrapper;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
//? fabric {
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
//? if >26 {
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
//?}
//?}
//? neoforge {
/*import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
//? if >26 {
/^import net.neoforged.neoforge.common.tooltip.TooltipAppender;
import net.neoforged.neoforge.event.RegisterTooltipAppendersEvent;
^///?}
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import cc.cassian.asphodel.neoforge.ForgeUtil;
*///?}
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import org.jspecify.annotations.Nullable;
//? forge {
/*import cc.cassian.asphodel.forge.ForgeUtil;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
*///?}

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

public final class ItemTooltipEvents {
	public static final List<Function<TooltipComponent, @Nullable ClientTooltipComponent>> TOOLTIP_COMPONENTS = new ArrayList<>();

	static void modifyItemTooltip(String modId, Consumer<TooltipAccess> tooltip) {
		//? fabric{
		ItemTooltipCallback.EVENT.register((itemStack,
											//? if >1.21
											tooltipContext,
											tooltipFlag, list) -> {
			//? if >1.21 {
			TooltipInfo info = new TooltipInfo(tooltipFlag, tooltipContext);
			//?} else {
			/*TooltipInfo info = new TooltipInfo(tooltipFlag);
			*///?}
			TooltipAccess access = new TooltipAccess(itemStack, info, list);
			tooltip.accept(access);
		});
		 //?} else if neoforge || forge {
		/*ForgeUtil.getForgeEventBus().addListener(EventPriority.NORMAL, true, ItemTooltipEvent.class, event->{
			var access = new TooltipAccess(event.getItemStack(), new TooltipInfo(event.getFlags()
					//? if >1.21
					, event.getContext()
			), event.getToolTip());
			tooltip.accept(access);
		});
		*///?}
	}

	static void registerClientTooltipComponent(String modId, Class<? extends TooltipComponent> klazz, Function<TooltipComponent, @Nullable ClientTooltipComponent> tooltip) {
		//? fabric && >26 {
		ClientTooltipComponentCallback.EVENT.register(tooltip::apply);
		//?} else if fabric {
		/*TOOLTIP_COMPONENTS.add(tooltip);
		*///?} else if neoforge {
		/*ForgeUtil.getForgeEventBus().addListener(EventPriority.NORMAL, true, RegisterClientTooltipComponentFactoriesEvent.class, event-> {
			event.register(klazz, tooltip);
		});
		*///?}
	}

	//? if >26 {
	static void registerComponentTooltipProvider(String modId, Consumer<TooltipPlacements> t) {
		TooltipPlacements tabPlacements = new TooltipPlacements();
		t.accept(tabPlacements);
		//? fabric && >26 {
		tabPlacements.AFTER.forEach((dataComponentType, dataComponentTypes) -> {
			for (DataComponentType<? extends TooltipProvider> componentType : dataComponentTypes) {
				ItemComponentTooltipProviderRegistry.addAfter(dataComponentType, componentType);
			}
		});
		tabPlacements.BEFORE.forEach((dataComponentType, dataComponentTypes) -> {
			for (DataComponentType<? extends TooltipProvider> componentType : dataComponentTypes.reversed()) {
				ItemComponentTooltipProviderRegistry.addBefore(dataComponentType, componentType);
			}
		});
		tabPlacements.FIRST.forEach(ItemComponentTooltipProviderRegistry::addFirst);
		tabPlacements.LAST.forEach(ItemComponentTooltipProviderRegistry::addLast);
		//?} else if neoforge{
		/*ForgeUtil.getForgeEventBus().addListener(EventPriority.NORMAL, true, RegisterTooltipAppendersEvent.class, event-> {
			tabPlacements.AFTER.forEach((anchor, dataComponentTypes) -> {
				for (DataComponentType<? extends TooltipProvider> componentType : dataComponentTypes) {
					event.registerComponentAppenderAfter(componentType, anchor, convert(componentType));
				}
			});
			tabPlacements.BEFORE.forEach((anchor, dataComponentTypes) -> {
				for (DataComponentType<? extends TooltipProvider> componentType : dataComponentTypes.reversed()) {
					event.registerComponentAppenderBefore(componentType, anchor, convert(componentType));
				}
			});
			tabPlacements.FIRST.forEach(a->{
				event.registerComponentAppenderBeforeAll(a, convert(a));
			});
			tabPlacements.LAST.forEach(a->{
				event.registerComponentAppenderAfterAll(a, convert(a));
			});
		});
		*///?}
	}
	//?}

	//? neoforge && >26 {
	/*private static TooltipAppender convert(DataComponentType<? extends TooltipProvider> componentType) {
		return (stack, context, display, player, tooltipFlag, builder) -> {
			if (stack.has(componentType)) {
				Objects.requireNonNull(stack.get(componentType)).addToTooltip(context, builder, tooltipFlag, stack);
			}
		};
	}
	*///?}

	public record TooltipAccess(ItemStack stack, TooltipInfo info, List<Component> lines) {
		public void wrapAndAccept(Component component) {
			TooltipWrapper.wrapTooltip(lines(), component);
		}

		public void wrapAndAccept(List<Component> component) {
			TooltipWrapper.wrapTooltip(lines(), component);
		}
	}

	public static class TooltipInfo implements TooltipFlag {
		//? if >1.21
		private final Item.TooltipContext context;
		public TooltipFlag tooltipFlag;

		//? if >1.21 {
		private TooltipInfo(TooltipFlag tooltipFlag, Item.TooltipContext context) {
			this.tooltipFlag = tooltipFlag;
			this.context = context;
		}
		//?}


		private TooltipInfo(TooltipFlag tooltipFlag) {
			this.tooltipFlag = tooltipFlag;
			//? if >1.21
			this.context = null;
		}

		//? if >1.21 {
		public Item.TooltipContext getContext() {
			return context;
		}
		//?}

		@Override
		public boolean isAdvanced() {
			return tooltipFlag.isAdvanced();
		}

		@Override
		public boolean isCreative() {
			return tooltipFlag.isCreative();
		}

		//? if >1.21 {
		@Override
		public boolean shouldDisplayAllInformation() {
			return tooltipFlag.shouldDisplayAllInformation();
		}
		//?} else {
		/*public boolean shouldDisplayAllInformation() {
			return false;
		}
		*///?}

		public boolean hasShiftDown() {
			//? if neoforge {
			/*return tooltipFlag.hasShiftDown();
			*///?} else {
			return InputUtil.hasShiftDown();
			//?}

		}
	}

	public static class TooltipPlacements {
		Map<DataComponentType<? extends TooltipProvider>, List<DataComponentType<? extends TooltipProvider>>> AFTER;
		Map<DataComponentType<? extends TooltipProvider>, List<DataComponentType<? extends TooltipProvider>>> BEFORE;
		List<DataComponentType<? extends TooltipProvider>> FIRST;
		List<DataComponentType<? extends TooltipProvider>> LAST;

		TooltipPlacements() {
			AFTER = new LinkedHashMap<>();
			BEFORE = new LinkedHashMap<>();
			FIRST = new ArrayList<>();
			LAST = new ArrayList<>();
		}

		public void addBefore(DataComponentType<? extends TooltipProvider> anchor, DataComponentType<? extends TooltipProvider> component) {
			BEFORE.put(anchor, Collections.singletonList(component));
		}

		public void addBefore(DataComponentType<? extends TooltipProvider> anchor, Collection<DataComponentType<? extends TooltipProvider>> component) {
			BEFORE.put(anchor, List.copyOf(component));
		}

		public void addAfter(DataComponentType<? extends TooltipProvider> anchor, DataComponentType<? extends TooltipProvider> component) {
			AFTER.put(anchor, Collections.singletonList(component));
		}

		public void addAfter(DataComponentType<? extends TooltipProvider> anchor, Collection<DataComponentType<? extends TooltipProvider>> component) {
			AFTER.put(anchor, List.copyOf(component));
		}

		public void addFirst(Collection<DataComponentType<? extends TooltipProvider>> component) {
			FIRST.addAll(component);
		}

		public void addFirst(DataComponentType<? extends TooltipProvider> component) {
			FIRST.add(component);
		}

		public void addLast(Collection<DataComponentType<? extends TooltipProvider>> component) {
			LAST.addAll(component);
		}

		public void addLast(DataComponentType<? extends TooltipProvider> component) {
			LAST.add(component);
		}

	}
}
