package org.kylan1940.servertimeline.timeline;

import java.util.UUID;

public class TimelineEvent {

    private final long timestamp;
    private final EventType type;
    private final UUID playerUuid;
    private final String playerName;
    private final String world;
    private final Integer x;
    private final Integer y;
    private final Integer z;
    private final String data;

    public TimelineEvent(
            long timestamp,
            EventType type,
            UUID playerUuid,
            String playerName,
            String world,
            Integer x,
            Integer y,
            Integer z,
            String data
    ) {
        this.timestamp = timestamp;
        this.type = type;
        this.playerUuid = playerUuid;
        this.playerName = playerName;
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        this.data = data;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public EventType getType() {
        return type;
    }

    public UUID getPlayerUuid() {
        return playerUuid;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getWorld() {
        return world;
    }

    public Integer getX() {
        return x;
    }

    public Integer getY() {
        return y;
    }

    public Integer getZ() {
        return z;
    }

    public String getData() {
        return data;
    }
}