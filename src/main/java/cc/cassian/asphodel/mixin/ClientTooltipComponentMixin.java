package cc.cassian.asphodel.mixin;

import cc.cassian.asphodel.client.events.ItemTooltipEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import java.util.function.Function;

@Mixin(ClientTooltipComponent.class)
interface ClientTooltipComponentMixin {
	//? if minecraft:1.21.1 && fabric {
	/*@Inject(
			method = "create(Lnet/minecraft/world/inventory/tooltip/TooltipComponent;)Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipComponent;",
			at = @At(value = "INVOKE", target = "Ljava/lang/IllegalArgumentException;<init>(Ljava/lang/String;)V"),
			cancellable = true
	)
	private static void convertCustomTooltipComponent(TooltipComponent data, CallbackInfoReturnable<ClientTooltipComponent> cir) {
		if (!ItemTooltipEvents.TOOLTIP_COMPONENTS.isEmpty()) {
			for (Function<TooltipComponent, ClientTooltipComponent> tooltipComponent : ItemTooltipEvents.TOOLTIP_COMPONENTS) {
				var component = tooltipComponent.apply(data);
				if (component != null) {
					cir.setReturnValue(component);
				}
			}
		}
	}
	*///?}
}