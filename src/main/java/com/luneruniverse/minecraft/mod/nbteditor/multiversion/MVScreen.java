package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MVScreen extends Screen implements OldEventBehavior, IgnoreCloseScreenPacket {
	
	protected MVScreen(Component title) {
		super(title);
	}
	
	@Override
	public void render(PoseStack matrices, int mouseX, int mouseY, float delta) {
		MVDrawableHelper.extract(matrices, mouseX, mouseY, super::extractRenderState);
	}
	@Override
	public final void extractRenderState(GuiGraphicsExtractor context) {
		render(MVDrawableHelper.getMatrices(context), context.mouseX(), context.mouseY(), context.partialTicks());
	}
	
	public void setInitialFocus(GuiEventListener element) {
		MVMisc.setInitialFocus(this, element, super::setInitialFocus);
	}
	@Override
	protected void setInitialFocus() {}
	
}
