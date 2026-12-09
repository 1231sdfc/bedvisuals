package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.HudStyleRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Signature BedVisuals HUD: counts Iron, Gold, Diamonds, Emeralds, Wool, Fireballs, Pearls, Gapples
 * strictly inside YOUR OWN inventory (100% Lunar/Badlion legit!).
 */
public class BedWarsResourcesModule extends HudModule {
    public static BedWarsResourcesModule INSTANCE;

    public final BooleanSetting showExtras = this.addSetting(
        new BooleanSetting("Show Utility Items", "Also count Wool, Fireballs, Pearls & Gapples", true)
    );
    public final BooleanSetting hideZero = this.addSetting(
        new BooleanSetting("Hide Empty", "Hide utility items when count is 0 (always shows Iron/Gold/Dia/Em)", true)
    );

    private static final ItemStack ICON_IRON = new ItemStack(Items.iron_ingot);
    private static final ItemStack ICON_GOLD = new ItemStack(Items.gold_ingot);
    private static final ItemStack ICON_DIAMOND = new ItemStack(Items.diamond);
    private static final ItemStack ICON_EMERALD = new ItemStack(Items.emerald);
    private static final ItemStack ICON_WOOL = new ItemStack(Blocks.wool, 1, 14);
    private static final ItemStack ICON_FIREBALL = new ItemStack(Items.fire_charge);
    private static final ItemStack ICON_PEARL = new ItemStack(Items.ender_pearl);
    private static final ItemStack ICON_GAPPLE = new ItemStack(Items.golden_apple);

    public BedWarsResourcesModule() {
        super("BedWars Resources", "Live counter of Iron, Gold, Diamonds, Emeralds & wool in your inventory", true, 840.0F, 8.0F, 156.0F, 24.0F);
        INSTANCE = this;
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
        Minecraft mc = Minecraft.getMinecraft();
        int iron = 0, gold = 0, diamond = 0, emerald = 0, wool = 0, fireball = 0, pearl = 0, gapple = 0;

        if (previewMode) {
            iron = 48; gold = 16; diamond = 6; emerald = 4; wool = 64; fireball = 2; pearl = 1; gapple = 3;
        } else if (mc != null && mc.thePlayer != null && mc.thePlayer.inventory != null) {
            Item woolItem = Item.getItemFromBlock(Blocks.wool);
            ItemStack[] inv = mc.thePlayer.inventory.mainInventory;
            for (int i = 0; i < inv.length; i++) {
                ItemStack st = inv[i];
                if (st == null || st.getItem() == null) {
                    continue;
                }
                Item item = st.getItem();
                if (item == Items.iron_ingot) iron += st.stackSize;
                else if (item == Items.gold_ingot) gold += st.stackSize;
                else if (item == Items.diamond) diamond += st.stackSize;
                else if (item == Items.emerald) emerald += st.stackSize;
                else if (item == woolItem) wool += st.stackSize;
                else if (item == Items.fire_charge) fireball += st.stackSize;
                else if (item == Items.ender_pearl) pearl += st.stackSize;
                else if (item == Items.golden_apple) gapple += st.stackSize;
            }
        }

        ItemStack[] icons = new ItemStack[]{ICON_IRON, ICON_GOLD, ICON_DIAMOND, ICON_EMERALD, ICON_WOOL, ICON_FIREBALL, ICON_PEARL, ICON_GAPPLE};
        int[] counts = new int[]{iron, gold, diamond, emerald, wool, fireball, pearl, gapple};
        int[] tints = new int[]{0xFFE6ECF5, 0xFFFFD14D, 0xFF4BE3FF, 0xFF34EB8C, 0xFFFF6E7F, 0xFFFF8838, 0xFF28D6C5, 0xFFFFD859};

        int maxIdx = this.showExtras.isEnabled() ? 8 : 4;
        int visible = 0;
        for (int i = 0; i < maxIdx; i++) {
            if (i < 4 || !this.hideZero.isEnabled() || counts[i] > 0) {
                visible++;
            }
        }

        float cellW = 34.0F;
        this.width = Math.max(110.0F, 10.0F + visible * cellW);
        this.height = 24.0F;
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        HudStyleRenderer.drawPanel(0.0F, 0.0F, this.width, this.height, 7.0F, accent, 1.0F);

        float cx = 6.0F;
        for (int i = 0; i < maxIdx; i++) {
            if (i >= 4 && this.hideZero.isEnabled() && counts[i] == 0) {
                continue;
            }
            if (mc != null && mc.getRenderItem() != null) {
                GlStateManager.pushMatrix();
                RenderHelper.enableGUIStandardItemLighting();
                GlStateManager.enableDepth();
                GlStateManager.translate(cx, 4.5F, 0.0F);
                GlStateManager.scale(0.88F, 0.88F, 1.0F);
                mc.getRenderItem().renderItemAndEffectIntoGUI(icons[i], 0, 0);
                RenderHelper.disableStandardItemLighting();
                GlStateManager.disableDepth();
                GlStateManager.popMatrix();
            }
            String num = String.valueOf(counts[i]);
            int col = counts[i] > 0 ? tints[i] : GuiRenderUtil.TEXT_MUTED;
            GuiRenderUtil.drawScaledText(num, cx + 15.5F, 8.2F, 0.82F, col, false);
            cx += cellW;
        }
    }
}
