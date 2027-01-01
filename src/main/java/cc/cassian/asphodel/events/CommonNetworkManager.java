package cc.cassian.asphodel.events;

import cc.cassian.asphodel.client.events.ClientEventDispatcher;
import cc.cassian.asphodel.util.NetworkContext;
//? fabric {
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//?} else {

/*import net.neoforged.neoforge.network.registration.PayloadRegistrar;
*///?}
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public class CommonNetworkManager {
	private final String namespace;

	//? neoforge
	//private final PayloadRegistrar payloadRegistrar;

	public CommonNetworkManager(String namespace) {
		this.namespace = namespace;
		//? neoforge
		//this.payloadRegistrar = new PayloadRegistrar("1");
	}

	//? if >26 {
	public <T extends CustomPacketPayload> void clientboundPlay(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
		//? fabric&& >26 {
		PayloadTypeRegistry.clientboundPlay().register(type, codec);
		//?} else if fabric {
		/*PayloadTypeRegistry.playS2C().register(type, codec);
		*///?} else if neoforge {
		/*payloadRegistrar.playToClient(type, codec);
		*///?}
	}

	public <T extends CustomPacketPayload> void clientboundConfiguration(CustomPacketPayload.Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec) {
		//? fabric && >26 {
		PayloadTypeRegistry.clientboundConfiguration().register(type, codec);
		 //?} else if fabric {
		/*PayloadTypeRegistry.configurationS2C().register(type, codec);
		*///?} else if neoforge {
		/*payloadRegistrar.configurationToClient(type, codec);
		 *///?}
	}
	//?}

	public <T extends CustomPacketPayload> void clientboundPlay(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, NetworkContext.BasicPayloadHandler<T> handler) {
		//? fabric&& >26 {
		PayloadTypeRegistry.clientboundPlay().register(type, codec);
		ClientPlayNetworking.registerGlobalReceiver(type, (t, context) -> handler.handle(t, context::player));
		 //?} else if fabric {
		/*PayloadTypeRegistry.playS2C().register(type, codec);
		ClientPlayNetworking.registerGlobalReceiver(type, (t, context) -> handler.handle(t, context::player));
		 *///?} else if neoforge {
		/*payloadRegistrar.playToClient(type, codec, (payload, context) -> handler.handle(payload, context::player));
		*///?}
	}

	public <T extends CustomPacketPayload> void clientboundConfiguration(CustomPacketPayload.Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, NetworkContext.BasicPayloadHandler<T> handler) {
		//? fabric && >26 {
		PayloadTypeRegistry.clientboundConfiguration().register(type, codec);
		ClientPlayNetworking.registerGlobalReceiver(type, (t, context) -> handler.handle(t, context::player));
		 //?} else if fabric {
		/*PayloadTypeRegistry.configurationS2C().register(type, codec);
		ClientPlayNetworking.registerGlobalReceiver(type, (t, context) -> handler.handle(t, context::player));
		 *///?} else if neoforge {
		/*payloadRegistrar.configurationToClient(type, codec, (payload, context) -> handler.handle(payload, context::player));
		*///?}
	}

	public <T extends CustomPacketPayload> void serverboundPlay(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, ServerPayloadHandler<T> handler) {
		//? fabric && >26 {
		PayloadTypeRegistry.serverboundPlay().register(type, codec);
		ServerPlayNetworking.registerGlobalReceiver(type, (t, context) -> handler.handle(t, new ServerContext(context.player(), context.server())));
		//?} else if fabric{
		/*PayloadTypeRegistry.playC2S().register(type, codec);
		ServerPlayNetworking.registerGlobalReceiver(type, (t, context) -> handler.handle(t, new ServerContext(context.player(), context.server())));
		*///?} else if neoforge  {
		/*payloadRegistrar.playToServer(type, codec, (payload, context) -> {
			handler.handle(payload, new ServerContext((ServerPlayer) context.player(), context.player().level().getServer()));
		});
		*///?}
	}


	public <T extends CustomPacketPayload> void serverboundConfiguration(CustomPacketPayload.Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, ServerPayloadHandler<T> handler) {
		//? fabric && >26 {
		PayloadTypeRegistry.serverboundConfiguration().register(type, codec);
		ServerPlayNetworking.registerGlobalReceiver(type, (t, context) -> handler.handle(t, new ServerContext(context.player(), context.server())));
		//?} else if fabric {
		/*PayloadTypeRegistry.playC2S().register(type, codec);
		ServerPlayNetworking.registerGlobalReceiver(type, (t, context) -> handler.handle(t, new ServerContext(context.player(), context.server())));
		*///?} else if neoforge {
		/*payloadRegistrar.configurationToServer(type, codec, (payload, context) -> {
			handler.handle(payload, new ServerContext((ServerPlayer) context.player(), context.player().level().getServer()));
		});
		*///?}
	}

	@FunctionalInterface
	public interface ServerPayloadHandler<T extends CustomPacketPayload> {
		void handle(T payload, ServerContext context);
	}

	public record ServerContext(ServerPlayer player, MinecraftServer server) implements NetworkContext {
	}
}
