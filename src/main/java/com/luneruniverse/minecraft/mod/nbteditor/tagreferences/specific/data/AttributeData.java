package com.luneruniverse.minecraft.mod.nbteditor.tagreferences.specific.data;

import java.util.Optional;
import java.util.UUID;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IdentifierInst;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.TextInst;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.specific.data.AttributeData.AttributeModifierData.Operation;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.specific.data.AttributeData.AttributeModifierData.Slot;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public record AttributeData(Attribute attribute, double value, Optional<AttributeModifierData> modifierData) {
	
	public static record AttributeModifierData(Operation operation, Slot slot, Identifier id) {
		
		public enum Operation {
			ADD("nbteditor.attributes.operation.add"),
			ADD_MULTIPLIED_BASE("nbteditor.attributes.operation.add_multiplied_base"),
			ADD_MULTIPLIED_TOTAL("nbteditor.attributes.operation.add_multiplied_total");
			
			public static Operation fromMinecraft(net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation operation) {
				return switch (operation) {
					case ADD_VALUE -> ADD;
					case ADD_MULTIPLIED_BASE -> ADD_MULTIPLIED_BASE;
					case ADD_MULTIPLIED_TOTAL -> ADD_MULTIPLIED_TOTAL;
				};
			}
			
			private final Component name;
			private Operation(String key) {
				this.name = TextInst.translatable(key);
			}
			public net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation toMinecraft() {
				return switch (this) {
					case ADD -> net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE;
					case ADD_MULTIPLIED_BASE -> net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
					case ADD_MULTIPLIED_TOTAL -> net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
				};
			}
			@Override
			public String toString() {
				return name.getString();
			}
		}
		
		public enum Slot {
			ANY("nbteditor.attributes.slot.any"),
			HAND("nbteditor.attributes.slot.hand"),
			MAINHAND("nbteditor.attributes.slot.mainhand"),
			OFFHAND("nbteditor.attributes.slot.offhand"),
			ARMOR("nbteditor.attributes.slot.armor"),
			HEAD("nbteditor.attributes.slot.head"),
			CHEST("nbteditor.attributes.slot.chest"),
			LEGS("nbteditor.attributes.slot.legs"),
			FEET("nbteditor.attributes.slot.feet"),
			BODY("nbteditor.attributes.slot.body"),
			SADDLE("nbteditor.attributes.slot.saddle");
			
			public static Slot fromMinecraft(EquipmentSlotGroup slot) {
				return switch (slot) {
					case ANY -> ANY;
					case HAND -> HAND;
					case MAINHAND -> MAINHAND;
					case OFFHAND -> OFFHAND;
					case ARMOR -> ARMOR;
					case HEAD -> HEAD;
					case CHEST -> CHEST;
					case LEGS -> LEGS;
					case FEET -> FEET;
					case BODY -> BODY;
					case SADDLE -> SADDLE;
				};
			}
			private final Component name;
			private Slot(String key) {
				this.name = TextInst.translatable(key);
			}
			public EquipmentSlotGroup toMinecraft() {
				return switch (this) {
					case ANY -> EquipmentSlotGroup.ANY;
					case HAND -> EquipmentSlotGroup.HAND;
					case MAINHAND -> EquipmentSlotGroup.MAINHAND;
					case OFFHAND -> EquipmentSlotGroup.OFFHAND;
					case ARMOR -> EquipmentSlotGroup.ARMOR;
					case HEAD -> EquipmentSlotGroup.HEAD;
					case CHEST -> EquipmentSlotGroup.CHEST;
					case LEGS -> EquipmentSlotGroup.LEGS;
					case FEET -> EquipmentSlotGroup.FEET;
					case BODY -> EquipmentSlotGroup.BODY;
					case SADDLE -> EquipmentSlotGroup.SADDLE;
				};
			}
			@Override
			public String toString() {
				return name.getString();
			}
		}
		
		public static Identifier randomId() {
			return IdentifierInst.of("minecraft", UUID.randomUUID().toString());
		}
		
		
		public static AttributeModifierData fromMinecraft(AttributeModifier modifier, EquipmentSlotGroup slot) {
			return new AttributeModifierData(
					Operation.fromMinecraft(modifier.operation()),
					Slot.fromMinecraft(slot),
					modifier.id());
		}
		
		public AttributeModifier toMinecraft(double value) {
			return new AttributeModifier(id, value, operation.toMinecraft());
		}
		
	}
	
	public static AttributeData fromComponentEntry(ItemAttributeModifiers.Entry entry) {
		return new AttributeData(
				entry.attribute().value(),
				entry.modifier().amount(),
				Optional.of(AttributeModifierData.fromMinecraft(entry.modifier(), entry.slot())));
	}
	
	public AttributeData(Attribute attribute, double value) {
		this(attribute, value, Optional.empty());
	}
	public AttributeData(Attribute attribute, double value, Operation operation, Slot slot, Identifier id) {
		this(attribute, value, Optional.of(new AttributeModifierData(operation, slot, id)));
	}
	
	public ItemAttributeModifiers.Entry toComponentEntry() {
		return new ItemAttributeModifiers.Entry(
				BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute),
				modifierData.get().toMinecraft(value),
				modifierData.get().slot().toMinecraft());
	}
	
}
