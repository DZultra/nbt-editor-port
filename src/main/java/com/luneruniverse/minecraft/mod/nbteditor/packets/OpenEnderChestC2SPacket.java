package com.luneruniverse.minecraft.mod.nbteditor.packets;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IdentifierInst;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class OpenEnderChestC2SPacket implements CustomPacketPayload {
	
	public static final Type<OpenEnderChestC2SPacket> TYPE = new Type<>(IdentifierInst.of("nbteditor", "open_ender_chest"));
	public static final StreamCodec<FriendlyByteBuf, OpenEnderChestC2SPacket> CODEC =
			CustomPacketPayload.codec(OpenEnderChestC2SPacket::write, OpenEnderChestC2SPacket::new);
	
	public OpenEnderChestC2SPacket() {}
	private OpenEnderChestC2SPacket(FriendlyByteBuf payload) {}
	
	private void write(FriendlyByteBuf payload) {}
	
	@Override
	public Type<OpenEnderChestC2SPacket> type() {
		return TYPE;
	}
	
}
