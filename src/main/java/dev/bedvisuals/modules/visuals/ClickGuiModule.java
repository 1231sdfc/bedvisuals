package dev.bedvisuals.modules.visuals;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.ConfigManager;
import dev.bedvisuals.core.ModeSetting;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;
import dev.bedvisuals.gui.ClickGuiManager;
import dev.bedvisuals.gui.LiquidBedScreen;
import dev.bedvisuals.gui.SidebarGridScreen;
import dev.bedvisuals.render.SmoothFontRenderer;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

public class ClickGuiModule extends Module {
    public static ClickGuiModule INSTANCE;
    public static final int THEME_GLASS = 0;
    public static final int THEME_GLOSSY = 1;
    public static final int THEME_HARD = 2;
    public static final int THEME_MAXIMALISM = 3;
    private static volatile int cachedThemeId = 0;
    public static final List<String> HUD_THEMES = Arrays.asList("Glass", "Glossy", "Hard", "Maximalism");

    public final ModeSetting language = this.addSetting(
        new ModeSetting("Language", "Interface language (Russian / English)", "Русский", Arrays.asList("Русский", "English"))
    );
    public final ModeSetting guiStyle = this.addSetting(
        new ModeSetting("GUI Style", "Switch between Liquid Bed and Sidebar Grid layouts", "Liquid Bed", Arrays.asList("Liquid Bed", "Sidebar Grid"))
    );
    public final BooleanSetting smoothMode = this.addSetting(
        new BooleanSetting("Smooth Mode", "TrueType anti-aliased fonts & SDF rounded UI/HUD", true)
    );
    public final ModeSetting fontFamily = this.addSetting(
        new ModeSetting("Font Family", "Live smooth TrueType font family", "Modern", Arrays.asList("Modern", "Geometric", "Mono", "Bold"))
    );
    public final NumberSetting fontSize = this.addSetting(
        new NumberSetting("Font Size", "Global ClickGUI & HUD text scale", 1.0, 0.75, 1.35, 0.05, "x")
    );
    public final NumberSetting guiScale = this.addSetting(
        new NumberSetting("GUI Scale", "ClickGUI window size multiplier", 1.0, 0.75, 1.25, 0.05, "x")
    );
    public final NumberSetting cornerRadius = this.addSetting(
        new NumberSetting("Corner Radius", "Panel roundness in ClickGUI & HUD", 9.0, 2.0, 14.0, 1.0, "px")
    );
    public final NumberSetting glassOpacity = this.addSetting(
        new NumberSetting("Glass Opacity", "Opacity of glass backgrounds", 92.0, 50.0, 100.0, 2.0, "%")
    );
    public final ModeSetting hudTheme = this.addSetting(
        new ModeSetting("HUD Theme", "4 signature HUD designs: Glass, Glossy, Hard, Maximalism", "Glass", HUD_THEMES)
    );
    public final BooleanSetting customMainMenu = this.addSetting(
        new BooleanSetting("Custom Main Menu", "Sleek BedVisuals main menu with 1-click BedWars server shortcuts", true)
    );

    public ClickGuiModule() {
        super("Click GUI", "Smooth SDF mode, TrueType font, GUI scale & 4 HUD themes", Category.VISUALS, true);
        INSTANCE = this;
        this.fontFamily.onChange(new Consumer<String>() {
            @Override
            public void accept(String val) {
                if (val != null) {
                    SmoothFontRenderer.setFontStyle(val);
                }
            }
        });
        this.hudTheme.onChange(new Consumer<String>() {
            @Override
            public void accept(String val) {
                syncThemeIdCache();
            }
        });
        syncThemeIdCache();
        this.guiStyle.onChange(new Consumer<String>() {
            @Override
            public void accept(String val) {
                if (val != null) {
                    ClickGuiManager.GuiStyle target = "Sidebar Grid".equalsIgnoreCase(val)
                        ? ClickGuiManager.GuiStyle.SIDEBAR_GRID
                        : ClickGuiManager.GuiStyle.LIQUID_BED;
                    if (ClickGuiManager.getStyle() != target) {
                        ClickGuiManager.setStyleSilent(target);
                        if (!ConfigManager.INSTANCE.isLoading()) {
                            Minecraft mc = Minecraft.getMinecraft();
                            if (mc != null && (mc.currentScreen instanceof LiquidBedScreen || mc.currentScreen instanceof SidebarGridScreen)) {
                                mc.displayGuiScreen(ClickGuiManager.createScreen());
                            }
                        }
                    }
                }
            }
        });
    }

    public static boolean isRussian() {
        return INSTANCE == null || !"English".equalsIgnoreCase(INSTANCE.language.getValue());
    }

    public static boolean isSmoothMode() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.smoothMode.isEnabled();
    }

    public static float getFontSizeMultiplier() {
        return INSTANCE != null ? INSTANCE.fontSize.getFloat() : 1.0F;
    }

    public static float getGuiScaleMultiplier() {
        return INSTANCE != null ? INSTANCE.guiScale.getFloat() : 1.0F;
    }

    public static int getCornerRadius() {
        return INSTANCE != null ? INSTANCE.cornerRadius.getInt() : 9;
    }

    public static float getGlassOpacity() {
        return INSTANCE != null ? INSTANCE.glassOpacity.getFloat() / 100.0F : 0.92F;
    }

    public static String getActiveHudTheme() {
        return INSTANCE != null ? INSTANCE.hudTheme.getValue() : "Glass";
    }

    public static int getActiveHudThemeId() {
        return cachedThemeId;
    }

    public static boolean isCustomMainMenuEnabled() {
        return INSTANCE != null && INSTANCE.isEnabled() && INSTANCE.customMainMenu.isEnabled();
    }

    public static void syncThemeIdCache() {
        String v = getActiveHudTheme();
        if ("Hard".equalsIgnoreCase(v)) {
            cachedThemeId = THEME_HARD;
        } else if ("Maximalism".equalsIgnoreCase(v)) {
            cachedThemeId = THEME_MAXIMALISM;
        } else if ("Glossy".equalsIgnoreCase(v)) {
            cachedThemeId = THEME_GLOSSY;
        } else {
            cachedThemeId = THEME_GLASS;
        }
    }

    public static void syncGuiStyleSetting(ClickGuiManager.GuiStyle style) {
        if (INSTANCE != null && style != null) {
            String target = style == ClickGuiManager.GuiStyle.SIDEBAR_GRID ? "Sidebar Grid" : "Liquid Bed";
            if (!target.equalsIgnoreCase(INSTANCE.guiStyle.getValue())) {
                INSTANCE.guiStyle.setValue(target);
            }
        }
    }
}
