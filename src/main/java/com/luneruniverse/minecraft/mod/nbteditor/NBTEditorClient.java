package com.luneruniverse.minecraft.mod.nbteditor;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import com.luneruniverse.minecraft.mod.nbteditor.addons.NBTEditorAPI;
import com.luneruniverse.minecraft.mod.nbteditor.addons.NBTEditorAddon;
import com.luneruniverse.minecraft.mod.nbteditor.async.HeadRefreshThread;
import com.luneruniverse.minecraft.mod.nbteditor.clientchest.ClientChest;
import com.luneruniverse.minecraft.mod.nbteditor.clientchest.ClientChestHelper;
import com.luneruniverse.minecraft.mod.nbteditor.clientchest.LargeClientChestPageCache;
import com.luneruniverse.minecraft.mod.nbteditor.clientchest.PageLoadLevel;
import com.luneruniverse.minecraft.mod.nbteditor.clientchest.SmallClientChestPageCache;
import com.luneruniverse.minecraft.mod.nbteditor.commands.CommandHandler;
import com.luneruniverse.minecraft.mod.nbteditor.containers.ContainerIO;
import com.luneruniverse.minecraft.mod.nbteditor.misc.BlockIconRenderer;
import com.luneruniverse.minecraft.mod.nbteditor.misc.MixinLink;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.DynamicRegistryManagerHolder;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVEnchantments;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVMisc;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.TextInst;
import com.luneruniverse.minecraft.mod.nbteditor.packets.OpenEnderChestC2SPacket;
import com.luneruniverse.minecraft.mod.nbteditor.screens.ConfigScreen;
import com.luneruniverse.minecraft.mod.nbteditor.screens.containers.ClientChestScreen;
import com.luneruniverse.minecraft.mod.nbteditor.screens.containers.CursorManager;
import com.luneruniverse.minecraft.mod.nbteditor.server.NBTEditorServer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.EntrypointContainer;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import tsp.headdb.ported.HeadAPI;

public class NBTEditorClient implements ClientModInitializer {
	
	public static final File SETTINGS_FOLDER = new File("nbteditor");
	public static CursorManager CURSOR_MANAGER;
	public static ClientChest CLIENT_CHEST;
	public static NBTEditorServerConn SERVER_CONN;
	
	private static final Map<String, NBTEditorAddon> addons = new HashMap<>();
	public static NBTEditorAddon getAddon(String modId) {
		return addons.get(modId);
	}
	public static Map<String, NBTEditorAddon> getAddons() {
		return Collections.unmodifiableMap(addons);
	}
	
	@Override
	public void onInitializeClient() {
		NBTEditorServer.IS_DEDICATED = false;
		
		if (!SETTINGS_FOLDER.exists())
			SETTINGS_FOLDER.mkdir();
		
		// Has to be registered before the listeners that load dynamic items
		ClientPlayConnectionEvents.INIT.register((handler, client) ->
				DynamicRegistryManagerHolder.setClientManager(handler.registryAccess()));
		
		PictureInPictureRendererRegistry.register(context -> new BlockIconRenderer());
		
		MVMisc.onRegistriesLoad(this::onRegistriesLoad);
	}
	
	private void onRegistriesLoad() {
		CommandHandler.registerCommands();
		try {
			HeadAPI.loadFavorites();
		} catch (IOException e) {
			NBTEditor.LOGGER.error("Error while loading HeadDB favorites", e);
		}
		ContainerIO.loadClass();
		new HeadRefreshThread().start();
		ConfigScreen.loadSettings();
		CURSOR_MANAGER = new CursorManager();
		
		CLIENT_CHEST = new ClientChest(ConfigScreen.isLargeClientChest() ? new LargeClientChestPageCache(5) : new SmallClientChestPageCache(100));
		ClientChestHelper.loadDefaultPages(PageLoadLevel.NORMAL_ITEMS);
		ClientPlayConnectionEvents.INIT.register((handler, client) -> ClientChestHelper.loadDefaultPages(PageLoadLevel.DYNAMIC_ITEMS));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			ClientChestHelper.unloadAllPages(PageLoadLevel.NORMAL_ITEMS);
			DynamicRegistryManagerHolder.setClientManager(null);
		});
		
		ItemStack clientChestIcon = new ItemStack(Items.ENDER_CHEST)
				.manager$setCustomName(TextInst.translatable("itemGroup.nbteditor.client_chest"));
		MVEnchantments.addEnchantment(clientChestIcon, MVEnchantments.getLoyalty(), 1);
		MixinLink.ENCHANT_GLINT_FIX.add(clientChestIcon);
		NBTEditorAPI.registerInventoryTab(clientChestIcon,
				ClientChestScreen::show,
				screen -> screen instanceof CreativeModeInventoryScreen || (screen instanceof InventoryScreen && SERVER_CONN.isEditingExpanded()));
		NBTEditorAPI.registerInventoryTab(new ItemStack(Items.CHEST)
				.manager$setCustomName(TextInst.translatable("itemGroup.nbteditor.inventory")),
				CURSOR_MANAGER::showRoot,
				screen -> screen instanceof ClientChestScreen);
		NBTEditorAPI.registerInventoryTab(new ItemStack(Items.ENDER_CHEST),
				() -> {
					CURSOR_MANAGER.closeRoot();
					SERVER_CONN.send(new OpenEnderChestC2SPacket());
				},
				screen -> (screen instanceof CreativeModeInventoryScreen || screen instanceof InventoryScreen || screen instanceof ClientChestScreen)
						&& SERVER_CONN.isEditingExpanded());
		
		SERVER_CONN = new NBTEditorServerConn();
		
		for (EntrypointContainer<NBTEditorAddon> container : FabricLoader.getInstance()
				.getEntrypointContainers("nbteditor", NBTEditorAddon.class)) {
			addons.put(container.getProvider().getMetadata().getId(), container.getEntrypoint());
		}
		addons.forEach((id, addon) -> addon.onInit());
	}
	
}
