package dev.bedvisuals.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class ModuleManager {
    public static final ModuleManager INSTANCE = new ModuleManager();
    private final List<Module> modules = new ArrayList<Module>();

    private ModuleManager() {
    }

    public <T extends Module> T register(T module) {
        if (module != null && this.getByName(module.getName()) == null) {
            this.modules.add(module);
        }
        return module;
    }

    public List<Module> getModules() {
        return Collections.unmodifiableList(this.modules);
    }

    public List<Module> getByCategory(Category category) {
        List<Module> favs = new ArrayList<Module>();
        List<Module> rest = new ArrayList<Module>();
        for (Module m : this.modules) {
            if (m.getCategory() == category) {
                if (m.isFavorite()) {
                    favs.add(m);
                } else {
                    rest.add(m);
                }
            }
        }
        favs.addAll(rest);
        return favs;
    }

    public List<Module> search(String query) {
        if (query == null || query.trim().isEmpty()) {
            return this.getModules();
        }
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<Module> result = new ArrayList<Module>();
        for (Module m : this.modules) {
            String en = m.getName().toLowerCase(Locale.ROOT);
            String loc = Lang.moduleName(m).toLowerCase(Locale.ROOT);
            String desc = m.getDescription().toLowerCase(Locale.ROOT);
            String locDesc = Lang.moduleDesc(m).toLowerCase(Locale.ROOT);
            if (en.contains(q) || loc.contains(q) || desc.contains(q) || locDesc.contains(q)) {
                result.add(m);
            }
        }
        return result;
    }

    public Module getByName(String name) {
        if (name == null) {
            return null;
        }
        for (Module m : this.modules) {
            if (m.getName().equalsIgnoreCase(name)) {
                return m;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> clazz) {
        for (Module m : this.modules) {
            if (clazz.isInstance(m)) {
                return (T) m;
            }
        }
        return null;
    }

    public int countEnabled() {
        int count = 0;
        for (Module m : this.modules) {
            if (m.isEnabled()) {
                count++;
            }
        }
        return count;
    }

    public void onTick(Minecraft mc) {
        for (int i = 0; i < this.modules.size(); i++) {
            Module m = this.modules.get(i);
            if (m.isEnabled()) {
                m.onTick(mc);
            }
        }
        ConfigManager.INSTANCE.tickAutoSave();
    }
}
