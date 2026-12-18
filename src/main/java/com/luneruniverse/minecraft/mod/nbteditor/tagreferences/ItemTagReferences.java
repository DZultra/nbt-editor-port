package com.luneruniverse.minecraft.mod.nbteditor.tagreferences;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVMisc;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.general.ComponentTagReference;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.general.TagReference;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.specific.EnchantsTagReference;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.specific.data.AttributeData;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.specific.data.CustomPotionContents;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.specific.data.Enchants;
import com.mojang.authlib.GameProfile;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.Filterable;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.level.block.entity.BlockEntityTypes;

public class ItemTagReferences {
	
	private static TagReference<CompoundTag, ItemStack> getComponentTagRefOfNBT(DataComponentType<CustomData> component) {
		return new ComponentTagReference<>(component,
				null,
				componentValue -> componentValue == null ? new CompoundTag() : componentValue.copyTag(),
				CustomData::of);
	}
	
	private static <T> TagReference<CompoundTag, ItemStack> getTypedComponentTagRef(DataComponentType<TypedEntityData<T>> component, Registry<T> types, T defaultType) {
		return new ComponentTagReference<>(component,
				null,
				componentValue -> {
					if (componentValue == null)
						return new CompoundTag();
					CompoundTag nbt = componentValue.copyTagWithoutId();
					nbt.putString("id", types.getKey(componentValue.type()).toString());
					return nbt;
				},
				nbt -> {
					Identifier id = Identifier.tryParse(nbt.getStringOr("id", ""));
					return TypedEntityData.of(types.getOptional(id).orElse(defaultType), nbt);
				});
	}
	
	public static final TagReference<CustomPotionContents, ItemStack> CUSTOM_POTION_CONTENTS = new ComponentTagReference<>(DataComponents.POTION_CONTENTS,
					() -> MVMisc.newPotionContentsComponent(Optional.empty(), Optional.empty(), List.of()),
					contents -> new CustomPotionContents(contents.customColor(), contents.customEffects()),
					contents -> MVMisc.newPotionContentsComponent(Optional.empty(), contents.color(), contents.effects()));
	
	public static final TagReference<Optional<String>, ItemStack> PROFILE_NAME = new ComponentTagReference<>(DataComponents.PROFILE,
					null,
					component -> component == null ? Optional.empty() : component.name(),
					name -> name.map(ResolvableProfile::createUnresolved).orElse(null));
	public static final TagReference<Optional<GameProfile>, ItemStack> PROFILE = new ComponentTagReference<>(DataComponents.PROFILE,
					null,
					profile -> Optional.ofNullable(profile).map(ResolvableProfile::partialProfile),
					profile -> profile.map(ResolvableProfile::createResolved).orElse(null));
	
	public static final TagReference<List<AttributeData>, ItemStack> ATTRIBUTES = new ComponentTagReference<>(DataComponents.ATTRIBUTE_MODIFIERS,
					() -> ItemAttributeModifiers.EMPTY,
					component -> component.modifiers().stream().map(AttributeData::fromComponentEntry).collect(Collectors.toList()),
					(component, list) -> new ItemAttributeModifiers(
							list.stream().map(AttributeData::toComponentEntry).toList()));
	
	public static final TagReference<List<String>, ItemStack> WRITABLE_BOOK_PAGES = new ComponentTagReference<>(DataComponents.WRITABLE_BOOK_CONTENT,
					() -> new WritableBookContent(List.of()),
					content -> content.pages().stream().map(Filterable::raw).collect(Collectors.toList()),
					pages -> new WritableBookContent(pages.stream().map(Filterable::passThrough).toList()));
	
	public static final TagReference<Boolean, ItemStack> UNBREAKABLE = ComponentTagReference.forExistance(DataComponents.UNBREAKABLE, () -> Unit.INSTANCE);
	
	public static final TagReference<CompoundTag, ItemStack> CUSTOM_DATA = getComponentTagRefOfNBT(DataComponents.CUSTOM_DATA);
	
	public static final TagReference<Map<String, String>, ItemStack> BLOCK_STATE = new ComponentTagReference<>(DataComponents.BLOCK_STATE,
					null,
					component -> component == null ? new HashMap<>() : new HashMap<>(component.properties()),
					BlockItemStateProperties::new);
	
	public static final TagReference<CompoundTag, ItemStack> BLOCK_ENTITY_DATA = getTypedComponentTagRef(
			DataComponents.BLOCK_ENTITY_DATA, BuiltInRegistries.BLOCK_ENTITY_TYPE, BlockEntityTypes.CHEST);
	
	public static final TagReference<CompoundTag, ItemStack> ENTITY_DATA = getTypedComponentTagRef(
			DataComponents.ENTITY_DATA, BuiltInRegistries.ENTITY_TYPE, EntityTypes.PIG);
	
	public static final TagReference<Enchants, ItemStack> ENCHANTMENTS = new EnchantsTagReference();
	
	public static final TagReference<List<Component>, ItemStack> LORE = new ComponentTagReference<>(DataComponents.LORE,
					() -> ItemLore.EMPTY,
					component -> new ArrayList<>(component.lines()),
					lore -> new ItemLore(lore.stream().limit(256).toList()));
	
}
