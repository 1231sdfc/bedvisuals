package dev.bedvisuals.modules.cosmetics;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.ColorSetting;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.Render3DUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;

public class ChinaHatModule extends Module {
    public static ChinaHatModule INSTANCE;

    public final ColorSetting color = this.addSetting(new ColorSetting("Color", "China Hat color", 0xFFFF3B5C, true));
    public final NumberSetting radius = this.addSetting(new NumberSetting("Size", "Hat brim radius", 0.62, 0.35, 0.95, 0.02));
    public final NumberSetting opacity = this.addSetting(new NumberSetting("Opacity", "Translucent hat opacity", 58.0, 20.0, 95.0, 2.0, "%"));

    public ChinaHatModule() {
        super("China Hat", "Stylized glowing translucent cone hat in 3rd-person", Category.COSMETICS, false);
        INSTANCE = this;
    }

    public static void renderWorld(float partialTicks) {
        if (INSTANCE == null || !INSTANCE.isEnabled()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null || mc.gameSettings.thirdPersonView == 0) {
            return;
        }
        EntityPlayer p = mc.thePlayer;
        double[] pos = Render3DUtil.getInterpolatedPos(p, partialTicks);
        double x = pos[0] - Render3DUtil.getRenderPosX();
        double y = pos[1] - Render3DUtil.getRenderPosY() + (p.isSneaking() ? p.height - 0.14 : p.height) + 0.03;
        double z = pos[2] - Render3DUtil.getRenderPosZ();
        double r = INSTANCE.radius.getDouble();
        double tipH = r * 0.48;
        float alpha = INSTANCE.opacity.getFloat() / 100.0F;
        int colA = INSTANCE.color.getColor();
        int colB = ThemeManager.INSTANCE.getSecondaryAccentColor();

        Render3DUtil.begin3D(true);
        GL11.glShadeModel(GL11.GL_SMOOTH);
        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        Render3DUtil.glColor(GuiRenderUtil.withAlpha(0xFFFFFF, Math.min(0.9F, alpha + 0.2F)));
        GL11.glVertex3d(x, y + tipH, z);
        int segs = 40;
        for (int i = 0; i <= segs; i++) {
            double ang = (Math.PI * 2.0 * i) / segs;
            float mix = 0.5F + 0.5F * (float) Math.sin(ang);
            int c = GuiRenderUtil.lerpColor(colA, colB, mix);
            Render3DUtil.glColor(GuiRenderUtil.withAlpha(c, alpha));
            GL11.glVertex3d(x + Math.cos(ang) * r, y, z + Math.sin(ang) * r);
        }
        GL11.glEnd();
        Render3DUtil.drawHorizontalRing(x, y, z, r, 1.4F, GuiRenderUtil.withAlpha(colA, 0.9F), segs);
        GL11.glShadeModel(GL11.GL_FLAT);
        Render3DUtil.end3D();
    }
}
