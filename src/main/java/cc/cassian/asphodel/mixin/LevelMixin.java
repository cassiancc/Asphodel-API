package cc.cassian.asphodel.mixin;

import cc.cassian.asphodel.util.CommonGlobalAttachmentHolder;
import cc.cassian.asphodel.util.GlobalAttachmentAccess;
import cc.cassian.asphodel.util.SyncedRecipeAccess;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Level.class)
public abstract class LevelMixin implements SyncedRecipeAccess, GlobalAttachmentAccess {
	//? if (>26 && fabric) || (>=26.3 && neoforge) {
	@Override
	public CommonGlobalAttachmentHolder asphodel$getGlobalAttachments() {
		return new CommonGlobalAttachmentHolder((Level)(Object)this);
	}
	//?}
}
