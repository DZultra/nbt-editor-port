package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.luneruniverse.minecraft.mod.nbteditor.util.TextUtil;
import com.mojang.serialization.JsonOps;

import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

public class TextInst {
	
	public static Component of(String msg) {
		return Component.nullToEmpty(msg);
	}
	public static EditableText literal(String msg) {
		return new EditableText(Component.literal(msg));
	}
	public static EditableText translatable(String key, Object... args) {
		return new EditableText(Component.translatableEscape(key, args));
	}
	
	public static EditableText copy(Component text) {
		return new EditableText(text.copy());
	}
	public static EditableText copyContentOnly(Component text) {
		return new EditableText(text.plainCopy());
	}
	
	public static EditableText bracketed(Component text) {
		return translatable("chat.square_brackets", text);
	}
	
	
	private static final Gson GSON = new Gson();
	/**
	 * <strong>CONSIDER USING {@link TextUtil#fromJsonSafely(String)}</strong>
	 */
	public static Component fromJson(String json) {
		return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, GSON.fromJson(json, JsonElement.class)).getOrThrow(JsonParseException::new);
	}
	public static String toJsonString(Component text) {
		return GSON.toJson(ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, text).getOrThrow());
	}
	public static JsonElement toJsonTree(Component text) {
		return ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, text).getOrThrow();
	}

	public static Tag toNbtElement(Component text) {
		return ComponentSerialization.CODEC.encodeStart(DynamicRegistryManagerHolder.get().createSerializationContext(NbtOps.INSTANCE), text).getOrThrow();
	}

	/**
	 * @return The text, or an empty text if the element is missing or malformed
	 */
	public static Component fromNbtElement(Tag element) {
		if (element == null)
			return of("");
		return ComponentSerialization.CODEC.parse(DynamicRegistryManagerHolder.get().createSerializationContext(NbtOps.INSTANCE), element)
				.result().orElseGet(() -> of(""));
	}

}
