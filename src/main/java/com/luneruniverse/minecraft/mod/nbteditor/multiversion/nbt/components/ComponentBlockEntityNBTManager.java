package com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.components;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.DynamicRegistryManagerHolder;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.Attempt;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.NBTManager;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueInput;

public class ComponentBlockEntityNBTManager implements NBTManager<BlockEntity> {

	@Override
	public Attempt<CompoundTag> trySerialize(BlockEntity subject) {
		return new Attempt<>(subject.saveWithFullMetadata(DynamicRegistryManagerHolder.get()));
	}

	@Override
	public boolean hasNbt(BlockEntity subject) {
		return true;
	}
	@Override
	public CompoundTag getNbt(BlockEntity subject) {
		return subject.saveWithoutMetadata(DynamicRegistryManagerHolder.get());
	}
	@Override
	public CompoundTag getOrCreateNbt(BlockEntity subject) {
		return getNbt(subject);
	}
	@Override
	public void setNbt(BlockEntity subject, CompoundTag nbt) {
		subject.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, DynamicRegistryManagerHolder.get(), nbt));
	}

}
