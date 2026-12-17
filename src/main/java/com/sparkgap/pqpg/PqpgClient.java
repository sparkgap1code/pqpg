package com.sparkgap.pqpg;

import net.minecraft.client.gui.screens.MenuScreens;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

public final class PqpgClient {
    private PqpgClient() {
    }

    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(Pqpg.ORBITAL_TARGET_MENU.get(),
                OrbitalTargetScreen::new);
    }
}
