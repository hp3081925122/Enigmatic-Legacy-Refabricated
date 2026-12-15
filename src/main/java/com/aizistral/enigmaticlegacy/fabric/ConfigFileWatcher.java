package com.aizistral.enigmaticlegacy.fabric;

import com.aizistral.enigmaticlegacy.EnigmaticLegacy;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 基于 JDK 原生 WatchService 的配置文件热重载监听器，替代原版 NightConfig FileWatcher，零额外依赖。
 */
public final class ConfigFileWatcher {
    private static final ConfigFileWatcher INSTANCE = new ConfigFileWatcher();

    private final Map<Path, Runnable> watchedFiles = new ConcurrentHashMap<>();
    private final Map<Path, WatchKey> registeredDirs = new ConcurrentHashMap<>();
    private WatchService watchService;
    private volatile boolean started = false;

    private ConfigFileWatcher() {
    }

    public static ConfigFileWatcher getInstance() {
        return INSTANCE;
    }

    private synchronized void ensureStarted() throws IOException {
        if (this.started) {
            return;
        }
        this.watchService = FileSystems.getDefault().newWatchService();
        this.started = true;
        Thread worker = new Thread(this::watchLoop, "EnigmaticLegacy-ConfigWatcher");
        worker.setDaemon(true);
        worker.start();
    }

    public void addWatch(File file, Runnable onChange) throws IOException {
        if (file == null || onChange == null) {
            return;
        }
        Path absPath = file.toPath().toAbsolutePath().normalize();
        Path parent = absPath.getParent();
        if (parent == null) {
            return;
        }
        ensureStarted();
        this.watchedFiles.put(absPath, onChange);
        if (!this.registeredDirs.containsKey(parent)) {
            WatchKey key = parent.register(this.watchService, StandardWatchEventKinds.ENTRY_MODIFY, StandardWatchEventKinds.ENTRY_CREATE);
            this.registeredDirs.put(parent, key);
        }
    }

    public void removeWatch(File file) {
        if (file == null) {
            return;
        }
        Path absPath = file.toPath().toAbsolutePath().normalize();
        this.watchedFiles.remove(absPath);
    }

    private void watchLoop() {
        while (this.started) {
            WatchKey key;
            try {
                key = this.watchService.take();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                break;
            }
            Path dir = (Path) key.watchable();
            for (WatchEvent<?> event : key.pollEvents()) {
                if (event.kind() == StandardWatchEventKinds.OVERFLOW) {
                    continue;
                }
                Path changed = dir.resolve((Path) event.context()).toAbsolutePath().normalize();
                Runnable callback = this.watchedFiles.get(changed);
                if (callback != null) {
                    try {
                        callback.run();
                    } catch (Throwable t) {
                        EnigmaticLegacy.INTERNAL_LOGGER.warn("Error reloading config file {}", changed, t);
                    }
                }
            }
            if (!key.reset()) {
                this.registeredDirs.remove(dir);
            }
        }
    }
}
