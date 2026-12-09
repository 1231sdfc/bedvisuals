package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.HudStyleRenderer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;

/**
 * Clean customizable BedWars glass scoreboard with optional hide-red-numbers and full HUD Editor dragging.
 */
public class ScoreboardHudModule extends HudModule {
    public static ScoreboardHudModule INSTANCE;

    public final BooleanSetting hideRedNumbers = this.addSetting(
        new BooleanSetting("Hide Red Numbers", "Hide vanilla red score numbers on the right", true)
    );

    public ScoreboardHudModule() {
        super("Scoreboard", "Sleek draggable glass sidebar scoreboard with hidden red numbers", true, 840.0F, 120.0F, 132.0F, 110.0F);
        INSTANCE = this;
    }

    public static boolean shouldOverrideVanilla() {
        return INSTANCE != null && INSTANCE.isEnabled();
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
        Minecraft mc = Minecraft.getMinecraft();
        String title = "\u00a7e\u00a7lBED WARS";
        List<String> lines = new ArrayList<String>();
        List<String> scores = new ArrayList<String>();

        if (previewMode) {
            lines.add("\u00a7712/09/26  m42A");
            lines.add(" ");
            lines.add("Diamond II in \u00a7a4:12");
            lines.add(" ");
            lines.add("\u00a7cR \u00a7fRed: \u00a7a✓ \u00a77YOU");
            lines.add("\u00a79B \u00a7fBlue: \u00a7a✓");
            lines.add("\u00a7aG \u00a7fGreen: \u00a7c✗");
            lines.add("\u00a7eY \u00a7fYellow: \u00a7a✓");
            for (int i = 0; i < lines.size(); i++) scores.add(String.valueOf(lines.size() - i));
        } else if (mc != null && mc.theWorld != null) {
            Scoreboard sb = mc.theWorld.getScoreboard();
            if (sb == null) {
                return;
            }
            ScoreObjective obj = null;
            if (mc.thePlayer != null) {
                ScorePlayerTeam team = sb.getPlayersTeam(mc.thePlayer.getName());
                if (team != null) {
                    int colorIdx = team.getChatFormat().getColorIndex();
                    if (colorIdx >= 0) {
                        obj = sb.getObjectiveInDisplaySlot(3 + colorIdx);
                    }
                }
            }
            if (obj == null) {
                obj = sb.getObjectiveInDisplaySlot(1);
            }
            if (obj == null) {
                return;
            }
            title = obj.getDisplayName();
            Collection<Score> raw = sb.getSortedScores(obj);
            List<Score> filtered = new ArrayList<Score>();
            for (Score sc : raw) {
                if (sc.getPlayerName() != null && !sc.getPlayerName().startsWith("#")) {
                    filtered.add(sc);
                }
            }
            if (filtered.size() > 15) {
                filtered = filtered.subList(filtered.size() - 15, filtered.size());
            }
            Collections.reverse(filtered);
            for (Score sc : filtered) {
                ScorePlayerTeam team = sb.getPlayersTeam(sc.getPlayerName());
                String line = ScorePlayerTeam.formatPlayerName(team, sc.getPlayerName());
                lines.add(line);
                scores.add(String.valueOf(sc.getScorePoints()));
            }
        }
        if (lines.isEmpty()) {
            return;
        }

        boolean showNums = !this.hideRedNumbers.isEnabled();
        float maxW = GuiRenderUtil.getScaledTextWidth(title, 0.86F) + 18.0F;
        for (int i = 0; i < lines.size(); i++) {
            float lw = GuiRenderUtil.getScaledTextWidth(lines.get(i), 0.80F) + 16.0F;
            if (showNums) {
                lw += GuiRenderUtil.getScaledTextWidth(scores.get(i), 0.78F) + 10.0F;
            }
            if (lw > maxW) {
                maxW = lw;
            }
        }

        float rowH = 10.0F;
        this.width = Math.max(96.0F, maxW);
        this.height = 20.0F + lines.size() * rowH;
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        HudStyleRenderer.drawPanel(0.0F, 0.0F, this.width, this.height, 8.0F, accent, 1.0F);
        float titleW = GuiRenderUtil.getScaledTextWidth(title, 0.86F);
        GuiRenderUtil.drawScaledText(title, (this.width - titleW) * 0.5F, 5.5F, 0.86F, GuiRenderUtil.TEXT_PRIMARY, false);
        GuiRenderUtil.fillRoundedRect(7.0F, 16.5F, this.width - 14.0F, 1.0F, 0.5F, 0x26FFFFFF);

        float cy = 19.5F;
        for (int i = 0; i < lines.size(); i++) {
            GuiRenderUtil.drawScaledText(lines.get(i), 7.0F, cy, 0.80F, GuiRenderUtil.TEXT_PRIMARY, false);
            if (showNums) {
                String num = scores.get(i);
                float nw = GuiRenderUtil.getScaledTextWidth(num, 0.78F);
                GuiRenderUtil.drawScaledText(num, this.width - 7.0F - nw, cy, 0.78F, 0xFFFF5555, false);
            }
            cy += rowH;
        }
    }
}
