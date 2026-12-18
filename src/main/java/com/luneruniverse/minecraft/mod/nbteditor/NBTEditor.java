package com.luneruniverse.minecraft.mod.nbteditor;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.DynamicRegistryManagerHolder;
import com.luneruniverse.minecraft.mod.nbteditor.packets.ContainerScreenS2CPacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.GetBlockC2SPacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.GetEntityC2SPacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.GetLecternBlockC2SPacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.OpenEnderChestC2SPacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.ProtocolVersionS2CPacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.SetBlockC2SPacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.SetCursorC2SPacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.SetEntityC2SPacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.SetSlotC2SPacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.SummonEntityC2SPacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.ViewBlockS2CPacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.ViewEntityS2CPacket;
import com.luneruniverse.minecraft.mod.nbteditor.server.NBTEditorServer;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;

public class NBTEditor implements ModInitializer {
	
	public static final Logger LOGGER = LogManager.getLogger("nbteditor");
	public static NBTEditorServer SERVER;
	
	// FriendlyByteBuf#readNbt doesn't accept more than this
	private static final int MAX_NBT_PACKET_SIZE = 2 * 1024 * 1024;
	
	@Override
	public void onInitialize() {
		registerPackets();
		
		SERVER = new NBTEditorServer();
		
		ServerLifecycleEvents.SERVER_STARTING.register(DynamicRegistryManagerHolder::setServerManager);
	}
	
	private static void registerPackets() {
		PayloadTypeRegistry<RegistryFriendlyByteBuf> clientbound = PayloadTypeRegistry.clientboundPlay();
		clientbound.register(ContainerScreenS2CPacket.TYPE, ContainerScreenS2CPacket.CODEC);
		clientbound.register(ProtocolVersionS2CPacket.TYPE, ProtocolVersionS2CPacket.CODEC);
		clientbound.registerLarge(ViewBlockS2CPacket.TYPE, ViewBlockS2CPacket.CODEC, MAX_NBT_PACKET_SIZE);
		clientbound.registerLarge(ViewEntityS2CPacket.TYPE, ViewEntityS2CPacket.CODEC, MAX_NBT_PACKET_SIZE);
		
		PayloadTypeRegistry<RegistryFriendlyByteBuf> serverbound = PayloadTypeRegistry.serverboundPlay();
		serverbound.register(GetBlockC2SPacket.TYPE, GetBlockC2SPacket.CODEC);
		serverbound.register(GetEntityC2SPacket.TYPE, GetEntityC2SPacket.CODEC);
		serverbound.register(GetLecternBlockC2SPacket.TYPE, GetLecternBlockC2SPacket.CODEC);
		serverbound.register(OpenEnderChestC2SPacket.TYPE, OpenEnderChestC2SPacket.CODEC);
		serverbound.registerLarge(SetBlockC2SPacket.TYPE, SetBlockC2SPacket.CODEC, MAX_NBT_PACKET_SIZE);
		serverbound.registerLarge(SetCursorC2SPacket.TYPE, SetCursorC2SPacket.CODEC, MAX_NBT_PACKET_SIZE);
		serverbound.registerLarge(SetEntityC2SPacket.TYPE, SetEntityC2SPacket.CODEC, MAX_NBT_PACKET_SIZE);
		serverbound.registerLarge(SetSlotC2SPacket.TYPE, SetSlotC2SPacket.CODEC, MAX_NBT_PACKET_SIZE);
		serverbound.registerLarge(SummonEntityC2SPacket.TYPE, SummonEntityC2SPacket.CODEC, MAX_NBT_PACKET_SIZE);
	}
	
}
