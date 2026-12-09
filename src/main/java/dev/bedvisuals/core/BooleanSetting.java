package dev.bedvisuals.core;

public class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String name, String description, boolean defaultValue) {
        super(name, description, defaultValue);
    }

    public boolean isEnabled() {
        return Boolean.TRUE.equals(this.value);
    }

    public void toggle() {
        this.setValue(!this.isEnabled());
    }
}
