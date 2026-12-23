package com.tudysmp.tudysettings.storage;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface StorageProvider {

    CompletableFuture<Void> init();

    CompletableFuture<Map<UUID, PlayerSettingsManager.PlayerSettings>> loadAll();

    CompletableFuture<Void> savePlayer(UUID uuid, PlayerSettingsManager.PlayerSettings settings);

    void shutdown();
}
