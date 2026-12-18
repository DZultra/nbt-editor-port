package com.luneruniverse.minecraft.mod.nbteditor.server;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;

public class ServerMixinLink {
	
	public static final Map<Thread, Player> SCREEN_HANDLER_OWNER = new ConcurrentHashMap<>();
	public static final Map<Slot, Player> SLOT_OWNER = Collections.synchronizedMap(new WeakHashMap<>());
	
	
	// Added to the button of container clicks; the highest vanilla button is 40 (swap with offhand)
	public static final int NO_SLOT_RESTRICTIONS_FLAG = 0b01000000;
	public static final Map<Player, Boolean> NO_SLOT_RESTRICTIONS_PLAYERS = Collections.synchronizedMap(new WeakHashMap<>());
	
	public static boolean isNoSlotRestrictions(ServerPlayer player) {
		return ServerMVMisc.hasPermissionLevel(player, 2) && NO_SLOT_RESTRICTIONS_PLAYERS.getOrDefault(player, false);
	}
	
}
