package com.console.cellar.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class DarkRedButton
extends GuiButton {
    public DarkRedButton(int buttonId, int x, int y, int width, int height, String text) {
        super(buttonId, x, y, width, height, text);
    }

    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (this.visible) {
            this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
            int color = -7667712;
            int hoverColor = -3407872;
            int disabledColor = -11927552;
            if (!this.enabled) {
                color = disabledColor;
            } else if (this.hovered) {
                color = hoverColor;
            }
            DarkRedButton.drawRect((int)this.x, (int)this.y, (int)(this.x + this.width), (int)(this.y + this.height), (int)color);
            int borderColor = -10092544;
            this.drawHorizontalLine(this.x, this.x + this.width - 1, this.y, borderColor);
            this.drawHorizontalLine(this.x, this.x + this.width - 1, this.y + this.height - 1, borderColor);
            this.drawVerticalLine(this.x, this.y, this.y + this.height - 1, borderColor);
            this.drawVerticalLine(this.x + this.width - 1, this.y, this.y + this.height - 1, borderColor);
            int textColor = 0xFFFFFF;
            if (!this.enabled) {
                textColor = 0xA0A0A0;
            }
            this.mouseDragged(mc, mouseX, mouseY);
            this.drawCenteredString(mc.fontRenderer, this.displayString, this.x + this.width / 2, this.y + (this.height - 8) / 2, textColor);
        }
    }
}
