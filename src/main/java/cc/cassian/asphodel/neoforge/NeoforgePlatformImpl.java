package cc.cassian.asphodel.neoforge;

//? neoforge {
/*import cc.cassian.asphodel.client.util.Overlay;
import cc.cassian.asphodel.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.locale.Language;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.commons.lang3.text.WordUtils;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Optional;

public class NeoforgePlatformImpl implements Platform {

    public boolean isLoaded(String mod) {
        return ModList.get().isLoaded(mod);
    }

    public boolean isLoadingLoaded(String mod) {
        return ForgeUtil.getLoadingModList().getModFileById(mod) != null;
    }

    @Override
    public String loader() {
        return "neoforge";
    }

    @Override
    public Path configPath() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public Path getGameDir() {
        return FMLPaths.GAMEDIR.get();
    }

    @Override
    public ArrayList<String> getMods() {
        ArrayList<String> ids = new ArrayList<>();
        ModList.get().getMods().forEach(mod -> ids.add(mod.getModId()));
        return ids;
    }

    @Override
    public String getModNameForNamespace(String namespace) {
        String key = "modmenu.nameTranslation."+namespace;
        Optional<? extends ModContainer> modContainer = ModList.get().getModContainerById(namespace);
        if (modContainer.isPresent()) {
            return modContainer.get().getModInfo().getDisplayName();
        } else if (Language.getInstance().has(key)) {
            return Language.getInstance().getOrDefault(key);
        } else {
            return WordUtils.capitalize(namespace);
        }
    }

    @Override
    public String getModNamespaceForItem(ItemStack stack) {
        String namespace = "minecraft";
        if (Minecraft.getInstance().level != null) {
            String creatorModId = stack.getItem().getCreatorModId(
                    //? if >1.21.1 && <26.4
                    //Minecraft.getInstance().level.registryAccess(),
                    stack);
            if (creatorModId != null)
                namespace = creatorModId;
            //~ if >26 'getItemHolder'->'typeHolder'
            var holderNamespace = stack.getItemHolder().unwrapKey().orElseThrow().asphodel$identifier().getNamespace();
            //? if >1.21.1 {
            /^if (holderNamespace.equals(namespace) && stack.hasNonDefault(DataComponents.ITEM_MODEL)) {
                namespace = stack.get(DataComponents.ITEM_MODEL).getNamespace();
            }
            ^///?}
        }
        return namespace;
    }

    @Override
    public void sendPayloadToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    @Override
	public boolean canSendPayloadToPlayer(ServerPlayer player, CustomPacketPayload payload) {
        return player.connection.hasChannel(payload);
	}

    @Override
	public boolean canSendPayloadToPlayer(ServerPlayer player, CustomPacketPayload.Type<?> payload) {
        return player.connection.hasChannel(payload);
	}

    @Override
    public boolean isDeveloperEnvironment() {
        //? if >1.21.9 {
        /^return !FMLEnvironment.isProduction();
        ^///?} else {
        return !FMLEnvironment.production;
        //?}
    }

    @Override
    public boolean isClientSide() {
        //~ if >1.21.9 'dist'->'getDist()'
        return FMLEnvironment.dist.isClient();
    }
}
*///?}