package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.luneruniverse.minecraft.mod.nbteditor.misc.MixinLink;
import com.luneruniverse.minecraft.mod.nbteditor.util.TextUtil;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

public class MVTooltip {
	
	public static final MVTooltip EMPTY = new MVTooltip(new Component[0]);
	private static boolean oneTooltip = false;
	private static boolean lastTooltip = false;
	private static MVTooltip theOneTooltip;
	
	public static MVTooltip setOneTooltip(boolean oneTooltip, boolean lastTooltip) {
		MVTooltip.oneTooltip = oneTooltip;
		MVTooltip.lastTooltip = lastTooltip;
		MVTooltip output = theOneTooltip;
		theOneTooltip = null;
		return output;
	}
	public static boolean isOneTooltip() {
		return oneTooltip;
	}
	public static boolean renderOneTooltip(PoseStack matrices, int mouseX, int mouseY) {
		MVTooltip tooltip = setOneTooltip(false, false);
		if (tooltip == null)
			return false;
		tooltip.render(matrices, mouseX, mouseY);
		return true;
	}
	
	private static Component combine(List<Component> lines) {
		EditableText combined = TextInst.literal("");
		for (int i = 0; i < lines.size(); i++) {
			if (i > 0)
				combined = combined.append(" ");
			combined = combined.append(lines.get(i));
		}
		return combined;
	}
	
	private final List<FormattedCharSequence> lines;
	private final Component combined;
	
	private MVTooltip(List<FormattedCharSequence> lines, Component combined) {
		this.lines = lines;
		this.combined = combined;
	}
	public MVTooltip(List<Component> lines) {
		this(lines.stream().map(Component::getVisualOrderText).collect(Collectors.toList()), combine(lines));
	}
	public MVTooltip(Component... lines) {
		this(Arrays.stream(lines).flatMap(line -> TextUtil.splitText(line).stream()).toList());
	}
	public MVTooltip(String... keys) {
		this(Arrays.stream(keys).map(TextInst::translatable).toArray(Component[]::new));
	}
	
	public boolean isEmpty() {
		return this == EMPTY || lines.isEmpty();
	}
	
	Tooltip toNewTooltip() {
		if (isEmpty())
			return null;
		
		Tooltip output = Tooltip.create(combined);
		output.cachedTooltip = lines;
		MixinLink.NEW_TOOLTIPS.put(output, true);
		return output;
	}
	public void render(PoseStack matrices, int mouseX, int mouseY) {
		if (oneTooltip) {
			if (lastTooltip || theOneTooltip == null)
				theOneTooltip = this;
			return;
		}
		
		MVDrawableHelper.renderTooltip(matrices, lines, mouseX, mouseY);
	}
	
}
