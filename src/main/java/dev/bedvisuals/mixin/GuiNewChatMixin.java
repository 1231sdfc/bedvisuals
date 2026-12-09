package dev.bedvisuals.mixin;

import dev.bedvisuals.modules.world.ChatTweaksModule;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiNewChat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GuiNewChat.class)
public class GuiNewChatMixin {
    @Redirect(
        method = "drawChat",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiNewChat;drawRect(IIIII)V")
    )
    private void bedvisuals$transparentChatBg(int left, int top, int right, int bottom, int color) {
        if (!ChatTweaksModule.isTransparentBg()) {
            Gui.drawRect(left, top, right, bottom, color);
        }
    }
}
