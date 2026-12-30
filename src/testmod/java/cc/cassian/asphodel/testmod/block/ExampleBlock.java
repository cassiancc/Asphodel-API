package cc.cassian.asphodel.testmod.block;

import cc.cassian.asphodel.AsphodelAPI;
import cc.cassian.asphodel.testmod.TestMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class ExampleBlock extends Block {
	public ExampleBlock(Properties properties) {
		super(properties);
	}

	//? if >=26.3
	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		var attachment = level.asphodel$getGlobalAttachments().asphodel$setData(TestMod.EXAMPLE_ATTACHMENT, level.asphodel$getGlobalAttachments().asphodel$getDataOrDefault(TestMod.EXAMPLE_ATTACHMENT)+1);
		AsphodelAPI.LOGGER.info(String.valueOf(attachment));
		return super.useWithoutItem(state, level, pos, player, hitResult);
	}
}
