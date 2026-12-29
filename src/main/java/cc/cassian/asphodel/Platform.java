package cc.cassian.asphodel;

//? fabric {
import cc.cassian.asphodel.fabric.FabricPlatformImpl;
//?} else if forge {
/*import cc.cassian.asphodel.forge.ForgePlatformImpl;
*///?} else if neoforge {
/*import cc.cassian.asphodel.neoforge.NeoforgePlatformImpl;
*///?}
import net.minecraft.resources.Identifier;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public interface Platform {

    //? if fabric {
    Platform INSTANCE = new FabricPlatformImpl();
    //?} else if neoforge {
    /*Platform INSTANCE = new NeoforgePlatformImpl();
    *///?} else if forge {
    /*Platform INSTANCE = new ForgePlatformImpl();
    *///?}

	default boolean isModLoaded(String modid) {
		return isLoaded(modid);
	}

	boolean isLoaded(String modid);

    boolean isLoadingLoaded(String mod);

    String loader();

    Path configPath();

	default Path getConfigDir() {
		return configPath();
	}

	Path getGameDir();

	ArrayList<String> getMods();

	boolean isDeveloperEnvironment();

	default boolean isDevEnvironment() {
		return isDeveloperEnvironment();
	}

	boolean isClientSide();

	String getModNameForNamespace(String namespace);

	default String getModNameForItem(ItemStack stack) {
		return getModNameForNamespace(getModNamespaceForItem(stack));
	}

	String getModNamespaceForItem(ItemStack stack);

	void sendPayloadToPlayer(ServerPlayer player, CustomPacketPayload payload);

	boolean canSendPayloadToPlayer(ServerPlayer player, CustomPacketPayload payload);

	boolean canSendPayloadToPlayer(ServerPlayer player, CustomPacketPayload.Type<?> payload);
}
