package dev.bedvisuals.mixin;

import dev.bedvisuals.modules.visuals.CustomHandModule;
import dev.bedvisuals.modules.visuals.LowFireModule;
import dev.bedvisuals.modules.visuals.OldAnimationsModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.EnumAction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @Shadow @Final private Minecraft mc;

    @Shadow protected abstract void transformFirstPersonItem(float equipProgress, float swingProgress);

    @Inject(method = "transformFirstPersonItem", at = @At("HEAD"))
    private void bedvisuals$customHandTransform(float equipProgress, float swingProgress, CallbackInfo ci) {
        if (CustomHandModule.isActive()) {
            CustomHandModule m = CustomHandModule.INSTANCE;
            GlStateManager.translate(m.offsetX.getFloat() * 0.5F, m.offsetY.getFloat() * 0.5F, m.offsetZ.getFloat() * 0.5F);
            float sc = m.itemScale.getFloat();
            if (Math.abs(sc - 1.0F) > 0.005F) {
                GlStateManager.scale(sc, sc, sc);
            }
        }
    }

    @Inject(method = "doBlockTransformations", at = @At("HEAD"))
    private void bedvisuals$oldBlockhit(CallbackInfo ci) {
        if (OldAnimationsModule.isBlockhitEnabled() && this.mc != null && this.mc.thePlayer != null) {
            float swing = this.mc.thePlayer.getSwingProgress(1.0F);
            if (swing > 0.0F) {
                float sin = (float) Math.sin(Math.sqrt(swing) * Math.PI);
                GlStateManager.translate(-0.15F * sin, 0.12F * sin, -0.08F * sin);
                GlStateManager.rotate(-22.0F * sin, 1.0F, 0.0F, 0.0F);
                GlStateManager.rotate(14.0F * sin, 0.0F, 1.0F, 0.0F);
            }
        }
    }

    @Inject(method = "performDrinking", at = @At("HEAD"))
    private void bedvisuals$oldEatDrink(net.minecraft.client.entity.AbstractClientPlayer clientPlayer, float partialTicks, CallbackInfo ci) {
        if (OldAnimationsModule.isEatDrinkEnabled() && clientPlayer != null) {
            float swing = clientPlayer.getSwingProgress(partialTicks);
            if (swing > 0.0F) {
                float sin = (float) Math.sin(Math.sqrt(swing) * Math.PI);
                GlStateManager.translate(0.0F, 0.08F * sin, 0.0F);
                GlStateManager.rotate(-14.0F * sin, 1.0F, 0.0F, 0.0F);
            }
        }
    }

    @Inject(method = "renderFireInFirstPerson", at = @At("HEAD"))
    private void bedvisuals$lowFireStart(float partialTicks, CallbackInfo ci) {
        if (LowFireModule.isActive()) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, LowFireModule.getYOffset(), 0.0F);
        }
    }

    @ModifyArg(
        method = "renderFireInFirstPerson",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V"),
        index = 3
    )
    private float bedvisuals$lowFireAlpha(float origAlpha) {
        return LowFireModule.isActive() ? LowFireModule.getAlpha() : origAlpha;
    }

    @Inject(method = "renderFireInFirstPerson", at = @At("RETURN"))
    private void bedvisuals$lowFireEnd(float partialTicks, CallbackInfo ci) {
        if (LowFireModule.isActive()) {
            GlStateManager.popMatrix();
        }
    }
}
