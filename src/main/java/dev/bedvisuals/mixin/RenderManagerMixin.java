package dev.bedvisuals.mixin;

import dev.bedvisuals.modules.visuals.HitboxCustomizerModule;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.Render3DUtil;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderManager.class)
public class RenderManagerMixin {
    @Inject(method = "renderDebugBoundingBox", at = @At("HEAD"), cancellable = true)
    private void bedvisuals$customHitbox(Entity entity, double x, double y, double z, float entityYaw, float partialTicks, CallbackInfo ci) {
        if (!HitboxCustomizerModule.isActive() || entity == null) {
            return;
        }
        ci.cancel();
        HitboxCustomizerModule mod = HitboxCustomizerModule.INSTANCE;
        AxisAlignedBB raw = entity.getEntityBoundingBox();
        AxisAlignedBB bb = new AxisAlignedBB(
            raw.minX - entity.posX + x,
            raw.minY - entity.posY + y,
            raw.minZ - entity.posZ + z,
            raw.maxX - entity.posX + x,
            raw.maxY - entity.posY + y,
            raw.maxZ - entity.posZ + z
        );

        Render3DUtil.begin3D(true);
        Render3DUtil.drawOutlinedBoundingBox(bb, mod.lineWidth.getFloat(), GuiRenderUtil.withAlpha(mod.color.getColor(), 0.92F));

        if (mod.showEyeLine.isEnabled() && entity instanceof EntityLivingBase) {
            float halfW = entity.width * 0.5F;
            float eyeY = entity.getEyeHeight();
            AxisAlignedBB eyeBox = new AxisAlignedBB(
                x - halfW, y + eyeY - 0.01, z - halfW,
                x + halfW, y + eyeY + 0.01, z + halfW
            );
            Render3DUtil.drawOutlinedBoundingBox(eyeBox, 1.2F, 0xE0FF4040);
        }

        if (mod.showLookVector.isEnabled()) {
            Vec3 look = entity.getLook(partialTicks);
            GL11.glLineWidth(1.5F);
            Render3DUtil.glColor(0xE04DA6FF);
            Tessellator tess = Tessellator.getInstance();
            WorldRenderer wr = tess.getWorldRenderer();
            wr.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION);
            wr.pos(x, y + entity.getEyeHeight(), z).endVertex();
            wr.pos(x + look.xCoord * 2.0, y + entity.getEyeHeight() + look.yCoord * 2.0, z + look.zCoord * 2.0).endVertex();
            tess.draw();
        }
        Render3DUtil.end3D();
    }
}
