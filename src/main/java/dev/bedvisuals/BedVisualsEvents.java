package dev.bedvisuals;

import dev.bedvisuals.core.CombatTracker;
import dev.bedvisuals.core.ConfigManager;
import dev.bedvisuals.core.CpsTracker;
import dev.bedvisuals.core.KeybindManager;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.ModuleManager;
import dev.bedvisuals.core.ServerProfileManager;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.gui.BedMainMenuScreen;
import dev.bedvisuals.gui.ClickGuiManager;
import dev.bedvisuals.gui.HudEditorScreen;
import dev.bedvisuals.modules.cosmetics.ChinaHatModule;
import dev.bedvisuals.modules.cosmetics.HaloModule;
import dev.bedvisuals.modules.cosmetics.HitParticlesModule;
import dev.bedvisuals.modules.cosmetics.JumpCirclesModule;
import dev.bedvisuals.modules.cosmetics.TrailsModule;
import dev.bedvisuals.modules.hud.CrosshairModule;
import dev.bedvisuals.modules.hud.HudModule;
import dev.bedvisuals.modules.visuals.BlockOverlayModule;
import dev.bedvisuals.modules.visuals.ClickGuiModule;
import dev.bedvisuals.modules.visuals.KillEffectsModule;
import dev.bedvisuals.modules.world.CameraTweaksModule;
import dev.bedvisuals.modules.world.ChatTweaksModule;
import dev.bedvisuals.modules.world.CustomFogModule;
import dev.bedvisuals.modules.world.CustomSkyModule;
import dev.bedvisuals.modules.world.NoRenderModule;
import dev.bedvisuals.modules.world.ZoomModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class BedVisualsEvents {
    private long lastHudFrameNanos = System.nanoTime();

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null) {
            return;
        }
        if (BedVisualsMod.openGuiKey != null && BedVisualsMod.openGuiKey.isPressed() && mc.currentScreen == null) {
            mc.displayGuiScreen(ClickGuiManager.createScreen());
        }
        ServerProfileManager.INSTANCE.tick(mc);
        ConfigManager.INSTANCE.tickServerAutoProfile(mc);
        KeybindManager.INSTANCE.tick(mc);
        CombatTracker.INSTANCE.onTick(mc);
        ModuleManager.INSTANCE.onTick(mc);
    }

    @SubscribeEvent
    public void onMouseInput(MouseEvent event) {
        if (event.buttonstate) {
            if (event.button == 0) {
                CpsTracker.INSTANCE.recordLeftClick();
            } else if (event.button == 1) {
                CpsTracker.INSTANCE.recordRightClick();
            }
        }
        if (event.dwheel != 0 && ZoomModule.onMouseScroll(event.dwheel)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onAttackEntity(AttackEntityEvent event) {
        CombatTracker.INSTANCE.onPlayerAttack(event.entityPlayer, event.target);
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.gui instanceof GuiMainMenu && ClickGuiModule.isCustomMainMenuEnabled()) {
            event.gui = new BedMainMenuScreen();
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onOverlayPre(RenderGameOverlayEvent.Pre event) {
        if (event.type == RenderGameOverlayEvent.ElementType.CROSSHAIRS && CrosshairModule.shouldHideVanillaCrosshair()) {
            event.setCanceled(true);
        } else if (event.type == RenderGameOverlayEvent.ElementType.HELMET && NoRenderModule.hidePumpkin()) {
            event.setCanceled(true);
        } else if (event.type == RenderGameOverlayEvent.ElementType.PORTAL && NoRenderModule.hidePortal()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onOverlayPost(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.TEXT) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.gameSettings.showDebugInfo || mc.currentScreen instanceof HudEditorScreen) {
            return;
        }
        long now = System.nanoTime();
        float dt = Math.min(0.05F, Math.max(0.001F, (now - this.lastHudFrameNanos) / 1.0E9F));
        this.lastHudFrameNanos = now;
        ThemeManager.INSTANCE.tickAnimation(dt);

        ScaledResolution sr = event.resolution;
        int sw = sr.getScaledWidth();
        int sh = sr.getScaledHeight();

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        for (Module m : ModuleManager.INSTANCE.getModules()) {
            if (m instanceof HudModule && m.isEnabled()) {
                HudModule hm = (HudModule) m;
                hm.clampToScreen(sw, sh);
                hm.renderPositioned(event.partialTicks, false);
            }
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        float pt = event.partialTicks;
        KillEffectsModule.renderWorld(pt);
        HaloModule.renderWorld(pt);
        ChinaHatModule.renderWorld(pt);
        JumpCirclesModule.renderWorld(pt);
        HitParticlesModule.renderWorld(pt);
        TrailsModule.renderWorld(pt);
    }

    @SubscribeEvent
    public void onBlockHighlight(DrawBlockHighlightEvent event) {
        if (BlockOverlayModule.INSTANCE != null && BlockOverlayModule.INSTANCE.renderOverlay(event.player, event.target, event.partialTicks)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onChatReceived(ClientChatReceivedEvent event) {
        if (event.type == 2 || event.message == null) {
            return;
        }
        String plain = event.message.getUnformattedText();
        ServerProfileManager.INSTANCE.onChatMessage(plain);
        if (ChatTweaksModule.isTimestamps()) {
            ChatComponentText stamped = new ChatComponentText(ChatTweaksModule.getTimestampPrefix());
            stamped.appendSibling(event.message);
            event.message = stamped;
        }
    }

    @SubscribeEvent
    public void onFovUpdate(FOVUpdateEvent event) {
        if (CameraTweaksModule.isStaticFov()) {
            event.newfov = 1.0F;
        }
    }

    @SubscribeEvent
    public void onFogDensity(EntityViewRenderEvent.FogDensity event) {
        if (CustomFogModule.isFogDisabled()) {
            event.density = 0.0F;
            event.setCanceled(true);
        } else if (CustomFogModule.isCustomColorActive()) {
            event.density = event.density * (CustomFogModule.INSTANCE.density.getFloat() / 100.0F);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onFogColors(EntityViewRenderEvent.FogColors event) {
        if (CustomFogModule.isCustomColorActive()) {
            int c = CustomFogModule.INSTANCE.fogColor.getColor();
            event.red = ((c >>> 16) & 0xFF) / 255.0F;
            event.green = ((c >>> 8) & 0xFF) / 255.0F;
            event.blue = (c & 0xFF) / 255.0F;
        } else if (CustomSkyModule.isActive()) {
            int c = CustomSkyModule.INSTANCE.skyColor.getColor();
            float k = CustomSkyModule.INSTANCE.blend.getFloat() / 100.0F;
            float r = ((c >>> 16) & 0xFF) / 255.0F;
            float g = ((c >>> 8) & 0xFF) / 255.0F;
            float b = (c & 0xFF) / 255.0F;
            event.red = event.red + (r - event.red) * k;
            event.green = event.green + (g - event.green) * k;
            event.blue = event.blue + (b - event.blue) * k;
        }
    }
}
