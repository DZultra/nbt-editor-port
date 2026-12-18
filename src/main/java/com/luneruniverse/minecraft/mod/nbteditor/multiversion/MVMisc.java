package com.luneruniverse.minecraft.mod.nbteditor.multiversion;

import java.awt.Color;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.luneruniverse.minecraft.mod.nbteditor.misc.MixinLink;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.commands.ClientCommandRegistrationCallback;
import com.luneruniverse.minecraft.mod.nbteditor.multiversion.commands.FabricClientCommandSource;
import com.luneruniverse.minecraft.mod.nbteditor.util.MainUtil;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.ComponentArgument;
import net.minecraft.commands.arguments.blocks.BlockInput;
import net.minecraft.commands.arguments.blocks.BlockStateArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.SuspiciousStewEffects;
import net.minecraft.world.item.component.SuspiciousStewEffects.Entry;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueOutput;

public class MVMisc {

	public static Optional<InputStream> getResource(Identifier id) throws IOException {
		try {
			return MainUtil.client.getResourceManager().getResource(id).map(resource -> {
						try {
							return resource.open();
						} catch (IOException e) {
							throw new UncheckedIOException(e);
						}
					});
		} catch (UncheckedIOException e) {
			if (e.getMessage() != null) {
				IOException checkedE = new IOException(e.getMessage(), e.getCause());
				checkedE.setStackTrace(e.getStackTrace());
				throw checkedE;
			}
			throw e.getCause();
		}
	}

	public static ArgumentType<ItemInput> getItemStackArg() {
		return ItemArgument.item();
	}
	public static ArgumentType<BlockInput> getBlockStateArg() {
		return BlockStateArgument.block();
	}
	public static ArgumentType<Component> getTextArg() {
		return ComponentArgument.textComponent();
	}

	public static void registerCommands(Consumer<CommandDispatcher<FabricClientCommandSource>> callback) {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> callback.accept(dispatcher));
	}

	public static Button newButton(int x, int y, int width, int height, Component message, Button.OnPress onPress, MVTooltip tooltip) {
		Tooltip newTooltip = (tooltip == null ? null : tooltip.toNewTooltip());
		return Button.builder(message, onPress).bounds(x, y, width, height).tooltip(newTooltip).build();
	}
	public static Button newButton(int x, int y, int width, int height, Component message, Button.OnPress onPress) {
		return newButton(x, y, width, height, message, onPress, null);
	}

	public static Button newTexturedButton(int x, int y, int width, int height, int hoveredVOffset, Identifier img, Button.OnPress onPress, MVTooltip tooltip) {
		Button output = new TexturedButton(
						x, y, width, height, 0, 0, hoveredVOffset, img, width, height + hoveredVOffset, onPress);
		if (tooltip != null) {
			output.setTooltip(tooltip.toNewTooltip());
		}
		return output;
	}
	public static Button newTexturedButton(int x, int y, int width, int height, int hoveredVOffset, Identifier img, Button.OnPress onPress) {
		return newTexturedButton(x, y, width, height, hoveredVOffset, img, onPress, null);
	}

	public static boolean isCreativeInventoryTabSelected() {
		return MainUtil.client.gui.screen() instanceof CreativeModeInventoryScreen screen && screen.isInventoryOpen();
	}

	public static boolean isValidChar(char c) {
		return c != '§' && c >= ' ' && c != 127;
	}
	public static String stripInvalidChars(String str, boolean allowLinebreaks) {
		StringBuilder output = new StringBuilder();
		for (char c : str.toCharArray()) {
			if (isValidChar(c)) {
				output.append(c);
			} else if (allowLinebreaks && c == '\n') {
				output.append(c);
			}
		}
		return output.toString();
	}

	public static String getContent(Component text) {
		StringBuilder output = new StringBuilder();
		text.getContents().visitUnbounded(str -> {
			output.append(str);
			return Optional.empty();
		});
		return output.toString();
	}

	public static void addEffectToStew(ItemStack item, MobEffect effect, int duration) {
		item.update(DataComponents.SUSPICIOUS_STEW_EFFECTS, new SuspiciousStewEffects(List.of()), effects -> effects.withEffectAdded(new Entry(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect), duration)));
	}

	public static void sendC2SPacket(Packet<?> packet) {
		MainUtil.client.getConnection().send(packet);
	}

	public static CompoundTag readNbt(InputStream stream) throws IOException {
		return (CompoundTag) NbtIo.readAnyTag(new DataInputStream(stream), NbtAccounter.unlimitedHeap());
	}
	public static CompoundTag readCompressedNbt(InputStream stream) throws IOException {
		return NbtIo.readCompressed(stream, NbtAccounter.unlimitedHeap());
	}
	public static void writeNbt(CompoundTag nbt, OutputStream stream) throws IOException {
		NbtIo.writeUnnamedTagWithFallback(nbt, new DataOutputStream(stream));
	}
	public static void writeCompressedNbt(CompoundTag nbt, OutputStream stream) throws IOException {
		NbtIo.writeCompressed(nbt, stream);
	}
	public static CompoundTag readNbt(File file) throws IOException {
		try (FileInputStream stream = new FileInputStream(file)) {
			return readNbt(stream);
		}
	}
	public static void writeNbt(CompoundTag nbt, File file) throws IOException {
		try (FileOutputStream stream = new FileOutputStream(file)) {
			writeNbt(nbt, stream);
		}
	}
	public static void writeCompressedNbt(CompoundTag nbt, File file) throws IOException {
		try (FileOutputStream stream = new FileOutputStream(file)) {
			writeCompressedNbt(nbt, stream);
		}
	}

	public static String getClickEventActionName(ClickEvent.Action action) {
		return action.getSerializedName();
	}
	public static String getHoverEventActionName(HoverEvent.Action action) {
		return action.getSerializedName();
	}
	public static JsonElement getHoverEventContentsJson(HoverEvent event) {
		JsonObject json = HoverEvent.CODEC.encodeStart(getJsonOps(), event).getOrThrow().getAsJsonObject();
		if (event.action() == HoverEvent.Action.SHOW_TEXT)
			return json.get("value");
		json.remove("action");
		return json;
	}
	public static HoverEvent getHoverEvent(HoverEvent.Action action, JsonElement contents) {
		JsonObject json;
		if (action == HoverEvent.Action.SHOW_TEXT) {
			json = new JsonObject();
			json.add("value", contents);
		} else
			json = contents.getAsJsonObject();
		json.addProperty("action", action.getSerializedName());
		return HoverEvent.CODEC.parse(getJsonOps(), json).getOrThrow();
	}
	private static DynamicOps<JsonElement> getJsonOps() {
		return DynamicRegistryManagerHolder.get().createSerializationContext(JsonOps.INSTANCE);
	}

	public static String getClickEventValue(ClickEvent event) {
		if (event instanceof ClickEvent.RunCommand(String command)) return command;
		if (event instanceof ClickEvent.SuggestCommand(String command)) return command;
		if (event instanceof ClickEvent.OpenUrl(URI uri)) return uri.toString();
		if (event instanceof ClickEvent.OpenFile(String path)) return path;
		if (event instanceof ClickEvent.CopyToClipboard(String value)) return value;
		if (event instanceof ClickEvent.ChangePage(int page)) return String.valueOf(page);
		return "";
	}

	public static void setCursor(EditBox textField, int cursor) {
		textField.moveCursorTo(cursor, false);
	}

	public static char getChar(ChatFormatting formatting) {
		return formatting.toString().charAt(1);
	}
	public static String getName(ChatFormatting formatting) {
		return formatting.name().toLowerCase(Locale.ROOT);
	}
	public static ChatFormatting getFormattingByName(String name) {
		for (ChatFormatting formatting : ChatFormatting.values()) {
			if (getName(formatting).equals(name))
				return formatting;
		}
		return null;
	}
	public static boolean isColor(ChatFormatting formatting) {
		return TextColor.fromLegacyFormat(formatting) != null;
	}
	public static int getColor(ChatFormatting formatting) {
		return TextColor.fromLegacyFormat(formatting).getValue();
	}

	/**
	 * @return The components added (present) and removed (empty) by the patch
	 */
	public static Map<DataComponentType<?>, Optional<?>> getComponentChanges(DataComponentPatch patch) {
		Map<DataComponentType<?>, Optional<?>> output = new LinkedHashMap<>();
		DataComponentPatch.SplitResult split = patch.split();
		for (TypedDataComponent<?> component : split.added())
			output.put(component.type(), Optional.of(component.value()));
		for (DataComponentType<?> type : split.removed())
			output.put(type, Optional.empty());
		return output;
	}
	public static boolean hasComponentChange(DataComponentPatch patch, DataComponentType<?> type) {
		return getComponentChanges(patch).containsKey(type);
	}

	public static EntityType<?> getEntityType(ItemStack item) {
		return TypedEntityData.getType(item);
	}

	public static MobEffectInstance newStatusEffectInstance(MobEffect effect, int duration) {
		return new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect), duration);
	}
	public static MobEffectInstance newStatusEffectInstance(MobEffect effect, int duration, int amplifier, boolean ambient, boolean showParticles, boolean showIcon) {
		return new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect), duration, amplifier, ambient, showParticles, showIcon);
	}

	public static MobEffect getEffectType(MobEffectInstance effect) {
		return effect.getEffect().value();
	}

	public static BookViewScreen.BookAccess getBookContents(List<Component> pages) {
		return new BookViewScreen.BookAccess(pages);
	}

	public static boolean isWrittenBookContents(BookViewScreen.BookAccess contents) {
		return MixinLink.WRITTEN_BOOK_CONTENTS.getIfPresent(contents) != null;
	}

	public static void showToast(Component title, Component description) {
		MainUtil.client.gui.toastManager().addToast(new SystemToast(SystemToast.SystemToastId.PACK_LOAD_FAILURE, title, description));
	}

	public static void setInitialFocus(Screen screen, GuiEventListener element, Consumer<GuiEventListener> superCall) {
		superCall.accept(element);
		screen.setFocused(element);
	}

	public static void onRegistriesLoad(Runnable callback) {
		DynamicRegistryManagerHolder.onDefaultManagerLoad(callback);
	}

	public static <T> T withDefaultRegistryManager(Supplier<T> callback) {
		return DynamicRegistryManagerHolder.withDefaultManager(callback);
	}
	public static CommandSourceStack getCommandSource(Entity entity) {
		return new CommandSourceStack(
						CommandSource.NULL, entity.position(), entity.getRotationVector(), null, PermissionSet.NO_PERMISSIONS, null, entity);
	}

	public static ProfilerFiller getProfiler() {
		return Profiler.get();
	}

	public static PotionContents newPotionContentsComponent(Optional<Holder<Potion>> potion, Optional<Integer> customColor, List<MobEffectInstance> customEffects) {
		return new PotionContents(potion, customColor, customEffects, Optional.empty());
	}

	public static void addBlockEntityNbtWithoutXYZ(ItemStack item, BlockEntity entity) {
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, DynamicRegistryManagerHolder.get());
		entity.saveCustomOnly(output);
		entity.removeComponentsFromTag(output);
		BlockItem.setBlockEntityData(item, entity.getType(), output);
		item.applyComponents(entity.collectComponents());
	}

	public static int scaleRgb(int argb, double scale) {
		Color color = new Color(argb, true);
		int r = (int) (color.getRed() * scale);
		int g = (int) (color.getGreen() * scale);
		int b = (int) (color.getBlue() * scale);
		return new Color(r, g, b, color.getAlpha()).getRGB();
	}

	public static CreativeModeInventoryScreen newCreativeInventoryScreen(LocalPlayer player) {
		return new CreativeModeInventoryScreen(
						player, player.connection.enabledFeatures(), MainUtil.client.options.operatorItemsTab().get());
	}

	public static Component getName(Item item) {
		return item.getName(new ItemStack(item));
	}

	public static boolean isSignItem(Item item) {
		return item instanceof BlockItem blockItem && blockItem.getBlock() instanceof SignBlock;
	}

	public static boolean hasControlDown() {
		return MainUtil.client.hasControlDown();
	}

	public static boolean hasShiftDown() {
		return MainUtil.client.hasShiftDown();
	}

	public static boolean hasAltDown() {
		return MainUtil.client.hasAltDown();
	}

	/**
	 * @throws IllegalArgumentException If the value isn't valid for the action
	 */
	public static ClickEvent createClickEvent(ClickEvent.Action action, String value) {
		return switch (action) {
			case OPEN_URL -> {
				try {
					yield new ClickEvent.OpenUrl(Util.parseAndValidateUntrustedUri(value));
				} catch (URISyntaxException e) {
					throw new IllegalArgumentException("Invalid URL: " + value, e);
				}
			}
			case OPEN_FILE -> new ClickEvent.OpenFile(value);
			case RUN_COMMAND -> new ClickEvent.RunCommand(value);
			case SUGGEST_COMMAND -> new ClickEvent.SuggestCommand(value);
			case CHANGE_PAGE -> {
				int page = Integer.parseInt(value);
				if (page < 1)
					throw new IllegalArgumentException("Invalid page: " + value);
				yield new ClickEvent.ChangePage(page);
			}
			case COPY_TO_CLIPBOARD -> new ClickEvent.CopyToClipboard(value);
			default -> throw new IllegalArgumentException("Unsupported click event: " + action);
		};
	}

	public static void triggerButtonPress(Button button) {
		button.onPress(new MouseButtonEvent(button.getX() + button.getWidth() / 2.0, button.getY() + button.getHeight() / 2.0,
				new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0)));
	}

	public static Style withFont(Style style, Identifier font) {
		return style.withFont(font == null ? null : new FontDescription.Resource(font));
	}

	/**
	 * @return The font of the style, or null if it's not set or not an identifier (sprites)
	 */
	public static Identifier getFontIdentifier(Style style) {
		return style.font instanceof FontDescription.Resource(Identifier id) ? id : null;
	}

}
