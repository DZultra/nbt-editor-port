package com.luneruniverse.minecraft.mod.nbteditor.screens.containers;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class LockableSlot extends Slot {
	
	private static final Set<Thread> UNLOCKED_THREADS = Collections.synchronizedSet(new HashSet<>());
	public static void unlockDuring(Runnable callback) {
		UNLOCKED_THREADS.add(Thread.currentThread());
		try {
			callback.run();
		} finally {
			UNLOCKED_THREADS.remove(Thread.currentThread());
		}
	}
	
	public LockableSlot(Slot slot) {
		super(slot.container, slot.getContainerSlot(), slot.x, slot.y, slot.getSection());
		this.index = slot.index;
	}
	
	private boolean isBlocked() {
		if (UNLOCKED_THREADS.contains(Thread.currentThread()))
			return false;
		
		if (MainUtil.client.gui.screen() instanceof ClientHandledScreen clientHandledScreen) {
			if (clientHandledScreen.getLockedSlotsInfo().isBlocked(this, false))
				return true;
		}
		return false;
	}
	
	@Override
	public boolean mayPlace(ItemStack stack) {
		if (isBlocked())
			return false;
		return super.mayPlace(stack);
	}
	
	@Override
	public boolean mayPickup(Player playerEntity) {
		if (isBlocked())
			return false;
		return super.mayPickup(playerEntity);
	}
	
	// Prevent quick moving identical items into slot
	@Override
	public int getMaxStackSize() {
		if (isBlocked())
			return getItem().getCount();
		return super.getMaxStackSize();
	}
	
}
