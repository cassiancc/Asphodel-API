package cc.cassian.asphodel.util;

public interface GlobalAttachmentAccess {
	//? if (>26 && fabric) || (>=26.3 && neoforge) {
	default CommonGlobalAttachmentHolder asphodel$getGlobalAttachments() {
		return null;
	}
	//?}
}
