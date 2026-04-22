package com.github.betafog.tempcmds.database;

import com.github.betafog.tempcmds.SessionsContainer;
import com.github.betafog.tempcmds.TempCommands;
import com.github.betafog.tempcmds.sessions.FlySession;
import com.github.betafog.tempcmds.sessions.GMSession;
import com.github.betafog.tempcmds.sessions.GodSession;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;

public class YAML implements Database{

    private final File folder;

    public YAML(TempCommands plugin) {
        folder = new File(plugin.getDataFolder(), "data");
        if (!folder.exists()) folder.mkdirs();
    }

    @Override
    public SessionsContainer read(Player player) {
        File file = new File(folder, player.getUniqueId().toString());
        if (!file.exists()) return null;
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        SessionsContainer sessionsContainer = new SessionsContainer();
        long now = System.currentTimeMillis();
        long flyMs = config.getLong("fly", 0);
        long gmMs = config.getLong("gm", 0);
        long godMs = config.getLong("god", 0);
        sessionsContainer.setFlySession(flyMs == 0 ? null : new FlySession(player, now + flyMs));
        sessionsContainer.setGmSession(gmMs == 0 ? null : new GMSession(player, now + gmMs));
        sessionsContainer.setGodSession(godMs == 0 ? null : new GodSession(player, now + godMs));
        sessionsContainer.setModifiedByDB(true);
        return sessionsContainer;
    }

    @Override
    public void write(Player player, SessionsContainer value) {
        File file = new File(folder, player.getUniqueId().toString());
        if (!file.exists()) {
            try {
                file.createNewFile();
            } catch (IOException e) {
                Database.throwError(e);
            }
        }
        long now = System.currentTimeMillis();
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        config.set("fly", value.getFlySession() == null ? 0 : value.getFlySession().getEndTime() - now);
        config.set("gm", value.getGmSession() == null ? 0 : value.getGmSession().getEndTime() - now);
        config.set("god", value.getGodSession() == null ? 0 :  value.getGodSession().getEndTime() - now);
        try {
            config.save(file);
        } catch (IOException e) {
            Database.throwError(e);
        }
    }

    @Override
    public void close() {}
}
