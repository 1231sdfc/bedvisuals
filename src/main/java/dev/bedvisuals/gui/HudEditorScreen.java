package dev.bedvisuals.gui;

import dev.bedvisuals.core.ConfigManager;
import dev.bedvisuals.core.Lang;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.ModuleManager;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.modules.hud.HudModule;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.SmoothShapeRenderer;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

public class HudEditorScreen extends GuiScreen {
    private static final float SNAP_THRESHOLD = 5.0F;
    private final GuiScreen parent;

    private HudModule draggingModule = null;
    private HudModule resizingModule = null;
    private HudModule selectedModule = null;
    private float dragOffX, dragOffY;
    private float resizeStartX, resizeStartScale;
    private boolean snapEnabled = true;
    private Float guideX = null;
    private Float guideY = null;

    private final Deque<Map<HudModule, float[]>> undoStack = new ArrayDeque<Map<HudModule, float[]>>();
    private final List<ToolbarBtn> toolbarBtns = new ArrayList<ToolbarBtn>();

    public HudEditorScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void onGuiClosed() {
        ConfigManager.INSTANCE.saveIfDirty();
        super.onGuiClosed();
    }

    private List<HudModule> getDraggableHudModules() {
        List<HudModule> out = new ArrayList<HudModule>();
        for (Module m : ModuleManager.INSTANCE.getModules()) {
            if (m instanceof HudModule && m.isEnabled() && ((HudModule) m).isDraggable()) {
                out.add((HudModule) m);
            }
        }
        return out;
    }

    private void pushUndoSnapshot() {
        Map<HudModule, float[]> snap = new HashMap<HudModule, float[]>();
        for (HudModule hm : this.getDraggableHudModules()) {
            snap.put(hm, new float[]{hm.getHudX(), hm.getHudY(), hm.getHudScale()});
        }
        this.undoStack.push(snap);
        while (this.undoStack.size() > 24) {
            this.undoStack.removeLast();
        }
    }

    private void performUndo() {
        if (this.undoStack.isEmpty()) {
            return;
        }
        Map<HudModule, float[]> snap = this.undoStack.pop();
        for (Map.Entry<HudModule, float[]> e : snap.entrySet()) {
            HudModule hm = e.getKey();
            float[] v = e.getValue();
            hm.setHudX(v[0]);
            hm.setHudY(v[1]);
            hm.setHudScale(v[2]);
        }
        ConfigManager.INSTANCE.markDirty();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        ThemeManager.INSTANCE.tickAnimation(0.016F);
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        SmoothShapeRenderer.fillSolid(0, 0, this.width, this.height, 0x6209060E);

        // Alignment grid while dragging
        if (this.draggingModule != null) {
            for (int gx = 32; gx < this.width; gx += 32) {
                SmoothShapeRenderer.fillSolid(gx, 0, 1, this.height, 0x16FFFFFF);
            }
            for (int gy = 32; gy < this.height; gy += 32) {
                SmoothShapeRenderer.fillSolid(0, gy, this.width, 1, 0x16FFFFFF);
            }
            SmoothShapeRenderer.fillSolid(this.width / 2.0F, 0, 1, this.height, GuiRenderUtil.withAlpha(accent, 0.25F));
            SmoothShapeRenderer.fillSolid(0, this.height / 2.0F, this.width, 1, GuiRenderUtil.withAlpha(accent, 0.25F));
        }

        List<HudModule> mods = this.getDraggableHudModules();
        HudModule hovered = findHovered(mods, mouseX, mouseY);

        for (HudModule hm : mods) {
            hm.clampToScreen(this.width, this.height);
            hm.renderPositioned(partialTicks, true);

            boolean isDrag = hm == this.draggingModule;
            boolean isRes = hm == this.resizingModule;
            boolean isHov = hm == hovered || hm == this.selectedModule;
            if (isDrag || isRes || isHov) {
                float mx = hm.getHudX();
                float my = hm.getHudY();
                float mw = hm.getScaledWidth();
                float mh = hm.getScaledHeight();
                GuiRenderUtil.drawRoundedBorder(mx - 2, my - 2, mw + 4, mh + 4, 6,
                    (isDrag || isRes) ? accent : GuiRenderUtil.withAlpha(accent, 0.72F));

                float hx = mx + mw + 1;
                float hy = my + mh + 1;
                boolean hHov = isRes || isNearHandle(hm, mouseX, mouseY);
                GuiRenderUtil.fillCircle(hx, hy, hHov ? 4.2F : 3.2F, hHov ? 0xFFFFFFFF : accent);

                String tag = Lang.moduleName(hm) + "  " + String.format(Locale.ROOT, "%.2fx", hm.getHudScale())
                    + " (" + Math.round(mx) + ", " + Math.round(my) + ")";
                float tw = GuiRenderUtil.getScaledTextWidth(tag, 0.72F) + 10;
                float tx = Math.max(4, Math.min(this.width - tw - 4, mx));
                float ty = my > 22 ? my - 16 : my + mh + 5;
                GuiRenderUtil.fillRoundedRect(tx, ty, tw, 12, 4, 0xCC120D18);
                GuiRenderUtil.drawRoundedBorder(tx, ty, tw, 12, 4, GuiRenderUtil.withAlpha(accent, 0.55F));
                GuiRenderUtil.drawScaledText(tag, tx + 5, ty + 2.8F, 0.72F, GuiRenderUtil.TEXT_PRIMARY, false);
            }
        }

        if (this.draggingModule != null) {
            if (this.guideX != null) {
                SmoothShapeRenderer.fillSolid(this.guideX, 0, 1, this.height, GuiRenderUtil.withAlpha(accent, 0.78F));
            }
            if (this.guideY != null) {
                SmoothShapeRenderer.fillSolid(0, this.guideY, this.width, 1, GuiRenderUtil.withAlpha(accent, 0.78F));
            }
        }

        renderTopToolbar(mouseX, mouseY, accent);
    }

    private void renderTopToolbar(int mouseX, int mouseY, int accent) {
        this.toolbarBtns.clear();
        String[] labels = new String[]{
            this.snapEnabled ? Lang.tr("Snap: ON") : Lang.tr("Snap: OFF"),
            Lang.tr("Undo"),
            Lang.tr("Reset"),
            Lang.tr("Done")
        };
        float totalW = 12;
        float[] ws = new float[labels.length];
        for (int i = 0; i < labels.length; i++) {
            ws[i] = Math.max(46, GuiRenderUtil.getScaledTextWidth(labels[i], 0.78F) + 14);
            totalW += ws[i] + 5;
        }
        float barX = (this.width - totalW) * 0.5F;
        float barY = 8;
        float barH = 22;

        GuiRenderUtil.drawGlassCard(barX, barY, totalW, barH, 8, 0xCC17121E, 0xDA0E0A14, GuiRenderUtil.withAlpha(accent, 0.45F), true);

        float cx = barX + 6;
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            boolean primary = i == 3;
            boolean hov = GuiRenderUtil.isPointInRect(mouseX, mouseY, cx, barY + 3, ws[i], barH - 6);
            int bg = primary ? (hov ? GuiRenderUtil.lerpColor(accent, 0xFFFFFFFF, 0.14F) : accent)
                : (hov ? GuiRenderUtil.withAlpha(accent, 0.30F) : 0x44221A2E);
            GuiRenderUtil.fillRoundedRect(cx, barY + 3, ws[i], barH - 6, 5, bg);
            float tw = GuiRenderUtil.getScaledTextWidth(labels[i], 0.78F);
            int tc = primary ? GuiRenderUtil.getContrastTextColor(accent) : GuiRenderUtil.TEXT_PRIMARY;
            GuiRenderUtil.drawScaledText(labels[i], cx + (ws[i] - tw) * 0.5F, barY + 7.2F, 0.78F, tc, false);
            this.toolbarBtns.add(new ToolbarBtn(cx, barY + 3, ws[i], barH - 6, new Runnable() {
                @Override public void run() {
                    if (idx == 0) snapEnabled = !snapEnabled;
                    else if (idx == 1) performUndo();
                    else if (idx == 2) {
                        pushUndoSnapshot();
                        for (HudModule hm : getDraggableHudModules()) {
                            hm.resetPosition();
                            hm.clampToScreen(width, height);
                        }
                    } else {
                        mc.displayGuiScreen(parent);
                    }
                }
            }));
            cx += ws[i] + 5;
        }
    }

    private HudModule findHovered(List<HudModule> mods, int mx, int my) {
        for (int i = mods.size() - 1; i >= 0; i--) {
            HudModule hm = mods.get(i);
            if (GuiRenderUtil.isPointInRect(mx, my, hm.getHudX() - 2, hm.getHudY() - 2, hm.getScaledWidth() + 4, hm.getScaledHeight() + 4)) {
                return hm;
            }
        }
        return null;
    }

    private boolean isNearHandle(HudModule hm, int mx, int my) {
        float dx = mx - (hm.getHudX() + hm.getScaledWidth() + 1);
        float dy = my - (hm.getHudY() + hm.getScaledHeight() + 1);
        return dx * dx + dy * dy <= 49.0F;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton != 0) return;

        for (ToolbarBtn b : this.toolbarBtns) {
            if (GuiRenderUtil.isPointInRect(mouseX, mouseY, b.x, b.y, b.w, b.h)) {
                b.action.run();
                return;
            }
        }

        List<HudModule> mods = this.getDraggableHudModules();
        for (int i = mods.size() - 1; i >= 0; i--) {
            HudModule hm = mods.get(i);
            if (isNearHandle(hm, mouseX, mouseY)) {
                this.pushUndoSnapshot();
                this.resizingModule = hm;
                this.selectedModule = hm;
                this.resizeStartX = mouseX;
                this.resizeStartScale = hm.getHudScale();
                return;
            }
        }
        HudModule hit = findHovered(mods, mouseX, mouseY);
        if (hit != null) {
            this.pushUndoSnapshot();
            this.draggingModule = hit;
            this.selectedModule = hit;
            this.dragOffX = mouseX - hit.getHudX();
            this.dragOffY = mouseY - hit.getHudY();
        } else {
            this.selectedModule = null;
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        if (this.resizingModule != null) {
            float delta = (mouseX - this.resizeStartX) / Math.max(40.0F, this.resizingModule.getWidth());
            this.resizingModule.setHudScale(this.resizeStartScale + delta);
            this.resizingModule.clampToScreen(this.width, this.height);
            return;
        }
        if (this.draggingModule != null) {
            float nx = mouseX - this.dragOffX;
            float ny = mouseY - this.dragOffY;
            this.guideX = null;
            this.guideY = null;

            if (this.snapEnabled) {
                float mw = this.draggingModule.getScaledWidth();
                float mh = this.draggingModule.getScaledHeight();
                float centerX = this.width * 0.5F;
                float centerY = this.height * 0.5F;
                if (Math.abs((nx + mw * 0.5F) - centerX) <= SNAP_THRESHOLD) {
                    nx = centerX - mw * 0.5F;
                    this.guideX = centerX;
                }
                if (Math.abs((ny + mh * 0.5F) - centerY) <= SNAP_THRESHOLD) {
                    ny = centerY - mh * 0.5F;
                    this.guideY = centerY;
                }
                // Snap to other HUD modules
                for (HudModule other : this.getDraggableHudModules()) {
                    if (other == this.draggingModule) continue;
                    if (Math.abs(nx - other.getHudX()) <= SNAP_THRESHOLD) {
                        nx = other.getHudX();
                        this.guideX = other.getHudX();
                    }
                    if (Math.abs(ny - other.getHudY()) <= SNAP_THRESHOLD) {
                        ny = other.getHudY();
                        this.guideY = other.getHudY();
                    }
                }
            }
            this.draggingModule.setHudX(nx);
            this.draggingModule.setHudY(ny);
            this.draggingModule.clampToScreen(this.width, this.height);
            ConfigManager.INSTANCE.markDirty();
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        this.draggingModule = null;
        this.resizingModule = null;
        this.guideX = null;
        this.guideY = null;
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_Z && isCtrlKeyDown()) {
            this.performUndo();
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            this.mc.displayGuiScreen(this.parent);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    private static final class ToolbarBtn {
        final float x, y, w, h;
        final Runnable action;
        ToolbarBtn(float x, float y, float w, float h, Runnable action) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.action = action;
        }
    }
}
