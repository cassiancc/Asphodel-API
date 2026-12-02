//? neoforge {
/*package cc.cassian.asphodel.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;

public class ForgeUtil {
	/// Returns the mod event bus.
	public static IEventBus getEventBus(String modId) {
		return ModList.get().getModContainerById(modId).orElseThrow().getEventBus();
	}

	/// Returns the Forge event bus.
	public static IEventBus getForgeEventBus() {
		return NeoForge.EVENT_BUS;
	}
}
*///?}