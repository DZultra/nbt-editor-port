package com.luneruniverse.minecraft.mod.nbteditor.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.luneruniverse.minecraft.mod.nbteditor.NBTEditorClient;
import com.luneruniverse.minecraft.mod.nbteditor.screens.ConfigScreen;
import com.luneruniverse.minecraft.mod.nbteditor.server.ServerMixinLink;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

@Mixin(targets = "net.minecraft.world.inventory.ArmorSlot")
public class ArmorSlotMixin {
	@Shadow
	@Final
	private LivingEntity owner;
	
	// The owner is the horse when in a horse's inventory
	@Inject(method = "<init>", at = @At("RETURN"))
	private void init(Container inventory, LivingEntity owner, EquipmentSlot slot, int slotIndex, int x, int y, Identifier emptyIcon, CallbackInfo info) {
		Player player = ServerMixinLink.SCREEN_HANDLER_OWNER.get(Thread.currentThread());
		if (player != null)
			ServerMixinLink.SLOT_OWNER.put((Slot) (Object) this, player);
	}
	
	@Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
	private void mayPlace(ItemStack stack, CallbackInfoReturnable<Boolean> info) {
		Player player = owner instanceof Player ownerPlayer ? ownerPlayer : ServerMixinLink.SLOT_OWNER.get((Slot) (Object) this);
		if (player == null || !((Slot) (Object) this).isActive())
			return;
		if (isNoSlotRestrictions(player))
			info.setReturnValue(true);
	}
	
	@Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
	private void mayPickup(Player player, CallbackInfoReturnable<Boolean> info) {
		if (isNoSlotRestrictions(player))
			info.setReturnValue(true);
	}
	
	private boolean isNoSlotRestrictions(Player player) {
		if (player instanceof ServerPlayer serverPlayer)
			return ServerMixinLink.isNoSlotRestrictions(serverPlayer);
		if (!ConfigScreen.isNoSlotRestrictions())
			return false;
		// The creative inventory sets slots directly, but a horse's inventory needs the server to allow it
		return owner instanceof Player ? NBTEditorClient.SERVER_CONN.isEditingAllowed() : NBTEditorClient.SERVER_CONN.isEditingExpanded();
	}
}
