package com.luneruniverse.minecraft.mod.nbteditor.packets;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IdentifierInst;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class ProtocolVersionS2CPacket implements CustomPacketPayload {
	
	public static final Type<ProtocolVersionS2CPacket> TYPE = new Type<>(IdentifierInst.of("nbteditor", "protocol_version"));
	public static final StreamCodec<FriendlyByteBuf, ProtocolVersionS2CPacket> CODEC =
			CustomPacketPayload.codec(ProtocolVersionS2CPacket::write, ProtocolVersionS2CPacket::new);
	
	private final int version;
	
	public ProtocolVersionS2CPacket(int version) {
		this.version = version;
	}
	private ProtocolVersionS2CPacket(FriendlyByteBuf payload) {
		this.version = payload.readVarInt();
	}
	
	public int getVersion() {
		return version;
	}
	
	private void write(FriendlyByteBuf payload) {
		payload.writeVarInt(version);
	}
	
	@Override
	public Type<ProtocolVersionS2CPacket> type() {
		return TYPE;
	}
	
}
