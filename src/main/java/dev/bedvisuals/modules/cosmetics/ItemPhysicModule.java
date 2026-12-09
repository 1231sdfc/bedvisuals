package dev.bedvisuals.modules.cosmetics;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;

/**
 * Realistic flat-lying dropped items (Iron, Gold, Diamonds & Emeralds look crisp on BedWars generators!).
 */
public class ItemPhysicModule extends Module {
    public static ItemPhysicModule INSTANCE;

    public final NumberSetting rotateSpeed = this.addSetting(
        new NumberSetting("Speed", "In-air item tumble speed", 1.0, 0.2, 2.5, 0.1, "x")
    );

    public ItemPhysicModule() {
        super("Item Physic", "Flat realistic dropped items on BedWars generators & ground", Category.COSMETICS, true);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    public static float getRotateSpeed() {
        return INSTANCE != null ? INSTANCE.rotateSpeed.getFloat() : 1.0F;
    }
}
