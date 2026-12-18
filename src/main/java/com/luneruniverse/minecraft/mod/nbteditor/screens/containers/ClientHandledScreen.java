package com.luneruniverse.minecraft.mod.nbteditor.screens.containers;

import java.util.function.Function;

import com.luneruniverse.minecraft.mod.nbteditor.NBTEditorClient;
import com.luneruniverse.minecraft.mod.nbteditor.commands.get.GetLostItemCommand;
import com.luneruniverse.minecraft.mod.nbteditor.containers.ContainerIO;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IdentifierInst;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IgnoreCloseScreenPacket;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVDrawableHelper;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVMisc;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.OldEventBehavior;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.TextInst;
import com.luneruniverse.minecraft.mod.nbteditor.nbtreferences.itemreferences.InventoryItemReference;
import com.luneruniverse.minecraft.mod.nbteditor.nbtreferences.itemreferences.ItemReference;
import com.luneruniverse.minecraft.mod.nbteditor.screens.ConfigScreen;
import com.luneruniverse.minecraft.mod.nbteditor.screens.NBTEditorScreen;
import com.luneruniverse.minecraft.mod.nbteditor.screens.factories.LocalFactoryScreen;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.ItemTagReferences;
import com.luneruniverse.minecraft.mod.nbteditor.tagreferences.specific.data.Enchants;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ClientHandledScreen extends AbstractContainerScreen<ChestMenu> implements OldEventBehavior, IgnoreCloseScreenPacket {
	
	private static final Identifier TEXTURE = IdentifierInst.of("textures/gui/container/generic_54.png");
	
	public static boolean handleKeybind(int keyCode, Slot hoveredSlot, Runnable parent, Function<Slot, ItemReference> containerRef) {
		if (hoveredSlot != null &&
				(ConfigScreen.isAirEditable() || hoveredSlot.getItem() != null && !hoveredSlot.getItem().isEmpty())) {
			ItemReference ref;
			if (hoveredSlot.container == MainUtil.client.player.getInventory()) {
				ref = new InventoryItemReference(hoveredSlot.getContainerSlot());
				if (parent != null)
					((InventoryItemReference) ref).setParent(parent);
			} else
				ref = containerRef.apply(hoveredSlot);
			return handleKeybind(keyCode, hoveredSlot.getItem(), ref);
		}
		return false;
	}
	public static boolean handleKeybind(int keyCode, ItemStack item, ItemReference ref) {
		if (keyCode == InputConstants.KEY_DELETE) {
			if (item == null || item.isEmpty())
				return false;
			GetLostItemCommand.addToHistory(item);
			ref.saveItem(ItemStack.EMPTY);
			return true;
		}
		if (keyCode != InputConstants.KEY_SPACE)
			return false;
		
		boolean notAir = item != null && !item.isEmpty();
		if (MVMisc.hasControlDown()) {
			if (notAir && ContainerIO.isContainer(item))
				ContainerScreen.show(ref);
		} else if (MVMisc.hasShiftDown()) {
			if (notAir)
				MainUtil.client.gui.setScreen(new LocalFactoryScreen<>(ref));
		} else
			MainUtil.client.gui.setScreen(new NBTEditorScreen<>(ref));
		
		return true;
	}
	
	private ServerInventoryManager serverInv;
	
	protected ClientHandledScreen(ChestMenu handler, Component title) {
		super(handler, MainUtil.client.player.getInventory(), title, 176, 114 + handler.getRowCount() * 18);
		handler.suppressRemoteUpdates();
	}
	
	public ServerInventoryManager getServerInventoryManager() {
		return serverInv;
	}
	
	@Override
	protected void init() {
		super.init();
		serverInv = new ServerInventoryManager();
	}
	
	protected void drawBackground(PoseStack matrices) {
		MVDrawableHelper.drawTexture(matrices, TEXTURE, leftPos, topPos, 0, 0, imageWidth, menu.getRowCount() * 18 + 17);
		MVDrawableHelper.drawTexture(matrices, TEXTURE, leftPos, topPos + menu.getRowCount() * 18 + 17, 0, 126, imageWidth, 96);
		
		if (showLogo())
			MainUtil.renderLogo(matrices);
	}
	@Override
	public final void extractBackground(GuiGraphicsExtractor context) {
		super.extractBackground(context);
		drawBackground(MVDrawableHelper.getMatrices(context));
	}
	protected boolean showLogo() {
		return true;
	}
	
	@Override
	protected void extractLabels(GuiGraphicsExtractor context) {
		getLockedSlotsInfo().renderLockedHighlights(MVDrawableHelper.getMatrices(context), menu, true, false, true);
		
		int titleColor = 4210752 | 0xFF000000;
		int maxTitleWidth = imageWidth - titleLabelX - 8;
		Component renderedTitle = getRenderedTitle();
		if (font.width(renderedTitle) > maxTitleWidth) {
			String trimmed = font.plainSubstrByWidth(renderedTitle.getString(), maxTitleWidth - font.width("..."));
			renderedTitle = TextInst.literal(trimmed + "...");
		}
		context.text(font, renderedTitle, titleLabelX, titleLabelY, titleColor, false);
		context.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, titleColor, false);
	}
	protected Component getRenderedTitle() {
		return title;
	}
	
	public void setInitialFocus(GuiEventListener element) {
		MVMisc.setInitialFocus(this, element, super::setInitialFocus);
	}
	@Override
	protected void setInitialFocus() {}
	
	public boolean isPauseScreen() {
		return false;
	}
	
	@Override
	protected void containerTick() {}
	
	public void onClose() {
		NBTEditorClient.CURSOR_MANAGER.closeRoot();
	}
	@Override
	public void removed() {
		serverInv = null;
		// Don't always drop cursor in older versions
	}
	
	
	@Override
	protected final void slotClicked(SlotWidget slot, int slotId, int button, ContainerInput actionType) {
		slotClicked(slot == null ? null : slot.slot(), slotId, button, actionType);
	}
	protected void slotClicked(Slot slot, int slotId, int button, ContainerInput actionType) {
		if (slot != null) {
			LockedSlotsInfo lockedSlotsInfo = getLockedSlotsInfo();
			if (lockedSlotsInfo.isBlocked(slot, button, actionType, false)) {
				if (lockedSlotsInfo.isCopyLockedItem() && slot.container != minecraft.player.getInventory()) {
					switch (actionType) {
						case PICKUP, PICKUP_ALL -> {
							ItemStack item = slot.getItem();
							if (item.isEmpty())
								break;
							if (!menu.getCarried().isEmpty() &&
									!ItemStack.isSameItemSameComponents(item, menu.getCarried())) {
								GetLostItemCommand.loseItem(menu.getCarried());
								menu.setCarried(ItemStack.EMPTY);
							}
							ItemStack cursor = menu.getCarried();
							if (!cursor.isEmpty()) {
								cursor.setCount(Math.min(cursor.getMaxStackSize(), cursor.getCount() + item.getCount()));
								menu.setCarried(cursor);
							} else
								menu.setCarried(item.copy());
							serverInv.updateServer();
						}
						case CLONE -> {
							ItemStack item = slot.getItem();
							if (item.isEmpty())
								break;
							if (!menu.getCarried().isEmpty())
								break;
							item = item.copy();
							item.setCount(item.getMaxStackSize());
							menu.setCarried(item);
							serverInv.updateServer();
						}
						case QUICK_MOVE -> {
							ItemStack prevItem = slot.getItem().copy();
							LockableSlot.unlockDuring(() -> menu.clicked(slot.index, button, actionType, MainUtil.client.player));
							slot.set(prevItem);
							serverInv.updateServer();
						}
						case THROW -> {
							ItemStack item = slot.getItem();
							if (button == 0) {
								item = item.copy();
								item.setCount(1);
							}
							MainUtil.dropCreativeStack(item);
						}
						case SWAP -> {}
						case QUICK_CRAFT -> throw new IllegalArgumentException("Invalid SlotActionType: " + actionType);
					}
				}
				return;
			}
		}
		
		if (!(this instanceof CursorHistoryScreen))
			GetLostItemCommand.addToHistory(menu.getCarried());
		
		if (!(slot != null && allowEnchantmentCombine() && MVMisc.hasControlDown() && tryCombineEnchantments(slot, actionType)))
			menu.clicked(slot == null ? slotId : slot.index, button, actionType, MainUtil.client.player);
		
		if (!(this instanceof CursorHistoryScreen))
			GetLostItemCommand.addToHistory(menu.getCarried());
		
		serverInv.updateServer();
		onChange();
	}
	
	private boolean tryCombineEnchantments(Slot slot, ContainerInput actionType) {
		if (actionType == ContainerInput.PICKUP && slot != null) {
			ItemStack cursor = menu.getCarried();
			ItemStack item = slot.getItem();
			if (cursor == null || cursor.isEmpty() || item == null || item.isEmpty())
				return false;
			if (cursor.getItem() == Items.ENCHANTED_BOOK || item.getItem() == Items.ENCHANTED_BOOK) {
				if (cursor.getItem() != Items.ENCHANTED_BOOK) { // Make sure the cursor is an enchanted book
					ItemStack temp = cursor;
					cursor = item;
					item = temp;
				}
				
				Enchants enchants = ItemTagReferences.ENCHANTMENTS.get(item);
				enchants.addEnchants(ItemTagReferences.ENCHANTMENTS.get(cursor).getEnchants());
				ItemTagReferences.ENCHANTMENTS.set(item, enchants);
				
				slot.set(item);
				menu.setCarried(ItemStack.EMPTY);
				return true;
			}
		}
		
		return false;
	}
	public boolean allowEnchantmentCombine() {
		return false;
	}
	
	public LockedSlotsInfo getLockedSlotsInfo() {
		return LockedSlotsInfo.NONE;
	}
	public void onChange() {
		
	}
	
}
