package com.github.betafog.tempcmds;

import com.github.betafog.tempcmds.database.Database;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public record DBListener(TempCommands plugin, Database db) implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event){
        Player player = event.getPlayer();
        plugin.sessionsContainer().put(player.getUniqueId(), new SessionsContainer());
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
            SessionsContainer sessionsContainer = db.read(player);
            if (sessionsContainer != null) Bukkit.getScheduler().runTask(plugin, () -> {
                plugin.sessionsContainer().put(player.getUniqueId(), sessionsContainer);
                if (sessionsContainer.getFlySession() != null) sessionsContainer.getFlySession().open();
                if (sessionsContainer.getGmSession() != null) sessionsContainer.getGmSession().open();
                if (sessionsContainer.getGodSession() != null) sessionsContainer.getGodSession().open();
            });
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event){
        Player player = event.getPlayer();
        SessionsContainer sessionsContainer = plugin.sessionsContainer().remove(player.getUniqueId());
        Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> db.write(player, sessionsContainer));
    }
}
