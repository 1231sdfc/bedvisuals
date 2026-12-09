package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.HudStyleRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MathHelper;

public class CoordsHudModule extends HudModule {
    public static CoordsHudModule INSTANCE;
    private static final String[] DIRS = new String[]{"S", "SW", "W", "NW", "N", "NE", "E", "SE"};

    public CoordsHudModule() {
        super("Coords & Direction", "Clean XYZ position & compass facing badge", false, 8.0F, 398.0F, 128.0F, 20.0F);
        INSTANCE = this;
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
        Minecraft mc = Minecraft.getMinecraft();
        int x = 0, y = 64, z = 0;
        String dir = "N";
        if (!previewMode && mc != null && mc.thePlayer != null) {
            x = MathHelper.floor_double(mc.thePlayer.posX);
            y = MathHelper.floor_double(mc.thePlayer.posY);
            z = MathHelper.floor_double(mc.thePlayer.posZ);
            int idx = MathHelper.floor_double((mc.thePlayer.rotationYaw * 8.0F / 360.0F) + 0.5D) & 7;
            dir = DIRS[idx];
        }
        String text = x + " " + y + " " + z + "  [" + dir + "]";
        float tw = GuiRenderUtil.getScaledTextWidth(text, 0.80F);
        this.width = Math.max(96.0F, tw + 16.0F);
        this.height = 19.0F;
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        HudStyleRenderer.drawPanel(0.0F, 0.0F, this.width, this.height, 6.0F, accent, 1.0F);
        GuiRenderUtil.drawScaledText(text, (this.width - tw) * 0.5F, 5.5F, 0.80F, GuiRenderUtil.TEXT_PRIMARY, false);
    }
}
