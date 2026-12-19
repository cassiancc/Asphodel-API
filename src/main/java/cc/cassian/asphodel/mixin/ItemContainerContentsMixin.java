package cc.cassian.asphodel.mixin;

import cc.cassian.asphodel.references.Identifiable;
import cc.cassian.asphodel.util.ItemContainer;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.Optional;
import java.util.stream.Stream;

@Mixin(ItemContainerContents.class)
public abstract class ItemContainerContentsMixin implements ItemContainer {
	@Override
	public Stream<ItemStack> asphodel$itemCopies() {
		var containerContents = (ItemContainerContents) (Object) this;
		//? >26.2 {
		return containerContents.itemCopies();
		//?} else if >26 {
		/*return containerContents.allItemsCopyStream();
		 *///?} else {
		/*return containerContents.stream();
		 *///?}
	}
}
