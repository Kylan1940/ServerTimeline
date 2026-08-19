package org.kylan1940.servertimeline.storage;

import org.kylan1940.servertimeline.ServerTimeline;
import org.kylan1940.servertimeline.timeline.EventType;
import org.kylan1940.servertimeline.timeline.TimelineEvent;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SQLiteStorage implements Storage {

    private final ServerTimeline plugin;
    private final String databaseUrl;

    public SQLiteStorage(ServerTimeline plugin) {
        this.plugin = plugin;
        File databaseFile = new File(plugin.getDataFolder(), plugin.getConfig().getString("database.file", "timeline.db"));
        this.databaseUrl = "jdbc:sqlite:" + databaseFile.getAbsolutePath();
    }

    @Override
    public void initialize() {
        try (Connection connection = getConnection()) {
            createTables(connection);
            plugin.getLogger().info("SQLite database initialized.");
        } catch (SQLException exception) {
            plugin.getLogger().severe("Failed to initialize SQLite database!");
            exception.printStackTrace();
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(databaseUrl);
    }

    private void createTables(Connection connection) throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS events (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    timestamp INTEGER NOT NULL,
                    type TEXT NOT NULL,
                    player_uuid TEXT,
                    player_name TEXT,
                    world TEXT,
                    x INTEGER,
                    y INTEGER,
                    z INTEGER,
                    data TEXT
                );
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.executeUpdate();
        }
    }

    @Override
    public void save(TimelineEvent event) {
        String sql = """
                INSERT INTO events (
                    timestamp,
                    type,
                    player_uuid,
                    player_name,
                    world,
                    x,
                    y,
                    z,
                    data
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;

        try (
                Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, event.getTimestamp());
            statement.setString(2, event.getType().name());

            if (event.getPlayerUuid() != null) {
                statement.setString(3, event.getPlayerUuid().toString());
            } else {
                statement.setNull(3, java.sql.Types.VARCHAR);
            }

            statement.setString(4, event.getPlayerName());
            statement.setString(5, event.getWorld());

            setIntegerOrNull(statement, 6, event.getX());
            setIntegerOrNull(statement, 7, event.getY());
            setIntegerOrNull(statement, 8, event.getZ());

            statement.setString(9, event.getData());

            statement.executeUpdate();

        } catch (SQLException exception) {
            plugin.getLogger().severe("Failed to save timeline event!");
            exception.printStackTrace();
        }
    }

    @Override
    public List<TimelineEvent> getRecentEvents(int limit) {
        List<TimelineEvent> events = new ArrayList<>();

        String sql = """
                SELECT
                    timestamp,
                    type,
                    player_uuid,
                    player_name,
                    world,
                    x,
                    y,
                    z,
                    data
                FROM events
                ORDER BY id DESC
                LIMIT ?
                """;

        try (
                Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setInt(1, limit);

            try (var resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    String uuidString = resultSet.getString("player_uuid");
                    UUID uuid = uuidString != null ? UUID.fromString(uuidString) : null;

                    Integer x = (Integer) resultSet.getObject("x");
                    Integer y = (Integer) resultSet.getObject("y");
                    Integer z = (Integer) resultSet.getObject("z");

                    events.add(
                            new TimelineEvent(
                                    resultSet.getLong("timestamp"),
                                    EventType.valueOf(
                                            resultSet.getString("type")
                                    ),
                                    uuid,
                                    resultSet.getString("player_name"),
                                    resultSet.getString("world"),
                                    x,
                                    y,
                                    z,
                                    resultSet.getString("data")
                            )
                    );
                }
            }

        } catch (SQLException | IllegalArgumentException exception) {
            plugin.getLogger().severe("Failed to load timeline events!");
            exception.printStackTrace();
        }
        return events;
    }

    private void setIntegerOrNull(
            PreparedStatement statement,
            int index,
            Integer value
    ) throws SQLException {
        if (value != null) {
            statement.setInt(index, value);
        } else {
            statement.setNull(index, java.sql.Types.INTEGER);
        }
    }

    @Override
    public List<TimelineEvent> getEvents(int limit, int offset) {

        List<TimelineEvent> events = new ArrayList<>();

        String sql = """
            SELECT
                timestamp,
                type,
                player_uuid,
                player_name,
                world,
                x,
                y,
                z,
                data
            FROM events
            ORDER BY id DESC
            LIMIT ? OFFSET ?
            """;

        try (
                Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setInt(1, limit);
            statement.setInt(2, offset);

            try (var resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    String uuidString = resultSet.getString("player_uuid");
                    UUID uuid = uuidString != null ? UUID.fromString(uuidString) : null;

                    Integer x = (Integer) resultSet.getObject("x");
                    Integer y = (Integer) resultSet.getObject("y");
                    Integer z = (Integer) resultSet.getObject("z");

                    events.add(
                            new TimelineEvent(
                                    resultSet.getLong("timestamp"),
                                    EventType.valueOf(
                                            resultSet.getString("type")
                                    ),
                                    uuid,
                                    resultSet.getString("player_name"),
                                    resultSet.getString("world"),
                                    x,
                                    y,
                                    z,
                                    resultSet.getString("data")
                            )
                    );
                }
            }
        } catch (SQLException | IllegalArgumentException exception) {
            plugin.getLogger().severe("Failed to load timeline events!");
            exception.printStackTrace();
        }
        return events;
    }

    @Override
    public List<TimelineEvent> getEventsByType(
            EventType type,
            int limit,
            int offset
    ) {

        List<TimelineEvent> events = new ArrayList<>();

        String sql = """
            SELECT
                timestamp,
                type,
                player_uuid,
                player_name,
                world,
                x,
                y,
                z,
                data
            FROM events
            WHERE type = ?
            ORDER BY id DESC
            LIMIT ? OFFSET ?
            """;

        try (
                Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, type.name());
            statement.setInt(2, limit);
            statement.setInt(3, offset);

            try (var resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    String uuidString = resultSet.getString("player_uuid");
                    UUID uuid = uuidString != null ? UUID.fromString(uuidString) : null;

                    events.add(
                            new TimelineEvent(
                                    resultSet.getLong("timestamp"),
                                    EventType.valueOf(
                                            resultSet.getString("type")
                                    ),
                                    uuid,
                                    resultSet.getString("player_name"),
                                    resultSet.getString("world"),
                                    (Integer) resultSet.getObject("x"),
                                    (Integer) resultSet.getObject("y"),
                                    (Integer) resultSet.getObject("z"),
                                    resultSet.getString("data")
                            )
                    );
                }
            }

        } catch (SQLException | IllegalArgumentException exception) {
            plugin.getLogger().severe("Failed to load filtered timeline events!");
            exception.printStackTrace();
        }
        return events;
    }

    @Override
    public void deleteOldEvents(int days) {

        if (days <= 0) {
            plugin.getLogger().warning("Retention days must be greater than 0.");
            return;
        }

        long cutoff = System.currentTimeMillis() - (days * 24L * 60L * 60L * 1000L);

        String sql = """
            DELETE FROM events
            WHERE timestamp < ?
            """;

        try (
                Connection connection = getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setLong(1, cutoff);
            int deleted = statement.executeUpdate();
            plugin.getLogger().info("Retention cleanup completed. Deleted " + deleted + " old event(s)."
            );
        } catch (SQLException exception) {
            plugin.getLogger().severe("Failed to clean up old timeline events!");
            exception.printStackTrace();
        }
    }

    @Override
    public void close() {
        plugin.getLogger().info("SQLite storage closed.");
    }
}