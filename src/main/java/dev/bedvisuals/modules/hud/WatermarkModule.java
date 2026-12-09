package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.ModeSetting;
import dev.bedvisuals.core.ServerProfileManager;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.HudStyleRenderer;
import net.minecraft.client.Minecraft;

public class WatermarkModule extends HudModule {
    public static WatermarkModule INSTANCE;

    public final ModeSetting style = this.addSetting(
        new ModeSetting("Style", "Watermark layout style", "Dynamic Island", "Dynamic Island", "Pill", "Minimal")
    );
    public final BooleanSetting showFps = this.addSetting(new BooleanSetting("Show FPS", "Show real-time FPS counter", true));
    public final BooleanSetting showPing = this.addSetting(new BooleanSetting("Show Ping", "Show server latency in ms", true));
    public final BooleanSetting showServer = this.addSetting(new BooleanSetting("Show Server", "Show detected server brand", true));

    public WatermarkModule() {
        super("Watermark", "Signature BedVisuals Dynamic Island & FPS/Ping pill", true, 8.0F, 8.0F, 180.0F, 22.0F);
        INSTANCE = this;
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
        Minecraft mc = Minecraft.getMinecraft();
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();
        int fps = Minecraft.getDebugFPS();
        int ping = getLocalPing(mc);
        String brand = ServerProfileManager.INSTANCE.getCurrentBrand().displayName;

        StringBuilder info = new StringBuilder();
        if (this.showFps.isEnabled()) {
            info.append("  •  ").append(fps).append(" FPS");
        }
        if (this.showPing.isEnabled()) {
            info.append("  •  ").append(ping).append("ms");
        }
        if (this.showServer.isEnabled()) {
            info.append("  •  ").append(brand);
        }

        String title = "BEDVISUALS";
        String meta = info.toString();
        float titleW = GuiRenderUtil.getScaledTextWidth(title, 0.90F);
        float metaW = GuiRenderUtil.getScaledTextWidth(meta, 0.80F);

        if ("Minimal".equalsIgnoreCase(this.style.getValue())) {
            this.width = titleW + metaW + 8.0F;
            this.height = 14.0F;
            GuiRenderUtil.drawScaledText(title, 2.0F, 3.0F, 0.90F, accent, true);
            GuiRenderUtil.drawScaledText(meta, 2.0F + titleW, 3.5F, 0.80F, GuiRenderUtil.TEXT_PRIMARY, true);
            return;
        }

        boolean island = "Dynamic Island".equalsIgnoreCase(this.style.getValue());
        float padX = island ? 11.0F : 8.0F;
        this.height = island ? 21.0F : 19.0F;
        this.width = padX * 2.0F + 10.0F + titleW + metaW;
        float radius = island ? this.height * 0.5F : 6.0F;

        HudStyleRenderer.drawPanel(0.0F, 0.0F, this.width, this.height, radius, accent, 1.0F);
        // Glowing status dot
        float dotX = padX + 2.5F;
        float dotY = this.height * 0.5F;
        GuiRenderUtil.fillCircle(dotX, dotY, 4.2F, GuiRenderUtil.withAlpha(accent, 0.30F));
        GuiRenderUtil.fillCircle(dotX, dotY, 2.4F, accent);

        float textX = padX + 10.0F;
        GuiRenderUtil.drawScaledText(title, textX, (this.height - 7.8F) * 0.5F + 0.5F, 0.90F, GuiRenderUtil.TEXT_PRIMARY, false);
        if (!meta.isEmpty()) {
            GuiRenderUtil.drawScaledText(meta, textX + titleW, (this.height - 7.0F) * 0.5F + 0.8F, 0.80F, GuiRenderUtil.TEXT_SECONDARY, false);
        }
    }
}
