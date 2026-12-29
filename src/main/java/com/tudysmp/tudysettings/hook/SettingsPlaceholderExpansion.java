package com.tudysmp.tudysettings.hook;

import com.tudysmp.tudysettings.storage.PlayerSettingsManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.UUID;

public final class SettingsPlaceholderExpansion extends PlaceholderExpansion {

    private final PlayerSettingsManager settingsManager;

    public SettingsPlaceholderExpansion(PlayerSettingsManager settingsManager) {
        this.settingsManager = settingsManager;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "tudysettings";
    }

    @Override
    public @NotNull String getAuthor() {
        return "tudy314";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        if (player == null) {
            return null;
        }
        UUID uuid = player.getUniqueId();
        return switch (params.toLowerCase(Locale.ROOT)) {
            case "money_nametags" -> bool(settingsManager.isMoneyNametagsEnabled(uuid));
            case "show_ranks" -> bool(settingsManager.isShowRanksEnabled(uuid));
            case "sb_money" -> bool(settingsManager.isSbMoneyEnabled(uuid));
            case "sb_shard" -> bool(settingsManager.isSbShardEnabled(uuid));
            case "sb_kills" -> bool(settingsManager.isSbKillsEnabled(uuid));
            case "sb_deaths" -> bool(settingsManager.isSbDeathsEnabled(uuid));
            case "sb_playtime" -> bool(settingsManager.isSbPlaytimeEnabled(uuid));
            default -> null;
        };
    }

    private String bool(boolean val) {
        return val ? "true" : "false";
    }
}
