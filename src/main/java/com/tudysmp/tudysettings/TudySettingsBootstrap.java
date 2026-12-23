package com.tudysmp.tudysettings;

import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import io.papermc.paper.registry.event.RegistryEvents;
import io.papermc.paper.registry.keys.DialogKeys;
import io.papermc.paper.registry.keys.tags.DialogTagKeys;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public final class TudySettingsBootstrap implements PluginBootstrap {

    public static final String NAMESPACE = "tudysettings";
    public static final TypedKey<Dialog> MAIN_MENU_KEY = DialogKeys.create(Key.key(NAMESPACE, "main_menu"));

    public static final Key CLICK_MAIN = Key.key(NAMESPACE, "menu_main");
    public static final Key CLICK_HOMES = Key.key(NAMESPACE, "menu_homes");
    public static final Key CLICK_FRIENDS = Key.key(NAMESPACE, "menu_friends");
    public static final Key CLICK_TELEPORT = Key.key(NAMESPACE, "action_rtp");
    public static final Key CLICK_STATS = Key.key(NAMESPACE, "menu_stats");
    public static final Key CLICK_LEADERBOARD = Key.key(NAMESPACE, "menu_leaderboard");
    public static final Key CLICK_SHARD_SHOP = Key.key(NAMESPACE, "menu_shard_shop");
    public static final Key CLICK_SETTINGS = Key.key(NAMESPACE, "menu_settings");
    public static final Key CLICK_CLOSE = Key.key(NAMESPACE, "close_menu");

    private static final MiniMessage MM = MiniMessage.miniMessage();

    @Override
    public void bootstrap(@NotNull BootstrapContext context) {
        YamlConfiguration config = loadExistingConfig(context.getDataDirectory());

        Component pauseButtonLabel = parse(config, "pause-menu.button-label", "<aqua>TudySMP</aqua>");
        Component mainTitle = parse(config, "pause-menu.title", "<aqua>TudySMP</aqua>");
        Component subtitle = parse(config, "pause-menu.subtitle", "<gray>Bir kategori seçin</gray>");
        Component closeLabel = parse(config, "pause-menu.close-button", "<red>Kapat</red>");

        List<ActionButton> buttons = List.of(
                button(config, "main-menu.homes.label", "<white>⌂ Evler</white>",
                        "main-menu.homes.tooltip", "<gray>Evler menüsünü aç</gray>", CLICK_HOMES),
                button(config, "main-menu.friends.label", "<white>☺ Arkadaşlar</white>",
                        "main-menu.friends.tooltip", "<gray>Arkadaşlar menüsünü aç</gray>", CLICK_FRIENDS),
                button(config, "main-menu.teleport.label", "<white>✦ RTP</white>",
                        "main-menu.teleport.tooltip", "<gray>Rastgele güvenli bir konuma ışınlan</gray>", CLICK_TELEPORT),
                button(config, "main-menu.stats.label", "<white>★ İstatistikler</white>",
                        "main-menu.stats.tooltip", "<gray>Kişisel istatistiklerini görüntüle</gray>", CLICK_STATS),
                button(config, "main-menu.leaderboard.label", "<white>♛ Sıralama</white>",
                        "main-menu.leaderboard.tooltip", "<gray>Sunucu liderlik tablolarını görüntüle</gray>", CLICK_LEADERBOARD),
                button(config, "main-menu.settings.label", "<white>⚙ Ayarlar</white>",
                        "main-menu.settings.tooltip", "<gray>TudySMP ayar kategorilerini aç</gray>", CLICK_SETTINGS),
                button(config, "main-menu.shard-shop.label", "<#A855F7>♦ Shard Market</#A855F7>",
                        "main-menu.shard-shop.tooltip", "<gray>Shard Market menüsünü aç</gray>", CLICK_SHARD_SHOP)
        );

        ActionButton exitButton = ActionButton.builder(closeLabel)
                .width(150)
                .action(DialogAction.customClick(CLICK_CLOSE, null))
                .build();

        context.getLifecycleManager().registerEventHandler(
                RegistryEvents.DIALOG.compose().newHandler(event ->
                        event.registry().register(MAIN_MENU_KEY, builder -> builder
                                .base(DialogBase.builder(mainTitle)
                                        .externalTitle(pauseButtonLabel)
                                        .canCloseWithEscape(true)
                                        .pause(false)
                                        .afterAction(DialogBase.DialogAfterAction.NONE)
                                        .body(List.of(DialogBody.plainMessage(subtitle)))
                                        .build())
                                .type(DialogType.multiAction(buttons, exitButton, 2))
                        )
                )
        );

        context.getLifecycleManager().registerEventHandler(
                LifecycleEvents.TAGS.postFlatten(RegistryKey.DIALOG),
                event -> event.registrar().addToTag(
                        DialogTagKeys.PAUSE_SCREEN_ADDITIONS,
                        List.of(MAIN_MENU_KEY)
                )
        );
    }

    private ActionButton button(
            YamlConfiguration config,
            String labelPath,
            String defaultLabel,
            String tooltipPath,
            String defaultTooltip,
            Key clickKey
    ) {
        return ActionButton.builder(parse(config, labelPath, defaultLabel))
                .tooltip(parse(config, tooltipPath, defaultTooltip))
                .width(150)
                .action(DialogAction.customClick(clickKey, null))
                .build();
    }

    private Component parse(YamlConfiguration config, String path, String fallback) {
        String raw = config != null ? config.getString(path, fallback) : fallback;
        return MM.deserialize(raw != null ? raw : fallback);
    }

    private YamlConfiguration loadExistingConfig(Path dataDir) {
        Path configPath = dataDir.resolve("config.yml");
        if (Files.isRegularFile(configPath)) {
            return YamlConfiguration.loadConfiguration(configPath.toFile());
        }
        return null;
    }
}
