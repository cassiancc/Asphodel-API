package cc.cassian.asphodel.util;

//? neoforge
//import cc.cassian.asphodel.neoforge.ForgeUtil;
import com.mojang.serialization.MapCodec;
//? fabric {
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
//?}
import cc.cassian.asphodel.events.CreativeTabEvent;
//? fabric && >26 {
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityDataRegistry;
//?}
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
//? if >1.21 {
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
//?}
//~ if >=26.2 'cc.cassian.asphodel.references'->'net.minecraft.references' {
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.references.BlockItemId;
//~}
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public interface CommonRegistry {

	String namespace();

	default Identifier id(String name) {
		return CommonUtils.id(namespace(), name);
	}

	default BlockItemId blockItemId(String name) {
		return new BlockItemId(CommonUtils.blockKey(namespace(), name), CommonUtils.itemKey(namespace(), name));
	}

	//? fabric && >1.21.2 {
	default <T extends BlockEntity> BlockEntityType<T> registerBlockEntity(String name, FabricBlockEntityTypeBuilder.Factory<T> value, Block... block) {
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id(name), FabricBlockEntityTypeBuilder.create(value, block).build());
	}
	//?} else if neoforge && >1.21.2 {
	/*default <T extends BlockEntity> BlockEntityType<T> registerBlockEntity(String name, BlockEntityType.BlockEntitySupplier<T> value, Block... block) {
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id(name), new BlockEntityType<>(value, block));
	}
	*///?} else {
	/*default <T extends BlockEntity> BlockEntityType<T> registerBlockEntity(String name, BlockEntityType.BlockEntitySupplier<T> value, Block... block) {
		return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, CommonUtils.id(namespace(), name), BlockEntityType.Builder.of(value, block).build(null));
	}
	*///?}
	
	default <R, T extends R> T register(String name, T object, Registry<R> reg) {
		Registry.register(reg, id(name), object);
		return object;
	}

	default <R, T extends R> T register(ResourceKey<R> name, T object, Registry<R> reg) {
		Registry.register(reg, name.asphodel$identifier(), object);
		return object;
	}

	//? if >1.21 {
	default <T> DataComponentType<T> registerComponentType(String name, UnaryOperator<DataComponentType.Builder<T>> builderOperator) {
		return register(name, builderOperator.apply(DataComponentType.builder()).build(), BuiltInRegistries.DATA_COMPONENT_TYPE);
	}
	//?}

	default <B extends Item> B registerItem(String name, B item) {
		return register(name, item, BuiltInRegistries.ITEM);
	}

	default <B extends Block> B registerBlock(String name, B block) {
		return register(name, block, BuiltInRegistries.BLOCK);
	}

	/**
	 * Registers a block and its block item.
	 */
	@Deprecated
	default ItemLikeEntry<Block> registerBlockItemEntry(String name, Function<BlockBehaviour.Properties, Block> blockFactory, BlockBehaviour.Properties properties) {
		Identifier id = id(name);
		return new ItemLikeEntry<>(id, registerBlockItem(name, blockFactory, properties));
	}

	/**
	 * Registers a block and its block item.
	 */
	default Block registerBlockItem(String name, Function<BlockBehaviour.Properties, Block> blockFactory, BlockBehaviour.Properties properties) {
		// Create a resource key for the block
		Identifier id = id(name);
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id);
		// Create the block instance
		Block block = blockFactory.apply(properties
				//? if >1.21.2
				.setId(blockKey)
		);

		// Items need to be registered with a different type of resource key, but the ID can be the same.
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id);

		BlockItem blockItem = new BlockItem(block, new Item.Properties()
				//? if >1.21.2
				.setId(itemKey).useBlockDescriptionPrefix()
		);
		Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);

		return Registry.register(BuiltInRegistries.BLOCK, id, block);
	}

	@Deprecated
	default <B extends Block> ItemLikeEntry<B> registerBlockEntry(String name, B block) {
		return new ItemLikeEntry<>(id(name), register(name, block, BuiltInRegistries.BLOCK));
	}

	default <B extends Block> B registerBlock(String name, Function<BlockBehaviour.Properties, B> blockFactory, BlockBehaviour.Properties properties) {
		return register(name,  blockFactory.apply(properties
				//? if >1.21.2
				.setId(ResourceKey.create(Registries.BLOCK, id(name)))
				), BuiltInRegistries.BLOCK);
	}

	@Deprecated
	default <B extends Block> ItemLikeEntry<B> registerBlockEntry(String name, Function<BlockBehaviour.Properties, B> blockFactory, BlockBehaviour.Properties properties) {
		return new ItemLikeEntry<>(id(name), registerBlock(name, blockFactory, properties));
	}

	default Block registerStair(final String id, final Block base) {
		return registerStair(blockItemId(id), base);
	}

	default Block registerStair(final BlockItemId id, final Block base) {
		//~ if >1.21 '.copy'->'.ofFullCopy'
		return registerBlock(id, p -> new StairBlock(base.defaultBlockState(), p), BlockBehaviour.Properties.ofFullCopy(base)
				//? if >26.2
				.isViewBlocking(CommonUtils.NEAR_PLANE_INTERSECTS_OUTLINE)
		);
	}

	default Block registerSlab(final String id, final Block base) {
		return registerSlab(blockItemId(id), base);
	}

	default Block registerSlab(final BlockItemId id, final Block base) {
		//~ if >1.21 '.copy'->'.ofLegacyCopy'
		return registerBlock(id, SlabBlock::new, BlockBehaviour.Properties.ofLegacyCopy(base)
				//? if >26.2
				.isViewBlocking(CommonUtils.NEAR_PLANE_INTERSECTS_OUTLINE)
		);
	}

	default Block registerWall(final String id, final Block base) {
		return registerWall(blockItemId(id), base);
	}

	default Block registerWall(final BlockItemId id, final Block base) {
		//~ if >1.21 '.copy'->'.ofLegacyCopy'
		return registerBlock(id, WallBlock::new, BlockBehaviour.Properties.ofLegacyCopy(base).forceSolidOn());
	}

	default Block registerBlock(final BlockItemId id, final Function<BlockBehaviour.Properties, Block> factory, final BlockBehaviour.Properties properties) {
		return register(id.block(),  factory.apply(properties
				//? if >1.21.2
				.setId(id.block())
		), BuiltInRegistries.BLOCK);
	}

	default Block registerBlock(final BlockItemId id, final BlockBehaviour.Properties properties) {
		return registerBlock(id, Block::new, properties);
	}

	@Deprecated
	default <B extends Item> ItemLikeEntry<B> registerItemEntry(String name, Function<Item.Properties, B> itemFactory, Item.Properties properties) {
		return new ItemLikeEntry<>(id(name), registerItem(name, itemFactory, properties));
	}

	default <B extends Item> B registerItem(String name, Function<Item.Properties, B> itemFactory, Item.Properties properties) {
		B item = itemFactory.apply(properties
				//? if >1.21.2
				.setId(ResourceKey.create(Registries.ITEM, id(name)))
		);
		return register(name, item, BuiltInRegistries.ITEM);
	}

	@Deprecated
	default <B extends Item> ItemLikeEntry<B> registerItemEntry(String name, B item) {
		return new ItemLikeEntry<>(id(name), register(name, item, BuiltInRegistries.ITEM));
	}

	default <T extends EntityType<?>> T registerEntity(String name, T entity) {
		return register(name, entity, BuiltInRegistries.ENTITY_TYPE);
	}

	default SoundEvent registerSoundEvent(String name, SoundEvent soundEvent) {
		return register(name, soundEvent, BuiltInRegistries.SOUND_EVENT);
	}

	default SoundEvent registerSoundEvent(String name) {
		return registerSoundEvent(name, SoundEvent.createVariableRangeEvent(id(name)));
	}

	default Holder<MobEffect> registerMobEffect(String name, MobEffect effect) {
		return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, id(name), effect);
	}

	default <B extends RecipeSerializer<?>> B registerRecipeSerializer(String name, B serializer) {
		return register(name, serializer, BuiltInRegistries.RECIPE_SERIALIZER);
	}

	//? if >1.21 {
	default <B extends Recipe<?>> RecipeSerializer<B> registerRecipeSerializer(String name, MapCodec<B> codec, StreamCodec<RegistryFriendlyByteBuf, B> streamCodec) {
		//? if >26 {
		RecipeSerializer<B> recipeSerializer = new RecipeSerializer<>(codec, streamCodec);
		//?} else {
		/*RecipeSerializer<B> recipeSerializer = new RecipeSerializer<>() {
			@Override
			public MapCodec<B> codec() {
				return codec;
			}

			@Override
			public StreamCodec<RegistryFriendlyByteBuf, B> streamCodec() {
				return streamCodec;
			}
		};
		*///?}
		return register(name, recipeSerializer, BuiltInRegistries.RECIPE_SERIALIZER);
	}
	//?}

	default CreativeModeTab registerCreativeTab(String name, Supplier<ItemStack> icon, Component title, CreativeModeTab.DisplayItemsGenerator displayItemsGenerator) {
		return register(name, CreativeTabEvent.builder().icon(icon).title(title).displayItems(displayItemsGenerator).build(), BuiltInRegistries.CREATIVE_MODE_TAB);
	}

	default CreativeModeTab registerCreativeTab(String name, Supplier<ItemStack> icon, Component title) {
		return register(name, CreativeTabEvent.builder().icon(icon).title(title).build(), BuiltInRegistries.CREATIVE_MODE_TAB);
	}

	default <T> EntityDataSerializer<T> registerEntityDataSerializer(String name, EntityDataSerializer<T> serializer) {
		//? fabric&& >26 {
		FabricEntityDataRegistry.register(id(name), serializer);
		return serializer;
		//?} else if fabric{
		/*EntityDataSerializers.registerSerializer(serializer);
		return serializer;
		*///?} else if neoforge
		//return register(name, serializer, NeoForgeRegistries.ENTITY_DATA_SERIALIZERS);
	}

	default <T extends Recipe<?>> RecipeType<T> registerRecipeType(final String name) {
		return Registry.register(BuiltInRegistries.RECIPE_TYPE, id(name), new RecipeType<T>() {
			public String toString() {
				return namespace() + ":" + name;
			}
		});
	}
}