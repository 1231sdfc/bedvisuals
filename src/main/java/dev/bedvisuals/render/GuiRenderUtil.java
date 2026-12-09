package dev.bedvisuals.render;

import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.modules.visuals.ClickGuiModule;

public final class GuiRenderUtil {
    // BedVisuals obsidian-frosted glass palette (evolved from FrostVisuals 4.0.2)
    public static final int WINDOW_TOP = 0xCC120E14;
    public static final int WINDOW_BOTTOM = 0xD80A080E;
    public static final int WINDOW_BORDER = 0x64FFFFFF;
    public static final int CARD_BG_TOP = 0xB818131C;
    public static final int CARD_BG_BOTTOM = 0xCC110D15;
    public static final int CARD_INSPECTOR_TOP = 0xC81B1520;
    public static final int CARD_INSPECTOR_BOTTOM = 0xDA120D17;
    public static final int CARD_BORDER = 0x46FFFFFF;
    public static final int CARD_BORDER_HOVER = 0x7AFFFFFF;
    public static final int TAB_BAR_BG = 0xAA0E0B12;
    public static final int TAB_BAR_BORDER = 0x3AFFFFFF;
    public static final int SEARCH_BG = 0x521C1624;
    public static final int SEARCH_BG_FOCUS = 0x78281E32;
    public static final int TEXT_PRIMARY = 0xFFF2F4F8;
    public static final int TEXT_SECONDARY = 0xFFB8C0D0;
    public static final int TEXT_MUTED = 0xFF7D879A;
    public static final int TEXT_DARK = 0xFF101318;
    public static final int TOGGLE_OFF_BG = 0xFF221D28;
    public static final int TOGGLE_OFF_BORDER = 0x4AFFFFFF;
    public static final int TOGGLE_OFF_KNOB = 0xFF9EA6B8;
    public static final int SLIDER_TRACK_BG = 0xFF231D2A;

    private GuiRenderUtil() {
    }

    public static int multiplyAlpha(int argb, float factor) {
        int a = (argb >>> 24) & 0xFF;
        int na = Math.max(0, Math.min(255, Math.round(a * Math.max(0.0F, Math.min(1.0F, factor)))));
        return (na << 24) | (argb & 0xFFFFFF);
    }

    public static int withAlpha(int rgbOrArgb, int alpha255) {
        int a = Math.max(0, Math.min(255, alpha255));
        return (a << 24) | (rgbOrArgb & 0xFFFFFF);
    }

    public static int withAlpha(int rgbOrArgb, float alpha) {
        return withAlpha(rgbOrArgb, Math.round(alpha * 255.0F));
    }

    public static int lerpColor(int c1, int c2, float t) {
        return ThemeManager.INSTANCE.lerpColor(c1, c2, t);
    }

    public static int getContrastTextColor(int bgColor) {
        int r = (bgColor >>> 16) & 0xFF;
        int g = (bgColor >>> 8) & 0xFF;
        int b = bgColor & 0xFF;
        float lum = (0.299F * r + 0.587F * g + 0.114F * b) / 255.0F;
        return lum > 0.58F ? TEXT_DARK : TEXT_PRIMARY;
    }

    public static float easeOutCubic(float t) {
        float c = Math.max(0.0F, Math.min(1.0F, t));
        float inv = 1.0F - c;
        return 1.0F - inv * inv * inv;
    }

    public static boolean isPointInRect(double mx, double my, float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    public static void fillRoundedRect(float x, float y, float w, float h, float radius, int color) {
        SmoothShapeRenderer.fillRoundedRect(x, y, w, h, radius, color);
    }

    public static void fillRoundedRectGradient(float x, float y, float w, float h, float radius, int topColor, int bottomColor) {
        SmoothShapeRenderer.fillRoundedGradientV(x, y, w, h, radius, topColor, bottomColor);
    }

    public static void drawRoundedBorder(float x, float y, float w, float h, float radius, int color) {
        SmoothShapeRenderer.drawRoundedBorder(x, y, w, h, radius, 1.0F, color);
    }

    public static void drawRoundedGlow(float x, float y, float w, float h, float radius, int glowColor, float spread, float maxAlpha) {
        SmoothShapeRenderer.drawSoftGlow(x, y, w, h, radius, spread, withAlpha(glowColor, maxAlpha));
    }

    public static void fillCircle(float cx, float cy, float radius, int color) {
        SmoothShapeRenderer.fillCircle(cx, cy, radius, color);
    }

    public static void drawCircleOutline(float cx, float cy, float radius, float thickness, int color) {
        SmoothShapeRenderer.drawCircleOutline(cx, cy, radius, thickness, color);
    }

    public static void drawGlassCard(float x, float y, float w, float h, float radius, int topColor, int bottomColor, int borderColor, boolean topSheen) {
        String theme = ClickGuiModule.getActiveHudTheme();
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();
        float alpha = ((topColor >>> 24) & 0xFF) / 255.0F;
        float effR = "Hard".equalsIgnoreCase(theme) ? 0.0F : radius;

        SmoothShapeRenderer.fillRoundedGradientV(x, y, w, h, effR, topColor, bottomColor);
        if (topSheen && w > effR * 2.0F + 6.0F) {
            int sheenCol = "Maximalism".equalsIgnoreCase(theme)
                ? withAlpha(accent, 0.36F * alpha)
                : withAlpha(0xFFFFFF, ("Glass".equalsIgnoreCase(theme) ? 0.24F : 0.16F) * alpha);
            SmoothShapeRenderer.fillSolid(x + effR, y + 1.0F, w - effR * 2.0F, 1.0F, sheenCol);
        }
        int finalBorder = "Maximalism".equalsIgnoreCase(theme)
            ? lerpColor(borderColor, withAlpha(accent, alpha), 0.42F)
            : borderColor;
        SmoothShapeRenderer.drawRoundedBorder(x, y, w, h, effR, 1.0F, finalBorder);
        if ("Hard".equalsIgnoreCase(theme) && topSheen && h > 16.0F) {
            SmoothShapeRenderer.fillSolid(x, y, 2.0F, Math.min(18.0F, h / 3.0F), withAlpha(accent, 0.85F * alpha));
        }
    }

    public static void drawToggleSwitch(float x, float y, float w, float h, float anim, int accent, boolean hovered) {
        float t = Math.max(0.0F, Math.min(1.0F, anim));
        float r = h * 0.5F;
        int offBg = hovered ? lerpColor(TOGGLE_OFF_BG, 0xFF342C3D, 0.5F) : TOGGLE_OFF_BG;
        int track = lerpColor(offBg, withAlpha(accent, 0.92F), t);
        if (t > 0.05F) {
            drawRoundedGlow(x, y, w, h, r, accent, 3.5F, 0.28F * t);
        }
        fillRoundedRect(x, y, w, h, r, track);
        int border = lerpColor(hovered ? CARD_BORDER_HOVER : TOGGLE_OFF_BORDER, withAlpha(0xFFFFFF, 0.55F), t);
        drawRoundedBorder(x, y, w, h, r, border);

        float pad = 2.0F;
        float knobD = Math.max(4.0F, h - pad * 2.0F);
        float knobX = x + pad + (w - pad * 2.0F - knobD) * t;
        float knobY = y + pad;
        int knobCol = lerpColor(TOGGLE_OFF_KNOB, 0xFFFFFFFF, t);
        fillRoundedRect(knobX, knobY, knobD, knobD, knobD * 0.5F, knobCol);
    }

    public static void drawScaledText(String text, float x, float y, float scale, int color, boolean shadow) {
        SmoothFontRenderer.drawString(text, x, y, scale, color, shadow);
    }

    public static float getScaledTextWidth(String text, float scale) {
        return SmoothFontRenderer.getStringWidth(text, scale);
    }
}
