package com.console.cellar.gui;

import com.console.cellar.utils.handlers.SpectatorKeyHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class SpectatorOverlay extends Gui {
    private static final int BOX_COLOR = 0xE0460000;
    private static final int BORDER_COLOR = 0xFF8C0000;
    private static final int TEXT_COLOR = 0xFFFFFF;

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Pre event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || !SpectatorKeyHandler.isCaughtSpectating(mc.player)) {
            return;
        }
        if (event.getType() == RenderGameOverlayEvent.ElementType.HOTBAR) {
            event.setCanceled(true);
            return;
        }
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }

        ScaledResolution sr = event.getResolution();
        int screenWidth = sr.getScaledWidth();
        int screenHeight = sr.getScaledHeight();
        EntityPlayer target = SpectatorKeyHandler.getCurrentTarget();

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, (GlStateManager.SourceFactor)GlStateManager.SourceFactor.ONE, (GlStateManager.DestFactor)GlStateManager.DestFactor.ZERO);

        this.drawTopBar(mc, screenWidth, target);
        this.drawBottomBar(mc, screenWidth, screenHeight);

        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    private void drawBox(int x, int y, int width, int height) {
        this.drawRect(x, y, x + width, y + height, BOX_COLOR);
        this.drawHorizontalLine(x, x + width - 1, y, BORDER_COLOR);
        this.drawHorizontalLine(x, x + width - 1, y + height - 1, BORDER_COLOR);
        this.drawVerticalLine(x, y, y + height - 1, BORDER_COLOR);
        this.drawVerticalLine(x + width - 1, y, y + height - 1, BORDER_COLOR);
    }

    private void drawTopBar(Minecraft mc, int screenWidth, EntityPlayer target) {
        String label = target != null ? "НАБЛЮДЕНИЕ ЗА: " + target.getName() : "НЕТ ИГРОКОВ ДЛЯ НАБЛЮДЕНИЯ";

        int labelWidth = mc.fontRenderer.getStringWidth(label);
        int boxWidth = labelWidth + 30;
        int boxHeight = 22;
        int x = screenWidth / 2 - boxWidth / 2;
        int y = 10;

        this.drawBox(x, y, boxWidth, boxHeight);
        int textY = y + (boxHeight - 8) / 2;
        int textX = x + 15;
        mc.fontRenderer.drawStringWithShadow(label, (float)textX, (float)textY, TEXT_COLOR);
    }

    private void drawBottomBar(Minecraft mc, int screenWidth, int screenHeight) {
        String prevText = "◄ Пред [A]";
        String viewText = "Сменить вид [G]";
        String nextText = "След [D] ►";

        int gap = 8;
        int padding = 12;
        int prevW = mc.fontRenderer.getStringWidth(prevText) + padding * 2;
        int viewW = mc.fontRenderer.getStringWidth(viewText) + padding * 2;
        int nextW = mc.fontRenderer.getStringWidth(nextText) + padding * 2;
        int rowHeight = 20;

        int totalWidth = prevW + gap + viewW + gap + nextW;
        int startX = screenWidth / 2 - totalWidth / 2;
        int y = screenHeight - rowHeight - 30;

        int prevX = startX;
        int viewX = prevX + prevW + gap;
        int nextX = viewX + viewW + gap;

        this.drawBox(prevX, y, prevW, rowHeight);
        this.drawBox(viewX, y, viewW, rowHeight);
        this.drawBox(nextX, y, nextW, rowHeight);

        this.drawCenteredString(mc.fontRenderer, prevText, prevX + prevW / 2, y + (rowHeight - 8) / 2, TEXT_COLOR);
        this.drawCenteredString(mc.fontRenderer, viewText, viewX + viewW / 2, y + (rowHeight - 8) / 2, TEXT_COLOR);
        this.drawCenteredString(mc.fontRenderer, nextText, nextX + nextW / 2, y + (rowHeight - 8) / 2, TEXT_COLOR);
    }
}
