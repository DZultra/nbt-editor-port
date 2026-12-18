package com.luneruniverse.minecraft.mod.nbteditor.gametest;

import java.util.Objects;

import com.luneruniverse.minecraft.mod.nbteditor.misc.MixinLink;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.TextInst;
import com.luneruniverse.minecraft.mod.nbteditor.screens.NBTEditorScreen;
import com.luneruniverse.minecraft.mod.nbteditor.screens.containers.ContainerScreen;
import com.luneruniverse.minecraft.mod.nbteditor.util.SnbtUtil;
import com.luneruniverse.minecraft.mod.nbteditor.util.StringJsonWriterQuoted;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.inventory.Slot;

public class NBTEditorClientGameTest implements FabricClientGameTest {
	
	private static final int NAME_X = 145;
	private static final int SAVE_X = 254;
	private static final int NAME_Y = 32;
	
	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().adjustSettings(settings -> {
			settings.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
			settings.setAllowCommands(true);
		}).create()) {
			context.waitTicks(20);
			world.getServer().runCommand("execute as @a at @s run tp @s ~ ~ ~ 0 8");
			
			testSnbt(context);
			testItem(context, world);
			testContainers(context, world);
			testBlock(context, world);
			testEntity(context, world);
		}
	}
	
	private void testSnbt(ClientGameTestContext context) {
		context.runOnClient(client -> {
			for (String snbt : new String[] {"{a:[1b,2b],'1x':\"q\\\"x\\\\\",b:{c:[I;1,2],d:'it\\'s'}}", "{a:NaNd,b:[Infinityf]}", "[1,'a',{}]"}) {
				Tag nbt = parse(snbt);
				assertEquals(nbt, parse(new StringJsonWriterQuoted().apply(nbt)));
			}
			Component name = Component.literal("Name").withStyle(ChatFormatting.RED);
			assertEquals(name, TextInst.fromNbtElement(TextInst.toNbtElement(name)));
		});
	}
	private static Tag parse(String snbt) {
		try {
			return SnbtUtil.parse(new StringReader(snbt));
		} catch (CommandSyntaxException e) {
			throw new AssertionError("Failed to parse " + snbt, e);
		}
	}
	
	private void testItem(ClientGameTestContext context, TestSingleplayerContext world) {
		give(context, world, "diamond_sword[custom_name='Old']");
		openCommand(context, "nbt", NBTEditorScreen.class);
		rename(context, "Sword");
		assertEquals("OldSword", world.getServer().computeOnServer(
				server -> getPlayer(server).getMainHandItem().getHoverName().getString()));
		close(context);
	}
	
	// Space has to open the editor for the hovered slot, even though it makes Minecraft ignore the cursor
	private void testContainers(ClientGameTestContext context, TestSingleplayerContext world) {
		give(context, world, "shulker_box[container=[{slot:0,item:{id:'diamond'}}]]");
		openCommand(context, "open", ContainerScreen.class);
		editFirstSlot(context);
		close(context);
		
		world.getServer().runCommand("item replace entity @a enderchest.0 with emerald");
		context.waitTicks(5);
		openCommand(context, "open echest", AbstractContainerScreen.class);
		editFirstSlot(context);
		rename(context, "Gem");
		assertEquals("EmeraldGem", world.getServer().computeOnServer(server -> getPlayer(server)
				.getEnderChestInventory().getItem(0).getHoverName().getString()));
		close(context);
	}
	private void editFirstSlot(ClientGameTestContext context) {
		int[] pos = context.computeOnClient(client -> {
			AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) client.gui.screen();
			return new int[] {(screen.width - 176) / 2 + 16, (screen.height - 168) / 2 + 26};
		});
		setCursor(context, pos[0], pos[1]);
		context.runOnClient(client -> {
			Slot slot = MixinLink.getHoveredSlot((AbstractContainerScreen<?>) client.gui.screen());
			assertEquals(0, slot == null ? null : slot.index);
		});
		context.getInput().pressKey(InputConstants.KEY_SPACE);
		context.waitForScreen(NBTEditorScreen.class);
	}
	
	private void testBlock(ClientGameTestContext context, TestSingleplayerContext world) {
		give(context, world, "air");
		world.getServer().runCommand("execute at @a run setblock ~ ~1 ~2 chest{CustomName:'Old'}");
		context.waitTicks(5);
		openCommand(context, "nbt", NBTEditorScreen.class);
		rename(context, "Chest");
		context.takeScreenshot("block-editor");
		assertEquals("OldChest", world.getServer().computeOnServer(server -> {
			ServerPlayer player = getPlayer(server);
			return ((Nameable) player.level().getBlockEntity(player.blockPosition().offset(0, 1, 2))).getCustomName().getString();
		}));
		close(context);
		world.getServer().runCommand("execute at @a run setblock ~ ~1 ~2 air");
	}
	
	private void testEntity(ClientGameTestContext context, TestSingleplayerContext world) {
		world.getServer().runCommand("execute at @a run summon pig ~ ~1 ~2 {NoAI:1b,NoGravity:1b,CustomName:'Old'}");
		context.waitTicks(10);
		openCommand(context, "nbt", NBTEditorScreen.class);
		rename(context, "Pig");
		context.takeScreenshot("entity-editor");
		assertEquals("OldPig", world.getServer().computeOnServer(server -> {
			ServerPlayer player = getPlayer(server);
			return player.level().getEntitiesOfClass(Pig.class, player.getBoundingBox().inflate(5)).getFirst().getCustomName().getString();
		}));
		close(context);
	}
	
	private static ServerPlayer getPlayer(MinecraftServer server) {
		return server.getPlayerList().getPlayers().getFirst();
	}
	
	private void give(ClientGameTestContext context, TestSingleplayerContext world, String item) {
		world.getServer().runCommand("item replace entity @a weapon.mainhand with " + item);
		context.waitTicks(5);
	}
	
	private void openCommand(ClientGameTestContext context, String command, Class<? extends Screen> screen) {
		context.runOnClient(client -> client.player.connection.sendCommand(command));
		context.waitFor(client -> screen.isInstance(client.gui.screen()));
		context.waitTicks(3);
	}
	
	private void rename(ClientGameTestContext context, String suffix) {
		click(context, NAME_X, NAME_Y);
		context.getInput().typeChars(suffix);
		click(context, SAVE_X, NAME_Y);
		context.waitTicks(10);
	}
	
	private void click(ClientGameTestContext context, int x, int y) {
		setCursor(context, x, y);
		context.getInput().pressMouse(InputConstants.MOUSE_BUTTON_LEFT);
		context.waitTicks(2);
	}
	private void setCursor(ClientGameTestContext context, int x, int y) {
		int scale = context.computeOnClient(client -> (int) client.getWindow().getGuiScale());
		context.getInput().setCursorPos(x * scale, y * scale);
		context.waitTicks(2);
	}
	
	private void close(ClientGameTestContext context) {
		context.runOnClient(client -> {
			if (client.player.containerMenu != client.player.inventoryMenu)
				client.player.closeContainer();
			client.gui.setScreen(null);
		});
		context.waitTicks(5);
	}
	
	private static void assertEquals(Object expected, Object actual) {
		if (!Objects.equals(expected, actual))
			throw new AssertionError("Expected " + expected + ", but got " + actual);
	}
	
}
