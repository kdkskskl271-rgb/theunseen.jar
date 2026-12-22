package com.unseen.client;

import com.unseen.TheUnseen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;

public class SettingsScreen extends Screen {
    private final Screen parent;
    private int row;

    public SettingsScreen(Screen parent) {
        super(Component.translatable("options.unseen.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        row = 0;
        cycle("intensity", TheUnseen.INTENSITY, 0.0, 0.5, 1.0, 1.5, 2.0);
        cycle("frequency", TheUnseen.FREQUENCY, 0.5, 1.0, 2.0, 4.0);
        cycle("vhs", TheUnseen.VHS_STRENGTH, 0.0, 0.5, 1.0, 1.5, 2.0);
        cycle("volume", TheUnseen.VOLUME, 0.0, 0.35, 0.7, 1.0);
        cycle("visual", TheUnseen.VISUAL, 0.0, 0.5, 1.0, 2.0);
        cycle("quality", TheUnseen.QUALITY, 0, 1, 2);
        cycle("world", TheUnseen.WORLD_EVENTS, true, false);
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(width / 2 - 100, 40 + row * 22 + 6, 200, 20).build());
    }

    @SafeVarargs
    private <T> void cycle(String key, ForgeConfigSpec.ConfigValue<T> value, T... options) {
        addRenderableWidget(Button.builder(label(key, value.get()), b -> {
            int i = java.util.Arrays.asList(options).indexOf(value.get());
            value.set(options[(i + 1) % options.length]);
            value.save();
            b.setMessage(label(key, value.get()));
        }).bounds(width / 2 - 100, 40 + row++ * 22, 200, 20).build());
    }

    private Component label(String key, Object v) {
        return Component.translatable("options.unseen." + key).append(": " + v);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        g.drawCenteredString(font, title, width / 2, 20, 0xFFFFFF);
        super.render(g, mx, my, pt);
    }
}
