package cc.cassian.asphodel.client.config;

import folk.sisby.kaleido.api.WrappedConfig;
import folk.sisby.kaleido.lib.quiltconfig.api.annotations.Comment;

public class ModConfig extends WrappedConfig {
	@Comment("Which config screen to use. Requires the preferred mod to be installed, otherwise will fall back to vanilla.")
	public PreferredConfigApi preferredConfigScreen = PreferredConfigApi.YET_ANOTHER_CONFIG_LIB;

	public enum PreferredConfigApi {
		YET_ANOTHER_CONFIG_LIB,
		CLOTH_CONFIG,
		//? if >1.21
		VANILLA
	}
}
