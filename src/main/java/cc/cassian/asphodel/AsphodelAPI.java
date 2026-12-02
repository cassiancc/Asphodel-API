package cc.cassian.asphodel;

import cc.cassian.asphodel.client.config.ModConfig;
import folk.sisby.kaleido.api.WrappedConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AsphodelAPI {
	public static final String MOD_ID = "asphodel_api";
	public static final Logger LOGGER = LoggerFactory.getLogger("Asphodel API");
	public static final ModConfig CONFIG = ModConfig.createToml(Platform.INSTANCE.configPath(), "", MOD_ID, ModConfig.class);

	public static void init() {

	}
}
