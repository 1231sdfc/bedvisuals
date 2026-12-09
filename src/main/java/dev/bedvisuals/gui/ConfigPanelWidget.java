package dev.bedvisuals.gui;

import dev.bedvisuals.core.ConfigManager;
import dev.bedvisuals.core.Lang;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.modules.hud.NotificationsModule;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.SmoothFontRenderer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

public final class ConfigPanelWidget {
    private int x, y, width, height;
    private String nameInput = "";
    private boolean inputFocused = false;
    private float cursorBlink = 0.0F;
    private List<String> configs = new ArrayList<String>();
    private final List<ClickZone> clickZones = new ArrayList<ClickZone>();

    public void setBounds(int x, int y, int width, int height) {
        this.x = x; this.y = y; this.width = width; this.height = height;
    }

    public void refresh() {
        this.configs = ConfigManager.INSTANCE.listConfigs();
    }

    public void unfocus() {
        this.inputFocused = false;
    }

    public boolean isFocused() {
        return this.inputFocused;
    }

    public void render(int mouseX, int mouseY, float dt, float alpha) {
        this.clickZones.clear();
        this.cursorBlink += dt;
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        GuiRenderUtil.drawGlassCard(this.x, this.y, this.width, this.height, 8,
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.CARD_BG_TOP, alpha),
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.CARD_BG_BOTTOM, alpha),
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.CARD_BORDER, alpha), true);

        int pad = 12;
        int colGap = 12;
        int leftW = Math.round((this.width - pad * 2 - colGap) * 0.44F);
        int rightX = this.x + pad + leftW + colGap;
        int rightW = this.width - pad * 2 - leftW - colGap;
        int curY = this.y + pad;

        // Left column: Profile creation & quick actions
        GuiRenderUtil.drawScaledText(Lang.tr("Config Profiles"), this.x + pad, curY, 0.96F,
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);
        curY += 13;
        GuiRenderUtil.drawScaledText(Lang.tr("Active: ") + ConfigManager.INSTANCE.getActiveConfigName(), this.x + pad, curY, 0.78F,
            GuiRenderUtil.multiplyAlpha(accent, alpha), false);
        curY += 15;

        // Input box
        GuiRenderUtil.drawScaledText(Lang.tr("New Config Name"), this.x + pad, curY, 0.74F,
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_SECONDARY, alpha), false);
        curY += 10;
        int inpH = 18;
        GuiRenderUtil.fillRoundedRect(this.x + pad, curY, leftW, inpH, 5,
            GuiRenderUtil.multiplyAlpha(this.inputFocused ? GuiRenderUtil.SEARCH_BG_FOCUS : GuiRenderUtil.SEARCH_BG, alpha));
        GuiRenderUtil.drawRoundedBorder(this.x + pad, curY, leftW, inpH, 5,
            GuiRenderUtil.multiplyAlpha(this.inputFocused ? accent : GuiRenderUtil.CARD_BORDER, alpha));
        String placeholder = this.nameInput.isEmpty() && !this.inputFocused
            ? Lang.tr("Enter profile name...")
            : this.nameInput + (this.inputFocused && ((int) (this.cursorBlink * 2.0F) % 2 == 0) ? "|" : "");
        GuiRenderUtil.drawScaledText(SmoothFontRenderer.trimToWidth(placeholder, leftW - 10, 0.78F), this.x + pad + 5, curY + 5.0F, 0.78F,
            GuiRenderUtil.multiplyAlpha(this.nameInput.isEmpty() && !this.inputFocused ? GuiRenderUtil.TEXT_MUTED : GuiRenderUtil.TEXT_PRIMARY, alpha), false);
        this.clickZones.add(new ClickZone(this.x + pad, curY, leftW, inpH, new Runnable() {
            @Override public void run() { inputFocused = true; }
        }));
        curY += inpH + 8;

        int halfW = (leftW - 6) / 2;
        drawBtn(this.x + pad, curY, halfW, 19, Lang.tr("Save New"), accent, true, mouseX, mouseY, alpha, new Runnable() {
            @Override public void run() {
                if (!nameInput.trim().isEmpty()) {
                    ConfigManager.INSTANCE.save(nameInput.trim());
                    NotificationsModule.pushInfo("Config Saved", ConfigManager.sanitizeName(nameInput));
                    nameInput = "";
                    refresh();
                }
            }
        });
        drawBtn(this.x + pad + halfW + 6, curY, halfW, 19, Lang.tr("Quick-Save"), accent, false, mouseX, mouseY, alpha, new Runnable() {
            @Override public void run() {
                ConfigManager.INSTANCE.save(ConfigManager.INSTANCE.getActiveConfigName());
                NotificationsModule.pushInfo("Config Saved", ConfigManager.INSTANCE.getActiveConfigName());
                refresh();
            }
        });
        curY += 25;

        drawBtn(this.x + pad, curY, halfW, 18, Lang.tr("Copy Code"), accent, false, mouseX, mouseY, alpha, new Runnable() {
            @Override public void run() {
                String code = ConfigManager.INSTANCE.exportToShareCode();
                if (code != null) {
                    GuiScreen.setClipboardString(code);
                    NotificationsModule.pushInfo("Share Code", "Copied BV1 code to clipboard!");
                }
            }
        });
        drawBtn(this.x + pad + halfW + 6, curY, halfW, 18, Lang.tr("Import Code"), accent, false, mouseX, mouseY, alpha, new Runnable() {
            @Override public void run() {
                String clip = GuiScreen.getClipboardString();
                if (ConfigManager.INSTANCE.importFromShareCode(clip)) {
                    NotificationsModule.pushInfo("Share Code", "Imported profile from clipboard!");
                    refresh();
                } else {
                    NotificationsModule.pushInfo("Share Code", "Clipboard has no valid BV1 code");
                }
            }
        });
        curY += 24;

        drawBtn(this.x + pad, curY, leftW, 18, Lang.tr("Reset All"), 0xFFFF4D5E, false, mouseX, mouseY, alpha, new Runnable() {
            @Override public void run() {
                ConfigManager.INSTANCE.resetAllToDefaults();
            }
        });

        // Right column: Saved Configs list
        int ry = this.y + pad;
        GuiRenderUtil.drawScaledText(Lang.tr("Saved Configs"), rightX, ry, 0.90F,
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);
        ry += 15;

        for (final String cfg : this.configs) {
            if (ry + 22 > this.y + this.height - pad) {
                break;
            }
            boolean isActive = cfg.equalsIgnoreCase(ConfigManager.INSTANCE.getActiveConfigName());
            GuiRenderUtil.fillRoundedRect(rightX, ry, rightW, 21, 5,
                GuiRenderUtil.multiplyAlpha(isActive ? GuiRenderUtil.withAlpha(accent, 0.20F) : 0x441B1524, alpha));
            GuiRenderUtil.drawRoundedBorder(rightX, ry, rightW, 21, 5,
                GuiRenderUtil.multiplyAlpha(isActive ? accent : GuiRenderUtil.CARD_BORDER, alpha));

            GuiRenderUtil.drawScaledText(SmoothFontRenderer.trimToWidth(cfg, rightW - 110, 0.80F), rightX + 7, ry + 6.5F, 0.80F,
                GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);

            int bx = rightX + rightW - 30;
            if (!"default".equalsIgnoreCase(cfg)) {
                drawMiniBtn(bx, ry + 4, 26, 13, Lang.tr("Del"), 0xFFFF4D5E, mouseX, mouseY, alpha, new Runnable() {
                    @Override public void run() {
                        ConfigManager.INSTANCE.delete(cfg);
                        refresh();
                    }
                });
                bx -= 30;
            }
            drawMiniBtn(bx, ry + 4, 27, 13, Lang.tr("Save"), accent, mouseX, mouseY, alpha, new Runnable() {
                @Override public void run() {
                    ConfigManager.INSTANCE.save(cfg);
                    NotificationsModule.pushInfo("Config Saved", cfg);
                }
            });
            bx -= 32;
            drawMiniBtn(bx, ry + 4, 29, 13, Lang.tr("Load"), accent, mouseX, mouseY, alpha, new Runnable() {
                @Override public void run() {
                    if (ConfigManager.INSTANCE.load(cfg)) {
                        NotificationsModule.pushInfo("Config Loaded", cfg);
                    }
                }
            });
            ry += 25;
        }
    }

    private void drawBtn(int bx, int by, int bw, int bh, String text, int accent, boolean primary, int mx, int my, float alpha, Runnable action) {
        boolean hov = GuiRenderUtil.isPointInRect(mx, my, bx, by, bw, bh);
        int bg = primary ? (hov ? GuiRenderUtil.lerpColor(accent, 0xFFFFFFFF, 0.14F) : accent)
            : (hov ? GuiRenderUtil.withAlpha(accent, 0.30F) : 0x4E1E1728);
        GuiRenderUtil.fillRoundedRect(bx, by, bw, bh, 5, GuiRenderUtil.multiplyAlpha(bg, alpha));
        if (!primary) {
            GuiRenderUtil.drawRoundedBorder(bx, by, bw, bh, 5, GuiRenderUtil.multiplyAlpha(hov ? accent : GuiRenderUtil.CARD_BORDER, alpha));
        }
        float tw = GuiRenderUtil.getScaledTextWidth(text, 0.78F);
        int tc = primary ? GuiRenderUtil.getContrastTextColor(accent) : GuiRenderUtil.TEXT_PRIMARY;
        GuiRenderUtil.drawScaledText(text, bx + (bw - tw) * 0.5F, by + (bh - 7.0F) * 0.5F, 0.78F, GuiRenderUtil.multiplyAlpha(tc, alpha), false);
        this.clickZones.add(new ClickZone(bx, by, bw, bh, action));
    }

    private void drawMiniBtn(int bx, int by, int bw, int bh, String text, int accent, int mx, int my, float alpha, Runnable action) {
        boolean hov = GuiRenderUtil.isPointInRect(mx, my, bx, by, bw, bh);
        GuiRenderUtil.fillRoundedRect(bx, by, bw, bh, 4, GuiRenderUtil.multiplyAlpha(hov ? GuiRenderUtil.withAlpha(accent, 0.36F) : 0x44241D30, alpha));
        GuiRenderUtil.drawRoundedBorder(bx, by, bw, bh, 4, GuiRenderUtil.multiplyAlpha(hov ? accent : GuiRenderUtil.CARD_BORDER, alpha));
        float tw = GuiRenderUtil.getScaledTextWidth(text, 0.66F);
        GuiRenderUtil.drawScaledText(text, bx + (bw - tw) * 0.5F, by + 3.2F, 0.66F, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);
        this.clickZones.add(new ClickZone(bx, by, bw, bh, action));
    }

    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (button != 0) return false;
        this.inputFocused = false;
        for (ClickZone z : this.clickZones) {
            if (GuiRenderUtil.isPointInRect(mouseX, mouseY, z.x, z.y, z.w, z.h)) {
                z.action.run();
                return true;
            }
        }
        return false;
    }

    public boolean keyTyped(char c, int keyCode) {
        if (!this.inputFocused) return false;
        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RETURN) {
            if (keyCode == Keyboard.KEY_RETURN && !this.nameInput.trim().isEmpty()) {
                ConfigManager.INSTANCE.save(this.nameInput.trim());
                NotificationsModule.pushInfo("Config Saved", ConfigManager.sanitizeName(this.nameInput));
                this.nameInput = "";
                this.refresh();
            }
            this.inputFocused = false;
            return true;
        }
        if (keyCode == Keyboard.KEY_BACK) {
            if (!this.nameInput.isEmpty()) {
                this.nameInput = this.nameInput.substring(0, this.nameInput.length() - 1);
            }
            return true;
        }
        if (c >= 32 && c != 127 && this.nameInput.length() < 24) {
            this.nameInput += c;
            return true;
        }
        return true;
    }

    private static final class ClickZone {
        final int x, y, w, h;
        final Runnable action;
        ClickZone(int x, int y, int w, int h, Runnable action) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.action = action;
        }
    }
}
