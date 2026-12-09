package dev.bedvisuals.gui;

import dev.bedvisuals.core.ActionSetting;
import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.ColorSetting;
import dev.bedvisuals.core.ConfigManager;
import dev.bedvisuals.core.KeybindManager;
import dev.bedvisuals.core.KeybindSetting;
import dev.bedvisuals.core.Lang;
import dev.bedvisuals.core.ModeSetting;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;
import dev.bedvisuals.core.Setting;
import dev.bedvisuals.core.StringSetting;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.SmoothFontRenderer;
import dev.bedvisuals.render.SmoothShapeRenderer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.lwjgl.input.Keyboard;

public final class InspectorPanelWidget {
    private int x, y, width, height;
    private int settingsY, settingsH;
    private float scroll = 0.0F;
    private float targetScroll = 0.0F;
    private float lastMaxScroll = 0.0F;
    private float cursorBlink = 0.0F;

    private final Map<Object, Float> toggleAnims = new HashMap<Object, Float>();
    private NumberSetting draggingSlider = null;
    private int draggingSliderX, draggingSliderW;
    private ColorSetting draggingHue = null;
    private int draggingHueX, draggingHueW;

    private boolean listeningForModuleBind = false;
    private KeybindSetting listeningKeySetting = null;
    private StringSetting focusedString = null;
    private Module activeModule = null;

    private final List<ClickZone> clickZones = new ArrayList<ClickZone>();

    public void setBounds(int x, int y, int width, int height) {
        this.x = x; this.y = y; this.width = width; this.height = height;
    }

    public void resetScroll() {
        this.scroll = 0.0F;
        this.targetScroll = 0.0F;
        this.lastMaxScroll = 0.0F;
        this.draggingSlider = null;
        this.draggingHue = null;
        this.listeningForModuleBind = false;
        this.listeningKeySetting = null;
        this.focusedString = null;
    }

    public boolean isListeningForKeybind() {
        return this.listeningForModuleBind || this.listeningKeySetting != null;
    }

    public boolean isTextInputFocused() {
        return this.focusedString != null;
    }

    public void cancelKeybind() {
        this.listeningForModuleBind = false;
        this.listeningKeySetting = null;
        this.focusedString = null;
    }

    public void render(final Module mod, boolean hasSearch, int winW, int mouseX, int mouseY, float dt, int accent, float alpha) {
        this.activeModule = mod;
        this.clickZones.clear();
        this.cursorBlink += dt;

        GuiRenderUtil.drawGlassCard(this.x, this.y, this.width, this.height, 8,
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.CARD_INSPECTOR_TOP, alpha),
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.CARD_INSPECTOR_BOTTOM, alpha),
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.lerpColor(GuiRenderUtil.CARD_BORDER_HOVER, accent, 0.35F), alpha), true);

        int pad = 10;
        if (mod == null) {
            String msg = hasSearch ? Lang.tr("No matching modules") : Lang.tr("No modules in category");
            float tw = GuiRenderUtil.getScaledTextWidth(msg, 0.88F);
            GuiRenderUtil.drawScaledText(msg, this.x + (this.width - tw) * 0.5F, this.y + this.height * 0.5F - 4, 0.88F,
                GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_MUTED, alpha), false);
            return;
        }

        // Header: Module title + Toggle
        int toggleW = 32;
        int toggleH = 15;
        int headerY = this.y + pad;
        int toggleX = this.x + this.width - pad - toggleW;
        float titleScale = winW < 450 ? 0.92F : 1.02F;
        String title = SmoothFontRenderer.trimToWidth(Lang.moduleName(mod), Math.max(30, toggleX - (this.x + pad) - 6), titleScale);
        GuiRenderUtil.drawScaledText(title, this.x + pad, headerY + (toggleH - 8.0F * titleScale) * 0.5F + 0.5F, titleScale,
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);

        float modAnim = animateToggle(mod, mod.isEnabled(), dt);
        boolean tHover = GuiRenderUtil.isPointInRect(mouseX, mouseY, toggleX, headerY, toggleW, toggleH);
        GuiRenderUtil.drawToggleSwitch(toggleX, headerY, toggleW, toggleH, modAnim, GuiRenderUtil.multiplyAlpha(accent, alpha), tHover);
        this.clickZones.add(new ClickZone(toggleX - 2, headerY - 2, toggleW + 4, toggleH + 4, new ClickAction() {
            @Override public void run(int mx, int my, int btn) {
                focusedString = null;
                mod.toggle();
            }
        }));

        int curY = headerY + toggleH + 4;
        String desc = Lang.moduleDesc(mod);
        if (desc != null && !desc.isEmpty()) {
            String trimDesc = SmoothFontRenderer.trimToWidth(desc, this.width - pad * 2, 0.72F);
            GuiRenderUtil.drawScaledText(trimDesc, this.x + pad, curY, 0.72F, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_MUTED, alpha), false);
            curY += 10;
        }

        // Bind + Reset row
        int bindRowY = curY + 2;
        String bindLbl = this.listeningForModuleBind ? Lang.tr("Bind: Press key...") : Lang.tr("Bind: ") + KeybindManager.getKeyName(mod.getKeyCode());
        String resetLbl = Lang.tr("Reset");
        float bScale = 0.74F;
        int resetW = Math.max(38, Math.round(GuiRenderUtil.getScaledTextWidth(resetLbl, bScale)) + 12);
        int bindW = Math.min(Math.max(44, this.width - pad * 2 - resetW - 6), Math.round(GuiRenderUtil.getScaledTextWidth(bindLbl, bScale)) + 12);
        int rowH = 13;

        boolean bHover = GuiRenderUtil.isPointInRect(mouseX, mouseY, this.x + pad, bindRowY, bindW, rowH);
        GuiRenderUtil.fillRoundedRect(this.x + pad, bindRowY, bindW, rowH, 5,
            GuiRenderUtil.multiplyAlpha(this.listeningForModuleBind ? GuiRenderUtil.withAlpha(accent, 0.30F) : (bHover ? 0x60261E32 : 0x441B1524), alpha));
        GuiRenderUtil.drawRoundedBorder(this.x + pad, bindRowY, bindW, rowH, 5,
            GuiRenderUtil.multiplyAlpha(this.listeningForModuleBind ? accent : GuiRenderUtil.CARD_BORDER, alpha));
        GuiRenderUtil.drawScaledText(SmoothFontRenderer.trimToWidth(bindLbl, bindW - 8, bScale), this.x + pad + 5, bindRowY + 3.0F, bScale,
            GuiRenderUtil.multiplyAlpha(this.listeningForModuleBind ? accent : GuiRenderUtil.TEXT_SECONDARY, alpha), false);
        this.clickZones.add(new ClickZone(this.x + pad, bindRowY, bindW, rowH, new ClickAction() {
            @Override public void run(int mx, int my, int btn) {
                focusedString = null;
                if (btn == 1) {
                    mod.setKeyCode(-1);
                    listeningForModuleBind = false;
                } else {
                    listeningKeySetting = null;
                    listeningForModuleBind = !listeningForModuleBind;
                }
            }
        }));

        int resetX = this.x + this.width - pad - resetW;
        boolean rHover = GuiRenderUtil.isPointInRect(mouseX, mouseY, resetX, bindRowY, resetW, rowH);
        GuiRenderUtil.fillRoundedRect(resetX, bindRowY, resetW, rowH, 5, GuiRenderUtil.multiplyAlpha(rHover ? 0x66361D28 : 0x44211622, alpha));
        GuiRenderUtil.drawRoundedBorder(resetX, bindRowY, resetW, rowH, 5, GuiRenderUtil.multiplyAlpha(rHover ? accent : GuiRenderUtil.CARD_BORDER, alpha));
        float rtw = GuiRenderUtil.getScaledTextWidth(resetLbl, bScale);
        GuiRenderUtil.drawScaledText(resetLbl, resetX + (resetW - rtw) * 0.5F, bindRowY + 3.0F, bScale,
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_SECONDARY, alpha), false);
        this.clickZones.add(new ClickZone(resetX, bindRowY, resetW, rowH, new ClickAction() {
            @Override public void run(int mx, int my, int btn) {
                mod.resetToDefaults();
            }
        }));

        int dividerY = bindRowY + rowH + 6;
        GuiRenderUtil.fillRoundedRect(this.x + pad, dividerY, this.width - pad * 2, 1, 0.5F, GuiRenderUtil.multiplyAlpha(0x28FFFFFF, alpha));

        this.settingsY = dividerY + 5;
        this.settingsH = Math.max(24, this.y + this.height - pad - this.settingsY);

        // Compute total content height
        List<Setting<?>> visible = new ArrayList<Setting<?>>();
        for (Setting<?> s : mod.getSettings()) {
            if (s.isVisible()) {
                visible.add(s);
            }
        }
        int totalH = 0;
        for (Setting<?> s : visible) {
            totalH += settingHeight(s) + 5;
        }
        this.lastMaxScroll = Math.max(0.0F, totalH - this.settingsH);
        this.targetScroll = Math.max(0.0F, Math.min(this.lastMaxScroll, this.targetScroll));
        this.scroll += (this.targetScroll - this.scroll) * Math.min(1.0F, dt * 16.0F);

        SmoothShapeRenderer.enableScissor(this.x + 2, this.settingsY, this.width - 4, this.settingsH);
        float sy = this.settingsY - this.scroll;
        int innerX = this.x + pad;
        int innerW = this.width - pad * 2;

        for (final Setting<?> s : visible) {
            int sh = settingHeight(s);
            if (sy + sh >= this.settingsY - 4 && sy <= this.settingsY + this.settingsH + 4) {
                renderSetting(s, innerX, Math.round(sy), innerW, sh, mouseX, mouseY, dt, accent, alpha);
            }
            sy += sh + 5;
        }
        SmoothShapeRenderer.disableScissor();
    }

    private int settingHeight(Setting<?> s) {
        if (s instanceof BooleanSetting) return 18;
        if (s instanceof NumberSetting) return 24;
        if (s instanceof ModeSetting) return 20;
        if (s instanceof ColorSetting) return 28;
        if (s instanceof StringSetting) return 26;
        if (s instanceof KeybindSetting) return 18;
        if (s instanceof ActionSetting) return 20;
        return 18;
    }

    private void renderSetting(final Setting<?> s, final int sx, final int sy, final int sw, int sh, int mouseX, int mouseY, float dt, int accent, float alpha) {
        String name = Lang.settingName(s);
        float nScale = 0.78F;

        if (s instanceof BooleanSetting) {
            final BooleanSetting bs = (BooleanSetting) s;
            int tw = 26, th = 12;
            int tx = sx + sw - tw;
            int ty = sy + (sh - th) / 2;
            GuiRenderUtil.drawScaledText(SmoothFontRenderer.trimToWidth(name, sw - tw - 8, nScale), sx, sy + 5.0F, nScale,
                GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);
            float a = animateToggle(bs, bs.isEnabled(), dt);
            boolean hov = GuiRenderUtil.isPointInRect(mouseX, mouseY, tx, ty, tw, th);
            GuiRenderUtil.drawToggleSwitch(tx, ty, tw, th, a, GuiRenderUtil.multiplyAlpha(accent, alpha), hov);
            addClippedZone(sx, sy, sw, sh, new ClickAction() {
                @Override public void run(int mx, int my, int btn) {
                    focusedString = null;
                    bs.toggle();
                }
            });
        } else if (s instanceof NumberSetting) {
            final NumberSetting ns = (NumberSetting) s;
            String val = ns.formatValue();
            float vw = GuiRenderUtil.getScaledTextWidth(val, 0.74F);
            GuiRenderUtil.drawScaledText(SmoothFontRenderer.trimToWidth(name, sw - vw - 8, nScale), sx, sy + 1.0F, nScale,
                GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);
            GuiRenderUtil.drawScaledText(val, sx + sw - vw, sy + 1.2F, 0.74F, GuiRenderUtil.multiplyAlpha(accent, alpha), false);

            int barY = sy + 14;
            int barH = 4;
            float norm = ns.getNormalized();
            GuiRenderUtil.fillRoundedRect(sx, barY, sw, barH, 2.0F, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.SLIDER_TRACK_BG, alpha));
            float fillW = Math.max(4.0F, sw * norm);
            GuiRenderUtil.fillRoundedRect(sx, barY, fillW, barH, 2.0F, GuiRenderUtil.multiplyAlpha(accent, alpha));
            GuiRenderUtil.fillCircle(sx + sw * norm, barY + barH * 0.5F, 3.6F, GuiRenderUtil.multiplyAlpha(0xFFFFFFFF, alpha));

            addClippedZone(sx - 2, barY - 4, sw + 4, barH + 10, new ClickAction() {
                @Override public void run(int mx, int my, int btn) {
                    focusedString = null;
                    draggingSlider = ns;
                    draggingSliderX = sx;
                    draggingSliderW = sw;
                    ns.setNormalized((float) (mx - sx) / Math.max(1, sw));
                }
            });
        } else if (s instanceof ModeSetting) {
            final ModeSetting ms = (ModeSetting) s;
            String val = Lang.mode(ms.getValue());
            float vw = Math.min(sw * 0.52F, GuiRenderUtil.getScaledTextWidth(val, 0.74F) + 12.0F);
            int px = sx + sw - Math.round(vw);
            int py = sy + 2;
            int ph = 15;
            GuiRenderUtil.drawScaledText(SmoothFontRenderer.trimToWidth(name, px - sx - 6, nScale), sx, sy + 5.5F, nScale,
                GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);
            boolean hov = GuiRenderUtil.isPointInRect(mouseX, mouseY, px, py, vw, ph);
            GuiRenderUtil.fillRoundedRect(px, py, vw, ph, 5, GuiRenderUtil.multiplyAlpha(hov ? 0x662B2238 : 0x481D1728, alpha));
            GuiRenderUtil.drawRoundedBorder(px, py, vw, ph, 5, GuiRenderUtil.multiplyAlpha(hov ? accent : GuiRenderUtil.CARD_BORDER, alpha));
            String tv = SmoothFontRenderer.trimToWidth(val, vw - 8, 0.74F);
            float tvw = GuiRenderUtil.getScaledTextWidth(tv, 0.74F);
            GuiRenderUtil.drawScaledText(tv, px + (vw - tvw) * 0.5F, py + 4.0F, 0.74F, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);

            addClippedZone(px, py, Math.round(vw), ph, new ClickAction() {
                @Override public void run(int mx, int my, int btn) {
                    focusedString = null;
                    if (btn == 1) ms.cycleBack(); else ms.cycle();
                }
            });
        } else if (s instanceof ColorSetting) {
            final ColorSetting cs = (ColorSetting) s;
            String syncLbl = cs.isSyncTheme() ? Lang.tr("Sync: ON") : Lang.tr("Sync");
            float swW = GuiRenderUtil.getScaledTextWidth(syncLbl, 0.68F) + 10.0F;
            int syncX = sx + sw - Math.round(swW);
            GuiRenderUtil.drawScaledText(SmoothFontRenderer.trimToWidth(name, syncX - sx - 16, nScale), sx, sy + 1.0F, nScale,
                GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);
            GuiRenderUtil.fillCircle(syncX - 7, sy + 5.0F, 4.0F, GuiRenderUtil.multiplyAlpha(cs.getColor(), alpha));

            boolean sHov = GuiRenderUtil.isPointInRect(mouseX, mouseY, syncX, sy, swW, 11);
            GuiRenderUtil.fillRoundedRect(syncX, sy, swW, 11, 4,
                GuiRenderUtil.multiplyAlpha(cs.isSyncTheme() ? GuiRenderUtil.withAlpha(accent, 0.34F) : (sHov ? 0x55292136 : 0x3A1D1726), alpha));
            GuiRenderUtil.drawRoundedBorder(syncX, sy, swW, 11, 4,
                GuiRenderUtil.multiplyAlpha(cs.isSyncTheme() ? accent : GuiRenderUtil.CARD_BORDER, alpha));
            GuiRenderUtil.drawScaledText(syncLbl, syncX + 5, sy + 2.2F, 0.68F, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);
            addClippedZone(syncX, sy, Math.round(swW), 11, new ClickAction() {
                @Override public void run(int mx, int my, int btn) {
                    cs.setSyncTheme(!cs.isSyncTheme());
                }
            });

            int barY = sy + 16;
            int barH = 6;
            SmoothShapeRenderer.drawRainbowBar(sx, barY, sw, barH, alpha);
            GuiRenderUtil.drawRoundedBorder(sx, barY, sw, barH, 2, GuiRenderUtil.multiplyAlpha(0x55FFFFFF, alpha));
            int c = cs.getColor();
            float[] hsb = Color.RGBtoHSB((c >>> 16) & 0xFF, (c >>> 8) & 0xFF, c & 0xFF, null);
            GuiRenderUtil.fillCircle(sx + hsb[0] * sw, barY + barH * 0.5F, 3.4F, GuiRenderUtil.multiplyAlpha(0xFFFFFFFF, alpha));
            addClippedZone(sx - 2, barY - 2, sw + 4, barH + 4, new ClickAction() {
                @Override public void run(int mx, int my, int btn) {
                    draggingHue = cs;
                    draggingHueX = sx;
                    draggingHueW = sw;
                    updateColorHue(cs, mx, sx, sw);
                }
            });
        } else if (s instanceof StringSetting) {
            final StringSetting ss = (StringSetting) s;
            GuiRenderUtil.drawScaledText(name, sx, sy, 0.74F, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_SECONDARY, alpha), false);
            int bx = sx, by = sy + 10, bw = sw, bh = 14;
            boolean foc = this.focusedString == ss;
            GuiRenderUtil.fillRoundedRect(bx, by, bw, bh, 4, GuiRenderUtil.multiplyAlpha(foc ? GuiRenderUtil.SEARCH_BG_FOCUS : GuiRenderUtil.SEARCH_BG, alpha));
            GuiRenderUtil.drawRoundedBorder(bx, by, bw, bh, 4, GuiRenderUtil.multiplyAlpha(foc ? accent : GuiRenderUtil.CARD_BORDER, alpha));
            String display = ss.getValue() + (foc && ((int) (this.cursorBlink * 2.0F) % 2 == 0) ? "|" : "");
            GuiRenderUtil.drawScaledText(SmoothFontRenderer.trimToWidth(display, bw - 8, 0.74F), bx + 4, by + 3.2F, 0.74F,
                GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);
            addClippedZone(bx, by, bw, bh, new ClickAction() {
                @Override public void run(int mx, int my, int btn) {
                    focusedString = ss;
                }
            });
        } else if (s instanceof KeybindSetting) {
            final KeybindSetting ks = (KeybindSetting) s;
            boolean listen = this.listeningKeySetting == ks;
            String kText = listen ? "..." : KeybindManager.getKeyName(ks.getKeyCode());
            float kw = Math.max(36.0F, GuiRenderUtil.getScaledTextWidth(kText, 0.72F) + 12.0F);
            int kx = sx + sw - Math.round(kw);
            GuiRenderUtil.drawScaledText(SmoothFontRenderer.trimToWidth(name, kx - sx - 6, nScale), sx, sy + 4.5F, nScale,
                GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);
            GuiRenderUtil.fillRoundedRect(kx, sy + 2, kw, 13, 4, GuiRenderUtil.multiplyAlpha(listen ? GuiRenderUtil.withAlpha(accent, 0.32F) : 0x481D1728, alpha));
            GuiRenderUtil.drawRoundedBorder(kx, sy + 2, kw, 13, 4, GuiRenderUtil.multiplyAlpha(listen ? accent : GuiRenderUtil.CARD_BORDER, alpha));
            float ktw = GuiRenderUtil.getScaledTextWidth(kText, 0.72F);
            GuiRenderUtil.drawScaledText(kText, kx + (kw - ktw) * 0.5F, sy + 5.0F, 0.72F,
                GuiRenderUtil.multiplyAlpha(listen ? accent : GuiRenderUtil.TEXT_PRIMARY, alpha), false);
            addClippedZone(kx, sy + 2, Math.round(kw), 13, new ClickAction() {
                @Override public void run(int mx, int my, int btn) {
                    listeningForModuleBind = false;
                    listeningKeySetting = (listeningKeySetting == ks) ? null : ks;
                }
            });
        } else if (s instanceof ActionSetting) {
            final ActionSetting as = (ActionSetting) s;
            boolean hov = GuiRenderUtil.isPointInRect(mouseX, mouseY, sx, sy + 1, sw, 17);
            GuiRenderUtil.fillRoundedRect(sx, sy + 1, sw, 17, 5,
                GuiRenderUtil.multiplyAlpha(hov ? GuiRenderUtil.withAlpha(accent, 0.34F) : 0x50221A2E, alpha));
            GuiRenderUtil.drawRoundedBorder(sx, sy + 1, sw, 17, 5, GuiRenderUtil.multiplyAlpha(hov ? accent : GuiRenderUtil.CARD_BORDER, alpha));
            float tw = GuiRenderUtil.getScaledTextWidth(name, 0.80F);
            GuiRenderUtil.drawScaledText(name, sx + (sw - tw) * 0.5F, sy + 5.5F, 0.80F,
                GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);
            addClippedZone(sx, sy + 1, sw, 17, new ClickAction() {
                @Override public void run(int mx, int my, int btn) {
                    as.execute();
                }
            });
        }
    }

    private void addClippedZone(int rx, int ry, int rw, int rh, ClickAction action) {
        int top = Math.max(ry, this.settingsY);
        int bot = Math.min(ry + rh, this.settingsY + this.settingsH);
        if (bot > top) {
            this.clickZones.add(new ClickZone(rx, top, rw, bot - top, action));
        }
    }

    private float animateToggle(Object key, boolean on, float dt) {
        Float prev = this.toggleAnims.get(key);
        float cur = prev == null ? (on ? 1.0F : 0.0F) : prev;
        cur += ((on ? 1.0F : 0.0F) - cur) * Math.min(1.0F, dt * 18.0F);
        this.toggleAnims.put(key, cur);
        return cur;
    }

    private static void updateColorHue(ColorSetting cs, int mouseX, int sx, int sw) {
        float h = Math.max(0.0F, Math.min(0.999F, (float) (mouseX - sx) / Math.max(1, sw)));
        cs.setValue(Color.HSBtoRGB(h, 0.82F, 1.0F) | 0xFF000000);
    }

    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (this.listeningForModuleBind && this.activeModule != null && button >= 2) {
            this.activeModule.setKeyCode(KeybindManager.encodeMouseButton(button));
            this.listeningForModuleBind = false;
            return true;
        }
        if (this.listeningKeySetting != null && button >= 2) {
            this.listeningKeySetting.setKeyCode(KeybindManager.encodeMouseButton(button));
            this.listeningKeySetting = null;
            return true;
        }
        for (int i = this.clickZones.size() - 1; i >= 0; i--) {
            ClickZone z = this.clickZones.get(i);
            if (GuiRenderUtil.isPointInRect(mouseX, mouseY, z.x, z.y, z.w, z.h)) {
                z.action.run(mouseX, mouseY, button);
                return true;
            }
        }
        this.focusedString = null;
        return false;
    }

    public void mouseDragged(int mouseX) {
        if (this.draggingSlider != null) {
            this.draggingSlider.setNormalized((float) (mouseX - this.draggingSliderX) / Math.max(1, this.draggingSliderW));
        } else if (this.draggingHue != null) {
            updateColorHue(this.draggingHue, mouseX, this.draggingHueX, this.draggingHueW);
        }
    }

    public void mouseReleased() {
        this.draggingSlider = null;
        this.draggingHue = null;
    }

    public boolean mouseScrolled(int mouseX, int mouseY, int dWheel) {
        if (!GuiRenderUtil.isPointInRect(mouseX, mouseY, this.x, this.settingsY, this.width, this.settingsH) || dWheel == 0) {
            return false;
        }
        this.targetScroll = Math.max(0.0F, Math.min(this.lastMaxScroll, this.targetScroll - (dWheel > 0 ? 22.0F : -22.0F)));
        return true;
    }

    public boolean keyTyped(char typedChar, int keyCode) {
        if (this.listeningForModuleBind && this.activeModule != null) {
            if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_BACK || keyCode == Keyboard.KEY_DELETE) {
                this.activeModule.setKeyCode(-1);
            } else if (KeybindManager.isValidCode(keyCode)) {
                this.activeModule.setKeyCode(keyCode);
            }
            this.listeningForModuleBind = false;
            ConfigManager.INSTANCE.markDirty();
            return true;
        }
        if (this.listeningKeySetting != null) {
            if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_BACK) {
                this.listeningKeySetting.setKeyCode(-1);
            } else if (KeybindManager.isValidCode(keyCode)) {
                this.listeningKeySetting.setKeyCode(keyCode);
            }
            this.listeningKeySetting = null;
            return true;
        }
        if (this.focusedString != null) {
            if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_ESCAPE) {
                this.focusedString = null;
                return true;
            }
            String cur = this.focusedString.getValue();
            if (keyCode == Keyboard.KEY_BACK) {
                if (!cur.isEmpty()) {
                    this.focusedString.setValue(cur.substring(0, cur.length() - 1));
                }
                return true;
            }
            if (typedChar >= 32 && typedChar != 127) {
                this.focusedString.setValue(cur + typedChar);
                return true;
            }
        }
        return false;
    }

    private interface ClickAction {
        void run(int mx, int my, int btn);
    }

    private static final class ClickZone {
        final int x, y, w, h;
        final ClickAction action;
        ClickZone(int x, int y, int w, int h, ClickAction action) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.action = action;
        }
    }
}
