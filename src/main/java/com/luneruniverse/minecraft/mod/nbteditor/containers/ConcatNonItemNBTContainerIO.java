package com.luneruniverse.minecraft.mod.nbteditor.containers;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class ConcatNonItemNBTContainerIO implements NonItemNBTContainerIO {
	
	private final NonItemNBTContainerIO[] nbtIOs;
	
	public ConcatNonItemNBTContainerIO(NonItemNBTContainerIO... nbtIOs) {
		this.nbtIOs = nbtIOs;
	}
	
	@Override
	public int getMaxNBTSize(CompoundTag nbt, SourceContainerType source) {
		int total = 0;
		for (NonItemNBTContainerIO nbtIO : nbtIOs) {
			int size = nbtIO.getMaxNBTSize(nbt, source);
			if (size == 0)
				return 0;
			total += size;
		}
		return total;
	}
	
	@Override
	public boolean isNBTReadable(CompoundTag nbt, SourceContainerType source) {
		for (NonItemNBTContainerIO nbtIO : nbtIOs) {
			if (!nbtIO.isNBTReadable(nbt, source))
				return false;
		}
		return true;
	}
	
	@Override
	public ItemStack[] readNBT(CompoundTag container, SourceContainerType source) {
		List<ItemStack> output = new ArrayList<>();
		for (NonItemNBTContainerIO nbtIO : nbtIOs) {
			for (ItemStack item : nbtIO.readNBT(container, source))
				output.add(item);
		}
		return output.toArray(ItemStack[]::new);
	}
	
	@Override
	public int writeNBT(CompoundTag container, ItemStack[] contents, SourceContainerType source) {
		int total = 0;
		for (NonItemNBTContainerIO nbtIO : nbtIOs) {
			int numWritten = nbtIO.writeNBT(container, contents, source);
			if (numWritten >= contents.length)
				contents = new ItemStack[0];
			else {
				ItemStack[] temp = new ItemStack[contents.length - numWritten];
				System.arraycopy(contents, numWritten, temp, 0, temp.length);
				contents = temp;
			}
			total += numWritten;
		}
		return total;
	}
	
	@Override
	public int getWrittenNBTSlotIndex(CompoundTag container, ItemStack[] contents, int slot, SourceContainerType source) {
		CompoundTag tempContainer = container.copy();
		
		int total = 0;
		for (NonItemNBTContainerIO nbtIO : nbtIOs) {
			int numWritten = nbtIO.writeNBT(tempContainer, contents, source);
			if (slot < total + numWritten)
				return nbtIO.getWrittenNBTSlotIndex(container, contents, slot - total, source) + total;
			if (numWritten >= contents.length)
				contents = new ItemStack[0];
			else {
				ItemStack[] temp = new ItemStack[contents.length - numWritten];
				System.arraycopy(contents, numWritten, temp, 0, temp.length);
				contents = temp;
			}
			total += numWritten;
		}
		throw new IllegalArgumentException("Slot is never written: " + slot);
	}
	
}
