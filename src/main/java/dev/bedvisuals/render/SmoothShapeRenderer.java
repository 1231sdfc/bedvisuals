package dev.bedvisuals.render;

import java.nio.FloatBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLContext;

/**
 * Hardware-accelerated GLSL 120 SDF 2D shape renderer for Minecraft 1.8.9
 * with automatic smooth GL11 fallback when shaders are unavailable.
 */
public final class SmoothShapeRenderer {
    private static boolean initialized = false;
    private static boolean shadersAvailable = false;
    private static int roundedRectProgram = 0;
    private static int roundedOutlineProgram = 0;
    private static int softGlowProgram = 0;

    private static final String VERT_SRC =
        "#version 120\n"
        + "void main() {\n"
        + "    gl_TexCoord[0] = gl_MultiTexCoord0;\n"
        + "    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n"
        + "}\n";

    private static final String ROUNDED_RECT_FRAG =
        "#version 120\n"
        + "uniform vec2 uSize;\n"
        + "uniform float uRadius;\n"
        + "uniform vec4 uColorTL;\n"
        + "uniform vec4 uColorTR;\n"
        + "uniform vec4 uColorBL;\n"
        + "uniform vec4 uColorBR;\n"
        + "void main() {\n"
        + "    vec2 uv = gl_TexCoord[0].st;\n"
        + "    vec2 pos = uv * uSize;\n"
        + "    vec2 halfSize = uSize * 0.5;\n"
        + "    float r = min(uRadius, min(halfSize.x, halfSize.y));\n"
        + "    vec2 q = abs(pos - halfSize) - (halfSize - vec2(r));\n"
        + "    float dist = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;\n"
        + "    float aa = 1.0 - smoothstep(-0.75, 0.75, dist);\n"
        + "    vec4 topC = mix(uColorTL, uColorTR, uv.x);\n"
        + "    vec4 botC = mix(uColorBL, uColorBR, uv.x);\n"
        + "    vec4 col = mix(topC, botC, uv.y);\n"
        + "    gl_FragColor = vec4(col.rgb, col.a * aa);\n"
        + "}\n";

    private static final String ROUNDED_OUTLINE_FRAG =
        "#version 120\n"
        + "uniform vec2 uSize;\n"
        + "uniform float uRadius;\n"
        + "uniform float uThickness;\n"
        + "uniform vec4 uColor;\n"
        + "void main() {\n"
        + "    vec2 uv = gl_TexCoord[0].st;\n"
        + "    vec2 pos = uv * uSize;\n"
        + "    vec2 halfSize = uSize * 0.5;\n"
        + "    float r = min(uRadius, min(halfSize.x, halfSize.y));\n"
        + "    vec2 q = abs(pos - halfSize) - (halfSize - vec2(r));\n"
        + "    float dist = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;\n"
        + "    float outer = 1.0 - smoothstep(-0.6, 0.6, dist);\n"
        + "    float inner = smoothstep(-uThickness - 0.6, -uThickness + 0.6, dist);\n"
        + "    float mask = outer * inner;\n"
        + "    gl_FragColor = vec4(uColor.rgb, uColor.a * mask);\n"
        + "}\n";

    private static final String SOFT_GLOW_FRAG =
        "#version 120\n"
        + "uniform vec2 uSize;\n"
        + "uniform vec2 uInnerSize;\n"
        + "uniform float uRadius;\n"
        + "uniform float uSpread;\n"
        + "uniform vec4 uColor;\n"
        + "void main() {\n"
        + "    vec2 pos = gl_TexCoord[0].st * uSize;\n"
        + "    vec2 center = uSize * 0.5;\n"
        + "    vec2 halfInner = uInnerSize * 0.5;\n"
        + "    float r = min(uRadius, min(halfInner.x, halfInner.y));\n"
        + "    vec2 q = abs(pos - center) - (halfInner - vec2(r));\n"
        + "    float dist = length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;\n"
        + "    float falloff = 1.0 - smoothstep(0.0, max(1.0, uSpread), max(0.0, dist));\n"
        + "    float alpha = falloff * falloff;\n"
        + "    gl_FragColor = vec4(uColor.rgb, uColor.a * alpha);\n"
        + "}\n";

    private SmoothShapeRenderer() {
    }

    public static void ensureInitialized() {
        if (initialized) {
            return;
        }
        initialized = true;
        try {
            if (!GLContext.getCapabilities().OpenGL20) {
                shadersAvailable = false;
                return;
            }
            roundedRectProgram = compileProgram(VERT_SRC, ROUNDED_RECT_FRAG);
            roundedOutlineProgram = compileProgram(VERT_SRC, ROUNDED_OUTLINE_FRAG);
            softGlowProgram = compileProgram(VERT_SRC, SOFT_GLOW_FRAG);
            shadersAvailable = roundedRectProgram != 0 && roundedOutlineProgram != 0 && softGlowProgram != 0;
        } catch (Throwable ignored) {
            shadersAvailable = false;
        }
    }

    private static int compileProgram(String vert, String frag) {
        int vs = GL20.glCreateShader(GL20.GL_VERTEX_SHADER);
        GL20.glShaderSource(vs, vert);
        GL20.glCompileShader(vs);
        if (GL20.glGetShaderi(vs, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            GL20.glDeleteShader(vs);
            return 0;
        }
        int fs = GL20.glCreateShader(GL20.GL_FRAGMENT_SHADER);
        GL20.glShaderSource(fs, frag);
        GL20.glCompileShader(fs);
        if (GL20.glGetShaderi(fs, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            GL20.glDeleteShader(vs);
            GL20.glDeleteShader(fs);
            return 0;
        }
        int prog = GL20.glCreateProgram();
        GL20.glAttachShader(prog, vs);
        GL20.glAttachShader(prog, fs);
        GL20.glLinkProgram(prog);
        GL20.glDeleteShader(vs);
        GL20.glDeleteShader(fs);
        if (GL20.glGetProgrami(prog, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
            GL20.glDeleteProgram(prog);
            return 0;
        }
        return prog;
    }

    public static void fillSolid(float x, float y, float w, float h, int argb) {
        if (w <= 0.0F || h <= 0.0F || ((argb >>> 24) & 0xFF) == 0) {
            return;
        }
        float a = ((argb >>> 24) & 0xFF) / 255.0F;
        float r = ((argb >>> 16) & 0xFF) / 255.0F;
        float g = ((argb >>> 8) & 0xFF) / 255.0F;
        float b = (argb & 0xFF) / 255.0F;

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.color(r, g, b, a);

        Tessellator tess = Tessellator.getInstance();
        WorldRenderer wr = tess.getWorldRenderer();
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        wr.pos(x, y + h, 0.0).endVertex();
        wr.pos(x + w, y + h, 0.0).endVertex();
        wr.pos(x + w, y, 0.0).endVertex();
        wr.pos(x, y, 0.0).endVertex();
        tess.draw();

        GlStateManager.enableTexture2D();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void fillRoundedRect(float x, float y, float w, float h, float radius, int argb) {
        fillRoundedGradient4(x, y, w, h, radius, argb, argb, argb, argb);
    }

    public static void fillRoundedGradientV(float x, float y, float w, float h, float radius, int topArgb, int bottomArgb) {
        fillRoundedGradient4(x, y, w, h, radius, topArgb, topArgb, bottomArgb, bottomArgb);
    }

    public static void fillRoundedGradientH(float x, float y, float w, float h, float radius, int leftArgb, int rightArgb) {
        fillRoundedGradient4(x, y, w, h, radius, leftArgb, rightArgb, leftArgb, rightArgb);
    }

    public static void fillRoundedGradient4(float x, float y, float w, float h, float radius, int tl, int tr, int bl, int br) {
        if (w <= 0.0F || h <= 0.0F) {
            return;
        }
        if ((((tl >>> 24) | (tr >>> 24) | (bl >>> 24) | (br >>> 24)) & 0xFF) == 0) {
            return;
        }
        ensureInitialized();
        float r = Math.max(0.0F, Math.min(radius, Math.min(w, h) * 0.5F));
        if (r <= 0.25F && tl == tr && bl == br && tl == bl) {
            fillSolid(x, y, w, h, tl);
            return;
        }
        if (shadersAvailable) {
            GlStateManager.enableBlend();
            GlStateManager.disableTexture2D();
            GlStateManager.disableAlpha();
            GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);

            GL20.glUseProgram(roundedRectProgram);
            GL20.glUniform2f(GL20.glGetUniformLocation(roundedRectProgram, "uSize"), w, h);
            GL20.glUniform1f(GL20.glGetUniformLocation(roundedRectProgram, "uRadius"), r);
            setUniformColor(roundedRectProgram, "uColorTL", tl);
            setUniformColor(roundedRectProgram, "uColorTR", tr);
            setUniformColor(roundedRectProgram, "uColorBL", bl);
            setUniformColor(roundedRectProgram, "uColorBR", br);

            drawTexturedQuad(x, y, w, h);

            GL20.glUseProgram(0);
            GlStateManager.enableAlpha();
            GlStateManager.enableTexture2D();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            drawRoundedPolyFallback(x, y, w, h, r, tl);
        }
    }

    public static void drawRoundedBorder(float x, float y, float w, float h, float radius, float thickness, int argb) {
        if (w <= 0.5F || h <= 0.5F || ((argb >>> 24) & 0xFF) == 0) {
            return;
        }
        ensureInitialized();
        float r = Math.max(0.0F, Math.min(radius, Math.min(w, h) * 0.5F));
        if (shadersAvailable) {
            GlStateManager.enableBlend();
            GlStateManager.disableTexture2D();
            GlStateManager.disableAlpha();
            GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);

            GL20.glUseProgram(roundedOutlineProgram);
            GL20.glUniform2f(GL20.glGetUniformLocation(roundedOutlineProgram, "uSize"), w, h);
            GL20.glUniform1f(GL20.glGetUniformLocation(roundedOutlineProgram, "uRadius"), r);
            GL20.glUniform1f(GL20.glGetUniformLocation(roundedOutlineProgram, "uThickness"), Math.max(0.75F, thickness));
            setUniformColor(roundedOutlineProgram, "uColor", argb);

            drawTexturedQuad(x, y, w, h);

            GL20.glUseProgram(0);
            GlStateManager.enableAlpha();
            GlStateManager.enableTexture2D();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            fillSolid(x, y, w, thickness, argb);
            fillSolid(x, y + h - thickness, w, thickness, argb);
            fillSolid(x, y, thickness, h, argb);
            fillSolid(x + w - thickness, y, thickness, h, argb);
        }
    }

    public static void drawSoftGlow(float x, float y, float w, float h, float radius, float spread, int argb) {
        if (w <= 0.0F || h <= 0.0F || spread <= 0.5F || ((argb >>> 24) & 0xFF) == 0) {
            return;
        }
        ensureInitialized();
        if (!shadersAvailable) {
            return;
        }
        float ox = x - spread;
        float oy = y - spread;
        float ow = w + spread * 2.0F;
        float oh = h + spread * 2.0F;

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.disableAlpha();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);

        GL20.glUseProgram(softGlowProgram);
        GL20.glUniform2f(GL20.glGetUniformLocation(softGlowProgram, "uSize"), ow, oh);
        GL20.glUniform2f(GL20.glGetUniformLocation(softGlowProgram, "uInnerSize"), w, h);
        GL20.glUniform1f(GL20.glGetUniformLocation(softGlowProgram, "uRadius"), radius);
        GL20.glUniform1f(GL20.glGetUniformLocation(softGlowProgram, "uSpread"), spread);
        setUniformColor(softGlowProgram, "uColor", argb);

        drawTexturedQuad(ox, oy, ow, oh);

        GL20.glUseProgram(0);
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void fillCircle(float cx, float cy, float radius, int argb) {
        if (radius <= 0.25F) {
            return;
        }
        fillRoundedRect(cx - radius, cy - radius, radius * 2.0F, radius * 2.0F, radius, argb);
    }

    public static void drawCircleOutline(float cx, float cy, float radius, float thickness, int argb) {
        if (radius <= 0.25F) {
            return;
        }
        drawRoundedBorder(cx - radius, cy - radius, radius * 2.0F, radius * 2.0F, radius, thickness, argb);
    }

    public static void drawRainbowBar(float x, float y, float w, float h, float alpha) {
        int segs = 12;
        float segW = w / segs;
        for (int i = 0; i < segs; i++) {
            float h0 = (float) i / segs;
            float h1 = (float) (i + 1) / segs;
            int c0 = GuiRenderUtil.withAlpha(java.awt.Color.HSBtoRGB(h0, 0.85F, 1.0F), alpha);
            int c1 = GuiRenderUtil.withAlpha(java.awt.Color.HSBtoRGB(h1, 0.85F, 1.0F), alpha);
            float r = (i == 0 || i == segs - 1) ? Math.min(2.0F, h * 0.45F) : 0.0F;
            fillRoundedGradientH(x + i * segW, y, segW + 0.6F, h, r, c0, c1);
        }
    }

    public static void enableScissor(int x, int y, int w, int h) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null) {
            return;
        }
        ScaledResolution sr = new ScaledResolution(mc);
        int factor = sr.getScaleFactor();
        int sx = Math.max(0, x * factor);
        int sy = Math.max(0, mc.displayHeight - (y + h) * factor);
        int sw = Math.max(0, w * factor);
        int sh = Math.max(0, h * factor);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(sx, sy, sw, sh);
    }

    public static void disableScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    private static void setUniformColor(int program, String name, int argb) {
        float a = ((argb >>> 24) & 0xFF) / 255.0F;
        float r = ((argb >>> 16) & 0xFF) / 255.0F;
        float g = ((argb >>> 8) & 0xFF) / 255.0F;
        float b = (argb & 0xFF) / 255.0F;
        GL20.glUniform4f(GL20.glGetUniformLocation(program, name), r, g, b, a);
    }

    private static void drawTexturedQuad(float x, float y, float w, float h) {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(0.0F, 0.0F);
        GL11.glVertex2f(x, y);
        GL11.glTexCoord2f(0.0F, 1.0F);
        GL11.glVertex2f(x, y + h);
        GL11.glTexCoord2f(1.0F, 1.0F);
        GL11.glVertex2f(x + w, y + h);
        GL11.glTexCoord2f(1.0F, 0.0F);
        GL11.glVertex2f(x + w, y);
        GL11.glEnd();
    }

    private static void drawRoundedPolyFallback(float x, float y, float w, float h, float r, int argb) {
        float a = ((argb >>> 24) & 0xFF) / 255.0F;
        float cr = ((argb >>> 16) & 0xFF) / 255.0F;
        float cg = ((argb >>> 8) & 0xFF) / 255.0F;
        float cb = (argb & 0xFF) / 255.0F;

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.color(cr, cg, cb, a);

        GL11.glBegin(GL11.GL_POLYGON);
        int segs = 8;
        float[][] corners = new float[][]{
            {x + w - r, y + r, 270.0F},
            {x + w - r, y + h - r, 0.0F},
            {x + r, y + h - r, 90.0F},
            {x + r, y + r, 180.0F}
        };
        for (int c = 0; c < 4; c++) {
            for (int i = 0; i <= segs; i++) {
                double ang = Math.toRadians(corners[c][2] + (90.0 * i / segs));
                GL11.glVertex2d(corners[c][0] + Math.cos(ang) * r, corners[c][1] + Math.sin(ang) * r);
            }
        }
        GL11.glEnd();

        GlStateManager.enableTexture2D();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
