package dev.bedvisuals.modules.cosmetics;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.ColorSetting;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.Render3DUtil;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

public class TrailsModule extends Module {
    public static TrailsModule INSTANCE;
    private static final Deque<TrailPoint> POINTS = new ArrayDeque<TrailPoint>();

    public final ColorSetting color = this.addSetting(new ColorSetting("Color", "Trail ribbon color", 0xFFFF3B5C, true));
    public final NumberSetting length = this.addSetting(new NumberSetting("Length", "Trail duration in ms", 650.0, 200.0, 1500.0, 50.0, "ms"));

    public TrailsModule() {
        super("Trails", "Smooth glowing ribbon trail behind you in 3rd-person", Category.COSMETICS, false);
        INSTANCE = this;
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc == null || mc.thePlayer == null) {
            POINTS.clear();
            return;
        }
        long now = System.currentTimeMillis();
        long maxAge = this.length.getInt();
        synchronized (POINTS) {
            if (mc.thePlayer.motionX * mc.thePlayer.motionX + mc.thePlayer.motionZ * mc.thePlayer.motionZ > 0.0004 || !mc.thePlayer.onGround) {
                POINTS.addLast(new TrailPoint(mc.thePlayer.posX, mc.thePlayer.posY + 0.15, mc.thePlayer.posZ, now));
            }
            while (!POINTS.isEmpty() && now - POINTS.peekFirst().timeMs > maxAge) {
                POINTS.removeFirst();
            }
        }
    }

    public static void renderWorld(float partialTicks) {
        if (INSTANCE == null || !INSTANCE.isEnabled()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.gameSettings.thirdPersonView == 0) {
            return;
        }
        long now = System.currentTimeMillis();
        long maxAge = INSTANCE.length.getInt();
        int col = INSTANCE.color.getColor();
        double rx = Render3DUtil.getRenderPosX();
        double ry = Render3DUtil.getRenderPosY();
        double rz = Render3DUtil.getRenderPosZ();

        Render3DUtil.begin3D(true);
        GL11.glBegin(GL11.GL_QUAD_STRIP);
        synchronized (POINTS) {
            for (TrailPoint pt : POINTS) {
                float life = 1.0F - Math.min(1.0F, (now - pt.timeMs) / (float) Math.max(100L, maxAge));
                Render3DUtil.glColor(GuiRenderUtil.withAlpha(col, life * 0.55F));
                GL11.glVertex3d(pt.x - rx, pt.y - ry, pt.z - rz);
                Render3DUtil.glColor(GuiRenderUtil.withAlpha(col, 0.0F));
                GL11.glVertex3d(pt.x - rx, pt.y - ry + 0.45, pt.z - rz);
            }
        }
        GL11.glEnd();
        Render3DUtil.end3D();
    }

    private static final class TrailPoint {
        final double x, y, z;
        final long timeMs;

        TrailPoint(double x, double y, double z, long timeMs) {
            this.x = x; this.y = y; this.z = z; this.timeMs = timeMs;
        }
    }
}
