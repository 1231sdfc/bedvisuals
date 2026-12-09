package dev.bedvisuals.gui;

import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.ConfigManager;
import dev.bedvisuals.core.Lang;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.ModuleManager;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.modules.visuals.ClickGuiModule;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.SmoothFontRenderer;
import dev.bedvisuals.render.SmoothShapeRenderer;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * Alternative Lunar/FrostVisuals Sidebar + Card Grid ClickGUI with slide-in Inspector drawer.
 */
public class SidebarGridScreen extends GuiScreen {
    private static final String[] TAB_LABELS = new String[]{"Visuals", "Cosmetics", "HUD", "World", "Configs"};
    private static final String[] TAB_ICONS = new String[]{"◉", "✦", "▣", "⚡", "⚙"};
    private static final int TAB_CONFIGS = 4;
    private static int activeTab = 0;

    private final InspectorPanelWidget inspectorDrawer = new InspectorPanelWidget();
    private final ConfigPanelWidget configPanelWidget = new ConfigPanelWidget();
    private Module drawerModule = null;
    private float drawerAnim = 0.0F;
    private long lastFrameNanos = System.nanoTime();
    private float openProgress = 0.0F;
    private float gridScroll = 0.0F;
    private float gridTargetScroll = 0.0F;
    private float lastMaxScroll = 0.0F;
    private String searchQuery = "";
    private boolean searchFocused = false;
    private float cursorBlink = 0.0F;
    private final Map<Object, Float> toggleAnims = new HashMap<Object, Float>();

    private int winX, winY, winW, winH, sideW, mainX, mainW, headerH, bodyY, bodyH;
    private int searchX, searchY, searchW, searchH;
    private int drawerX, drawerW;
    private final List<ClickZone> clickZones = new ArrayList<ClickZone>();

    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);
        this.lastFrameNanos = System.nanoTime();
        if (activeTab == TAB_CONFIGS) {
            this.configPanelWidget.refresh();
        }
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        this.inspectorDrawer.cancelKeybind();
        this.searchFocused = false;
        this.configPanelWidget.unfocus();
        ConfigManager.INSTANCE.saveIfDirty();
        super.onGuiClosed();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private Category getActiveCategory() {
        switch (activeTab) {
            case 1: return Category.COSMETICS;
            case 2: return Category.HUD;
            case 3: return Category.WORLD;
            default: return Category.VISUALS;
        }
    }

    private List<Module> getVisibleModules() {
        if (!this.searchQuery.trim().isEmpty()) {
            return ModuleManager.INSTANCE.search(this.searchQuery);
        }
        return ModuleManager.INSTANCE.getByCategory(this.getActiveCategory());
    }

    private void computeLayout(float easedOpen) {
        int margin = 12;
        float scale = ClickGuiModule.getGuiScaleMultiplier();
        this.winW = Math.min(this.width - margin * 2, Math.max(460, Math.round(Math.min(750, this.width * 0.85F) * scale)));
        this.winH = Math.min(this.height - margin * 2, Math.max(290, Math.round(Math.min(445, this.height * 0.85F) * scale)));
        this.winX = (this.width - this.winW) / 2;
        this.winY = (this.height - this.winH) / 2 + Math.round((1.0F - easedOpen) * 12.0F);

        this.sideW = Math.max(114, Math.min(148, Math.round(this.winW * 0.22F)));
        this.mainX = this.winX + this.sideW;
        this.mainW = this.winW - this.sideW;
        this.headerH = 34;
        this.bodyY = this.winY + this.headerH;
        this.bodyH = this.winH - this.headerH;

        this.searchW = Math.max(95, Math.min(145, this.mainW / 3));
        this.searchH = 18;
        this.searchX = this.winX + this.winW - 12 - this.searchW;
        this.searchY = this.winY + (this.headerH - this.searchH) / 2;

        this.configPanelWidget.setBounds(this.mainX + 10, this.bodyY + 8, this.mainW - 20, this.bodyH - 18);

        this.drawerW = Math.max(180, Math.min(240, Math.round(this.mainW * 0.46F)));
        int slideOff = Math.round((1.0F - this.drawerAnim) * (this.drawerW + 16));
        this.drawerX = this.winX + this.winW - this.drawerW - 10 + slideOff;
        this.inspectorDrawer.setBounds(this.drawerX, this.bodyY + 8, this.drawerW, this.bodyH - 18);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        long now = System.nanoTime();
        float dt = Math.min(0.05F, Math.max(0.001F, (now - this.lastFrameNanos) / 1.0E9F));
        this.lastFrameNanos = now;
        this.openProgress = Math.min(1.0F, this.openProgress + dt * 6.0F);
        float easedOpen = GuiRenderUtil.easeOutCubic(this.openProgress);
        this.cursorBlink += dt;
        ThemeManager.INSTANCE.tickAnimation(dt);

        float targetD = this.drawerModule != null ? 1.0F : 0.0F;
        this.drawerAnim += (targetD - this.drawerAnim) * Math.min(1.0F, dt * 16.0F);
        if (Math.abs(targetD - this.drawerAnim) < 0.005F) this.drawerAnim = targetD;

        this.computeLayout(easedOpen);
        this.clickZones.clear();

        SmoothShapeRenderer.fillSolid(0, 0, this.width, this.height, GuiRenderUtil.withAlpha(0x06040A, 0.52F * easedOpen));
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();
        float bgAlpha = easedOpen * ClickGuiModule.getGlassOpacity();
        int r = Math.max(4, ClickGuiModule.getCornerRadius() + 2);

        GuiRenderUtil.drawRoundedGlow(this.winX, this.winY, this.winW, this.winH, r, 0x000000, 9.0F, 0.35F * easedOpen);
        GuiRenderUtil.drawGlassCard(this.winX, this.winY, this.winW, this.winH, r,
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.WINDOW_TOP, bgAlpha),
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.WINDOW_BOTTOM, bgAlpha),
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.WINDOW_BORDER, easedOpen), true);

        // Sidebar panel
        GuiRenderUtil.fillRoundedRect(this.winX + 1, this.winY + 1, this.sideW - 1, this.winH - 2, r - 1,
            GuiRenderUtil.multiplyAlpha(0xB40C0910, bgAlpha));
        SmoothShapeRenderer.fillSolid(this.mainX, this.winY + 6, 1, this.winH - 12, GuiRenderUtil.multiplyAlpha(0x28FFFFFF, easedOpen));

        // Sidebar brand
        GuiRenderUtil.fillCircle(this.winX + 15, this.winY + 18, 3.2F, GuiRenderUtil.multiplyAlpha(accent, easedOpen));
        GuiRenderUtil.drawScaledText("BEDVISUALS", this.winX + 23, this.winY + 14, 0.88F, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, easedOpen), false);

        // Sidebar tabs
        int ty = this.winY + 42;
        for (int i = 0; i < TAB_LABELS.length; i++) {
            final int idx = i;
            boolean sel = activeTab == i;
            boolean hov = GuiRenderUtil.isPointInRect(mouseX, mouseY, this.winX + 8, ty, this.sideW - 16, 22);
            if (sel) {
                GuiRenderUtil.fillRoundedRect(this.winX + 8, ty, this.sideW - 16, 22, 6, GuiRenderUtil.withAlpha(accent, 0.24F * easedOpen));
                GuiRenderUtil.drawRoundedBorder(this.winX + 8, ty, this.sideW - 16, 22, 6, GuiRenderUtil.withAlpha(accent, 0.65F * easedOpen));
            } else if (hov) {
                GuiRenderUtil.fillRoundedRect(this.winX + 8, ty, this.sideW - 16, 22, 6, GuiRenderUtil.multiplyAlpha(0x38282036, easedOpen));
            }
            GuiRenderUtil.drawScaledText(TAB_ICONS[i] + "  " + Lang.tr(TAB_LABELS[i]), this.winX + 16, ty + 7, 0.82F,
                GuiRenderUtil.multiplyAlpha(sel ? GuiRenderUtil.TEXT_PRIMARY : GuiRenderUtil.TEXT_SECONDARY, easedOpen), false);
            this.clickZones.add(new ClickZone(this.winX + 8, ty, this.sideW - 16, 22, new Runnable() {
                @Override public void run() {
                    activeTab = idx;
                    drawerModule = null;
                    searchQuery = "";
                    gridScroll = 0.0F;
                    gridTargetScroll = 0.0F;
                    if (idx == TAB_CONFIGS) configPanelWidget.refresh();
                }
            }));
            ty += 26;
        }

        // Bottom sidebar actions: HUD Editor + UI Style Switch
        int botY = this.winY + this.winH - 54;
        drawSideBtn(this.winX + 8, botY, this.sideW - 16, 20, Lang.tr("Open HUD Editor"), accent, true, mouseX, mouseY, easedOpen, new Runnable() {
            @Override public void run() { mc.displayGuiScreen(new HudEditorScreen(SidebarGridScreen.this)); }
        });
        drawSideBtn(this.winX + 8, botY + 24, this.sideW - 16, 19, Lang.tr("UI: Grid"), accent, false, mouseX, mouseY, easedOpen, new Runnable() {
            @Override public void run() {
                ClickGuiManager.toggleStyle();
                mc.displayGuiScreen(ClickGuiManager.createScreen());
            }
        });

        // Header in main area
        String heading = !this.searchQuery.trim().isEmpty() ? Lang.tr("Search...") : Lang.tr(TAB_LABELS[activeTab]);
        GuiRenderUtil.drawScaledText(heading, this.mainX + 12, this.winY + 13, 0.96F, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, easedOpen), false);

        // Search box
        GuiRenderUtil.fillRoundedRect(this.searchX, this.searchY, this.searchW, this.searchH, 6,
            GuiRenderUtil.multiplyAlpha(this.searchFocused ? GuiRenderUtil.SEARCH_BG_FOCUS : GuiRenderUtil.SEARCH_BG, easedOpen));
        GuiRenderUtil.drawRoundedBorder(this.searchX, this.searchY, this.searchW, this.searchH, 6,
            GuiRenderUtil.multiplyAlpha(this.searchFocused ? accent : GuiRenderUtil.CARD_BORDER, easedOpen));
        String disp = this.searchQuery.isEmpty() && !this.searchFocused
            ? Lang.tr("Search...")
            : this.searchQuery + (this.searchFocused && ((int) (this.cursorBlink * 2.0F) % 2 == 0) ? "|" : "");
        GuiRenderUtil.drawScaledText(SmoothFontRenderer.trimToWidth(disp, this.searchW - 12, 0.76F), this.searchX + 6, this.searchY + 5.2F, 0.76F,
            GuiRenderUtil.multiplyAlpha(this.searchQuery.isEmpty() && !this.searchFocused ? GuiRenderUtil.TEXT_MUTED : GuiRenderUtil.TEXT_PRIMARY, easedOpen), false);
        this.clickZones.add(new ClickZone(this.searchX, this.searchY, this.searchW, this.searchH, new Runnable() {
            @Override public void run() { searchFocused = true; }
        }));

        if (activeTab == TAB_CONFIGS && this.searchQuery.trim().isEmpty()) {
            this.configPanelWidget.render(mouseX, mouseY, dt, easedOpen);
        } else {
            renderGrid(mouseX, mouseY, dt, accent, easedOpen);
            if (this.drawerAnim > 0.02F && this.drawerModule != null) {
                this.inspectorDrawer.render(this.drawerModule, false, this.winW, mouseX, mouseY, dt, accent, easedOpen * this.drawerAnim);
            }
        }
    }

    private void renderGrid(int mouseX, int mouseY, float dt, int accent, float alpha) {
        List<Module> list = this.getVisibleModules();
        int pad = 10;
        int gap = 8;
        int cols = this.mainW >= 360 ? 3 : 2;
        int availW = this.mainW - pad * 2;
        int cardW = (availW - gap * (cols - 1)) / cols;
        int cardH = 54;
        int rows = (list.size() + cols - 1) / cols;
        int totalH = rows * cardH + Math.max(0, rows - 1) * gap;
        int viewH = this.bodyH - pad * 2;

        this.lastMaxScroll = Math.max(0.0F, totalH - viewH);
        this.gridTargetScroll = Math.max(0.0F, Math.min(this.lastMaxScroll, this.gridTargetScroll));
        this.gridScroll += (this.gridTargetScroll - this.gridScroll) * Math.min(1.0F, dt * 16.0F);

        int viewTop = this.bodyY + pad;
        SmoothShapeRenderer.enableScissor(this.mainX + 2, viewTop - 2, this.mainW - 4, viewH + 4);
        for (int i = 0; i < list.size(); i++) {
            final Module m = list.get(i);
            int c = i % cols;
            int r = i / cols;
            int cx = this.mainX + pad + c * (cardW + gap);
            int cy = Math.round(viewTop + r * (cardH + gap) - this.gridScroll);
            if (cy + cardH < viewTop - 4 || cy > viewTop + viewH + 4) continue;

            boolean inClip = mouseY >= viewTop && mouseY <= viewTop + viewH && (this.drawerModule == null || mouseX < this.drawerX);
            boolean hov = inClip && GuiRenderUtil.isPointInRect(mouseX, mouseY, cx, cy, cardW, cardH);

            GuiRenderUtil.drawGlassCard(cx, cy, cardW, cardH, 7,
                GuiRenderUtil.multiplyAlpha(hov ? 0xCC251C2D : GuiRenderUtil.CARD_BG_TOP, alpha),
                GuiRenderUtil.multiplyAlpha(hov ? 0xDC1A1322 : GuiRenderUtil.CARD_BG_BOTTOM, alpha),
                GuiRenderUtil.multiplyAlpha(m.isEnabled() ? GuiRenderUtil.lerpColor(GuiRenderUtil.CARD_BORDER, accent, 0.55F) : GuiRenderUtil.CARD_BORDER, alpha), true);

            GuiRenderUtil.drawScaledText(SmoothFontRenderer.trimToWidth(Lang.moduleName(m), cardW - 14, 0.84F), cx + 8, cy + 8, 0.84F,
                GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);
            GuiRenderUtil.drawScaledText(SmoothFontRenderer.trimToWidth(Lang.moduleDesc(m), cardW - 14, 0.66F), cx + 8, cy + 20, 0.66F,
                GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_MUTED, alpha), false);

            int tw = 28, th = 13;
            int tx = cx + cardW - tw - 8;
            int ty = cy + cardH - th - 7;
            Float prev = this.toggleAnims.get(m);
            float anim = prev == null ? (m.isEnabled() ? 1.0F : 0.0F) : prev;
            anim += ((m.isEnabled() ? 1.0F : 0.0F) - anim) * Math.min(1.0F, dt * 18.0F);
            this.toggleAnims.put(m, anim);
            GuiRenderUtil.drawToggleSwitch(tx, ty, tw, th, anim, GuiRenderUtil.multiplyAlpha(accent, alpha),
                inClip && GuiRenderUtil.isPointInRect(mouseX, mouseY, tx, ty, tw, th));

            // Settings gear chip bottom-left
            GuiRenderUtil.drawScaledText("⚙", cx + 8, ty + 2.5F, 0.78F, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_SECONDARY, alpha), false);

            if (inClip) {
                int top = Math.max(cy, viewTop);
                int bot = Math.min(cy + cardH, viewTop + viewH);
                if (bot > top) {
                    this.clickZones.add(new ClickZone(tx - 2, ty - 2, tw + 4, th + 4, new Runnable() {
                        @Override public void run() { m.toggle(); }
                    }));
                    this.clickZones.add(new ClickZone(cx, top, cardW, bot - top, new Runnable() {
                        @Override public void run() {
                            drawerModule = (drawerModule == m) ? null : m;
                            inspectorDrawer.resetScroll();
                        }
                    }));
                }
            }
        }
        SmoothShapeRenderer.disableScissor();
    }

    private void drawSideBtn(int bx, int by, int bw, int bh, String text, int accent, boolean primary, int mx, int my, float alpha, Runnable action) {
        boolean hov = GuiRenderUtil.isPointInRect(mx, my, bx, by, bw, bh);
        int bg = primary ? (hov ? GuiRenderUtil.lerpColor(accent, 0xFFFFFFFF, 0.14F) : accent)
            : (hov ? GuiRenderUtil.withAlpha(accent, 0.28F) : 0x441D1726);
        GuiRenderUtil.fillRoundedRect(bx, by, bw, bh, 5, GuiRenderUtil.multiplyAlpha(bg, alpha));
        if (!primary) {
            GuiRenderUtil.drawRoundedBorder(bx, by, bw, bh, 5, GuiRenderUtil.multiplyAlpha(hov ? accent : GuiRenderUtil.CARD_BORDER, alpha));
        }
        float tw = GuiRenderUtil.getScaledTextWidth(text, 0.76F);
        int tc = primary ? GuiRenderUtil.getContrastTextColor(accent) : GuiRenderUtil.TEXT_PRIMARY;
        GuiRenderUtil.drawScaledText(text, bx + (bw - tw) * 0.5F, by + (bh - 7.0F) * 0.5F, 0.76F, GuiRenderUtil.multiplyAlpha(tc, alpha), false);
        this.clickZones.add(new ClickZone(bx, by, bw, bh, action));
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        this.searchFocused = false;
        if (this.drawerModule != null && this.drawerAnim > 0.5F) {
            if (GuiRenderUtil.isPointInRect(mouseX, mouseY, this.drawerX, this.bodyY + 8, this.drawerW, this.bodyH - 18)) {
                this.inspectorDrawer.mouseClicked(mouseX, mouseY, mouseButton);
                return;
            } else {
                this.drawerModule = null;
            }
        }
        if (activeTab == TAB_CONFIGS && this.searchQuery.trim().isEmpty()) {
            if (this.configPanelWidget.mouseClicked(mouseX, mouseY, mouseButton)) return;
        }
        for (int i = 0; i < this.clickZones.size(); i++) {
            ClickZone z = this.clickZones.get(i);
            if (GuiRenderUtil.isPointInRect(mouseX, mouseY, z.x, z.y, z.w, z.h)) {
                z.action.run();
                return;
            }
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        this.inspectorDrawer.mouseDragged(mouseX);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        this.inspectorDrawer.mouseReleased();
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int dWheel = Mouse.getEventDWheel();
        if (dWheel != 0) {
            int mx = Mouse.getEventX() * this.width / this.mc.displayWidth;
            int my = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
            if (this.drawerModule != null && this.inspectorDrawer.mouseScrolled(mx, my, dWheel)) return;
            this.gridTargetScroll = Math.max(0.0F, Math.min(this.lastMaxScroll, this.gridTargetScroll - (dWheel > 0 ? 24.0F : -24.0F)));
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (this.drawerModule != null && this.inspectorDrawer.keyTyped(typedChar, keyCode)) return;
        if (activeTab == TAB_CONFIGS && this.configPanelWidget.keyTyped(typedChar, keyCode)) return;
        if (this.searchFocused) {
            if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RETURN) {
                this.searchFocused = false;
                return;
            }
            if (keyCode == Keyboard.KEY_BACK) {
                if (!this.searchQuery.isEmpty()) this.searchQuery = this.searchQuery.substring(0, this.searchQuery.length() - 1);
                return;
            }
            if (typedChar >= 32 && typedChar != 127 && this.searchQuery.length() < 28) {
                this.searchQuery += typedChar;
                return;
            }
        }
        if (keyCode == Keyboard.KEY_ESCAPE) {
            if (this.drawerModule != null) {
                this.drawerModule = null;
                return;
            }
            this.mc.displayGuiScreen(null);
            return;
        }
        if (keyCode == Keyboard.KEY_RSHIFT) {
            this.mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    private static final class ClickZone {
        final int x, y, w, h;
        final Runnable action;
        ClickZone(int x, int y, int w, int h, Runnable action) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.action = action;
        }
    }
}
