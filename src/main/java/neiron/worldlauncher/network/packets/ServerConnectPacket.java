package neiron.worldlauncher.network.packets;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ServerConnectPacket
implements IMessage {
    public String address = "";

    public ServerConnectPacket() {
    }

    public ServerConnectPacket(String address) {
        this.address = address;
    }

    public void fromBytes(ByteBuf buf) {
        this.address = ByteBufUtils.readUTF8String((ByteBuf)buf);
    }

    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String((ByteBuf)buf, (String)this.address);
    }

    public static class ClientHandler
    extends ClientMessageHandler<ServerConnectPacket> {
        @SideOnly(value=Side.CLIENT)
        public void run(EntityPlayerSP player, ServerConnectPacket message) {
            FMLClientHandler.instance().connectToServer((GuiScreen)new GuiMultiplayer((GuiScreen)new GuiMainMenu()), new ServerData("", message.address, false));
        }
    }
}

