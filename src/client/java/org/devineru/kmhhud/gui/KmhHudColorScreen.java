package org.devineru.kmhhud.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.devineru.kmhhud.config.KmhHudConfig;

import java.awt.Color;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public class KmhHudColorScreen extends Screen {
    private final Screen parent;
    private final KmhHudConfig config;

    private EditBox hexInput;
    private Button modeButton;
    private String statusMessage = "Кликни или проведи ЛКМ по квадрату / полосе";
    private int statusColor = 0xFF9AA4B2;

    private float hue = 0.52f;
    private float saturation = 1.0f;
    private float value = 1.0f;

    public KmhHudColorScreen(Screen parent, KmhHudConfig config) {
        super(Component.literal("Цвет полос — KmhHUD"));
        this.parent = parent;
        this.config = config;
        syncHsvFromColor(config.solidBarColor);
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int topControlsY = 36;

        this.modeButton = this.addRenderableWidget(Button.builder(
                Component.literal("Режим: " + getModeLabel()),
                button -> {
                    config.dynamicBarColor = !config.dynamicBarColor;
                    config.save();
                    button.setMessage(Component.literal("Режим: " + getModeLabel()));
                    statusMessage = config.dynamicBarColor
                            ? "Меняющийся цвет включён — квадрат заблокирован"
                            : "Сплошной цвет включён — можно выбрать в квадрате";
                    statusColor = 0xFF38F2AF;
                }
        ).bounds(centerX - 130, topControlsY, 126, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal("Случайный HEX"),
                button -> {
                    int generated = generateVibrantHexColor();
                    syncHsvFromColor(generated);
                    config.dynamicBarColor = false;
                    applyColor(generated, "Сгенерирован цвет " + formatHex(generated), false);
                }
        ).bounds(centerX + 4, topControlsY, 126, 20).build());

        this.hexInput = new EditBox(this.font, centerX - 130, topControlsY + 24, 164, 20, Component.literal("HEX цвет"));
        this.hexInput.setMaxLength(9);
        this.hexInput.setValue(formatHex(config.solidBarColor));
        this.addRenderableWidget(this.hexInput);

        this.addRenderableWidget(Button.builder(
                Component.literal("Применить"),
                button -> applyHexFromInput()
        ).bounds(centerX + 38, topControlsY + 24, 92, 20).build());

        int svSize = 96;
        int hueWidth = 12;
        int pickerTotalWidth = svSize + 8 + hueWidth;
        int svX = centerX - pickerTotalWidth / 2;
        int svY = topControlsY + 54;
        int hueX = svX + svSize + 8;
        int hueY = svY;

        this.addRenderableWidget(new SvSquareWidget(svX, svY, svSize));
        this.addRenderableWidget(new HueBarWidget(hueX, hueY, hueWidth, svSize));

        this.addRenderableWidget(Button.builder(
                Component.literal("Назад"),
                button -> this.onClose()
        ).bounds(centerX - 100, svY + svSize + 28, 200, 20).build());
    }

    private void applyHexFromInput() {
        if (this.hexInput == null) {
            return;
        }
        Integer parsed = parseHexColor(this.hexInput.getValue().trim());
        if (parsed == null) {
            statusMessage = "Неверный HEX (нужно #RRGGBB)";
            statusColor = 0xFFFF5E57;
            return;
        }
        syncHsvFromColor(parsed);
        config.dynamicBarColor = false;
        applyColor(parsed, "Применён цвет " + formatHex(parsed), false);
    }

    private void applyColor(int argbColor, String message, boolean fromPicker) {
        if (config.dynamicBarColor && fromPicker) {
            return;
        }
        config.solidBarColor = argbColor;
        config.save();

        if (this.modeButton != null) {
            this.modeButton.setMessage(Component.literal("Режим: " + getModeLabel()));
        }
        if (this.hexInput != null && (!fromPicker || !this.hexInput.isFocused())) {
            this.hexInput.setValue(formatHex(argbColor));
        }
        statusMessage = message;
        statusColor = 0xFF38F2AF;
    }

    @Override
    public void extractRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
        super.extractRenderState(graphics, mouseX, mouseY, a);
        graphics.centeredText(this.font, this.title, this.width / 2, 16, 0xFFFFFFFF);

        int centerX = this.width / 2;
        int svSize = 96;
        int hueWidth = 12;
        int pickerTotalWidth = svSize + 8 + hueWidth;
        int svX = centerX - pickerTotalWidth / 2;
        int svY = 90;
        int hueX = svX + svSize + 8;

        int previewX = hueX + hueWidth + 12;
        int previewY = svY;
        int previewW = 54;
        int previewH = 24;
        int activeColor = config.dynamicBarColor ? 0xFF00E5FF : config.solidBarColor;

        graphics.fill(previewX, previewY, previewX + previewW, previewY + previewH, activeColor);
        graphics.outline(previewX - 1, previewY - 1, previewW + 2, previewH + 2, 0xFF2B2F36);
        graphics.text(this.font, formatHex(activeColor), previewX, previewY + previewH + 6, 0xFFFFFFFF, true);

        if (config.dynamicBarColor) {
            graphics.centeredText(this.font, "Режим: Меняющийся", this.width / 2, svY + svSize + 10, 0xFF9AA4B2);
        } else if (!statusMessage.isEmpty()) {
            graphics.centeredText(this.font, statusMessage, this.width / 2, svY + svSize + 10, statusColor);
        }
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    private final class SvSquareWidget extends AbstractWidget {
        SvSquareWidget(int x, int y, int size) {
            super(x, y, size, size, Component.literal("SV Picker"));
        }

        private void pickFromMouse(double mx, double my) {
            if (config.dynamicBarColor) {
                return;
            }
            float nx = (float) ((mx - this.getX()) / (double) this.getWidth());
            float ny = (float) ((my - this.getY()) / (double) this.getHeight());
            saturation = Mth.clamp(nx, 0.0f, 1.0f);
            value = Mth.clamp(1.0f - ny, 0.0f, 1.0f);
            int argb = hsvToArgb(hue, saturation, value);
            applyColor(argb, "Выбран цвет " + formatHex(argb), true);
        }

        @Override
        public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
            pickFromMouse(event.x(), event.y());
        }

        @Override
        protected void onDrag(final MouseButtonEvent event, final double dragX, final double dragY) {
            pickFromMouse(event.x(), event.y());
        }

        @Override
        protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
            boolean locked = config.dynamicBarColor;
            int x = this.getX();
            int y = this.getY();
            int size = this.getWidth();
            int step = 3;

            for (int dy = 0; dy < size; dy += step) {
                float v = 1.0f - (dy / (float) size);
                int cellH = Math.min(step, size - dy);
                for (int dx = 0; dx < size; dx += step) {
                    float s = dx / (float) size;
                    int cellW = Math.min(step, size - dx);
                    int color = hsvToArgb(hue, s, v);
                    if (locked) {
                        color = dimColor(color, 0.35f);
                    }
                    graphics.fill(x + dx, y + dy, x + dx + cellW, y + dy + cellH, color);
                }
            }
            graphics.outline(x - 1, y - 1, size + 2, size + 2, locked ? 0xFF555B66 : 0xFF2B2F36);

            int cursorX = x + Math.round(saturation * size);
            int cursorY = y + Math.round((1.0f - value) * size);
            graphics.outline(cursorX - 3, cursorY - 3, 7, 7, 0xFF000000);
            graphics.outline(cursorX - 2, cursorY - 2, 5, 5, locked ? 0xFF9AA4B2 : 0xFFFFFFFF);
        }

        @Override
        protected void updateWidgetNarration(final NarrationElementOutput output) {
        }
    }

    private final class HueBarWidget extends AbstractWidget {
        HueBarWidget(int x, int y, int width, int height) {
            super(x, y, width, height, Component.literal("Hue Bar"));
        }

        private void pickFromMouse(double my) {
            if (config.dynamicBarColor) {
                return;
            }
            float ny = (float) ((my - this.getY()) / (double) this.getHeight());
            hue = Mth.clamp(ny, 0.0f, 1.0f);
            int argb = hsvToArgb(hue, saturation, value);
            applyColor(argb, "Оттенок: " + formatHex(argb), true);
        }

        @Override
        public void onClick(final MouseButtonEvent event, final boolean doubleClick) {
            pickFromMouse(event.y());
        }

        @Override
        protected void onDrag(final MouseButtonEvent event, final double dragX, final double dragY) {
            pickFromMouse(event.y());
        }

        @Override
        protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics, final int mouseX, final int mouseY, final float a) {
            boolean locked = config.dynamicBarColor;
            int x = this.getX();
            int y = this.getY();
            int w = this.getWidth();
            int h = this.getHeight();

            for (int hy = 0; hy < h; hy++) {
                float nh = hy / (float) h;
                int hueColor = hsvToArgb(nh, 1.0f, 1.0f);
                if (locked) {
                    hueColor = dimColor(hueColor, 0.35f);
                }
                graphics.fill(x, y + hy, x + w, y + hy + 1, hueColor);
            }
            graphics.outline(x - 1, y - 1, w + 2, h + 2, locked ? 0xFF555B66 : 0xFF2B2F36);

            int markerY = y + Math.round(hue * h);
            graphics.fill(x - 3, markerY - 1, x, markerY + 2, 0xFFD0D7DE);
            graphics.fill(x + w, markerY - 1, x + w + 3, markerY + 2, 0xFFD0D7DE);
        }

        @Override
        protected void updateWidgetNarration(final NarrationElementOutput output) {
        }
    }

    private void syncHsvFromColor(int argb) {
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        float[] hsb = Color.RGBtoHSB(r, g, b, null);
        this.hue = hsb[0];
        this.saturation = hsb[1];
        this.value = hsb[2];
    }

    private static int hsvToArgb(float h, float s, float v) {
        int rgb = Color.HSBtoRGB(Mth.clamp(h, 0.0f, 1.0f), Mth.clamp(s, 0.0f, 1.0f), Mth.clamp(v, 0.0f, 1.0f)) & 0x00FFFFFF;
        return 0xFF000000 | rgb;
    }

    private static int dimColor(int argb, float factor) {
        int a = (argb >>> 24) & 0xFF;
        int r = Math.round(((argb >>> 16) & 0xFF) * factor);
        int g = Math.round(((argb >>> 8) & 0xFF) * factor);
        int b = Math.round((argb & 0xFF) * factor);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static Integer parseHexColor(String input) {
        if (input == null || input.isEmpty()) {
            return null;
        }
        String hex = input.startsWith("#") ? input.substring(1) : input;
        if (hex.startsWith("0x") || hex.startsWith("0X")) {
            hex = hex.substring(2);
        }
        if (hex.length() == 6) {
            try {
                int rgb = Integer.parseInt(hex, 16);
                return 0xFF000000 | (rgb & 0x00FFFFFF);
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }

    private static int generateVibrantHexColor() {
        ThreadLocalRandom rng = ThreadLocalRandom.current();
        float h = rng.nextFloat();
        float s = 0.75f + rng.nextFloat() * 0.25f;
        float v = 0.85f + rng.nextFloat() * 0.15f;
        return hsvToArgb(h, s, v);
    }

    private static String formatHex(int argb) {
        return String.format(Locale.ROOT, "#%06X", argb & 0x00FFFFFF);
    }

    private String getModeLabel() {
        return config.dynamicBarColor ? "Меняющийся" : "Сплошной";
    }
}