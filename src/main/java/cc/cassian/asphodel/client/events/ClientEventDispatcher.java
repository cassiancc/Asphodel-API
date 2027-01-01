package cc.cassian.asphodel.client.events;

import cc.cassian.asphodel.client.util.Overlay;
import cc.cassian.asphodel.events.ResourcePackEvent;
import cc.cassian.asphodel.util.CommonEventDispatcher;
import cc.cassian.asphodel.util.NetworkContext;
//? fabric {
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
//?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.player.LocalPlayer;
//? if >26 {
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
//?}
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
//? neoforge && >26 {
/*import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import cc.cassian.asphodel.neoforge.ForgeUtil;
*///?}
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Function;

/// Client event dispatchers are used to dispatch clientside-only events, including tooltips, HUD overlays, resource packs, etc.
@SuppressWarnings("unused")
public class ClientEventDispatcher extends CommonEventDispatcher {

	public ClientEventDispatcher(String namespace) {
		super(namespace);
	}

	public static ClientEventDispatcher create(String namespace) {
		return new ClientEventDispatcher(namespace);
	}

	//? if >26 {
	/// Register a range select item property.
	public void registerRangeSelectItemProperty(Identifier id, MapCodec<? extends RangeSelectItemModelProperty> properties) {
		ItemPropertyEvents.registerRangeSelectItemProperty(namespace, id, properties);
	}

	/// Register an item tint source type.
	public void registerItemTintSourceType(Identifier id, MapCodec<? extends ItemTintSource> properties) {
		ItemPropertyEvents.registerTintSourceType(namespace, id, properties);
	}

	/// Allow interrupting hotbar scrolling to use custom behaviour.
	public void allowHotbarScroll(InputEvents.AllowHotbarScroll event) {
		InputEvents.allowHotbarScroll(namespace, event);
	}
	//?}

	/// Modify the item tooltip.
	public void modifyItemTooltip(Consumer<ItemTooltipEvents.TooltipAccess> tooltip) {
		ItemTooltipEvents.modifyItemTooltip(namespace, tooltip);
	}

	/// Run code when the client ticks
	public void startClientTick(LocalTickEvent.MinecraftProvider runnable) {
		LocalTickEvent.startClientTick(namespace, runnable);
	}

	/// Run code when the level ticks
	public void endClientTick(LocalTickEvent.MinecraftProvider runnable) {
		LocalTickEvent.endClientTick(namespace, runnable);
	}

	/// Registers a mapping of a [TooltipComponent] to a [ClientTooltipComponent].
	/// On Fabric, return `null` if it is not your component.
	/// On NeoForge, the class property is used.
	public void registerClientTooltipComponent(Class<? extends TooltipComponent> tooltipClass, Function<TooltipComponent, @Nullable ClientTooltipComponent> tooltip) {
		ItemTooltipEvents.registerClientTooltipComponent(namespace, tooltipClass, tooltip);
	}

	//? if >26 {
	/// Register a tooltip component that implements [net.minecraft.world.item.component.TooltipProvider] so that it is rendered in the correct location.
	public void registerComponentTooltipProvider(Consumer<ItemTooltipEvents.TooltipPlacements> tooltipPlacements) {
		ItemTooltipEvents.registerComponentTooltipProvider(namespace, tooltipPlacements);
	}
	//?}

	/// Register a key mapping.
	public void registerKeyMapping(KeyMapping mapping) {
		KeyMappingEvents.registerKeyMapping(namespace, mapping);
	}

	//~ if <1.21.8 'KeyMapping.Category'->'String'
	public KeyMapping.Category registerKeyMappingCategory(Identifier category) {
		return KeyMappingEvents.registerKeyMappingCategory(namespace, category);
	}

	/// Typo'd, see [#registerEntityRenderer(net.minecraft.world.entity.EntityType, net.minecraft.client.renderer.entity.EntityRendererProvider)].
	@Deprecated
	public <T extends Entity> void registerEntity(EntityType<? extends T> type, EntityRendererProvider<T> renderer) {
		registerEntityRenderer(type, renderer);
	}

	public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> renderer) {
		RendererEvents.registerEntity(namespace, type, renderer);
	}

	//? if >26 {
	public <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> renderer) {
		RendererEvents.registerBlock(namespace, type, renderer);
	}
	//?} else {
	/*public <T extends BlockEntity> void registerBlockEntityRenderer(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T> renderer) {
		RendererEvents.registerBlock(namespace, type, renderer);
	}
	*///?}

	public <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void registerMenuScreen(final MenuType<? extends M> type, final MenuScreens.ScreenConstructor<M, U> factory) {
		MenuScreenEvents.register(namespace, type, factory);
	}

	public void registerOverlay(Identifier id, Overlay overlay) {
		HudEvents.registerOverlay(namespace, id, overlay);
	}

	public void registerResourcePack(Identifier id, ResourcePackEvent.ActivationType type) {
		registerPack(id, type, PackType.CLIENT_RESOURCES);
	}

	public void registerResourcePack(Identifier id, Component name, ResourcePackEvent.ActivationType type) {
		registerPack(id, name, type, PackType.CLIENT_RESOURCES);
	}

	//? if >26  {
	public <T extends CustomPacketPayload> void registerPayloadHandler(CustomPacketPayload.Type<T> type, ClientPayloadHandler<T> handler) {
		//? fabric{
		ClientPlayNetworking.registerGlobalReceiver(type, (t, context) -> handler.handle(t, new ClientContext(context.player(), context.client())));
		//?} else if neoforge {
		/*ForgeUtil.getEventBus(namespace).addListener(RegisterClientPayloadHandlersEvent.class, event -> {
			event.register(type, (payload, context) -> handler.handle(payload, new ClientContext((LocalPlayer) context.player(), Minecraft.getInstance())));
		});
		*///?}
	}
	//?}

	@FunctionalInterface
	public interface ClientPayloadHandler<T extends CustomPacketPayload> {
		void handle(T payload, ClientContext context);
	}

	public record ClientContext(LocalPlayer player, Minecraft client) implements NetworkContext {
	}

}
