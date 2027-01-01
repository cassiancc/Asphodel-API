package cc.cassian.asphodel.events;

import cc.cassian.asphodel.util.CommonEventDispatcher;
import cc.cassian.asphodel.util.CommonRegistry;
import cc.cassian.asphodel.util.RegistryUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;

import java.util.Collection;
import java.util.function.Consumer;
import java.util.function.Predicate;

/// Event dispatchers are used to dispatch events that can exist on the server side, including creative tabs, recipe sync, default components, datapacks, etc.
public class EventDispatcher extends CommonEventDispatcher {

	public EventDispatcher(String namespace) {
		super(namespace);
	}

	public static EventDispatcher create(String namespace) {
		return new EventDispatcher(namespace);
	}

	public void modifyCreativeTabs(ResourceKey<CreativeModeTab> tab, Consumer<CreativeTabEvent.CreativeTabPlacements> tabPlacements) {
		CreativeTabEvent.modifyEntries(this.namespace, tab, tabPlacements);
	}

	public void registerAttributeSupplier(EntityType<? extends LivingEntity> type, AttributeSupplier container) {
		EntityEvent.registerAttributeSupplier(this.namespace, type, container);
	}

	public void syncRecipes(Iterable<RecipeSerializer<?>> serializers, Iterable<RecipeType<?>> types) {
		RecipeSyncEvent.syncRecipes(this.namespace, serializers, types);
	}

	public void modifyDefaultComponents(Predicate<Item> item, Consumer<DefaultComponentEvent.DefaultComponentAccess> access) {
		DefaultComponentEvent.modify(this.namespace, item, access);
	}

	public void modifyDefaultComponents(Collection<Item> items, Consumer<DefaultComponentEvent.DefaultComponentAccess> access) {
		DefaultComponentEvent.modify(this.namespace, items::contains, access);
	}

	public void modifyDefaultComponents(ItemLike item, Consumer<DefaultComponentEvent.DefaultComponentAccess> access) {
		DefaultComponentEvent.modify(this.namespace, i-> item.asItem().equals(i), access);
	}

	public void registerDataPack(Identifier id, ResourcePackEvent.ActivationType type) {
		registerPack(id, type, PackType.SERVER_DATA);
	}

	public void registerDataPack(Identifier id, Component name, ResourcePackEvent.ActivationType type) {
		registerPack(id, name, type, PackType.SERVER_DATA);
	}

	public CommonNetworkManager registerPayloads() {
		return new CommonNetworkManager(namespace);
	}

	public CommonRegistry registry() {
		return RegistryUtils.registrar(this.namespace);
	}
}
