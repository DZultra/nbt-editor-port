package com.luneruniverse.minecraft.mod.nbteditor.containers;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class EquipmentContainerIO implements NonItemNBTContainerIO {
	
	private final SpecificItemsContainerIO slots;
	
	public EquipmentContainerIO(String... slots) {
		this.slots = new SpecificItemsContainerIO(slots);
	}
	
	@Override
	public int getMaxNBTSize(CompoundTag nbt, SourceContainerType source) {
		return slots.getMaxNBTSize(nbt, source);
	}
	
	@Override
	public ItemStack[] readNBT(CompoundTag container, SourceContainerType source) {
		return slots.readNBT(container.getCompoundOrEmpty("equipment"), source);
	}
	
	@Override
	public int writeNBT(CompoundTag container, ItemStack[] contents, SourceContainerType source) {
		CompoundTag equipment = container.getCompoundOrEmpty("equipment");
		int output = slots.writeNBT(equipment, contents, source);
		container.put("equipment", equipment);
		return output;
	}
	
}
