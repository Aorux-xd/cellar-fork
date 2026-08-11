package neiron.worldlauncher.mixins;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import neiron.worldlauncher.WorldLauncher;
import neiron.worldlauncher.network.Dispatcher;
import neiron.worldlauncher.network.packets.ServerCommandPacket;
import neiron.worldlauncher.utils.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.Util;
import net.minecraftforge.fml.common.FMLLog;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.PixelFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value={Minecraft.class})
public abstract class MixinMinecraft {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final String DEFAULT_TITLE = "Minecraft 1.12.2";
    @Shadow(remap=true)
    private boolean field_71431_Q;

    @Shadow
    protected abstract void func_110441_Q();

    @Overwrite
    public void func_71385_j() {
        if (Minecraft.getMinecraft().currentScreen == null) {
            if (WorldLauncher.scriptName.get() != "" && WorldLauncher.scriptName.get() != null && ((Boolean)WorldLauncher.customPauseMenu.get()).booleanValue()) {
                if (Minecraft.getMinecraft().isSingleplayer()) {
                    Minecraft.getMinecraft().getIntegratedServer().getCommandManager().executeCommand((ICommandSender)Minecraft.getMinecraft().player, "mp script exec " + Minecraft.getMinecraft().player.getName() + " " + (String)WorldLauncher.scriptName.get());
                } else {
                    Dispatcher.sendToServer(new ServerCommandPacket((String)WorldLauncher.scriptName.get()));
                }
            } else {
                Minecraft.getMinecraft().displayGuiScreen((GuiScreen)new GuiIngameMenu());
                if (Minecraft.getMinecraft().isSingleplayer() && !Minecraft.getMinecraft().getIntegratedServer().getPublic()) {
                    Minecraft.getMinecraft().getSoundHandler().pauseSounds();
                }
            }
        }
    }

    @Overwrite
    private void func_175594_ao() {
        block7: {
            try {
                boolean custom_icon = Utils.getConfigBoolean("custom_icon");
                if (custom_icon) {
                    FileInputStream inputstream1;
                    FileInputStream inputstream;
                    block8: {
                        Util.EnumOS util$enumos = Util.getOSType();
                        if (util$enumos == Util.EnumOS.OSX) break block7;
                        inputstream = null;
                        inputstream1 = null;
                        String result16 = Utils.getConfigString("path");
                        String result32 = Utils.getConfigString("path32");
                        File console16 = new File(Minecraft.getMinecraft().mcDataDir + "/" + result16);
                        File console32 = new File(Minecraft.getMinecraft().mcDataDir + "/" + result32);
                        try {
                            inputstream = new FileInputStream(console16);
                            inputstream1 = new FileInputStream(console32);
                            if (inputstream == null || inputstream1 == null) break block8;
                            Display.setIcon((ByteBuffer[])new ByteBuffer[]{Utils.readImageToBuffer(inputstream), Utils.readImageToBuffer(inputstream1)});
                        }
                        catch (IOException ioexception) {
                            try {
                                FMLLog.log.error("WORLD LAUNCHER ERROR CODE: 5 (Error icon read)" + ioexception, (Object)"icon");
                            }
                            catch (Throwable throwable) {
                                IOUtils.closeQuietly(inputstream);
                                IOUtils.closeQuietly(inputstream1);
                                throw throwable;
                            }
                            IOUtils.closeQuietly((InputStream)inputstream);
                            IOUtils.closeQuietly((InputStream)inputstream1);
                            break block7;
                        }
                    }
                    IOUtils.closeQuietly((InputStream)inputstream);
                    IOUtils.closeQuietly((InputStream)inputstream1);
                    break block7;
                }
                Utils.defaultIconSet();
            }
            catch (Exception e) {
                Utils.defaultIconSet();
            }
        }
    }

    @Overwrite
    private void func_175609_am() throws LWJGLException {
        try {
            String custom_text = Utils.getConfigString("window_name");
            Display.setResizable((boolean)true);
            Display.setTitle((String)custom_text);
            try {
                Display.create((PixelFormat)new PixelFormat().withDepthBits(24));
            }
            catch (LWJGLException lwjglexception) {
                LOGGER.error("Couldn't set pixel format", (Throwable)lwjglexception);
                try {
                    Thread.sleep(1000L);
                }
                catch (InterruptedException interruptedException) {
                }
                if (this.field_71431_Q) {
                    this.func_110441_Q();
                }
                Display.create();
            }
        }
        catch (Exception e) {
            this.defaultTitleSet();
        }
        this.func_175594_ao();
    }

    public void defaultTitleSet() throws LWJGLException {
        Display.setResizable((boolean)true);
        Display.setTitle((String)DEFAULT_TITLE);
        try {
            Display.create((PixelFormat)new PixelFormat().withDepthBits(24));
        }
        catch (LWJGLException lwjglexception) {
            LOGGER.error("Couldn't set pixel format", (Throwable)lwjglexception);
            try {
                Thread.sleep(1000L);
            }
            catch (InterruptedException interruptedException) {
            }
            if (this.field_71431_Q) {
                this.func_110441_Q();
            }
            Display.create();
        }
    }
}
