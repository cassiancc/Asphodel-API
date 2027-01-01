//? neoforge {
/*package cc.cassian.asphodel.client.neoforge;

import cc.cassian.asphodel.AsphodelAPI;
import cc.cassian.asphodel.Platform;
import cc.cassian.asphodel.client.config.ConfigScreenContext;
import cc.cassian.asphodel.client.config.ConfigUtil;
import cc.cassian.asphodel.client.config.SelectConfigScreen;
import cc.cassian.asphodel.client.events.ClientRegisterEvent;
import cc.cassian.asphodel.compat.ModCompat;
import cc.cassian.asphodel.neoforge.ForgeUtil;
import cc.cassian.asphodel.neoforge.NeoForgeEvents;
import folk.sisby.kaleido.lib.quiltconfig.api.Config;
import folk.sisby.kaleido.lib.quiltconfig.impl.util.ConfigsImpl;
//? if >=26.4
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.registries.Registries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.LoadingModList;
//? if >26
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jspecify.annotations.Nullable;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Optional;

@Mod(dist = Dist.CLIENT, value = AsphodelAPI.MOD_ID)
@EventBusSubscriber(modid = AsphodelAPI.MOD_ID, value = Dist.CLIENT)
public class NeoForgeClientEvents {

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void register(RegisterEvent event) {
		//~ if >=26.4 'Registries.BLOCK'->'ClientRegistries.BLOCK_ENTITY_RENDERER'
		if (event.getRegistryKey().equals(ClientRegistries.BLOCK_ENTITY_RENDERER)) {
			ForgeUtil.getLoadingModList().getMods().forEach(modInfo -> {
				Optional<String> optional = modInfo.getConfig().getConfigElement("asphodel_client");
				if (optional.isPresent()) {
					AsphodelAPI.LOGGER.debug("Asphodel API: Registering client content for : {}", modInfo.getModId());
					try {
						Class<?> clazz = Class.forName(optional.get());
						ClientRegisterEvent integration = ((ClientRegisterEvent) clazz.getConstructor().newInstance());
						integration.onInitializeClient();
						AsphodelAPI.LOGGER.debug("Asphodel API: Registered client content for mod: {}", modInfo.getModId());
					} catch (Exception e) {
						AsphodelAPI.LOGGER.error("Asphodel API: Failed to load client content: {}", optional.get());
						if (Platform.INSTANCE.isDeveloperEnvironment()) {
							AsphodelAPI.LOGGER.error("Error info: ", e);
						}
					}
				}
			});
		}
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void register(FMLClientSetupEvent event) {
		AsphodelAPI.init();

		// mcqoy's look better at the moment
		if (Platform.INSTANCE.isModLoaded("mcqoy")) return;

		ConfigsImpl.getAll().iterator().forEachRemaining(config -> {
			if (config.family().isBlank()) {
				ModList.get().getModContainerById(config.id()).ifPresent(container -> container.registerExtensionPoint(IConfigScreenFactory.class, (container2, s)-> addContainer(config, container).getConfigScreen().create(s)));
			} else{
				ModList.get().getModContainerById(config.family()).ifPresent(container -> {
					if (container.getCustomExtension(IConfigScreenFactory.class).isEmpty()) {
						container.registerExtensionPoint(IConfigScreenFactory.class, (container2, parent)->{
							ArrayList<ConfigScreenContext> list = new ArrayList<>();
							ConfigsImpl.getConfigs(config.family()).forEach(configItem -> {
								list.add(addContainer(configItem, container));
							});
							return new SelectConfigScreen(container.getModId(), getUri(container), list, parent);
						});
					}
				});
			}
		});
	}

	//? if >26 {
	@SubscribeEvent(priority = EventPriority.LOW)
	public static void receiveRecipes(RecipesReceivedEvent event) {
		NeoForgeEvents.map = event.getRecipeMap();
	}
	//?}

	private static @Nullable URI getUri(ModContainer container) {
		return container.getModInfo().getModURL().map(url -> {
			try {
				return url.toURI();
			} catch (URISyntaxException e) {
				return null;
			}
		}).orElse(null);
	}

	private static ConfigScreenContext addContainer(Config config, ModContainer container) {
		String id = container.getModId();
		return ConfigUtil.createContext(id, container.getModInfo().getDisplayName(), getUri(container), config);
	}
}
*///?}