package org.kylan1940.servertimeline;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.kylan1940.servertimeline.command.TimelineCommand;
import org.kylan1940.servertimeline.command.TimelineTabCompleter;
import org.kylan1940.servertimeline.listener.BlockEventListener;
import org.kylan1940.servertimeline.listener.EntityEventListener;
import org.kylan1940.servertimeline.listener.ItemEventListener;
import org.kylan1940.servertimeline.listener.PlayerEventListener;
import org.kylan1940.servertimeline.queue.EventQueue;
import org.kylan1940.servertimeline.storage.SQLiteStorage;
import org.kylan1940.servertimeline.timeline.TimelineManager;
import org.kylan1940.servertimeline.utils.ConfigUpdater;

public final class ServerTimeline extends JavaPlugin {

    private static ServerTimeline instance;

    private SQLiteStorage storage;
    private TimelineManager timelineManager;
    private EventQueue eventQueue;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        ConfigUpdater.update(this);

        storage = new SQLiteStorage(this);
        storage.initialize();

        if (getConfig().getBoolean("retention.enabled", false)) {
            int retentionDays = getConfig().getInt("retention.days", 30);
            storage.deleteOldEvents(retentionDays);
        }
        int queueSize = getConfig().getInt("performance.queue-size", 1000);
        eventQueue = new EventQueue(this, storage, queueSize);
        eventQueue.start();

        timelineManager = new TimelineManager(storage, eventQueue);

        Bukkit.getPluginManager().registerEvents(new PlayerEventListener(this), this);
        Bukkit.getPluginManager().registerEvents(new BlockEventListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ItemEventListener(this), this);
        Bukkit.getPluginManager().registerEvents(new EntityEventListener(this), this);
        Bukkit.getPluginManager().registerEvents(new EntityEventListener(this), this);

        getCommand("timeline").setExecutor(new TimelineCommand(this));
        getCommand("timeline").setTabCompleter(new TimelineTabCompleter(this));

        getLogger().info("ServerTimeline has been enabled!");
    }

    @Override
    public void onDisable() {
        if (eventQueue != null) {
            eventQueue.shutdown();
        }
        if (storage != null) {
            storage.close();
        }
        getLogger().info("ServerTimeline has been disabled!");

        instance = null;
    }

    public static ServerTimeline getInstance() {
        return instance;
    }

    public TimelineManager getTimelineManager() {
        return timelineManager;
    }

    public SQLiteStorage getStorage() {
        return storage;
    }
}