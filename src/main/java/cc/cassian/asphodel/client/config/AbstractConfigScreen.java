package cc.cassian.asphodel.client.config;

import cc.cassian.asphodel.client.util.HudUtils;
import cc.cassian.asphodel.util.CommonUtils;
//? if >26 {
import com.mojang.blaze3d.Blaze3D;
import com.mojang.blaze3d.platform.cursor.CursorType;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Util;
//?} else {
/*import net.minecraft.Util;
*///?}
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

import org.jspecify.annotations.Nullable;

import java.net.URI;

public abstract class AbstractConfigScreen extends Screen {
	protected final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 32, 32);
	private final @Nullable URI uri;
	public int buttonWidth;
	protected static final Identifier MENU_LIST_BACKGROUND = CommonUtils.parseId("textures/gui/menu_list_background.png");
	protected static final Identifier INWORLD_MENU_LIST_BACKGROUND = CommonUtils.parseId("textures/gui/inworld_menu_list_background.png");
	public static final int PADDING = 4;
	private final Screen parent;

	protected AbstractConfigScreen(Component component, @Nullable URI uri, Screen parent) {
		super(component);
		this.parent = parent;
		this.uri = uri;
	}

	@Override
			//~ if <26 'extract'->'render'
	public void extractBackground(GuiGraphicsExtractor graphics
								  //? if <26.4 && >1.21
			, int mouseX, int mouseY, float a
	) {
		//~ if <26 'extract'->'render'
		super.extractBackground(graphics
				//? if <26.4 && >1.21
				, mouseX, mouseY, a
		);
		extractListBackground(graphics);
		extractListSeparators(graphics);
	}

	protected abstract void extractListSeparators(GuiGraphicsExtractor graphics);

	protected abstract void extractListBackground(GuiGraphicsExtractor graphics);

	//? if <1.21 {
	/*@Override
	public void render(GuiGraphicsExtractor guiGraphics, int i, int j, float f) {
		renderBackground(guiGraphics);
		super.render(guiGraphics, i, j, f);
	}
	*///?}

	GridLayout createGridLayout() {
		var gridLayout = new GridLayout();
		gridLayout.defaultCellSetting().paddingHorizontal(4).paddingTop(4).alignHorizontallyLeft().paddingLeft(8).alignVerticallyMiddle();
		return gridLayout;
	}



	//? if >26 {
	
	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.y() < this.layout.getHeaderHeight() && uri != null) {
			//~ if >=26.3 'Util.getPlatform()'-> 'Blaze3D'
			Blaze3D.openUri(uri);
			return true;
		}

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics
		   //? if <26.4
			, int mouseX, int mouseY, float a
	) {
		super.extractRenderState(graphics
				//? if <26.4
				, mouseX, mouseY, a
		);
		//? if >=26.4
		//var mouseY = graphics.mouseY();
		if (mouseY<this.layout.getHeaderHeight() && uri != null) {
			graphics.requestCursor(CursorTypes.POINTING_HAND);
		}
	}
	//?} else {

	/*@Override
	public boolean mouseClicked(double x, double y, int i) {
		if (y < this.layout.getHeaderHeight() && uri != null) {
			Util.getPlatform().openUri(uri);
			return true;
		}

		return super.mouseClicked(x, y, i);
	}

	*///?}

	LinearLayout setupLinearLayout() {
		StringWidget stringWidget = this.layout.addToHeader(new StringWidget(title, this.font));
		this.addRenderableWidget(stringWidget);
		//? if >1.21 {
		LinearLayout linearLayout = LinearLayout.vertical().spacing(2);
		//?} else {
		/*LinearLayout linearLayout = new LinearLayout(0, 0, LinearLayout.Orientation.VERTICAL);
		 *///?}
		this.buttonWidth = (int) (this.width / 3.5);
		return linearLayout;
	}

	<T extends Layout> T finalizeScrollableLayout(HeaderAndFooterLayout layout, T scrollableLayout) {
		this.addRenderableWidget(layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).size(100, 20).build()));

		scrollableLayout = layout.addToContents(scrollableLayout);
		scrollableLayout.arrangeElements();

		scrollableLayout.visitWidgets(this::addRenderableWidget);
		layout.arrangeElements();
		return scrollableLayout;
	}

	@Override
	public void onClose() {
		HudUtils.setScreen(this.getParentScreen());
	}

	Screen getParentScreen() {
		return parent;
	}
}
