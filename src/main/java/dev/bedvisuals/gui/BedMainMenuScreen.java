package dev.bedvisuals.gui;

import dev.bedvisuals.BedVisualsMod;
import dev.bedvisuals.core.Lang;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.SmoothShapeRenderer;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraftforge.fml.client.FMLClientHandler;

/**
 * Sleek BedVisuals 1.8.9 Glass Main Menu with 1-click Quick-Play for Hypixel, BlocksMC, PikaNetwork & Jartex.
 */
public class BedMainMenuScreen extends GuiScreen {
    private static final String[][] QUICK_SERVERS = new String[][]{
        {"Hypixel", "mc.hypixel.net"},
        {"BlocksMC", "play.blocksmc.com"},
        {"PikaNetwork", "play.pika-network.net"},
        {"Jartex", "play.jartexnetwork.com"}
    };

    private final List<MenuBtn> buttons = new ArrayList<MenuBtn>();
    private final float[][] stars = new float[48][4]; // x, y, speed, size
    private long lastNanos = System.nanoTime();
    private float intro = 0.0F;

    public BedMainMenuScreen() {
        Random rng = new Random(189189L);
        for (int i = 0; i < this.stars.length; i++) {
            this.stars[i][0] = rng.nextFloat();
            this.stars[i][1] = rng.nextFloat();
            this.stars[i][2] = 0.012F + rng.nextFloat() * 0.025F;
            this.stars[i][3] = 1.0F + rng.nextFloat() * 2.0F;
        }
    }

    @Override
    public void initGui() {
        super.initGui();
        this.lastNanos = System.nanoTime();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        long now = System.nanoTime();
        float dt = Math.min(0.05F, Math.max(0.001F, (now - this.lastNanos) / 1.0E9F));
        this.lastNanos = now;
        this.intro = Math.min(1.0F, this.intro + dt * 3.2F);
        float alpha = GuiRenderUtil.easeOutCubic(this.intro);
        ThemeManager.INSTANCE.tickAnimation(dt);

        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();
        int sec = ThemeManager.INSTANCE.getSecondaryAccentColor();

        // Rich obsidian-crimson gradient background
        SmoothShapeRenderer.fillRoundedGradientV(0, 0, this.width, this.height, 0, 0xFF120A14, 0xFF07050A);

        // Ambient soft glow orb behind center card
        GuiRenderUtil.drawRoundedGlow(this.width * 0.5F - 90, this.height * 0.36F - 50, 180, 100, 50, accent, 80.0F, 0.20F * alpha);

        // Animated ambient drifting particles
        for (int i = 0; i < this.stars.length; i++) {
            this.stars[i][1] -= this.stars[i][2] * dt;
            if (this.stars[i][1] < -0.02F) {
                this.stars[i][1] = 1.02F;
            }
            float sx = this.stars[i][0] * this.width;
            float sy = this.stars[i][1] * this.height;
            int col = (i % 3 == 0) ? GuiRenderUtil.withAlpha(accent, 0.45F * alpha) : GuiRenderUtil.withAlpha(0xFFFFFF, 0.25F * alpha);
            GuiRenderUtil.fillCircle(sx, sy, this.stars[i][3], col);
        }

        this.buttons.clear();
        float cx = this.width * 0.5F;
        float topY = this.height * 0.5F - 96.0F + (1.0F - alpha) * 14.0F;

        // Title logo
        String logo = "BEDVISUALS";
        float lw = GuiRenderUtil.getScaledTextWidth(logo, 2.2F);
        GuiRenderUtil.drawScaledText(logo, cx - lw * 0.5F, topY, 2.2F, GuiRenderUtil.multiplyAlpha(0xFFFFFFFF, alpha), true);

        String sub = "1.8.9 PvP & BedWars Client  •  v" + BedVisualsMod.VERSION + "  •  100% Legit";
        float sw = GuiRenderUtil.getScaledTextWidth(sub, 0.80F);
        GuiRenderUtil.drawScaledText(sub, cx - sw * 0.5F, topY + 24.0F, 0.80F, GuiRenderUtil.multiplyAlpha(accent, alpha), false);

        // Center Glass Navigation Card
        float cardW = 210.0F;
        float cardH = 128.0F;
        float cardX = cx - cardW * 0.5F;
        float cardY = topY + 42.0F;
        GuiRenderUtil.drawGlassCard(cardX, cardY, cardW, cardH, 10,
            GuiRenderUtil.multiplyAlpha(0xC616111C, alpha),
            GuiRenderUtil.multiplyAlpha(0xD80D0912, alpha),
            GuiRenderUtil.multiplyAlpha(GuiRenderUtil.lerpColor(0x55FFFFFF, accent, 0.35F), alpha), true);

        float bx = cardX + 12.0F;
        float bw = cardW - 24.0F;
        float by = cardY + 12.0F;

        addBtn(bx, by, bw, 22, Lang.tr("Multiplayer"), accent, true, mouseX, mouseY, alpha, new Runnable() {
            @Override public void run() { mc.displayGuiScreen(new GuiMultiplayer(BedMainMenuScreen.this)); }
        });
        addBtn(bx, by + 28, bw, 21, Lang.tr("Singleplayer"), accent, false, mouseX, mouseY, alpha, new Runnable() {
            @Override public void run() { mc.displayGuiScreen(new GuiSelectWorld(BedMainMenuScreen.this)); }
        });
        addBtn(bx, by + 55, bw, 21, Lang.tr("ClickGUI"), sec, false, mouseX, mouseY, alpha, new Runnable() {
            @Override public void run() { mc.displayGuiScreen(ClickGuiManager.createScreen()); }
        });

        float halfW = (bw - 6.0F) * 0.5F;
        addBtn(bx, by + 82, halfW, 20, Lang.tr("Options"), accent, false, mouseX, mouseY, alpha, new Runnable() {
            @Override public void run() { mc.displayGuiScreen(new GuiOptions(BedMainMenuScreen.this, mc.gameSettings)); }
        });
        addBtn(bx + halfW + 6.0F, by + 82, halfW, 20, Lang.tr("Quit"), 0xFFFF4D5E, false, mouseX, mouseY, alpha, new Runnable() {
            @Override public void run() { mc.shutdown(); }
        });

        // Quick Play Strip for Hypixel / BlocksMC / PikaNetwork / Jartex
        float stripY = cardY + cardH + 14.0F;
        String qpLbl = Lang.tr("Quick Play");
        float qpw = GuiRenderUtil.getScaledTextWidth(qpLbl, 0.72F);
        GuiRenderUtil.drawScaledText(qpLbl, cx - qpw * 0.5F, stripY, 0.72F, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_MUTED, alpha), false);

        float pillW = 72.0F;
        float pillGap = 6.0F;
        float totalStripW = QUICK_SERVERS.length * pillW + (QUICK_SERVERS.length - 1) * pillGap;
        float px = cx - totalStripW * 0.5F;
        float py = stripY + 12.0F;
        for (int i = 0; i < QUICK_SERVERS.length; i++) {
            final String sName = QUICK_SERVERS[i][0];
            final String sIp = QUICK_SERVERS[i][1];
            addBtn(px, py, pillW, 19, sName, accent, false, mouseX, mouseY, alpha, new Runnable() {
                @Override public void run() {
                    FMLClientHandler.instance().connectToServer(BedMainMenuScreen.this, new ServerData(sName, sIp, false));
                }
            });
            px += pillW + pillGap;
        }

        // Bottom credit
        String foot = "BedVisuals 1.8.9 • Forked from FrostVisuals";
        GuiRenderUtil.drawScaledText(foot, 10, this.height - 14, 0.72F, GuiRenderUtil.multiplyAlpha(GuiRenderUtil.TEXT_MUTED, alpha), false);
    }

    private void addBtn(float x, float y, float w, float h, String label, int accent, boolean primary, int mx, int my, float alpha, Runnable action) {
        boolean hov = GuiRenderUtil.isPointInRect(mx, my, x, y, w, h);
        if (primary) {
            GuiRenderUtil.drawRoundedGlow(x, y, w, h, 6, accent, 4.0F, (hov ? 0.42F : 0.25F) * alpha);
            int bg = hov ? GuiRenderUtil.lerpColor(accent, 0xFFFFFFFF, 0.14F) : accent;
            GuiRenderUtil.fillRoundedRect(x, y, w, h, 6, GuiRenderUtil.multiplyAlpha(bg, alpha));
        } else {
            int bg = hov ? GuiRenderUtil.withAlpha(accent, 0.28F) : 0x521C1625;
            GuiRenderUtil.fillRoundedRect(x, y, w, h, 6, GuiRenderUtil.multiplyAlpha(bg, alpha));
            GuiRenderUtil.drawRoundedBorder(x, y, w, h, 6, GuiRenderUtil.multiplyAlpha(hov ? accent : 0x45FFFFFF, alpha));
        }
        float tw = GuiRenderUtil.getScaledTextWidth(label, 0.84F);
        int tc = primary ? GuiRenderUtil.getContrastTextColor(accent) : GuiRenderUtil.TEXT_PRIMARY;
        GuiRenderUtil.drawScaledText(label, x + (w - tw) * 0.5F, y + (h - 7.5F) * 0.5F + 0.5F, 0.84F, GuiRenderUtil.multiplyAlpha(tc, alpha), false);
        this.buttons.add(new MenuBtn(x, y, w, h, action));
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton != 0) return;
        for (MenuBtn b : this.buttons) {
            if (GuiRenderUtil.isPointInRect(mouseX, mouseY, b.x, b.y, b.w, b.h)) {
                b.action.run();
                return;
            }
        }
    }

    private static final class MenuBtn {
        final float x, y, w, h;
        final Runnable action;
        MenuBtn(float x, float y, float w, float h, Runnable action) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.action = action;
        }
    }
}
