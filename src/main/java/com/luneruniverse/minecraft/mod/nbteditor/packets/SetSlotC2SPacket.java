package com.luneruniverse.minecraft.mod.nbteditor.packets;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IdentifierInst;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

public class SetSlotC2SPacket implements CustomPacketPayload {
	
	public static final Type<SetSlotC2SPacket> TYPE = new Type<>(IdentifierInst.of("nbteditor", "set_slot"));
	public static final StreamCodec<RegistryFriendlyByteBuf, SetSlotC2SPacket> CODEC =
			CustomPacketPayload.codec(SetSlotC2SPacket::write, SetSlotC2SPacket::new);
	
	private final int slot;
	private final ItemStack item;
	
	public SetSlotC2SPacket(int slot, ItemStack item) {
		this.slot = slot;
		this.item = item;
	}
	private SetSlotC2SPacket(RegistryFriendlyByteBuf payload) {
		this.slot = payload.readVarInt();
		this.item = ItemStack.OPTIONAL_STREAM_CODEC.decode(payload);
	}
	
	public int getSlot() {
		return slot;
	}
	public ItemStack getItem() {
		return item;
	}
	
	private void write(RegistryFriendlyByteBuf payload) {
		payload.writeVarInt(slot);
		ItemStack.OPTIONAL_STREAM_CODEC.encode(payload, item);
	}
	
	@Override
	public Type<SetSlotC2SPacket> type() {
		return TYPE;
	}
	
}
