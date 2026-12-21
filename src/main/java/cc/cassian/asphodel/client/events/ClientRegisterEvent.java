package cc.cassian.asphodel.client.events;

/**
 * Fired in Fabric's <code>ClientModInitializer</code> and (Neo)Forge's <code>RegisterEvent</code> to allow Fabric-style static initialization in client code.
 */
public interface ClientRegisterEvent {
	String ENTRYPOINT_ID = "asphodel_client";
	void onInitializeClient();
}
