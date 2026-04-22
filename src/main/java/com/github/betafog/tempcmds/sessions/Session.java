package com.github.betafog.tempcmds.sessions;

import lombok.Data;
import org.bukkit.entity.Player;

@Data
public abstract class Session {

    private final Player holder;
    private final long endTime;

    public abstract void open();

    public abstract void close();
}
