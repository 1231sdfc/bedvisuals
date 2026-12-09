package dev.bedvisuals.core;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public abstract class Setting<T> {
    private final String name;
    private final String description;
    private final T defaultValue;
    protected T value;
    private Consumer<T> changeListener;
    private BooleanSupplier visibility = new BooleanSupplier() {
        @Override
        public boolean getAsBoolean() {
            return true;
        }
    };

    protected Setting(String name, String description, T defaultValue) {
        this.name = name;
        this.description = description;
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    public T getDefaultValue() {
        return this.defaultValue;
    }

    public T getValue() {
        return this.value;
    }

    public void setValue(T value) {
        if (value == null) {
            return;
        }
        boolean changed = !value.equals(this.value);
        this.value = value;
        if (changed) {
            if (this.changeListener != null) {
                this.changeListener.accept(this.value);
            }
            ConfigManager.INSTANCE.markDirty();
        }
    }

    public void setValueSilent(T value) {
        if (value != null) {
            this.value = value;
            if (this.changeListener != null) {
                this.changeListener.accept(this.value);
            }
        }
    }

    public void reset() {
        this.setValue(this.defaultValue);
    }

    public Setting<T> onChange(Consumer<T> listener) {
        this.changeListener = listener;
        return this;
    }

    public Setting<T> visibleWhen(BooleanSupplier supplier) {
        if (supplier != null) {
            this.visibility = supplier;
        }
        return this;
    }

    public boolean isVisible() {
        return this.visibility == null || this.visibility.getAsBoolean();
    }
}
