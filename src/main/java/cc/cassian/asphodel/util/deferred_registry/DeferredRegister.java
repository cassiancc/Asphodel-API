package cc.cassian.asphodel.util.deferred_registry;

import cc.cassian.asphodel.util.CommonUtils;
import cc.cassian.asphodel.util.RegistryUtils;
import net.minecraft.core.Registry;
//? if >1.21
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
//? forge {
/*import cc.cassian.asphodel.forge.ForgeUtil;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
*///?}

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class DeferredRegister<T> {
	private final Registry<T> registry;
	private final String modid;
	private final List<Runnable> callbacks = new ArrayList<>();

	public DeferredRegister(Registry<T> registry, String modId) {
		this.registry = registry;
		this.modid = modId;
	}

	public static <A> DeferredRegister<A> create(ResourceKey<Registry<A>> registryKey, String modId) {
		return new DeferredRegister<>((Registry<A>) RegistryUtils.getValue(BuiltInRegistries.REGISTRY, registryKey.asphodel$identifier()), modId);
	}

	private static <A> DeferredRegister<A> create(Registry<A> registry, String modId) {
		return new DeferredRegister<>(registry, modId);
	}

	//? if >1.21 {
	public static DataComponents createDataComponents(ResourceKey<Registry<DataComponentType<?>>> registryResourceKey, String modId) {
		return new DataComponents(registryResourceKey, modId);
	}
	//?}

	public String namespace() {
		return modid;
	}

	public Registry<T> registry() {
		return registry;
	}

	public static Blocks createBlocks(String modId) {
		return new Blocks(modId);
	}

	public <A extends T> DeferredHolder<T, A> register(String name, Supplier<T> o) {
		DeferredHolder<T, A> holder = new DeferredHolder<>(ResourceKey.create(registry.key(), CommonUtils.id(namespace(), name)), (Supplier<A>) o);
		entries.add((DeferredHolder<T, T>) holder);
		return holder;
	}

	public List<DeferredHolder<T, T>> entries = new ArrayList<>();

	public List<DeferredHolder<T, T>> getEntries() {
		return entries;
	}

	public void register() {
		//? forge {
		/*var forgeRegistry = net.minecraftforge.registries.DeferredRegister.create(registry.key(), modid);
		for (DeferredHolder<T, T> entry : entries) {
			entry.setValue(forgeRegistry.register(entry.getId().getPath(), entry));
		}
		var bus = ForgeUtil.getEventBus(modid);
		forgeRegistry.register(bus);
		bus.addListener(EventPriority.NORMAL, true, FMLCommonSetupEvent.class, event->{
			for (Runnable callback : getCallbacks()) {
				callback.run();
			}
		});
		*///?} else {
		for (DeferredHolder<T, T> entry : entries) {
			T register = Registry.register(registry, entry.getId(), entry.get());
			entry.setValue(register);
		}
		for (Runnable callback : getCallbacks()) {
			callback.run();
		}
		//?}
	}

	public List<Runnable> getCallbacks() {
		return callbacks;
	}

	/// Add a callback that will be run after all values are registered.
	public boolean addCallback(Runnable callback) {
		return callbacks.add(callback);
	}

	public static class Items {

		public List<DeferredItem<?>> items = new ArrayList<>();

		public List<DeferredItem<?>> getItems() {
			return items;
		}

		private final DeferredRegister<Item> register;

		public Items(String modId) {
			this.register = DeferredRegister.create(BuiltInRegistries.ITEM, modId);
		}

		public static Items createItems(String modId) {
			return new Items(modId);
		}

		public <I extends Item> DeferredItem<I> register(String name, Supplier<I> o) {
			Identifier id = CommonUtils.id(register.namespace(), name);
			DeferredItem<I> item = new DeferredItem<>(id, register.register(name, (Supplier<Item>) o));
			items.add(item);
			return item;
		}

		public <I extends Item> DeferredItem<I> register(String name, Function<Item.Properties, I> o, Item.Properties properties) {
			Identifier id = CommonUtils.id(register.namespace(), name);
			return register(name, () -> o.apply(properties
					//? if >1.21.2
					.setId(ResourceKey.create(Registries.ITEM, id))
					));
		}

		public void register() {
			register.register();
		}

		public List<DeferredHolder<Item, Item>> getEntries() {
			return register.entries;
		}
	}

	public static class Blocks {

		public List<DeferredBlock<?>> blocks = new ArrayList<>();

		public List<DeferredBlock<?>> getBlocks() {
			return blocks;
		}

		private final DeferredRegister<Block> register;

		public Blocks(String modId) {
			this.register = DeferredRegister.create(BuiltInRegistries.BLOCK, modId);
		}

		public <I extends Block> DeferredBlock<I> register(String name, Supplier<I> o) {
			Identifier id = CommonUtils.id(register.namespace(), name);
			DeferredBlock<I> block = new DeferredBlock<>(id, register.register(name, (Supplier<Block>) o));
			blocks.add(block);
			return block;
		}

		public <I extends Block> DeferredBlock<I> register(String name, Function<BlockBehaviour.Properties, I> o, BlockBehaviour.Properties properties) {
			Identifier id = CommonUtils.id(register.namespace(), name);
			return register(name, () -> o.apply(properties
					//? if >1.21.2
					.setId(ResourceKey.create(Registries.BLOCK, id))
					));
		}

		public <I extends Block> DeferredBlock<I> register(String name, Function<BlockBehaviour.Properties, I> o, Supplier<BlockBehaviour.Properties> properties) {
			Identifier id = CommonUtils.id(register.namespace(), name);
			return register(name, () -> o.apply(properties.get()
					//? if >1.21.2
					.setId(ResourceKey.create(Registries.BLOCK, id))
			));
		}

		public void register() {
			register.register();
		}

		public List<DeferredHolder<Block, Block>> getEntries() {
			return register.entries;
		}
	}

	//? if >1.21 {
	public static class DataComponents {
		private final DeferredRegister<DataComponentType<?>> register;

		public DataComponents(ResourceKey<Registry<DataComponentType<?>>> dataComponentType, String modId) {
			this.register = DeferredRegister.create(BuiltInRegistries.DATA_COMPONENT_TYPE, modId);
		}

		public <A> DeferredHolder<DataComponentType<?>, DataComponentType<A>> registerComponentType(String name, Consumer<DataComponentType.Builder<A>> stuff) {
			DataComponentType.Builder<A> builder = DataComponentType.builder();
			stuff.accept(builder);
			return register.register(name, builder::build);
		}

		public void register() {
			register.register();
		}
	}
	//?}
}
