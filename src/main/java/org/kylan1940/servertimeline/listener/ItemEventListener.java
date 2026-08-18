package org.kylan1940.servertimeline.listener;

import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.ItemStack;
import org.kylan1940.servertimeline.ServerTimeline;
import org.kylan1940.servertimeline.timeline.EventType;
import org.kylan1940.servertimeline.timeline.TimelineEvent;
import org.bukkit.event.player.PlayerDropItemEvent;

public class ItemEventListener implements Listener {

    private final ServerTimeline plugin;

    public ItemEventListener(ServerTimeline plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!plugin.getConfig().getBoolean("logging.item.pickup", false)) {
            return;
        }

        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        Item item = event.getItem();
        ItemStack itemStack = item.getItemStack();

        TimelineEvent timelineEvent = new TimelineEvent(
                System.currentTimeMillis(),
                EventType.ITEM_PICKUP,
                player.getUniqueId(),
                player.getName(),
                player.getWorld().getName(),
                player.getLocation().getBlockX(),
                player.getLocation().getBlockY(),
                player.getLocation().getBlockZ(),
                itemStack.getType().name() + ":" + itemStack.getAmount()
        );

        plugin.getTimelineManager().record(timelineEvent);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (!plugin.getConfig().getBoolean("logging.item.drop", false)) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack itemStack = event.getItemDrop().getItemStack();

        TimelineEvent timelineEvent = new TimelineEvent(
                System.currentTimeMillis(),
                EventType.ITEM_DROP,
                player.getUniqueId(),
                player.getName(),
                player.getWorld().getName(),
                player.getLocation().getBlockX(),
                player.getLocation().getBlockY(),
                player.getLocation().getBlockZ(),
                itemStack.getType().name() + ":" + itemStack.getAmount()
        );

        plugin.getTimelineManager().record(timelineEvent);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCraft(CraftItemEvent event) {
        if (!plugin.getConfig().getBoolean("logging.item.craft", false)) {
            return;
        }

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        ItemStack result = event.getRecipe().getResult();

        TimelineEvent timelineEvent = new TimelineEvent(
                System.currentTimeMillis(),
                EventType.ITEM_CRAFT,
                player.getUniqueId(),
                player.getName(),
                player.getWorld().getName(),
                player.getLocation().getBlockX(),
                player.getLocation().getBlockY(),
                player.getLocation().getBlockZ(),
                result.getType().name() + ":" + result.getAmount()
        );

        plugin.getTimelineManager().record(timelineEvent);
    }
}