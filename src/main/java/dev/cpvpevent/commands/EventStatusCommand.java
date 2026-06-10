package dev.cpvpevent.commands;

import dev.cpvpevent.CPVPEventPlugin;
import dev.cpvpevent.managers.EventManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class EventStatusCommand implements CommandExecutor {

    private final CPVPEventPlugin plugin;

    public EventStatusCommand(CPVPEventPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        EventManager em = plugin.getEventManager();
        sender.sendMessage(plugin.getMessageUtil().format("&8--- &b&lCPVP Event Status &8---"));
        sender.sendMessage(plugin.getMessageUtil().format("&7State: &e" + em.getState().name()));
        sender.sendMessage(plugin.getMessageUtil().format("&7Alive Players: &a" + em.getAliveCount()));
        sender.sendMessage(plugin.getMessageUtil().format("&7Spectators: &7" + em.getSpectatorCount()));

        if (em.getHost() != null) {
            sender.sendMessage(plugin.getMessageUtil().format("&7Host: &b" + em.getHost().getName()));
        }

        // Top killers
        em.getEventPlayers().values().stream()
                .filter(ep -> !ep.isSpectator())
                .sorted((a, b) -> b.getKills() - a.getKills())
                .limit(5)
                .forEach(ep -> sender.sendMessage(plugin.getMessageUtil().format(
                        "  &e" + ep.getName() + " &8» &a" + ep.getKills() + " kills"
                )));

        return true;
    }
}
