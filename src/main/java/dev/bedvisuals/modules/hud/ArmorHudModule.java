package dev.bedvisuals.modules.hud;

import dev.bedvisuals.core.ThemeManager;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.HudStyleRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class ArmorHudModule extends HudModule {
    public static ArmorHudModule INSTANCE;

    private static final ItemStack[] PREVIEW_ARMOR = new ItemStack[]{
        new ItemStack(Items.diamond_helmet),
        new ItemStack(Items.diamond_chestplate),
        new ItemStack(Items.iron_leggings),
        new ItemStack(Items.iron_boots)
    };

    public ArmorHudModule() {
        super("Armor HUD", "Clean armor & durability display", true, 8.0F, 430.0F, 92.0F, 24.0F);
        INSTANCE = this;
    }

    @Override
    public void renderHud(float partialTicks, boolean previewMode) {
        Minecraft mc = Minecraft.getMinecraft();
        ItemStack[] stacks = new ItemStack[4];
        int count = 0;
        if (previewMode) {
            stacks = PREVIEW_ARMOR;
            count = 4;
        } else if (mc != null && mc.thePlayer != null) {
            for (int i = 3; i >= 0; i--) {
                ItemStack st = mc.thePlayer.inventory.armorInventory[i];
                if (st != null) {
                    stacks[count++] = st;
                }
            }
        }
        if (count == 0) {
            return;
        }
        this.width = 8.0F + count * 21.0F;
        this.height = 24.0F;
        int accent = ThemeManager.INSTANCE.getSmoothAccentColor();

        HudStyleRenderer.drawPanel(0.0F, 0.0F, this.width, this.height, 7.0F, accent, 1.0F);

        float cx = 6.0F;
        for (int i = 0; i < count; i++) {
            ItemStack st = stacks[i];
            if (mc != null && mc.getRenderItem() != null) {
                GlStateManager.pushMatrix();
                RenderHelper.enableGUIStandardItemLighting();
                GlStateManager.enableDepth();
                GlStateManager.translate(cx, 3.0F, 0.0F);
                mc.getRenderItem().renderItemAndEffectIntoGUI(st, 0, 0);
                RenderHelper.disableStandardItemLighting();
                GlStateManager.disableDepth();
                GlStateManager.popMatrix();
            }
            if (st.isItemStackDamageable() && st.getMaxDamage() > 0) {
                float pct = Math.max(0.0F, Math.min(1.0F, 1.0F - (float) st.getItemDamage() / st.getMaxDamage()));
                int barCol = pct > 0.5F ? 0xFF34EB8C : (pct > 0.25F ? 0xFFFFC83D : 0xFFFF3B5C);
                GuiRenderUtil.fillRoundedRect(cx + 1.0F, 20.0F, 14.0F, 2.0F, 1.0F, 0x55000000);
                GuiRenderUtil.fillRoundedRect(cx + 1.0F, 20.0F, 14.0F * pct, 2.0F, 1.0F, barCol);
            }
            cx += 21.0F;
        }
    }
}
