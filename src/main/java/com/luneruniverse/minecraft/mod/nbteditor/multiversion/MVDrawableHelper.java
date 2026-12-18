package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import java.util.List;
import java.util.function.Consumer;

import org.joml.Matrix3x2f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.luneruniverse.minecraft.mod.nbteditor.misc.BlockIconRenderer;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Minecraft passes a single {@link GuiGraphicsExtractor} (with its own 2D pose) when rendering.
 * This mod passes a {@link PoseStack} around instead, which is linked to the extractor that it draws to.
 * All draw methods apply the PoseStack on top of the extractor's pose.
 */
public class MVDrawableHelper {
	
	private static final Cache<PoseStack, GuiGraphicsExtractor> drawContexts = CacheBuilder.newBuilder().weakKeys().weakValues().build();
	public static PoseStack getMatrices(GuiGraphicsExtractor context) {
		PoseStack matrices = new PoseStack();
		drawContexts.put(matrices, context);
		return matrices;
	}
	public static GuiGraphicsExtractor getDrawContext(PoseStack matrices) {
		return drawContexts.getIfPresent(matrices);
	}
	
	/**
	 * Applies the x/y translation, rotation, and scale of the PoseStack to the extractor while drawing
	 */
	public static void draw(PoseStack matrices, Consumer<GuiGraphicsExtractor> drawer) {
		GuiGraphicsExtractor context = getDrawContext(matrices);
		Matrix4f matrix = matrices.last().pose();
		context.pose().pushMatrix();
		try {
			context.pose().mul(new Matrix3x2f(matrix.m00(), matrix.m01(), matrix.m10(), matrix.m11(), matrix.m30(), matrix.m31()));
			drawer.accept(context);
		} finally {
			context.pose().popMatrix();
		}
	}
	
	/**
	 * Calls a vanilla extractRenderState method with the PoseStack and mouse position applied
	 */
	public static void extract(PoseStack matrices, int mouseX, int mouseY, Consumer<GuiGraphicsExtractor> extractor) {
		draw(matrices, context -> {
			int prevMouseX = context.mouseX;
			int prevMouseY = context.mouseY;
			context.mouseX = mouseX;
			context.mouseY = mouseY;
			try {
				extractor.accept(context);
			} finally {
				context.mouseX = prevMouseX;
				context.mouseY = prevMouseY;
			}
		});
	}
	
	public static void render(Renderable caller, PoseStack matrices, int mouseX, int mouseY, float delta) {
		extract(matrices, mouseX, mouseY, caller::extractRenderState);
	}
	
	
	public static void fill(PoseStack matrices, int x1, int y1, int x2, int y2, int color) {
		draw(matrices, context -> context.fill(x1, y1, x2, y2, color));
	}
	public static void fillGradient(PoseStack matrices, int x1, int y1, int x2, int y2, int topColor, int bottomColor) {
		draw(matrices, context -> context.fillGradient(x1, y1, x2, y2, topColor, bottomColor));
	}
	
	public static void drawText(PoseStack matrices, Font textRenderer, Component text, int x, int y, int color, boolean shadow) {
		draw(matrices, context -> context.text(textRenderer, text, x, y, color, shadow));
	}
	public static void drawTextWithShadow(PoseStack matrices, Font textRenderer, Component text, int x, int y, int color) {
		drawText(matrices, textRenderer, text, x, y, color, true);
	}
	public static void drawCenteredTextWithShadow(PoseStack matrices, Font textRenderer, Component text, int x, int y, int color) {
		drawText(matrices, textRenderer, text, x - textRenderer.width(text) / 2, y, color, true);
	}
	
	public static void drawTexture(PoseStack matrices, Identifier texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) {
		draw(matrices, context -> context.blit(GuiPipeline.TEXTURED, texture, x, y, u, v, width, height, textureWidth, textureHeight));
	}
	public static void drawTexture(PoseStack matrices, Identifier texture, int x, int y, float u, float v, int width, int height) {
		drawTexture(matrices, texture, x, y, u, v, width, height, 256, 256);
	}
	
	public static void renderTooltip(PoseStack matrices, List<FormattedCharSequence> lines, int x, int y) {
		Matrix4f matrix = matrices.last().pose();
		getDrawContext(matrices).setTooltipForNextFrame(MainUtil.client.font, lines, x + (int) matrix.m30(), y + (int) matrix.m31());
	}
	
	public static void renderItem(PoseStack matrices, ItemStack item, int x, int y) {
		draw(matrices, context -> {
			context.item(item, x, y);
			context.itemDecorations(MainUtil.client.font, item, x, y);
		});
	}
	
	public static void drawEntity(PoseStack matrices, Entity entity, Quaternionf rotation, int x, int y, float size, float tickDelta) {
		EntityRenderState state = MainUtil.client.getEntityRenderDispatcher().extractEntity(entity, tickDelta);
		state.shadowPieces.clear();
		
		ScreenRectangle area = getIconArea(matrices, x, y, size);
		getDrawContext(matrices).entity(state, size * matrices.last().pose().m00(), new Vector3f(), rotation, null,
				area.left(), area.top(), area.right(), area.bottom());
	}
	public static void drawBlock(PoseStack matrices, MovingBlockRenderState block, BlockEntity blockEntity, Quaternionf rotation, int x, int y, float size, float tickDelta) {
		ScreenRectangle area = getIconArea(matrices, x, y, size);
		GuiGraphicsExtractor context = getDrawContext(matrices);
		context.guiRenderState.addPicturesInPictureState(new BlockIconRenderer.State(block, getRenderState(blockEntity, tickDelta), rotation,
				area.left(), area.top(), area.right(), area.bottom(), size * matrices.last().pose().m00(), context.scissorStack.peek()));
	}
	private static ScreenRectangle getIconArea(PoseStack matrices, int x, int y, float size) {
		Matrix4f matrix = matrices.last().pose();
		int centerX = (int) (x * matrix.m00() + matrix.m30());
		int centerY = (int) (y * matrix.m11() + matrix.m31());
		int radius = (int) (size * matrix.m00() * 3);
		return new ScreenRectangle(centerX - radius, centerY - radius, radius * 2, radius * 2);
	}
	private static <T extends BlockEntity> BlockEntityRenderState getRenderState(T blockEntity, float tickDelta) {
		if (blockEntity == null)
			return null;
		// tryExtractRenderState skips block entities that are far away from the camera
		BlockEntityRenderer<T, BlockEntityRenderState> renderer = MainUtil.client.getBlockEntityRenderDispatcher().getRenderer(blockEntity);
		if (renderer == null)
			return null;
		BlockEntityRenderState state = renderer.createRenderState();
		renderer.extractRenderState(blockEntity, state, tickDelta, Vec3.atCenterOf(blockEntity.getBlockPos()), null);
		state.lightCoords = LightCoordsUtil.FULL_BRIGHT;
		return state;
	}
	
	public static void renderBackground(Screen screen, PoseStack matrices) {
		// Minecraft renders the background before the screen itself, and it can only be blurred once per frame
	}
	
	public static void drawSlotHighlight(PoseStack matrices, int x, int y, int color) {
		fill(matrices, x, y, x + 16, y + 16, color);
	}
	
	public static void enableScissor(PoseStack matrices, int x, int y, int width, int height) {
		getDrawContext(matrices).enableScissor(x, y, x + width, y + height);
	}
	public static void disableScissor(PoseStack matrices) {
		getDrawContext(matrices).disableScissor();
	}
	
}
