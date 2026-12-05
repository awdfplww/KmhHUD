package org.devineru.kmhhud.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import org.devineru.kmhhud.KmhHudClient;
import org.devineru.kmhhud.gui.KmhHudConfigScreen;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new KmhHudConfigScreen(parent, KmhHudClient.getConfig());
    }
}