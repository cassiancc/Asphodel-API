package cc.cassian.asphodel.fabric;

//? fabric {

import cc.cassian.asphodel.Platform;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.locale.Language;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.text.WordUtils;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Optional;

public class FabricPlatformImpl implements Platform {

    @Override
    public boolean isLoaded(String modid) {
        return FabricLoader.getInstance().isModLoaded(modid);
    }

    @Override
    public String loader() {
        return "fabric";
    }

    public boolean isLoadingLoaded(String mod) {
        return isLoaded(mod);
    }

    @Override
    public Path configPath() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public Path getGameDir() {
        return FabricLoader.getInstance().getGameDir();
    }

    @Override
    public String getModNameForNamespace(String namespace) {
        String key = "modmenu.nameTranslation."+namespace;
        Optional<ModContainer> modContainer = FabricLoader.getInstance().getModContainer(namespace);
        if (modContainer.isPresent()) {
            return modContainer.get().getMetadata().getName();
        } else if (Language.getInstance().has(key)) {
            return Language.getInstance().getOrDefault(key);
        } else {
            return WordUtils.capitalize(namespace);
        }
    }

    @Override
    public String getModNamespaceForItem(ItemStack stack) {
        //~ if >26 'getItemHolder'-> 'typeHolder'
        var holderNamespace = stack.typeHolder().unwrapKey().map(ResourceKey::asphodel$identifier).map(Identifier::getNamespace).orElse("");
        if (holderNamespace.isEmpty()) {
            return "";
        }
        //? if >1.21
        String creatorNamespace = stack.getCreatorNamespace();
        //? if <1.21
        //String creatorNamespace = holderNamespace;
        //? if >1.21.1 {
        if (holderNamespace.equals(creatorNamespace) && stack.hasNonDefault(net.minecraft.core.component.DataComponents.ITEM_MODEL)) {
            return stack.get(net.minecraft.core.component.DataComponents.ITEM_MODEL).getNamespace();
        }
        //?}
        return creatorNamespace;
    }

    @Override
    public void sendPayloadToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    @Override
    public boolean canSendPayloadToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        return ServerPlayNetworking.canSend(player, payload.type());
    }

    @Override
    public boolean canSendPayloadToPlayer(ServerPlayer player, CustomPacketPayload.Type<?> payload) {
        return ServerPlayNetworking.canSend(player, payload);
    }

    @Override
    public ArrayList<String> getMods() {
        ArrayList<String> modContainers = new ArrayList<>();
        FabricLoader.getInstance().getAllMods().forEach((mod)-> modContainers.add(mod.getMetadata().getId()));
        return modContainers;
    }

    @Override
	public boolean isDeveloperEnvironment() {
		return FabricLoader.getInstance().isDevelopmentEnvironment();
	}

    @Override
    public boolean isClientSide() {
        return FabricLoader.getInstance().getEnvironmentType().equals(EnvType.CLIENT);
    }
}
//?}