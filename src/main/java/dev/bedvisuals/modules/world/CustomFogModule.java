package dev.bedvisuals.modules.world;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.ColorSetting;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;

public class CustomFogModule extends Module {
    public static CustomFogModule INSTANCE;

    public final BooleanSetting disableFog = this.addSetting(new BooleanSetting("Disable Fog", "Remove distance fog for crystal-clear BedWars islands", true));
    public final ColorSetting fogColor = this.addSetting(new ColorSetting("Color", "Custom fog tint when fog is enabled", 0xFFFF3B5C, true));
    public final NumberSetting density = this.addSetting(new NumberSetting("Intensity", "Fog density multiplier", 50.0, 10.0, 100.0, 5.0, "%"));

    public CustomFogModule() {
        super("Custom Fog", "Disable distance fog or customize horizon fog color", Category.WORLD, false);
        INSTANCE = this;
    }

    public static boolean isFogDisabled() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.disableFog.isEnabled();
    }

    public static boolean isCustomColorActive() {
        return INSTANCE != null && INSTANCE.isEnabled() && !INSTANCE.disableFog.isEnabled();
    }
}
