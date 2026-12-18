package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import java.lang.reflect.Field;

public class Reflection {
	
	@SuppressWarnings("unchecked")
	public static <T> T getField(Object obj, String name) {
		try {
			Field field = obj.getClass().getDeclaredField(name);
			field.setAccessible(true);
			return (T) field.get(obj);
		} catch (ReflectiveOperationException e) {
			throw new RuntimeException("Error getting field", e);
		}
	}
	
}
