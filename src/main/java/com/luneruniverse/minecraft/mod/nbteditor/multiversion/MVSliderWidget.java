package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import java.util.function.Consumer;
import java.util.function.Supplier;

import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class MVSliderWidget extends MVButtonWidget {
	
	private static final Identifier HANDLE = IdentifierInst.of("nbteditor", "textures/slider_handle.png");
	private static final Identifier HANDLE_HIGHLIGHTED = IdentifierInst.of("nbteditor", "textures/slider_handle_highlighted.png");
	
	private double value;
	private final Supplier<Component> msg;
	private final Consumer<Double> onValue;
	
	public MVSliderWidget(int x, int y, int width, int height, double value, Supplier<Component> msg, Consumer<Double> onValue, MVTooltip tooltip) {
		super(x, y, width, height, msg.get(), btn -> {}, tooltip);
		this.value = value;
		this.msg = msg;
		this.onValue = onValue;
	}
	public MVSliderWidget(int x, int y, int width, int height, double value, Supplier<Component> msg, Consumer<Double> onValue) {
		this(x, y, width, height, value, msg, onValue, null);
	}
	
	public double getValue() {
		return value;
	}
	public void setValue(double value) {
		this.value = Math.clamp(value, 0.0, 1.0);
		onValue.accept(this.value);
		setMessage(msg.get());
	}
	private void setValueFromMouse(double mouseX) {
		setValue((mouseX - x - 4) / (width - 8));
	}
	
	@Override
	public void renderButton(PoseStack matrices, int mouseX, int mouseY, float delta) {
		if (renderSlider(matrices, mouseX, mouseY, delta)) {
			MVDrawableHelper.drawTexture(matrices, this.isHovered || this.isFocused() ? HANDLE_HIGHLIGHTED : HANDLE,
					x + (int) (value * (width - 8)), y, 0, 0, 8, 20, 8, 20);
			MVDrawableHelper.drawCenteredTextWithShadow(matrices, MainUtil.client.font, getMessage(),
					x + width / 2, y + height / 2 - MainUtil.client.font.lineHeight / 2, -1);
		} else {
			new AbstractSliderButton(x, y, width, height, getMessage(), value) {
				@Override
				protected void updateMessage() {}
				@Override
				protected void applyValue() {}
			}.render(matrices, mouseX, mouseY, delta);
		}
	}
	protected boolean renderSlider(PoseStack matrices, int mouseX, int mouseY, float delta) {
		return false;
	}
	
	@Override
	public void onClick(MouseButtonEvent click, boolean doubled) {
		MouseButtonInfo buttonInfo = click.buttonInfo();
		if (buttonInfo.button() != InputConstants.MOUSE_BUTTON_LEFT)
			return;
		setValueFromMouse(click.x());
	}

	@Override
	protected void onDrag(MouseButtonEvent click, double offsetX, double offsetY) {
		MouseButtonInfo buttonInfo = click.buttonInfo();
		if (buttonInfo.button() != InputConstants.MOUSE_BUTTON_LEFT)
			return;
		setValueFromMouse(click.x());
	}

	@Override
	public void onRelease(MouseButtonEvent click) {
		MouseButtonInfo buttonInfo = click.buttonInfo();
		if (buttonInfo.button() != InputConstants.MOUSE_BUTTON_LEFT)
			return;
		playDownSound(Minecraft.getInstance().getSoundManager());
	}
	
}
