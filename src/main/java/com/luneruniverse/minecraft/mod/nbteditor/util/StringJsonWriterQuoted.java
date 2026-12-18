package com.luneruniverse.minecraft.mod.nbteditor.util;

import java.util.List;

import com.luneruniverse.minecraft.mod.nbteditor.mixin.StringTagVisitorAccessor;
import com.luneruniverse.minecraft.mod.nbteditor.screens.ConfigScreen;

import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.StringTagVisitor;
import net.minecraft.nbt.Tag;

public class StringJsonWriterQuoted extends StringTagVisitor {
	
	private final StringBuilder result = ((StringTagVisitorAccessor) this).getBuilder();
	
	public String apply(Tag element) {
		element.accept(this);
		return build();
	}
	
	@Override
	public void visitByte(ByteTag element) {
		if (element.byteValue() == 0)
			result.append(false);
		else if (element.byteValue() == 1)
			result.append(true);
		else
			super.visitByte(element);
	}
	
	@Override
	public void visitString(StringTag element) {
		result.append(quote(element.value()));
	}
	
	@Override
	public void visitCompound(CompoundTag compound) {
		List<String> keys = compound.keySet().stream().sorted().toList();
		result.append('{');
		for (int i = 0; i < keys.size(); i++) {
			if (i != 0)
				result.append(',');
			result.append(quote(keys.get(i))).append(':');
			compound.get(keys.get(i)).accept(this);
		}
		result.append('}');
	}
	
	private static String quote(String value) {
		if (ConfigScreen.isSingleQuotesAllowed())
			return StringTag.quoteAndEscape(value);
		return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
	}
	
}
