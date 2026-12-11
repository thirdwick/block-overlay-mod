package com.thirdwick.blockoverlay.render;

import net.minecraft.client.Minecraft;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import com.thirdwick.blockoverlay.BlockOverlayMod;
import com.thirdwick.blockoverlay.config.BlockOverlayConfig;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BlockOverlayRenderer {
    private static final float[][] COLORS = { { 0.0f, 1.0f, 1.0f }, { 1.0f, 1.0f, 0.0f }, { 0.0f, 1.0f, 0.0f },
            { 1.0f, 0.0f, 0.0f }, { 1.0f, 1.0f, 1.0f } };

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        BlockOverlayConfig config = BlockOverlayMod.config;
        if (config == null || !config.enabled) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.theWorld == null || minecraft.objectMouseOver == null
                || minecraft.objectMouseOver.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return;
        }

        MovingObjectPosition hit = minecraft.objectMouseOver;
        World world = minecraft.theWorld;
        BlockPos pos = hit.getBlockPos();
        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        List<AxisAlignedBB> boxes = getShapeBoxes(config, world, pos, state, block);
        if (boxes.isEmpty()) {
            return;
        }

        float[] outlineColor = getOutlineColor(config);
        int fillColorRgb = config.fillColor.getRGB();
        float[] fillColor = getColor(fillColorRgb);
        float fillAlpha = ((fillColorRgb >>> 24) & 0xFF) / 255f;
        double cameraX = minecraft.getRenderManager().viewerPosX;
        double cameraY = minecraft.getRenderManager().viewerPosY;
        double cameraZ = minecraft.getRenderManager().viewerPosZ;

        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableTexture2D();
        GlStateManager.depthMask(false);
        try {
            if (config.fillEnabled && fillAlpha > 0f) {
                GlStateManager.disableCull();
                GlStateManager.color(fillColor[0], fillColor[1], fillColor[2], fillAlpha);
                for (AxisAlignedBB box : boxes) {
                    drawFilledBox(box.expand(0.002, 0.002, 0.002).offset(-cameraX, -cameraY, -cameraZ));
                }
                GlStateManager.enableCull();
            }

            GL11.glLineWidth(config.thickness);
            GlStateManager.color(outlineColor[0], outlineColor[1], outlineColor[2], 0.9f);
            for (AxisAlignedBB box : boxes) {
                RenderGlobal
                        .drawSelectionBoundingBox(box.expand(0.002, 0.002, 0.002).offset(-cameraX, -cameraY, -cameraZ));
            }
        } finally {
            GL11.glLineWidth(1f);
            GlStateManager.color(1f, 1f, 1f, 1f);
            GlStateManager.enableCull();
            GlStateManager.depthMask(true);
            GlStateManager.enableTexture2D();
            GlStateManager.disableBlend();
        }
    }

    private List<AxisAlignedBB> getShapeBoxes(BlockOverlayConfig config, World world, BlockPos pos, IBlockState state,
            Block block) {
        if (config.shape == 1) {
            List<AxisAlignedBB> boxes = new ArrayList<AxisAlignedBB>();
            block.addCollisionBoxesToList(world, pos, state, new AxisAlignedBB(pos.getX(), pos.getY(), pos.getZ(),
                    pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1), boxes, null);
            return boxes;
        }

        if (config.shape == 2) {
            return Collections.singletonList(new AxisAlignedBB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1,
                    pos.getY() + 1, pos.getZ() + 1));
        }

        AxisAlignedBB selectionBox = block.getSelectedBoundingBox(world, pos);
        return selectionBox == null ? Collections.<AxisAlignedBB>emptyList() : Collections.singletonList(selectionBox);
    }

    private float[] getOutlineColor(BlockOverlayConfig config) {
        if (config.outlineColorSource == 1) {
            return getColor(config.customOutlineColor.getRGB());
        }

        int colorIndex = Math.max(0, Math.min(config.color, COLORS.length - 1));
        return COLORS[colorIndex];
    }

    private float[] getColor(int rgb) {
        return new float[] { ((rgb >> 16) & 0xFF) / 255f, ((rgb >> 8) & 0xFF) / 255f, (rgb & 0xFF) / 255f };
    }

    private void drawFilledBox(AxisAlignedBB box) {
        WorldRenderer renderer = Tessellator.getInstance().getWorldRenderer();
        renderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);

        addQuad(renderer, box.minX, box.minY, box.minZ, box.maxX, box.minY, box.minZ, box.maxX, box.minY, box.maxZ,
                box.minX, box.minY, box.maxZ);
        addQuad(renderer, box.minX, box.maxY, box.minZ, box.minX, box.maxY, box.maxZ, box.maxX, box.maxY, box.maxZ,
                box.maxX, box.maxY, box.minZ);
        addQuad(renderer, box.minX, box.minY, box.minZ, box.minX, box.minY, box.maxZ, box.minX, box.maxY, box.maxZ,
                box.minX, box.maxY, box.minZ);
        addQuad(renderer, box.maxX, box.minY, box.minZ, box.maxX, box.maxY, box.minZ, box.maxX, box.maxY, box.maxZ,
                box.maxX, box.minY, box.maxZ);
        addQuad(renderer, box.minX, box.minY, box.minZ, box.minX, box.maxY, box.minZ, box.maxX, box.maxY, box.minZ,
                box.maxX, box.minY, box.minZ);
        addQuad(renderer, box.minX, box.minY, box.maxZ, box.maxX, box.minY, box.maxZ, box.maxX, box.maxY, box.maxZ,
                box.minX, box.maxY, box.maxZ);

        Tessellator.getInstance().draw();
    }

    private void addQuad(WorldRenderer renderer, double x1, double y1, double z1, double x2, double y2, double z2,
            double x3, double y3, double z3, double x4, double y4, double z4) {
        renderer.pos(x1, y1, z1).endVertex();
        renderer.pos(x2, y2, z2).endVertex();
        renderer.pos(x3, y3, z3).endVertex();
        renderer.pos(x4, y4, z4).endVertex();
    }
}
