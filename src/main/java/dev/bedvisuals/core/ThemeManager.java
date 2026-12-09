package dev.bedvisuals.core;

import java.awt.Color;

public final class ThemeManager {
    public enum ThemeAnimMode {
        STATIC("Static"),
        WAVE("Wave"),
        BREATHING("Breathing"),
        RAINBOW("Rainbow");

        private final String displayName;

        ThemeAnimMode(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return this.displayName;
        }

        public ThemeAnimMode next() {
            ThemeAnimMode[] vals = values();
            return vals[(this.ordinal() + 1) % vals.length];
        }

        public static ThemeAnimMode fromId(String id) {
            if (id == null) {
                return STATIC;
            }
            for (ThemeAnimMode m : values()) {
                if (m.name().equalsIgnoreCase(id) || m.displayName.equalsIgnoreCase(id)) {
                    return m;
                }
            }
            return STATIC;
        }
    }

    // 10 curated BedVisuals + Frost Legacy themes:
    // 0: Crimson Bed (signature), 1: Frost Legacy, 2: Hypixel Gold, 3: Emerald Forge,
    // 4: Diamond Rush, 5: Obsidian Violet, 6: Sakura PvP, 7: Lunar Slate, 8: Inferno, 9: Aqua Mint
    private static final int[] PRESETS = new int[]{
        0xFFFF3B5C, 0xFF6EF4FF, 0xFFFFC83D, 0xFF2EE68B, 0xFF45D0FF,
        0xFFA65EFF, 0xFFFF7EB6, 0xFFE6EEF8, 0xFFFF4D2E, 0xFF38F5C8
    };
    private static final int[] SECONDARY_PRESETS = new int[]{
        0xFFFF8A5B, 0xFF9C6BFF, 0xFFFF7B29, 0xFF18C4B8, 0xFF4D7CFF,
        0xFFFF4DA6, 0xFFFFB8D2, 0xFF8FB3D9, 0xFFFFB82E, 0xFF59B5FF
    };
    private static final String[] PRESET_NAMES = new String[]{
        "Crimson Bed", "Frost Legacy", "Hypixel Gold", "Emerald Forge", "Diamond Rush",
        "Obsidian Violet", "Sakura PvP", "Lunar Slate", "Inferno", "Aqua Mint"
    };

    public static final ThemeManager INSTANCE = new ThemeManager();

    private int accentIndex = 0;
    private boolean useCustomColor = false;
    private int customAccentColor = PRESETS[0];
    private boolean useCustomSecondary = false;
    private int customSecondaryColor = SECONDARY_PRESETS[0];
    private ThemeAnimMode animMode = ThemeAnimMode.WAVE;
    private float animTime = 0.0F;
    private int smoothAccentColor = PRESETS[0];
    private int smoothSecondaryColor = SECONDARY_PRESETS[0];

    private ThemeManager() {
    }

    public int[] getPresets() {
        return PRESETS.clone();
    }

    public String getPresetName(int idx) {
        if (idx >= 0 && idx < PRESET_NAMES.length) {
            return PRESET_NAMES[idx];
        }
        return "Custom";
    }

    public int getAccentIndex() {
        return this.accentIndex;
    }

    public void setAccentIndex(int index) {
        if (index >= 0 && index < PRESETS.length) {
            this.accentIndex = index;
            this.useCustomColor = false;
            this.useCustomSecondary = false;
            ConfigManager.INSTANCE.markDirty();
        }
    }

    public boolean isUsingCustomColor() {
        return this.useCustomColor;
    }

    public int getCustomAccentColor() {
        return this.customAccentColor;
    }

    public void setCustomAccentColor(int argb) {
        this.customAccentColor = 0xFF000000 | (argb & 0xFFFFFF);
        this.useCustomColor = true;
        ConfigManager.INSTANCE.markDirty();
    }

    public boolean isUsingCustomSecondary() {
        return this.useCustomSecondary;
    }

    public int getCustomSecondaryColor() {
        return this.customSecondaryColor;
    }

    public void setCustomSecondaryColor(int argb) {
        this.customSecondaryColor = 0xFF000000 | (argb & 0xFFFFFF);
        this.useCustomSecondary = true;
        ConfigManager.INSTANCE.markDirty();
    }

    public ThemeAnimMode getAnimMode() {
        return this.animMode;
    }

    public void setAnimMode(ThemeAnimMode mode) {
        if (mode != null && this.animMode != mode) {
            this.animMode = mode;
            ConfigManager.INSTANCE.markDirty();
        }
    }

    public void cycleAnimMode() {
        this.setAnimMode(this.animMode.next());
    }

    public void loadAccentSilent(int index, boolean custom, int customRgb, boolean customSec, int customSecRgb, ThemeAnimMode mode) {
        if (index >= 0 && index < PRESETS.length) {
            this.accentIndex = index;
        }
        this.useCustomColor = custom;
        this.customAccentColor = 0xFF000000 | (customRgb & 0xFFFFFF);
        this.useCustomSecondary = customSec;
        this.customSecondaryColor = 0xFF000000 | (customSecRgb & 0xFFFFFF);
        this.animMode = mode != null ? mode : ThemeAnimMode.WAVE;
        this.smoothAccentColor = this.getBaseAccentColor();
        this.smoothSecondaryColor = this.getBaseSecondaryColor();
    }

    public int getBaseAccentColor() {
        return this.useCustomColor ? this.customAccentColor : PRESETS[this.accentIndex];
    }

    public int getBaseSecondaryColor() {
        if (this.useCustomSecondary) {
            return this.customSecondaryColor;
        }
        return this.useCustomColor ? this.lerpColor(this.customAccentColor, SECONDARY_PRESETS[0], 0.45F) : SECONDARY_PRESETS[this.accentIndex];
    }

    public int getAccentColor() {
        return this.getAnimatedAccentColor(0.0F);
    }

    public int getSecondaryAccentColor() {
        if (this.animMode == ThemeAnimMode.RAINBOW) {
            float h = (this.animTime * 0.16F + 0.18F) % 1.0F;
            return 0xFF000000 | (Color.HSBtoRGB(h, 0.72F, 1.0F) & 0xFFFFFF);
        }
        if (this.animMode == ThemeAnimMode.WAVE) {
            float wave = 0.5F - 0.5F * (float) Math.cos(this.animTime * 2.4F + 1.57F);
            return this.lerpColor(this.smoothSecondaryColor, this.smoothAccentColor, wave);
        }
        if (this.animMode == ThemeAnimMode.BREATHING) {
            float breath = 0.5F + 0.5F * (float) Math.sin(this.animTime * 2.2F);
            return this.lerpColor(this.smoothSecondaryColor, 0xFFFFFFFF, breath * 0.22F);
        }
        return this.smoothSecondaryColor;
    }

    public int getAnimatedAccentColor(float phaseOffset) {
        int c1 = this.smoothAccentColor;
        int c2 = this.smoothSecondaryColor;
        switch (this.animMode) {
            case WAVE: {
                float wave = 0.5F + 0.5F * (float) Math.sin(this.animTime * 2.4F + phaseOffset);
                return this.lerpColor(c1, c2, wave);
            }
            case BREATHING: {
                float breath = 0.5F + 0.5F * (float) Math.sin(this.animTime * 2.2F + phaseOffset * 0.5F);
                int base = this.lerpColor(c1, c2, 0.35F * breath);
                return this.lerpColor(base, 0xFFFFFFFF, breath * 0.24F);
            }
            case RAINBOW: {
                float h = (this.animTime * 0.16F + phaseOffset * 0.08F) % 1.0F;
                if (h < 0.0F) {
                    h += 1.0F;
                }
                return 0xFF000000 | (Color.HSBtoRGB(h, 0.72F, 1.0F) & 0xFFFFFF);
            }
            case STATIC:
            default:
                return phaseOffset == 0.0F ? this.getBaseAccentColor() : this.lerpColor(c1, c2, 0.5F + 0.5F * (float) Math.sin(phaseOffset));
        }
    }

    public int getAccentColor(float alpha) {
        return this.withAlpha(this.getAccentColor(), alpha);
    }

    public int getSmoothAccentColor() {
        return this.animMode == ThemeAnimMode.STATIC ? this.smoothAccentColor : this.getAnimatedAccentColor(0.0F);
    }

    public void tickAnimation(float deltaSeconds) {
        float dt = Math.min(0.05F, Math.max(0.001F, deltaSeconds));
        this.animTime = (this.animTime + dt) % 10000.0F;
        float t = Math.min(1.0F, Math.max(0.0F, dt * 12.0F));
        this.smoothAccentColor = this.lerpColor(this.smoothAccentColor, this.getBaseAccentColor(), t);
        this.smoothSecondaryColor = this.lerpColor(this.smoothSecondaryColor, this.getBaseSecondaryColor(), t);
    }

    public int withAlpha(int color, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0F)));
        return (a << 24) | (color & 0xFFFFFF);
    }

    public int withAlpha(int color, int alpha255) {
        int a = Math.max(0, Math.min(255, alpha255));
        return (a << 24) | (color & 0xFFFFFF);
    }

    public int lerpColor(int c1, int c2, float t) {
        float clamped = Math.max(0.0F, Math.min(1.0F, t));
        int a1 = (c1 >>> 24) & 0xFF;
        int r1 = (c1 >>> 16) & 0xFF;
        int g1 = (c1 >>> 8) & 0xFF;
        int b1 = c1 & 0xFF;
        int a2 = (c2 >>> 24) & 0xFF;
        int r2 = (c2 >>> 16) & 0xFF;
        int g2 = (c2 >>> 8) & 0xFF;
        int b2 = c2 & 0xFF;
        int a = Math.round(a1 + (a2 - a1) * clamped);
        int r = Math.round(r1 + (r2 - r1) * clamped);
        int g = Math.round(g1 + (g2 - g1) * clamped);
        int b = Math.round(b1 + (b2 - b1) * clamped);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
