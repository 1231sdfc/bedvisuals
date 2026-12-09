package dev.bedvisuals.core;

public class ActionSetting extends Setting<Boolean> {
    private final Runnable action;

    public ActionSetting(String name, String description, Runnable action) {
        super(name, description, Boolean.FALSE);
        this.action = action;
    }

    public void execute() {
        if (this.action != null) {
            this.action.run();
        }
    }
}
