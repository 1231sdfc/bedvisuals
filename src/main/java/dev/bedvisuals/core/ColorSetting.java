package dev.bedvisuals.core;

public class ColorSetting extends Setting<Integer> {
    private boolean syncTheme;
    private final boolean defaultSyncTheme;

    public ColorSetting(String name, String description, int defaultArgb, boolean defaultSyncTheme) {
        super(name, description, 0xFF000000 | (defaultArgb & 0x00FFFFFF));
        this.syncTheme = defaultSyncTheme;
        this.defaultSyncTheme = defaultSyncTheme;
    }

    public ColorSetting(String name, String description, int defaultArgb) {
        this(name, description, defaultArgb, true);
    }

    public boolean isSyncTheme() {
        return this.syncTheme;
    }

    public void setSyncTheme(boolean sync) {
        if (this.syncTheme != sync) {
            this.syncTheme = sync;
            ConfigManager.INSTANCE.markDirty();
        }
    }

    public void setSyncThemeSilent(boolean sync) {
        this.syncTheme = sync;
    }

    public int getColor() {
        if (this.syncTheme) {
            return ThemeManager.INSTANCE.getSmoothAccentColor();
        }
        return this.value == null ? 0xFFFF3B5C : (0xFF000000 | (this.value & 0x00FFFFFF));
    }

    public int getColor(float alpha) {
        return ThemeManager.INSTANCE.withAlpha(this.getColor(), alpha);
    }

    public int getRawRgb() {
        return this.value == null ? 0xFFFF3B5C : (0xFF000000 | (this.value & 0x00FFFFFF));
    }

    @Override
    public void setValue(Integer value) {
        if (value != null) {
            this.syncTheme = false;
            super.setValue(0xFF000000 | (value & 0x00FFFFFF));
        }
    }

    @Override
    public void reset() {
        this.syncTheme = this.defaultSyncTheme;
        super.reset();
    }
}
