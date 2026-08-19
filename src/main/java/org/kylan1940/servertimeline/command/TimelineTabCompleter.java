package org.kylan1940.servertimeline.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.kylan1940.servertimeline.ServerTimeline;
import org.kylan1940.servertimeline.timeline.EventType;

import java.util.ArrayList;
import java.util.List;

public class TimelineTabCompleter implements TabCompleter {

    private final ServerTimeline plugin;

    public TimelineTabCompleter(ServerTimeline plugin) {
        this.plugin = plugin;
    }

    @Override
    public List<String> onTabComplete(
            CommandSender sender,
            Command command,
            String alias,
            String[] args
    ) {

        if (!sender.hasPermission("servertimeline.view")) {
            return List.of();
        }

        if (args.length == 1) {
            return filter(
                    List.of(
                            "type",
                            "1",
                            "2",
                            "3"
                    ),
                    args[0]
            );
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("type")) {

            List<String> eventTypes = new ArrayList<>();

            for (EventType type : EventType.values()) {
                eventTypes.add(type.name());
            }
            return filter(eventTypes, args[1]);
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("type")) {
            return filter(
                    List.of(
                            "1",
                            "2",
                            "3"
                    ),
                    args[2]
            );
        }
        return List.of();
    }

    private List<String> filter(
            List<String> options,
            String input
    ) {

        List<String> result = new ArrayList<>();

        for (String option : options) {
            if (option.toLowerCase()
                    .startsWith(input.toLowerCase())) {
                result.add(option);
            }
        }
        return result;
    }
}