package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.Lang;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.HudStyleRenderer;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

public class NotificationsModule extends HudModule {
    public static NotificationsModule INSTANCE;
    private static final List<Toast> TOASTS = new ArrayList<Toast>();

    public NotificationsModule() {
        super("Notifications", "Smooth slide-in glass notifications for toggles & BedWars events", true, 0.0F, 0.0F, 140.0F, 36.0F);
        INSTANCE = this;
    }

    @Override
    public boolean isDraggable() {
        return false;
    }

    public static void pushToggle(String modName, boolean enabled) {
        if (INSTANCE == null || !INSTANCE.isEnabled()) {
            return;
        }
        String sub = enabled ? Lang.tr("Enabled") : Lang.tr("Disabled");
        int col = enabled ? 0xFF34EB8C : 0xFFFF556E;
        push(modName, sub, col);
    }

    public static void pushInfo(String title, String subtitle) {
        if (INSTANCE == null || !INSTANCE.isEnabled()) {
            return;
        }
        push(title, subtitle, ThemeManager.INSTANCE.getSmoothAccentColor());
    }

    private static void push(String title, String sub, int accent) {
        synchronized (TOASTS) {
            TOASTS.add(new Toast(title, sub, accent, System.currentTimeMillis()));
            while (TOASTS.size() > 5) {
                TOASTS.remove(0);
            }
        }
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null) {
            return;
        }
        ScaledResolution sr = new ScaledResolution(mc);
        int sw = sr.getScaledWidth();
        int sh = sr.getScaledHeight();
        long now = System.currentTimeMillis();

        synchronized (TOASTS) {
            Iterator<Toast> it = TOASTS.iterator();
            while (it.hasNext()) {
                if (now - it.next().bornMs > 2600L) {
                    it.remove();
                }
            }

            float curY = sh - 34.0F;
            for (int i = TOASTS.size() - 1; i >= 0; i--) {
                Toast t = TOASTS.get(i);
                long age = now - t.bornMs;
                float enter = Math.min(1.0F, age / 220.0F);
                float exit = age > 2250L ? Math.max(0.0F, 1.0F - (age - 2250L) / 350.0F) : 1.0F;
                float alpha = GuiRenderUtil.easeOutCubic(enter) * exit;
                float slide = (1.0F - GuiRenderUtil.easeOutCubic(enter)) * 45.0F + (1.0F - exit) * 35.0F;

                float tw = Math.max(
                    GuiRenderUtil.getScaledTextWidth(t.title, 0.84F),
                    GuiRenderUtil.getScaledTextWidth(t.sub, 0.74F)
                );
                float cardW = Math.max(112.0F, tw + 26.0F);
                float cardH = 27.0F;
                float x = sw - cardW - 10.0F + slide;

                HudStyleRenderer.drawPanel(x, curY, cardW, cardH, 7.0F, t.color, alpha);
                GuiRenderUtil.fillRoundedRect(x + 4.0F, curY + 5.0F, 2.5F, cardH - 10.0F, 1.2F, GuiRenderUtil.withAlpha(t.color, alpha));
                GuiRenderUtil.drawScaledText(t.title, x + 11.0F, curY + 5.0F, 0.84F, GuiRenderUtil.withAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);
                GuiRenderUtil.drawScaledText(t.sub, x + 11.0F, curY + 15.0F, 0.74F, GuiRenderUtil.withAlpha(GuiRenderUtil.TEXT_SECONDARY, alpha), false);

                curY -= (cardH + 6.0F) * alpha;
            }
        }
    }

    private static final class Toast {
        final String title, sub;
        final int color;
        final long bornMs;

        Toast(String title, String sub, int color, long bornMs) {
            this.title = title; this.sub = sub; this.color = color; this.bornMs = bornMs;
        }
    }
}
