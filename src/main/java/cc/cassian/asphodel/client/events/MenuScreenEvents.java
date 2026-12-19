package cc.cassian.asphodel.client.events;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
//? >=26.4 {
/*import net.minecraft.client.core.registries.BuiltInClientRegistries;
*///?} else if neoforge {
/*import net.neoforged.bus.api.EventPriority;
import cc.cassian.asphodel.neoforge.ForgeUtil;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
*///?}
//? forge {
/*import cc.cassian.asphodel.forge.ForgeUtil;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
*///?}

public final class MenuScreenEvents {
	static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void register(String modId, final MenuType<? extends M> type, final MenuScreens.ScreenConstructor<M, U> factory) {
		//? (fabric || >=26.4) {
		MenuScreens.register(
				//? if >=26.4
				//(WritableRegistry<MenuScreens.ScreenConstructor<?,?>>) BuiltInClientRegistries.MENU_SCREEN,
				type, factory);
		//?} else if neoforge {
		/*ForgeUtil.getEventBus(modId).addListener(EventPriority.NORMAL, true, RegisterMenuScreensEvent.class, event-> event.register(type, factory));
		 *///?} else if forge {
		/*ForgeUtil.getEventBus(modId).addListener(EventPriority.NORMAL, true, FMLClientSetupEvent.class, event-> MenuScreens.register(type, factory));
		 *///?}
	}

}
