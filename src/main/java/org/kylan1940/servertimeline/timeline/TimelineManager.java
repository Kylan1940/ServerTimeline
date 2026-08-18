package org.kylan1940.servertimeline.timeline;

import org.kylan1940.servertimeline.ServerTimeline;
import org.kylan1940.servertimeline.queue.EventQueue;
import org.kylan1940.servertimeline.storage.Storage;

import java.util.List;

public class TimelineManager {

    private final Storage storage;
    private final EventQueue eventQueue;

    public TimelineManager(
            Storage storage,
            EventQueue eventQueue
    ) {
        this.storage = storage;
        this.eventQueue = eventQueue;
    }

    public void record(TimelineEvent event) {

        if (ServerTimeline.getInstance()
                .getConfig()
                .getBoolean("timeline.auto", true)) {

            TimelineNotifier.notify(event);
        }

        eventQueue.add(event);
    }

    public List<TimelineEvent> getRecentEvents(int limit) {
        return storage.getRecentEvents(limit);
    }
}