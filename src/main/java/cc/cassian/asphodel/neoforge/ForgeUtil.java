//? neoforge {
/*package cc.cassian.asphodel.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.LoadingModList;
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

	/// Returns the Forge event bus.
	public static LoadingModList getLoadingModList() {
		//? if >=26.4 {
		/^return FMLLoader.getCurrent().getLoadingModList();
		^///?} else {
		return LoadingModList.get();
		//?}
	}
}
*///?}