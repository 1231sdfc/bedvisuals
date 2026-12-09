package dev.bedvisuals.mixin;

import dev.bedvisuals.modules.visuals.HitColorModule;
import dev.bedvisuals.modules.visuals.NameTagsModule;
import java.nio.FloatBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RendererLivingEntity.class)
public abstract class RendererLivingEntityMixin {
    @Shadow protected FloatBuffer brightnessBuffer;

    @Inject(
        method = "setBrightness",
        at = @At(value = "INVOKE", target = "Ljava/nio/FloatBuffer;flip()Ljava/nio/Buffer;")
    )
    private void bedvisuals$customHitColor(EntityLivingBase entity, float partialTicks, boolean combineTextures, CallbackInfoReturnable<Boolean> cir) {
        if (!HitColorModule.isActive()) {
            return;
        }
        boolean hurt = entity.hurtTime > 0 || entity.deathTime > 0;
        if (hurt && this.brightnessBuffer != null) {
            int argb = HitColorModule.INSTANCE.color.getColor();
            float r = ((argb >>> 16) & 0xFF) / 255.0F;
            float g = ((argb >>> 8) & 0xFF) / 255.0F;
            float b = (argb & 0xFF) / 255.0F;
            float a = HitColorModule.INSTANCE.opacity.getFloat() / 100.0F;
            this.brightnessBuffer.clear();
            this.brightnessBuffer.put(r);
            this.brightnessBuffer.put(g);
            this.brightnessBuffer.put(b);
            this.brightnessBuffer.put(a);
        }
    }

    @Inject(method = "canRenderName(Lnet/minecraft/entity/EntityLivingBase;)Z", at = @At("HEAD"), cancellable = true)
    private void bedvisuals$showOwnName(EntityLivingBase entity, CallbackInfoReturnable<Boolean> cir) {
        if (NameTagsModule.shouldShowOwnTag()) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc != null && entity == mc.thePlayer && Minecraft.isGuiEnabled()) {
                cir.setReturnValue(true);
            }
        }
    }
}
