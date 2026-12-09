package dev.bedvisuals.render;

import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.modules.visuals.ClickGuiModule;

public final class HudStyleRenderer {
    private HudStyleRenderer() {
    }

    public static boolean isGlassStyle() {
        return ClickGuiModule.getActiveHudThemeId() == ClickGuiModule.THEME_GLASS;
    }

    public static boolean isHardStyle() {
        return ClickGuiModule.getActiveHudThemeId() == ClickGuiModule.THEME_HARD;
    }

    public static void drawPanel(float x, float y, float w, float h, float baseRadius, int accentColor, float alpha) {
        if (w <= 0.0F || h <= 0.0F || alpha <= 0.01F) {
            return;
        }
        float effAlpha = alpha * ClickGuiModule.getGlassOpacity();
        int themeId = ClickGuiModule.getActiveHudThemeId();
        float r = themeId == ClickGuiModule.THEME_HARD
            ? 0.0F
            : Math.min(Math.max(2.0F, ClickGuiModule.getCornerRadius() * 0.78F), Math.min(baseRadius, Math.min(w, h) * 0.48F));

        switch (themeId) {
            case ClickGuiModule.THEME_HARD: {
                SmoothShapeRenderer.fillSolid(x + 1.5F, y + 1.5F, w, h, GuiRenderUtil.withAlpha(0x050408, 0.55F * effAlpha));
                SmoothShapeRenderer.fillRoundedGradientV(x, y, w, h, 0.0F,
                    GuiRenderUtil.withAlpha(0x16121B, 0.90F * effAlpha),
                    GuiRenderUtil.withAlpha(0x0D0A11, 0.94F * effAlpha));
                SmoothShapeRenderer.drawRoundedBorder(x, y, w, h, 0.0F, 1.0F,
                    GuiRenderUtil.withAlpha(GuiRenderUtil.lerpColor(0x50FFFFFF, accentColor, 0.35F), 0.75F * effAlpha));
                SmoothShapeRenderer.fillSolid(x, y, 2.0F, h, GuiRenderUtil.withAlpha(accentColor, 0.92F * effAlpha));
                break;
            }
            case ClickGuiModule.THEME_MAXIMALISM: {
                int sec = ThemeManager.INSTANCE.getSecondaryAccentColor();
                SmoothShapeRenderer.drawSoftGlow(x, y, w, h, r, 5.0F, GuiRenderUtil.withAlpha(accentColor, 0.30F * effAlpha));
                SmoothShapeRenderer.fillRoundedGradient4(x, y, w, h, r,
                    GuiRenderUtil.withAlpha(GuiRenderUtil.lerpColor(0x181020, accentColor, 0.22F), 0.88F * effAlpha),
                    GuiRenderUtil.withAlpha(GuiRenderUtil.lerpColor(0x181020, sec, 0.22F), 0.88F * effAlpha),
                    GuiRenderUtil.withAlpha(0x0E0914, 0.92F * effAlpha),
                    GuiRenderUtil.withAlpha(0x0E0914, 0.92F * effAlpha));
                SmoothShapeRenderer.drawRoundedBorder(x, y, w, h, r, 1.1F,
                    GuiRenderUtil.withAlpha(GuiRenderUtil.lerpColor(accentColor, sec, 0.45F), 0.88F * effAlpha));
                break;
            }
            case ClickGuiModule.THEME_GLOSSY: {
                SmoothShapeRenderer.drawSoftGlow(x, y + 1.5F, w, h, r, 4.5F, GuiRenderUtil.withAlpha(0x040307, 0.42F * effAlpha));
                SmoothShapeRenderer.fillRoundedGradientV(x, y, w, h, r,
                    GuiRenderUtil.withAlpha(0x1D1623, 0.86F * effAlpha),
                    GuiRenderUtil.withAlpha(0x0F0B14, 0.92F * effAlpha));
                if (h > 8.0F) {
                    SmoothShapeRenderer.fillRoundedGradientV(x + 1.0F, y + 1.0F, w - 2.0F, h * 0.45F, Math.max(1.0F, r - 1.0F),
                        GuiRenderUtil.withAlpha(0xFFFFFF, 0.14F * effAlpha),
                        GuiRenderUtil.withAlpha(0xFFFFFF, 0.0F));
                }
                SmoothShapeRenderer.drawRoundedBorder(x, y, w, h, r, 1.0F,
                    GuiRenderUtil.withAlpha(GuiRenderUtil.lerpColor(0x66FFFFFF, accentColor, 0.35F), 0.72F * effAlpha));
                break;
            }
            case ClickGuiModule.THEME_GLASS:
            default: {
                SmoothShapeRenderer.drawSoftGlow(x, y + 1.0F, w, h, r, 4.0F, GuiRenderUtil.withAlpha(0x06040A, 0.36F * effAlpha));
                SmoothShapeRenderer.fillRoundedGradientV(x, y, w, h, r,
                    GuiRenderUtil.withAlpha(0x19131F, 0.72F * effAlpha),
                    GuiRenderUtil.withAlpha(0x100B16, 0.78F * effAlpha));
                if (w > r * 2.0F + 6.0F) {
                    SmoothShapeRenderer.fillSolid(x + r, y + 1.0F, w - r * 2.0F, 1.0F, GuiRenderUtil.withAlpha(0xFFFFFF, 0.22F * effAlpha));
                }
                SmoothShapeRenderer.drawRoundedBorder(x, y, w, h, r, 1.0F,
                    GuiRenderUtil.withAlpha(GuiRenderUtil.lerpColor(0x68FFFFFF, accentColor, 0.25F), 0.65F * effAlpha));
                break;
            }
        }
    }

    public static void drawKeyTile(float x, float y, float w, float h, float press, int accent) {
        float p = Math.max(0.0F, Math.min(1.0F, press));
        float effAlpha = ClickGuiModule.getGlassOpacity();
        int themeId = ClickGuiModule.getActiveHudThemeId();
        float r = themeId == ClickGuiModule.THEME_HARD ? 0.0F : Math.min(6.0F, Math.min(w, h) * 0.35F);

        if (p > 0.04F) {
            SmoothShapeRenderer.drawSoftGlow(x, y, w, h, r, 4.5F, GuiRenderUtil.withAlpha(accent, 0.45F * p * effAlpha));
        }
        int idleTop = GuiRenderUtil.withAlpha(0x1A1420, 0.78F * effAlpha);
        int idleBot = GuiRenderUtil.withAlpha(0x100B15, 0.85F * effAlpha);
        int litTop = GuiRenderUtil.withAlpha(GuiRenderUtil.lerpColor(accent, 0xFFFFFF, 0.16F), 0.94F * effAlpha);
        int litBot = GuiRenderUtil.withAlpha(accent, 0.86F * effAlpha);

        SmoothShapeRenderer.fillRoundedGradientV(x, y, w, h, r,
            GuiRenderUtil.lerpColor(idleTop, litTop, p),
            GuiRenderUtil.lerpColor(idleBot, litBot, p));
        int rim = GuiRenderUtil.lerpColor(GuiRenderUtil.withAlpha(0xFFFFFF, 0.35F * effAlpha), GuiRenderUtil.withAlpha(0xFFFFFF, 0.85F), p);
        SmoothShapeRenderer.drawRoundedBorder(x, y, w, h, r, 1.0F, rim);
    }

    public static void drawProgressBar(float x, float y, float w, float h, float progress, int fillStart, int fillEnd) {
        float clamped = Math.max(0.0F, Math.min(1.0F, progress));
        float r = isHardStyle() ? 0.0F : h * 0.5F;
        SmoothShapeRenderer.fillRoundedRect(x, y, w, h, r, 0x700B0810);
        SmoothShapeRenderer.drawRoundedBorder(x, y, w, h, r, 0.8F, 0x35FFFFFF);
        if (clamped > 0.01F) {
            float fw = Math.max(h, w * clamped);
            SmoothShapeRenderer.drawSoftGlow(x, y, fw, h, r, 2.5F, GuiRenderUtil.withAlpha(fillEnd, 0.32F));
            SmoothShapeRenderer.fillRoundedGradientH(x, y, fw, h, r, fillStart, fillEnd);
        }
    }
}
