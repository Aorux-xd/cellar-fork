package neiron.worldlauncher.network.packets;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ServerMessageHandler;
import net.minecraft.command.ICommandManager;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

public class ServerCommandPacket
implements IMessage {
    public String script = "";

    public ServerCommandPacket() {
    }

    public ServerCommandPacket(String script) {
        this.script = script;
    }

    public void fromBytes(ByteBuf buf) {
        this.script = ByteBufUtils.readUTF8String((ByteBuf)buf);
    }

    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String((ByteBuf)buf, (String)this.script);
    }

    public static class ServerHandler
    extends ServerMessageHandler<ServerCommandPacket> {
        public void run(EntityPlayerMP entityPlayerMP, ServerCommandPacket serverCommandPacket) {
            MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
            ICommandManager icommandmanager = server.getCommandManager();
            icommandmanager.executeCommand((ICommandSender)server, "mp script exec " + entityPlayerMP.getName() + " " + serverCommandPacket.script);
        }
    }
}

