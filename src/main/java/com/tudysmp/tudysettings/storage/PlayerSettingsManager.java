package com.tudysmp.tudysettings.storage;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerSettingsManager {

    public enum AccessMode {
        ALL, FRIENDS, OFF;

        public AccessMode next() {
            return switch (this) {
                case ALL -> FRIENDS;
                case FRIENDS -> OFF;
                case OFF -> ALL;
            };
        }

        public static AccessMode parse(String raw) {
            if (raw != null && !raw.isBlank()) {
                try {
                    return AccessMode.valueOf(raw.trim().toUpperCase(Locale.ROOT));
                } catch (IllegalArgumentException ignored) {
                }
            }
            return ALL;
        }
    }

    public record PlayerSettings(
            boolean chatEnabled,
            boolean tpaEnabled,
            boolean mobSpawningEnabled,
            boolean phantomSpawningEnabled,
            boolean scoreboardEnabled,
            boolean auctionQuickBuy,
            boolean auctionQuickSell,
            boolean auctionAlerts,
            boolean orderAlerts,
            boolean bountyAlerts,
            AccessMode allowPayments,
            boolean moneyNametags,
            boolean shardAlerts
    ) {
        public static final PlayerSettings DEFAULT = new PlayerSettings(
                true, true, true, true, true,
                false, false, true, true, true,
                AccessMode.ALL, true, false
        );
    }

    private final StorageProvider provider;
    private final Map<UUID, PlayerSettings> cache = new ConcurrentHashMap<>();

    public PlayerSettingsManager(StorageProvider provider) {
        this.provider = provider;
    }

    public void loadAsync() {
        provider.init()
                .thenCompose(v -> provider.loadAll())
                .thenAccept(cache::putAll);
    }

    public PlayerSettings getSettings(UUID uuid) {
        return cache.getOrDefault(uuid, PlayerSettings.DEFAULT);
    }

    public boolean isChatEnabled(UUID uuid) { return getSettings(uuid).chatEnabled(); }
    public boolean isTpaEnabled(UUID uuid) { return getSettings(uuid).tpaEnabled(); }
    public boolean isMobSpawningEnabled(UUID uuid) { return getSettings(uuid).mobSpawningEnabled(); }
    public boolean isPhantomSpawningEnabled(UUID uuid) { return getSettings(uuid).phantomSpawningEnabled(); }
    public boolean isScoreboardEnabled(UUID uuid) { return getSettings(uuid).scoreboardEnabled(); }
    public boolean isAuctionQuickBuy(UUID uuid) { return getSettings(uuid).auctionQuickBuy(); }
    public boolean isAuctionQuickSell(UUID uuid) { return getSettings(uuid).auctionQuickSell(); }
    public boolean isAuctionAlertsEnabled(UUID uuid) { return getSettings(uuid).auctionAlerts(); }
    public boolean isOrderAlertsEnabled(UUID uuid) { return getSettings(uuid).orderAlerts(); }
    public boolean isBountyAlertsEnabled(UUID uuid) { return getSettings(uuid).bountyAlerts(); }
    public AccessMode getAllowPaymentsMode(UUID uuid) { return getSettings(uuid).allowPayments(); }
    public boolean isMoneyNametagsEnabled(UUID uuid) { return getSettings(uuid).moneyNametags(); }
    public boolean isShardAlertsEnabled(UUID uuid) { return getSettings(uuid).shardAlerts(); }

    private PlayerSettings update(UUID uuid, PlayerSettings next) {
        cache.put(uuid, next);
        provider.savePlayer(uuid, next);
        return next;
    }

    public boolean toggleChat(UUID uuid) {
        PlayerSettings c = getSettings(uuid);
        return update(uuid, new PlayerSettings(
                !c.chatEnabled(), c.tpaEnabled(), c.mobSpawningEnabled(), c.phantomSpawningEnabled(), c.scoreboardEnabled(),
                c.auctionQuickBuy(), c.auctionQuickSell(), c.auctionAlerts(), c.orderAlerts(), c.bountyAlerts(), c.allowPayments(), c.moneyNametags(), c.shardAlerts()
        )).chatEnabled();
    }

    public boolean toggleTpa(UUID uuid) {
        PlayerSettings c = getSettings(uuid);
        return update(uuid, new PlayerSettings(
                c.chatEnabled(), !c.tpaEnabled(), c.mobSpawningEnabled(), c.phantomSpawningEnabled(), c.scoreboardEnabled(),
                c.auctionQuickBuy(), c.auctionQuickSell(), c.auctionAlerts(), c.orderAlerts(), c.bountyAlerts(), c.allowPayments(), c.moneyNametags(), c.shardAlerts()
        )).tpaEnabled();
    }

    public boolean toggleMobSpawning(UUID uuid) {
        PlayerSettings c = getSettings(uuid);
        return update(uuid, new PlayerSettings(
                c.chatEnabled(), c.tpaEnabled(), !c.mobSpawningEnabled(), c.phantomSpawningEnabled(), c.scoreboardEnabled(),
                c.auctionQuickBuy(), c.auctionQuickSell(), c.auctionAlerts(), c.orderAlerts(), c.bountyAlerts(), c.allowPayments(), c.moneyNametags(), c.shardAlerts()
        )).mobSpawningEnabled();
    }

    public boolean togglePhantomSpawning(UUID uuid) {
        PlayerSettings c = getSettings(uuid);
        return update(uuid, new PlayerSettings(
                c.chatEnabled(), c.tpaEnabled(), c.mobSpawningEnabled(), !c.phantomSpawningEnabled(), c.scoreboardEnabled(),
                c.auctionQuickBuy(), c.auctionQuickSell(), c.auctionAlerts(), c.orderAlerts(), c.bountyAlerts(), c.allowPayments(), c.moneyNametags(), c.shardAlerts()
        )).phantomSpawningEnabled();
    }

    public boolean toggleScoreboard(UUID uuid) {
        PlayerSettings c = getSettings(uuid);
        return update(uuid, new PlayerSettings(
                c.chatEnabled(), c.tpaEnabled(), c.mobSpawningEnabled(), c.phantomSpawningEnabled(), !c.scoreboardEnabled(),
                c.auctionQuickBuy(), c.auctionQuickSell(), c.auctionAlerts(), c.orderAlerts(), c.bountyAlerts(), c.allowPayments(), c.moneyNametags(), c.shardAlerts()
        )).scoreboardEnabled();
    }

    public boolean toggleAuctionQuickBuy(UUID uuid) {
        PlayerSettings c = getSettings(uuid);
        return update(uuid, new PlayerSettings(
                c.chatEnabled(), c.tpaEnabled(), c.mobSpawningEnabled(), c.phantomSpawningEnabled(), c.scoreboardEnabled(),
                !c.auctionQuickBuy(), c.auctionQuickSell(), c.auctionAlerts(), c.orderAlerts(), c.bountyAlerts(), c.allowPayments(), c.moneyNametags(), c.shardAlerts()
        )).auctionQuickBuy();
    }

    public boolean toggleAuctionQuickSell(UUID uuid) {
        PlayerSettings c = getSettings(uuid);
        return update(uuid, new PlayerSettings(
                c.chatEnabled(), c.tpaEnabled(), c.mobSpawningEnabled(), c.phantomSpawningEnabled(), c.scoreboardEnabled(),
                c.auctionQuickBuy(), !c.auctionQuickSell(), c.auctionAlerts(), c.orderAlerts(), c.bountyAlerts(), c.allowPayments(), c.moneyNametags(), c.shardAlerts()
        )).auctionQuickSell();
    }

    public boolean toggleAuctionAlerts(UUID uuid) {
        PlayerSettings c = getSettings(uuid);
        return update(uuid, new PlayerSettings(
                c.chatEnabled(), c.tpaEnabled(), c.mobSpawningEnabled(), c.phantomSpawningEnabled(), c.scoreboardEnabled(),
                c.auctionQuickBuy(), c.auctionQuickSell(), !c.auctionAlerts(), c.orderAlerts(), c.bountyAlerts(), c.allowPayments(), c.moneyNametags(), c.shardAlerts()
        )).auctionAlerts();
    }

    public boolean toggleOrderAlerts(UUID uuid) {
        PlayerSettings c = getSettings(uuid);
        return update(uuid, new PlayerSettings(
                c.chatEnabled(), c.tpaEnabled(), c.mobSpawningEnabled(), c.phantomSpawningEnabled(), c.scoreboardEnabled(),
                c.auctionQuickBuy(), c.auctionQuickSell(), c.auctionAlerts(), !c.orderAlerts(), c.bountyAlerts(), c.allowPayments(), c.moneyNametags(), c.shardAlerts()
        )).orderAlerts();
    }

    public boolean toggleBountyAlerts(UUID uuid) {
        PlayerSettings c = getSettings(uuid);
        return update(uuid, new PlayerSettings(
                c.chatEnabled(), c.tpaEnabled(), c.mobSpawningEnabled(), c.phantomSpawningEnabled(), c.scoreboardEnabled(),
                c.auctionQuickBuy(), c.auctionQuickSell(), c.auctionAlerts(), c.orderAlerts(), !c.bountyAlerts(), c.allowPayments(), c.moneyNametags(), c.shardAlerts()
        )).bountyAlerts();
    }

    public AccessMode cycleAllowPaymentsMode(UUID uuid) {
        PlayerSettings c = getSettings(uuid);
        return update(uuid, new PlayerSettings(
                c.chatEnabled(), c.tpaEnabled(), c.mobSpawningEnabled(), c.phantomSpawningEnabled(), c.scoreboardEnabled(),
                c.auctionQuickBuy(), c.auctionQuickSell(), c.auctionAlerts(), c.orderAlerts(), c.bountyAlerts(), c.allowPayments().next(), c.moneyNametags(), c.shardAlerts()
        )).allowPayments();
    }

    public boolean toggleMoneyNametags(UUID uuid) {
        PlayerSettings c = getSettings(uuid);
        return update(uuid, new PlayerSettings(
                c.chatEnabled(), c.tpaEnabled(), c.mobSpawningEnabled(), c.phantomSpawningEnabled(), c.scoreboardEnabled(),
                c.auctionQuickBuy(), c.auctionQuickSell(), c.auctionAlerts(), c.orderAlerts(), c.bountyAlerts(), c.allowPayments(), !c.moneyNametags(), c.shardAlerts()
        )).moneyNametags();
    }

    public boolean toggleShardAlerts(UUID uuid) {
        PlayerSettings c = getSettings(uuid);
        return update(uuid, new PlayerSettings(
                c.chatEnabled(), c.tpaEnabled(), c.mobSpawningEnabled(), c.phantomSpawningEnabled(), c.scoreboardEnabled(),
                c.auctionQuickBuy(), c.auctionQuickSell(), c.auctionAlerts(), c.orderAlerts(), c.bountyAlerts(), c.allowPayments(), c.moneyNametags(), !c.shardAlerts()
        )).shardAlerts();
    }

    public void shutdown() {
        provider.shutdown();
    }
}
