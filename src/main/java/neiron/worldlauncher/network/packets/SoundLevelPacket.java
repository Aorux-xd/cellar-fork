package neiron.worldlauncher.network.packets;

import io.netty.buffer.ByteBuf;
import mchorse.mclib.network.ClientMessageHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class SoundLevelPacket
implements IMessage {
    public String group = "";
    public float key = 0.0f;

    public SoundLevelPacket() {
    }

    public SoundLevelPacket(String group, float key) {
        this.group = group;
        this.key = key;
    }

    public void fromBytes(ByteBuf buf) {
        this.group = ByteBufUtils.readUTF8String((ByteBuf)buf);
        this.key = buf.readFloat();
    }

    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String((ByteBuf)buf, (String)this.group);
        buf.writeFloat(this.key);
    }

    public static class ClientHandler
    extends ClientMessageHandler<SoundLevelPacket> {
        @SideOnly(value=Side.CLIENT)
        public void run(EntityPlayerSP player, SoundLevelPacket message) {
            Minecraft.getMinecraft().gameSettings.setSoundLevel(SoundCategory.getByName((String)message.group), message.key);
            Minecraft.getMinecraft().gameSettings.saveOptions();
        }
    }
}

