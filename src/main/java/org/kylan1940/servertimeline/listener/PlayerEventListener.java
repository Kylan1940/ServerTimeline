package org.kylan1940.servertimeline.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.kylan1940.servertimeline.ServerTimeline;
import org.kylan1940.servertimeline.timeline.EventType;
import org.kylan1940.servertimeline.timeline.TimelineEvent;

public class PlayerEventListener implements Listener {

    private final ServerTimeline plugin;

    public PlayerEventListener(ServerTimeline plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        if (!plugin.getConfig().getBoolean("logging.player.join", true)) {
            return;
        }

        Player player = event.getPlayer();

        TimelineEvent timelineEvent = new TimelineEvent(
                System.currentTimeMillis(),
                EventType.PLAYER_JOIN,
                player.getUniqueId(),
                player.getName(),
                player.getWorld().getName(),
                player.getLocation().getBlockX(),
                player.getLocation().getBlockY(),
                player.getLocation().getBlockZ(),
                null
        );

        plugin.getTimelineManager().record(timelineEvent);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        if (!plugin.getConfig().getBoolean("logging.player.quit", true)) {
            return;
        }

        Player player = event.getPlayer();

        TimelineEvent timelineEvent = new TimelineEvent(
                System.currentTimeMillis(),
                EventType.PLAYER_QUIT,
                player.getUniqueId(),
                player.getName(),
                player.getWorld().getName(),
                player.getLocation().getBlockX(),
                player.getLocation().getBlockY(),
                player.getLocation().getBlockZ(),
                null
        );

        plugin.getTimelineManager().record(timelineEvent);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDeath(PlayerDeathEvent event) {
        if (!plugin.getConfig().getBoolean("logging.player.death", true)) {
            return;
        }

        Player player = event.getPlayer();

        String data = event.getDeathMessage();

        TimelineEvent timelineEvent = new TimelineEvent(
                System.currentTimeMillis(),
                EventType.PLAYER_DEATH,
                player.getUniqueId(),
                player.getName(),
                player.getWorld().getName(),
                player.getLocation().getBlockX(),
                player.getLocation().getBlockY(),
                player.getLocation().getBlockZ(),
                data
        );

        plugin.getTimelineManager().record(timelineEvent);
    }
}