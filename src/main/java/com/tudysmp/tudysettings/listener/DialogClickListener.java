package com.tudysmp.tudysettings.listener;

import com.tudysmp.tudysettings.TudySettingsBootstrap;
import com.tudysmp.tudysettings.TudySettingsPlugin;
import com.tudysmp.tudysettings.dialog.DialogService;
import com.tudysmp.tudysettings.service.MessageService;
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
    private final MessageService messageService;

    public DialogClickListener(
            TudySettingsPlugin plugin,
            DialogService dialogService,
            PlayerSettingsManager settingsManager,
            MessageService messageService
    ) {
        this.plugin = plugin;
        this.dialogService = dialogService;
        this.settingsManager = settingsManager;
        this.messageService = messageService;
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
            if (isInCombat(player)) {
                player.closeDialog();
                messageService.send(player, "rtp-in-combat");
                return;
            }
            dialogService.openRtpConfirmDialog(player);
        } else if (id.equals(DialogService.CONFIRM_RTP)) {
            if (isInCombat(player)) {
                player.closeDialog();
                messageService.send(player, "rtp-in-combat");
                return;
            }
            runCommandClosingDialog(player, "main-menu.teleport.command", "rtp");
        } else if (id.equals(TudySettingsBootstrap.CLICK_STATS)) {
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

        // Chat Toggles
        } else if (id.equals(DialogService.TOGGLE_CHAT)) {
            boolean on = settingsManager.toggleChat(player.getUniqueId());
            messageService.send(player, on ? "chat-enabled" : "chat-disabled");
            dialogService.openChatSettings(player);
        } else if (id.equals(DialogService.TOGGLE_MENTIONS)) {
            boolean on = dialogService.callBool("TudyChat", "toggleMentions", player.getUniqueId(), true);
            messageService.send(player, on ? "mentions-enabled" : "mentions-disabled");
            dialogService.openChatSettings(player);
        } else if (id.equals(DialogService.TOGGLE_PRIVATE_MESSAGES)) {
            boolean on = settingsManager.togglePrivateMessages(player.getUniqueId());
            messageService.send(player, on ? "private-messages-enabled" : "private-messages-disabled");
            dialogService.openChatSettings(player);
        } else if (id.equals(DialogService.TOGGLE_CHAT_SOUNDS)) {
            boolean on = settingsManager.toggleChatSounds(player.getUniqueId());
            messageService.send(player, on ? "chat-sounds-enabled" : "chat-sounds-disabled");
            dialogService.openChatSettings(player);

        // Notification Toggles
        } else if (id.equals(DialogService.TOGGLE_FRIENDS)) {
            boolean on = dialogService.callBool("TudyFriends", "toggleAcceptingRequests", player.getUniqueId(), true);
            messageService.send(player, on ? "friend-requests-enabled" : "friend-requests-disabled");
            dialogService.openNotificationSettings(player);
        } else if (id.equals(DialogService.TOGGLE_FRIEND_JOIN_QUIT)) {
            boolean on = dialogService.callBool("TudyFriends", "toggleJoinQuitNotify", player.getUniqueId(), true);
            messageService.send(player, on ? "friend-join-quit-enabled" : "friend-join-quit-disabled");
            dialogService.openNotificationSettings(player);
        } else if (id.equals(DialogService.TOGGLE_AUCTION_ALERTS)) {
            boolean on = settingsManager.toggleAuctionAlerts(player.getUniqueId());
            messageService.send(player, on ? "auction-alerts-enabled" : "auction-alerts-disabled");
            dialogService.openNotificationSettings(player);
        } else if (id.equals(DialogService.TOGGLE_ORDER_ALERTS)) {
            boolean on = settingsManager.toggleOrderAlerts(player.getUniqueId());
            messageService.send(player, on ? "order-alerts-enabled" : "order-alerts-disabled");
            dialogService.openNotificationSettings(player);
        } else if (id.equals(DialogService.TOGGLE_BOUNTY_ALERTS)) {
            boolean on = settingsManager.toggleBountyAlerts(player.getUniqueId());
            messageService.send(player, on ? "bounty-alerts-enabled" : "bounty-alerts-disabled");
            dialogService.openNotificationSettings(player);
        } else if (id.equals(DialogService.TOGGLE_SHARD_ALERTS)) {
            boolean on = settingsManager.toggleShardAlerts(player.getUniqueId());
            messageService.send(player, on ? "shard-alerts-enabled" : "shard-alerts-disabled");
            dialogService.openNotificationSettings(player);
        } else if (id.equals(DialogService.TOGGLE_PAY_ALERTS)) {
            boolean on = settingsManager.togglePayAlerts(player.getUniqueId());
            messageService.send(player, on ? "pay-alerts-enabled" : "pay-alerts-disabled");
            dialogService.openNotificationSettings(player);
        } else if (id.equals(DialogService.TOGGLE_SERVER_SOUNDS)) {
            boolean on = settingsManager.toggleServerSounds(player.getUniqueId());
            messageService.send(player, on ? "server-sounds-enabled" : "server-sounds-disabled");
            dialogService.openNotificationSettings(player);

        // Teleport Toggles
        } else if (id.equals(DialogService.TOGGLE_TPA)) {
            String mode = dialogService.callString("TudyTpa", "cycleTpaMode", player.getUniqueId(), "ALL");
            String msgKey = switch (mode) {
                case "FRIENDS" -> "tpa-friends";
                case "OFF" -> "tpa-disabled";
                default -> "tpa-enabled";
            };
            messageService.send(player, msgKey);
            dialogService.openTeleportSettings(player);
        } else if (id.equals(DialogService.TOGGLE_TPA_AUTO)) {
            boolean on = dialogService.callBool("TudyTpa", "toggleAutoAccept", player.getUniqueId(), false);
            messageService.send(player, on ? "tpauto-enabled" : "tpauto-disabled");
            dialogService.openTeleportSettings(player);
        } else if (id.equals(DialogService.TOGGLE_TPA_MENU)) {
            boolean on = dialogService.callBool("TudyTpa", "toggleTpaMenu", player.getUniqueId(), true);
            messageService.send(player, on ? "tpa-menu-enabled" : "tpa-menu-disabled");
            dialogService.openTeleportSettings(player);

        // Economy Toggles
        } else if (id.equals(DialogService.TOGGLE_ALLOW_PAYMENTS)) {
            var mode = settingsManager.cycleAllowPaymentsMode(player.getUniqueId());
            String msgKey = switch (mode) {
                case FRIENDS -> "pay-friends";
                case OFF -> "pay-disabled";
                default -> "pay-enabled";
            };
            messageService.send(player, msgKey);
            dialogService.openEconomySettings(player);
        } else if (id.equals(DialogService.TOGGLE_AUCTION_QUICK_BUY)) {
            boolean on = settingsManager.toggleAuctionQuickBuy(player.getUniqueId());
            messageService.send(player, on ? "auction-quick-buy-enabled" : "auction-quick-buy-disabled");
            dialogService.openEconomySettings(player);
        } else if (id.equals(DialogService.TOGGLE_AUCTION_QUICK_SELL)) {
            boolean on = settingsManager.toggleAuctionQuickSell(player.getUniqueId());
            messageService.send(player, on ? "auction-quick-sell-enabled" : "auction-quick-sell-disabled");
            dialogService.openEconomySettings(player);
        } else if (id.equals(DialogService.TOGGLE_WORTH)) {
            boolean on = dialogService.callBool("TudyWorth", "toggleWorthDisplay", player.getUniqueId(), true);
            messageService.send(player, on ? "worth-enabled" : "worth-disabled");
            dialogService.openEconomySettings(player);

        // Gameplay Toggles
        } else if (id.equals(DialogService.TOGGLE_MOB_SPAWN)) {
            boolean on = settingsManager.toggleMobSpawning(player.getUniqueId());
            messageService.send(player, on ? "mob-spawning-enabled" : "mob-spawning-disabled");
            dialogService.openGameplaySettings(player);
        } else if (id.equals(DialogService.TOGGLE_PHANTOM_SPAWN)) {
            boolean on = settingsManager.togglePhantomSpawning(player.getUniqueId());
            messageService.send(player, on ? "phantom-spawning-enabled" : "phantom-spawning-disabled");
            dialogService.openGameplaySettings(player);
        } else if (id.equals(DialogService.TOGGLE_NV)) {
            boolean on = dialogService.callBool("TudyNV", "toggleNightVision", player.getUniqueId(), false);
            messageService.send(player, on ? "nv-enabled" : "nv-disabled");
            dialogService.openGameplaySettings(player);
        } else if (id.equals(DialogService.TOGGLE_DESTROY_PEARL)) {
            boolean on = settingsManager.toggleDestroyPearlOnDeath(player.getUniqueId());
            messageService.send(player, on ? "destroy-pearl-enabled" : "destroy-pearl-disabled");
            dialogService.openGameplaySettings(player);
        } else if (id.equals(DialogService.TOGGLE_FAST_CRYSTAL)) {
            boolean on = dialogService.callBool("TudyFastCrystal", "toggleFastCrystal", player.getUniqueId(), true);
            messageService.send(player, on ? "fast-crystal-enabled" : "fast-crystal-disabled");
            dialogService.openGameplaySettings(player);

        // Visual Toggles
        } else if (id.equals(DialogService.TOGGLE_MONEY_NAMETAGS)) {
            boolean on = settingsManager.toggleMoneyNametags(player.getUniqueId());
            messageService.send(player, on ? "money-nametags-enabled" : "money-nametags-disabled");
            dialogService.openVisualSettings(player);
        } else if (id.equals(DialogService.TOGGLE_SHOW_RANKS)) {
            boolean on = settingsManager.toggleShowRanks(player.getUniqueId());
            plugin.refreshRanksFor(player, on);
            messageService.send(player, on ? "show-ranks-enabled" : "show-ranks-disabled");
            dialogService.openVisualSettings(player);
        } else if (id.equals(DialogService.TOGGLE_HIDE_COORDS)) {
            boolean on = settingsManager.toggleHideCoords(player.getUniqueId());
            plugin.applyReducedDebugInfo(player, on);
            messageService.send(player, on ? "hide-coords-enabled" : "hide-coords-disabled");
            dialogService.openVisualSettings(player);
        } else if (id.equals(DialogService.TOGGLE_TOTEM_PARTICLES)) {
            boolean on = settingsManager.toggleTotemParticles(player.getUniqueId());
            messageService.send(player, on ? "totem-particles-enabled" : "totem-particles-disabled");
            dialogService.openVisualSettings(player);
        } else if (id.equals(DialogService.TOGGLE_EXPLOSION_PARTICLES)) {
            boolean on = settingsManager.toggleExplosionParticles(player.getUniqueId());
            messageService.send(player, on ? "explosion-particles-enabled" : "explosion-particles-disabled");
            dialogService.openVisualSettings(player);
        } else if (id.equals(DialogService.TOGGLE_EXPLOSION_SOUNDS)) {
            boolean on = settingsManager.toggleExplosionSounds(player.getUniqueId());
            messageService.send(player, on ? "explosion-sounds-enabled" : "explosion-sounds-disabled");
            dialogService.openVisualSettings(player);
        } else if (id.equals(DialogService.TOGGLE_COMBAT_TIMER)) {
            boolean on = settingsManager.toggleCombatTimer(player.getUniqueId());
            messageService.send(player, on ? "combat-timer-enabled" : "combat-timer-disabled");
            dialogService.openVisualSettings(player);

        // Scoreboard Toggles
        } else if (id.equals(DialogService.TOGGLE_SCOREBOARD)) {
            settingsManager.toggleScoreboard(player.getUniqueId());
            player.performCommand("sb");
            messageService.send(player, "scoreboard-toggled");
            dialogService.openScoreboardSettings(player);
        } else if (id.equals(DialogService.TOGGLE_SB_MONEY)) {
            boolean on = settingsManager.toggleSbMoney(player.getUniqueId());
            messageService.send(player, on ? "sb-line-enabled" : "sb-line-disabled");
            dialogService.openScoreboardSettings(player);
        } else if (id.equals(DialogService.TOGGLE_SB_SHARD)) {
            boolean on = settingsManager.toggleSbShard(player.getUniqueId());
            messageService.send(player, on ? "sb-line-enabled" : "sb-line-disabled");
            dialogService.openScoreboardSettings(player);
        } else if (id.equals(DialogService.TOGGLE_SB_KILLS)) {
            boolean on = settingsManager.toggleSbKills(player.getUniqueId());
            messageService.send(player, on ? "sb-line-enabled" : "sb-line-disabled");
            dialogService.openScoreboardSettings(player);
        } else if (id.equals(DialogService.TOGGLE_SB_DEATHS)) {
            boolean on = settingsManager.toggleSbDeaths(player.getUniqueId());
            messageService.send(player, on ? "sb-line-enabled" : "sb-line-disabled");
            dialogService.openScoreboardSettings(player);
        } else if (id.equals(DialogService.TOGGLE_SB_PLAYTIME)) {
            boolean on = settingsManager.toggleSbPlaytime(player.getUniqueId());
            messageService.send(player, on ? "sb-line-enabled" : "sb-line-disabled");
            dialogService.openScoreboardSettings(player);
        }
    }

    private boolean isInCombat(Player player) {
        if (player.hasPermission("tudycombatlog.bypass")) return false;
        return dialogService.callBool("TudyCombatLog", "isInCombat", player.getUniqueId(), false);
    }

    private void runCommandClosingDialog(Player player, String configPath, String defaultCmd) {
        String rawCmd = plugin.getConfig().getString(configPath, defaultCmd);
        if (rawCmd != null && !rawCmd.isBlank()) {
            player.closeDialog();
            String cmd = rawCmd.startsWith("/") ? rawCmd.substring(1) : rawCmd;
            player.performCommand(cmd);
        }
    }
}
