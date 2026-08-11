package com.console.cellar.gui;

import com.console.cellar.cellar;
import com.console.cellar.gui.ButtonNotBackground;
import com.console.cellar.gui.CustomGuiOptions;
import com.console.cellar.gui.CustomGuiSelection;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class CustomGuiMainMenu
extends GuiMainMenu {
    public static boolean musicStarted = false;
    public static ResourceLocation location = new ResourceLocation("cellar", "ost_maintheme");
    public static SoundEvent sound = (SoundEvent)SoundEvent.REGISTRY.getObject(location);
    public static PositionedSoundRecord soundRecord = PositionedSoundRecord.getMasterRecord((SoundEvent)sound, (float)1.0f);

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (!musicStarted) {
            cellar.ticksMusic = 1200;
            musicStarted = true;
            this.mc.getSoundHandler().playSound((ISound)soundRecord);
        }
        int CenterX = this.width / 2;
        int CenterY = this.height / 2;
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        ResourceLocation BACKGROUND = new ResourceLocation("cellar", "textures/gui/background.png");
        this.mc.getTextureManager().bindTexture(BACKGROUND);
        CustomGuiMainMenu.drawModalRectWithCustomSizedTexture((int)0, (int)0, (float)0.0f, (float)0.0f, (int)this.width, (int)this.height, (float)this.width, (float)this.height);
        ResourceLocation LOGO = new ResourceLocation("cellar", "textures/gui/cellar.png");
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        int size = 384;
        GlStateManager.blendFunc((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        this.mc.getTextureManager().bindTexture(LOGO);
        CustomGuiMainMenu.drawModalRectWithCustomSizedTexture((int)((this.width - size) / 2), (int)((this.height - size) / 2 - 60), (float)0.0f, (float)0.0f, (int)size, (int)size, (float)size, (float)size);
        GlStateManager.popMatrix();
        CustomGuiMainMenu.drawRect((int)(CenterX - 70), (int)(CenterY + 17), (int)(CenterX + 70), (int)(CenterY + 20), (int)-1438187516);
        CustomGuiMainMenu.drawRect((int)(CenterX - 70), (int)(CenterY + 107), (int)(CenterX + 70), (int)(CenterY + 110), (int)-1438187516);
        for (GuiButton button : this.buttonList) {
            button.drawButton(this.mc, mouseX, mouseY, partialTicks);
        }
    }

    public void initGui() {
        this.buttonList.clear();
        this.labelList.clear();
        int CenterX = this.width / 2;
        int CenterY = this.height / 2;
        this.buttonList.add(new ButtonNotBackground(3, CenterX - 32, CenterY + 25, 25, 20, "\u0418\u0433\u0440\u0430\u0442\u044c").drawFont(-1438187516, CenterX - 40, CenterY + 27, CenterX - 13 + 60, CenterY + 27 + 15));
        this.buttonList.add(new ButtonNotBackground(0, CenterX - 32, CenterY + 45, 25, 20, "Extras").drawFont(-1438187516, CenterX - 40, CenterY + 47, CenterX - 13 + 60, CenterY + 47 + 15));
        this.buttonList.add(new ButtonNotBackground(2, CenterX - 35, CenterY + 65, 50, 20, "\u041d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438").drawFont(-1438187516, CenterX - 40, CenterY + 67, CenterX - 13 + 60, CenterY + 67 + 15));
        this.buttonList.add(new ButtonNotBackground(1, CenterX - 38, CenterY + 85, 75, 20, "\u0412\u044b\u0439\u0442\u0438 \u0438\u0437 \u0438\u0433\u0440\u044b").drawFont(-1438187516, CenterX - 40, CenterY + 87, CenterX - 13 + 60, CenterY + 87 + 15));
    }

    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case 3: {
                Minecraft.getMinecraft().displayGuiScreen((GuiScreen)new CustomGuiSelection());
                break;
            }
            case 2: {
                Minecraft.getMinecraft().displayGuiScreen((GuiScreen)new CustomGuiOptions());
                break;
            }
            case 1: {
                Minecraft.getMinecraft().shutdown();
                break;
            }
            case 0: {
                Minecraft.getMinecraft().launchIntegratedServer("extras", "extras", null);
            }
        }
    }
}

