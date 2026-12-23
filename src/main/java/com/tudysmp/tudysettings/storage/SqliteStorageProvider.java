package com.tudysmp.tudysettings.storage;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public final class SqliteStorageProvider implements StorageProvider {

    private final SqliteDatabase database;

    public SqliteStorageProvider(SqliteDatabase database) {
        this.database = database;
    }

    @Override
    public CompletableFuture<Void> init() {
        return database.run(conn -> {
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("""
                        CREATE TABLE IF NOT EXISTS tudysettings_players (
                            player_uuid        TEXT PRIMARY KEY,
                            chat_enabled       INTEGER NOT NULL DEFAULT 1,
                            tpa_enabled        INTEGER NOT NULL DEFAULT 1,
                            mob_spawning       INTEGER NOT NULL DEFAULT 1,
                            phantom_spawning   INTEGER NOT NULL DEFAULT 1,
                            scoreboard_enabled INTEGER NOT NULL DEFAULT 1,
                            auction_quick_buy  INTEGER NOT NULL DEFAULT 0,
                            auction_quick_sell INTEGER NOT NULL DEFAULT 0,
                            auction_alerts     INTEGER NOT NULL DEFAULT 1,
                            order_alerts       INTEGER NOT NULL DEFAULT 1,
                            bounty_alerts      INTEGER NOT NULL DEFAULT 1,
                            allow_payments     TEXT NOT NULL DEFAULT 'ALL',
                            money_nametags     INTEGER NOT NULL DEFAULT 1,
                            shard_alerts       INTEGER NOT NULL DEFAULT 0
                        )""");
                addColumnIfMissing(st, "phantom_spawning", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "scoreboard_enabled", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "auction_quick_buy", "INTEGER NOT NULL DEFAULT 0");
                addColumnIfMissing(st, "auction_quick_sell", "INTEGER NOT NULL DEFAULT 0");
                addColumnIfMissing(st, "auction_alerts", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "order_alerts", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "bounty_alerts", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "allow_payments", "TEXT NOT NULL DEFAULT 'ALL'");
                addColumnIfMissing(st, "money_nametags", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "shard_alerts", "INTEGER NOT NULL DEFAULT 0");
            }
        });
    }

    private void addColumnIfMissing(Statement st, String column, String def) {
        try {
            st.executeUpdate("ALTER TABLE tudysettings_players ADD COLUMN " + column + " " + def);
        } catch (SQLException ignored) {
        }
    }

    @Override
    public CompletableFuture<Map<UUID, PlayerSettingsManager.PlayerSettings>> loadAll() {
        return database.supply(conn -> {
            Map<UUID, PlayerSettingsManager.PlayerSettings> result = new HashMap<>();
            String sql = """
                    SELECT player_uuid, chat_enabled, tpa_enabled, mob_spawning, phantom_spawning, scoreboard_enabled,
                           auction_quick_buy, auction_quick_sell, auction_alerts, order_alerts, bounty_alerts, allow_payments, money_nametags, shard_alerts
                    FROM tudysettings_players""";
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    try {
                        UUID uuid = UUID.fromString(rs.getString("player_uuid"));
                        result.put(uuid, new PlayerSettingsManager.PlayerSettings(
                                rs.getInt("chat_enabled") != 0,
                                rs.getInt("tpa_enabled") != 0,
                                rs.getInt("mob_spawning") != 0,
                                rs.getInt("phantom_spawning") != 0,
                                rs.getInt("scoreboard_enabled") != 0,
                                rs.getInt("auction_quick_buy") != 0,
                                rs.getInt("auction_quick_sell") != 0,
                                rs.getInt("auction_alerts") != 0,
                                rs.getInt("order_alerts") != 0,
                                rs.getInt("bounty_alerts") != 0,
                                PlayerSettingsManager.AccessMode.parse(rs.getString("allow_payments")),
                                rs.getInt("money_nametags") != 0,
                                rs.getInt("shard_alerts") != 0
                        ));
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
            return result;
        });
    }

    @Override
    public CompletableFuture<Void> savePlayer(UUID uuid, PlayerSettingsManager.PlayerSettings s) {
        return database.run(conn -> {
            String sql = """
                    INSERT INTO tudysettings_players (
                        player_uuid, chat_enabled, tpa_enabled, mob_spawning, phantom_spawning, scoreboard_enabled,
                        auction_quick_buy, auction_quick_sell, auction_alerts, order_alerts, bounty_alerts, allow_payments, money_nametags, shard_alerts
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    ON CONFLICT(player_uuid) DO UPDATE SET
                        chat_enabled = excluded.chat_enabled,
                        tpa_enabled = excluded.tpa_enabled,
                        mob_spawning = excluded.mob_spawning,
                        phantom_spawning = excluded.phantom_spawning,
                        scoreboard_enabled = excluded.scoreboard_enabled,
                        auction_quick_buy = excluded.auction_quick_buy,
                        auction_quick_sell = excluded.auction_quick_sell,
                        auction_alerts = excluded.auction_alerts,
                        order_alerts = excluded.order_alerts,
                        bounty_alerts = excluded.bounty_alerts,
                        allow_payments = excluded.allow_payments,
                        money_nametags = excluded.money_nametags,
                        shard_alerts = excluded.shard_alerts""";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, uuid.toString());
                ps.setInt(2, s.chatEnabled() ? 1 : 0);
                ps.setInt(3, s.tpaEnabled() ? 1 : 0);
                ps.setInt(4, s.mobSpawningEnabled() ? 1 : 0);
                ps.setInt(5, s.phantomSpawningEnabled() ? 1 : 0);
                ps.setInt(6, s.scoreboardEnabled() ? 1 : 0);
                ps.setInt(7, s.auctionQuickBuy() ? 1 : 0);
                ps.setInt(8, s.auctionQuickSell() ? 1 : 0);
                ps.setInt(9, s.auctionAlerts() ? 1 : 0);
                ps.setInt(10, s.orderAlerts() ? 1 : 0);
                ps.setInt(11, s.bountyAlerts() ? 1 : 0);
                ps.setString(12, s.allowPayments().name());
                ps.setInt(13, s.moneyNametags() ? 1 : 0);
                ps.setInt(14, s.shardAlerts() ? 1 : 0);
                ps.executeUpdate();
            }
        });
    }

    @Override
    public void shutdown() {
        database.close();
    }
}
