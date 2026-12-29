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
import java.util.Locale;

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
        YamlConfiguration config = loadYaml(context.getDataDirectory().resolve("config.yml"));
        String locale = config != null ? config.getString("locale", "en").trim().toLowerCase(Locale.ROOT) : "en";
        YamlConfiguration localeYaml = loadYaml(context.getDataDirectory().resolve("locale").resolve("messages_" + locale + ".yml"));
        if (localeYaml == null) {
            localeYaml = loadYaml(context.getDataDirectory().resolve("locale").resolve("messages_en.yml"));
        }

        Component pauseButtonLabel = parse(localeYaml, "dialog.pause-button", "<aqua>TudySMP</aqua>");
        Component mainTitle = parse(localeYaml, "dialog.main-title", "<aqua>TudySMP</aqua>");
        Component subtitle = parse(localeYaml, "dialog.main-subtitle", "<gray>Select a category</gray>");
        Component closeLabel = parse(localeYaml, "dialog.close-button", "<red>Close</red>");

        List<ActionButton> buttons = List.of(
                button(localeYaml, "dialog.main.homes-label", "<white>⌂ Homes</white>",
                        "dialog.main.homes-tooltip", "<gray>Open your Homes menu</gray>", CLICK_HOMES),
                button(localeYaml, "dialog.main.friends-label", "<white>☺ Friends</white>",
                        "dialog.main.friends-tooltip", "<gray>Open your Friends menu</gray>", CLICK_FRIENDS),
                button(localeYaml, "dialog.main.rtp-label", "<white>✦ RTP</white>",
                        "dialog.main.rtp-tooltip", "<gray>Teleport to a random safe location</gray>", CLICK_TELEPORT),
                button(localeYaml, "dialog.main.stats-label", "<white>★ Statistics</white>",
                        "dialog.main.stats-tooltip", "<gray>View your personal statistics</gray>", CLICK_STATS),
                button(localeYaml, "dialog.main.leaderboard-label", "<white>♛ Leaderboard</white>",
                        "dialog.main.leaderboard-tooltip", "<gray>View server leaderboards</gray>", CLICK_LEADERBOARD),
                button(localeYaml, "dialog.main.settings-label", "<white>⚙ Settings</white>",
                        "dialog.main.settings-tooltip", "<gray>Open player settings</gray>", CLICK_SETTINGS),
                button(localeYaml, "dialog.main.shard-shop-label", "<#A855F7>♦ Shard Shop</#A855F7>",
                        "dialog.main.shard-shop-tooltip", "<gray>Open the Shard Shop menu</gray>", CLICK_SHARD_SHOP)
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
            YamlConfiguration yaml,
            String labelPath,
            String defaultLabel,
            String tooltipPath,
            String defaultTooltip,
            Key clickKey
    ) {
        return ActionButton.builder(parse(yaml, labelPath, defaultLabel))
                .tooltip(parse(yaml, tooltipPath, defaultTooltip))
                .width(150)
                .action(DialogAction.customClick(clickKey, null))
                .build();
    }

    private Component parse(YamlConfiguration yaml, String path, String fallback) {
        String raw = yaml != null ? yaml.getString(path, fallback) : fallback;
        return MM.deserialize(raw != null ? raw : fallback);
    }

    private YamlConfiguration loadYaml(Path path) {
        if (Files.isRegularFile(path)) {
            return YamlConfiguration.loadConfiguration(path.toFile());
        }
        return null;
    }
}
