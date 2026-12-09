package dev.bedvisuals.modules.visuals;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.ColorSetting;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;

/**
 * Legit F3+B Hitbox customizer (Lunar/Badlion style).
 * Only enhances vanilla F3+B when F3+B is active.
 */
public class HitboxCustomizerModule extends Module {
    public static HitboxCustomizerModule INSTANCE;

    public final ColorSetting color = this.addSetting(new ColorSetting("Color", "Hitbox outline color", 0xFFFF3B5C, true));
    public final NumberSetting lineWidth = this.addSetting(new NumberSetting("Outline Width", "Hitbox line thickness", 1.5, 0.5, 4.0, 0.25, "px"));
    public final BooleanSetting showEyeLine = this.addSetting(new BooleanSetting("Eye Line", "Show red eye-height box", false));
    public final BooleanSetting showLookVector = this.addSetting(new BooleanSetting("Look Vector", "Show blue facing vector line", false));

    public HitboxCustomizerModule() {
        super("Hitbox Customizer", "Customize vanilla F3+B hitbox colors, width & lines", Category.VISUALS, false);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }
}
