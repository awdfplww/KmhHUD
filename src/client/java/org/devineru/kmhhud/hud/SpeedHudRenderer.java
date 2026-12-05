package org.devineru.kmhhud.hud;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Strider;
import net.minecraft.world.phys.Vec3;
import org.devineru.kmhhud.config.HudPosition;
import org.devineru.kmhhud.config.KmhHudConfig;

public class SpeedHudRenderer {
    private boolean hudHiddenByToggle = false;

    public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, KmhHudConfig config) {
        if (!config.enabled) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }

        while (client.options.keyToggleGui.consumeClick()) {
            hudHiddenByToggle = !hudHiddenByToggle;
        }

        if (hudHiddenByToggle) {
            return;
        }

        Entity speedSource = resolveSpeedSource(client);
        if (speedSource == null) {
            return;
        }

        Vec3 vel = speedSource.getDeltaMovement();
        boolean isFlying = client.player.isFallFlying();
        double blocksPerTick = isFlying
                ? vel.length()
                : Math.hypot(vel.x, vel.z);
        double speedKmh = blocksPerTick * 20.0 * 3.6;

        int scaledWidth = graphics.guiWidth();
        int scaledHeight = graphics.guiHeight();
        Font font = client.font;

        int width = 104;
        int height = 24;
        int x;
        int y;

        HudPosition pos = config.position;
        boolean isLeft = pos == HudPosition.TOP_LEFT || pos == HudPosition.BOTTOM_LEFT;
        boolean isRight = pos == HudPosition.TOP_RIGHT || pos == HudPosition.BOTTOM_RIGHT;

        switch (pos) {
            case TOP_LEFT -> {
                x = 10;
                y = 10;
            }
            case TOP_RIGHT -> {
                x = scaledWidth - width - 10;
                y = 10;
            }
            case BOTTOM_LEFT -> {
                x = 10;
                y = scaledHeight - height - 10;
            }
            case BOTTOM_RIGHT -> {
                x = scaledWidth - width - 10;
                y = scaledHeight - height - 10;
            }
            default -> {
                x = (scaledWidth - width) / 2;
                y = scaledHeight - height - 56;
            }
        }

        graphics.fill(x, y, x + width, y + height, 0xB00B0F17);
        graphics.outline(x, y, width, height, 0x3AFFFFFF);

        double maxScaleSpeed = isFlying ? 140.0 : 100.0;
        float ratio = (float) Mth.clamp(speedKmh / maxScaleSpeed, 0.0, 1.0);
        int accentColor = config.dynamicBarColor
                ? interpolateSpeedColor(ratio)
                : config.solidBarColor;

        String valueText = String.format("%.1f", speedKmh);
        String unitText = " km/h";

        if (isLeft) {
            graphics.fill(x, y, x + 3, y + height, accentColor);

            int textX = x + 8;
            int textY = y + 4;
            graphics.text(font, valueText, textX, textY, 0xFFFFFFFF, true);
            graphics.text(font, unitText, textX + font.width(valueText), textY, 0xFF9AA4B2, true);

            int barX = x + 8;
            int barY = y + height - 5;
            int barMaxW = width - 14;
            int barFillW = Math.round(barMaxW * ratio);
            graphics.fill(barX, barY, barX + barMaxW, barY + 2, 0x28FFFFFF);
            graphics.fill(barX, barY, barX + barFillW, barY + 2, accentColor);
        } else if (isRight) {
            graphics.fill(x + width - 3, y, x + width, y + height, accentColor);

            int fullWidth = font.width(valueText + unitText);
            int textX = x + width - 8 - fullWidth;
            int textY = y + 4;
            graphics.text(font, valueText, textX, textY, 0xFFFFFFFF, true);
            graphics.text(font, unitText, textX + font.width(valueText), textY, 0xFF9AA4B2, true);

            int barRight = x + width - 8;
            int barLeft = x + 6;
            int barY = y + height - 5;
            int barMaxW = barRight - barLeft;
            int barFillW = Math.round(barMaxW * ratio);
            graphics.fill(barLeft, barY, barRight, barY + 2, 0x28FFFFFF);
            graphics.fill(barRight - barFillW, barY, barRight, barY + 2, accentColor);
        } else {
            int fullWidth = font.width(valueText + unitText);
            int textX = x + (width - fullWidth) / 2;
            int textY = y + 4;
            graphics.text(font, valueText, textX, textY, 0xFFFFFFFF, true);
            graphics.text(font, unitText, textX + font.width(valueText), textY, 0xFF9AA4B2, true);

            int barX = x + 6;
            int barY = y + height - 6;
            int barMaxW = width - 12;
            int barFillW = Math.round(barMaxW * ratio);
            graphics.fill(barX, barY, barX + barMaxW, barY + 2, 0x28FFFFFF);
            graphics.fill(barX, barY, barX + barFillW, barY + 2, accentColor);
            graphics.fill(x, y + height - 2, x + width, y + height, accentColor);
        }
    }

    private static Entity resolveSpeedSource(Minecraft client) {
        if (client.player != null && client.player.isPassenger()) {
            Entity vehicle = client.player.getVehicle();
            if (isAllowedTransport(vehicle)) {
                return vehicle;
            }
            return null;
        }

        if (client.player != null && client.player.isFallFlying()) {
            return client.player;
        }

        return null;
    }

    private static boolean isAllowedTransport(Entity vehicle) {
        if (vehicle == null) {
            return false;
        }

        String simpleName = vehicle.getClass().getSimpleName();

        // Явно отсекаем стойки с бронёй (/sit) и прочие не-транспортные сущности
        if (simpleName.contains("ArmorStand") || simpleName.contains("Display") || simpleName.contains("Marker")) {
            return false;
        }

        if (vehicle instanceof Strider || vehicle instanceof Ghast) {
            return true;
        }

        return simpleName.contains("Pig")
                || simpleName.contains("Horse")
                || simpleName.contains("Donkey")
                || simpleName.contains("Mule")
                || simpleName.contains("Camel")
                || simpleName.contains("Llama")
                || simpleName.contains("Boat")
                || simpleName.contains("Raft")
                || simpleName.contains("Minecart")
                || simpleName.contains("HappyGhast");
    }

    private static int interpolateSpeedColor(float ratio) {
        float clamped = Mth.clamp(ratio, 0.0f, 1.0f);

        // Насыщенный зелёный (не салатовый) -> насыщенный янтарный -> глубокий красный
        final int greenR = 16,  greenG = 178, greenB = 52;
        final int amberR = 245, amberG = 158, amberB = 11;
        final int redR   = 224, redG   = 28,  redB   = 36;

        int r, g, b;
        if (clamped < 0.5f) {
            float t = clamped * 2.0f;
            r = Math.round(greenR + (amberR - greenR) * t);
            g = Math.round(greenG + (amberG - greenG) * t);
            b = Math.round(greenB + (amberB - greenB) * t);
        } else {
            float t = (clamped - 0.5f) * 2.0f;
            r = Math.round(amberR + (redR - amberR) * t);
            g = Math.round(amberG + (redG - amberG) * t);
            b = Math.round(amberB + (redB - amberB) * t);
        }

        return (0xFF << 24) | (r << 16) | (g << 8) | b;
    }
}