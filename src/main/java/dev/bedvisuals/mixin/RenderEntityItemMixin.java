package dev.bedvisuals.mixin;

import dev.bedvisuals.modules.cosmetics.ItemPhysicModule;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderEntityItem;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.entity.item.EntityItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderEntityItem.class)
public class RenderEntityItemMixin {
    @Inject(method = "func_177077_a", at = @At("HEAD"), cancellable = true)
    private void bedvisuals$itemPhysic(EntityItem itemIn, double x, double y, double z, float partialTicks, IBakedModel model, CallbackInfoReturnable<Integer> cir) {
        if (!ItemPhysicModule.isActive() || itemIn == null || itemIn.getEntityItem() == null) {
            return;
        }
        boolean is3D = model.isGui3d();
        int count = itemIn.getEntityItem().stackSize > 48 ? 5 : (itemIn.getEntityItem().stackSize > 32 ? 4 : (itemIn.getEntityItem().stackSize > 16 ? 3 : (itemIn.getEntityItem().stackSize > 1 ? 2 : 1)));

        GlStateManager.translate((float) x, (float) y + (is3D ? 0.12F : 0.03F), (float) z);
        if (!is3D) {
            GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
        }
        if (!itemIn.onGround) {
            float spin = (itemIn.getAge() + partialTicks) * 14.0F * ItemPhysicModule.getRotateSpeed();
            GlStateManager.rotate(spin, 1.0F, 0.5F, 0.2F);
        } else {
            float stableYaw = (itemIn.getEntityId() * 47.0F) % 360.0F;
            GlStateManager.rotate(stableYaw, 0.0F, 0.0F, 1.0F);
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        cir.setReturnValue(count);
    }
}
