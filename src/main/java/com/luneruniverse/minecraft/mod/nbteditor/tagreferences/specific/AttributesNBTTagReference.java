package com.luneruniverse.minecraft.mod.nbteditor.tagreferences.specific;

import java.util.ArrayList;
import java.util.List;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IdentifierInst;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVRegistry;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.general.TagReference;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.specific.data.AttributeData;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.ai.attributes.Attribute;

/**
 * The base attributes of entities (doesn't include modifiers)
 */
public class AttributesNBTTagReference implements TagReference<List<AttributeData>, CompoundTag> {
	
	@Override
	public List<AttributeData> get(CompoundTag object) {
		List<AttributeData> output = new ArrayList<>();
		for (CompoundTag attributeNbt : object.getListOrEmpty("attributes").compoundStream().toList()) {
			Attribute attribute = MVRegistry.ATTRIBUTE.get(IdentifierInst.of(attributeNbt.getStringOr("id", "")));
			if (attribute != null && attributeNbt.get("base") instanceof DoubleTag base)
				output.add(new AttributeData(attribute, base.doubleValue()));
		}
		return output;
	}
	
	@Override
	public void set(CompoundTag object, List<AttributeData> value) {
		if (value.isEmpty()) {
			object.remove("attributes");
			return;
		}
		
		ListTag output = new ListTag();
		for (AttributeData attribute : value) {
			CompoundTag attributeNbt = new CompoundTag();
			attributeNbt.putString("id", MVRegistry.ATTRIBUTE.getId(attribute.attribute()).toString());
			attributeNbt.putDouble("base", attribute.value());
			output.add(attributeNbt);
		}
		object.put("attributes", output);
	}
	
}
