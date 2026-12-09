package dev.bedvisuals.modules.world;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.ModeSetting;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;
import net.minecraft.client.Minecraft;

public class CustomTimeModule extends Module {
    public static CustomTimeModule INSTANCE;

    public final ModeSetting preset = this.addSetting(
        new ModeSetting("Preset", "Time of day preset", "Sunset", "Sunrise", "Day", "Sunset", "Midnight", "Custom")
    );
    public final NumberSetting customTicks = this.addSetting(
        new NumberSetting("Ticks", "Custom world time (0 - 24000)", 13000.0, 0.0, 24000.0, 200.0)
    );
    public final BooleanSetting clearWeather = this.addSetting(
        new BooleanSetting("Clear Weather", "Always keep client sky clear of rain", true)
    );

    public CustomTimeModule() {
        super("Custom Time", "Client-side time changer & clear weather lock", Category.WORLD, false);
        INSTANCE = this;
    }

    public static boolean isActive() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    public static long getLockedTime() {
        if (INSTANCE == null) {
            return 6000L;
        }
        String p = INSTANCE.preset.getValue();
        if ("Sunrise".equalsIgnoreCase(p)) return 23000L;
        if ("Day".equalsIgnoreCase(p)) return 6000L;
        if ("Sunset".equalsIgnoreCase(p)) return 12800L;
        if ("Midnight".equalsIgnoreCase(p)) return 18000L;
        return INSTANCE.customTicks.getInt();
    }

    @Override
    public void onTick(Minecraft mc) {
        if (mc != null && mc.theWorld != null) {
            mc.theWorld.setWorldTime(getLockedTime());
            if (this.clearWeather.isEnabled()) {
                mc.theWorld.setRainStrength(0.0F);
                mc.theWorld.setThunderStrength(0.0F);
            }
        }
    }
}
