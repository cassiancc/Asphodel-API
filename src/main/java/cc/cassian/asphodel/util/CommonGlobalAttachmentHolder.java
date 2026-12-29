package cc.cassian.asphodel.util;

import cc.cassian.asphodel.util.attachment.CommonAttachment;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class CommonGlobalAttachmentHolder {
	private final Level level;

	public CommonGlobalAttachmentHolder(Level level) {
		this.level = level;
	}

	//? if (>26 && fabric) || (>=26.3 && neoforge) {

	@Nullable
	public <T> T asphodel$getData(CommonAttachment<T> attachment) {
		//? fabric
		return level.globalAttachments().getAttached(attachment.type());
		//? neoforge
		//return level.getSessionData().getData(attachment.type());
	}

	@Nullable
	public <T> T asphodel$setData(CommonAttachment<T> attachment, T data) {
		//? fabric
		return level.globalAttachments().setAttached(attachment.type(), data);
		//? neoforge
		//return level.getSessionData().setData(attachment.type(), data);
	}

	@Nullable
	public <T> T asphodel$removeData(CommonAttachment<T> attachment) {
		//? fabric
		return level.globalAttachments().removeAttached(attachment.type());
		//? neoforge
		//return level.getSessionData().removeData(attachment.type());
	}

	public <T> Optional<T> asphodel$getOptionalData(CommonAttachment<T> attachment) {
		return Optional.ofNullable(this.asphodel$getData(attachment));
	}

	public <T> T asphodel$getDataOrDefault(CommonAttachment<T> attachment) {
		T data = asphodel$getData(attachment);
		return data != null ? data : attachment.defaultValue().get();
	}

	public <T> boolean asphodel$hasData(CommonAttachment<T> attachment) {
		T data = asphodel$getData(attachment);
		return data != null;
	}
	//?}
}
