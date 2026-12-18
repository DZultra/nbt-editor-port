package com.luneruniverse.minecraft.mod.nbteditor.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.luneruniverse.minecraft.mod.nbteditor.commands.get.GetLostItemCommand;
import com.luneruniverse.minecraft.mod.nbteditor.misc.MixinLink;
import com.luneruniverse.minecraft.mod.nbteditor.screens.containers.ClientHandledScreen;

import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
	@Inject(method = "slotClicked(Lnet/minecraft/client/gui/components/inventory/SlotWidget;IILnet/minecraft/world/inventory/ContainerInput;)V", at = @At("HEAD"), cancellable = true)
	private void onMouseClick(SlotWidget slot, int slotId, int button, ContainerInput actionType, CallbackInfo info) {
		if ((AbstractContainerScreen<?>) (Object) this instanceof ClientHandledScreen)
			return;
		MixinLink.onMouseClick((AbstractContainerScreen<?>) (Object) this, slot == null ? null : slot.slot(), slotId, button, actionType, info);
	}
	@Inject(method = "slotClicked(Lnet/minecraft/client/gui/components/inventory/SlotWidget;IILnet/minecraft/world/inventory/ContainerInput;)V", at = @At("RETURN"))
	private void onMouseClickReturn(SlotWidget slot, int slotId, int button, ContainerInput actionType, CallbackInfo info) {
		if ((AbstractContainerScreen<?>) (Object) this instanceof ClientHandledScreen)
			return;
		ItemStack cursor = ((AbstractContainerScreen<?>) (Object) this).getMenu().getCarried();
		if (!cursor.isEmpty())
			GetLostItemCommand.addToHistory(cursor);
	}

	@Inject(method = "keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z", at = @At(value = "HEAD"), cancellable = true)
	private void keyPressed(KeyEvent keyInput, CallbackInfoReturnable<Boolean> info) {
		AbstractContainerScreen<?> source = (AbstractContainerScreen<?>) (Object) this;
		if (source instanceof CreativeModeInventoryScreen || source instanceof ClientHandledScreen)
			return;
		MixinLink.keyPressed(source, keyInput.key(), info);
	}
}
