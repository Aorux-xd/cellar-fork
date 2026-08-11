package neiron.worldlauncher.discordRPC;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.OffsetDateTime;
import neiron.worldlauncher.discordRPC.libsRPC.IPCClient;
import neiron.worldlauncher.discordRPC.libsRPC.entities.DiscordBuild;
import neiron.worldlauncher.discordRPC.libsRPC.entities.RichPresence;
import neiron.worldlauncher.discordRPC.libsRPC.entities.pipe.PipeStatus;
import neiron.worldlauncher.utils.NBTToJsonLike;
import net.minecraft.nbt.NBTTagCompound;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(value=Side.CLIENT)
public class DiscordRPC {
    private static final Logger logger = LogManager.getLogger((String)"DiscordRPC");
    private static IPCClient client;
    private static boolean isConnected;
    private static OffsetDateTime startTime;
    private static long lastConnectAttempt = 0L;
    private static final long RECONNECT_INTERVAL_MS = 10000L;
    private static boolean hasLoggedDisconnect = false;
    public static File configFile;
    public static String appID;
    public static String state;
    public static String largeImageKey;
    public static String smallImageKey;
    public static String largeImageText;
    public static String smallImageText;
    public static String details;
    public static String buttonURL1;
    public static String buttonText1;
    public static String buttonURL2;
    public static String buttonText2;
    public static int partySize;
    public static int partyMax;
    public static String mappetState;

    public static void init() {
        if (!configFile.exists()) {
            DiscordRPC.createConfigFile();
        } else {
            try {
                String string = new String(Files.readAllBytes(configFile.toPath()), StandardCharsets.UTF_8);
                NBTTagCompound tag = NBTToJsonLike.fromJson(string);
                if (tag.hasKey("AppID")) {
                    appID = tag.getString("AppID");
                }
                if (tag.hasKey("State")) {
                    state = tag.getString("State");
                }
                if (tag.hasKey("LargeImageKey")) {
                    largeImageKey = tag.getString("LargeImageKey");
                }
                if (tag.hasKey("SmallImageKey")) {
                    smallImageKey = tag.getString("SmallImageKey");
                }
                if (tag.hasKey("LargeImageText")) {
                    largeImageText = tag.getString("LargeImageText");
                }
                if (tag.hasKey("SmallImageText")) {
                    smallImageText = tag.getString("SmallImageText");
                }
                if (tag.hasKey("Details")) {
                    details = tag.getString("Details");
                }
                if (tag.hasKey("ButtonURL1")) {
                    buttonURL1 = tag.getString("ButtonURL1");
                }
                if (tag.hasKey("ButtonText1")) {
                    buttonText1 = tag.getString("ButtonText1");
                }
                if (tag.hasKey("ButtonURL2")) {
                    buttonURL2 = tag.getString("ButtonURL2");
                }
                if (tag.hasKey("ButtonText2")) {
                    buttonText2 = tag.getString("ButtonText2");
                }
            }
            catch (Exception e) {
                logger.error("\u041e\u0448\u0438\u0431\u043a\u0430 \u043f\u0440\u0438 \u0447\u0442\u0435\u043d\u0438\u0438 \u043a\u043e\u043d\u0444\u0438\u0433\u0430 RPC: " + e.getMessage());
            }
        }
        logger.info("\u0417\u0430\u043f\u0443\u0441\u043a Discord RPC...");
        lastConnectAttempt = System.currentTimeMillis();
        DiscordRPC.tryConnect();
    }

    private static void tryConnect() {
        try {
            if (client != null) {
                try {
                    client.close();
                }
                catch (Exception ignored) {
                }
            }
            long parsedAppID = Long.parseLong(appID.trim());
            client = new IPCClient(parsedAppID);
            client.connect(new DiscordBuild[0]);
            isConnected = true;
            hasLoggedDisconnect = false;
            startTime = OffsetDateTime.now();
            logger.info("Discord RPC \u0443\u0441\u043f\u0435\u0448\u043d\u043e \u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0435\u043d!");
            DiscordRPC.sendPresence();
        }
        catch (Exception e) {
            isConnected = false;
            if (!hasLoggedDisconnect) {
                hasLoggedDisconnect = true;
                logger.warn("Discord \u043d\u0435\u0434\u043e\u0441\u0442\u0443\u043f\u0435\u043d, \u043f\u043e\u0432\u0442\u043e\u0440\u044e \u043f\u043e\u043f\u044b\u0442\u043a\u0443 \u043f\u043e\u0437\u0436\u0435: " + e.getMessage());
            }
        }
    }

    public static void updateRPC() {
        if (!isConnected || client == null || !DiscordRPC.isPipeConnected()) {
            isConnected = false;
            long now = System.currentTimeMillis();
            if (now - lastConnectAttempt >= RECONNECT_INTERVAL_MS) {
                lastConnectAttempt = now;
                DiscordRPC.tryConnect();
            }
            return;
        }
        DiscordRPC.sendPresence();
    }

    private static boolean isPipeConnected() {
        try {
            return client.getStatus() == PipeStatus.CONNECTED;
        }
        catch (Exception e) {
            return false;
        }
    }

    private static void sendPresence() {
        if (client == null) {
            return;
        }
        try {
            RichPresence.Builder builder = new RichPresence.Builder();
            String currentState = state;
            if (currentState != null && !currentState.isEmpty()) {
                builder.setState(currentState);
            }
            if (details != null && !details.isEmpty()) {
                builder.setDetails(details);
            }
            if (startTime != null) {
                builder.setStartTimestamp(startTime);
            }
            if (largeImageKey != null && !largeImageKey.isEmpty()) {
                builder.setLargeImage(largeImageKey, largeImageText);
            }
            if (smallImageKey != null && !smallImageKey.isEmpty()) {
                builder.setSmallImage(smallImageKey, smallImageText);
            }
            if (partyMax > 0) {
                builder.setParty("party_id", partySize, partyMax);
            }
            if (buttonURL1 != null && buttonURL1.startsWith("http")) {
                String text1 = buttonText1 != null && !buttonText1.isEmpty() ? buttonText1 : "\u041a\u043d\u043e\u043f\u043a\u0430 1";
                builder.addButton(text1, buttonURL1);
            }
            if (buttonURL2 != null && buttonURL2.startsWith("http")) {
                String text2 = buttonText2 != null && !buttonText2.isEmpty() ? buttonText2 : "\u041a\u043d\u043e\u043f\u043a\u0430 2";
                builder.addButton(text2, buttonURL2);
            }
            client.sendRichPresence(builder.build());
        }
        catch (Exception e) {
            isConnected = false;
            logger.error("\u041e\u0448\u0438\u0431\u043a\u0430 \u043f\u0440\u0438 \u043e\u0431\u043d\u043e\u0432\u043b\u0435\u043d\u0438\u0438 Discord RPC: " + e.getMessage());
        }
    }

    public static void createConfigFile() {
        if (!configFile.exists()) {
            try {
                File dir = new File("config\\worldlauncher");
                if (!dir.exists()) {
                    dir.mkdirs();
                }
                configFile.createNewFile();
                NBTToJsonLike.write(configFile, DiscordRPC.toNBT());
            }
            catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static NBTTagCompound toNBT() {
        NBTTagCompound tagCompound = new NBTTagCompound();
        tagCompound.setString("AppID", appID);
        tagCompound.setString("State", state);
        tagCompound.setString("LargeImageKey", largeImageKey);
        tagCompound.setString("LargeImageText", largeImageText);
        tagCompound.setString("SmallImageKey", smallImageKey);
        tagCompound.setString("SmallImageText", smallImageText);
        tagCompound.setString("Details", details);
        tagCompound.setString("ButtonURL1", buttonURL1);
        tagCompound.setString("ButtonText1", buttonText1);
        tagCompound.setString("ButtonURL2", buttonURL2);
        tagCompound.setString("ButtonText2", buttonText2);
        tagCompound.setInteger("PartySize", partySize);
        tagCompound.setInteger("PartyMax", partyMax);
        return tagCompound;
    }

    public static NBTTagCompound getConfigTag() {
        try {
            String string = new String(Files.readAllBytes(configFile.toPath()), StandardCharsets.UTF_8);
            return NBTToJsonLike.fromJson(string);
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static void setConfigFile() {
        DiscordRPC.createConfigFile();
        try {
            NBTToJsonLike.write(configFile, DiscordRPC.toNBT());
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    static {
        isConnected = false;
        configFile = new File("config\\worldlauncher", "discordrpc.json");
        appID = "1400467422523428884";
        state = "Loading...";
        largeImageKey = "";
        smallImageKey = "";
        largeImageText = "";
        smallImageText = "";
        details = "Default DiscordRPC";
        buttonURL1 = "https://github.com/";
        buttonText1 = "Github";
        buttonURL2 = "https://discord.com/";
        buttonText2 = "\u041d\u0430\u0448 \u0414\u0438\u0441\u043a\u043e\u0440\u0434";
        partySize = 8;
        partyMax = 0;
        mappetState = "";
    }
}

