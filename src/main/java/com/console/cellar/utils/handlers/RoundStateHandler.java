package com.console.cellar.utils.handlers;

import java.util.List;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

public class RoundStateHandler {
    public void init() {
        MinecraftForge.EVENT_BUS.register((Object)this);
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) {
            return;
        }
        EntityPlayer leaving = event.player;
        server.addScheduledTask(() -> this.checkForStalledRound(server, leaving));
    }

    private void checkForStalledRound(MinecraftServer server, EntityPlayer leaving) {
        List<EntityPlayerMP> players = server.getPlayerList().getPlayers();
        EntityPlayerMP anyRemaining = null;
        for (EntityPlayerMP p : players) {
            if (p == leaving) {
                continue;
            }
            anyRemaining = p;
            if (!p.isPotionActive(MobEffects.SATURATION)) {
                return;
            }
        }
        if (anyRemaining == null) {
            return;
        }
        server.getCommandManager().executeCommand((ICommandSender)server, "mp script exec " + anyRemaining.getName() + " game/cutscenes/getup.js");
    }
}
