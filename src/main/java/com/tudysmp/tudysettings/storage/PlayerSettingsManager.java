package com.tudysmp.tudysettings.storage;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;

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
            boolean shardAlerts,
            boolean privateMessages,
            boolean chatSounds,
            boolean payAlerts,
            boolean serverSounds,
            boolean destroyPearlOnDeath,
            boolean showRanks,
            boolean hideCoords,
            boolean totemParticles,
            boolean explosionParticles,
            boolean explosionSounds,
            boolean combatTimer,
            boolean sbMoney,
            boolean sbShard,
            boolean sbKills,
            boolean sbDeaths,
            boolean sbPlaytime
    ) {
        public static final PlayerSettings DEFAULT = new PlayerSettings(
                true, true, true, true, true,
                false, false, true, true, true,
                AccessMode.ALL, true, false,
                true, true, true, true, false,
                true, false, true, true, true, true,
                true, true, true, true, true
        );

        public Builder toBuilder() {
            return new Builder(this);
        }

        public static final class Builder {
            public boolean chatEnabled;
            public boolean tpaEnabled;
            public boolean mobSpawningEnabled;
            public boolean phantomSpawningEnabled;
            public boolean scoreboardEnabled;
            public boolean auctionQuickBuy;
            public boolean auctionQuickSell;
            public boolean auctionAlerts;
            public boolean orderAlerts;
            public boolean bountyAlerts;
            public AccessMode allowPayments;
            public boolean moneyNametags;
            public boolean shardAlerts;
            public boolean privateMessages;
            public boolean chatSounds;
            public boolean payAlerts;
            public boolean serverSounds;
            public boolean destroyPearlOnDeath;
            public boolean showRanks;
            public boolean hideCoords;
            public boolean totemParticles;
            public boolean explosionParticles;
            public boolean explosionSounds;
            public boolean combatTimer;
            public boolean sbMoney;
            public boolean sbShard;
            public boolean sbKills;
            public boolean sbDeaths;
            public boolean sbPlaytime;

            private Builder(PlayerSettings s) {
                this.chatEnabled = s.chatEnabled;
                this.tpaEnabled = s.tpaEnabled;
                this.mobSpawningEnabled = s.mobSpawningEnabled;
                this.phantomSpawningEnabled = s.phantomSpawningEnabled;
                this.scoreboardEnabled = s.scoreboardEnabled;
                this.auctionQuickBuy = s.auctionQuickBuy;
                this.auctionQuickSell = s.auctionQuickSell;
                this.auctionAlerts = s.auctionAlerts;
                this.orderAlerts = s.orderAlerts;
                this.bountyAlerts = s.bountyAlerts;
                this.allowPayments = s.allowPayments;
                this.moneyNametags = s.moneyNametags;
                this.shardAlerts = s.shardAlerts;
                this.privateMessages = s.privateMessages;
                this.chatSounds = s.chatSounds;
                this.payAlerts = s.payAlerts;
                this.serverSounds = s.serverSounds;
                this.destroyPearlOnDeath = s.destroyPearlOnDeath;
                this.showRanks = s.showRanks;
                this.hideCoords = s.hideCoords;
                this.totemParticles = s.totemParticles;
                this.explosionParticles = s.explosionParticles;
                this.explosionSounds = s.explosionSounds;
                this.combatTimer = s.combatTimer;
                this.sbMoney = s.sbMoney;
                this.sbShard = s.sbShard;
                this.sbKills = s.sbKills;
                this.sbDeaths = s.sbDeaths;
                this.sbPlaytime = s.sbPlaytime;
            }

            public PlayerSettings build() {
                return new PlayerSettings(
                        chatEnabled, tpaEnabled, mobSpawningEnabled, phantomSpawningEnabled, scoreboardEnabled,
                        auctionQuickBuy, auctionQuickSell, auctionAlerts, orderAlerts, bountyAlerts,
                        allowPayments, moneyNametags, shardAlerts,
                        privateMessages, chatSounds, payAlerts, serverSounds, destroyPearlOnDeath,
                        showRanks, hideCoords, totemParticles, explosionParticles, explosionSounds, combatTimer,
                        sbMoney, sbShard, sbKills, sbDeaths, sbPlaytime
                );
            }
        }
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
    public boolean isPrivateMessagesEnabled(UUID uuid) { return getSettings(uuid).privateMessages(); }
    public boolean isChatSoundsEnabled(UUID uuid) { return getSettings(uuid).chatSounds(); }
    public boolean isPayAlertsEnabled(UUID uuid) { return getSettings(uuid).payAlerts(); }
    public boolean isServerSoundsEnabled(UUID uuid) { return getSettings(uuid).serverSounds(); }
    public boolean isDestroyPearlOnDeathEnabled(UUID uuid) { return getSettings(uuid).destroyPearlOnDeath(); }
    public boolean isShowRanksEnabled(UUID uuid) { return getSettings(uuid).showRanks(); }
    public boolean isHideCoordsEnabled(UUID uuid) { return getSettings(uuid).hideCoords(); }
    public boolean isTotemParticlesEnabled(UUID uuid) { return getSettings(uuid).totemParticles(); }
    public boolean isExplosionParticlesEnabled(UUID uuid) { return getSettings(uuid).explosionParticles(); }
    public boolean isExplosionSoundsEnabled(UUID uuid) { return getSettings(uuid).explosionSounds(); }
    public boolean isCombatTimerEnabled(UUID uuid) { return getSettings(uuid).combatTimer(); }
    public boolean isSbMoneyEnabled(UUID uuid) { return getSettings(uuid).sbMoney(); }
    public boolean isSbShardEnabled(UUID uuid) { return getSettings(uuid).sbShard(); }
    public boolean isSbKillsEnabled(UUID uuid) { return getSettings(uuid).sbKills(); }
    public boolean isSbDeathsEnabled(UUID uuid) { return getSettings(uuid).sbDeaths(); }
    public boolean isSbPlaytimeEnabled(UUID uuid) { return getSettings(uuid).sbPlaytime(); }

    private PlayerSettings mutate(UUID uuid, UnaryOperator<PlayerSettings.Builder> fn) {
        PlayerSettings next = fn.apply(getSettings(uuid).toBuilder()).build();
        cache.put(uuid, next);
        provider.savePlayer(uuid, next);
        return next;
    }

    public boolean toggleChat(UUID uuid) { return mutate(uuid, b -> { b.chatEnabled = !b.chatEnabled; return b; }).chatEnabled(); }
    public boolean toggleTpa(UUID uuid) { return mutate(uuid, b -> { b.tpaEnabled = !b.tpaEnabled; return b; }).tpaEnabled(); }
    public boolean toggleMobSpawning(UUID uuid) { return mutate(uuid, b -> { b.mobSpawningEnabled = !b.mobSpawningEnabled; return b; }).mobSpawningEnabled(); }
    public boolean togglePhantomSpawning(UUID uuid) { return mutate(uuid, b -> { b.phantomSpawningEnabled = !b.phantomSpawningEnabled; return b; }).phantomSpawningEnabled(); }
    public boolean toggleScoreboard(UUID uuid) { return mutate(uuid, b -> { b.scoreboardEnabled = !b.scoreboardEnabled; return b; }).scoreboardEnabled(); }
    public boolean toggleAuctionQuickBuy(UUID uuid) { return mutate(uuid, b -> { b.auctionQuickBuy = !b.auctionQuickBuy; return b; }).auctionQuickBuy(); }
    public boolean toggleAuctionQuickSell(UUID uuid) { return mutate(uuid, b -> { b.auctionQuickSell = !b.auctionQuickSell; return b; }).auctionQuickSell(); }
    public boolean toggleAuctionAlerts(UUID uuid) { return mutate(uuid, b -> { b.auctionAlerts = !b.auctionAlerts; return b; }).auctionAlerts(); }
    public boolean toggleOrderAlerts(UUID uuid) { return mutate(uuid, b -> { b.orderAlerts = !b.orderAlerts; return b; }).orderAlerts(); }
    public boolean toggleBountyAlerts(UUID uuid) { return mutate(uuid, b -> { b.bountyAlerts = !b.bountyAlerts; return b; }).bountyAlerts(); }
    public AccessMode cycleAllowPaymentsMode(UUID uuid) { return mutate(uuid, b -> { b.allowPayments = b.allowPayments.next(); return b; }).allowPayments(); }
    public boolean toggleMoneyNametags(UUID uuid) { return mutate(uuid, b -> { b.moneyNametags = !b.moneyNametags; return b; }).moneyNametags(); }
    public boolean toggleShardAlerts(UUID uuid) { return mutate(uuid, b -> { b.shardAlerts = !b.shardAlerts; return b; }).shardAlerts(); }
    public boolean togglePrivateMessages(UUID uuid) { return mutate(uuid, b -> { b.privateMessages = !b.privateMessages; return b; }).privateMessages(); }
    public boolean toggleChatSounds(UUID uuid) { return mutate(uuid, b -> { b.chatSounds = !b.chatSounds; return b; }).chatSounds(); }
    public boolean togglePayAlerts(UUID uuid) { return mutate(uuid, b -> { b.payAlerts = !b.payAlerts; return b; }).payAlerts(); }
    public boolean toggleServerSounds(UUID uuid) { return mutate(uuid, b -> { b.serverSounds = !b.serverSounds; return b; }).serverSounds(); }
    public boolean toggleDestroyPearlOnDeath(UUID uuid) { return mutate(uuid, b -> { b.destroyPearlOnDeath = !b.destroyPearlOnDeath; return b; }).destroyPearlOnDeath(); }
    public boolean toggleShowRanks(UUID uuid) { return mutate(uuid, b -> { b.showRanks = !b.showRanks; return b; }).showRanks(); }
    public boolean toggleHideCoords(UUID uuid) { return mutate(uuid, b -> { b.hideCoords = !b.hideCoords; return b; }).hideCoords(); }
    public boolean toggleTotemParticles(UUID uuid) { return mutate(uuid, b -> { b.totemParticles = !b.totemParticles; return b; }).totemParticles(); }
    public boolean toggleExplosionParticles(UUID uuid) { return mutate(uuid, b -> { b.explosionParticles = !b.explosionParticles; return b; }).explosionParticles(); }
    public boolean toggleExplosionSounds(UUID uuid) { return mutate(uuid, b -> { b.explosionSounds = !b.explosionSounds; return b; }).explosionSounds(); }
    public boolean toggleCombatTimer(UUID uuid) { return mutate(uuid, b -> { b.combatTimer = !b.combatTimer; return b; }).combatTimer(); }
    public boolean toggleSbMoney(UUID uuid) { return mutate(uuid, b -> { b.sbMoney = !b.sbMoney; return b; }).sbMoney(); }
    public boolean toggleSbShard(UUID uuid) { return mutate(uuid, b -> { b.sbShard = !b.sbShard; return b; }).sbShard(); }
    public boolean toggleSbKills(UUID uuid) { return mutate(uuid, b -> { b.sbKills = !b.sbKills; return b; }).sbKills(); }
    public boolean toggleSbDeaths(UUID uuid) { return mutate(uuid, b -> { b.sbDeaths = !b.sbDeaths; return b; }).sbDeaths(); }
    public boolean toggleSbPlaytime(UUID uuid) { return mutate(uuid, b -> { b.sbPlaytime = !b.sbPlaytime; return b; }).sbPlaytime(); }

    public void shutdown() {
        provider.shutdown();
    }
}
