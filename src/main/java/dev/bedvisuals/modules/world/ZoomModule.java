package dev.bedvisuals.modules.world;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.KeybindManager;
import dev.bedvisuals.core.KeybindSetting;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;

public class ZoomModule extends Module {
    public static ZoomModule INSTANCE;

    public final KeybindSetting zoomKey = this.addSetting(new KeybindSetting("Zoom Key", "Hold key to smoothly zoom camera", Keyboard.KEY_C));
    public final NumberSetting zoomFov = this.addSetting(new NumberSetting("Zoom FOV", "Target field of view while zoomed", 24.0, 8.0, 55.0, 1.0));
    public final BooleanSetting smooth = this.addSetting(new BooleanSetting("Smooth Zoom", "Cinematic smooth interpolation", true));
    public final BooleanSetting cinematicCamera = this.addSetting(new BooleanSetting("Smooth Mouse", "Enable smooth camera while zoomed", true));

    private float currentFactor = 0.0F;
    private float scrollOffset = 0.0F;
    private boolean wasZooming = false;
    private boolean savedSmoothCam = false;

    public ZoomModule() {
        super("Zoom", "OptiFine-style smooth hold-to-zoom camera (default C)", Category.WORLD, true);
        INSTANCE = this;
    }

    public static boolean isZoomingNow() {
        Minecraft mc = Minecraft.getMinecraft();
        return INSTANCE != null
            && INSTANCE.isEnabled()
            && mc != null
            && mc.currentScreen == null
            && KeybindManager.isKeyDown(INSTANCE.zoomKey.getKeyCode());
    }

    public static boolean onMouseScroll(int dWheel) {
        if (!isZoomingNow() || dWheel == 0) {
            return false;
        }
        INSTANCE.scrollOffset = Math.max(-14.0F, Math.min(25.0F, INSTANCE.scrollOffset - (dWheel > 0 ? 3.0F : -3.0F)));
        return true;
    }

    public static float applyZoomFov(float baseFov) {
        if (INSTANCE == null || !INSTANCE.isEnabled()) {
            return baseFov;
        }
        boolean active = isZoomingNow();
        Minecraft mc = Minecraft.getMinecraft();
        if (active && !INSTANCE.wasZooming) {
            INSTANCE.wasZooming = true;
            INSTANCE.scrollOffset = 0.0F;
            if (mc != null && mc.gameSettings != null && INSTANCE.cinematicCamera.isEnabled()) {
                INSTANCE.savedSmoothCam = mc.gameSettings.smoothCamera;
                mc.gameSettings.smoothCamera = true;
            }
        } else if (!active && INSTANCE.wasZooming) {
            INSTANCE.wasZooming = false;
            if (mc != null && mc.gameSettings != null && INSTANCE.cinematicCamera.isEnabled()) {
                mc.gameSettings.smoothCamera = INSTANCE.savedSmoothCam;
            }
        }

        float target = active ? 1.0F : 0.0F;
        if (INSTANCE.smooth.isEnabled()) {
            INSTANCE.currentFactor += (target - INSTANCE.currentFactor) * 0.22F;
            if (Math.abs(target - INSTANCE.currentFactor) < 0.005F) {
                INSTANCE.currentFactor = target;
            }
        } else {
            INSTANCE.currentFactor = target;
        }

        if (INSTANCE.currentFactor <= 0.001F) {
            return baseFov;
        }
        float desiredFov = Math.max(6.0F, Math.min(60.0F, INSTANCE.zoomFov.getFloat() + INSTANCE.scrollOffset));
        return baseFov + (desiredFov - baseFov) * INSTANCE.currentFactor;
    }
}
