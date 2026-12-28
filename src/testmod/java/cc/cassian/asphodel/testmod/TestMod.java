package cc.cassian.asphodel.testmod;

import cc.cassian.asphodel.AsphodelAPI;
import cc.cassian.asphodel.client.events.ClientEventDispatcher;
import cc.cassian.asphodel.events.CommonRegisterEvent;
import cc.cassian.asphodel.events.EventDispatcher;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;

public final class TestMod implements CommonRegisterEvent {
    public static final String MOD_ID = "asphodel_test";
    public static final EventDispatcher EVENTS = new EventDispatcher(MOD_ID);
    public static final ClientEventDispatcher CLIENT_EVENTS = new ClientEventDispatcher(MOD_ID);

    @Override
    public void onInitialize() {
        AsphodelAPI.LOGGER.info("Asphodel API testmod initialized");
        EVENTS.modifyDefaultComponents(Items.STONE, defaultComponentAccess -> defaultComponentAccess.builder().set(DataComponents.RARITY, Rarity.EPIC));
    }
}
