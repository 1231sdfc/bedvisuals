package dev.bedvisuals.modules.visuals;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;
import org.lwjgl.opengl.GL11;

/**
 * Lightweight accumulation-buffer Motion Blur for smooth 1.8.9 PvP gameplay.
 */
public class MotionBlurModule extends Module {
    public static MotionBlurModule INSTANCE;

    public final NumberSetting strength = this.addSetting(
        new NumberSetting("Strength", "Motion blur intensity", 32.0, 5.0, 75.0, 2.0, "%")
    );

    public MotionBlurModule() {
        super("Motion Blur", "Silky smooth camera motion blur for 1.8.9 PvP", Category.VISUALS, false);
        INSTANCE = this;
    }

    public static void applyAccumBlur() {
        if (INSTANCE == null || !INSTANCE.isEnabled()) {
            return;
        }
        float factor = Math.max(0.05F, Math.min(0.75F, INSTANCE.strength.getFloat() / 100.0F));
        try {
            GL11.glAccum(GL11.GL_MULT, factor);
            GL11.glAccum(GL11.GL_ACCUM, 1.0F - factor);
            GL11.glAccum(GL11.GL_RETURN, 1.0F);
        } catch (Throwable ignored) {
        }
    }
}
