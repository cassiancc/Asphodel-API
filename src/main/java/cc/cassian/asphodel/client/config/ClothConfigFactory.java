package cc.cassian.asphodel.client.config;

import cc.cassian.asphodel.AsphodelAPI;
import cc.cassian.asphodel.Platform;
import folk.sisby.kaleido.lib.quiltconfig.api.values.TrackedValue;
import folk.sisby.kaleido.lib.quiltconfig.impl.values.ValueListImpl;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import java.util.List;

import static cc.cassian.asphodel.client.config.ConfigUtil.*;

public class ClothConfigFactory {

	private static ConfigCategory createCategory(@Nullable String section, ConfigBuilder builder, ConfigScreenContext context) {
		if (section == null) {
			return builder.getOrCreateCategory(context.modName());
		}
		return builder.getOrCreateCategory(Component.literal(section));
	}

	public static Screen create(ConfigScreenContext context, Screen parent) {
		final var builder = ConfigBuilder.create()
				.setParentScreen(parent)
				.setTitle(context.modName());

		addEntries(context, builder);

		builder.setSavingRunnable(context.config()::save);
		return builder.build();
	}

	private static void addEntries(ConfigScreenContext context, ConfigBuilder builder) {
		var entryBuilder = builder.entryBuilder();
		for (TrackedValue<?> field : context.config().values()) {
			String categoryName = field.key().toString();
			if (categoryName.contains(".")) {
				categoryName = formatString(field.key().getKeyComponent(0));
			} else {
				categoryName = null;
			}
			var category = createCategory(categoryName, builder, context);
			Component[] tooltip = fieldTooltip(field);
			if (field.value().getClass() == Boolean.class) {
				category.addEntry(entryBuilder.startBooleanToggle(fieldName(field), (boolean) field.value())
						.setSaveConsumer((o)-> fieldSetter(o, (TrackedValue<Boolean>) field))
						.setTooltip(tooltip)
						.setDefaultValue((boolean) field.getDefaultValue()).build());

			}
			else if (field.value().getClass() == String.class) {
				category.addEntry(entryBuilder.startStrField(fieldName(field), (String) field.value())
						.setSaveConsumer((o)-> fieldSetter(o, (TrackedValue<String>) field))
						.setTooltip(tooltip)
						.setDefaultValue((String) field.getDefaultValue()).build());
			}
			else if (field.value().getClass() == Integer.class) {
				category.addEntry(entryBuilder.startIntField(fieldName(field), (int) field.value())
						.setSaveConsumer((o)-> fieldSetter(o, (TrackedValue<Integer>) field))
						.setTooltip(tooltip)
						.setDefaultValue((int) field.getDefaultValue()).build());
			}
			else if (field.value().getClass() == Float.class) {
				category.addEntry(entryBuilder.startFloatField(fieldName(field), (float) field.value())
						.setSaveConsumer((o)-> fieldSetter(o, (TrackedValue<Float>) field))
						.setTooltip(tooltip)
						.setDefaultValue((float) field.getDefaultValue()).build());
			}
			else if (field.value().getClass() == Double.class) {
				category.addEntry(entryBuilder.startDoubleField(fieldName(field), (double) field.value())
						.setSaveConsumer((o)-> fieldSetter(o, (TrackedValue<Double>) field))
						.setTooltip(tooltip)
						.setDefaultValue((double) field.getDefaultValue()).build());
			}
			else if (field.value() instanceof Enum<?> e) {
				category.addEntry(entryBuilder.startEnumSelector(fieldName(field), (Class<Enum>) e.getClass(), e)
						.setEnumNameProvider(c->formatText(c.toString()))
						.setSaveConsumer((o)-> fieldSetter(o, (TrackedValue<Enum>) field))
						.setTooltip(tooltip)
						.setDefaultValue((Enum<?>) field.getDefaultValue()).build());
			}
            else if (field.value() instanceof ValueListImpl<?> list) {
				if (list.isEmpty() || list.get(0).getClass() == String.class) {
					category.addEntry(entryBuilder.startStrList(fieldName(field), (List<String>) field.value())
							.setSaveConsumer(o->fieldSetter(o, (List<String>) field))
							.setTooltip(tooltip)
							.setDefaultValue((List<String>) field.getDefaultValue()).build());
				}
            } else if (Platform.INSTANCE.isDeveloperEnvironment()) {
				AsphodelAPI.LOGGER.info("Unfamiliar with type {}", field.getDefaultValue().getClass());
			}
		}
	}

}