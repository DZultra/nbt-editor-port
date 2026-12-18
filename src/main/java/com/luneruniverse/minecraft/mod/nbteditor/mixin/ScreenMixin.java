package com.luneruniverse.minecraft.mod.nbteditor.mixin;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.luneruniverse.minecraft.mod.nbteditor.misc.MixinLink;
import com.luneruniverse.minecraft.mod.nbteditor.screens.ImportScreen;
import com.luneruniverse.minecraft.mod.nbteditor.screens.widgets.CreativeTabWidget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.ClickEvent;

@Mixin(Screen.class)
public class ScreenMixin {
	@Inject(method = "clearWidgets", at = @At("RETURN"))
	private void clearChildren(CallbackInfo info) {
		CreativeTabWidget.addCreativeTabs((Screen) (Object) this);
	}
	
	@Inject(method = "init(II)V", at = @At("RETURN"))
	private void init(int width, int height, CallbackInfo info) {
		CreativeTabWidget.addCreativeTabs((Screen) (Object) this);
	}
	
	@Inject(method = "onFilesDrop", at = @At("HEAD"))
	private void onFilesDropped(List<Path> paths, CallbackInfo info) {
		Screen source = (Screen) (Object) this;
		if (source instanceof AbstractContainerScreen || source instanceof PauseScreen)
			ImportScreen.importFiles(paths, Optional.empty());
	}
	
	@Inject(method = "defaultHandleClickEvent", at = @At("HEAD"), cancellable = true)
	private static void defaultHandleClickEvent(ClickEvent event, Minecraft client, Screen activeScreen, CallbackInfo info) {
		if (event instanceof ClickEvent.OpenFile(String path) && MixinLink.tryRunClickEvent(path))
			info.cancel();
	}
}
