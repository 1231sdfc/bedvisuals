package dev.bedvisuals.core;

import dev.bedvisuals.modules.hud.HitSoundModule;
import dev.bedvisuals.modules.hud.NotificationsModule;
import dev.bedvisuals.modules.visuals.KillEffectsModule;
import dev.bedvisuals.modules.world.ChatTweaksModule;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

/**
 * Strictly legit server detector & BedWars chat-based session tracker.
 * Supports Hypixel, BlocksMC, PikaNetwork, and Jartex without any unfair tracking.
 */
public final class ServerProfileManager {
    public static final ServerProfileManager INSTANCE = new ServerProfileManager();

    public enum ServerBrand {
        SINGLEPLAYER("Singleplayer", "local"),
        HYPIXEL("Hypixel", "hypixel"),
        BLOCKSMC("BlocksMC", "blocksmc"),
        PIKANETWORK("PikaNetwork", "pika"),
        JARTEX("Jartex", "jartex"),
        MULTIPLAYER("Multiplayer", "multiplayer");

        public final String displayName;
        public final String key;

        ServerBrand(String displayName, String key) {
            this.displayName = displayName;
            this.key = key;
        }
    }

    private ServerBrand currentBrand = ServerBrand.SINGLEPLAYER;
    private String currentIp = "Singleplayer";
    private long sessionStartMs = System.currentTimeMillis();
    private int kills = 0;
    private int finalKills = 0;
    private int bedsBroken = 0;
    private int wins = 0;
    private int winstreak = 0;
    private int deaths = 0;

    private ServerProfileManager() {
    }

    public void tick(Minecraft mc) {
        if (mc == null || mc.theWorld == null) {
            return;
        }
        ServerData data = mc.getCurrentServerData();
        if (data == null || data.serverIP == null || data.serverIP.isEmpty()) {
            this.currentBrand = ServerBrand.SINGLEPLAYER;
            this.currentIp = "Singleplayer";
            return;
        }
        String ip = data.serverIP.trim();
        this.currentIp = ip;
        String low = ip.toLowerCase(Locale.ROOT);
        if (low.contains("hypixel")) {
            this.currentBrand = ServerBrand.HYPIXEL;
        } else if (low.contains("blocksmc")) {
            this.currentBrand = ServerBrand.BLOCKSMC;
        } else if (low.contains("pika") || low.contains("pikanetwork")) {
            this.currentBrand = ServerBrand.PIKANETWORK;
        } else if (low.contains("jartex")) {
            this.currentBrand = ServerBrand.JARTEX;
        } else {
            this.currentBrand = ServerBrand.MULTIPLAYER;
        }
    }

    public void onChatMessage(String unformatted) {
        if (unformatted == null || unformatted.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null) {
            return;
        }
        String playerName = mc.thePlayer.getName();
        String lower = unformatted.toLowerCase(Locale.ROOT);
        String playerLower = playerName.toLowerCase(Locale.ROOT);

        // 1. Bed Destruction detection (Hypixel / BlocksMC / Pika / Jartex)
        if ((lower.contains("bed destruction") || lower.contains("bed was destroyed") || lower.contains("bed was broken"))
            && lower.contains("by " + playerLower)) {
            this.bedsBroken++;
            HitSoundModule.playBedBreakSound();
            KillEffectsModule.triggerBedBreakEffect(mc.thePlayer);
            NotificationsModule.pushInfo("Bed Broken!", Lang.tr("Beds this session") + ": " + this.bedsBroken);
        }

        // 2. Kill / Final Kill detection (standard Hypixel, BlocksMC, PikaNetwork, Jartex formats)
        boolean mentionsPlayerKiller = lower.contains("by " + playerLower)
            || lower.contains("killed by " + playerLower)
            || lower.contains("into the void by " + playerLower)
            || lower.contains("knocked into the void by " + playerLower)
            || lower.contains("slain by " + playerLower)
            || lower.contains("shot by " + playerLower);

        if (mentionsPlayerKiller && !lower.startsWith(playerLower + " ")) {
            if (lower.contains("final kill")) {
                this.finalKills++;
                this.kills++;
                HitSoundModule.playKillSound();
                KillEffectsModule.triggerKillEffect(CombatTracker.INSTANCE.getActiveTarget());
                NotificationsModule.pushInfo("Final Kill!", Lang.tr("Finals") + ": " + this.finalKills);
            } else if (lower.contains("was killed") || lower.contains("was knocked") || lower.contains("was slain")
                || lower.contains("was shot") || lower.contains("was pushed") || lower.contains("died to")
                || lower.contains("was blown up") || lower.contains("was thrown")) {
                this.kills++;
                HitSoundModule.playKillSound();
                KillEffectsModule.triggerKillEffect(CombatTracker.INSTANCE.getActiveTarget());
            }
        }

        // 3. Local player death
        if (lower.startsWith(playerLower + " ") && (lower.contains("was killed") || lower.contains("fell into the void")
            || lower.contains("died") || lower.contains("was knocked") || lower.contains("was slain"))) {
            this.deaths++;
            if (lower.contains("final kill")) {
                this.winstreak = 0;
            }
        }

        // 4. Game End / Victory detection (triggers legit AutoGG if enabled!)
        boolean isGameEnd = lower.contains("1st killer -")
            || lower.contains("winner -")
            || lower.contains("winners -")
            || lower.contains("reward summary")
            || lower.contains("game over!")
            || lower.contains("victory!")
            || lower.contains("top killers");

        if (isGameEnd) {
            ChatTweaksModule.triggerAutoGG();
        }
        if ((lower.contains("winner") && lower.contains(playerLower)) || lower.trim().equals("victory!")) {
            this.wins++;
            this.winstreak++;
        }
    }

    public void resetSession() {
        this.kills = 0;
        this.finalKills = 0;
        this.bedsBroken = 0;
        this.wins = 0;
        this.winstreak = 0;
        this.deaths = 0;
        this.sessionStartMs = System.currentTimeMillis();
    }

    public ServerBrand getCurrentBrand() {
        return this.currentBrand;
    }

    public String getCurrentIp() {
        return this.currentIp;
    }

    public int getKills() { return this.kills; }
    public int getFinalKills() { return this.finalKills; }
    public int getBedsBroken() { return this.bedsBroken; }
    public int getWins() { return this.wins; }
    public int getWinstreak() { return this.winstreak; }
    public int getDeaths() { return this.deaths; }

    public long getSessionElapsedSec() {
        return Math.max(0L, (System.currentTimeMillis() - this.sessionStartMs) / 1000L);
    }

    public String getFormattedSessionTime() {
        long sec = this.getSessionElapsedSec();
        long h = sec / 3600L;
        long m = (sec % 3600L) / 60L;
        long s = sec % 60L;
        if (h > 0L) {
            return String.format("%d:%02d:%02d", h, m, s);
        }
        return String.format("%02d:%02d", m, s);
    }
}
