package neiron.worldlauncher.utils;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.opengl.GL11;

@SideOnly(value=Side.CLIENT)
public class VanilaScreen {
    public static void drawConsoleScreen() {
        Minecraft mc = Minecraft.getMinecraft();
        GL11.glPushAttrib((int)1048575);
        GL11.glViewport((int)0, (int)0, (int)mc.displayWidth, (int)mc.displayHeight);
        GL11.glClearColor((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
        GL11.glClear((int)16640);
        GL11.glPopAttrib();
        mc.updateDisplay();
    }
}

