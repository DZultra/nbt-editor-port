package com.luneruniverse.minecraft.mod.nbteditor.misc;

import java.util.function.Consumer;

import org.joml.Vector3fc;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemStack;

public record GlintSpecialModelRenderer<T>(SpecialModelRenderer<T> renderer) implements SpecialModelRenderer<T> {
	
	/** Read by SubmitNodeStorageMixin while the wrapped model is submitted */
	public static boolean addGlint;
	
	@Override
	public void submit(T argument, PoseStack matrices, SubmitNodeCollector collector, int light, int overlay, boolean hasFoil, int outlineColor) {
		addGlint = true;
		try {
			renderer.submit(argument, matrices, collector, light, overlay, hasFoil, outlineColor);
		} finally {
			addGlint = false;
		}
	}
	
	@Override
	public void getExtents(Consumer<Vector3fc> output) {
		renderer.getExtents(output);
	}
	
	@Override
	public T extractArgument(ItemStack item) {
		return renderer.extractArgument(item);
	}
	
}
