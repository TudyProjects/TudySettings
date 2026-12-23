package com.tudysmp.tudysettings.hook;

import com.tudysmp.tudysettings.storage.PlayerSettingsManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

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
        return "TudySMP";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0.0";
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
        if ("money_nametags".equalsIgnoreCase(params)) {
            return settingsManager.isMoneyNametagsEnabled(player.getUniqueId()) ? "true" : "false";
        }
        return null;
    }
}
