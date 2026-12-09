package dev.bedvisuals.modules.world;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;
import dev.bedvisuals.core.StringSetting;
import java.text.SimpleDateFormat;
import java.util.Date;
import net.minecraft.client.Minecraft;

/**
 * Clean Chat Tweaks + 100% Hypixel/Lunar-safe AutoGG!
 */
public class ChatTweaksModule extends Module {
    public static ChatTweaksModule INSTANCE;
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("HH:mm");

    public final BooleanSetting transparentBg = this.addSetting(new BooleanSetting("Transparent BG", "Remove opaque dark box behind chat lines", true));
    public final BooleanSetting timestamps = this.addSetting(new BooleanSetting("Timestamps", "Prefix incoming chat with [HH:mm]", false));
    public final BooleanSetting autoGG = this.addSetting(new BooleanSetting("AutoGG", "Automatically say gg when a BedWars/minigame ends", true));
    public final NumberSetting ggDelay = this.addSetting(new NumberSetting("AutoGG Delay", "Delay before sending gg (ms)", 750.0, 200.0, 3000.0, 50.0, "ms"));
    public final StringSetting ggMessage = this.addSetting(new StringSetting("GG Message", "Message sent on game end", "gg", 24));

    private long pendingGgAtMs = 0L;
    private long lastGgSentMs = 0L;

    public ChatTweaksModule() {
        super("Chat Tweaks", "Transparent chat, timestamps & legit AutoGG for Hypixel/BlocksMC/Pika/Jartex", Category.WORLD, true);
        INSTANCE = this;
    }

    public static boolean isTransparentBg() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.transparentBg.isEnabled();
    }

    public static boolean isTimestamps() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.timestamps.isEnabled();
    }

    public static String getTimestampPrefix() {
        return "\u00a78[" + TIME_FMT.format(new Date()) + "] \u00a7r";
    }

    public static void triggerAutoGG() {
        if (INSTANCE == null || !INSTANCE.isEnabled() || !INSTANCE.autoGG.isEnabled()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - INSTANCE.lastGgSentMs < 12000L || INSTANCE.pendingGgAtMs > 0L) {
            return;
        }
        INSTANCE.pendingGgAtMs = now + INSTANCE.ggDelay.getInt();
    }

    @Override
    public void onTick(Minecraft mc) {
        if (this.pendingGgAtMs > 0L && System.currentTimeMillis() >= this.pendingGgAtMs) {
            this.pendingGgAtMs = 0L;
            this.lastGgSentMs = System.currentTimeMillis();
            if (mc != null && mc.thePlayer != null) {
                String msg = this.ggMessage.getValue();
                if (msg == null || msg.trim().isEmpty()) {
                    msg = "gg";
                }
                mc.thePlayer.sendChatMessage(msg.trim());
            }
        }
    }
}
