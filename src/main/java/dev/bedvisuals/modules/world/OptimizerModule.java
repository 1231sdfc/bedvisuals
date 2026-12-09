package dev.bedvisuals.modules.world;

import dev.bedvisuals.core.ActionSetting;
import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;
import dev.bedvisuals.modules.hud.NotificationsModule;
import org.lwjgl.opengl.Display;

public class OptimizerModule extends Module {
    public static OptimizerModule INSTANCE;

    public final BooleanSetting unfocusedLimit = this.addSetting(
        new BooleanSetting("Unfocused FPS Cap", "Cap FPS when Minecraft window is minimized/unfocused", true)
    );
    public final NumberSetting unfocusedFps = this.addSetting(
        new NumberSetting("Background FPS", "FPS limit while window is inactive", 20.0, 5.0, 60.0, 5.0)
    );
    public final ActionSetting gcButton = this.addSetting(
        new ActionSetting("Run Memory GC", "Trigger JVM garbage collection to free unused RAM", new Runnable() {
            @Override
            public void run() {
                long before = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024L * 1024L);
                System.gc();
                long after = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024L * 1024L);
                NotificationsModule.pushInfo("Optimizer", "RAM: " + before + "MB -> " + after + "MB");
            }
        })
    );

    public OptimizerModule() {
        super("Optimizer", "Unfocused FPS limiter & one-click memory cleanup", Category.WORLD, true);
        INSTANCE = this;
    }

    public static int getOverrideFpsLimit(int original) {
        if (INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.unfocusedLimit.isEnabled()) {
            try {
                if (Display.isCreated() && !Display.isActive()) {
                    return INSTANCE.unfocusedFps.getInt();
                }
            } catch (Throwable ignored) {
            }
        }
        return original;
    }
}
