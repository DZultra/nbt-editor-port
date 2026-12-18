package com.luneruniverse.minecraft.mod.nbteditor.containers;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;

public interface NonItemNBTContainerIO {
	/**
	 * @param nbt May be null, which should result in 0 if it is not possible to determine the max size
	 */
	public int getMaxNBTSize(CompoundTag nbt, SourceContainerType source);
	public default boolean isNBTReadable(CompoundTag nbt, SourceContainerType source) {
		return true;
	}
	public ItemStack[] readNBT(CompoundTag container, SourceContainerType source);
	public int writeNBT(CompoundTag container, ItemStack[] contents, SourceContainerType source);
	public default int getWrittenNBTSlotIndex(CompoundTag container, ItemStack[] contents, int slot, SourceContainerType source) {
		return slot;
	}
	
	public default NBTContainerIO withItemSupport(String defaultEntityId) {
		return new NBTContainerIO() {
			@Override
			public int getMaxNBTSize(CompoundTag nbt, SourceContainerType source) {
				return NonItemNBTContainerIO.this.getMaxNBTSize(nbt, source);
			}
			@Override
			public boolean isNBTReadable(CompoundTag nbt, SourceContainerType source) {
				return NonItemNBTContainerIO.this.isNBTReadable(nbt, source);
			}
			@Override
			public ItemStack[] readNBT(CompoundTag container, SourceContainerType source) {
				return NonItemNBTContainerIO.this.readNBT(container, source);
			}
			@Override
			public int writeNBT(CompoundTag container, ItemStack[] contents, SourceContainerType source) {
				return NonItemNBTContainerIO.this.writeNBT(container, contents, source);
			}
			@Override
			public int getWrittenNBTSlotIndex(CompoundTag container, ItemStack[] contents, int slot, SourceContainerType source) {
				return NonItemNBTContainerIO.this.getWrittenNBTSlotIndex(container, contents, slot, source);
			}
			
			@Override
			public String getDefaultEntityId() {
				return defaultEntityId;
			}
		};
	}
	public default NBTContainerIO withItemSupport(BlockEntityType<?> block) {
		return withItemSupport(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(block).toString());
	}
	public default NBTContainerIO withItemSupport(EntityType<?> entity) {
		return withItemSupport(EntityType.getKey(entity).toString());
	}
}
