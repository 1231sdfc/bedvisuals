package dev.bedvisuals.core;

import java.util.Locale;

public class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;
    private final String suffix;

    public NumberSetting(String name, String description, double defaultValue, double min, double max, double step, String suffix) {
        super(name, description, defaultValue);
        this.min = min;
        this.max = max;
        this.step = step <= 0.0 ? 0.01 : step;
        this.suffix = suffix == null ? "" : suffix;
    }

    public NumberSetting(String name, String description, double defaultValue, double min, double max, double step) {
        this(name, description, defaultValue, min, max, step, "");
    }

    public double getMin() {
        return this.min;
    }

    public double getMax() {
        return this.max;
    }

    public double getStep() {
        return this.step;
    }

    public String getSuffix() {
        return this.suffix;
    }

    @Override
    public void setValue(Double value) {
        if (value == null) {
            return;
        }
        double clamped = Math.max(this.min, Math.min(this.max, value));
        double snapped = Math.round(clamped / this.step) * this.step;
        snapped = Math.max(this.min, Math.min(this.max, snapped));
        super.setValue(snapped);
    }

    @Override
    public void setValueSilent(Double value) {
        if (value == null) {
            return;
        }
        double clamped = Math.max(this.min, Math.min(this.max, value));
        super.setValueSilent(clamped);
    }

    public float getFloat() {
        return this.value == null ? 0.0F : this.value.floatValue();
    }

    public int getInt() {
        return this.value == null ? 0 : (int) Math.round(this.value);
    }

    public double getDouble() {
        return this.value == null ? 0.0 : this.value;
    }

    public float getNormalized() {
        if (this.max <= this.min) {
            return 0.0F;
        }
        return (float) ((this.getDouble() - this.min) / (this.max - this.min));
    }

    public void setNormalized(float norm) {
        float c = Math.max(0.0F, Math.min(1.0F, norm));
        this.setValue(this.min + (this.max - this.min) * c);
    }

    public String formatValue() {
        double v = this.getDouble();
        if (this.step >= 1.0) {
            return Math.round(v) + this.suffix;
        } else if (this.step >= 0.1) {
            return String.format(Locale.ROOT, "%.1f%s", v, this.suffix);
        } else {
            return String.format(Locale.ROOT, "%.2f%s", v, this.suffix);
        }
    }
}
