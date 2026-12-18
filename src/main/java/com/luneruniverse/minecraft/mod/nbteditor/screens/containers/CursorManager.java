package com.luneruniverse.minecraft.mod.nbteditor.screens.containers;

import com.luneruniverse.minecraft.mod.nbteditor.NBTEditorClient;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVMisc;
import com.luneruniverse.minecraft.mod.nbteditor.packets.SetCursorC2SPacket;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public class CursorManager {
	
	private AbstractContainerScreen<?> currentRoot;
	private boolean currentRootIsInventory;
	private boolean currentRootHasServerCursor;
	private boolean currentRootClosed;
	private AbstractContainerScreen<?> currentBranch;
	
	public CursorManager() {}
	
	public boolean isBranched() {
		return currentRoot != null && currentRoot != currentBranch;
	}
	public AbstractContainerScreen<?> getCurrentRoot() {
		return currentRoot;
	}
	public boolean isCurrentRootClosed() {
		return currentRootClosed;
	}
	public AbstractContainerScreen<?> getCurrentBranch() {
		return currentBranch;
	}
	
	public void onNoScreenSet() {
		currentRoot = null;
		currentRootClosed = false;
		currentBranch = null;
	}
	
	public void onHandledScreenSet(AbstractContainerScreen<?> screen) {
		if (screen == currentBranch)
			return;
		
		currentRoot = screen;
		currentRootIsInventory = (currentRoot.getMenu() == MainUtil.client.player.inventoryMenu ||
				currentRoot instanceof CreativeModeInventoryScreen);
		currentRootHasServerCursor = !(screen instanceof CreativeModeInventoryScreen);
		currentRootClosed = false;
		currentBranch = screen;
	}
	
	public void onCloseScreenPacket() {
		if (currentRoot == null || currentRootIsInventory)
			return;
		
		currentRootClosed = true;
	}
	
	private void transferCursorTo(AbstractContainerScreen<?> branch) {
		if (currentBranch == branch)
			return;

		AbstractContainerMenu handler = branch.getMenu();
		AbstractContainerMenu currentHandler = currentBranch.getMenu();

		handler.setCarried(currentHandler.getCarried());

		currentHandler.setCarried(ItemStack.EMPTY);

		if (currentRootHasServerCursor) {
			if (branch == currentRoot)
				NBTEditorClient.SERVER_CONN.send(new SetCursorC2SPacket(handler.getCarried()));
			else if (currentBranch == currentRoot)
				NBTEditorClient.SERVER_CONN.send(new SetCursorC2SPacket(ItemStack.EMPTY));
		}
	}
	
	public void showBranch(AbstractContainerScreen<?> branch) {
		if (currentRoot == null) {
			if (MainUtil.client.player.getAbilities().instabuild) {
				currentRoot = MVMisc.newCreativeInventoryScreen(MainUtil.client.player);
				currentRootHasServerCursor = false;
			} else {
				currentRoot = new InventoryScreen(MainUtil.client.player);
				currentRootHasServerCursor = true;
			}
			currentRootIsInventory = true;
			currentRootClosed = false;
			currentBranch = currentRoot;
		}
		if (branch == null)
			branch = currentRoot;
		
		if (currentRootClosed && branch == currentRoot) {
			closeRoot();
			return;
		}
		
		transferCursorTo(branch);
		currentBranch = branch;
		MainUtil.client.player.containerMenu = branch.getMenu();
		branch.skipNextRelease = true;
		MainUtil.client.gui.setScreen(branch);
	}
	public void showRoot() {
		showBranch(currentRoot);
	}
	
	public void closeRoot() {
		if (currentRoot == null) {
			MainUtil.client.gui.setScreen(null);
			return;
		}
		
		if (currentRootClosed) {
			if (currentBranch != currentRoot) {
				ItemStack cursor = currentBranch.getMenu().getCarried();
				if (currentRootHasServerCursor) {
					MainUtil.get(cursor, true);
					cursor = ItemStack.EMPTY;
				}
				currentRoot.getMenu().setCarried(cursor);
			}
			MainUtil.client.player.clientSideCloseContainer(); // will trigger #onNoScreenSet()
			return;
		}
		
		transferCursorTo(currentRoot);
		MainUtil.client.player.closeContainer(); // will trigger #onNoScreenSet()
	}
	
	public void setCursor(ItemStack item) {
		if (currentRoot == null)
			throw new IllegalStateException("There is no root to set the cursor of");

		currentBranch.getMenu().setCarried(item);

		if (currentRootHasServerCursor && currentBranch == currentRoot)
			NBTEditorClient.SERVER_CONN.send(new SetCursorC2SPacket(item));
	}
	
}
