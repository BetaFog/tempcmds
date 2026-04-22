package com.github.betafog.tempcmds;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@RequiredArgsConstructor
public class CommandHandler implements CommandExecutor, TabCompleter {

    private final TempCommands plugin;
    private final Config config;

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if (!(sender.hasPermission("tempcmd."+label+".use"))) {
            sender.sendMessage(config.getNoPermissionsMessage());
            return false;
        }
        if (args.length < 2){
            Utils.send(sender, config.getUsageMessage(), label);
            return false;
        }
        Player receiver = Bukkit.getPlayer(args[0]);
        if (receiver == null) {
            sender.sendMessage(config.getPlayerNotFoundMessage());
            return false;
        }
        if (receiver.equals(sender)) {
            sender.sendMessage(config.getPlayerEqualsSenderMessage());
            return false;
        }
        long ms = Utils.fromStringToMs(args[1]);
        if (ms <= 1000) {
            sender.sendMessage(config.getIncorrectMsMessage());
            return false;
        }
        long max = 0;
        if (!sender.hasPermission("tempcmd."+label+".unlimited")) {
            for (String perm : config.getPermissions().keySet())
                if (sender.hasPermission(perm.replace("?", label)))
                    max = Math.max(max, config.getPermissions().getLong(perm));
        } else max = Long.MAX_VALUE;
        if (ms > max) {
            sender.sendMessage(config.getOverLimitMessage());
            return false;
        }
        switch (label) {
            case "givefly" -> {
                plugin.giveFly(receiver, sender.getName(), ms);
                if (args.length < 3 || !args[2].equals("-s") || !sender.hasPermission("tempcmd.silent")){
                    Utils.send(receiver, config.getFlyGotMessage(), sender.getName(), args[1]);
                }
                sender.sendMessage(config.getFlyGivenSuccessMessage());
            }
            case "givegm" -> {
                plugin.giveGM(receiver, sender.getName(), ms);
                if (args.length < 3 || !args[2].equals("-s") || !sender.hasPermission("tempcmd.silent")){
                    Utils.send(receiver, config.getGmGotMessage(), sender.getName(), args[1]);
                }
                sender.sendMessage(config.getGmGivenSuccessMessage());
            }
            case "givegod" -> {
                plugin.giveGod(receiver, sender.getName(), ms);
                if (args.length < 3 || !args[2].equals("-s") || !sender.hasPermission("tempcmd.silent")){
                    Utils.send(receiver, config.getGodGotMessage(), sender.getName(), args[1]);
                }
                sender.sendMessage(config.getGodGivenSuccessMessage());
            }
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command cmd, @NotNull String label, @NotNull String[] args) {
        if ((args.length == 2 && !args[0].isEmpty()) || (args.length >= 3 && args[1].isEmpty())) return config.getTimesTC();
        else return null;
    }
}
