package com.luneruniverse.minecraft.mod.nbteditor.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.luneruniverse.minecraft.mod.nbteditor.server.ServerMixinLink;

import net.minecraft.world.Container;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.HorseInventoryMenu;

@Mixin(HorseInventoryMenu.class)
public class HorseInventoryMenuMixin {
	@Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/Container;Lnet/minecraft/world/entity/animal/equine/AbstractHorse;I)V", at = @At("HEAD"))
	private static void initHead(int syncId, Inventory playerInventory, Container inventory, AbstractHorse horse, int slotColumnCount, CallbackInfo info) {
		ServerMixinLink.SCREEN_HANDLER_OWNER.put(Thread.currentThread(), playerInventory.player);
	}
	
	@Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/Container;Lnet/minecraft/world/entity/animal/equine/AbstractHorse;I)V", at = @At("RETURN"))
	private void initReturn(int syncId, Inventory playerInventory, Container inventory, AbstractHorse horse, int slotColumnCount, CallbackInfo info) {
		ServerMixinLink.SCREEN_HANDLER_OWNER.remove(Thread.currentThread());
	}
}
