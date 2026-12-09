package dev.bedvisuals.modules.visuals;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.ColorSetting;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;

public class HitColorModule extends Module {
    public static HitColorModule INSTANCE;

    public final ColorSetting color = this.addSetting(new ColorSetting("Color", "Damage overlay tint color", 0xFFFF3B5C, true));
    public final NumberSetting opacity = this.addSetting(new NumberSetting("Opacity", "Damage overlay alpha", 42.0, 5.0, 85.0, 1.0, "%"));

    public HitColorModule() {
        super("Hit Color", "Customize entity hurt flash tint color & intensity", Category.VISUALS, true);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }
}
