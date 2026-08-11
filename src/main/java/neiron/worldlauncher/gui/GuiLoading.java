package neiron.worldlauncher.gui;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Properties;
import java.util.concurrent.Semaphore;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.FileResourcePack;
import net.minecraft.client.resources.FolderResourcePack;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.SimpleResource;
import net.minecraft.client.resources.data.MetadataSerializer;
import net.minecraft.crash.CrashReport;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.EnhancedRuntimeException;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.FMLLog;
import net.minecraftforge.fml.common.ICrashCallable;
import net.minecraftforge.fml.common.ProgressManager;
import net.minecraftforge.fml.common.asm.FMLSanityChecker;
import org.apache.commons.io.IOUtils;
import org.lwjgl.BufferUtils;
import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.Drawable;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.SharedDrawable;
import org.lwjgl.util.glu.GLU;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class GuiLoading {
    private static Drawable d;
    private static volatile boolean done;
    private static Thread thread;
    private static volatile Throwable threadError;
    private static final Lock lock;
    private static SplashFontRenderer fontRenderer;
    private static final IResourcePack mcPack;
    private static final IResourcePack fmlPack;
    private static IResourcePack miscPack;
    private static Properties config;
    private static long framecount;
    public static final Semaphore mutex;
    private static int swapTime;
    private static boolean finish;
    private static int max_texture_size;
    private static final IntBuffer buf;

    private static String getString(String name, String def) {
        String value = config.getProperty(name, def);
        config.setProperty(name, value);
        return value;
    }

    public static void start() {
        File configFile = new File(Minecraft.getMinecraft().mcDataDir, "config/splash.properties");
        final int width = Minecraft.getMinecraft().displayWidth;
        final int height = Minecraft.getMinecraft().displayHeight;
        File parent = configFile.getParentFile();
        if (!parent.exists()) {
            parent.mkdirs();
        }
        config = new Properties();
        try (InputStreamReader r = new InputStreamReader((InputStream)new FileInputStream(configFile), StandardCharsets.UTF_8);){
            config.load(r);
        }
        catch (IOException var38) {
            FMLLog.log.info("Could not load splash.properties, will create a default one");
        }
        File miscPackFile = new File(Minecraft.getMinecraft().mcDataDir, GuiLoading.getString("resourcePackPath", "resources"));
        try (OutputStreamWriter w = new OutputStreamWriter((OutputStream)new FileOutputStream(configFile), StandardCharsets.UTF_8);){
            config.store(w, "Splash screen properties");
        }
        catch (IOException e) {
            FMLLog.log.error("Could not save the splash.properties file", (Throwable)e);
        }
        miscPack = GuiLoading.createResourcePack(miscPackFile);
        FMLCommonHandler.instance().registerCrashCallable(new ICrashCallable(){

            public String call() throws Exception {
                return "' Vendor: '" + GL11.glGetString((int)7936) + "' Version: '" + GL11.glGetString((int)7938) + "' Renderer: '" + GL11.glGetString((int)7937) + "'";
            }

            public String getLabel() {
                return "GL info";
            }
        });
        CrashReport report = CrashReport.makeCrashReport((Throwable)new Throwable(), (String)"Loading screen debug info");
        StringBuilder systemDetailsBuilder = new StringBuilder();
        report.getCategory().appendToStringBuilder(systemDetailsBuilder);
        FMLLog.log.info(systemDetailsBuilder.toString());
        try {
            d = new SharedDrawable(Display.getDrawable());
            Display.getDrawable().releaseContext();
            d.makeCurrent();
        }
        catch (LWJGLException e) {
            FMLLog.log.error("Error starting SplashProgress:", (Throwable)e);
            GuiLoading.disableSplash((Exception)((Object)e));
        }
        GuiLoading.getMaxTextureSize();
        thread = new Thread(new Runnable(){

            @Override
            public void run() {
                this.setGL();
                GL11.glEnable((int)3553);
                fontRenderer = new SplashFontRenderer();
                GL11.glDisable((int)3553);
                while (!done) {
                    framecount++;
                    ProgressManager.ProgressBar first = null;
                    ProgressManager.ProgressBar penult = null;
                    ProgressManager.ProgressBar last = null;
                    Iterator i = ProgressManager.barIterator();
                    while (i.hasNext()) {
                        if (first == null) {
                            first = (ProgressManager.ProgressBar)i.next();
                            continue;
                        }
                        penult = last;
                        last = (ProgressManager.ProgressBar)i.next();
                    }
                    GL11.glClear((int)16384);
                    int w = Display.getWidth();
                    int h = Display.getHeight();
                    GL11.glViewport((int)0, (int)0, (int)w, (int)h);
                    GL11.glMatrixMode((int)5889);
                    GL11.glLoadIdentity();
                    GL11.glOrtho((double)0.0, (double)Display.getWidth(), (double)Display.getHeight(), (double)0.0, (double)-1.0, (double)1.0);
                    GL11.glMatrixMode((int)5888);
                    GL11.glLoadIdentity();
                    if ((double)framecount > (double)swapTime * 3.5 && !finish) {
                        framecount = 0L;
                    }
                    this.drawLoadingProgress();
                    if (first != null) {
                        GL11.glPushMatrix();
                        GL11.glTranslatef((float)((float)Display.getWidth() / 2.0f - 200.0f), (float)(Display.getHeight() - 80), (float)0.0f);
                        this.drawBar(first, false);
                        if (penult != null) {
                            GL11.glTranslatef((float)0.0f, (float)20.0f, (float)0.0f);
                            this.drawBar(penult, true);
                        }
                        if (last != null) {
                            GL11.glTranslatef((float)0.0f, (float)20.0f, (float)0.0f);
                            this.drawBar(last, true);
                        }
                        GL11.glPopMatrix();
                    }
                    try {
                        this.drawImage(width, height);
                    }
                    catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    Display.update();
                    Display.sync((int)100);
                }
                this.clearGL();
            }

            private void drawLoadingProgress() {
                GlStateManager.disableTexture2D();
                GlStateManager.enableBlend();
                GlStateManager.disableAlpha();
                GlStateManager.tryBlendFuncSeparate((GlStateManager.SourceFactor)GlStateManager.SourceFactor.SRC_ALPHA, (GlStateManager.DestFactor)GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, (GlStateManager.SourceFactor)GlStateManager.SourceFactor.ONE, (GlStateManager.DestFactor)GlStateManager.DestFactor.ZERO);
                GlStateManager.shadeModel((int)7425);
                this.setColor(0);
                GL11.glBegin((int)7);
                GL11.glColor4f((float)0.0f, (float)0.0f, (float)0.0f, (float)0.0f);
                GL11.glVertex2d((double)0.0, (double)((double)Display.getHeight() / 10.0));
                GL11.glVertex2d((double)Display.getWidth(), (double)((double)Display.getHeight() / 10.0));
                GL11.glColor4f((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glVertex2d((double)Display.getWidth(), (double)Display.getHeight());
                GL11.glVertex2d((double)0.0, (double)Display.getHeight());
                GL11.glEnd();
                GlStateManager.shadeModel((int)7424);
                GlStateManager.disableBlend();
                GlStateManager.enableAlpha();
                GlStateManager.enableTexture2D();
            }

            private void drawImage(int screenWidth, int screenHeight) throws IOException {
                int textureID = 0;
                try {
                    File file = new File(Minecraft.getMinecraft().mcDataDir, "config/worldlauncher/logo.png");
                    BufferedImage bufferedImage = ImageIO.read(file);
                    int width2 = bufferedImage.getWidth();
                    int height2 = bufferedImage.getHeight();
                    ByteBuffer buffer = ByteBuffer.allocateDirect(4 * width2 * height2);
                    for (int y = 0; y < height2; ++y) {
                        for (int x = 0; x < width2; ++x) {
                            int pixel = bufferedImage.getRGB(x, y);
                            buffer.putInt(pixel << 8 | pixel >> 24 & 0xFF);
                        }
                    }
                    buffer.flip();
                    textureID = GL11.glGenTextures();
                    GL11.glBindTexture((int)3553, (int)textureID);
                    GL11.glTexParameteri((int)3553, (int)10241, (int)9729);
                    GL11.glTexParameteri((int)3553, (int)10240, (int)9729);
                    GL11.glTexImage2D((int)3553, (int)0, (int)6408, (int)width2, (int)height2, (int)0, (int)6408, (int)5121, (ByteBuffer)buffer);
                }
                catch (IOException e) {
                    e.printStackTrace();
                }
                int imageWidth = 256;
                int imageHeight = 256;
                int x = (screenWidth - imageWidth) / 2;
                int y = (screenHeight - imageHeight) / 2 - 30;
                GL11.glPushMatrix();
                GL11.glEnable((int)3553);
                GL11.glBindTexture((int)3553, (int)textureID);
                GL11.glBegin((int)7);
                GL11.glTexCoord2f((float)0.0f, (float)0.0f);
                GL11.glVertex2f((float)x, (float)y);
                GL11.glTexCoord2f((float)1.0f, (float)0.0f);
                GL11.glVertex2f((float)(x + imageWidth), (float)y);
                GL11.glTexCoord2f((float)1.0f, (float)1.0f);
                GL11.glVertex2f((float)(x + imageWidth), (float)(y + imageHeight));
                GL11.glTexCoord2f((float)0.0f, (float)1.0f);
                GL11.glVertex2f((float)x, (float)(y + imageHeight));
                GL11.glEnd();
                GL11.glDisable((int)3553);
                GL11.glPopMatrix();
            }

            private void drawBox(int w, int h) {
                GL11.glBegin((int)7);
                GL11.glVertex2f((float)0.0f, (float)0.0f);
                GL11.glVertex2f((float)0.0f, (float)h);
                GL11.glVertex2f((float)w, (float)h);
                GL11.glVertex2f((float)w, (float)0.0f);
                GL11.glEnd();
            }

            private void drawBar(ProgressManager.ProgressBar b, boolean drawBar) {
                GlStateManager.enableAlpha();
                GL11.glEnable((int)3042);
                GL11.glBlendFunc((int)770, (int)771);
                GL11.glDisable((int)3553);
                GL11.glPushMatrix();
                GL11.glTranslatef((float)0.0f, (float)5.0f, (float)0.0f);
                this.setColor(-13684946);
                if (drawBar) {
                    this.drawBox(400, 22);
                }
                if (drawBar) {
                    this.drawBox(398, 18);
                }
                this.setColor(-6710887);
                if (drawBar) {
                    this.drawBox(398 * (b.getStep() + 1) / (b.getSteps() + 1), 18);
                }
                GL11.glTranslatef((float)1.0f, (float)1.0f, (float)0.0f);
                String progress = b.getTitle();
                GL11.glTranslatef((float)(199.0f - (float)fontRenderer.getStringWidth(progress)), (float)2.0f, (float)0.0f);
                this.setColor(0xFFFFFF);
                GL11.glScalef((float)2.0f, (float)2.0f, (float)1.0f);
                GL11.glEnable((int)3553);
                fontRenderer.drawString(progress, 0, 0, 0);
                GL11.glPopMatrix();
                GL11.glDisable((int)3042);
            }

            private void setColor(int color) {
                GL11.glColor3ub((byte)((byte)(color >> 16 & 0xFF)), (byte)((byte)(color >> 8 & 0xFF)), (byte)((byte)(color & 0xFF)));
            }

            private void setColor(float r, float g, float b, float a) {
                GL11.glColor4f((float)r, (float)g, (float)b, (float)a);
            }

            private void setGL() {
                lock.lock();
                try {
                    Display.getDrawable().makeCurrent();
                }
                catch (LWJGLException e) {
                    FMLLog.log.error("Error setting GL context:", (Throwable)e);
                    throw new RuntimeException(e);
                }
                GL11.glClearColor((float)0.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GL11.glDisable((int)2896);
                GL11.glDisable((int)2929);
                GL11.glEnable((int)3042);
                GL11.glBlendFunc((int)770, (int)771);
            }

            private void clearGL() {
                Minecraft mc = Minecraft.getMinecraft();
                mc.displayWidth = Display.getWidth();
                mc.displayHeight = Display.getHeight();
                mc.resize(mc.displayWidth, mc.displayHeight);
                GL11.glClearColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
                GL11.glEnable((int)2929);
                GL11.glDepthFunc((int)515);
                GL11.glEnable((int)3008);
                GL11.glAlphaFunc((int)516, (float)0.1f);
                try {
                    Display.getDrawable().releaseContext();
                }
                catch (LWJGLException e) {
                    FMLLog.log.error("Error releasing GL context:", (Throwable)e);
                    throw new RuntimeException(e);
                }
                finally {
                    lock.unlock();
                }
            }
        });
        thread.setUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler(){

            @Override
            public void uncaughtException(Thread t, Throwable e) {
                FMLLog.log.error("Splash thread Exception", e);
                threadError = e;
                GuiLoading.checkThreadState();
            }
        });
        thread.start();
        GuiLoading.checkThreadState();
    }

    public static int getMaxTextureSize() {
        if (max_texture_size != -1) {
            return max_texture_size;
        }
        for (int i = 16384; i > 0; i >>= 1) {
            GlStateManager.glTexImage2D((int)32868, (int)0, (int)6408, (int)i, (int)i, (int)0, (int)6408, (int)5121, (IntBuffer)null);
            if (GlStateManager.glGetTexLevelParameteri((int)32868, (int)0, (int)4096) == 0) continue;
            max_texture_size = i;
            return i;
        }
        return -1;
    }

    private static void checkThreadState() {
        if (thread.getState() == Thread.State.TERMINATED || threadError != null) {
            throw new IllegalStateException("Splash thread", threadError);
        }
    }

    public static void finish() throws InterruptedException {
        finish = true;
        swapTime = 50;
        if ((double)framecount > (double)swapTime * 2.5) {
        }
        framecount = (double)framecount > (double)swapTime * 2.5 && (double)framecount < (double)swapTime * 3.5 ? (long)((double)((long)swapTime + framecount) - (double)swapTime * 2.5) : (long)swapTime;
        while (framecount < (long)(swapTime * 2) || (double)framecount >= (double)swapTime * 2.5) {
            Thread.sleep(10L);
        }
        try {
            done = true;
            GuiLoading.checkThreadState();
            thread.join();
            GL11.glFlush();
            d.releaseContext();
            Display.getDrawable().makeCurrent();
        }
        catch (Exception e) {
            FMLLog.log.error("Error finishing SplashProgress:", (Throwable)e);
            GuiLoading.disableSplash(e);
        }
    }

    private static boolean disableSplash(Exception e) {
        if (GuiLoading.disableSplash()) {
            throw new EnhancedRuntimeException(e){

                protected void printStackTrace(EnhancedRuntimeException.WrappedPrintStream stream) {
                    stream.println("SplashProgress has detected a error loading Minecraft.");
                    stream.println("This can sometimes be caused by bad video drivers.");
                    stream.println("We have automatically disabled the new Splash Screen in config/splash.properties.");
                    stream.println("Try reloading minecraft before reporting any errors.");
                }
            };
        }
        throw new EnhancedRuntimeException(e){

            protected void printStackTrace(EnhancedRuntimeException.WrappedPrintStream stream) {
                stream.println("SplashProgress has detected a error loading Minecraft.");
                stream.println("This can sometimes be caused by bad video drivers.");
                stream.println("Please try disabling the new Splash Screen in config/splash.properties.");
                stream.println("After doing so, try reloading minecraft before reporting any errors.");
            }
        };
    }

    private static boolean disableSplash() {
        File configFile = new File(Minecraft.getMinecraft().mcDataDir, "config/splash.properties");
        File parent = configFile.getParentFile();
        if (!parent.exists()) {
            parent.mkdirs();
        }
        config.setProperty("enabled", "false");
        try (OutputStreamWriter w = new OutputStreamWriter((OutputStream)new FileOutputStream(configFile), StandardCharsets.UTF_8);){
            config.store(w, "Splash screen properties");
            boolean bl = true;
            return bl;
        }
        catch (IOException e) {
            FMLLog.log.error("Could not save the splash.properties file", (Throwable)e);
            return false;
        }
    }

    private static IResourcePack createResourcePack(File file) {
        return file.isDirectory() ? new FolderResourcePack(file) : new FileResourcePack(file);
    }

    public static void checkGLError(String where) {
        int err = GL11.glGetError();
        if (err != 0) {
            throw new IllegalStateException(where + ": " + GLU.gluErrorString((int)err));
        }
    }

    private static InputStream open(ResourceLocation loc, @Nullable ResourceLocation fallback, boolean allowResourcePack) throws IOException {
        if (!allowResourcePack) {
            return mcPack.getInputStream(loc);
        }
        if (miscPack.resourceExists(loc)) {
            return miscPack.getInputStream(loc);
        }
        if (fmlPack.resourceExists(loc)) {
            return fmlPack.getInputStream(loc);
        }
        return !mcPack.resourceExists(loc) && fallback != null ? GuiLoading.open(fallback, null, true) : mcPack.getInputStream(loc);
    }

    static {
        done = false;
        lock = new ReentrantLock(true);
        mcPack = Minecraft.getMinecraft().mcDefaultResourcePack;
        fmlPack = GuiLoading.createResourcePack(FMLSanityChecker.fmlLocation);
        framecount = 2000L;
        mutex = new Semaphore(1);
        swapTime = 200;
        max_texture_size = -1;
        buf = BufferUtils.createIntBuffer((int)0x400000);
    }

    private static class SplashFontRenderer
    extends FontRenderer {
        public static final Texture fontTexture = new Texture(new ResourceLocation("textures/font/ascii.png"), null);

        public SplashFontRenderer() {
            super(Minecraft.getMinecraft().gameSettings, fontTexture.getLocation(), (TextureManager)null, false);
            super.onResourceManagerReload((IResourceManager)null);
        }

        protected void bindTexture(@Nonnull ResourceLocation location) {
            if (location != this.locationFontTexture) {
                throw new IllegalArgumentException();
            }
            fontTexture.bind();
        }

        @Nonnull
        protected IResource getResource(@Nonnull ResourceLocation location) throws IOException {
            DefaultResourcePack pack = Minecraft.getMinecraft().mcDefaultResourcePack;
            return new SimpleResource(pack.getPackName(), location, pack.getInputStream(location), (InputStream)null, (MetadataSerializer)null);
        }
    }

    private static class Texture {
        private final ResourceLocation location;
        private final int name;
        private final int width;

        public Texture(ResourceLocation location, @Nullable ResourceLocation fallback) {
            this(location, fallback, true);
        }

        public Texture(ResourceLocation location, @Nullable ResourceLocation fallback, boolean allowRP) {
            InputStream s = null;
            try {
                this.location = location;
                s = GuiLoading.open(location, fallback, allowRP);
                ImageInputStream stream = ImageIO.createImageInputStream(s);
                Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
                if (!readers.hasNext()) {
                    throw new IOException("No suitable reader found for image" + location);
                }
                ImageReader reader = readers.next();
                reader.setInput(stream);
                int frames = reader.getNumImages(true);
                BufferedImage[] images = new BufferedImage[frames];
                for (int i = 0; i < frames; ++i) {
                    images[i] = reader.read(i);
                }
                reader.dispose();
                this.width = images[0].getWidth();
                int height = images[0].getHeight();
                if (height > this.width && height % this.width == 0) {
                    frames = height / this.width;
                    BufferedImage original = images[0];
                    height = this.width;
                    images = new BufferedImage[frames];
                    for (int i = 0; i < frames; ++i) {
                        images[i] = original.getSubimage(0, i * height, this.width, height);
                    }
                }
                int size = 1;
                while (size / this.width * (size / height) < frames) {
                    size *= 2;
                }
                GL11.glEnable((int)3553);
                Class<GuiLoading> i = GuiLoading.class;
                synchronized (GuiLoading.class) {
                    this.name = GL11.glGenTextures();
                    GL11.glBindTexture((int)3553, (int)this.name);
                    GL11.glTexParameteri((int)3553, (int)10241, (int)9728);
                    GL11.glTexParameteri((int)3553, (int)10240, (int)9728);
                    GL11.glTexImage2D((int)3553, (int)0, (int)6408, (int)size, (int)size, (int)0, (int)32993, (int)33639, (IntBuffer)null);
                    GuiLoading.checkGLError("Texture creation");
                    int i2 = 0;
                    while (i2 * (size / this.width) < frames) {
                        for (int j = 0; i2 * (size / this.width) + j < frames && j < size / this.width; ++j) {
                            buf.clear();
                            BufferedImage image = images[i2 * (size / this.width) + j];
                            for (int k = 0; k < height; ++k) {
                                for (int l = 0; l < this.width; ++l) {
                                    buf.put(image.getRGB(l, k));
                                }
                            }
                            buf.position(0).limit(this.width * height);
                            GL11.glTexSubImage2D((int)3553, (int)0, (int)(j * this.width), (int)(i2 * height), (int)this.width, (int)height, (int)32993, (int)33639, (IntBuffer)buf);
                            GuiLoading.checkGLError("Texture uploading");
                        }
                        ++i2;
                    }
                    GL11.glBindTexture((int)3553, (int)0);
                    GL11.glDisable((int)3553);
                }
            }
            catch (IOException e) {
                try {
                    FMLLog.log.error("Error reading texture from file: {}", (Object)location, (Object)e);
                    throw new RuntimeException(e);
                }
                catch (Throwable throwable) {
                    IOUtils.closeQuietly(s);
                    throw throwable;
                }
            }
            {
                IOUtils.closeQuietly((InputStream)s);
                return;
            }
        }

        public ResourceLocation getLocation() {
            return this.location;
        }

        public void bind() {
            GL11.glBindTexture((int)3553, (int)this.name);
        }
    }
}

