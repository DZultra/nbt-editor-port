package com.luneruniverse.minecraft.mod.nbteditor.screens.factories;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import com.luneruniverse.minecraft.mod.nbteditor.localnbt.LocalItem;
import com.luneruniverse.minecraft.mod.nbteditor.localnbt.LocalNBT;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IdentifierInst;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVDrawableHelper;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVMisc;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVTooltip;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.TextInst;
import com.luneruniverse.minecraft.mod.nbteditor.nbtreferences.BlockReference;
import com.luneruniverse.minecraft.mod.nbteditor.nbtreferences.NBTReference;
import com.luneruniverse.minecraft.mod.nbteditor.nbtreferences.itemreferences.ItemReference;
import com.luneruniverse.minecraft.mod.nbteditor.screens.LocalEditorScreen;
import com.luneruniverse.minecraft.mod.nbteditor.screens.widgets.ButtonDropdownWidget;
import com.luneruniverse.minecraft.mod.nbteditor.screens.widgets.FormattedTextFieldWidget;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.ItemTagReferences;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.SignSideTagReferences;
import com.luneruniverse.minecraft.mod.nbteditor.util.StyleUtil;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;

public class SignboardScreen<L extends LocalNBT> extends LocalEditorScreen<L> {
	
	private static int getRenderedColor(DyeColor dye) {
		if (dye == DyeColor.BLACK)
			return 0xFFF0EBCC;
		return AbstractSignRenderer.DARK_TEXT_COLORS.pick(dye);
	}
	
	private final Identifier texture;
	private boolean back;
	private FormattedTextFieldWidget lines;
	
	public SignboardScreen(NBTReference<L> ref) {
		super(TextInst.of("Signboard"), ref);
		
		Block block = null;
		if (ref instanceof ItemReference itemRef)
			block = ((BlockItem) itemRef.getItem().getItem()).getBlock();
		else if (ref instanceof BlockReference blockRef)
			block = blockRef.getBlock();
		String woodType = SignBlock.getWoodType(block).name();
		boolean hanging = block instanceof CeilingHangingSignBlock || block instanceof WallHangingSignBlock;
		String textureName;
		if (hanging) {
			textureName = switch (woodType) {
				case "crimson" -> "stripped_crimson_stem";
				case "warped" -> "stripped_warped_stem";
				case "bamboo" -> "bamboo_planks";
				default -> "stripped_" + woodType + "_log";
			};
		} else
			textureName = woodType + "_planks";
		texture = IdentifierInst.of("minecraft", "textures/block/" + textureName + ".png");
		
		if (localNBT instanceof LocalItem localItem) {
			CompoundTag nbt = ItemTagReferences.BLOCK_ENTITY_DATA.get(localItem.getEditableItem());
			nbt.putString("id",
					localItem.getItemType() instanceof HangingSignItem ? "minecraft:hanging_sign" : "minecraft:sign");
			ItemTagReferences.BLOCK_ENTITY_DATA.set(localItem.getEditableItem(), nbt);
		}
	}
	
	private CompoundTag getSideNbt() {
		CompoundTag nbt;
		if (localNBT instanceof LocalItem localItem)
			nbt = ItemTagReferences.BLOCK_ENTITY_DATA.get(localItem.getEditableItem());
		else {
			nbt = localNBT.getNBT();
			if (nbt == null)
				return new CompoundTag();
		}
		
		return nbt.getCompoundOrEmpty(back ? "back_text" : "front_text");
	}
	private void setSideNbt(CompoundTag sideNbt) {
		if (localNBT instanceof LocalItem localItem) {
			CompoundTag nbt = ItemTagReferences.BLOCK_ENTITY_DATA.get(localItem.getEditableItem());
			nbt.put(back ? "back_text" : "front_text", sideNbt);
			ItemTagReferences.BLOCK_ENTITY_DATA.set(localItem.getEditableItem(), nbt);
		} else {
			CompoundTag nbt = localNBT.getNBT();
			nbt.put(back ? "back_text" : "front_text", sideNbt);
			localNBT.setNBT(nbt);
		}
	}
	private void modifySideNbt(Consumer<CompoundTag> modifier) {
		CompoundTag sideNbt = getSideNbt();
		modifier.accept(sideNbt);
		setSideNbt(sideNbt);
	}
	
	private void setWaxed(boolean waxed) {
		if (localNBT instanceof LocalItem localItem) {
			CompoundTag nbt = ItemTagReferences.BLOCK_ENTITY_DATA.get(localItem.getEditableItem());
			nbt.putBoolean("is_waxed", waxed);
			ItemTagReferences.BLOCK_ENTITY_DATA.set(localItem.getEditableItem(), nbt);
		} else {
			CompoundTag nbt = localNBT.getNBT();
			nbt.putBoolean("is_waxed", waxed);
			localNBT.setNBT(nbt);
		}
		checkSave();
	}
	private boolean isWaxed() {
		CompoundTag nbt;
		if (localNBT instanceof LocalItem localItem)
			nbt = ItemTagReferences.BLOCK_ENTITY_DATA.get(localItem.getEditableItem());
		else
			nbt = localNBT.getNBT();
		return nbt != null && nbt.getBoolean("is_waxed").orElse(false);
	}
	
	private void setGlowing(boolean glowing) {
		modifySideNbt(nbt -> SignSideTagReferences.GLOWING.set(nbt, glowing));
		checkSave();
	}
	private boolean isGlowing() {
		return SignSideTagReferences.GLOWING.get(getSideNbt());
	}
	
	private void setColor(DyeColor color) {
		modifySideNbt(nbt -> SignSideTagReferences.COLOR.set(nbt, color.getSerializedName()));
		checkSave();
	}
	private DyeColor getColor() {
		return DyeColor.byName(SignSideTagReferences.COLOR.get(getSideNbt()), DyeColor.BLACK);
	}
	
	private void setLines(List<Component> lines) {
		List<Component> newLines = lines.stream().limit(4).map(this::fixClickEvent).map(this::fixEditable).collect(Collectors.toList());
		while (newLines.size() < 4) // Signs with less than 4 lines are invalid
			newLines.add(TextInst.of(""));
		modifySideNbt(nbt -> SignSideTagReferences.TEXT.set(nbt, newLines));
		checkSave();
	}
	private List<Component> getLines() {
		List<Component> output = SignSideTagReferences.TEXT.get(getSideNbt());
		while (output.size() < 4)
			output.add(TextInst.of(""));
		return output;
	}
	
	private Component fixClickEvent(Component line) { // https://bugs.mojang.com/browse/MC-62833
		ClickEvent event = getClickEvent(line);
		if (event == null)
			return line;
		return TextInst.copy(line).styled(style -> style.withClickEvent(event));
	}
	private ClickEvent getClickEvent(Component text) {
		ClickEvent event = text.getStyle().getClickEvent();
		if (event != null)
			return event;
		for (Component child : text.getSiblings()) {
			event = getClickEvent(child);
			if (event != null)
				return event;
		}
		return null;
	}
	
	private Component fixEditable(Component line) { // {"extra":[{...}]} makes the sign uneditable
		if (StyleUtil.identical(line.getStyle(), Style.EMPTY) && line.getSiblings().size() == 1 &&
				line.getSiblings().get(0).getSiblings().isEmpty()) {
			return line.getSiblings().get(0);
		}
		return line;
	}
	
	@Override
	protected void initEditor() {
		addRenderableWidget(MVMisc.newButton(16, 64, 100, 20,
				TextInst.translatable("nbteditor.signboard.side." + (back ? "back" : "front")), btn -> {
			back = !back;
			clearWidgets();
			init();
		}));
		addRenderableWidget(MVMisc.newButton(16 + 104, 64, 100, 20,
				TextInst.translatable("nbteditor.signboard.wax." + (isWaxed() ? "enabled" : "disabled")), btn -> {
			boolean prevWaxed = isWaxed();
			setWaxed(!prevWaxed);
			btn.setMessage(TextInst.translatable("nbteditor.signboard.wax." + (prevWaxed ? "disabled" : "enabled")));
		}));
		
		int glowingBtnX = 16 + 104 * 2;
		int glowingBtnY = 64;
		AtomicReference<Button> glowingBtn = new AtomicReference<>();
		
		ButtonDropdownWidget colors = addWidget(new ButtonDropdownWidget(glowingBtnX, glowingBtnY + 20, 20, 20, null, 20, 20) {
			@Override
			public void render(PoseStack matrices, int mouseX, int mouseY, float delta) {
				matrices.pushPose();
				matrices.translate(0.0, 0.0, 2.0);
				super.render(matrices, mouseX, mouseY, delta);
				matrices.popPose();
			}
		});
		for (DyeColor color : DyeColor.values()) {
			colors.addButton(TextInst.literal("⬛").styled(style -> style.withColor(getRenderedColor(color))), btn -> {
				setColor(color);
				colors.setOpen(false);
				glowingBtn.get().setMessage(TextInst.translatable("nbteditor.signboard.glowing.enabled")
						.styled(style -> style.withColor(getRenderedColor(getColor()))));
			}, new MVTooltip(TextInst.of(color.getSerializedName())));
		}
		colors.build();
		
		glowingBtn.set(addRenderableWidget(MVMisc.newButton(glowingBtnX, glowingBtnY, 100, 20,
				TextInst.translatable("nbteditor.signboard.glowing." + (isGlowing() ? "enabled" : "disabled"))
				.styled(style -> style.withColor(getRenderedColor(getColor()))), btn -> {
			boolean prevGlowing = isGlowing();
			if (prevGlowing && MVMisc.hasShiftDown()) {
				colors.setOpen(true);
				return;
			}
			setGlowing(!prevGlowing);
			btn.setMessage(TextInst.translatable("nbteditor.signboard.glowing." + (prevGlowing ? "disabled" : "enabled"))
					.styled(style -> style.withColor(getRenderedColor(getColor()))));
			if (!prevGlowing)
				colors.setOpen(true);
		}, new MVTooltip("nbteditor.signboard.glowing.desc"))));
		
		lines = addRenderableWidget(FormattedTextFieldWidget.create(lines, 16, 64 + 24, width - 32, height - 80 - 24,
				getLines(), Style.EMPTY.withColor(ChatFormatting.BLACK), this::setLines));
		lines.setMaxLines(4);
		lines.setBackgroundColor(0);
		lines.setShadow(false);
		
		renderables.add(colors); // Render on top of FormattedTextFieldWidget highlights
	}
	
	@Override
	protected void preRenderEditor(PoseStack matrices, int mouseX, int mouseY, float delta) {
		MVDrawableHelper.drawTexture(matrices, texture, 16, 64 + 24 * 2, 0, 0, width - 32, height - 80 - 24 * 2);
	}
	
}
