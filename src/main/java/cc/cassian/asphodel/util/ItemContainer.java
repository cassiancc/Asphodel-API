package cc.cassian.asphodel.util;

import net.minecraft.world.item.ItemStack;

import java.util.stream.Stream;

public interface ItemContainer {
	/**
	 * Provides a streamed list of all items in this inventory.
	 */
	default Stream<ItemStack> asphodel$itemCopies() {
		return Stream.empty();
	}
}
