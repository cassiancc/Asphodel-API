//? if >1.21 {
package cc.cassian.asphodel.client.config;

import cc.cassian.asphodel.AsphodelAPI;
import cc.cassian.asphodel.Platform;
import cc.cassian.asphodel.client.util.HudUtils;
import folk.sisby.kaleido.lib.quiltconfig.api.values.TrackedValue;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;

import java.util.*;
import java.util.function.BiConsumer;

import static cc.cassian.asphodel.client.config.ConfigUtil.*;

public class KaleidoConfigScreen extends AbstractConfigScreen {
	private final ConfigScreenContext context;
	@SuppressWarnings("all")
	protected ScrollableLayout scrollableLayout;
	private final Map<String, GridData> layoutHelper = new HashMap<>();

	public KaleidoConfigScreen(ConfigScreenContext context, Screen parent) {
		super(context.modName(), context.modUrl(), parent);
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
				scrollableLayout.getY()-PADDING,
				(float)scrollableLayout.getX()+scrollableLayout.getWidth(),
				(float)(scrollableLayout.getY()+scrollableLayout.getHeight() + (int)scrollableLayout.container.scrollAmount()),
				this.width,
				scrollableLayout.getHeight()+ PADDING,
				32,
				32
		);
		//?}
	}

	@Override
	protected void extractListSeparators(final GuiGraphicsExtractor graphics) {
		//? if >1.21 {
		Identifier headerSeparator = this.minecraft.level == null ? Screen.HEADER_SEPARATOR : Screen.INWORLD_HEADER_SEPARATOR;
		Identifier footerSeparator = this.minecraft.level == null ? Screen.FOOTER_SEPARATOR : Screen.INWORLD_FOOTER_SEPARATOR;
		HudUtils.blit(graphics, headerSeparator, 0, scrollableLayout.getY() - PADDING - 2, 0.0F, 0.0F, this.width, 2, 32, 2);
		HudUtils.blit(graphics, footerSeparator, 0, scrollableLayout.getY()+ scrollableLayout.getHeight(), 0.0F, 0.0F, this.width, 2, 32, 2);
		//?}
	}

	@Override
	protected void init() {
		// setup
		LinearLayout linearLayout = setupLinearLayout();

		// add options
		Component widestLabel = Component.empty();
		int labelWidth = 0;
		for (TrackedValue<?> value : context.config().values()) {
			Component label = fieldName(value);
			if (font.width(label) > labelWidth) {
				widestLabel = label;
				labelWidth = font.width(label);
			}
			var first = value.key().getKeyComponent(0);
			var last = value.key().getLastComponent();
			GridLayout gridLayout = createGridLayout();
			GridData data = new GridData(gridLayout, gridLayout.createRowHelper(3));
			if (!Objects.equals(first, last)) {
				layoutHelper.putIfAbsent(first, data);
			} else {
				layoutHelper.putIfAbsent(context.id(), data);
			}
		}
		Component sectionLabel = widestLabel;

		for (TrackedValue<?> value : context.config().values()) {
			addValue(value);
		}

		layoutHelper.values().forEach(data -> {
			StringWidget spacer = new StringWidget(sectionLabel, this.font);
			spacer.setHeight(0);
			//? if >26.3 {
			/*spacer.setVisible(false);
			*///?} else
			spacer.visible = false;
			data.rowHelper().addChild(spacer);
		});

		layoutHelper.forEach((key, element)->{
			var title = key.equals(context.id()) ? context.modName() : formatText(key);
			linearLayout.addChild(new StringWidget(title.copy().withColor(0xffff55), this.font));
			linearLayout.addChild(element.gridLayout());
		});

		// finalize
		this.scrollableLayout = finalizeScrollableLayout(layout, new ScrollableLayout(Minecraft.getInstance(), linearLayout, this.layout.getContentHeight()));
	}

	@SuppressWarnings("unchecked")
	private <T> void addValue(TrackedValue<T> value) {
		var commentList = fieldTooltip(value);
		GridLayout.RowHelper helper = layoutHelper.getOrDefault(value.key().getKeyComponent(0), layoutHelper.get(context.id())).rowHelper();
		if (value.value() instanceof Boolean b) {
			addBooleanOption(helper, fieldName(value), commentList,  b, (boolean) value.getDefaultValue(), (cycleButton, newValue) -> value.setValue((T) newValue));
		}
		else if (value.value() instanceof Enum<?> e) {
			addEnumOption(helper, fieldName(value), commentList, e, (Enum<?>) value.getDefaultValue(), e.getClass().getEnumConstants(), (cycleButton, newValue )-> value.setValue((T) newValue));
		}
		else if (value.value() instanceof String string) {
			addStringOption(helper, (TrackedValue<String>) value, commentList, string);
		}
		else if (value.value() instanceof Integer i) {
			addIntegerOption(helper, (TrackedValue<Integer>) value, commentList, i);
		}
		else if (value.value() instanceof Float i) {
			addFloatOption(helper, (TrackedValue<Float>) value, commentList, i);
		}
		else if (value.value() instanceof Double i) {
			addDoubleOption(helper, (TrackedValue<Double>) value, commentList, i);
		}
		else if (Platform.INSTANCE.isDeveloperEnvironment()) {
			AsphodelAPI.LOGGER.info("Unfamiliar with type {}", value.getDefaultValue().getClass());
		}
	}

	private <T extends Enum<?>> void addEnumOption(GridLayout.RowHelper linearLayout, Component key, Component[] comments, T initialValue, T defaultValue, T[] values, CycleButton.OnValueChange<T> newValueSetter) {
		addLabel(linearLayout, key);
		CycleButton<T> widget = CycleButton.<T>builder((value) -> {
							MutableComponent mutableComponent = formatText(String.valueOf(value));
							if (value.equals(defaultValue)) {
								return mutableComponent.setStyle(Style.EMPTY.applyFormat(ChatFormatting.GREEN));
							}
							return mutableComponent.setStyle(Style.EMPTY.applyFormat(ChatFormatting.GOLD));
						}
				//? if >26
						, initialValue
				)
				//? if <26
				//.withInitialValue(initialValue)
				.withValues(values).displayOnlyValue().create(0, 0, buttonWidth, 20, Component.empty(), newValueSetter);
		addTooltip(comments, widget);
		linearLayout.addChild(widget);
		addResetButton(linearLayout, widget, defaultValue, newValueSetter);
	}

	private <T> void addResetButton(GridLayout.RowHelper linearLayout, CycleButton<T> widget, T defaultValue, CycleButton.OnValueChange<T> newValueSetter) {
		linearLayout.addChild(new ResetButton<>(widget, defaultValue, font, button-> {
			widget.setValue(defaultValue);
			newValueSetter.onValueChange(widget, defaultValue);
		}));
		context.config().save();
	}

	private <T> void addResetButton(GridLayout.RowHelper linearLayout, FormattedEditBox widget, T defaultValue) {
		linearLayout.addChild(new ResetButton<>(widget, defaultValue, font, button->widget.setValue(defaultValue.toString())));
		context.config().save();
	}

	private void addBooleanOption(GridLayout.RowHelper linearLayout, Component key, Component[] tooltip, boolean currentValue, boolean defaultValue, CycleButton.OnValueChange<Boolean> newValueSetter) {
		addLabel(linearLayout, key);
		CycleButton<Boolean> widget = CycleButton.booleanBuilder(Component.translatable("asphodel_api.config.enabled").setStyle(Style.EMPTY.applyFormat(ChatFormatting.GREEN)), Component.translatable("asphodel_api.config.disabled").setStyle(Style.EMPTY.applyFormat(ChatFormatting.RED))
				//? if >26
				, currentValue
		)
				//? if <26
				//.withInitialValue(currentValue)
				.displayOnlyValue().create(0, 0, buttonWidth, 20, Component.empty(), newValueSetter);
		addTooltip(tooltip, widget);
		linearLayout.addChild(widget);
		addResetButton(linearLayout, widget, defaultValue, newValueSetter);
	}

	private void addStringOption(GridLayout.RowHelper linearLayout, TrackedValue<String> value, Component[] tooltip, String currentValue) {
		addFormattedEditBox(linearLayout, value, tooltip, currentValue, (newValue, widget )-> {
			widget.parsed = true;
			try {
				value.setValue(newValue);
			} catch (Exception ignored) {
				widget.parsed = false;
			}
		});
	}

	private void addIntegerOption(GridLayout.RowHelper linearLayout, TrackedValue<Integer> value, Component[] tooltip, Integer currentValue) {
		addFormattedEditBox(linearLayout, value, tooltip, currentValue, (newValue, widget )-> {
			widget.parsed = true;
			try {
				value.setValue(Integer.valueOf(newValue));
			} catch (Exception ignored) {
				widget.parsed = false;
			}
		});
	}

	private void addFloatOption(GridLayout.RowHelper linearLayout, TrackedValue<Float> value, Component[] tooltip, Float currentValue) {
		addFormattedEditBox(linearLayout, value, tooltip, currentValue, (newValue, widget )-> {
			widget.parsed = true;
			try {
				value.setValue(Float.valueOf(newValue));
			} catch (Exception ignored) {
				widget.parsed = false;
			}
		});
	}

	private void addDoubleOption(GridLayout.RowHelper linearLayout, TrackedValue<Double> value, Component[] tooltip, Double currentValue) {
		addFormattedEditBox(linearLayout, value, tooltip, currentValue, (newValue, widget )-> {
			widget.parsed = true;
			try {
				value.setValue(Double.valueOf(newValue));
			} catch (Exception ignored) {
				widget.parsed = false;
			}
		});
	}

	private <T> void addFormattedEditBox(GridLayout.RowHelper linearLayout, TrackedValue<T> value, Component[] tooltip, T currentValue, BiConsumer<String, FormattedEditBox> responder) {
		addLabel(linearLayout, fieldName(value));
		FormattedEditBox widget = new FormattedEditBox(font, buttonWidth, 20, Component.empty());
		widget.setValue(String.valueOf(currentValue));
		widget.setResponder(s->responder.accept(s, widget));
		addTooltip(tooltip, widget);
		linearLayout.addChild(widget);
		addResetButton(linearLayout, widget, value.getDefaultValue());
	}

	private void addLabel(GridLayout.RowHelper rowHelper, Component label) {
		rowHelper.addChild(new StringWidget(label, this.font));
	}

	private static void addTooltip(Component[] comments, AbstractWidget widget) {
		if (comments.length > 0) {
			widget.setTooltip(getTooltip(comments));
		}
	}

	private static Tooltip getTooltip(Component[] comments) {
		MutableComponent builder = Component.empty();
		for (int i = 0; i < comments.length; i++) {
			if (i > 0) {
				builder.append("\n");
			}
			Component str = comments[i];
			builder.append(str);
		}
		return Tooltip.create(builder);
	}

	@Override
	public void onClose() {
		context.config().save();
		super.onClose();
	}

	private record GridData(GridLayout gridLayout, GridLayout.RowHelper rowHelper) { }
}
//?}