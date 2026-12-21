package cc.cassian.asphodel.util.attachment;

//? fabric
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
//? neoforge
//import net.neoforged.neoforge.attachment.AttachmentType;

import java.util.function.Supplier;

/// A common abstraction over the data attachment system provided in Fabric API and NeoForge. Can be registered with [cc.cassian.asphodel.util.CommonRegistry], and data can be set and retrieved on [net.minecraft.world.entity.Entity] via interface injection.
//? if fabric && minecraft:1.21.1
//@SuppressWarnings("all")
public record CommonAttachment<T>(Identifier id, Supplier<T> defaultValue, AttachmentType<T> type) {
}
