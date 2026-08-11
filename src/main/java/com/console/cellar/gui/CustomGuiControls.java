package com.console.cellar.gui;

import com.console.cellar.gui.ButtonNotBackground;
import com.console.cellar.gui.CustomGuiOptions;
import com.console.cellar.gui.CustomKeyBindingButton;
import de.maxhenkel.voicechat.voice.client.KeyEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiLabel;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.config.GuiSlider;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class CustomGuiControls
extends GuiScreen {
    private GuiSlider sensSlider;
    private float sensValue;

    public CustomGuiControls() {
        this.sensValue = Minecraft.getMinecraft().gameSettings.mouseSensitivity * 200.0f;
    }

    public void initGui() {
        super.initGui();
        this.buttonList.clear();
        this.labelList.clear();
        int CenterX = this.width / 2;
        int CenterY = this.height / 2;
        this.labelList.add(new GuiLabel(Minecraft.getMinecraft().fontRenderer, 5, CenterX - Minecraft.getMinecraft().fontRenderer.getStringWidth("\u041d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438 \u0423\u043f\u0440\u0430\u0432\u043b\u0435\u043d\u0438\u044f") / 2, 85, 200, 20, 0xFFFFFF));
        ((GuiLabel)this.labelList.get(0)).addLine(I18n.format((String)"\u041d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438 \u0423\u043f\u0440\u0430\u0432\u043b\u0435\u043d\u0438\u044f", (Object[])new Object[0]));
        this.buttonList.add(new ButtonNotBackground(4, CenterX - 62, this.height - 110, 80, 20, I18n.format((String)"gui.done", (Object[])new Object[0])).drawFont(-1438187516, (this.width - 98) / 2 + 5, this.height - 108, (this.width - 98) / 2 + 30 + 66, this.height - 108 + 15));
        this.buttonList.add(new CustomKeyBindingButton(1, CenterX - 60, CenterY - 135, Minecraft.getMinecraft().gameSettings.keyBindForward, I18n.format((String)"key.forward", (Object[])new Object[0])).drawFont(-1438187516, CenterX - 40, CenterY - 133, CenterX + 40, CenterY - 133 + 15));
        this.buttonList.add(new CustomKeyBindingButton(2, CenterX - 60, CenterY - 115, Minecraft.getMinecraft().gameSettings.keyBindBack, I18n.format((String)"key.back", (Object[])new Object[0])).drawFont(-1438187516, CenterX - 40, CenterY - 113, CenterX + 40, CenterY - 113 + 15));
        this.buttonList.add(new CustomKeyBindingButton(3, CenterX - 60, CenterY - 95, Minecraft.getMinecraft().gameSettings.keyBindLeft, I18n.format((String)"key.left", (Object[])new Object[0])).drawFont(-1438187516, CenterX - 40, CenterY - 93, CenterX + 40, CenterY - 93 + 15));
        this.buttonList.add(new CustomKeyBindingButton(5, CenterX - 60, CenterY - 75, Minecraft.getMinecraft().gameSettings.keyBindRight, I18n.format((String)"key.right", (Object[])new Object[0])).drawFont(-1438187516, CenterX - 40, CenterY - 73, CenterX + 40, CenterY - 73 + 15));
        this.buttonList.add(new CustomKeyBindingButton(7, CenterX - 60, CenterY - 55, Minecraft.getMinecraft().gameSettings.keyBindSprint, I18n.format((String)"key.sprint", (Object[])new Object[0])).drawFont(-1438187516, CenterX - 40, CenterY - 53, CenterX + 40, CenterY - 53 + 15));
        this.buttonList.add(new ButtonNotBackground(8, CenterX - 60, CenterY, 120, 20, "\u0412\u0437\u044f\u0442\u044c \u043e\u0431\u044a\u0435\u043a\u0442: E").drawFont(-1438187516, CenterX - 50, CenterY + 2, CenterX + 50, CenterY + 2 + 15));
        this.buttonList.add(new ButtonNotBackground(9, CenterX - 60, CenterY + 20, 120, 20, "\u0418\u0441\u043f\u043e\u043b\u044c\u0437\u043e\u0432\u0430\u0442\u044c \u043e\u0431\u044a\u0435\u043a\u0442: \u041b\u041a\u041c").drawFont(-1438187516, CenterX - 70, CenterY + 22, CenterX + 70, CenterY + 22 + 15));
        this.buttonList.add(new ButtonNotBackground(10, CenterX - 60, CenterY + 40, 120, 20, "\u041f\u043e\u043c\u0435\u043d\u044f\u0442\u044c \u043e\u0431\u044a\u0435\u043a\u0442: \u041f\u041a\u041c").drawFont(-1438187516, CenterX - 60, CenterY + 42, CenterX + 60, CenterY + 42 + 15));
        this.sensSlider = new GuiSlider(0, CenterX - 65, 105, 130, 20, I18n.format((String)"options.sensitivity", (Object[])new Object[0]) + ": ", "%", 1.0, 200.0, (double)this.sensValue, false, true, new GuiSlider.ISlider(){

            public void onChangeSliderValue(GuiSlider slider) {
                Minecraft.getMinecraft().gameSettings.mouseSensitivity = (float)slider.getValueInt() / 200.0f;
                Minecraft.getMinecraft().gameSettings.saveOptions();
                Minecraft.getMinecraft().gameSettings.loadOptions();
            }
        });
        this.buttonList.add(this.sensSlider);

        int voiceChatX = CenterX + 80;
        int voiceChatY = CenterY - 135;
        int id = 11;
        for (KeyBinding key : KeyEvents.ALL_KEYS) {
            String label = I18n.format((String)key.getKeyDescription(), (Object[])new Object[0]);
            this.buttonList.add(new CustomKeyBindingButton(id++, voiceChatX, voiceChatY, 180, 20, key, label));
            voiceChatY += 20;
        }
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        if (Minecraft.getMinecraft().world == null) {
            this.drawBackgroundCellar();
        }
        CustomGuiControls.drawRect((int)0, (int)0, (int)this.width, (int)75, (int)-16777216);
        CustomGuiControls.drawRect((int)0, (int)this.height, (int)this.width, (int)(this.height - 75), (int)-16777216);
        int CenterX = this.width / 2;
        int CenterY = this.height / 2;
        this.drawCenteredString(this.fontRenderer, I18n.format((String)"key.categories.voicechat", (Object[])new Object[0]), CenterX + 80 + 90, CenterY - 150, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case 4: {
                Minecraft.getMinecraft().gameSettings.saveOptions();
                Minecraft.getMinecraft().gameSettings.loadOptions();
                Minecraft.getMinecraft().displayGuiScreen((GuiScreen)new CustomGuiOptions());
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
        CustomGuiControls.drawModalRectWithCustomSizedTexture((int)0, (int)0, (float)0.0f, (float)0.0f, (int)this.width, (int)this.height, (float)this.width, (float)this.height);
    }
}

