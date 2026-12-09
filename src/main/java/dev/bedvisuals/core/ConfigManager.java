package dev.bedvisuals.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.bedvisuals.gui.ClickGuiManager;
import dev.bedvisuals.modules.hud.HudModule;
import dev.bedvisuals.modules.hud.NotificationsModule;
import dev.bedvisuals.modules.visuals.ClickGuiModule;
import dev.bedvisuals.render.SmoothFontRenderer;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import net.minecraft.client.Minecraft;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String DEFAULT_CONFIG = "default";
    private static final String ACTIVE_POINTER_FILE = "active_config.txt";
    private static final String SERVER_PROFILES_FILE = "server_profiles.json";
    public static final ConfigManager INSTANCE = new ConfigManager();

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "BedVisuals-ConfigIO");
            t.setDaemon(true);
            return t;
        }
    });

    private volatile String activeConfigName = DEFAULT_CONFIG;
    private volatile boolean dirty = false;
    private volatile long lastDirtyTime = 0L;
    private volatile boolean loading = false;
    private final Map<String, String> serverProfiles = new LinkedHashMap<String, String>();
    private String lastServerKey = "";

    private ConfigManager() {
    }

    public Path getConfigDir() {
        Minecraft mc = Minecraft.getMinecraft();
        File root = (mc != null && mc.mcDataDir != null) ? mc.mcDataDir : new File(".");
        return new File(new File(root, "config"), "bedvisuals").toPath();
    }

    public String getActiveConfigName() {
        return this.activeConfigName;
    }

    public boolean isLoading() {
        return this.loading;
    }

    public void markDirty() {
        if (!this.loading) {
            this.dirty = true;
            this.lastDirtyTime = System.currentTimeMillis();
        }
    }

    public void tickAutoSave() {
        if (this.dirty && !this.loading && System.currentTimeMillis() - this.lastDirtyTime > 900L) {
            this.dirty = false;
            this.saveAsync(this.activeConfigName);
        }
    }

    public void saveIfDirty() {
        if (this.dirty && !this.loading) {
            this.dirty = false;
            this.saveAsync(this.activeConfigName);
        }
    }

    public void flushSync() {
        if (this.dirty) {
            this.save(this.activeConfigName);
        }
    }

    public void loadDefault() {
        this.loadServerProfiles();
        String preferred = this.readActivePointer();
        if (preferred == null || preferred.isEmpty() || !Files.exists(this.resolveConfigPath(preferred)) || !this.load(preferred)) {
            Path defaultFile = this.resolveConfigPath(DEFAULT_CONFIG);
            if (Files.exists(defaultFile)) {
                if (!this.load(DEFAULT_CONFIG)) {
                    this.save(DEFAULT_CONFIG);
                }
            } else {
                this.save(DEFAULT_CONFIG);
            }
        }
    }

    public void resetAllToDefaults() {
        this.loading = true;
        try {
            ThemeManager.INSTANCE.loadAccentSilent(0, false, 0xFFFF3B5C, false, 0xFFFF8A5B, ThemeManager.ThemeAnimMode.WAVE);
            for (Module mod : ModuleManager.INSTANCE.getModules()) {
                mod.resetToDefaults();
                mod.setFavoriteSilent(false);
                if (mod instanceof HudModule) {
                    ((HudModule) mod).resetPosition();
                }
            }
            if (ClickGuiModule.INSTANCE != null) {
                SmoothFontRenderer.setFontStyle(ClickGuiModule.INSTANCE.fontFamily.getValue());
            }
        } finally {
            this.loading = false;
        }
        this.save(this.activeConfigName);
        NotificationsModule.pushInfo("BedVisuals", Lang.tr("Reset All"));
    }

    public List<String> listConfigs() {
        List<String> names = new ArrayList<String>();
        Path dir = this.getConfigDir();
        if (!Files.exists(dir)) {
            names.add(DEFAULT_CONFIG);
            return names;
        }
        File[] files = dir.toFile().listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isFile() && f.getName().endsWith(".json") && !SERVER_PROFILES_FILE.equalsIgnoreCase(f.getName())) {
                    String n = f.getName().substring(0, f.getName().length() - 5);
                    if (!n.isEmpty()) {
                        names.add(n);
                    }
                }
            }
        }
        Collections.sort(names);
        if (!names.contains(DEFAULT_CONFIG)) {
            names.add(0, DEFAULT_CONFIG);
        }
        return names;
    }

    public boolean delete(String name) {
        String safe = sanitizeName(name);
        if (DEFAULT_CONFIG.equals(safe)) {
            return false;
        }
        try {
            boolean deleted = Files.deleteIfExists(this.resolveConfigPath(safe));
            if (deleted && safe.equals(this.activeConfigName)) {
                this.load(DEFAULT_CONFIG);
            }
            return deleted;
        } catch (IOException ignored) {
            return false;
        }
    }

    public void bindCurrentServerToProfile(String configName) {
        String key = ServerProfileManager.INSTANCE.getCurrentIp().toLowerCase(Locale.ROOT);
        if (key.isEmpty() || "singleplayer".equals(key)) {
            return;
        }
        this.serverProfiles.put(key, sanitizeName(configName));
        this.saveServerProfiles();
        NotificationsModule.pushInfo("Server Profile", key + " -> " + sanitizeName(configName));
    }

    public void tickServerAutoProfile(Minecraft mc) {
        if (mc == null || mc.theWorld == null) {
            this.lastServerKey = "";
            return;
        }
        String key = ServerProfileManager.INSTANCE.getCurrentIp().toLowerCase(Locale.ROOT);
        if (!key.equals(this.lastServerKey)) {
            this.lastServerKey = key;
            String bound = this.serverProfiles.get(key);
            if (bound != null && !bound.isEmpty() && !bound.equals(this.activeConfigName) && Files.exists(this.resolveConfigPath(bound))) {
                if (this.load(bound)) {
                    NotificationsModule.pushInfo("Auto Profile", bound + " (" + ServerProfileManager.INSTANCE.getCurrentBrand().displayName + ")");
                }
            }
        }
    }

    public String exportToShareCode() {
        try {
            String json = GSON.toJson(this.buildConfigJson());
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            GZIPOutputStream gzip = new GZIPOutputStream(baos);
            try {
                gzip.write(json.getBytes(StandardCharsets.UTF_8));
            } finally {
                gzip.close();
            }
            return "BV1:" + Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (Throwable t) {
            return null;
        }
    }

    public boolean importFromShareCode(String code) {
        if (code == null || !code.trim().startsWith("BV1:")) {
            return false;
        }
        try {
            byte[] raw = Base64.getDecoder().decode(code.trim().substring(4));
            GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(raw));
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buf = new byte[1024];
            int n;
            try {
                while ((n = gzip.read(buf)) != -1) {
                    baos.write(buf, 0, n);
                }
            } finally {
                gzip.close();
            }
            String json = new String(baos.toByteArray(), StandardCharsets.UTF_8);
            JsonObject root = new JsonParser().parse(json).getAsJsonObject();
            this.applyConfigJson(root);
            this.save(this.activeConfigName);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private void saveAsync(String name) {
        final String safeName = sanitizeName(name);
        final String jsonSnapshot = GSON.toJson(this.buildConfigJson());
        this.activeConfigName = safeName;
        IO_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    writeAtomic(resolveConfigPath(safeName), jsonSnapshot);
                    writeActivePointer(safeName);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public boolean save(String name) {
        String safeName = sanitizeName(name);
        try {
            String jsonSnapshot = GSON.toJson(this.buildConfigJson());
            this.writeAtomic(this.resolveConfigPath(safeName), jsonSnapshot);
            this.activeConfigName = safeName;
            this.writeActivePointer(safeName);
            this.dirty = false;
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean load(String name) {
        String safeName = sanitizeName(name);
        Path path = this.resolveConfigPath(safeName);
        if (!Files.exists(path)) {
            return false;
        }
        try {
            String raw = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
            JsonElement parsed = new JsonParser().parse(raw);
            if (!parsed.isJsonObject()) {
                return false;
            }
            this.applyConfigJson(parsed.getAsJsonObject());
            this.activeConfigName = safeName;
            this.writeActivePointer(safeName);
            this.dirty = false;
            return true;
        } catch (Throwable e) {
            e.printStackTrace();
            return false;
        }
    }

    private JsonObject buildConfigJson() {
        JsonObject root = new JsonObject();
        root.addProperty("version", 1);

        JsonObject theme = new JsonObject();
        theme.addProperty("accentIndex", ThemeManager.INSTANCE.getAccentIndex());
        theme.addProperty("useCustom", ThemeManager.INSTANCE.isUsingCustomColor());
        theme.addProperty("customColor", ThemeManager.INSTANCE.getCustomAccentColor());
        theme.addProperty("useCustomSecondary", ThemeManager.INSTANCE.isUsingCustomSecondary());
        theme.addProperty("customSecondary", ThemeManager.INSTANCE.getCustomSecondaryColor());
        theme.addProperty("animMode", ThemeManager.INSTANCE.getAnimMode().name());
        theme.addProperty("guiStyle", ClickGuiManager.getStyle().name());
        root.add("theme", theme);

        JsonObject mods = new JsonObject();
        for (Module m : ModuleManager.INSTANCE.getModules()) {
            JsonObject mo = new JsonObject();
            mo.addProperty("enabled", m.isEnabled());
            mo.addProperty("key", m.getKeyCode());
            mo.addProperty("favorite", m.isFavorite());

            if (m instanceof HudModule) {
                HudModule hm = (HudModule) m;
                JsonObject hud = new JsonObject();
                hud.addProperty("x", hm.getHudX());
                hud.addProperty("y", hm.getHudY());
                hud.addProperty("scale", hm.getHudScale());
                hud.addProperty("ar", hm.isAnchoredRight());
                hud.addProperty("rm", hm.getRightMargin());
                hud.addProperty("ab", hm.isAnchoredBottom());
                hud.addProperty("bm", hm.getBottomMargin());
                mo.add("hud", hud);
            }

            JsonObject sets = new JsonObject();
            for (Setting<?> s : m.getSettings()) {
                if (s instanceof BooleanSetting) {
                    sets.addProperty(s.getName(), ((BooleanSetting) s).isEnabled());
                } else if (s instanceof NumberSetting) {
                    sets.addProperty(s.getName(), ((NumberSetting) s).getDouble());
                } else if (s instanceof ModeSetting) {
                    sets.addProperty(s.getName(), ((ModeSetting) s).getValue());
                } else if (s instanceof ColorSetting) {
                    JsonObject co = new JsonObject();
                    co.addProperty("rgb", ((ColorSetting) s).getRawRgb());
                    co.addProperty("sync", ((ColorSetting) s).isSyncTheme());
                    sets.add(s.getName(), co);
                } else if (s instanceof StringSetting) {
                    sets.addProperty(s.getName(), ((StringSetting) s).getValue());
                } else if (s instanceof KeybindSetting) {
                    sets.addProperty(s.getName(), ((KeybindSetting) s).getKeyCode());
                }
            }
            mo.add("settings", sets);
            mods.add(m.getName(), mo);
        }
        root.add("modules", mods);
        return root;
    }

    private void applyConfigJson(JsonObject root) {
        this.loading = true;
        try {
            if (root.has("theme") && root.get("theme").isJsonObject()) {
                JsonObject t = root.getAsJsonObject("theme");
                int idx = t.has("accentIndex") ? t.get("accentIndex").getAsInt() : 0;
                boolean uc = t.has("useCustom") && t.get("useCustom").getAsBoolean();
                int cc = t.has("customColor") ? t.get("customColor").getAsInt() : 0xFFFF3B5C;
                boolean ucs = t.has("useCustomSecondary") && t.get("useCustomSecondary").getAsBoolean();
                int csc = t.has("customSecondary") ? t.get("customSecondary").getAsInt() : 0xFFFF8A5B;
                ThemeManager.ThemeAnimMode mode = t.has("animMode")
                    ? ThemeManager.ThemeAnimMode.fromId(t.get("animMode").getAsString())
                    : ThemeManager.ThemeAnimMode.WAVE;
                ThemeManager.INSTANCE.loadAccentSilent(idx, uc, cc, ucs, csc, mode);
                if (t.has("guiStyle")) {
                    ClickGuiManager.GuiStyle gs = "SIDEBAR_GRID".equalsIgnoreCase(t.get("guiStyle").getAsString())
                        ? ClickGuiManager.GuiStyle.SIDEBAR_GRID
                        : ClickGuiManager.GuiStyle.LIQUID_BED;
                    ClickGuiManager.setStyleSilent(gs);
                }
            }

            if (root.has("modules") && root.get("modules").isJsonObject()) {
                JsonObject mods = root.getAsJsonObject("modules");
                for (Module m : ModuleManager.INSTANCE.getModules()) {
                    if (!mods.has(m.getName()) || !mods.get(m.getName()).isJsonObject()) {
                        continue;
                    }
                    JsonObject mo = mods.getAsJsonObject(m.getName());
                    if (mo.has("key")) {
                        m.setKeyCodeSilent(mo.get("key").getAsInt());
                    }
                    if (mo.has("favorite")) {
                        m.setFavoriteSilent(mo.get("favorite").getAsBoolean());
                    }
                    if (mo.has("settings") && mo.get("settings").isJsonObject()) {
                        JsonObject sets = mo.getAsJsonObject("settings");
                        for (Setting<?> s : m.getSettings()) {
                            if (!sets.has(s.getName())) {
                                continue;
                            }
                            JsonElement el = sets.get(s.getName());
                            try {
                                if (s instanceof BooleanSetting) {
                                    ((BooleanSetting) s).setValueSilent(el.getAsBoolean());
                                } else if (s instanceof NumberSetting) {
                                    ((NumberSetting) s).setValueSilent(el.getAsDouble());
                                } else if (s instanceof ModeSetting) {
                                    ((ModeSetting) s).setValueSilent(el.getAsString());
                                } else if (s instanceof ColorSetting && el.isJsonObject()) {
                                    JsonObject co = el.getAsJsonObject();
                                    if (co.has("rgb")) {
                                        ((ColorSetting) s).setValueSilent(co.get("rgb").getAsInt());
                                    }
                                    if (co.has("sync")) {
                                        ((ColorSetting) s).setSyncThemeSilent(co.get("sync").getAsBoolean());
                                    }
                                } else if (s instanceof StringSetting) {
                                    ((StringSetting) s).setValueSilent(el.getAsString());
                                } else if (s instanceof KeybindSetting) {
                                    ((KeybindSetting) s).setValueSilent(el.getAsInt());
                                }
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                    if (m instanceof HudModule && mo.has("hud") && mo.get("hud").isJsonObject()) {
                        HudModule hm = (HudModule) m;
                        JsonObject hud = mo.getAsJsonObject("hud");
                        if (hud.has("x")) hm.setHudX(hud.get("x").getAsFloat());
                        if (hud.has("y")) hm.setHudY(hud.get("y").getAsFloat());
                        if (hud.has("scale")) hm.setHudScale(hud.get("scale").getAsFloat());
                        if (hud.has("ar")) {
                            hm.restoreAnchors(
                                hud.get("ar").getAsBoolean(),
                                hud.has("rm") ? hud.get("rm").getAsFloat() : 4.0F,
                                hud.has("ab") && hud.get("ab").getAsBoolean(),
                                hud.has("bm") ? hud.get("bm").getAsFloat() : 4.0F
                            );
                        }
                    }
                    if (mo.has("enabled")) {
                        m.setEnabledSilent(mo.get("enabled").getAsBoolean());
                    }
                }
            }
            if (ClickGuiModule.INSTANCE != null) {
                ClickGuiModule.syncThemeIdCache();
                SmoothFontRenderer.setFontStyle(ClickGuiModule.INSTANCE.fontFamily.getValue());
            }
        } finally {
            this.loading = false;
        }
    }

    private void loadServerProfiles() {
        Path p = this.getConfigDir().resolve(SERVER_PROFILES_FILE);
        if (!Files.exists(p)) {
            return;
        }
        try {
            String raw = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
            JsonObject obj = new JsonParser().parse(raw).getAsJsonObject();
            this.serverProfiles.clear();
            for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
                this.serverProfiles.put(e.getKey(), e.getValue().getAsString());
            }
        } catch (Throwable ignored) {
        }
    }

    private void saveServerProfiles() {
        JsonObject obj = new JsonObject();
        for (Map.Entry<String, String> e : this.serverProfiles.entrySet()) {
            obj.addProperty(e.getKey(), e.getValue());
        }
        try {
            this.writeAtomic(this.getConfigDir().resolve(SERVER_PROFILES_FILE), GSON.toJson(obj));
        } catch (IOException ignored) {
        }
    }

    private Path resolveConfigPath(String name) {
        return this.getConfigDir().resolve(sanitizeName(name) + ".json");
    }

    private String readActivePointer() {
        Path p = this.getConfigDir().resolve(ACTIVE_POINTER_FILE);
        if (!Files.exists(p)) {
            return null;
        }
        try {
            return new String(Files.readAllBytes(p), StandardCharsets.UTF_8).trim();
        } catch (IOException ignored) {
            return null;
        }
    }

    private void writeActivePointer(String name) {
        try {
            this.writeAtomic(this.getConfigDir().resolve(ACTIVE_POINTER_FILE), name);
        } catch (IOException ignored) {
        }
    }

    private void writeAtomic(Path target, String content) throws IOException {
        Files.createDirectories(target.getParent());
        Path tmp = target.resolveSibling(target.getFileName().toString() + ".tmp");
        Files.write(tmp, content.getBytes(StandardCharsets.UTF_8));
        try {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public static String sanitizeName(String name) {
        if (name == null) {
            return DEFAULT_CONFIG;
        }
        String clean = name.trim().replaceAll("[^a-zA-Z0-9_\\- ]", "").replace(' ', '_').toLowerCase(Locale.ROOT);
        return clean.isEmpty() ? DEFAULT_CONFIG : clean;
    }
}
