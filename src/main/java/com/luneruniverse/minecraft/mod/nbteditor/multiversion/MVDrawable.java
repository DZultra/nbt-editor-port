package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;

public interface MVDrawable extends Renderable {
	@Override
	public default void extractRenderState(GuiGraphicsExtractor context) {
		render(MVDrawableHelper.getMatrices(context), context.mouseX(), context.mouseY(), context.partialTicks());
	}
	@Override
	public void render(PoseStack matrices, int mouseX, int mouseY, float delta);
}
