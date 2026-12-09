package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.ActionSetting;
import dev.bedvisuals.core.Lang;
import dev.bedvisuals.core.ServerProfileManager;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.HudStyleRenderer;

public class BedWarsSessionModule extends HudModule {
    public static BedWarsSessionModule INSTANCE;

    public final ActionSetting resetAction = this.addSetting(
        new ActionSetting("Reset Session", "Zero out session kills, finals, beds & timer", new Runnable() {
            @Override
            public void run() {
                ServerProfileManager.INSTANCE.resetSession();
                NotificationsModule.pushInfo("BedWars Session", Lang.tr("Reset"));
            }
        })
    );

    public BedWarsSessionModule() {
        super("BedWars Session", "Track your BedWars kills, finals, beds broken & winstreak from chat", true, 840.0F, 38.0F, 134.0F, 68.0F);
        INSTANCE = this;
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
        ServerProfileManager sp = ServerProfileManager.INSTANCE;
        int kills = previewMode ? 18 : sp.getKills();
        int finals = previewMode ? 7 : sp.getFinalKills();
        int beds = previewMode ? 4 : sp.getBedsBroken();
        int streak = previewMode ? 5 : sp.getWinstreak();
        String time = previewMode ? "24:15" : sp.getFormattedSessionTime();

        this.width = 136.0F;
        this.height = 68.0F;
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        HudStyleRenderer.drawPanel(0.0F, 0.0F, this.width, this.height, 8.0F, accent, 1.0F);
        GuiRenderUtil.drawScaledText("BEDWARS", 8.0F, 6.0F, 0.80F, accent, false);
        float timeW = GuiRenderUtil.getScaledTextWidth(time, 0.74F);
        GuiRenderUtil.drawScaledText(time, this.width - 8.0F - timeW, 6.4F, 0.74F, GuiRenderUtil.TEXT_MUTED, false);

        GuiRenderUtil.fillRoundedRect(8.0F, 17.5F, this.width - 16.0F, 1.0F, 0.5F, 0x28FFFFFF);

        drawRow(Lang.tr("Kills"), String.valueOf(kills), 22.0F, GuiRenderUtil.TEXT_PRIMARY);
        drawRow(Lang.tr("Finals"), String.valueOf(finals), 33.0F, 0xFFFFC83D);
        drawRow(Lang.tr("Beds"), String.valueOf(beds), 44.0F, 0xFFFF556E);
        drawRow(Lang.tr("Streak"), String.valueOf(streak), 55.0F, 0xFF34EB8C);
    }

    private void drawRow(String label, String val, float y, int valCol) {
        GuiRenderUtil.drawScaledText(label, 8.0F, y, 0.76F, GuiRenderUtil.TEXT_SECONDARY, false);
        float vw = GuiRenderUtil.getScaledTextWidth(val, 0.78F);
        GuiRenderUtil.drawScaledText(val, this.width - 8.0F - vw, y, 0.78F, valCol, false);
    }
}
