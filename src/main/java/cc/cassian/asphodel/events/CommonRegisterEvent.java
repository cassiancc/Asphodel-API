package cc.cassian.asphodel.events;

/**
 * Fired in Fabric's <code>ModInitializer</code> and NeoForge's <code>RegisterEvent</code> to allow Fabric-style static initialization in common code. On OldForge, you'll need to use deferred registers.
 */
public interface CommonRegisterEvent {
	String ENTRYPOINT_ID = "asphodel_common";

	void onInitialize();
}
