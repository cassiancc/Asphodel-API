package cc.cassian.asphodel.client.config;

import cc.cassian.asphodel.client.util.HudUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.net.URI;
import java.util.*;

public class SelectConfigScreen extends AbstractConfigScreen {
	private final ArrayList<ConfigScreenContext> context;
	@SuppressWarnings("all")
	protected LinearLayout linearLayout;

	public SelectConfigScreen(String name, @Nullable URI uri, ArrayList<ConfigScreenContext> context, Screen parent) {
		super(Component.literal(name), uri, parent);
		this.context = context;
	}

	@Override
	protected void extractListBackground(final GuiGraphicsExtractor graphics) {
		//? if >26 {
		Identifier menuListBackground = this.minecraft.level == null ? MENU_LIST_BACKGROUND : INWORLD_MENU_LIST_BACKGROUND;
		HudUtils.blit(
				graphics,
				menuListBackground,
				0,
				layout.getHeaderHeight()-PADDING,
				(float) linearLayout.getX()+ linearLayout.getWidth(),
				layout.getY(),
				this.width,
				getContentHeight() + PADDING,
				32,
				32
		);
		//?}
	}

	private int getContentHeight() {
		//? if >1.21 {
		return layout.getContentHeight();
		//?} else {
		/*return layout.getHeight()-layout.getHeaderHeight()-layout.getFooterHeight();
		*///?}
	}

	@Override
	protected void extractListSeparators(final GuiGraphicsExtractor graphics) {
		//? if >1.21 {
		Identifier headerSeparator = this.minecraft.level == null ? Screen.HEADER_SEPARATOR : Screen.INWORLD_HEADER_SEPARATOR;
		Identifier footerSeparator = this.minecraft.level == null ? Screen.FOOTER_SEPARATOR : Screen.INWORLD_FOOTER_SEPARATOR;
		HudUtils.blit(graphics, headerSeparator, 0, layout.getHeaderHeight() - PADDING - 2, 0.0F, 0.0F, this.width, 2, 32, 2);
		HudUtils.blit(graphics, footerSeparator, 0, layout.getHeaderHeight()+ layout.getContentHeight(), 0.0F, 0.0F, this.width, 2, 32, 2);
		//?}
	}

	@Override
	protected void init() {
		// setup
		LinearLayout linearLayout = setupLinearLayout();

		// add options
		for (ConfigScreenContext value : context) {
			GridLayout gridLayout = createGridLayout();
			GridLayout.RowHelper rowHelper = gridLayout.createRowHelper(2);
			rowHelper.addChild(Button.builder(ConfigUtil.formatText(value.config().id()), e->{HudUtils.setScreen(value.getConfigScreen().create(this));}).build());
			linearLayout.addChild(gridLayout);
		}

		// finalize
		this.linearLayout = finalizeScrollableLayout(layout, linearLayout);
	}
}
