package dev.bedvisuals.render;

import dev.bedvisuals.modules.visuals.ClickGuiModule;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

/**
 * High-DPI TrueType smooth glyph-atlas font renderer for Minecraft 1.8.9
 * with full Latin + Cyrillic + UI symbol support and instant font family switching.
 */
public final class SmoothFontRenderer {
    private static final int ATLAS_W = 1024;
    private static final int ATLAS_H = 1024;
    private static final float NATIVE_PX = 36.0F;
    private static final float BASE_MC_HEIGHT = 8.4F;

    private static final int[] MC_COLORS = new int[]{
        0x000000, 0x0000AA, 0x00AA00, 0x00AAAA,
        0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA,
        0x555555, 0x5555FF, 0x55FF55, 0x55FFFF,
        0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF
    };

    private static final Map<Character, Glyph> GLYPHS = new HashMap<Character, Glyph>(320);
    private static final Glyph[] ASCII_GLYPHS = new Glyph[128];
    private static final Glyph[] CYRILLIC_GLYPHS = new Glyph[96];

    private static final int WIDTH_CACHE_SIZE = 512;
    private static final int WIDTH_CACHE_MASK = WIDTH_CACHE_SIZE - 1;
    private static final String[] WIDTH_CACHE_TEXT = new String[WIDTH_CACHE_SIZE];
    private static final float[] WIDTH_CACHE_SCALE = new float[WIDTH_CACHE_SIZE];
    private static final float[] WIDTH_CACHE_VAL = new float[WIDTH_CACHE_SIZE];

    private static int textureId = 0;
    private static float nativeLineHeight = 32.0F;
    private static volatile boolean ready = false;
    private static volatile boolean dirty = true;
    private static volatile String fontStyle = "Modern";

    private SmoothFontRenderer() {
    }

    public static void setFontStyle(String style) {
        String normalized = (style != null && !style.isEmpty()) ? style : "Modern";
        if (!normalized.equalsIgnoreCase(fontStyle)) {
            fontStyle = normalized;
            dirty = true;
        }
    }

    public static void invalidate() {
        dirty = true;
    }

    public static boolean ensureInitialized() {
        if (!dirty && ready && textureId != 0) {
            return true;
        }
        try {
            buildAtlas();
            return ready;
        } catch (Throwable ignored) {
            ready = false;
            return false;
        }
    }

    private static void buildAtlas() {
        dirty = false;
        ready = false;
        GLYPHS.clear();
        Arrays.fill(ASCII_GLYPHS, null);
        Arrays.fill(CYRILLIC_GLYPHS, null);
        Arrays.fill(WIDTH_CACHE_TEXT, null);

        BufferedImage img = new BufferedImage(ATLAS_W, ATLAS_H, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        Font font = pickFont();
        g.setFont(font);
        g.setColor(Color.WHITE);
        FontMetrics fm = g.getFontMetrics();
        int ascent = fm.getAscent();
        int cellH = fm.getHeight() + 2;
        nativeLineHeight = Math.max(20.0F, fm.getAscent() + fm.getDescent() * 0.55F);

        StringBuilder chars = new StringBuilder(300);
        for (char c = 32; c <= 126; c++) {
            chars.append(c);
        }
        for (char c = 1040; c <= 1103; c++) {
            chars.append(c);
        }
        chars.append("Ёё★☆◉✦▣⚡⚙•→←↑↓×…«»—–°♥♦");

        int curX = 4;
        int curY = 4;
        int pad = 5;
        float invW = 1.0F / ATLAS_W;
        float invH = 1.0F / ATLAS_H;

        for (int i = 0; i < chars.length(); i++) {
            char ch = chars.charAt(i);
            if (GLYPHS.containsKey(ch)) {
                continue;
            }
            if (!font.canDisplay(ch) && ch > 127) {
                continue;
            }
            float adv = Math.max(4.0F, (float) fm.getStringBounds(String.valueOf(ch), g).getWidth());
            int drawW = Math.max(6, (int) Math.ceil(adv) + 6);
            if (curX + drawW + pad >= ATLAS_W) {
                curX = 4;
                curY += cellH + pad;
            }
            if (curY + cellH >= ATLAS_H) {
                break;
            }

            g.drawString(String.valueOf(ch), curX + 2, curY + ascent);
            Glyph glyph = new Glyph(
                curX * invW,
                curY * invH,
                (curX + drawW) * invW,
                (curY + cellH) * invH,
                drawW,
                cellH,
                adv
            );
            GLYPHS.put(ch, glyph);
            if (ch < 128) {
                ASCII_GLYPHS[ch] = glyph;
            } else if (ch >= 1024 && ch < 1120) {
                CYRILLIC_GLYPHS[ch - 1024] = glyph;
            }
            curX += drawW + pad;
        }
        g.dispose();

        int[] pixels = ((DataBufferInt) img.getRaster().getDataBuffer()).getData();
        ByteBuffer buf = ByteBuffer.allocateDirect(ATLAS_W * ATLAS_H * 4).order(ByteOrder.nativeOrder());
        for (int i = 0; i < pixels.length; i++) {
            int argb = pixels[i];
            buf.put((byte) ((argb >>> 16) & 0xFF));
            buf.put((byte) ((argb >>> 8) & 0xFF));
            buf.put((byte) (argb & 0xFF));
            buf.put((byte) ((argb >>> 24) & 0xFF));
        }
        buf.flip();

        if (textureId != 0) {
            GL11.glDeleteTextures(textureId);
        }
        textureId = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, ATLAS_W, ATLAS_H, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
        ready = true;
    }

    private static Font pickFont() {
        Set<String> available = new HashSet<String>();
        try {
            String[] names = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames(Locale.ROOT);
            for (String n : names) {
                available.add(n.toLowerCase(Locale.ROOT));
            }
        } catch (Throwable ignored) {
        }
        String[] candidates;
        int styleFlags = Font.PLAIN;
        if ("Geometric".equalsIgnoreCase(fontStyle)) {
            candidates = new String[]{"Bahnschrift", "Century Gothic", "Trebuchet MS", "Segoe UI", "SansSerif"};
        } else if ("Mono".equalsIgnoreCase(fontStyle)) {
            candidates = new String[]{"JetBrains Mono", "Cascadia Code", "Consolas", "Courier New", "Monospaced"};
        } else if ("Bold".equalsIgnoreCase(fontStyle)) {
            candidates = new String[]{"Segoe UI Semibold", "Segoe UI", "Arial", "SansSerif"};
            styleFlags = Font.BOLD;
        } else {
            candidates = new String[]{"Inter", "Segoe UI", "Roboto", "Arial", "SansSerif"};
        }
        for (String name : candidates) {
            if (available.contains(name.toLowerCase(Locale.ROOT))) {
                return new Font(name, styleFlags, (int) NATIVE_PX);
            }
        }
        return new Font(Font.SANS_SERIF, styleFlags, (int) NATIVE_PX);
    }

    private static Glyph lookup(char ch) {
        if (ch < 128) {
            return ASCII_GLYPHS[ch];
        }
        if (ch >= 1024 && ch < 1120) {
            return CYRILLIC_GLYPHS[ch - 1024];
        }
        return GLYPHS.get(ch);
    }

    public static float getStringWidth(String text, float scale) {
        if (text == null || text.isEmpty()) {
            return 0.0F;
        }
        float effectiveScale = scale * ClickGuiModule.getFontSizeMultiplier();
        if (!ClickGuiModule.isSmoothMode() || !ensureInitialized()) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null && mc.fontRendererObj != null) {
                return mc.fontRendererObj.getStringWidth(text) * effectiveScale;
            }
            return text.length() * 6.0F * effectiveScale;
        }
        int slot = (text.hashCode() * 31 + Float.floatToIntBits(effectiveScale)) & WIDTH_CACHE_MASK;
        if (text.equals(WIDTH_CACHE_TEXT[slot]) && WIDTH_CACHE_SCALE[slot] == effectiveScale) {
            return WIDTH_CACHE_VAL[slot];
        }
        float unit = (BASE_MC_HEIGHT / nativeLineHeight) * effectiveScale;
        float w = 0.0F;
        int len = text.length();
        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            if (c == '\u00a7' && i + 1 < len) {
                i++;
                continue;
            }
            Glyph g = lookup(c);
            if (g != null) {
                w += g.advance * unit;
            } else if (c == ' ') {
                w += 10.0F * unit;
            } else {
                w += 16.0F * unit;
            }
        }
        WIDTH_CACHE_TEXT[slot] = text;
        WIDTH_CACHE_SCALE[slot] = effectiveScale;
        WIDTH_CACHE_VAL[slot] = w;
        return w;
    }

    public static void drawString(String text, float x, float y, float scale, int argb, boolean shadow) {
        if (text == null || text.isEmpty() || ((argb >>> 24) & 0xFF) == 0) {
            return;
        }
        float effectiveScale = scale * ClickGuiModule.getFontSizeMultiplier();
        if (!ClickGuiModule.isSmoothMode() || !ensureInitialized()) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null && mc.fontRendererObj != null) {
                FontRenderer fr = mc.fontRendererObj;
                GlStateManager.pushMatrix();
                GlStateManager.translate(x, y, 0.0F);
                GlStateManager.scale(effectiveScale, effectiveScale, 1.0F);
                fr.drawString(text, 0.0F, 0.0F, argb, shadow);
                GlStateManager.popMatrix();
            }
            return;
        }

        if (shadow) {
            int alpha = (argb >>> 24) & 0xFF;
            int shCol = ((Math.max(10, alpha / 2)) << 24) | 0x080A10;
            drawStringRaw(text, x + 0.65F, y + 0.75F, effectiveScale, shCol, true);
        }
        drawStringRaw(text, x, y, effectiveScale, argb, false);
    }

    private static void drawStringRaw(String text, float x, float y, float effectiveScale, int argb, boolean forceColor) {
        float unit = (BASE_MC_HEIGHT / nativeLineHeight) * effectiveScale;
        float baseAlpha = ((argb >>> 24) & 0xFF) / 255.0F;
        int curColor = argb & 0xFFFFFF;

        GlStateManager.enableBlend();
        GlStateManager.enableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);

        GL11.glBegin(GL11.GL_QUADS);
        float penX = x;
        float penY = y - 1.4F * effectiveScale;
        int len = text.length();
        for (int i = 0; i < len; i++) {
            char c = text.charAt(i);
            if (c == '\u00a7' && i + 1 < len) {
                char code = Character.toLowerCase(text.charAt(i + 1));
                i++;
                if (!forceColor) {
                    int idx = "0123456789abcdef".indexOf(code);
                    if (idx >= 0) {
                        curColor = MC_COLORS[idx];
                    } else if (code == 'r') {
                        curColor = argb & 0xFFFFFF;
                    }
                }
                continue;
            }
            Glyph g = lookup(c);
            if (g == null) {
                penX += (c == ' ' ? 10.0F : 16.0F) * unit;
                continue;
            }
            if (c != ' ') {
                float r = ((curColor >>> 16) & 0xFF) / 255.0F;
                float gr = ((curColor >>> 8) & 0xFF) / 255.0F;
                float b = (curColor & 0xFF) / 255.0F;
                GL11.glColor4f(r, gr, b, baseAlpha);

                float gx = penX - 1.8F * unit;
                float gw = g.width * unit;
                float gh = g.height * unit;

                GL11.glTexCoord2f(g.u0, g.v0);
                GL11.glVertex2f(gx, penY);
                GL11.glTexCoord2f(g.u0, g.v1);
                GL11.glVertex2f(gx, penY + gh);
                GL11.glTexCoord2f(g.u1, g.v1);
                GL11.glVertex2f(gx + gw, penY + gh);
                GL11.glTexCoord2f(g.u1, g.v0);
                GL11.glVertex2f(gx + gw, penY);
            }
            penX += g.advance * unit;
        }
        GL11.glEnd();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static String trimToWidth(String text, float maxWidth, float scale) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        if (getStringWidth(text, scale) <= maxWidth) {
            return text;
        }
        String ellipsis = "...";
        float ellW = getStringWidth(ellipsis, scale);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            sb.append(text.charAt(i));
            if (getStringWidth(sb.toString(), scale) + ellW > maxWidth) {
                if (sb.length() > 0) {
                    sb.setLength(sb.length() - 1);
                }
                break;
            }
        }
        return sb.toString() + ellipsis;
    }

    private static final class Glyph {
        final float u0, v0, u1, v1;
        final float width, height, advance;

        Glyph(float u0, float v0, float u1, float v1, float width, float height, float advance) {
            this.u0 = u0;
            this.v0 = v0;
            this.u1 = u1;
            this.v1 = v1;
            this.width = width;
            this.height = height;
            this.advance = advance;
        }
    }
}
