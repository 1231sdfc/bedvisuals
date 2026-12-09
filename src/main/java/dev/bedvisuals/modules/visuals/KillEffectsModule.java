package dev.bedvisuals.modules.visuals;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.ColorSetting;
import dev.bedvisuals.core.ModeSetting;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.Render3DUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import org.lwjgl.opengl.GL11;

/**
 * Pure client-side visual hype burst on Kill / Final Kill / Bed Break.
 */
public class KillEffectsModule extends Module {
    public static KillEffectsModule INSTANCE;
    private static final Random RNG = new Random();
    private static final List<BurstParticle> PARTICLES = new ArrayList<BurstParticle>();
    private static final List<ShockRing> RINGS = new ArrayList<ShockRing>();

    public final ModeSetting style = this.addSetting(
        new ModeSetting("Style", "Visual effect on kills & bed breaks", "Crimson Burst",
            "Crimson Burst", "Lightning", "Frost Shatter", "Confetti", "Soul Rise")
    );
    public final ColorSetting color = this.addSetting(
        new ColorSetting("Color", "Primary burst color", 0xFFFF3B5C, true)
    );

    public KillEffectsModule() {
        super("Kill Effects", "Client-side visual effects on kills, final kills & bed breaks", Category.VISUALS, true);
        INSTANCE = this;
    }

    public static void triggerKillEffect(Entity target) {
        if (INSTANCE == null || !INSTANCE.isEnabled()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null) {
            return;
        }
        Entity anchor = target != null ? target : mc.thePlayer;
        if (anchor == null) {
            return;
        }
        spawnEffectAt(anchor.posX, anchor.posY + 0.9, anchor.posZ, false);
    }

    public static void triggerBedBreakEffect(Entity player) {
        if (INSTANCE == null || !INSTANCE.isEnabled() || player == null) {
            return;
        }
        spawnEffectAt(player.posX, player.posY + 0.5, player.posZ, true);
    }

    private static void spawnEffectAt(double x, double y, double z, boolean big) {
        Minecraft mc = Minecraft.getMinecraft();
        String s = INSTANCE.style.getValue();
        int baseCol = INSTANCE.color.getColor();

        if ("Lightning".equalsIgnoreCase(s) && mc != null && mc.theWorld != null) {
            EntityLightningBolt bolt = new EntityLightningBolt(mc.theWorld, x, y - 0.5, z);
            mc.theWorld.addWeatherEffect(bolt);
        }

        synchronized (RINGS) {
            RINGS.add(new ShockRing(x, y - 0.5, z, big ? 3.2F : 2.1F, baseCol));
        }

        int count = big ? 36 : 22;
        synchronized (PARTICLES) {
            for (int i = 0; i < count; i++) {
                double ang = RNG.nextDouble() * Math.PI * 2.0;
                double spd = 0.06 + RNG.nextDouble() * (big ? 0.18 : 0.12);
                double vx = Math.cos(ang) * spd;
                double vz = Math.sin(ang) * spd;
                double vy = "Soul Rise".equalsIgnoreCase(s) ? (0.06 + RNG.nextDouble() * 0.08) : (0.08 + RNG.nextDouble() * 0.16);
                int col = baseCol;
                if ("Frost Shatter".equalsIgnoreCase(s)) {
                    col = RNG.nextBoolean() ? 0xFF6EF4FF : 0xFFD9F9FF;
                } else if ("Confetti".equalsIgnoreCase(s)) {
                    int[] conf = new int[]{0xFFFF3B5C, 0xFFFFC83D, 0xFF2EE68B, 0xFF45D0FF, 0xFFA65EFF};
                    col = conf[RNG.nextInt(conf.length)];
                } else if ("Soul Rise".equalsIgnoreCase(s)) {
                    col = 0xFF9DF7FF;
                }
                PARTICLES.add(new BurstParticle(x, y, z, vx, vy, vz, col, "Soul Rise".equalsIgnoreCase(s) ? -0.001 : 0.007));
            }
        }
    }

    @Override
    public void onTick(Minecraft mc) {
        synchronized (PARTICLES) {
            Iterator<BurstParticle> it = PARTICLES.iterator();
            while (it.hasNext()) {
                BurstParticle p = it.next();
                p.x += p.vx;
                p.y += p.vy;
                p.z += p.vz;
                p.vy -= p.gravity;
                p.vx *= 0.96;
                p.vz *= 0.96;
                p.age++;
                if (p.age > p.maxAge) {
                    it.remove();
                }
            }
        }
        synchronized (RINGS) {
            Iterator<ShockRing> it = RINGS.iterator();
            while (it.hasNext()) {
                ShockRing r = it.next();
                r.age++;
                if (r.age > r.maxAge) {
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
        synchronized (RINGS) {
            for (ShockRing r : RINGS) {
                float p = Math.min(1.0F, (r.age + partialTicks) / (float) r.maxAge);
                float alpha = (1.0F - p) * 0.85F;
                float radius = 0.2F + r.maxRadius * (1.0F - (1.0F - p) * (1.0F - p));
                Render3DUtil.drawHorizontalRing(r.x - rx, r.y - ry, r.z - rz, radius, 2.4F, GuiRenderUtil.withAlpha(r.color, alpha), 40);
            }
        }
        GL11.glPointSize(6.5F);
        GL11.glBegin(GL11.GL_POINTS);
        synchronized (PARTICLES) {
            for (BurstParticle p : PARTICLES) {
                float life = 1.0F - Math.min(1.0F, (p.age + partialTicks) / (float) p.maxAge);
                int col = GuiRenderUtil.withAlpha(p.color, life * 0.95F);
                Render3DUtil.glColor(col);
                GL11.glVertex3d(p.x - rx, p.y - ry, p.z - rz);
            }
        }
        GL11.glEnd();
        Render3DUtil.end3D();
    }

    private static final class BurstParticle {
        double x, y, z, vx, vy, vz, gravity;
        int color, age, maxAge = 28;

        BurstParticle(double x, double y, double z, double vx, double vy, double vz, int color, double gravity) {
            this.x = x; this.y = y; this.z = z;
            this.vx = vx; this.vy = vy; this.vz = vz;
            this.color = color; this.gravity = gravity;
        }
    }

    private static final class ShockRing {
        double x, y, z;
        float maxRadius;
        int color, age, maxAge = 18;

        ShockRing(double x, double y, double z, float maxRadius, int color) {
            this.x = x; this.y = y; this.z = z;
            this.maxRadius = maxRadius; this.color = color;
        }
    }
}
