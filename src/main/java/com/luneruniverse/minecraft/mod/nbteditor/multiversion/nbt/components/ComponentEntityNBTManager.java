package com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.components;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.Attempt;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.NBTManager;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

public class ComponentEntityNBTManager implements NBTManager<Entity> {

	@Override
	public Attempt<CompoundTag> trySerialize(Entity subject) {
		TagValueOutput view = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, subject.registryAccess());
		view.putString("id", EntityType.getKey(subject.getType()).toString());
		subject.saveWithoutId(view);
		return new Attempt<>(view.buildResult());
	}

	@Override
	public boolean hasNbt(Entity subject) {
		return true;
	}
	@Override
	public CompoundTag getNbt(Entity subject) {
		TagValueOutput view = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, subject.registryAccess());
		subject.saveWithoutId(view);
		return view.buildResult();
	}
	@Override
	public CompoundTag getOrCreateNbt(Entity subject) {
		return getNbt(subject);
	}
	@Override
	public void setNbt(Entity subject, CompoundTag nbt) {
		subject.load(TagValueInput.create(ProblemReporter.DISCARDING, subject.registryAccess(), nbt));
	}

}
