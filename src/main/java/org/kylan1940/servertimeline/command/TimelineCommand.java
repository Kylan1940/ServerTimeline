package org.kylan1940.servertimeline.command;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.kylan1940.servertimeline.ServerTimeline;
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

        List<TimelineEvent> events = plugin.getTimelineManager().getRecentEvents(10);

        if (events.isEmpty()) {
            sender.sendMessage(ChatColor.YELLOW + "No timeline events found.");
            return true;
        }

        sender.sendMessage(ChatColor.GOLD + "========== Server Timeline ==========");

        SimpleDateFormat format = new SimpleDateFormat("HH:mm:ss");

        for (TimelineEvent event : events) {

            String time = format.format(new Date(event.getTimestamp()));
            String player = event.getPlayerName() != null ? event.getPlayerName() : "Server";
            String data = event.getData() != null ? " " + event.getData() : "";

            sender.sendMessage(
                    ChatColor.GRAY + time
                            + ChatColor.DARK_GRAY + " | "
                            + ChatColor.WHITE + player
                            + ChatColor.DARK_GRAY + " | "
                            + ChatColor.AQUA + event.getType()
                            + ChatColor.DARK_GRAY + " | "
                            + ChatColor.GRAY + event.getWorld()
                            + ChatColor.GRAY + data
            );
        }

        sender.sendMessage(ChatColor.GOLD + "====================================");
        return true;
    }
}