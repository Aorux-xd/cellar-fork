package com.console.cellar.gui;

import javax.vecmath.Vector4d;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class ButtonNotBackground
extends GuiButton {
    private int normalColor = 0xFFFFFF;
    private int hoverColor = 10764095;
    private int disabledColor = 0xA0A0A0;
    protected boolean font = false;
    protected int fontColor = -1;
    protected Vector4d posFont = new Vector4d(0.0, 0.0, 0.0, 0.0);
    private boolean hover = false;

    public ButtonNotBackground(int id, int x, int y, int width, int height, String text) {
        super(id, x, y, width, height, text);
    }

    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        ResourceLocation location = new ResourceLocation("cellar", "button");
        SoundEvent sound = (SoundEvent)SoundEvent.REGISTRY.getObject(location);
        int textWidth = mc.fontRenderer.getStringWidth(this.displayString);
        int centerX = this.x + this.width / 2;
        int lineX = centerX - textWidth / 2;
        if (this.visible) {
            int color;
            if (this.font) {
                Gui.drawRect((int)((int)this.posFont.x), (int)((int)this.posFont.y), (int)((int)this.posFont.z), (int)((int)this.posFont.w), (int)this.fontColor);
                this.hovered = (double)mouseX >= this.posFont.x && (double)mouseY >= this.posFont.y && (double)mouseX < this.posFont.z && (double)mouseY < this.posFont.w;
            } else {
                boolean bl = this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
            }
            if (!this.enabled) {
                color = this.disabledColor;
                if (this.hover) {
                    this.hover = false;
                }
            } else if (this.hovered) {
                color = this.hoverColor;
                if (!this.font) {
                    Gui.drawRect((int)lineX, (int)(this.y + this.height - 2), (int)(lineX + textWidth), (int)(this.y + this.height - 1), (int)-3341026);
                } else {
                    Gui.drawRect((int)((int)this.posFont.x), (int)(this.y + this.height - 2), (int)((int)this.posFont.z), (int)(this.y + this.height - 1), (int)-3341026);
                }
                if (!this.hover) {
                    this.hover = true;
                    PositionedSoundRecord soundRecord = PositionedSoundRecord.getMasterRecord((SoundEvent)sound, (float)((float)(Math.random() * 0.5 + 1.0)));
                    mc.getSoundHandler().playSound((ISound)soundRecord);
                }
            } else {
                color = this.normalColor;
                if (this.hover) {
                    this.hover = false;
                }
            }
            this.drawCenteredString(mc.fontRenderer, this.displayString, this.x + this.width / 2, this.y + (this.height - 8) / 2, color);
        }
    }

    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (this.font) {
            return this.enabled && this.visible && (double)mouseX >= this.posFont.x && (double)mouseY >= this.posFont.y && (double)mouseX < this.posFont.z && (double)mouseY < this.posFont.w;
        }
        return this.enabled && this.visible && mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
    }

    public void playPressSound(SoundHandler soundHandlerIn) {
    }

    public ButtonNotBackground drawFont(int color, int minX, int minY, int maxX, int maxY) {
        this.font = true;
        this.fontColor = color;
        this.posFont = new Vector4d((double)minX, (double)minY, (double)maxX, (double)maxY);
        return this;
    }
}

