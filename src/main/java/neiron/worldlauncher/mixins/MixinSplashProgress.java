package neiron.worldlauncher.mixins;

import neiron.worldlauncher.WorldLauncher;
import neiron.worldlauncher.gui.GuiLoading;
import neiron.worldlauncher.utils.Utils;
import neiron.worldlauncher.utils.VanilaScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraftforge.fml.client.SplashProgress;
import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={SplashProgress.class}, remap=false)
public class MixinSplashProgress {
    @Shadow(remap=true)
    private static boolean enabled;

    @Inject(method={"finish"}, at={@At(value="HEAD")}, cancellable=true)
    private static void finish(CallbackInfo ci) {
        try {
            if (((Boolean)WorldLauncher.load.get()).booleanValue()) {
                try {
                    GuiLoading.finish();
                }
                catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                Display.setResizable((boolean)true);
                Minecraft.getMinecraft().updateDisplay();
            }
            Utils.worldLoad();
        }
        catch (Exception exception) {
        }
    }

    @Overwrite
    public static void drawVanillaScreen(TextureManager renderEngine) throws LWJGLException {
        block5: {
            try {
                boolean load = Utils.getConfigBoolean("load");
                if (!enabled) {
                    if (load) {
                        VanilaScreen.drawConsoleScreen();
                    } else {
                        Minecraft.getMinecraft().drawSplashScreen(renderEngine);
                    }
                }
            }
            catch (Exception e) {
                if (enabled) break block5;
                Minecraft.getMinecraft().drawSplashScreen(renderEngine);
            }
        }
    }

    @Inject(method={"start"}, at={@At(value="HEAD")}, cancellable=true)
    private static void start(CallbackInfo ci) {
        try {
            boolean load = Utils.getConfigBoolean("load");
            if (load) {
                Display.setResizable((boolean)false);
                Minecraft.getMinecraft().updateDisplay();
                GuiLoading.start();
                ci.cancel();
            }
        }
        catch (Exception exception) {
        }
    }
}

