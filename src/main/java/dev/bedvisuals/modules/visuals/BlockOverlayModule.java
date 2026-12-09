package dev.bedvisuals.modules.visuals;

import dev.bedvisuals.core.BooleanSetting;
import dev.bedvisuals.core.Category;
import dev.bedvisuals.core.ColorSetting;
import dev.bedvisuals.core.Module;
import dev.bedvisuals.core.NumberSetting;
import dev.bedvisuals.render.GuiRenderUtil;
import dev.bedvisuals.render.Render3DUtil;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;

public class BlockOverlayModule extends Module {
    public static BlockOverlayModule INSTANCE;

    public final ColorSetting color = this.addSetting(new ColorSetting("Color", "Block highlight color", 0xFFFF3B5C, true));
    public final NumberSetting lineWidth = this.addSetting(new NumberSetting("Outline Width", "Outline line thickness", 2.0, 0.5, 5.0, 0.25, "px"));
    public final BooleanSetting fillBlock = this.addSetting(new BooleanSetting("Fill Block", "Subtle translucent fill on hovered block", true));
    public final NumberSetting fillOpacity = this.addSetting(new NumberSetting("Opacity", "Translucent fill opacity", 18.0, 4.0, 50.0, 2.0, "%"));

    public BlockOverlayModule() {
        super("Block Overlay", "Clean customizable outline & translucent fill for targeted blocks", Category.VISUALS, true);
        INSTANCE = this;
    }

    public boolean renderOverlay(EntityPlayer player, MovingObjectPosition target, float partialTicks) {
        if (!this.isEnabled() || target == null || target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return false;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null) {
            return false;
        }
        BlockPos pos = target.getBlockPos();
        Block block = mc.theWorld.getBlockState(pos).getBlock();
        if (block.getMaterial() == Material.air || !mc.theWorld.getWorldBorder().contains(pos)) {
            return false;
        }
        block.setBlockBoundsBasedOnState(mc.theWorld, pos);
        double dx = Render3DUtil.interp(player.lastTickPosX, player.posX, partialTicks);
        double dy = Render3DUtil.interp(player.lastTickPosY, player.posY, partialTicks);
        double dz = Render3DUtil.interp(player.lastTickPosZ, player.posZ, partialTicks);
        AxisAlignedBB bb = block.getSelectedBoundingBox(mc.theWorld, pos)
            .expand(0.0025, 0.0025, 0.0025)
            .offset(-dx, -dy, -dz);

        int col = this.color.getColor();
        Render3DUtil.begin3D(true);
        if (this.fillBlock.isEnabled()) {
            Render3DUtil.drawFilledBoundingBox(bb, GuiRenderUtil.withAlpha(col, this.fillOpacity.getFloat() / 100.0F));
        }
        Render3DUtil.drawOutlinedBoundingBox(bb, this.lineWidth.getFloat(), GuiRenderUtil.withAlpha(col, 0.92F));
        Render3DUtil.end3D();
        return true;
    }
}
