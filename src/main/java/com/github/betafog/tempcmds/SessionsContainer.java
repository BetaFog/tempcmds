package com.github.betafog.tempcmds;

import com.github.betafog.tempcmds.sessions.FlySession;
import com.github.betafog.tempcmds.sessions.GMSession;
import com.github.betafog.tempcmds.sessions.GodSession;
import com.github.betafog.tempcmds.sessions.Session;
import lombok.Data;

@Data
public class SessionsContainer {

    private Session flySession = null;
    private Session godSession = null;
    private Session gmSession = null;
    private boolean modifiedByDB = false;

    public void addFlySession(Session session, long sessionStart) {
        if (flySession == null) flySession = session;
        else flySession = new FlySession(session.getHolder(), flySession.getEndTime() + (session.getEndTime() - sessionStart));
    }

    public void addGMSession(Session session, long sessionStart) {
        if (gmSession == null) gmSession = session;
        else gmSession = new GMSession(session.getHolder(), gmSession.getEndTime() + (session.getEndTime() - sessionStart));
    }

    public void addGodSession(Session session, long sessionStart) {
        if (godSession == null) godSession = session;
        else godSession = new GodSession(session.getHolder(), godSession.getEndTime() + (session.getEndTime() - sessionStart));
    }
}
