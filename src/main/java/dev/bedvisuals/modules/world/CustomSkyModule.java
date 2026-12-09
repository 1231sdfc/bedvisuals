package dev.bedvisuals.modules.world;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.ColorSetting;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;

public class CustomSkyModule extends Module {
    public static CustomSkyModule INSTANCE;

    public final ColorSetting skyColor = this.addSetting(new ColorSetting("Color", "Custom sky tint color", 0xFF281020, true));
    public final NumberSetting blend = this.addSetting(new NumberSetting("Strength", "Sky tint blend factor", 55.0, 10.0, 100.0, 5.0, "%"));

    public CustomSkyModule() {
        super("Custom Sky", "Tint the BedWars sky to match your theme", Category.WORLD, false);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }
}
