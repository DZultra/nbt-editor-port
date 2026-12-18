package com.luneruniverse.minecraft.mod.nbteditor.mixin;

import java.util.List;

import org.joml.Matrix3x2fStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.luneruniverse.minecraft.mod.nbteditor.misc.MixinLink;
import com.luneruniverse.minecraft.mod.nbteditor.screens.ConfigScreen;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.resources.Identifier;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {

	@Shadow
	public abstract Matrix3x2fStack pose();
	
	@Inject(method = "tooltip", at = @At(value = "INVOKE", target = "Lorg/joml/Matrix3x2fStack;pushMatrix()Lorg/joml/Matrix3x2fStack;", shift = At.Shift.AFTER))
	private void tooltip(Font font, List<ClientTooltipComponent> lines, int x, int y, ClientTooltipPositioner positioner, Identifier style, int linesBeforeExtraSpace, CallbackInfo info) {
		if (ConfigScreen.isTooltipOverflowFix())
			MixinLink.fitTooltipOnScreen((GuiGraphicsExtractor) (Object) this, lines, x, y, positioner);
	}

	@ModifyVariable(method = "containsPointInScissor", at = @At("HEAD"), ordinal = 0)
	private int scissorContainsX(int x) {
		Matrix3x2fStack matrices = pose();
		return x + (int) matrices.m20();
	}

	@ModifyVariable(method = "containsPointInScissor", at = @At("HEAD"), ordinal = 1)
	private int scissorContainsY(int y) {
		Matrix3x2fStack matrices = pose();
		return y + (int) matrices.m21();
	}
}
