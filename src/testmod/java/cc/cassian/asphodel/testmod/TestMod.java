package cc.cassian.asphodel.testmod;

import cc.cassian.asphodel.AsphodelAPI;
import cc.cassian.asphodel.client.events.ClientEventDispatcher;
import cc.cassian.asphodel.events.CommonRegisterEvent;
import cc.cassian.asphodel.events.EventDispatcher;
import cc.cassian.asphodel.testmod.block.ExampleBlock;
import cc.cassian.asphodel.util.CommonRegistry;
import cc.cassian.asphodel.util.attachment.CommonAttachment;
import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TestMod implements CommonRegisterEvent {
    public static final String MOD_ID = "asphodel_test";
    public static final EventDispatcher EVENTS = new EventDispatcher(MOD_ID);
    public static final CommonRegistry REGISTRY = EVENTS.registry();
    public static final ClientEventDispatcher CLIENT_EVENTS = new ClientEventDispatcher(MOD_ID);

    public static final ExampleBlock EXAMPLE_BLOCK = REGISTRY.registerBlock("example_block", ExampleBlock::new, BlockBehaviour.Properties.of());
    public static final CommonAttachment<Integer> EXAMPLE_ATTACHMENT = REGISTRY.registerDataAttachment("example_attachment",Codec.INT, ByteBufCodecs.INT, ()->0);
    public static final CommonAttachment<Component> TEXT = REGISTRY.registerDataAttachment(
            "text", ComponentSerialization.CODEC, ComponentSerialization.STREAM_CODEC, Component::empty, true);

    @Override
    public void onInitialize() {
        AsphodelAPI.LOGGER.info("Asphodel API testmod initialized");
        EVENTS.modifyDefaultComponents(Items.STONE, defaultComponentAccess -> defaultComponentAccess.builder().set(DataComponents.RARITY, Rarity.EPIC));
    }
}
