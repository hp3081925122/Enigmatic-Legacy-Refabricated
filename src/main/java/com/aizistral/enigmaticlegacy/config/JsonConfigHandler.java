package com.aizistral.enigmaticlegacy.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import javax.annotation.Nullable;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Objects;

/**
 * 简易 JSON 配置读取器（保留上游辅助接口，路径切换为 Fabric 配置目录）。
 */
@SuppressWarnings("unchecked")
public class JsonConfigHandler {

    @Nullable
    public static File getConfigFile() {
        try {
            return new File(FabricLoader.getInstance().getConfigDir().toFile().getCanonicalFile(), "config.json");
        } catch (Exception ex) {
            return null;
        }
    }

    public static int getInt(String key) {
        return (int) getFloat(key);
    }

    public static float getFloat(String key) {
        File file = getConfigFile();
        if (file == null || !file.exists()) {
            return 0;
        }
        try (InputStreamReader reader = new InputStreamReader(Objects.requireNonNull(new FileInputStream(file)), StandardCharsets.UTF_8)) {
            Gson gson = new GsonBuilder().create();
            HashMap<String, Double> panelsParameters = (HashMap<String, Double>) gson.fromJson((Reader) reader, (Class<?>) HashMap.class);
            if (panelsParameters != null && panelsParameters.containsKey(key)) {
                return (float) ((double) panelsParameters.get(key));
            }
            return 0;
        } catch (Exception ex) {
            return 0;
        }
    }

    public static String getString(String key) {
        File file = getConfigFile();
        if (file == null || !file.exists()) {
            return "";
        }
        try (InputStreamReader reader = new InputStreamReader(Objects.requireNonNull(new FileInputStream(file)), StandardCharsets.UTF_8)) {
            Gson gson = new GsonBuilder().create();
            HashMap<String, String> panelsParameters = (HashMap<String, String>) gson.fromJson((Reader) reader, (Class<?>) HashMap.class);
            if (panelsParameters != null && panelsParameters.containsKey(key)) {
                return panelsParameters.get(key);
            }
            return "";
        } catch (Exception ex) {
            return "";
        }
    }
}
