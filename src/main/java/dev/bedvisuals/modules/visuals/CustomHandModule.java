package dev.bedvisuals.modules.visuals;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;

public class CustomHandModule extends Module {
    public static CustomHandModule INSTANCE;

    public final NumberSetting offsetX = this.addSetting(new NumberSetting("Offset X", "Horizontal hand position", 0.0, -1.0, 1.0, 0.02));
    public final NumberSetting offsetY = this.addSetting(new NumberSetting("Offset Y", "Vertical hand position", 0.0, -1.0, 1.0, 0.02));
    public final NumberSetting offsetZ = this.addSetting(new NumberSetting("Offset Z", "Depth hand position", 0.0, -1.0, 1.0, 0.02));
    public final NumberSetting itemScale = this.addSetting(new NumberSetting("Size", "Held item scale multiplier", 1.0, 0.4, 1.6, 0.05, "x"));
    public final NumberSetting swingSpeed = this.addSetting(new NumberSetting("Speed", "Visual swing animation speed", 1.0, 0.4, 2.0, 0.05, "x"));

    public CustomHandModule() {
        super("Custom Hand", "Customize first-person held item offset, scale & swing speed", Category.VISUALS, false);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }
}
