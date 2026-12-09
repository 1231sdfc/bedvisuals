package dev.bedvisuals.core;

import dev.bedvisuals.modules.cosmetics.HitParticlesModule;
import dev.bedvisuals.modules.hud.HitSoundModule;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;

/**
 * Strictly legit client-side melee combat tracker (Lunar/Badlion style):
 * tracks your own last struck target, legitimate reach distance, and hit combo.
 */
public final class CombatTracker {
    public static final CombatTracker INSTANCE = new CombatTracker();

    private EntityLivingBase lastTarget;
    private long lastAttackMs;
    private double lastReachBlocks;
    private int comboCount;
    private long lastComboMs;
    private int lastHurtTime;

    private CombatTracker() {
    }

    public void onPlayerAttack(EntityPlayer attacker, Entity target) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null || attacker != mc.thePlayer || !(target instanceof EntityLivingBase)) {
            return;
        }
        EntityLivingBase living = (EntityLivingBase) target;
        long now = System.currentTimeMillis();

        // Compute exact legit eye-to-hitbox distance
        Vec3 eyes = mc.thePlayer.getPositionEyes(1.0F);
        double clampedX = Math.max(living.getEntityBoundingBox().minX, Math.min(eyes.xCoord, living.getEntityBoundingBox().maxX));
        double clampedY = Math.max(living.getEntityBoundingBox().minY, Math.min(eyes.yCoord, living.getEntityBoundingBox().maxY));
        double clampedZ = Math.max(living.getEntityBoundingBox().minZ, Math.min(eyes.zCoord, living.getEntityBoundingBox().maxZ));
        double dist = eyes.distanceTo(new Vec3(clampedX, clampedY, clampedZ));
        if (dist <= 6.0) {
            this.lastReachBlocks = dist;
        }

        if (this.lastTarget == living && now - this.lastComboMs < 3500L) {
            if (now - this.lastAttackMs > 220L) {
                this.comboCount++;
                this.lastComboMs = now;
            }
        } else {
            this.comboCount = 1;
            this.lastComboMs = now;
        }

        this.lastTarget = living;
        this.lastAttackMs = now;

        HitParticlesModule.spawnOnHit(living);
        HitSoundModule.playHitSound();
    }

    public void onTick(Minecraft mc) {
        if (mc == null || mc.thePlayer == null || mc.theWorld == null) {
            this.reset();
            return;
        }
        // Reset combo if local player takes damage
        int hurt = mc.thePlayer.hurtTime;
        if (hurt > 0 && this.lastHurtTime == 0) {
            this.comboCount = 0;
        }
        this.lastHurtTime = hurt;

        long now = System.currentTimeMillis();
        if (this.lastTarget != null) {
            if (this.lastTarget.isDead || !mc.theWorld.loadedEntityList.contains(this.lastTarget) || now - this.lastAttackMs > 4500L) {
                this.lastTarget = null;
            }
        }
        if (now - this.lastComboMs > 4000L) {
            this.comboCount = 0;
        }
    }

    public EntityLivingBase getActiveTarget() {
        Minecraft mc = Minecraft.getMinecraft();
        if (this.lastTarget != null && System.currentTimeMillis() - this.lastAttackMs <= 4500L) {
            return this.lastTarget;
        }
        // Strictly legit: if directly looking at a living entity in melee/short range
        if (mc != null && mc.objectMouseOver != null && mc.objectMouseOver.entityHit instanceof EntityLivingBase) {
            return (EntityLivingBase) mc.objectMouseOver.entityHit;
        }
        return null;
    }

    public double getLastReachBlocks() {
        if (System.currentTimeMillis() - this.lastAttackMs > 4500L) {
            return 0.0;
        }
        return this.lastReachBlocks;
    }

    public int getComboCount() {
        return this.comboCount;
    }

    public long getLastAttackMs() {
        return this.lastAttackMs;
    }

    public void reset() {
        this.lastTarget = null;
        this.comboCount = 0;
        this.lastReachBlocks = 0.0;
        this.lastAttackMs = 0L;
    }
}
