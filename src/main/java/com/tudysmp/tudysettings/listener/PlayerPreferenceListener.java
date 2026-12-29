package com.tudysmp.tudysettings.listener;

import com.tudysmp.tudysettings.TudySettingsPlugin;
import com.tudysmp.tudysettings.dialog.DialogService;
import com.tudysmp.tudysettings.service.MessageService;
import com.tudysmp.tudysettings.storage.PlayerSettingsManager;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerPreferenceListener implements Listener {

    private static final Set<String> PM_COMMANDS = Set.of(
            "msg", "emsg", "tell", "etell", "w", "whisper", "ewhisper", "m", "pm", "epm", "message", "emessage"
    );
    private static final Set<String> REPLY_COMMANDS = Set.of("r", "er", "reply", "ereply");

    private final TudySettingsPlugin plugin;
    private final PlayerSettingsManager settingsManager;
    private final DialogService dialogService;
    private final MessageService messageService;
    private final Map<UUID, UUID> lastPmPartner = new ConcurrentHashMap<>();

    public PlayerPreferenceListener(
            TudySettingsPlugin plugin,
            PlayerSettingsManager settingsManager,
            DialogService dialogService,
            MessageService messageService
    ) {
        this.plugin = plugin;
        this.settingsManager = settingsManager;
        this.dialogService = dialogService;
        this.messageService = messageService;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (settingsManager.isHideCoordsEnabled(player.getUniqueId())) {
            player.getScheduler().runDelayed(plugin, t -> plugin.applyReducedDebugInfo(player, true), null, 5L);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onAsyncChat(AsyncChatEvent event) {
        Player sender = event.getPlayer();
        if (!settingsManager.isChatEnabled(sender.getUniqueId())) {
            event.setCancelled(true);
            messageService.send(sender, "chat-blocked-self");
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

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getPlayer();
        if (!settingsManager.isDestroyPearlOnDeathEnabled(player.getUniqueId())) {
            return;
        }
        UUID uid = player.getUniqueId();
        for (Entity entity : player.getWorld().getEntitiesByClass(EnderPearl.class)) {
            if (entity instanceof EnderPearl pearl && pearl.getShooter() instanceof Player shooter
                    && shooter.getUniqueId().equals(uid)) {
                pearl.remove();
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onCommandPreprocess(PlayerCommandPreprocessEvent event) {
        String raw = event.getMessage().trim();
        if (!raw.startsWith("/")) return;
        String[] parts = raw.substring(1).split("\\s+");
        if (parts.length < 2) return;

        String cmd = parts[0].toLowerCase(Locale.ROOT);
        if (cmd.contains(":")) {
            cmd = cmd.substring(cmd.indexOf(':') + 1);
        }

        Player sender = event.getPlayer();

        // Private messages toggle enforcement
        if (PM_COMMANDS.contains(cmd)) {
            Player target = Bukkit.getPlayerExact(parts[1]);
            if (target == null) target = Bukkit.getPlayer(parts[1]);
            if (target != null && !target.getUniqueId().equals(sender.getUniqueId())) {
                if (!sender.hasPermission("tudysettings.bypass.pm")
                        && !settingsManager.isPrivateMessagesEnabled(target.getUniqueId())) {
                    event.setCancelled(true);
                    messageService.send(sender, "pm-disabled-target", Placeholder.unparsed("target", target.getName()));
                    return;
                }
                lastPmPartner.put(sender.getUniqueId(), target.getUniqueId());
                lastPmPartner.put(target.getUniqueId(), sender.getUniqueId());
            }
            return;
        }

        if (REPLY_COMMANDS.contains(cmd)) {
            UUID partnerId = lastPmPartner.get(sender.getUniqueId());
            if (partnerId != null && !sender.hasPermission("tudysettings.bypass.pm")
                    && !settingsManager.isPrivateMessagesEnabled(partnerId)) {
                event.setCancelled(true);
                OfflinePlayer p = Bukkit.getOfflinePlayer(partnerId);
                String name = p.getName() != null ? p.getName() : "Player";
                messageService.send(sender, "pm-disabled-target", Placeholder.unparsed("target", name));
            }
            return;
        }

        // Payment access enforcement
        if (!cmd.equals("pay") && !cmd.equals("epay") && !cmd.equals("paragonder")) {
            return;
        }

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
            messageService.send(sender, "pay-blocked-off", Placeholder.unparsed("target", display));
        } else if (mode == PlayerSettingsManager.AccessMode.FRIENDS
                && !areFriends(target.getUniqueId(), sender.getUniqueId())) {
            event.setCancelled(true);
            String display = target.getName() != null ? target.getName() : targetName;
            messageService.send(sender, "pay-blocked-friends", Placeholder.unparsed("target", display));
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
