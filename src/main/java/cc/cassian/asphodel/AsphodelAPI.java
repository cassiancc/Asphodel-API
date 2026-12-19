package cc.cassian.asphodel;

import cc.cassian.asphodel.client.config.ModConfig;
import cc.cassian.asphodel.util.CommonUtils;
import folk.sisby.kaleido.api.WrappedConfig;
import net.minecraft.resources.Identifier;
import cc.cassian.asphodel.util.CommonEventDispatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AsphodelAPI {
	public static final String MOD_ID = "asphodel_api";
	public static final Logger LOGGER = LoggerFactory.getLogger("Asphodel API");
	public static final CommonEventDispatcher EVENTS = new CommonEventDispatcher(MOD_ID);
	public static final ModConfig CONFIG = EVENTS.createConfig(ModConfig.class);

	public static void init() {

	}

	public static Identifier id(String path) {
		return CommonUtils.id(MOD_ID, path);
	}
}
