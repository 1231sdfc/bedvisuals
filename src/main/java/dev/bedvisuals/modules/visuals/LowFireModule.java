package dev.bedvisuals.modules.visuals;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;

public class LowFireModule extends Module {
    public static LowFireModule INSTANCE;

    public final NumberSetting fireHeight = this.addSetting(
        new NumberSetting("Fire Height", "Lower first-person fire overlay offset", 45.0, 0.0, 100.0, 5.0, "%")
    );
    public final NumberSetting opacity = this.addSetting(
        new NumberSetting("Opacity", "First-person fire overlay alpha", 65.0, 10.0, 100.0, 5.0, "%")
    );

    public LowFireModule() {
        super("Low Fire", "Lower first-person fire flames so fireballs never block your view", Category.VISUALS, true);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    public static float getYOffset() {
        if (!isActive()) {
            return 0.0F;
        }
        return -0.55F * (1.0F - INSTANCE.fireHeight.getFloat() / 100.0F);
    }

    public static float getAlpha() {
        if (!isActive()) {
            return 0.9F;
        }
        return (INSTANCE.opacity.getFloat() / 100.0F) * 0.9F;
    }
}
