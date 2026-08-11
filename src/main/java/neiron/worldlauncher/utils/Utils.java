package neiron.worldlauncher.utils;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import javax.imageio.ImageIO;
import mchorse.blockbuster.Blockbuster;
import mchorse.blockbuster.client.particles.BedrockLibrary;
import neiron.worldlauncher.WorldLauncher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.Util;
import net.minecraft.world.WorldSettings;
import net.minecraftforge.fml.common.FMLLog;
import net.minecraftforge.fml.common.StartupQuery;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.lwjgl.opengl.Display;

public class Utils {
    public static ByteBuffer readImageToBuffer(InputStream stream) throws IOException {
        BufferedImage bufferedimage = ImageIO.read(stream);
        int[] aint = bufferedimage.getRGB(0, 0, bufferedimage.getWidth(), bufferedimage.getHeight(), null, 0, bufferedimage.getWidth());
        ByteBuffer bytebuffer = ByteBuffer.allocate(4 * aint.length);
        for (int i : aint) {
            bytebuffer.putInt(i << 8 | i >> 24 & 0xFF);
        }
        bytebuffer.flip();
        return bytebuffer;
    }

    public static void initBlockbusterParticles() {
        try {
            Blockbuster.proxy.particles = new BedrockLibrary(new File(new File(Minecraft.getMinecraft().mcDataDir + "/config", "blockbuster"), "models/particles"));
        }
        catch (Exception exception) {}
    }

    public static void worldLoad() {
        block11: {
            try {
                if (WorldLauncher.mapId.get() == "" || WorldLauncher.mapId.get() == null || !((Boolean)WorldLauncher.customMap.get()).booleanValue()) break block11;
                Minecraft.getMinecraft().getSoundHandler().playSound((ISound)PositionedSoundRecord.getMasterRecord((SoundEvent)SoundEvents.UI_BUTTON_CLICK, (float)1.0f));
                if (Minecraft.getMinecraft().getSaveLoader().canLoadWorld((String)WorldLauncher.mapId.get())) {
                    NBTTagCompound leveldat;
                    File dir = new File(new File(Minecraft.getMinecraft().mcDataDir, "saves"), (String)WorldLauncher.mapId.get());
                    try {
                        leveldat = CompressedStreamTools.readCompressed((InputStream)new FileInputStream(new File(dir, "level.dat")));
                    }
                    catch (Exception var9) {
                        try {
                            leveldat = CompressedStreamTools.readCompressed((InputStream)new FileInputStream(new File(dir, "level.dat_old")));
                        }
                        catch (Exception var8) {
                            FMLLog.log.error("WORLD LAUNCHER ERROR CODE: 1 (Error leveldat)", WorldLauncher.mapId.get());
                            return;
                        }
                    }
                    NBTTagCompound fmlData = leveldat.getCompoundTag("FML");
                    if (fmlData.hasKey("ModItemData")) {
                        FMLLog.log.error("WORLD LAUNCHER ERROR CODE: 2 (Error modData)", WorldLauncher.mapId.get());
                    } else {
                        try {
                            Minecraft.getMinecraft().launchIntegratedServer((String)WorldLauncher.mapId.get(), (String)WorldLauncher.mapId.get(), (WorldSettings)null);
                        }
                        catch (StartupQuery.AbortedException abortedException) {}
                    }
                    break block11;
                }
                FMLLog.log.error("WORLD LAUNCHER ERROR CODE: 3 (Error world find)", WorldLauncher.mapId.get());
            }
            catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static void defaultIconSet() {
        Util.EnumOS util$enumos = Util.getOSType();
        if (util$enumos != Util.EnumOS.OSX) {
            InputStream inputstream1;
            InputStream inputstream;
            block5: {
                inputstream = null;
                inputstream1 = null;
                try {
                    inputstream = Minecraft.getMinecraft().mcDefaultResourcePack.getInputStreamAssets(new ResourceLocation("icons/icon_16x16.png"));
                    inputstream1 = Minecraft.getMinecraft().mcDefaultResourcePack.getInputStreamAssets(new ResourceLocation("icons/icon_32x32.png"));
                    if (inputstream == null || inputstream1 == null) break block5;
                    Display.setIcon((ByteBuffer[])new ByteBuffer[]{Utils.readImageToBuffer(inputstream), Utils.readImageToBuffer(inputstream1)});
                }
                catch (IOException ioexception) {
                    try {
                        LogManager.getLogger().error("Couldn't set icon", (Throwable)ioexception);
                    }
                    catch (Throwable throwable) {
                        IOUtils.closeQuietly(inputstream);
                        IOUtils.closeQuietly(inputstream1);
                        throw throwable;
                    }
                    IOUtils.closeQuietly((InputStream)inputstream);
                    IOUtils.closeQuietly(inputstream1);
                }
            }
            IOUtils.closeQuietly((InputStream)inputstream);
            IOUtils.closeQuietly((InputStream)inputstream1);
        }
    }

    public static String getConfigString(String key) {
        File config = new File(Minecraft.getMinecraft().mcDataDir + "/config/worldlauncher/config.json");
        JsonObject object = null;
        try {
            object = (JsonObject)new JsonParser().parse(FileUtils.readFileToString((File)config, (Charset)StandardCharsets.UTF_8));
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
        JsonObject jsonObjectIcon = object.getAsJsonObject();
        jsonObjectIcon = jsonObjectIcon.getAsJsonObject(key);
        return jsonObjectIcon.get(key).getAsString();
    }

    public static boolean getConfigBoolean(String key) {
        JsonObject object;
        File config = new File(Minecraft.getMinecraft().mcDataDir + "/config/worldlauncher/config.json");
        try {
            object = (JsonObject)new JsonParser().parse(FileUtils.readFileToString((File)config, (Charset)StandardCharsets.UTF_8));
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
        JsonObject jsonObjectIcon = object.getAsJsonObject();
        jsonObjectIcon = jsonObjectIcon.getAsJsonObject(key);
        return jsonObjectIcon.get(key).getAsBoolean();
    }
}

