package com.luneruniverse.minecraft.mod.nbteditor.containers;

import com.luneruniverse.minecraft.mod.nbteditor.localnbt.LocalEntity;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVMisc;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.TagNames;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public class SpawnEggContainerIO implements ItemContainerIO {
	
	@Override
	public int getMaxItemSize(ItemStack item) {
		if (item == null)
			return 0;
		CompoundTag nbt = item.manager$getNbt();
		CompoundTag entityTag = (nbt == null ? new CompoundTag() : nbt.getCompound(TagNames.ENTITY_TAG).orElse(new CompoundTag()));
		return ContainerIO.getMaxSize(new LocalEntity(MVMisc.getEntityType(item), entityTag));
	}

	@Override
	public boolean isItemReadable(ItemStack item) {
		CompoundTag nbt = item.manager$getNbt();
		CompoundTag entityTag = (nbt == null ? new CompoundTag() : nbt.getCompound(TagNames.ENTITY_TAG).orElse(new CompoundTag()));
		return ContainerIO.isContainer(new LocalEntity(MVMisc.getEntityType(item), entityTag));
	}

	@Override
	public ItemStack[] readItem(ItemStack container) {
		CompoundTag nbt = container.manager$getNbt();
		CompoundTag entityTag = (nbt == null ? new CompoundTag() : nbt.getCompound(TagNames.ENTITY_TAG).orElse(new CompoundTag()));
		return ContainerIO.read(new LocalEntity(MVMisc.getEntityType(container), entityTag));
	}

	@Override
	public int writeItem(ItemStack container, ItemStack[] contents) {
		LocalEntity entity = new LocalEntity(MVMisc.getEntityType(container),
				container.manager$getOrCreateNbt().getCompound(TagNames.ENTITY_TAG).orElse(new CompoundTag()));
		int output = ContainerIO.write(entity, contents);
		container.manager$modifyNbt(nbt -> nbt.put(TagNames.ENTITY_TAG, MainUtil.fillId(entity.getNBT(), entity.getId().toString())));
		return output;
	}

	@Override
	public int getWrittenItemSlotIndex(ItemStack container, ItemStack[] contents, int slot) {
		LocalEntity entity = new LocalEntity(MVMisc.getEntityType(container),
				container.manager$getOrCreateNbt().getCompound(TagNames.ENTITY_TAG).orElse(new CompoundTag()));
		return ContainerIO.getWrittenSlotIndex(entity, contents, slot);
	}
	
}
