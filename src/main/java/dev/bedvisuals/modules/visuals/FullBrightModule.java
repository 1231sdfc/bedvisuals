package dev.bedvisuals.modules.visuals;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.Module;
import net.minecraft.client.Minecraft;

public class FullBrightModule extends Module {
    public static FullBrightModule INSTANCE;
    private float savedGamma = 1.0F;
    private boolean hasSaved = false;

    public FullBrightModule() {
        super("Full Bright", "Maximum brightness in caves & shaded BedWars islands", Category.VISUALS, true);
        INSTANCE = this;
    }

    @Override
    public void onEnable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.gameSettings != null) {
            if (!this.hasSaved) {
                this.savedGamma = Math.min(1.0F, Math.max(0.0F, mc.gameSettings.gammaSetting));
                this.hasSaved = true;
            }
            mc.gameSettings.gammaSetting = 16.0F;
        }
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.gameSettings != null) {
            mc.gameSettings.gammaSetting = this.hasSaved ? this.savedGamma : 1.0F;
        }
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc != null && mc.gameSettings != null && mc.gameSettings.gammaSetting < 15.0F) {
            if (!this.hasSaved) {
                this.savedGamma = Math.min(1.0F, Math.max(0.0F, mc.gameSettings.gammaSetting));
                this.hasSaved = true;
            }
            mc.gameSettings.gammaSetting = 16.0F;
        }
    }
}
