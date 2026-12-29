package cc.cassian.asphodel.client;

//? fabric {
import cc.cassian.asphodel.client.fabric.FabricClientPlatformImpl;
 //?} else if forge {
/*import cc.cassian.asphodel.client.forge.ForgePlatformImpl;
 *///?} else if neoforge {
/*import cc.cassian.asphodel.client.neoforge.NeoForgeClientPlatformImpl;
*///?}
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public interface ClientPlatform {
	//? if fabric {
	ClientPlatform INSTANCE = new FabricClientPlatformImpl();
	 //?} else if neoforge {
	/*ClientPlatform INSTANCE = new NeoForgeClientPlatformImpl();
	*///?} else if forge {
	/*ClientPlatform INSTANCE = new ForgeClientPlatformImpl();
	 *///?}


	void sendPayloadToServer(CustomPacketPayload payload);
}
