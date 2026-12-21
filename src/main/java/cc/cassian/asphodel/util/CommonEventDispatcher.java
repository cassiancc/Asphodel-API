package cc.cassian.asphodel.util;

import cc.cassian.asphodel.Platform;
import cc.cassian.asphodel.events.ResourcePackEvent;
import folk.sisby.kaleido.api.KaleidoConfig;
import folk.sisby.kaleido.api.WrappedConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;

import static folk.sisby.kaleido.api.WrappedConfig.create;

/// Common event dispatchers are used to dispatch events that can exist on either side, including built-in packs, configs, etc.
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

	public void registerPack(Identifier id, ResourcePackEvent.ActivationType type) {
		ResourcePackEvent.register(namespace, id, type, PackType.CLIENT_RESOURCES);
		ResourcePackEvent.register(namespace, id, type, PackType.SERVER_DATA);
	}

	public void registerPack(Identifier id, Component name, ResourcePackEvent.ActivationType type) {
		ResourcePackEvent.register(namespace, id, name, type, PackType.CLIENT_RESOURCES);
		ResourcePackEvent.register(namespace, id, name, type, PackType.SERVER_DATA);
	}

	public void registerPack(Identifier id, ResourcePackEvent.ActivationType type, PackType dist) {
		ResourcePackEvent.register(namespace, id, type, dist);
	}

	public void registerPack(Identifier id, Component name, ResourcePackEvent.ActivationType type, PackType dist) {
		ResourcePackEvent.register(namespace, id, name, type, dist);
	}
}
