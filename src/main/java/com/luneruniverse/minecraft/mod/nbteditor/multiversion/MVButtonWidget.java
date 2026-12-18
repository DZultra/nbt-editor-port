package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

public class MVButtonWidget extends AbstractButton {

	@FunctionalInterface
	public interface PressAction {
		public void onPress(MVButtonWidget button);
	}

	private final PressAction onPress;

	public MVButtonWidget(int x, int y, int width, int height, Component text, PressAction onPress, MVTooltip tooltip) {
		super(x, y, width, height, text);
		this.onPress = onPress;
		if (tooltip != null) {
			setTooltip(tooltip.toNewTooltip());
		}
	}
	public MVButtonWidget(int x, int y, int width, int height, Component text, PressAction onPress) {
		this(x, y, width, height, text, onPress, null);
	}

	@Override
	public void onPress(InputWithModifiers input) {
		onPress.onPress(this);
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput builder) {
		defaultButtonNarrationText(builder);
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor context) {
		extractDefaultSprite(context);
		
		Font textRenderer = MainUtil.client.font;
		context.centeredText(textRenderer, getMessage(), getX() + getWidth() / 2, getY() + (getHeight() - 8) / 2,
				this.active ? 0xFFFFFFFF : 0xFFA0A0A0);
	}
	
	@Override
	public void render(PoseStack matrices, int mouseX, int mouseY, float delta) {
		MVDrawableHelper.extract(matrices, mouseX, mouseY, super::extractRenderState);
		if (isVisible())
			renderButton(matrices, mouseX, mouseY, delta);
	}
	@Override
	public final void extractRenderState(GuiGraphicsExtractor context) {
		render(MVDrawableHelper.getMatrices(context), context.mouseX(), context.mouseY(), context.partialTicks());
	}
	
	/**
	 * Called after the default button is rendered, to allow drawing on top of it
	 */
	public void renderButton(PoseStack matrices, int mouseX, int mouseY, float delta) {}
	
}
