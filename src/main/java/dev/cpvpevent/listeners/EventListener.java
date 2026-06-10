package dev.cpvpevent.listeners;

import dev.cpvpevent.CPVPEventPlugin;
import dev.cpvpevent.models.EventPlayer;
import dev.cpvpevent.models.EventState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

import java.util.UUID;

public class EventListener implements Listener {

    private final CPVPEventPlugin plugin;

    public EventListener(CPVPEventPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getPlayer();
        if (plugin.getEventManager().getState() != EventState.RUNNING) return;

        EventPlayer victimEp = plugin.getEventManager().getEventPlayers().get(victim.getUniqueId());
        if (victimEp == null || victimEp.isSpectator()) return;

        event.setDeathMessage(null); // suppress default death message
        event.getDrops().clear();    // no drops during event
        event.setDroppedExp(0);

        // Determine killer
        Player killer = victim.getKiller();
        if (killer != null && plugin.getEventManager().getEventPlayers().containsKey(killer.getUniqueId())) {
            plugin.getEventManager().handleKill(killer, victim);
        } else {
            // Died to environment — still eliminate
            victimEp.setSpectator(true);
            long alive = plugin.getEventManager().getEventPlayers().values()
                    .stream().filter(ep -> !ep.isSpectator()).count();
            plugin.getMessageUtil().broadcast("player-eliminated",
                    "{player}", victim.getName(),
                    "{alive}", String.valueOf(alive));
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        EventPlayer ep = plugin.getEventManager().getEventPlayers().get(player.getUniqueId());
        if (ep == null) return;

        // Respawn as spectator at arena or lobby
        if (ep.isSpectator()) {
            org.bukkit.Location lobby = plugin.getArenaManager().getLobbyLocation();
            if (lobby != null) event.setRespawnLocation(lobby);
            else if (!plugin.getArenaManager().getAllArenaSpawns().isEmpty())
                event.setRespawnLocation(plugin.getArenaManager().getAllArenaSpawns().get(0));

            // Schedule spectator mode after respawn tick
            org.bukkit.Bukkit.getScheduler().runTaskLater(plugin, () -> {
                player.setGameMode(org.bukkit.GameMode.SPECTATOR);
                plugin.getScoreboardManager().showToPlayer(player);
            }, 1L);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        // Prevent spectators from taking damage
        if (!(event.getEntity() instanceof Player victim)) return;
        EventPlayer ep = plugin.getEventManager().getEventPlayers().get(victim.getUniqueId());
        if (ep != null && ep.isSpectator()) {
            event.setCancelled(true);
        }
    }
}
