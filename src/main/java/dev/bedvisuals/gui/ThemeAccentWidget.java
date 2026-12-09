package dev.bedvisuals.gui;

import dev.bedvisuals.core.Lang;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.SmoothFontRenderer;
import dev.bedvisuals.render.SmoothShapeRenderer;
import java.awt.Color;

public final class ThemeAccentWidget {
    private int x, y, width, height;
    private final float[] hoverAnims = new float[16];
    private final float[] selectAnims = new float[16];
    private boolean draggingHue1 = false;
    private boolean draggingHue2 = false;
    private int hueX, hue1Y, hue2Y, hueW, hueH;
    private int modeBtnX, modeBtnY, modeBtnW, modeBtnH;

    public void setBounds(int x, int y, int width, int height) {
        this.x = x; this.y = y; this.width = width; this.height = height;
    }

    public void render(int mouseX, int mouseY, float dt, float alpha) {
        if (this.width <= 20 || this.height <= 20 || alpha <= 0.02F) {
            return;
        }
        boolean hover = GuiRenderUtil.isPointInRect(mouseX, mouseY, this.x, this.y, this.width, this.height);
        GuiRenderUtil.drawGlassCard(this.x, this.y, this.width, this.height, 8,
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.CARD_BG_TOP, alpha),
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.CARD_BG_BOTTOM, alpha),
            GuiRenderUtil.multiplyAlpha(hover ? GuiRenderUtil.CARD_BORDER_HOVER : GuiRenderUtil.CARD_BORDER, alpha), true);

        int padX = 9;
        int titleY = this.y + 6;
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        String modeText = Lang.mode(ThemeManager.INSTANCE.getAnimMode().getDisplayName());
        float mScale = 0.70F;
        this.modeBtnW = Math.min(this.width / 2, Math.round(GuiRenderUtil.getScaledTextWidth(modeText, mScale)) + 10);
        this.modeBtnH = 11;
        this.modeBtnX = this.x + this.width - padX - this.modeBtnW;
        this.modeBtnY = titleY - 1;
        boolean mHover = GuiRenderUtil.isPointInRect(mouseX, mouseY, this.modeBtnX, this.modeBtnY, this.modeBtnW, this.modeBtnH);
        boolean animated = ThemeManager.INSTANCE.getAnimMode() != ThemeManager.ThemeAnimMode.STATIC;
        int mBg = animated ? GuiRenderUtil.withAlpha(accent, mHover ? 0.42F : 0.28F) : (mHover ? 0x60261F32 : 0x451D1726);
        int mBorder = animated ? GuiRenderUtil.withAlpha(accent, 0.78F) : GuiRenderUtil.CARD_BORDER;
        GuiRenderUtil.fillRoundedRect(this.modeBtnX, this.modeBtnY, this.modeBtnW, this.modeBtnH, 5, GuiRenderUtil.multiplyAlpha(mBg, alpha));
        GuiRenderUtil.drawRoundedBorder(this.modeBtnX, this.modeBtnY, this.modeBtnW, this.modeBtnH, 5, GuiRenderUtil.multiplyAlpha(mBorder, alpha));
        float mtw = GuiRenderUtil.getScaledTextWidth(modeText, mScale);
        GuiRenderUtil.drawScaledText(modeText, this.modeBtnX + (this.modeBtnW - mtw) * 0.5F, this.modeBtnY + 2.2F, mScale,
            GuiRenderUtil.multiplyAlpha(animated ? 0xFFFFFFFF : GuiRenderUtil.TEXT_SECONDARY, alpha), false);

        int maxTW = Math.max(24, this.modeBtnX - (this.x + padX) - 4);
        String title = SmoothFontRenderer.trimToWidth(Lang.tr("Theme Accent"), maxTW, 0.82F);
        GuiRenderUtil.drawScaledText(title, this.x + padX, titleY, 0.82F, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);

        int[] presets = ThemeManager.INSTANCE.getPresets();
        int activeIdx = (ThemeManager.INSTANCE.isUsingCustomColor() || ThemeManager.INSTANCE.isUsingCustomSecondary())
            ? -1 : ThemeManager.INSTANCE.getAccentIndex();

        this.hueH = 5;
        this.hueX = this.x + padX;
        this.hueW = Math.max(24, this.width - padX * 2);
        this.hue2Y = this.y + this.height - this.hueH - 5;
        this.hue1Y = this.hue2Y - this.hueH - 4;

        int cols = 5;
        int rows = (presets.length + cols - 1) / cols;
        int gridTop = titleY + 12;
        int gridBot = this.hue1Y - 4;
        float rowH = Math.max(10.0F, (float) (gridBot - gridTop) / Math.max(1, rows));
        float colW = (float) (this.width - padX * 2) / cols;
        float rad = Math.max(3.5F, Math.min(5.5F, Math.min(colW * 0.32F, rowH * 0.36F)));
        float rate = Math.min(1.0F, dt * 14.0F);

        for (int i = 0; i < presets.length; i++) {
            float cx = this.x + padX + colW * ((i % cols) + 0.5F);
            float cy = gridTop + rowH * ((i / cols) + 0.5F);
            boolean h = distSq(mouseX, mouseY, cx, cy) <= (rad + 3.0F) * (rad + 3.0F);
            boolean sel = i == activeIdx;
            this.hoverAnims[i] += ((h ? 1.0F : 0.0F) - this.hoverAnims[i]) * rate;
            this.selectAnims[i] += ((sel ? 1.0F : 0.0F) - this.selectAnims[i]) * rate;

            if (this.selectAnims[i] > 0.03F) {
                GuiRenderUtil.drawCircleOutline(cx, cy, rad + 2.2F, 1.4F, GuiRenderUtil.withAlpha(presets[i], 0.85F * this.selectAnims[i] * alpha));
            }
            GuiRenderUtil.fillCircle(cx, cy, rad + this.hoverAnims[i] * 0.45F, GuiRenderUtil.multiplyAlpha(presets[i], alpha));
        }

        renderHueBar(this.hue1Y, ThemeManager.INSTANCE.isUsingCustomColor(), ThemeManager.INSTANCE.getBaseAccentColor(), alpha);
        renderHueBar(this.hue2Y, ThemeManager.INSTANCE.isUsingCustomSecondary(), ThemeManager.INSTANCE.getBaseSecondaryColor(), alpha);
    }

    private void renderHueBar(int barY, boolean activeCustom, int currentColor, float alpha) {
        SmoothShapeRenderer.drawRainbowBar(this.hueX, barY, this.hueW, this.hueH, alpha);
        GuiRenderUtil.drawRoundedBorder(this.hueX, barY, this.hueW, this.hueH, 2,
            GuiRenderUtil.multiplyAlpha(activeCustom ? 0xD0FFFFFF : 0x55FFFFFF, alpha));
        float[] hsb = Color.RGBtoHSB((currentColor >>> 16) & 0xFF, (currentColor >>> 8) & 0xFF, currentColor & 0xFF, null);
        float kx = this.hueX + hsb[0] * this.hueW;
        GuiRenderUtil.fillCircle(kx, barY + this.hueH * 0.5F, 3.2F, GuiRenderUtil.multiplyAlpha(0xFFFFFFFF, alpha));
        GuiRenderUtil.fillCircle(kx, barY + this.hueH * 0.5F, 2.0F, GuiRenderUtil.multiplyAlpha(currentColor, alpha));
    }

    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0) {
            return false;
        }
        if (GuiRenderUtil.isPointInRect(mouseX, mouseY, this.modeBtnX, this.modeBtnY, this.modeBtnW, this.modeBtnH)) {
            ThemeManager.INSTANCE.cycleAnimMode();
            return true;
        }
        if (GuiRenderUtil.isPointInRect(mouseX, mouseY, this.hueX - 2, this.hue1Y - 2, this.hueW + 4, this.hueH + 4)) {
            this.draggingHue1 = true;
            this.updateHue(mouseX, true);
            return true;
        }
        if (GuiRenderUtil.isPointInRect(mouseX, mouseY, this.hueX - 2, this.hue2Y - 2, this.hueW + 4, this.hueH + 4)) {
            this.draggingHue2 = true;
            this.updateHue(mouseX, false);
            return true;
        }
        int[] presets = ThemeManager.INSTANCE.getPresets();
        int padX = 9;
        int titleY = this.y + 6;
        int cols = 5;
        int rows = (presets.length + cols - 1) / cols;
        int gridTop = titleY + 12;
        int gridBot = this.hue1Y - 4;
        float rowH = Math.max(10.0F, (float) (gridBot - gridTop) / Math.max(1, rows));
        float colW = (float) (this.width - padX * 2) / cols;
        float rad = Math.max(3.5F, Math.min(5.5F, Math.min(colW * 0.32F, rowH * 0.36F)));
        for (int i = 0; i < presets.length; i++) {
            float cx = this.x + padX + colW * ((i % cols) + 0.5F);
            float cy = gridTop + rowH * ((i / cols) + 0.5F);
            if (distSq(mouseX, mouseY, cx, cy) <= (rad + 4.0F) * (rad + 4.0F)) {
                ThemeManager.INSTANCE.setAccentIndex(i);
                return true;
            }
        }
        return false;
    }

    public void mouseDragged(int mouseX) {
        if (this.draggingHue1) {
            this.updateHue(mouseX, true);
        } else if (this.draggingHue2) {
            this.updateHue(mouseX, false);
        }
    }

    public void mouseReleased() {
        this.draggingHue1 = false;
        this.draggingHue2 = false;
    }

    private void updateHue(int mouseX, boolean primary) {
        float h = Math.max(0.0F, Math.min(0.999F, (float) (mouseX - this.hueX) / Math.max(1, this.hueW)));
        int rgb = Color.HSBtoRGB(h, 0.80F, 1.0F) | 0xFF000000;
        if (primary) {
            ThemeManager.INSTANCE.setCustomAccentColor(rgb);
        } else {
            ThemeManager.INSTANCE.setCustomSecondaryColor(rgb);
        }
    }

    private static float distSq(float x1, float y1, float x2, float y2) {
        float dx = x1 - x2;
        float dy = y1 - y2;
        return dx * dx + dy * dy;
    }
}
