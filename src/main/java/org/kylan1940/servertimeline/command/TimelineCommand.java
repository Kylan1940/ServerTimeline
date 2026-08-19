package org.kylan1940.servertimeline.command;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.kylan1940.servertimeline.ServerTimeline;
import org.kylan1940.servertimeline.timeline.EventType;
import org.kylan1940.servertimeline.timeline.TimelineEvent;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class TimelineCommand implements CommandExecutor {

    private final ServerTimeline plugin;

    public TimelineCommand(ServerTimeline plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {

        if (!sender.hasPermission("servertimeline.view")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to view the timeline.");
            return true;
        }

        EventType filterType = null;
        int page = 1;

        if (args.length >= 1) {
            if (args[0].equalsIgnoreCase("type")) {
                if (args.length < 2) {
                    sender.sendMessage(ChatColor.RED + "Usage: /timeline type <event> [page]");
                    return true;
                }
                try {
                    filterType = EventType.valueOf(args[1].toUpperCase());
                } catch (IllegalArgumentException exception) {
                    sender.sendMessage(ChatColor.RED + "Unknown event type: " + args[1]
                    );
                    return true;
                }
                if (args.length >= 3) {
                    try {
                        page = Integer.parseInt(args[2]);
                        if (page < 1) {
                            sender.sendMessage(ChatColor.RED + "Page must be greater than 0.");
                            return true;
                        }
                    } catch (NumberFormatException exception) {
                        sender.sendMessage(ChatColor.RED + "Page must be a number.");
                        return true;
                    }
                }
            } else {
                try {
                    page = Integer.parseInt(args[0]);
                    if (page < 1) {
                        sender.sendMessage(ChatColor.RED + "Page must be greater than 0.");
                        return true;
                    }
                } catch (NumberFormatException exception) {
                    sender.sendMessage(ChatColor.RED + "Usage: /timeline [page]");
                    return true;
                }
            }
        }

        int pageSize = plugin.getConfig().getInt("timeline.page-size", 10);

        List<TimelineEvent> events;

        if (filterType != null) {
            events = plugin.getTimelineManager()
                    .getEventsByType(
                            filterType,
                            page,
                            pageSize
                    );
        } else {
            events = plugin.getTimelineManager()
                    .getEvents(
                            page,
                            pageSize
                    );
        }

        if (events.isEmpty()) {
            sender.sendMessage(ChatColor.RED + "There's no page " + page + ".");
            return true;
        }

        String title = "Server Timeline";

        if (filterType != null) {
            title += " | " + filterType;
        }

        sender.sendMessage(
                ChatColor.GOLD
                        + "========== "
                        + title
                        + " | Page "
                        + page
                        + " =========="
        );

        SimpleDateFormat format = new SimpleDateFormat("HH:mm:ss");

        for (TimelineEvent event : events) {

            String time = format.format(new Date(event.getTimestamp()));
            String player = event.getPlayerName() != null ? event.getPlayerName() : "Server";
            String data = event.getData() != null ? " " + event.getData() : "";

            sender.sendMessage(
                    ChatColor.GRAY
                            + time
                            + ChatColor.DARK_GRAY
                            + " | "
                            + ChatColor.WHITE
                            + player
                            + ChatColor.DARK_GRAY
                            + " | "
                            + ChatColor.AQUA
                            + event.getType()
                            + ChatColor.DARK_GRAY
                            + " | "
                            + ChatColor.GRAY
                            + event.getWorld()
                            + ChatColor.GRAY
                            + data
            );
        }

        sender.sendMessage(ChatColor.GRAY + "Use /timeline " + (page + 1) + " for the next page.");
        sender.sendMessage(ChatColor.GOLD + "====================================");
        return true;
    }
}