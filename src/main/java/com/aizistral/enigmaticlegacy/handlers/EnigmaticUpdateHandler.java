package com.aizistral.enigmaticlegacy.handlers;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;
import com.aizistral.enigmaticlegacy.api.generic.SubscribeConfig;
import com.aizistral.enigmaticlegacy.fabric.EnigmaticNetwork;
import com.aizistral.enigmaticlegacy.packets.clients.PacketUpdateNotification;
import com.aizistral.omniconfig.Configuration;
import com.aizistral.omniconfig.wrappers.Omniconfig;
import com.aizistral.omniconfig.wrappers.OmniconfigWrapper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.net.HttpURLConnection;
import java.net.URI;
import java.util.Scanner;

/**
 * 模组版本更新检查处理器与客户端登录提示控制器。
 */
public class EnigmaticUpdateHandler {
    public static Omniconfig.BooleanParameter notificationsEnabled;

    @SubscribeConfig(receiveClient = true)
    public static void onConfig(OmniconfigWrapper builder) {
        if (builder.config.getSidedType() == Configuration.SidedConfigType.CLIENT) {
            notificationsEnabled = builder
                    .comment("Whether or not Enigmatic Legacy should show notification in chat when new mod update is available.")
                    .getBoolean("UpdateHandlerEnabled", true);
        }
    }

    private static final String CURRENT_VERSION = EnigmaticLegacy.VERSION + " " + EnigmaticLegacy.RELEASE_TYPE;
    private static volatile String newestVersion;
    public static volatile MutableComponent updateStatus = null;
    public static volatile boolean show = false;

    public static void onPlayerLogin(ServerPlayer player) {
        if (player != null) {
            EnigmaticNetwork.sendToPlayer(player, new PacketUpdateNotification());
        }
    }

    @Environment(EnvType.CLIENT)
    public static void handleShowup(Player player) {
        if (!EnigmaticUpdateHandler.show || player == null) {
            return;
        }

        if (notificationsEnabled != null && notificationsEnabled.getValue() && EnigmaticUpdateHandler.updateStatus != null) {
            player.sendSystemMessage(EnigmaticUpdateHandler.updateStatus);
        }

        EnigmaticUpdateHandler.show = false;
    }

    public static void init() {
        // 异步执行短超时版本检查，避免离线环境阻塞游戏启动
        Thread checker = new Thread(() -> {
            getNewestVersion();

            if (EnigmaticUpdateHandler.newestVersion != null) {
                if (EnigmaticUpdateHandler.newestVersion.equalsIgnoreCase(CURRENT_VERSION)) {
                    EnigmaticUpdateHandler.show = false;
                } else {
                    EnigmaticUpdateHandler.show = true;
                    MutableComponent newVerArg = Component.literal(EnigmaticUpdateHandler.newestVersion)
                            .withStyle(ChatFormatting.GOLD);
                    EnigmaticUpdateHandler.updateStatus = Component.translatable("status.enigmaticlegacy.outdated", newVerArg)
                            .withStyle(ChatFormatting.DARK_PURPLE);
                }
            } else {
                EnigmaticUpdateHandler.show = true;
                EnigmaticUpdateHandler.updateStatus = Component.translatable("status.enigmaticlegacy.noconnection")
                        .withStyle(ChatFormatting.RED);
            }
        }, "EnigmaticLegacy-UpdateCheck");
        checker.setDaemon(true);
        checker.start();
    }

    private static void getNewestVersion() {
        try {
            HttpURLConnection conn = (HttpURLConnection) URI.create(
                    "https://raw.githubusercontent.com/Extegral/Enigmatic-Legacy/1.20.X/version.txt").toURL().openConnection();
            conn.setConnectTimeout(2000);
            conn.setReadTimeout(2000);
            try (Scanner s = new Scanner(conn.getInputStream())) {
                if (s.hasNextLine()) {
                    EnigmaticUpdateHandler.newestVersion = s.nextLine();
                }
            }
        } catch (Exception ex) {
            // 离线或网络不可达时静默回退为无连接提示
        }
    }
}
