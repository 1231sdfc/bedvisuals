package dev.bedvisuals.modules.cosmetics;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.ColorSetting;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.Render3DUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;

public class HaloModule extends Module {
    public static HaloModule INSTANCE;

    public final ColorSetting color = this.addSetting(new ColorSetting("Color", "Halo ring color", 0xFFFF3B5C, true));
    public final NumberSetting radius = this.addSetting(new NumberSetting("Size", "Halo radius", 0.36, 0.2, 0.65, 0.02));
    public final NumberSetting height = this.addSetting(new NumberSetting("Height", "Height offset above head", 0.22, 0.05, 0.5, 0.02));

    public HaloModule() {
        super("Halo", "Glowing floating ring above your head in 3rd-person", Category.COSMETICS, false);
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
        double y = pos[1] - Render3DUtil.getRenderPosY() + p.height + INSTANCE.height.getDouble()
            + Math.sin((System.currentTimeMillis() % 4000L) / 4000.0 * Math.PI * 2.0) * 0.025;
        double z = pos[2] - Render3DUtil.getRenderPosZ();
        int col = INSTANCE.color.getColor();
        double r = INSTANCE.radius.getDouble();

        Render3DUtil.begin3D(true);
        Render3DUtil.drawHorizontalRing(x, y, z, r, 3.2F, GuiRenderUtil.withAlpha(col, 0.35F), 48);
        Render3DUtil.drawHorizontalRing(x, y, z, r, 1.6F, GuiRenderUtil.withAlpha(col, 0.95F), 48);
        Render3DUtil.end3D();
    }
}
