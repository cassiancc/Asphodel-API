package cc.cassian.asphodel.util;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

public interface NetworkContext {
	Player player();

	interface BasicPayloadHandler<T extends CustomPacketPayload> {
		void handle(T payload, NetworkContext context);
	}
}
