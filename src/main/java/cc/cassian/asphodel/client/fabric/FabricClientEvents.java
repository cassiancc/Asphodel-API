//? fabric {
package cc.cassian.asphodel.client.fabric;

import cc.cassian.asphodel.AsphodelAPI;
import cc.cassian.asphodel.client.events.ClientRegisterEvent;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class FabricClientEvents implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		AsphodelAPI.init();
		FabricLoader.getInstance().invokeEntrypoints(ClientRegisterEvent.ENTRYPOINT_ID, ClientRegisterEvent.class, ClientRegisterEvent::onInitializeClient);
	}
}
//?}