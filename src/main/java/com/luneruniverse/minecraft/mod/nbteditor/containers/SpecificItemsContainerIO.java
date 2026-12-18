package com.luneruniverse.minecraft.mod.nbteditor.containers;

import java.util.stream.Stream;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.NBTManagers;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

public class SpecificItemsContainerIO implements NonItemNBTContainerIO {
	
	private final String[] keys;
	
	public SpecificItemsContainerIO(String... keys) {
		this.keys = keys;
	}
	
	private ItemStack readKey(CompoundTag container, String key) {
		if (!container.contains(key) || container.get(key).getId() != Tag.TAG_COMPOUND)
			return null;
		return NBTManagers.ITEM.deserialize(container.getCompound(key).orElse(new CompoundTag()), true);
	}
	private void writeKey(CompoundTag container, String key, ItemStack item) {
		if (item == null || item.isEmpty())
			container.remove(key);
		else
			container.put(key, item.manager$serialize(true));
	}
	
	@Override
	public int getMaxNBTSize(CompoundTag nbt, SourceContainerType source) {
		return keys.length;
	}
	
	@Override
	public ItemStack[] readNBT(CompoundTag container, SourceContainerType source) {
		return Stream.of(keys).map(key -> readKey(container, key)).toArray(ItemStack[]::new);
	}
	
	@Override
	public int writeNBT(CompoundTag container, ItemStack[] contents, SourceContainerType source) {
		for (int i = 0; i < keys.length; i++) {
			ItemStack item = null;
			if (i < contents.length)
				item = contents[i];
			writeKey(container, keys[i], item);
		}
		
		return keys.length;
	}
	
}
