package com.tudysmp.tudysettings.dialog;

import com.tudysmp.tudysettings.TudySettingsBootstrap;
import com.tudysmp.tudysettings.TudySettingsPlugin;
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
import org.bukkit.configuration.file.FileConfiguration;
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

    // Functional toggles
    public static final Key TOGGLE_CHAT = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_chat");
    public static final Key TOGGLE_MENTIONS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_mentions");
    public static final Key TOGGLE_FRIENDS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_friends");
    public static final Key TOGGLE_FRIEND_JOIN_QUIT = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_friend_join_quit");
    public static final Key TOGGLE_AUCTION_ALERTS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_auction_alerts");
    public static final Key TOGGLE_ORDER_ALERTS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_order_alerts");
    public static final Key TOGGLE_BOUNTY_ALERTS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_bounty_alerts");
    public static final Key TOGGLE_SHARD_ALERTS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_shard_alerts");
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
    public static final Key TOGGLE_MONEY_NAMETAGS = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_money_nametags");
    public static final Key TOGGLE_SCOREBOARD = Key.key(TudySettingsBootstrap.NAMESPACE, "toggle_scoreboard");

    // Placeholder / visual-only toggles
    public static final Key VISUAL_ONLY_CHAT = Key.key(TudySettingsBootstrap.NAMESPACE, "soon_chat");
    public static final Key VISUAL_ONLY_NOTIF = Key.key(TudySettingsBootstrap.NAMESPACE, "soon_notif");
    public static final Key VISUAL_ONLY_ECON = Key.key(TudySettingsBootstrap.NAMESPACE, "soon_econ");
    public static final Key VISUAL_ONLY_GAME = Key.key(TudySettingsBootstrap.NAMESPACE, "soon_game");
    public static final Key VISUAL_ONLY_VIS = Key.key(TudySettingsBootstrap.NAMESPACE, "soon_vis");
    public static final Key VISUAL_ONLY_SB = Key.key(TudySettingsBootstrap.NAMESPACE, "soon_sb");

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private final TudySettingsPlugin plugin;
    private final PlayerSettingsManager settingsManager;

    public DialogService(
            TudySettingsPlugin plugin,
            EconomyHook economyHook,
            PlayerSettingsManager settingsManager
    ) {
        this.plugin = plugin;
        this.settingsManager = settingsManager;
    }

    public void openMainMenu(Player player) {
        FileConfiguration cfg = plugin.getConfig();
        Component title = parse(cfg.getString("pause-menu.title", "<aqua>TudySMP</aqua>"));
        Component subtitle = parse(cfg.getString("pause-menu.subtitle", "<gray>Bir kategori seçin</gray>"));
        Component closeLabel = parse(cfg.getString("pause-menu.close-button", "<red>Kapat</red>"));

        List<ActionButton> buttons = List.of(
                customButton(cfg, "main-menu.homes.label", "<white>⌂ Evler</white>",
                        "main-menu.homes.tooltip", "<gray>Evler menüsünü aç</gray>", TudySettingsBootstrap.CLICK_HOMES),
                customButton(cfg, "main-menu.friends.label", "<white>☺ Arkadaşlar</white>",
                        "main-menu.friends.tooltip", "<gray>Arkadaşlar menüsünü aç</gray>", TudySettingsBootstrap.CLICK_FRIENDS),
                customButton(cfg, "main-menu.teleport.label", "<white>✦ RTP</white>",
                        "main-menu.teleport.tooltip", "<gray>Rastgele güvenli bir konuma ışınlan</gray>", TudySettingsBootstrap.CLICK_TELEPORT),
                customButton(cfg, "main-menu.stats.label", "<white>★ İstatistikler</white>",
                        "main-menu.stats.tooltip", "<gray>Kişisel istatistiklerini görüntüle</gray>", TudySettingsBootstrap.CLICK_STATS),
                customButton(cfg, "main-menu.leaderboard.label", "<white>♛ Sıralama</white>",
                        "main-menu.leaderboard.tooltip", "<gray>Sunucu liderlik tablolarını görüntüle</gray>", TudySettingsBootstrap.CLICK_LEADERBOARD),
                customButton(cfg, "main-menu.settings.label", "<white>⚙ Ayarlar</white>",
                        "main-menu.settings.tooltip", "<gray>TudySMP ayar kategorilerini aç</gray>", TudySettingsBootstrap.CLICK_SETTINGS),
                customButton(cfg, "main-menu.shard-shop.label", "<#A855F7>♦ Shard Market</#A855F7>",
                        "main-menu.shard-shop.tooltip", "<gray>Shard Market menüsünü aç</gray>", TudySettingsBootstrap.CLICK_SHARD_SHOP)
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
        ActionButton yesBtn = ActionButton.builder(Component.text("Evet", NamedTextColor.GREEN))
                .width(140)
                .action(DialogAction.customClick(CONFIRM_RTP, null))
                .build();
        ActionButton noBtn = ActionButton.builder(Component.text("Hayır", NamedTextColor.RED))
                .width(140)
                .action(DialogAction.customClick(TudySettingsBootstrap.CLICK_MAIN, null))
                .build();

        Dialog dialog = Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(Component.text("ʀᴛᴘ ᴏɴᴀʏɪ", NamedTextColor.AQUA))
                        .canCloseWithEscape(true)
                        .pause(false)
                        .afterAction(DialogBase.DialogAfterAction.NONE)
                        .body(List.of(DialogBody.plainMessage(
                                Component.text("Rastgele bir konuma ışınlanmak istediğine emin misin?", NamedTextColor.GRAY)
                        )))
                        .build())
                .type(DialogType.confirmation(yesBtn, noBtn))
        );
        player.showDialog(dialog);
    }

    public void openSettingsHub(Player player) {
        FileConfiguration cfg = plugin.getConfig();
        Component title = parse(cfg.getString("menus.settings.title", "<aqua>ᴀʏᴀʀʟᴀʀ</aqua>"));
        Component subtitle = parse(cfg.getString("menus.settings.subtitle", "<gray>TudySMP ayarlarını değiştirmek için bir kategori seç</gray>"));

        List<ActionButton> categories = List.of(
                catButton("✎ Sohbet", "Sohbet ayarlarını aç", CAT_CHAT),
                catButton("🔔 Bildirimler", "Bildirim ayarlarını aç", CAT_NOTIFICATIONS),
                catButton("✦ Işınlanma", "Işınlanma (TPA) ayarlarını aç", CAT_TELEPORTS),
                catButton("$ Ekonomi", "Ekonomi ve değer ayarlarını aç", CAT_ECONOMY),
                catButton("⛏ Oynanış", "Mob doğması ve gece görüşü ayarlarını aç", CAT_GAMEPLAY),
                catButton("👁 Görseller", "Görsel efekt ayarlarını aç", CAT_VISUALS),
                catButton("▤ Skor Tablosu", "Sağ tablo ayarlarını aç", CAT_SCOREBOARD)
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
                toggleButton("Genel Sohbet", settingsManager.isChatEnabled(uuid), TOGGLE_CHAT),
                toggleButton("Bahsetmeler (@)", callBool("TudyChat", "isMentionsEnabled", uuid, true), TOGGLE_MENTIONS),
                toggleButton("Özel Mesajlar", true, VISUAL_ONLY_CHAT),
                toggleButton("Sohbet Sesleri", true, VISUAL_ONLY_CHAT)
        );
        showCategoryDialog(player, "ꜱᴏʜʙᴇᴛ ᴀʏᴀʀʟᴀʀɪ", buttons);
    }

    public void openNotificationSettings(Player player) {
        UUID uuid = player.getUniqueId();
        List<ActionButton> buttons = List.of(
                toggleButton("Arkadaşlık İstekleri", callBool("TudyFriends", "isAcceptingRequests", uuid, true), TOGGLE_FRIENDS),
                toggleButton("Arkadaş Giriş/Çıkış", callBool("TudyFriends", "isJoinQuitNotifyEnabled", uuid, true), TOGGLE_FRIEND_JOIN_QUIT),
                toggleButton("İhale Bildirimleri", settingsManager.isAuctionAlertsEnabled(uuid), TOGGLE_AUCTION_ALERTS),
                toggleButton("Sipariş Bildirimleri", settingsManager.isOrderAlertsEnabled(uuid), TOGGLE_ORDER_ALERTS),
                toggleButton("Ödül Bildirimleri", settingsManager.isBountyAlertsEnabled(uuid), TOGGLE_BOUNTY_ALERTS),
                toggleButton("Bonus Shard Bildirimi", settingsManager.isShardAlertsEnabled(uuid), TOGGLE_SHARD_ALERTS),
                toggleButton("Ödeme Bildirimleri", true, VISUAL_ONLY_NOTIF),
                toggleButton("Sunucu Sesleri", true, VISUAL_ONLY_NOTIF)
        );
        showCategoryDialog(player, "ʙɪʟᴅɪʀɪᴍ ᴀʏᴀʀʟᴀʀɪ", buttons);
    }

    public void openTeleportSettings(Player player) {
        UUID uuid = player.getUniqueId();
        String tpaMode = callString("TudyTpa", "getTpaMode", uuid, "ALL");
        List<ActionButton> buttons = List.of(
                modeButton("Işınlanma İstekleri (TPA)", tpaMode, TOGGLE_TPA),
                toggleButton("Otomatik TPA Kabul", callBool("TudyTpa", "isAutoAccept", uuid, false), TOGGLE_TPA_AUTO),
                toggleButton("TPA Onay Menüsü", callBool("TudyTpa", "isTpaMenuEnabled", uuid, true), TOGGLE_TPA_MENU)
        );
        showCategoryDialog(player, "ɪşɪɴʟᴀɴᴍᴀ ᴀʏᴀʀʟᴀʀɪ", buttons);
    }

    public void openEconomySettings(Player player) {
        UUID uuid = player.getUniqueId();
        List<ActionButton> buttons = List.of(
                modeButton("Ödeme İzni", settingsManager.getAllowPaymentsMode(uuid).name(), TOGGLE_ALLOW_PAYMENTS),
                toggleButton("İhale Hızlı Satın Alma", settingsManager.isAuctionQuickBuy(uuid), TOGGLE_AUCTION_QUICK_BUY),
                toggleButton("İhale Hızlı Satış", settingsManager.isAuctionQuickSell(uuid), TOGGLE_AUCTION_QUICK_SELL),
                toggleButton("Eşya Değeri (Worth)", callBool("TudyWorth", "isWorthDisplayEnabled", uuid, true), TOGGLE_WORTH)
        );
        showCategoryDialog(player, "ᴇᴋᴏɴᴏᴍɪ ᴀʏᴀʀʟᴀʀɪ", buttons);
    }

    public void openGameplaySettings(Player player) {
        UUID uuid = player.getUniqueId();
        List<ActionButton> buttons = List.of(
                toggleButton("Mob Doğması", settingsManager.isMobSpawningEnabled(uuid), TOGGLE_MOB_SPAWN),
                toggleButton("Phantom Doğması", settingsManager.isPhantomSpawningEnabled(uuid), TOGGLE_PHANTOM_SPAWN),
                toggleButton("Gece Görüşü", callBool("TudyNV", "isNightVisionEnabled", uuid, false), TOGGLE_NV),
                toggleButton("Ölünce İnciyi Yok Et", false, VISUAL_ONLY_GAME),
                toggleButton("Hızlı Kristal", true, VISUAL_ONLY_GAME)
        );
        showCategoryDialog(player, "ᴏʏɴᴀɴɪş ᴀʏᴀʀʟᴀʀɪ", buttons);
    }

    public void openVisualSettings(Player player) {
        UUID uuid = player.getUniqueId();
        List<ActionButton> buttons = List.of(
                toggleButton("Para İsim Etiketleri", settingsManager.isMoneyNametagsEnabled(uuid), TOGGLE_MONEY_NAMETAGS),
                toggleButton("Oyuncu Rütbelerini Göster", true, VISUAL_ONLY_VIS),
                toggleButton("Rastgele Koordinatlar", false, VISUAL_ONLY_VIS),
                toggleButton("Totem Parçacıkları", true, VISUAL_ONLY_VIS),
                toggleButton("Patlama Parçacıkları", true, VISUAL_ONLY_VIS),
                toggleButton("Patlama Sesleri", true, VISUAL_ONLY_VIS),
                toggleButton("Savaş Sayacı", true, VISUAL_ONLY_VIS)
        );
        showCategoryDialog(player, "ɢöʀꜱᴇʟ ᴀʏᴀʀʟᴀʀ", buttons);
    }

    public void openScoreboardSettings(Player player) {
        UUID uuid = player.getUniqueId();
        List<ActionButton> buttons = List.of(
                toggleButton("Skor Tablosu", settingsManager.isScoreboardEnabled(uuid), TOGGLE_SCOREBOARD),
                toggleButton("Para Göster", true, VISUAL_ONLY_SB),
                toggleButton("Shard Göster", true, VISUAL_ONLY_SB),
                toggleButton("Öldürme Göster", true, VISUAL_ONLY_SB),
                toggleButton("Ölüm Göster", true, VISUAL_ONLY_SB),
                toggleButton("Oynama Süresi Göster", true, VISUAL_ONLY_SB)
        );
        showCategoryDialog(player, "ꜱᴋᴏʀ ᴛᴀʙʟᴏꜱᴜ ᴀʏᴀʀʟᴀʀɪ", buttons);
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
                ? Component.text("AÇIK", NamedTextColor.GREEN)
                : Component.text("KAPALI", NamedTextColor.RED);
        return ActionButton.builder(Component.text(label + ": ", NamedTextColor.WHITE).append(status))
                .width(220)
                .action(DialogAction.customClick(key, null))
                .build();
    }

    private ActionButton modeButton(String label, String mode, Key key) {
        Component status = switch (mode != null ? mode.toUpperCase() : "ALL") {
            case "FRIENDS" -> Component.text("Arkadaşlar", NamedTextColor.AQUA);
            case "OFF" -> Component.text("Kapalı", NamedTextColor.RED);
            default -> Component.text("Herkes", NamedTextColor.GREEN);
        };
        return ActionButton.builder(Component.text(label + ": ", NamedTextColor.WHITE).append(status))
                .width(220)
                .action(DialogAction.customClick(key, null))
                .build();
    }

    private ActionButton backButton(Key targetMenuKey) {
        Component label = parse(plugin.getConfig().getString("menus.back-button", "<gray>← Geri Dön</gray>"));
        return ActionButton.builder(label)
                .width(160)
                .action(DialogAction.customClick(targetMenuKey, null))
                .build();
    }

    private ActionButton customButton(
            FileConfiguration cfg,
            String labelPath,
            String defaultLabel,
            String tooltipPath,
            String defaultTooltip,
            Key clickKey
    ) {
        return ActionButton.builder(parse(cfg.getString(labelPath, defaultLabel)))
                .tooltip(parse(cfg.getString(tooltipPath, defaultTooltip)))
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
