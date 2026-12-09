package dev.bedvisuals.mixin;

import dev.bedvisuals.modules.cosmetics.CapeModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerMixin {
    @Inject(method = "getLocationCape", at = @At("HEAD"), cancellable = true)
    private void bedvisuals$customCape(CallbackInfoReturnable<ResourceLocation> cir) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && (Object) this == mc.thePlayer) {
            ResourceLocation custom = CapeModule.getCapeTexture();
            if (custom != null) {
                cir.setReturnValue(custom);
            }
        }
    }
}
