package cc.cassian.asphodel.mixin;

import cc.cassian.asphodel.util.ItemContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

import java.util.stream.Stream;

@Mixin(Inventory.class)
public abstract class InventoryMixin implements ItemContainer {
	@Override
	public Stream<ItemStack> asphodel$itemCopies() {
		var inventory = (Inventory) (Object) this;
		return
				//? if <1.21.5 {
				/*inventory.items.stream();
				 *///?} else {
				inventory.getNonEquipmentItems().stream();
		//?}
	}
}
