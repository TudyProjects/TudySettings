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
                            player_uuid            TEXT PRIMARY KEY,
                            chat_enabled           INTEGER NOT NULL DEFAULT 1,
                            tpa_enabled            INTEGER NOT NULL DEFAULT 1,
                            mob_spawning           INTEGER NOT NULL DEFAULT 1,
                            phantom_spawning       INTEGER NOT NULL DEFAULT 1,
                            scoreboard_enabled     INTEGER NOT NULL DEFAULT 1,
                            auction_quick_buy      INTEGER NOT NULL DEFAULT 0,
                            auction_quick_sell     INTEGER NOT NULL DEFAULT 0,
                            auction_alerts         INTEGER NOT NULL DEFAULT 1,
                            order_alerts           INTEGER NOT NULL DEFAULT 1,
                            bounty_alerts          INTEGER NOT NULL DEFAULT 1,
                            allow_payments         TEXT NOT NULL DEFAULT 'ALL',
                            money_nametags         INTEGER NOT NULL DEFAULT 1,
                            shard_alerts           INTEGER NOT NULL DEFAULT 0,
                            private_messages       INTEGER NOT NULL DEFAULT 1,
                            chat_sounds            INTEGER NOT NULL DEFAULT 1,
                            pay_alerts             INTEGER NOT NULL DEFAULT 1,
                            server_sounds          INTEGER NOT NULL DEFAULT 1,
                            destroy_pearl_on_death INTEGER NOT NULL DEFAULT 0,
                            show_ranks             INTEGER NOT NULL DEFAULT 1,
                            hide_coords            INTEGER NOT NULL DEFAULT 0,
                            totem_particles        INTEGER NOT NULL DEFAULT 1,
                            explosion_particles    INTEGER NOT NULL DEFAULT 1,
                            explosion_sounds       INTEGER NOT NULL DEFAULT 1,
                            combat_timer           INTEGER NOT NULL DEFAULT 1,
                            sb_money               INTEGER NOT NULL DEFAULT 1,
                            sb_shard               INTEGER NOT NULL DEFAULT 1,
                            sb_kills               INTEGER NOT NULL DEFAULT 1,
                            sb_deaths              INTEGER NOT NULL DEFAULT 1,
                            sb_playtime            INTEGER NOT NULL DEFAULT 1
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
                addColumnIfMissing(st, "private_messages", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "chat_sounds", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "pay_alerts", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "server_sounds", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "destroy_pearl_on_death", "INTEGER NOT NULL DEFAULT 0");
                addColumnIfMissing(st, "show_ranks", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "hide_coords", "INTEGER NOT NULL DEFAULT 0");
                addColumnIfMissing(st, "totem_particles", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "explosion_particles", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "explosion_sounds", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "combat_timer", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "sb_money", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "sb_shard", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "sb_kills", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "sb_deaths", "INTEGER NOT NULL DEFAULT 1");
                addColumnIfMissing(st, "sb_playtime", "INTEGER NOT NULL DEFAULT 1");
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
                           auction_quick_buy, auction_quick_sell, auction_alerts, order_alerts, bounty_alerts, allow_payments,
                           money_nametags, shard_alerts, private_messages, chat_sounds, pay_alerts, server_sounds,
                           destroy_pearl_on_death, show_ranks, hide_coords, totem_particles, explosion_particles,
                           explosion_sounds, combat_timer, sb_money, sb_shard, sb_kills, sb_deaths, sb_playtime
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
                                rs.getInt("shard_alerts") != 0,
                                rs.getInt("private_messages") != 0,
                                rs.getInt("chat_sounds") != 0,
                                rs.getInt("pay_alerts") != 0,
                                rs.getInt("server_sounds") != 0,
                                rs.getInt("destroy_pearl_on_death") != 0,
                                rs.getInt("show_ranks") != 0,
                                rs.getInt("hide_coords") != 0,
                                rs.getInt("totem_particles") != 0,
                                rs.getInt("explosion_particles") != 0,
                                rs.getInt("explosion_sounds") != 0,
                                rs.getInt("combat_timer") != 0,
                                rs.getInt("sb_money") != 0,
                                rs.getInt("sb_shard") != 0,
                                rs.getInt("sb_kills") != 0,
                                rs.getInt("sb_deaths") != 0,
                                rs.getInt("sb_playtime") != 0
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
                        auction_quick_buy, auction_quick_sell, auction_alerts, order_alerts, bounty_alerts, allow_payments,
                        money_nametags, shard_alerts, private_messages, chat_sounds, pay_alerts, server_sounds,
                        destroy_pearl_on_death, show_ranks, hide_coords, totem_particles, explosion_particles,
                        explosion_sounds, combat_timer, sb_money, sb_shard, sb_kills, sb_deaths, sb_playtime
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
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
                        shard_alerts = excluded.shard_alerts,
                        private_messages = excluded.private_messages,
                        chat_sounds = excluded.chat_sounds,
                        pay_alerts = excluded.pay_alerts,
                        server_sounds = excluded.server_sounds,
                        destroy_pearl_on_death = excluded.destroy_pearl_on_death,
                        show_ranks = excluded.show_ranks,
                        hide_coords = excluded.hide_coords,
                        totem_particles = excluded.totem_particles,
                        explosion_particles = excluded.explosion_particles,
                        explosion_sounds = excluded.explosion_sounds,
                        combat_timer = excluded.combat_timer,
                        sb_money = excluded.sb_money,
                        sb_shard = excluded.sb_shard,
                        sb_kills = excluded.sb_kills,
                        sb_deaths = excluded.sb_deaths,
                        sb_playtime = excluded.sb_playtime""";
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
                ps.setInt(15, s.privateMessages() ? 1 : 0);
                ps.setInt(16, s.chatSounds() ? 1 : 0);
                ps.setInt(17, s.payAlerts() ? 1 : 0);
                ps.setInt(18, s.serverSounds() ? 1 : 0);
                ps.setInt(19, s.destroyPearlOnDeath() ? 1 : 0);
                ps.setInt(20, s.showRanks() ? 1 : 0);
                ps.setInt(21, s.hideCoords() ? 1 : 0);
                ps.setInt(22, s.totemParticles() ? 1 : 0);
                ps.setInt(23, s.explosionParticles() ? 1 : 0);
                ps.setInt(24, s.explosionSounds() ? 1 : 0);
                ps.setInt(25, s.combatTimer() ? 1 : 0);
                ps.setInt(26, s.sbMoney() ? 1 : 0);
                ps.setInt(27, s.sbShard() ? 1 : 0);
                ps.setInt(28, s.sbKills() ? 1 : 0);
                ps.setInt(29, s.sbDeaths() ? 1 : 0);
                ps.setInt(30, s.sbPlaytime() ? 1 : 0);
                ps.executeUpdate();
            }
        });
    }

    @Override
    public void shutdown() {
        database.close();
    }
}
