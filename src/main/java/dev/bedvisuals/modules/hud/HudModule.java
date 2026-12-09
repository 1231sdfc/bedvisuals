package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.ConfigManager;
import dev.bedvisuals.core.HudConfigAware;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;

public abstract class HudModule extends Module implements HudConfigAware {
    public static final float MIN_SCALE = 0.5F;
    public static final float MAX_SCALE = 2.2F;

    protected float x;
    protected float y;
    protected float width;
    protected float height;
    protected float scale = 1.0F;
    private final float defaultX;
    private final float defaultY;
    protected final NumberSetting scaleSetting;

    private boolean anchoredRight = false;
    private float rightMargin = 4.0F;
    private boolean anchoredBottom = false;
    private float bottomMargin = 4.0F;
    private int lastScreenW = 0;
    private int lastScreenH = 0;

    protected HudModule(String name, String description, boolean defaultEnabled, float defaultX, float defaultY, float width, float height) {
        super(name, description, Category.HUD, defaultEnabled);
        this.x = defaultX;
        this.y = defaultY;
        this.defaultX = defaultX;
        this.defaultY = defaultY;
        this.width = width;
        this.height = height;
        this.scaleSetting = this.addSetting(new NumberSetting("Scale", "HUD element scale multiplier", 1.0, MIN_SCALE, MAX_SCALE, 0.05, "x"));
        this.scaleSetting.onChange(new Consumer<Double>() {
            @Override
            public void accept(Double val) {
                if (val != null) {
                    scale = val.floatValue();
                }
            }
        });
    }

    public abstract void renderHud(float partialTicks, boolean previewMode);

    public void renderPositioned(float partialTicks, boolean previewMode) {
        if (!this.isEnabled()) {
            return;
        }
        if (!this.isDraggable()) {
            this.renderHud(partialTicks, previewMode);
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(this.x, this.y, 0.0F);
        GlStateManager.scale(this.scale, this.scale, 1.0F);
        this.renderHud(partialTicks, previewMode);
        GlStateManager.popMatrix();
    }

    public boolean isDraggable() {
        return true;
    }

    @Override
    public float getHudX() {
        return this.x;
    }

    @Override
    public void setHudX(float x) {
        this.x = Math.max(0.0F, x);
        if (this.lastScreenW > 0) {
            float distRight = this.lastScreenW - (this.x + this.getScaledWidth());
            this.anchoredRight = distRight <= 18.0F && this.x > this.lastScreenW * 0.5F;
            this.rightMargin = Math.max(0.0F, distRight);
        }
    }

    @Override
    public float getHudY() {
        return this.y;
    }

    @Override
    public void setHudY(float y) {
        this.y = Math.max(0.0F, y);
        if (this.lastScreenH > 0) {
            float distBottom = this.lastScreenH - (this.y + this.getScaledHeight());
            this.anchoredBottom = distBottom <= 18.0F && this.y > this.lastScreenH * 0.5F;
            this.bottomMargin = Math.max(0.0F, distBottom);
        }
    }

    @Override
    public float getHudScale() {
        return this.scale;
    }

    @Override
    public void setHudScale(float scale) {
        float clamped = Math.max(MIN_SCALE, Math.min(MAX_SCALE, Math.round(scale * 20.0F) / 20.0F));
        this.scale = clamped;
        if (Math.abs(this.scaleSetting.getFloat() - clamped) > 0.001F) {
            this.scaleSetting.setValue((double) clamped);
        }
    }

    public float getWidth() { return this.width; }
    public float getHeight() { return this.height; }
    public float getScaledWidth() { return this.width * this.scale; }
    public float getScaledHeight() { return this.height * this.scale; }
    public boolean isAnchoredRight() { return this.anchoredRight; }
    public float getRightMargin() { return this.rightMargin; }
    public boolean isAnchoredBottom() { return this.anchoredBottom; }
    public float getBottomMargin() { return this.bottomMargin; }

    public void restoreAnchors(boolean ar, float rm, boolean ab, float bm) {
        this.anchoredRight = ar;
        this.rightMargin = Math.max(0.0F, rm);
        this.anchoredBottom = ab;
        this.bottomMargin = Math.max(0.0F, bm);
    }

    public void resetPosition() {
        this.x = this.defaultX;
        this.y = this.defaultY;
        this.anchoredRight = this.defaultX >= 800.0F;
        this.rightMargin = 8.0F;
        this.anchoredBottom = this.defaultY >= 420.0F;
        this.bottomMargin = 8.0F;
        this.setHudScale(1.0F);
        ConfigManager.INSTANCE.markDirty();
    }

    public void clampToScreen(int screenW, int screenH) {
        if (!this.isDraggable() || screenW <= 0 || screenH <= 0) {
            return;
        }
        if (this.lastScreenW == 0 && this.lastScreenH == 0) {
            if (this.defaultX >= 800.0F) {
                this.anchoredRight = true;
                this.rightMargin = 8.0F;
                this.x = Math.max(0.0F, screenW - this.getScaledWidth() - this.rightMargin);
            }
            if (this.defaultY >= 420.0F) {
                this.anchoredBottom = true;
                this.bottomMargin = 8.0F;
                this.y = Math.max(0.0F, screenH - this.getScaledHeight() - this.bottomMargin);
            }
        } else if (screenW != this.lastScreenW || screenH != this.lastScreenH) {
            if (this.anchoredRight) {
                this.x = Math.max(0.0F, screenW - this.getScaledWidth() - this.rightMargin);
            }
            if (this.anchoredBottom) {
                this.y = Math.max(0.0F, screenH - this.getScaledHeight() - this.bottomMargin);
            }
        }
        this.lastScreenW = screenW;
        this.lastScreenH = screenH;
        float maxX = Math.max(0.0F, screenW - this.getScaledWidth());
        float maxY = Math.max(0.0F, screenH - this.getScaledHeight());
        this.x = Math.max(0.0F, Math.min(maxX, this.x));
        this.y = Math.max(0.0F, Math.min(maxY, this.y));
    }

    protected static float frameDt(long[] holder) {
        long now = System.nanoTime();
        long prev = holder[0];
        holder[0] = now;
        return prev == 0L ? 0.016F : Math.min(0.05F, Math.max(0.001F, (now - prev) / 1.0E9F));
    }

    protected static int getLocalPing(Minecraft mc) {
        if (mc == null || mc.thePlayer == null || mc.getNetHandler() == null) {
            return 0;
        }
        try {
            net.minecraft.client.network.NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
            return info != null ? Math.max(0, info.getResponseTime()) : 0;
        } catch (Throwable ignored) {
            return 0;
        }
    }
}
