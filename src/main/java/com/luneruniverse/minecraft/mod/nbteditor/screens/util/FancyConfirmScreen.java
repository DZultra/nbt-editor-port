package com.luneruniverse.minecraft.mod.nbteditor.screens.util;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IgnoreCloseScreenPacket;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVDrawableHelper;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;

public class FancyConfirmScreen extends ConfirmScreen implements IgnoreCloseScreenPacket {


	private Screen parent;
	
	public FancyConfirmScreen(BooleanConsumer callback, Component title, Component message, Component yesTranslated, Component noTranslated) {
		super(callback, title, message, yesTranslated, noTranslated);
		parent = MainUtil.client.gui.screen();
	}
	public FancyConfirmScreen(BooleanConsumer callback, Component title, Component message) {
		super(callback, title, message);
		parent = MainUtil.client.gui.screen();
	}
	
	public FancyConfirmScreen setParent(Screen parent) {
		this.parent = parent;
		return this;
	}
	
	@Override
	protected void init() {
		if (parent != null) {
			parent.init(width, height);
		}
		super.init();
	}
	
	@Override
	public void render(PoseStack matrices, int mouseX, int mouseY, float delta) {
		if (parent != null)
			parent.render(matrices, -314, -314, delta);
		
		matrices.pushPose();
		matrices.translate(0.0, 0.0, 500.0);
		MVDrawableHelper.extract(matrices, mouseX, mouseY, super::extractRenderState);
		MainUtil.renderLogo(matrices);
		matrices.popPose();
	}
	@Override
	public final void extractRenderState(GuiGraphicsExtractor context) {
		render(MVDrawableHelper.getMatrices(context), context.mouseX(), context.mouseY(), context.partialTicks());
	}
	
	@Override
	public void extractBackground(GuiGraphicsExtractor context) {
		if (MainUtil.client.level == null)
			super.extractBackground(context);
		else
			extractTransparentBackground(context);
	}
	
}
