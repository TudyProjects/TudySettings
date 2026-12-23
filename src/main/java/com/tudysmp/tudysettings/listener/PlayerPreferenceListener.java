package com.tudysmp.tudysettings.listener;

import com.tudysmp.tudysettings.TudySettingsPlugin;
import com.tudysmp.tudysettings.dialog.DialogService;
import com.tudysmp.tudysettings.storage.PlayerSettingsManager;
import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.UUID;

public final class PlayerPreferenceListener implements Listener {

    private final TudySettingsPlugin plugin;
    private final PlayerSettingsManager settingsManager;
    private final DialogService dialogService;

    public PlayerPreferenceListener(
            TudySettingsPlugin plugin,
            PlayerSettingsManager settingsManager,
            DialogService dialogService
    ) {
        this.plugin = plugin;
        this.settingsManager = settingsManager;
        this.dialogService = dialogService;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onAsyncChat(AsyncChatEvent event) {
        Player sender = event.getPlayer();
        if (!settingsManager.isChatEnabled(sender.getUniqueId())) {
            event.setCancelled(true);
            String msg = plugin.getConfig().getString(
                    "messages.chat-blocked-self",
                    "<red>Sohbetin kapalı olduğu için mesaj gönderemezsin.</red>"
            );
            sender.sendMessage(dialogService.parse(msg));
            return;
        }

        event.viewers().removeIf(audience ->
                audience instanceof Player viewer && !settingsManager.isChatEnabled(viewer.getUniqueId())
        );
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.NATURAL) {
            return;
        }
        boolean isPhantom = event.getEntity() instanceof Phantom;
        boolean isMonster = event.getEntity() instanceof Monster;
        if (!isPhantom && !isMonster) {
            return;
        }

        double radius = plugin.getConfig().getDouble("mob-spawn.block-radius", 64.0);
        double radiusSquared = radius * radius;
        Location spawnLoc = event.getLocation();

        for (Player player : spawnLoc.getWorld().getPlayers()) {
            if (player.getLocation().distanceSquared(spawnLoc) > radiusSquared) {
                continue;
            }
            if (isPhantom && !settingsManager.isPhantomSpawningEnabled(player.getUniqueId())) {
                event.setCancelled(true);
                return;
            }
            if (isMonster && !settingsManager.isMobSpawningEnabled(player.getUniqueId())) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPayCommand(PlayerCommandPreprocessEvent event) {
        String raw = event.getMessage().trim();
        if (!raw.startsWith("/")) return;
        String[] parts = raw.substring(1).split("\\s+");
        if (parts.length < 2) return;

        String cmd = parts[0].toLowerCase(Locale.ROOT);
        if (!cmd.equals("pay") && !cmd.equals("epay") && !cmd.equals("essentials:pay") && !cmd.equals("paragonder")) {
            return;
        }

        Player sender = event.getPlayer();
        String targetName = parts[1];
        Player onlineTarget = Bukkit.getPlayerExact(targetName);
        OfflinePlayer target = onlineTarget != null ? onlineTarget : Bukkit.getOfflinePlayerIfCached(targetName);
        if (target == null || target.getUniqueId().equals(sender.getUniqueId())) {
            return;
        }

        PlayerSettingsManager.AccessMode mode = settingsManager.getAllowPaymentsMode(target.getUniqueId());
        if (mode == PlayerSettingsManager.AccessMode.OFF) {
            event.setCancelled(true);
            String display = target.getName() != null ? target.getName() : targetName;
            sender.sendActionBar(dialogService.parse("<gray><white>" + display + "</white> para alımını kapatmış.</gray>"));
        } else if (mode == PlayerSettingsManager.AccessMode.FRIENDS
                && !areFriends(target.getUniqueId(), sender.getUniqueId())) {
            event.setCancelled(true);
            String display = target.getName() != null ? target.getName() : targetName;
            sender.sendActionBar(dialogService.parse("<gray><white>" + display + "</white> sadece arkadaşlarından para kabul ediyor.</gray>"));
        }
    }

    private boolean areFriends(UUID a, UUID b) {
        Plugin friends = Bukkit.getPluginManager().getPlugin("TudyFriends");
        if (friends == null || !friends.isEnabled()) {
            return false;
        }
        try {
            Method m = friends.getClass().getMethod("areFriends", UUID.class, UUID.class);
            Object res = m.invoke(friends, a, b);
            return Boolean.TRUE.equals(res);
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }
}
