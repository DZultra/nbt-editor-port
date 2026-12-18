package com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt;

import net.minecraft.nbt.CompoundTag;

public interface DeserializableNBTManager<T> extends NBTManager<T> {
	public Attempt<T> tryDeserialize(CompoundTag nbt);
	public default T deserialize(CompoundTag nbt, boolean requireSuccess) {
		Attempt<T> attempt = tryDeserialize(nbt);
		return requireSuccess ? attempt.getSuccessOrThrow() : attempt.getAttemptOrThrow();
	}
}
