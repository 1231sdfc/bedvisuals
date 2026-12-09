package dev.bedvisuals.gui;

import dev.bedvisuals.core.KeybindManager;
import dev.bedvisuals.core.Lang;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.SmoothFontRenderer;
import dev.bedvisuals.render.SmoothShapeRenderer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class ModuleListWidget {
    private int x, y, width, height;
    private float scroll = 0.0F;
    private float targetScroll = 0.0F;
    private float lastMaxScroll = 0.0F;
    private final Map<Object, Float> toggleAnims = new HashMap<Object, Float>();
    private final List<ClickZone> clickZones = new ArrayList<ClickZone>();
    private final List<ClickZone> rmbZones = new ArrayList<ClickZone>();

    public void setBounds(int x, int y, int width, int height) {
        this.x = x; this.y = y; this.width = width; this.height = height;
    }

    public void resetScroll() {
        this.scroll = 0.0F;
        this.targetScroll = 0.0F;
        this.lastMaxScroll = 0.0F;
    }

    public void render(
        List<Module> modules,
        Module selectedModule,
        boolean showHudEditorBtn,
        Runnable onOpenHudEditor,
        final Consumer<Module> onSelectModule,
        int winW,
        int mouseX,
        int mouseY,
        float dt,
        int accent,
        float alpha
    ) {
        this.clickZones.clear();
        this.rmbZones.clear();

        int cardGap = 6;
        int cardH = Math.max(26, Math.min(34, (this.height - cardGap * 5) / 6));
        int hudBtnH = showHudEditorBtn ? 24 : 0;
        int listTop = this.y;

        if (showHudEditorBtn) {
            boolean btnHover = GuiRenderUtil.isPointInRect(mouseX, mouseY, this.x, this.y, this.width, hudBtnH);
            GuiRenderUtil.drawRoundedGlow(this.x, this.y, this.width, hudBtnH, 7, accent, 3.5F, (btnHover ? 0.36F : 0.22F) * alpha);
            int bg = btnHover ? GuiRenderUtil.lerpColor(accent, 0xFFFFFFFF, 0.14F) : accent;
            GuiRenderUtil.fillRoundedRect(this.x, this.y, this.width, hudBtnH, 7, GuiRenderUtil.multiplyAlpha(bg, alpha));
            String btnLabel = Lang.tr("Open HUD Editor");
            float bScale = 0.88F;
            float tw = GuiRenderUtil.getScaledTextWidth(btnLabel, bScale);
            GuiRenderUtil.drawScaledText(btnLabel, this.x + (this.width - tw) * 0.5F, this.y + (hudBtnH - 8.0F * bScale) * 0.5F + 0.5F,
                bScale, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.getContrastTextColor(accent), alpha), false);
            this.clickZones.add(new ClickZone(this.x, this.y, this.width, hudBtnH, onOpenHudEditor));
            listTop = this.y + hudBtnH + cardGap;
        }

        int listH = Math.max(30, this.y + this.height - listTop);
        int totalH = modules.isEmpty() ? 0 : modules.size() * cardH + (modules.size() - 1) * cardGap;
        this.lastMaxScroll = Math.max(0.0F, totalH - listH);
        this.targetScroll = Math.max(0.0F, Math.min(this.lastMaxScroll, this.targetScroll));
        this.scroll += (this.targetScroll - this.scroll) * Math.min(1.0F, dt * 16.0F);

        SmoothShapeRenderer.enableScissor(this.x - 4, listTop - 2, this.width + 8, listH + 4);
        int padX = 9;
        int toggleW = 30;
        int toggleH = 14;

        for (int i = 0; i < modules.size(); i++) {
            final Module mod = modules.get(i);
            int cy = Math.round(listTop + i * (cardH + cardGap) - this.scroll);
            if (cy + cardH < listTop - 4 || cy > listTop + listH + 4) {
                continue;
            }
            boolean inClip = mouseY >= listTop && mouseY <= listTop + listH;
            boolean isSelected = mod == selectedModule;
            boolean cardHover = inClip && GuiRenderUtil.isPointInRect(mouseX, mouseY, this.x, cy, this.width, cardH);

            int topCol = cardHover ? 0xCC241C2B : GuiRenderUtil.CARD_BG_TOP;
            int botCol = cardHover ? 0xDC191320 : GuiRenderUtil.CARD_BG_BOTTOM;
            int borderCol = isSelected ? GuiRenderUtil.lerpColor(GuiRenderUtil.CARD_BORDER_HOVER, accent, 0.52F)
                : (cardHover ? GuiRenderUtil.CARD_BORDER_HOVER : GuiRenderUtil.CARD_BORDER);

            GuiRenderUtil.drawGlassCard(this.x, cy, this.width, cardH, 7,
                GuiRenderUtil.multiplyAlpha(topCol, alpha),
                GuiRenderUtil.multiplyAlpha(botCol, alpha),
                GuiRenderUtil.multiplyAlpha(borderCol, alpha), true);

            if (mod.isEnabled()) {
                int barH = Math.max(10, cardH - 12);
                GuiRenderUtil.fillRoundedRect(this.x + 3, cy + (cardH - barH) * 0.5F, 2, barH, 1, GuiRenderUtil.multiplyAlpha(accent, alpha));
            }

            int toggleX = this.x + this.width - padX - toggleW;
            int toggleY = cy + (cardH - toggleH) / 2;

            int keySpace = 0;
            if (KeybindManager.isValidCode(mod.getKeyCode())) {
                String kStr = KeybindManager.getKeyName(mod.getKeyCode());
                float kScale = 0.66F;
                int kW = Math.round(GuiRenderUtil.getScaledTextWidth(kStr, kScale)) + 8;
                int kH = 11;
                int kX = toggleX - 5 - kW;
                int kY = cy + (cardH - kH) / 2;
                if (kX > this.x + padX + 46) {
                    GuiRenderUtil.fillRoundedRect(kX, kY, kW, kH, 4, GuiRenderUtil.multiplyAlpha(0x55241D2E, alpha));
                    GuiRenderUtil.drawRoundedBorder(kX, kY, kW, kH, 4, GuiRenderUtil.multiplyAlpha(0x40FFFFFF, alpha));
                    GuiRenderUtil.drawScaledText(kStr, kX + 4, kY + 2.2F, kScale, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_MUTED, alpha), false);
                    keySpace = kW + 6;
                }
            }

            int starX = this.x + padX + (mod.isEnabled() ? 3 : 0);
            int starY = cy + (cardH - 9) / 2;
            boolean starHover = inClip && GuiRenderUtil.isPointInRect(mouseX, mouseY, starX - 2, starY - 2, 13, 13);
            String starGlyph = mod.isFavorite() ? "★" : "☆";
            int starCol = mod.isFavorite() ? 0xFFFFD452 : (starHover ? accent : 0x557D879A);
            GuiRenderUtil.drawScaledText(starGlyph, starX, starY + 0.5F, 0.85F, GuiRenderUtil.multiplyAlpha(starCol, alpha), false);

            float nameScale = winW < 450 ? 0.82F : 0.90F;
            int nameX = starX + 12;
            int maxNameW = Math.max(24, toggleX - keySpace - nameX - 5);
            String label = SmoothFontRenderer.trimToWidth(Lang.moduleName(mod), maxNameW, nameScale);
            GuiRenderUtil.drawScaledText(label, nameX, cy + (cardH - 8.0F * nameScale) * 0.5F + 0.5F, nameScale,
                GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);

            float anim = this.animateToggle(mod, mod.isEnabled(), dt);
            boolean tHover = inClip && GuiRenderUtil.isPointInRect(mouseX, mouseY, toggleX, toggleY, toggleW, toggleH);
            GuiRenderUtil.drawToggleSwitch(toggleX, toggleY, toggleW, toggleH, anim, GuiRenderUtil.multiplyAlpha(accent, alpha), tHover);

            this.addClipped(this.clickZones, starX - 2, starY - 2, 13, 13, listTop, listTop + listH, new Runnable() {
                @Override public void run() { mod.toggleFavorite(); }
            });
            this.addClipped(this.clickZones, toggleX - 2, toggleY - 2, toggleW + 4, toggleH + 4, listTop, listTop + listH, new Runnable() {
                @Override public void run() { mod.toggle(); }
            });
            this.addClipped(this.clickZones, this.x, cy, this.width, cardH, listTop, listTop + listH, new Runnable() {
                @Override public void run() { onSelectModule.accept(mod); }
            });
            this.addClipped(this.rmbZones, this.x, cy, this.width, cardH, listTop, listTop + listH, new Runnable() {
                @Override public void run() { mod.toggle(); }
            });
        }
        SmoothShapeRenderer.disableScissor();
    }

    private void addClipped(List<ClickZone> target, int rx, int ry, int rw, int rh, int clipTop, int clipBot, Runnable action) {
        int top = Math.max(ry, clipTop);
        int bot = Math.min(ry + rh, clipBot);
        if (bot > top) {
            target.add(new ClickZone(rx, top, rw, bot - top, action));
        }
    }

    private float animateToggle(Object key, boolean targetOn, float dt) {
        Float prev = this.toggleAnims.get(key);
        float cur = prev == null ? (targetOn ? 1.0F : 0.0F) : prev;
        float t = targetOn ? 1.0F : 0.0F;
        cur += (t - cur) * Math.min(1.0F, dt * 18.0F);
        this.toggleAnims.put(key, cur);
        return cur;
    }

    public boolean mouseClicked(int mouseX, int mouseY, int button) {
        if (button == 1) {
            for (ClickZone z : this.rmbZones) {
                if (GuiRenderUtil.isPointInRect(mouseX, mouseY, z.x, z.y, z.w, z.h)) {
                    z.action.run();
                    return true;
                }
            }
            return false;
        }
        if (button == 0) {
            for (ClickZone z : this.clickZones) {
                if (GuiRenderUtil.isPointInRect(mouseX, mouseY, z.x, z.y, z.w, z.h)) {
                    z.action.run();
                    return true;
                }
            }
        }
        return false;
    }

    public boolean mouseScrolled(int mouseX, int mouseY, int dWheel) {
        if (!GuiRenderUtil.isPointInRect(mouseX, mouseY, this.x, this.y, this.width, this.height) || dWheel == 0) {
            return false;
        }
        this.targetScroll = Math.max(0.0F, Math.min(this.lastMaxScroll, this.targetScroll - (dWheel > 0 ? 22.0F : -22.0F)));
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
