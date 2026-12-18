package com.luneruniverse.minecraft.mod.nbteditor.packets;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.IdentifierInst;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVRegistryKeys;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

public class GetBlockC2SPacket implements CustomPacketPayload {
	
	public static final Type<GetBlockC2SPacket> TYPE = new Type<>(IdentifierInst.of("nbteditor", "get_block"));
	public static final StreamCodec<FriendlyByteBuf, GetBlockC2SPacket> CODEC =
			CustomPacketPayload.codec(GetBlockC2SPacket::write, GetBlockC2SPacket::new);
	
	private final int requestId;
	private final ResourceKey<Level> world;
	private final BlockPos pos;
	
	public GetBlockC2SPacket(int requestId, ResourceKey<Level> world, BlockPos pos) {
		this.requestId = requestId;
		this.world = world;
		this.pos = pos;
	}
	private GetBlockC2SPacket(FriendlyByteBuf payload) {
		this.requestId = payload.readVarInt();
		this.world = payload.readResourceKey(MVRegistryKeys.WORLD);
		this.pos = payload.readBlockPos();
	}
	
	public int getRequestId() {
		return requestId;
	}
	public ResourceKey<Level> getWorld() {
		return world;
	}
	public BlockPos getPos() {
		return pos;
	}
	
	private void write(FriendlyByteBuf payload) {
		payload.writeVarInt(requestId);
		payload.writeResourceKey(world);
		payload.writeBlockPos(pos);
	}
	
	@Override
	public Type<GetBlockC2SPacket> type() {
		return TYPE;
	}
	
}
