package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.ModeSetting;
import dev.bedvisuals.core.NumberSetting;
import dev.bedvisuals.core.SynthSoundUtil;

public class HitSoundModule extends HudModule {
    public static HitSoundModule INSTANCE;

    public final ModeSetting hitPreset = this.addSetting(
        new ModeSetting("Style", "Custom melee hit sound preset", "Pop", "Pop", "Click", "Orb", "Bell", "Crystal")
    );
    public final BooleanSetting bedFanfare = this.addSetting(
        new BooleanSetting("Bed Break Chime", "Play celebratory chime when breaking a bed", true)
    );
    public final NumberSetting volume = this.addSetting(
        new NumberSetting("Volume", "Sound effect volume", 55.0, 5.0, 100.0, 5.0, "%")
    );
    public final NumberSetting pitch = this.addSetting(
        new NumberSetting("Pitch", "Sound effect pitch multiplier", 1.0, 0.6, 1.6, 0.05, "x")
    );

    public HitSoundModule() {
        super("Hit Sound", "Crisp synthesized custom sounds on hits, kills & bed breaks", false, 0.0F, 0.0F, 0.0F, 0.0F);
        INSTANCE = this;
    }

    @Override
    public boolean isDraggable() {
        return false;
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
    }

    public static void playHitSound() {
        if (INSTANCE != null && INSTANCE.isEnabled()) {
            SynthSoundUtil.playPreset(INSTANCE.hitPreset.getValue(), INSTANCE.volume.getFloat() / 100.0F, INSTANCE.pitch.getFloat());
        }
    }

    public static void playKillSound() {
        if (INSTANCE != null && INSTANCE.isEnabled()) {
            SynthSoundUtil.playPreset("Crystal", INSTANCE.volume.getFloat() / 100.0F, INSTANCE.pitch.getFloat() * 1.12F);
        }
    }

    public static void playBedBreakSound() {
        if (INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.bedFanfare.isEnabled()) {
            SynthSoundUtil.playPreset("BedBreak", INSTANCE.volume.getFloat() / 100.0F, INSTANCE.pitch.getFloat());
        }
    }
}
