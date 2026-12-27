package net.geforcemods.securitycraft.screen.components;

import java.util.function.Predicate;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/** A text field that ignores typed or pasted text which its filter does not accept. */
public class FilteredEditBox extends EditBox {
	private Predicate<String> filter = s -> true;

	public FilteredEditBox(Font font, int x, int y, int width, int height, Component message) {
		super(font, x, y, width, height, message);
	}

	public void setFilter(Predicate<String> filter) {
		this.filter = filter;
	}

	@Override
	public void insertText(String text) {
		if (filter.test(text))
			super.insertText(text);
	}
}
