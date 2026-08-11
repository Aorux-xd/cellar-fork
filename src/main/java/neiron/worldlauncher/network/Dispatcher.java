package neiron.worldlauncher.network;

import mchorse.mclib.network.AbstractDispatcher;
import neiron.worldlauncher.network.packets.ExitPacket;
import neiron.worldlauncher.network.packets.FullScreenPacket;
import neiron.worldlauncher.network.packets.OpenGuiPacket;
import neiron.worldlauncher.network.packets.ServerCommandPacket;
import neiron.worldlauncher.network.packets.ServerConnectPacket;
import neiron.worldlauncher.network.packets.SoundLevelPacket;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.relauncher.Side;

public class Dispatcher {
    public static final AbstractDispatcher DISPATCHER = new AbstractDispatcher("worldlauncher"){

        public void register() {
            this.register(OpenGuiPacket.class, OpenGuiPacket.ClientHandler.class, Side.CLIENT);
            this.register(FullScreenPacket.class, FullScreenPacket.ClientHandler.class, Side.CLIENT);
            this.register(ExitPacket.class, ExitPacket.ClientHandler.class, Side.CLIENT);
            this.register(SoundLevelPacket.class, SoundLevelPacket.ClientHandler.class, Side.CLIENT);
            this.register(ServerConnectPacket.class, ServerConnectPacket.ClientHandler.class, Side.CLIENT);
            this.register(ServerCommandPacket.class, ServerCommandPacket.ServerHandler.class, Side.SERVER);
        }
    };

    public static void sendTo(IMessage message, EntityPlayerMP player) {
        DISPATCHER.sendTo(message, player);
    }

    public static void sendToServer(IMessage message) {
        DISPATCHER.sendToServer(message);
    }

    public static void register() {
        DISPATCHER.register();
    }
}

