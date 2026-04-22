package com.github.betafog.tempcmds;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;

public class Utils {

    private static DateTimeFormatter formatter;
    private static MiniMessageFormater componentsFormatter;

    static void setupComponents(TempCommands plugin) {
        try {
            Class.forName("net.kyori.adventure.text.minimessage.MiniMessage");
            componentsFormatter = new MiniMessageFormater();
        } catch (Exception e) {
            plugin.getLogger().severe("Вы используете слишком старую версию Minecraft, которая не поддерживает MiniMessage!");
            plugin.getLogger().severe("В будущих версиях плагина версии ниже 1.20.6 не будут поддерживаться!");
            plugin.getLogger().severe("После того, как поддержка старый версиях будет дропнута, вы не сможете");
            plugin.getLogger().severe("Получать обновление, новые функции и исправления багов!");
            plugin.getLogger().severe("Настоятельно рекомендуется обновиться на более новую версию! (1.21.11 или 26.1.2)");
        }
    }

    static void setupFormatter(Config config){
        formatter = new DateTimeFormatterBuilder()
                .appendPattern("[H'"+config.getHString()+"'][m'"+config.getMString()+"'][s'"+config.getSString()+"']")
                .parseDefaulting(ChronoField.YEAR, 1970)
                .parseDefaulting(ChronoField.MONTH_OF_YEAR, 1)
                .parseDefaulting(ChronoField.DAY_OF_MONTH, 1)
                .parseDefaulting(ChronoField.HOUR_OF_DAY, 0)
                .parseDefaulting(ChronoField.MINUTE_OF_HOUR, 0)
                .parseDefaulting(ChronoField.SECOND_OF_MINUTE, 0)
                .parseDefaulting(ChronoField.MILLI_OF_SECOND, 0)
                .toFormatter()
                .withResolverStyle(ResolverStyle.LENIENT);
    }

    public static long fromStringToMs(String formatted){
        try {
            return formatter.parse(formatted).getLong(ChronoField.MILLI_OF_DAY);
        } catch (Exception e) {
            return -1;
        }
    }

    public static void send(CommandSender player, String message, Object... placeholders){
        player.sendMessage(toComponent(message.formatted(placeholders)));
    }

    public static Component toComponent(String text){
        if (componentsFormatter != null) return componentsFormatter.format(text);
        else return LegacyComponentSerializer.legacy('§').deserialize(text);
    }
}
