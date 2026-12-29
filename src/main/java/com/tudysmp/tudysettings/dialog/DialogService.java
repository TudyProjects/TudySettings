package com.tudysmp.tudysettings.dialog;

import com.tudysmp.tudysettings.TudySettingsBootstrap;
import com.tudysmp.tudysettings.TudySettingsPlugin;
import com.tudysmp.tudysettings.service.MessageService;
import com.tudysmp.tudysettings.storage.PlayerSettingsManager;
import com.tudysmp.tudysettings.util.EconomyHook;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;

@SuppressWarnings("UnstableApiUsage")
public final class DialogService {

    // 7 Settings Categories
    public static final Key CAT_CHAT = Key.key(TudySettingsBootstrap.NAMESPACE, "cat_chat");
    public static final Key CAT_NOTIFICATIONS = Key.key(TudySettingsBootstrap.NAMESPACE, "cat_notifications");
    public static final Key CAT_TELEPORTS = Key.key(TudySettingsBootstrap.NAMESPACE, "cat_teleports");
    public static final Key CAT_ECONOMY = Key.key(TudySettingsBootstrap.NAMESPACE, "cat_economy");
    public static final Key CAT_GAMEPLAY = Key.key(TudySettingsBootstrap.NAMESPACE, "cat_gameplay");
    public static final Key CAT_VISUALS = Key.key(TudySettingsBootstrap.NAMESPACE, "cat_visuals");
    public static final Key CAT_SCOREBOARD = Key.key(TudySettingsBootstrap.NAMESPACE, "cat_scoreboard");

    // All Functional Toggles
    public static final Key TOGGLE_CHAT = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_chat");
    public static final Key TOGGLE_MENTIONS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_mentions");
    public static final Key TOGGLE_PRIVATE_MESSAGES = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_private_messages");
    public static final Key TOGGLE_CHAT_SOUNDS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_chat_sounds");

    public static final Key TOGGLE_FRIENDS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_friends");
    public static final Key TOGGLE_FRIEND_JOIN_QUIT = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_friend_join_quit");
    public static final Key TOGGLE_AUCTION_ALERTS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_auction_alerts");
    public static final Key TOGGLE_ORDER_ALERTS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_order_alerts");
    public static final Key TOGGLE_BOUNTY_ALERTS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_bounty_alerts");
    public static final Key TOGGLE_SHARD_ALERTS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_shard_alerts");
    public static final Key TOGGLE_PAY_ALERTS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_pay_alerts");
    public static final Key TOGGLE_SERVER_SOUNDS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_server_sounds");

    public static final Key CONFIRM_RTP = Key.key(TudySettingsBootstrap.NAMESPACE, "confirm_rtp");
    public static final Key TOGGLE_TPA = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_tpa");
    public static final Key TOGGLE_TPA_AUTO = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_tpa_auto");
    public static final Key TOGGLE_TPA_MENU = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_tpa_menu");

    public static final Key TOGGLE_ALLOW_PAYMENTS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_allow_payments");
    public static final Key TOGGLE_AUCTION_QUICK_BUY = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_auction_quick_buy");
    public static final Key TOGGLE_AUCTION_QUICK_SELL = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_auction_quick_sell");
    public static final Key TOGGLE_WORTH = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_worth");

    public static final Key TOGGLE_MOB_SPAWN = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_mob_spawn");
    public static final Key TOGGLE_PHANTOM_SPAWN = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_phantom_spawn");
    public static final Key TOGGLE_NV = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_nv");
    public static final Key TOGGLE_DESTROY_PEARL = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_destroy_pearl");
    public static final Key TOGGLE_FAST_CRYSTAL = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_fast_crystal");

    public static final Key TOGGLE_MONEY_NAMETAGS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_money_nametags");
    public static final Key TOGGLE_SHOW_RANKS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_show_ranks");
    public static final Key TOGGLE_HIDE_COORDS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_hide_coords");
    public static final Key TOGGLE_TOTEM_PARTICLES = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_totem_particles");
    public static final Key TOGGLE_EXPLOSION_PARTICLES = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_explosion_particles");
    public static final Key TOGGLE_EXPLOSION_SOUNDS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_explosion_sounds");
    public static final Key TOGGLE_COMBAT_TIMER = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_combat_timer");

    public static final Key TOGGLE_SCOREBOARD = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_scoreboard");
    public static final Key TOGGLE_SB_MONEY = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_sb_money");
    public static final Key TOGGLE_SB_SHARD = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_sb_shard");
    public static final Key TOGGLE_SB_KILLS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_sb_kills");
    public static final Key TOGGLE_SB_DEATHS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_sb_deaths");
    public static final Key TOGGLE_SB_PLAYTIME = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_sb_playtime");

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private final TudySettingsPlugin plugin;
    private final PlayerSettingsManager settingsManager;
    private final MessageService messageService;

    public DialogService(
            TudySettingsPlugin plugin,
            EconomyHook economyHook,
            PlayerSettingsManager settingsManager,
            MessageService messageService
    ) {
        this.plugin = plugin;
        this.settingsManager = settingsManager;
        this.messageService = messageService;
    }

    private String loc(String path, String def) {
        return messageService.getString(path, def);
    }

    public void openMainMenu(Player player) {
        Component title = parse(loc("dialog.main-title", "<aqua>TudySMP</aqua>"));
        Component subtitle = parse(loc("dialog.main-subtitle", "<gray>Select a category</gray>"));
        Component closeLabel = parse(loc("dialog.close-button", "<red>Close</red>"));

        List<ActionButton> buttons = List.of(
                customButton("dialog.main.homes-label", "<white>⌂ Homes</white>",
                        "dialog.main.homes-tooltip", "<gray>Open your Homes menu</gray>", TudySettingsBootstrap.CLICK_HOMES),
                customButton("dialog.main.friends-label", "<white>☺ Friends</white>",
                        "dialog.main.friends-tooltip", "<gray>Open your Friends menu</gray>", TudySettingsBootstrap.CLICK_FRIENDS),
                customButton("dialog.main.rtp-label", "<white>✦ RTP</white>",
                        "dialog.main.rtp-tooltip", "<gray>Teleport to a random safe location</gray>", TudySettingsBootstrap.CLICK_TELEPORT),
                customButton("dialog.main.stats-label", "<white>★ Statistics</white>",
                        "dialog.main.stats-tooltip", "<gray>View your personal statistics</gray>", TudySettingsBootstrap.CLICK_STATS),
                customButton("dialog.main.leaderboard-label", "<white>♛ Leaderboard</white>",
                        "dialog.main.leaderboard-tooltip", "<gray>View server leaderboards</gray>", TudySettingsBootstrap.CLICK_LEADERBOARD),
                customButton("dialog.main.settings-label", "<white>⚙ Settings</white>",
                        "dialog.main.settings-tooltip", "<gray>Open player settings</gray>", TudySettingsBootstrap.CLICK_SETTINGS),
                customButton("dialog.main.shard-shop-label", "<#A855F7>♦ Shard Shop</#A855F7>",
                        "dialog.main.shard-shop-tooltip", "<gray>Open the Shard Shop menu</gray>", TudySettingsBootstrap.CLICK_SHARD_SHOP)
        );

        ActionButton closeButton = ActionButton.builder(closeLabel)
                .width(150)
                .action(DialogAction.customClick(TudySettingsBootstrap.CLICK_CLOSE, null))
                .build();

        Dialog dialog = Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(title)
                        .canCloseWithEscape(true)
                        .pause(false)
                        .afterAction(DialogBase.DialogAfterAction.NONE)
                        .body(List.of(DialogBody.plainMessage(subtitle)))
                        .build())
                .type(DialogType.multiAction(buttons, closeButton, 2))
        );

        player.showDialog(dialog);
    }

    public void openRtpConfirmDialog(Player player) {
        ActionButton yesBtn = ActionButton.builder(parse(loc("dialog.yes-button", "<green>Yes</green>")))
                .width(140)
                .action(DialogAction.customClick(CONFIRM_RTP, null))
                .build();
        ActionButton noBtn = ActionButton.builder(parse(loc("dialog.no-button", "<red>No</red>")))
                .width(140)
                .action(DialogAction.customClick(TudySettingsBootstrap.CLICK_MAIN, null))
                .build();

        Dialog dialog = Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(parse(loc("dialog.rtp-confirm-title", "<aqua>ʀᴛᴘ ᴄᴏɴꜰɪʀᴍ</aqua>")))
                        .canCloseWithEscape(true)
                        .pause(false)
                        .afterAction(DialogBase.DialogAfterAction.NONE)
                        .body(List.of(DialogBody.plainMessage(
                                parse(loc("dialog.rtp-confirm-body", "<gray>Are you sure you want to teleport to a random location?</gray>"))
                        )))
                        .build())
                .type(DialogType.confirmation(yesBtn, noBtn))
        );
        player.showDialog(dialog);
    }

    public void openSettingsHub(Player player) {
        Component title = parse(loc("dialog.settings-title", "<aqua>ꜱᴇᴛᴛɪɴɢꜱ</aqua>"));
        Component subtitle = parse(loc("dialog.settings-subtitle", "<gray>Select a category to customize your settings</gray>"));

        List<ActionButton> categories = List.of(
                catButton(loc("dialog.cat.chat", "✎ Chat"), loc("dialog.cat.chat-tip", "Open chat settings"), CAT_CHAT),
                catButton(loc("dialog.cat.notifications", "🔔 Notifications"), loc("dialog.cat.notifications-tip", "Open notification settings"), CAT_NOTIFICATIONS),
                catButton(loc("dialog.cat.teleports", "✦ Teleports"), loc("dialog.cat.teleports-tip", "Open teleport (TPA) settings"), CAT_TELEPORTS),
                catButton(loc("dialog.cat.economy", "$ Economy"), loc("dialog.cat.economy-tip", "Open economy and worth settings"), CAT_ECONOMY),
                catButton(loc("dialog.cat.gameplay", "⛏ Gameplay"), loc("dialog.cat.gameplay-tip", "Open gameplay settings"), CAT_GAMEPLAY),
                catButton(loc("dialog.cat.visuals", "👁 Visuals"), loc("dialog.cat.visuals-tip", "Open visual and audio effect settings"), CAT_VISUALS),
                catButton(loc("dialog.cat.scoreboard", "▤ Scoreboard"), loc("dialog.cat.scoreboard-tip", "Open sidebar scoreboard settings"), CAT_SCOREBOARD)
        );

        Dialog dialog = Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(title)
                        .canCloseWithEscape(true)
                        .pause(false)
                        .afterAction(DialogBase.DialogAfterAction.NONE)
                        .body(List.of(DialogBody.plainMessage(subtitle)))
                        .build())
                .type(DialogType.multiAction(categories, backButton(TudySettingsBootstrap.CLICK_MAIN), 2))
        );

        player.showDialog(dialog);
    }

    public void openChatSettings(Player player) {
        UUID uuid = player.getUniqueId();
        List<ActionButton> buttons = List.of(
                toggleButton(loc("dialog.opt.chat", "Global Chat"), settingsManager.isChatEnabled(uuid), TOGGLE_CHAT),
                toggleButton(loc("dialog.opt.mentions", "Mentions (@)"), callBool("TudyChat", "isMentionsEnabled", uuid, true), TOGGLE_MENTIONS),
                toggleButton(loc("dialog.opt.private-messages", "Private Messages"), settingsManager.isPrivateMessagesEnabled(uuid), TOGGLE_PRIVATE_MESSAGES),
                toggleButton(loc("dialog.opt.chat-sounds", "Chat Sounds"), settingsManager.isChatSoundsEnabled(uuid), TOGGLE_CHAT_SOUNDS)
        );
        showCategoryDialog(player, loc("dialog.title.chat", "ᴄʜᴀᴛ ꜱᴇᴛᴛɪɴɢꜱ"), buttons);
    }

    public void openNotificationSettings(Player player) {
        UUID uuid = player.getUniqueId();
        List<ActionButton> buttons = List.of(
                toggleButton(loc("dialog.opt.friend-requests", "Friend Requests"), callBool("TudyFriends", "isAcceptingRequests", uuid, true), TOGGLE_FRIENDS),
                toggleButton(loc("dialog.opt.friend-join-quit", "Friend Join/Quit"), callBool("TudyFriends", "isJoinQuitNotifyEnabled", uuid, true), TOGGLE_FRIEND_JOIN_QUIT),
                toggleButton(loc("dialog.opt.auction-alerts", "Auction Alerts"), settingsManager.isAuctionAlertsEnabled(uuid), TOGGLE_AUCTION_ALERTS),
                toggleButton(loc("dialog.opt.order-alerts", "Order Alerts"), settingsManager.isOrderAlertsEnabled(uuid), TOGGLE_ORDER_ALERTS),
                toggleButton(loc("dialog.opt.bounty-alerts", "Bounty Alerts"), settingsManager.isBountyAlertsEnabled(uuid), TOGGLE_BOUNTY_ALERTS),
                toggleButton(loc("dialog.opt.shard-alerts", "Bonus Shard Alerts"), settingsManager.isShardAlertsEnabled(uuid), TOGGLE_SHARD_ALERTS),
                toggleButton(loc("dialog.opt.pay-alerts", "Pay Alerts"), settingsManager.isPayAlertsEnabled(uuid), TOGGLE_PAY_ALERTS),
                toggleButton(loc("dialog.opt.server-sounds", "Server Sounds"), settingsManager.isServerSoundsEnabled(uuid), TOGGLE_SERVER_SOUNDS)
        );
        showCategoryDialog(player, loc("dialog.title.notifications", "ɴᴏᴛɪꜰɪᴄᴀᴛɪᴏɴ ꜱᴇᴛᴛɪɴɢꜱ"), buttons);
    }

    public void openTeleportSettings(Player player) {
        UUID uuid = player.getUniqueId();
        String tpaMode = callString("TudyTpa", "getTpaMode", uuid, "ALL");
        List<ActionButton> buttons = List.of(
                modeButton(loc("dialog.opt.tpa", "Teleport Requests (TPA)"), tpaMode, TOGGLE_TPA),
                toggleButton(loc("dialog.opt.tpa-auto", "Auto-Accept TPA"), callBool("TudyTpa", "isAutoAccept", uuid, false), TOGGLE_TPA_AUTO),
                toggleButton(loc("dialog.opt.tpa-menu", "TPA Confirmation Menu"), callBool("TudyTpa", "isTpaMenuEnabled", uuid, true), TOGGLE_TPA_MENU)
        );
        showCategoryDialog(player, loc("dialog.title.teleports", "ᴛᴇʟᴇᴘᴏʀᴛ ꜱᴇᴛᴛɪɴɢꜱ"), buttons);
    }

    public void openEconomySettings(Player player) {
        UUID uuid = player.getUniqueId();
        List<ActionButton> buttons = List.of(
                modeButton(loc("dialog.opt.allow-payments", "Allow Payments"), settingsManager.getAllowPaymentsMode(uuid).name(), TOGGLE_ALLOW_PAYMENTS),
                toggleButton(loc("dialog.opt.auction-quick-buy", "Auction Quick Buy"), settingsManager.isAuctionQuickBuy(uuid), TOGGLE_AUCTION_QUICK_BUY),
                toggleButton(loc("dialog.opt.auction-quick-sell", "Auction Quick Sell"), settingsManager.isAuctionQuickSell(uuid), TOGGLE_AUCTION_QUICK_SELL),
                toggleButton(loc("dialog.opt.worth", "Item Worth Lore"), callBool("TudyWorth", "isWorthDisplayEnabled", uuid, true), TOGGLE_WORTH)
        );
        showCategoryDialog(player, loc("dialog.title.economy", "ᴇᴄᴏɴᴏᴍʏ ꜱᴇᴛᴛɪɴɢꜱ"), buttons);
    }

    public void openGameplaySettings(Player player) {
        UUID uuid = player.getUniqueId();
        List<ActionButton> buttons = List.of(
                toggleButton(loc("dialog.opt.mob-spawn", "Mob Spawning"), settingsManager.isMobSpawningEnabled(uuid), TOGGLE_MOB_SPAWN),
                toggleButton(loc("dialog.opt.phantom-spawn", "Phantom Spawning"), settingsManager.isPhantomSpawningEnabled(uuid), TOGGLE_PHANTOM_SPAWN),
                toggleButton(loc("dialog.opt.nv", "Night Vision"), callBool("TudyNV", "isNightVisionEnabled", uuid, false), TOGGLE_NV),
                toggleButton(loc("dialog.opt.destroy-pearl", "Destroy Pearl on Death"), settingsManager.isDestroyPearlOnDeathEnabled(uuid), TOGGLE_DESTROY_PEARL),
                toggleButton(loc("dialog.opt.fast-crystal", "Fast Crystal"), callBool("TudyFastCrystal", "isFastCrystalEnabled", uuid, true), TOGGLE_FAST_CRYSTAL)
        );
        showCategoryDialog(player, loc("dialog.title.gameplay", "ɢᴀᴍᴇᴘʟᴀʏ ꜱᴇᴛᴛɪɴɢꜱ"), buttons);
    }

    public void openVisualSettings(Player player) {
        UUID uuid = player.getUniqueId();
        List<ActionButton> buttons = List.of(
                toggleButton(loc("dialog.opt.money-nametags", "Balance Nametags"), settingsManager.isMoneyNametagsEnabled(uuid), TOGGLE_MONEY_NAMETAGS),
                toggleButton(loc("dialog.opt.show-ranks", "Show Player Ranks"), settingsManager.isShowRanksEnabled(uuid), TOGGLE_SHOW_RANKS),
                toggleButton(loc("dialog.opt.hide-coords", "Hide Coordinates (F3)"), settingsManager.isHideCoordsEnabled(uuid), TOGGLE_HIDE_COORDS),
                toggleButton(loc("dialog.opt.totem-particles", "Totem Particles"), settingsManager.isTotemParticlesEnabled(uuid), TOGGLE_TOTEM_PARTICLES),
                toggleButton(loc("dialog.opt.explosion-particles", "Explosion Particles"), settingsManager.isExplosionParticlesEnabled(uuid), TOGGLE_EXPLOSION_PARTICLES),
                toggleButton(loc("dialog.opt.explosion-sounds", "Explosion Sounds"), settingsManager.isExplosionSoundsEnabled(uuid), TOGGLE_EXPLOSION_SOUNDS),
                toggleButton(loc("dialog.opt.combat-timer", "Combat Timer"), settingsManager.isCombatTimerEnabled(uuid), TOGGLE_COMBAT_TIMER)
        );
        showCategoryDialog(player, loc("dialog.title.visuals", "ᴠɪꜱᴜᴀʟ ꜱᴇᴛᴛɪɴɢꜱ"), buttons);
    }

    public void openScoreboardSettings(Player player) {
        UUID uuid = player.getUniqueId();
        List<ActionButton> buttons = List.of(
                toggleButton(loc("dialog.opt.scoreboard", "Scoreboard"), settingsManager.isScoreboardEnabled(uuid), TOGGLE_SCOREBOARD),
                toggleButton(loc("dialog.opt.sb-money", "Show Balance"), settingsManager.isSbMoneyEnabled(uuid), TOGGLE_SB_MONEY),
                toggleButton(loc("dialog.opt.sb-shard", "Show Shards"), settingsManager.isSbShardEnabled(uuid), TOGGLE_SB_SHARD),
                toggleButton(loc("dialog.opt.sb-kills", "Show Kills"), settingsManager.isSbKillsEnabled(uuid), TOGGLE_SB_KILLS),
                toggleButton(loc("dialog.opt.sb-deaths", "Show Deaths"), settingsManager.isSbDeathsEnabled(uuid), TOGGLE_SB_DEATHS),
                toggleButton(loc("dialog.opt.sb-playtime", "Show Playtime"), settingsManager.isSbPlaytimeEnabled(uuid), TOGGLE_SB_PLAYTIME)
        );
        showCategoryDialog(player, loc("dialog.title.scoreboard", "ꜱᴄᴏʀᴇʙᴏᴀʀᴅ ꜱᴇᴛᴛɪɴɢꜱ"), buttons);
    }

    private void showCategoryDialog(Player player, String titleText, List<ActionButton> buttons) {
        Dialog dialog = Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(Component.text(titleText, NamedTextColor.AQUA))
                        .canCloseWithEscape(true)
                        .pause(false)
                        .afterAction(DialogBase.DialogAfterAction.NONE)
                        .build())
                .type(DialogType.multiAction(buttons, backButton(TudySettingsBootstrap.CLICK_SETTINGS), 1))
        );
        player.showDialog(dialog);
    }

    private ActionButton catButton(String label, String tooltip, Key key) {
        return ActionButton.builder(Component.text(label, NamedTextColor.WHITE))
                .tooltip(Component.text(tooltip, NamedTextColor.GRAY))
                .width(155)
                .action(DialogAction.customClick(key, null))
                .build();
    }

    private ActionButton toggleButton(String label, boolean enabled, Key key) {
        Component status = enabled
                ? Component.text(loc("dialog.state-on", "ON"), NamedTextColor.GREEN)
                : Component.text(loc("dialog.state-off", "OFF"), NamedTextColor.RED);
        return ActionButton.builder(Component.text(label + ": ", NamedTextColor.WHITE).append(status))
                .width(220)
                .action(DialogAction.customClick(key, null))
                .build();
    }

    private ActionButton modeButton(String label, String mode, Key key) {
        Component status = switch (mode != null ? mode.toUpperCase() : "ALL") {
            case "FRIENDS" -> Component.text(loc("dialog.mode-friends", "Friends"), NamedTextColor.AQUA);
            case "OFF" -> Component.text(loc("dialog.mode-off", "Off"), NamedTextColor.RED);
            default -> Component.text(loc("dialog.mode-all", "Everyone"), NamedTextColor.GREEN);
        };
        return ActionButton.builder(Component.text(label + ": ", NamedTextColor.WHITE).append(status))
                .width(220)
                .action(DialogAction.customClick(key, null))
                .build();
    }

    private ActionButton backButton(Key targetMenuKey) {
        Component label = parse(loc("dialog.back-button", "<gray>← Back</gray>"));
        return ActionButton.builder(label)
                .width(160)
                .action(DialogAction.customClick(targetMenuKey, null))
                .build();
    }

    private ActionButton customButton(
            String labelPath,
            String defaultLabel,
            String tooltipPath,
            String defaultTooltip,
            Key clickKey
    ) {
        return ActionButton.builder(parse(loc(labelPath, defaultLabel)))
                .tooltip(parse(loc(tooltipPath, defaultTooltip)))
                .width(155)
                .action(DialogAction.customClick(clickKey, null))
                .build();
    }

    public boolean callBool(String pluginName, String methodName, UUID uuid, boolean fallback) {
        Plugin target = Bukkit.getPluginManager().getPlugin(pluginName);
        if (target == null || !target.isEnabled()) {
            return fallback;
        }
        try {
            Method m = target.getClass().getMethod(methodName, UUID.class);
            Object res = m.invoke(target, uuid);
            return res instanceof Boolean b ? b : fallback;
        } catch (ReflectiveOperationException ignored) {
            return fallback;
        }
    }

    public String callString(String pluginName, String methodName, UUID uuid, String fallback) {
        Plugin target = Bukkit.getPluginManager().getPlugin(pluginName);
        if (target == null || !target.isEnabled()) {
            return fallback;
        }
        try {
            Method m = target.getClass().getMethod(methodName, UUID.class);
            Object res = m.invoke(target, uuid);
            return res instanceof String s ? s : fallback;
        } catch (ReflectiveOperationException ignored) {
            return fallback;
        }
    }

    public Component parse(String raw) {
        return MM.deserialize(raw != null ? raw : "");
    }
}
