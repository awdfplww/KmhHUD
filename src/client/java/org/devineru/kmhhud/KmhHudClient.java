    package org.devineru.kmhhud;

    import com.mojang.blaze3d.platform.InputConstants;
    import net.fabricmc.api.ClientModInitializer;
    import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
    import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
    import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
    import net.minecraft.client.KeyMapping;
    import net.minecraft.client.Minecraft;
    import net.minecraft.resources.Identifier;
    import org.devineru.kmhhud.config.KmhHudConfig;
    import org.devineru.kmhhud.gui.KmhHudConfigScreen;
    import org.devineru.kmhhud.hud.SpeedHudRenderer;

    public class KmhHudClient implements ClientModInitializer {
        private static KmhHudConfig config;
        private static KeyMapping openConfigKey;
        private static final SpeedHudRenderer hudRenderer = new SpeedHudRenderer();

        @Override
        public void onInitializeClient() {
            config = KmhHudConfig.load();

            KeyMapping.Category category = KeyMapping.Category.register(
                    Identifier.fromNamespaceAndPath("kmhhud", "main")
            );

            openConfigKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                    "key.kmhhud.open_config",
                    InputConstants.Type.KEYBOARD,
                    14,
                    category
            ));

            HudElementRegistry.addLast(
                    Identifier.fromNamespaceAndPath("khmhud", "speed_hud"),
                    (graphics, deltaTracker) -> hudRenderer.render(graphics, deltaTracker, config)
            );

            ClientTickEvents.END_CLIENT_TICK.register(client -> {
                while (openConfigKey.consumeClick()) {
                    if (client.player != null) {
                        openConfigScreen(client);
                    }
                }
            });
        }

        private static void openConfigScreen(Minecraft client) {
            client.gui.setScreen(new KmhHudConfigScreen(null, config));
        }

        public static KmhHudConfig getConfig() {
            return config;
        }
    }