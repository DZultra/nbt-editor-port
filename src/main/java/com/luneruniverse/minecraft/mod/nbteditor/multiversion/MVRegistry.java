package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import java.util.Iterator;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;

public class MVRegistry<T> implements Iterable<T> {
	
	public static final MVRegistry<? extends Registry<?>> REGISTRIES = new MVRegistry<>(BuiltInRegistries.REGISTRY);
	public static final MVRegistry<MenuType<?>> SCREEN_HANDLER = new MVRegistry<>(BuiltInRegistries.MENU);
	public static final MVRegistry<Item> ITEM = new MVRegistry<>(BuiltInRegistries.ITEM);
	public static final MVRegistry<Block> BLOCK = new MVRegistry<>(BuiltInRegistries.BLOCK);
	public static final MVRegistry<EntityType<?>> ENTITY_TYPE = new MVRegistry<>(BuiltInRegistries.ENTITY_TYPE);
	public static final MVRegistry<Attribute> ATTRIBUTE = new MVRegistry<>(BuiltInRegistries.ATTRIBUTE);
	public static final MVRegistry<Potion> POTION = new MVRegistry<>(BuiltInRegistries.POTION);
	public static final MVRegistry<MobEffect> STATUS_EFFECT = new MVRegistry<>(BuiltInRegistries.MOB_EFFECT);
	
	private static MVRegistry<Enchantment> ENCHANTMENT;
	public static MVRegistry<Enchantment> getEnchantmentRegistry() {
		Registry<Enchantment> registry = DynamicRegistryManagerHolder.getManager().lookupOrThrow(Registries.ENCHANTMENT);
		MVRegistry<Enchantment> output = ENCHANTMENT;
		if (output == null || output.getInternalValue() != registry)
			ENCHANTMENT = output = new MVRegistry<>(registry);
		return output;
	}
	
	public static <V, T extends V> T register(MVRegistry<V> registry, Identifier id, T entry) {
		return Registry.register(registry.value, id, entry);
	}
	
	
	private final Registry<T> value;
	
	private MVRegistry(Registry<T> value) {
		this.value = value;
	}
	
	public Registry<T> getInternalValue() {
		return value;
	}
	
	@Override
	public Iterator<T> iterator() {
		return value.iterator();
	}
	
	public Optional<T> getOrEmpty(Identifier id) {
		return value.getOptional(id);
	}
	
	public Identifier getId(T entry) {
		return value.getKey(entry);
	}
	
	public T get(Identifier id) {
		return value.getValue(id);
	}
	
	public Set<Identifier> getIds() {
		return value.keySet();
	}
	
	public Set<Map.Entry<Identifier, T>> getEntrySet() {
		return value.entrySet().stream().map(entry -> Map.entry(entry.getKey().identifier(), entry.getValue()))
				.collect(Collectors.toUnmodifiableSet());
	}
	
	public boolean containsId(Identifier id) {
		return value.containsKey(id);
	}
	
}
