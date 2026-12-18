package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.mod.nbteditor.misc.MixinLink;
import com.luneruniverse.minecraft.mod.nbteditor.server.NBTEditorServer;
import com.luneruniverse.minecraft.mod.nbteditor.util.CompletableFutureCache;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.util.Util;
import net.minecraft.world.item.Items;

public class DynamicRegistryManagerHolder {
	
	private static final CompletableFutureCache<RegistryAccess> defaultManagerCache =
			new CompletableFutureCache<>(DynamicRegistryManagerHolder::loadDefaultManagerImpl);
	private static final Set<Thread> defaultManagerForced = ConcurrentHashMap.newKeySet();
	private static volatile RegistryCache defaultManagerRegistryCache;
	
	private static volatile RegistryAccess clientManager;
	private static volatile RegistryAccess serverManager;
	
	private static CompletableFuture<RegistryAccess> loadDefaultManagerImpl() {
		CompletableFuture<RegistryAccess> future = new CompletableFuture<>();
		MixinLink.executeCrashableTask(() -> {
			if (MainUtil.client.getResourcePackRepository().getSelectedPacks().isEmpty())
				MainUtil.client.getResourcePackRepository().reload();
			
			// Based on https://github.com/MineLittlePony/HDSkins/blob/f9c6b8e570cae03908598eb629bf92e2f4faf5b3/src/main/java/com/minelittlepony/hdskins/client/gui/player/DummyNetworkHandler.java#L49
			// and https://github.com/MineLittlePony/HDSkins/blob/a19fe3b0d7d98019bafc814a8782b7a263d090b9/src/main/java/com/minelittlepony/hdskins/client/gui/player/DummyNetworkHandler.java#L41
			
			LayeredRegistryAccess<RegistryLayer> combinedRegistries =
					RegistryLayer.createRegistryAccess();
			ResourceManager resourceManager = new MultiPackResourceManager(
					PackType.SERVER_DATA, MainUtil.client.getResourcePackRepository().openAllSelected());
			
			List<RegistryDataLoader.RegistryData<?>> entries = new ArrayList<>();
			entries.addAll(RegistryDataLoader.WORLD_REGISTRIES);
			entries.addAll(RegistryDataLoader.DIMENSION_REGISTRIES);
			
			List<Registry.PendingTags<?>> tags = TagLoader.loadTagsForExistingRegistries(resourceManager, combinedRegistries.getLayer(RegistryLayer.STATIC));
			RegistryAccess.Frozen preceding = combinedRegistries.getAccessForLoading(RegistryLayer.WORLD);
			List<HolderLookup.RegistryLookup<?>> staticRegistries = TagLoader.buildUpdatedLookups(preceding, tags);
			
			RegistryDataLoader.load(resourceManager, staticRegistries, entries, Util.backgroundExecutor()).whenCompleteAsync((dynamicRegistries, e) -> {
				if (e != null) {
					future.completeExceptionally(e);
					return;
				}
				try {
					bindItemComponents(HolderLookup.Provider.create(
							Stream.concat(staticRegistries.stream(), dynamicRegistries.listRegistries())));
					future.complete(combinedRegistries.replaceFrom(RegistryLayer.WORLD, dynamicRegistries).compositeAccess());
				} catch (Throwable e2) {
					future.completeExceptionally(e2);
				}
			}, MainUtil.client);
		});
		return future;
	}
	/**
	 * ItemStacks can't be created until the default components of items are bound, which Minecraft only does when joining a world.
	 * This mod needs ItemStacks before that (client chest, config), so they are bound as soon as the default manager is loaded.
	 * Minecraft overrides these once a world is joined.
	 */
	private static void bindItemComponents(HolderLookup.Provider registries) {
		if (Items.STONE.builtInRegistryHolder().areComponentsBound())
			return;
		BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(registries).forEach(DataComponentInitializers.PendingComponents::apply);
	}
	public static ReloadInstance loadDefaultManager() {
		CompletableFuture<RegistryAccess> future = defaultManagerCache.get();
		
		return new ReloadInstance() {
			@Override
			public CompletableFuture<?> done() {
				return future;
			}
			@Override
			public float getActualProgress() {
				return future.isDone() ? 1 : 0;
			}
		};
	}
	public static void onDefaultManagerLoad(Runnable callback) {
		defaultManagerCache.get().whenComplete((manager, e) -> MixinLink.executeCrashableTask(callback));
	}
	
	public static RegistryAccess getManager() {
		if (NBTEditorServer.isOnServerThread()) {
			if (serverManager == null)
				throw new IllegalStateException("The server manager hasn't been set yet!");
			return serverManager;
		}
		
		if (hasClientManager())
			return clientManager;
		
		if (MixinLink.isOnMainThread() && defaultManagerCache.getStatus() != CompletableFutureCache.Status.LOADED)
			throw new RuntimeException("Cannot synchronously load the default manager on the main thread");
		return defaultManagerCache.get().join();
	}
	public static HolderLookup.Provider get() {
		return getManager();
	}
	
	public static void setClientManager(RegistryAccess manager) {
		clientManager = manager;
	}
	public static void setServerManager(MinecraftServer server) {
		serverManager = server.registryAccess();
	}
	
	public static boolean hasClientManager() {
		return !defaultManagerForced.contains(Thread.currentThread()) && clientManager != null;
	}
	
	public static <T> T withDefaultManager(Supplier<T> callback) {
		if (NBTEditorServer.isOnServerThread())
			throw new IllegalStateException("Cannot use withDefaultManager on the server!");
		
		defaultManagerForced.add(Thread.currentThread());
		try {
			return callback.get();
		} finally {
			defaultManagerForced.remove(Thread.currentThread());
		}
	}
	public static void withDefaultManager(Runnable callback) {
		withDefaultManager(() -> {
			callback.run();
			return null;
		});
	}
	
	public static <T> boolean isOwnedByDefaultManager(Holder.Reference<T> entry) {
		if (NBTEditorServer.isOnServerThread() || defaultManagerCache.getStatus() != CompletableFutureCache.Status.LOADED)
			return false;
		
		if (defaultManagerRegistryCache == null)
			defaultManagerRegistryCache = new RegistryCache(defaultManagerCache.get().join());
		
		@SuppressWarnings("unchecked")
		Registry<T> registry = (Registry<T>) defaultManagerRegistryCache.getRegistry(entry.key().registry()).orElse(null);
		if (registry == null)
			return false;
		
		// Attempting to convert references in static registries to the current registry manager
		// causes a stack overflow as the reference isn't changed
		if (RegistryCache.isRegistryStatic(registry))
			return false;
		
		return entry.owner.canSerialize(registry);
	}
	
}
