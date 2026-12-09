package dev.bedvisuals.modules.visuals;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.Module;

public class NameTagsModule extends Module {
    public static NameTagsModule INSTANCE;

    public final BooleanSetting showOwnTag = this.addSetting(
        new BooleanSetting("Show Own Tag", "Render your own nametag in 3rd-person (F5)", true)
    );
    public final BooleanSetting textShadow = this.addSetting(
        new BooleanSetting("Text Shadow", "Drop shadow on player nametags for readability", true)
    );
    public final BooleanSetting cleanBg = this.addSetting(
        new BooleanSetting("Clean Background", "Subtle sleek nametag plate opacity", true)
    );

    public NameTagsModule() {
        super("Name Tags", "Show your own nametag in F5 and enhance nametag readability", Category.VISUALS, true);
        INSTANCE = this;
    }

    public static boolean shouldShowOwnTag() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.showOwnTag.isEnabled();
    }

    public static boolean useShadow() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.textShadow.isEnabled();
    }

    public static boolean useCleanBg() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.cleanBg.isEnabled();
    }
}
