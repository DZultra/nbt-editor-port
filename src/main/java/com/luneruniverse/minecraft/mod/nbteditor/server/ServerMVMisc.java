package com.luneruniverse.minecraft.mod.nbteditor.server;

import java.util.Collection;

import net.minecraft.server.permissions.Permission;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;

public class ServerMVMisc {
	
	public static boolean isInstanceOfVehicleInventory(MenuProvider factory) {
		return factory instanceof ContainerEntity;
	}
	
	public static Entity createEntity(EntityType<?> entityType, Level world) {
		return entityType.create(world, EntitySpawnReason.COMMAND);
	}
	
	public static boolean hasPermissionLevel(Player player, int level) {
		return player.permissions().hasPermission(
						new Permission.HasCommandLevel(PermissionLevel.byId(level)));
	}
	
	public static <T extends Comparable<T>> Collection<T> getValues(Property<T> property) {
		return property.getPossibleValues();
	}
	
}
