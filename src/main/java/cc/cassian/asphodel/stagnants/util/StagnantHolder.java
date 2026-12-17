package cc.cassian.asphodel.stagnants.util;

import cc.cassian.asphodel.references.Identifiable;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;

/// Interface injected on all [net.minecraft.world.item.Item]s and [net.minecraft.world.item.ItemStack]s to be used for modded buckets/bottles.
public interface StagnantHolder {
	default StagnantStack asphodel$getStagnantStack() {
		return switch (this) {
			case ItemStack stack ->
					stack.getItem().asphodel$getStagnantStack();
			case BucketItem bucketItem ->
					//~ if >26 'content'-> 'getContent()'
					new StagnantStack(bucketItem.getContent());
			case Identifiable identifiable when identifiable.asphodel$identifier().equals(Identifier.withDefaultNamespace("milk_bucket")) ->
					new StagnantStack(Stagnants.MILK);
			default ->
					StagnantStack.EMPTY;
		};
	}
}
