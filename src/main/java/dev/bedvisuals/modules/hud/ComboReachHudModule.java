package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.CombatTracker;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.HudStyleRenderer;
import java.util.Locale;

public class ComboReachHudModule extends HudModule {
    public static ComboReachHudModule INSTANCE;

    public ComboReachHudModule() {
        super("Combo & Reach", "Legit melee combo counter & last hit distance in blocks", true, 8.0F, 156.0F, 118.0F, 18.0F);
        INSTANCE = this;
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
        int combo = previewMode ? 4 : CombatTracker.INSTANCE.getComboCount();
        double reach = previewMode ? 2.84 : CombatTracker.INSTANCE.getLastReachBlocks();
        String reachStr = reach > 0.01 ? String.format(Locale.ROOT, "%.2f blk", reach) : "0.00 blk";
        String comboStr = combo + " Hit" + (combo == 1 ? "" : "s");
        String text = comboStr + "  •  " + reachStr;

        float tw = GuiRenderUtil.getScaledTextWidth(text, 0.78F);
        this.width = Math.max(96.0F, tw + 14.0F);
        this.height = 18.0F;
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        HudStyleRenderer.drawPanel(0.0F, 0.0F, this.width, this.height, 6.0F, accent, 1.0F);
        GuiRenderUtil.drawScaledText(text, (this.width - tw) * 0.5F, 5.2F, 0.78F, GuiRenderUtil.TEXT_PRIMARY, false);
    }
}
