package org.devineru.kmhhud.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.devineru.kmhhud.config.KmhHudConfig;

public class KmhHudConfigScreen extends Screen {
    private final Screen parent;
    private final KmhHudConfig config;

    public KmhHudConfigScreen(Screen parent, KmhHudConfig config) {
        super(Component.literal("KmhHUD by DevineRU"));
        this.parent = parent;
        this.config = config;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int startY = this.height / 2 - 44;

        this.addRenderableWidget(Button.builder(
                Component.literal("Спидометр: " + (config.enabled ? "Включён" : "Выключен")),
                button -> {
                    config.enabled = !config.enabled;
                    config.save();
                    button.setMessage(Component.literal("Спидометр: " + (config.enabled ? "Включён" : "Выключен")));
                }
        ).bounds(centerX - 100, startY, 200, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Позиция: " + config.position.getLabel()),
                button -> {
                    config.position = config.position.next();
                    config.save();
                    button.setMessage(Component.literal("Позиция: " + config.position.getLabel()));
                }
        ).bounds(centerX - 100, startY + 28, 200, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Настройка цвета полос"),
                button -> this.minecraft.gui.setScreen(new KmhHudColorScreen(this, config))
        ).bounds(centerX - 100, startY + 56, 200, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Готово"),
                button -> this.onClose()
        ).bounds(centerX - 100, startY + 88, 200, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);
        graphics.centeredText(this.font, this.title, this.width / 2, 24, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }
}