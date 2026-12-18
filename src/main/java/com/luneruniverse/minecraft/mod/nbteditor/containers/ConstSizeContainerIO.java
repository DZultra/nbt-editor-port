package com.luneruniverse.minecraft.mod.nbteditor.containers;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.NBTManagers;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

public class ConstSizeContainerIO implements NBTContainerIO {
	
	private final int numItems;
	
	public ConstSizeContainerIO(int numItems) {
		this.numItems = numItems;
	}
	
	@Override
	public String getDefaultEntityId() {
		return null;
	}
	
	@Override
	public int getMaxNBTSize(CompoundTag nbt, SourceContainerType source) {
		return numItems;
	}
	
	@Override
	public ItemStack[] readNBT(CompoundTag container, SourceContainerType source) {
		boolean itemComponent = source == SourceContainerType.ITEM;

		ItemStack[] items = new ItemStack[numItems];
		ListTag itemsNbt = container.getListOrEmpty(itemComponent ? "minecraft:container" : "Items");
		for (Tag itemNbtElement : itemsNbt) {
			CompoundTag itemNbt = (CompoundTag) itemNbtElement;
			int slot = itemNbt.getIntOr(itemComponent ? "slot" : "Slot", 0);
			if (slot < 0 || slot >= numItems)
				continue;
			items[slot] = NBTManagers.ITEM.deserialize(itemComponent ? itemNbt.getCompound("item").orElse(new CompoundTag()) : itemNbt, true);
		}
		return items;
	}
	
	@Override
	public int writeNBT(CompoundTag container, ItemStack[] contents, SourceContainerType source) {
		boolean itemComponent = source == SourceContainerType.ITEM;
		
		ListTag itemsNbt = new ListTag();
		for (int i = 0; i < contents.length; i++) {
			ItemStack item = contents[i];
			if (item == null || item.isEmpty())
				continue;
			CompoundTag itemNbt = item.manager$serialize(true);
			if (itemComponent) {
				CompoundTag wrapper = new CompoundTag();
				wrapper.put("item", itemNbt);
				itemNbt = wrapper;
			}
			String slotKey = (itemComponent ? "slot" : "Slot");
			if (i < 128)
				itemNbt.putByte(slotKey, (byte) i);
			else
				itemNbt.putInt(slotKey, i);
			itemsNbt.add(itemNbt);
		}
		container.put(itemComponent ? "minecraft:container" : "Items", itemsNbt);
		
		return numItems;
	}
	
}
