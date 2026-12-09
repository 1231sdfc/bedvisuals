package dev.bedvisuals.modules.world;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.Module;

public class NoRenderModule extends Module {
    public static NoRenderModule INSTANCE;

    public final BooleanSetting noPumpkin = this.addSetting(new BooleanSetting("No Pumpkin", "Hide pumpkin blur overlay", true));
    public final BooleanSetting noVignette = this.addSetting(new BooleanSetting("No Vignette", "Remove dark screen-edge vignette", true));
    public final BooleanSetting noPortalWobble = this.addSetting(new BooleanSetting("No Portal Overlay", "Hide portal swirl overlay", true));

    public NoRenderModule() {
        super("No Render", "Hide distracting screen overlays (pumpkin, vignette, portal)", Category.WORLD, true);
        INSTANCE = this;
    }

    public static boolean hidePumpkin() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.noPumpkin.isEnabled();
    }

    public static boolean hideVignette() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.noVignette.isEnabled();
    }

    public static boolean hidePortal() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.noPortalWobble.isEnabled();
    }
}
