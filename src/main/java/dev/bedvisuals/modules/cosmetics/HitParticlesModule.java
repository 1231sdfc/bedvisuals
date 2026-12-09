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
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

public class HitParticlesModule extends Module {
    public static HitParticlesModule INSTANCE;
    private static final Random RNG = new Random();
    private static final List<Spark> SPARKS = new ArrayList<Spark>();

    public final ColorSetting color = this.addSetting(new ColorSetting("Color", "Hit spark color", 0xFFFF3B5C, true));
    public final NumberSetting count = this.addSetting(new NumberSetting("Amount", "Sparks per hit", 14.0, 4.0, 32.0, 2.0));

    public HitParticlesModule() {
        super("Hit Particles", "Crisp client-side glowing sparks on every melee hit", Category.COSMETICS, true);
        INSTANCE = this;
    }

    public static void spawnOnHit(EntityLivingBase target) {
        if (INSTANCE == null || !INSTANCE.isEnabled() || target == null) {
            return;
        }
        int col = INSTANCE.color.getColor();
        int n = INSTANCE.count.getInt();
        double cx = target.posX;
        double cy = target.posY + target.height * 0.58;
        double cz = target.posZ;
        synchronized (SPARKS) {
            if (SPARKS.size() > 260) {
                SPARKS.clear();
            }
            for (int i = 0; i < n; i++) {
                double a = RNG.nextDouble() * Math.PI * 2.0;
                double sp = 0.04 + RNG.nextDouble() * 0.09;
                SPARKS.add(new Spark(cx, cy, cz, Math.cos(a) * sp, 0.04 + RNG.nextDouble() * 0.1, Math.sin(a) * sp, col));
            }
        }
    }

    @Override
    public void onTick(Minecraft mc) {
        synchronized (SPARKS) {
            Iterator<Spark> it = SPARKS.iterator();
            while (it.hasNext()) {
                Spark s = it.next();
                s.x += s.vx;
                s.y += s.vy;
                s.z += s.vz;
                s.vy -= 0.008;
                s.vx *= 0.94;
                s.vz *= 0.94;
                s.age++;
                if (s.age > 18) {
                    it.remove();
                }
            }
        }
    }

    public static void renderWorld(float partialTicks) {
        if (INSTANCE == null || !INSTANCE.isEnabled()) {
            return;
        }
        double rx = Render3DUtil.getRenderPosX();
        double ry = Render3DUtil.getRenderPosY();
        double rz = Render3DUtil.getRenderPosZ();

        Render3DUtil.begin3D(true);
        GL11.glPointSize(5.5F);
        GL11.glBegin(GL11.GL_POINTS);
        synchronized (SPARKS) {
            for (Spark s : SPARKS) {
                float life = 1.0F - Math.min(1.0F, (s.age + partialTicks) / 18.0F);
                Render3DUtil.glColor(GuiRenderUtil.withAlpha(s.color, life * 0.95F));
                GL11.glVertex3d(s.x - rx, s.y - ry, s.z - rz);
            }
        }
        GL11.glEnd();
        Render3DUtil.end3D();
    }

    private static final class Spark {
        double x, y, z, vx, vy, vz;
        int color, age;

        Spark(double x, double y, double z, double vx, double vy, double vz, int color) {
            this.x = x; this.y = y; this.z = z;
            this.vx = vx; this.vy = vy; this.vz = vz;
            this.color = color;
        }
    }
}
