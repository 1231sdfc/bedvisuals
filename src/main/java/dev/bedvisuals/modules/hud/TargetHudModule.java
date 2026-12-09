package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.CombatTracker;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.HudStyleRenderer;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

/**
 * Strictly legit Target HUD: displays only the entity you are directly striking or aiming at.
 */
public class TargetHudModule extends HudModule {
    public static TargetHudModule INSTANCE;

    private float animAlpha = 0.0F;
    private float smoothHp = 20.0F;
    private EntityLivingBase cachedTarget = null;
    private final long[] lastNanos = new long[1];

    public TargetHudModule() {
        super("Target HUD", "Sleek glass target card for your active melee opponent", true, 320.0F, 260.0F, 146.0F, 42.0F);
        INSTANCE = this;
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
        Minecraft mc = Minecraft.getMinecraft();
        float dt = frameDt(this.lastNanos);
        EntityLivingBase target = previewMode ? (mc != null ? mc.thePlayer : null) : CombatTracker.INSTANCE.getActiveTarget();

        if (target != null) {
            this.cachedTarget = target;
        }
        float desiredAlpha = target != null ? 1.0F : 0.0F;
        this.animAlpha += (desiredAlpha - this.animAlpha) * Math.min(1.0F, dt * 14.0F);
        if (this.animAlpha <= 0.02F || this.cachedTarget == null) {
            return;
        }

        EntityLivingBase t = this.cachedTarget;
        float maxHp = Math.max(1.0F, t.getMaxHealth());
        float hp = Math.max(0.0F, Math.min(maxHp, t.getHealth()));
        this.smoothHp += (hp - this.smoothHp) * Math.min(1.0F, dt * 14.0F);
        float hpPct = Math.max(0.0F, Math.min(1.0F, this.smoothHp / maxHp));

        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();
        int sec = ThemeManager.INSTANCE.getSecondaryAccentColor();
        this.width = 148.0F;
        this.height = 42.0F;

        HudStyleRenderer.drawPanel(0.0F, 0.0F, this.width, this.height, 8.0F, accent, this.animAlpha);

        // Player face avatar (28x28)
        float faceX = 7.0F;
        float faceY = 7.0F;
        float faceS = 28.0F;
        GuiRenderUtil.fillRoundedRect(faceX - 1.0F, faceY - 1.0F, faceS + 2.0F, faceS + 2.0F, 5.0F,
            GuiRenderUtil.withAlpha(accent, 0.45F * this.animAlpha));
        if (t instanceof AbstractClientPlayer && mc != null) {
            ResourceLocation skin = ((AbstractClientPlayer) t).getLocationSkin();
            if (skin != null) {
                mc.getTextureManager().bindTexture(skin);
                float hurtTint = t.hurtTime > 0 ? Math.min(1.0F, t.hurtTime / 10.0F) : 0.0F;
                GlStateManager.enableBlend();
                GlStateManager.color(1.0F, 1.0F - hurtTint * 0.45F, 1.0F - hurtTint * 0.45F, this.animAlpha);
                Gui.drawScaledCustomSizeModalRect((int) faceX, (int) faceY, 8.0F, 8.0F, 8, 8, (int) faceS, (int) faceS, 64.0F, 64.0F);
                Gui.drawScaledCustomSizeModalRect((int) faceX, (int) faceY, 40.0F, 8.0F, 8, 8, (int) faceS, (int) faceS, 64.0F, 64.0F);
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            }
        } else {
            GuiRenderUtil.fillRoundedRect(faceX, faceY, faceS, faceS, 4.0F, GuiRenderUtil.withAlpha(0x282032, this.animAlpha));
            GuiRenderUtil.drawScaledText("?", faceX + 10.5F, faceY + 9.0F, 1.1F, GuiRenderUtil.withAlpha(accent, this.animAlpha), false);
        }

        float infoX = faceX + faceS + 8.0F;
        float barW = this.width - infoX - 8.0F;
        String name = t.getName();
        if (name.length() > 14) {
            name = name.substring(0, 13) + "...";
        }
        GuiRenderUtil.drawScaledText(name, infoX, 8.0F, 0.88F, GuiRenderUtil.withAlpha(GuiRenderUtil.TEXT_PRIMARY, this.animAlpha), false);

        String hpStr = String.format(Locale.ROOT, "%.1f HP", hp);
        GuiRenderUtil.drawScaledText(hpStr, infoX, 19.0F, 0.72F, GuiRenderUtil.withAlpha(GuiRenderUtil.TEXT_SECONDARY, this.animAlpha), false);

        HudStyleRenderer.drawProgressBar(infoX, 30.0F, barW, 5.5F, hpPct,
            GuiRenderUtil.withAlpha(accent, this.animAlpha),
            GuiRenderUtil.withAlpha(sec, this.animAlpha));
    }
}
