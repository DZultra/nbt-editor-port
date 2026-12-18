package com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt;

import java.util.function.Consumer;

import net.minecraft.nbt.CompoundTag;

/**
 * Convenience interface to avoid <code>NBTManagers.ITEM.getNbt(item)</code>
 */
public interface IntegratedNBTManager {
	public default CompoundTag manager$serialize(boolean requireSuccess) {
		throw new RuntimeException("Missing implementation for IntegratedNBTManager#manager$serialize");
	}
	
	public default boolean manager$hasNbt() {
		throw new RuntimeException("Missing implementation for IntegratedNBTManager#manager$hasNbt");
	}
	public default CompoundTag manager$getNbt() {
		throw new RuntimeException("Missing implementation for IntegratedNBTManager#manager$getNbt");
	}
	public default CompoundTag manager$getOrCreateNbt() {
		throw new RuntimeException("Missing implementation for IntegratedNBTManager#manager$getOrCreateNbt");
	}
	public default void manager$setNbt(CompoundTag nbt) {
		throw new RuntimeException("Missing implementation for IntegratedNBTManager#manager$setNbt");
	}
	
	public default void manager$modifyNbt(Consumer<CompoundTag> modifier) {
		CompoundTag nbt = manager$getOrCreateNbt();
		modifier.accept(nbt);
		manager$setNbt(nbt);
	}
	public default void manager$modifySubNbt(String tag, Consumer<CompoundTag> modifier) {
		CompoundTag nbt = manager$getOrCreateNbt();
		CompoundTag subNbt = nbt.getCompound(tag).orElse(new CompoundTag());
		modifier.accept(subNbt);
		nbt.put(tag, subNbt);
		manager$setNbt(nbt);
	}
}
