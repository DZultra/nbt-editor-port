package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.Identifier;

class TexturedButton extends Button {

	protected final Identifier texture;
	protected final int u;
	protected final int v;
	protected final int hoveredVOffset;
	protected final int textureWidth;
	protected final int textureHeight;

	public TexturedButton(int x, int y, int width, int height, int u, int v, int hoveredVOffset,
			Identifier texture, int textureWidth, int textureHeight, Button.OnPress pressAction) {
		super(x, y, width, height, CommonComponents.EMPTY, pressAction, DEFAULT_NARRATION);
		this.textureWidth = textureWidth;
		this.textureHeight = textureHeight;
		this.u = u;
		this.v = v;
		this.hoveredVOffset = hoveredVOffset;
		this.texture = texture;
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor context) {
		int v = this.v;
		if (!isActive())
			v += hoveredVOffset * 2;
		else if (isHovered() || isFocused())
			v += hoveredVOffset;
		context.blit(GuiPipeline.TEXTURED, this.texture, getX(), getY(), this.u, v, this.width, this.height, this.textureWidth, this.textureHeight);
	}

}
