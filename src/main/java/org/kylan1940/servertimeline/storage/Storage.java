package org.kylan1940.servertimeline.storage;

import org.kylan1940.servertimeline.timeline.TimelineEvent;

import java.util.List;

public interface Storage {
    void initialize();
    void save(TimelineEvent event);
    List<TimelineEvent> getRecentEvents(int limit);
    void deleteOldEvents(int days);
    void close();
}