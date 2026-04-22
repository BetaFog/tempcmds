package com.github.betafog.tempcmds.sessions;

import org.bukkit.entity.Player;

public class FlySession extends Session{

    public FlySession(Player holder, long endTime) {
        super(holder, endTime);
    }

    @Override
    public void open() {
        getHolder().setAllowFlight(true);
        getHolder().setFlying(true);
    }

    @Override
    public void close() {
        getHolder().setFlying(false);
        getHolder().setAllowFlight(false);
    }
}
