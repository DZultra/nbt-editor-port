package com.luneruniverse.minecraft.mod.nbteditor.multiversion.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.IntegratedNBTManager;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.MVItemStackParent;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.NBTManagers;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

@Mixin(ItemStack.class)
public class ItemStackMixin implements IntegratedNBTManager, MVItemStackParent {
	@Override
	public CompoundTag manager$serialize(boolean requireSuccess) {
		return NBTManagers.ITEM.serialize((ItemStack) (Object) this, requireSuccess);
	}
	
	@Override
	public boolean manager$hasNbt() {
		return NBTManagers.ITEM.hasNbt((ItemStack) (Object) this);
	}
	@Override
	public CompoundTag manager$getNbt() {
		return NBTManagers.ITEM.getNbt((ItemStack) (Object) this);
	}
	@Override
	public CompoundTag manager$getOrCreateNbt() {
		return NBTManagers.ITEM.getOrCreateNbt((ItemStack) (Object) this);
	}
	@Override
	public void manager$setNbt(CompoundTag nbt) {
		NBTManagers.ITEM.setNbt((ItemStack) (Object) this, nbt);
	}
	
	@Override
	public boolean manager$hasCustomName() {
		return ((ItemStack) (Object) this).has(DataComponents.CUSTOM_NAME);
	}
	@Override
	public ItemStack manager$setCustomName(Component name) {
		((ItemStack) (Object) this).set(DataComponents.CUSTOM_NAME, name);
		return (ItemStack) (Object) this;
	}
}
