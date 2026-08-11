package com.console.cellar.gui;

import javax.vecmath.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class ButtonImage
extends GuiButton {
    private ResourceLocation texture;
    private int texWidth;
    private int texHeight;
    private int displayWidth;
    private int displayHeight;
    private boolean hover = false;
    private float scalteTex;
    private static final ResourceLocation BUTTON_SOUND = new ResourceLocation("cellar", "button");
    private static final SoundEvent SOUND_EVENT = (SoundEvent)SoundEvent.REGISTRY.getObject(BUTTON_SOUND);

    public ButtonImage(int id, int x, int y, int width, int height, ResourceLocation texture, int texWidth, int texHeight, float scaleTex) {
        super(id, x, y, width, height, "");
        this.texture = texture;
        this.texWidth = texWidth;
        this.texHeight = texHeight;
        this.displayWidth = width;
        this.displayHeight = height;
        this.scalteTex = scaleTex;
    }

    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (this.visible) {
            boolean bl = this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.displayWidth && mouseY < this.y + this.displayHeight;
            if (this.hovered && !this.hover && this.enabled && SOUND_EVENT != null) {
                this.hover = true;
                mc.getSoundHandler().playSound((ISound)PositionedSoundRecord.getMasterRecord((SoundEvent)SOUND_EVENT, (float)1.0f));
            }
            if (!this.hovered) {
                this.hover = false;
            }
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)(this.x + this.displayWidth / 2), (float)(this.y + this.displayHeight / 2), (float)0.0f);
            float scale = this.scalteTex;
            Vector3f color = new Vector3f(0.8f, 0.8f, 0.8f);
            if (this.hovered && this.enabled) {
                scale = (float)((double)this.scalteTex + 0.2);
                color = new Vector3f(1.0f, 1.0f, 1.0f);
            }
            GlStateManager.scale((float)scale, (float)scale, (float)1.0f);
            GlStateManager.color((float)color.x, (float)color.y, (float)color.z, (float)1.0f);
            mc.getTextureManager().bindTexture(this.texture);
            int scaledWidth = this.texWidth;
            int scaledHeight = this.texHeight;
            ButtonImage.drawModalRectWithCustomSizedTexture((int)(-scaledWidth / 2), (int)(-scaledHeight / 2), (float)0.0f, (float)0.0f, (int)scaledWidth, (int)scaledHeight, (float)this.texWidth, (float)this.texHeight);
            GlStateManager.popMatrix();
        }
    }
}

