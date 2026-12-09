package dev.bedvisuals.modules.visuals;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;

public class HurtCamModule extends Module {
    public static HurtCamModule INSTANCE;

    public final NumberSetting strength = this.addSetting(
        new NumberSetting("Shake Strength", "Camera tilt strength when taking damage (0% = No HurtCam)", 15.0, 0.0, 100.0, 5.0, "%")
    );

    public HurtCamModule() {
        super("Hurt Cam", "Reduce or disable screen shake when taking damage", Category.VISUALS, true);
        INSTANCE = this;
    }

    public static float getMultiplier() {
        if (INSTANCE == null || !INSTANCE.isEnabled()) {
            return 1.0F;
        }
        return INSTANCE.strength.getFloat() / 100.0F;
    }
}
