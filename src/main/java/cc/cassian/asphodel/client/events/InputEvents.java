package cc.cassian.asphodel.client.events;

//? fabric&& >26
import net.fabricmc.fabric.api.event.client.player.ClientHotbarScrollEvents;
//? neoforge {
/*import cc.cassian.asphodel.client.util.HudUtils;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.client.event.InputEvent;
import cc.cassian.asphodel.neoforge.ForgeUtil;
*///?}
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;

public class InputEvents {
	//? if >26 {
	static void allowHotbarScroll(String namespace, AllowHotbarScroll event) {
		//? fabric && >26 {
		ClientHotbarScrollEvents.ALLOW.register((inventory, currentSlot, newSlot, xOffset, yOffset) -> event.allowScroll(inventory, xOffset, yOffset));
		//?} else if neoforge {
		/*ForgeUtil.getEventBus(namespace).addListener(InputEvent.MouseScrollingEvent.class, neoEvent -> {
			LocalPlayer player = Minecraft.getInstance().player;
			if (HudUtils.currentScreen() == null && player != null) {
				var eventResult  = event.allowScroll(player.getInventory(), neoEvent.getScrollDeltaX(), neoEvent.getScrollDeltaY());
				if (eventResult) {
					neoEvent.setCanceled(true);
				}
			}
		});
		*///?}
	}

	@FunctionalInterface
	public interface AllowHotbarScroll {
		/**
		 * Called before player scrolling changes the selected slot.
		 *
		 * @param inventory The player's inventory.
		 * @param xOffset The X scroll offset.
		 * @param yOffset The Y scroll offset.
		 * @return {@code true} to cancel scrolling.
		 */
		boolean allowScroll(Inventory inventory, double xOffset, double yOffset);
	}
	//?}


}
