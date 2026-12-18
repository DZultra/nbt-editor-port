package com.luneruniverse.minecraft.mod.nbteditor.screens;

import java.util.function.Consumer;

import com.luneruniverse.minecraft.mod.nbteditor.localnbt.LocalItem;
import com.luneruniverse.minecraft.mod.nbteditor.localnbt.LocalNBT;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IdentifierInst;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVDrawableHelper;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVTooltip;
import com.luneruniverse.minecraft.mod.nbteditor.screens.nbtfolder.NBTFolder;
import com.luneruniverse.minecraft.mod.nbteditor.screens.widgets.List2D;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import com.luneruniverse.minecraft.mod.nbteditor.util.SnbtUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;

public class NBTValue extends List2D.List2DValue {
	
	private static final Identifier BACK = IdentifierInst.of("nbteditor", "textures/nbt/back.png");
	private static final Identifier BYTE = IdentifierInst.of("nbteditor", "textures/nbt/byte.png");
	private static final Identifier SHORT = IdentifierInst.of("nbteditor", "textures/nbt/short.png");
	private static final Identifier INT = IdentifierInst.of("nbteditor", "textures/nbt/int.png");
	private static final Identifier LONG = IdentifierInst.of("nbteditor", "textures/nbt/long.png");
	private static final Identifier FLOAT = IdentifierInst.of("nbteditor", "textures/nbt/float.png");
	private static final Identifier DOUBLE = IdentifierInst.of("nbteditor", "textures/nbt/double.png");
	private static final Identifier NUMBER = IdentifierInst.of("nbteditor", "textures/nbt/number.png");
	private static final Identifier STRING = IdentifierInst.of("nbteditor", "textures/nbt/string.png");
	private static final Identifier LIST = IdentifierInst.of("nbteditor", "textures/nbt/list.png");
	private static final Identifier BYTE_ARRAY = IdentifierInst.of("nbteditor", "textures/nbt/byte_array.png");
	private static final Identifier INT_ARRAY = IdentifierInst.of("nbteditor", "textures/nbt/int_array.png");
	private static final Identifier LONG_ARRAY = IdentifierInst.of("nbteditor", "textures/nbt/long_array.png");
	private static final Identifier COMPOUND = IdentifierInst.of("nbteditor", "textures/nbt/compound.png");
	
	private final NBTEditorScreen<?> screen;
	private final String key;
	private Tag value;
	private CollectionTag parentList;
	
	private boolean selected;
	private boolean unsafe;
	private boolean invalidComponent;
	
	public NBTValue(NBTEditorScreen<?> screen, String key, Tag value, CollectionTag parentList) {
		this.screen = screen;
		this.key = key;
		this.value = value;
		this.parentList = parentList;
	}
	public NBTValue(NBTEditorScreen<?> screen, String key, Tag value) {
		this(screen, key, value, null);
	}
	
	@Override
	public void render(PoseStack matrices, int mouseX, int mouseY, float delta) {
		Identifier icon = null;
		if (key == null)
			icon = BACK;
		else if (value.getId() == Tag.TAG_BYTE)
			icon = BYTE;
		else if (value.getId() == Tag.TAG_SHORT)
			icon = SHORT;
		else if (value.getId() == Tag.TAG_INT)
			icon = INT;
		else if (value.getId() == Tag.TAG_LONG)
			icon = LONG;
		else if (value.getId() == Tag.TAG_FLOAT)
			icon = FLOAT;
		else if (value.getId() == Tag.TAG_DOUBLE)
			icon = DOUBLE;
		else if (value.getId() == Tag.TAG_STRING)
			icon = STRING;
		else if (value.getId() == Tag.TAG_LIST)
			icon = LIST;
		else if (value.getId() == Tag.TAG_BYTE_ARRAY)
			icon = BYTE_ARRAY;
		else if (value.getId() == Tag.TAG_INT_ARRAY)
			icon = INT_ARRAY;
		else if (value.getId() == Tag.TAG_LONG_ARRAY)
			icon = LONG_ARRAY;
		else if (value.getId() == Tag.TAG_COMPOUND)
			icon = COMPOUND;
		if (icon != null)
			MVDrawableHelper.drawTexture(matrices, icon, 0, 0, 0, 0, 32, 32, 32, 32);
		
		int color = -1;
		String tooltip = null;
		if (unsafe && selected) {
			color = 0xFFFFAA33;
			tooltip = "nbteditor.nbt.marker.unsafe";
		} else if (invalidComponent) {
			color = 0xFF550000;
			tooltip = "nbteditor.nbt.marker.invalid_component";
		} else if (selected)
			color = 0xFFDF4949;
		else if (isHovering(mouseX, mouseY))
			color = 0xFF257789;
		if (color != -1) {
			MVDrawableHelper.fill(matrices, -4, -4, 36, 0, color);
			MVDrawableHelper.fill(matrices, -4, -4, 0, 36, color);
			MVDrawableHelper.fill(matrices, -4, 32, 36, 36, color);
			MVDrawableHelper.fill(matrices, 32, -4, 36, 36, color);
		}
		if (tooltip != null && isHovering(mouseX, mouseY))
			new MVTooltip(tooltip).render(matrices, mouseX, mouseY);
		
		if (key == null)
			return;

		// Strip "minecraft:" prefix from component names for cleaner display
		String displayKey = key;
		if (displayKey.startsWith("minecraft:"))
			displayKey = displayKey.substring("minecraft:".length());

		float scale = (float) ConfigScreen.getKeyTextSize();
		MainUtil.drawScaledWrappingString(matrices, textRenderer, displayKey, 16, 24, 32, -1, true, true, scale);
	}
	
	@Override
	public boolean mouseClicked(MouseButtonEvent click, boolean handled) {
		int mouseX = (int) click.x();
		int mouseY = (int) click.y();
		if (isHovering(mouseX, mouseY)) {
			if (key == null) {
				screen.selectNbt(null, true);
				return true;
			}
			
			NBTFolder<?> folder = NBTFolder.get(value);
			screen.selectNbt(this, selected && folder != null && !folder.hasEmptyKey());
			selected = !selected;
			return selected;
		}
		
		selected = false;
		return false;
	}
	
	private boolean isHovering(int mouseX, int mouseY) {
		return isInsideList() && mouseX >= 0 && mouseY >= 0 && mouseX <= 32 && mouseY <= 32;
	}
	
	public void valueChanged(String str, Consumer<Tag> onChange) {
		try {
			value = SnbtUtil.parse(new StringReader(str));
			onChange.accept(value);
		} catch (CommandSyntaxException e) {}
	}
	
	public String getKey() {
		return key;
	}
	public String getValueText(boolean json) {
		if (json && value instanceof ByteTag valueByte) {
			if (valueByte.byteValue() == 0)
				return "false";
			if (valueByte.byteValue() == 1)
				return "true";
		}
		return value.toString();
	}
	
	public void setUnsafe(boolean unsafe) {
		this.unsafe = unsafe;
	}
	/**
	 * @return Returns if this value has been manually set as unsafe; doesn't take into account list types
	 */
	public boolean isUnsafe() {
		return unsafe;
	}
	
	public void setInvalidComponent(boolean invalidComponent) {
		this.invalidComponent = invalidComponent;
	}
	public void updateInvalidComponent(LocalNBT localNBT, String component) {
		if (localNBT instanceof LocalItem localItem) {
			CompoundTag nbtOutput = localItem.getReadableItem().manager$getNbt();
			if (component == null)
				component = this.key;
			this.invalidComponent = (nbtOutput == null || !nbtOutput.contains(MainUtil.addNamespace(component)));
		}
	}
	public boolean isInvalidComponent() {
		return invalidComponent;
	}
	
}
