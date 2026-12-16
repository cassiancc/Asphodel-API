package cc.cassian.asphodel.stagnants.util;

import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;

/// Interface injected on all [net.minecraft.world.item.Item]s and [net.minecraft.world.item.ItemStack]s to be used for modded buckets/bottles.
public interface StagnantHolder {
	default StagnantStack asphodel$getStagnantStack() {
		if (this instanceof ItemStack stack) {
			return stack.getItem().asphodel$getStagnantStack();
		}
		if (this instanceof BucketItem bucketItem) {
			//~ if >26 'content'-> 'getContent()'
			return new StagnantStack(bucketItem.getContent());
		}
		return StagnantStack.EMPTY;
	}
}
