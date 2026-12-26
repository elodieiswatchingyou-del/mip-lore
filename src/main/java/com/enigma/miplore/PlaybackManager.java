package com.enigma.miplore;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class PlaybackManager {

    private final MiPLorePlugin plugin;
    private final Map<UUID, BukkitTask> activeTasks = new HashMap<>();

    public PlaybackManager(MiPLorePlugin plugin) {
        this.plugin = plugin;
    }

    public void start(Player player, String scriptName) {
        stop(player);

        List<Map<?, ?>> entries = plugin.getConfig().getMapList("scripts." + scriptName);
        if (entries.isEmpty()) {
            player.sendMessage(Component.text("没有找到这段播放内容，请检查 config.yml。", NamedTextColor.RED));
            return;
        }

        player.sendMessage(Component.text("—— 播放开始 ——", NamedTextColor.DARK_GRAY)
                .decorate(TextDecoration.ITALIC));

        BukkitRunnable runnable = new BukkitRunnable() {
            private int index = 0;
            private int waitTicks = 0;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    activeTasks.remove(player.getUniqueId());
                    cancel();
                    return;
                }

                if (waitTicks > 0) {
                    waitTicks--;
                    return;
                }

                if (index >= entries.size()) {
                    activeTasks.remove(player.getUniqueId());
                    player.sendMessage(Component.text("—— 播放结束 ——", NamedTextColor.DARK_GRAY)
                            .decorate(TextDecoration.ITALIC));
                    cancel();
                    return;
                }

                Map<?, ?> entry = entries.get(index++);
                sendEntry(player, entry);
                Object delayValue = entry.get("delay");
                waitTicks = delayValue instanceof Number number
                        ? Math.max(0, number.intValue())
                        : 40;
            }
        };

        BukkitTask task = runnable.runTaskTimer(plugin, 1L, 1L);
        activeTasks.put(player.getUniqueId(), task);
    }

    public boolean stop(Player player) {
        BukkitTask task = activeTasks.remove(player.getUniqueId());
        if (task == null) {
            return false;
        }
        task.cancel();
        return true;
    }

    public void stopAll() {
        for (BukkitTask task : activeTasks.values()) {
            task.cancel();
        }
        activeTasks.clear();
    }

    private void sendEntry(Player player, Map<?, ?> entry) {
        String type = stringValue(entry.get("type"), "body");
        String text = stringValue(entry.get("text"), "");
        String speaker = stringValue(entry.get("speaker"), "");

        switch (type) {
            case "dialogue" -> {
                NamedTextColor nameColor = speaker.equals("市长")
                        ? NamedTextColor.GOLD
                        : NamedTextColor.AQUA;
                player.sendMessage(
                        Component.text(speaker + "：", nameColor).decorate(TextDecoration.BOLD)
                                .append(Component.text(text, NamedTextColor.WHITE))
                );
            }
            case "title" -> player.sendMessage(Component.text(text, NamedTextColor.GOLD)
                    .decorate(TextDecoration.BOLD));
            case "meta" -> player.sendMessage(Component.text(text, NamedTextColor.GRAY)
                    .decorate(TextDecoration.ITALIC));
            case "section" -> player.sendMessage(Component.text(text, NamedTextColor.AQUA)
                    .decorate(TextDecoration.BOLD));
            case "emphasis" -> player.sendMessage(Component.text(text, NamedTextColor.YELLOW)
                    .decorate(TextDecoration.ITALIC));
            case "noise" -> player.sendMessage(Component.text(text, NamedTextColor.DARK_GRAY)
                    .decorate(TextDecoration.ITALIC));
            default -> player.sendMessage(Component.text(text, NamedTextColor.WHITE));
        }
    }

    private String stringValue(Object value, String fallback) {
        return value == null ? fallback : String.valueOf(value);
    }
}
