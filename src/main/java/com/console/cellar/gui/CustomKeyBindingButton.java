package com.console.cellar.gui;

import javax.vecmath.Vector4d;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import org.lwjgl.input.Keyboard;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class CustomKeyBindingButton
extends GuiButton {
    private int normalColor = 0xFFFFFF;
    private int hoverColor = 10764095;
    protected boolean font = false;
    protected int fontColor = -1;
    protected Vector4d posFont = new Vector4d(0.0, 0.0, 0.0, 0.0);
    private int disabledColor = 0xA0A0A0;
    private final KeyBinding keyBinding;
    private final String displayName;
    private boolean isChanging = false;
    private int defaultKeyCode;
    private boolean hover = false;

    public CustomKeyBindingButton(int id, int x, int y, KeyBinding keyBinding, String displayName) {
        super(id, x, y, 120, 20, "");
        this.keyBinding = keyBinding;
        this.displayName = displayName;
        this.defaultKeyCode = keyBinding.getKeyCode();
        this.updateDisplayString();
    }

    public CustomKeyBindingButton(int id, int x, int y, int width, int height, KeyBinding keyBinding, String displayName) {
        super(id, x, y, width, height, "");
        this.keyBinding = keyBinding;
        this.displayName = displayName;
        this.defaultKeyCode = keyBinding.getKeyCode();
        this.updateDisplayString();
    }

    private void updateDisplayString() {
        String keyName = this.keyBinding.getDisplayName();
        if (keyName == null || keyName.isEmpty()) {
            keyName = I18n.format((String)"key.none", (Object[])new Object[0]);
        }
        this.displayString = this.displayName + ": " + keyName;
    }

    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (this.visible && this.enabled && mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height) {
            this.isChanging = true;
            this.displayString = this.displayName + ": ???";
            return true;
        }
        return false;
    }

    public void mouseReleased(int mouseX, int mouseY) {
        super.mouseReleased(mouseX, mouseY);
    }

    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        int color;
        int keyCode;
        if (!this.visible) {
            return;
        }
        if (this.font) {
            Gui.drawRect((int)((int)this.posFont.x), (int)((int)this.posFont.y), (int)((int)this.posFont.z), (int)((int)this.posFont.w), (int)this.fontColor);
            this.hovered = (double)mouseX >= this.posFont.x && (double)mouseY >= this.posFont.y && (double)mouseX < this.posFont.z && (double)mouseY < this.posFont.w;
        } else {
            boolean bl = this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
        }
        if (this.isChanging && (keyCode = this.getPressedKeyCode()) != -1 && keyCode != 0) {
            if (keyCode == 1) {
                this.isChanging = false;
                this.updateDisplayString();
            } else {
                this.keyBinding.setKeyCode(keyCode);
                Minecraft.getMinecraft().gameSettings.setOptionKeyBinding(this.keyBinding, keyCode);
                Minecraft.getMinecraft().gameSettings.saveOptions();
                Minecraft.getMinecraft().gameSettings.loadOptions();
                this.isChanging = false;
                this.updateDisplayString();
            }
        }
        ResourceLocation location = new ResourceLocation("cellar", "button");
        SoundEvent sound = (SoundEvent)SoundEvent.REGISTRY.getObject(location);
        int textWidth = mc.fontRenderer.getStringWidth(this.displayString);
        int centerX = this.x + this.width / 2;
        int lineX = centerX - textWidth / 2;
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

    private int getPressedKeyCode() {
        for (int i = 0; i < 256; ++i) {
            if (!Keyboard.isKeyDown((int)i)) continue;
            return i;
        }
        return -1;
    }

    public KeyBinding getKeyBinding() {
        return this.keyBinding;
    }

    public boolean isChanging() {
        return this.isChanging;
    }

    public void resetToDefault() {
        this.keyBinding.setKeyCode(this.defaultKeyCode);
        Minecraft.getMinecraft().gameSettings.setOptionKeyBinding(this.keyBinding, this.defaultKeyCode);
        Minecraft.getMinecraft().gameSettings.saveOptions();
        Minecraft.getMinecraft().gameSettings.loadOptions();
        this.updateDisplayString();
    }

    public CustomKeyBindingButton drawFont(int color, int minX, int minY, int maxX, int maxY) {
        this.font = true;
        this.fontColor = color;
        this.posFont = new Vector4d((double)minX, (double)minY, (double)maxX, (double)maxY);
        return this;
    }
}

