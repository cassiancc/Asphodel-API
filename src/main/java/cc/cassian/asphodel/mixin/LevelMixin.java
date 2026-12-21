package cc.cassian.asphodel.mixin;

import cc.cassian.asphodel.util.ItemContainer;
import cc.cassian.asphodel.util.SyncedRecipeAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

import java.util.stream.Stream;

@Mixin(Level.class)
public abstract class LevelMixin implements SyncedRecipeAccess {

}
