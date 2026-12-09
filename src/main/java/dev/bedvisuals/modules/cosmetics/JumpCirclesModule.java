package dev.bedvisuals.modules.cosmetics;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.ColorSetting;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.Render3DUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;

public class JumpCirclesModule extends Module {
    public static JumpCirclesModule INSTANCE;
    private static final List<Circle> CIRCLES = new ArrayList<Circle>();
    private boolean wasOnGround = true;

    public final ColorSetting color = this.addSetting(new ColorSetting("Color", "Jump circle color", 0xFFFF3B5C, true));
    public final NumberSetting radius = this.addSetting(new NumberSetting("Size", "Max expanding radius", 1.15, 0.5, 2.2, 0.05));

    public JumpCirclesModule() {
        super("Jump Circles", "Soft glowing expanding rings beneath your feet when jumping", Category.COSMETICS, true);
        INSTANCE = this;
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc == null || mc.thePlayer == null) {
            return;
        }
        boolean onGround = mc.thePlayer.onGround;
        if (this.wasOnGround && !onGround && mc.thePlayer.motionY > 0.1) {
            synchronized (CIRCLES) {
                CIRCLES.add(new Circle(mc.thePlayer.posX, mc.thePlayer.posY + 0.02, mc.thePlayer.posZ, System.currentTimeMillis(), this.color.getColor()));
            }
        }
        this.wasOnGround = onGround;

        long now = System.currentTimeMillis();
        synchronized (CIRCLES) {
            Iterator<Circle> it = CIRCLES.iterator();
            while (it.hasNext()) {
                if (now - it.next().bornMs > 750L) {
                    it.remove();
                }
            }
        }
    }

    public static void renderWorld(float partialTicks) {
        if (INSTANCE == null || !INSTANCE.isEnabled()) {
            return;
        }
        long now = System.currentTimeMillis();
        double rx = Render3DUtil.getRenderPosX();
        double ry = Render3DUtil.getRenderPosY();
        double rz = Render3DUtil.getRenderPosZ();
        double maxR = INSTANCE.radius.getDouble();

        Render3DUtil.begin3D(true);
        synchronized (CIRCLES) {
            for (Circle c : CIRCLES) {
                float p = Math.min(1.0F, (now - c.bornMs) / 750.0F);
                float ease = 1.0F - (1.0F - p) * (1.0F - p);
                double rad = 0.12 + maxR * ease;
                float alpha = (1.0F - p) * 0.85F;
                Render3DUtil.drawHorizontalRing(c.x - rx, c.y - ry, c.z - rz, rad, 2.4F, GuiRenderUtil.withAlpha(c.color, alpha), 44);
                Render3DUtil.drawHorizontalRing(c.x - rx, c.y - ry, c.z - rz, rad * 0.88, 1.2F, GuiRenderUtil.withAlpha(0xFFFFFF, alpha * 0.5F), 44);
            }
        }
        Render3DUtil.end3D();
    }

    private static final class Circle {
        final double x, y, z;
        final long bornMs;
        final int color;

        Circle(double x, double y, double z, long bornMs, int color) {
            this.x = x; this.y = y; this.z = z; this.bornMs = bornMs; this.color = color;
        }
    }
}
