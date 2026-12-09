package dev.bedvisuals.modules.visuals;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.Module;

/**
 * Classic 1.7 PvP Animations for 1.8.9 BedWars (100% legit Lunar/Badlion staple).
 */
public class OldAnimationsModule extends Module {
    public static OldAnimationsModule INSTANCE;

    public final BooleanSetting blockhit = this.addSetting(
        new BooleanSetting("Blockhit 1.7", "Classic 1.7 sword swing animation while blocking", true)
    );
    public final BooleanSetting bowAndRod = this.addSetting(
        new BooleanSetting("Bow & Rod 1.7", "Classic 1.7 bow drawback and fishing rod posture", true)
    );
    public final BooleanSetting eatAndDrink = this.addSetting(
        new BooleanSetting("Eat & Drink 1.7", "Classic 1.7 eating and potion drinking animation", true)
    );
    public final BooleanSetting armorFlash = this.addSetting(
        new BooleanSetting("1.7 Armor Flash", "Tint armor red when players take damage like 1.7", true)
    );
    public final BooleanSetting smoothSneak = this.addSetting(
        new BooleanSetting("Smooth Sneak", "Smooth eye-height transition when sneaking", true)
    );

    public OldAnimationsModule() {
        super("1.7 Animations", "Classic 1.7 blockhit, eat, bow, rod & armor flash animations", Category.VISUALS, true);
        INSTANCE = this;
    }

    public static boolean isBlockhitEnabled() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.blockhit.isEnabled();
    }

    public static boolean isBowRodEnabled() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.bowAndRod.isEnabled();
    }

    public static boolean isEatDrinkEnabled() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.eatAndDrink.isEnabled();
    }

    public static boolean isArmorFlashEnabled() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.armorFlash.isEnabled();
    }
}
