package com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.components;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.luneruniverse.minecraft.mod.nbteditor.misc.MixinLink;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.DynamicRegistryManagerHolder;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IdentifierInst;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVMisc;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.Attempt;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.nbt.DeserializableNBTManager;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

public class ComponentItemNBTManager implements DeserializableNBTManager<ItemStack> {
	
	@Override
	public Attempt<CompoundTag> trySerialize(ItemStack subject) {
		if (subject.isEmpty())
			return new Attempt<>(new CompoundTag());
		
		DataResult<Tag> result = ItemStack.CODEC.encodeStart(
				DynamicRegistryManagerHolder.get().createSerializationContext(NbtOps.INSTANCE), subject);
		return new Attempt<>(
				result.resultOrPartial().map(nbt -> (CompoundTag) nbt.copy()),
				result.error().map(DataResult.Error::message).orElse(null));
	}
	@Override
	public Attempt<ItemStack> tryDeserialize(CompoundTag nbt) {
		if (nbt.contains("id") && nbt.get("id").getId() == Tag.TAG_STRING &&
				IdentifierInst.of(nbt.getString("id").orElse("")).equals(IdentifierInst.of("minecraft", "air")))
			return new Attempt<>(ItemStack.EMPTY);
		if (nbt.contains("count") && nbt.get("count").getId() == Tag.TAG_INT && nbt.getInt("count").orElse(0) <= 0)
			return new Attempt<>(ItemStack.EMPTY);
		
		DataResult<Pair<ItemStack, Tag>> result = ItemStack.OPTIONAL_CODEC.decode(
				DynamicRegistryManagerHolder.get().createSerializationContext(NbtOps.INSTANCE), nbt.copy());
		return new Attempt<>(
				result.resultOrPartial().map(Pair::getFirst).map(item -> {
					if (item.has(DataComponents.MAX_DAMAGE) && item.getOrDefault(DataComponents.MAX_STACK_SIZE, 1) > 1)
						item.remove(DataComponents.MAX_DAMAGE);
					return item;
				}),
				result.error().map(DataResult.Error::message).orElse(null));
	}
	
	@Override
	public boolean hasNbt(ItemStack subject) {
		return !subject.getComponentsPatch().isEmpty();
	}
	@Override
	public CompoundTag getNbt(ItemStack subject) {
		return (CompoundTag) DataComponentPatch.CODEC.encodeStart(
				DynamicRegistryManagerHolder.get().createSerializationContext(NbtOps.INSTANCE), subject.getComponentsPatch()).getOrThrow().copy();
	}
	@Override
	public CompoundTag getOrCreateNbt(ItemStack subject) {
		return getNbt(subject);
	}
	@Override
	public void setNbt(ItemStack subject, CompoundTag nbt) {
		DataComponentPatch components = DataComponentPatch.CODEC.decode(
				DynamicRegistryManagerHolder.get().createSerializationContext(NbtOps.INSTANCE), nbt.copy()).getPartialOrThrow().getFirst();
		Map<DataComponentType<?>, Optional<?>> changes = MVMisc.getComponentChanges(components);
		Optional<?> maxDamage = changes.get(DataComponents.MAX_DAMAGE);
		Optional<?> maxStackSize = changes.get(DataComponents.MAX_STACK_SIZE);
		if (maxDamage != null && maxDamage.isPresent() &&
				(maxStackSize == null ?
						subject.getPrototype().get(DataComponents.MAX_STACK_SIZE) > 1 :
						maxStackSize.isPresent() && (Integer) maxStackSize.get() > 1)) {
			components = components.forget(component -> component == DataComponents.MAX_DAMAGE);
		}
		MixinLink.setChanges(subject, components);
	}
	
	@Override
	public String getNbtString(ItemStack subject) {
		List<String> components = new ArrayList<>();
		MVMisc.getComponentChanges(subject.getComponentsPatch()).forEach((component, value) -> {
			if (value.isPresent())
				components.add(component + "=" + encodeComponent(component, value.get()).getPartialOrThrow());
			else
				components.add("!" + component);
		});
		return "[" + String.join(",", components) + "]";
	}
	@SuppressWarnings("unchecked")
	private <T> DataResult<Tag> encodeComponent(DataComponentType<T> component, Object value) {
		return component.codecOrThrow().encodeStart(
				DynamicRegistryManagerHolder.get().createSerializationContext(NbtOps.INSTANCE), (T) value);
	}
	
}
