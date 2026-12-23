package com.tudysmp.tudysettings;

import com.mojang.brigadier.Command;
import com.tudysmp.tudysettings.dialog.DialogService;
import com.tudysmp.tudysettings.hook.SettingsPlaceholderExpansion;
import com.tudysmp.tudysettings.listener.DialogClickListener;
import com.tudysmp.tudysettings.listener.PlayerPreferenceListener;
import com.tudysmp.tudysettings.storage.PlayerSettingsManager;
import com.tudysmp.tudysettings.storage.StorageFactory;
import com.tudysmp.tudysettings.storage.StorageProvider;
import com.tudysmp.tudysettings.util.EconomyHook;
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

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();

        EconomyHook economyHook = new EconomyHook();
        StorageProvider provider = StorageFactory.create(this, "data/tudysettings.db");
        this.settingsManager = new PlayerSettingsManager(provider);
        this.settingsManager.loadAsync();

        this.dialogService = new DialogService(this, economyHook, settingsManager);

        getServer().getPluginManager().registerEvents(
                new DialogClickListener(this, dialogService, settingsManager),
                this
        );
        getServer().getPluginManager().registerEvents(
                new PlayerPreferenceListener(this, settingsManager, dialogService),
                this
        );

        registerCommands();

        if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            new SettingsPlaceholderExpansion(settingsManager).register();
        }

                new com.tudysmp.tudysettings.util.UpdateChecker(this).checkAsync();
getComponentLogger().info(Component.text("TudySettings başarıyla yüklendi!", NamedTextColor.AQUA));
    }

    @Override
    public void onDisable() {
        if (settingsManager != null) {
            settingsManager.shutdown();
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

    private void registerCommands() {
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands commands = event.registrar();
            commands.register(
                    Commands.literal("tudysettings")
                            .executes(ctx -> {
                                CommandSender sender = ctx.getSource().getSender();
                                if (!(sender instanceof Player player)) {
                                    sender.sendMessage(Component.text("Bu komut sadece oyuncular tarafından kullanılabilir.", NamedTextColor.RED));
                                    return Command.SINGLE_SUCCESS;
                                }
                                dialogService.openMainMenu(player);
                                return Command.SINGLE_SUCCESS;
                            })
                            .then(Commands.literal("reload")
                                    .requires(src -> src.getSender().hasPermission("tudysettings.admin"))
                                    .executes(ctx -> {
                                        reloadConfig();
                                        String msg = getConfig().getString("messages.reloaded", "<green>TudySettings yapılandırması yenilendi.</green>");
                                        ctx.getSource().getSender().sendMessage(dialogService.parse(msg));
                                        return Command.SINGLE_SUCCESS;
                                    }))
                            .build(),
                    "TudySMP ana menüsünü açar veya yapılandırmayı yeniler.",
                    List.of("ayarlar", "menu")
            );
        });
    }
}
