package dev.bedvisuals.modules.cosmetics;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.ModeSetting;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.ThemeManager;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

/**
 * Procedural HD client cape for your player with BedVisuals & Frost Legacy styles.
 */
public class CapeModule extends Module {
    public static CapeModule INSTANCE;

    public final ModeSetting style = this.addSetting(
        new ModeSetting("Style", "Cape design preset", "Crimson Bed",
            "Crimson Bed", "Frost Legacy", "Hypixel Gold", "Emerald Forge", "Obsidian", "Theme Sync")
    );

    private ResourceLocation capeLocation;
    private String lastBuiltStyle = "";
    private int lastBuiltAccent = 0;

    public CapeModule() {
        super("Cape", "Custom animated BedVisuals cape rendered on your player", Category.COSMETICS, true);
        INSTANCE = this;
    }

    public static ResourceLocation getCapeTexture() {
        if (INSTANCE == null || !INSTANCE.isEnabled()) {
            return null;
        }
        return INSTANCE.ensureTexture();
    }

    private ResourceLocation ensureTexture() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.getTextureManager() == null) {
            return null;
        }
        String st = this.style.getValue();
        int themeAcc = ThemeManager.INSTANCE.getBaseAccentColor();
        boolean needRebuild = this.capeLocation == null
            || !st.equals(this.lastBuiltStyle)
            || ("Theme Sync".equalsIgnoreCase(st) && themeAcc != this.lastBuiltAccent);

        if (needRebuild) {
            this.lastBuiltStyle = st;
            this.lastBuiltAccent = themeAcc;
            BufferedImage img = generateCapeImage(st, themeAcc, ThemeManager.INSTANCE.getBaseSecondaryColor());
            DynamicTexture tex = new DynamicTexture(img);
            this.capeLocation = mc.getTextureManager().getDynamicTextureLocation("bedvisuals_cape", tex);
        }
        return this.capeLocation;
    }

    private static BufferedImage generateCapeImage(String style, int themeA, int themeB) {
        // Standard 1.8.9 Minecraft cape UV layout is 64x32 (front face at x=1..10, y=1..16; scaled 4x -> 256x128)
        int w = 256;
        int h = 128;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Color topC;
        Color botC;
        Color accentC;
        if ("Frost Legacy".equalsIgnoreCase(style)) {
            topC = new Color(0x16243B);
            botC = new Color(0x0A101E);
            accentC = new Color(0x6EF4FF);
        } else if ("Hypixel Gold".equalsIgnoreCase(style)) {
            topC = new Color(0x2A1E0A);
            botC = new Color(0x140D05);
            accentC = new Color(0xFFC83D);
        } else if ("Emerald Forge".equalsIgnoreCase(style)) {
            topC = new Color(0x0D291E);
            botC = new Color(0x071510);
            accentC = new Color(0x2EE68B);
        } else if ("Obsidian".equalsIgnoreCase(style)) {
            topC = new Color(0x181326);
            botC = new Color(0x0A0811);
            accentC = new Color(0xA65EFF);
        } else if ("Theme Sync".equalsIgnoreCase(style)) {
            topC = new Color((themeA >>> 16) & 0xFF, (themeA >>> 8) & 0xFF, themeA & 0xFF).darker().darker();
            botC = new Color(0x0B0810);
            accentC = new Color((themeB >>> 16) & 0xFF, (themeB >>> 8) & 0xFF, themeB & 0xFF);
        } else {
            // Crimson Bed signature
            topC = new Color(0x360C18);
            botC = new Color(0x12060B);
            accentC = new Color(0xFF3B5C);
        }

        // Fill entire sheet dark
        g.setPaint(new GradientPaint(0, 0, topC, 0, h, botC));
        g.fillRect(0, 0, w, h);

        // Front face region: (4..44, 4..68)
        int fx = 4, fy = 4, fw = 40, fh = 64;
        g.setPaint(new GradientPaint(fx, fy, topC.brighter(), fx, fy + fh, botC));
        g.fillRect(fx, fy, fw, fh);

        // Sleek accent frame
        g.setColor(accentC);
        g.drawRect(fx + 2, fy + 2, fw - 5, fh - 5);

        // Stylized Bed / Diamond emblem in center of cape
        int cx = fx + fw / 2;
        int cy = fy + fh / 2 - 4;
        int[] dx = new int[]{cx, cx + 10, cx, cx - 10};
        int[] dy = new int[]{cy - 13, cy, cy + 13, cy};
        g.setColor(new Color(accentC.getRed(), accentC.getGreen(), accentC.getBlue(), 220));
        g.fillPolygon(dx, dy, 4);

        g.setColor(Color.WHITE);
        int[] ix = new int[]{cx, cx + 5, cx, cx - 5};
        int[] iy = new int[]{cy - 7, cy, cy + 7, cy};
        g.fillPolygon(ix, iy, 4);

        // Bottom accent bar
        g.setColor(accentC);
        g.fillRect(fx + 6, fy + fh - 10, fw - 12, 3);

        g.dispose();
        return img;
    }
}
