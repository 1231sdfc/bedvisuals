package dev.bedvisuals.core;

import net.minecraft.client.Minecraft;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public final class KeybindManager {
    public static final KeybindManager INSTANCE = new KeybindManager();
    public static final int MOUSE_OFFSET = 1000;
    private final boolean[] prevKeyStates = new boolean[256];
    private final boolean[] prevMouseStates = new boolean[16];

    private KeybindManager() {
    }

    public static boolean isValidCode(int code) {
        return code > 0 && code != Keyboard.KEY_ESCAPE;
    }

    public static int encodeMouseButton(int button) {
        return MOUSE_OFFSET + button;
    }

    public static boolean isMouseCode(int code) {
        return code >= MOUSE_OFFSET && code < MOUSE_OFFSET + 16;
    }

    public static boolean isKeyDown(int code) {
        if (!isValidCode(code)) {
            return false;
        }
        try {
            if (isMouseCode(code)) {
                int btn = code - MOUSE_OFFSET;
                return Mouse.isCreated() && btn < Mouse.getButtonCount() && Mouse.isButtonDown(btn);
            }
            return Keyboard.isCreated() && code < Keyboard.KEYBOARD_SIZE && Keyboard.isKeyDown(code);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static String getKeyName(int code) {
        if (!isValidCode(code)) {
            return Lang.tr("None");
        }
        if (isMouseCode(code)) {
            int btn = code - MOUSE_OFFSET;
            switch (btn) {
                case 0: return "LMB";
                case 1: return "RMB";
                case 2: return "MMB";
                default: return "MB" + (btn + 1);
            }
        }
        String name = Keyboard.getKeyName(code);
        if (name == null || name.isEmpty()) {
            return "KEY_" + code;
        }
        if ("RSHIFT".equalsIgnoreCase(name)) return "RSHIFT";
        if ("LSHIFT".equalsIgnoreCase(name)) return "LSHIFT";
        if ("RCONTROL".equalsIgnoreCase(name)) return "RCTRL";
        if ("LCONTROL".equalsIgnoreCase(name)) return "LCTRL";
        return name.toUpperCase();
    }

    public void tick(Minecraft mc) {
        if (mc == null || mc.thePlayer == null || mc.currentScreen != null) {
            this.syncStates();
            return;
        }
        for (Module mod : ModuleManager.INSTANCE.getModules()) {
            int code = mod.getKeyCode();
            if (!isValidCode(code)) {
                continue;
            }
            boolean down = isKeyDown(code);
            boolean wasDown = this.getPrevState(code);
            if (down && !wasDown) {
                mod.toggle();
            }
        }
        this.syncStates();
    }

    private boolean getPrevState(int code) {
        if (isMouseCode(code)) {
            int b = code - MOUSE_OFFSET;
            return b >= 0 && b < this.prevMouseStates.length && this.prevMouseStates[b];
        }
        return code >= 0 && code < this.prevKeyStates.length && this.prevKeyStates[code];
    }

    private void syncStates() {
        try {
            if (Keyboard.isCreated()) {
                for (int i = 0; i < this.prevKeyStates.length; i++) {
                    this.prevKeyStates[i] = Keyboard.isKeyDown(i);
                }
            }
            if (Mouse.isCreated()) {
                int count = Math.min(this.prevMouseStates.length, Mouse.getButtonCount());
                for (int i = 0; i < count; i++) {
                    this.prevMouseStates[i] = Mouse.isButtonDown(i);
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
