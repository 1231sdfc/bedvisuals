package dev.bedvisuals.modules.world;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;

public class CameraTweaksModule extends Module {
    public static CameraTweaksModule INSTANCE;

    public final BooleanSetting staticFov = this.addSetting(
        new BooleanSetting("Static FOV", "Disable dynamic FOV shift from Speed / Sprinting / Slowness", true)
    );
    public final NumberSetting thirdPersonDist = this.addSetting(
        new NumberSetting("3rd Person Dist", "F5 camera distance in blocks", 4.0, 2.5, 6.0, 0.25)
    );

    public CameraTweaksModule() {
        super("Camera Tweaks", "Static PvP FOV (no speed distortion) & customizable F5 distance", Category.WORLD, true);
        INSTANCE = this;
    }

    public static boolean isStaticFov() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.staticFov.isEnabled();
    }

    public static float getThirdPersonDistance() {
        if (INSTANCE == null || !INSTANCE.isEnabled()) {
            return 4.0F;
        }
        return INSTANCE.thirdPersonDist.getFloat();
    }
}
