package org.kylan1940.servertimeline.timeline;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.text.SimpleDateFormat;
import java.util.Date;

public class TimelineNotifier {

    private static final String PERMISSION = "servertimeline.view";

    public static void notify(TimelineEvent event) {

        String time = new SimpleDateFormat("HH:mm:ss").format(new Date(event.getTimestamp()));
        String player = event.getPlayerName() != null ? event.getPlayerName() : "Server";
        String data = event.getData() != null ? " " + event.getData() : "";

        String message =
                ChatColor.DARK_GRAY + "[" +
                        ChatColor.GOLD + "ServerTimeline" +
                        ChatColor.DARK_GRAY + "] " +
                        ChatColor.GRAY + time +
                        ChatColor.DARK_GRAY + " | " +
                        ChatColor.WHITE + player +
                        ChatColor.DARK_GRAY + " | " +
                        ChatColor.AQUA + event.getType() +
                        ChatColor.DARK_GRAY + " | " +
                        ChatColor.GRAY + event.getWorld() +
                        ChatColor.GRAY + data;

        for (Player playerOnline : Bukkit.getOnlinePlayers()) {
            if (playerOnline.hasPermission(PERMISSION)) {
                playerOnline.sendMessage(message);
            }
        }
    }
}