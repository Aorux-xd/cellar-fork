package com.console.cellar.minimap;

import com.console.cellar.utils.handlers.SpectatorKeyHandler;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

@SideOnly(value=Side.CLIENT)
public class MinimapOverlay
extends Gui {
    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }
        if (this.mc.player == null || this.mc.world == null || this.mc.gameSettings.showDebugInfo) {
            return;
        }
        if (!MinimapConfig.showMinimap) {
            return;
        }
        if (SpectatorKeyHandler.isCaughtSpectating(this.mc.player)) {
            return;
        }
        GL11.glPushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, (GlStateManager.SourceFactor)GlStateManager.SourceFactor.ONE, (GlStateManager.DestFactor)GlStateManager.DestFactor.ZERO);
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        ScaledResolution sr = event.getResolution();
        int mapSize = 140;
        int mapX = sr.getScaledWidth() - mapSize - 15;
        int mapY = 15;
        int centerX = mapX + mapSize / 2;
        int centerY = mapY + mapSize / 2;
        double pX = this.mc.player.posX;
        double pZ = this.mc.player.posZ;
        int pixelSize = 2;
        int radiusBlocks = mapSize / (2 * pixelSize);
        for (int xOffset = -radiusBlocks; xOffset < radiusBlocks; ++xOffset) {
            for (int zOffset = -radiusBlocks; zOffset < radiusBlocks; ++zOffset) {
                int worldZ;
                int worldX = (int)Math.floor(pX) + xOffset;
                BlockPos topPos = this.mc.world.getTopSolidOrLiquidBlock(new BlockPos(worldX, 0, worldZ = (int)Math.floor(pZ) + zOffset));
                if (topPos.getY() <= 0) continue;
                IBlockState state = this.mc.world.getBlockState(topPos.down());
                MapColor mapColor = state.getMapColor((IBlockAccess)this.mc.world, topPos.down());
                int colorRGB = mapColor.colorValue;
                int pixelX = centerX - xOffset * pixelSize;
                int pixelY = centerY - zOffset * pixelSize;
                if (pixelX - pixelSize < mapX || pixelX > mapX + mapSize || pixelY - pixelSize < mapY || pixelY > mapY + mapSize) continue;
                int r = ((colorRGB >> 16 & 0xFF) + 34) / 3;
                int g = ((colorRGB >> 8 & 0xFF) + 5) / 4;
                int b = ((colorRGB & 0xFF) + 5) / 4;
                GL11.glColor4f((float)((float)r / 255.0f), (float)((float)g / 255.0f), (float)((float)b / 255.0f), (float)0.85f);
                GL11.glBegin((int)7);
                GL11.glVertex2f((float)(pixelX - pixelSize), (float)(pixelY - pixelSize));
                GL11.glVertex2f((float)(pixelX - pixelSize), (float)pixelY);
                GL11.glVertex2f((float)pixelX, (float)pixelY);
                GL11.glVertex2f((float)pixelX, (float)(pixelY - pixelSize));
                GL11.glEnd();
            }
        }
        GL11.glColor4f((float)0.12f, (float)0.02f, (float)0.02f, (float)0.25f);
        GL11.glLineWidth((float)1.0f);
        GL11.glBegin((int)1);
        for (int lineY = mapY + 1; lineY < mapY + mapSize; lineY += 2) {
            GL11.glVertex2f((float)mapX, (float)lineY);
            GL11.glVertex2f((float)(mapX + mapSize), (float)lineY);
        }
        GL11.glEnd();
        for (Entity entity : this.mc.world.loadedEntityList) {
            double diffZ;
            double diffX;
            double distance;
            if (entity == null || entity == this.mc.player || (distance = Math.sqrt((diffX = entity.posX - pX) * diffX + (diffZ = entity.posZ - pZ) * diffZ)) > (double)MinimapConfig.enemyRenderDistance) continue;
            int renderX = centerX - (int)(diffX * (double)pixelSize);
            int renderY = centerY - (int)(diffZ * (double)this.scaleCoords());
            if (renderX <= mapX || renderX >= mapX + mapSize || renderY <= mapY || renderY >= mapY + mapSize) continue;
            if (entity instanceof EntityPlayer) {
                if (!MinimapConfig.showPlayers) continue;
                GL11.glColor4f((float)1.0f, (float)0.5f, (float)0.0f, (float)1.0f);
                this.drawMarker(renderX, renderY, 2);
                continue;
            }
            String className = entity.getClass().getName().toLowerCase();
            if (!className.contains("mappet") && !className.contains("entitynpc") || !MinimapConfig.showEnemies) continue;
            GL11.glColor4f((float)1.0f, (float)0.0f, (float)0.0f, (float)1.0f);
            this.drawMarker(renderX, renderY, 2);
        }
        GL11.glPushMatrix();
        GL11.glTranslated((double)centerX, (double)centerY, (double)0.0);
        GL11.glRotated((double)this.mc.player.rotationYaw, (double)0.0, (double)0.0, (double)1.0);
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        GL11.glBegin((int)4);
        GL11.glVertex2f((float)0.0f, (float)-6.0f);
        GL11.glVertex2f((float)-4.0f, (float)4.0f);
        GL11.glVertex2f((float)4.0f, (float)4.0f);
        GL11.glEnd();
        GL11.glPopMatrix();
        GL11.glColor4f((float)0.47843137f, (float)0.14509805f, (float)0.14509805f, (float)1.0f);
        GL11.glLineWidth((float)2.0f);
        GL11.glBegin((int)2);
        GL11.glVertex2f((float)mapX, (float)mapY);
        GL11.glVertex2f((float)(mapX + mapSize), (float)mapY);
        GL11.glVertex2f((float)(mapX + mapSize), (float)(mapY + mapSize));
        GL11.glVertex2f((float)mapX, (float)(mapY + mapSize));
        GL11.glEnd();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GL11.glPopMatrix();
    }

    private float scaleCoords() {
        return 2.0f;
    }

    private void drawMarker(int x, int y, int size) {
        GL11.glBegin((int)7);
        GL11.glVertex2f((float)(x - size), (float)(y - size));
        GL11.glVertex2f((float)(x - size), (float)(y + size));
        GL11.glVertex2f((float)(x + size), (float)(y + size));
        GL11.glVertex2f((float)(x + size), (float)(y - size));
        GL11.glEnd();
    }
}
