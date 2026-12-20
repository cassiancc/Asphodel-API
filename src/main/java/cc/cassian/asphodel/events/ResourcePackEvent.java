package cc.cassian.asphodel.events;

//? fabric && >1.21.9 {

import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
//?} else if fabric {
/*import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
*///?} else if neoforge {
/*import cc.cassian.asphodel.neoforge.ForgeUtil;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.event.AddPackFindersEvent;
*///?}
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;


public class ResourcePackEvent {
	public static void register(String namespace, Identifier id, ActivationType type, PackType dist) {
		register(namespace, id, Component.literal(id.getNamespace() + '/' + id.getPath()), type, dist);
	}

	public static void register(String namespace, Identifier id, Component name, ActivationType type, PackType dist) {
		//? fabric && >1.21.9 {
		ResourceLoader.registerBuiltinPack(id, FabricLoader.getInstance().getModContainer(namespace).orElseThrow(), name, convert(type));
		//?} else if fabric {
		/*ResourceManagerHelper.registerBuiltinResourcePack(id, FabricLoader.getInstance().getModContainer(namespace).orElseThrow(), name, convert(type));
		*///?} else if neoforge {
		/*ForgeUtil.getEventBus(namespace).addListener(EventPriority.NORMAL, false, AddPackFindersEvent.class, event->{
			event.addPackFinders(id.withPrefix("resourcepacks/"), dist, name, PackSource.BUILT_IN, convert(type), Pack.Position.TOP);
		});
		*///?}
	}

	//? fabric && >1.21.9 {
	private static PackActivationType convert(ActivationType type) {
		return switch (type) {
			case NORMAL -> PackActivationType.NORMAL;
			case DEFAULT_ENABLED -> PackActivationType.DEFAULT_ENABLED;
			case ALWAYS_ENABLED -> PackActivationType.ALWAYS_ENABLED;
		};
	}
	//?} else if fabric {
	/*private static ResourcePackActivationType convert(ActivationType type) {
		return switch (type) {
			case NORMAL -> ResourcePackActivationType.NORMAL;
			case DEFAULT_ENABLED -> ResourcePackActivationType.DEFAULT_ENABLED;
			case ALWAYS_ENABLED -> ResourcePackActivationType.ALWAYS_ENABLED;
		};
	}
	*///?} else if neoforge {
	/*private static boolean convert(ActivationType type) {
		return type.isEnabledByDefault();
	}
	*///?}

	public enum ActivationType {
		/**
		 * Normal activation. The user has full control over the activation of the resource pack.
		 */
		NORMAL,
		/**
		 * Enabled by default. The user has still full control over the activation of the resource pack.
		 * Not possible on NeoForge - where it will default to ALWAYS_ENABLED.
		 */
		DEFAULT_ENABLED,
		/**
		 * Always enabled. The user cannot disable the resource pack.
		 */
		ALWAYS_ENABLED;

		/**
		 * Returns whether this resource pack will be enabled by default or not.
		 *
		 * @return {@code true} if enabled by default, else {@code false}
		 */
		public boolean isEnabledByDefault() {
			return this == DEFAULT_ENABLED || this == ALWAYS_ENABLED;
		}
	}
}
