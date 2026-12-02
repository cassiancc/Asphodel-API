package cc.cassian.asphodel.mixin;

import cc.cassian.asphodel.client.config.AbstractConfigScreen;
import cc.cassian.asphodel.client.util.HudUtils;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractWidget.class)
public abstract class AbstractWidgetMixin {

	@Shadow
	public abstract void setFocused(boolean focused);

	@SuppressWarnings("all")
	@Inject(method = "onRelease", at = @At(value = "HEAD"))
	private void mixin(
			//? if <26
			//double d, double e
			//? if >26
			net.minecraft.client.input.MouseButtonEvent event
			, CallbackInfo ci
	) {
		if (HudUtils.currentScreen() instanceof AbstractConfigScreen && (Object)this instanceof AbstractButton) {
			setFocused(false);
		}
	}
}
