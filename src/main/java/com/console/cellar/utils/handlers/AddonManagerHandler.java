package com.console.cellar.utils.handlers;

import com.console.cellar.gui.CustomGuiAddonManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

@SideOnly(value=Side.CLIENT)
public class AddonManagerHandler {
    private boolean isKeyAlreadyPressed = false;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (!Keyboard.isKeyDown((int)LanFixHandler.configKeyCode)) {
            this.isKeyAlreadyPressed = false;
            return;
        }
        if (this.isKeyAlreadyPressed) {
            return;
        }
        this.isKeyAlreadyPressed = true;
        if (mc.currentScreen instanceof GuiMainMenu) {
            mc.displayGuiScreen((GuiScreen)new GuiMultiplayer(mc.currentScreen));
        } else if (mc.world != null) {
            if (mc.currentScreen instanceof CustomGuiAddonManager) {
                mc.displayGuiScreen(null);
                mc.setIngameFocus();
            } else if (mc.currentScreen == null) {
                mc.displayGuiScreen((GuiScreen)new CustomGuiAddonManager());
            }
        }
    }
}
