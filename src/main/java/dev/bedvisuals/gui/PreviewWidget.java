package dev.bedvisuals.gui;

import dev.bedvisuals.core.Lang;
import dev.bedvisuals.core.ServerProfileManager;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;

public final class PreviewWidget {
    private int x, y, width, height;
    private float spinAngle = 0.0F;

    public void setBounds(int x, int y, int width, int height) {
        this.x = x; this.y = y; this.width = width; this.height = height;
    }

    public void render(int mouseX, int mouseY, float dt, float alpha) {
        if (this.width <= 20 || this.height <= 20 || alpha <= 0.02F) {
            return;
        }
        this.spinAngle = (this.spinAngle + dt * 32.0F) % 360.0F;
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        GuiRenderUtil.drawGlassCard(this.x, this.y, this.width, this.height, 8,
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.CARD_BG_TOP, alpha),
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.CARD_BG_BOTTOM, alpha),
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.CARD_BORDER, alpha), true);

        GuiRenderUtil.drawScaledText(Lang.tr("Preview"), this.x + 9, this.y + 6, 0.82F,
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);

        // Server legit badge top-right
        String srv = ServerProfileManager.INSTANCE.getCurrentBrand().displayName;
        float sw = GuiRenderUtil.getScaledTextWidth(srv, 0.66F);
        GuiRenderUtil.fillRoundedRect(this.x + this.width - sw - 15, this.y + 5, sw + 8, 10, 4,
            GuiRenderUtil.withAlpha(accent, 0.22F * alpha));
        GuiRenderUtil.drawScaledText(srv, this.x + this.width - sw - 11, this.y + 6.8F, 0.66F,
            GuiRenderUtil.multiplyAlpha(accent, alpha), false);

        // Glowing pedestal circle
        float cx = this.x + this.width * 0.5F;
        float pedY = this.y + this.height - 20.0F;
        GuiRenderUtil.fillRoundedRect(cx - 26.0F, pedY - 4.0F, 52.0F, 9.0F, 4.5F, GuiRenderUtil.withAlpha(accent, 0.16F * alpha));
        GuiRenderUtil.drawRoundedBorder(cx - 26.0F, pedY - 4.0F, 52.0F, 9.0F, 4.5F, GuiRenderUtil.withAlpha(accent, 0.45F * alpha));

        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.thePlayer != null) {
            int scale = Math.max(24, Math.min(48, Math.round(this.height * 0.34F)));
            int px = Math.round(cx);
            int py = Math.round(pedY);
            GlStateManager.pushMatrix();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            try {
                float lookX = (float) (px - mouseX);
                float lookY = (float) (py - scale - mouseY);
                GuiInventory.drawEntityOnScreen(px, py, scale, lookX, lookY, mc.thePlayer);
            } catch (Throwable ignored) {
            }
            GlStateManager.popMatrix();
        } else {
            String note = "BedVisuals 1.8.9";
            float nw = GuiRenderUtil.getScaledTextWidth(note, 0.80F);
            GuiRenderUtil.drawScaledText(note, cx - nw * 0.5F, this.y + this.height * 0.48F, 0.80F,
                GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_SECONDARY, alpha), false);
        }
    }
}
