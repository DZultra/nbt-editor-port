package com.luneruniverse.minecraft.mod.nbteditor.util;

import com.luneruniverse.minecraft.mod.nbteditor.screens.ConfigScreen;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.util.parsing.packrat.commands.CommandParserState;

public class SnbtUtil {
	
	private static final TagParser<Tag> PARSER = TagParser.create(NbtOps.INSTANCE);
	private static final String SPECIAL_NUM_PREFIX = "nbteditor:special_num/";
	
	/**
	 * Parses the remaining input, with support for NaN and Infinity if it's enabled in the config
	 */
	public static Tag parse(StringReader reader) throws CommandSyntaxException {
		if (!ConfigScreen.isSpecialNumbers())
			return PARSER.parseFully(CommandParserState.simple(reader));
		
		String snbt = reader.getRemaining();
		String quoted = quoteSpecialNumbers(snbt);
		if (quoted.equals(snbt))
			return PARSER.parseFully(CommandParserState.simple(reader));
		
		Tag nbt = PARSER.parseFully(quoted);
		reader.setCursor(reader.getTotalLength());
		return unquoteSpecialNumbers(nbt);
	}
	
	// Minecraft's parser rejects non-finite numbers, so they are passed through it as strings
	private static String quoteSpecialNumbers(String snbt) {
		StringBuilder output = new StringBuilder();
		StringReader reader = new StringReader(snbt);
		while (reader.canRead()) {
			int start = reader.getCursor();
			char c = reader.read();
			if (StringReader.isQuotedStringStart(c)) {
				while (reader.canRead() && reader.peek() != c) {
					if (reader.read() == '\\' && reader.canRead())
						reader.skip();
				}
				if (reader.canRead())
					reader.skip();
			} else if (StringReader.isAllowedInUnquotedString(c)) {
				while (reader.canRead() && StringReader.isAllowedInUnquotedString(reader.peek()))
					reader.skip();
			}
			
			String token = snbt.substring(start, reader.getCursor());
			boolean key = snbt.substring(reader.getCursor()).stripLeading().startsWith(":");
			if (NbtFormatter.SPECIAL_NUMS.containsKey(token) && !key)
				output.append('"').append(SPECIAL_NUM_PREFIX).append(token).append('"');
			else
				output.append(token);
		}
		return output.toString();
	}
	private static Tag unquoteSpecialNumbers(Tag nbt) {
		if (nbt instanceof CompoundTag compound) {
			for (String key : compound.keySet())
				compound.put(key, unquoteSpecialNumbers(compound.get(key)));
		} else if (nbt instanceof ListTag list) {
			for (int i = 0; i < list.size(); i++)
				list.set(i, unquoteSpecialNumbers(list.get(i)));
		} else if (nbt instanceof StringTag(String value) && value.startsWith(SPECIAL_NUM_PREFIX)) {
			Number number = NbtFormatter.SPECIAL_NUMS.get(value.substring(SPECIAL_NUM_PREFIX.length()));
			if (number instanceof Double d)
				return DoubleTag.valueOf(d);
			if (number instanceof Float f)
				return FloatTag.valueOf(f);
		}
		return nbt;
	}
	
}
