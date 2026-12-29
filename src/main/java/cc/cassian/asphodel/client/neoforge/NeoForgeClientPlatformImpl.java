//? neoforge {
/*package cc.cassian.asphodel.client.neoforge;

import cc.cassian.asphodel.client.ClientPlatform;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
//? if >26 {
/^import net.neoforged.neoforge.client.network.ClientPacketDistributor;
^///?} else {
import net.neoforged.neoforge.network.PacketDistributor;
//?}

public class NeoForgeClientPlatformImpl implements ClientPlatform {
	@Override
	public void sendPayloadToServer(CustomPacketPayload payload) {
		//? if >26 {
		/^ClientPacketDistributor.sendToServer(payload);
		^///?} else {
		PacketDistributor.sendToServer(payload);
		//?}
	}
}
*///?}