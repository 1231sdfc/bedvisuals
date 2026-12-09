package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.HudStyleRenderer;
import net.minecraft.client.Minecraft;

public class FpsPingHudModule extends HudModule {
    public static FpsPingHudModule INSTANCE;

    public FpsPingHudModule() {
        super("FPS & Ping HUD", "Compact real-time FPS and server latency badge", false, 8.0F, 156.0F, 92.0F, 18.0F);
        INSTANCE = this;
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
        int fps = previewMode ? 360 : Minecraft.getDebugFPS();
        int ping = previewMode ? 42 : getLocalPing(Minecraft.getMinecraft());
        String text = fps + " FPS  •  " + ping + "ms";
        float tw = GuiRenderUtil.getScaledTextWidth(text, 0.82F);
        this.width = Math.max(76.0F, tw + 16.0F);
        this.height = 18.0F;
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        HudStyleRenderer.drawPanel(0.0F, 0.0F, this.width, this.height, 6.0F, accent, 1.0F);
        GuiRenderUtil.drawScaledText(text, (this.width - tw) * 0.5F, 5.2F, 0.82F, GuiRenderUtil.TEXT_PRIMARY, false);
    }
}
