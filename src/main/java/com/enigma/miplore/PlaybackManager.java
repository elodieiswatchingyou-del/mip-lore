package com.enigma.miplore;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class PlaybackManager {

    private final MiPLorePlugin plugin;
    private BukkitTask activeTask;
    private Player playbackSource;

    public PlaybackManager(MiPLorePlugin plugin) {
        this.plugin = plugin;
    }

    public void start(Player player, String scriptName) {
        stopAll();
        playbackSource = player;

        List<Map<?, ?>> entries = plugin.getConfig().getMapList("scripts." + scriptName);
        if (entries.isEmpty()) {
            broadcast(Component.text("没有找到这段播放内容，请检查 config.yml。", NamedTextColor.RED));
            return;
        }

        broadcast(Component.text("—— 播放开始 ——", NamedTextColor.DARK_GRAY)
                .decorate(TextDecoration.ITALIC));

        BukkitRunnable runnable = new BukkitRunnable() {
            private int index = 0;
            private int waitTicks = 0;

            @Override
            public void run() {
                if (waitTicks > 0) {
                    waitTicks--;
                    return;
                }

                if (index >= entries.size()) {
                    broadcast(Component.text("—— 播放结束 ——", NamedTextColor.DARK_GRAY)
                            .decorate(TextDecoration.ITALIC));
                    activeTask = null;
                    playbackSource = null;
                    cancel();
                    return;
                }

                Map<?, ?> entry = entries.get(index++);
                sendEntry(entry);
                Object delayValue = entry.get("delay");
                int configuredDelay = delayValue instanceof Number number
                        ? Math.max(0, number.intValue())
                        : 40;
                // Add a short pause between dialogue turns so each speaker has room to breathe.
                waitTicks = configuredDelay + ("dialogue".equals(stringValue(entry.get("type"), "body")) ? 20 : 0);
            }
        };

        activeTask = runnable.runTaskTimer(plugin, 1L, 1L);
    }

    public boolean stop(Player player) {
        if (activeTask == null) return false;
        activeTask.cancel();
        activeTask = null;
        playbackSource = null;
        return true;
    }

    public void stopAll() {
        if (activeTask != null) {
            activeTask.cancel();
            activeTask = null;
        }
        playbackSource = null;
    }

    private void sendEntry(Map<?, ?> entry) {
        String type = stringValue(entry.get("type"), "body");
        String text = stringValue(entry.get("text"), "");
        String speaker = stringValue(entry.get("speaker"), "");

        switch (type) {
            case "dialogue" -> {
                NamedTextColor nameColor = speaker.equals("市长")
                        ? NamedTextColor.GOLD
                        : NamedTextColor.AQUA;
                broadcast(
                        Component.text(speaker + "：", nameColor).decorate(TextDecoration.BOLD)
                                .append(Component.text(text, nameColor))
                );
            }
            case "title" -> broadcast(Component.text(text, NamedTextColor.GOLD)
                    .decorate(TextDecoration.BOLD));
            case "meta" -> broadcast(Component.text(text, NamedTextColor.GRAY)
                    .decorate(TextDecoration.ITALIC));
            case "section" -> broadcast(Component.text(text, NamedTextColor.AQUA)
                    .decorate(TextDecoration.BOLD));
            case "emphasis" -> broadcast(Component.text(text, NamedTextColor.YELLOW)
                    .decorate(TextDecoration.ITALIC));
            case "noise" -> broadcast(Component.text(text, NamedTextColor.DARK_GRAY)
                    .decorate(TextDecoration.ITALIC));
            default -> broadcast(Component.text(text, NamedTextColor.WHITE));
        }
    }

    private String stringValue(Object value, String fallback) {
        return value == null ? fallback : String.valueOf(value);
    }

    private void broadcast(Component message) {
        if (playbackSource != null && playbackSource.isOnline()) {
            Plugin chatLimit = Bukkit.getPluginManager().getPlugin("MiP-ChatLimit");
            if (chatLimit != null && chatLimit.isEnabled()) {
                try {
                    Method method = chatLimit.getClass().getMethod("broadcastNear", Player.class, Component.class);
                    method.invoke(chatLimit, playbackSource, message);
                    return;
                } catch (ReflectiveOperationException exception) {
                    plugin.getLogger().warning("Could not use MiP-ChatLimit integration; applying the default 100-block range.");
                    var origin = playbackSource.getLocation();
                    for (Player online : Bukkit.getOnlinePlayers()) {
                        if (origin.getWorld() != null
                                && origin.getWorld().equals(online.getWorld())
                                && origin.distanceSquared(online.getLocation()) <= 10000.0) {
                            online.sendMessage(message);
                        }
                    }
                    return;
                }
            }
        }

        for (Player online : Bukkit.getOnlinePlayers()) {
            online.sendMessage(message);
        }
    }
}
