package com.github.betafog.tempcmds.database;

import com.github.betafog.tempcmds.SessionsContainer;
import com.github.betafog.tempcmds.TempCommands;
import org.bukkit.entity.Player;

import java.util.logging.Logger;

public interface Database {

    SessionsContainer read(Player player);

    void write(Player player, SessionsContainer value);

    void close();

    static void throwError(Exception e){
        Logger logger = TempCommands.getInstance().getLogger();
        logger.severe(e.getMessage());
        for (StackTraceElement element : e.getStackTrace()) {
            logger.severe(element.toString());
        }
    }
}
