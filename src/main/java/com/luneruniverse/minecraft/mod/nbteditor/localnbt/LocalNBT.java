package com.luneruniverse.minecraft.mod.nbteditor.localnbt;

import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public interface LocalNBT {
	public static Optional<LocalNBT> deserialize(CompoundTag nbt, int defaultDataVersion) {
		String type = nbt.getStringOr("type", "item");
		return Optional.ofNullable(switch (type) {
			case "item" -> LocalItemStack.deserialize(nbt, defaultDataVersion);
			case "block" -> LocalBlock.deserialize(nbt, defaultDataVersion);
			case "entity" -> LocalEntity.deserialize(nbt, defaultDataVersion);
			default -> null;
		});
	}
	
	@SuppressWarnings("unchecked")
	public static <T extends LocalNBT> T copy(T localNBT) {
		return (T) localNBT.copy();
	}
	
	/**
	 * Entities and blocks are rendered upside down in GUIs, so this flips them
	 */
	public static Quaternionf getIconRotation() {
		float spin = (float) (System.currentTimeMillis() % 2000 / 2000.0 * Math.PI * 2);
		return new Quaternionf().rotateZ((float) Math.PI).rotateX((float) (-Math.PI / 6)).rotateY(spin);
	}
	
	public default boolean isEmpty() {
		return isEmpty(getId());
	}
	public boolean isEmpty(Identifier id);
	
	public Component getName();
	public void setName(Component name);
	public String getDefaultName();
	
	public Identifier getId();
	public void setId(Identifier id);
	public Set<Identifier> getIdOptions();
	
	public CompoundTag getNBT();
	public void setNBT(CompoundTag nbt);
	public default CompoundTag getOrCreateNBT() {
		CompoundTag nbt = getNBT();
		if (nbt == null) {
			nbt = new CompoundTag();
			setNBT(nbt);
		}
		return nbt;
	}
	public default void modifyNBT(UnaryOperator<CompoundTag> modifier) {
		CompoundTag nbt = getNBT();
		if (nbt == null)
			nbt = new CompoundTag();
		setNBT(modifier.apply(nbt));
	}
	public default void modifyNBT(Consumer<CompoundTag> modifier) {
		modifyNBT(nbt -> {
			modifier.accept(nbt);
			return nbt;
		});
	}
	
	public void renderIcon(PoseStack matrices, int x, int y, float tickDelta);
	public Optional<ItemStack> toItem();
	public CompoundTag serialize();
	public Component toHoverableText();
	
	public LocalNBT copy();
	@Override
	public boolean equals(Object nbt);
}
