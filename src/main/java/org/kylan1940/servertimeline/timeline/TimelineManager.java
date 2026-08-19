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

    public List<TimelineEvent> getEvents(int page, int pageSize) {

        if (page < 1) {
            page = 1;
        }

        int offset = (page - 1) * pageSize;

        return storage.getEvents(pageSize, offset);
    }

    public List<TimelineEvent> getEventsByType(
            EventType type,
            int page,
            int pageSize
    ) {
        if (page < 1) {
            page = 1;
        }
        int offset = (page - 1) * pageSize;
        return storage.getEventsByType(
                type,
                pageSize,
                offset
        );
    }

    public List<TimelineEvent> getRecentEvents(int limit) {
        return storage.getRecentEvents(limit);
    }
}