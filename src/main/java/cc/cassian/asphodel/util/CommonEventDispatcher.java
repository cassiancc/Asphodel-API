package cc.cassian.asphodel.util;

import cc.cassian.asphodel.Platform;
import folk.sisby.kaleido.api.KaleidoConfig;
import folk.sisby.kaleido.api.WrappedConfig;

import static folk.sisby.kaleido.api.WrappedConfig.create;

public class CommonEventDispatcher {
	protected final String namespace;

	public CommonEventDispatcher(String namespace) {
		this.namespace = namespace;
	}

	public <T extends WrappedConfig> T createConfig(String familyId, String id, Class<T> configCreatorClass) {
		return create(KaleidoConfig.tomlEnvironment(Platform.INSTANCE.configPath()), familyId, id, configCreatorClass);
	}

	public <T extends WrappedConfig> T createConfig(String id, Class<T> configCreatorClass) {
		return createConfig("", id, configCreatorClass);
	}

	public <T extends WrappedConfig> T createConfig(Class<T> configCreatorClass) {
		return createConfig(namespace, configCreatorClass);
	}
}
