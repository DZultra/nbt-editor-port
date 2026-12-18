package com.luneruniverse.minecraft.mod.nbteditor.mixin;

import java.util.function.Predicate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IdentifierInst;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVEditBoxParent;
import com.luneruniverse.minecraft.mod.nbteditor.screens.Tickable;
import com.luneruniverse.minecraft.mod.nbteditor.screens.widgets.NamedTextFieldWidget;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.resources.Identifier;

@Mixin(EditBox.class)
public abstract class EditBoxMixin implements Tickable, MVEditBoxParent {
	private static final Identifier TEXT_FIELD_INVALID = IdentifierInst.of("nbteditor", "widget/text_field_invalid");
	@ModifyArg(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V", ordinal = 0))
	private Identifier blitSprite(Identifier texture) {
		EditBox source = (EditBox) (Object) this;
		if (source instanceof NamedTextFieldWidget named && !named.isValid())
			return TEXT_FIELD_INVALID;
		return texture;
	}
	
	@Unique
	private Predicate<String> nbteditor$filter;
	@Override
	public void setFilter(Predicate<String> filter) {
		nbteditor$filter = filter;
	}
	@Inject(method = "canChangeValueTo", at = @At("HEAD"), cancellable = true)
	private void canChangeValueTo(String value, CallbackInfoReturnable<Boolean> info) {
		if (nbteditor$filter != null && !nbteditor$filter.test(value))
			info.setReturnValue(false);
	}
	
	@Override
	public void tick() {}
}
