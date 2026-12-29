//? fabric {
package cc.cassian.asphodel.client.fabric;

import cc.cassian.asphodel.client.ClientPlatform;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class FabricClientPlatformImpl implements ClientPlatform {
	@Override
	public void sendPayloadToServer(CustomPacketPayload payload) {
		ClientPlayNetworking.send(payload);
	}
}
//?}