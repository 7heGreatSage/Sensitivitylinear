package com.directionalsens.compat;

import com.directionalsens.gui.DirectionalSensScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return DirectionalSensScreen::new;
    }
}
