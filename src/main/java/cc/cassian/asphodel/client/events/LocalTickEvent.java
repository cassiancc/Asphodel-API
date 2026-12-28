package cc.cassian.asphodel.client.events;

import net.minecraft.client.Minecraft;
//? fabric {
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//?} else if neoforge {
/*import cc.cassian.asphodel.neoforge.ForgeUtil;
import net.neoforged.neoforge.client.event.ClientTickEvent;
*///?}

public class LocalTickEvent {
	static void startClientTick(String namespace, MinecraftProvider runnable) {
		//? fabric {
		ClientTickEvents.START_CLIENT_TICK.register(runnable::run);
		//?} else {
		/*ForgeUtil.getEventBus(namespace).addListener(ClientTickEvent.Pre.class, event -> {
			runnable.run(Minecraft.getInstance());
		});
		*///?}
	}

	static void endClientTick(String namespace, MinecraftProvider runnable) {
		//? fabric {
		ClientTickEvents.END_CLIENT_TICK.register(runnable::run);
		//?} else {
		/*ForgeUtil.getEventBus(namespace).addListener(ClientTickEvent.Post.class, event -> {
			runnable.run(Minecraft.getInstance());
		});
		*///?}
	}

	@FunctionalInterface
	public interface MinecraftProvider {
		void run(Minecraft var1);
	}
}
