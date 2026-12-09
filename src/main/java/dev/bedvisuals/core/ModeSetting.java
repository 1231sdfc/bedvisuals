package dev.bedvisuals.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ModeSetting extends Setting<String> {
    private final List<String> modes;

    public ModeSetting(String name, String description, String defaultMode, List<String> modes) {
        super(name, description, defaultMode);
        this.modes = new ArrayList<String>(modes);
        if (!this.modes.contains(defaultMode) && !this.modes.isEmpty()) {
            this.value = this.modes.get(0);
        }
    }

    public ModeSetting(String name, String description, String defaultMode, String... modes) {
        this(name, description, defaultMode, Arrays.asList(modes));
    }

    public List<String> getModes() {
        return Collections.unmodifiableList(this.modes);
    }

    public int getIndex() {
        int idx = this.modes.indexOf(this.value);
        return idx < 0 ? 0 : idx;
    }

    public boolean is(String mode) {
        return this.value != null && this.value.equalsIgnoreCase(mode);
    }

    public void cycle() {
        if (this.modes.isEmpty()) {
            return;
        }
        int next = (this.getIndex() + 1) % this.modes.size();
        this.setValue(this.modes.get(next));
    }

    public void cycleBack() {
        if (this.modes.isEmpty()) {
            return;
        }
        int prev = (this.getIndex() - 1 + this.modes.size()) % this.modes.size();
        this.setValue(this.modes.get(prev));
    }

    @Override
    public void setValue(String value) {
        if (value == null) {
            return;
        }
        for (String m : this.modes) {
            if (m.equalsIgnoreCase(value)) {
                super.setValue(m);
                return;
            }
        }
    }

    @Override
    public void setValueSilent(String value) {
        if (value == null) {
            return;
        }
        for (String m : this.modes) {
            if (m.equalsIgnoreCase(value)) {
                super.setValueSilent(m);
                return;
            }
        }
    }
}
