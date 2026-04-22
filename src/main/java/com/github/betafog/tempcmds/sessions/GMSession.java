package com.github.betafog.tempcmds.sessions;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;

public class GMSession extends Session{

    public GMSession(Player holder, long endTime) {
        super(holder, endTime);
    }

    @Override
    public void open() {
        getHolder().setGameMode(GameMode.CREATIVE);
    }

    @Override
    public void close() {
        getHolder().setGameMode(GameMode.SURVIVAL);
    }
}
