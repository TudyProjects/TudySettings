package com.tudysmp.tudysettings.util;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.lang.reflect.Method;
import java.text.DecimalFormat;

public final class EconomyHook {

    private static final DecimalFormat NUMBER_FORMAT = new DecimalFormat("#,##0.##");

    private Object economyProvider;
    private Method getBalanceMethod;

    public EconomyHook() {
        setup();
    }

    public void setup() {
        try {
            Class<?> economyClass = Class.forName("net.milkbowl.vault.economy.Economy");
            RegisteredServiceProvider<?> rsp = Bukkit.getServicesManager().getRegistration(economyClass);
            if (rsp != null) {
                this.economyProvider = rsp.getProvider();
                this.getBalanceMethod = economyClass.getMethod("getBalance", OfflinePlayer.class);
            }
        } catch (ClassNotFoundException | NoSuchMethodException ignored) {
            this.economyProvider = null;
            this.getBalanceMethod = null;
        }
    }

    public boolean isAvailable() {
        if (economyProvider == null) {
            setup();
        }
        return economyProvider != null && getBalanceMethod != null;
    }

    public double getBalance(OfflinePlayer player) {
        if (!isAvailable() || player == null) {
            return 0.0;
        }
        try {
            Object result = getBalanceMethod.invoke(economyProvider, player);
            if (result instanceof Number number) {
                return number.doubleValue();
            }
        } catch (ReflectiveOperationException ignored) {
            return 0.0;
        }
        return 0.0;
    }

    public String formatBalance(double amount) {
        if (amount >= 1_000_000_000) {
            return NUMBER_FORMAT.format(amount / 1_000_000_000.0) + "B";
        }
        if (amount >= 1_000_000) {
            return NUMBER_FORMAT.format(amount / 1_000_000.0) + "M";
        }
        if (amount >= 1_000) {
            return NUMBER_FORMAT.format(amount / 1_000.0) + "K";
        }
        return NUMBER_FORMAT.format(amount);
    }
}
