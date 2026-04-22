package com.github.betafog.tempcmds.sessions;

import org.bukkit.entity.Player;

public class GodSession extends Session{

    public GodSession(Player holder, long endTime) {
        super(holder, endTime);
    }

    @Override
    public void open() {
        getHolder().setInvulnerable(true);
    }

    @Override
    public void close() {
        getHolder().setInvulnerable(false);
    }
}
