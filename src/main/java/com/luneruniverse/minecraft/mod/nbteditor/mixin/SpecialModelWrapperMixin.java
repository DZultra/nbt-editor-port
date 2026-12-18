package com.luneruniverse.minecraft.mod.nbteditor.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.sugar.Local;
import com.luneruniverse.minecraft.mod.nbteditor.misc.GlintSpecialModelRenderer;
import com.luneruniverse.minecraft.mod.nbteditor.misc.MixinLink;
import com.luneruniverse.minecraft.mod.nbteditor.screens.ConfigScreen;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.SpecialModelWrapper;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

// Fixes MC-69683
@Mixin(SpecialModelWrapper.class)
public class SpecialModelWrapperMixin {
	
	@ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState$LayerRenderState;setupSpecialModel(Lnet/minecraft/client/renderer/special/SpecialModelRenderer;Ljava/lang/Object;)V"), index = 0)
	private SpecialModelRenderer<?> addGlint(SpecialModelRenderer<?> renderer, @Local(argsOnly = true) ItemStackRenderState output, @Local(argsOnly = true) ItemStack item) {
		if (!(item.getItem() instanceof BlockItem) || !item.hasFoil())
			return renderer;
		if (!MixinLink.ENCHANT_GLINT_FIX.contains(item) && !ConfigScreen.isEnchantGlintFix())
			return renderer;
		
		// the gui caches rendered items by their identity
		output.appendModelIdentityElement(GlintSpecialModelRenderer.class);
		return new GlintSpecialModelRenderer<>(renderer);
	}
	
}
