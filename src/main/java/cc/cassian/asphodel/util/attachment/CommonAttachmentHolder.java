package cc.cassian.asphodel.util.attachment;

import org.jspecify.annotations.Nullable;

import java.util.Optional;

public interface CommonAttachmentHolder {
	@Nullable
	default <T> T asphodel$getData(CommonAttachment<T> attachment) {
		return null;
	}

	@Nullable
	default <T> T asphodel$setData(CommonAttachment<T> attachment, T data) {
		return null;
	}

	@Nullable
	default <T> T asphodel$removeData(CommonAttachment<T> attachment) {
		return null;
	}

	default <T> Optional<T> asphodel$getOptionalData(CommonAttachment<T> attachment) {
		return Optional.ofNullable(this.asphodel$getData(attachment));
	}

	default <T> T asphodel$getDataOrDefault(CommonAttachment<T> attachment) {
		T data = asphodel$getData(attachment);
		return data != null ? data : attachment.defaultValue().get();
	}

	default <T> boolean asphodel$hasData(CommonAttachment<T> attachment) {
		T data = asphodel$getData(attachment);
		return data != null;
	}
}
