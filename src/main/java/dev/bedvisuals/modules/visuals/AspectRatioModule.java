package dev.bedvisuals.modules.visuals;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;

public class AspectRatioModule extends Module {
    public static AspectRatioModule INSTANCE;

    public final NumberSetting ratio = this.addSetting(
        new NumberSetting("Ratio", "Horizontal screen stretch multiplier", 1.33, 0.7, 2.2, 0.02, "x")
    );

    public AspectRatioModule() {
        super("Aspect Ratio", "Custom stretched PvP aspect ratio without changing display res", Category.VISUALS, false);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    public static float getCustomAspect() {
        return INSTANCE != null ? INSTANCE.ratio.getFloat() : 1.777F;
    }
}
