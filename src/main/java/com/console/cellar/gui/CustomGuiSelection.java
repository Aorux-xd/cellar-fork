package com.console.cellar.gui;

import com.console.cellar.gui.ButtonImage;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class CustomGuiSelection
extends GuiScreen {
    public void initGui() {
        this.buttonList.clear();
        this.labelList.clear();
        ResourceLocation chapter1Image = new ResourceLocation("cellar", "textures/gui/left_panel.png");
        ResourceLocation blocked = new ResourceLocation("cellar", "textures/gui/block.png");
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        int btnWidth = 104;
        int btnHeight = 208;
        float scale = 6.5f;
        this.buttonList.add(new ButtonImage(1, centerX - btnWidth / 2 - 150, centerY - btnHeight / 2, btnWidth, btnHeight, chapter1Image, 20, 32, scale));
        this.buttonList.add(new ButtonImage(2, centerX - btnWidth / 2, centerY - btnHeight / 2, btnWidth, btnHeight, blocked, 20, 32, scale));
        this.buttonList.add(new ButtonImage(3, centerX - btnWidth / 2 + 150, centerY - btnHeight / 2, btnWidth, btnHeight, blocked, 20, 32, scale));
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawBackgroundCellar();
        super.drawScreen(mouseX, mouseY, partialTicks);
        int CenterX = this.width / 2;
        int CenterY = this.height;
        this.fontRenderer.drawStringWithShadow("\"DOWN THE WARREN\"", (float)(CenterX - 150 - this.fontRenderer.getStringWidth("\"DOWN THE WARREN\"") / 2), (float)(CenterY / 2 + 80), 0xFFFFFF);
        this.fontRenderer.drawStringWithShadow("\u0413\u041b\u0410\u0412\u0410 1-\u042f", (float)(CenterX - 150 - this.fontRenderer.getStringWidth("\u0413\u041b\u0410\u0412\u0410 1-\u042f") / 2), (float)(CenterY / 2 - 120), 0xFFFFFF);
        this.fontRenderer.drawStringWithShadow("\u0413\u041b\u0410\u0412\u0410 2-\u042f", (float)(CenterX - this.fontRenderer.getStringWidth("\u0413\u041b\u0410\u0412\u0410 2-\u042f") / 2), (float)(CenterY / 2 - 120), 0xFFFFFF);
        this.fontRenderer.drawStringWithShadow("\u0413\u041b\u0410\u0412\u0410 3-\u042f", (float)(CenterX + 150 - this.fontRenderer.getStringWidth("\u0413\u041b\u0410\u0412\u0410 3-\u042f") / 2), (float)(CenterY / 2 - 120), 0xFFFFFF);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        this.fontRenderer.drawStringWithShadow("*ESC* - \u0412\u0435\u0440\u043d\u0443\u0442\u044c\u0441\u044f", (float)(CenterX - this.fontRenderer.getStringWidth("*ESC* - \u0412\u0435\u0440\u043d\u0443\u0442\u044c\u0441\u044f") / 2), (float)(CenterY / 2 + 155), -2130706433);
        GlStateManager.disableBlend();
    }

    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case 1: {
                this.mc.launchIntegratedServer("chapter1", "map", null);
            }
        }
    }

    private void drawBackgroundCellar() {
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        ResourceLocation BACKGROUND = new ResourceLocation("cellar", "textures/gui/background.png");
        this.mc.getTextureManager().bindTexture(BACKGROUND);
        CustomGuiSelection.drawModalRectWithCustomSizedTexture((int)0, (int)0, (float)0.0f, (float)0.0f, (int)this.width, (int)this.height, (float)this.width, (float)this.height);
    }
}

