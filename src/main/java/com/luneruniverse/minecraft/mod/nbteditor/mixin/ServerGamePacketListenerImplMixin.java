package com.luneruniverse.minecraft.mod.nbteditor.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.luneruniverse.minecraft.mod.nbteditor.server.ServerMVMisc;
import com.luneruniverse.minecraft.mod.nbteditor.server.ServerMixinLink;

import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.ItemStack;

@Mixin(ServerGamePacketListenerImpl.class)
public class ServerGamePacketListenerImplMixin {
	@Shadow
	public ServerPlayer player;
	
	@Redirect(method = "handleSetCreativeModeSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;hasInfiniteMaterials()Z"))
	private boolean hasInfiniteMaterials(ServerPlayer player) {
		return player.hasInfiniteMaterials() || ServerMVMisc.hasPermissionLevel(player, 2);
	}
	@Redirect(method = "handleSetCreativeModeSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isItemEnabled(Lnet/minecraft/world/flag/FeatureFlagSet;)Z"))
	private boolean isItemEnabled(ItemStack item, FeatureFlagSet features) {
		return item.isItemEnabled(features) || ServerMVMisc.hasPermissionLevel(player, 2);
	}
	
	// See MultiPlayerGameModeMixin for where the flag is added
	@Redirect(method = "handleContainerClick", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ServerboundContainerClickPacket;buttonNum()B"))
	private byte buttonNum(ServerboundContainerClickPacket packet) {
		byte button = packet.buttonNum();
		ServerMixinLink.NO_SLOT_RESTRICTIONS_PLAYERS.put(player, (button & ServerMixinLink.NO_SLOT_RESTRICTIONS_FLAG) != 0);
		return (byte) (button & ~ServerMixinLink.NO_SLOT_RESTRICTIONS_FLAG);
	}
	
	@Inject(method = "handleContainerClose", at = @At("RETURN"))
	private void handleContainerClose(ServerboundContainerClosePacket packet, CallbackInfo info) {
		// In singleplayer, paused screens will delay sending the updated cursor (air) to the client
		// This forces the updated cursor to be sent anyway
		player.containerMenu.broadcastChanges();
	}
}
