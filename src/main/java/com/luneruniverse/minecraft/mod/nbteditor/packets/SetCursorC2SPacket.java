package com.luneruniverse.minecraft.mod.nbteditor.packets;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IdentifierInst;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

public class SetCursorC2SPacket implements CustomPacketPayload {
	
	public static final Type<SetCursorC2SPacket> TYPE = new Type<>(IdentifierInst.of("nbteditor", "set_cursor"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SetCursorC2SPacket> CODEC =
			CustomPacketPayload.codec(SetCursorC2SPacket::write, SetCursorC2SPacket::new);
	
	private final ItemStack item;
	
	public SetCursorC2SPacket(ItemStack item) {
		this.item = item;
	}
	private SetCursorC2SPacket(RegistryFriendlyByteBuf payload) {
		this.item = ItemStack.OPTIONAL_STREAM_CODEC.decode(payload);
	}
	
	public ItemStack getItem() {
		return item;
	}
	
	private void write(RegistryFriendlyByteBuf payload) {
		ItemStack.OPTIONAL_STREAM_CODEC.encode(payload, item);
	}
	
	@Override
	public Type<SetCursorC2SPacket> type() {
		return TYPE;
	}
	
}
