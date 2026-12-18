package dev.huicat.farbound;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.util.function.Consumer;

public final class SettingsScreen extends Screen {
    public static final KeyMapping OPEN = new KeyMapping("key.farbound.settings", GLFW.GLFW_KEY_UNKNOWN, KeyMapping.Category.MISC);
    private static final String PREFIX = "farbound.settings.";
    private final Screen parent;
    private boolean enabled, camera, villages, terrain, hideHotbar;
    private String seconds;
    private Button save;
    private StringWidget status;

    public SettingsScreen(Screen parent) {
        super(Component.translatable(PREFIX + "title"));
        this.parent = parent;
        load(Options.current);
    }

    private void load(Options options) {
        enabled = options.enabled();
        camera = options.camera();
        villages = options.villages();
        terrain = options.terrain();
        hideHotbar = options.hideHotbar();
        seconds = Integer.toString(options.cooldownSeconds());
    }

    @Override
    protected void init() {
        int x = width / 2 - 154, y = height / 2 - 92;
        label(width / 2, y, title);
        toggle(x, y + 25, 308, "enabled", enabled, v -> enabled = v);
        toggle(x, y + 51, 150, "villages", villages, v -> villages = v);
        toggle(x + 158, y + 51, 150, "terrain", terrain, v -> terrain = v);
        toggle(x, y + 77, 150, "camera", camera, v -> camera = v);
        toggle(x + 158, y + 77, 150, "hideHotbar", hideHotbar, v -> hideHotbar = v);

        var label = Component.translatable(PREFIX + "cooldown");
        label(x + 75, y + 107, label);
        var field = addRenderableWidget(new EditBox(font, x + 159, y + 105, 148, 18, label));
        field.setValue(seconds);
        status = label(width / 2, y + 130, Component.empty());
        addRenderableWidget(Button.builder(Component.translatable(PREFIX + "reset"), b -> {
            load(Options.DEFAULTS);
            rebuildWidgets();
        }).bounds(x, y + 159, 100, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> onClose())
                .bounds(x + 104, y + 159, 100, 20).build());
        save = addRenderableWidget(Button.builder(Component.translatable(PREFIX + "save"), b -> apply())
                .bounds(x + 208, y + 159, 100, 20).build());
        field.setResponder(this::updateSeconds);
        updateSeconds(seconds);
    }

    private StringWidget label(int center, int y, Component text) {
        int w = font.width(text);
        return addRenderableWidget(new StringWidget(center - w / 2, y, w, 14, text, font));
    }

    private void showStatus(Component text) {
        status.setMessage(text);
        int w = font.width(text);
        status.setWidth(w);
        status.setX(width / 2 - w / 2);
    }

    private void toggle(int x, int y, int w, String key, boolean value, Consumer<Boolean> change) {
        addRenderableWidget(CycleButton.onOffBuilder(value).create(x, y, w, 20,
                Component.translatable(PREFIX + key), (button, next) -> change.accept(next)));
    }

    private void updateSeconds(String value) {
        seconds = value;
        save.active = value.matches("[0-9]{1,4}") && Integer.parseInt(value) <= 3600;
        showStatus(save.active
                ? Component.translatable(PREFIX + "font").withStyle(ChatFormatting.GRAY)
                : Component.translatable(PREFIX + "invalid").withStyle(ChatFormatting.RED));
    }

    private void apply() {
        try {
            new Options(enabled, camera, villages, terrain, hideHotbar, Integer.parseInt(seconds)).apply();
            onClose();
        } catch (IOException e) {
            showStatus(Component.translatable(PREFIX + "error").withStyle(ChatFormatting.RED));
            System.getLogger("Farbound").log(System.Logger.Level.WARNING, "Cannot save settings", e);
        }
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
