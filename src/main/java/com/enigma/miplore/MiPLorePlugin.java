package com.enigma.miplore;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MiPLorePlugin extends JavaPlugin implements CommandExecutor, TabCompleter {

    private PlaybackManager playbackManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        playbackManager = new PlaybackManager(this);

        if (getCommand("mipplay") != null) {
            getCommand("mipplay").setExecutor(this);
            getCommand("mipplay").setTabCompleter(this);
        }

        getLogger().info("MiP-Lore enabled.");
    }

    @Override
    public void onDisable() {
        if (playbackManager != null) {
            playbackManager.stopAll();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length != 1) {
            sender.sendMessage("§c用法：/mipplay <mayor|paradise|stop|reload>");
            return true;
        }

        String action = args[0].toLowerCase(Locale.ROOT);

        if (action.equals("reload")) {
            if (!sender.hasPermission("miplore.admin")) {
                sender.sendMessage("§c你没有权限执行此操作。");
                return true;
            }
            reloadConfig();
            sender.sendMessage("§aMiP-Lore 配置已重新加载。");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§c请在游戏内执行此命令。");
            return true;
        }

        if (action.equals("stop")) {
            if (playbackManager.stop(player)) {
                player.sendMessage("§7已停止当前播放。");
            } else {
                player.sendMessage("§7当前没有正在播放的内容。");
            }
            return true;
        }

        if (!action.equals("mayor") && !action.equals("paradise")) {
            player.sendMessage("§c未知内容。可用：mayor、paradise、stop、reload");
            return true;
        }

        playbackManager.start(player, action);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }

        List<String> choices = new ArrayList<>(List.of("mayor", "paradise", "stop"));
        if (sender.hasPermission("miplore.admin")) {
            choices.add("reload");
        }

        String prefix = args[0].toLowerCase(Locale.ROOT);
        return choices.stream().filter(value -> value.startsWith(prefix)).toList();
    }
}
