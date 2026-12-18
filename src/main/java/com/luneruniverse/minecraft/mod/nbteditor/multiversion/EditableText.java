package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import java.util.List;
import java.util.function.UnaryOperator;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

/**
 * A wrapper for MutableText, since it is changed from an interface (1.18) to a class (1.19)
 */
public class EditableText implements Component {
	
	private MutableComponent value;
	
	public EditableText(MutableComponent value) {
		this.value = value;
	}
	
	public MutableComponent getInternalValue() {
		return value;
	}
	
	// Text
	@Override
	public FormattedCharSequence getVisualOrderText() {
		return value.getVisualOrderText();
	}
	
	@Override
	public ComponentContents getContents() {
		return value.getContents();
	}
	
	@Override
	public List<Component> getSiblings() {
		return value.getSiblings();
	}
	
	@Override
	public Style getStyle() {
		return value.getStyle();
	}
	
	// Mutable Text
	public EditableText setStyle(Style style) {
		value.setStyle(style);
		return this;
	}
	
	public EditableText append(String text) {
		value.append(text);
		return this;
	}
	
	public EditableText append(Component text) {
		value.append(text);
		return this;
	}
	
	public EditableText styled(UnaryOperator<Style> styleUpdater) {
		value.withStyle(styleUpdater);
		return this;
	}
	
	public EditableText fillStyle(Style styleOverride) {
		value.withStyle(styleOverride);
		return this;
	}
	
	public EditableText formatted(ChatFormatting... formattings) {
		value.withStyle(formattings);
		return this;
	}
	
	// Other
	@Override
	public int hashCode() {
		return value.hashCode();
	}
	
	@Override
	public String toString() {
		return value.toString();
	}
	
	@Override
	public boolean equals(Object obj) {
		return value.equals(obj instanceof EditableText text ? text.value : obj);
	}
	
}
