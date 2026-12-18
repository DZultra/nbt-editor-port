package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.screens.Screen;

public interface MVScreenParent {
	public default void renderBackground(PoseStack matrices) {
		MVDrawableHelper.renderBackground((Screen) this, matrices);
	}
}
