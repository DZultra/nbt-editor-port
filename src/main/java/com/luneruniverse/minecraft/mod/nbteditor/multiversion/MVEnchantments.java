package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.ItemTagReferences;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.specific.data.Enchants;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

public class MVEnchantments {
	
	// Enchantments are defined by data packs, so the instance depends on the current registry manager
	public static Enchantment getLoyalty() {
		return MVRegistry.getEnchantmentRegistry().get(Enchantments.LOYALTY.identifier());
	}
	public static Enchantment getFireAspect() {
		return MVRegistry.getEnchantmentRegistry().get(Enchantments.FIRE_ASPECT.identifier());
	}
	
	public static boolean isCursed(Enchantment enchant) {
		return MVRegistry.getEnchantmentRegistry().getInternalValue().wrapAsHolder(enchant).is(EnchantmentTags.CURSE);
	}
	
	public static void addEnchantment(ItemStack item, Enchantment enchant, int level) {
		Enchants enchants = ItemTagReferences.ENCHANTMENTS.get(item);
		enchants.addEnchant(enchant, level);
		ItemTagReferences.ENCHANTMENTS.set(item, enchants);
	}
	
	public static Component getEnchantmentName(Enchantment enchant) {
		ChatFormatting color = (isCursed(enchant) ? ChatFormatting.RED : ChatFormatting.GRAY);
		MutableComponent output = enchant.description().copy();
		ComponentUtils.mergeStyles(output, Style.EMPTY.withColor(color));
		return output;
	}
	
}
