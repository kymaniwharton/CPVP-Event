package dev.cpvpevent.listeners;

import dev.cpvpevent.CPVPEventPlugin;
import dev.cpvpevent.models.EventPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {

    private final CPVPEventPlugin plugin;

    public PlayerListener(CPVPEventPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        EventPlayer ep = plugin.getEventManager().getEventPlayers().get(player.getUniqueId());
        if (ep == null) return;

        // Treat disconnect as leaving/being eliminated
        if (!ep.isSpectator()) {
            ep.setSpectator(true);
            long alive = plugin.getEventManager().getEventPlayers().values()
                    .stream().filter(e -> !e.isSpectator()).count();
            plugin.getMessageUtil().broadcast("player-eliminated",
                    "{player}", player.getName(),
                    "{alive}", String.valueOf(alive));
        }

        ep.restoreInventory(player);
        plugin.getEventManager().getEventPlayers().remove(player.getUniqueId());
        plugin.getTeamManager().removePlayerFromTeams(player);
    }
}
