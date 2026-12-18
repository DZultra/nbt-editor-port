package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import java.util.function.Predicate;

public interface MVEditBoxParent {
	/**
	 * Rejects any edit which would result in a value that doesn't match the filter
	 */
	public default void setFilter(Predicate<String> filter) {
		throw new IllegalStateException("The EditBox mixin isn't applied!");
	}
}
