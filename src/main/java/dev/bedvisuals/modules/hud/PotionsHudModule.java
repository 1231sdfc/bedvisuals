package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.HudStyleRenderer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public class PotionsHudModule extends HudModule {
    public static PotionsHudModule INSTANCE;

    public PotionsHudModule() {
        super("Potion HUD", "Active BedWars potions (Invis, Jump, Speed, Haste) with timers", true, 8.0F, 190.0F, 124.0F, 48.0F);
        INSTANCE = this;
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
        Minecraft mc = Minecraft.getMinecraft();
        List<String[]> rows = new ArrayList<String[]>();
        List<Integer> colors = new ArrayList<Integer>();

        if (previewMode) {
            rows.add(new String[]{"Speed II", "0:42"});
            colors.add(0xFF7CAFC6);
            rows.add(new String[]{"Invisibility", "0:28"});
            colors.add(0xFFB8C4D8);
            rows.add(new String[]{"Jump Boost V", "0:39"});
            colors.add(0xFF2EE68B);
        } else if (mc != null && mc.thePlayer != null) {
            Collection<PotionEffect> active = mc.thePlayer.getActivePotionEffects();
            for (PotionEffect eff : active) {
                Potion pot = Potion.potionTypes[eff.getPotionID()];
                if (pot == null) {
                    continue;
                }
                String name = I18n.format(pot.getName());
                if (eff.getAmplifier() > 0) {
                    name = name + " " + roman(eff.getAmplifier() + 1);
                }
                String dur = Potion.getDurationString(eff);
                rows.add(new String[]{name, dur});
                colors.add(0xFF000000 | pot.getLiquidColor());
            }
        }
        if (rows.isEmpty()) {
            return;
        }
        float rowH = 14.0F;
        float maxW = 104.0F;
        for (String[] r : rows) {
            float w = GuiRenderUtil.getScaledTextWidth(r[0], 0.78F) + GuiRenderUtil.getScaledTextWidth(r[1], 0.76F) + 32.0F;
            if (w > maxW) maxW = w;
        }
        this.width = maxW;
        this.height = 8.0F + rows.size() * rowH;
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        HudStyleRenderer.drawPanel(0.0F, 0.0F, this.width, this.height, 7.0F, accent, 1.0F);
        float cy = 5.0F;
        for (int i = 0; i < rows.size(); i++) {
            String[] r = rows.get(i);
            int col = colors.get(i);
            GuiRenderUtil.fillCircle(9.0F, cy + 5.0F, 2.5F, col);
            GuiRenderUtil.drawScaledText(r[0], 15.0F, cy + 1.5F, 0.78F, GuiRenderUtil.TEXT_PRIMARY, false);
            float dw = GuiRenderUtil.getScaledTextWidth(r[1], 0.76F);
            GuiRenderUtil.drawScaledText(r[1], this.width - 7.0F - dw, cy + 1.5F, 0.76F, GuiRenderUtil.TEXT_SECONDARY, false);
            cy += rowH;
        }
    }

    private static String roman(int n) {
        switch (n) {
            case 2: return "II";
            case 3: return "III";
            case 4: return "IV";
            case 5: return "V";
            default: return String.valueOf(n);
        }
    }
}
