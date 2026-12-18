package com.luneruniverse.minecraft.mod.nbteditor.tagreferences.specific.data;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.TextInst;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.general.TagReference;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TooltipDisplay;

public enum HideFlag implements TagReference<Boolean, ItemStack> {
	ENCHANTMENTS("enchantments", DataComponents.ENCHANTMENTS),
	ATTRIBUTE_MODIFIERS("attribute_modifiers", DataComponents.ATTRIBUTE_MODIFIERS),
	UNBREAKABLE("unbreakable", DataComponents.UNBREAKABLE),
	CAN_BREAK("can_break", DataComponents.CAN_BREAK),
	CAN_PLACE_ON("can_place_on", DataComponents.CAN_PLACE_ON),
	// the components that minecraft:hide_additional_tooltip used to hide
	MISC("misc",
			DataComponents.BANNER_PATTERNS,
			DataComponents.BEES,
			DataComponents.BLOCK_ENTITY_DATA,
			DataComponents.BLOCK_STATE,
			DataComponents.BUNDLE_CONTENTS,
			DataComponents.CHARGED_PROJECTILES,
			DataComponents.CONTAINER,
			DataComponents.CONTAINER_LOOT,
			DataComponents.FIREWORK_EXPLOSION,
			DataComponents.FIREWORKS,
			DataComponents.INSTRUMENT,
			DataComponents.MAP_ID,
			DataComponents.PAINTING_VARIANT,
			DataComponents.POT_DECORATIONS,
			DataComponents.POTION_CONTENTS,
			DataComponents.TROPICAL_FISH_PATTERN,
			DataComponents.WRITTEN_BOOK_CONTENT),
	DYED_COLOR("dyed_color", DataComponents.DYED_COLOR),
	TOOLTIP("tooltip"),
	STORED_ENCHANTMENTS("stored_enchantments", DataComponents.STORED_ENCHANTMENTS),
	TRIM("trim", DataComponents.TRIM),
	JUKEBOX_PLAYABLE("jukebox_playable", DataComponents.JUKEBOX_PLAYABLE);
	
	private final Component text;
	private final DataComponentType<?>[] components;
	
	private HideFlag(String key, DataComponentType<?>... components) {
		this.text = TextInst.translatable("nbteditor.hide_flags." + key);
		this.components = components;
	}
	
	public Component getText() {
		return text;
	}
	
	@Override
	public Boolean get(ItemStack object) {
		TooltipDisplay display = object.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
		if (this == TOOLTIP)
			return display.hideTooltip();
		
		for (DataComponentType<?> component : components) {
			if (!display.hiddenComponents().contains(component))
				return false;
		}
		return true;
	}
	@Override
	public void set(ItemStack object, Boolean value) {
		boolean hidden = (value != null && value);
		TooltipDisplay display = object.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
		if (this == TOOLTIP)
			display = new TooltipDisplay(display.splitLines(), hidden, display.hiddenComponents());
		for (DataComponentType<?> component : components)
			display = display.withHidden(component, hidden);
		
		object.set(DataComponents.TOOLTIP_DISPLAY, display.equals(TooltipDisplay.DEFAULT) ? null : display);
	}
}
