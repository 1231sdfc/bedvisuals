package dev.bedvisuals.core;

public class KeybindSetting extends Setting<Integer> {
    public KeybindSetting(String name, String description, int defaultKeyCode) {
        super(name, description, defaultKeyCode);
    }

    public int getKeyCode() {
        return this.value == null ? -1 : this.value;
    }

    public void setKeyCode(int keyCode) {
        this.setValue(keyCode);
    }
}
