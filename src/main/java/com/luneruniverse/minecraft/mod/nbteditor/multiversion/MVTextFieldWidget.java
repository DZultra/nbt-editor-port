package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import com.luneruniverse.minecraft.mod.nbteditor.screens.Tickable;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;

public class MVTextFieldWidget extends EditBox implements Tickable, MVElement {
	
	protected MVTooltip tooltip;
	
	public MVTextFieldWidget(int x, int y, int width, int height, EditBox copyFrom) {
		super(MainUtil.client.font, x, y, width, height, copyFrom, TextInst.of(""));
	}
	public MVTextFieldWidget(int x, int y, int width, int height) {
		super(MainUtil.client.font, x, y, width, height, TextInst.of(""));
	}
	
	public MVTextFieldWidget tooltip(MVTooltip tooltip) {
		this.tooltip = tooltip;
		setTooltip(tooltip == null ? null : tooltip.toNewTooltip());
		return this;
	}
	
	
	@Override
	public void render(PoseStack matrices, int mouseX, int mouseY, float delta) {
		MVDrawableHelper.extract(matrices, mouseX, mouseY, super::extractRenderState);
	}
	@Override
	public final void extractRenderState(GuiGraphicsExtractor context) {
		render(MVDrawableHelper.getMatrices(context), context.mouseX(), context.mouseY(), context.partialTicks());
	}
	
	@Override
	@Deprecated
	public void setFocused(boolean focused) {
		setMultiFocused(focused);
	}
	@Override
	@Deprecated
	public boolean isFocused() {
		return isMultiFocused();
	}
	@Override
	public void setMultiFocused(boolean focused) {
		boolean prevFocused = isMultiFocused();
		MVElement.super.setMultiFocused(focused);
		// Characters are only received while Minecraft knows that a text field is focused
		if (focused != prevFocused)
			MainUtil.client.onTextInputFocusChange(this, focused && isEditable());
	}
	
}
