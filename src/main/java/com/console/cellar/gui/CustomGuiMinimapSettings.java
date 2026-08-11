package com.console.cellar.gui;

import com.console.cellar.minimap.MinimapConfig;
import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class CustomGuiMinimapSettings
extends GuiScreen {
    private GuiButton distanceDecreaseBtn;
    private GuiButton distanceIncreaseBtn;
    private GuiButton distanceDisplayBtn;

    private String getPlayerButtonText() {
        String label = "\u0418\u0433\u0440\u043e\u043a\u0438: ";
        String status = MinimapConfig.showPlayers ? "\u0412\u041a\u041b" : "\u0412\u042b\u041a\u041b";
        return label + status;
    }

    private String getMinimapButtonText() {
        String label = "\u041c\u0438\u043d\u0438-\u043a\u0430\u0440\u0442\u0430: ";
        String status = MinimapConfig.showMinimap ? "\u0412\u041a\u041b" : "\u0412\u042b\u041a\u041b";
        return label + status;
    }

    private String getEnemyButtonText() {
        String label = "\u0412\u0440\u0430\u0433\u0438: ";
        String status = MinimapConfig.showEnemies ? "\u0412\u041a\u041b" : "\u0412\u042b\u041a\u041b";
        return label + status;
    }

    public void initGui() {
        this.buttonList.clear();
        int buttonWidth = 200;
        int buttonHeight = 20;
        int centerX = this.width / 2 - buttonWidth / 2;
        int startY = this.height / 2 - 20;
        this.buttonList.add(new DarkRedButton(1, centerX, startY, buttonWidth, buttonHeight, this.getPlayerButtonText()));
        this.buttonList.add(new DarkRedButton(2, centerX, startY + 28, buttonWidth, buttonHeight, this.getMinimapButtonText()));
        this.buttonList.add(new DarkRedButton(3, centerX, startY + 56, buttonWidth, buttonHeight, this.getEnemyButtonText()));
        int distanceBtnWidth = 30;
        int distanceX = centerX;
        int distanceY = startY + 84;
        this.distanceDecreaseBtn = new DarkRedButton(4, distanceX, distanceY, distanceBtnWidth, buttonHeight, "-");
        this.buttonList.add(this.distanceDecreaseBtn);
        this.distanceDisplayBtn = new DarkRedButton(5, distanceX + distanceBtnWidth + 2, distanceY, buttonWidth - distanceBtnWidth * 2 - 4, buttonHeight, MinimapConfig.getDistanceText());
        this.distanceDisplayBtn.enabled = false;
        this.buttonList.add(this.distanceDisplayBtn);
        this.distanceIncreaseBtn = new DarkRedButton(6, distanceX + buttonWidth - distanceBtnWidth, distanceY, distanceBtnWidth, buttonHeight, "+");
        this.buttonList.add(this.distanceIncreaseBtn);
    }

    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 1: {
                MinimapConfig.togglePlayers();
                button.displayString = this.getPlayerButtonText();
                this.updateDistanceDisplay();
                break;
            }
            case 2: {
                MinimapConfig.toggleMinimap();
                button.displayString = this.getMinimapButtonText();
                this.updateDistanceDisplay();
                break;
            }
            case 3: {
                MinimapConfig.toggleEnemies();
                button.displayString = this.getEnemyButtonText();
                this.updateDistanceDisplay();
                break;
            }
            case 4: {
                MinimapConfig.decreaseEnemyDistance();
                this.updateDistanceDisplay();
                break;
            }
            case 6: {
                MinimapConfig.increaseEnemyDistance();
                this.updateDistanceDisplay();
            }
        }
    }

    private void updateDistanceDisplay() {
        if (this.distanceDisplayBtn != null) {
            this.distanceDisplayBtn.displayString = MinimapConfig.getDistanceText();
        }
    }

    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1 || keyCode == MinimapConfig.configKeyCode) {
            this.mc.displayGuiScreen(null);
            if (this.mc.currentScreen == null) {
                this.mc.setIngameFocus();
            }
        } else {
            super.keyTyped(typedChar, keyCode);
        }
    }

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        int titleY = this.height / 2 - 80;
        String titleText = "\u041d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438 \u041c\u0438\u043d\u0438-\u043a\u0430\u0440\u0442\u044b";
        this.drawCenteredString(this.fontRenderer, titleText, this.width / 2, titleY, 0x8B0000);
        int hintY = this.height / 2 + 130;
        String hintText = "\u0420\u0430\u0434\u0438\u0443\u0441 \u043e\u0442\u043e\u0431\u0440\u0430\u0436\u0435\u043d\u0438\u044f \u0432\u0440\u0430\u0433\u043e\u0432 (\u0448\u0430\u0433 8 \u0431\u043b\u043e\u043a\u043e\u0432)";
        this.drawCenteredString(this.fontRenderer, hintText, this.width / 2, hintY, 0xAAAAAA);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    public boolean doesGuiPauseGame() {
        return false;
    }
}
