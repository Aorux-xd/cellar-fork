package com.console.cellar.gui;

import com.console.cellar.utils.handlers.LanFixHandler;
import java.io.IOException;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.server.management.PlayerList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.GameType;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class CustomGuiLanMenu
extends GuiScreen {
    private String gameMode = "survival";
    private boolean allowCheats = false;
    private GuiButton btnGameMode;
    private GuiButton btnAllowCheats;
    private GuiButton btnStartLan;
    private static String savedPortText = "";

    public void initGui() {
        this.buttonList.clear();
        int xMid = this.width / 2;
        int yStart = this.height / 2 - 45;
        this.btnGameMode = new DarkRedButton(101, xMid - 100, yStart, 200, 20, "");
        this.buttonList.add(this.btnGameMode);
        this.btnAllowCheats = new DarkRedButton(102, xMid - 100, yStart + 24, 200, 20, "");
        this.buttonList.add(this.btnAllowCheats);
        this.btnStartLan = new DarkRedButton(103, xMid - 100, yStart + 48, 200, 20, "\u041e\u0442\u043a\u0440\u044b\u0442\u044c \u043c\u0438\u0440 \u0434\u043b\u044f \u0441\u0435\u0442\u0438");
        this.buttonList.add(this.btnStartLan);
        this.buttonList.add(new DarkRedButton(104, xMid - 100, yStart + 72, 200, 20, "\u041d\u0430\u0437\u0430\u0434 \u0432 \u0438\u0433\u0440\u0443"));
        this.updateButtonLabels();
        if (this.mc.getIntegratedServer() != null && this.mc.getIntegratedServer().getPublic()) {
            this.btnGameMode.enabled = false;
            this.btnAllowCheats.enabled = false;
            this.btnStartLan.enabled = false;
            if (savedPortText.isEmpty()) {
                savedPortText = "\u041c\u0438\u0440 \u0443\u0441\u043f\u0435\u0448\u043d\u043e \u043e\u0442\u043a\u0440\u044b\u0442 \u0434\u043b\u044f \u0441\u0435\u0442\u0438!";
            }
        } else {
            savedPortText = "";
        }
    }

    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 101) {
            this.gameMode = "survival".equals(this.gameMode) ? "creative" : ("creative".equals(this.gameMode) ? "adventure" : "survival");
            this.updateButtonLabels();
            return;
        } else if (button.id == 102) {
            this.allowCheats = !this.allowCheats;
            this.updateButtonLabels();
            return;
        } else if (button.id == 103) {
            String portString;
            this.btnGameMode.enabled = false;
            this.btnAllowCheats.enabled = false;
            this.btnStartLan.enabled = false;
            GameType type = GameType.SURVIVAL;
            if ("creative".equals(this.gameMode)) {
                type = GameType.CREATIVE;
            }
            if ("adventure".equals(this.gameMode)) {
                type = GameType.ADVENTURE;
            }
            if ((portString = this.mc.getIntegratedServer().shareToLAN(type, this.allowCheats)) != null && !portString.isEmpty()) {
                savedPortText = "\u041c\u0438\u0440 \u0443\u0441\u043f\u0435\u0448\u043d\u043e \u043e\u0442\u043a\u0440\u044b\u0442 \u043d\u0430 \u043f\u043e\u0440\u0442\u0443: " + portString;
                this.mc.ingameGUI.getChatGUI().printChatMessage((ITextComponent)new TextComponentTranslation("commands.publish.started", new Object[]{portString}));
                try {
                    PlayerList playerList = this.mc.getIntegratedServer().getPlayerList();
                    if (playerList == null) return;
                    for (Class<?> clazz = playerList.getClass(); clazz != null && clazz != Object.class; clazz = clazz.getSuperclass()) {
                        for (Field field : clazz.getDeclaredFields()) {
                            field.setAccessible(true);
                            if (!field.getName().equals("field_72405_c") && !field.getName().equals("field_71314_c") && !field.getName().equals("maxPlayers")) continue;
                            field.setInt(playerList, LanFixHandler.maxPlayers);
                        }
                    }
                    return;
                }
                catch (Exception e) {
                    e.printStackTrace();
                    return;
                }
            } else {
                savedPortText = "\u041e\u0448\u0438\u0431\u043a\u0430 \u043e\u0442\u043a\u0440\u044b\u0442\u0438\u044f \u043c\u0438\u0440\u0430.";
            }
            return;
        } else {
            if (button.id != 104) return;
            this.mc.displayGuiScreen(null);
        }
    }

    private void updateButtonLabels() {
        String modeName = "\u0412\u044b\u0436\u0438\u0432\u0430\u043d\u0438\u0435";
        if ("creative".equals(this.gameMode)) {
            modeName = "\u0422\u0432\u043e\u0440\u0447\u0435\u0441\u0442\u0432\u043e";
        }
        if ("adventure".equals(this.gameMode)) {
            modeName = "\u041f\u0440\u0438\u043a\u043b\u044e\u0447\u0435\u043d\u0438\u0435";
        }
        String cheatsState = this.allowCheats ? "\u0412\u043a\u043b" : "\u0412\u044b\u043a\u043b";
        this.btnGameMode.displayString = "\u0420\u0435\u0436\u0438\u043c: " + modeName;
        this.btnAllowCheats.displayString = "\u0427\u0438\u0442\u044b: " + cheatsState;
    }

    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1 || keyCode == LanFixHandler.configKeyCode) {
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
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        int titleY = this.height / 2 - 80;
        this.drawCenteredString(this.fontRenderer, "\u0423\u043f\u0440\u0430\u0432\u043b\u0435\u043d\u0438\u0435 \u043b\u043e\u043a\u0430\u043b\u044c\u043d\u043e\u0439 \u0441\u0435\u0442\u044c\u044e (LAN)", this.width / 2, titleY, 0xFFFFFF);
        if (!savedPortText.isEmpty()) {
            this.drawCenteredString(this.fontRenderer, savedPortText, this.width / 2, this.height / 2 + 100, 65280);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    public boolean doesGuiPauseGame() {
        return true;
    }

    private static class DarkRedButton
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
}
