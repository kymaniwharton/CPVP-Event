package dev.cpvpevent.utils;

import dev.cpvpevent.CPVPEventPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class MessageUtil {

    private final CPVPEventPlugin plugin;
    private final LegacyComponentSerializer serializer = LegacyComponentSerializer.legacyAmpersand();

    public MessageUtil(CPVPEventPlugin plugin) {
        this.plugin = plugin;
    }

    public String getPrefix() {
        return plugin.getConfig().getString("messages.prefix", "&8[&bCPVPEvent&8] &r");
    }

    public String getRaw(String path) {
        return plugin.getConfig().getString("messages." + path, "&cMissing message: " + path);
    }

    public Component format(String text) {
        return serializer.deserialize(text);
    }

    public Component formatMessage(String path) {
        return format(getPrefix() + getRaw(path));
    }

    public Component formatMessage(String path, String... replacements) {
        String msg = getPrefix() + getRaw(path);
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            msg = msg.replace(replacements[i], replacements[i + 1]);
        }
        return format(msg);
    }

    public void send(CommandSender sender, String path) {
        sender.sendMessage(formatMessage(path));
    }

    public void send(CommandSender sender, String path, String... replacements) {
        sender.sendMessage(formatMessage(path, replacements));
    }

    public void broadcast(String path) {
        Component msg = formatMessage(path);
        Bukkit.getServer().sendMessage(msg);
    }

    public void broadcast(String path, String... replacements) {
        Component msg = formatMessage(path, replacements);
        Bukkit.getServer().sendMessage(msg);
    }

    public void sendTitle(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        player.showTitle(net.kyori.adventure.title.Title.title(
                format(title),
                format(subtitle),
                net.kyori.adventure.title.Title.Times.times(
                        java.time.Duration.ofMillis(fadeIn * 50L),
                        java.time.Duration.ofMillis(stay * 50L),
                        java.time.Duration.ofMillis(fadeOut * 50L)
                )
        ));
    }

    public void sendActionBar(Player player, String text) {
        player.sendActionBar(format(text));
    }

    public static Component color(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }
}
