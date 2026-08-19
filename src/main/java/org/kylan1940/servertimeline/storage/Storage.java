package org.kylan1940.servertimeline.storage;

import org.kylan1940.servertimeline.timeline.EventType;
import org.kylan1940.servertimeline.timeline.TimelineEvent;

import java.util.List;

public interface Storage {
    void initialize();
    void save(TimelineEvent event);
    List<TimelineEvent> getRecentEvents(int limit);
    List<TimelineEvent> getEvents(int limit, int offset);
    List<TimelineEvent> getEventsByType(EventType type, int limit, int offset);
    void deleteOldEvents(int days);
    void close();
}