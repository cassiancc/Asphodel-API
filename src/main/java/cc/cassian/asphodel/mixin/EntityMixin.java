package cc.cassian.asphodel.mixin;

import cc.cassian.asphodel.references.Identifiable;
import cc.cassian.asphodel.util.attachment.CommonAttachment;
import cc.cassian.asphodel.util.attachment.CommonAttachmentHolder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

@Mixin(Entity.class)
public abstract class EntityMixin implements Identifiable, CommonAttachmentHolder {

	@Shadow
	public abstract EntityType<?> getType();

	//? if fabric && minecraft:1.21.1
	//@SuppressWarnings("all")
	@Override
	public @Nullable <T> T asphodel$getData(CommonAttachment<T> attachment) {
		//? fabric {
		var target = (AttachmentTarget) this;
		return target.getAttached(attachment.type());
		//?} else if neoforge {
		/*var entity = (Entity) (Object) this;
		return entity.getExistingDataOrNull(attachment.type());
		*///?}
	}

	//? if fabric && minecraft:1.21.1
	//@SuppressWarnings("all")
	@Override
	public @Nullable <T> T asphodel$setData(CommonAttachment<T> attachment, T data) {
		//? fabric {
		var target = (AttachmentTarget) this;
		return target.setAttached(attachment.type(), data);
		//?} else if neoforge {
		/*var entity = (Entity) (Object) this;
		return entity.setData(attachment.type(), data);
		*///?}
	}

	//? if fabric && minecraft:1.21.1
	//@SuppressWarnings("all")
	@Override
	public @Nullable <T> T asphodel$removeData(CommonAttachment<T> attachment) {
		//? fabric {
		var target = (AttachmentTarget) this;
		return target.removeAttached(attachment.type());
		//?} else if neoforge {
		/*var entity = (Entity) (Object) this;
		return entity.removeData(attachment.type());
		*///?}
	}

	@Override
	public Identifier asphodel$identifier() {
		return getType().asphodel$identifier();
	}

	@Override
	public ResourceKey<?> asphodel$key() {
		return getType().asphodel$key();
	}
}
