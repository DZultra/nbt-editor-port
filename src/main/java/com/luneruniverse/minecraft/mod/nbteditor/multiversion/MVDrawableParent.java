package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.components.Renderable;

public interface MVDrawableParent {
	public default void render(PoseStack matrices, int mouseX, int mouseY, float delta) {
		MVDrawableHelper.render((Renderable) this, matrices, mouseX, mouseY, delta);
	}
}
