package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.CpsTracker;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.HudStyleRenderer;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Mouse;

public class KeystrokesModule extends HudModule {
    public static KeystrokesModule INSTANCE;

    public final BooleanSetting showMouse = this.addSetting(new BooleanSetting("Show Mouse", "Show LMB & RMB tiles", true));
    public final BooleanSetting showCps = this.addSetting(new BooleanSetting("Show CPS", "Display live CPS on mouse tiles", true));
    public final BooleanSetting showSpace = this.addSetting(new BooleanSetting("Show Space", "Show Spacebar jump tile", true));

    private final float[] pressAnims = new float[7]; // W, A, S, D, LMB, RMB, SPACE
    private final long[] lastNanos = new long[1];

    public KeystrokesModule() {
        super("Keystrokes", "Smooth animated WASD, LMB/RMB CPS & Spacebar keystrokes", true, 8.0F, 36.0F, 82.0F, 92.0F);
        INSTANCE = this;
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
        Minecraft mc = Minecraft.getMinecraft();
        float dt = frameDt(this.lastNanos);
        float rate = Math.min(1.0F, dt * 18.0F);
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        boolean[] states = new boolean[7];
        if (mc != null && mc.gameSettings != null && !previewMode) {
            states[0] = mc.gameSettings.keyBindForward.isKeyDown();
            states[1] = mc.gameSettings.keyBindLeft.isKeyDown();
            states[2] = mc.gameSettings.keyBindBack.isKeyDown();
            states[3] = mc.gameSettings.keyBindRight.isKeyDown();
            states[4] = Mouse.isCreated() && Mouse.isButtonDown(0);
            states[5] = Mouse.isCreated() && Mouse.isButtonDown(1);
            states[6] = mc.gameSettings.keyBindJump.isKeyDown();
        } else if (previewMode) {
            states[0] = true;
            states[4] = true;
        }

        for (int i = 0; i < 7; i++) {
            float target = states[i] ? 1.0F : 0.0F;
            this.pressAnims[i] += (target - this.pressAnims[i]) * rate;
        }

        float keyS = 24.0F;
        float gap = 3.0F;
        float totalW = keyS * 3.0F + gap * 2.0F;
        this.width = totalW;

        // W
        drawKey(keyS + gap, 0.0F, keyS, keyS, "W", null, this.pressAnims[0], accent);
        // A S D
        float row2 = keyS + gap;
        drawKey(0.0F, row2, keyS, keyS, "A", null, this.pressAnims[1], accent);
        drawKey(keyS + gap, row2, keyS, keyS, "S", null, this.pressAnims[2], accent);
        drawKey((keyS + gap) * 2.0F, row2, keyS, keyS, "D", null, this.pressAnims[3], accent);

        float curY = row2 + keyS + gap;
        if (this.showMouse.isEnabled()) {
            float mbW = (totalW - gap) * 0.5F;
            float mbH = this.showCps.isEnabled() ? 22.0F : 18.0F;
            String lSub = this.showCps.isEnabled() ? CpsTracker.INSTANCE.getLeftCps() + " CPS" : null;
            String rSub = this.showCps.isEnabled() ? CpsTracker.INSTANCE.getRightCps() + " CPS" : null;
            drawKey(0.0F, curY, mbW, mbH, "LMB", lSub, this.pressAnims[4], accent);
            drawKey(mbW + gap, curY, mbW, mbH, "RMB", rSub, this.pressAnims[5], accent);
            curY += mbH + gap;
        }

        if (this.showSpace.isEnabled()) {
            float spH = 14.0F;
            HudStyleRenderer.drawKeyTile(0.0F, curY, totalW, spH, this.pressAnims[6], accent);
            float barW = totalW * 0.44F;
            int barCol = GuiRenderUtil.lerpColor(0xD8FFFFFF, GuiRenderUtil.getContrastTextColor(accent), this.pressAnims[6]);
            GuiRenderUtil.fillRoundedRect((totalW - barW) * 0.5F, curY + spH * 0.5F - 1.0F, barW, 2.0F, 1.0F, barCol);
            curY += spH;
        } else {
            curY -= gap;
        }
        this.height = curY;
    }

    private void drawKey(float x, float y, float w, float h, String label, String sub, float press, int accent) {
        HudStyleRenderer.drawKeyTile(x, y, w, h, press, accent);
        int col = GuiRenderUtil.lerpColor(GuiRenderUtil.TEXT_PRIMARY, GuiRenderUtil.getContrastTextColor(accent), press);
        if (sub == null) {
            float tw = GuiRenderUtil.getScaledTextWidth(label, 0.90F);
            GuiRenderUtil.drawScaledText(label, x + (w - tw) * 0.5F, y + (h - 8.0F) * 0.5F + 0.5F, 0.90F, col, false);
        } else {
            float tw = GuiRenderUtil.getScaledTextWidth(label, 0.80F);
            float sw = GuiRenderUtil.getScaledTextWidth(sub, 0.64F);
            GuiRenderUtil.drawScaledText(label, x + (w - tw) * 0.5F, y + 3.0F, 0.80F, col, false);
            GuiRenderUtil.drawScaledText(sub, x + (w - sw) * 0.5F, y + h - 8.5F, 0.64F, GuiRenderUtil.withAlpha(col, 0.82F), false);
        }
    }
}
