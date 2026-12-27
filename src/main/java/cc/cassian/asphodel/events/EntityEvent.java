package cc.cassian.asphodel.events;

//? fabric {
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
//?}
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
//? neoforge {
/*import cc.cassian.asphodel.neoforge.ForgeUtil;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
*///?}

public class EntityEvent {
	static void registerAttributeSupplier(String modId, EntityType<? extends LivingEntity> type, AttributeSupplier container) {
		//? fabric {
		FabricDefaultAttributeRegistry.register(type, container);
		//?} else {
		/*ForgeUtil.getEventBus(modId).addListener(EntityAttributeCreationEvent.class, event-> event.put(type, container));
		*///?}
	}
}
