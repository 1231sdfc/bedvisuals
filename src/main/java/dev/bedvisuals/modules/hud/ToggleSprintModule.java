package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.HudStyleRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;

/**
 * 100% legit ToggleSprint (Lunar/Badlion standard for 1.8.9 PvP).
 */
public class ToggleSprintModule extends HudModule {
    public static ToggleSprintModule INSTANCE;

    public final BooleanSetting showHud = this.addSetting(new BooleanSetting("Show HUD", "Show sprint status badge on HUD", true));

    public ToggleSprintModule() {
        super("Toggle Sprint", "Legit auto-sprint toggle with sleek HUD status badge", true, 8.0F, 134.0F, 108.0F, 17.0F);
        INSTANCE = this;
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc == null || mc.thePlayer == null || mc.gameSettings == null) {
            return;
        }
        if (mc.currentScreen == null) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), true);
        }
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.gameSettings != null) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), false);
        }
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
        if (!this.showHud.isEnabled() && !previewMode) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        boolean sneaking = !previewMode && mc != null && mc.thePlayer != null && mc.thePlayer.isSneaking();
        String label = sneaking ? "[Sneaking]" : "[Sprinting (Toggled)]";
        float tw = GuiRenderUtil.getScaledTextWidth(label, 0.78F);
        this.width = tw + 14.0F;
        this.height = 17.0F;
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        HudStyleRenderer.drawPanel(0.0F, 0.0F, this.width, this.height, 6.0F, accent, 1.0F);
        GuiRenderUtil.drawScaledText(label, 7.0F, 4.8F, 0.78F, GuiRenderUtil.TEXT_PRIMARY, false);
    }
}
