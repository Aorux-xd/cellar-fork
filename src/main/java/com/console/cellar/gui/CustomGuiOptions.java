package com.console.cellar.gui;

import com.console.cellar.gui.ButtonNotBackground;
import java.lang.reflect.Constructor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiLabel;
import net.minecraft.client.gui.GuiOptionSlider;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenOptionsSounds;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.client.config.GuiSlider;
import net.optifine.shaders.gui.GuiShaders;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class CustomGuiOptions
extends GuiScreen {
    private GuiSlider fovSlider;
    private GuiSlider volumeSlider;
    private float volumeValue;
    private float fovValue;

    public CustomGuiOptions() {
        this.volumeValue = Minecraft.getMinecraft().gameSettings.getSoundLevel(SoundCategory.MASTER) * 100.0f;
        this.fovValue = Minecraft.getMinecraft().gameSettings.fovSetting;
    }

    public void initGui() {
        this.buttonList.clear();
        this.labelList.clear();
        int CenterX = this.width / 2;
        int CenterY = this.height / 2;
        this.buttonList.add(new ButtonNotBackground(2, (this.width - 98) / 2 - 13, CenterY + 15, 100, 20, "\u0423\u043f\u0440\u0430\u0432\u043b\u0435\u043d\u0438\u0435").drawFont(-1438187516, (this.width - 98) / 2 + 5, CenterY + 17, (this.width - 98) / 2 + 30 + 66, CenterY + 17 + 15));
        this.buttonList.add(new ButtonNotBackground(3, (this.width - 80) / 2 - 21, CenterY - 10, 80, 20, "\u0413\u0440\u0430\u0444\u0438\u043a\u0430").drawFont(-1438187516, (this.width - 98) / 2 + 5, CenterY - 8, (this.width - 98) / 2 + 30 + 66, CenterY - 8 + 15));
        this.buttonList.add(new ButtonNotBackground(4, (this.width - 75) / 2 - 23, CenterY + 65, 75, 20, "\u0413\u043e\u0442\u043e\u0432\u043e").drawFont(-1438187516, (this.width - 98) / 2 + 5, CenterY + 67, (this.width - 98) / 2 + 30 + 66, CenterY + 67 + 15));
        this.labelList.add(new GuiLabel(Minecraft.getMinecraft().fontRenderer, 5, CenterX - Minecraft.getMinecraft().fontRenderer.getStringWidth("\u041f\u043e\u043b\u0435 \u0417\u0440\u0435\u043d\u0438\u0435:") / 2, CenterY - 55, 200, 20, 0xFFFFFF));
        ((GuiLabel)this.labelList.get(0)).addLine(I18n.format((String)"\u041f\u043e\u043b\u0435 \u0417\u0440\u0435\u043d\u0438\u0435:", (Object[])new Object[0]));
        this.labelList.add(new GuiLabel(Minecraft.getMinecraft().fontRenderer, 6, CenterX - Minecraft.getMinecraft().fontRenderer.getStringWidth("\u0413\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c \u0438\u0433\u0440\u044b:") / 2, CenterY - 90, 200, 20, 0xFFFFFF));
        ((GuiLabel)this.labelList.get(1)).addLine(I18n.format((String)"\u0413\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c \u0438\u0433\u0440\u044b:", (Object[])new Object[0]));
        this.labelList.add(new GuiLabel(Minecraft.getMinecraft().fontRenderer, 6, CenterX - Minecraft.getMinecraft().fontRenderer.getStringWidth("\u0427\u0430\u0441\u0442\u043e\u0442\u0430 \u043a\u0430\u0434\u0440\u043e\u0432:") / 2, CenterY - 125, 200, 20, 0xFFFFFF));
        ((GuiLabel)this.labelList.get(2)).addLine(I18n.format((String)"\u0427\u0430\u0441\u0442\u043e\u0442\u0430 \u043a\u0430\u0434\u0440\u043e\u0432:", (Object[])new Object[0]));
        this.volumeSlider = new GuiSlider(0, CenterX - 65, CenterY - 75, 130, 20, "", "%", 1.0, 100.0, (double)this.volumeValue, false, true, new GuiSlider.ISlider(){

            public void onChangeSliderValue(GuiSlider slider) {
                Minecraft.getMinecraft().gameSettings.setSoundLevel(SoundCategory.MASTER, (float)slider.getValue() / 100.0f);
                Minecraft.getMinecraft().gameSettings.saveOptions();
                Minecraft.getMinecraft().gameSettings.loadOptions();
            }
        });
        this.buttonList.add(this.volumeSlider);
        this.fovSlider = new GuiSlider(0, CenterX - 65, CenterY - 40, 130, 20, "", "", 30.0, 110.0, (double)this.fovValue, false, true, new GuiSlider.ISlider(){

            public void onChangeSliderValue(GuiSlider slider) {
                Minecraft.getMinecraft().gameSettings.fovSetting = slider.getValueInt();
                Minecraft.getMinecraft().gameSettings.saveOptions();
                Minecraft.getMinecraft().gameSettings.loadOptions();
            }
        });
        this.buttonList.add(this.fovSlider);
        GuiOptionSlider fpsSlider = new GuiOptionSlider(-1, CenterX - 75, CenterY - 110, GameSettings.Options.FRAMERATE_LIMIT);
        fpsSlider.enabled = true;
        this.buttonList.add(fpsSlider);
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        if (Minecraft.getMinecraft().world == null) {
            this.drawBackgroundCellar();
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case 1: {
                this.buttonList.clear();
                this.labelList.clear();
                this.mc.displayGuiScreen((GuiScreen)new GuiScreenOptionsSounds((GuiScreen)this, Minecraft.getMinecraft().gameSettings));
                break;
            }
            case 2: {
                this.buttonList.clear();
                this.labelList.clear();
                this.mc.displayGuiScreen((GuiScreen)new GuiControls((GuiScreen)this, Minecraft.getMinecraft().gameSettings));
                break;
            }
            case 3: {
                this.buttonList.clear();
                this.labelList.clear();
                Object parentGui = null;
                GameSettings gameSettings = Minecraft.getMinecraft().gameSettings;
                try {
                    Constructor constructor = GuiShaders.class.getDeclaredConstructor(GuiScreen.class, GameSettings.class);
                    constructor.setAccessible(true);
                    Object guiShaders = constructor.newInstance(parentGui, gameSettings);
                    Minecraft.getMinecraft().displayGuiScreen((GuiScreen)guiShaders);
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
                break;
            }
            case 4: {
                Minecraft.getMinecraft().gameSettings.saveOptions();
                this.mc.displayGuiScreen(null);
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
        CustomGuiOptions.drawModalRectWithCustomSizedTexture((int)0, (int)0, (float)0.0f, (float)0.0f, (int)this.width, (int)this.height, (float)this.width, (float)this.height);
    }
}

