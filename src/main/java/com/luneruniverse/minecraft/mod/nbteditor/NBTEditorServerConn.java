package com.luneruniverse.minecraft.mod.nbteditor;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import com.luneruniverse.minecraft.mod.nbteditor.multiversion.MVMisc;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.TextInst;
import com.luneruniverse.minecraft.mod.nbteditor.packets.ContainerScreenS2CPacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.ProtocolVersionS2CPacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.ResponsePacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.ViewBlockS2CPacket;
import com.luneruniverse.minecraft.mod.nbteditor.packets.ViewEntityS2CPacket;
import com.luneruniverse.minecraft.mod.nbteditor.screens.ConfigScreen;
import com.luneruniverse.minecraft.mod.nbteditor.screens.containers.ClientChestScreen;
import com.luneruniverse.minecraft.mod.nbteditor.screens.containers.ContainerScreen;
import com.luneruniverse.minecraft.mod.nbteditor.server.NBTEditorServer;
import com.luneruniverse.minecraft.mod.nbteditor.server.ServerMVMisc;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.GameType;

public class NBTEditorServerConn {
	
	public enum Status {
		DISCONNECTED,
		CLIENT_ONLY,
		INCOMPATIBLE,
		BOTH
	}
	
	private volatile Status status;
	private boolean containerScreen;
	private int lastRequestId;
	private final Map<Integer, CompletableFuture<CustomPacketPayload>> requests;
	
	public NBTEditorServerConn() {
		status = Status.DISCONNECTED;
		containerScreen = false;
		lastRequestId = -1;
		requests = new ConcurrentHashMap<>();
		
		ClientPlayNetworking.registerGlobalReceiver(ProtocolVersionS2CPacket.TYPE, (packet, context) -> onProtocolVersionPacket(packet));
		ClientPlayNetworking.registerGlobalReceiver(ContainerScreenS2CPacket.TYPE, (packet, context) -> containerScreen = true);
		ClientPlayNetworking.registerGlobalReceiver(ViewBlockS2CPacket.TYPE, (packet, context) -> receiveRequest(packet));
		ClientPlayNetworking.registerGlobalReceiver(ViewEntityS2CPacket.TYPE, (packet, context) -> receiveRequest(packet));
		
		ClientPlayConnectionEvents.INIT.register((handler, client) -> status = Status.CLIENT_ONLY);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> status = Status.DISCONNECTED);
	}
	
	public Status getStatus() {
		return status;
	}
	public boolean isEditingExpanded() {
		if (status != Status.BOTH)
			return false;
		GameType gameMode = MainUtil.client.gameMode.getPlayerMode();
		return (gameMode.isCreative() || gameMode.isSurvival()) && ServerMVMisc.hasPermissionLevel(MainUtil.client.player, 2);
	}
	public boolean isEditingAllowed() {
		return MainUtil.client.gameMode.getPlayerMode().isCreative() || isEditingExpanded();
	}
	
	public boolean isScreenEditable() {
		Screen screen = MainUtil.client.gui.screen();
		return screen instanceof CreativeModeInventoryScreen ||
				screen instanceof ClientChestScreen ||
				screen instanceof ContainerScreen ||
				isEditingExpanded() && (screen instanceof InventoryScreen || containerScreen);
	}
	public void closeContainerScreen() {
		containerScreen = false;
	}
	public boolean isContainerScreen() {
		return containerScreen;
	}
	
	public void send(CustomPacketPayload packet) {
		if (ClientPlayNetworking.canSend(packet.type()))
			ClientPlayNetworking.send(packet);
	}
	public <T extends CustomPacketPayload> CompletableFuture<Optional<T>> sendRequest(Function<Integer, CustomPacketPayload> packet, Class<T> responseType) {
		if (!isEditingExpanded())
			return CompletableFuture.completedFuture(Optional.empty());
		CompletableFuture<CustomPacketPayload> future = new CompletableFuture<>();
		int requestId = ++lastRequestId;
		requests.put(requestId, future);
		send(packet.apply(requestId));
		return future.thenApply(response -> {
			if (responseType.isInstance(response))
				return Optional.of(responseType.cast(response));
			return Optional.<T>empty();
		}).completeOnTimeout(Optional.empty(), 1000, TimeUnit.MILLISECONDS).thenApply(output -> {
			requests.remove(requestId);
			return output;
		});
	}
	private void receiveRequest(ResponsePacket packet) {
		CompletableFuture<CustomPacketPayload> receiver = requests.remove(packet.getRequestId());
		if (receiver != null)
			receiver.complete(packet);
	}
	
	private void onProtocolVersionPacket(ProtocolVersionS2CPacket packet) {
		if (packet.getVersion() == NBTEditorServer.PROTOCOL_VERSION)
			status = Status.BOTH;
		else {
			status = Status.INCOMPATIBLE;
			if (ConfigScreen.isWarnIncompatibleProtocol()) {
				MVMisc.showToast(TextInst.translatable("nbteditor.incompatible_protocol.title"),
						TextInst.translatable("nbteditor.incompatible_protocol.desc"));
			}
		}
	}
	
}
