package dev.bedvisuals;

import dev.bedvisuals.core.ConfigManager;
import dev.bedvisuals.core.ModuleManager;
import dev.bedvisuals.modules.cosmetics.CapeModule;
import dev.bedvisuals.modules.cosmetics.ChinaHatModule;
import dev.bedvisuals.modules.cosmetics.HaloModule;
import dev.bedvisuals.modules.cosmetics.HitParticlesModule;
import dev.bedvisuals.modules.cosmetics.ItemPhysicModule;
import dev.bedvisuals.modules.cosmetics.JumpCirclesModule;
import dev.bedvisuals.modules.cosmetics.TrailsModule;
import dev.bedvisuals.modules.hud.ArmorHudModule;
import dev.bedvisuals.modules.hud.BedWarsResourcesModule;
import dev.bedvisuals.modules.hud.BedWarsSessionModule;
import dev.bedvisuals.modules.hud.ComboReachHudModule;
import dev.bedvisuals.modules.hud.CoordsHudModule;
import dev.bedvisuals.modules.hud.CpsHudModule;
import dev.bedvisuals.modules.hud.FpsPingHudModule;
import dev.bedvisuals.modules.hud.HitSoundModule;
import dev.bedvisuals.modules.hud.KeystrokesModule;
import dev.bedvisuals.modules.hud.NotificationsModule;
import dev.bedvisuals.modules.hud.PotionsHudModule;
import dev.bedvisuals.modules.hud.ScoreboardHudModule;
import dev.bedvisuals.modules.hud.TargetHudModule;
import dev.bedvisuals.modules.hud.ToggleSprintModule;
import dev.bedvisuals.modules.hud.WatermarkModule;
import dev.bedvisuals.modules.hud.CrosshairModule;
import dev.bedvisuals.modules.visuals.AspectRatioModule;
import dev.bedvisuals.modules.visuals.BlockOverlayModule;
import dev.bedvisuals.modules.visuals.ClickGuiModule;
import dev.bedvisuals.modules.visuals.CustomHandModule;
import dev.bedvisuals.modules.visuals.FullBrightModule;
import dev.bedvisuals.modules.visuals.HitColorModule;
import dev.bedvisuals.modules.visuals.HitboxCustomizerModule;
import dev.bedvisuals.modules.visuals.HurtCamModule;
import dev.bedvisuals.modules.visuals.KillEffectsModule;
import dev.bedvisuals.modules.visuals.LowFireModule;
import dev.bedvisuals.modules.visuals.MotionBlurModule;
import dev.bedvisuals.modules.visuals.NameTagsModule;
import dev.bedvisuals.modules.visuals.OldAnimationsModule;
import dev.bedvisuals.modules.world.CameraTweaksModule;
import dev.bedvisuals.modules.world.ChatTweaksModule;
import dev.bedvisuals.modules.world.CustomFogModule;
import dev.bedvisuals.modules.world.CustomSkyModule;
import dev.bedvisuals.modules.world.CustomTimeModule;
import dev.bedvisuals.modules.world.NoRenderModule;
import dev.bedvisuals.modules.world.OptimizerModule;
import dev.bedvisuals.modules.world.ZoomModule;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = BedVisualsMod.MOD_ID, name = BedVisualsMod.NAME, version = BedVisualsMod.VERSION, clientSideOnly = true)
public class BedVisualsMod {
    public static final String MOD_ID = "bedvisuals";
    public static final String NAME = "BedVisuals";
    public static final String VERSION = "1.0.0";

    public static KeyBinding openGuiKey;

    @Mod.EventHandler
    public void onInit(FMLInitializationEvent event) {
        openGuiKey = new KeyBinding("Open BedVisuals Menu", Keyboard.KEY_RSHIFT, "BedVisuals");
        ClientRegistry.registerKeyBinding(openGuiKey);

        registerAllModules();
        ConfigManager.INSTANCE.loadDefault();

        MinecraftForge.EVENT_BUS.register(new BedVisualsEvents());
        System.out.println("[BedVisuals] Ready v" + VERSION + " (" + ModuleManager.INSTANCE.getModules().size() + " legit modules loaded)");
    }

    private static void registerAllModules() {
        ModuleManager mm = ModuleManager.INSTANCE;

        // Visuals (13)
        mm.register(new ClickGuiModule());
        mm.register(new OldAnimationsModule());
        mm.register(new CustomHandModule());
        mm.register(new HitColorModule());
        mm.register(new HurtCamModule());
        mm.register(new BlockOverlayModule());
        mm.register(new HitboxCustomizerModule());
        mm.register(new FullBrightModule());
        mm.register(new LowFireModule());
        mm.register(new NameTagsModule());
        mm.register(new MotionBlurModule());
        mm.register(new AspectRatioModule());
        mm.register(new KillEffectsModule());

        // Cosmetics (7)
        mm.register(new CapeModule());
        mm.register(new HaloModule());
        mm.register(new ChinaHatModule());
        mm.register(new JumpCirclesModule());
        mm.register(new HitParticlesModule());
        mm.register(new TrailsModule());
        mm.register(new ItemPhysicModule());

        // HUD (16)
        mm.register(new WatermarkModule());
        mm.register(new KeystrokesModule());
        mm.register(new BedWarsResourcesModule());
        mm.register(new BedWarsSessionModule());
        mm.register(new TargetHudModule());
        mm.register(new ToggleSprintModule());
        mm.register(new ComboReachHudModule());
        mm.register(new ScoreboardHudModule());
        mm.register(new ArmorHudModule());
        mm.register(new PotionsHudModule());
        mm.register(new CrosshairModule());
        mm.register(new CpsHudModule());
        mm.register(new FpsPingHudModule());
        mm.register(new CoordsHudModule());
        mm.register(new NotificationsModule());
        mm.register(new HitSoundModule());

        // World (8)
        mm.register(new ZoomModule());
        mm.register(new CameraTweaksModule());
        mm.register(new ChatTweaksModule());
        mm.register(new CustomTimeModule());
        mm.register(new CustomSkyModule());
        mm.register(new CustomFogModule());
        mm.register(new NoRenderModule());
        mm.register(new OptimizerModule());
    }
}
