package com.luneruniverse.minecraft.mod.nbteditor.containers;

import java.util.Arrays;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.NBTManagers;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;

public class DynamicSizeContainerIO implements NonItemNBTContainerIO {
	
	private final String key;
	private final int maxSize;
	
	public DynamicSizeContainerIO(String key, int maxSize) {
		this.key = key;
		this.maxSize = maxSize;
	}
	
	@Override
	public int getMaxNBTSize(CompoundTag nbt, SourceContainerType source) {
		return maxSize;
	}
	
	@Override
	public boolean isNBTReadable(CompoundTag nbt, SourceContainerType source) {
		return nbt.getListOrEmpty(key).size() <= maxSize;
	}

	@Override
	public ItemStack[] readNBT(CompoundTag container, SourceContainerType source) {
		return container.getListOrEmpty(key).stream().limit(maxSize)
				.map(item -> NBTManagers.ITEM.deserialize((CompoundTag) item, true)).toArray(ItemStack[]::new);
	}
	
	@Override
	public int writeNBT(CompoundTag container, ItemStack[] contents, SourceContainerType source) {
		ListTag nbt = Arrays.stream(contents).limit(maxSize)
				.filter(item -> item != null && !item.isEmpty()).map(item -> item.manager$serialize(true))
				.collect(ListTag::new, ListTag::add, ListTag::addAll);
		container.put(key, nbt);
		return Math.min(contents.length, maxSize);
	}
	
	@Override
	public int getWrittenNBTSlotIndex(CompoundTag container, ItemStack[] contents, int slot, SourceContainerType source) {
		int output = slot;
		for (int i = 0; i < slot; i++) {
			if (contents[i] == null || contents[i].isEmpty())
				output--;
		}
		return output;
	}
	
}
