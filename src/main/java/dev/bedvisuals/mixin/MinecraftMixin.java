package dev.bedvisuals.mixin;

import dev.bedvisuals.BedVisualsMod;
import dev.bedvisuals.core.ConfigManager;
import dev.bedvisuals.modules.world.OptimizerModule;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "createDisplay", at = @At("RETURN"))
    private void bedvisuals$setTitle(CallbackInfo ci) {
        try {
            Display.setTitle("BedVisuals " + BedVisualsMod.VERSION + " | Minecraft 1.8.9");
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "getLimitFramerate", at = @At("RETURN"), cancellable = true)
    private void bedvisuals$unfocusedFps(CallbackInfoReturnable<Integer> cir) {
        int orig = cir.getReturnValue();
        int mod = OptimizerModule.getOverrideFpsLimit(orig);
        if (mod != orig) {
            cir.setReturnValue(mod);
        }
    }

    @Inject(method = "shutdownMinecraftApplet", at = @At("HEAD"))
    private void bedvisuals$flushConfigs(CallbackInfo ci) {
        ConfigManager.INSTANCE.flushSync();
    }
}
