package com.tudysmp.tudysettings.listener;

import com.tudysmp.tudysettings.TudySettingsBootstrap;
import com.tudysmp.tudysettings.TudySettingsPlugin;
import com.tudysmp.tudysettings.dialog.DialogService;
import com.tudysmp.tudysettings.storage.PlayerSettingsManager;
import io.papermc.paper.connection.PlayerGameConnection;
import io.papermc.paper.event.player.PlayerCustomClickEvent;
import net.kyori.adventure.key.Key;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

@SuppressWarnings("UnstableApiUsage")
public final class DialogClickListener implements Listener {

    private final TudySettingsPlugin plugin;
    private final DialogService dialogService;
    private final PlayerSettingsManager settingsManager;

    public DialogClickListener(
            TudySettingsPlugin plugin,
            DialogService dialogService,
            PlayerSettingsManager settingsManager
    ) {
        this.plugin = plugin;
        this.dialogService = dialogService;
        this.settingsManager = settingsManager;
    }

    @EventHandler
    public void onCustomClick(PlayerCustomClickEvent event) {
        Key id = event.getIdentifier();
        if (!TudySettingsBootstrap.NAMESPACE.equals(id.namespace())) {
            return;
        }
        if (!(event.getCommonConnection() instanceof PlayerGameConnection connection)) {
            return;
        }

        Player player = connection.getPlayer();
        player.getScheduler().run(plugin, task -> handleClick(player, id), null);
    }

    private void handleClick(Player player, Key id) {
        if (id.equals(TudySettingsBootstrap.CLICK_CLOSE)) {
            player.closeDialog();
        } else if (id.equals(TudySettingsBootstrap.CLICK_MAIN)) {
            dialogService.openMainMenu(player);
        } else if (id.equals(TudySettingsBootstrap.CLICK_HOMES)) {
            runCommandClosingDialog(player, "main-menu.homes.command", "homes");
        } else if (id.equals(TudySettingsBootstrap.CLICK_FRIENDS)) {
            runCommandClosingDialog(player, "main-menu.friends.command", "friends");
        } else if (id.equals(TudySettingsBootstrap.CLICK_TELEPORT)) {
            dialogService.openRtpConfirmDialog(player);
        } else if (id.equals(DialogService.CONFIRM_RTP)) {
            runCommandClosingDialog(player, "main-menu.teleport.command", "rtp");
        } else if (id.equals(TudySettingsBootstrap.CLICK_STATS)) {
            // Do NOT closeDialog() before /stats so Paper transitions smoothly directly into the TudyStatistic dialog with zero flicker
            String rawCmd = plugin.getConfig().getString("main-menu.stats.command", "stats");
            String cmd = rawCmd.startsWith("/") ? rawCmd.substring(1) : rawCmd;
            player.performCommand(cmd);
        } else if (id.equals(TudySettingsBootstrap.CLICK_LEADERBOARD)) {
            runCommandClosingDialog(player, "main-menu.leaderboard.command", "leaderboard");
        } else if (id.equals(TudySettingsBootstrap.CLICK_SHARD_SHOP)) {
            runCommandClosingDialog(player, "main-menu.shard-shop.command", "shardshop");
        } else if (id.equals(TudySettingsBootstrap.CLICK_SETTINGS)) {
            dialogService.openSettingsHub(player);

        // 7 Settings Categories
        } else if (id.equals(DialogService.CAT_CHAT)) {
            dialogService.openChatSettings(player);
        } else if (id.equals(DialogService.CAT_NOTIFICATIONS)) {
            dialogService.openNotificationSettings(player);
        } else if (id.equals(DialogService.CAT_TELEPORTS)) {
            dialogService.openTeleportSettings(player);
        } else if (id.equals(DialogService.CAT_ECONOMY)) {
            dialogService.openEconomySettings(player);
        } else if (id.equals(DialogService.CAT_GAMEPLAY)) {
            dialogService.openGameplaySettings(player);
        } else if (id.equals(DialogService.CAT_VISUALS)) {
            dialogService.openVisualSettings(player);
        } else if (id.equals(DialogService.CAT_SCOREBOARD)) {
            dialogService.openScoreboardSettings(player);

        // Functional Toggles
        } else if (id.equals(DialogService.TOGGLE_CHAT)) {
            boolean on = settingsManager.toggleChat(player.getUniqueId());
            sendConfigMsg(player, on ? "messages.chat-enabled" : "messages.chat-disabled");
            dialogService.openChatSettings(player);
        } else if (id.equals(DialogService.TOGGLE_MENTIONS)) {
            boolean on = dialogService.callBool("TudyChat", "toggleMentions", player.getUniqueId(), true);
            sendConfigMsg(player, on ? "messages.mentions-enabled" : "messages.mentions-disabled");
            dialogService.openChatSettings(player);
        } else if (id.equals(DialogService.TOGGLE_FRIENDS)) {
            boolean on = dialogService.callBool("TudyFriends", "toggleAcceptingRequests", player.getUniqueId(), true);
            sendConfigMsg(player, on ? "messages.friend-requests-enabled" : "messages.friend-requests-disabled");
            dialogService.openNotificationSettings(player);
        } else if (id.equals(DialogService.TOGGLE_FRIEND_JOIN_QUIT)) {
            boolean on = dialogService.callBool("TudyFriends", "toggleJoinQuitNotify", player.getUniqueId(), true);
            sendConfigMsg(player, on ? "messages.friend-join-quit-enabled" : "messages.friend-join-quit-disabled");
            dialogService.openNotificationSettings(player);
        } else if (id.equals(DialogService.TOGGLE_AUCTION_ALERTS)) {
            boolean on = settingsManager.toggleAuctionAlerts(player.getUniqueId());
            sendConfigMsg(player, on ? "messages.auction-alerts-enabled" : "messages.auction-alerts-disabled");
            dialogService.openNotificationSettings(player);
        } else if (id.equals(DialogService.TOGGLE_ORDER_ALERTS)) {
            boolean on = settingsManager.toggleOrderAlerts(player.getUniqueId());
            sendConfigMsg(player, on ? "messages.order-alerts-enabled" : "messages.order-alerts-disabled");
            dialogService.openNotificationSettings(player);
        } else if (id.equals(DialogService.TOGGLE_BOUNTY_ALERTS)) {
            boolean on = settingsManager.toggleBountyAlerts(player.getUniqueId());
            sendConfigMsg(player, on ? "messages.bounty-alerts-enabled" : "messages.bounty-alerts-disabled");
            dialogService.openNotificationSettings(player);
        } else if (id.equals(DialogService.TOGGLE_SHARD_ALERTS)) {
            boolean on = settingsManager.toggleShardAlerts(player.getUniqueId());
            sendConfigMsg(player, on ? "messages.shard-alerts-enabled" : "messages.shard-alerts-disabled");
            dialogService.openNotificationSettings(player);
        } else if (id.equals(DialogService.TOGGLE_TPA)) {
            String mode = dialogService.callString("TudyTpa", "cycleTpaMode", player.getUniqueId(), "ALL");
            String msgKey = switch (mode) {
                case "FRIENDS" -> "messages.tpa-friends";
                case "OFF" -> "messages.tpa-disabled";
                default -> "messages.tpa-enabled";
            };
            sendConfigMsg(player, msgKey);
            dialogService.openTeleportSettings(player);
        } else if (id.equals(DialogService.TOGGLE_TPA_AUTO)) {
            boolean on = dialogService.callBool("TudyTpa", "toggleAutoAccept", player.getUniqueId(), false);
            sendConfigMsg(player, on ? "messages.tpauto-enabled" : "messages.tpauto-disabled");
            dialogService.openTeleportSettings(player);
        } else if (id.equals(DialogService.TOGGLE_TPA_MENU)) {
            boolean on = dialogService.callBool("TudyTpa", "toggleTpaMenu", player.getUniqueId(), true);
            sendConfigMsg(player, on ? "messages.tpa-menu-enabled" : "messages.tpa-menu-disabled");
            dialogService.openTeleportSettings(player);
        } else if (id.equals(DialogService.TOGGLE_ALLOW_PAYMENTS)) {
            var mode = settingsManager.cycleAllowPaymentsMode(player.getUniqueId());
            String msgKey = switch (mode) {
                case FRIENDS -> "messages.pay-friends";
                case OFF -> "messages.pay-disabled";
                default -> "messages.pay-enabled";
            };
            sendConfigMsg(player, msgKey);
            dialogService.openEconomySettings(player);
        } else if (id.equals(DialogService.TOGGLE_AUCTION_QUICK_BUY)) {
            boolean on = settingsManager.toggleAuctionQuickBuy(player.getUniqueId());
            sendConfigMsg(player, on ? "messages.auction-quick-buy-enabled" : "messages.auction-quick-buy-disabled");
            dialogService.openEconomySettings(player);
        } else if (id.equals(DialogService.TOGGLE_AUCTION_QUICK_SELL)) {
            boolean on = settingsManager.toggleAuctionQuickSell(player.getUniqueId());
            sendConfigMsg(player, on ? "messages.auction-quick-sell-enabled" : "messages.auction-quick-sell-disabled");
            dialogService.openEconomySettings(player);
        } else if (id.equals(DialogService.TOGGLE_WORTH)) {
            boolean on = dialogService.callBool("TudyWorth", "toggleWorthDisplay", player.getUniqueId(), true);
            sendConfigMsg(player, on ? "messages.worth-enabled" : "messages.worth-disabled");
            dialogService.openEconomySettings(player);
        } else if (id.equals(DialogService.TOGGLE_MOB_SPAWN)) {
            boolean on = settingsManager.toggleMobSpawning(player.getUniqueId());
            sendConfigMsg(player, on ? "messages.mob-spawning-enabled" : "messages.mob-spawning-disabled");
            dialogService.openGameplaySettings(player);
        } else if (id.equals(DialogService.TOGGLE_PHANTOM_SPAWN)) {
            boolean on = settingsManager.togglePhantomSpawning(player.getUniqueId());
            sendConfigMsg(player, on ? "messages.phantom-spawning-enabled" : "messages.phantom-spawning-disabled");
            dialogService.openGameplaySettings(player);
        } else if (id.equals(DialogService.TOGGLE_NV)) {
            boolean on = dialogService.callBool("TudyNV", "toggleNightVision", player.getUniqueId(), false);
            sendConfigMsg(player, on ? "messages.nv-enabled" : "messages.nv-disabled");
            dialogService.openGameplaySettings(player);
        } else if (id.equals(DialogService.TOGGLE_MONEY_NAMETAGS)) {
            boolean on = settingsManager.toggleMoneyNametags(player.getUniqueId());
            sendConfigMsg(player, on ? "messages.money-nametags-enabled" : "messages.money-nametags-disabled");
            dialogService.openVisualSettings(player);
        } else if (id.equals(DialogService.TOGGLE_SCOREBOARD)) {
            settingsManager.toggleScoreboard(player.getUniqueId());
            player.performCommand("sb");
            sendConfigMsg(player, "messages.scoreboard-toggled");
            dialogService.openScoreboardSettings(player);

        // Visual-only placeholders
        } else if (id.equals(DialogService.VISUAL_ONLY_CHAT)) {
            sendSoon(player);
            dialogService.openChatSettings(player);
        } else if (id.equals(DialogService.VISUAL_ONLY_NOTIF)) {
            sendSoon(player);
            dialogService.openNotificationSettings(player);
        } else if (id.equals(DialogService.VISUAL_ONLY_ECON)) {
            sendSoon(player);
            dialogService.openEconomySettings(player);
        } else if (id.equals(DialogService.VISUAL_ONLY_GAME)) {
            sendSoon(player);
            dialogService.openGameplaySettings(player);
        } else if (id.equals(DialogService.VISUAL_ONLY_VIS)) {
            sendSoon(player);
            dialogService.openVisualSettings(player);
        } else if (id.equals(DialogService.VISUAL_ONLY_SB)) {
            sendSoon(player);
            dialogService.openScoreboardSettings(player);
        }
    }

    private void runCommandClosingDialog(Player player, String configPath, String defaultCmd) {
        String rawCmd = plugin.getConfig().getString(configPath, defaultCmd);
        if (rawCmd != null && !rawCmd.isBlank()) {
            player.closeDialog();
            String cmd = rawCmd.startsWith("/") ? rawCmd.substring(1) : rawCmd;
            player.performCommand(cmd);
        }
    }

    private void sendConfigMsg(Player player, String path) {
        String raw = plugin.getConfig().getString(path, "");
        if (raw != null && !raw.isBlank()) {
            player.sendActionBar(dialogService.parse(raw));
        }
    }

    private void sendSoon(Player player) {
        String raw = plugin.getConfig().getString("messages.coming-soon", "<gray>Bu ayar yakında aktif edilecek.</gray>");
        player.sendActionBar(dialogService.parse(raw));
    }
}
