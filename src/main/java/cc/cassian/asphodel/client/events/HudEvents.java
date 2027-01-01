package cc.cassian.asphodel.client.events;

import cc.cassian.asphodel.client.util.Overlay;

import net.minecraft.resources.Identifier;
//? fabric && >26 {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
//?} else if fabric {
/*import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
*///?} else if neoforge {
/*import net.neoforged.bus.api.EventPriority;
//~ if >=26.4 'RegisterGuiLayersEvent'->'RegisterHudLayersEvent'
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import cc.cassian.asphodel.neoforge.ForgeUtil;
*///?}
//? forge {
/*import cc.cassian.asphodel.forge.ForgeUtil;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.EventPriority;
*///?}

public class HudEvents {
	protected static void registerOverlay(String modId, Identifier id, Overlay overlay) {
		//? fabric && >26.3 {
		/*HudElementRegistry.addFirst(id, (graphics)-> overlay.render(graphics, graphics.deltaTracker()));
		*///?} else if fabric && >26{
		HudElementRegistry.addFirst(id, overlay::render);
		//?} else if fabric{
		/*HudRenderCallback.EVENT.register(id, overlay::render);
		 *///?} else if neoforge && >=26.4 {
		/*ForgeUtil.getEventBus(modId).addListener(EventPriority.NORMAL, true, RegisterHudLayersEvent.class, event-> event.registerBelowAll(id, guiGraphics -> overlay.render(guiGraphics, guiGraphics.deltaTracker())));
		*///?} else if neoforge {
		/*ForgeUtil.getEventBus(modId).addListener(EventPriority.NORMAL, true, RegisterGuiLayersEvent.class, event-> event.registerBelowAll(id, overlay::render));
		*///?} else if forge {
		/*ForgeUtil.getForgeEventBus().addListener(EventPriority.NORMAL, true, RenderGuiOverlayEvent.class, event-> {
			if (event.getOverlay().id().toString().equals("minecraft:hotbar")) {
				overlay.render(event.getGuiGraphicsExtractor(), event.getPartialTick());
			}
		});
		*///?}
	}

}
