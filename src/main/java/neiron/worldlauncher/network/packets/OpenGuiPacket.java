package neiron.worldlauncher.network.packets;

import io.netty.buffer.ByteBuf;
import java.lang.reflect.Constructor;
import mchorse.mclib.network.ClientMessageHandler;
import neiron.worldlauncher.gui.GuiOptions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.optifine.shaders.gui.GuiShaders;

public class OpenGuiPacket
implements IMessage {
    public String gui = "";
    public boolean close = false;

    public OpenGuiPacket() {
    }

    public OpenGuiPacket(String gui, boolean close) {
        this.gui = gui;
        this.close = close;
    }

    public void fromBytes(ByteBuf buf) {
        this.gui = ByteBufUtils.readUTF8String((ByteBuf)buf);
        this.close = buf.readBoolean();
    }

    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String((ByteBuf)buf, (String)this.gui);
        buf.writeBoolean(this.close);
    }

    public static class ClientHandler
    extends ClientMessageHandler<OpenGuiPacket> {
        @SideOnly(value=Side.CLIENT)
        public void run(EntityPlayerSP player, OpenGuiPacket message) {
            String gui;
            switch (gui = message.gui) {
                case "settings": {
                    Minecraft.getMinecraft().displayGuiScreen((GuiScreen)new GuiOptions(Minecraft.getMinecraft().gameSettings, message.close));
                    break;
                }
                case "modOptions": {
                    FMLClientHandler.instance().showInGameModOptions(null);
                    break;
                }
                case "mainMenu": {
                    Minecraft.getMinecraft().displayGuiScreen((GuiScreen)new GuiMainMenu());
                    break;
                }
                case "multiplayer": {
                    Minecraft.getMinecraft().displayGuiScreen((GuiScreen)new GuiMultiplayer(null));
                    break;
                }
                case "shaders": {
                    Object parentGui = null;
                    GameSettings gameSettings = Minecraft.getMinecraft().gameSettings;
                    try {
                        Constructor constructor = GuiShaders.class.getDeclaredConstructor(GuiScreen.class, GameSettings.class);
                        constructor.setAccessible(true);
                        Object guiShaders = constructor.newInstance(parentGui, gameSettings);
                        Minecraft.getMinecraft().displayGuiScreen((GuiScreen)guiShaders);
                        break;
                    }
                    catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }
}

