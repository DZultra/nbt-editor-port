package com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public interface MVItemStackParent {
	public default boolean manager$hasCustomName() {
		throw new RuntimeException("Missing implementation for MVItemStackParent#manager$hasCustomName");
	}
	public default ItemStack manager$setCustomName(Component name) {
		throw new RuntimeException("Missing implementation for MVItemStackParent#manager$setCustomName");
	}
	
}
