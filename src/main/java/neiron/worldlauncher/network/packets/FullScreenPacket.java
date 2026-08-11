package neiron.worldlauncher.network.packets;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class FullScreenPacket
implements IMessage {
    public void fromBytes(ByteBuf buf) {
    }

    public void toBytes(ByteBuf buf) {
    }

    public static class ClientHandler
    extends ClientMessageHandler<FullScreenPacket> {
        @SideOnly(value=Side.CLIENT)
        public void run(EntityPlayerSP player, FullScreenPacket message) {
            Minecraft.getMinecraft().toggleFullscreen();
        }
    }
}

