package com.github.betafog.tempcmds;

import com.github.betafog.tempcmds.database.Database;
import com.github.betafog.tempcmds.database.MySQL;
import com.github.betafog.tempcmds.database.YAML;
import com.github.betafog.tempcmds.sessions.FlySession;
import com.github.betafog.tempcmds.sessions.GMSession;
import com.github.betafog.tempcmds.sessions.GodSession;
import com.github.betafog.tempcmds.sessions.Session;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class TempCommands extends JavaPlugin {

    @Getter private static TempCommands instance;

    private final Object2ObjectMap<UUID, SessionsContainer> sessions = new Object2ObjectOpenHashMap<>();

    private Database database;

    public void onEnable(){
        instance = this;
        Utils.setupComponents(this);
        Config config = new Config(this);
        Utils.setupFormatter(config);
        if (config.isMySQLEnabled()) database = new MySQL(config);
        else database = new YAML(this);
        getServer().getPluginManager().registerEvents(new DBListener(this, database), this);
        CommandHandler commandHandler = new CommandHandler(this, config);
        getCommand("givefly").setExecutor(commandHandler);
        getCommand("givefly").setTabCompleter(commandHandler);
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            long now = System.currentTimeMillis();
            for (SessionsContainer sessionsContainer : sessions.values()) {
                if (sessionsContainer.getFlySession() != null && now > sessionsContainer.getFlySession().getEndTime()) {
                    sessionsContainer.getFlySession().close();
                    sessionsContainer.setFlySession(null);
                }
                if (sessionsContainer.getGmSession() != null && now > sessionsContainer.getGmSession().getEndTime()) {
                    sessionsContainer.getGmSession().close();
                    sessionsContainer.setGmSession(null);
                }
                if (sessionsContainer.getGodSession() != null && now > sessionsContainer.getGodSession().getEndTime()) {
                    sessionsContainer.getGodSession().close();
                    sessionsContainer.setGodSession(null);
                }
            }
        }, config.getUpdateDelay(), config.getUpdateDelay());
    }

    public void onDisable(){
        for (Player player : Bukkit.getOnlinePlayers()){
            SessionsContainer sessionsContainer = sessions.get(player.getUniqueId());
            database.write(player, sessionsContainer);
        }
        database.close();
    }

    public void giveFly(Player receiver, String sender, long ms){
        long now = doAssertsAndReturnCurrentTime(receiver, sender, ms);
        Session session = new FlySession(receiver, now + ms);
        sessions.get(receiver.getUniqueId()).addFlySession(session, now);
        session.open();
    }

    public void giveGM(Player receiver, String sender, long ms){
        long now = doAssertsAndReturnCurrentTime(receiver, sender, ms);
        Session session = new GMSession(receiver, now + ms);
        sessions.get(receiver.getUniqueId()).addGMSession(session, now);
        session.open();
    }

    public void giveGod(Player receiver, String sender, long ms){
        long now = doAssertsAndReturnCurrentTime(receiver, sender, ms);
        Session session = new GodSession(receiver, now + ms);
        sessions.get(receiver.getUniqueId()).addGodSession(session, now);
        session.open();
    }

    public void resetFlySession(Player player) {
        SessionsContainer sessionsContainer = sessions.get(player.getUniqueId());
        sessionsContainer.getFlySession().close();
        sessionsContainer.setFlySession(null);
    }

    public void resetGMSession(Player player) {
        SessionsContainer sessionsContainer = sessions.get(player.getUniqueId());
        sessionsContainer.getGmSession().close();
        sessionsContainer.setGmSession(null);
    }

    public void resetGodSession(Player player) {
        SessionsContainer sessionsContainer = sessions.get(player.getUniqueId());
        sessionsContainer.getGodSession().close();
        sessionsContainer.setGodSession(null);
    }

    private long doAssertsAndReturnCurrentTime(Player receiver, String sender, long ms) {
        assert receiver != null;
        assert sender != null && !sender.isEmpty();
        assert ms > 50;
        return System.currentTimeMillis();
    }

    protected Object2ObjectMap<UUID, SessionsContainer> sessionsContainer(){
        return sessions;
    }
}
