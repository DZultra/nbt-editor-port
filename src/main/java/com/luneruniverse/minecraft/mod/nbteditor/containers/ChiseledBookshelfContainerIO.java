package com.luneruniverse.minecraft.mod.nbteditor.containers;

import java.util.Map;

import com.luneruniverse.minecraft.mod.nbteditor.localnbt.LocalBlock;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.ItemTagReferences;
import com.luneruniverse.minecraft.mod.nbteditor.util.BlockStateProperties;

import net.minecraft.world.item.ItemStack;

/**
 * Patches MC-48453
 */
public class ChiseledBookshelfContainerIO extends BlockEntityTagContainerIO {
	
	public ChiseledBookshelfContainerIO() {
		super(new ConstSizeContainerIO(6));
	}
	
	@Override
	public int writeItem(ItemStack container, ItemStack[] contents) {
		int output = super.writeItem(container, contents);
		
		contents = readItem(container);
		Map<String, String> blockStates = ItemTagReferences.BLOCK_STATE.get(container);
		for (int i = 0; i < 6; i++) {
			String state = "slot_" + i + "_occupied";
			if (contents[i] != null && !contents[i].isEmpty())
				blockStates.put(state, "true");
			else
				blockStates.remove(state);
		}
		ItemTagReferences.BLOCK_STATE.set(container, blockStates);
		
		return output;
	}
	
	@Override
	public int writeBlock(LocalBlock container, ItemStack[] contents) {
		int output = super.writeBlock(container, contents);
		
		contents = readBlock(container);
		BlockStateProperties state = container.getState();
		for (int i = 0; i < 6; i++)
			state.setValue("slot_" + i + "_occupied", contents[i] != null && !contents[i].isEmpty() ? "true" : "false");
		
		return output;
	}
	
}
