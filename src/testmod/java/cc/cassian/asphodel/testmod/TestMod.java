//? fabric {
package cc.cassian.asphodel.testmod;

import cc.cassian.asphodel.AsphodelAPI;
import net.fabricmc.api.ModInitializer;

public final class TestMod implements ModInitializer {
    @Override
    public void onInitialize() {
        AsphodelAPI.LOGGER.info("Asphodel API testmod initialized");
    }
}
//?}
