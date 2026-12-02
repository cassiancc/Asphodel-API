//? if >1.21 {
package cc.cassian.asphodel.client.config;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

public class ResetButton<T> extends Button {
	public static final MutableComponent RESET = Component.translatable("asphodel_api.config.reset");
	private final T defaultValue;
	private final @Nullable CycleButton<T> button;
	private final @Nullable FormattedEditBox widget;
	private final Font font;

	public ResetButton(FormattedEditBox widget, T defaultValue, Font font, Button.OnPress onPress) {
		super(0, 0, font.width(RESET)+7, 20, RESET, onPress, defaultNarrationSupplier -> RESET);
		this.widget = widget;
		this.defaultValue = defaultValue;
		this.button = null;
		this.font = font;
	}

	public ResetButton(CycleButton<T> widget, T defaultValue, Font font, Button.OnPress onPress) {
		super(0, 0, font.width(RESET)+7, 20, RESET, onPress, defaultNarrationSupplier -> RESET);
		this.button = widget;
		this.widget = null;
		this.defaultValue = defaultValue;
		this.font = font;
	}

	//? if >26 {
	@Override
	protected void extractContents(GuiGraphicsExtractor graphics
			   //? if <26.4
			, int mouseX, int mouseY, float a
	) {
		this.active = checkActive();
		this.extractDefaultSprite(graphics);
		this.extractDefaultLabel(graphics.textRendererForWidget(this, GuiGraphicsExtractor.HoveredTextEffects.NONE));
	}
	//?} else {
	/*public void renderWidget(GuiGraphicsExtractor guiGraphics, int i, int j, float f) {
		this.active = checkActive();
		super.renderWidget(guiGraphics, i,j,f);
	}
	*///?}

	private boolean checkActive() {
		if (widget != null)
			return !widget.getValue().equals(defaultValue.toString());
		if (button != null)
			return !button.getValue().equals(defaultValue);
		return false;
	}
}
//?}