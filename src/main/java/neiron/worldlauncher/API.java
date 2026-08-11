package neiron.worldlauncher;

import neiron.worldlauncher.network.Dispatcher;
import neiron.worldlauncher.network.packets.ExitPacket;
import neiron.worldlauncher.network.packets.FullScreenPacket;
import neiron.worldlauncher.network.packets.OpenGuiPacket;
import neiron.worldlauncher.network.packets.ServerConnectPacket;
import neiron.worldlauncher.network.packets.SoundLevelPacket;
import net.minecraft.entity.player.EntityPlayerMP;

public class API {
    public final EntityPlayerMP player;

    public API(EntityPlayerMP player) {
        this.player = player;
    }

    public void openOptionsGUI(boolean close) {
        Dispatcher.sendTo(new OpenGuiPacket("settings", close), this.player);
    }

    public void openModListGUI() {
        Dispatcher.sendTo(new OpenGuiPacket("modOptions", false), this.player);
    }

    public void openMainMenuGUI() {
        Dispatcher.sendTo(new OpenGuiPacket("mainMenu", false), this.player);
    }

    public void toggleFullScreen() {
        Dispatcher.sendTo(new FullScreenPacket(), this.player);
    }

    public void openMenuMultiPlayer() {
        Dispatcher.sendTo(new OpenGuiPacket("multiplayer", false), this.player);
    }

    public void setSoundLevel(String group, float key) {
        Dispatcher.sendTo(new SoundLevelPacket(group, key), this.player);
    }

    public void openMenuShaders() {
        Dispatcher.sendTo(new OpenGuiPacket("shaders", false), this.player);
    }

    public void exit() {
        Dispatcher.sendTo(new ExitPacket(), this.player);
    }

    public void connectToServer(String address) {
        Dispatcher.sendTo(new ServerConnectPacket(address), this.player);
    }
}

