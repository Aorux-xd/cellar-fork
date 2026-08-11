package com.console.cellar.utils.handlers;

import com.console.cellar.cellar;
import com.console.cellar.gui.CustomGuiControls;
import com.console.cellar.gui.CustomGuiGameMenu;
import com.console.cellar.gui.CustomGuiMainMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class EventHandler {
    @SideOnly(value=Side.CLIENT)
    @SubscribeEvent
    public final void onOpenGui(GuiOpenEvent event) {
        if (event.getGui() instanceof GuiMainMenu) {
            event.setGui((GuiScreen)new CustomGuiMainMenu());
        } else if (event.getGui() instanceof GuiIngameMenu) {
            event.setGui((GuiScreen)new CustomGuiGameMenu());
        } else if (event.getGui() instanceof GuiInventory) {
            EntityPlayerSP player;
            if (Minecraft.getMinecraft().player != null && !(player = Minecraft.getMinecraft().player).isCreative() && event.isCancelable()) {
                event.setCanceled(true);
            }
        } else if (event.getGui() instanceof GuiControls) {
            event.setGui((GuiScreen)new CustomGuiControls());
        }
    }

    @SubscribeEvent
    public final void onWorldLoad(WorldEvent.Load event) {
        CustomGuiMainMenu.musicStarted = false;
        Minecraft.getMinecraft().getSoundHandler().stopSound((ISound)CustomGuiMainMenu.soundRecord);
    }

    @SideOnly(value=Side.CLIENT)
    @SubscribeEvent
    public final void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (cellar.ticksMusic > 0 && CustomGuiMainMenu.musicStarted && --cellar.ticksMusic <= 0) {
            cellar.ticksMusic = 1200;
            ResourceLocation location = new ResourceLocation("cellar", "ost_maintheme");
            SoundEvent sound = (SoundEvent)SoundEvent.REGISTRY.getObject(location);
            PositionedSoundRecord soundRecord = PositionedSoundRecord.getMasterRecord((SoundEvent)sound, (float)1.0f);
            Minecraft.getMinecraft().getSoundHandler().playSound((ISound)soundRecord);
        }
    }

    @SubscribeEvent
    public final void onInputUpdate(InputUpdateEvent event) {
        if (Minecraft.getMinecraft().player != null && (Minecraft.getMinecraft().player.isSpectator() || Minecraft.getMinecraft().player.isCreative())) {
            return;
        }
        event.getMovementInput().sneak = false;
    }

    @SubscribeEvent
    public final void onInput(InputEvent event) {
        if (Minecraft.getMinecraft().player != null && (Minecraft.getMinecraft().player.isSpectator() || Minecraft.getMinecraft().player.isCreative())) {
            return;
        }
        KeyBinding.setKeyBindState((int)Minecraft.getMinecraft().gameSettings.keyBindSneak.getKeyCode(), (boolean)false);
    }

    @SubscribeEvent
    public final void onClientConnectToServer(FMLNetworkEvent.ClientConnectedToServerEvent event) {
        CustomGuiMainMenu.musicStarted = false;
        Minecraft.getMinecraft().getSoundHandler().stopSound((ISound)CustomGuiMainMenu.soundRecord);
    }

    @SubscribeEvent
    public final void onClientDisconnectFromServer(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        CustomGuiMainMenu.musicStarted = false;
    }
}

