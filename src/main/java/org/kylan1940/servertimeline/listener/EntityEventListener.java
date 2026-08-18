package org.kylan1940.servertimeline.listener;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.kylan1940.servertimeline.ServerTimeline;
import org.kylan1940.servertimeline.timeline.EventType;
import org.kylan1940.servertimeline.timeline.TimelineEvent;

public class EntityEventListener implements Listener {

    private final ServerTimeline plugin;

    public EntityEventListener(ServerTimeline plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();

        Player player = entity.getKiller();

        if (player == null) {
            return;
        }

        boolean boss = isBoss(entity);

        if (boss) {
            if (!plugin.getConfig().getBoolean("logging.entity.boss-kill", true)) {
                return;
            }
        } else {
            if (!plugin.getConfig().getBoolean("logging.entity.kill", false)) {
                return;
            }
        }

        EventType type = boss ? EventType.BOSS_KILL : EventType.ENTITY_KILL;

        TimelineEvent timelineEvent = new TimelineEvent(
                System.currentTimeMillis(),
                type,
                player.getUniqueId(),
                player.getName(),
                entity.getWorld().getName(),
                entity.getLocation().getBlockX(),
                entity.getLocation().getBlockY(),
                entity.getLocation().getBlockZ(),
                entity.getType().name()
        );

        plugin.getTimelineManager().record(timelineEvent);
    }

    private boolean isBoss(LivingEntity entity) {
        return switch (entity.getType()) {
            case ENDER_DRAGON, WITHER, WARDEN, ELDER_GUARDIAN -> true;
            default -> false;
        };
    }
}