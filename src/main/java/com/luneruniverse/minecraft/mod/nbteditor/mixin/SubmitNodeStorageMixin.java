package com.luneruniverse.minecraft.mod.nbteditor.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.luneruniverse.minecraft.mod.nbteditor.misc.GlintSpecialModelRenderer;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeStorage;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.UvMapping;

@Mixin(SubmitNodeStorage.class)
public class SubmitNodeStorageMixin {
	
	@Inject(method = "submitModel", at = @At("RETURN"))
	private <S> void submitModel(Model<? super S> model, S state, PoseStack matrices, RenderType renderType, int light, int overlay, int tint, UvMapping uvMapping, int outlineColor, CallbackInfo info) {
		if (GlintSpecialModelRenderer.addGlint)
			((SubmitNodeStorage) (Object) this).order(1).submitModel(model, state, matrices, RenderTypes.patternedShieldGlint(), light, overlay, -1, uvMapping, 0);
	}
	
}
