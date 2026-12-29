package com.tudysmp.tudysettings;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerCommon;
import com.mojang.brigadier.Command;
import com.tudysmp.tudysettings.dialog.DialogService;
import com.tudysmp.tudysettings.hook.SettingsPlaceholderExpansion;
import com.tudysmp.tudysettings.listener.DialogClickListener;
import com.tudysmp.tudysettings.listener.PlayerPreferenceListener;
import com.tudysmp.tudysettings.listener.SettingsPacketListener;
import com.tudysmp.tudysettings.service.MessageService;
import com.tudysmp.tudysettings.storage.PlayerSettingsManager;
import com.tudysmp.tudysettings.storage.StorageFactory;
import com.tudysmp.tudysettings.storage.StorageProvider;
import com.tudysmp.tudysettings.util.EconomyHook;
import com.tudysmp.tudysettings.util.UpdateChecker;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.UUID;

@SuppressWarnings("UnstableApiUsage")
public final class TudySettingsPlugin extends JavaPlugin {

    private PlayerSettingsManager settingsManager;
    private DialogService dialogService;
    private MessageService messageService;
    private SettingsPacketListener packetListener;
    private PacketListenerCommon packetListenerCommon;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();

        EconomyHook economyHook = new EconomyHook();
        StorageProvider provider = StorageFactory.create(this, "data/tudysettings.db");
        this.settingsManager = new PlayerSettingsManager(provider);
        this.settingsManager.loadAsync();

        this.messageService = new MessageService(this);
        this.dialogService = new DialogService(this, economyHook, settingsManager, messageService);

        getServer().getPluginManager().registerEvents(
                new DialogClickListener(this, dialogService, settingsManager, messageService),
                this
        );
        getServer().getPluginManager().registerEvents(
                new PlayerPreferenceListener(this, settingsManager, dialogService, messageService),
                this
        );

        if (getServer().getPluginManager().isPluginEnabled("packetevents")) {
            this.packetListener = new SettingsPacketListener(settingsManager);
            this.packetListenerCommon = PacketEvents.getAPI().getEventManager().registerListener(packetListener);
            getComponentLogger().info(Component.text("TudySettings PacketEvents visual/sound filters active!", NamedTextColor.AQUA));
        }

        registerCommands();

        if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new SettingsPlaceholderExpansion(settingsManager).register();
        }

        new UpdateChecker(this).checkAsync();
        getComponentLogger().info(Component.text("TudySettings enabled!", NamedTextColor.AQUA));
    }

    @Override
    public void onDisable() {
        if (packetListenerCommon != null && getServer().getPluginManager().isPluginEnabled("packetevents")) {
            PacketEvents.getAPI().getEventManager().unregisterListener(packetListenerCommon);
            packetListenerCommon = null;
        }
        if (settingsManager != null) {
            settingsManager.shutdown();
        }
    }

    public void applyReducedDebugInfo(Player player, boolean hideCoords) {
        if (packetListener != null) {
            packetListener.applyReducedDebugInfo(player, hideCoords);
        }
    }

    public void refreshRanksFor(Player player, boolean showRanks) {
        if (packetListener != null) {
            packetListener.refreshRanksFor(player, showRanks);
        }
    }

    public boolean isAuctionQuickBuy(UUID uuid) {
        return settingsManager != null && settingsManager.isAuctionQuickBuy(uuid);
    }

    public boolean isAuctionQuickSell(UUID uuid) {
        return settingsManager != null && settingsManager.isAuctionQuickSell(uuid);
    }

    public boolean isAuctionAlertsEnabled(UUID uuid) {
        return settingsManager == null || settingsManager.isAuctionAlertsEnabled(uuid);
    }

    public boolean isOrderAlertsEnabled(UUID uuid) {
        return settingsManager == null || settingsManager.isOrderAlertsEnabled(uuid);
    }

    public boolean isBountyAlertsEnabled(UUID uuid) {
        return settingsManager == null || settingsManager.isBountyAlertsEnabled(uuid);
    }

    public String getAllowPaymentsMode(UUID uuid) {
        return settingsManager == null ? "ALL" : settingsManager.getAllowPaymentsMode(uuid).name();
    }

    public boolean isMoneyNametagsEnabled(UUID uuid) {
        return settingsManager == null || settingsManager.isMoneyNametagsEnabled(uuid);
    }

    public boolean isShardAlertsEnabled(UUID uuid) {
        return settingsManager != null && settingsManager.isShardAlertsEnabled(uuid);
    }

    public boolean isPayAlertsEnabled(UUID uuid) {
        return settingsManager == null || settingsManager.isPayAlertsEnabled(uuid);
    }

    public boolean isChatSoundsEnabled(UUID uuid) {
        return settingsManager == null || settingsManager.isChatSoundsEnabled(uuid);
    }

    public boolean isServerSoundsEnabled(UUID uuid) {
        return settingsManager == null || settingsManager.isServerSoundsEnabled(uuid);
    }

    public boolean isCombatTimerEnabled(UUID uuid) {
        return settingsManager == null || settingsManager.isCombatTimerEnabled(uuid);
    }

    public boolean isShowRanksEnabled(UUID uuid) {
        return settingsManager == null || settingsManager.isShowRanksEnabled(uuid);
    }

    private void registerCommands() {
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands commands = event.registrar();
            commands.register(
                    Commands.literal("tudysettings")
                            .executes(ctx -> {
                                CommandSender sender = ctx.getSource().getSender();
                                if (!(sender instanceof Player player)) {
                                    messageService.send(sender, "only-players");
                                    return Command.SINGLE_SUCCESS;
                                }
                                dialogService.openMainMenu(player);
                                return Command.SINGLE_SUCCESS;
                            })
                            .then(Commands.literal("reload")
                                    .requires(src -> src.getSender().hasPermission("tudysettings.admin"))
                                    .executes(ctx -> {
                                        reloadConfig();
                                        messageService.reload();
                                        messageService.send(ctx.getSource().getSender(), "reloaded");
                                        return Command.SINGLE_SUCCESS;
                                    }))
                            .build(),
                    "Opens the TudySMP main menu or reloads configuration.",
                    List.of("ayarlar", "menu")
            );
        });
    }
}
