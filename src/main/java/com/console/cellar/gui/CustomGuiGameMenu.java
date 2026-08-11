package com.console.cellar.gui;

import com.console.cellar.gui.ButtonNotBackground;
import com.console.cellar.gui.CustomGuiOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiShareToLan;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class CustomGuiGameMenu
extends GuiScreen {
    public void initGui() {
        this.buttonList.clear();
        this.labelList.clear();
        int CenterX = this.width / 2;
        int CenterY = this.height / 2;
        this.buttonList.add(new ButtonNotBackground(0, CenterX - 35, CenterY + 30, 85, 20, "\u0412\u0435\u0440\u043d\u0443\u0442\u044c\u0441\u044f \u043a \u0438\u0433\u0440\u0435").drawFont(793710360, CenterX - 40, CenterY + 32, CenterX - 13 + 65, CenterY + 32 + 15));
        this.buttonList.add(new ButtonNotBackground(2, CenterX - 36, CenterY + 50, 50, 20, "\u041d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438").drawFont(793710360, CenterX - 40, CenterY + 52, CenterX - 13 + 65, CenterY + 52 + 15));
        this.buttonList.add(new ButtonNotBackground(3, CenterX - 35, CenterY + 70, 65, 20, "\u0412\u044b\u0439\u0442\u0438 \u0432 \u043c\u0435\u043d\u044e").drawFont(793710360, CenterX - 40, CenterY + 72, CenterX - 13 + 65, CenterY + 72 + 15));
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        float scale = 2.0f;
        int CenterX = (int)((float)(this.width / 2) / scale);
        int CenterY = (int)((float)this.height / scale) / 2;
        GlStateManager.pushMatrix();
        GlStateManager.scale((float)scale, (float)scale, (float)1.0f);
        this.fontRenderer.drawString("\u041f\u0410\u0423\u0417\u0410", (float)(CenterX - this.fontRenderer.getStringWidth("\u041f\u0410\u0423\u0417\u0410") / 2), (float)(CenterY - 10), 0xFFFFFF, false);
        GlStateManager.popMatrix();
    }

    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case 0: {
                Minecraft.getMinecraft().displayGuiScreen(null);
                break;
            }
            case 1: {
                Minecraft.getMinecraft().displayGuiScreen((GuiScreen)new GuiShareToLan((GuiScreen)this));
                break;
            }
            case 2: {
                Minecraft.getMinecraft().displayGuiScreen((GuiScreen)new CustomGuiOptions());
                break;
            }
            case 3: {
                this.saveAndQuit();
            }
        }
    }

    private void saveAndQuit() {
        if (this.mc.world != null) {
            this.mc.world.sendQuittingDisconnectingPacket();
            this.mc.loadWorld(null);
        }
        this.mc.displayGuiScreen((GuiScreen)new GuiMainMenu());
    }
}

