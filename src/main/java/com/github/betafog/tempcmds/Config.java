package com.github.betafog.tempcmds;

import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.ConfigurationSection;

@Getter
public class Config extends ConfigLoader {

    private final boolean mySQLEnabled = read().getBoolean("my-sql.enabled");
    private final String mySQLUrl = read().getString("my-sql.url");
    private final String mySQLUser = read().getString("my-sql.user");
    private final String mySQLPassword = read().getString("my-sql.password");
    private final String mySQLTable = read().getString("my-sql.table");

    private final String hString = read().getString("format.h");
    private final String mString = read().getString("format.m");
    private final String sString = read().getString("format.s");

    private final Object2LongMap<String> permissions = new Object2LongOpenHashMap<>();
    private final ObjectList<String> timesTC = ObjectArrayList.wrap(read().getStringList("tab-complete").toArray(new String[]{}));

    private final Component noPermissionsMessage = Utils.toComponent(read().getString("messages.no-permission"));
    private final Component playerNotFoundMessage = Utils.toComponent(read().getString("messages.player-not-found"));
    private final Component playerEqualsSenderMessage = Utils.toComponent(read().getString("messages.player-equals-sender"));
    private final Component incorrectMsMessage = Utils.toComponent(read().getString("messages.incorrect-ms"));
    private final Component overLimitMessage = Utils.toComponent(read().getString("messages.over-limit"));

    private final Component flyGivenSuccessMessage = Utils.toComponent(read().getString("messages.fly-given"));
    private final Component gmGivenSuccessMessage = Utils.toComponent(read().getString("messages.gm-given"));
    private final Component godGivenSuccessMessage = Utils.toComponent(read().getString("messages.god-given"));

    private final String flyGotMessage = read().getString("messages.fly-got");
    private final String gmGotMessage = read().getString("messages.gm-got");
    private final String godGotMessage = read().getString("messages.god-got");
    private final String usageMessage = read().getString("messages.usage");

    private final int updateDelay = read().getInt("update-delay");

    Config(TempCommands plugin) {
        super(plugin);
        ConfigurationSection permissionsSection = read().getConfigurationSection("permissions");
        for (String key : permissionsSection.getKeys(false)){
            permissions.put("tempcmd.?.max."+key, permissionsSection.getLong(key));
        }
        close();
    }
}
