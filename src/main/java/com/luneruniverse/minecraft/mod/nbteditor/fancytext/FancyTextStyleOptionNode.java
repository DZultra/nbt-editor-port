package com.luneruniverse.minecraft.mod.nbteditor.fancytext;

import java.util.List;
import java.util.UUID;
import java.util.stream.StreamSupport;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IdentifierInst;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVMisc;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.TextInst;
import com.luneruniverse.minecraft.mod.nbteditor.nbtreferences.itemreferences.ItemReference;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

public record FancyTextStyleOptionNode(StyleOption option, String value, List<FancyTextNode> contents) implements FancyTextNode {
	
	@Override
	public Style modifyStyle(Style style) {
		return switch (option) {
			case OPEN_URL -> withClickEvent(style, ClickEvent.Action.OPEN_URL);
			case RUN_COMMAND -> withClickEvent(style, ClickEvent.Action.RUN_COMMAND);
			case SUGGEST_COMMAND -> withClickEvent(style, ClickEvent.Action.SUGGEST_COMMAND);
			case CHANGE_PAGE -> withClickEvent(style, ClickEvent.Action.CHANGE_PAGE);
			case COPY_TO_CLIPBOARD -> withClickEvent(style, ClickEvent.Action.COPY_TO_CLIPBOARD);
			case SHOW_TEXT -> style.withHoverEvent(
					new HoverEvent.ShowText(value == null ? TextInst.of("") : FancyText.parse(value)));
			case SHOW_ITEM -> {
				ItemStack item;
				try {
					item = MainUtil.client.player.getInventory().getItem(Integer.parseInt(value));
				} catch (NumberFormatException e) {
					try {
						item = ItemReference.getHeldItem().getItem();
					} catch (CommandSyntaxException e2) {
						item = ItemStack.EMPTY;
					}
				}
				if (item.isEmpty())
					yield style;
				yield style.withHoverEvent(new HoverEvent.ShowItem(ItemStackTemplate.fromNonEmptyStack(item)));
			}
			case SHOW_ENTITY -> {
				Entity entity;
				try {
					if (value == null)
						throw new IllegalArgumentException();
					String uuid = value;
					if (!uuid.contains("-"))
						uuid = uuid.replaceFirst("(\\p{XDigit}{8})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}+)", "$1-$2-$3-$4-$5");
					UUID uuidObj = UUID.fromString(uuid);
					entity = StreamSupport.stream(MainUtil.client.level.entitiesForRendering().spliterator(), false)
							.filter(testEntity -> testEntity.getUUID().equals(uuidObj)).findFirst()
							.orElseThrow(IllegalArgumentException::new);
				} catch (IllegalArgumentException e) {
					if (MainUtil.client.crosshairPickEntity != null)
						entity = MainUtil.client.crosshairPickEntity;
					else
						entity = MainUtil.client.player;
				}
				yield style.withHoverEvent(new HoverEvent.ShowEntity(
						new HoverEvent.EntityTooltipInfo(entity.getType(), entity.getUUID(), entity.getName())));
			}
			case INSERTION -> style.withInsertion(value);
			case FONT -> MVMisc.withFont(style, value != null && IdentifierInst.isValid(value) ? IdentifierInst.of(value) : null);
		};
	}
	
	private Style withClickEvent(Style style, ClickEvent.Action action) {
		try {
			return style.withClickEvent(MVMisc.createClickEvent(action, value == null ? "" : value));
		} catch (IllegalArgumentException e) {
			return style;
		}
	}
	
	@Override
	public int getNumberOfTextNodes() {
		return contents.stream().mapToInt(FancyTextNode::getNumberOfTextNodes).sum();
	}
	
}
