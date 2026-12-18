package com.luneruniverse.minecraft.mod.nbteditor.packets;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IdentifierInst;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class GetLecternBlockC2SPacket implements CustomPacketPayload {
	
	public static final Type<GetLecternBlockC2SPacket> TYPE = new Type<>(IdentifierInst.of("nbteditor", "get_lectern_block"));
	public static final StreamCodec<FriendlyByteBuf, GetLecternBlockC2SPacket> CODEC =
			CustomPacketPayload.codec(GetLecternBlockC2SPacket::write, GetLecternBlockC2SPacket::new);
	
	private final int requestId;
	
	public GetLecternBlockC2SPacket(int requestId) {
		this.requestId = requestId;
	}
	private GetLecternBlockC2SPacket(FriendlyByteBuf payload) {
		this.requestId = payload.readVarInt();
	}
	
	public int getRequestId() {
		return requestId;
	}
	
	private void write(FriendlyByteBuf payload) {
		payload.writeVarInt(requestId);
	}
	
	@Override
	public Type<GetLecternBlockC2SPacket> type() {
		return TYPE;
	}
	
}
