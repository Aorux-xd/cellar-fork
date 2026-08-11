package neiron.worldlauncher.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Collections;
import java.util.List;
import mchorse.mclib.client.gui.framework.elements.GuiElement;
import mchorse.mclib.client.gui.framework.elements.buttons.GuiButtonElement;
import mchorse.mclib.client.gui.utils.keys.IKey;
import mchorse.mclib.config.gui.GuiConfigPanel;
import mchorse.mclib.config.values.ValueGUI;
import neiron.worldlauncher.WorldLauncher;
import neiron.worldlauncher.utils.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import net.minecraftforge.fml.common.FMLLog;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.Display;

@SideOnly(value=Side.CLIENT)
public class ValueUpdateButton
extends ValueGUI {
    public ValueUpdateButton(String id) {
        super(id);
    }

    @SideOnly(value=Side.CLIENT)
    public List<GuiElement> getFields(Minecraft mc, GuiConfigPanel config) {
        return Collections.singletonList(new GuiButtonElement(mc, IKey.lang((String)"worldlauncher.config.button_update.button_update"), b -> ValueUpdateButton.update()).marginTop(6));
    }

    @SideOnly(value=Side.CLIENT)
    public static void update() {
        block8: {
            if (WorldLauncher.windowName.get() != "" && WorldLauncher.windowName.get() != null) {
                Display.setTitle((String)((String)WorldLauncher.windowName.get()));
            }
            try {
                boolean custom_icon = Utils.getConfigBoolean("custom_icon");
                if (custom_icon) {
                    FileInputStream inputstream1;
                    FileInputStream inputstream;
                    block9: {
                        Util.EnumOS util$enumos = Util.getOSType();
                        if (util$enumos == Util.EnumOS.OSX) break block8;
                        inputstream = null;
                        inputstream1 = null;
                        String result16 = Utils.getConfigString("path");
                        String result32 = Utils.getConfigString("path32");
                        File console16 = new File(Minecraft.getMinecraft().mcDataDir + "/" + result16);
                        File console32 = new File(Minecraft.getMinecraft().mcDataDir + "/" + result32);
                        try {
                            inputstream = new FileInputStream(console16);
                            inputstream1 = new FileInputStream(console32);
                            if (inputstream == null || inputstream1 == null) break block9;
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
                            break block8;
                        }
                    }
                    IOUtils.closeQuietly((InputStream)inputstream);
                    IOUtils.closeQuietly((InputStream)inputstream1);
                    break block8;
                }
                Utils.defaultIconSet();
            }
            catch (Exception e) {
                Utils.defaultIconSet();
            }
        }
    }
}

