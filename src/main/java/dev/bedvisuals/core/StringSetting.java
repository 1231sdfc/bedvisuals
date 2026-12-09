package dev.bedvisuals.core;

public class StringSetting extends Setting<String> {
    private final int maxLength;

    public StringSetting(String name, String description, String defaultValue, int maxLength) {
        super(name, description, defaultValue == null ? "" : defaultValue);
        this.maxLength = Math.max(1, maxLength);
    }

    public StringSetting(String name, String description, String defaultValue) {
        this(name, description, defaultValue, 48);
    }

    public int getMaxLength() {
        return this.maxLength;
    }

    @Override
    public void setValue(String value) {
        if (value == null) {
            value = "";
        }
        if (value.length() > this.maxLength) {
            value = value.substring(0, this.maxLength);
        }
        super.setValue(value);
    }
}
