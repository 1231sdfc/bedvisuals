package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.CpsTracker;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.HudStyleRenderer;

public class CpsHudModule extends HudModule {
    public static CpsHudModule INSTANCE;

    public CpsHudModule() {
        super("CPS Counter", "Clean real-time LMB | RMB clicks-per-second pill", false, 8.0F, 134.0F, 82.0F, 18.0F);
        INSTANCE = this;
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
        int l = previewMode ? 12 : CpsTracker.INSTANCE.getLeftCps();
        int r = previewMode ? 14 : CpsTracker.INSTANCE.getRightCps();
        String text = l + " | " + r + " CPS";
        float tw = GuiRenderUtil.getScaledTextWidth(text, 0.84F);
        this.width = Math.max(66.0F, tw + 16.0F);
        this.height = 18.0F;
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        HudStyleRenderer.drawPanel(0.0F, 0.0F, this.width, this.height, 6.0F, accent, 1.0F);
        GuiRenderUtil.drawScaledText(text, (this.width - tw) * 0.5F, 5.2F, 0.84F, GuiRenderUtil.TEXT_PRIMARY, false);
    }
}
