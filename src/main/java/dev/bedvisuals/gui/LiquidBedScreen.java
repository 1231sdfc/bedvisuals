package dev.bedvisuals.gui;

import dev.bedvisuals.BedVisualsMod;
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
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * BedVisuals signature 3-column Liquid Glass ClickGUI (evolved from FrostVisuals 4.0.2).
 */
public class LiquidBedScreen extends GuiScreen {
    private static final String[] TAB_LABELS = new String[]{"Visuals", "Cosmetics", "HUD", "World", "Configs"};
    private static final int TAB_CONFIGS = 4;
    private static int activeTab = 0;
    private static Module selectedModule = null;

    private final InspectorPanelWidget inspectorWidget = new InspectorPanelWidget();
    private final ModuleListWidget moduleListWidget = new ModuleListWidget();
    private final PreviewWidget previewWidget = new PreviewWidget();
    private final ThemeAccentWidget themeAccentWidget = new ThemeAccentWidget();
    private final ConfigPanelWidget configPanelWidget = new ConfigPanelWidget();

    private long lastFrameNanos = System.nanoTime();
    private float openProgress = 0.0F;
    private float activeTabAnim = activeTab;
    private float cursorBlink = 0.0F;
    private String searchQuery = "";
    private boolean searchFocused = false;

    private int winX, winY, winW, winH;
    private int headerBarY, headerBarH;
    private int topBarY, topBarH;
    private int tabBarX, tabBarW;
    private int searchX, searchW;
    private int contentY, contentH;
    private int leftX, leftW, midX, midW, rightX, rightW;

    private final List<ClickZone> topZones = new ArrayList<ClickZone>();

    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);
        this.lastFrameNanos = System.nanoTime();
        this.ensureValidSelection();
        if (activeTab == TAB_CONFIGS) {
            this.configPanelWidget.refresh();
        }
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        this.inspectorWidget.cancelKeybind();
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

    private void ensureValidSelection() {
        if (activeTab == TAB_CONFIGS && this.searchQuery.trim().isEmpty()) {
            return;
        }
        List<Module> list = this.getVisibleModules();
        if (!list.isEmpty()) {
            boolean invalid = selectedModule == null
                || (!this.searchQuery.trim().isEmpty() && !list.contains(selectedModule))
                || (this.searchQuery.trim().isEmpty() && selectedModule.getCategory() != this.getActiveCategory());
            if (invalid) {
                selectedModule = list.get(0);
                this.inspectorWidget.resetScroll();
            }
        }
    }

    private void computeLayout(float easedOpen) {
        int margin = Math.max(8, Math.min(20, this.width / 36));
        int availW = Math.max(280, this.width - margin * 2);
        int availH = Math.max(200, this.height - margin * 2);
        float scale = ClickGuiModule.getGuiScaleMultiplier();
        this.winW = Math.min(availW, Math.max(460, Math.round(Math.min(760, Math.round(this.width * 0.86F)) * scale)));
        this.winH = Math.min(availH, Math.max(290, Math.round(Math.min(450, Math.round(this.height * 0.86F)) * scale)));
        this.winX = (this.width - this.winW) / 2;
        this.winY = (this.height - this.winH) / 2 + Math.round((1.0F - easedOpen) * 14.0F);

        int pad = Math.max(10, Math.min(15, this.winW / 46));
        int colGap = Math.max(8, Math.min(11, this.winW / 58));
        int innerW = this.winW - pad * 2;
        this.leftW = Math.max(120, Math.round((innerW - colGap * 2) * 0.365F));
        this.midW = Math.max(115, Math.round((innerW - colGap * 2) * 0.335F));
        this.rightW = Math.max(100, innerW - colGap * 2 - this.leftW - this.midW);

        this.leftX = this.winX + pad;
        this.midX = this.leftX + this.leftW + colGap;
        this.rightX = this.midX + this.midW + colGap;

        this.headerBarY = this.winY + Math.max(7, pad - 2);
        this.headerBarH = 16;
        this.topBarY = this.headerBarY + this.headerBarH + 5;
        this.topBarH = 22;
        this.tabBarX = this.leftX;
        this.tabBarW = this.leftW + colGap + this.midW;
        this.searchX = this.rightX;
        this.searchW = this.rightW;

        this.contentY = this.topBarY + this.topBarH + 9;
        this.contentH = Math.max(110, this.winY + this.winH - pad - this.contentY);

        int rightGap = 8;
        int themeH = Math.max(66, Math.min(82, Math.round(this.contentH * 0.31F)));
        int previewH = Math.max(80, this.contentH - rightGap - themeH);

        this.inspectorWidget.setBounds(this.leftX, this.contentY, this.leftW, this.contentH);
        this.moduleListWidget.setBounds(this.midX, this.contentY, this.midW, this.contentH);
        this.previewWidget.setBounds(this.rightX, this.contentY, this.rightW, previewH);
        this.themeAccentWidget.setBounds(this.rightX, this.contentY + previewH + rightGap, this.rightW, themeH);
        this.configPanelWidget.setBounds(this.leftX, this.contentY, innerW, this.contentH);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        long now = System.nanoTime();
        float dt = Math.min(0.05F, Math.max(0.001F, (now - this.lastFrameNanos) / 1.0E9F));
        this.lastFrameNanos = now;
        this.openProgress = Math.min(1.0F, this.openProgress + dt * 5.8F);
        float easedOpen = GuiRenderUtil.easeOutCubic(this.openProgress);
        this.cursorBlink += dt;
        ThemeManager.INSTANCE.tickAnimation(dt);
        this.activeTabAnim += (activeTab - this.activeTabAnim) * Math.min(1.0F, dt * 16.0F);

        this.ensureValidSelection();
        this.computeLayout(easedOpen);
        this.topZones.clear();

        // Dim backdrop
        SmoothShapeRenderer.fillSolid(0, 0, this.width, this.height, GuiRenderUtil.withAlpha(0x06040A, 0.52F * easedOpen));

        int winRadius = Math.max(4, ClickGuiModule.getCornerRadius() + 2);
        float bgAlpha = easedOpen * ClickGuiModule.getGlassOpacity();
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        GuiRenderUtil.drawRoundedGlow(this.winX, this.winY, this.winW, this.winH, winRadius + 1, 0x000000, 9.0F, 0.35F * easedOpen);
        GuiRenderUtil.drawGlassCard(this.winX, this.winY, this.winW, this.winH, winRadius,
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.WINDOW_TOP, bgAlpha),
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.WINDOW_BOTTOM, bgAlpha),
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.WINDOW_BORDER, easedOpen), true);

        renderBrandHeader(mouseX, mouseY, accent, easedOpen);
        renderTopBar(mouseX, mouseY, accent, easedOpen);

        if (activeTab == TAB_CONFIGS && this.searchQuery.trim().isEmpty()) {
            this.configPanelWidget.render(mouseX, mouseY, dt, easedOpen);
        } else {
            this.inspectorWidget.render(selectedModule, !this.searchQuery.trim().isEmpty(), this.winW, mouseX, mouseY, dt, accent, easedOpen);
            this.moduleListWidget.render(
                this.getVisibleModules(),
                selectedModule,
                activeTab == 2 && this.searchQuery.trim().isEmpty(),
                new Runnable() {
                    @Override public void run() {
                        mc.displayGuiScreen(new HudEditorScreen(LiquidBedScreen.this));
                    }
                },
                new Consumer<Module>() {
                    @Override public void accept(Module m) {
                        if (selectedModule != m) {
                            selectedModule = m;
                            inspectorWidget.resetScroll();
                        }
                    }
                },
                this.winW, mouseX, mouseY, dt, accent, easedOpen
            );
            this.previewWidget.render(mouseX, mouseY, dt, easedOpen);
            this.themeAccentWidget.render(mouseX, mouseY, dt, easedOpen);
        }
    }

    private void renderBrandHeader(int mouseX, int mouseY, int accent, float alpha) {
        int hx = this.leftX;
        int hy = this.headerBarY;
        int hh = this.headerBarH;

        GuiRenderUtil.fillCircle(hx + 5, hy + hh * 0.5F, 5.0F, GuiRenderUtil.withAlpha(accent, 0.28F * alpha));
        GuiRenderUtil.fillCircle(hx + 5, hy + hh * 0.5F, 2.8F, GuiRenderUtil.multiplyAlpha(accent, alpha));

        String brand = "BEDVISUALS";
        GuiRenderUtil.drawScaledText(brand, hx + 14, hy + 4.0F, 0.94F, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);

        float bw = GuiRenderUtil.getScaledTextWidth(brand, 0.94F);
        String ver = "v" + BedVisualsMod.VERSION + " • " + Lang.tr("Legit 1.8.9");
        GuiRenderUtil.drawScaledText(ver, hx + 19 + bw, hy + 4.8F, 0.72F, GuiRenderUtil.multiplyAlpha(accent, alpha), false);

        // Right-side pills: UI Style switch + Active Profile
        int rx = this.winX + this.winW - (this.leftX - this.winX);
        String uiLbl = Lang.tr("UI: Liquid");
        int uiW = Math.round(GuiRenderUtil.getScaledTextWidth(uiLbl, 0.70F)) + 12;
        int uiX = rx - uiW;
        boolean uiHov = GuiRenderUtil.isPointInRect(mouseX, mouseY, uiX, hy + 1, uiW, 13);
        GuiRenderUtil.fillRoundedRect(uiX, hy + 1, uiW, 13, 5, GuiRenderUtil.multiplyAlpha(uiHov ? GuiRenderUtil.withAlpha(accent, 0.30F) : 0x481E1728, alpha));
        GuiRenderUtil.drawRoundedBorder(uiX, hy + 1, uiW, 13, 5, GuiRenderUtil.multiplyAlpha(uiHov ? accent : GuiRenderUtil.CARD_BORDER, alpha));
        GuiRenderUtil.drawScaledText(uiLbl, uiX + 6, hy + 4.0F, 0.70F, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_PRIMARY, alpha), false);
        this.topZones.add(new ClickZone(uiX, hy + 1, uiW, 13, new Runnable() {
            @Override public void run() {
                ClickGuiManager.toggleStyle();
                mc.displayGuiScreen(ClickGuiManager.createScreen());
            }
        }));

        String prof = Lang.tr("Profile: ") + ConfigManager.INSTANCE.getActiveConfigName();
        int pW = Math.round(GuiRenderUtil.getScaledTextWidth(prof, 0.70F)) + 10;
        int pX = uiX - 6 - pW;
        GuiRenderUtil.fillRoundedRect(pX, hy + 1, pW, 13, 5, GuiRenderUtil.multiplyAlpha(0x381A1422, alpha));
        GuiRenderUtil.drawScaledText(prof, pX + 5, hy + 4.0F, 0.70F, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_SECONDARY, alpha), false);
    }

    private void renderTopBar(int mouseX, int mouseY, int accent, float alpha) {
        GuiRenderUtil.fillRoundedRect(this.tabBarX, this.topBarY, this.tabBarW, this.topBarH, 7,
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TAB_BAR_BG, alpha));
        GuiRenderUtil.drawRoundedBorder(this.tabBarX, this.topBarY, this.tabBarW, this.topBarH, 7,
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TAB_BAR_BORDER, alpha));

        int count = TAB_LABELS.length;
        float tabW = (float) (this.tabBarW - 6) / count;
        float pillX = this.tabBarX + 3 + this.activeTabAnim * tabW;
        GuiRenderUtil.drawRoundedGlow(pillX, this.topBarY + 2.5F, tabW, this.topBarH - 5.0F, 5.5F, accent, 3.0F, 0.28F * alpha);
        GuiRenderUtil.fillRoundedRect(pillX, this.topBarY + 2.5F, tabW, this.topBarH - 5.0F, 5.5F, GuiRenderUtil.multiplyAlpha(accent, alpha));

        for (int i = 0; i < count; i++) {
            final int tabIdx = i;
            float tx = this.tabBarX + 3 + i * tabW;
            boolean sel = i == activeTab;
            String lbl = Lang.tr(TAB_LABELS[i]);
            float tw = GuiRenderUtil.getScaledTextWidth(lbl, 0.80F);
            int tc = sel ? GuiRenderUtil.getContrastTextColor(accent) : GuiRenderUtil.TEXT_SECONDARY;
            GuiRenderUtil.drawScaledText(lbl, tx + (tabW - tw) * 0.5F, this.topBarY + (this.topBarH - 7.0F) * 0.5F + 0.5F, 0.80F,
                GuiRenderUtil.multiplyAlpha(tc, alpha), false);
            this.topZones.add(new ClickZone(Math.round(tx), this.topBarY, Math.round(tabW), this.topBarH, new Runnable() {
                @Override public void run() {
                    activeTab = tabIdx;
                    searchQuery = "";
                    searchFocused = false;
                    moduleListWidget.resetScroll();
                    if (tabIdx == TAB_CONFIGS) {
                        configPanelWidget.refresh();
                    }
                    ensureValidSelection();
                }
            }));
        }

        // Search bar
        boolean sHov = GuiRenderUtil.isPointInRect(mouseX, mouseY, this.searchX, this.topBarY, this.searchW, this.topBarH);
        GuiRenderUtil.fillRoundedRect(this.searchX, this.topBarY, this.searchW, this.topBarH, 7,
            GuiRenderUtil.multiplyAlpha(this.searchFocused ? GuiRenderUtil.SEARCH_BG_FOCUS : GuiRenderUtil.SEARCH_BG, alpha));
        GuiRenderUtil.drawRoundedBorder(this.searchX, this.topBarY, this.searchW, this.topBarH, 7,
            GuiRenderUtil.multiplyAlpha(this.searchFocused ? accent : (sHov ? GuiRenderUtil.CARD_BORDER_HOVER : GuiRenderUtil.TAB_BAR_BORDER), alpha));

        String disp = this.searchQuery.isEmpty() && !this.searchFocused
            ? Lang.tr("Search...")
            : this.searchQuery + (this.searchFocused && ((int) (this.cursorBlink * 2.0F) % 2 == 0) ? "|" : "");
        GuiRenderUtil.drawScaledText(SmoothFontRenderer.trimToWidth(disp, this.searchW - 14, 0.78F), this.searchX + 7, this.topBarY + 7.2F, 0.78F,
            GuiRenderUtil.multiplyAlpha(this.searchQuery.isEmpty() && !this.searchFocused ? GuiRenderUtil.TEXT_MUTED : GuiRenderUtil.TEXT_PRIMARY, alpha), false);
        this.topZones.add(new ClickZone(this.searchX, this.topBarY, this.searchW, this.topBarH, new Runnable() {
            @Override public void run() {
                searchFocused = true;
            }
        }));
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        this.searchFocused = false;
        if (mouseButton == 0) {
            for (ClickZone z : this.topZones) {
                if (GuiRenderUtil.isPointInRect(mouseX, mouseY, z.x, z.y, z.w, z.h)) {
                    z.action.run();
                    return;
                }
            }
        }
        if (activeTab == TAB_CONFIGS && this.searchQuery.trim().isEmpty()) {
            this.configPanelWidget.mouseClicked(mouseX, mouseY, mouseButton);
            return;
        }
        if (this.inspectorWidget.mouseClicked(mouseX, mouseY, mouseButton)) return;
        if (this.moduleListWidget.mouseClicked(mouseX, mouseY, mouseButton)) return;
        this.themeAccentWidget.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        this.inspectorWidget.mouseDragged(mouseX);
        this.themeAccentWidget.mouseDragged(mouseX);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        this.inspectorWidget.mouseReleased();
        this.themeAccentWidget.mouseReleased();
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int dWheel = Mouse.getEventDWheel();
        if (dWheel != 0) {
            int mx = Mouse.getEventX() * this.width / this.mc.displayWidth;
            int my = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;
            if (!this.inspectorWidget.mouseScrolled(mx, my, dWheel)) {
                this.moduleListWidget.mouseScrolled(mx, my, dWheel);
            }
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (this.inspectorWidget.keyTyped(typedChar, keyCode)) {
            return;
        }
        if (activeTab == TAB_CONFIGS && this.configPanelWidget.keyTyped(typedChar, keyCode)) {
            return;
        }
        if (this.searchFocused) {
            if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RETURN) {
                this.searchFocused = false;
                return;
            }
            if (keyCode == Keyboard.KEY_BACK) {
                if (!this.searchQuery.isEmpty()) {
                    this.searchQuery = this.searchQuery.substring(0, this.searchQuery.length() - 1);
                    this.ensureValidSelection();
                }
                return;
            }
            if (typedChar >= 32 && typedChar != 127 && this.searchQuery.length() < 28) {
                this.searchQuery += typedChar;
                this.ensureValidSelection();
                return;
            }
        }
        if (keyCode == Keyboard.KEY_RSHIFT || keyCode == Keyboard.KEY_ESCAPE) {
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
