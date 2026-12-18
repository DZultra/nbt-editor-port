package com.luneruniverse.minecraft.mod.nbteditor.packets;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public interface ResponsePacket extends CustomPacketPayload {
	public int getRequestId();
}
