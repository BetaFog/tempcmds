package com.github.betafog.tempcmds.database;

import com.github.betafog.tempcmds.Config;
import com.github.betafog.tempcmds.SessionsContainer;
import com.github.betafog.tempcmds.sessions.FlySession;
import com.github.betafog.tempcmds.sessions.GMSession;
import com.github.betafog.tempcmds.sessions.GodSession;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.bukkit.entity.Player;

import java.sql.*;

public class MySQL implements Database{

    private final HikariDataSource dataSource;
    private final Connection connection;

    private final String selectSQL;
    private final String insertSQL;
    private final String updateSQL;

    public MySQL(Config config) {
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setJdbcUrl(config.getMySQLUrl());
        hikariConfig.setUsername(config.getMySQLUser());
        hikariConfig.setPassword(config.getMySQLPassword());
        dataSource = new HikariDataSource(hikariConfig);
        try {
            connection = dataSource.getConnection();
            selectSQL = "SELECT * FROM " + config.getMySQLTable() + " WHERE uid = ?";
            insertSQL = "INSERT INTO " + config.getMySQLTable() + " (uid, fly, gm, god) VALUES (?, ?, ?, ?)";
            updateSQL = "UPDATE " + config.getMySQLTable() + " SET fly = ?, gm = ?, god = ? WHERE uid = ?";
            Statement statement = connection.createStatement();
            statement.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS "+config.getMySQLTable()+" (uid VARCHAR(200, fly BIGINT, gm BIGINT, god BIGINT, PRIMARY KEY (uid) );");
            statement.close();
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось инициализировать базу данных (MySQL). У вас точно создана база данных, указанная в конфиге?");
        }
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            Database.throwError(e);
        }
        dataSource.close();
    }

    @Override
    public SessionsContainer read(Player player) {
        long now = System.currentTimeMillis();
        try {
            PreparedStatement statement = connection.prepareStatement(selectSQL);
            statement.setString(1, player.getUniqueId().toString());
            ResultSet resultSet = statement.executeQuery();
            if (resultSet == null || !resultSet.next()) return null;
            SessionsContainer sessionsContainer = new SessionsContainer();
            long flyMs = resultSet.getLong("fly");
            long gmMs = resultSet.getLong("gm");
            long godMs = resultSet.getLong("god");
            sessionsContainer.setFlySession(flyMs == 0 ? null : new FlySession(player, now + flyMs));
            sessionsContainer.setGmSession(gmMs == 0 ? null : new GMSession(player, now + gmMs));
            sessionsContainer.setGodSession(godMs == 0 ? null : new GodSession(player, now + godMs));
            sessionsContainer.setModifiedByDB(true);
            statement.close();
            return sessionsContainer;
        } catch (SQLException e) {
            Database.throwError(e);
        }
        return null;
    }

    @Override
    public void write(Player player, SessionsContainer value) {
        long now = System.currentTimeMillis();
        try {
            PreparedStatement statement;
            if (value.isModifiedByDB()) {
                statement = connection.prepareStatement(updateSQL);
                statement.setLong(1, value.getFlySession() == null ? 0 : value.getFlySession().getEndTime() - now);
                statement.setLong(2, value.getGmSession() == null ? 0 : value.getGmSession().getEndTime() - now);
                statement.setLong(3, value.getGodSession() == null ? 0 : value.getGodSession().getEndTime() - now);
                statement.setString(4, player.getUniqueId().toString());
            } else {
                statement = connection.prepareStatement(insertSQL);
                statement.setString(1, player.getUniqueId().toString());
                statement.setLong(2, value.getFlySession() == null ? 0 : value.getFlySession().getEndTime() - now);
                statement.setLong(3, value.getGmSession() == null ? 0 : value.getGmSession().getEndTime() - now);
                statement.setLong(4, value.getGodSession() == null ? 0 : value.getGodSession().getEndTime() - now);
            }
            statement.executeUpdate();
            statement.close();
        } catch (SQLException e) {
            Database.throwError(e);
        }
    }
}
