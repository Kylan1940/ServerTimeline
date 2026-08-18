package org.kylan1940.servertimeline.queue;

import org.bukkit.plugin.java.JavaPlugin;
import org.kylan1940.servertimeline.storage.Storage;
import org.kylan1940.servertimeline.timeline.TimelineEvent;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class EventQueue {

    private final JavaPlugin plugin;
    private final Storage storage;
    private final ArrayBlockingQueue<TimelineEvent> queue;

    private ExecutorService executor;
    private volatile boolean accepting = true;

    public EventQueue(
            JavaPlugin plugin,
            Storage storage,
            int queueSize
    ) {
        this.plugin = plugin;
        this.storage = storage;
        this.queue = new ArrayBlockingQueue<>(queueSize);
    }

    public void start() {
        accepting = true;

        executor = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, "ServerTimeline-Storage");
            thread.setDaemon(true);
            return thread;
        });
        executor.submit(this::processQueue);
    }

    public boolean add(TimelineEvent event) {

        if (!accepting) {
            plugin.getLogger().warning("Timeline queue is shutting down. Event was rejected: " + event.getType()
            );
            return false;
        }

        boolean added = queue.offer(event);

        if (!added) {
            plugin.getLogger().warning("Timeline event queue is full! Event was dropped: " + event.getType());
        }
        return added;
    }

    private void processQueue() {

        while (accepting || !queue.isEmpty()) {
            try {
                TimelineEvent event = queue.poll(500, TimeUnit.MILLISECONDS);
                if (event != null) {
                    storage.save(event);
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception exception) {
                plugin.getLogger().severe("Failed to process timeline event!");
                exception.printStackTrace();
            }
        }
        plugin.getLogger().info("Timeline event queue processed all pending events.");
    }

    public void shutdown() {

        if (executor == null) {
            return;
        }

        accepting = false;
        plugin.getLogger().info("Stopping timeline event queue...");
        executor.shutdown();

        try {
            if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                plugin.getLogger().warning("Timeline queue did not finish within 10 seconds.");
                executor.shutdownNow();
            }

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            executor.shutdownNow();
        }
        plugin.getLogger().info("Timeline event queue stopped.");
    }

    public int size() {
        return queue.size();
    }
}