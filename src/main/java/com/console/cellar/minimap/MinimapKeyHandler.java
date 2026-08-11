package com.console.cellar.minimap;

import com.console.cellar.gui.CustomGuiMinimapSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class MinimapKeyHandler {
    private boolean wasPressed = false;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null || mc.player == null) {
            return;
        }
        boolean isKeyDown = org.lwjgl.input.Keyboard.isKeyDown((int)MinimapConfig.configKeyCode);
        if (isKeyDown) {
            if (!this.wasPressed && mc.currentScreen == null) {
                mc.displayGuiScreen((GuiScreen)new CustomGuiMinimapSettings());
            }
            this.wasPressed = true;
        } else {
            this.wasPressed = false;
        }
    }
}
