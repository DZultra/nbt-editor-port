package com.luneruniverse.minecraft.mod.nbteditor.packets;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IdentifierInst;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class ContainerScreenS2CPacket implements CustomPacketPayload {
	
	public static final Type<ContainerScreenS2CPacket> TYPE = new Type<>(IdentifierInst.of("nbteditor", "container_screen"));
	public static final StreamCodec<FriendlyByteBuf, ContainerScreenS2CPacket> CODEC =
			CustomPacketPayload.codec(ContainerScreenS2CPacket::write, ContainerScreenS2CPacket::new);
	
	public ContainerScreenS2CPacket() {}
	private ContainerScreenS2CPacket(FriendlyByteBuf payload) {}
	
	private void write(FriendlyByteBuf payload) {}
	
	@Override
	public Type<ContainerScreenS2CPacket> type() {
		return TYPE;
	}
	
}
