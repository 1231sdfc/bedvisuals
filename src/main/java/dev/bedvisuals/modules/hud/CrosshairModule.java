package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.ColorSetting;
import dev.bedvisuals.core.ModeSetting;
import dev.bedvisuals.core.NumberSetting;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.SmoothShapeRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

public class CrosshairModule extends HudModule {
    public static CrosshairModule INSTANCE;

    public final ModeSetting style = this.addSetting(new ModeSetting("Style", "Crosshair shape", "Cross", "Cross", "Dot", "Circle", "Plus"));
    public final ColorSetting color = this.addSetting(new ColorSetting("Color", "Crosshair color", 0xFFFFFFFF, false));
    public final NumberSetting length = this.addSetting(new NumberSetting("Size", "Arm length / radius", 5.0, 2.0, 12.0, 0.5, "px"));
    public final NumberSetting thickness = this.addSetting(new NumberSetting("Outline Width", "Line thickness", 1.5, 1.0, 3.5, 0.25, "px"));
    public final NumberSetting gap = this.addSetting(new NumberSetting("Gap", "Center gap in pixels", 2.5, 0.0, 8.0, 0.5, "px"));
    public final BooleanSetting centerDot = this.addSetting(new BooleanSetting("Center Dot", "Show a tiny center dot", true));
    public final BooleanSetting outline = this.addSetting(new BooleanSetting("Outline", "Crisp black outline for bright skies", true));
    public final BooleanSetting dynamic = this.addSetting(new BooleanSetting("Dynamic", "Expand slightly while swinging or sprinting", true));

    private float smoothSpread = 0.0F;
    private final long[] lastNanos = new long[1];

    public CrosshairModule() {
        super("Crosshair", "Crisp custom PvP crosshair with dynamic spread & outline", false, 0.0F, 0.0F, 24.0F, 24.0F);
        INSTANCE = this;
    }

    @Override
    public boolean isDraggable() {
        return false;
    }

    public static boolean shouldHideVanillaCrosshair() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || (mc.currentScreen != null && !previewMode) || mc.gameSettings.thirdPersonView != 0) {
            return;
        }
        ScaledResolution sr = new ScaledResolution(mc);
        float cx = sr.getScaledWidth() * 0.5F;
        float cy = sr.getScaledHeight() * 0.5F;

        float dt = frameDt(this.lastNanos);
        float targetSpread = 0.0F;
        if (this.dynamic.isEnabled() && mc.thePlayer != null) {
            if (mc.thePlayer.isSwingInProgress) targetSpread += 2.2F;
            if (mc.thePlayer.isSprinting()) targetSpread += 0.9F;
        }
        this.smoothSpread += (targetSpread - this.smoothSpread) * Math.min(1.0F, dt * 18.0F);

        int col = this.color.getColor();
        float len = this.length.getFloat();
        float th = this.thickness.getFloat();
        float g = this.gap.getFloat() + this.smoothSpread;
        boolean ol = this.outline.isEnabled();
        String s = this.style.getValue();

        if ("Dot".equalsIgnoreCase(s)) {
            if (ol) GuiRenderUtil.fillCircle(cx, cy, th + 1.0F, 0xCC000000);
            GuiRenderUtil.fillCircle(cx, cy, th, col);
            return;
        }
        if ("Circle".equalsIgnoreCase(s)) {
            if (ol) GuiRenderUtil.drawCircleOutline(cx, cy, len + this.smoothSpread * 0.6F, th + 1.4F, 0xBB000000);
            GuiRenderUtil.drawCircleOutline(cx, cy, len + this.smoothSpread * 0.6F, th, col);
            if (this.centerDot.isEnabled()) {
                GuiRenderUtil.fillCircle(cx, cy, 1.1F, col);
            }
            return;
        }

        float effGap = "Plus".equalsIgnoreCase(s) ? 0.0F : g;
        float halfTh = th * 0.5F;

        // Top, Bottom, Left, Right arms
        drawBar(cx - halfTh, cy - effGap - len, th, len, col, ol);
        drawBar(cx - halfTh, cy + effGap, th, len, col, ol);
        drawBar(cx - effGap - len, cy - halfTh, len, th, col, ol);
        drawBar(cx + effGap, cy - halfTh, len, th, col, ol);

        if (this.centerDot.isEnabled() && effGap > 0.5F) {
            drawBar(cx - halfTh, cy - halfTh, th, th, col, ol);
        }
    }

    private static void drawBar(float x, float y, float w, float h, int col, boolean outline) {
        if (outline) {
            SmoothShapeRenderer.fillSolid(x - 0.8F, y - 0.8F, w + 1.6F, h + 1.6F, 0xC0000000);
        }
        SmoothShapeRenderer.fillSolid(x, y, w, h, col);
    }
}
