package org.kylan1940.servertimeline.listener;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.kylan1940.servertimeline.ServerTimeline;
import org.kylan1940.servertimeline.timeline.EventType;
import org.kylan1940.servertimeline.timeline.TimelineEvent;

public class BlockEventListener implements Listener {

    private final ServerTimeline plugin;

    public BlockEventListener(ServerTimeline plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {

        Player player = event.getPlayer();
        Block block = event.getBlock();

        boolean isOre = block.getType().name().endsWith("_ORE") || block.getType().name().equals("ANCIENT_DEBRIS");

        if (isOre) {

            if (!plugin.getConfig().getBoolean("logging.block.ore_break", true)) {
                return;
            }

            TimelineEvent timelineEvent = new TimelineEvent(
                    System.currentTimeMillis(),
                    EventType.ORE_BREAK,
                    player.getUniqueId(),
                    player.getName(),
                    block.getWorld().getName(),
                    block.getX(),
                    block.getY(),
                    block.getZ(),
                    block.getType().name()
            );

            plugin.getTimelineManager().record(timelineEvent);
            return;
        }

        if (!plugin.getConfig().getBoolean("logging.block.break", true)) {
            return;
        }

        TimelineEvent timelineEvent = new TimelineEvent(
                System.currentTimeMillis(),
                EventType.BLOCK_BREAK,
                player.getUniqueId(),
                player.getName(),
                block.getWorld().getName(),
                block.getX(),
                block.getY(),
                block.getZ(),
                block.getType().name()
        );

        plugin.getTimelineManager().record(timelineEvent);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (!plugin.getConfig().getBoolean("logging.block.place", true)) {
            return;
        }

        Player player = event.getPlayer();
        Block block = event.getBlockPlaced();

        TimelineEvent timelineEvent = new TimelineEvent(
                System.currentTimeMillis(),
                EventType.BLOCK_PLACE,
                player.getUniqueId(),
                player.getName(),
                block.getWorld().getName(),
                block.getX(),
                block.getY(),
                block.getZ(),
                block.getType().name()
        );

        plugin.getTimelineManager().record(timelineEvent);
    }
}