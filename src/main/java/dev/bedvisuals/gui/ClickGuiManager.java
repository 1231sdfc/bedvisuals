package dev.bedvisuals.gui;

import dev.bedvisuals.core.ConfigManager;
import dev.bedvisuals.modules.visuals.ClickGuiModule;
import net.minecraft.client.gui.GuiScreen;

public final class ClickGuiManager {
    public enum GuiStyle {
        LIQUID_BED,
        SIDEBAR_GRID
    }

    private static GuiStyle currentStyle = GuiStyle.LIQUID_BED;

    private ClickGuiManager() {
    }

    public static GuiStyle getStyle() {
        return currentStyle;
    }

    public static void setStyleSilent(GuiStyle style) {
        if (style != null) {
            currentStyle = style;
        }
    }

    public static void toggleStyle() {
        currentStyle = currentStyle == GuiStyle.LIQUID_BED ? GuiStyle.SIDEBAR_GRID : GuiStyle.LIQUID_BED;
        ClickGuiModule.syncGuiStyleSetting(currentStyle);
        ConfigManager.INSTANCE.markDirty();
    }

    public static GuiScreen createScreen() {
        return currentStyle == GuiStyle.SIDEBAR_GRID ? new SidebarGridScreen() : new LiquidBedScreen();
    }
}
