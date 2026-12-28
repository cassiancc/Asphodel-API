package cc.cassian.asphodel.util.attachment;

//? fabric
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.ApiStatus;
//? neoforge
//import net.neoforged.neoforge.attachment.AttachmentType;

import java.util.function.BiPredicate;
import java.util.function.Supplier;

/// A common abstraction over the data attachment system provided in Fabric API and NeoForge. Can be registered with [cc.cassian.asphodel.util.CommonRegistry], and data can be set and retrieved on [net.minecraft.world.entity.Entity] via interface injection.
//? if fabric && minecraft:1.21.1
//@SuppressWarnings("all")
public record CommonAttachment<T>(Identifier id, Supplier<T> defaultValue, AttachmentType<T> type) {

	/**
	 * A predicate that determines, for a specific attachment type, whether the data should be synchronized with a
	 * player's client, given the player's {@link ServerPlayer} and the {@linkplain CommonAttachmentHolder} the data is linked to.
	 *
	 * <p>The class extends {@link BiPredicate} to allow for custom predicates, outside the ones provided by methods.</p>
	 */
	@ApiStatus.NonExtendable
	@FunctionalInterface
	public interface CommonPredicate extends BiPredicate<CommonAttachmentHolder, ServerPlayer> {
		/**
		 * @return a predicate that syncs an attachment with all clients
		 */
		static CommonPredicate all() {
			return (holder, player) -> true;
		}

		/**
		 * @return a predicate that syncs an attachment only with the target it is attached to, when that is a player. If the
		 * target isn't a player, the attachment will be synced with no clients.
		 */
		static CommonPredicate targetOnly() {
			return (holder, player) -> holder == player;
		}

		/**
		 * @return a predicate that syncs an attachment with every client except the target it is attached to, when that is a player.
		 * When the target isn't a player, the attachment will be synced with all clients.
		 */
		static CommonPredicate allButTarget() {
			return (holder, player) -> holder != player;
		}
	}

}
