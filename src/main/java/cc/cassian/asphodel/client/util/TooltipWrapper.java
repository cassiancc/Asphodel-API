package cc.cassian.asphodel.client.util;

import cc.cassian.asphodel.AsphodelAPI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.util.Arrays;
import java.util.List;

@SuppressWarnings("unused")
public final class TooltipWrapper {

	/**
	 * Store this outside of the method to make sure that it can be carried over to other calls of wrapTooltip.
	 */
	private static int lineTextWidth = 0;
	/**
	 * This is a hook for any mod that wishes to indent the description text while it is translatable.
	 */
	private static boolean shouldIndent = false;
	private static Component indentationText = null;

	/**
	 * Reset wrap. Internal.
	 */
	private static void resetWrapValues() {
		lineTextWidth = 0;
		shouldIndent = true;
		indentationText = null;
	}

	/**
	 * Converts a component into a wrapped tooltip and adds it to the provided lines.
	 * @param name The first line of the tooltip. Will be used to calculate max width.
	 * @param lines The existing tooltip lines.
	 * @param key The new lines to be added and wrapped.
	 */
	public static void wrapTooltip(Component name, List<Component> lines, Component key) {
		wrapTooltip(name, lines, List.of(key));
	}

	/**
	 * Converts a component into a wrapped tooltip and adds it to the provided lines.
	 * @param name The first line of the tooltip. Will be used to calculate max width.
	 * @param lines The existing tooltip lines.
	 * @param keys The new lines to be added and wrapped.
	 */
	public static void wrapTooltip(Component name, List<Component> lines, List<Component> keys) {
		Minecraft.getInstance().execute(()->wrapTooltipInternal(name, lines, keys));
		resetWrapValues();
	}

	/**
	 * Converts a component into a wrapped tooltip and adds it to the provided lines.
	 * @param lines The existing tooltip lines.
	 * @param key The new lines to be added and wrapped.
	 */
	public static void wrapTooltip(List<Component> lines, Component key) {
		wrapTooltip(lines.get(0), lines, key);
	}

	/**
	 * Converts a component into a wrapped tooltip and adds it to the provided lines.
	 * @param lines The existing tooltip lines.
	 * @param keys The new lines to be added and wrapped.
	 */
	public static void wrapTooltip(List<Component> lines, List<Component> keys) {
		wrapTooltip(lines.get(0), lines, keys);
	}

	/**
	 * An internal method for wrapping this tooltip.
	 * @param lines The lines for the final tooltip.
	 * @param keys Any contents that make up this text object. Obtained through {@link Component#getSiblings()}.
	 */
	@SuppressWarnings("all")
	private static void wrapTooltipInternal(Component name, List<Component> lines, List<Component> keys) {
		//? if <26.4 {

		Font textRenderer = Minecraft.getInstance().font;
		if (textRenderer != null && AsphodelAPI.CONFIG.maxTooltipLength != 0) {
			int maxLength = Math.max(AsphodelAPI.CONFIG.maxTooltipLength, textRenderer.width(name));
			for (Component originalText : keys) {
				// Get the text without siblings, as they're individually handled after the initial content.
				Component translated = originalText.plainCopy().setStyle(originalText.getStyle());
				if (translated.getContents() instanceof TranslatableContents translatable)
					translated = Component.literal(I18n.get(translatable.getKey(), translateArgs(translatable.getArgs()))).setStyle(translated.getStyle());

				if (shouldIndent && translated.getString().isBlank() && !translated.getString().isEmpty()) {
					indentationText = originalText.plainCopy();
					// Before moving onto the next bit of text, handle any siblings of the original text.
					wrapTooltipInternal(name, lines, originalText.getSiblings());
					shouldIndent = false;
					continue;
				}
				shouldIndent = false;
				//Any tooltip longer than XX pixels should be shortened.
				while (lineTextWidth + textRenderer.width(translated) >= maxLength && translated.getString().contains(" ")) {
					// Reset the line width.
					lineTextWidth = 0;
					// Remove the line substring from the start of the remaining string. Repeat.
					translated = createNewLine(lines, translated, textRenderer, maxLength);
				}
				//Add the remainder of this tooltip text.
				if (!translated.getString().isEmpty()) {
					//Any additional tooltip less than XX pixels should be merged and shortened.
					if (!lines.isEmpty() && lines.size() > 1 && textRenderer.width(lines.get(lines.size() - 1)) + textRenderer.width(translated) < maxLength && translated.getString().contains(" ")) {
						// Remove the previous text...
						Component oldText = lines.remove(lines.size() - 1);
						// And merge it into the new one.
						Component newText = oldText.copy().append(translated);
						// Create a new line with the merged text object.
						createNewLine(lines, newText, textRenderer, maxLength);
						// Set the text line width
						lineTextWidth = 0;
					} else {
						// Set the text line width
						lineTextWidth = textRenderer.width(translated);
						createNewLine(lines, translated, textRenderer, maxLength);
					}
				}

				// Before moving onto the next bit of text, handle any siblings of the original text.
				wrapTooltipInternal(name, lines, originalText.getSiblings());
			}
		}
		//?} else
		//lines.addAll(keys);
	}

	private static String[] translateArgs(Object[] translatable) {
		return Arrays.stream(translatable).map(c-> {
			if (c instanceof MutableComponent mutableComponent) {
				if (mutableComponent.getContents() instanceof TranslatableContents contents) {
					return I18n.get(contents.getKey());
				}
			}
			return c.toString();
		}).toArray(String[]::new);
	}

	private static Component createNewLine(List<Component> lines, Component text, Font textRenderer, int maxLength) {
		int lineLength = text.getString().length();
		// Find where to end this line, starting from the remaining string.
		if (text.getString().contains("\n")) {
			lineLength = text.getString().indexOf("\n");
		} else {
			while (text.getString().substring(0, lineLength).contains(" ") && textRenderer.width(Component.literal(text.getString().substring(0, lineLength))) >= maxLength) {
				lineLength = getIndex(text.getString(), lineLength);
			}
		}
		Component newLine = subText(text, 0, lineLength);
		if (indentationText != null) {
			newLine = indentationText.copy().append(newLine);
		}
		// Add the line.
		lines.add(newLine);
		// Return a new literal that removes the operated characters.
		return subText(text, lineLength + 1);
	}

	private static Component subText(Component text, int beginIndex) {
		return subText(text, beginIndex, text.getString().length());
	}

	private static Component subText(Component text, int beginIndex, int endIndex) {
		return subText(text, beginIndex, endIndex, 0);
	}

	private static Component subText(Component text, int beginIndex, int endIndex, int currentIndex) {
		MutableComponent mutable = text.plainCopy();

		if (beginIndex > mutable.getString().length()) {
			beginIndex -= mutable.getString().length();
			currentIndex += mutable.getString().length();
		} else {
			// Substring the beginning index.
			String string = mutable.getString();
			string = string.substring(beginIndex, Math.min(endIndex - currentIndex, string.length()));
			mutable = Component.literal(string).setStyle(text.getStyle());
			currentIndex += string.length();
		}

		if (currentIndex >= endIndex)
			return mutable;

		for (Component sibling : text.getSiblings()) {
			if (currentIndex >= endIndex)
				break;
			Component subTextSibling = subText(sibling, beginIndex, endIndex, currentIndex);
			currentIndex += subTextSibling.getString().length();
			mutable.append(subTextSibling);
		}

		return mutable;

	}

	/**
	 * Handles detection of when a line break should be added in a tooltip.
	 */
	private static int getIndex(String translatedKey, int maxLength) {
		String subKey = translatedKey.substring(0, maxLength);
		int index;
		//Find the last space character in the substring, if not, default to the length of the substring.
		if (subKey.contains(" ")) {
			index = subKey.lastIndexOf(" ");
		}
		else index = maxLength;
		return index;
	}
}
