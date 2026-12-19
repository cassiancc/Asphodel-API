package cc.cassian.asphodel.mixin;

import cc.cassian.asphodel.util.ItemContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import org.spongepowered.asm.mixin.Mixin;

import java.util.stream.Stream;

@Mixin(BundleContents.class)
public abstract class BundleContentsMixin implements ItemContainer {
	@Override
	public Stream<ItemStack> asphodel$itemCopies() {
		var bundleContents = (BundleContents) (Object) this;
		//~ if >26.2 'itemCopyStream'->'itemCopies'
		return bundleContents.itemCopies();
	}
}
