package com.github.betafog.tempcmds;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class ConfigLoader {

    private FileConfiguration config;

    ConfigLoader(TempCommands plugin) {
        File file = new File(plugin.getDataFolder(), "config.yml");
        if (!file.exists()) plugin.saveResource("config.yml", false);
        config = YamlConfiguration.loadConfiguration(file);
    }

    protected final void close(){
        config = null;
    }

    protected FileConfiguration read(){
        return config;
    }
}
