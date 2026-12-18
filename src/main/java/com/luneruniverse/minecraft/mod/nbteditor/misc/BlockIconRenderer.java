package com.luneruniverse.minecraft.mod.nbteditor.misc;

import org.joml.Quaternionfc;

import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;

public class BlockIconRenderer extends PictureInPictureRenderer<BlockIconRenderer.State> {
	
	/**
	 * @param blockEntity May be null
	 */
	public static record State(MovingBlockRenderState block, BlockEntityRenderState blockEntity, Quaternionfc rotation,
			int x0, int y0, int x1, int y1, float scale, ScreenRectangle scissorArea) implements PictureInPictureRenderState {
		@Override
		public ScreenRectangle bounds() {
			return PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea);
		}
	}
	
	@Override
	public Class<State> getRenderStateClass() {
		return State.class;
	}
	
	@Override
	protected void renderToTexture(State state, PoseStack matrices, SubmitNodeCollector collector) {
		MainUtil.client.gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
		matrices.rotate(state.rotation());
		matrices.translate(-0.5, -0.5, -0.5);
		collector.submitMovingBlock(matrices, state.block(), 0);
		if (state.blockEntity() != null)
			MainUtil.client.getBlockEntityRenderDispatcher().submit(state.blockEntity(), matrices, collector, new CameraRenderState());
	}
	
	@Override
	protected float getTranslateY(int height, int guiScale) {
		return height / 2.0f;
	}
	
	@Override
	protected String getTextureLabel() {
		return "nbteditor block icon";
	}
	
}
