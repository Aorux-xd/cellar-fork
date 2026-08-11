package com.console.cellar.gui;

import com.console.cellar.minimap.MinimapConfig;
import com.console.cellar.utils.handlers.LanFixHandler;
import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class CustomGuiAddonManager
extends GuiScreen {
    private static final int NAME_WIDTH = 150;
    private static final int GEAR_WIDTH = 24;
    private static final int TOGGLE_WIDTH = 80;
    private static final int GAP = 6;
    private static final int ROW_HEIGHT = 20;
    private static final int ROW_SPACING = 30;

    private final Addon[] addons = new Addon[]{
        new Addon("CELLAR ONLINE", "Fl1zz, didsaife") {
            public boolean isEnabled() {
                return LanFixHandler.enabled;
            }
            public void setEnabled(boolean value) {
                LanFixHandler.setEnabled(value);
            }
            public GuiScreen openSettings() {
                return new CustomGuiLanMenu();
            }
        },
        new Addon("CELLAR MINIMAP", "Fl1zz, didsaife") {
            public boolean isEnabled() {
                return MinimapConfig.showMinimap;
            }
            public void setEnabled(boolean value) {
                if (value != MinimapConfig.showMinimap) {
                    MinimapConfig.toggleMinimap();
                }
            }
            public GuiScreen openSettings() {
                return new CustomGuiMinimapSettings();
            }
        },
        new Addon("SIMPLE VOICE CHAT", "Max Henkel", true) {
            public boolean isEnabled() {
                return true;
            }
            public void setEnabled(boolean value) {
            }
            public GuiScreen openSettings() {
                return new GuiControls(CustomGuiAddonManager.this, CustomGuiAddonManager.this.mc.gameSettings);
            }
        }
    };

    public void initGui() {
        this.buttonList.clear();
        int totalWidth = NAME_WIDTH + GAP + GEAR_WIDTH + GAP + TOGGLE_WIDTH;
        int startX = this.width / 2 - totalWidth / 2;
        int startY = this.height / 2 - 40;
        for (int i = 0; i < this.addons.length; ++i) {
            int rowY = startY + i * ROW_SPACING;
            int gearX = startX + NAME_WIDTH + GAP;
            int toggleX = gearX + GEAR_WIDTH + GAP;
            this.buttonList.add(new DarkRedButton(10 + i * 2, gearX, rowY, GEAR_WIDTH, ROW_HEIGHT, "\u2699"));
            GuiButton toggleButton = new DarkRedButton(11 + i * 2, toggleX, rowY, TOGGLE_WIDTH, ROW_HEIGHT, this.toggleText(this.addons[i]));
            toggleButton.enabled = !this.addons[i].alwaysOn;
            this.buttonList.add(toggleButton);
        }
    }

    private String toggleText(Addon addon) {
        return addon.isEnabled() ? "\u0412\u041a\u041b" : "\u0412\u042b\u041a\u041b";
    }

    protected void actionPerformed(GuiButton button) throws IOException {
        int index = (button.id - 10) / 2;
        if (index < 0 || index >= this.addons.length) {
            return;
        }
        Addon addon = this.addons[index];
        boolean isGear = (button.id - 10) % 2 == 0;
        if (isGear) {
            GuiScreen settings = addon.openSettings();
            if (settings != null) {
                this.mc.displayGuiScreen(settings);
            }
            return;
        }
        addon.setEnabled(!addon.isEnabled());
        button.displayString = this.toggleText(addon);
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
        int totalWidth = NAME_WIDTH + GAP + GEAR_WIDTH + GAP + TOGGLE_WIDTH;
        int startX = this.width / 2 - totalWidth / 2;
        int startY = this.height / 2 - 40;
        this.drawCenteredString(this.fontRenderer, "\u0414\u043e\u043f\u043e\u043b\u043d\u0438\u0442\u0435\u043b\u044c\u043d\u044b\u0435 \u0430\u0434\u0434\u043e\u043d\u044b", this.width / 2, startY - 30, 0xFFFFFF);
        for (int i = 0; i < this.addons.length; ++i) {
            int rowY = startY + i * ROW_SPACING;
            this.fontRenderer.drawString(this.addons[i].name, startX, rowY + (ROW_HEIGHT - 8) / 2, 0xFFFFFF);
            this.fontRenderer.drawString("by " + this.addons[i].author, startX, rowY + ROW_HEIGHT + 1, 0x999999);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    public boolean doesGuiPauseGame() {
        return true;
    }

    private static abstract class Addon {
        final String name;
        final String author;
        final boolean alwaysOn;

        Addon(String name, String author) {
            this(name, author, false);
        }

        Addon(String name, String author, boolean alwaysOn) {
            this.name = name;
            this.author = author;
            this.alwaysOn = alwaysOn;
        }

        abstract boolean isEnabled();
        abstract void setEnabled(boolean value);
        abstract GuiScreen openSettings();
    }
}
