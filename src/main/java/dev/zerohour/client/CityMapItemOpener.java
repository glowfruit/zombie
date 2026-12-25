package dev.zerohour.client;

import net.minecraft.client.Minecraft;

/** Keeps client-only screen classes out of dedicated-server execution paths. */
public final class CityMapItemOpener {
    private CityMapItemOpener() {}

    public static void open() {
        Minecraft.getInstance().setScreenAndShow(new CityMapScreen());
    }
}
