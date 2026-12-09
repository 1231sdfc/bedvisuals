package dev.bedvisuals.mixin;

import dev.bedvisuals.modules.visuals.AspectRatioModule;
import dev.bedvisuals.modules.visuals.HurtCamModule;
import dev.bedvisuals.modules.visuals.MotionBlurModule;
import dev.bedvisuals.modules.world.CameraTweaksModule;
import dev.bedvisuals.modules.world.ZoomModule;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.util.glu.Project;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin {
    @Inject(method = "hurtCameraEffect", at = @At("HEAD"), cancellable = true)
    private void bedvisuals$hurtCam(float partialTicks, CallbackInfo ci) {
        float mult = HurtCamModule.getMultiplier();
        if (mult <= 0.005F) {
            ci.cancel();
        }
    }

    @Redirect(
        method = "hurtCameraEffect",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GlStateManager;rotate(FFFF)V")
    )
    private void bedvisuals$scaleHurtRotate(float angle, float x, float y, float z) {
        float mult = HurtCamModule.getMultiplier();
        GlStateManager.rotate(angle * mult, x, y, z);
    }

    @Inject(method = "getFOVModifier", at = @At("RETURN"), cancellable = true)
    private void bedvisuals$zoomFov(float partialTicks, boolean useFOVSetting, CallbackInfoReturnable<Float> cir) {
        if (useFOVSetting) {
            float orig = cir.getReturnValue();
            float zoomed = ZoomModule.applyZoomFov(orig);
            if (zoomed != orig) {
                cir.setReturnValue(zoomed);
            }
        }
    }

    @Redirect(
        method = "setupCameraTransform",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/util/glu/Project;gluPerspective(FFFF)V", remap = false)
    )
    private void bedvisuals$aspectRatio(float fovy, float aspect, float zNear, float zFar) {
        float finalAspect = AspectRatioModule.isActive() ? AspectRatioModule.getCustomAspect() : aspect;
        Project.gluPerspective(fovy, finalAspect, zNear, zFar);
    }

    @ModifyConstant(method = "orientCamera", constant = @Constant(floatValue = 4.0F))
    private float bedvisuals$thirdPersonDist(float orig) {
        return CameraTweaksModule.getThirdPersonDistance();
    }

    @Inject(method = "updateCameraAndRender", at = @At("RETURN"))
    private void bedvisuals$motionBlur(float partialTicks, long nanoTime, CallbackInfo ci) {
        MotionBlurModule.applyAccumBlur();
    }
}
