package dev.bedvisuals.mixin;

import dev.bedvisuals.modules.hud.ScoreboardHudModule;
import dev.bedvisuals.modules.world.NoRenderModule;
import net.minecraft.client.gui.GuiIngame;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.scoreboard.ScoreObjective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiIngame.class)
public class GuiIngameMixin {
    @Inject(method = "renderScoreboard", at = @At("HEAD"), cancellable = true)
    private void bedvisuals$overrideScoreboard(ScoreObjective objective, ScaledResolution scaledRes, CallbackInfo ci) {
        if (ScoreboardHudModule.shouldOverrideVanilla()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderVignette", at = @At("HEAD"), cancellable = true)
    private void bedvisuals$noVignette(float lightLevel, ScaledResolution scaledRes, CallbackInfo ci) {
        if (NoRenderModule.hideVignette()) {
            ci.cancel();
        }
    }
}
